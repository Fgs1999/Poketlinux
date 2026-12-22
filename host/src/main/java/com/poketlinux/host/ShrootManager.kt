package com.poketlinux.host

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

class ShrootManager(private val context: Context) {

    private val shrootDir: File = File(context.filesDir, "shroot")
    private val shrootBin: File = File(shrootDir, "bin/shroot")
    private val bundleUrl = "https://github.com/mekhontsev/shroot/releases/download/v1.2.0/shroot-1.2.0-android-aarch64.tar.gz"
    private val bundleFile: File = File(context.filesDir, "shroot-bundle.tar.gz")

    fun isBundleExtracted(): Boolean = shrootBin.exists() && shrootBin.canExecute()

    suspend fun extractBundle(): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (isBundleExtracted()) {
                return@withContext Result.success("Bundle ya extraido: ${shrootDir.absolutePath}")
            }
            // Download bundle
            Log.d(TAG, "Descargando bundle desde $bundleUrl")
            val url = URL(bundleUrl)
            val conn = url.openConnection()
            conn.connectTimeout = 30_000
            conn.readTimeout = 120_000
            conn.getInputStream().use { input ->
                bundleFile.outputStream().use { out ->
                    input.copyTo(out)
                }
            }
            if (!bundleFile.exists() || bundleFile.length() == 0L) {
                return@withContext Result.failure(Exception("Descarga fallida o archivo vacio"))
            }
            // Extract
            shrootDir.deleteRecursively()
            shrootDir.mkdirs()
            val tar = ProcessBuilder("tar", "-xzf", bundleFile.absolutePath, "-C", shrootDir.absolutePath, "--strip-components=1")
            val proc = tar.start()
            val finished = proc.waitFor(120, java.util.concurrent.TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                return@withContext Result.failure(Exception("Timeout al extraer bundle"))
            }
            if (proc.exitValue() != 0) {
                val err = proc.errorStream.bufferedReader().readText()
                return@withContext Result.failure(Exception("tar fallo: $err"))
            }
            // Make executable
            File(shrootDir, "bin/shroot").setExecutable(true, false)
            File(shrootDir, "libexec/shroot").listFiles()?.forEach { f ->
                if (f.name.endsWith(".so")) f.setExecutable(true, false)
            }
            bundleFile.delete()
            if (!isBundleExtracted()) {
                return@withContext Result.failure(Exception("Bundle extraido pero shroot no ejecutable"))
            }
            Result.success("Bundle extraido en ${shrootDir.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "extractBundle failed", e)
            Result.failure(e)
        }
    }

    suspend fun runShroot(vararg args: String, timeoutMs: Long = 60_000): ShrootResult =
        withContext(Dispatchers.IO) {
            if (!isBundleExtracted()) {
                return@withContext ShrootResult(-1, "", "Bundle no extraido. Ejecute inicializar primero.")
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
                ShrootResult(-1, "", "Excepcion: ${e.javaClass.simpleName}: ${e.message}")
            }
        }

    suspend fun installDebian(): ShrootResult {
        return runShroot("install", "debian:stable", "--name", "debian", timeoutMs = 300_000)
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

    companion object {
        private const val TAG = "ShrootManager"
    }
}

data class ShrootResult(val exitCode: Int, val stdout: String, val stderr: String) {
    val success: Boolean get() = exitCode == 0
}
