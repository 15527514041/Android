package com.yida.bear.data.repository

import com.yida.bear.data.mock.MockData
import com.yida.bear.data.model.Homework
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 作业数据仓库
 * MVP 阶段读 Mock 数据，V2 替换为 DataStore/API
 */
object HomeworkRepository {

    private val _homework = MutableStateFlow(MockData.todayHomework())
    val homework: StateFlow<List<Homework>> = _homework.asStateFlow()

    private val _habits = MutableStateFlow(MockData.todayHabits())
    val habits: StateFlow<List<Homework>> = _habits.asStateFlow()

    /** 切换作业完成状态 */
    fun toggleComplete(id: String) {
        _homework.update { list ->
            list.map { item ->
                if (item.id == id) {
                    item.copy(
                        isCompleted = !item.isCompleted,
                        completedAt = if (!item.isCompleted) System.currentTimeMillis() else 0
                    )
                } else item
            }
        }
    }

    /** 添加作业 */
    fun addHomework(homework: Homework) {
        _homework.update { it + homework }
    }

    /** 删除作业 */
    fun removeHomework(id: String) {
        _homework.update { it.filter { h -> h.id != id } }
    }

    /** 切换习惯打卡 */
    fun toggleHabit(id: String) {
        _habits.update { list ->
            list.map { item ->
                if (item.id == id) {
                    item.copy(
                        isCompleted = !item.isCompleted,
                        completedAt = if (!item.isCompleted) System.currentTimeMillis() else 0
                    )
                } else item
            }
        }
    }

    /** 全部完成 */
    fun completeAll() {
        _homework.update { list ->
            list.map { item ->
                if (!item.isCompleted) item.copy(
                    isCompleted = true,
                    completedAt = System.currentTimeMillis()
                ) else item
            }
        }
    }

    /** 完成率 */
    fun completionRate(): Float {
        val list = _homework.value
        if (list.isEmpty()) return 1f
        return list.count { it.isCompleted }.toFloat() / list.size
    }

    /** 已完成数 */
    fun completedCount(): Int = _homework.value.count { it.isCompleted }

    /** 总任务数 */
    fun totalCount(): Int = _homework.value.size

    /** 未完成数 */
    fun pendingCount(): Int = _homework.value.count { !it.isCompleted }
}
