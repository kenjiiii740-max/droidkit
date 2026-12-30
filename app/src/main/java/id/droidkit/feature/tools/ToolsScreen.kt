package id.droidkit.feature.tools

import android.content.Context
import android.hardware.camera2.CameraManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import id.droidkit.ui.components.*
import kotlin.math.roundToInt

@Composable fun ToolsScreen(ip: String) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SectionTitle("Senter")
        Flashlight(context)
        SectionTitle("Kalkulator")
        Calculator()
        SectionTitle("Konverter suhu")
        Converter()
        SectionTitle("Kode QR")
        QrTool()
        SectionTitle("Informasi jaringan")
        InfoPanel { InfoRow("Alamat IPv4 lokal", ip.ifBlank { "Tidak tersedia" }) }
        SectionTitle("Orientasi layar")
        InfoPanel { InfoRow("Saat ini", if (LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) "Lanskap" else "Potret") }
        Note("Orientasi mengikuti konfigurasi layar Android yang sedang aktif.")
        Spacer(Modifier.height(24.dp))
    }
}

@Composable private fun Flashlight(context: Context) {
    val camera = remember { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    val id = remember { runCatching { camera.cameraIdList.firstOrNull { camera.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true } }.getOrNull() }
    var enabled by remember { mutableStateOf(false) }; var status by remember { mutableStateOf(if (id == null) "Senter tidak tersedia" else "Mati") }
    DisposableEffect(Unit) { onDispose { if (enabled && id != null) runCatching { camera.setTorchMode(id, false) } } }
    InfoPanel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(shape = MaterialTheme.shapes.small, enabled = id != null, onClick = {
                if (enabled) runCatching { camera.setTorchMode(id!!, false); enabled = false; status = "Mati" }.onFailure { status = "Tidak dapat mematikan senter" }
                else runCatching { camera.setTorchMode(id!!, true); enabled = true; status = "Menyala" }.onFailure { status = "Senter tidak dapat digunakan" }
            }) { Text(if (enabled) "Matikan" else "Nyalakan") }
            Text(status, modifier = Modifier.padding(top = 14.dp))
        }
    }
}

@Composable private fun Calculator() {
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var fresh by remember { mutableStateOf(false) }
    fun input(key: String) {
        when (key) {
            "C" -> { display = "0"; stored = null; op = null; fresh = false }
            "+", "−", "×", "÷" -> { stored = display.toDoubleOrNull(); op = key; fresh = true }
            "=" -> {
                val a = stored; val b = display.toDoubleOrNull()
                if (a != null && b != null) {
                    val result: Double? = when (op) { "+" -> a + b; "−" -> a - b; "×" -> a * b; "÷" -> if (b == 0.0) null else a / b; else -> null }
                    display = result?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "Tidak terdefinisi"
                }
                fresh = true
            }
            "." -> { if (fresh || display == "Tidak terdefinisi") display = "0." else if ('.' !in display) display += "."; fresh = false }
            else -> { display = if (fresh || display == "0" || display == "Tidak terdefinisi") key else display + key; fresh = false }
        }
    }
    InfoPanel {
        Text(display, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
        listOf(listOf("7","8","9","÷"), listOf("4","5","6","×"), listOf("1","2","3","−"), listOf("C","0",".","+"), listOf("=")).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { key -> OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { input(key) }, modifier = Modifier.weight(1f)) { Text(key) } } }
        }
    }
}

@Composable private fun Converter() {
    var celsius by remember { mutableStateOf("25") }
    val number = celsius.toDoubleOrNull()
    InfoPanel {
        OutlinedTextField(celsius, { celsius = it }, label = { Text("Derajat Celsius") }, modifier = Modifier.fillMaxWidth())
        InfoRow("Fahrenheit", number?.let { "${((it * 9 / 5 + 32) * 100).roundToInt() / 100.0} °F" } ?: "Masukkan angka yang valid")
    }
}

@Composable private fun QrTool() {
    var input by remember { mutableStateOf("") }; var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }; var error by remember { mutableStateOf("") }; val scope = rememberCoroutineScope()
    InfoPanel {
        OutlinedTextField(input, { input = it }, label = { Text("Teks atau tautan") }, modifier = Modifier.fillMaxWidth())
        Button(shape = MaterialTheme.shapes.small, onClick = {
            scope.launch {
                val result = withContext(Dispatchers.Default) { runCatching { val matrix = QRCodeWriter().encode(input, BarcodeFormat.QR_CODE, 512, 512); android.graphics.Bitmap.createBitmap(512,512,android.graphics.Bitmap.Config.ARGB_8888).also { bmp -> for (x in 0 until 512) for (y in 0 until 512) bmp.setPixel(x,y,if (matrix[x,y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE) } } }
                bitmap = result.getOrNull(); error = if (result.isFailure) "Kode QR tidak dapat dibuat dari teks ini." else ""
            }
        }, enabled = input.isNotBlank(), modifier = Modifier.padding(top = 8.dp)) { Text("Buat kode QR") }
        bitmap?.let { Image(it.asImageBitmap(), contentDescription = "Kode QR", modifier = Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(max = 240.dp)) }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
    }
}
