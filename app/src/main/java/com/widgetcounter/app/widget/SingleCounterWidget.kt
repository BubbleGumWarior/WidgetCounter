package com.widgetcounter.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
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
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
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
 * One paint chip: a colour block named in the user's words over a paper strip
 * that carries the count and the − / + keys.
 */
class SingleCounterWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 60.dp),  // short strip
            DpSize(110.dp, 110.dp), // narrow square
            DpSize(165.dp, 150.dp), // standard chip (a 2x2 on most phones)
            DpSize(250.dp, 80.dp),  // wide, one row high
            DpSize(250.dp, 200.dp), // large chip
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            val data = WidgetData.decode(currentState<Preferences>()[WidgetStore.DataKey])
            val counter = data.counters.firstOrNull()
            if (counter == null) UnnamedWidget(appWidgetId) else Chip(counter, appWidgetId)
        }
    }
}

class SingleCounterReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SingleCounterWidget()
}

@Composable
private fun Chip(counter: Counter, appWidgetId: Int) {
    val size = LocalSize.current
    when {
        size.height < 100.dp -> WideChip(counter, appWidgetId)
        size.width < 160.dp -> NarrowChip(counter, appWidgetId)
        else -> StandardChip(counter, appWidgetId)
    }
}

@Composable
private fun blockModifier(counter: Counter, appWidgetId: Int): GlanceModifier {
    val context = LocalContext.current
    return GlanceModifier
        .background(Swatches[counter.swatch].color)
        .clickable(actionStartActivity(editIntent(context, appWidgetId)))
}

@Composable
private fun Label(counter: Counter, fontSize: TextUnit, maxLines: Int) {
    val sw = Swatches[counter.swatch]
    Text(
        text = counter.label,
        maxLines = maxLines,
        style = TextStyle(color = ColorProvider(sw.onColor), fontSize = fontSize, fontWeight = FontWeight.Bold),
    )
}

/** The chip's printed colour name, like the code on a paint sample. */
@Composable
private fun ColourName(counter: Counter) {
    val sw = Swatches[counter.swatch]
    Text(
        text = LocalContext.current.getString(sw.name).uppercase(),
        maxLines = 1,
        style = TextStyle(color = ColorProvider(sw.onColor), fontSize = 11.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
private fun Count(count: Int, fontSize: TextUnit, color: ColorProvider = InkColor, modifier: GlanceModifier = GlanceModifier) {
    Text(
        text = formatCount(count),
        maxLines = 1,
        modifier = modifier,
        style = TextStyle(color = color, fontSize = fontSize, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun StandardChip(counter: Counter, appWidgetId: Int) {
    val size = LocalSize.current
    val large = size.width >= 240.dp && size.height >= 190.dp
    Column(modifier = GlanceModifier.widgetSurface()) {
        Column(
            modifier = blockModifier(counter, appWidgetId)
                .fillMaxWidth().defaultWeight()
                .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 12.dp),
        ) {
            Label(counter, if (large) 24.sp else 22.sp, maxLines = 2)
            Spacer(GlanceModifier.defaultWeight())
            if (size.height >= 150.dp) ColourName(counter)
        }
        Row(
            modifier = GlanceModifier.fillMaxWidth().height(if (large) 72.dp else 64.dp)
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Count(
                counter.count,
                when {
                    large -> 40.sp
                    size.width < 200.dp -> 28.sp
                    else -> 32.sp
                },
                modifier = GlanceModifier.defaultWeight(),
            )
            StepKey(false, counter.id, counter.label, counter.count, WidgetKind.Single)
            StepKey(true, counter.id, counter.label, counter.count, WidgetKind.Single)
        }
    }
}

/** Too narrow for count and both keys on one strip: the count moves onto the block. */
@Composable
private fun NarrowChip(counter: Counter, appWidgetId: Int) {
    val sw = Swatches[counter.swatch]
    Column(modifier = GlanceModifier.widgetSurface()) {
        Column(
            modifier = blockModifier(counter, appWidgetId)
                .fillMaxWidth().defaultWeight()
                .padding(start = 14.dp, top = 12.dp, end = 12.dp, bottom = 6.dp),
        ) {
            Label(counter, 15.sp, maxLines = 1)
            Spacer(GlanceModifier.defaultWeight())
            Count(counter.count, 34.sp, color = ColorProvider(sw.onColor))
        }
        Row(
            modifier = GlanceModifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(GlanceModifier.defaultWeight(), contentAlignment = Alignment.Center) {
                StepKey(false, counter.id, counter.label, counter.count, WidgetKind.Single)
            }
            Box(GlanceModifier.defaultWeight(), contentAlignment = Alignment.Center) {
                StepKey(true, counter.id, counter.label, counter.count, WidgetKind.Single)
            }
        }
    }
}

/** One row high: the block sits left, the strip runs to the right. */
@Composable
private fun WideChip(counter: Counter, appWidgetId: Int) {
    val size = LocalSize.current
    val blockWidth = size.width * if (size.width < 220.dp) 0.38f else 0.44f
    Row(modifier = GlanceModifier.widgetSurface()) {
        Column(
            modifier = blockModifier(counter, appWidgetId)
                .width(blockWidth).fillMaxHeight()
                .padding(start = 14.dp, top = 10.dp, end = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(counter, 16.sp, maxLines = if (size.height >= 90.dp) 2 else 1)
            if (size.height >= 90.dp) ColourName(counter)
        }
        Row(
            modifier = GlanceModifier.defaultWeight().fillMaxHeight().padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Count(counter.count, if (size.width < 220.dp) 24.sp else 30.sp, modifier = GlanceModifier.defaultWeight())
            StepKey(false, counter.id, counter.label, counter.count, WidgetKind.Single)
            StepKey(true, counter.id, counter.label, counter.count, WidgetKind.Single)
        }
    }
}
