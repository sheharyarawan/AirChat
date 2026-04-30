package com.example.airchat.ui.bluetooth

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.airchat.adapter.DeviceAdapter
import com.example.airchat.databinding.FragmentDeviceListBinding
import com.example.airchat.viewmodel.BluetoothViewModel

class DeviceListFragment : Fragment() {

    private var _binding: FragmentDeviceListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BluetoothViewModel by viewModels()
    private lateinit var adapter: DeviceAdapter


    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                result[Manifest.permission.BLUETOOTH_SCAN] == true &&
                    result[Manifest.permission.BLUETOOTH_CONNECT] == true
            } else {
                result[Manifest.permission.ACCESS_FINE_LOCATION] == true
            }

            if (granted) {
                viewModel.startScan()
            } else {
                Toast.makeText(requireContext(), "Permissions required", Toast.LENGTH_SHORT).show()
            }
        }


    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceListBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar2)
        activity.supportActionBar?.setDisplayShowTitleEnabled(false)

        // Recycler
        adapter = DeviceAdapter(emptyList()) { }
        binding.deviceListRV.layoutManager = LinearLayoutManager(requireContext())
        binding.deviceListRV.adapter = adapter


        // Observe devices
        viewModel.devices.observe(viewLifecycleOwner) { list ->
            adapter.updateList(list)
            binding.deviceListNumberTV.text = "${list.size} Found"
        }

        viewModel.status.observe(viewLifecycleOwner) { text ->
            binding.scanStatusBtn.text = text
        }

        viewModel.isScanning.observe(viewLifecycleOwner) { scanning ->
            binding.ScanDevicesBtn.text = "Scan Devices"
        }


        // Scan button
        binding.ScanDevicesBtn.setOnClickListener {

            val permissions =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    )
                } else {
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                }

            permissionLauncher.launch(permissions)
        }
    }


    override fun onStop() {
        super.onStop()
        viewModel.stopScan()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}