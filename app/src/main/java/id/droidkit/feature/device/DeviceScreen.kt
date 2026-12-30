package id.droidkit.feature.device

import androidx.compose.runtime.Composable
import id.droidkit.data.DeviceInfo
import id.droidkit.data.formatBytes
import id.droidkit.ui.components.*

@Composable fun DeviceScreen(info: DeviceInfo) {
    SectionTitle("Identitas perangkat")
    InfoPanel { InfoRow("Merek", info.brand); InfoRow("Model", info.model); InfoRow("Android", info.android); InfoRow("Versi SDK", info.sdk); InfoRow("Arsitektur CPU", info.abis); InfoRow("Platform", info.hardware); InfoRow("Pemroses logis", "${info.cores} inti") }
    SectionTitle("Layar dan memori")
    InfoPanel { InfoRow("Resolusi", info.resolution); InfoRow("Kerapatan", info.density); InfoRow("RAM total", formatBytes(info.ramTotal)); InfoRow("RAM tersedia", formatBytes(info.ramAvailable)) }
}
