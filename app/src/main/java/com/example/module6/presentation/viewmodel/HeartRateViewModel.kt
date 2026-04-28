package com.example.module6.presentation.viewmodel

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.module6.data.model.BleDevice
import com.example.module6.domain.repository.HeartRateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HeartRateViewModel(
    private val repository: HeartRateRepository
) : ViewModel() {

    val devices: StateFlow<List<BleDevice>> = repository.devices
    val heartRate: StateFlow<Int?> = repository.heartRate
    val isScanning: StateFlow<Boolean> = repository.isScanning
    val isConnected: StateFlow<Boolean> = repository.isConnected

    private val _permissionsGranted = MutableStateFlow(false)
    val permissionsGranted: StateFlow<Boolean> = _permissionsGranted.asStateFlow()

    fun setPermissionsGranted(granted: Boolean) {
        _permissionsGranted.value = granted
    }

    fun toggleScan() {
        if (isScanning.value) {
            repository.stopScan()
        } else {
            repository.startScan()
        }
    }

    fun connectToDevice(device: BleDevice) {
        repository.connectToDevice(device.address)
    }

    fun refreshData() {
        repository.refreshData()
    }

    fun disconnect() {
        repository.disconnect()
    }

    override fun onCleared() {
        super.onCleared()
        repository.cleanup()
    }

    class Factory(
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothAdapter = bluetoothManager.adapter

            val hasPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            }

            val repository = HeartRateRepository(context.applicationContext, bluetoothAdapter, hasPermissions)
            return HeartRateViewModel(repository) as T
        }
    }
}