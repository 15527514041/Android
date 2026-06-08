package com.yida.bear.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 日期工具
 */
object DateUtil {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayFormatter = DateTimeFormatter.ofPattern("M 月 d 日")

    /** 今日 yyyy-MM-dd */
    fun today(): String = LocalDate.now().format(dateFormatter)

    /** 显示格式 M月d日 */
    fun displayDate(date: String): String {
        return try {
            val d = LocalDate.parse(date, dateFormatter)
            d.format(displayFormatter)
        } catch (_: Exception) {
            date
        }
    }

    /** 周几 */
    fun dayOfWeek(date: String): String {
        return try {
            val d = LocalDate.parse(date, dateFormatter)
            when (d.dayOfWeek.value) {
                1 -> "周一"
                2 -> "周二"
                3 -> "周三"
                4 -> "周四"
                5 -> "周五"
                6 -> "周六"
                7 -> "周日"
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }
}
