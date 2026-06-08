package com.yida.bear.data.mock

import com.yida.bear.data.model.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Mock 数据 - 模拟一个小学生的作业清单
 */
object MockData {

    private val today: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    /** 今日作业清单 */
    fun todayHomework(): List<Homework> = listOf(
        Homework(
            subject = Subject.CHINESE,
            title = "朗读课文第5课《春天》",
            detail = "朗读3遍，注意生字发音",
            estimatedMinutes = 10,
            isCompleted = true,
            completedAt = System.currentTimeMillis() - 3600_000,
            date = today
        ),
        Homework(
            subject = Subject.CHINESE,
            title = "抄写生字（5个，每个3遍）",
            detail = "春、花、草、树、鸟",
            estimatedMinutes = 15,
            isCompleted = true,
            completedAt = System.currentTimeMillis() - 1800_000,
            date = today
        ),
        Homework(
            subject = Subject.MATH,
            title = "口算练习 P28-30",
            detail = "完成课本第28到30页",
            estimatedMinutes = 15,
            isCompleted = true,
            completedAt = System.currentTimeMillis() - 600_000,
            date = today
        ),
        Homework(
            subject = Subject.MATH,
            title = "应用题 第3单元",
            detail = "完成课后练习第1-5题",
            estimatedMinutes = 20,
            date = today
        ),
        Homework(
            subject = Subject.ENGLISH,
            title = "单词听写 Unit 3",
            detail = "apple, banana, cat, dog, elephant",
            estimatedMinutes = 10,
            date = today
        ),
        Homework(
            subject = Subject.READING,
            title = "课外阅读20分钟",
            detail = "选一本喜欢的书阅读",
            estimatedMinutes = 20,
            date = today
        )
    )

    /** 习惯打卡清单 */
    fun todayHabits(): List<Homework> = listOf(
        Homework(
            subject = Subject.HABIT,
            title = "整理书包",
            estimatedMinutes = 5,
            isCompleted = true,
            date = today
        ),
        Homework(
            subject = Subject.HABIT,
            title = "早睡（21:00前上床）",
            estimatedMinutes = 0,
            isCompleted = true,
            date = today
        ),
        Homework(
            subject = Subject.HABIT,
            title = "自己收拾书桌",
            estimatedMinutes = 5,
            date = today
        )
    )

    /** 用户进度 */
    fun userProgress(): UserProgress = UserProgress(
        totalStars = 23,
        currentStreak = 12,
        longestStreak = 15,
        totalCompletedTasks = 47,
        lastCheckinDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE),
        unlockedBadgeIds = setOf("first_checkin", "streak_7", "homework_50")
    )

    /** 徽章列表（含解锁状态） */
    fun badges(): List<Badge> {
        val unlockedIds = userProgress().unlockedBadgeIds
        return BadgePresets.all.map { badge ->
            badge.copy(
                isUnlocked = badge.id in unlockedIds,
                unlockedAt = if (badge.id in unlockedIds) System.currentTimeMillis() else 0
            )
        }
    }

    /** 熊宝鼓励语库 */
    val encouragements = listOf(
        "加油！做完这项就有星星啦~",
        "你真棒！继续保持！",
        "别着急，慢慢来，我陪着你~",
        "还差一点点就完成了，冲鸭！",
        "这道题仔细看看就会了！",
        "休息一下喝口水吧~",
        "今天的你比昨天更厉害了呢！",
        "做完作业我们去看荣誉墙！"
    )

    fun randomEncouragement(): String = encouragements.random()

    /** 时间感知问候 */
    fun greeting(): String {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour in 6..8 -> "早上好"
            hour in 9..11 -> "上午好"
            hour in 12..13 -> "中午好"
            hour in 14..17 -> "下午好"
            else -> "晚上好"
        }
    }
}
