package com.poketlinux.host

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var outputText: TextView
    private lateinit var manager: ShrootManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        outputText = findViewById(R.id.outputText)
        manager = ShrootManager(this)

        findViewById<Button>(R.id.btnInit).setOnClickListener {
            lifecycleScope.launch {
                statusText.text = getString(R.string.status_running)
                appendOutput("=== Inicializar Shroot ===")
                val r = manager.extractBundle()
                appendOutput(r.toString())
                statusText.text = if (r.isSuccess) getString(R.string.status_ready) else getString(R.string.status_error)
            }
        }

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            lifecycleScope.launch {
                statusText.text = getString(R.string.status_running)
                appendOutput("=== Instalar Debian (puede tardar) ===")
                val r = manager.installDebian()
                appendOutput("exit=${r.exitCode}")
                appendOutput(r.stdout)
                if (r.stderr.isNotBlank()) appendOutput("STDERR: ${r.stderr}")
                statusText.text = if (r.success) getString(R.string.status_ready) else getString(R.string.status_error)
            }
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            lifecycleScope.launch {
                appendOutput("=== Detener (placeholder) ===")
                appendOutput("Shroot no mantiene daemon; la sesion termina al cerrar el proceso.")
                statusText.text = getString(R.string.status_idle)
            }
        }

        findViewById<Button>(R.id.btnStatus).setOnClickListener {
            lifecycleScope.launch {
                appendOutput("=== Estado ===")
                appendOutput("bundle extraido: ${manager.isBundleExtracted()}")
                val r = manager.runShroot("--version")
                appendOutput("shroot --version: exit=${r.exitCode}")
                appendOutput(r.stdout)
                if (r.stderr.isNotBlank()) appendOutput("STDERR: ${r.stderr}")
            }
        }

        findViewById<Button>(R.id.btnChecks).setOnClickListener {
            lifecycleScope.launch {
                statusText.text = getString(R.string.status_running)
                appendOutput("=== Fase A: comandos de prueba ===")
                if (!manager.isBundleExtracted()) {
                    appendOutput("ERROR: bundle no extraido. Inicialice primero.")
                    statusText.text = getString(R.string.status_error)
                    return@launch
                }
                val results = manager.runPhaseAChecks()
                for ((cmd, r) in results) {
                    appendOutput("--- $cmd ---")
                    appendOutput("exit=${r.exitCode}")
                    appendOutput(r.stdout)
                    if (r.stderr.isNotBlank()) appendOutput("STDERR: ${r.stderr}")
                }
                statusText.text = getString(R.string.status_ready)
            }
        }
    }

    private fun appendOutput(text: String) {
        outputText.append(text + "\n")
    }
}
