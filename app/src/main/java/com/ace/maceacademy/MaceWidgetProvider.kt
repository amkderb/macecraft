package com.ace.maceacademy

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class MaceWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        try {
            ProgressStore.init(context)
        } catch (e: Exception) { }
        val d = ProgressStore.data
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id, d)
    }

    companion object {
        fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int, d: ProgressData) {
            val rank = if (d.wemmbuEarned) Ranks.wemmbu else Ranks.forXp(d.xp)
            val views = RemoteViews(context.packageName, R.layout.widget_macecraft)
            views.setTextViewText(R.id.widget_rank, rank.label.uppercase())
            views.setTextViewText(R.id.widget_xp, d.xp.toString() + " XP  |  " + d.lessons.size + "/" + Lessons.all.size + " lessons")
            views.setTextViewText(R.id.widget_streak, "Streak " + d.streak + " days  |  " + d.ach.size + " achievements")
            val open = PendingIntent.getActivity(
                context, 3001,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            mgr.updateAppWidget(widgetId, views)
        }
    }
}

object WidgetUpdater {
    fun updateAll(context: Context, d: ProgressData) {
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, MaceWidgetProvider::class.java))
            for (id in ids) MaceWidgetProvider.updateWidget(context, mgr, id, d)
        } catch (e: Exception) { }
    }
}
