package com.example.airchat.data.repository

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager

class BluetoothRepository(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? =
        BluetoothAdapter.getDefaultAdapter()

    fun checkBluetoothSupported(): Boolean =
        bluetoothAdapter != null

    fun checkBluetoothEnabled(): Boolean =
        bluetoothAdapter?.isEnabled == true

    fun getPairedDevices(): List<BluetoothDevice> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !hasPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            ) {
                emptyList()
            } else {
                bluetoothAdapter?.bondedDevices?.toList().orEmpty()
            }
        } catch (_: SecurityException) {
            emptyList()
        }
    }


    private fun hasPermission(permission: String): Boolean {
        return ActivityCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission(android.Manifest.permission.BLUETOOTH_SCAN) &&
                hasPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            hasPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }


    // 🔥 START SCAN (FIXED)
    fun startScan(
        onDeviceFound: (BluetoothDevice) -> Unit,
        onScanFinished: () -> Unit
    ): BroadcastReceiver? {

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {

                when (intent?.action) {

                    BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                        Log.d("BT_SCAN", "Discovery started")
                    }

                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        Log.d("BT_SCAN", "Discovery finished")
                        onScanFinished()
                    }

                    BluetoothDevice.ACTION_FOUND -> {

                        val device =
                            intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)

                        Log.d("BT_SCAN", "Device found: ${device?.name} | ${device?.address}")

                        device?.let { onDeviceFound(it) }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }

        try {

            if (!hasScanPermission()) {
                Log.e("BT_SCAN", "Permission missing → scan blocked")
                return null
            }

            // 🔥 IMPORTANT FIX: reset discovery
            if (bluetoothAdapter?.isDiscovering == true) {
                bluetoothAdapter.cancelDiscovery()
            }

            context.registerReceiver(receiver, filter)

            val started = bluetoothAdapter?.startDiscovery()
            Log.d("BT_SCAN", "startDiscovery() = $started")
            if (started != true) {
                context.unregisterReceiver(receiver)
                return null
            }

        } catch (e: SecurityException) {
            Log.e("BT_SCAN", "SecurityException: ${e.message}")
            return null
        }

        return receiver
    }


    fun stopScan(receiver: BroadcastReceiver) {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            Log.e("BT_SCAN", "Receiver already unregistered")
        }

        try {
            bluetoothAdapter?.cancelDiscovery()
        } catch (e: SecurityException) {
            Log.e("BT_SCAN", "cancelDiscovery failed")
        }
    }
}