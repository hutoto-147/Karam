package com.hutoto.karam
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
class CalendarWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val views=RemoteViews(context.packageName,R.layout.karam_calendar_widget)
            views.setTextViewText(R.id.calendar_date,calendarLabel(System.currentTimeMillis(),"EEEE d MMMM yyyy","PERSIAN"))
            views.setOnClickPendingIntent(R.id.calendar_date,PendingIntent.getActivity(context,id,Intent(context,MainActivity::class.java).putExtra("widget_kind","TIMELINE"),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id,views)
        }
    }
}
