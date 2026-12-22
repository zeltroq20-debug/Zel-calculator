package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ElectricalQuantity
import com.example.domain.GuideLanguage
import com.example.domain.HistoryEntry
import com.example.domain.HistorySource
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ZalTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun quantityColor(quantity: ElectricalQuantity): Color {
    val c = ZalTheme.colors
    return when (quantity) {
        ElectricalQuantity.POWER -> c.power
        ElectricalQuantity.VOLTAGE -> c.voltage
        ElectricalQuantity.CURRENT -> c.current
        ElectricalQuantity.RESISTANCE -> c.resistance
    }
}

@Composable
fun quantityContainerColor(quantity: ElectricalQuantity): Color {
    val c = ZalTheme.colors
    return when (quantity) {
        ElectricalQuantity.POWER -> c.powerContainer
        ElectricalQuantity.VOLTAGE -> c.voltageContainer
        ElectricalQuantity.CURRENT -> c.currentContainer
        ElectricalQuantity.RESISTANCE -> c.resistanceContainer
    }
}

@Composable
fun ZalTopBar(
    subtitle: String,
    historyCount: Int,
    onOpenHistory: () -> Unit,
    onOpenFormulas: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = zalColors.powerContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, zalColors.power.copy(alpha = 0.45f)),
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = "ZEL Calculator logo",
                    tint = zalColors.power,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onOpenFormulas,
            modifier = Modifier.testTag("top_formulas_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = "Open electrical formulas",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }

        IconButton(
            onClick = onOpenHistory,
            modifier = Modifier.testTag("history_button"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = "Calculation history",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(23.dp),
                )
                if (historyCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(zalColors.power),
                    )
                }
            }
        }
    }
}

/**
 * Edge-docked Side Plugin Dock containing both:
 * 1) Formulas plugin button (f(x)) -> opens Hub on Formulas tab
 * 2) Videos plugin button (▶ 8s) -> opens Hub on 8-second Video Guides folder
 */
