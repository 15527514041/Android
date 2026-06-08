package com.yida.bear.ui.screen.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yida.bear.data.model.Subject
import com.yida.bear.ui.component.bear.BearAvatar
import com.yida.bear.ui.component.bear.BearBubble
import com.yida.bear.ui.component.common.QuickCard
import com.yida.bear.ui.theme.*

/**
 * 首页 — 今日概览
 *
 * 横屏布局：左侧熊宝区 + 右侧作业状态区
 * 底部：快捷入口（荣誉墙、连续打卡、学习报告）
 */
@Composable
fun HomeScreen(
    onNavigateToHomework: () -> Unit,
    onNavigateToHonor: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val homeworkList by viewModel.homeworkList.collectAsState()
    val completionRate by viewModel.completionRate.collectAsState()
    val completedCount by viewModel.completedCount.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val subjectsWithStatus by viewModel.subjectsWithStatus.collectAsState()
    val totalStars by viewModel.totalStars.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val bearMessage by viewModel.bearMessage.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // ── 左侧：熊宝陪伴区 ──
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 问候语
                Text(
                    text = "🕐 ${viewModel.greeting}，小明！",
                    style = YidaTypography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 熊宝
                BearAvatar(size = 180f)

                Spacer(modifier = Modifier.height(12.dp))

                // 熊宝气泡
                BearBubble(message = bearMessage)

                Spacer(modifier = Modifier.height(24.dp))

                // 快捷入口卡片
                QuickCard(
                    emoji = "⭐",
                    title = "荣誉墙",
                    subtitle = "${totalStars}颗",
                    onClick = onNavigateToHonor
                )
                Spacer(modifier = Modifier.height(8.dp))
                QuickCard(
                    emoji = "🔥",
                    title = "连续打卡",
                    subtitle = "${streakDays}天"
                ) { }
            }

            Spacer(modifier = Modifier.width(24.dp))

            // ── 右侧：作业状态区 ──
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                // 标题
                Text(
                    text = "📝 今日作业",
                    style = YidaTypography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 进度条
                if (totalCount > 0) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "已完成 $completedCount / $totalCount",
                                style = YidaTypography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(completionRate * 100).toInt()}%",
                                style = YidaTypography.bodyMedium,
                                color = if (completionRate >= 1f)
                                    Success else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { completionRate },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(YidaShapes.extraSmall),
                            color = if (completionRate >= 1f)
                                Success else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 科目卡片（2 列网格）
                if (subjectsWithStatus.isNotEmpty()) {
                    val columns = 2
                    val rows = (subjectsWithStatus.size + columns - 1) / columns
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (col in 0 until columns) {
                                val index = row * columns + col
                                if (index < subjectsWithStatus.size) {
                                    val subjectStatus = subjectsWithStatus[index]
                                    SubjectCard(
                                        status = subjectStatus,
                                        onClick = {
                                            // 点击任意科目卡片 → 进入作业详情页
                                            onNavigateToHomework()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                } else {
                    // 空状态
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "今天还没有作业哦~\n点击下方进入作业管理",
                            style = YidaTypography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 进入作业管理按钮
                Button(
                    onClick = onNavigateToHomework,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = CapsuleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (pendingCount > 0) "去完成作业 (${pendingCount}项待完成)"
                        else "管理作业",
                        style = YidaTypography.titleSmall,
                        color = White
                    )
                }
            }
        }
    }
}

/**
 * 科目卡片
 */
@Composable
private fun SubjectCard(
    status: SubjectStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = YidaShapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (status.isDone)
                LeafGreenLight.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = status.icon,
                    style = YidaTypography.headlineSmall
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = status.subject.displayName,
                    style = YidaTypography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = status.statusText,
                style = YidaTypography.labelSmall,
                color = if (status.isDone) Success
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
