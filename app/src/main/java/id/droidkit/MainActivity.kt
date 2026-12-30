package id.droidkit

import android.os.Bundle
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.droidkit.domain.DroidKitViewModel
import id.droidkit.feature.home.MonitorScreen
import id.droidkit.feature.apps.AppsScreen
import id.droidkit.feature.battery.BatteryScreen
import id.droidkit.feature.clipboard.ClipboardScreen
import id.droidkit.feature.device.DeviceScreen
import id.droidkit.feature.network.NetworkScreen
import id.droidkit.feature.sensors.SensorScreen
import id.droidkit.feature.storage.StorageScreen
import id.droidkit.feature.tools.ToolsScreen
import id.droidkit.ui.components.InfoPanel
import id.droidkit.ui.components.InfoRow
import id.droidkit.ui.components.Note
import id.droidkit.ui.components.SectionTitle
import id.droidkit.ui.theme.DroidKitTheme

private val titles = mapOf(
    "device" to "Informasi perangkat", "battery" to "Baterai", "storage" to "Penyimpanan", "sensors" to "Sensor",
    "network" to "Jaringan", "apps" to "Aplikasi", "clipboard" to "Papan klip", "tools" to "Peralatan cepat"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { DroidKitTheme { DroidKitApp() } } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun DroidKitApp(vm: DroidKitViewModel = viewModel()) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val history = remember { mutableStateListOf<Float>() }
    var tab by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(lifecycleOwner, vm) { lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { while (isActive) { vm.refreshLiveData(); vm.device.value.let { if (it.ramTotal > 0) history.add(1f - it.ramAvailable.toFloat() / it.ramTotal) }; if (history.size > 60) history.removeAt(0); delay(2000) } } }
    val device by vm.device.collectAsStateWithLifecycle(); val network by vm.network.collectAsStateWithLifecycle(); val storage by vm.storage.collectAsStateWithLifecycle(); val battery by vm.battery.collectAsStateWithLifecycle(); val apps by vm.apps.collectAsStateWithLifecycle(); val appsLoading by vm.appsLoading.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf("home") }
    val current = titles[selected] ?: "DroidKit"
    BackHandler(selected != "home") { selected = "home" }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(current) },
                navigationIcon = {
                    if (selected != "home") IconButton(onClick = { selected = "home" }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            when (selected) {
                "home" -> {
                    TabRow(selectedTabIndex = tab) {
                        listOf("Monitor", "Menu").forEachIndexed { i, nama -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(nama) }) }
                    }
                    Gulir { if (tab == 0) MonitorScreen(device, network, storage, battery, history) { selected = it } else {
                    Kelompok("Perangkat")
                    Baris("device", device.model) { selected = it }
                    Baris("battery", battery.level?.let { "$it%" } ?: "") { selected = it }
                    Baris("storage", "${id.droidkit.data.formatBytes(storage.available)} tersisa") { selected = it }
                    Baris("sensors") { selected = it }
                    Kelompok("Koneksi dan aplikasi")
                    Baris("network", network.kind) { selected = it }
                    Baris("apps", if (appsLoading) "" else "${apps.size}") { selected = it }
                    Kelompok("Alat")
                    Baris("clipboard") { selected = it }
                    Baris("tools") { selected = it }
                } } }
                "device" -> Gulir { DeviceScreen(device) }
                "network" -> Gulir { NetworkScreen(network) }
                "battery" -> Gulir { BatteryScreen(battery) }
                "storage" -> Gulir { StorageScreen(storage) }
                "sensors" -> SensorScreen()
                "apps" -> AppsScreen(apps, appsLoading)
                "clipboard" -> Gulir { ClipboardScreen() }
                "tools" -> ToolsScreen(network.ip)
            }
        }
    }
}

@Composable private fun Gulir(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), content = content)
}

@Composable private fun Kelompok(nama: String) {
    SectionTitle(nama)
    HorizontalDivider()
}

@Composable private fun Baris(id: String, nilai: String = "", buka: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { buka(id) }.padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(titles.getValue(id), Modifier.weight(1f))
        Text(nilai, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider()
}
