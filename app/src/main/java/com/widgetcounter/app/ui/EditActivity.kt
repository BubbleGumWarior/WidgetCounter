package com.widgetcounter.app.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.widgetcounter.app.R
import com.widgetcounter.app.data.Counter
import com.widgetcounter.app.data.Swatches
import com.widgetcounter.app.data.WidgetData
import com.widgetcounter.app.data.WidgetKind
import com.widgetcounter.app.data.WidgetStore
import com.widgetcounter.app.ui.theme.WidgetCounterTheme
import kotlinx.coroutines.launch

/**
 * Names and edits one placed widget. Launched by the launcher when a widget is
 * placed (configure), after pinning from the app, by tapping a widget's colour
 * block, or from the app's home list.
 */
class EditActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // Backing out of first-time setup must not leave a half-made widget.
        setResult(RESULT_CANCELED, resultIntent(appWidgetId))

        val kind = WidgetStore.kindOf(this, appWidgetId)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || kind == null) {
            finish()
            return
        }
        val firstTime = intent?.action == AppWidgetManager.ACTION_APPWIDGET_CONFIGURE ||
            intent?.action == ACTION_PINNED

        setContent {
            WidgetCounterTheme {
                EditScreen(
                    appWidgetId = appWidgetId,
                    kind = kind,
                    firstTime = firstTime,
                    onClose = { finish() },
                    onSaved = {
                        setResult(RESULT_OK, resultIntent(appWidgetId))
                        finish()
                    },
                )
            }
        }
    }

    private fun resultIntent(id: Int) = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)

    companion object {
        const val ACTION_EDIT = "com.widgetcounter.app.EDIT"
        const val ACTION_PINNED = "com.widgetcounter.app.PINNED"
    }
}

/** Editable copy of a counter; count stays text so the field can be cleared while typing. */
private class Draft(val id: String, label: String, count: String, swatch: Int) {
    var label by mutableStateOf(label)
    var count by mutableStateOf(count)
    var swatch by mutableStateOf(swatch)

    fun nudge(delta: Int) {
        count = ((count.toIntOrNull() ?: 0) + delta).coerceIn(0, WidgetData.MAX_COUNT).toString()
    }

    fun toCounter() = Counter(
        id = id,
        label = label.trim(),
        count = count.toIntOrNull()?.coerceIn(0, WidgetData.MAX_COUNT) ?: 0,
        swatch = swatch,
    )

