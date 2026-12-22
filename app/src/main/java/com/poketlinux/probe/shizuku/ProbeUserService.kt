package com.poketlinux.probe.shizuku

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import android.system.Os
import java.io.File

class ProbeUserService : Service() {
    private val binder = object : IProbeService.Stub() {
        override fun getUid(): Int = Os.getuid()
        override fun getGid(): Int = Os.getgid()
        override fun getGroups(): IntArray {
            val status = readText("/proc/self/status")
            val line = status.lines().firstOrNull { it.trim().startsWith("Groups:") } ?: return intArrayOf()
            return line.substringAfter(":").trim().split(Regex("\\s+")).filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }.toIntArray()
        }
        override fun getSelinuxContext(): String = readText("/proc/self/attr/current")
        override fun getProcessContext(): String {
            return try {
                "uid=${Os.getuid()} gid=${Os.getgid()} pid=${Process.myPid()} selinux=${readText("/proc/self/attr/current")}"
            } catch (e: Exception) {
                "uid=? gid=? pid=${Process.myPid()}"
            }
        }
        override fun statPath(path: String): String {
            val f = File(path)
            if (!f.exists()) return "NO_EXISTE"
            return try {
                val st = Os.stat(path)
                "EXISTE mode=${st.st_mode.toString(8)} uid=${st.st_uid} gid=${st.st_gid} size=${st.st_size}"
            } catch (e: Exception) {
                "ERROR ${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private fun readText(p: String): String = try {
        File(p).readText().trim()
    } catch (e: Exception) {
        "no disponible: ${e.javaClass.simpleName}: ${e.message}"
    }
}
