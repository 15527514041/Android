package com.yida.bear.data.repository

import com.yida.bear.data.model.DailyReport
import com.yida.bear.data.model.generateReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 报告数据仓库
 */
object ReportRepository {

    private val _todayReport = MutableStateFlow<DailyReport?>(null)
    val todayReport: StateFlow<DailyReport?> = _todayReport.asStateFlow()

    /** 生成今日报告 */
    fun generateTodayReport() {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val allTasks = HomeworkRepository.homework.value + HomeworkRepository.habits.value
        val streakDays = BadgeRepository.streakDays()

        val report = generateReport(
            date = today,
            allTasks = allTasks,
            streakDays = streakDays
        )
        _todayReport.value = report
    }

    /** 清除报告（新的一天） */
    fun clearReport() {
        _todayReport.value = null
    }
}
