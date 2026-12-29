package com.neuspace.gamespace.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.neuspace.gamespace.data.DisplayProfile
import com.neuspace.gamespace.data.GameProfile
import com.neuspace.gamespace.data.Presets
import com.neuspace.gamespace.data.TouchProfile
import com.neuspace.gamespace.shizuku.ShellCommands
import com.neuspace.gamespace.shizuku.ShizukuManager
import com.neuspace.gamespace.shizuku.ShizukuStatus
import com.neuspace.gamespace.ui.components.NeuButton
import com.neuspace.gamespace.ui.components.NeuCard
import com.neuspace.gamespace.ui.components.NeuSliderRow
import com.neuspace.gamespace.ui.components.NeuStatusPill
import com.neuspace.gamespace.ui.theme.NeuColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun PerfScreen(
    shizukuManager: ShizukuManager,
    shizukuStatus: ShizukuStatus
) {
    val scope = rememberCoroutineScope()
    val granted = shizukuStatus == ShizukuStatus.GRANTED

    var selectedPresetId by remember { mutableStateOf(Presets.LIENQUAN.id) }
    var pointerFloat by remember { mutableStateOf(Presets.LIENQUAN.touch.pointerSpeed.toFloat()) }
    var longPressFloat by remember {
        mutableStateOf(Presets.LIENQUAN.touch.longPressTimeoutMs.toFloat())
    }
    var peakHz by remember { mutableStateOf<Float?>(Presets.LIENQUAN.display.peakRefreshRateHz) }
    var isRunning by remember { mutableStateOf(false) }
    var originalTouch by remember { mutableStateOf<TouchProfile?>(null) }
    var originalDisplay by remember { mutableStateOf<DisplayProfile?>(null) }
    val logLines = remember { mutableStateListOf<String>() }

    val selectedPreset = Presets.ALL.firstOrNull { it.id == selectedPresetId } ?: Presets.BALANCED

    fun selectPreset(preset: GameProfile) {
        selectedPresetId = preset.id
        pointerFloat = preset.touch.pointerSpeed.toFloat()
        longPressFloat = preset.touch.longPressTimeoutMs.toFloat()
        peakHz = preset.display.peakRefreshRateHz
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Hiệu năng",
            style = MaterialTheme.typography.headlineSmall,
            color = NeuColors.TextPrimary
        )
        NeuStatusPill(
            text = if (granted) "Shizuku: Đã cấp quyền" else "Shizuku: Chưa cấp quyền",
            ok = granted
        )
        if (!granted) {
            NeuCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Cần cấp quyền Shizuku trước khi áp dụng. Mở tab Trang chủ, " +
                        "chạy Shizuku rồi bấm \"Xin quyền Shizuku\" và chấp nhận trong Shizuku.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeuColors.TextPrimary
                )
            }
        }

        Text(
            text = "Chọn preset",
            style = MaterialTheme.typography.titleMedium,
            color = NeuColors.TextPrimary
        )
        Presets.ALL.forEach { preset ->
            val isSelected = preset.id == selectedPresetId
            NeuCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = granted, onClick = { selectPreset(preset) })
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = preset.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) NeuColors.Accent else NeuColors.TextPrimary
                    )
                    Text(
                        text = preset.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeuColors.TextPrimary
                    )
                    if (isSelected) {
                        Text(
                            text = "Đã chọn",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeuColors.Accent
                        )
                    }
                }
            }
        }

        NeuCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NeuSliderRow(
                    label = "Tốc độ con trỏ (pointer_speed)",
                    valueText = pointerFloat.roundToInt().toString(),
                    value = pointerFloat,
                    valueRange = -7f..7f,
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { pointerFloat = it.roundToInt().toFloat() }
                )
                Text(
                    text = "pointer_speed chỉ ảnh hưởng chuột/con trỏ, không phải độ nhạy cảm ứng phần cứng.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeuColors.TextPrimary
                )
                NeuSliderRow(
                    label = "Nhấn giữ lâu (long_press_timeout)",
                    valueText = "${longPressFloat.roundToInt()} ms",
                    value = longPressFloat,
                    valueRange = 100f..1000f,
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { longPressFloat = it.roundToInt().toFloat() }
                )
                Text(
                    text = "Tần số quét màn hình tối đa (peak_refresh_rate)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = NeuColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HzChip(
                        text = "60 Hz",
                        selected = peakHz == 60f,
                        enabled = granted,
                        onClick = { peakHz = 60f }
                    )
                    HzChip(
                        text = "90 Hz",
                        selected = peakHz == 90f,
                        enabled = granted,
                        onClick = { peakHz = 90f }
                    )
                    HzChip(
                        text = "120 Hz",
                        selected = peakHz == 120f,
                        enabled = granted,
                        onClick = { peakHz = 120f }
                    )
                    HzChip(
                        text = "Không đổi",
                        selected = peakHz == null,
                        enabled = granted,
                        onClick = { peakHz = null }
                    )
                }
            }
        }

        NeuButton(
            text = "Áp dụng",
            onClick = {
                val presetToApply = selectedPreset
                val pointerToApply = pointerFloat.roundToInt()
                val longPressToApply = longPressFloat.roundToInt()
                val peakToApply = peakHz
                scope.launch {
                    isRunning = true
                    try {
                        withContext(Dispatchers.IO) {
                            if (originalTouch == null || originalDisplay == null) {
                                val orig = readOriginalValues(shizukuManager)
                                originalTouch = orig.first
                                originalDisplay = orig.second
                                logLines.add("Đã lưu giá trị gốc trước khi áp dụng.")
                            }
                            val edited = presetToApply.copy(
                                touch = presetToApply.touch.copy(
                                    pointerSpeed = pointerToApply,
                                    longPressTimeoutMs = longPressToApply
                                ),
                                display = DisplayProfile(
                                    peakRefreshRateHz = peakToApply,
                                    minRefreshRateHz = presetToApply.display.minRefreshRateHz
                                )
                            )
                            val cmds = ShellCommands.applyProfileCmds(edited)
                            cmds.forEach { cmd ->
                                val result = shizukuManager.exec(cmd)
                                logLines.add(
                                    if (result.exitCode == 0) {
                                        "$cmd: OK"
                                    } else {
                                        "$cmd: Lỗi ${result.stderr.trim()}"
                                    }
                                )
                            }
                        }
                    } finally {
                        isRunning = false
                    }
                }
            },
            enabled = granted && !isRunning,
            modifier = Modifier.fillMaxWidth()
        )
        NeuButton(
            text = "Hoàn nguyên",
            onClick = {
                val touchToRevert = originalTouch
                val displayToRevert = originalDisplay
                if (touchToRevert != null && displayToRevert != null) {
                    scope.launch {
                        isRunning = true
                        try {
                            withContext(Dispatchers.IO) {
                                val cmds = ShellCommands.revertCmds(touchToRevert, displayToRevert)
                                cmds.forEach { cmd ->
                                    val result = shizukuManager.exec(cmd)
                                    logLines.add(
                                        if (result.exitCode == 0) {
                                            "$cmd: OK"
                                        } else {
                                            "$cmd: Lỗi ${result.stderr.trim()}"
                                        }
                                    )
                                }
                            }
                        } finally {
                            isRunning = false
                        }
                    }
                }
            },
            enabled = granted && !isRunning && originalTouch != null && originalDisplay != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (granted && originalTouch == null) {
            Text(
                text = "Giá trị gốc sẽ được lưu tự động ở lần Áp dụng đầu tiên để có thể Hoàn nguyên.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeuColors.TextPrimary
            )
        }

        if (logLines.isNotEmpty()) {
            NeuCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Kết quả",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeuColors.TextPrimary
                    )
                    logLines.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeuColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HzChip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .background(
                color = if (selected) NeuColors.Accent else NeuColors.Background,
                shape = shape
            )
            .border(1.dp, NeuColors.SurfaceHighlight, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = text }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else NeuColors.TextPrimary
        )
    }
}

private suspend fun readOriginalValues(
    manager: ShizukuManager
): Pair<TouchProfile, DisplayProfile> {
    val pointerRaw = manager.exec(ShellCommands.getPointerSpeedCmd()).stdout
    val longPressRaw = manager.exec("settings get secure long_press_timeout").stdout
    val tapRaw = manager.exec("settings get secure tap_duration").stdout
    val multiTapRaw = manager.exec("settings get secure multi_tap_timeout").stdout
    val peakRaw = manager.exec(ShellCommands.getPeakRefreshCmd()).stdout
    val touch = TouchProfile(
        pointerSpeed = pointerRaw.firstToken().toIntOrNull() ?: 0,
        longPressTimeoutMs = longPressRaw.firstToken().toIntOrNull() ?: 400,
        tapTimeoutMs = tapRaw.firstToken().toIntOrNull() ?: 100,
        multiTouchTapTimeoutMs = multiTapRaw.firstToken().toIntOrNull() ?: 150
    )
    val display = DisplayProfile(
        peakRefreshRateHz = peakRaw.firstToken().toFloatOrNull(),
        minRefreshRateHz = null
    )
    return Pair(touch, display)
}

private fun String.firstToken(): String =
    lineSequence().firstOrNull()?.trim().orEmpty()