    companion object {
        fun of(c: Counter) = Draft(c.id, c.label, c.count.toString(), c.swatch)
        fun blank(swatch: Int) = Counter(label = "", swatch = swatch).let(::of)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditScreen(
    appWidgetId: Int,
    kind: WidgetKind,
    firstTime: Boolean,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loaded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    val drafts = remember { mutableStateListOf<Draft>() }
    var showErrors by remember { mutableStateOf(false) }
    var pickingFor by remember { mutableStateOf<Draft?>(null) }

    LaunchedEffect(appWidgetId) {
        val data = WidgetStore.read(context, appWidgetId)
        title = data.title
        drafts.clear()
        if (data.counters.isEmpty()) {
            drafts += Draft.blank(0)
            if (kind == WidgetKind.Group) drafts += Draft.blank(1)
        } else {
            drafts += data.counters.map(Draft::of)
        }
        loaded = true
    }

    val isGroup = kind == WidgetKind.Group
    val heading = stringResource(
        when {
            isGroup && firstTime -> R.string.edit_new_group
            isGroup -> R.string.edit_group
            firstTime -> R.string.edit_new_single
            else -> R.string.edit_single
        }
    )
    val valid = drafts.isNotEmpty() && drafts.all { it.label.isNotBlank() }

    fun save() {
        if (!valid) {
            showErrors = true
            return
        }
        val data = WidgetData(title = if (isGroup) title.trim() else "", counters = drafts.map { it.toCounter() })
        scope.launch {
            WidgetStore.write(context, appWidgetId, kind, data)
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(heading) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.edit_close))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = ::save,
                    enabled = loaded,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(56.dp),
                ) {
                    Text(
                        stringResource(if (firstTime) R.string.edit_save_new else R.string.edit_save),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        if (!loaded) return@Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            // Live preview: exactly what lands on the home screen.
            Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 28.dp), contentAlignment = Alignment.Center) {
                if (isGroup) {
                    StripCard(
                        title = title,
                        counters = drafts.map { it.toCounter() },
                        modifier = Modifier.fillMaxWidth(),
                        onStep = { c, d -> drafts.firstOrNull { it.id == c.id }?.nudge(d) },
                    )
                } else {
                    SquareChip(
                        drafts.first().toCounter(),
                        modifier = Modifier.size(196.dp),
                        onStep = { drafts.first().nudge(it) },
                    )
                }
            }

            if (isGroup) {
                GroupFields(
                    title = title,
                    onTitle = { title = it.take(WidgetData.MAX_LABEL) },
                    drafts = drafts,
                    showErrors = showErrors,
                    onPickColour = { pickingFor = it },
                )
            } else {
                SingleFields(drafts.first(), showErrors)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    pickingFor?.let { draft ->
        ModalBottomSheet(onDismissRequest = { pickingFor = null }) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text(
                    stringResource(R.string.edit_pick_colour, draft.label.ifBlank { "…" }),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                SwatchPicker(selected = draft.swatch, onSelect = { draft.swatch = it; pickingFor = null })
            }
        }
    }
}

@Composable
private fun SingleFields(draft: Draft, showErrors: Boolean) {
    LabelField(draft, showErrors, Modifier.fillMaxWidth(), labelText = stringResource(R.string.edit_label))

    SectionLabel(stringResource(R.string.edit_colour))
    SwatchPicker(selected = draft.swatch, onSelect = { draft.swatch = it })
    Text(
        stringResource(Swatches[draft.swatch].name),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )

    Row(Modifier.padding(top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
        CountField(draft, Modifier.width(140.dp))
        Spacer(Modifier.width(12.dp))
        TextButton(onClick = { draft.count = "0" }, enabled = draft.count != "0") {
            Text(stringResource(R.string.edit_reset))
        }
    }
}

@Composable
private fun GroupFields(
    title: String,
    onTitle: (String) -> Unit,
    drafts: MutableList<Draft>,
    showErrors: Boolean,
    onPickColour: (Draft) -> Unit,
) {
    OutlinedTextField(
        value = title,
        onValueChange = onTitle,
        label = { Text(stringResource(R.string.edit_title)) },
        placeholder = { Text(stringResource(R.string.edit_title_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth(),
    )

    SectionLabel(stringResource(R.string.edit_counters))
    drafts.forEachIndexed { index, draft ->
        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val name = draft.label.ifBlank { stringResource(R.string.edit_counter_name, index + 1) }
            val pickDesc = stringResource(R.string.edit_pick_colour, name)
            SwatchTile(
                index = draft.swatch,
                size = 48.dp,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clickable(role = Role.Button) { onPickColour(draft) }
                    .semantics { contentDescription = pickDesc },
            )
            Column(Modifier.weight(1f)) {
                LabelField(
                    draft, showErrors, Modifier.fillMaxWidth(),
                    labelText = stringResource(R.string.edit_counter_name, index + 1),
                )
                Spacer(Modifier.height(8.dp))
                CountField(draft, Modifier.width(120.dp))
            }
            if (drafts.size > 1) {
                IconButton(onClick = { drafts.remove(draft) }, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.edit_remove_counter, name))
                }
            }
        }
    }

    val full = drafts.size >= WidgetData.MAX_GROUP
    OutlinedButton(
        onClick = { drafts += Draft.blank(Swatches.nextFree(drafts.map { it.swatch })) },
        enabled = !full,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.edit_add_counter))
    }
    if (full) {
        Text(
            stringResource(R.string.edit_max_reached),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    if (showErrors && drafts.any { it.label.isBlank() }) {
        Text(
            stringResource(R.string.edit_group_missing),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
private fun LabelField(draft: Draft, showErrors: Boolean, modifier: Modifier, labelText: String) {
    val error = showErrors && draft.label.isBlank()
    OutlinedTextField(
        value = draft.label,
        onValueChange = { draft.label = it.replace('\n', ' ').take(WidgetData.MAX_LABEL) },
        label = { Text(labelText) },
        placeholder = { Text(stringResource(R.string.edit_label_hint)) },
        singleLine = true,
        isError = error,
        supportingText = if (error) {
            { Text(stringResource(R.string.edit_label_missing)) }
        } else null,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = modifier,
    )
}

@Composable
private fun CountField(draft: Draft, modifier: Modifier) {
    OutlinedTextField(
        value = draft.count,
        onValueChange = { v -> draft.count = v.filter(Char::isDigit).take(5) },
        label = { Text(stringResource(R.string.edit_count)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwatchPicker(selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Swatches.all.forEachIndexed { index, sw ->
            val isSelected = index == selected
            val name = stringResource(sw.name)
            SwatchTile(
                index = index,
                size = 52.dp,
                modifier = Modifier
                    .then(
                        if (isSelected) Modifier.border(
                            BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface),
                            RoundedCornerShape(12.dp),
                        ) else Modifier
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.RadioButton) { onSelect(index) }
                    .semantics {
                        contentDescription = name
                        this.selected = isSelected
                    },
            ) {
                if (isSelected) Icon(Icons.Filled.Check, contentDescription = null, tint = sw.onColor)
            }
        }
    }
}
