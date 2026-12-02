package com.ressoclone.app.ui.widget

import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ressoclone.app.R

class BigMostPlayedWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: android.appwidget.AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_big_most_played)

            val openIntent = Intent(context, com.ressoclone.app.ui.MainActivity::class.java).apply {
                action = "android.intent.action.MAIN"
            }
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, appWidgetId, openIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_big_title, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_big_artist, pendingIntent)

            // Play button -> toggle playback in the player service
            val playIntent = Intent(context, com.ressoclone.app.player.PlayerService::class.java).apply {
                action = "ACTION_TOGGLE_PLAYBACK"
            }
            val playPending = android.app.PendingIntent.getService(
                context, appWidgetId, playIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_play_btn, playPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }
}
