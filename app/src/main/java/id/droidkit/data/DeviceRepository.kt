package id.droidkit.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.net.TrafficStats
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address

data class DeviceInfo(val brand: String, val model: String, val android: String, val sdk: String, val abis: String, val hardware: String, val cores: Int, val resolution: String, val density: String, val ramTotal: Long, val ramAvailable: Long)
data class NetworkInfo(val kind: String, val online: Boolean, val ip: String, val wifiName: String?, val downBps: Long?, val upBps: Long?)
data class StorageInfo(val total: Long, val available: Long) { val used get() = total - available }
data class BatteryInfo(val level: Int?, val status: String, val temperature: String?, val voltage: String?, val technology: String, val health: String)
data class AppEntry(val name: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

class DeviceRepository(private val context: Context) {
    private var priorRx = TrafficStats.getTotalRxBytes()
    private var priorTx = TrafficStats.getTotalTxBytes()
    private var priorAt = System.currentTimeMillis()

    fun deviceInfo(): DeviceInfo {
        val am = context.getSystemService(ActivityManager::class.java)
        val mem = ActivityManager.MemoryInfo().also(am::getMemoryInfo)
        val dm = context.resources.displayMetrics
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val size = android.graphics.Point().also { wm.defaultDisplay.getRealSize(it) }
        return DeviceInfo(Build.BRAND.orEmpty(), Build.MODEL.orEmpty(), "Android ${Build.VERSION.RELEASE}", "API ${Build.VERSION.SDK_INT}", Build.SUPPORTED_ABIS.joinToString(), Build.HARDWARE.orEmpty(), Runtime.getRuntime().availableProcessors(), "${size.x} × ${size.y} piksel", "${dm.densityDpi} dpi (${"%.2f".format(dm.density)}×)", mem.totalMem, mem.availMem)
    }

    fun networkInfo(): NetworkInfo {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val net = cm.activeNetwork
        val caps = net?.let(cm::getNetworkCapabilities)
        val kind = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Seluler"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true -> "VPN"
            caps == null -> "Tidak terhubung"
            else -> "Lainnya"
        }
        val now = System.currentTimeMillis(); val rx = TrafficStats.getTotalRxBytes(); val tx = TrafficStats.getTotalTxBytes()
        val elapsed = (now - priorAt).coerceAtLeast(1); val down = if (rx >= 0 && priorRx >= 0) ((rx-priorRx)*1000/elapsed).coerceAtLeast(0) else null; val up = if (tx >= 0 && priorTx >= 0) ((tx-priorTx)*1000/elapsed).coerceAtLeast(0) else null
        priorRx = rx; priorTx = tx; priorAt = now
        val ip = runCatching { cm.getLinkProperties(net)?.linkAddresses?.map { it.address }?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress }.getOrNull().orEmpty()
        val wifiName = if (Build.VERSION.SDK_INT >= 29 && kind == "Wi-Fi") runCatching { (caps?.transportInfo as? WifiInfo)?.ssid?.takeIf { it.isNotBlank() && it != "<unknown ssid>" } }.getOrNull() else null
        return NetworkInfo(kind, caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true, ip, wifiName, down, up)
    }

    fun storageInfo(): StorageInfo {
        val stat = StatFs(Environment.getDataDirectory().absolutePath)
        return StorageInfo(stat.totalBytes, stat.availableBytes)
    }

    fun batteryInfo(): BatteryInfo {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (intent == null) return BatteryInfo(null, "Tidak tersedia", null, null, "Tidak tersedia", "Tidak tersedia")
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1); val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = when (intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) { BatteryManager.BATTERY_STATUS_CHARGING -> "Mengisi daya"; BatteryManager.BATTERY_STATUS_FULL -> "Penuh"; BatteryManager.BATTERY_STATUS_DISCHARGING -> "Menggunakan baterai"; BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak mengisi"; else -> "Tidak diketahui" }
        val health = when(intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) { BatteryManager.BATTERY_HEALTH_GOOD -> "Baik"; BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Terlalu panas"; BatteryManager.BATTERY_HEALTH_DEAD -> "Rusak"; BatteryManager.BATTERY_HEALTH_COLD -> "Dingin"; BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Tegangan berlebih"; else -> "Tidak tersedia" }
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1); val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        return BatteryInfo(if (level >= 0 && scale > 0) level * 100 / scale else null, status, if (temp >= 0) "${temp / 10.0} °C" else null, if (voltage > 0) "${voltage} mV" else null, intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Tidak tersedia", health)
    }

    suspend fun launcherApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL).map { AppEntry(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }.distinctBy { it.packageName }.sortedBy { it.name.lowercase() }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "Tidak tersedia"
    val units = listOf("B", "KB", "MB", "GB", "TB"); var value = bytes.toDouble(); var i = 0
    while (value >= 1024 && i < units.lastIndex) { value /= 1024; i++ }
    return "%.1f %s".format(value, units[i])
}
