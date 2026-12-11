package com.example.inputmapper.domain.model

enum class ServiceState {
    STOPPED,
    STARTING,
    RUNNING,
    ERROR
}

data class DeviceStatus(
    val keyboardConnected: Boolean = false,
    val keyboardName: String? = null,
    val mouseConnected: Boolean = false,
    val mouseName: String? = null
)

data class IntegrationStatus(
    val shizukuAvailable: Boolean = false,
    val shizukuPermissionGranted: Boolean = false,
    val adbConnected: Boolean = false,
    val message: String = "Not checked"
)
