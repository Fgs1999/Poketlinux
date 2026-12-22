package com.poketlinux.probe.diagnostics

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.system.Os
import com.poketlinux.probe.model.CheckResult
import com.poketlinux.probe.model.Status
import com.poketlinux.probe.shizuku.IProbeService
import com.poketlinux.probe.shizuku.ProbeUserService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

object ShizukuChecks {
    suspend fun run(context: Context): List<CheckResult> = withContext(Dispatchers.IO) {
        val pc = DiagnosticsUtils.processContext()
        val now = DiagnosticsUtils.now()
        val list = mutableListOf<CheckResult>()

        val available = try { Shizuku.pingBinder() } catch (e: Exception) { false }
        list += CheckResult("shizuku.available", "Shizuku disponible", available.toString(),
            if (available) Status.CONFIRMED else Status.NOT_AVAILABLE,
            "Shizuku.pingBinder", pc, now)

        if (!available) {
            list += CheckResult("shizuku.note", "Nota", "Shizuku no disponible o sin permiso. Conceda permiso y reintente.",
                Status.NOT_AVAILABLE, "Shizuku", pc, now)
            return@withContext list
        }

        val perm = try { Shizuku.checkSelfPermission() } catch (e: Exception) { PackageManager.PERMISSION_DENIED }
        list += CheckResult("shizuku.permission", "Permiso Shizuku",
            if (perm == PackageManager.PERMISSION_GRANTED) "CONCEDIDO" else "DENEGADO",
            if (perm == PackageManager.PERMISSION_GRANTED) Status.CONFIRMED else Status.ACCESS_DENIED,
            "Shizuku.checkSelfPermission", pc, now)

        if (perm != PackageManager.PERMISSION_GRANTED) {
            return@withContext list
        }

        val latch = CountDownLatch(1)
        var service: IProbeService? = null
        var bindError: String? = null
        val conn = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                service = IProbeService.Stub.asInterface(binder)
                latch.countDown()
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                service = null
            }
        }

        val args = try {
            Shizuku.UserServiceArgs(ComponentName(context, ProbeUserService::class.java))
                .daemon(false)
                .processNameSuffix("service")
                .debuggable(true)
                .version(1)
        } catch (e: Exception) {
            bindError = "args: ${e.javaClass.simpleName}: ${e.message}"
            null
        }

        if (args != null && bindError == null) {
            try {
                Shizuku.bindUserService(args, conn)
            } catch (e: Exception) {
                bindError = "bind: ${e.javaClass.simpleName}: ${e.message}"
            }
        }

        latch.await(10, TimeUnit.SECONDS)

        if (bindError != null) {
            list += CheckResult("shizuku.bind", "Vinculacion Shizuku", "ERROR $bindError", Status.ERROR,
                "Shizuku.bindUserService", pc, now, bindError)
            return@withContext list
        }

        val svc = service
        if (svc == null) {
            list += CheckResult("shizuku.bind", "Vinculacion Shizuku", "TIMEOUT (10s)", Status.ERROR,
                "Shizuku.bindUserService", pc, now, "no se conecto")
            return@withContext list
        }

        try {
            val shUid = svc.uid
            val shGid = svc.gid
            val shGroups = svc.groups?.joinToString(", ") ?: ""
            val shSelinux = svc.selinuxContext
            val shProcessContext = svc.processContext
            val normalUid = Os.getuid()
            val normalProcessContext = pc

            list += CheckResult("shizuku.uid", "Shizuku - UID", shUid.toString(), Status.CONFIRMED,
                "IProbeService.getUid", shProcessContext, now)
            list += CheckResult("shizuku.gid", "Shizuku - GID", shGid.toString(), Status.CONFIRMED,
                "IProbeService.getGid", shProcessContext, now)
            list += CheckResult("shizuku.groups", "Shizuku - grupos", shGroups, Status.CONFIRMED,
                "IProbeService.getGroups", shProcessContext, now)
            list += CheckResult("shizuku.selinux", "Shizuku - SELinux", shSelinux, Status.CONFIRMED,
                "IProbeService.getSelinuxContext", shProcessContext, now)
            list += CheckResult("shizuku.process_context", "Shizuku - contexto de proceso", shProcessContext, Status.CONFIRMED,
                "IProbeService.getProcessContext", shProcessContext, now)

            list += CheckResult("shizuku.compare.uid", "Comparacion UID",
                "normal=$normalUid shizuku=$shUid", Status.CONFIRMED,
                "comparacion de contextos", pc, now)
            list += CheckResult("shizuku.compare.context", "Comparacion de contextos",
                "normal=[$normalProcessContext] shizuku=[$shProcessContext]",
                if (normalProcessContext != shProcessContext) Status.CONFIRMED else Status.PENDING,
                "comparacion de contextos", pc, now)

            // Check nodes under shizuku context
            for (path in listOf("/dev/mali0", "/dev/dri/card0")) {
                val r = svc.statPath(path)
                val status = if (r.startsWith("NO_EXISTE")) Status.NOT_AVAILABLE
                    else if (r.startsWith("ERROR")) Status.ERROR
                    else Status.CONFIRMED
                list += CheckResult("shizuku.node.$path", "Shizuku - nodo $path", r, status,
                    "IProbeService.statPath", shProcessContext, now)
            }
        } catch (e: Exception) {
            list += CheckResult("shizuku.call", "Llamada Shizuku", "ERROR ${e.javaClass.simpleName}: ${e.message}",
                Status.ERROR, "IProbeService", pc, now, e.message)
        } finally {
            try {
                args?.let { Shizuku.unbindUserService(it, conn, true) }
            } catch (_: Exception) {
            }
        }

        return@withContext list
    }
}
