package com.yida.bear.monitor.analyzer

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs
import kotlin.math.atan2

/**
 * 身体姿态数据
 */
data class BodyPoseData(
    val shoulderAngle: Float,        // 肩膀连线角度（度），偏离水平方向
    val noseToShoulderRatio: Float,  // 鼻子到肩膀中心的垂直距离比例
    val isSideways: Boolean,         // 是否侧身趴桌
    val isDetected: Boolean          // 是否检测到人体
)

/**
 * Pose Lite 人体姿态分析器
 *
 * 使用 MediaPipe Pose Landmarker Lite
 * 输出 17 个 COCO 关键点，本模块仅使用上半身关键点：
 * - 0: Nose
 * - 11: Left Shoulder
 * - 12: Right Shoulder
 *
 * 用于检测：侧身趴桌（肩膀角度异常）
 */
object BodyPoseAnalyzer {

    // COCO 关键点索引（Pose Lite 输出）
    private const val NOSE = 0
    private const val LEFT_SHOULDER = 11
    private const val RIGHT_SHOULDER = 12

    // 阈值
    private const val SIDE_SITTING_ANGLE = 20f   // 肩膀偏角 > 20° 判定侧身

    /**
     * 分析身体姿态
     */
    fun analyze(landmarks: List<NormalizedLandmark>): BodyPoseData {
        // Pose Lite 至少需要 13 个关键点（0-12）
        if (landmarks.size < 13) {
            return BodyPoseData(0f, 0f, false, false)
        }

        val nose = landmarks[NOSE]
        val leftShoulder = landmarks[LEFT_SHOULDER]
        val rightShoulder = landmarks[RIGHT_SHOULDER]

        // ── 肩膀连线角度 ──
        // 正常坐姿：肩膀接近水平（角度接近 0°）
        // 侧身趴桌：肩膀连线倾斜（角度 > 20° 或 < -20°）
        val dx = rightShoulder.x() - leftShoulder.x()
        val dy = rightShoulder.y() - leftShoulder.y()
        val shoulderAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        // atan2 输出范围 -180~180，正常水平约为 0° 或 180°
        val normalizedAngle = if (abs(shoulderAngle) > 90f) {
            shoulderAngle - 180f   // 调整到 -90~90 范围
        } else {
            shoulderAngle
        }

        // ── 鼻子到肩膀中心的垂直距离 ──
        // 前倾时鼻子更靠近肩膀（距离减小）
        val shoulderCenterY = (leftShoulder.y() + rightShoulder.y()) / 2f
        val noseToShoulderRatio = (nose.y() - shoulderCenterY).coerceIn(0f, 1f)

        // ── 侧身判定 ──
        val isSideways = abs(normalizedAngle) > SIDE_SITTING_ANGLE

        return BodyPoseData(
            shoulderAngle = normalizedAngle,
            noseToShoulderRatio = noseToShoulderRatio,
            isSideways = isSideways,
            isDetected = true
        )
    }
}
