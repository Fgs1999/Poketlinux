package com.poketlinux.probe.diagnostics

import android.os.Process
import android.system.Os
import com.poketlinux.probe.model.CheckResult
import com.poketlinux.probe.model.Status
import java.io.File

object ProcessChecks {
    fun run(): List<CheckResult> {
        val pc = DiagnosticsUtils.processContext()
        val now = DiagnosticsUtils.now()
        val list = mutableListOf<CheckResult>()

        list += CheckResult("proc.uid", "UID", Os.getuid().toString(), Status.CONFIRMED, "Os.getuid", pc, now)
        list += CheckResult("proc.gid", "GID", Os.getgid().toString(), Status.CONFIRMED, "Os.getgid", pc, now)
        list += CheckResult("proc.pid", "PID", Process.myPid().toString(), Status.CONFIRMED, "Process.myPid", pc, now)

        val statusText = DiagnosticsUtils.readText("/proc/self/status")
        val groups = DiagnosticsUtils.parseGroups(statusText)
        val groupsStr = if (groups.isEmpty()) "no disponible" else groups.joinToString(", ")
        list += CheckResult("proc.groups", "Grupos suplementarios", groupsStr,
            if (groupsStr == "no disponible") Status.NOT_AVAILABLE else Status.CONFIRMED,
            "read /proc/self/status (Groups:)", pc, now)

        val selinux = DiagnosticsUtils.readText("/proc/self/attr/current")
        list += CheckResult("proc.selinux", "Contexto SELinux", selinux,
            if (selinux.startsWith("ERROR")) Status.ERROR else Status.CONFIRMED,
            "read /proc/self/attr/current", pc, now, if (selinux.startsWith("ERROR")) selinux else null)

        val capEff = DiagnosticsUtils.parseCap(statusText, "CapEff:")
        val capBnd = DiagnosticsUtils.parseCap(statusText, "CapBnd:")
        val seccomp = DiagnosticsUtils.parseProcField(statusText, "Seccomp:") ?: "no disponible"
        list += CheckResult("proc.capEff", "CapEff", capEff, Status.CONFIRMED, "read /proc/self/status", pc, now)
        list += CheckResult("proc.capBnd", "CapBnd", capBnd, Status.CONFIRMED, "read /proc/self/status", pc, now)
        list += CheckResult("proc.seccomp", "Seccomp", seccomp, Status.CONFIRMED, "read /proc/self/status", pc, now)

        val cwd = try { Os.readlink("/proc/self/cwd") } catch (e: Exception) { "ERROR: ${e.message}" }
        list += CheckResult("proc.cwd", "Directorio de trabajo", cwd,
            if (cwd.startsWith("ERROR")) Status.ERROR else Status.CONFIRMED,
            "Os.readlink(/proc/self/cwd)", pc, now, if (cwd.startsWith("ERROR")) cwd else null)

        val envCount = System.getenv().size
        val envNames = System.getenv().keys.sorted().joinToString(", ")
        list += CheckResult("proc.env", "Variables de entorno ($envCount)", envNames, Status.CONFIRMED, "System.getenv", pc, now)

        val dalvik = System.getProperty("java.vm.version") ?: "desconocido"
        list += CheckResult("proc.vm", "Version VM", dalvik, Status.CONFIRMED, "System.getProperty(java.vm.version)", pc, now)

        return list
    }
}
