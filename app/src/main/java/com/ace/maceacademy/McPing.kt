package com.ace.maceacademy

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.Socket

data class ServerStatus(
    val address: String,
    val online: Boolean,
    val players: Int = 0,
    val maxPlayers: Int = 0,
    val version: String = "",
    val motd: String = "",
    val pingMs: Long = 0,
    val error: String = ""
)

/** Real Java Edition Server List Ping (handshake + status request), straight over TCP. */
object McPing {

    private fun writeVarInt(out: DataOutputStream, value: Int) {
        var v = value
        while (true) {
            if ((v and 0xFFFFFF80.toInt()) == 0) {
                out.write(v)
                return
            }
            out.write((v and 0x7F) or 0x80)
            v = v ushr 7
        }
    }

    private fun readVarInt(inp: DataInputStream): Int {
        var num = 0
        var shift = 0
        while (true) {
            val b = inp.readUnsignedByte()
            num = num or ((b and 0x7F) shl shift)
            if ((b and 0x80) == 0) return num
            shift += 7
            if (shift > 35) throw IllegalStateException("bad varint")
        }
    }

    private fun writeString(out: DataOutputStream, s: String) {
        val bytes = s.toByteArray(Charsets.UTF_8)
        writeVarInt(out, bytes.size)
        out.write(bytes)
    }

    private fun sendPacket(out: DataOutputStream, payload: ByteArray) {
        writeVarInt(out, payload.size)
        out.write(payload)
        out.flush()
    }

    private fun stripColors(s: String): String = s.replace(Regex("\u00a7."), "").trim()

    suspend fun ping(host: String, port: Int = 25565, timeoutMs: Int = 4000): ServerStatus =
        withContext(Dispatchers.IO) {
            val started = System.nanoTime()
            var socket: Socket? = null
            try {
                val s = Socket()
                socket = s
                s.tcpNoDelay = true
                s.connect(InetSocketAddress(host, port), timeoutMs)
                s.soTimeout = timeoutMs

                val out = DataOutputStream(s.getOutputStream())
                val inp = DataInputStream(s.getInputStream())

                val hs = ByteArrayOutputStream()
                val hsOut = DataOutputStream(hs)
                writeVarInt(hsOut, 0x00)
                writeVarInt(hsOut, 769)
                writeString(hsOut, host)
                hsOut.writeShort(port)
                writeVarInt(hsOut, 1)
                sendPacket(out, hs.toByteArray())

                sendPacket(out, byteArrayOf(0x00))

                val length = readVarInt(inp)
                if (length <= 0 || length > 2_000_000) throw IllegalStateException("bad response size")
                val buf = ByteArray(length)
                inp.readFully(buf)
                val dis = DataInputStream(ByteArrayInputStream(buf))
                readVarInt(dis)
                val jsonLen = readVarInt(dis)
                val jsonBytes = ByteArray(jsonLen)
                dis.readFully(jsonBytes)
                val text = String(jsonBytes, Charsets.UTF_8)
                val json = JSONObject(text)

                val version = json.optJSONObject("version")?.optString("name") ?: ""
                val playersObj = json.optJSONObject("players")
                val online = playersObj?.optInt("online") ?: 0
                val max = playersObj?.optInt("max") ?: 0
                val motdRaw = when (val d = json.opt("description")) {
                    is String -> d
                    is JSONObject -> {
                        val sb = StringBuilder()
                        sb.append(d.optString("text", ""))
                        val extra = d.optJSONArray("extra")
                        if (extra != null) {
                            for (i in 0 until extra.length()) {
                                val part = extra.opt(i)
                                if (part is JSONObject) sb.append(part.optString("text", ""))
                                else if (part is String) sb.append(part)
                            }
                        }
                        sb.toString()
                    }
                    else -> ""
                }
                val elapsed = (System.nanoTime() - started) / 1_000_000
                ServerStatus(
                    address = host,
                    online = true,
                    players = online,
                    maxPlayers = max,
                    version = version,
                    motd = stripColors(motdRaw).replace("\n", " | "),
                    pingMs = elapsed
                )
            } catch (e: Exception) {
                ServerStatus(
                    address = host,
                    online = false,
                    error = when (e) {
                        is java.net.SocketTimeoutException -> "Timed out (offline or blocked)"
                        is java.net.UnknownHostException -> "Address not found"
                        is java.net.ConnectException -> "Connection refused"
                        else -> "Could not reach the server"
                    }
                )
            } finally {
                try { socket?.close() } catch (e: Exception) { }
            }
        }
}
