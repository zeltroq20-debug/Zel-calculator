package com.example.domain

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

object ElectricalEngine {

    private fun fmt(value: Double, dp: Int): String =
        MathExpressionEvaluator.formatResult(value, dp)

    private fun plain(value: Double, dp: Int): String =
        MathExpressionEvaluator.formatPlain(value, dp)

    private fun autoUnit(value: Double, baseUnit: String): Pair<Double, String> {
        val absVal = abs(value)
        return when {
            absVal == 0.0 -> 0.0 to baseUnit
            absVal >= 1_000_000.0 -> (value / 1_000_000.0) to "M$baseUnit"
            absVal >= 1_000.0 -> (value / 1_000.0) to "k$baseUnit"
            absVal < 1.0 && absVal >= 0.001 -> (value * 1_000.0) to "m$baseUnit"
            else -> value to baseUnit
        }
    }

    fun calculateOhmsLaw(
        target: ElectricalQuantity,
        pair: OhmsPair,
        inputA: Double?,
        prefixA: UnitPrefix,
        inputB: Double?,
        prefixB: UnitPrefix,
        dp: Int,
    ): ElectricalCalculationResult {
        if (inputA == null || inputB == null) {
            return ElectricalCalculationResult(
                title = "Find ${target.title} (${target.symbol})",
                primarySymbol = target.symbol,
                primaryValue = "—",
                primaryUnit = target.baseUnit,
                primaryQuantity = target,
                secondaryMetrics = emptyList(),
                formulaUsed = getOhmsFormulaLabel(target, pair),
                steps = listOf("Enter both ${pair.first.title} and ${pair.second.title} values to compute live results."),
                instructionEn = "Select what you want to find (P, V, I, or R) on the wheel above, pick the two known quantities, and enter their values with units.",
                instructionUr = "Upar wheel se jo find karna hai (P, V, I ya R) wo select karen. Phir jo 2 values aapke paas hain unka pair chunen aur unit ke sath values likhen.",
                numericCopyValue = "",
            )
        }

        val valA = inputA * prefixA.factor
        val valB = inputB * prefixB.factor

        if (valA < 0 || valB < 0) {
            return errorResult(target, getOhmsFormulaLabel(target, pair), "Please enter positive values for DC Ohm's Law calculations.")
        }

        val v: Double
        val i: Double
        val r: Double
        val p: Double

        when (pair) {
            OhmsPair.V_I -> {
                v = valA; i = valB
                if (i == 0.0 && target == ElectricalQuantity.RESISTANCE) return errorResult(target, "R = V / I", "Current (I) cannot be zero when dividing.")
                p = v * i
                r = if (i > 0) v / i else 0.0
            }
            OhmsPair.V_R -> {
                v = valA; r = valB
                if (r == 0.0) return errorResult(target, "I = V / R", "Resistance (R) cannot be zero.")
                i = v / r
                p = (v * v) / r
            }
            OhmsPair.I_R -> {
                i = valA; r = valB
                v = i * r
                p = i * i * r
            }
            OhmsPair.P_V -> {
                p = valA; v = valB
                if (v == 0.0) return errorResult(target, "I = P / V", "Voltage (V) cannot be zero.")
                if (p == 0.0 && target == ElectricalQuantity.RESISTANCE) return errorResult(target, "R = V² / P", "Power (P) cannot be zero when finding Resistance.")
                i = p / v
                r = if (p > 0) (v * v) / p else 0.0
            }
            OhmsPair.P_I -> {
                p = valA; i = valB
                if (i == 0.0) return errorResult(target, "V = P / I", "Current (I) cannot be zero.")
                v = p / i
                r = p / (i * i)
            }
            OhmsPair.P_R -> {
                p = valA; r = valB
                if (r == 0.0 && target == ElectricalQuantity.CURRENT) return errorResult(target, "I = √(P / R)", "Resistance (R) cannot be zero.")
                v = sqrt(p * r)
                i = if (r > 0) sqrt(p / r) else 0.0
            }
        }

        val primaryRaw = when (target) {
            ElectricalQuantity.POWER -> p
            ElectricalQuantity.VOLTAGE -> v
            ElectricalQuantity.CURRENT -> i
            ElectricalQuantity.RESISTANCE -> r
        }

        val (scaledVal, scaledUnit) = autoUnit(primaryRaw, target.baseUnit)
        val formula = getOhmsFormulaLabel(target, pair)
        val aLabel = "${fmt(inputA, dp)} ${prefixA.labelFor(pair.first.baseUnit)}"
        val bLabel = "${fmt(inputB, dp)} ${prefixB.labelFor(pair.second.baseUnit)}"

        val steps = buildList {
            add("1. Select formula: $formula")
            add("2. Convert to base SI units: ${pair.first.symbol} = ${fmt(valA, dp)} ${pair.first.baseUnit} (from $aLabel), ${pair.second.symbol} = ${fmt(valB, dp)} ${pair.second.baseUnit} (from $bLabel)")
            add("3. Compute ${target.symbol}: ${fmt(primaryRaw, dp)} ${target.baseUnit}" + if (scaledUnit != target.baseUnit) " (${fmt(scaledVal, dp)} $scaledUnit)" else "")
        }

        val metrics = buildList {
            ElectricalQuantity.entries.forEach { q ->
                if (q != target) {
                    val raw = when (q) {
                        ElectricalQuantity.POWER -> p
                        ElectricalQuantity.VOLTAGE -> v
                        ElectricalQuantity.CURRENT -> i
                        ElectricalQuantity.RESISTANCE -> r
                    }
                    val (sv, su) = autoUnit(raw, q.baseUnit)
                    add(CalculationMetric(q.title, fmt(sv, dp), su, q))
                }
            }
        }

        return ElectricalCalculationResult(
            title = "${target.title} (${target.symbol}) Found",
            primarySymbol = target.symbol,
            primaryValue = fmt(scaledVal, dp),
            primaryUnit = scaledUnit,
            primaryQuantity = target,
            secondaryMetrics = metrics,
            formulaUsed = formula,
            steps = steps,
            instructionEn = "All four DC electrical quantities (Power, Voltage, Current, Resistance) are solved simultaneously from your two known inputs.",
            instructionUr = "Aapki di gayi 2 values se Power (W), Voltage (V), Current (A) aur Resistance (Ω) chaaron ek sath calculate ho chuke hain.",
            numericCopyValue = plain(primaryRaw, dp),
        )
    }

