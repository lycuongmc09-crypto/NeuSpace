package com.neuspace.gamespace.detect

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.neuspace.gamespace.data.DetectedGame
import com.neuspace.gamespace.data.GameCatalog

object GameDetector {

    fun scanInstalled(context: Context): List<DetectedGame> =
        GameCatalog.KNOWN_PACKAGES.map { pkg ->
            val packageManager = context.packageManager
            var isInstalled = false
            var label = pkg
            try {
                val info = packageManager.getPackageInfo(pkg, 0)
                isInstalled = true
                label = try {
                    info.applicationInfo?.let { appInfo ->
                        packageManager.getApplicationLabel(appInfo).toString()
                    } ?: pkg
                } catch (e: Exception) {
                    pkg
                }
            } catch (e: PackageManager.NameNotFoundException) {
                isInstalled = false
                label = pkg
            } catch (e: Exception) {
                isInstalled = false
                label = pkg
            }
            DetectedGame(
                packageName = pkg,
                label = label,
                isInstalled = isInstalled,
                matchedProfile = GameCatalog.profileForPackage(pkg)
            )
        }

    fun launchGame(context: Context, packageName: String): Boolean =
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent == null) {
                false
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            }
        } catch (e: Exception) {
            false
        }
}
