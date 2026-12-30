package id.droidkit.feature.storage

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.droidkit.data.StorageInfo
import id.droidkit.data.formatBytes
import id.droidkit.ui.components.*

@Composable fun StorageScreen(info: StorageInfo) {
    val fraction = if (info.total > 0) info.used.toFloat() / info.total else 0f
    SectionTitle("Penyimpanan bersama")
    InfoPanel { InfoRow("Total", formatBytes(info.total)); InfoRow("Terpakai", formatBytes(info.used)); InfoRow("Tersedia", formatBytes(info.available)); InfoRow("Penggunaan", "${(fraction * 100).toInt()}%"); LinearProgressIndicator(progress = { fraction.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth()) }
    Note("Android tidak memberi akses umum untuk merinci penggunaan penyimpanan aplikasi lain. Angka di atas berasal dari volume data bersama.")
}
