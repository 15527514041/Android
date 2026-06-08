package com.yida.bear.data.model

import java.util.UUID

/**
 * 作业项 / 任务项
 */
data class Homework(
    val id: String = UUID.randomUUID().toString(),
    val subject: Subject,
    val title: String,           // 作业内容，如"朗读课文第5课"
    val detail: String = "",     // 补充说明
    val estimatedMinutes: Int = 20, // 预计用时（分钟）
    val isCompleted: Boolean = false,
    val completedAt: Long = 0,   // 完成时间戳
    val date: String = ""        // 日期 yyyy-MM-dd
)

/**
 * 快捷添加作业的表单数据
 */
data class HomeworkForm(
    val subject: Subject = Subject.OTHER,
    val title: String = "",
    val detail: String = "",
    val estimatedMinutes: Int = 20
) {
    fun isValid() = title.isNotBlank()

    fun toHomework(date: String) = Homework(
        subject = subject,
        title = title,
        detail = detail,
        estimatedMinutes = estimatedMinutes,
        date = date
    )
}