    fun getOhmsFormulaLabel(target: ElectricalQuantity, pair: OhmsPair): String = when (target) {
        ElectricalQuantity.VOLTAGE -> when (pair) {
            OhmsPair.I_R -> "V = I × R"
            OhmsPair.P_I -> "V = P ÷ I"
            OhmsPair.P_R -> "V = √(P × R)"
            else -> "V (Known Input)"
        }
        ElectricalQuantity.CURRENT -> when (pair) {
            OhmsPair.V_R -> "I = V ÷ R"
            OhmsPair.P_V -> "I = P ÷ V"
            OhmsPair.P_R -> "I = √(P ÷ R)"
            else -> "I (Known Input)"
        }
        ElectricalQuantity.RESISTANCE -> when (pair) {
            OhmsPair.V_I -> "R = V ÷ I"
            OhmsPair.P_V -> "R = V² ÷ P"
            OhmsPair.P_I -> "R = P ÷ I²"
            else -> "R (Known Input)"
        }
        ElectricalQuantity.POWER -> when (pair) {
            OhmsPair.V_I -> "P = V × I"
            OhmsPair.V_R -> "P = V² ÷ R"
            OhmsPair.I_R -> "P = I² × R"
            else -> "P (Known Input)"
        }
    }

    fun validPairsFor(target: ElectricalQuantity): List<OhmsPair> =
        OhmsPair.entries.filter { it.first != target && it.second != target }

