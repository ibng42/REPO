package com.example.inputmapper.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.inputmapper.BuildConfig
import com.example.inputmapper.R
import com.example.inputmapper.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvVersion.text = getString(
            R.string.settings_about_version,
            BuildConfig.VERSION_NAME
        )

        val soon = { Toast.makeText(requireContext(), "Detailed settings – later stages", Toast.LENGTH_SHORT).show() }
        binding.cardGeneral.setOnClickListener { soon() }
        binding.cardInput.setOnClickListener { soon() }
        binding.cardMouse.setOnClickListener { soon() }
        binding.cardCursor.setOnClickListener { soon() }
        binding.cardOverlay.setOnClickListener { soon() }
        binding.cardAdb.setOnClickListener { soon() }
        binding.cardBackup.setOnClickListener { soon() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
