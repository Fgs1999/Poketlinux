package com.poketlinux.probe.diagnostics

import android.content.Context
import android.os.Process
import android.system.Os
import java.io.File

object DiagnosticsUtils {
    fun processContext(): String {
        return try {
            "uid=${Os.getuid()} gid=${Os.getgid()} pid=${Process.myPid()} selinux=${readText("/proc/self/attr/current")}"
        } catch (e: Exception) {
            "uid=? gid=? pid=${Process.myPid()}"
        }
    }

    fun readText(path: String): String {
        return try {
            File(path).readText().trim()
        } catch (e: Exception) {
            "ERROR: ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    fun readFirstLine(path: String): String {
        return try {
            File(path).bufferedReader().use { it.readLine() ?: "" }.trim()
        } catch (e: Exception) {
            "ERROR: ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    fun now(): Long = System.currentTimeMillis()

    fun tryOpenReadOnly(path: String): String {
        return try {
            val fd = Os.open(path, android.system.OsConstants.O_RDONLY, 0)
            Os.close(fd)
            "APERTURA_LECTURA_OK"
        } catch (e: Exception) {
            "APERTURA_NO_PERMITIDA: ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    fun formatBytes(bytes: Long): String = bytes.toString()

    // Pure, testable helpers

    fun summarizeCpu(cpuInfo: String): String {
        if (cpuInfo.startsWith("ERROR")) return cpuInfo
        val processors = cpuInfo.lines().count { it.trim().startsWith("processor") }
        val hardware = cpuInfo.lines().firstOrNull { it.trim().startsWith("Hardware") }?.substringAfter(":")?.trim()
        val parts = cpuInfo.lines().mapNotNull { line ->
            if (line.trim().startsWith("CPU part")) line.substringAfter(":").trim() else null
        }.distinct()
        val sb = StringBuilder()
        sb.append("nucleos=$processors")
        if (parts.isNotEmpty()) sb.append(" parts=${parts.joinToString()}")
        if (!hardware.isNullOrBlank()) sb.append(" hardware=$hardware")
        return sb.toString()
    }

    fun extractMeminfo(text: String, key: String): String? {
        val line = text.lines().firstOrNull { it.trim().startsWith(key) } ?: return null
        return line.substringAfter(":").trim()
    }

    fun parseGroups(statusText: String): List<Int> {
        val line = statusText.lines().firstOrNull { it.trim().startsWith("Groups:") } ?: return emptyList()
        return line.substringAfter(":").trim().split(Regex("\\s+")).filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }
    }

    fun parseProcField(statusText: String, field: String): String? {
        val line = statusText.lines().firstOrNull { it.trim().startsWith(field) } ?: return null
        return line.substringAfter(":").trim()
    }

    fun parseCap(statusText: String, field: String): String {
        return parseProcField(statusText, field) ?: "no disponible"
    }

    fun parseSeccomp(statusText: String): String {
        return parseProcField(statusText, "Seccomp:") ?: "no disponible"
    }
}
