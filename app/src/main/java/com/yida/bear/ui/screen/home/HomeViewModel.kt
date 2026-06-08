package com.yida.bear.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yida.bear.data.mock.MockData
import com.yida.bear.data.repository.BadgeRepository
import com.yida.bear.data.repository.HomeworkRepository
import kotlinx.coroutines.flow.*
import com.yida.bear.data.model.Homework
import com.yida.bear.data.model.Subject

class HomeViewModel : ViewModel() {

    // ── 作业数据 ──
    val homeworkList: StateFlow<List<Homework>> = HomeworkRepository.homework
    val habitsList: StateFlow<List<Homework>> = HomeworkRepository.habits

    val completionRate: StateFlow<Float> = homeworkList.map { list ->
        if (list.isEmpty()) 1f
        else list.count { it.isCompleted }.toFloat() / list.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val completedCount: StateFlow<Int> = homeworkList.map { list ->
        list.count { it.isCompleted }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingCount: StateFlow<Int> = homeworkList.map { list ->
        list.count { !it.isCompleted }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCount: StateFlow<Int> = homeworkList.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    /** 按科目分组的作业 */
    val subjectsWithStatus: StateFlow<List<SubjectStatus>> = homeworkList.map { list ->
        val grouped = list.groupBy { it.subject }
        grouped.map { (subject, tasks) ->
            SubjectStatus(
                subject = subject,
                total = tasks.size,
                completed = tasks.count { it.isCompleted }
            )
        }.sortedBy { it.subject.sortOrder }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── 荣誉数据 ──
    val totalStars: StateFlow<Int> = BadgeRepository.userProgress
        .map { it.totalStars }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 23)

    val streakDays: StateFlow<Int> = BadgeRepository.userProgress
        .map { it.currentStreak }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 12)

    // ── 问候语 ──
    val greeting: String = MockData.greeting()

    // ── 熊宝消息 ──
    val bearMessage: StateFlow<String> = combine(
        pendingCount,
        completionRate
    ) { pending, rate ->
        when {
            pending == 0 -> "全部完成！你太厉害了！🎉"
            pending <= 2 -> "还有 $pending 项作业，加油哦！"
            rate >= 0.5f -> "已经完成一半啦，继续坚持！"
            else -> "今天有 $pending 项作业，我们一起完成吧！"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "今天要加油哦！")
}

data class SubjectStatus(
    val subject: Subject,
    val total: Int,
    val completed: Int
) {
    val isDone: Boolean get() = total > 0 && completed == total
    val icon: String get() = if (isDone) "✅" else subject.emoji
    val statusText: String get() = if (isDone) "完成" else "$completed/$total"
}
