package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GuideLanguage
import com.example.domain.MathExpressionEvaluator
import com.example.ui.ZalUiState
import com.example.ui.ZalViewModel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ZalTheme

@Composable
fun NormalCalculatorScreen(
    state: ZalUiState,
    viewModel: ZalViewModel,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    fun buzz() {
        if (state.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Quick guide toggle bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, zalColors.cardBorder),
                onClick = { viewModel.toggleCalcGuide() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_guide_toggle"),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Calculator instructions",
                            tint = zalColors.voltage,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.showCalcGuide) "Hide Quick Instructions" else "How to Use Calculator",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        state.calcMemory?.let { mem ->
                            Surface(
                                color = zalColors.powerContainer,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "M: ${MathExpressionEvaluator.formatResult(mem, 2)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = zalColors.power,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = state.showCalcGuide,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Text(
                            text = if (state.guideLanguage == GuideLanguage.ROMAN_URDU) {
                                "Normal hisaab ke sath brackets ( ), percentage %, square (x²), square root (√x), inverse (1/x) aur Memory (M+, MR, MC) bhi maujood hain. Result copy ya history se dobara load kar sakte hain."
                            } else {
                                "Supports PEMDAS precedence, smart brackets ( ), %, power (x²), square root (√x), reciprocal (1/x), π, and memory registers (M+, MR, MC). Tap the side f(x) plugin button anytime for electrical formulas."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            // Readout Display Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, zalColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("calc_display_card"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (state.calcJustEvaluated) "RESULT" else "EXPRESSION",
                            style = MaterialTheme.typography.labelSmall,
                            color = zalColors.voltage,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (state.calcExpression.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(state.calcExpression))
                                    onNotify("Copied ${state.calcExpression}")
                                },
                                modifier = Modifier.testTag("calc_copy_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy display value",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                    ) {
                        val displayLen = state.calcExpression.length
                        val fontSize = when {
                            displayLen > 20 -> 26.sp
                            displayLen > 14 -> 32.sp
                            displayLen > 10 -> 38.sp
                            else -> 46.sp
                        }
                        Text(
                            text = state.calcExpression.ifEmpty { "0" },
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = fontSize,
                                lineHeight = fontSize * 1.15f,
                            ),
                            color = if (state.calcExpression.isEmpty()) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_expression_text"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.calcPreview.isNotBlank()) "= ${state.calcPreview}" else " ",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            color = if (state.calcPreview == "Invalid expression") {
                                zalColors.danger
                            } else {
                                zalColors.power
                            },
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_preview_text"),
                        )
                    }
                }
            }

            // Compact Scientific & Memory Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val sciItems = listOf(
                    "√x" to { buzz(); viewModel.onCalcUnaryFunction("sqrt") },
                    "x²" to { buzz(); viewModel.onCalcUnaryFunction("square") },
                    "1/x" to { buzz(); viewModel.onCalcUnaryFunction("reciprocal") },
                    "π" to { buzz(); viewModel.onCalcToken("π") },
                    "xʸ" to { buzz(); viewModel.onCalcToken("^") },
                    "M+" to { buzz(); viewModel.onCalcMemoryAdd(); onNotify("Added to memory") },
                    "MR" to { buzz(); viewModel.onCalcMemoryRecall() },
                    "MC" to { buzz(); viewModel.onCalcMemoryClear(); onNotify("Memory cleared") },
                )
                sciItems.forEach { (label, action) ->
                    Surface(
                        onClick = action,
                        shape = RoundedCornerShape(12.dp),
                        color = zalColors.subtleSurface,
                        border = BorderStroke(1.dp, zalColors.cardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sci_key_$label"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Keypad Grid (5 rows x 4 columns)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CalcRow {
                    CalcKey("AC", zalColors.currentContainer, zalColors.current, Modifier.weight(1f), "key_ac") {
                        buzz(); viewModel.onCalcClear()
                    }
                    CalcKey("( )", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_paren") {
                        buzz(); viewModel.onCalcParentheses()
                    }
                    CalcKey("%", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_percent") {
                        buzz(); viewModel.onCalcToken("%")
                    }
                    CalcKey("÷", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_div", bold = true) {
                        buzz(); viewModel.onCalcToken("÷")
                    }
                }
                CalcRow {
                    CalcKey("7", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_7") { buzz(); viewModel.onCalcToken("7") }
                    CalcKey("8", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_8") { buzz(); viewModel.onCalcToken("8") }
                    CalcKey("9", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_9") { buzz(); viewModel.onCalcToken("9") }
                    CalcKey("×", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_mul", bold = true) { buzz(); viewModel.onCalcToken("×") }
                }
                CalcRow {
                    CalcKey("4", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_4") { buzz(); viewModel.onCalcToken("4") }
                    CalcKey("5", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_5") { buzz(); viewModel.onCalcToken("5") }
                    CalcKey("6", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_6") { buzz(); viewModel.onCalcToken("6") }
                    CalcKey("−", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_sub", bold = true) { buzz(); viewModel.onCalcToken("−") }
                }
                CalcRow {
                    CalcKey("1", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_1") { buzz(); viewModel.onCalcToken("1") }
                    CalcKey("2", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_2") { buzz(); viewModel.onCalcToken("2") }
                    CalcKey("3", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_3") { buzz(); viewModel.onCalcToken("3") }
                    CalcKey("+", zalColors.keyOperatorSurface, zalColors.voltage, Modifier.weight(1f), "key_add", bold = true) { buzz(); viewModel.onCalcToken("+") }
                }
                CalcRow {
                    CalcKey("±", zalColors.keySurface, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f), "key_sign") { buzz(); viewModel.onCalcToggleSign() }
                    CalcKey("0", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_0") { buzz(); viewModel.onCalcToken("0") }
                    CalcKey(".", zalColors.keySurface, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), "key_dot") { buzz(); viewModel.onCalcToken(".") }
                    Surface(
                        onClick = { buzz(); viewModel.onCalcBackspace() },
                        shape = RoundedCornerShape(18.dp),
                        color = zalColors.keySurface,
                        border = BorderStroke(1.dp, zalColors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("key_backspace"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Backspace",
                                tint = zalColors.current,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                // Full-width Equals Action Row
                Surface(
                    onClick = { buzz(); viewModel.onCalcEquals() },
                    shape = RoundedCornerShape(18.dp),
                    color = zalColors.power,
                    contentColor = if (zalColors.isDark) Color(0xFF0A0F1A) else Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("key_equals"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "=   CALCULATE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun CalcKey(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    bold: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, ZalTheme.colors.cardBorder.copy(alpha = 0.7f)),
        modifier = modifier
            .height(58.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
                    fontSize = if (label.length > 2) 18.sp else 23.sp,
                ),
                color = contentColor,
            )
        }
    }
}