    fun calculateAcPower(
        isThreePhase: Boolean,
        connection: ThreePhaseConnection,
        target: AcTarget,
        voltage: Double?,
        current: Double?,
        powerWatts: Double?,
        powerFactor: Double?,
        dp: Int,
    ): ElectricalCalculationResult {
        val factor = when {
            !isThreePhase -> 1.0
            connection == ThreePhaseConnection.LINE_TO_LINE -> sqrt(3.0)
            else -> 3.0
        }
        val factorText = when {
            !isThreePhase -> ""
            connection == ThreePhaseConnection.LINE_TO_LINE -> "√3 × "
            else -> "3 × "
        }

        val pf = powerFactor?.coerceIn(0.01, 1.0)
        val primaryQ = when (target) {
            AcTarget.REAL_POWER, AcTarget.APPARENT_POWER, AcTarget.REACTIVE_POWER, AcTarget.POWER_FACTOR -> ElectricalQuantity.POWER
            AcTarget.CURRENT -> ElectricalQuantity.CURRENT
            AcTarget.VOLTAGE -> ElectricalQuantity.VOLTAGE
        }

        val phaseName = if (isThreePhase) "3-Phase AC" else "1-Phase AC"

        return when (target) {
            AcTarget.REAL_POWER, AcTarget.APPARENT_POWER, AcTarget.REACTIVE_POWER -> {
                if (voltage == null || current == null || pf == null || voltage <= 0 || current <= 0) {
                    return pendingAcResult(target, primaryQ, "$phaseName: P = ${factorText}V × I × PF", "Enter Voltage (V), Current (A), and Power Factor (0.01–1.0).")
                }
                val s = factor * voltage * current
                val p = s * pf
                val q = sqrt(max(0.0, s * s - p * p))
                val angleDeg = Math.toDegrees(acos(pf.coerceIn(-1.0, 1.0)))

                val (mainRaw, mainUnit, formula) = when (target) {
                    AcTarget.REAL_POWER -> Triple(p, "W", "P = ${factorText}V × I × cos φ")
                    AcTarget.APPARENT_POWER -> Triple(s, "VA", "S = ${factorText}V × I")
                    else -> Triple(q, "VAR", "Q = √(S² − P²)")
                }
                val (sv, su) = autoUnit(mainRaw, mainUnit)

                ElectricalCalculationResult(
                    title = "$phaseName ${target.label}",
                    primarySymbol = target.symbol,
                    primaryValue = fmt(sv, dp),
                    primaryUnit = su,
                    primaryQuantity = primaryQ,
                    secondaryMetrics = listOf(
                        CalculationMetric("Real (P)", fmt(autoUnit(p, "W").first, dp), autoUnit(p, "W").second, ElectricalQuantity.POWER),
                        CalculationMetric("Apparent (S)", fmt(autoUnit(s, "VA").first, dp), autoUnit(s, "VA").second, ElectricalQuantity.VOLTAGE),
                        CalculationMetric("Reactive (Q)", fmt(autoUnit(q, "VAR").first, dp), autoUnit(q, "VAR").second, ElectricalQuantity.CURRENT),
                        CalculationMetric("Phase Angle", fmt(angleDeg, 1), "°", ElectricalQuantity.RESISTANCE),
                    ),
                    formulaUsed = formula,
                    steps = listOf(
                        "1. Formula: $formula",
                        "2. Apparent Power: S = ${factorText}${fmt(voltage, dp)} × ${fmt(current, dp)} = ${fmt(s, dp)} VA",
                        "3. Real Power: P = ${fmt(s, dp)} × ${fmt(pf, 2)} = ${fmt(p, dp)} W",
                        "4. Reactive Power: Q = √(${fmt(s, dp)}² − ${fmt(p, dp)}²) = ${fmt(q, dp)} VAR (φ = ${fmt(angleDeg, 1)}°)",
                    ),
                    instructionEn = "Power Factor (PF = cos φ) is typically 1.0 for heaters/bulbs, 0.8–0.9 for motors/AC units.",
                    instructionUr = "Power Factor (cos φ) heaters/bulbs ke liye 1.0 aur motors/AC ke liye aam tor par 0.8 se 0.9 hota hai. Real power W mein aur Apparent VA mein milti hai.",
                    numericCopyValue = plain(mainRaw, dp),
                )
            }
            AcTarget.CURRENT -> {
                if (powerWatts == null || voltage == null || pf == null || voltage <= 0 || pf <= 0) {
                    return pendingAcResult(target, primaryQ, "I = P ÷ (${factorText}V × cos φ)", "Enter Real Power (W), Voltage (V), and Power Factor (PF).")
                }
                val i = powerWatts / (factor * voltage * pf)
                val s = factor * voltage * i
                ElectricalCalculationResult(
                    title = "$phaseName Current",
                    primarySymbol = "I",
                    primaryValue = fmt(autoUnit(i, "A").first, dp),
                    primaryUnit = autoUnit(i, "A").second,
                    primaryQuantity = ElectricalQuantity.CURRENT,
                    secondaryMetrics = listOf(
                        CalculationMetric("Apparent (S)", fmt(autoUnit(s, "VA").first, dp), autoUnit(s, "VA").second, ElectricalQuantity.POWER),
                        CalculationMetric("Power (P)", fmt(autoUnit(powerWatts, "W").first, dp), autoUnit(powerWatts, "W").second, ElectricalQuantity.POWER),
                        CalculationMetric("Power Factor", fmt(pf, 2), "cos φ", ElectricalQuantity.RESISTANCE),
                    ),
                    formulaUsed = "I = P ÷ (${factorText}V × cos φ)",
                    steps = listOf(
                        "1. Formula: I = P ÷ (${factorText}V × PF)",
                        "2. Substitute: ${fmt(powerWatts, dp)} ÷ (${factorText}${fmt(voltage, dp)} × ${fmt(pf, 2)})",
                        "3. Current I = ${fmt(i, dp)} A",
                    ),
                    instructionEn = "Use this to size circuit breakers and cables safely for AC appliances or motors.",
                    instructionUr = "AC load, motor ya AC ke liye sahi breaker aur wire size nikalne ke liye is tareeqe se Current (Amps) maloom karen.",
                    numericCopyValue = plain(i, dp),
                )
            }
            AcTarget.VOLTAGE -> {
                if (powerWatts == null || current == null || pf == null || current <= 0 || pf <= 0) {
                    return pendingAcResult(target, primaryQ, "V = P ÷ (${factorText}I × cos φ)", "Enter Real Power (W), Current (A), and Power Factor (PF).")
                }
                val v = powerWatts / (factor * current * pf)
                ElectricalCalculationResult(
                    title = "$phaseName Voltage",
                    primarySymbol = "V",
                    primaryValue = fmt(autoUnit(v, "V").first, dp),
                    primaryUnit = autoUnit(v, "V").second,
                    primaryQuantity = ElectricalQuantity.VOLTAGE,
                    secondaryMetrics = listOf(
                        CalculationMetric("Apparent (S)", fmt(autoUnit(factor * v * current, "VA").first, dp), autoUnit(factor * v * current, "VA").second, ElectricalQuantity.POWER),
                        CalculationMetric("Current (I)", fmt(current, dp), "A", ElectricalQuantity.CURRENT),
                    ),
                    formulaUsed = "V = P ÷ (${factorText}I × cos φ)",
                    steps = listOf(
                        "1. Formula: V = P ÷ (${factorText}I × PF)",
                        "2. Substitute: ${fmt(powerWatts, dp)} ÷ (${factorText}${fmt(current, dp)} × ${fmt(pf, 2)})",
                        "3. Voltage V = ${fmt(v, dp)} V",
                    ),
                    instructionEn = "Calculates required supply voltage for a given power load, current, and power factor.",
                    instructionUr = "Power, Current aur Power Factor se required supply Voltage (V) nikalta hai.",
                    numericCopyValue = plain(v, dp),
                )
            }
            AcTarget.POWER_FACTOR -> {
                if (powerWatts == null || voltage == null || current == null || voltage <= 0 || current <= 0) {
                    return pendingAcResult(target, primaryQ, "PF = P ÷ (${factorText}V × I)", "Enter Real Power (W), Voltage (V), and Current (A).")
                }
                val s = factor * voltage * current
                val computedPf = powerWatts / s
                if (computedPf > 1.001) {
                    return errorResult(ElectricalQuantity.POWER, "cos φ = P ÷ S", "Real power (P) cannot exceed Apparent power (S = ${fmt(s, dp)} VA).")
                }
                val clampedPf = computedPf.coerceIn(0.0, 1.0)
                val angle = Math.toDegrees(acos(clampedPf))
                val q = sqrt(max(0.0, s * s - powerWatts * powerWatts))
                ElectricalCalculationResult(
                    title = "$phaseName Power Factor",
                    primarySymbol = "PF",
                    primaryValue = fmt(clampedPf, 3),
                    primaryUnit = "cos φ",
                    primaryQuantity = ElectricalQuantity.POWER,
                    secondaryMetrics = listOf(
                        CalculationMetric("Apparent (S)", fmt(autoUnit(s, "VA").first, dp), autoUnit(s, "VA").second, ElectricalQuantity.VOLTAGE),
                        CalculationMetric("Reactive (Q)", fmt(autoUnit(q, "VAR").first, dp), autoUnit(q, "VAR").second, ElectricalQuantity.CURRENT),
                        CalculationMetric("Phase Angle", fmt(angle, 1), "°", ElectricalQuantity.RESISTANCE),
                    ),
                    formulaUsed = "cos φ = P ÷ (${factorText}V × I)",
                    steps = listOf(
                        "1. Calculate Apparent Power: S = ${factorText}${fmt(voltage, dp)} × ${fmt(current, dp)} = ${fmt(s, dp)} VA",
                        "2. Power Factor: cos φ = ${fmt(powerWatts, dp)} ÷ ${fmt(s, dp)} = ${fmt(clampedPf, 3)}",
                        "3. Phase angle φ = arccos(${fmt(clampedPf, 3)}) = ${fmt(angle, 1)}°",
                    ),
                    instructionEn = "A Power Factor close to 1.0 means high efficiency. Industrial loads below 0.85 often add capacitor banks.",
                    instructionUr = "Power Factor 1.0 ke jitna qareeb ho utna behtar hota hai. 0.85 se kam ho to efficiency badhane ke liye capacitor lagaya jata hai.",
                    numericCopyValue = plain(clampedPf, 3),
                )
            }
        }
    }

