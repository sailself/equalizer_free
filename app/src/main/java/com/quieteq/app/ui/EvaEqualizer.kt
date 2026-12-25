package com.quieteq.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quieteq.app.R
import com.quieteq.app.core.BAND_COUNT
import com.quieteq.app.core.BAND_FREQUENCIES_HZ
import kotlin.math.roundToInt

private val AxisWidth = 26.dp
private val PlotInset = 12.dp

private fun PointerInputScope.plotBounds() =
    PlotBounds(size.width.toFloat(), size.height.toFloat(), AxisWidth.toPx(), PlotInset.toPx())

// Each band occupies one equal-width cell, with the node at its center.
private class PlotBounds(width: Float, height: Float, axisWidth: Float, inset: Float) {
    private val spacing = (width - axisWidth).coerceAtLeast(1f) / BAND_COUNT
    val left = axisWidth + spacing / 2
    val right = x(BAND_COUNT - 1)
    val top = inset
    val bottom = height - inset

    fun x(band: Int) = left + band * spacing
    fun y(gain: Float) = top + (12f - gain.coerceIn(-12f, 12f)) * (bottom - top) / 24f
    fun bandAt(x: Float) = ((x - left) / spacing).roundToInt().coerceIn(0, BAND_COUNT - 1)
    fun gainAt(y: Float): Float {
        val halfSteps = (12f - (y - top) * 24f / (bottom - top)) * 2f
        return halfSteps.roundToInt().coerceIn(-24, 24) / 2f
    }
}

