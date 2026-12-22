package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DropStatus
import com.example.domain.ElectricalCalculationResult
import com.example.domain.ElectricalEngine
import com.example.domain.ElectricalQuantity
import com.example.domain.ElectricalTool
import com.example.domain.UnitPrefix
import com.example.ui.ZalUiState
import com.example.ui.ZalViewModel
import com.example.ui.components.InstructionCard
import com.example.ui.components.OhmsLawWheel
import com.example.ui.components.quantityColor
import com.example.ui.components.quantityContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ZalTheme

@Composable
fun ElectricalScreen(
    state: ZalUiState,
    viewModel: ZalViewModel,
    onOpenFormulas: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Tool Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ElectricalTool.entries.forEach { tool ->
                    val selected = state.activeTool == tool
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectElectricalTool(tool)
                        },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = tool.symbol,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = tool.shortLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("tool_chip_${tool.name.lowercase()}"),
                    )
                }
            }

            // Live Result Readout Hero Card
            ElectricalResultCard(
                result = state.electricalResult,
                onCopy = {
                    val value = state.electricalResult.numericCopyValue
                    if (value.isNotBlank()) {
                        clipboard.setText(AnnotatedString(value))
                        onNotify("Copied ${state.electricalResult.primaryValue} ${state.electricalResult.primaryUnit}")
                    }
                },
                onSave = {
                    viewModel.saveCurrentElectricalToHistory()
                    onNotify("Saved to calculation history")
                },
                onSendToCalc = {
                    viewModel.sendElectricalResultToNormalCalc()
                },
                onOpenFormulas = onOpenFormulas,
            )

            // Active Tool Panel
            when (state.activeTool) {
                ElectricalTool.OHMS_LAW -> OhmsLawInputPanel(state = state, viewModel = viewModel)
                ElectricalTool.AC_SINGLE -> AcPowerInputPanel(state = state, viewModel = viewModel, isThreePhase = false)
                ElectricalTool.AC_THREE -> AcPowerInputPanel(state = state, viewModel = viewModel, isThreePhase = true)
                ElectricalTool.ENERGY -> EnergyInputPanel(state = state, viewModel = viewModel)
                ElectricalTool.VOLTAGE_DROP -> VoltageDropInputPanel(state = state, viewModel = viewModel)
                ElectricalTool.RESISTORS -> ResistorsInputPanel(state = state, viewModel = viewModel)
            }

            // Clear button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = { viewModel.clearElectricalInputs() },
                    modifier = Modifier.testTag("clear_electrical_inputs"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ClearAll,
                        contentDescription = "Clear inputs",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear Inputs")
                }
            }

            // Collapsible Step-by-Step Instructions Card
            InstructionCard(
                title = "Step-by-Step Guide & Method",
                formulaUsed = state.electricalResult.formulaUsed,
                steps = state.electricalResult.steps,
                instructionEn = state.electricalResult.instructionEn,
                instructionUr = state.electricalResult.instructionUr,
                language = state.guideLanguage,
                expanded = state.showInstructions,
                onToggle = { viewModel.toggleInstructions() },
            )
        }
    }
}

