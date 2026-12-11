package com.example.inputmapper.ui.keymaps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inputmapper.InputMapperApp
import com.example.inputmapper.data.database.entity.KeymapEntity
import com.example.inputmapper.mapping.KeymapJson
import com.example.inputmapper.mapping.zones.KeymapDocument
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
            val doc = KeymapDocument(name = "Keymap ${System.currentTimeMillis() % 10000}")
            val json = KeymapJson.toJson(doc)
            repo.create(doc.name, null, json)
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repo.delete(id) }
    }
}
