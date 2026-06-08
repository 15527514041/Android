package com.yida.bear.monitor.analyzer

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 手部动作数据
 */
data class HandData(
    val wristSpeed: Float,         // 手腕移动速度（归一化距离/帧）
    val handBboxArea: Float,       // 手部 Bounding Box 面积
    val fingerCurl: Float,         // 手指弯曲度（0~1），0=张开，1=握拳
    val isMoving: Boolean,         // 是否频繁动作
    val leftHand: HandSideInfo,    // 左手信息
    val rightHand: HandSideInfo    // 右手信息
)

/**
 * 单只手详细信息
 */
data class HandSideInfo(
    val wristX: Float,
    val wristY: Float,
    val bboxArea: Float,
    val fingerCurl: Float
)

/**
 * Hands 手部动作分析器
 *
 * 使用 MediaPipe Hands 模型，输出 21 个手部关键点
 *
 * 关键点索引：
 * 0: 手腕 (WRIST)
 * 4: 拇指尖 (THUMB_TIP)
 * 8: 食指尖 (INDEX_TIP)
 * 12: 中指尖 (MIDDLE_TIP)
 * 16: 无名指尖 (RING_TIP)
 * 20: 小指尖 (PINKY_TIP)
 *
 * 检测能力：
 * - 手部频繁动作：手腕帧间位移速度
 * - 抓握/把玩动作：手指弯曲度（指尖到手腕距离 vs 手指伸直时距离）
 * - 把玩文具辅助：手部在画面中的区域大小和位置
 */
object HandAnalyzer {

    // 21 个手部关键点索引
    private const val WRIST = 0
    private const val THUMB_TIP = 4
    private const val INDEX_TIP = 8
    private const val MIDDLE_TIP = 12
    private const val RING_TIP = 16
    private const val PINKY_TIP = 20

    // 手指根部（用于计算弯曲度）
    private const val INDEX_MCP = 5   // 食指根部
    private const val MIDDLE_MCP = 9  // 中指根部
    private const val RING_MCP = 13   // 无名指根部
    private const val PINKY_MCP = 17  // 小指根部

    // 阈值
    private const val MOVEMENT_THRESHOLD = 0.015f   // 手腕位移速度阈值
    private const val CURL_THRESHOLD = 0.6f          // 手指弯曲度阈值（抓握判定）

    // 跨帧跟踪状态
    private var prevLeftWristX: Float? = null
    private var prevLeftWristY: Float? = null
    private var prevRightWristX: Float? = null
    private var prevRightWristY: Float? = null

    /**
     * 分析手部动作
     *
     * @param handLandmarksList list of hand landmarks, each inner list has 21 landmarks
     *   MediaPipe 按置信度排序，hands[0] 通常是左手或更清晰的手
     */
    fun analyze(handLandmarksList: List<List<NormalizedLandmark>>): HandData {
        if (handLandmarksList.isEmpty()) {
            return HandData(0f, 0f, 0f, false, HandSideInfo(0f,0f,0f,0f), HandSideInfo(0f,0f,0f,0f))
        }

        var leftHand = HandSideInfo(0f, 0f, 0f, 0f)
        var rightHand = HandSideInfo(0f, 0f, 0f, 0f)
        var maxSpeed = 0f
        var totalArea = 0f
        var avgCurl = 0f

        for (handLandmarks in handLandmarksList) {
            val wrist = handLandmarks[WRIST]
            val nowX = wrist.x()
            val nowY = wrist.y()

            // ── 判断左右手（基于拇指方向） ──
            val thumbTip = handLandmarks[THUMB_TIP]
            val pinkyTip = handLandmarks[PINKY_TIP]
            val isRightHand = thumbTip.x() < pinkyTip.x()  // 右手拇指在左侧

            // ── 手腕速度计算（帧间位移） ──
            val prevX = if (isRightHand) prevRightWristX else prevLeftWristX
            val prevY = if (isRightHand) prevRightWristY else prevLeftWristY

            val speed = if (prevX != null && prevY != null) {
                val dx = nowX - prevX
                val dy = nowY - prevY
                sqrt(dx * dx + dy * dy)
            } else 0f

            if (speed > maxSpeed) maxSpeed = speed

            // 更新跨帧状态
            if (isRightHand) {
                prevRightWristX = nowX
                prevRightWristY = nowY
            } else {
                prevLeftWristX = nowX
                prevLeftWristY = nowY
            }

            // ── 手部 BBox 面积 ──
            var minX = 1f; var maxX = 0f; var minY = 1f; var maxY = 0f
            for (lm in handLandmarks) {
                if (lm.x() < minX) minX = lm.x()
                if (lm.x() > maxX) maxX = lm.x()
                if (lm.y() < minY) minY = lm.y()
                if (lm.y() > maxY) maxY = lm.y()
            }
            val area = (maxX - minX) * (maxY - minY)
            totalArea += area

            // ── 手指弯曲度（抓握检测） ──
            val fingerTips = listOf(INDEX_TIP, MIDDLE_TIP, RING_TIP, PINKY_TIP)
            val fingerMcps = listOf(INDEX_MCP, MIDDLE_MCP, RING_MCP, PINKY_MCP)
            var curlSum = 0f

            for (i in fingerTips.indices) {
                val tip = handLandmarks[fingerTips[i]]
                val mcp = handLandmarks[fingerMcps[i]]

                // 指尖到指根的距离（归一化）
                val fingerLen = sqrt(
                    (tip.x() - mcp.x()).toDouble().let { it * it } +
                    (tip.y() - mcp.y()).toDouble().let { it * it }
                ).toFloat()

                // 指尖到手腕的距离
                val fingerToWrist = sqrt(
                    (tip.x() - wrist.x()).toDouble().let { it * it } +
                    (tip.y() - wrist.y()).toDouble().let { it * it }
                ).toFloat()

                // 弯曲度 = 1 - (指尖到手腕距离 / 指尖到指根距离)
                // 张开手掌时 fingerToWrist 大，curl 小
                // 握拳时 fingerToWrist 小，curl 大
                val curl = if (fingerLen > 0.001f) {
                    (1f - fingerToWrist / (fingerLen * 2.5f)).coerceIn(0f, 1f)
                } else 0f
                curlSum += curl
            }
            val curl = curlSum / fingerTips.size

            // 构建手部信息
            val handInfo = HandSideInfo(
                wristX = nowX, wristY = nowY,
                bboxArea = area, fingerCurl = curl
            )
            if (isRightHand) {
                rightHand = handInfo
            } else {
                leftHand = handInfo
            }
            avgCurl = (avgCurl + curl) / 2f  // 简化平均
        }

        // 避免除以零
        val handCount = if (handLandmarksList.size > 0) handLandmarksList.size else 1
        avgCurl /= handCount

        return HandData(
            wristSpeed = maxSpeed,
            handBboxArea = totalArea,
            fingerCurl = avgCurl,
            isMoving = maxSpeed > MOVEMENT_THRESHOLD,
            leftHand = leftHand,
            rightHand = rightHand
        )
    }

    /**
     * 重置跨帧状态（监测开始/恢复时调用）
     */
    fun reset() {
        prevLeftWristX = null
        prevLeftWristY = null
        prevRightWristX = null
        prevRightWristY = null
    }
}