    fun calculateEnergy(
        powerValue: Double?,
        isKilowatts: Boolean,
        hoursPerDay: Double?,
        days: Double?,
        costPerKwh: Double?,
        dp: Int,
    ): ElectricalCalculationResult {
        if (powerValue == null || hoursPerDay == null || days == null || powerValue < 0 || hoursPerDay < 0 || days < 0) {
            return ElectricalCalculationResult(
                title = "Energy & Cost",
                primarySymbol = "E",
                primaryValue = "—",
                primaryUnit = "kWh",
                primaryQuantity = ElectricalQuantity.POWER,
                secondaryMetrics = emptyList(),
                formulaUsed = "E (kWh) = (P × t) ÷ 1000",
                steps = listOf("Enter appliance power, hours per day, and number of days."),
                instructionEn = "Multiply power in kilowatts by total running hours to get electricity units (kWh).",
                instructionUr = "Appliance ki Power (Watts/kW) aur rozana chalne ke ghante likhen. Aapko total bijli ke units (kWh) aur bill ka andaza mil jayega.",
                numericCopyValue = "",
            )
        }
        val kw = if (isKilowatts) powerValue else powerValue / 1000.0
        val dailyKwh = kw * hoursPerDay
        val totalKwh = dailyKwh * days
        val monthlyKwh = dailyKwh * 30.0
        val rate = costPerKwh?.coerceAtLeast(0.0) ?: 0.0
        val totalCost = totalKwh * rate
        val monthlyCost = monthlyKwh * rate

        return ElectricalCalculationResult(
            title = "Total Energy Consumption",
            primarySymbol = "E",
            primaryValue = fmt(totalKwh, dp),
            primaryUnit = "kWh",
            primaryQuantity = ElectricalQuantity.POWER,
            secondaryMetrics = listOf(
                CalculationMetric("Daily", fmt(dailyKwh, 2), "kWh/d", ElectricalQuantity.VOLTAGE),
                CalculationMetric("Est. Cost", fmt(totalCost, 2), "total", ElectricalQuantity.RESISTANCE),
                CalculationMetric("Monthly", fmt(monthlyCost, 2), "30d", ElectricalQuantity.CURRENT),
            ),
            formulaUsed = "E = P(kW) × h/day × days",
            steps = listOf(
                "1. Power in kW: ${fmt(kw, 3)} kW",
                "2. Daily Energy: ${fmt(kw, 3)} × ${fmt(hoursPerDay, 1)} h = ${fmt(dailyKwh, 3)} kWh/day",
                "3. Total (${fmt(days, 0)} days): ${fmt(dailyKwh, 3)} × ${fmt(days, 0)} = ${fmt(totalKwh, dp)} kWh",
                if (rate > 0) "4. Cost: ${fmt(totalKwh, dp)} × ${fmt(rate, 2)} = ${fmt(totalCost, 2)}" else "4. Enter unit rate to estimate electricity bill.",
            ),
            instructionEn = "1 kWh equals 1 electricity meter unit. Typical AC uses 1.5–2.2 kW; LED bulb uses 0.012 kW.",
            instructionUr = "1 kWh ka matlab bijli meter ka 1 Unit hota hai. Rate daal kar apna mahana ya total bill check kar sakte hain.",
            numericCopyValue = plain(totalKwh, dp),
        )
    }

