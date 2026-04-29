package com.example.airchat.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.airchat.data.repository.BluetoothRepository

class BluetoothViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BluetoothRepository(application)

    // Internal mutable state
    private val _status = MutableLiveData<String>()

    // External read-only state (IMPORTANT BEST PRACTICE)
    val status: LiveData<String> get() = _status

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
}