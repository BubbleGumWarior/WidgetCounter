package com.widgetcounter.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetcounter.app.R
import com.widgetcounter.app.data.Counter
import com.widgetcounter.app.data.Swatches
import java.text.NumberFormat

private fun fmt(n: Int) = NumberFormat.getIntegerInstance().format(n)

/** The same − / + keys the widget draws: outlined minus, filled ink plus. */
@Composable
fun StepKeys(
    label: String,
    count: Int,
    onStep: ((Int) -> Unit)?,
    keySize: Dp = 40.dp,
) {
    val shape = MaterialTheme.shapes.small
    val dec = stringResource(R.string.cd_decrease, label, count)
    val inc = stringResource(R.string.cd_increase, label, count)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedIconButton(
            onClick = { onStep?.invoke(-1) },
            enabled = onStep != null && count > 0,
            shape = shape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(48.dp).padding((48.dp - keySize) / 2),
        ) {
            Icon(painterResource(R.drawable.ic_minus), contentDescription = dec, modifier = Modifier.size(20.dp))
        }
        FilledIconButton(
            onClick = { onStep?.invoke(1) },
            enabled = onStep != null,
            shape = shape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.size(48.dp).padding((48.dp - keySize) / 2),
        ) {
            Icon(
                painterResource(R.drawable.ic_plus),
                contentDescription = inc,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * The single-counter chip as the widget draws it at its standard size.
 * [onStep] null renders a still preview.
 */
@Composable
fun SquareChip(
    counter: Counter,
    modifier: Modifier = Modifier,
    onBlockClick: (() -> Unit)? = null,
    onStep: ((Int) -> Unit)? = null,
) {
    val sw = Swatches[counter.swatch]
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(sw.color)
                    .then(if (onBlockClick != null) Modifier.clickable(onClick = onBlockClick) else Modifier)
                    .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Text(
                    text = counter.label.ifBlank { stringResource(R.string.chip_placeholder) },
                    color = sw.onColor.copy(alpha = if (counter.label.isBlank()) 0.6f else 1f),
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(sw.name).uppercase(),
                    color = sw.onColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = fmt(counter.count),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                StepKeys(counter.label, counter.count, onStep)
            }
        }
    }
}

/** One band of a strip card: colour block with the label, paper strip with count and keys. */
@Composable
fun Band(
    counter: Counter,
    onBlockClick: (() -> Unit)?,
    onStep: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    val sw = Swatches[counter.swatch]
    Row(modifier = modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.44f)
                .fillMaxHeight()
                .background(sw.color)
                .then(if (onBlockClick != null) Modifier.clickable(onClick = onBlockClick) else Modifier)
                .padding(start = 14.dp, end = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = counter.label.ifBlank { placeholder },
                color = sw.onColor.copy(alpha = if (counter.label.isBlank()) 0.6f else 1f),
                fontSize = 15.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = fmt(counter.count),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.padding(start = 14.dp, end = 8.dp),
        )
        StepKeys(counter.label, counter.count, onStep, keySize = 38.dp)
        Spacer(Modifier.width(4.dp))
    }
}

/** The group widget: bands stacked on one sheet, 2dp of paper between them. */
@Composable
fun StripCard(
    title: String,
    counters: List<Counter>,
    modifier: Modifier = Modifier,
    onBlockClick: (() -> Unit)? = null,
    onStep: ((Counter, Int) -> Unit)? = null,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (onBlockClick != null) Modifier.clickable(onClick = onBlockClick) else Modifier)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
            counters.forEachIndexed { i, c ->
                Band(
                    c, onBlockClick, onStep?.let { step -> { d: Int -> step(c, d) } },
                    placeholder = stringResource(R.string.edit_counter_name, i + 1),
                )
            }
        }
    }
}

/** A small filled swatch used in pickers and the add buttons. */
@Composable
fun SwatchTile(index: Int, size: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit = {}) {
    Box(
        modifier = modifier.size(size).clip(RoundedCornerShape(12.dp)).background(Swatches[index].color),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun PlusGlyph() {
    Icon(Icons.Filled.Add, contentDescription = null)
}
