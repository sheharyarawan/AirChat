package com.example.airchat.ui.bluetooth

import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.airchat.R
import com.example.airchat.viewmodel.BluetoothViewModel

class BluetoothSetupFragment : Fragment(R.layout.fragment_bluetooth_setup) {

    private val viewModel: BluetoothViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar =
            view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(toolbar)

        activity.supportActionBar?.setDisplayShowTitleEnabled(false)

        setHasOptionsMenu(true)

        val btnCheck = view.findViewById<Button>(R.id.CheckStatusBtn)
        val statusBluetooth = view.findViewById<TextView>(R.id.statusBluetooth)

        viewModel.status.observe(viewLifecycleOwner) { value ->
            statusBluetooth.text = value
        }

        btnCheck.setOnClickListener {
            viewModel.checkBluetooth()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.toolbar_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {

            R.id.action_settings -> {


                findNavController().navigate(R.id.settingsFragment)

                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}