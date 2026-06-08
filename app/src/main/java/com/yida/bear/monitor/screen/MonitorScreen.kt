package com.yida.bear.monitor.screen

import android.Manifest
import android.content.pm.PackageManager
import android.view.TextureView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yida.bear.monitor.viewmodel.MonitorViewModel
import com.yida.bear.ui.theme.*

/**
 * 学习监测页面
 *
 * UI 结构（从上到下）：
 * 1. 设备模式 + 监测状态标签（顶部）
 * 2. 全屏相机预览（TextureView，Camera2）
 * 3. 违规弹窗 Overlay（居中，违规时显示）
 * 4. 停止按钮（底部）
 */
@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel = viewModel()
) {
    val context = LocalContext.current
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val alertState by viewModel.alertState.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    // 权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    // 首次进入时请求权限
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasCameraPermission) {
                // ═══════════════════════════════════════════
                //  有权限：全屏相机预览 + Overlay
                // ═══════════════════════════════════════════

                // ── 全屏相机预览（TextureView） ──
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            // TextureView 就绪后自动启动监测
                            // ViewModel 内部会等待 SurfaceTexture 可用
                            viewModel.startMonitoring(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // ── 顶部状态栏 ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 设备模式
                    Text(
                        text = viewModel.deviceInfo,
                        color = White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(
                                MediumBrown.copy(alpha = 0.7f),
                                YidaShapes.small
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 监测状态
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                if (isMonitoring) Success.copy(alpha = 0.7f)
                                else Warning.copy(alpha = 0.7f),
                                YidaShapes.small
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isMonitoring) Success else Warning)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isMonitoring) "监测中" else "已停止",
                            color = White,
                            fontSize = 12.sp
                        )
                    }
                }

                // ── 错误提示 ──
                errorMessage?.let { msg ->
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 80.dp)
                            .fillMaxWidth(0.8f),
                        colors = CardDefaults.cardColors(
                            containerColor = Warning.copy(alpha = 0.9f)
                        ),
                        shape = YidaShapes.medium
                    ) {
                        Text(
                            text = msg,
                            color = White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // ── 底部停止按钮 ──
                Button(
                    onClick = { viewModel.stopMonitoring() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp)
                        .widthIn(min = 200.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Warning
                    ),
                    shape = YidaShapes.medium
                ) {
                    Text(
                        "停止监测",
                        fontSize = 16.sp,
                        color = White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // ── 违规弹窗 Overlay（半透明卡片） ──
                AnimatedVisibility(
                    visible = alertState.isVisible,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    AlertOverlay(
                        title = alertState.title,
                        message = alertState.message,
                        onDismiss = { viewModel.dismissAlert() }
                    )
                }

            } else {
                // ═══════════════════════════════════════════
                //  无权限：提示授权
                // ═══════════════════════════════════════════

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "需要摄像头权限",
                        style = YidaTypography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "学习监测功能需要使用前置摄像头\n来检测坐姿和学习状态",
                        style = YidaTypography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        shape = YidaShapes.medium
                    ) {
                        Text("授予权限")
                    }
                }
            }
        }
    }
}

/**
 * 违规弹窗卡片
 */
@Composable
private fun AlertOverlay(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(32.dp)
            .fillMaxWidth(0.7f),
        shape = YidaShapes.large,
        colors = CardDefaults.cardColors(
            containerColor = White.copy(alpha = 0.92f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = YidaTypography.headlineLarge,
                color = Warning,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = YidaTypography.bodyLarge,
                color = MediumBrown,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            TextButton(onClick = onDismiss) {
                Text("知道了", color = Brown, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
