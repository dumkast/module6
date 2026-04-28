package com.example.module6.domain.repository

import android.bluetooth.BluetoothAdapter
import android.content.Context
import com.example.module6.data.ble.BleConnector
import com.example.module6.data.ble.BleScanner
import com.example.module6.data.model.BleDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HeartRateRepository(
    context: Context,
    bluetoothAdapter: BluetoothAdapter?,
    private val hasBluetoothPermissions: Boolean
) {
    private val scanner: BleScanner?
    private val connector: BleConnector?

    init {
        if (bluetoothAdapter != null && hasBluetoothPermissions) {
            scanner = BleScanner(bluetoothAdapter)
            connector = BleConnector(context, bluetoothAdapter)
        } else {
            scanner = null
            connector = null
        }
    }

    private val _devices = MutableStateFlow<List<BleDevice>>(emptyList())
    val devices: StateFlow<List<BleDevice>> = _devices.asStateFlow()

    private val _heartRate = MutableStateFlow<Int?>(null)
    val heartRate: StateFlow<Int?> = _heartRate.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val foundDevices = mutableSetOf<String>()

    fun startScan() {
        if (scanner == null || !hasBluetoothPermissions) return

        foundDevices.clear()
        _devices.value = emptyList()
        _isScanning.value = true

        scanner.startScan(object : BleScanner.ScanListener {
            override fun onDeviceFound(device: BleDevice) {
                if (foundDevices.add(device.address)) {
                    _devices.value = _devices.value + device
                }
            }

            override fun onScanFailed(errorCode: Int) {
                _isScanning.value = false
            }
        }, hasBluetoothPermissions)
    }

    fun stopScan() {
        if (scanner == null || !hasBluetoothPermissions) return
        scanner.stopScan()
        _isScanning.value = false
    }

    fun connectToDevice(deviceAddress: String) {
        if (connector == null || !hasBluetoothPermissions) return

        stopScan()
        _isConnected.value = false
        _heartRate.value = null

        connector.connect(deviceAddress, object : BleConnector.ConnectionListener {
            override fun onConnected() {
                _isConnected.value = true
            }

            override fun onDisconnected() {
                _isConnected.value = false
                _heartRate.value = null
            }

            override fun onHeartRateReceived(bpm: Int) {
                _heartRate.value = bpm
            }

            override fun onError(error: String) {
                _isConnected.value = false
                android.util.Log.e("HeartRateRepository", error)
            }
        })
    }

    fun refreshData() {
        connector?.refreshData()
    }

    fun disconnect() {
        connector?.disconnect()
        _isConnected.value = false
        _heartRate.value = null
    }

    fun cleanup() {
        stopScan()
        disconnect()
    }
}