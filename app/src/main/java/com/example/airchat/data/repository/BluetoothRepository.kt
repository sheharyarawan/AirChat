package com.example.airchat.data.repository

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.app.ActivityCompat

class BluetoothRepository(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? =
        BluetoothAdapter.getDefaultAdapter()

    fun checkBluetoothSupported(): Boolean =
        bluetoothAdapter != null

    fun checkBluetoothEnabled(): Boolean =
        bluetoothAdapter?.isEnabled == true

    private fun hasScanPermission(): Boolean {
        return androidx.core.app.ActivityCompat.checkSelfPermission(
            context,
            android.Manifest.permission.BLUETOOTH_SCAN
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    fun startScan(onDeviceFound: (BluetoothDevice) -> Unit): BroadcastReceiver {

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {

                if (BluetoothDevice.ACTION_FOUND == intent?.action) {

                    val device =
                        intent.getParcelableExtra<BluetoothDevice>(
                            BluetoothDevice.EXTRA_DEVICE
                        )

                    device?.let { onDeviceFound(it) }
                }
            }
        }

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)

        try {

            // 🔥 CHECK PERMISSION FIRST
            if (!hasScanPermission()) {
                return receiver
            }

            context.registerReceiver(receiver, filter)
            bluetoothAdapter?.startDiscovery()

        } catch (e: SecurityException) {
            e.printStackTrace()
        }

        return receiver
    }

    fun stopScan(receiver: BroadcastReceiver) {

        try {

            if (hasScanPermission()) {
                context.unregisterReceiver(receiver)
            }

            bluetoothAdapter?.cancelDiscovery()

        } catch (e: IllegalArgumentException) {
            // receiver not registered
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}