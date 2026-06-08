package com.yida.bear.monitor.rule

import com.yida.bear.monitor.analyzer.BodyPoseData
import com.yida.bear.monitor.analyzer.HandData
import com.yida.bear.monitor.analyzer.HeadPoseData
import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// ══════════════════════════════════════════════════════════
//  违规类型定义
// ══════════════════════════════════════════════════════════

enum class ViolationType {
    HEAD_DOWN,          // 低头驼背
    HEAD_TILT,          // 左右歪头
    TOO_CLOSE,          // 离屏过近
    SIDE_SITTING,       // 侧身趴桌
    LOOK_AWAY,          // 走神东张西望
    HAND_FIDGETING,     // 手部频繁小动作
    HAND_OBJECT,        // 把玩文具
    STARING             // 摸鱼发呆
}

data class ViolationEvent(
    val type: ViolationType,
    val timestamp: Long,
    val severity: Float    // 0.0 ~ 1.0
)

// ══════════════════════════════════════════════════════════
//  规则引擎 —— 8 种违规判定 + 防误触 + 冷却
// ══════════════════════════════════════════════════════════

class RuleEngine {

    // ── 最近帧状态缓存（用于摸鱼发呆检测） ──
    private var lastPitch: Float = 0f
    private var lastYaw: Float = 0f
    private var lastRoll: Float = 0f
    private var lastFaceArea: Float = 0f
    private var lastGazeX: Float = 0f
    private var lastGazeY: Float = 0f

    // ── 坐姿违规计时器 ──
    private var headDownStart: Long = 0L
    private var headTiltStart: Long = 0L
    private var tooCloseStart: Long = 0L
    private var sideSittingStart: Long = 0L

    // ── 分心违规计时器 ──
    private var lookAwayStart: Long = 0L
    private var handFidgetCount: Int = 0
    private var handObjectCount: Int = 0
    private var staringStart: Long = 0L

    // ── 冷却计时器 ──
    private var lastHeadDownAlert: Long = 0L
    private var lastHeadTiltAlert: Long = 0L
    private var lastTooCloseAlert: Long = 0L
    private var lastSideSittingAlert: Long = 0L
    private var lastLookAwayAlert: Long = 0L
    private var lastHandFidgetAlert: Long = 0L
    private var lastHandObjectAlert: Long = 0L
    private var lastStaringAlert: Long = 0L

    // ── 摸鱼发呆辅助状态 ──
    private var faceStillCounter: Int = 0
    private var handStillCounter: Int = 0

    // ── 输出 ──
    private val _violations = MutableStateFlow<ViolationEvent?>(null)
    val violations: StateFlow<ViolationEvent?> = _violations

    // ════════════════════════════════════════════════════
    //  核心方法
    // ════════════════════════════════════════════════════

    /**
     * 处理头部/面部数据
     */
    fun processHeadPose(data: HeadPoseData) {
        if (!data.isDetected) return
        val now = currentTimeMillis()

        // ── 低头检测 ──
        if (data.pitch > RuleConfig.PITCH_THRESHOLD) {
            if (headDownStart == 0L) headDownStart = now
            else if (now - headDownStart >= RuleConfig.POSTURE_DURATION_MS
                && now - lastHeadDownAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.HEAD_DOWN)
                lastHeadDownAlert = now
                headDownStart = 0L   // 重置计时器，防止重复触发
            }
        } else {
            headDownStart = 0L
        }

