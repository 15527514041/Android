package com.yida.bear.data.model

import java.util.UUID

/**
 * 徽章
 */
data class Badge(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String,           // 徽章图标 emoji
    val name: String,            // 徽章名称
    val description: String,     // 解锁条件描述
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0     // 解锁时间戳
)

/**
 * 预置徽章定义
 */
object BadgePresets {
    val all = listOf(
        Badge(
            id = "first_checkin",
            emoji = "🥇",
            name = "首日打卡",
            description = "第一次完成所有作业"
        ),
        Badge(
            id = "streak_7",
            emoji = "🌟",
            name = "坚持7天",
            description = "连续7天完成所有作业"
        ),
        Badge(
            id = "streak_30",
            emoji = "👑",
            name = "月度之星",
            description = "连续30天完成所有作业"
        ),
        Badge(
            id = "homework_50",
            emoji = "📝",
            name = "作业达人",
            description = "累计完成50项作业"
        ),
        Badge(
            id = "homework_100",
            emoji = "🏆",
            name = "学霸认证",
            description = "累计完成100项作业"
        ),
        Badge(
            id = "earlybird",
            emoji = "🌙",
            name = "早起鸟",
            description = "连续5天在早上8点前打卡"
        ),
        Badge(
            id = "reading_10",
            emoji = "📚",
            name = "阅读之星",
            description = "累计完成10次阅读任务"
        ),
        Badge(
            id = "perfect_week",
            emoji = "💯",
            name = "满分周",
            description = "一周内所有作业全部正确"
        )
    )
}
