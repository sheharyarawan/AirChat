package com.example.airchat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.airchat.ui.bluetooth.BluetoothSetupFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host, BluetoothSetupFragment())
            .commit()
    }
}