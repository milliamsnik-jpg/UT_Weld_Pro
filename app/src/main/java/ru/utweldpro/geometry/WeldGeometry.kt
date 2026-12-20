package ru.utweldpro.geometry

import kotlin.math.*

enum class GrooveType { V_SYMMETRIC, X_SYMMETRIC, U, SINGLE_BEVEL }

data class WeldInput(
    val thicknessMm: Double,
    val probeAngleDeg: Double,
    val includedGrooveAngleDeg: Double,
    val rootGapMm: Double = 0.0,
    val rootFaceMm: Double = 0.0,
    val probeOffsetMm: Double = 50.0,
    val grooveType: GrooveType = GrooveType.V_SYMMETRIC
)

data class RayPoint(val xMm: Double, val zMm: Double)

data class RayTrack(val side: String, val points: List<RayPoint>)

data class WeldResult(
    val firstSkipMm: Double,
    val fullSkipMm: Double,
    val firstLegPathMm: Double,
    val fullSkipPathMm: Double,
    val theoreticalTopGrooveWidthMm: Double?,
    val tracks: List<RayTrack>
)

object WeldGeometryCalculator {
    fun calculate(input: WeldInput, legs: Int = 2): WeldResult {
        require(input.thicknessMm > 0.0) { "Толщина должна быть больше нуля" }
        require(input.probeAngleDeg in 0.1..89.9) { "Угол ПЭП должен быть от 0 до 90°" }
        require(input.includedGrooveAngleDeg in 1.0..179.0) { "Проверьте угол разделки" }
        require(input.rootGapMm >= 0.0 && input.rootFaceMm >= 0.0) { "Зазор и притупление не могут быть отрицательными" }
        require(input.rootFaceMm < input.thicknessMm) { "Притупление должно быть меньше толщины" }
        require(input.probeOffsetMm >= 0.0) { "Вынос ПЭП не может быть отрицательным" }
        require(legs in 1..8) { "Количество полуволн должно быть от 1 до 8" }

        val a = Math.toRadians(input.probeAngleDeg)
        val firstSkip = input.thicknessMm * tan(a)
        val firstPath = input.thicknessMm / cos(a)
        val grooveWidth = if (input.grooveType == GrooveType.V_SYMMETRIC) {
            input.rootGapMm + 2.0 * (input.thicknessMm - input.rootFaceMm) *
                tan(Math.toRadians(input.includedGrooveAngleDeg / 2.0))
        } else null

        fun track(fromLeft: Boolean): RayTrack {
            val sign = if (fromLeft) 1.0 else -1.0
            val startX = if (fromLeft) -input.probeOffsetMm else input.probeOffsetMm
            val points = mutableListOf(RayPoint(startX, 0.0))
            for (leg in 1..legs) {
                val z = if (leg % 2 == 1) input.thicknessMm else 0.0
                val x = startX + sign * firstSkip * leg
                points += RayPoint(x, z)
            }
            return RayTrack(if (fromLeft) "Слева" else "Справа", points)
        }

        val tracks = listOf(track(true), track(false))
        return WeldResult(
            firstSkipMm = firstSkip,
            fullSkipMm = 2.0 * firstSkip,
            firstLegPathMm = firstPath,
            fullSkipPathMm = 2.0 * firstPath,
            theoreticalTopGrooveWidthMm = grooveWidth,
            tracks = tracks
        )
    }
}