@Composable
private fun ElectricalResultCard(
    result: ElectricalCalculationResult,
    onCopy: () -> Unit,
    onSave: () -> Unit,
    onSendToCalc: () -> Unit,
    onOpenFormulas: () -> Unit,
) {
    val zalColors = ZalTheme.colors
    val accent = quantityColor(result.primaryQuantity)
    val container = quantityContainerColor(result.primaryQuantity)
    val hasValidResult = result.numericCopyValue.isNotBlank() && result.errorMessage == null

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("electrical_result_card"),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            container.copy(alpha = if (zalColors.isDark) 0.92f else 0.72f),
                            MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ),
                )
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${result.primarySymbol}  •  ${result.formulaUsed}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    result.dropStatus?.let { status ->
                        val statusColor = when (status) {
                            DropStatus.OPTIMAL -> zalColors.success
                            DropStatus.WARNING -> zalColors.warning
                            DropStatus.CRITICAL -> zalColors.danger
                        }
                        val statusLabel = when (status) {
                            DropStatus.OPTIMAL -> "SAFE"
                            DropStatus.WARNING -> "HIGH"
                            DropStatus.CRITICAL -> "LIMIT!"
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Big Value Display
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = result.primaryValue,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = if (result.primaryValue.length > 9) 32.sp else 42.sp,
                        ),
                        color = if (result.errorMessage != null) zalColors.danger else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = result.primaryUnit,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                        ),
                        color = accent,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                // Secondary metrics chips
                if (result.secondaryMetrics.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        result.secondaryMetrics.forEach { metric ->
                            val mc = metric.quantity?.let { quantityColor(it) } ?: MaterialTheme.colorScheme.primary
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, mc.copy(alpha = 0.28f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = metric.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${metric.value} ${metric.unit}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = mc,
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onCopy,
                        enabled = hasValidResult,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, zalColors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_electrical_result"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy result", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onSave,
                        enabled = hasValidResult,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, zalColors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_electrical_result"),
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save result", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = if (hasValidResult) onSendToCalc else onOpenFormulas,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("send_to_calc_button"),
                    ) {
                        Icon(
                            if (hasValidResult) Icons.Filled.Calculate else Icons.Filled.MenuBook,
                            contentDescription = "Send to calculator",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (hasValidResult) "To Calc" else "Formulas", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun OhmsLawInputPanel(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val zalColors = ZalTheme.colors
    val validPairs = ElectricalEngine.validPairsFor(state.ohmsTarget)

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Tap Wheel to Choose What to Find",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OhmsLawWheel(
                selectedTarget = state.ohmsTarget,
                onSelectTarget = { viewModel.selectOhmsTarget(it) },
            )

            // Quick pill selector (accessibility & one-tap alternative to wheel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ElectricalQuantity.entries.forEach { q ->
                    val selected = state.ohmsTarget == q
                    val color = quantityColor(q)
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectOhmsTarget(q) },
                        label = {
                            Text(
                                text = q.symbol,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = quantityContainerColor(q),
                            selectedLabelColor = color,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("target_chip_${q.symbol.lowercase()}"),
                    )
                }
            }

            // Known pair selector
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Known Values Pair:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    validPairs.forEach { pair ->
                        val selected = state.ohmsPair == pair
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectOhmsPair(pair) },
                            label = {
                                Text(
                                    text = pair.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_chip_${pair.name.lowercase()}"),
                        )
                    }
                }
            }

            // Input A with SI prefix selector
            ElectricalNumericFieldWithPrefix(
                label = "${state.ohmsPair.first.title} (${state.ohmsPair.first.symbol})",
                value = state.ohmsInputA,
                onValueChange = { viewModel.updateOhmsInputA(it) },
                baseUnit = state.ohmsPair.first.baseUnit,
                selectedPrefix = state.ohmsPrefixA,
                onPrefixChange = { viewModel.updateOhmsPrefixA(it) },
                accentColor = quantityColor(state.ohmsPair.first),
                testTag = "ohms_input_a",
                trailingActionLabel = if (state.ohmsPair.first == ElectricalQuantity.VOLTAGE) "${state.defaultVoltage}V" else null,
                onTrailingAction = if (state.ohmsPair.first == ElectricalQuantity.VOLTAGE) {
                    { viewModel.applyDefaultVoltageToOhms() }
                } else null,
            )

            // Input B with SI prefix selector
            ElectricalNumericFieldWithPrefix(
                label = "${state.ohmsPair.second.title} (${state.ohmsPair.second.symbol})",
                value = state.ohmsInputB,
                onValueChange = { viewModel.updateOhmsInputB(it) },
                baseUnit = state.ohmsPair.second.baseUnit,
                selectedPrefix = state.ohmsPrefixB,
                onPrefixChange = { viewModel.updateOhmsPrefixB(it) },
                accentColor = quantityColor(state.ohmsPair.second),
                testTag = "ohms_input_b",
                trailingActionLabel = if (state.ohmsPair.second == ElectricalQuantity.VOLTAGE) "${state.defaultVoltage}V" else null,
                onTrailingAction = if (state.ohmsPair.second == ElectricalQuantity.VOLTAGE) {
                    { viewModel.applyDefaultVoltageToOhms() }
                } else null,
            )
        }
    }
}

@Composable
fun ElectricalNumericFieldWithPrefix(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    baseUnit: String,
    selectedPrefix: UnitPrefix,
    onPrefixChange: (UnitPrefix) -> Unit,
    accentColor: Color,
    testTag: String,
    trailingActionLabel: String? = null,
    onTrailingAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                modifier = Modifier.weight(1f),
            )
            if (trailingActionLabel != null && onTrailingAction != null) {
                TextButton(
                    onClick = onTrailingAction,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = "Use $trailingActionLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                    )
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            suffix = {
                Text(
                    text = selectedPrefix.labelFor(baseUnit),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = accentColor,
                )
            },
            placeholder = { Text("0.0") },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = ZalTheme.colors.cardBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            UnitPrefix.entries.forEach { prefix ->
                val selected = prefix == selectedPrefix
                FilterChip(
                    selected = selected,
                    onClick = { onPrefixChange(prefix) },
                    label = {
                        Text(
                            text = prefix.labelFor(baseUnit),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun SimpleNumericField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        suffix = {
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accentColor,
            )
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = ZalTheme.colors.cardBorder,
            focusedLabelColor = accentColor,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        ),
        modifier = modifier.testTag(testTag),
    )
}
