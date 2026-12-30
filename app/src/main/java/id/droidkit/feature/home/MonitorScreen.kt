package id.droidkit.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.droidkit.data.*
import id.droidkit.ui.components.*

private val Biru = Color(0xFF3D8BFF)
private val Jingga = Color(0xFFF08A24)
private val Hijau = Color(0xFF2FAE66)

@Composable fun MonitorScreen(device: DeviceInfo, network: NetworkInfo, storage: StorageInfo, battery: BatteryInfo, history: List<Float>, open: (String) -> Unit) {
    val ramUsed = device.ramTotal - device.ramAvailable
    val ram = if (device.ramTotal > 0) ramUsed.toFloat() / device.ramTotal else null
    val disk = if (storage.total > 0) storage.used.toFloat() / storage.total else null
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(device.model, Modifier.padding(top = 20.dp), style = MaterialTheme.typography.headlineSmall)
        Text("${device.brand}, ${device.android}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Gauge("RAM terpakai", ram, "${formatBytes(ramUsed)} dari ${formatBytes(device.ramTotal)}", 200.dp, Biru) { open("device") }
        Row(Modifier.fillMaxWidth()) {
            Gauge("Penyimpanan", disk, "${formatBytes(storage.available)} tersisa", 132.dp, Jingga, Modifier.weight(1f)) { open("storage") }
            Gauge("Baterai", battery.level?.let { it / 100f }, battery.status, 132.dp, Hijau, Modifier.weight(1f)) { open("battery") }
        }
    }
    SectionTitle("Grafik pemakaian RAM")
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(96.dp)) {
        for (i in 0..4) {
            val y = size.height * i / 4
            drawLine(grid, start = androidx.compose.ui.geometry.Offset(0f, y), end = androidx.compose.ui.geometry.Offset(size.width, y))
        }
        val path = Path()
        history.forEachIndexed { i, v ->
            val x = size.width * i / 59
            val y = size.height * (1f - v.coerceIn(0f, 1f))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, Biru, style = Stroke(2.dp.toPx()))
    }
    Spacer(Modifier.height(12.dp))
    InfoRow("Suhu baterai", battery.temperature ?: "Tidak tersedia")
    InfoRow("Jaringan", network.kind)
    InfoRow("Unduh", network.downBps?.let { "${formatBytes(it)}/dtk" } ?: "Tidak tersedia")
    InfoRow("Unggah", network.upBps?.let { "${formatBytes(it)}/dtk" } ?: "Tidak tersedia")
    Spacer(Modifier.height(24.dp))
}

@Composable private fun Gauge(label: String, value: Float?, detail: String, diameter: Dp, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val track = MaterialTheme.colorScheme.outlineVariant
    Column(modifier.clickable(onClick = onClick).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                val line = Stroke(12.dp.toPx(), cap = StrokeCap.Round)
                drawArc(track, 135f, 270f, false, style = line)
                drawArc(color, 135f, 270f * (value ?: 0f).coerceIn(0f, 1f), false, style = line)
            }
            Text(value?.let { "${(it * 100).toInt()}%" } ?: "—", style = if (diameter > 150.dp) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium)
        }
        Text(label, style = MaterialTheme.typography.titleSmall)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