@Composable
internal fun EvaEqualizer(
    gains: List<Float>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onGain: (Int, Float) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val frequency = BAND_FREQUENCIES_HZ[selected]
    val frequencyLabel = if (frequency >= 1000) {
        stringResource(R.string.frequency_khz, frequency / 1000)
    } else {
        stringResource(R.string.frequency_hz, frequency)
    }
    val gainLabel = stringResource(R.string.gain_db, db(gains[selected], locale))
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cellWidth = (maxWidth - AxisWidth) / BAND_COUNT
        val readoutWidth = (maxWidth - 108.dp) / 2
        val bandFont = with(density) { (cellWidth / 2.25f).toSp().value.coerceAtMost(11f).sp }
        val readoutFont = with(density) { (readoutWidth / 4f).toSp().value.coerceIn(8f, 21f).sp }
        Column {
            EvaPlot(gains, selected, "$frequencyLabel, $gainLabel", onSelect, onGain)
            Row(
                Modifier.fillMaxWidth().background(colors.background).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.eva_hz), Modifier.width(AxisWidth),
                    textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall,
                    color = colors.secondary, fontSize = bandFont,
                )
                BAND_FREQUENCIES_HZ.forEachIndexed { index, frequencyHz ->
                    val active = index == selected
                    val label = stringResource(R.string.frequency_hz, frequencyHz)
                    val value = stringResource(R.string.gain_db, db(gains[index], locale))
                    Box(
                        Modifier
                            .weight(1f)
                            .height(40.dp)
                            .selectable(active, role = Role.Tab) { onSelect(index) }
                            .semantics {
                                contentDescription = label
                                stateDescription = value
                            }
                            .background(if (active) colors.secondary else colors.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            hz(index),
                            color = if (active) colors.onSecondary else colors.tertiary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = bandFont,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onSelect(selected - 1) }, enabled = selected > 0) {
                    Icon(Icons.Default.ChevronLeft, stringResource(R.string.previous_band))
                }
                Text(
                    frequencyLabel,
                    Modifier.weight(1f).border(2.dp, colors.tertiary).padding(vertical = 6.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.tertiary,
                    fontSize = readoutFont,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                Text(
                    gainLabel,
                    Modifier.weight(1f).border(2.dp, colors.secondary).padding(vertical = 6.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.secondary,
                    fontSize = readoutFont,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                IconButton(onClick = { onSelect(selected + 1) }, enabled = selected < BAND_COUNT - 1) {
                    Icon(Icons.Default.ChevronRight, stringResource(R.string.next_band))
                }
            }
        }
    }
}

@Composable
private fun EvaPlot(
    gains: List<Float>,
    selected: Int,
    readout: String,
    onSelect: (Int) -> Unit,
    onGain: (Int, Float) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val currentSelect by rememberUpdatedState(onSelect)
    val currentGain by rememberUpdatedState(onGain)
    val description = stringResource(R.string.eq_curve_description)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val axisStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = with(density) { 10.dp.toSp() },
        fontWeight = FontWeight.Bold,
        color = colors.tertiary,
    )
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(168.dp)
            .background(colors.background)
            .semantics {
                contentDescription = description
                stateDescription = readout
            }
            .pointerInput(Unit) {
                detectTapGestures { position ->
                    currentSelect(plotBounds().bandAt(position.x))
                }
            }
            .pointerInput(Unit) {
                var active = 0
                detectDragGestures(
                    onDragStart = { position ->
                        active = plotBounds().bandAt(position.x)
                        currentSelect(active)
                    },
                    onDrag = { change, _ ->
                        currentGain(active, plotBounds().gainAt(change.position.y))
                        change.consume()
                    },
                )
            },
    ) {
        val plot = PlotBounds(size.width, size.height, AxisWidth.toPx(), PlotInset.toPx())
        val mint = colors.secondary
        val amber = colors.tertiary
        val hairline = 0.7.dp.toPx()
        val dashes = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx()))
        val spine = plot.left - 5.dp.toPx()
        drawLine(amber, Offset(spine, plot.top), Offset(spine, plot.bottom), 1.5.dp.toPx())
        for (db in -12..12) {
            val y = plot.y(db.toFloat())
            val major = db % 6 == 0
            val tick = if (major) 5.dp else 2.dp
            drawLine(amber, Offset(spine - tick.toPx(), y), Offset(spine, y), hairline)
            if (major) {
                val text = textMeasurer.measure(if (db > 0) "+$db" else "$db", axisStyle)
                val x = spine - 7.dp.toPx() - text.size.width
                drawText(text, topLeft = Offset(x, y - text.size.height / 2f))
            }
            if (db % 3 == 0) {
                drawLine(
                    mint.copy(alpha = if (major) .5f else .25f),
                    Offset(spine, y),
                    Offset(plot.right, y),
                    hairline,
                    pathEffect = if (db == 0) null else dashes,
                )
            }
        }
        val points = gains.mapIndexed { index, gain -> Offset(plot.x(index), plot.y(gain)) }
        points.forEach { point ->
            drawLine(
                mint.copy(alpha = .45f),
                Offset(point.x, plot.top),
                Offset(point.x, plot.bottom),
                hairline,
            )
            for (db in -12..12 step 6) {
                val y = plot.y(db.toFloat())
                val arm = 2.dp.toPx()
                drawLine(mint, Offset(point.x - arm, y), Offset(point.x + arm, y), hairline)
            }
        }
        val curve = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val area = Path().apply {
            moveTo(plot.left, plot.bottom)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(plot.right, plot.bottom)
            close()
        }
        val fill = Brush.verticalGradient(listOf(amber.copy(alpha = .28f), amber.copy(alpha = .04f)))
        drawPath(area, fill)
        drawLine(amber, Offset(spine, plot.bottom), Offset(plot.right, plot.bottom), 1.5.dp.toPx())
        val active = points[selected]
        drawLine(mint, Offset(active.x, plot.top), Offset(active.x, plot.bottom), 1.5.dp.toPx())
        drawLine(mint, Offset(spine, active.y), Offset(plot.right, active.y), hairline, pathEffect = dashes)
        for (width in listOf(9.dp, 5.dp, 2.dp)) {
            drawPath(
                curve,
                amber.copy(alpha = if (width == 2.dp) 1f else .15f),
                style = Stroke(width.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        points.forEach { drawCircle(amber, 3.dp.toPx(), it) }
        drawCircle(colors.background, 7.dp.toPx(), active)
        drawCircle(mint, 7.dp.toPx(), active, style = Stroke(1.5.dp.toPx()))
        drawCircle(amber, 4.dp.toPx(), active)
    }
}
