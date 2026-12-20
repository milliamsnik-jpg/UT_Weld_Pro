package ru.utweldpro.calc

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class UltrasonicResult(
    val firstSkip: Double,
    val fullSkip: Double,
    val firstSoundPath: Double,
    val fullSoundPath: Double
)

object UltrasonicCalculator {
    fun calculate(thickness: Double, angleDegrees: Double): UltrasonicResult {
        require(thickness > 0.0) { "Толщина должна быть больше нуля" }
        require(angleDegrees > 0.0 && angleDegrees < 90.0) {
            "Угол должен быть в диапазоне от 0 до 90 градусов"
        }
        val a = Math.toRadians(angleDegrees)
        return UltrasonicResult(
            firstSkip = thickness * tan(a),
            fullSkip = 2.0 * thickness * tan(a),
            firstSoundPath = thickness / cos(a),
            fullSoundPath = 2.0 * thickness / cos(a)
        )
    }

    fun depth(soundPath: Double, angleDegrees: Double): Double =
        soundPath * cos(Math.toRadians(angleDegrees))

    fun horizontalPosition(soundPath: Double, angleDegrees: Double): Double =
        soundPath * sin(Math.toRadians(angleDegrees))
}
