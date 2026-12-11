package com.example.inputmapper.ui.keymaps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inputmapper.InputMapperApp
import com.example.inputmapper.data.database.entity.KeymapEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KeymapsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as InputMapperApp).keymapRepository

    val keymaps: StateFlow<List<KeymapEntity>> = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createSampleKeymap() {
        viewModelScope.launch {
            repo.create(
                name = "Sample Keymap ${System.currentTimeMillis() % 1000}",
                jsonContent = """{"version":1,"zones":[]}"""
            )
        }
    }
}