    fun calculateVoltageDrop(
        isThreePhase: Boolean,
        material: WireMaterial,
        length: Double?,
        lengthUnit: LengthUnit,
        supplyVoltage: Double?,
        current: Double?,
        wireAreaMm2: Double?,
        dp: Int,
    ): ElectricalCalculationResult {
        if (length == null || supplyVoltage == null || current == null || wireAreaMm2 == null ||
            length <= 0 || supplyVoltage <= 0 || current <= 0 || wireAreaMm2 <= 0
        ) {
            return ElectricalCalculationResult(
                title = "Cable Voltage Drop",
                primarySymbol = "ΔV",
                primaryValue = "—",
                primaryUnit = "V",
                primaryQuantity = ElectricalQuantity.VOLTAGE,
                secondaryMetrics = emptyList(),
                formulaUsed = if (isThreePhase) "ΔV = √3 × I × ρ × L ÷ A" else "ΔV = 2 × I × ρ × L ÷ A",
                steps = listOf("Enter run length, supply voltage, load current, and conductor size (mm²)."),
                instructionEn = "Keep voltage drop under 3% for branch circuits and under 5% total to avoid overheating and motor wear.",
                instructionUr = "Safe wiring ke liye Voltage Drop 3% se kam hona chahiye (maximum 5%). Copper cable mein Aluminum se kam drop hota hai.",
                numericCopyValue = "",
            )
        }

        val lengthMeters = length * lengthUnit.toMeters
        val mult = if (isThreePhase) sqrt(3.0) else 2.0
        val multLabel = if (isThreePhase) "√3" else "2"
        val rLine = (material.resistivityOhmMm2PerM * lengthMeters) / wireAreaMm2
        val vDrop = mult * current * rLine
        val dropPct = (vDrop / supplyVoltage) * 100.0
        val endVoltage = (supplyVoltage - vDrop).coerceAtLeast(0.0)
        val powerLossW = mult * current * current * rLine
        val status = when {
            dropPct <= 3.0 -> DropStatus.OPTIMAL
            dropPct <= 5.0 -> DropStatus.WARNING
            else -> DropStatus.CRITICAL
        }

        return ElectricalCalculationResult(
            title = "Voltage Drop (${material.label})",
            primarySymbol = "ΔV",
            primaryValue = fmt(vDrop, dp),
            primaryUnit = "V",
            primaryQuantity = ElectricalQuantity.VOLTAGE,
            secondaryMetrics = listOf(
                CalculationMetric("Drop %", fmt(dropPct, 2), "%", when (status) {
                    DropStatus.OPTIMAL -> ElectricalQuantity.RESISTANCE
                    DropStatus.WARNING -> ElectricalQuantity.POWER
                    DropStatus.CRITICAL -> ElectricalQuantity.CURRENT
                }),
                CalculationMetric("End Voltage", fmt(endVoltage, 1), "V", ElectricalQuantity.VOLTAGE),
                CalculationMetric("Heat Loss", fmt(powerLossW, 1), "W", ElectricalQuantity.POWER),
            ),
            formulaUsed = "ΔV = $multLabel × I × (ρ × L ÷ A)",
            steps = listOf(
                "1. One-way cable resistance: R = (${material.resistivityOhmMm2PerM} × ${fmt(lengthMeters, 1)} m) ÷ $wireAreaMm2 mm² = ${fmt(rLine, 4)} Ω",
                "2. Voltage drop: ΔV = $multLabel × ${fmt(current, dp)} A × ${fmt(rLine, 4)} Ω = ${fmt(vDrop, dp)} V",
                "3. Percentage: (${fmt(vDrop, dp)} ÷ ${fmt(supplyVoltage, dp)}) × 100 = ${fmt(dropPct, 2)}%",
                "4. Voltage at load: ${fmt(endVoltage, 1)} V • Cable power loss: ${fmt(powerLossW, 1)} W",
            ),
            instructionEn = when (status) {
                DropStatus.OPTIMAL -> "Within recommended 3% limit. Conductor size is safe for this run."
                DropStatus.WARNING -> "Between 3% and 5%. Acceptable for feeders, consider stepping up wire size."
                DropStatus.CRITICAL -> "Exceeds 5%! Increase conductor cross-section (mm²) to prevent overheating."
            },
            instructionUr = when (status) {
                DropStatus.OPTIMAL -> "Voltage drop 3% se kam hai — yeh cable size is distance aur load ke liye bilkul safe hai."
                DropStatus.WARNING -> "Voltage drop 3%–5% ke darmiyan hai. Behtar hai ek size moti wire istemal karen."
                DropStatus.CRITICAL -> "Warning! Drop 5% se zyada hai. Moti cable (zyada mm²) istemal karen taake wire garam na ho."
            },
            numericCopyValue = plain(vDrop, dp),
            dropStatus = status,
            dropPercent = dropPct,
        )
    }

