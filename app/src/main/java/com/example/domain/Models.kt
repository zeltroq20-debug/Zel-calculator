package com.example.domain

enum class AppTab {
    ELECTRICAL,
    NORMAL,
}

enum class HubTab {
    FORMULAS,
    VIDEOS,
    SETTINGS,
}

enum class ThemeMode(val label: String) {
    DARK("Dark Meter"),
    LIGHT("Light Blueprint"),
    SYSTEM("System"),
}

enum class GuideLanguage(val label: String) {
    ENGLISH("English"),
    ROMAN_URDU("Roman Urdu"),
}

enum class ElectricalTool(
    val shortLabel: String,
    val fullTitle: String,
    val symbol: String,
) {
    OHMS_LAW("Ohm's Law", "Ohm's Law & DC Power", "Ω"),
    AC_SINGLE("AC 1Ø", "AC Single-Phase Power", "1~"),
    AC_THREE("AC 3Ø", "AC Three-Phase Power", "3~"),
    ENERGY("Energy", "Energy & Electricity Cost", "kWh"),
    VOLTAGE_DROP("V-Drop", "Cable Voltage Drop", "ΔV"),
    RESISTORS("Resistors", "Series & Parallel Resistors", "Req"),
}

enum class ElectricalQuantity(
    val symbol: String,
    val title: String,
    val baseUnit: String,
) {
    POWER("P", "Power", "W"),
    VOLTAGE("V", "Voltage", "V"),
    CURRENT("I", "Current", "A"),
    RESISTANCE("R", "Resistance", "Ω"),
}

enum class UnitPrefix(val prefix: String, val factor: Double) {
    MILLI("m", 0.001),
    BASE("", 1.0),
    KILO("k", 1_000.0),
    MEGA("M", 1_000_000.0);

    fun labelFor(baseUnit: String): String = "$prefix$baseUnit"
}

enum class OhmsPair(
    val first: ElectricalQuantity,
    val second: ElectricalQuantity,
    val label: String,
) {
    V_I(ElectricalQuantity.VOLTAGE, ElectricalQuantity.CURRENT, "V & I"),
    V_R(ElectricalQuantity.VOLTAGE, ElectricalQuantity.RESISTANCE, "V & R"),
    I_R(ElectricalQuantity.CURRENT, ElectricalQuantity.RESISTANCE, "I & R"),
    P_V(ElectricalQuantity.POWER, ElectricalQuantity.VOLTAGE, "P & V"),
    P_I(ElectricalQuantity.POWER, ElectricalQuantity.CURRENT, "P & I"),
    P_R(ElectricalQuantity.POWER, ElectricalQuantity.RESISTANCE, "P & R"),
}

enum class AcTarget(val symbol: String, val label: String, val unit: String) {
    REAL_POWER("P", "Real Power", "W"),
    CURRENT("I", "Current", "A"),
    VOLTAGE("V", "Voltage", "V"),
    APPARENT_POWER("S", "Apparent Power", "VA"),
    REACTIVE_POWER("Q", "Reactive Power", "VAR"),
    POWER_FACTOR("PF", "Power Factor", "cos φ"),
}

enum class ThreePhaseConnection(val label: String) {
    LINE_TO_LINE("Line-to-Line (√3)"),
    LINE_TO_NEUTRAL("Line-to-Neutral (3×)"),
}

enum class WireMaterial(val label: String, val resistivityOhmMm2PerM: Double) {
    COPPER("Copper (Cu)", 0.0172),
    ALUMINUM("Aluminum (Al)", 0.0282),
}

enum class LengthUnit(val label: String, val toMeters: Double) {
    METERS("m", 1.0),
    FEET("ft", 0.3048),
}

enum class ResistorMode(val label: String) {
    SERIES("Series"),
    PARALLEL("Parallel"),
}

enum class DropStatus {
    OPTIMAL,
    WARNING,
    CRITICAL,
}

data class CalculationMetric(
    val label: String,
    val value: String,
    val unit: String,
    val quantity: ElectricalQuantity? = null,
)

data class ElectricalCalculationResult(
    val title: String,
    val primarySymbol: String,
    val primaryValue: String,
    val primaryUnit: String,
    val primaryQuantity: ElectricalQuantity,
    val secondaryMetrics: List<CalculationMetric>,
    val formulaUsed: String,
    val steps: List<String>,
    val instructionEn: String,
    val instructionUr: String,
    val numericCopyValue: String,
    val dropStatus: DropStatus? = null,
    val dropPercent: Double? = null,
    val errorMessage: String? = null,
)

enum class HistorySource(val badge: String) {
    ELECTRICAL("ELEC"),
    NORMAL("CALC"),
}

data class HistoryEntry(
    val id: Long,
    val source: HistorySource,
    val title: String,
    val expression: String,
    val result: String,
    val numericValue: String,
    val timestamp: String,
)

enum class FormulaCategory(val label: String) {
    ALL("All"),
    OHMS_LAW("Ohm's Law"),
    DC_POWER("DC Power"),
    AC_SINGLE("AC 1-Phase"),
    AC_THREE("AC 3-Phase"),
    ENERGY("Energy"),
    RESISTORS("Resistors"),
    VOLTAGE_DROP("Voltage Drop"),
    REACTANCE("C & L / AC"),
    EFFICIENCY("Motor & Eff."),
}

data class FormulaEntry(
    val id: String,
    val category: FormulaCategory,
    val title: String,
    val mainFormula: String,
    val variants: List<String>,
    val variables: String,
    val instructionEn: String,
    val instructionUr: String,
    val example: String,
    val accentQuantity: ElectricalQuantity,
    val linkedTool: ElectricalTool? = null,
    val linkedOhmsTarget: ElectricalQuantity? = null,
)
