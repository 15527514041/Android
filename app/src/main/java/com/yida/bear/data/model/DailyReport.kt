package com.yida.bear.data.model

/**
 * 每日学习报告
 */
data class DailyReport(
    val date: String,                        // yyyy-MM-dd
    val totalTasks: Int,                     // 总作业数
    val completedTasks: Int,                 // 完成任务数
    val totalMinutes: Int,                   // 总用时（分钟）
    val earnedStars: Int,                    // 获得星星
    val streakDays: Int,                     // 连续打卡天数
    val subjectBreakdown: List<SubjectTime>, // 各科用时
    val unfinishedTasks: List<String>,       // 未完成任务标题
    val bearMessage: String                  // 熊宝寄语
)

/**
 * 各科用时统计
 */
data class SubjectTime(
    val subject: Subject,
    val displayName: String,
    val minutes: Int,
    val emoji: String
)

/**
 * 生成今日报告
 */
fun generateReport(
    date: String,
    allTasks: List<Homework>,
    streakDays: Int
): DailyReport {
    val completed = allTasks.filter { it.isCompleted }
    val unfinished = allTasks.filter { !it.isCompleted }

    // 按科目统计用时
    val subjectMinutes = allTasks
        .groupBy { it.subject }
        .map { (subject, tasks) ->
            SubjectTime(
                subject = subject,
                displayName = subject.displayName,
                minutes = tasks.sumOf { it.estimatedMinutes },
                emoji = subject.emoji
            )
        }
        .sortedBy { it.subject.sortOrder }

    val completedCount = completed.size
    val totalCount = allTasks.size
    val earnedStars = completedCount // 每完成一项得1颗星

    // 熊宝寄语
    val bearMessage = when {
        completedCount == totalCount && totalCount > 0 ->
            "太棒了！今天全部完成，你真厉害！🎉"
        completedCount >= totalCount * 0.8 && totalCount > 0 ->
            "今天表现不错！明天继续加油哦~ 💪"
        completedCount >= totalCount * 0.5 ->
            "还有进步空间，明天可以做得更好！🌟"
        totalCount == 0 ->
            "今天没有作业呢，记得看看有没有遗漏的哦~"
        else ->
            "别灰心，每天进步一点点就是最棒的！🐻"
    }

    return DailyReport(
        date = date,
        totalTasks = totalCount,
        completedTasks = completedCount,
        totalMinutes = allTasks.sumOf { it.estimatedMinutes },
        earnedStars = earnedStars,
        streakDays = streakDays,
        subjectBreakdown = subjectMinutes,
        unfinishedTasks = unfinished.map { it.title },
        bearMessage = bearMessage
    )
}
