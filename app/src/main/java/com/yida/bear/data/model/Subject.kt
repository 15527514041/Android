package com.yida.bear.data.model

/**
 * 科目枚举
 */
enum class Subject(
    val displayName: String,
    val emoji: String,
    val sortOrder: Int
) {
    CHINESE("语文", "📖", 0),
    MATH("数学", "🧮", 1),
    ENGLISH("英语", "🔤", 2),
    READING("阅读", "📚", 3),
    SCIENCE("科学", "🔬", 4),
    ART("美术", "🎨", 5),
    SPORT("体育", "⚽", 6),
    HABIT("习惯", "🌱", 7),
    OTHER("其他", "📋", 8)
}
