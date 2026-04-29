package com.example.airchat.viewmodel

import android.app.Application
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.airchat.data.repository.BluetoothRepository

class BluetoothViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BluetoothRepository(application)

    private val _status = MutableLiveData<String>()
    val status: LiveData<String> get() = _status

    private val _devices = MutableLiveData<List<BluetoothDevice>>(emptyList())
    val devices: LiveData<List<BluetoothDevice>> get() = _devices

    private val deviceList = mutableListOf<BluetoothDevice>()

    private var receiver: BroadcastReceiver? = null

    fun checkBluetooth() {

        _status.value = when {

            !repository.checkBluetoothSupported() -> {
                "NOT supported"
            }

            !repository.checkBluetoothEnabled() -> {
                "InActive"
            }

            else -> {
                "Active"
            }
        }
    }

    fun startScan() {

        if (!repository.checkBluetoothSupported()) {
            _status.value = "NOT supported"
            return
        }

        if (!repository.checkBluetoothEnabled()) {
            _status.value = "Bluetooth OFF"
            return
        }

        deviceList.clear()
        _devices.value = emptyList()

        _status.value = "Scanning..."

        receiver = repository.startScan { device ->

            if (deviceList.none { it.address == device.address }) {
                deviceList.add(device)
                _devices.postValue(deviceList)
            }
        }
    }

    fun stopScan() {

        receiver?.let {
            repository.stopScan(it)
        }

        _status.value = "Scan stopped"
    }
}