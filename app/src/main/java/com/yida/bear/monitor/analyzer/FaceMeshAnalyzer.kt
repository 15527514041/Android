package com.yida.bear.monitor.analyzer

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * 头部姿态 + 视线方向数据
 */
data class HeadPoseData(
    val pitch: Float,           // 低头/抬头角度（度），正值=低头
    val yaw: Float,             // 左右转动（度），正值=右转
    val roll: Float,            // 歪头（度），正值=右歪
    val faceBboxArea: Float,    // 面部 bounding box 面积（归一化 0~1）
    val gazeX: Float,           // 视线水平偏移（-1~1，负=左，正=右）
    val gazeY: Float,           // 视线垂直偏移（-1~1，负=上，正=下）
    val isDetected: Boolean     // 是否检测到人脸
)

/**
 * Face Mesh 468/478 关键点分析器
 *
 * 输出：头部姿态（pitch/yaw/roll）+ 视线方向（gazeX/gazeY）+ 面部面积
 *
 * 算法说明（比例估算法，低算力）：
 * - Pitch：通过鼻尖在眼-下巴连线中的比例位置映射角度
 * - Yaw：通过鼻尖在左右眼之间的偏移比例映射角度
 * - Roll：双眼连线与水平方向的夹角
 * - 视线：虹膜中心相对眼眶中心的位置偏移
 */
object FaceMeshAnalyzer {

    // MediaPipe FaceLandmarker (478 点) 关键索引
    private const val NOSE_TIP = 1
    private const val LEFT_EYE_INNER = 133
    private const val LEFT_EYE_OUTER = 33
    private const val RIGHT_EYE_INNER = 362
    private const val RIGHT_EYE_OUTER = 263
    private const val LEFT_IRIS = 468       // 左眼虹膜中心
    private const val RIGHT_IRIS = 473      // 右眼虹膜中心
    private const val MOUTH_LEFT = 61
    private const val MOUTH_RIGHT = 291
    private const val CHIN = 152

    /**
     * 分析头部姿态和视线方向
     */
    fun analyze(landmarks: List<NormalizedLandmark>): HeadPoseData {
        // 放宽校验：确保有足够的关键点
        if (landmarks.size < 400) {
            return HeadPoseData(0f, 0f, 0f, 0f, 0f, 0f, false)
        }

        val nose = landmarks[NOSE_TIP]
        val leftEyeOuter = landmarks[LEFT_EYE_OUTER]
        val rightEyeOuter = landmarks[RIGHT_EYE_OUTER]
        val leftEyeInner = landmarks[LEFT_EYE_INNER]
        val rightEyeInner = landmarks[RIGHT_EYE_INNER]
        val chin = landmarks[CHIN]

        // ── 眼睛相关坐标 ──
        val eyeCenterY = (leftEyeOuter.y() + rightEyeOuter.y()) / 2f

        // ── 1. Pitch（低头/抬头）──
        // 原理：平视时鼻尖在眼-下巴连线的约 25% 位置
        // 低头时鼻尖更靠近下巴，比例增大
        val eyeToChinY = chin.y() - eyeCenterY
        val noseToEyeY = nose.y() - eyeCenterY
        val pitchRatio = if (abs(eyeToChinY) > 0.001f) {
            noseToEyeY / eyeToChinY
        } else 0.25f
        // 正常范围 0.2~0.3，低于 0.15 仰头，高于 0.35 低头
        val pitch = (pitchRatio - 0.25f) * 180f   // 映射到角度

        // ── 2. Yaw（左右转动）──
        // 原理：平视时鼻尖在两眼中间
        // 转头时鼻尖偏向一侧
        val eyeWidth = rightEyeOuter.x() - leftEyeOuter.x()
        val noseOffsetRatio = if (abs(eyeWidth) > 0.001f) {
            (nose.x() - leftEyeOuter.x()) / eyeWidth - 0.5f
        } else 0f
        val yaw = noseOffsetRatio * 90f

        // ── 3. Roll（歪头）──
        // 原理：双眼连线与水平方向的夹角
        val dx = rightEyeOuter.x() - leftEyeOuter.x()
        val dy = rightEyeOuter.y() - leftEyeOuter.y()
        val roll = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

        // ── 4. Face BBox Area（离屏距离估计）──
        // 原理：脸离屏幕越近，Bounding Box 面积越大
        var minX = 1f; var maxX = 0f; var minY = 1f; var maxY = 0f
        val step = if (landmarks.size > 200) 2 else 1  // 降采样提速
        var i = 0
        while (i < landmarks.size) {
            val lm = landmarks[i]
            if (lm.x() < minX) minX = lm.x()
            if (lm.x() > maxX) maxX = lm.x()
            if (lm.y() < minY) minY = lm.y()
            if (lm.y() > maxY) maxY = lm.y()
            i += step
        }
        val faceBboxArea = (maxX - minX) * (maxY - minY)

        // ── 5. 视线方向（虹膜相对眼眶位置）──
        var gazeX = 0f
        var gazeY: Float

        if (landmarks.size >= 474) {
            val leftIris = landmarks[LEFT_IRIS]
            val rightIris = landmarks[RIGHT_IRIS]

            // 左眼：虹膜在左眼眶中的位置
            val leftEyeWidth = leftEyeInner.x() - leftEyeOuter.x()
            if (abs(leftEyeWidth) > 0.001f) {
                val leftGazeX = (leftIris.x() - leftEyeOuter.x()) / leftEyeWidth - 0.5f
                gazeX += leftGazeX
            }

            // 右眼：虹膜在右眼眶中的位置
            val rightEyeWidth = rightEyeInner.x() - rightEyeOuter.x()
            if (abs(rightEyeWidth) > 0.001f) {
                val rightGazeX = (rightIris.x() - rightEyeOuter.x()) / rightEyeWidth - 0.5f
                gazeX += rightGazeX
            }
            gazeX /= 2f  // 取平均

            // 视线垂直方向（使用鼻子的俯仰 + 虹膜垂直位置辅助）
            // 简化：用 pitch 反映整体头部俯仰，同时用虹膜垂直位置微调
            val leftGazeY = (leftIris.y() - (leftEyeOuter.y())) // 相对眼眶上沿
            gazeY = leftGazeY * 2f - 0.5f
        } else {
            // 无虹膜数据时，用 pitch 近似视线方向
            gazeY = pitch / 45f
            gazeX = yaw / 45f
        }

        return HeadPoseData(
            pitch = pitch,
            yaw = yaw,
            roll = roll,
            faceBboxArea = faceBboxArea,
            gazeX = gazeX.coerceIn(-1f, 1f),
            gazeY = gazeY.coerceIn(-1f, 1f),
            isDetected = true
        )
    }
}
