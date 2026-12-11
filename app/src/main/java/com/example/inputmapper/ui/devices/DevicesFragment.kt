package com.example.inputmapper.ui.devices

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.inputmapper.R
import com.example.inputmapper.databinding.FragmentDevicesBinding

class DevicesFragment : Fragment() {

    private var _binding: FragmentDevicesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDevicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Stage 2 will implement real InputDevice detection
        binding.tvKeyboard.text = getString(R.string.devices_none)
        binding.tvMouse.text = getString(R.string.devices_none)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
