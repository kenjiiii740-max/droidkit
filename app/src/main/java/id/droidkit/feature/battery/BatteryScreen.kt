package id.droidkit.feature.battery

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.droidkit.data.BatteryInfo
import id.droidkit.ui.components.*

@Composable fun BatteryScreen(info: BatteryInfo) {
    InfoPanel {
        InfoRow("Kapasitas", info.level?.let { "$it%" } ?: "Tidak tersedia")
        info.level?.let { LinearProgressIndicator(progress = { it / 100f }, modifier = Modifier.fillMaxWidth()) }
        InfoRow("Status", info.status); InfoRow("Suhu", info.temperature ?: "Tidak tersedia"); InfoRow("Tegangan", info.voltage ?: "Tidak tersedia"); InfoRow("Teknologi", info.technology); InfoRow("Kesehatan", info.health)
    }
    Note("Informasi kesehatan mengikuti status yang disediakan sistem Android dan tidak mengukur kapasitas kimia baterai.")
}
