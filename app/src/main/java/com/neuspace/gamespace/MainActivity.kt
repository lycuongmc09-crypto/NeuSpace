package com.neuspace.gamespace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.neuspace.gamespace.shizuku.ShizukuManager
import com.neuspace.gamespace.shizuku.ShizukuStatus
import com.neuspace.gamespace.ui.screens.GamesScreen
import com.neuspace.gamespace.ui.screens.HomeScreen
import com.neuspace.gamespace.ui.screens.PerfScreen
import com.neuspace.gamespace.ui.screens.SettingsScreen
import com.neuspace.gamespace.ui.theme.NeuColors
import com.neuspace.gamespace.ui.theme.NeuTheme

class MainActivity : ComponentActivity() {

    private lateinit var shizukuManager: ShizukuManager
    private val shizukuStatusState = mutableStateOf(ShizukuStatus.NOT_RUNNING)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shizukuManager = ShizukuManager { newStatus ->
            shizukuStatusState.value = newStatus
        }
        shizukuManager.addPermissionListener()
        shizukuStatusState.value = shizukuManager.status()
        setContent {
            NeuTheme {
                NeuSpaceApp(
                    shizukuManager = shizukuManager,
                    shizukuStatus = shizukuStatusState.value
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::shizukuManager.isInitialized) {
            shizukuStatusState.value = shizukuManager.status()
        }
    }

    override fun onDestroy() {
        if (::shizukuManager.isInitialized) {
            shizukuManager.removePermissionListener()
        }
        super.onDestroy()
    }
}

@Composable
private fun NeuSpaceApp(
    shizukuManager: ShizukuManager,
    shizukuStatus: ShizukuStatus
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Trang chủ", "Hiệu năng", "Game", "Cài đặt")

    Scaffold(
        containerColor = NeuColors.Background,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeuColors.Background)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = selectedTab == index
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .background(
                                color = if (selected) {
                                    NeuColors.SurfaceHighlight
                                } else {
                                    NeuColors.Background
                                },
                                shape = shape
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) {
                                    NeuColors.Accent
                                } else {
                                    NeuColors.SurfaceHighlight
                                },
                                shape = shape
                            )
                            .clickable { selectedTab = index }
                            .semantics { contentDescription = label }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) NeuColors.Accent else NeuColors.TextPrimary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    shizukuManager = shizukuManager,
                    shizukuStatus = shizukuStatus
                )

                1 -> PerfScreen(
                    shizukuManager = shizukuManager,
                    shizukuStatus = shizukuStatus
                )

                2 -> GamesScreen(shizukuManager = shizukuManager)
                else -> SettingsScreen()
            }
        }
    }
}
