package ua.kpi.hydro_practical_2.composables

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.core.cartesian.data.LineCartesianLayerModel

/**
 * Лінійний графік на основі сторонньої бібліотеки Vico.
 *
 * @param points пари (x, y): рівень води, м — потужність, МВт.
 */
@Composable
fun PowerChart(points: List<Pair<Double, Double>>, modifier: Modifier = Modifier) {
    // Модель даних графіка перебудовується лише тоді, коли змінюється список точок
    val model = remember(points) {
        CartesianChartModel(
            LineCartesianLayerModel.build {
                series(x = points.map { it.first }, y = points.map { it.second })
            }
        )
    }
    // Графік: лінійний шар, вертикальна вісь зліва (МВт) і горизонтальна знизу (м)
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom(),
        ),
        model = model,
        // вимикаємо прокрутку, щоб уся крива вміщалась у ширину екрана
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    )
}
