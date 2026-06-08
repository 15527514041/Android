package com.yida.bear.monitor.rule

/**
 * 规则阈值配置 —— 集中管理所有检测阈值和计时参数
 *
 * 所有值均可由用户在设置中自定义
 */
object RuleConfig {

    // ════════════════════════════════════════════
    //  坐姿检测阈值
    // ════════════════════════════════════════════

    /** 低头判定：Pitch 角度阈值（度），正常平视约 0-10°，> 20° 为低头 */
    const val PITCH_THRESHOLD = 20f

    /** 歪头判定：Roll 角度阈值（度），> 25° 为明显歪头 */
    const val ROLL_THRESHOLD = 25f

    /** 离屏过近：面部 BBox 面积阈值（归一化 0~1），> 0.18 表示脸离屏幕太近 */
    const val FACE_AREA_THRESHOLD = 0.18f

    /** 侧身趴桌：肩膀偏角阈值（度），> 20° 判定侧身 */
    const val SIDE_SITTING_ANGLE = 20f

    // ════════════════════════════════════════════
    //  分心检测阈值
    // ════════════════════════════════════════════

    /** 走神：视线水平偏移阈值（归一化 -1~1），> 0.5 或 < -0.5 表示视线偏离屏幕 */
    const val GAZE_X_THRESHOLD = 0.5f

    /** 走神：视线垂直偏移阈值 */
    const val GAZE_Y_THRESHOLD = 0.5f

    /** 手部频繁动作：手腕帧间位移速度阈值 */
    const val HAND_SPEED_THRESHOLD = 0.015f

    /** 把玩文具：手指弯曲度阈值（0~1），> 0.6 表示抓握姿势 */
    const val FINGER_CURL_THRESHOLD = 0.6f

    /** 摸鱼发呆：人脸静止判定（Pitch/Yaw 变化 < 此值） */
    const val FACE_STILL_THRESHOLD = 3f

    /** 摸鱼发呆：手部静止判定（手腕位移 < 此值） */
    const val HAND_STILL_THRESHOLD = 0.005f

    /** 摸鱼发呆：手部 BBox 面积阈值（超过此值可能是在写字，不算发呆） */
    const val HAND_ACTIVE_AREA = 0.02f

    // ════════════════════════════════════════════
    //  防误触延时阈值（毫秒）
    // ════════════════════════════════════════════

    /** 坐姿违规持续触发时间 |
     *  低头/歪头/过近/侧身 需持续 N 毫秒才判定违规
     */
    const val POSTURE_DURATION_MS = 2000L     // 2 秒

    /** 走神视线偏移持续触发时间 */
    const val GAZE_DURATION_MS = 3000L         // 3 秒

    /** 手部异常连续帧数（帧级别的快速判定） */
    const val HAND_CONSECUTIVE_FRAMES = 3

    /** 摸鱼发呆持续触发时间 */
    const val STARING_DURATION_MS = 5000L      // 5 秒

    // ════════════════════════════════════════════
    //  冷却时间（毫秒）
    // ════════════════════════════════════════════

    /** 同类违规提醒冷却时间 */
    const val COOLDOWN_MS = 20000L             // 20 秒

    /** 摸鱼发呆冷却时间（更宽松） */
    const val STARING_COOLDOWN_MS = 30000L     // 30 秒
}
