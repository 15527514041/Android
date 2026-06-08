package com.yida.bear.monitor.engine

import android.content.Context
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.yida.bear.monitor.analyzer.BodyPoseAnalyzer
import com.yida.bear.monitor.analyzer.BodyPoseData
import com.yida.bear.monitor.analyzer.FaceMeshAnalyzer
import com.yida.bear.monitor.analyzer.HandAnalyzer
import com.yida.bear.monitor.analyzer.HandData
import com.yida.bear.monitor.analyzer.HeadPoseData

/**
 * 检测引擎 —— MediaPipe 推理调度器
 *
 * 设计要点：
 * - 全程 CPU 推理（无 GPU 委托）
 * - 单线程串行执行（在 CameraThread 上同步调用）
 * - 帧计数器控制推理间隔
 * - IMAGE 模式（同步）
 *
 * 模型文件需放入 app/src/main/assets/：
 * - face_landmarker.task
 * - pose_landmarker_lite.task
 * - hand_landmarker.task
 */
class DetectionEngine(private val context: Context) {

    private var faceLandmarker: FaceLandmarker? = null
    private var poseLandmarker: PoseLandmarker? = null
    private var handLandmarker: HandLandmarker? = null

    private var frameCounter = 0

    val faceAvailable: Boolean get() = faceLandmarker != null
    val poseAvailable: Boolean get() = poseLandmarker != null
    val handAvailable: Boolean get() = handLandmarker != null

    var onHeadPoseResult: ((HeadPoseData) -> Unit)? = null
    var onBodyPoseResult: ((BodyPoseData) -> Unit)? = null
    var onHandResult: ((HandData) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    /**
     * 初始化所有模型
     * @return true 表示至少 Face 模型加载成功
     */
    fun initialize(): Boolean {
        try {
            // ── Face Landmarker（核心，必须成功） ──
            var faceOk = false
            try {
                val baseOptions = BaseOptions.builder()
                    .setModelAssetPath("face_landmarker.task")  // ← 指定模型文件
                    .setDelegate(Delegate.CPU)
                    .build()
                val options = FaceLandmarker.FaceLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumFaces(1)
                    .setOutputFaceBlendshapes(false)
                    .setMinFaceDetectionConfidence(0.6f)
                    .build()
                faceLandmarker = FaceLandmarker.createFromOptions(context, options)
                faceOk = faceLandmarker != null
            } catch (e: Throwable) {
                onError?.invoke("面部模型加载失败: ${e.localizedMessage?.take(80)}")
            }

            // ── Pose Landmarker Lite（可选） ──
            try {
                val baseOptions = BaseOptions.builder()
                    .setModelAssetPath("pose_landmarker_lite.task")
                    .setDelegate(Delegate.CPU)
                    .build()
                val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.IMAGE)
                    .setMinPoseDetectionConfidence(0.5f)
                    .setMinTrackingConfidence(0.5f)
                    .build()
                poseLandmarker = PoseLandmarker.createFromOptions(context, options)
            } catch (_: Throwable) {
                poseLandmarker = null
            }

            // ── Hand Landmarker（可选） ──
            try {
                val baseOptions = BaseOptions.builder()
                    .setModelAssetPath("hand_landmarker.task")
                    .setDelegate(Delegate.CPU)
                    .build()
                val options = HandLandmarker.HandLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumHands(2)
                    .setMinHandDetectionConfidence(0.5f)
                    .build()
                handLandmarker = HandLandmarker.createFromOptions(context, options)
            } catch (_: Throwable) {
                handLandmarker = null
            }

            if (!faceOk) {
                onError?.invoke("核心面部模型加载失败, 检测功能不可用")
                return false
            }
            return true
        } catch (e: Throwable) {
            onError?.invoke("AI 引擎初始化失败: ${e.localizedMessage?.take(80)}")
            return false
        }
    }

    fun processFrame(mpImage: MPImage) {
        frameCounter++
        processFace(mpImage)
        if (frameCounter % 2 == 0) processPose(mpImage)
        if (frameCounter % 3 == 0) processHands(mpImage)
    }

    fun release() {
        try {
            faceLandmarker?.close()
            poseLandmarker?.close()
            handLandmarker?.close()
        } catch (_: Exception) {}
        faceLandmarker = null
        poseLandmarker = null
        handLandmarker = null
        frameCounter = 0
    }

    private fun processFace(mpImage: MPImage) {
        try {
            val result = faceLandmarker?.detect(mpImage) ?: return
            if (result.faceLandmarks().isNotEmpty()) {
                val landmarks = result.faceLandmarks()[0]
                if (landmarks.size >= 400) {
                    val headPose = FaceMeshAnalyzer.analyze(landmarks)
                    onHeadPoseResult?.invoke(headPose)
                }
            }
        } catch (_: Exception) {}
    }

    private fun processPose(mpImage: MPImage) {
        try {
            val result = poseLandmarker?.detect(mpImage) ?: return
            if (result.landmarks().isNotEmpty()) {
                val landmarks = result.landmarks()[0]
                val bodyPose = BodyPoseAnalyzer.analyze(landmarks)
                onBodyPoseResult?.invoke(bodyPose)
            }
        } catch (_: Exception) {}
    }

    private fun processHands(mpImage: MPImage) {
        try {
            val result = handLandmarker?.detect(mpImage) ?: return
            if (result.landmarks().isNotEmpty()) {
                val handData = HandAnalyzer.analyze(result.landmarks())
                onHandResult?.invoke(handData)
            }
        } catch (_: Exception) {}
    }
}
