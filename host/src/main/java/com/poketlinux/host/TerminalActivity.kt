package com.poketlinux.host

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TerminalActivity : AppCompatActivity() {

    private lateinit var outputText: TextView
    private lateinit var inputText: EditText
    private lateinit var scrollOutput: ScrollView
    private lateinit var manager: ShrootManager

    private var process: Process? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terminal)

        outputText = findViewById(R.id.outputText)
        inputText = findViewById(R.id.inputText)
        scrollOutput = findViewById(R.id.scrollOutput)
        manager = ShrootManager(this)

        findViewById<Button>(R.id.btnSend).setOnClickListener { sendCommand() }
        findViewById<Button>(R.id.btnLogout).setOnClickListener { logout() }
        inputText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE) {
                sendCommand()
                true
            } else {
                false
            }
        }

        startTerminal()
    }

    private fun appendOutput(text: String) {
        runOnUiThread {
            outputText.append(text)
            scrollOutput.post { scrollOutput.fullScroll(ScrollView.FOCUS_DOWN) }
        }
    }

    private fun startTerminal() {
        lifecycleScope.launch(Dispatchers.IO) {
            appendOutput("Iniciando Debian…\n")
            val shell = manager.availableShell()
            appendOutput("Shell: $shell\n")
            val args = listOf(manager.shrootExecutable().absolutePath) + listOf("exec", "debian", "--", shell, "-i")
            try {
                val pb = ProcessBuilder(args)
                pb.directory(manager.shrootDir)
                pb.environment()["HOME"] = filesDir.absolutePath
                pb.redirectErrorStream(false)
                val proc = pb.start()
                process = proc

                val outThread = Thread {
                    try {
                        proc.inputStream.bufferedReader().forEachLine { line ->
                            appendOutput(line + "\n")
                        }
                    } catch (_: Exception) {
                    }
                }
                val errThread = Thread {
                    try {
                        proc.errorStream.bufferedReader().forEachLine { line ->
                            appendOutput(line + "\n")
                        }
                    } catch (_: Exception) {
                    }
                }
                outThread.start()
                errThread.start()

                val code = proc.waitFor()
                outThread.join(1000)
                errThread.join(1000)
                appendOutput("\n[Proceso terminado, código $code]\n")
                runOnUiThread { finish() }
            } catch (e: Exception) {
                appendOutput("ERROR: ${e.javaClass.simpleName}: ${e.message}\n")
            }
        }
    }

    private fun sendCommand() {
        val text = inputText.text.toString()
        if (text.isBlank()) return
        inputText.setText("")
        lifecycleScope.launch(Dispatchers.IO) {
            appendOutput("$text\n")
            try {
                val os = process?.outputStream
                if (os != null) {
                    os.write((text + "\n").toByteArray())
                    os.flush()
                }
            } catch (e: Exception) {
                appendOutput("ERROR enviando: ${e.message}\n")
            }
        }
    }

    private fun logout() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                process?.destroyForcibly()
            } catch (_: Exception) {
            }
        }
        finish()
    }

    override fun onBackPressed() {
        logout()
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            process?.destroyForcibly()
        } catch (_: Exception) {
        }
    }
}