package com.yida.bear.data.model

/**
 * 用户整体进度（持久化到 DataStore 的核心数据）
 */
data class UserProgress(
    val totalStars: Int = 0,          // 累计星星数
    val currentStreak: Int = 0,       // 当前连续打卡天数
    val longestStreak: Int = 0,       // 最长连续打卡记录
    val totalCompletedTasks: Int = 0, // 累计完成任务数
    val lastCheckinDate: String = "", // 上次打卡日期 yyyy-MM-dd
    val unlockedBadgeIds: Set<String> = emptySet(), // 已解锁徽章 ID 集合
    val darkTheme: Boolean = false    // 暗色主题偏好
)
