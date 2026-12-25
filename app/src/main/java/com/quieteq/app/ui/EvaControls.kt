package com.quieteq.app.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
internal fun EqSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (!LocalEva.current) {
        Switch(checked, onCheckedChange, modifier, enabled = enabled)
        return
    }

    val colors = MaterialTheme.colorScheme
    val accent = if (checked) colors.secondary else colors.primary
    val ink = if (enabled) accent else colors.onSurface.copy(alpha = 0.38f)
    val travel by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(120, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)),
        label = "Switch thumb",
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(44.dp, 22.dp)) {
            drawRect(colors.background)
            if (checked) drawRect(ink.copy(alpha = ink.alpha * 0.22f))
            val stroke = 1.5.dp.toPx()
            drawRect(
                color = ink,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke),
            )
            val fraction = if (layoutDirection == LayoutDirection.Rtl) 1f - travel else travel
            val thumb = 16.dp.toPx()
            val inset = (size.height - thumb) / 2
            drawRect(
                color = ink,
                topLeft = Offset(inset + fraction * (size.width - thumb - 2 * inset), inset),
                size = Size(thumb, thumb),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EqSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
) {
    if (!LocalEva.current) {
        Slider(value, onValueChange, modifier, enabled, valueRange = valueRange)
        return
    }

    val colors = MaterialTheme.colorScheme
    val ink = if (enabled) colors.primary else colors.onSurface.copy(alpha = 0.38f)
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        thumb = {
            Box(
                Modifier
                    .size(11.dp, 18.dp)
                    .background(if (enabled) colors.onSurface else colors.surface)
                    .border(2.dp, ink),
            )
        },
        track = { state ->
            Canvas(Modifier.fillMaxWidth().height(5.dp)) {
                val span = valueRange.endInclusive - valueRange.start
                val fraction = if (span > 0f) (state.value - valueRange.start) / span else 0f
                val width = size.width * fraction.coerceIn(0f, 1f)
                val start = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                drawRect(ink.copy(alpha = ink.alpha * 0.24f))
                if (enabled && width > 0f) {
                    for (radius in 6 downTo 2 step 2) {
                        val spread = radius.dp.toPx()
                        drawRect(
                            color = ink.copy(alpha = 0.08f),
                            topLeft = Offset(start - spread, -spread),
                            size = Size(width + 2 * spread, size.height + 2 * spread),
                        )
                    }
                }
                drawRect(ink, Offset(start, 0f), Size(width, size.height))
            }
        },
    )
}