        // ── 歪头检测 ──
        if (abs(data.roll) > RuleConfig.ROLL_THRESHOLD) {
            if (headTiltStart == 0L) headTiltStart = now
            else if (now - headTiltStart >= RuleConfig.POSTURE_DURATION_MS
                && now - lastHeadTiltAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.HEAD_TILT)
                lastHeadTiltAlert = now
                headTiltStart = 0L
            }
        } else {
            headTiltStart = 0L
        }

        // ── 离屏过近检测 ──
        if (data.faceBboxArea > RuleConfig.FACE_AREA_THRESHOLD) {
            if (tooCloseStart == 0L) tooCloseStart = now
            else if (now - tooCloseStart >= RuleConfig.POSTURE_DURATION_MS
                && now - lastTooCloseAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.TOO_CLOSE)
                lastTooCloseAlert = now
                tooCloseStart = 0L
            }
        } else {
            tooCloseStart = 0L
        }

        // ── 走神检测（视线偏移） ──
        val gazeOff = abs(data.gazeX) > RuleConfig.GAZE_X_THRESHOLD
                || abs(data.gazeY) > RuleConfig.GAZE_Y_THRESHOLD
        if (gazeOff) {
            if (lookAwayStart == 0L) lookAwayStart = now
            else if (now - lookAwayStart >= RuleConfig.GAZE_DURATION_MS
                && now - lastLookAwayAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.LOOK_AWAY)
                lastLookAwayAlert = now
                lookAwayStart = 0L
            }
        } else {
            lookAwayStart = 0L
        }

        // ── 摸鱼发呆辅助：人脸静止判定 ──
        if (lastPitch != 0f) {
            val faceMoving = abs(data.pitch - lastPitch) > RuleConfig.FACE_STILL_THRESHOLD
                    || abs(data.yaw - lastYaw) > RuleConfig.FACE_STILL_THRESHOLD
            if (!faceMoving) {
                faceStillCounter++
            } else {
                faceStillCounter = 0
            }
        }

        // 更新缓存
        lastPitch = data.pitch
        lastYaw = data.yaw
        lastRoll = data.roll
        lastFaceArea = data.faceBboxArea
        lastGazeX = data.gazeX
        lastGazeY = data.gazeY
    }

    /**
     * 处理身体姿态数据
     */
    fun processBodyPose(data: BodyPoseData) {
        if (!data.isDetected) return
        val now = currentTimeMillis()

        // ── 侧身趴桌检测 ──
        if (data.isSideways) {
            if (sideSittingStart == 0L) sideSittingStart = now
            else if (now - sideSittingStart >= RuleConfig.POSTURE_DURATION_MS
                && now - lastSideSittingAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.SIDE_SITTING)
                lastSideSittingAlert = now
                sideSittingStart = 0L
            }
        } else {
            sideSittingStart = 0L
        }
    }

    /**
     * 处理手部数据
     */
    fun processHandData(data: HandData) {
        val now = currentTimeMillis()

        // ── 手部频繁小动作检测（连续 3 帧） ──
        if (data.isMoving) {
            handFidgetCount++
            if (handFidgetCount >= RuleConfig.HAND_CONSECUTIVE_FRAMES
                && now - lastHandFidgetAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.HAND_FIDGETING)
                lastHandFidgetAlert = now
                handFidgetCount = 0
            }
        } else {
            handFidgetCount = 0
        }

        // ── 把玩文具检测（抓握姿势 + 手部在桌面区域） ──
        val isGrasping = data.fingerCurl > RuleConfig.FINGER_CURL_THRESHOLD
        val handOnDesk = data.handBboxArea > 0.01f   // 手在画面中（非消失）
        if (isGrasping && handOnDesk) {
            handObjectCount++
            if (handObjectCount >= RuleConfig.HAND_CONSECUTIVE_FRAMES
                && now - lastHandObjectAlert >= RuleConfig.COOLDOWN_MS) {
                emitViolation(ViolationType.HAND_OBJECT)
                lastHandObjectAlert = now
                handObjectCount = 0
            }
        } else {
            handObjectCount = 0
        }

        // ── 摸鱼发呆辅助：手部静止判定 ──
        val handStill = !data.isMoving && data.handBboxArea < RuleConfig.HAND_ACTIVE_AREA
        if (handStill) {
            handStillCounter++
        } else {
            handStillCounter = 0
        }

        // ── 摸鱼发呆综合判定 ──
        if (faceStillCounter >= 5 && handStillCounter >= 3) {  // ~1秒静止
            if (staringStart == 0L) staringStart = now
            else if (now - staringStart >= RuleConfig.STARING_DURATION_MS
                && now - lastStaringAlert >= RuleConfig.STARING_COOLDOWN_MS) {
                emitViolation(ViolationType.STARING)
                lastStaringAlert = now
                staringStart = 0L
                faceStillCounter = 0
                handStillCounter = 0
            }
        } else {
            staringStart = 0L
        }
    }

    /**
     * 重置所有状态（监测开始/恢复时调用）
     */
    fun reset() {
        headDownStart = 0L
        headTiltStart = 0L
        tooCloseStart = 0L
        sideSittingStart = 0L
        lookAwayStart = 0L
        handFidgetCount = 0
        handObjectCount = 0
        staringStart = 0L
        faceStillCounter = 0
        handStillCounter = 0

        lastPitch = 0f
        lastYaw = 0f
        lastRoll = 0f
        lastFaceArea = 0f
        lastGazeX = 0f
        lastGazeY = 0f
    }

    // ── 内部 ──

    private fun emitViolation(type: ViolationType) {
        _violations.value = ViolationEvent(
            type = type,
            timestamp = currentTimeMillis(),
            severity = when (type) {
                ViolationType.STARING -> 0.6f
                ViolationType.LOOK_AWAY, ViolationType.HAND_FIDGETING,
                ViolationType.HAND_OBJECT -> 0.7f
                ViolationType.HEAD_DOWN, ViolationType.HEAD_TILT,
                ViolationType.TOO_CLOSE, ViolationType.SIDE_SITTING -> 0.8f
            }
        )
    }

    private fun currentTimeMillis() = System.currentTimeMillis()
}
