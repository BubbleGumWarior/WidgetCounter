package com.widgetcounter.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.widgetcounter.app.data.Counter
import com.widgetcounter.app.data.Swatches
import com.widgetcounter.app.data.WidgetData
import com.widgetcounter.app.data.WidgetKind
import com.widgetcounter.app.data.WidgetStore

/**
 * A paint strip card: several chips stacked on one sheet of paper, each band a
 * colour block with its label and a paper strip with count and keys.
 */
class GroupCounterWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 110.dp), // two cells wide
            DpSize(250.dp, 110.dp), // three cells wide
            DpSize(320.dp, 110.dp), // full width
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            val data = WidgetData.decode(currentState<Preferences>()[WidgetStore.DataKey])
            if (!data.isConfigured) UnnamedWidget(appWidgetId) else StripCard(data, appWidgetId)
        }
    }
}

class GroupCounterReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GroupCounterWidget()
}

@Composable
private fun StripCard(data: WidgetData, appWidgetId: Int) {
    val context = LocalContext.current
    val edit = actionStartActivity(editIntent(context, appWidgetId))
    Column(modifier = GlanceModifier.widgetSurface()) {
        if (data.title.isNotBlank()) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(40.dp).padding(horizontal = 16.dp)
                    .clickable(edit),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = data.title,
                    maxLines = 1,
                    style = TextStyle(color = InkColor, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
        LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            items(data.counters, itemId = { it.id.hashCode().toLong() }) { counter ->
                val isLast = counter.id == data.counters.last().id
                Column(modifier = GlanceModifier.fillMaxWidth()) {
                    Band(counter, appWidgetId)
                    if (!isLast) Spacer(GlanceModifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun Band(counter: Counter, appWidgetId: Int) {
    val context = LocalContext.current
    val size = LocalSize.current
    val sw = Swatches[counter.swatch]
    val narrow = size.width < 240.dp
    val blockMod = GlanceModifier.fillMaxHeight().background(sw.color)
        .clickable(actionStartActivity(editIntent(context, appWidgetId)))
        .padding(start = 14.dp, end = 10.dp)

    Row(
        modifier = GlanceModifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (narrow) {
            // Count rides on the block so both keys keep their full size.
            Row(modifier = blockMod.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = counter.label,
                    maxLines = 2,
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = ColorProvider(sw.onColor), fontSize = 14.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = formatCount(counter.count),
                    maxLines = 1,
                    style = TextStyle(color = ColorProvider(sw.onColor), fontSize = 20.sp, fontWeight = FontWeight.Bold),
                )
            }
            Row(modifier = GlanceModifier.padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                StepKey(false, counter.id, counter.label, counter.count, WidgetKind.Group)
                StepKey(true, counter.id, counter.label, counter.count, WidgetKind.Group)
            }
        } else {
            Row(
                modifier = blockMod.width(size.width * 0.44f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Two lines so the user's own words are never silently cut.
                Text(
                    text = counter.label,
                    maxLines = 2,
                    style = TextStyle(color = ColorProvider(sw.onColor), fontSize = 15.sp, fontWeight = FontWeight.Bold),
                )
            }
            Row(
                modifier = GlanceModifier.defaultWeight().fillMaxHeight().padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The count sits against its keys, not adrift mid-row.
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = formatCount(counter.count),
                    maxLines = 1,
                    modifier = GlanceModifier.padding(end = 8.dp),
                    style = TextStyle(color = InkColor, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                )
                StepKey(false, counter.id, counter.label, counter.count, WidgetKind.Group, keySize = 38.dp)
                StepKey(true, counter.id, counter.label, counter.count, WidgetKind.Group, keySize = 38.dp)
            }
        }
    }
}
