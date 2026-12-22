package com.poketlinux.host

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class ShrootManager(private val context: Context) {

    val shrootDir: File = File(context.filesDir, "shroot")
    private val shrootBin: File = File(shrootDir, "bin/shroot")
    private val bundleFile: File = File(context.filesDir, "shroot-bundle.tar.gz")
    private val bundleTmp: File = File(context.filesDir, "shroot-bundle.tar.gz.part")
    private val shrootTmpDir: File = File(context.filesDir, "shroot-tmp")

    private val bundleUrl =
        "https://github.com/mekhontsev/shroot/releases/download/v1.2.0/shroot-1.2.0-android-aarch64.tar.gz"
    private val expectedBundleSha256 =
        "75678a85fe401648c1b496cd541c62354a3c1634a0f2b879c8370d97ba38c571"

    val requiredFreeBytes: Long = 3L * 1024 * 1024 * 1024

    fun shrootExecutable(): File = shrootBin

    fun isBundleExtracted(): Boolean = shrootBin.exists() && shrootBin.canExecute()

    fun availableBytes(): Long {
        val stat = StatFs(context.filesDir.absolutePath)
        return stat.availableBytes
    }

    suspend fun checkConnectivity(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork
            val caps = network?.let { cm.getNetworkCapabilities(it) }
            if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return@withContext Result.failure(Exception("Sin conectividad a Internet"))
            }
            val conn = URL(bundleUrl).openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.requestMethod = "HEAD"
            conn.connect()
            val code = conn.responseCode
            conn.disconnect()
            if (code in 200..399) Result.success(Unit)
            else Result.failure(Exception("Servidor no disponible (HTTP $code)"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadBundle(onProgress: (String) -> Unit = {}): Result<Unit> =
        withContext(Dispatchers.IO) {
            var attempt = 0
            val maxAttempts = 3
            while (attempt < maxAttempts) {
                attempt++
                try {
                    onProgress("Descargando Shroot 1.2.0 (intento $attempt/$maxAttempts)…")
                    var downloaded = if (bundleTmp.exists()) bundleTmp.length() else 0L
                    val conn = URL(bundleUrl).openConnection() as HttpURLConnection
                    conn.connectTimeout = 30_000
                    conn.readTimeout = 120_000
                    if (downloaded > 0) {
                        conn.setRequestProperty("Range", "bytes=$downloaded-")
                    }
                    conn.connect()
                    val code = conn.responseCode
                    val append = code == 206
                    if (!append) {
                        bundleTmp.delete()
                        downloaded = 0L
                    }
                    if (code !in listOf(200, 206)) {
                        conn.disconnect()
                        throw Exception("HTTP $code al descargar")
                    }
                    val total = conn.contentLengthLong
                    val input = conn.inputStream
                    val out = FileOutputStream(bundleTmp, append)
                    val buffer = ByteArray(8192)
                    var read: Int
                    var count = downloaded
                    while (input.read(buffer).also { read = it } != -1) {
                        out.write(buffer, 0, read)
                        count += read
                        if (total > 0) {
                            val pct = (count * 100 / (if (append) (total + downloaded) else total)).toInt()
                            onProgress("Descargando Shroot 1.2.0… $pct%")
                        }
                    }
                    out.close()
                    input.close()
                    conn.disconnect()

                    if (!bundleTmp.exists() || bundleTmp.length() == 0L) {
                        throw Exception("Archivo descargado vacío")
                    }
                    onProgress("Verificando integridad SHA-256…")
                    val hash = sha256(bundleTmp)
                    if (hash != expectedBundleSha256) {
                        bundleTmp.delete()
                        throw Exception("SHA-256 no coincide (esperado $expectedBundleSha256, obtenido $hash)")
                    }
                    if (bundleFile.exists()) bundleFile.delete()
                    if (!bundleTmp.renameTo(bundleFile)) {
                        bundleTmp.copyTo(bundleFile, overwrite = true)
                        bundleTmp.delete()
                    }
                    onProgress("Descarga verificada.")
                    return@withContext Result.success(Unit)
                } catch (e: Exception) {
                    Log.e(TAG, "downloadBundle attempt $attempt failed", e)
                    onProgress("Fallo en descarga: ${e.message}")
                    if (attempt >= maxAttempts) {
                        return@withContext Result.failure(e)
                    }
                    delay(2000L * attempt)
                }
            }
            Result.failure(Exception("Descarga fallida"))
        }

    suspend fun extractBundle(onProgress: (String) -> Unit = {}): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                if (isBundleExtracted()) {
                    onProgress("Shroot ya extraído.")
                    return@withContext Result.success(Unit)
                }
                if (!bundleFile.exists()) {
                    return@withContext Result.failure(Exception("Bundle no encontrado. Descargue primero."))
                }
                val hash = sha256(bundleFile)
                if (hash != expectedBundleSha256) {
                    return@withContext Result.failure(Exception("Bundle corrupto (SHA-256 no coincide)"))
                }
                onProgress("Extrayendo Shroot…")
                shrootTmpDir.deleteRecursively()
                shrootTmpDir.mkdirs()
                val proc = ProcessBuilder(
                    "tar", "-xzf", bundleFile.absolutePath,
                    "-C", shrootTmpDir.absolutePath, "--strip-components=1"
                ).start()
                val finished = proc.waitFor(300, java.util.concurrent.TimeUnit.SECONDS)
                if (!finished) {
                    proc.destroyForcibly()
                    return@withContext Result.failure(Exception("Timeout al extraer bundle"))
                }
                if (proc.exitValue() != 0) {
                    val err = proc.errorStream.bufferedReader().readText()
                    shrootTmpDir.deleteRecursively()
                    return@withContext Result.failure(Exception("tar falló: $err"))
                }
                shrootDir.deleteRecursively()
                if (!shrootTmpDir.renameTo(shrootDir)) {
                    // Fallback copy
                    shrootTmpDir.copyRecursively(shrootDir)
                    shrootTmpDir.deleteRecursively()
                }
                File(shrootDir, "bin/shroot").setExecutable(true, false)
                File(shrootDir, "libexec/shroot").listFiles()?.forEach { f ->
                    f.setExecutable(true, false)
                }
                bundleFile.delete()
                if (!isBundleExtracted()) {
                    return@withContext Result.failure(Exception("Bundle extraído pero shroot no ejecutable"))
                }
                onProgress("Shroot extraído correctamente.")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "extractBundle failed", e)
                Result.failure(e)
            }
        }

    suspend fun verifyShroot(): Result<String> = withContext(Dispatchers.IO) {
        val r = runShroot("--version", timeoutMs = 30_000)
        if (r.success) Result.success(r.stdout.ifBlank { r.stderr })
        else Result.failure(Exception("shroot --version falló: ${r.stderr.ifBlank { r.stdout }}"))
    }

    suspend fun isDebianInstalled(): Boolean = withContext(Dispatchers.IO) {
        if (!isBundleExtracted()) return@withContext false
        val r = runShroot("exec", "debian", "--", "/bin/sh", "-c", "echo PL_OK", timeoutMs = 30_000)
        r.success && r.stdout.contains("PL_OK")
    }

    suspend fun installDebian(onProgress: (String) -> Unit = {}): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                if (isDebianInstalled()) {
                    onProgress("Debian ya instalado; se omite.")
                    return@withContext Result.success(Unit)
                }
                onProgress("Ejecutando shroot install debian:stable…")
                val r = runShroot("install", "debian:stable", "--name", "debian", timeoutMs = 600_000)
                if (!r.success) {
                    return@withContext Result.failure(
                        Exception("Instalación Debian falló (exit ${r.exitCode}): ${r.stderr.ifBlank { r.stdout }}")
                    )
                }
                onProgress("Debian instalado.")
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun verifyDebian(): Result<String> = withContext(Dispatchers.IO) {
        val commands = listOf(
            "uname -m",
            "id",
            "getconf GNU_LIBC_VERSION",
            "cat /etc/os-release",
            "pwd",
            "ls /"
        )
        val sb = StringBuilder()
        for (cmd in commands) {
            val r = execInDebian(cmd)
            sb.append("=== $cmd ===\n")
            sb.append("exit=${r.exitCode}\n")
            if (r.stdout.isNotBlank()) sb.append(r.stdout)
            if (r.stderr.isNotBlank()) sb.append("STDERR: ${r.stderr}\n")
            if (!r.success) {
                return@withContext Result.failure(Exception("Verificación falló en '$cmd': ${r.stderr.ifBlank { r.stdout }}"))
            }
        }
        val uname = execInDebian("uname -m")
        if (!uname.stdout.contains("aarch64")) {
            return@withContext Result.failure(Exception("Arquitectura inesperada: ${uname.stdout.trim()}"))
        }
        Result.success(sb.toString())
    }

    suspend fun availableShell(): String = withContext(Dispatchers.IO) {
        val r = execInDebian("command -v bash")
        if (r.success && r.stdout.contains("bash")) "/bin/bash" else "/bin/sh"
    }

    suspend fun installAll(onProgress: (String) -> Unit): Result<Unit> {
        onProgress("Comprobando conectividad a Internet…")
        checkConnectivity().getOrElse { return Result.failure(it) }

        onProgress("Comprobando almacenamiento disponible…")
        if (availableBytes() < requiredFreeBytes) {
            return Result.failure(
                Exception("Espacio insuficiente: se requieren al menos 3 GB libres")
            )
        }

        if (!isBundleExtracted()) {
            downloadBundle(onProgress).getOrElse { return Result.failure(it) }
            extractBundle(onProgress).getOrElse { return Result.failure(it) }
        } else {
            onProgress("Shroot ya instalado; se omite descarga.")
        }

        onProgress("Comprobando Shroot…")
        verifyShroot().getOrElse { return Result.failure(it) }

        if (!isDebianInstalled()) {
            onProgress("Instalando Debian ARM64 (puede tardar)…")
            installDebian(onProgress).getOrElse { return Result.failure(it) }
        } else {
            onProgress("Debian ya instalado; se omite.")
        }

        onProgress("Configurando entorno mínimo…")
        // No-op verification of basic exec
        val cfg = runShroot("exec", "debian", "--", "/bin/sh", "-c", "true", timeoutMs = 30_000)
        if (!cfg.success) {
            return Result.failure(Exception("No se pudo iniciar shell Debian: ${cfg.stderr.ifBlank { cfg.stdout }}"))
        }

        onProgress("Verificando Debian…")
        verifyDebian().getOrElse { return Result.failure(it) }

        onProgress("Instalación completada y validada.")
        return Result.success(Unit)
    }

    suspend fun runShroot(vararg args: String, timeoutMs: Long = 60_000): ShrootResult =
        withContext(Dispatchers.IO) {
            if (!isBundleExtracted()) {
                return@withContext ShrootResult(-1, "", "Bundle no extraído. Ejecute inicializar primero.")
            }
            try {
                val pb = ProcessBuilder(listOf(shrootBin.absolutePath) + args.toList())
                pb.directory(shrootDir)
                pb.environment()["HOME"] = context.filesDir.absolutePath
                pb.redirectErrorStream(false)
                val process = pb.start()
                val stdout = StringBuilder()
                val stderr = StringBuilder()
                val outThread = Thread { process.inputStream.bufferedReader().forEachLine { stdout.appendLine(it) } }
                val errThread = Thread { process.errorStream.bufferedReader().forEachLine { stderr.appendLine(it) } }
                outThread.start()
                errThread.start()
                val finished = process.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
                if (!finished) {
                    process.destroyForcibly()
                    outThread.join(1000)
                    errThread.join(1000)
                    return@withContext ShrootResult(-1, stdout.toString(), "Timeout (${timeoutMs}ms)")
                }
                outThread.join()
                errThread.join()
                ShrootResult(process.exitValue(), stdout.toString(), stderr.toString())
            } catch (e: Exception) {
                Log.e(TAG, "runShroot failed", e)
                ShrootResult(-1, "", "Excepción: ${e.javaClass.simpleName}: ${e.message}")
            }
        }

    suspend fun execInDebian(command: String): ShrootResult {
        return runShroot("exec", "debian", "--", "sh", "-c", command, timeoutMs = 60_000)
    }

    suspend fun runPhaseAChecks(): List<Pair<String, ShrootResult>> {
        val results = mutableListOf<Pair<String, ShrootResult>>()
        results += "uname -a" to execInDebian("uname -a")
        results += "id" to execInDebian("id")
        results += "getconf GNU_LIBC_VERSION" to execInDebian("getconf GNU_LIBC_VERSION")
        results += "ls /" to execInDebian("ls /")
        return results
    }

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            var n: Int
            while (input.read(buf).also { n = it } != -1) {
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val TAG = "ShrootManager"
    }
}

data class ShrootResult(val exitCode: Int, val stdout: String, val stderr: String) {
    val success: Boolean get() = exitCode == 0
}