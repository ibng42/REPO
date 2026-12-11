package com.example.inputmapper.input

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Receives hardware key events across apps after the user explicitly enables
 * InputMapper in Android Accessibility settings. Events are observed only;
 * this service never consumes or suppresses the user's key presses.
 */
class GlobalKeyCaptureService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        isConnected = true
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        // Keep key-down and key-up so the mapping engine can track key state.
        InputEventHub.getInstance().onKeyEvent(event)
        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        isConnected = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isConnected: Boolean = false
            private set
    }
}
