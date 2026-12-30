package id.droidkit.domain

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.droidkit.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DroidKitViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = DeviceRepository(app)
    private val _device = MutableStateFlow(repo.deviceInfo()); val device: StateFlow<DeviceInfo> = _device.asStateFlow()
    private val _network = MutableStateFlow(repo.networkInfo()); val network: StateFlow<NetworkInfo> = _network.asStateFlow()
    private val _storage = MutableStateFlow(repo.storageInfo()); val storage: StateFlow<StorageInfo> = _storage.asStateFlow()
    private val _battery = MutableStateFlow(repo.batteryInfo()); val battery: StateFlow<BatteryInfo> = _battery.asStateFlow()
    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList()); val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()
    private val _appsLoading = MutableStateFlow(true); val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()
    init {
        viewModelScope.launch { _apps.value = runCatching { repo.launcherApps() }.getOrDefault(emptyList()); _appsLoading.value = false }
    }
    fun refreshLiveData() { _device.value = repo.deviceInfo(); _network.value = repo.networkInfo(); _storage.value = repo.storageInfo(); _battery.value = repo.batteryInfo() }
}
