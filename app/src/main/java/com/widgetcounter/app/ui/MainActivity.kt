package com.widgetcounter.app.ui

import android.app.ActivityOptions
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetcounter.app.R
import com.widgetcounter.app.data.PlacedWidget
import com.widgetcounter.app.data.Swatches
import com.widgetcounter.app.data.WidgetKind
import com.widgetcounter.app.data.WidgetStore
import com.widgetcounter.app.ui.theme.WidgetCounterTheme
import com.widgetcounter.app.widget.GroupCounterReceiver
import com.widgetcounter.app.widget.SingleCounterReceiver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** Bumped on every resume so the list reflects taps made on the home screen. */
    private var resumes by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WidgetCounterTheme { HomeScreen(resumes) }
        }
    }

    override fun onResume() {
        super.onResume()
        resumes++
    }
}

/** Asks the launcher to place a widget; returns false when the launcher can't. */
private fun requestPin(context: Context, kind: WidgetKind): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    val receiver = when (kind) {
        WidgetKind.Single -> SingleCounterReceiver::class.java
        WidgetKind.Group -> GroupCounterReceiver::class.java
    }
    // Once placed, the launcher fills in the new widget's id and we open the editor to name it.
    val callback = PendingIntent.getActivity(
        context,
        kind.ordinal,
        Intent(context, EditActivity::class.java).setAction(EditActivity.ACTION_PINNED),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        creatorMayStartActivity(),
    )
    return manager.requestPinAppWidget(ComponentName(context, receiver), null, callback)
}

/**
 * The launcher sends the pin callback, so since Android 14 the system blocks the editor
 * from opening unless this app, the creator, explicitly lends its foreground privilege.
 */
private fun creatorMayStartActivity(): Bundle? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        ActivityOptions.makeBasic().apply {
            @Suppress("DEPRECATION")
            setPendingIntentCreatorBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
            )
        }.toBundle()
    } else null

private fun openEditor(context: Context, appWidgetId: Int) {
    context.startActivity(
        Intent(context, EditActivity::class.java)
            .setAction(EditActivity.ACTION_EDIT)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
    )
}

@Composable
private fun HomeScreen(refreshKey: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var placed by remember { mutableStateOf<List<PlacedWidget>?>(null) }
    val pinUnsupported = stringResource(R.string.home_pin_unsupported)

    LaunchedEffect(refreshKey) { placed = WidgetStore.placed(context) }

    fun add(kind: WidgetKind) {
        if (!requestPin(context, kind)) scope.launch { snackbar.showSnackbar(pinUnsupported) }
    }

    fun step(widget: PlacedWidget, counterId: String, delta: Int) {
        val updated = widget.data.step(counterId, delta)
        placed = placed?.map { if (it.appWidgetId == widget.appWidgetId) it.copy(data = updated) else it }
        scope.launch { WidgetStore.write(context, widget.appWidgetId, widget.kind, updated) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp,
                top = insets.calculateTopPadding() + 32.dp,
                bottom = insets.calculateBottomPadding() + 32.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                    Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineLarge)
                    Text(
                        stringResource(R.string.home_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AddSingleChip(Modifier.weight(1f)) { add(WidgetKind.Single) }
                        AddGroupCard(Modifier.weight(1f)) { add(WidgetKind.Group) }
                    }
                    Text(
                        stringResource(R.string.home_placed_header),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 40.dp, bottom = 12.dp),
                    )
                    if (placed?.isEmpty() == true) {
                        Text(
                            stringResource(R.string.home_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            items(placed.orEmpty(), key = { it.appWidgetId }) { widget ->
                Box(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(bottom = 12.dp)) {
                    PlacedRow(
                        widget = widget,
                        onEdit = { openEditor(context, widget.appWidgetId) },
                        onStep = { id, d -> step(widget, id, d) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlacedRow(widget: PlacedWidget, onEdit: () -> Unit, onStep: (String, Int) -> Unit) {
    val data = widget.data
    when {
        !data.isConfigured -> Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(
                        if (widget.kind == WidgetKind.Group) R.string.home_unnamed_group else R.string.home_unnamed_single
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    stringResource(R.string.widget_unnamed_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        widget.kind == WidgetKind.Single -> StripCard(
            title = "",
            counters = data.counters.take(1),
            modifier = Modifier.fillMaxWidth(),
            onBlockClick = onEdit,
            onStep = { c, d -> onStep(c.id, d) },
        )
        else -> StripCard(
            title = data.title,
            counters = data.counters,
            modifier = Modifier.fillMaxWidth(),
            onBlockClick = onEdit,
            onStep = { c, d -> onStep(c.id, d) },
        )
    }
}

/** "Add a counter", drawn as a single chip: the button is the thing it makes. */
@Composable
private fun AddSingleChip(modifier: Modifier, onClick: () -> Unit) {
    val sw = Swatches[0]
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.aspectRatio(0.86f),
    ) {
        Column {
            Column(
                Modifier.fillMaxWidth().weight(1f).background(sw.color).padding(14.dp),
            ) {
                Text(
                    stringResource(R.string.home_add_single),
                    color = sw.onColor, fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.home_add_single_body), color = sw.onColor, fontSize = 13.sp)
            }
            AddStrip()
        }
    }
}

/** "Add a group", drawn as a small strip card of three colours. */
@Composable
private fun AddGroupCard(modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.aspectRatio(0.86f),
    ) {
        Column {
            Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(1, 2, 4).forEachIndexed { i, swIndex ->
                    val sw = Swatches[swIndex]
                    Box(
                        Modifier.fillMaxWidth().weight(1f).background(sw.color).padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        when (i) {
                            0 -> Text(
                                stringResource(R.string.home_add_group),
                                color = sw.onColor, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            )
                            2 -> Text(stringResource(R.string.home_add_group_body), color = sw.onColor, fontSize = 13.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
            AddStrip()
        }
    }
}

@Composable
private fun AddStrip() {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        Box(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_plus),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
