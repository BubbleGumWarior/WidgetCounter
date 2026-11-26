package com.widgetcounter.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.GlanceId
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.widgetcounter.app.R
import com.widgetcounter.app.data.Paper
import com.widgetcounter.app.data.WidgetData
import com.widgetcounter.app.data.WidgetKind
import com.widgetcounter.app.data.WidgetStore
import com.widgetcounter.app.ui.EditActivity
import java.text.NumberFormat

internal val PaperColor = ColorProvider(day = Paper.day, night = Paper.night)
internal val InkColor = ColorProvider(day = Paper.inkDay, night = Paper.inkNight)
internal val SoftInkColor = ColorProvider(day = Paper.softInkDay, night = Paper.softInkNight)

internal fun formatCount(count: Int): String = NumberFormat.getIntegerInstance().format(count)

/** The widget's outer surface: paper, launcher-matched corners. */
internal fun GlanceModifier.widgetSurface(): GlanceModifier =
    fillMaxSize()
        .appWidgetBackground()
        .background(PaperColor)
        .cornerRadius(android.R.dimen.system_app_widget_background_radius)

internal fun editIntent(context: Context, appWidgetId: Int): Intent =
    Intent(context, EditActivity::class.java).apply {
        action = EditActivity.ACTION_EDIT
        // Unique data per widget so launchers never merge two widgets' PendingIntents.
        data = Uri.parse("widgetcounter://widget/$appWidgetId")
        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
    }

/**
 * A − or + control. The hit area is always 48dp; the drawn key is 40dp, so neighbours
 * keep their spacing. − at zero is drawn faded and does nothing.
 */
@Composable
internal fun StepKey(
    plus: Boolean,
    counterId: String,
    label: String,
    count: Int,
    kind: WidgetKind,
    modifier: GlanceModifier = GlanceModifier,
    keySize: Dp = 40.dp,
) {
    val context = LocalContext.current
    val enabled = plus || count > 0
    val description = context.getString(
        if (plus) R.string.cd_increase else R.string.cd_decrease, label, count
    )
    val hit = GlanceModifier.size(48.dp).semantics { contentDescription = description }
    Box(
        modifier = modifier.then(
            if (enabled) {
                hit.clickable(
                    actionRunCallback<StepAction>(
                        actionParametersOf(
                            StepAction.CounterId to counterId,
                            StepAction.Delta to if (plus) 1 else -1,
                            StepAction.Kind to kind.name,
                        )
                    )
                )
            } else hit
        ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = GlanceModifier.size(keySize).background(
                ImageProvider(
                    when {
                        plus -> R.drawable.widget_key_filled
                        enabled -> R.drawable.widget_key_outline
                        else -> R.drawable.widget_key_outline_faded
                    }
                )
            ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(if (plus) R.drawable.ic_plus else R.drawable.ic_minus),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    when {
                        plus -> PaperColor
                        enabled -> InkColor
                        else -> SoftInkColor
                    }
                ),
                modifier = GlanceModifier.size(20.dp),
            )
        }
    }
}

/** Shown when a widget exists but was never named (setup skipped or data lost). */
@Composable
internal fun UnnamedWidget(appWidgetId: Int) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier.widgetSurface()
            .clickable(actionStartActivity(editIntent(context, appWidgetId)))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = context.getString(R.string.widget_unnamed_title),
            style = TextStyle(color = InkColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        )
        Text(
            text = context.getString(R.string.widget_unnamed_body),
            style = TextStyle(color = SoftInkColor, fontSize = 13.sp, textAlign = TextAlign.Center),
        )
    }
}

class StepAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val counterId = parameters[CounterId] ?: return
        val delta = parameters[Delta] ?: return
        val kind = parameters[Kind]?.let { runCatching { WidgetKind.valueOf(it) }.getOrNull() } ?: return
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            val data = WidgetData.decode(prefs[WidgetStore.DataKey])
            prefs.toMutablePreferences().apply {
                this[WidgetStore.DataKey] = data.step(counterId, delta).encode()
            }
        }
        WidgetStore.widgetFor(kind).update(context, glanceId)
    }

    companion object {
        val CounterId = ActionParameters.Key<String>("counter_id")
        val Delta = ActionParameters.Key<Int>("delta")
        val Kind = ActionParameters.Key<String>("kind")
    }
}
