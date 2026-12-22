package com.poketlinux.probe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.poketlinux.probe.diagnostics.DeviceChecks
import com.poketlinux.probe.diagnostics.DiagnosticsUtils
import com.poketlinux.probe.diagnostics.GraphicsChecks
import com.poketlinux.probe.diagnostics.NodeChecks
import com.poketlinux.probe.diagnostics.ProcessChecks
import com.poketlinux.probe.diagnostics.ShizukuChecks
import com.poketlinux.probe.model.ProbeReport
import com.poketlinux.probe.model.Section
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProbeViewModel(app: Application) : AndroidViewModel(app) {
    private val _report = MutableStateFlow<ProbeReport?>(null)
    val report: StateFlow<ProbeReport?> = _report.asStateFlow()

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    fun runAll() {
        viewModelScope.launch {
            _running.value = true
            val ctx = getApplication<Application>()
            val sections = listOf(
                Section("Dispositivo", DeviceChecks.run(ctx)),
                Section("Graficos", GraphicsChecks.run(ctx) + NodeChecks.run()),
                Section("Seguridad", ProcessChecks.run() + ShizukuChecks.run(ctx)),
            )
            _report.value = ProbeReport(sections, DiagnosticsUtils.now())
            _running.value = false
        }
    }

    fun exportText(): String {
        val r = _report.value ?: return "Sin resultados."
        val sb = StringBuilder()
        sb.appendLine("POKETLINUX_PROBE_REPORT")
        sb.appendLine("Generado: ${r.generatedAt}")
        sb.appendLine()
        for (s in r.sections) {
            sb.appendLine("== ${s.name} ==")
            for (c in s.checks) {
                sb.appendLine("${c.id} | ${c.title} | ${c.value} | ${c.status.label} | metodo=${c.method} | ctx=${c.processContext} | fecha=${c.timestamp}")
                if (c.error != null) sb.appendLine("   error=${c.error}")
            }
            sb.appendLine()
        }
        sb.appendLine("Conclusiones tecnicas:")
        sb.appendLine("- Los resultados provienen del proceso normal de la APK salvo los marcados como Shizuku.")
        sb.appendLine("- Ningun resultado valida PanVK, Kbase ioctl, Debian, Shroot o PRoot.")
        return sb.toString()
    }
}
