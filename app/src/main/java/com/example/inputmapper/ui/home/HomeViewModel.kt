package com.example.inputmapper.ui.home

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inputmapper.InputMapperApp
import com.example.inputmapper.domain.model.DeviceStatus
import com.example.inputmapper.domain.model.IntegrationStatus
import com.example.inputmapper.domain.model.ServiceState
import com.example.inputmapper.service.foreground.InputMapperService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val serviceState: ServiceState = ServiceState.STOPPED,
    val integration: IntegrationStatus = IntegrationStatus(),
    val devices: DeviceStatus = DeviceStatus(),
    val activeGameName: String = "None",
    val activeKeymapName: String = "None"
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                serviceState = InputMapperService.currentState,
                // Stage 1: placeholders – real checks in Stage 7
                integration = IntegrationStatus(
                    shizukuAvailable = false,
                    shizukuPermissionGranted = false,
                    adbConnected = false,
                    message = "Shizuku/ADB integration arrives in Stage 7"
                ),
                devices = DeviceStatus(), // Stage 2
                activeGameName = "None",
                activeKeymapName = "None"
            )
        }
    }

    fun startService() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, InputMapperService::class.java)
        ContextCompat.startForegroundService(ctx, intent)
        _uiState.value = _uiState.value.copy(serviceState = ServiceState.RUNNING)
    }

    fun stopService() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, InputMapperService::class.java).apply {
            action = InputMapperService.ACTION_STOP
        }
        ctx.startService(intent)
        _uiState.value = _uiState.value.copy(serviceState = ServiceState.STOPPED)
    }
}