    fun calculateResistors(
        mode: ResistorMode,
        valuesOhms: List<Double>,
        dp: Int,
    ): ElectricalCalculationResult {
        val valid = valuesOhms.filter { it > 0.0 }
        if (valid.isEmpty()) {
            return ElectricalCalculationResult(
                title = "${mode.label} Resistors",
                primarySymbol = "Req",
                primaryValue = "—",
                primaryUnit = "Ω",
                primaryQuantity = ElectricalQuantity.RESISTANCE,
                secondaryMetrics = emptyList(),
                formulaUsed = if (mode == ResistorMode.SERIES) "Rₜ = R₁ + R₂ + … + Rₙ" else "1/Rₜ = 1/R₁ + 1/R₂ + …",
                steps = listOf("Enter one or more positive resistor values in Ohms (Ω)."),
                instructionEn = "Series adds resistance directly. Parallel lowers total resistance below the smallest branch.",
                instructionUr = "Series mein saari resistors seedhi jama hoti hain. Parallel mein total resistance sab se choti resistor se bhi kam ho jati hai.",
                numericCopyValue = "",
            )
        }

        val req = if (mode == ResistorMode.SERIES) {
            valid.sum()
        } else {
            1.0 / valid.sumOf { 1.0 / it }
        }
        val (sv, su) = autoUnit(req, "Ω")

        val steps = if (mode == ResistorMode.SERIES) {
            listOf(
                "1. Series Formula: Rₜ = R₁ + R₂ + … + Rₙ",
                "2. Substitute: ${valid.joinToString(" + ") { "${fmt(it, 2)} Ω" }}",
                "3. Total Resistance: ${fmt(req, dp)} Ω",
            )
        } else {
            val invSum = valid.sumOf { 1.0 / it }
            listOf(
                "1. Parallel Formula: 1/Rₜ = 1/R₁ + 1/R₂ + …",
                "2. Conductance sum: ${valid.joinToString(" + ") { "1/${fmt(it, 2)}" }} = ${fmt(invSum, 5)} S",
                "3. Invert: Rₜ = 1 ÷ ${fmt(invSum, 5)} = ${fmt(req, dp)} Ω",
            )
        }

        return ElectricalCalculationResult(
            title = "${mode.label} Equivalent Resistance",
            primarySymbol = "Rₜ",
            primaryValue = fmt(sv, dp),
            primaryUnit = su,
            primaryQuantity = ElectricalQuantity.RESISTANCE,
            secondaryMetrics = listOf(
                CalculationMetric("Count", valid.size.toString(), "resistors", ElectricalQuantity.VOLTAGE),
                CalculationMetric("Smallest", fmt(autoUnit(valid.min(), "Ω").first, 2), autoUnit(valid.min(), "Ω").second, ElectricalQuantity.RESISTANCE),
                CalculationMetric("Largest", fmt(autoUnit(valid.max(), "Ω").first, 2), autoUnit(valid.max(), "Ω").second, ElectricalQuantity.POWER),
            ),
            formulaUsed = if (mode == ResistorMode.SERIES) "Rₜ = R₁ + R₂ + …" else "1/Rₜ = Σ(1/Rᵢ)",
            steps = steps,
            instructionEn = if (mode == ResistorMode.SERIES) {
                "Current stays the same through all series resistors while voltage divides across each one."
            } else {
                "Voltage stays the same across all parallel branches while current divides."
            },
            instructionUr = if (mode == ResistorMode.SERIES) {
                "Series circuit mein Current (A) har resistor mein ek jaisa rehta hai aur Voltage taqseem ho jata hai."
            } else {
                "Parallel circuit mein Voltage (V) har branch mein same rehta hai aur Current taqseem ho jata hai."
            },
            numericCopyValue = plain(req, dp),
        )
    }

    private fun pendingAcResult(
        target: AcTarget,
        q: ElectricalQuantity,
        formula: String,
        hint: String,
    ) = ElectricalCalculationResult(
        title = "AC ${target.label}",
        primarySymbol = target.symbol,
        primaryValue = "—",
        primaryUnit = target.unit,
        primaryQuantity = q,
        secondaryMetrics = emptyList(),
        formulaUsed = formula,
        steps = listOf(hint),
        instructionEn = hint,
        instructionUr = "Neechay di gayi required values likhen aur result foran dekhen.",
        numericCopyValue = "",
    )

    private fun errorResult(
        target: ElectricalQuantity,
        formula: String,
        message: String,
    ) = ElectricalCalculationResult(
        title = target.title,
        primarySymbol = target.symbol,
        primaryValue = "Error",
        primaryUnit = target.baseUnit,
        primaryQuantity = target,
        secondaryMetrics = emptyList(),
        formulaUsed = formula,
        steps = listOf(message),
        instructionEn = message,
        instructionUr = message,
        numericCopyValue = "",
        errorMessage = message,
    )
}
