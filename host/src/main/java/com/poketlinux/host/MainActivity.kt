package com.poketlinux.host

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var outputText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnInstall: Button
    private lateinit var btnOn: Button
    private lateinit var manager: ShrootManager

    private val prefs by lazy { getSharedPreferences("poketlinux_state", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        outputText = findViewById(R.id.outputText)
        progressBar = findViewById(R.id.progressBar)
        btnInstall = findViewById(R.id.btnInstall)
        btnOn = findViewById(R.id.btnOn)
        manager = ShrootManager(this)

        updateState()

        btnInstall.setOnClickListener { startInstall() }
        btnOn.setOnClickListener {
            startActivity(Intent(this, TerminalActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateState()
    }

    private fun updateState() {
        val installed = prefs.getBoolean("debian_installed", false)
        btnOn.isEnabled = installed
        statusText.text = if (installed) {
            getString(R.string.status_installed)
        } else {
            getString(R.string.status_not_installed)
        }
    }

    private fun appendOutput(text: String) {
        outputText.append(text + "\n")
    }

    private fun startInstall() {
        btnInstall.isEnabled = false
        btnOn.isEnabled = false
        progressBar.visibility = View.VISIBLE
        outputText.text = ""
        lifecycleScope.launch {
            val result = manager.installAll { stage ->
                runOnUiThread {
                    statusText.text = stage
                    appendOutput(stage)
                }
            }
            withContext(Dispatchers.Main) {
                progressBar.visibility = View.GONE
                btnInstall.isEnabled = true
                if (result.isSuccess) {
                    prefs.edit().putBoolean("debian_installed", true).apply()
                    updateState()
                    appendOutput("Instalación satisfactoria.")
                } else {
                    statusText.text = getString(R.string.status_error)
                    appendOutput("ERROR: ${result.exceptionOrNull()?.message}")
                }
            }
        }
    }
}