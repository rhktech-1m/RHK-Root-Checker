package com.rhktech.rootchecker

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

data class BinaryCheck(val path: String, val exists: Boolean, val detail: String)

data class RootReport(
    val isRooted: Boolean,
    val suAppsFound: List<String>,
    val suChecks: List<BinaryCheck>,
    val rootUserStatus: String,
    val deviceModel: String,
    val androidVersion: String
)

data class BusyBoxReport(
    val isInstalled: Boolean,
    val location: String,
    val version: String,
    val systemPath: String
)

data class ToolsReport(
    val selinuxStatus: String,
    val adbStatus: String,
    val systemPath: String,
    val buildTags: String
)

object RootUtils {

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/data/local/su",
        "/su/bin/su"
    )

    private val rootAppPackages = listOf(
        "com.topjohnwu.magisk" to "Magisk",
        "me.weishu.kernelsu" to "KernelSU",
        "eu.chainfire.supersu" to "SuperSU",
        "com.koushikdutta.superuser" to "Superuser",
        "com.noshufou.android.su" to "Superuser (Legacy)",
        "me.bmax.apatch" to "APatch"
    )

    private fun runCommand(cmd: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText().trim()
            process.waitFor()
            if (output.isEmpty()) "No output / Permission denied" else output
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    fun checkRoot(context: Context): RootReport {
        val pm = context.packageManager
        val foundApps = rootAppPackages.mapNotNull { (pkg, name) ->
            try {
                pm.getPackageInfo(pkg, 0)
                "$name ($pkg)"
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }

        val checks = suPaths.map { path ->
            val file = File(path)
            val exists = file.exists()
            val detail = if (exists) "Found | Executable: ${file.canExecute()}" else "Not found"
            BinaryCheck(path, exists, detail)
        }

        val idOutput = runCommand("id")
        val hasSuBinary = checks.any { it.exists }
        val isRooted = hasSuBinary || foundApps.isNotEmpty()

        return RootReport(
            isRooted = isRooted,
            suAppsFound = foundApps,
            suChecks = checks,
            rootUserStatus = idOutput,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )
    }

    fun checkBusyBox(): BusyBoxReport {
        val paths = listOf("/system/xbin/busybox", "/system/bin/busybox", "/sbin/busybox", "/vendor/bin/busybox")
        val foundPath = paths.firstOrNull { File(it).exists() }
        val version = if (foundPath != null) {
            runCommand("$foundPath | head -n 1")
        } else {
            "Not Installed"
        }
        return BusyBoxReport(
            isInstalled = foundPath != null,
            location = foundPath ?: "None found",
            version = version,
            systemPath = System.getenv("PATH") ?: "Unavailable"
        )
    }

    fun checkTools(): ToolsReport {
        val selinux = runCommand("getenforce")
        val adbSecure = runCommand("getprop ro.adb.secure")
        val adbText = when (adbSecure) {
            "1" -> "Secured (non-root shell, ro.adb.secure=1)"
            "0" -> "Unsecured (ro.adb.secure=0)"
            else -> "Unknown ($adbSecure)"
        }
        return ToolsReport(
            selinuxStatus = selinux,
            adbStatus = adbText,
            systemPath = System.getenv("PATH") ?: "Unavailable",
            buildTags = Build.TAGS ?: "Unknown"
        )
    }
}