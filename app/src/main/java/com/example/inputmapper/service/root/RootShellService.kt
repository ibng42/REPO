package com.example.inputmapper.service.root

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.example.inputmapper.root.RootShellSession

/** Bound service: owns one authorized root shell for the lifetime of active clients. */
class RootShellService : Service() {
    private val binder = LocalBinder()
    private var session: RootShellSession? = null

    inner class LocalBinder : Binder() {
        fun service(): RootShellService = this@RootShellService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun diagnostics(): List<RootShellSession.CommandResult> {
        val shell = session ?: RootShellSession().also { session = it }
        return shell.runDiagnostics()
    }

    fun isSessionAlive(): Boolean = session?.isAlive() == true

    fun closeSession() {
        session?.close()
        session = null
    }

    override fun onUnbind(intent: Intent?): Boolean {
        closeSession()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        closeSession()
        super.onDestroy()
    }
}
