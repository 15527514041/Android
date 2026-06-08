package com.yida.bear.monitor.alert

import com.yida.bear.monitor.rule.ViolationEvent
import com.yida.bear.monitor.rule.ViolationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 弹窗提醒状态
 */
data class AlertState(
    val isVisible: Boolean = false,
    val title: String = "",
    val message: String = "",
    val type: ViolationType? = null
)

/**
 * 提醒管理器
 *
 * 将违规事件转为可视化 + 语音提醒
 * - 坐姿违规：弹窗 + TTS（曲奇语风格）
 * - 分心违规：弹窗 + TTS
 */
class AlertManager(private val ttsManager: TTSManager) {

    private val _alertState = MutableStateFlow(AlertState())
    val alertState: StateFlow<AlertState> = _alertState

    // 坐姿违规文案
    private val postureMessages = mapOf(
        ViolationType.HEAD_DOWN to Pair("坐直哦", "小脑袋抬起来，对颈椎好"),
        ViolationType.HEAD_TILT to Pair("坐端正", "不要歪头写作业哦"),
        ViolationType.TOO_CLOSE to Pair("离远一点", "眼睛离屏幕太近啦"),
        ViolationType.SIDE_SITTING to Pair("坐正了", "不要侧着身子写作业")
    )

    // 分心违规文案
    private val distractionMessages = mapOf(
        ViolationType.LOOK_AWAY to Pair("专心一点", "写完作业再玩哦"),
        ViolationType.HAND_FIDGETING to Pair("认真写作业", "不要玩东西啦"),
        ViolationType.HAND_OBJECT to Pair("放下东西", "专心写作业哦"),
        ViolationType.STARING to Pair("开始写吧", "不要发呆啦，快写作业")
    )

    /**
     * 处理违规事件
     */
    fun onViolation(event: ViolationEvent) {
        val msgPair = postureMessages[event.type] ?: distractionMessages[event.type] ?: return

        // 更新弹窗状态
        _alertState.value = AlertState(
            isVisible = true,
            title = msgPair.first,
            message = msgPair.second,
            type = event.type
        )

        // TTS 语音播报
        ttsManager.speak(msgPair.first)
    }

    /**
     * 关闭弹窗
     */
    fun dismissAlert() {
        _alertState.value = AlertState()
    }
}