@Composable
fun SidePluginDock(
    onOpenFormulas: () -> Unit,
    onOpenVideos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            onClick = onOpenFormulas,
            color = zalColors.pluginBg,
            contentColor = zalColors.pluginContent,
            shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
            border = BorderStroke(1.dp, zalColors.pluginContent.copy(alpha = 0.22f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .shadow(8.dp, RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                .testTag("side_plugin_button"),
        ) {
            Column(
                modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Extension,
                    contentDescription = stringResource(R.string.plugin_button_cd),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "f(x)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                )
            }
        }

        Surface(
            onClick = onOpenVideos,
            color = zalColors.voltage,
            contentColor = if (zalColors.isDark) Color(0xFF06101B) else Color.White,
            shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .shadow(8.dp, RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                .testTag("side_video_plugin_button"),
        ) {
            Column(
                modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = stringResource(R.string.video_plugin_cd),
                    modifier = Modifier.size(21.dp),
                )
                Text(
                    text = "8s",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                )
            }
        }
    }
}

/**
 * Interactive Ohm's Law & DC Power wheel drawn with Canvas.
 * Tap any quadrant (P, V, I, R) to select what you want to solve for.
 */
@Composable
fun OhmsLawWheel(
    selectedTarget: ElectricalQuantity,
    onSelectTarget: (ElectricalQuantity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    val outline = MaterialTheme.colorScheme.surface
    val centerBg = MaterialTheme.colorScheme.surfaceVariant
    val centerText = MaterialTheme.colorScheme.onSurface

    // Order clockwise starting top-right: P (amber), V (cyan), I (coral), R (emerald)
    val quadrants = listOf(
        Triple(ElectricalQuantity.POWER, -90f, zalColors.power),
        Triple(ElectricalQuantity.VOLTAGE, 0f, zalColors.voltage),
        Triple(ElectricalQuantity.CURRENT, 90f, zalColors.current),
        Triple(ElectricalQuantity.RESISTANCE, 180f, zalColors.resistance),
    )

    Box(
        modifier = modifier
            .size(196.dp)
            .testTag("ohms_law_wheel"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = tap.x - cx
                        val dy = tap.y - cy
                        val dist = hypot(dx, dy)
                        val minDim = minOf(size.width, size.height).toFloat()
                        if (dist > minDim * 0.16f && dist < minDim * 0.52f) {
                            var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            if (deg < 0f) deg += 360f
                            val tapped = when {
                                deg >= 270f || deg < 0f -> ElectricalQuantity.POWER
                                deg < 90f -> ElectricalQuantity.VOLTAGE
                                deg < 180f -> ElectricalQuantity.CURRENT
                                else -> ElectricalQuantity.RESISTANCE
                            }
                            onSelectTarget(tapped)
                        }
                    }
                },
        ) {
            val diameter = size.minDimension - 16f
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            quadrants.forEach { (qty, startAngle, color) ->
                val isSelected = qty == selectedTarget
                val fill = if (isSelected) color else color.copy(alpha = if (zalColors.isDark) 0.24f else 0.18f)
                drawArc(
                    color = fill,
                    startAngle = startAngle + 3f,
                    sweepAngle = 84f,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize,
                )
                if (isSelected) {
                    drawArc(
                        color = color,
                        startAngle = startAngle + 3f,
                        sweepAngle = 84f,
                        useCenter = false,
                        topLeft = Offset(topLeft.x - 4f, topLeft.y - 4f),
                        size = Size(arcSize.width + 8f, arcSize.height + 8f),
                        style = Stroke(width = 5f),
                    )
                }
            }

            // Inner hub ring
            val hubRadius = diameter * 0.26f
            drawCircle(
                color = outline,
                radius = hubRadius + 5f,
            )
            drawCircle(
                color = centerBg,
                radius = hubRadius,
            )
            drawCircle(
                color = zalColors.cardBorder,
                radius = hubRadius,
                style = Stroke(width = 2f),
            )
        }

        // Quadrant symbol labels overlaid precisely at each arc midpoint
        val labelRadius = 64.dp
        quadrants.forEach { (qty, startAngle, color) ->
            val midRad = ((startAngle + 45f) * PI / 180.0)
            val dx = (cos(midRad) * labelRadius.value).dp
            val dy = (sin(midRad) * labelRadius.value).dp
            val isSelected = qty == selectedTarget
            val selectedLabelColor = if (zalColors.isDark) Color(0xFF0A0F1A) else Color.White
            Box(
                modifier = Modifier.offset(x = dx, y = dy),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = qty.symbol,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        ),
                        color = if (isSelected) selectedLabelColor else color,
                    )
                    Text(
                        text = qty.baseUnit,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isSelected) selectedLabelColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Center Hub Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FIND",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = selectedTarget.symbol,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = quantityColor(selectedTarget),
            )
            Text(
                text = selectedTarget.title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = centerText.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
fun InstructionCard(
    title: String,
    formulaUsed: String,
    steps: List<String>,
    instructionEn: String,
    instructionUr: String,
    language: GuideLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("instructions_toggle"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "How to calculate instructions",
                    tint = zalColors.voltage,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = zalColors.voltageContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = if (language == GuideLanguage.ROMAN_URDU) "UR" else "EN",
                        style = MaterialTheme.typography.labelSmall,
                        color = zalColors.voltage,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse instructions" else "Expand instructions",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(color = zalColors.cardBorder.copy(alpha = 0.6f))
                    Surface(
                        color = zalColors.subtleSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, zalColors.voltage.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = formulaUsed,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = zalColors.voltage,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    Text(
                        text = if (language == GuideLanguage.ROMAN_URDU) instructionUr else instructionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        steps.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
    history: List<HistoryEntry>,
    onDismiss: () -> Unit,
    onSelectEntry: (HistoryEntry) -> Unit,
    onClearAll: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zalColors = ZalTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Calculation History",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("clear_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear history",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (history.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = "No calculations saved yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Press '=' in Calculator or 'Save' in Electrical mode to record results here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(history, key = { it.id }) { entry ->
                        val isElec = entry.source == HistorySource.ELECTRICAL
                        val badgeColor = if (isElec) zalColors.power else zalColors.voltage
                        val badgeBg = if (isElec) zalColors.powerContainer else zalColors.voltageContainer
                        Surface(
                            onClick = { onSelectEntry(entry) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, zalColors.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_item_${entry.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = entry.source.badge,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = entry.timestamp,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.expression,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "= ${entry.result}",
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = badgeColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
