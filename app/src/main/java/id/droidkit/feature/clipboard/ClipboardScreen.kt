package id.droidkit.feature.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import id.droidkit.ui.components.Note
import id.droidkit.ui.components.SectionTitle

@Composable fun ClipboardScreen() {
    val context = LocalContext.current
    val clipboard = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    var text by remember { mutableStateOf("") }; var message by remember { mutableStateOf("") }
    OutlinedTextField(text, { text = it }, label = { Text("Teks") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
        Button(shape = MaterialTheme.shapes.small, onClick = { clipboard.setPrimaryClip(ClipData.newPlainText("DroidKit", text)); message = "Teks disalin" }, enabled = text.isNotEmpty()) { Text("Salin teks") }
        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { text = ""; message = "Tampilan dikosongkan" }) { Text("Hapus tampilan") }
    }
    OutlinedButton(shape = MaterialTheme.shapes.small, onClick = {
        try { text = if (clipboard.hasPrimaryClip()) clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty() else ""; message = if (text.isBlank()) "Clipboard kosong" else "Clipboard dibaca" }
        catch (_: SecurityException) { message = "Android membatasi akses clipboard. Coba lagi setelah tindakan ini." }
    }, modifier = Modifier.padding(top = 8.dp)) { Text("Baca clipboard") }
    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
    Note(if (Build.VERSION.SDK_INT >= 33) "Papan klip hanya dibaca setelah tombol ditekan. Android 13 ke atas dapat menampilkan pemberitahuan sistem saat data dibaca." else "Papan klip hanya dibaca setelah tombol ditekan. Teks sistem tidak dihapus; tombol hapus hanya membersihkan tampilan ini.")
}
