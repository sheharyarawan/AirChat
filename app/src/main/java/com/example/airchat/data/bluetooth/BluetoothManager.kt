package com.example.airchat.data.bluetooth

import android.bluetooth.BluetoothAdapter
import android.content.Context

class BluetoothManager (private val context: Context) {

        private val bluetoothAdapter: BluetoothAdapter? =
            BluetoothAdapter.getDefaultAdapter()

        fun isSupported(): Boolean {
            return bluetoothAdapter != null
        }

        fun isEnabled(): Boolean {
            return bluetoothAdapter?.isEnabled == true
        }
    }
