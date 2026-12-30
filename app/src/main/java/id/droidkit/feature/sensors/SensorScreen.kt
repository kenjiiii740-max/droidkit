package id.droidkit.feature.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.droidkit.ui.components.*

private val sensorNames = linkedMapOf(Sensor.TYPE_ACCELEROMETER to "Akselerometer", Sensor.TYPE_GYROSCOPE to "Giroskop", Sensor.TYPE_MAGNETIC_FIELD to "Magnetometer", Sensor.TYPE_PROXIMITY to "Sensor kedekatan", Sensor.TYPE_LIGHT to "Sensor cahaya", Sensor.TYPE_PRESSURE to "Tekanan udara")
@Composable fun SensorScreen() {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val values = remember { mutableStateMapOf<Int, String>() }
    val sensors = remember { sensorNames.mapValues { manager.getDefaultSensor(it.key) } }
    DisposableEffect(manager) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) { values[event.sensor.type] = event.values.joinToString(" · ") { "%.3f".format(it) } + if (event.sensor.type == Sensor.TYPE_LIGHT) " lx" else if (event.sensor.type == Sensor.TYPE_PRESSURE) " hPa" else "" }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensors.values.filterNotNull().forEach { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        onDispose { manager.unregisterListener(listener) }
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
    SectionTitle("Sensor perangkat")
    sensors.forEach { (type, sensor) ->
        InfoPanel { InfoRow(sensorNames.getValue(type), if (sensor == null) "Tidak tersedia" else values[type] ?: "Menunggu pembacaan…")
            if (sensor != null) Text("${sensor.name} · resolusi ${sensor.resolution}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
    }
}
