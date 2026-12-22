package com.example

import com.example.domain.AcTarget
import com.example.domain.ElectricalEngine
import com.example.domain.ElectricalQuantity
import com.example.domain.LengthUnit
import com.example.domain.MathExpressionEvaluator
import com.example.domain.OhmsPair
import com.example.domain.ResistorMode
import com.example.domain.ThreePhaseConnection
import com.example.domain.UnitPrefix
import com.example.domain.WireMaterial
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZalCalculatorLogicTest {

    @Test
    fun mathEvaluatorHandlesPrecedenceAndOperators() {
        assertEquals(14.0, MathExpressionEvaluator.evaluate("2+3×4")!!, 1e-6)
        assertEquals(20.0, MathExpressionEvaluator.evaluate("(2+3)×4")!!, 1e-6)
        assertEquals(5.0, MathExpressionEvaluator.evaluate("√25")!!, 1e-6)
        assertEquals(2.5, MathExpressionEvaluator.evaluate("10÷4")!!, 1e-6)
        assertEquals(0.25, MathExpressionEvaluator.evaluate("25%")!!, 1e-6)
        assertEquals(16.0, MathExpressionEvaluator.evaluate("2^4")!!, 1e-6)
        assertEquals(6.0, MathExpressionEvaluator.evaluate("2(3)")!!, 1e-6)
    }

    @Test
    fun ohmsLawSolvesPowerVoltageCurrentResistance() {
        // Find Power from 220V and 10A -> 2200W
        val pRes = ElectricalEngine.calculateOhmsLaw(
            target = ElectricalQuantity.POWER,
            pair = OhmsPair.V_I,
            inputA = 220.0,
            prefixA = UnitPrefix.BASE,
            inputB = 10.0,
            prefixB = UnitPrefix.BASE,
            dp = 2,
        )
        assertEquals("2200", pRes.numericCopyValue)

        // Find Resistance from 12V and 500mA -> 24Ω
        val rRes = ElectricalEngine.calculateOhmsLaw(
            target = ElectricalQuantity.RESISTANCE,
            pair = OhmsPair.V_I,
            inputA = 12.0,
            prefixA = UnitPrefix.BASE,
            inputB = 500.0,
            prefixB = UnitPrefix.MILLI,
            dp = 2,
        )
        assertEquals("24", rRes.numericCopyValue)

        // Find Voltage from P=100W and R=4Ω -> 20V
        val vRes = ElectricalEngine.calculateOhmsLaw(
            target = ElectricalQuantity.VOLTAGE,
            pair = OhmsPair.P_R,
            inputA = 100.0,
            prefixA = UnitPrefix.BASE,
            inputB = 4.0,
            prefixB = UnitPrefix.BASE,
            dp = 2,
        )
        assertEquals("20", vRes.numericCopyValue)
    }

    @Test
    fun acSingleAndThreePhaseCalculateCorrectly() {
        val single = ElectricalEngine.calculateAcPower(
            isThreePhase = false,
            connection = ThreePhaseConnection.LINE_TO_LINE,
            target = AcTarget.REAL_POWER,
            voltage = 230.0,
            current = 10.0,
            powerWatts = null,
            powerFactor = 0.85,
            dp = 2,
        )
        assertEquals("1955", single.numericCopyValue)

        val three = ElectricalEngine.calculateAcPower(
            isThreePhase = true,
            connection = ThreePhaseConnection.LINE_TO_LINE,
            target = AcTarget.REAL_POWER,
            voltage = 400.0,
            current = 10.0,
            powerWatts = null,
            powerFactor = 0.85,
            dp = 2,
        )
        assertEquals(5888.97, three.numericCopyValue.toDouble(), 0.5)
    }

    @Test
    fun energyVoltageDropAndResistorsAreAccurate() {
        val energy = ElectricalEngine.calculateEnergy(
            powerValue = 1500.0,
            isKilowatts = false,
            hoursPerDay = 4.0,
            days = 10.0,
            costPerKwh = 0.2,
            dp = 2,
        )
        assertEquals("60", energy.numericCopyValue)

        val vDrop = ElectricalEngine.calculateVoltageDrop(
            isThreePhase = false,
            material = WireMaterial.COPPER,
            length = 25.0,
            lengthUnit = LengthUnit.METERS,
            supplyVoltage = 220.0,
            current = 16.0,
            wireAreaMm2 = 2.5,
            dp = 2,
        )
        assertNotNull(vDrop.dropPercent)
        assertTrue(vDrop.numericCopyValue.toDouble() in 5.4..5.6)

        val series = ElectricalEngine.calculateResistors(ResistorMode.SERIES, listOf(100.0, 220.0, 330.0), 2)
        assertEquals("650", series.numericCopyValue)

        val parallel = ElectricalEngine.calculateResistors(ResistorMode.PARALLEL, listOf(100.0, 100.0), 2)
        assertEquals("50", parallel.numericCopyValue)
    }

    @Test
    fun videoCatalogEightSecondStepsAreValid() {
        val videos = com.example.domain.VideoGuideCatalog.all
        assertTrue(videos.size >= 10)
        videos.forEach { vid ->
            assertEquals(8000, vid.durationMs)
            assertEquals(4, vid.steps.size)
            assertEquals(0, vid.steps.first().startMs)
            assertEquals(8000, vid.steps.last().endMs)
            vid.steps.zipWithNext().forEach { (a, b) ->
                assertEquals(a.endMs, b.startMs)
            }
        }
    }
}
