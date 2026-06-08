package com.yida.bear.monitor.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yida.bear.monitor.alert.AlertManager
import com.yida.bear.monitor.alert.AlertState
import com.yida.bear.monitor.alert.TTSManager
import com.yida.bear.monitor.engine.CameraManager
import com.yida.bear.monitor.engine.DetectionEngine
import com.yida.bear.monitor.engine.FrameProcessor
import com.yida.bear.monitor.rule.RuleEngine
import com.yida.bear.monitor.analyzer.HandAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 监测页面 ViewModel
 *
 * 职责：
 * - 连接 CameraManager → DetectionEngine → RuleEngine → AlertManager
 * - 管理监测生命周期（start/stop）
 * - 暴露 UI 状态（监测中/已停止、弹窗、设备信息、错误信息）
 */
class MonitorViewModel(application: Application) : AndroidViewModel(application) {

    private var detectionEngine: DetectionEngine? = null
    private var cameraManager: CameraManager? = null
    val ruleEngine = RuleEngine()
    val ttsManager = TTSManager(application)
    val alertManager = AlertManager(ttsManager)

    // ── UI 状态 ──
    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring

    val alertState: StateFlow<AlertState> = alertManager.alertState

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    val deviceInfo: String = getDeviceInfo(application)

    /**
     * 启动监测
     * 防崩溃处理：任何异常都会设置 errorMessage 而非崩溃
     */
    fun startMonitoring(textureView: android.view.TextureView) {
        if (_isMonitoring.value) return
        _errorMessage.value = null

        try {
            val ctx = getApplication<Application>()

            // 1. 初始化推理引擎
            val engine = DetectionEngine(ctx)
            engine.onError = { msg -> _errorMessage.value = msg }
            val initOk = engine.initialize()
            if (!initOk) {
                // onError 已经设置具体错误信息，只在没有具体错误时设默认值
                if (_errorMessage.value == null) {
                    _errorMessage.value = "AI 模型加载失败，请检查设备兼容性"
                }
                return
            }
            detectionEngine = engine

            // 2. 连接 DetectionEngine → RuleEngine
            engine.onHeadPoseResult = { data ->
                ruleEngine.processHeadPose(data)
            }
            engine.onBodyPoseResult = { data ->
                ruleEngine.processBodyPose(data)
            }
            engine.onHandResult = { data ->
                ruleEngine.processHandData(data)
            }

            // 3. 连接 RuleEngine → AlertManager
            viewModelScope.launch {
                ruleEngine.violations.collectLatest { event ->
                    if (event != null) {
                        alertManager.onViolation(event)
                    }
                }
            }

            // 4. 创建相机管理器
            cameraManager = CameraManager(
                textureView = textureView,
                targetFps = 8,
                frameWidth = 640,
                frameHeight = 480,
                onBitmapFrame = { bitmap -> processCameraFrame(bitmap) },
                onError = { msg -> _errorMessage.value = msg }
            )
            cameraManager?.start()

            // 5. 重置分析器状态
            HandAnalyzer.reset()
            ruleEngine.reset()

            _isMonitoring.value = true
        } catch (e: Throwable) {
            _errorMessage.value = "启动监测失败: ${e.localizedMessage ?: "未知错误"}"
            _isMonitoring.value = false
            // 确保资源释放
            try {
                cameraManager?.stop()
                detectionEngine?.release()
            } catch (_: Exception) {}
        }
    }

    fun stopMonitoring() {
        if (!_isMonitoring.value) return
        try {
            cameraManager?.stop()
            detectionEngine?.release()
        } catch (_: Exception) {}
        cameraManager = null
        detectionEngine = null
        ruleEngine.reset()
        _isMonitoring.value = false
    }

    fun dismissAlert() {
        alertManager.dismissAlert()
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
        ttsManager.release()
    }

    private fun processCameraFrame(bitmap: Bitmap) {
        val engine = detectionEngine ?: return
        try {
            val mpImage = FrameProcessor.fromBitmap(bitmap)
            engine.processFrame(mpImage)
        } catch (_: Exception) {}
    }

    companion object {
        private fun getDeviceInfo(context: android.content.Context): String {
            return try {
                val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE)
                        as android.app.ActivityManager
                val mi = android.app.ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                val ramGB = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
                if (ramGB >= 3.5) "标准模式" else "低端模式"
            } catch (_: Exception) {
                "未知设备"
            }
        }
    }
}
