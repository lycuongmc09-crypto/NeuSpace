package com.neuspace.gamespace.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.neuspace.gamespace.data.Presets
import com.neuspace.gamespace.detect.GameDetector
import com.neuspace.gamespace.overlay.OverlayService
import com.neuspace.gamespace.shizuku.ShizukuManager
import com.neuspace.gamespace.shizuku.ShizukuStatus
import com.neuspace.gamespace.ui.components.NeuButton
import com.neuspace.gamespace.ui.components.NeuCard
import com.neuspace.gamespace.ui.components.NeuStatusPill
import com.neuspace.gamespace.ui.theme.NeuColors

@Composable
fun HomeScreen(
    shizukuManager: ShizukuManager,
    shizukuStatus: ShizukuStatus
) {
    val context = LocalContext.current
    var overlayOn by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val canDraw = OverlayService.canDrawOverlays(context)
    val lienQuanInstalled = try {
        context.packageManager.getPackageInfo(Presets.LIENQUAN.packageName, 0)
        true
    } catch (e: Exception) {
        false
    }

    val shizukuText = when (shizukuStatus) {
        ShizukuStatus.GRANTED -> "Shizuku: Đã cấp quyền"
        ShizukuStatus.NOT_INSTALLED -> "Shizuku: Chưa cài đặt"
        ShizukuStatus.NOT_RUNNING -> "Shizuku: Chưa chạy"
        ShizukuStatus.PERMISSION_DENIED -> "Shizuku: Chưa cấp quyền"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Trang chủ",
            style = MaterialTheme.typography.headlineSmall,
            color = NeuColors.TextPrimary
        )
        NeuCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NeuStatusPill(
                    text = shizukuText,
                    ok = shizukuStatus == ShizukuStatus.GRANTED
                )
                NeuStatusPill(
                    text = if (canDraw) {
                        "Quyền hiển thị trên ứng dụng khác: Đã cấp"
                    } else {
                        "Quyền hiển thị trên ứng dụng khác: Chưa cấp"
                    },
                    ok = canDraw
                )
            }
        }

        NeuButton(
            text = "Xin quyền Shizuku",
            onClick = {
                val requested = shizukuManager.requestPermission(1001)
                message = if (requested) {
                    "Đã gửi yêu cầu quyền Shizuku. Hãy chấp nhận trong ứng dụng Shizuku."
                } else {
                    "Chưa gửi được yêu cầu quyền. Hãy mở Shizuku, chạy server rồi thử lại."
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (message.isNotEmpty()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NeuColors.TextPrimary
            )
        }

        NeuButton(
            text = if (overlayOn) "Tắt Game Space" else "Bật Game Space",
            onClick = {
                if (overlayOn) {
                    OverlayService.stop(context)
                    overlayOn = false
                } else if (canDraw) {
                    OverlayService.start(context)
                    overlayOn = true
                }
            },
            enabled = canDraw,
            modifier = Modifier.fillMaxWidth()
        )
        if (!canDraw) {
            Text(
                text = "Cần cấp quyền hiển thị trên ứng dụng khác trước khi bật Game Space.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeuColors.TextPrimary
            )
            NeuButton(
                text = "Mở quyền hiển thị trên ứng dụng khác",
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        NeuButton(
            text = "Mở Liên Quân Mobile",
            onClick = {
                GameDetector.launchGame(context, Presets.LIENQUAN.packageName)
            },
            enabled = lienQuanInstalled,
            modifier = Modifier.fillMaxWidth()
        )
        if (!lienQuanInstalled) {
            Text(
                text = "Liên Quân Mobile chưa được cài đặt trên thiết bị này.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeuColors.TextPrimary
            )
        }
    }
}
