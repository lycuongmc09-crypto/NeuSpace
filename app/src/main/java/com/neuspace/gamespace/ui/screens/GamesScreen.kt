package com.neuspace.gamespace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.neuspace.gamespace.data.DetectedGame
import com.neuspace.gamespace.detect.GameDetector
import com.neuspace.gamespace.ui.components.NeuButton
import com.neuspace.gamespace.ui.components.NeuCard
import com.neuspace.gamespace.shizuku.ShellCommands
import com.neuspace.gamespace.shizuku.ShizukuManager
import com.neuspace.gamespace.shizuku.ShizukuStatus
import com.neuspace.gamespace.ui.components.NeuStatusPill
import com.neuspace.gamespace.ui.theme.NeuColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GamesScreen(shizukuManager: ShizukuManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var games by remember { mutableStateOf<List<DetectedGame>>(emptyList()) }
    var expandedPackage by remember { mutableStateOf<String?>(null) }
    var applyResults by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var applyingPackage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        games = GameDetector.scanInstalled(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Danh sách game",
            style = MaterialTheme.typography.headlineSmall,
            color = NeuColors.TextPrimary
        )
        if (games.isEmpty()) {
            Text(
                text = "Đang quét danh sách game đã cài…",
                style = MaterialTheme.typography.bodyMedium,
                color = NeuColors.TextPrimary
            )
        }
        games.forEach { game ->
            val profile = game.matchedProfile
            val isExpanded = expandedPackage == game.packageName
            NeuCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = NeuColors.TextPrimary
                            )
                            Text(
                                text = game.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeuColors.TextPrimary
                            )
                        }
                        NeuStatusPill(
                            text = if (game.isInstalled) "Đã cài" else "Chưa cài",
                            ok = game.isInstalled
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuButton(
                            text = "Mở game",
                            onClick = {
                                GameDetector.launchGame(context, game.packageName)
                            },
                            enabled = game.isInstalled,
                            modifier = Modifier.weight(1f)
                        )
                        if (profile != null) {
                            NeuButton(
                                text = "Xem preset",
                                onClick = {
                                    expandedPackage = if (isExpanded) {
                                        null
                                    } else {
                                        game.packageName
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            NeuButton(
                                text = "Áp preset này",
                                onClick = {
                                    if (shizukuManager.status() != ShizukuStatus.GRANTED) {
                                        applyResults = applyResults + (game.packageName to
                                            "Chưa cấp quyền Shizuku. Hãy xin quyền ở tab Trang chủ rồi thử lại.")
                                    } else if (applyingPackage == null) {
                                        applyingPackage = game.packageName
                                        val profileToApply = profile
                                        val packageName = game.packageName
                                        scope.launch {
                                            val resultText = try {
                                                withContext(Dispatchers.IO) {
                                                    val cmds =
                                                        ShellCommands.applyProfileCmds(profileToApply)
                                                    var okCount = 0
                                                    var firstError: String? = null
                                                    for (cmd in cmds) {
                                                        val result = shizukuManager.exec(cmd)
                                                        if (result.exitCode == 0) {
                                                            okCount++
                                                        } else if (firstError == null) {
                                                            firstError = result.stderr.trim()
                                                                .ifEmpty { result.stdout.trim() }
                                                                .ifEmpty { "exit ${result.exitCode}" }
                                                        }
                                                    }
                                                    if (okCount == cmds.size) {
                                                        "Đã áp $okCount lệnh"
                                                    } else {
                                                        "Lỗi: ${firstError ?: "exit khác 0"}"
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                "Lỗi: ${e.message ?: e.toString()}"
                                            }
                                            applyResults =
                                                applyResults + (packageName to resultText)
                                            applyingPackage = null
                                        }
                                    }
                                },
                                enabled = applyingPackage == null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (profile != null && isExpanded) {
                        Text(
                            text = "Preset: ${profile.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeuColors.Accent
                        )
                        Text(
                            text = profile.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeuColors.TextPrimary
                        )
                    } else if (profile == null) {
                        Text(
                            text = "Chưa có preset riêng cho game này.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeuColors.TextPrimary
                        )
                    }
                    val applyResult = applyResults[game.packageName]
                    if (applyResult != null) {
                        Text(
                            text = applyResult,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeuColors.TextPrimary
                        )
                    } else if (applyingPackage == game.packageName) {
                        Text(
                            text = "Đang áp preset…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeuColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}
