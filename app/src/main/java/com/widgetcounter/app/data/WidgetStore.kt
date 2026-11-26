package com.widgetcounter.app.data

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.widgetcounter.app.widget.GroupCounterReceiver
import com.widgetcounter.app.widget.GroupCounterWidget
import com.widgetcounter.app.widget.SingleCounterReceiver
import com.widgetcounter.app.widget.SingleCounterWidget

enum class WidgetKind { Single, Group }

/** A widget instance currently on the home screen, with what it holds. */
data class PlacedWidget(val appWidgetId: Int, val kind: WidgetKind, val data: WidgetData)

object WidgetStore {
    val DataKey: Preferences.Key<String> = stringPreferencesKey("widget_data")

    fun widgetFor(kind: WidgetKind): GlanceAppWidget = when (kind) {
        WidgetKind.Single -> SingleCounterWidget()
        WidgetKind.Group -> GroupCounterWidget()
    }

    fun kindOf(context: Context, appWidgetId: Int): WidgetKind? {
        val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId) ?: return null
        return when (info.provider.className) {
            SingleCounterReceiver::class.java.name -> WidgetKind.Single
            GroupCounterReceiver::class.java.name -> WidgetKind.Group
            else -> null
        }
    }

    suspend fun read(context: Context, glanceId: GlanceId): WidgetData {
        val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
        return WidgetData.decode(prefs[DataKey])
    }

    suspend fun read(context: Context, appWidgetId: Int): WidgetData =
        read(context, GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId))

    /** Saves and immediately re-renders the widget. */
    suspend fun write(context: Context, appWidgetId: Int, kind: WidgetKind, data: WidgetData) {
        val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply { this[DataKey] = data.encode() }
        }
        widgetFor(kind).update(context, glanceId)
    }

    suspend fun placed(context: Context): List<PlacedWidget> {
        val manager = AppWidgetManager.getInstance(context)
        return listOf(
            WidgetKind.Single to SingleCounterReceiver::class.java,
            WidgetKind.Group to GroupCounterReceiver::class.java,
        ).flatMap { (kind, receiver) ->
            manager.getAppWidgetIds(ComponentName(context, receiver)).map { id ->
                PlacedWidget(id, kind, read(context, id))
            }
        }
    }
}
