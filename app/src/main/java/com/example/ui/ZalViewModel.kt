package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.AcTarget
import com.example.domain.AppTab
import com.example.domain.ElectricalCalculationResult
import com.example.domain.ElectricalEngine
import com.example.domain.ElectricalQuantity
import com.example.domain.ElectricalTool
import com.example.domain.FormulaCategory
import com.example.domain.FormulaEntry
import com.example.domain.GuideLanguage
import com.example.domain.HistoryEntry
import com.example.domain.HistorySource
import com.example.domain.HubTab
import com.example.domain.LengthUnit
import com.example.domain.MathExpressionEvaluator
import com.example.domain.OhmsPair
import com.example.domain.ResistorMode
import com.example.domain.ThemeMode
import com.example.domain.ThreePhaseConnection
import com.example.domain.UnitPrefix
import com.example.domain.VideoCategory
import com.example.domain.VideoGuideCatalog
import com.example.domain.VideoTutorial
import com.example.domain.WireMaterial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ZalUiState(
    // Navigation & Overlay
    val activeTab: AppTab = AppTab.ELECTRICAL,
    val isHubOpen: Boolean = false,
    val hubTab: HubTab = HubTab.FORMULAS,
    val isHistorySheetOpen: Boolean = false,
    val showInstructions: Boolean = true,

    // Settings
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val guideLanguage: GuideLanguage = GuideLanguage.ENGLISH,
    val decimalPlaces: Int = 2,
    val defaultVoltage: String = "220",
    val hapticsEnabled: Boolean = true,

    // Formulas & Videos Filters
    val formulaQuery: String = "",
    val formulaCategory: FormulaCategory = FormulaCategory.ALL,
    val videoCategory: VideoCategory = VideoCategory.ALL,
    val activeVideoId: String = VideoGuideCatalog.all.first().id,

    // Electrical Tool
    val activeTool: ElectricalTool = ElectricalTool.OHMS_LAW,

    // Ohm's Law inputs
    val ohmsTarget: ElectricalQuantity = ElectricalQuantity.POWER,
    val ohmsPair: OhmsPair = OhmsPair.V_I,
    val ohmsInputA: String = "220",
    val ohmsPrefixA: UnitPrefix = UnitPrefix.BASE,
    val ohmsInputB: String = "10",
    val ohmsPrefixB: UnitPrefix = UnitPrefix.BASE,

    // AC 1-Phase & 3-Phase inputs
    val acTarget: AcTarget = AcTarget.REAL_POWER,
    val acThreePhaseConnection: ThreePhaseConnection = ThreePhaseConnection.LINE_TO_LINE,
    val acVoltage: String = "220",
    val acCurrent: String = "10",
    val acPowerWatts: String = "2000",
    val acPowerFactor: String = "0.85",

    // Energy & Cost inputs
    val energyPower: String = "1500",
    val energyIsKilowatts: Boolean = false,
    val energyHoursPerDay: String = "6",
    val energyDays: String = "30",
    val energyRate: String = "0.18",

    // Voltage Drop inputs
    val dropThreePhase: Boolean = false,
    val dropMaterial: WireMaterial = WireMaterial.COPPER,
    val dropLength: String = "25",
    val dropLengthUnit: LengthUnit = LengthUnit.METERS,
    val dropVoltage: String = "220",
    val dropCurrent: String = "16",
    val dropWireSizeMm2: String = "2.5",

    // Resistors inputs
    val resistorMode: ResistorMode = ResistorMode.SERIES,
    val resistorValues: List<String> = listOf("100", "220", "330"),

    // Live Electrical Result
    val electricalResult: ElectricalCalculationResult = ElectricalEngine.calculateOhmsLaw(
        target = ElectricalQuantity.POWER,
        pair = OhmsPair.V_I,
        inputA = 220.0,
        prefixA = UnitPrefix.BASE,
        inputB = 10.0,
        prefixB = UnitPrefix.BASE,
        dp = 2,
    ),

    // Normal Calculator
    val calcExpression: String = "",
    val calcPreview: String = "",
    val calcJustEvaluated: Boolean = false,
    val calcMemory: Double? = null,
    val showCalcGuide: Boolean = false,

    // Shared Calculation History
    val history: List<HistoryEntry> = emptyList(),
)

class ZalViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ZalUiState())
    val uiState: StateFlow<ZalUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    init {
        recomputeElectrical()
    }

    // Navigation & overlays
    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, isHubOpen = false) }
    }

    fun openHub(tab: HubTab = HubTab.FORMULAS) {
        _uiState.update { it.copy(isHubOpen = true, hubTab = tab) }
    }

    fun closeHub() {
        _uiState.update { it.copy(isHubOpen = false) }
    }

    fun selectHubTab(tab: HubTab) {
        _uiState.update { it.copy(hubTab = tab) }
    }

    fun setHistorySheetOpen(open: Boolean) {
        _uiState.update { it.copy(isHistorySheetOpen = open) }
    }

    fun toggleInstructions() {
        _uiState.update { it.copy(showInstructions = !it.showInstructions) }
    }

    fun toggleCalcGuide() {
        _uiState.update { it.copy(showCalcGuide = !it.showCalcGuide) }
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setGuideLanguage(lang: GuideLanguage) {
        _uiState.update { it.copy(guideLanguage = lang) }
    }

    fun setDecimalPlaces(dp: Int) {
        _uiState.update { it.copy(decimalPlaces = dp.coerceIn(1, 6)) }
        recomputeElectrical()
        updateCalcPreview()
    }

    fun setDefaultVoltage(voltage: String) {
        _uiState.update { state ->
            state.copy(
                defaultVoltage = voltage,
                acVoltage = voltage,
                dropVoltage = voltage,
            )
        }
        recomputeElectrical()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    // Formulas filter & launch
    fun setFormulaQuery(query: String) {
        _uiState.update { it.copy(formulaQuery = query) }
    }

    fun setFormulaCategory(category: FormulaCategory) {
        _uiState.update { it.copy(formulaCategory = category) }
    }

    // Video Guides Folder & Launch
    fun setVideoCategory(category: VideoCategory) {
        _uiState.update { it.copy(videoCategory = category) }
    }

    fun selectVideo(videoId: String) {
        _uiState.update { it.copy(activeVideoId = videoId) }
    }

    fun openVideoForCurrentTool() {
        val state = _uiState.value
        val targetId = if (state.activeTab == AppTab.NORMAL) {
            "vid_normal_calc"
        } else {
            when (state.activeTool) {
                ElectricalTool.OHMS_LAW -> when (state.ohmsTarget) {
                    ElectricalQuantity.POWER -> "vid_power"
                    ElectricalQuantity.VOLTAGE -> "vid_voltage"
                    ElectricalQuantity.CURRENT -> "vid_current"
                    ElectricalQuantity.RESISTANCE -> "vid_resistance"
                }
                ElectricalTool.AC_SINGLE -> "vid_ac_single"
                ElectricalTool.AC_THREE -> "vid_ac_three"
                ElectricalTool.ENERGY -> "vid_energy"
                ElectricalTool.VOLTAGE_DROP -> "vid_vdrop"
                ElectricalTool.RESISTORS -> "vid_resistors"
            }
        }
        _uiState.update {
            it.copy(
                activeVideoId = targetId,
                videoCategory = VideoCategory.ALL,
                isHubOpen = true,
                hubTab = HubTab.VIDEOS,
            )
        }
    }

    fun launchVideoInCalculator(video: VideoTutorial) {
        if (video.openNormalCalc) {
            _uiState.update { it.copy(activeTab = AppTab.NORMAL, isHubOpen = false) }
            return
        }
        val tool = video.linkedTool
        if (tool == null) {
            _uiState.update { it.copy(hubTab = HubTab.FORMULAS) }
            return
        }
        _uiState.update { state ->
            val target = video.linkedOhmsTarget ?: state.ohmsTarget
            val pair = if (state.ohmsPair.first == target || state.ohmsPair.second == target) {
                ElectricalEngine.validPairsFor(target).first()
            } else {
                state.ohmsPair
            }
            state.copy(
                activeTab = AppTab.ELECTRICAL,
                activeTool = tool,
                ohmsTarget = target,
                ohmsPair = pair,
                isHubOpen = false,
            )
        }
        recomputeElectrical()
    }

    fun launchFormulaInCalculator(formula: FormulaEntry) {
        val tool = formula.linkedTool ?: return
        _uiState.update { state ->
            val target = formula.linkedOhmsTarget ?: state.ohmsTarget
            val pair = if (state.ohmsPair.first == target || state.ohmsPair.second == target) {
                ElectricalEngine.validPairsFor(target).first()
            } else {
                state.ohmsPair
            }
            state.copy(
                activeTab = AppTab.ELECTRICAL,
                activeTool = tool,
                ohmsTarget = target,
                ohmsPair = pair,
                isHubOpen = false,
            )
        }
        recomputeElectrical()
    }

    // Electrical tool selectors
    fun selectElectricalTool(tool: ElectricalTool) {
        _uiState.update { state ->
            val defaultV = if (tool == ElectricalTool.AC_THREE && state.acVoltage == "220") {
                "400"
            } else if (tool == ElectricalTool.AC_SINGLE && state.acVoltage == "400") {
                state.defaultVoltage
            } else {
                state.acVoltage
            }
            state.copy(activeTool = tool, acVoltage = defaultV)
        }
        recomputeElectrical()
    }

    // Ohm's Law handlers
    fun selectOhmsTarget(target: ElectricalQuantity) {
        _uiState.update { state ->
            val validPairs = ElectricalEngine.validPairsFor(target)
            val newPair = if (state.ohmsPair in validPairs) state.ohmsPair else validPairs.first()
            state.copy(ohmsTarget = target, ohmsPair = newPair)
        }
        recomputeElectrical()
    }

    fun selectOhmsPair(pair: OhmsPair) {
        _uiState.update { it.copy(ohmsPair = pair) }
        recomputeElectrical()
    }

    fun updateOhmsInputA(value: String) {
        _uiState.update { it.copy(ohmsInputA = sanitizeNumericInput(value)) }
        recomputeElectrical()
    }

    fun updateOhmsInputB(value: String) {
        _uiState.update { it.copy(ohmsInputB = sanitizeNumericInput(value)) }
        recomputeElectrical()
    }

    fun updateOhmsPrefixA(prefix: UnitPrefix) {
        _uiState.update { it.copy(ohmsPrefixA = prefix) }
        recomputeElectrical()
    }

    fun updateOhmsPrefixB(prefix: UnitPrefix) {
        _uiState.update { it.copy(ohmsPrefixB = prefix) }
        recomputeElectrical()
    }

    fun applyDefaultVoltageToOhms() {
        _uiState.update { state ->
            when {
                state.ohmsPair.first == ElectricalQuantity.VOLTAGE ->
                    state.copy(ohmsInputA = state.defaultVoltage, ohmsPrefixA = UnitPrefix.BASE)
                state.ohmsPair.second == ElectricalQuantity.VOLTAGE ->
                    state.copy(ohmsInputB = state.defaultVoltage, ohmsPrefixB = UnitPrefix.BASE)
                else -> state
            }
        }
        recomputeElectrical()
    }

    // AC handlers
    fun selectAcTarget(target: AcTarget) {
        _uiState.update { it.copy(acTarget = target) }
        recomputeElectrical()
    }

    fun selectThreePhaseConnection(connection: ThreePhaseConnection) {
        _uiState.update { it.copy(acThreePhaseConnection = connection) }
        recomputeElectrical()
    }

    fun updateAcVoltage(v: String) {
        _uiState.update { it.copy(acVoltage = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun updateAcCurrent(i: String) {
        _uiState.update { it.copy(acCurrent = sanitizeNumericInput(i)) }
        recomputeElectrical()
    }

    fun updateAcPower(p: String) {
        _uiState.update { it.copy(acPowerWatts = sanitizeNumericInput(p)) }
        recomputeElectrical()
    }

    fun updateAcPowerFactor(pf: String) {
        _uiState.update { it.copy(acPowerFactor = sanitizeNumericInput(pf)) }
        recomputeElectrical()
    }

    // Energy handlers
    fun updateEnergyPower(v: String) {
        _uiState.update { it.copy(energyPower = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun setEnergyUnitKw(isKw: Boolean) {
        _uiState.update { it.copy(energyIsKilowatts = isKw) }
        recomputeElectrical()
    }

    fun updateEnergyHours(v: String) {
        _uiState.update { it.copy(energyHoursPerDay = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun updateEnergyDays(v: String) {
        _uiState.update { it.copy(energyDays = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun updateEnergyRate(v: String) {
        _uiState.update { it.copy(energyRate = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    // Voltage drop handlers
    fun setDropThreePhase(threePhase: Boolean) {
        _uiState.update { it.copy(dropThreePhase = threePhase) }
        recomputeElectrical()
    }

    fun setDropMaterial(material: WireMaterial) {
        _uiState.update { it.copy(dropMaterial = material) }
        recomputeElectrical()
    }

    fun updateDropLength(v: String) {
        _uiState.update { it.copy(dropLength = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun setDropLengthUnit(unit: LengthUnit) {
        _uiState.update { it.copy(dropLengthUnit = unit) }
        recomputeElectrical()
    }

    fun updateDropVoltage(v: String) {
        _uiState.update { it.copy(dropVoltage = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun updateDropCurrent(v: String) {
        _uiState.update { it.copy(dropCurrent = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    fun updateDropWireSize(v: String) {
        _uiState.update { it.copy(dropWireSizeMm2 = sanitizeNumericInput(v)) }
        recomputeElectrical()
    }

    // Resistor handlers
    fun setResistorMode(mode: ResistorMode) {
        _uiState.update { it.copy(resistorMode = mode) }
        recomputeElectrical()
    }

    fun updateResistorValue(index: Int, value: String) {
        _uiState.update { state ->
            val updated = state.resistorValues.toMutableList()
            if (index in updated.indices) {
                updated[index] = sanitizeNumericInput(value)
            }
            state.copy(resistorValues = updated)
        }
        recomputeElectrical()
    }

    fun addResistor() {
        _uiState.update { state ->
            if (state.resistorValues.size >= 8) state
            else state.copy(resistorValues = state.resistorValues + "100")
        }
        recomputeElectrical()
    }

    fun removeResistor(index: Int) {
        _uiState.update { state ->
            if (state.resistorValues.size <= 1) state
            else {
                val updated = state.resistorValues.toMutableList()
                if (index in updated.indices) updated.removeAt(index)
                state.copy(resistorValues = updated)
            }
        }
        recomputeElectrical()
    }

    fun saveCurrentElectricalToHistory() {
        val state = _uiState.value
        val res = state.electricalResult
        if (res.numericCopyValue.isBlank() || res.errorMessage != null) return
        appendHistory(
            source = HistorySource.ELECTRICAL,
            title = res.title,
            expression = res.formulaUsed,
            result = "${res.primaryValue} ${res.primaryUnit}",
            numericValue = res.numericCopyValue,
        )
    }

    fun sendElectricalResultToNormalCalc() {
        val num = _uiState.value.electricalResult.numericCopyValue
        if (num.isBlank()) return
        _uiState.update {
            it.copy(
                activeTab = AppTab.NORMAL,
                calcExpression = num,
                calcPreview = "",
                calcJustEvaluated = false,
            )
        }
        updateCalcPreview()
    }

    fun clearElectricalInputs() {
        _uiState.update { state ->
            when (state.activeTool) {
                ElectricalTool.OHMS_LAW -> state.copy(ohmsInputA = "", ohmsInputB = "")
                ElectricalTool.AC_SINGLE, ElectricalTool.AC_THREE -> state.copy(acCurrent = "", acPowerWatts = "")
                ElectricalTool.ENERGY -> state.copy(energyPower = "", energyHoursPerDay = "", energyDays = "30")
                ElectricalTool.VOLTAGE_DROP -> state.copy(dropLength = "", dropCurrent = "")
                ElectricalTool.RESISTORS -> state.copy(resistorValues = listOf("", ""))
            }
        }
        recomputeElectrical()
    }

    // Normal calculator actions
    fun onCalcToken(token: String) {
        _uiState.update { state ->
            var expr = state.calcExpression
            val justDone = state.calcJustEvaluated
            val isOperator = token in listOf("+", "−", "×", "÷", "^")

            if (justDone) {
                expr = if (isOperator) {
                    if (expr == "Error") "0" else expr
                } else {
                    ""
                }
            }

            // Avoid duplicate trailing operators
            if (isOperator && expr.isNotEmpty() && expr.last().toString() in listOf("+", "−", "×", "÷", "^")) {
                expr = expr.dropLast(1)
            } else if (isOperator && expr.isEmpty()) {
                expr = "0"
            }

            // Avoid multiple dots in current number segment
            if (token == ".") {
                val segment = expr.takeLastWhile { it.isDigit() || it == '.' }
                if (segment.contains('.')) return@update state
                if (segment.isEmpty()) expr += "0"
            }

            state.copy(
                calcExpression = expr + token,
                calcJustEvaluated = false,
            )
        }
        updateCalcPreview()
    }

    fun onCalcParentheses() {
        _uiState.update { state ->
            val expr = if (state.calcJustEvaluated) "" else state.calcExpression
            val open = expr.count { it == '(' }
            val close = expr.count { it == ')' }
            val last = expr.lastOrNull()
            val canClose = open > close && last != null && (last.isDigit() || last == ')' || last == '%' || last == 'π')
            state.copy(
                calcExpression = expr + if (canClose) ")" else "(",
                calcJustEvaluated = false,
            )
        }
        updateCalcPreview()
    }

    fun onCalcToggleSign() {
        _uiState.update { state ->
            val expr = state.calcExpression
            if (expr.isBlank() || expr == "Error") return@update state.copy(calcExpression = "−", calcJustEvaluated = false)
            val newExpr = if (expr.startsWith("−(") && expr.endsWith(")")) {
                expr.removePrefix("−(").removeSuffix(")")
            } else if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' }) {
                "−$expr"
            } else {
                "−($expr)"
            }
            state.copy(calcExpression = newExpr, calcJustEvaluated = false)
        }
        updateCalcPreview()
    }

    fun onCalcUnaryFunction(op: String) {
        val current = _uiState.value
        val value = MathExpressionEvaluator.evaluate(current.calcExpression) ?: return
        val dp = current.decimalPlaces
        val (exprLabel, computed) = when (op) {
            "square" -> "(${current.calcExpression})²" to (value * value)
            "sqrt" -> if (value < 0) return else "√(${current.calcExpression})" to kotlin.math.sqrt(value)
            "reciprocal" -> if (value == 0.0) return else "1÷(${current.calcExpression})" to (1.0 / value)
            else -> return
        }
        val formatted = MathExpressionEvaluator.formatPlain(computed, dp)
        val displayResult = MathExpressionEvaluator.formatResult(computed, dp)
        appendHistory(
            source = HistorySource.NORMAL,
            title = "Scientific",
            expression = exprLabel,
            result = displayResult,
            numericValue = formatted,
        )
        _uiState.update {
            it.copy(
                calcExpression = formatted,
                calcPreview = "",
                calcJustEvaluated = true,
            )
        }
    }

    fun onCalcBackspace() {
        _uiState.update { state ->
            if (state.calcJustEvaluated || state.calcExpression == "Error") {
                state.copy(calcExpression = "", calcPreview = "", calcJustEvaluated = false)
            } else {
                state.copy(calcExpression = state.calcExpression.dropLast(1))
            }
        }
        updateCalcPreview()
    }

    fun onCalcClear() {
        _uiState.update {
            it.copy(calcExpression = "", calcPreview = "", calcJustEvaluated = false)
        }
    }

    fun onCalcEquals() {
        val state = _uiState.value
        val expr = state.calcExpression
        if (expr.isBlank() || expr == "Error") return
        val value = MathExpressionEvaluator.evaluate(expr)
        if (value == null) {
            _uiState.update { it.copy(calcPreview = "Invalid expression") }
            return
        }
        val display = MathExpressionEvaluator.formatResult(value, state.decimalPlaces)
        val plain = MathExpressionEvaluator.formatPlain(value, state.decimalPlaces.coerceAtLeast(4))
        appendHistory(
            source = HistorySource.NORMAL,
            title = "Calculation",
            expression = expr,
            result = display,
            numericValue = plain,
        )
        _uiState.update {
            it.copy(
                calcExpression = plain,
                calcPreview = "",
                calcJustEvaluated = true,
            )
        }
    }

    fun onCalcMemoryAdd() {
        val valNow = MathExpressionEvaluator.evaluate(_uiState.value.calcExpression) ?: return
        _uiState.update { it.copy(calcMemory = (it.calcMemory ?: 0.0) + valNow) }
    }

    fun onCalcMemoryRecall() {
        val mem = _uiState.value.calcMemory ?: return
        val memStr = MathExpressionEvaluator.formatPlain(mem, _uiState.value.decimalPlaces)
        _uiState.update { state ->
            val base = if (state.calcJustEvaluated) "" else state.calcExpression
            state.copy(calcExpression = base + memStr, calcJustEvaluated = false)
        }
        updateCalcPreview()
    }

    fun onCalcMemoryClear() {
        _uiState.update { it.copy(calcMemory = null) }
    }

    fun restoreFromHistory(entry: HistoryEntry) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.NORMAL,
                calcExpression = entry.numericValue,
                calcPreview = "",
                calcJustEvaluated = false,
                isHistorySheetOpen = false,
            )
        }
        updateCalcPreview()
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun updateCalcPreview() {
        val state = _uiState.value
        val expr = state.calcExpression
        if (expr.isBlank() || state.calcJustEvaluated) {
            _uiState.update { it.copy(calcPreview = "") }
            return
        }
        val evaluated = MathExpressionEvaluator.evaluate(expr)
        val preview = if (evaluated != null) {
            val formatted = MathExpressionEvaluator.formatResult(evaluated, state.decimalPlaces)
            val cleanExpr = expr.replace(",", "")
            if (formatted.replace(",", "") == cleanExpr) "" else formatted
        } else {
            ""
        }
        _uiState.update { it.copy(calcPreview = preview) }
    }

    private fun recomputeElectrical() {
        val s = _uiState.value
        val dp = s.decimalPlaces
        val result = when (s.activeTool) {
            ElectricalTool.OHMS_LAW -> ElectricalEngine.calculateOhmsLaw(
                target = s.ohmsTarget,
                pair = s.ohmsPair,
                inputA = s.ohmsInputA.toDoubleOrNull(),
                prefixA = s.ohmsPrefixA,
                inputB = s.ohmsInputB.toDoubleOrNull(),
                prefixB = s.ohmsPrefixB,
                dp = dp,
            )
            ElectricalTool.AC_SINGLE -> ElectricalEngine.calculateAcPower(
                isThreePhase = false,
                connection = ThreePhaseConnection.LINE_TO_LINE,
                target = s.acTarget,
                voltage = s.acVoltage.toDoubleOrNull(),
                current = s.acCurrent.toDoubleOrNull(),
                powerWatts = s.acPowerWatts.toDoubleOrNull(),
                powerFactor = s.acPowerFactor.toDoubleOrNull(),
                dp = dp,
            )
            ElectricalTool.AC_THREE -> ElectricalEngine.calculateAcPower(
                isThreePhase = true,
                connection = s.acThreePhaseConnection,
                target = s.acTarget,
                voltage = s.acVoltage.toDoubleOrNull(),
                current = s.acCurrent.toDoubleOrNull(),
                powerWatts = s.acPowerWatts.toDoubleOrNull(),
                powerFactor = s.acPowerFactor.toDoubleOrNull(),
                dp = dp,
            )
            ElectricalTool.ENERGY -> ElectricalEngine.calculateEnergy(
                powerValue = s.energyPower.toDoubleOrNull(),
                isKilowatts = s.energyIsKilowatts,
                hoursPerDay = s.energyHoursPerDay.toDoubleOrNull(),
                days = s.energyDays.toDoubleOrNull(),
                costPerKwh = s.energyRate.toDoubleOrNull(),
                dp = dp,
            )
            ElectricalTool.VOLTAGE_DROP -> ElectricalEngine.calculateVoltageDrop(
                isThreePhase = s.dropThreePhase,
                material = s.dropMaterial,
                length = s.dropLength.toDoubleOrNull(),
                lengthUnit = s.dropLengthUnit,
                supplyVoltage = s.dropVoltage.toDoubleOrNull(),
                current = s.dropCurrent.toDoubleOrNull(),
                wireAreaMm2 = s.dropWireSizeMm2.toDoubleOrNull(),
                dp = dp,
            )
            ElectricalTool.RESISTORS -> ElectricalEngine.calculateResistors(
                mode = s.resistorMode,
                valuesOhms = s.resistorValues.mapNotNull { it.toDoubleOrNull() },
                dp = dp,
            )
        }
        _uiState.update { it.copy(electricalResult = result) }
    }

    private fun appendHistory(
        source: HistorySource,
        title: String,
        expression: String,
        result: String,
        numericValue: String,
    ) {
        val entry = HistoryEntry(
            id = nextHistoryId++,
            source = source,
            title = title,
            expression = expression,
            result = result,
            numericValue = numericValue,
            timestamp = timeFormatter.format(Date()),
        )
        _uiState.update { state ->
            state.copy(history = (listOf(entry) + state.history).take(60))
        }
    }

    private fun sanitizeNumericInput(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == '.' }
        val dotIndex = filtered.indexOf('.')
        return if (dotIndex >= 0) {
            filtered.substring(0, dotIndex + 1) + filtered.substring(dotIndex + 1).replace(".", "")
        } else {
            filtered
        }
    }
}
