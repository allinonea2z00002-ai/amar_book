package com.amarboi.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.amarboi.app.R
import com.amarboi.app.data.AmarBoiRepository
import com.amarboi.app.ui.bn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** হোম স্ক্রিন উইজেট — শেষ পড়া বই ও আজকের অগ্রগতি। */
class BookWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AmarBoiRepository(context)
                val books = repo.books.first()
                val today = repo.todayMinutes()
                val book = books.filter { it.currentPage > 0 }.maxByOrNull { it.lastReadAt }
                val views = RemoteViews(context.packageName, R.layout.widget_book)
                views.setTextViewText(
                    R.id.widget_book,
                    book?.title ?: "এখনো কোনো বই শুরু হয়নি"
                )
                val pct = if (book != null && book.totalPages > 0) {
                    (book.currentPage + 1) * 100 / book.totalPages
                } else 0
                views.setProgressBar(R.id.widget_progress, 100, pct, false)
                views.setTextViewText(
                    R.id.widget_sub,
                    "আজ " + bn(today) + " মিনিট পড়া হয়েছে"
                )
                val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                if (intent != null) {
                    val pi = PendingIntent.getActivity(
                        context, 0, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, pi)
                }
                appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
            } catch (_: Exception) {
            }
        }
    }
}
