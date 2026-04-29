package com.example.airchat.data.repository

import android.content.Context
import com.example.airchat.data.bluetooth.BluetoothManager

class BluetoothRepository(context: Context) {

    private val bluetoothManager = BluetoothManager(context)

    fun checkBluetoothSupported(): Boolean {
        return bluetoothManager.isSupported()
    }

    fun checkBluetoothEnabled(): Boolean {
        return bluetoothManager.isEnabled()
    }
}