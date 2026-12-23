package com.example

import com.example.engine.MathEvaluator
import com.example.engine.StatsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DotCalcEngineTest {

    @Test
    fun basicArithmeticWorks() {
        val r1 = MathEvaluator.evaluate("2+3×4") as MathEvaluator.EvalResult.Success
        assertEquals(14.0, r1.value, 1e-9)
        assertEquals("14", r1.formatted)

        val r2 = MathEvaluator.evaluate("(10+5)÷3") as MathEvaluator.EvalResult.Success
        assertEquals(5.0, r2.value, 1e-9)

        val r3 = MathEvaluator.evaluate("200×15%") as MathEvaluator.EvalResult.Success
        assertEquals(30.0, r3.value, 1e-9)
    }

    @Test
    fun scientificFunctionsAndExpWork() {
        val sinRes = MathEvaluator.evaluate("sin(30)", isDegree = true) as MathEvaluator.EvalResult.Success
        assertEquals(0.5, sinRes.value, 1e-9)

        val implicitMul = MathEvaluator.evaluate("2sin(30)", isDegree = true) as MathEvaluator.EvalResult.Success
        assertEquals(1.0, implicitMul.value, 1e-9)

        val expRes = MathEvaluator.evaluate("exp(1)") as MathEvaluator.EvalResult.Success
        assertEquals(Math.E, expRes.value, 1e-9)

        val exp2 = MathEvaluator.evaluate("2exp(0)") as MathEvaluator.EvalResult.Success
        assertEquals(2.0, exp2.value, 1e-9)

        val factRes = MathEvaluator.evaluate("5!") as MathEvaluator.EvalResult.Success
        assertEquals(120.0, factRes.value, 1e-9)

        val sqrtRes = MathEvaluator.evaluate("√(81)+2^3") as MathEvaluator.EvalResult.Success
        assertEquals(17.0, sqrtRes.value, 1e-9)
    }

    @Test
    fun divisionByZeroReturnsError() {
        val err = MathEvaluator.evaluate("10÷0")
        assertTrue(err is MathEvaluator.EvalResult.Error)
    }

    @Test
    fun statsEngineComputesMetricsAccurately() {
        val res = StatsEngine.compute(listOf(10.0, 20.0, 20.0, 30.0, 40.0))
        assertNotNull(res)
        assertEquals(5, res!!.count)
        assertEquals(24.0, res.mean, 1e-9)
        assertEquals(20.0, res.median, 1e-9)
        assertEquals("20", res.modeLabel)
        assertEquals(30.0, res.range, 1e-9)
        assertEquals(120.0, res.sum, 1e-9)
    }

    @Test
    fun unitConverterComputesSiAndImperialAccurately() {
        val mi = com.example.engine.UnitConverterEngine.findById("mi")
        val km = com.example.engine.UnitConverterEngine.findById("km")
        assertEquals(1.609344, com.example.engine.UnitConverterEngine.convert(1.0, mi, km), 1e-6)

        val kg = com.example.engine.UnitConverterEngine.findById("kg")
        val lb = com.example.engine.UnitConverterEngine.findById("lb")
        assertEquals(2.20462262, com.example.engine.UnitConverterEngine.convert(1.0, kg, lb), 1e-5)

        val gal = com.example.engine.UnitConverterEngine.findById("gal")
        val liter = com.example.engine.UnitConverterEngine.findById("l")
        assertEquals(3.785411784, com.example.engine.UnitConverterEngine.convert(1.0, gal, liter), 1e-6)

        val c = com.example.engine.UnitConverterEngine.findById("c")
        val f = com.example.engine.UnitConverterEngine.findById("f")
        val k = com.example.engine.UnitConverterEngine.findById("k")
        assertEquals(32.0, com.example.engine.UnitConverterEngine.convert(0.0, c, f), 1e-6)
        assertEquals(212.0, com.example.engine.UnitConverterEngine.convert(100.0, c, f), 1e-6)
        assertEquals(-40.0, com.example.engine.UnitConverterEngine.convert(-40.0, c, f), 1e-6)
        assertEquals(273.15, com.example.engine.UnitConverterEngine.convert(0.0, c, k), 1e-6)
    }
}
