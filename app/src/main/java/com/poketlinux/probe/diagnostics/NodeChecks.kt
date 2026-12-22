package com.poketlinux.probe.diagnostics

import android.system.Os
import com.poketlinux.probe.model.CheckResult
import com.poketlinux.probe.model.Status
import java.io.File

object NodeChecks {
    private val NODES = listOf("/dev/mali0", "/dev/dri/card0", "/dev/dma_heap", "/dev/ion")

    /** Pure classifier for a node check; testable without a device. */
    fun classify(exists: Boolean, statIsError: Boolean, openIsDenied: Boolean): Status {
        return when {
            !exists -> Status.NOT_AVAILABLE
            statIsError -> Status.ERROR
            openIsDenied -> Status.ACCESS_DENIED
            else -> Status.CONFIRMED
        }
    }

    fun run(): List<CheckResult> {
        val pc = DiagnosticsUtils.processContext()
        val now = DiagnosticsUtils.now()
        val list = mutableListOf<CheckResult>()

        for (path in NODES) {
            val f = File(path)
            val exists = if (path == "/dev/dma_heap") f.isDirectory else f.exists()
            val statStr = stat(path, exists)
            val openStr = if (path == "/dev/dma_heap" || !exists) "NO_APLICA" else DiagnosticsUtils.tryOpenReadOnly(path)

            val status = classify(exists, statStr.startsWith("ERROR"), openStr.startsWith("APERTURA_NO_PERMITIDA"))

            list += CheckResult("node.$path", "Nodo $path", "existe=$exists stat=$statStr apertura=$openStr",
                status, "File.exists + Os.stat + open(O_RDONLY)", pc, now,
                if (statStr.startsWith("ERROR")) statStr else null)
        }

        // List dma_heap entries
        val dmaDir = File("/dev/dma_heap")
        if (dmaDir.isDirectory) {
            val entries = dmaDir.listFiles()?.map { it.name }?.sorted()?.joinToString(", ") ?: ""
            list += CheckResult("node.dma_heap.entries", "Entradas /dev/dma_heap", entries, Status.CONFIRMED, "File.listFiles", pc, now)
        }

        // SELinux context of process
        val ctx = DiagnosticsUtils.readText("/proc/self/attr/current")
        list += CheckResult("node.selinux.process", "Contexto SELinux del proceso", ctx,
            if (ctx.startsWith("ERROR")) Status.ERROR else Status.CONFIRMED,
            "read /proc/self/attr/current", pc, now,
            if (ctx.startsWith("ERROR")) ctx else null)

        return list
    }

    private fun stat(path: String, exists: Boolean): String {
        if (!exists) return "NO_EXISTE"
        return try {
            val st = Os.stat(path)
            "mode=${st.st_mode.toString(8)} uid=${st.st_uid} gid=${st.st_gid}"
        } catch (e: Exception) {
            "ERROR: ${e.javaClass.simpleName}: ${e.message}"
        }
    }
}
