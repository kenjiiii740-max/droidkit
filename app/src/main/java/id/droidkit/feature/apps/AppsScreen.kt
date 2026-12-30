package id.droidkit.feature.apps

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import id.droidkit.data.AppEntry
import id.droidkit.ui.components.Note
import android.graphics.Canvas
import android.graphics.Bitmap

private fun AppEntry.bitmap(): Bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).also { b -> icon.setBounds(0, 0, b.width, b.height); icon.draw(Canvas(b)) }
@Composable fun AppsScreen(apps: List<AppEntry>, loading: Boolean) {
    val context = LocalContext.current
    Note("Daftar berisi aplikasi yang menyediakan ikon peluncur dan terlihat oleh Android. Ukuran paket tidak tersedia melalui API publik umum.")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(apps, key = { it.packageName }) { app ->
            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(app.bitmap().asImageBitmap(), contentDescription = "Ikon ${app.name}", modifier = Modifier.size(40.dp))
                    Column(Modifier.weight(1f)) { Text(app.name, style = MaterialTheme.typography.titleSmall); Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    IconButton(onClick = { context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { launch -> context.startActivity(launch) } }) { Icon(Icons.Default.OpenInNew, "Buka aplikasi") }
                    IconButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))) }) { Icon(Icons.Default.Info, "Info aplikasi") }
                }
            }
        }
        if (apps.isEmpty()) item { Text(if (loading) "Memuat aplikasi…" else "Tidak ada aplikasi peluncur yang terlihat oleh Android.", modifier = Modifier.padding(16.dp)) }
    }
}
