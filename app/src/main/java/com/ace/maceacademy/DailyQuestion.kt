package com.ace.maceacademy

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.util.Calendar

object DailyQuestion {
    const val CHANNEL_ID = "daily_question"

    private fun pending(ctx: Context): PendingIntent {
        val intent = Intent(ctx, DailyQuestionReceiver::class.java)
        return PendingIntent.getBroadcast(
            ctx, 2001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 19)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pending(ctx))
        } catch (e: Exception) { }
    }

    fun cancel(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(pending(ctx))
        } catch (e: Exception) { }
    }
}

class DailyQuestionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                val ch = NotificationChannel(DailyQuestion.CHANNEL_ID, "Daily question", NotificationManager.IMPORTANCE_DEFAULT)
                ch.description = "One MaceCraft quiz question a day"
                nm.createNotificationChannel(ch)
            }
            val today = LocalDate.now().toEpochDay()
            val q = QuizData.all[(((today % QuizData.all.size) + QuizData.all.size) % QuizData.all.size).toInt()]
            val open = PendingIntent.getActivity(
                context, 2002,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val n = NotificationCompat.Builder(context, DailyQuestion.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle("MaceCraft daily question")
                .setContentText(q.q)
                .setStyle(NotificationCompat.BigTextStyle().bigText(q.q + "\n\nOpen MaceCraft > QUIZ to answer."))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            nm.notify(2001, n)
        } catch (e: Exception) { }
    }
}
