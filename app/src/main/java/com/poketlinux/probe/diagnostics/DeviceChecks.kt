package com.poketlinux.probe.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.system.Os
import android.system.OsConstants
import com.poketlinux.probe.model.CheckResult
import com.poketlinux.probe.model.Status
import java.io.File

object DeviceChecks {
    fun run(context: Context): List<CheckResult> {
        val pc = DiagnosticsUtils.processContext()
        val now = DiagnosticsUtils.now()
        val list = mutableListOf<CheckResult>()

        list += CheckResult("device.manufacturer", "Fabricante", Build.MANUFACTURER, Status.CONFIRMED, "Build.MANUFACTURER", pc, now)
        list += CheckResult("device.model", "Modelo", Build.MODEL, Status.CONFIRMED, "Build.MODEL", pc, now)
        list += CheckResult("device.device", "Nombre de dispositivo", Build.DEVICE, Status.CONFIRMED, "Build.DEVICE", pc, now)
        list += CheckResult("device.android", "Android", "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})", Status.CONFIRMED, "Build.VERSION", pc, now)
        list += CheckResult("device.security_patch", "Parche de seguridad", Build.VERSION.SECURITY_PATCH, Status.CONFIRMED, "Build.VERSION.SECURITY_PATCH", pc, now)
        list += CheckResult("device.fingerprint", "Build fingerprint", Build.FINGERPRINT, Status.CONFIRMED, "Build.FINGERPRINT", pc, now)
        list += CheckResult("device.display_id", "Build display id", Build.DISPLAY, Status.CONFIRMED, "Build.DISPLAY", pc, now)

        val kernel = DiagnosticsUtils.readFirstLine("/proc/version")
        list += CheckResult("device.kernel", "Kernel (/proc/version)", kernel,
            if (kernel.startsWith("ERROR")) Status.ERROR else Status.CONFIRMED,
            "read /proc/version", pc, now,
            if (kernel.startsWith("ERROR")) kernel else null)

        list += CheckResult("device.abi", "ABI", Build.SUPPORTED_ABIS.joinToString(), Status.CONFIRMED, "Build.SUPPORTED_ABIS", pc, now)

        val pageSize = try { Os.sysconf(OsConstants._SC_PAGESIZE).toLong() } catch (e: Exception) { -1L }
        list += CheckResult("device.pagesize", "Tamaño de página (bytes)",
            if (pageSize > 0) pageSize.toString() else "no disponible",
            if (pageSize > 0) Status.CONFIRMED else Status.NOT_AVAILABLE,
            "Os.sysconf(_SC_PAGESIZE)", pc, now)

        val cpuInfo = DiagnosticsUtils.readText("/proc/cpuinfo")
        val cpuSummary = DiagnosticsUtils.summarizeCpu(cpuInfo)
        list += CheckResult("device.cpu", "CPU", cpuSummary, Status.CONFIRMED, "read /proc/cpuinfo", pc, now)

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        list += CheckResult("device.ram.total", "RAM total (bytes)", mi.totalMem.toString(), Status.CONFIRMED, "ActivityManager.MemoryInfo", pc, now)
        list += CheckResult("device.ram.avail", "RAM disponible (bytes)", mi.availMem.toString(), Status.CONFIRMED, "ActivityManager.MemoryInfo", pc, now)
        list += CheckResult("device.ram.low", "Sistema con poca RAM", mi.lowMemory.toString(), Status.CONFIRMED, "ActivityManager.MemoryInfo", pc, now)

        val statFs = StatFs(Environment.getDataDirectory().path)
        list += CheckResult("device.storage.total", "Almacenamiento /data total (bytes)", statFs.totalBytes.toString(), Status.CONFIRMED, "StatFs", pc, now)
        list += CheckResult("device.storage.avail", "Almacenamiento /data disponible (bytes)", statFs.availableBytes.toString(), Status.CONFIRMED, "StatFs", pc, now)
        list += CheckResult("device.storage.fs", "Sistema de archivos de /data", "no disponible (API no expone tipo)", Status.CONFIRMED, "StatFs", pc, now)

        val meminfo = DiagnosticsUtils.readText("/proc/meminfo")
        val memAvail = DiagnosticsUtils.extractMeminfo(meminfo, "MemAvailable")
        if (memAvail != null) {
            list += CheckResult("device.meminfo.available", "MemAvailable (/proc/meminfo)", memAvail, Status.CONFIRMED, "read /proc/meminfo", pc, now)
        }
        val swapTotal = DiagnosticsUtils.extractMeminfo(meminfo, "SwapTotal")
        if (swapTotal != null) {
            list += CheckResult("device.meminfo.swap", "SwapTotal (/proc/meminfo)", swapTotal, Status.CONFIRMED, "read /proc/meminfo", pc, now)
        }

        return list
    }
}
