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
import com.neuspace.gamespace.overlay.OverlayService
import com.neuspace.gamespace.ui.components.NeuButton
import com.neuspace.gamespace.ui.components.NeuCard
import com.neuspace.gamespace.ui.components.NeuToggle
import com.neuspace.gamespace.ui.theme.NeuColors

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var bubbleOn by remember { mutableStateOf(false) }

    fun openOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Cài đặt",
            style = MaterialTheme.typography.headlineSmall,
            color = NeuColors.TextPrimary
        )

        NeuCard(modifier = Modifier.fillMaxWidth()) {
            NeuToggle(
                label = "Bật bong bóng overlay Game Space",
                checked = bubbleOn,
                modifier = Modifier.fillMaxWidth(),
                onCheckedChange = { wantOn ->
                    if (wantOn) {
                        if (OverlayService.canDrawOverlays(context)) {
                            OverlayService.start(context)
                            bubbleOn = true
                        } else {
                            bubbleOn = false
                            openOverlayPermission()
                        }
                    } else {
                        OverlayService.stop(context)
                        bubbleOn = false
                    }
                }
            )
        }

        NeuButton(
            text = "Mở quyền hiển thị trên ứng dụng khác",
            onClick = { openOverlayPermission() },
            modifier = Modifier.fillMaxWidth()
        )

        NeuButton(
            text = "Mở cài đặt ứng dụng",
            onClick = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        )

        NeuCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Lưu ý trung thực",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeuColors.TextPrimary
                )
                Text(
                    text = "• pointer_speed không phải độ nhạy cảm ứng phần cứng; " +
                        "giá trị này chỉ ảnh hưởng chuột/con trỏ.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeuColors.TextPrimary
                )
                Text(
                    text = "• Áp dụng preset không tăng FPS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeuColors.TextPrimary
                )
                Text(
                    text = "• NeuSpace không bypass anti-cheat và không can thiệp vào game.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeuColors.TextPrimary
                )
            }
        }
    }
}
