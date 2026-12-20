package ru.utweldpro.catalog

enum class ScanScheme {
    DIRECT_BEAM, ONE_SKIP, TWO_SKIP, FROM_ONE_SIDE, FROM_BOTH_SIDES,
    LONGITUDINAL, TRANSVERSE, MULTI_ANGLE, TANDEM
}

data class StandardDocument(
    val id: String,
    val title: String,
    val edition: String?,
    val sourceUri: String? = null,
    val verified: Boolean = false
)

data class ProbeAngle(val degrees: Double, val label: String)

object ReferenceCatalog {
    val standards = listOf(
        StandardDocument("GOST_14782", "ГОСТ 14782", null),
        StandardDocument("GOST_R_ISO_17640", "ГОСТ Р ИСО 17640", null),
        StandardDocument("ISO_17640", "ISO 17640", null),
        StandardDocument("EN_ISO_17640", "EN ISO 17640", null)
    )
    val commonAngles = listOf(35, 40, 45, 50, 55, 60, 65, 70, 75, 80)
        .map { ProbeAngle(it.toDouble(), "$it°") }

    fun customAngle(degrees: Double): ProbeAngle {
        require(degrees > 0.0 && degrees < 90.0)
        return ProbeAngle(degrees, "Пользовательский угол")
    }
}
