package ru.utweldpro.calc

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.utweldpro.geometry.WeldGeometryCalculator
import ru.utweldpro.geometry.WeldInput
import kotlin.math.abs

class UltrasonicCalculatorTest {
    @Test fun thirtyMmAndSixtyDegrees() {
        val r = WeldGeometryCalculator.calculate(WeldInput(30.0, 60.0, 60.0, 2.0, 1.0, 50.0))
        assertEquals(51.9615, r.firstSkipMm, 0.01)
        assertEquals(103.9230, r.fullSkipMm, 0.01)
        assertEquals(60.0, r.firstLegPathMm, 0.001)
        assertEquals(120.0, r.fullSkipPathMm, 0.001)
        assertEquals(35.3731, r.theoreticalTopGrooveWidthMm!!, 0.01)
    }

    @Test(expected = IllegalArgumentException::class) fun rejectsInvalidAngle() {
        WeldGeometryCalculator.calculate(WeldInput(30.0, 90.0, 60.0))
    }
}
