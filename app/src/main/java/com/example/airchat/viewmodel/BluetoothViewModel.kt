package com.example.airchat.viewmodel

import android.app.Application
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.util.Log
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

    private val _isScanning = MutableLiveData(false)
    val isScanning: LiveData<Boolean> get() = _isScanning

    private val deviceList = mutableListOf<BluetoothDevice>()
    private var receiver: BroadcastReceiver? = null


    fun checkBluetooth() {
        _status.value = when {
            !repository.checkBluetoothSupported() -> "NOT supported"
            !repository.checkBluetoothEnabled() -> "Inactive"
            else -> "Active"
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

        // 🔥 stop previous scan safely
        receiver?.let { repository.stopScan(it) }
        receiver = null

        deviceList.clear()
        _devices.value = emptyList()

        _status.value = "Scanning for nearby AirChat nodes..."

        receiver = repository.startScan(
            onDeviceFound = { device ->
                Log.d("BT_SCAN", "VM received: ${device.name}")

                if (deviceList.none { it.address == device.address }) {
                    deviceList.add(device)
                    _devices.postValue(deviceList.toList())
                }
            },
            onScanFinished = {
                _isScanning.postValue(false)
                if (deviceList.isEmpty()) {
                    _status.postValue("Scan complete - no discoverable devices found")
                } else {
                    _status.postValue("Scan complete")
                }
            }
        )

        if (receiver == null) {
            _isScanning.value = false
            _status.value = "Scan could not start (check permissions/location)"
        } else {
            _isScanning.value = true
        }
    }

    fun stopScan() {

        receiver?.let {
            repository.stopScan(it)
            receiver = null
        }

        _isScanning.value = false
        _status.value = "Scan stopped"
    }


    override fun onCleared() {
        super.onCleared()
        receiver?.let { repository.stopScan(it) }
        _isScanning.value = false
    }
}