package com.quieteq.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.quieteq.app.R

@Composable
private fun Stripes(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        clipRect {
            var x = 0f
            while (x < size.width) {
                drawLine(color, Offset(x, size.height), Offset(x + size.height, 0f), 5.dp.toPx())
                x += 14.dp.toPx()
            }
        }
    }
}

@Composable
internal fun EvaHeader(page: Int, title: String, action: @Composable () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // Fixed Japanese insignia accompanies the localized page title.
            Text(
                stringResource(when (page) {
                    0 -> R.string.eva_sound
                    1 -> R.string.eva_profiles
                    else -> R.string.eva_settings
                }),
                Modifier.clearAndSetSemantics {},
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black, fontSize = 17.sp,
                color = colors.error, letterSpacing = 1.sp,
            )
            Spacer(Modifier.width(10.dp))
            Stripes(colors.primary, Modifier.weight(1f).height(9.dp))
            Text(
                "EVA / 0${page + 1}", Modifier.padding(start = 10.dp),
                style = MaterialTheme.typography.labelSmall, color = colors.primary,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
            )
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.uppercase(locale),
                Modifier.clearAndSetSemantics { text = AnnotatedString(title) },
                style = MaterialTheme.typography.displaySmall, color = colors.onSurface,
                letterSpacing = 1.sp,
            )
            action()
        }
    }
}

@Composable
internal fun EvaNavigation(page: Int, labels: List<Int>, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface) {
        Row(Modifier.navigationBarsPadding().fillMaxWidth().selectableGroup().height(64.dp)) {
            labels.forEachIndexed { index, id ->
                val selected = index == page
                val ink = if (selected) colors.onPrimary else colors.primary
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .background(if (selected) colors.primary else colors.surface)
                        .border(0.5.dp, colors.primary.copy(alpha = .65f))
                        .selectable(selected, role = Role.Tab) { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (LocalDensity.current.fontScale <= 1.4f) {
                        Text("0${index + 1}", Modifier.clearAndSetSemantics {}, color = ink, style = MaterialTheme.typography.labelSmall)
                    }
                    val label = stringResource(id)
                    BasicText(
                        label.uppercase(LocalConfiguration.current.locales[0]),
                        Modifier.padding(horizontal = 4.dp).clearAndSetSemantics { text = AnnotatedString(label) },
                        style = MaterialTheme.typography.titleMedium.copy(color = ink, lineHeight = 1.15.em),
                        autoSize = TextAutoSize.StepBased(7.sp, 16.sp, 1.sp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun EvaLabel(label: String, ink: Color, modifier: Modifier = Modifier) {
    Text(
        label.uppercase(LocalConfiguration.current.locales[0]),
        modifier.clearAndSetSemantics { text = AnnotatedString(label) },
        color = ink, style = MaterialTheme.typography.titleMedium, letterSpacing = 1.sp,
    )
}

@Composable
internal fun EvaPanel(content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(), color = colors.surface,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = .55f)),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable
internal fun EvaSectionTitle(title: String, detail: String?) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        Modifier.fillMaxWidth().background(colors.surfaceVariant).padding(vertical = 2.dp),
        itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(5.dp, 16.dp).background(colors.primary))
            EvaLabel(title, colors.primary, Modifier.padding(horizontal = 8.dp))
        }
        if (detail != null) {
            Text(detail, color = colors.secondary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun EqOutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    if (LocalEva.current) {
        OutlinedButton(
            onClick = onClick, modifier = modifier, shape = RectangleShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), content = content,
        )
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, content = content)
    }
}

@Composable
internal fun EvaPresetCurve(gains: List<Float>) {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.size(72.dp, 28.dp).background(colors.background)) {
        val mid = size.height / 2
        drawLine(colors.secondary.copy(alpha = .5f), Offset(0f, mid), Offset(size.width, mid), 1.dp.toPx())
        val step = size.width / gains.size
        gains.forEachIndexed { i, gain ->
            val x = (i + .5f) * step
            val y = mid - gain * mid / 8f
            drawLine(colors.primary, Offset(x, mid), Offset(x, y), step * .6f)
            drawLine(colors.secondary, Offset(x - step * .3f, y), Offset(x + step * .3f, y), 1.5.dp.toPx())
        }
    }
}
