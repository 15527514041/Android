package com.yida.bear.data.repository

import com.yida.bear.data.mock.MockData
import com.yida.bear.data.model.Badge
import com.yida.bear.data.model.BadgePresets
import com.yida.bear.data.model.UserProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 徽章数据仓库
 */
object BadgeRepository {

    private val _userProgress = MutableStateFlow(MockData.userProgress())
    val userProgress: StateFlow<UserProgress> = _userProgress.asStateFlow()

    private val _badges = MutableStateFlow(MockData.badges())
    val badges: StateFlow<List<Badge>> = _badges.asStateFlow()

    /** 增加星星 */
    fun addStars(count: Int) {
        _userProgress.update { it.copy(totalStars = it.totalStars + count) }
    }

    /** 更新连续打卡 */
    fun updateStreak(days: Int) {
        _userProgress.update {
            val newLongest = if (days > it.longestStreak) days else it.longestStreak
            it.copy(currentStreak = days, longestStreak = newLongest)
        }
    }

    /** 增加已完成任务数 */
    fun incrementCompletedTasks() {
        _userProgress.update { it.copy(totalCompletedTasks = it.totalCompletedTasks + 1) }
    }

    /** 解锁徽章 */
    fun unlockBadge(badgeId: String) {
        _userProgress.update { progress ->
            progress.copy(unlockedBadgeIds = progress.unlockedBadgeIds + badgeId)
        }
        _badges.update { list ->
            list.map { badge ->
                if (badge.id == badgeId) badge.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis()
                ) else badge
            }
        }
    }

    /** 检查并自动解锁满足条件的徽章 */
    fun checkAndUnlockBadges() {
        val progress = _userProgress.value

        // 首日打卡
        if (!progress.unlockedBadgeIds.contains("first_checkin") && progress.totalCompletedTasks >= 3) {
            unlockBadge("first_checkin")
        }
        // 连续7天
        if (!progress.unlockedBadgeIds.contains("streak_7") && progress.currentStreak >= 7) {
            unlockBadge("streak_7")
        }
        // 连续30天
        if (!progress.unlockedBadgeIds.contains("streak_30") && progress.currentStreak >= 30) {
            unlockBadge("streak_30")
        }
        // 作业达人 50
        if (!progress.unlockedBadgeIds.contains("homework_50") && progress.totalCompletedTasks >= 50) {
            unlockBadge("homework_50")
        }
        // 学霸 100
        if (!progress.unlockedBadgeIds.contains("homework_100") && progress.totalCompletedTasks >= 100) {
            unlockBadge("homework_100")
        }
    }

    /** 计算距离下一个实物奖励还差多少星星 */
    fun starsToNextReward(): Int {
        val rewardThresholds = listOf(30, 60, 100)
        val current = _userProgress.value.totalStars
        return rewardThresholds.firstOrNull { it > current }?.minus(current) ?: 0
    }

    fun stars(): Int = _userProgress.value.totalStars
    fun streakDays(): Int = _userProgress.value.currentStreak
}
