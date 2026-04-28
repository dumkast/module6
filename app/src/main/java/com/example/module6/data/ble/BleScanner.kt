package com.example.module6.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.util.Log
import com.example.module6.data.model.BleDevice

class BleScanner(
    private val bluetoothAdapter: BluetoothAdapter
) {
    private val leScanner = bluetoothAdapter.bluetoothLeScanner

    interface ScanListener {
        fun onDeviceFound(device: BleDevice)
        fun onScanFailed(errorCode: Int)
    }

    private var listener: ScanListener? = null
    private var hasPermission: Boolean = false

    @SuppressLint("MissingPermission")
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            if (!hasPermission) return

            val device = result.device
            val name = device?.name ?: "Unknown Device"
            val address = device?.address ?: "Unknown Address"
            listener?.onDeviceFound(BleDevice(name, address))
        }

        override fun onScanFailed(errorCode: Int) {
            if (!hasPermission) return
            listener?.onScanFailed(errorCode)
            Log.e(TAG, "Scan failed: $errorCode")
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan(listener: ScanListener, hasPermission: Boolean) {
        if (!hasPermission) {
            listener.onScanFailed(-1)
            return
        }

        this.listener = listener
        this.hasPermission = hasPermission

        try {
            leScanner?.startScan(scanCallback)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception: ${e.message}")
            listener.onScanFailed(-1)
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!hasPermission) return
        try {
            leScanner?.stopScan(scanCallback)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception: ${e.message}")
        }
        listener = null
    }

    companion object {
        private const val TAG = "BleScanner"
    }
}