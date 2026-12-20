package ru.utweldpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.utweldpro.geometry.GrooveType
import ru.utweldpro.geometry.WeldGeometryCalculator
import ru.utweldpro.geometry.WeldInput
import ru.utweldpro.ui.WeldDiagram

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WeldCalculatorScreen() } }
    }
}

@Composable
private fun WeldCalculatorScreen() {
    var thickness by remember { mutableStateOf("30") }
    var angle by remember { mutableStateOf("60") }
    var grooveAngle by remember { mutableStateOf("60") }
    var rootGap by remember { mutableStateOf("2") }
    var rootFace by remember { mutableStateOf("1") }
    var probeOffset by remember { mutableStateOf("50") }
    var selectedGroove by remember { mutableStateOf(GrooveType.V_SYMMETRIC) }
    var legs by remember { mutableIntStateOf(2) }
    var result by remember { mutableStateOf<ru.utweldpro.geometry.WeldResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("UT Weld Pro", style = MaterialTheme.typography.headlineMedium)
        Text("Геометрический расчёт УЗК сварных соединений", style = MaterialTheme.typography.titleMedium)
        Text("Исходные параметры", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(thickness, { thickness = it }, label = { Text("Толщина металла, мм") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(angle, { angle = it }, label = { Text("Угол ПЭП, °") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("45", "60", "65", "70").forEach { preset ->
                OutlinedButton(onClick = { angle = preset }) { Text("$preset°") }
            }
        }
        Text("Тип соединения / разделки", style = MaterialTheme.typography.titleSmall)
        GrooveType.values().forEach { type ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(selected = selectedGroove == type, onClick = { selectedGroove = type })
                Text(when (type) {
                    GrooveType.V_SYMMETRIC -> "V-образная симметричная"
                    GrooveType.X_SYMMETRIC -> "X-образная симметричная"
                    GrooveType.U -> "U-образная"
                    GrooveType.SINGLE_BEVEL -> "Односторонняя (скос одной кромки)"
                })
            }
        }
        OutlinedTextField(grooveAngle, { grooveAngle = it }, label = { Text("Общий угол разделки, °") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rootGap, { rootGap = it }, label = { Text("Корневой зазор, мм") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rootFace, { rootFace = it }, label = { Text("Притупление, мм") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(probeOffset, { probeOffset = it }, label = { Text("Условный вынос точки ввода от оси шва, мм") }, modifier = Modifier.fillMaxWidth())
        Text("Число полуволн на схеме: $legs")
        Slider(value = legs.toFloat(), onValueChange = { legs = it.toInt().coerceIn(1, 8) }, valueRange = 1f..8f, steps = 6)
        Button(onClick = {
            try {
                result = WeldGeometryCalculator.calculate(
                    WeldInput(
                        thicknessMm = thickness.toDouble(),
                        probeAngleDeg = angle.toDouble(),
                        includedGrooveAngleDeg = grooveAngle.toDouble(),
                        rootGapMm = rootGap.toDouble(),
                        rootFaceMm = rootFace.toDouble(),
                        probeOffsetMm = probeOffset.toDouble(),
                        grooveType = selectedGroove
                    ), legs
                )
                error = null
            } catch (e: Exception) {
                error = e.message ?: "Проверьте исходные данные"
                result = null
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Рассчитать и построить схему") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { r ->
            HorizontalDivider()
            Text("Результаты", style = MaterialTheme.typography.titleLarge)
            ResultLine("Первый скачок", r.firstSkipMm)
            ResultLine("Полный скачок", r.fullSkipMm)
            ResultLine("Акустический путь до дна", r.firstLegPathMm)
            ResultLine("Акустический путь полного скачка", r.fullSkipPathMm)
            r.theoreticalTopGrooveWidthMm?.let { ResultLine("Теоретическая ширина V-разделки сверху", it) }
            WeldDiagram(r, thickness.toDouble(), r.theoreticalTopGrooveWidthMm)
            Text("Схема показывает идеализированную геометрию лучей с двух сторон. Условный вынос ПЭП задан пользователем и не является нормативно установленной позицией.", style = MaterialTheme.typography.bodySmall)
        }
        HorizontalDivider()
        Text("Нормативный статус", style = MaterialTheme.typography.titleMedium)
        Text("Расчёт геометрический. Соответствие ГОСТ 14782 или другой методике, выбор углов, зон контроля, количества направлений и допустимости схемы должны проверяться по официальной редакции документа и утверждённой технологии контроля.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ResultLine(label: String, value: Double) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Text("%.2f мм".format(value), style = MaterialTheme.typography.titleSmall)
    }
}
