package com.example.airchat.adapter

import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.airchat.R

class DeviceAdapter(
    private var devices: List<BluetoothDevice>,
    private val onClick: (BluetoothDevice) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder>() {

    class DeviceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.deviceName)
        val address: TextView = view.findViewById(R.id.deviceAddress)
        val rssi: TextView = view.findViewById(R.id.deviceRssi)
        val icon: ImageView = view.findViewById(R.id.deviceIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_device, parent, false)

        return DeviceViewHolder(view)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {

        val device = devices[position]

        holder.name.text = device.name ?: "Unknown Device"
        holder.address.text = device.address
        holder.rssi.text = "-- dBm"
        holder.icon.setImageResource(resolveDeviceIcon(device))

        holder.itemView.setOnClickListener {
            onClick(device)
        }
    }

    override fun getItemCount(): Int = devices.size

    fun updateList(newList: List<BluetoothDevice>) {
        devices = newList
        notifyDataSetChanged()
    }

    private fun resolveDeviceIcon(device: BluetoothDevice): Int {
        val majorClass = device.bluetoothClass?.majorDeviceClass
        return when (majorClass) {
            BluetoothClass.Device.Major.PHONE -> android.R.drawable.ic_menu_call
            BluetoothClass.Device.Major.COMPUTER -> android.R.drawable.ic_menu_manage
            else -> android.R.drawable.stat_sys_data_bluetooth
        }
    }
}