package com.yida.bear.util

import com.yida.bear.data.model.Homework
import com.yida.bear.data.model.Subject

/**
 * 星星计算工具
 */
object StarUtil {

    /** 完成一项作业获得的基础星星数 */
    const val STAR_PER_TASK = 1

    /** 全部完成额外奖励星星数 */
    const val BONUS_ALL_COMPLETE = 2

    /** 连续打卡里程碑额外星星数 */
    fun streakBonus(days: Int): Int = when {
        days >= 30 -> 10
        days >= 7 -> 5
        days >= 3 -> 2
        else -> 0
    }

    /** 计算本次应获得的星星总数 */
    fun calculateEarnedStars(
        completedTasks: List<Homework>,
        currentStreak: Int,
        allTasksCompleted: Boolean
    ): Int {
        var total = completedTasks.size * STAR_PER_TASK

        if (allTasksCompleted) {
            total += BONUS_ALL_COMPLETE
        }

        total += streakBonus(currentStreak)

        return total
    }
}
