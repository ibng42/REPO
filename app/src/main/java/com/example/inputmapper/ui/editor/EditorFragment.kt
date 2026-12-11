package com.example.inputmapper.ui.editor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.inputmapper.databinding.FragmentEditorBinding

class EditorFragment : Fragment() {

    private var _binding: FragmentEditorBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnSave.setOnClickListener {
            Toast.makeText(requireContext(), "Editor save – Stage 3", Toast.LENGTH_SHORT).show()
        }
        binding.btnUndo.setOnClickListener {
            Toast.makeText(requireContext(), "Undo – Stage 3", Toast.LENGTH_SHORT).show()
        }
        binding.btnRedo.setOnClickListener {
            Toast.makeText(requireContext(), "Redo – Stage 3", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
