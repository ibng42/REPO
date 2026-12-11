package com.example.inputmapper.ui.keymaps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.inputmapper.databinding.FragmentKeymapsBinding
import kotlinx.coroutines.launch

class KeymapsFragment : Fragment() {

    private var _binding: FragmentKeymapsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: KeymapsViewModel by viewModels()
    private val adapter = KeymapsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKeymapsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvKeymaps.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKeymaps.adapter = adapter

        binding.fabCreate.setOnClickListener {
            viewModel.createSampleKeymap()
            Toast.makeText(requireContext(), "Created sample keymap", Toast.LENGTH_SHORT).show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.keymaps.collect { list ->
                    adapter.submit(list)
                    binding.tvEmpty.isVisible = list.isEmpty()
                    binding.rvKeymaps.isVisible = list.isNotEmpty()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
