package com.neuspace.gamespace.shizuku

import android.content.pm.PackageManager
import android.os.DeadObjectException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.reflect.Method
import rikka.shizuku.Shizuku

enum class ShizukuStatus { NOT_INSTALLED, NOT_RUNNING, PERMISSION_DENIED, GRANTED }

data class ShellResult(val exitCode: Int, val stdout: String, val stderr: String)

/**
 * Shizuku wrapper. [exec] never crashes: a missing/not-running server or any
 * failure of newProcess is reported as ShellResult(-1, "", message) instead.
 */
class ShizukuManager(
    private val onStatusChanged: (ShizukuStatus) -> Unit = {}
) {

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { _, _ ->
            removePermissionListener()
            onStatusChanged(status())
        }

    private var listenerAdded = false

    // Reflection because Shizuku 13.1.5's newProcess(String[], String[], String) is private/deprecated there.
    // Migrate to bindUserService when Shizuku API 14 removes newProcess.
    private val newProcessMethod: Method by lazy {
        Shizuku::class.java
            .getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            .apply { isAccessible = true }
    }

    fun status(): ShizukuStatus = try {
        if (!Shizuku.pingBinder()) {
            ShizukuStatus.NOT_RUNNING
        } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            ShizukuStatus.GRANTED
        } else {
            ShizukuStatus.PERMISSION_DENIED
        }
    } catch (e: DeadObjectException) {
        ShizukuStatus.NOT_RUNNING
    } catch (e: Exception) {
        // Binder died mid-check, or Shizuku is not installed/available.
        if (e is IllegalStateException) ShizukuStatus.NOT_INSTALLED else ShizukuStatus.NOT_RUNNING
    }

    fun requestPermission(requestCode: Int): Boolean {
        if (status() != ShizukuStatus.PERMISSION_DENIED) return false
        addPermissionListener()
        return try {
            Shizuku.requestPermission(requestCode)
            true
        } catch (e: Exception) {
            removePermissionListener()
            false
        }
    }

    fun addPermissionListener() {
        if (listenerAdded) return
        try {
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
            listenerAdded = true
        } catch (e: Exception) {
            // Server not reachable; there is nothing to listen to.
        }
    }

    fun removePermissionListener() {
        if (!listenerAdded) return
        listenerAdded = false
        try {
            Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        } catch (e: Exception) {
            // Best effort cleanup.
        }
    }

    suspend fun exec(cmd: String): ShellResult {
        val process = try {
            newProcessMethod.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return ShellResult(-1, "", e.message ?: e.toString())
        }
        return try {
            withContext(Dispatchers.IO) {
                val stdoutDeferred = async { process.inputStream.bufferedReader().readText() }
                val stderrDeferred = async { process.errorStream.bufferedReader().readText() }
                // waitFor() blocks, so run it in async and apply the timeout to await().
                val waitDeferred = async { process.waitFor() }
                val finished = withTimeoutOrNull(EXEC_TIMEOUT_MS) { waitDeferred.await() }
                if (finished == null) {
                    process.destroy()
                }
                // After destroy() the process ends and both streams reach EOF.
                val exitCode = finished ?: waitDeferred.await()
                ShellResult(exitCode, stdoutDeferred.await(), stderrDeferred.await())
            }
        } catch (e: CancellationException) {
            process.destroy()
            throw e
        } catch (e: Exception) {
            process.destroy()
            ShellResult(-1, "", e.message ?: e.toString())
        } finally {
            try {
                process.destroy()
            } catch (e: Exception) {
                // Already gone.
            }
        }
    }

    private companion object {
        const val EXEC_TIMEOUT_MS = 10_000L
    }
}
