package id.droidkit.feature.network

import androidx.compose.runtime.Composable
import id.droidkit.data.NetworkInfo
import id.droidkit.data.formatBytes
import id.droidkit.ui.components.*

@Composable fun NetworkScreen(info: NetworkInfo) {
    SectionTitle("Koneksi saat ini")
    InfoPanel { InfoRow("Jenis koneksi", info.kind); if (info.kind == "Wi-Fi") InfoRow("Jaringan Wi-Fi", info.wifiName ?: "Nama dibatasi Android"); InfoRow("Akses internet", if (info.online) "Tersambung" else "Tidak tervalidasi"); InfoRow("Alamat IPv4 lokal", info.ip.ifBlank { "Tidak tersedia" }); InfoRow("Unduh perangkat", info.downBps?.let { "${formatBytes(it)}/dtk" } ?: "Tidak tersedia"); InfoRow("Unggah perangkat", info.upBps?.let { "${formatBytes(it)}/dtk" } ?: "Tidak tersedia") }
    Note("Laju dihitung dari perubahan penghitung lalu lintas seluruh perangkat, bukan hanya koneksi ini. Android membatasi rincian Wi-Fi tanpa izin lokasi.")
}
