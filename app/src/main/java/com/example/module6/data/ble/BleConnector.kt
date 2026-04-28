package com.example.module6.data.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import java.util.UUID

class BleConnector(
    private val context: Context,
    private val bluetoothAdapter: BluetoothAdapter?
) {
    private var bluetoothGatt: BluetoothGatt? = null
    private var readJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    interface ConnectionListener {
        fun onConnected()
        fun onDisconnected()
        fun onHeartRateReceived(bpm: Int)
        fun onError(error: String)
    }

    private var listener: ConnectionListener? = null

    companion object {
        val HEART_RATE_SERVICE_UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
        val HEART_RATE_MEASUREMENT_CHAR_UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
        val CLIENT_CHARACTERISTIC_CONFIG_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
        private const val TAG = "BleConnector"
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when {
                status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED -> {
                    gatt.discoverServices()
                }
                newState == BluetoothProfile.STATE_DISCONNECTED -> {
                    readJob?.cancel()
                    listener?.onDisconnected()
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(HEART_RATE_SERVICE_UUID)
                if (service == null) {
                    listener?.onError("Heart Rate Service not found")
                    return
                }

                val characteristic = service.getCharacteristic(HEART_RATE_MEASUREMENT_CHAR_UUID)
                if (characteristic == null) {
                    listener?.onError("Heart Rate Measurement not found")
                    return
                }

                gatt.setCharacteristicNotification(characteristic, true)

                val descriptor = characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                if (descriptor != null) {
                    descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    gatt.writeDescriptor(descriptor)
                }

                startPeriodicReads(gatt, characteristic)
                listener?.onConnected()
            } else {
                listener?.onError("Service discovery failed")
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.e(TAG, "Descriptor write failed: $status")
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                parseHeartRateData(characteristic)
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            parseHeartRateData(characteristic)
        }

        private fun parseHeartRateData(characteristic: BluetoothGattCharacteristic) {
            val value = characteristic.value
            if (value == null || value.size < 2) return

            val flags = value[0].toInt() and 0xFF
            val is16Bit = (flags and 0x01) == 0x01

            val heartRate = if (is16Bit && value.size >= 3) {
                ((value[2].toInt() and 0xFF) shl 8) or (value[1].toInt() and 0xFF)
            } else {
                value[1].toInt() and 0xFF
            }

            if (heartRate in 30..220) {
                listener?.onHeartRateReceived(heartRate)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startPeriodicReads(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
        readJob?.cancel()

        readJob = scope.launch {
            delay(500)
            gatt.readCharacteristic(characteristic)

            while (true) {
                delay(5000)
                gatt.readCharacteristic(characteristic)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connect(deviceAddress: String, listener: ConnectionListener) {
        readJob?.cancel()
        this.listener = listener

        try {
            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
            if (device == null) {
                listener.onError("Device not found")
                return
            }
            bluetoothGatt = device.connectGatt(context, false, gattCallback)
        } catch (e: SecurityException) {
            listener.onError("Security exception: ${e.message}")
        } catch (e: IllegalArgumentException) {
            listener.onError("Invalid device address: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        readJob?.cancel()
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
            bluetoothGatt = null
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception: ${e.message}")
        }
        listener = null
    }

    fun refreshData() {
        if (bluetoothGatt == null) return

        try {
            val service = bluetoothGatt?.getService(HEART_RATE_SERVICE_UUID)
            val characteristic = service?.getCharacteristic(HEART_RATE_MEASUREMENT_CHAR_UUID)
            characteristic?.let {
                bluetoothGatt?.readCharacteristic(it)
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception during refresh: ${e.message}")
        }
    }
}