package com.example.inputmapper

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.inputmapper.databinding.ActivityMainBinding
import com.example.inputmapper.input.InputEventHub

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val inputHub by lazy { InputEventHub.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbar.title = destination.label
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Observe for mapping / stats; do not consume so UI stays responsive
        inputHub.onKeyEvent(event)
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        inputHub.onGenericMotionEvent(event)
        return super.dispatchGenericMotionEvent(event)
    }
}
