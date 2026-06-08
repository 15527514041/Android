package com.yida.bear.monitor.engine

import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import android.view.TextureView

/**
 * Camera2 API 相机管理（单流方案）
 *
 * 兼容性修复：不使用 ImageReader 双流输出（模拟器/低配设备不支持），
 * 改为 Camera2 只输出预览到 TextureView，通过 getBitmap() 截图获取帧。
 *
 * 专为低配平板优化：
 * - 固定 640x480 分辨率
 * - 帧率锁定 ~8 FPS
 * - 前置摄像头
 */
class CameraManager(
    private val textureView: TextureView,
    private val targetFps: Int = 8,
    private val frameWidth: Int = 640,
    private val frameHeight: Int = 480,
    private val onBitmapFrame: (Bitmap) -> Unit,   // 截图回调
    private val onError: ((String) -> Unit)? = null
) {
    private var cameraDevice: CameraDevice? = null
    private var cameraSession: CameraCaptureSession? = null
    private var cameraThread: HandlerThread? = null
    private var cameraHandler: Handler? = null
    private var mainHandler: Handler? = null
    private var previewSurface: Surface? = null
    private var frameCaptureRunning = false
    private var lastCaptureTime = 0L
    private lateinit var captureRunnable: Runnable

    init {
        captureRunnable = Runnable {
            if (!frameCaptureRunning) return@Runnable
            val now = System.currentTimeMillis()
            if (now - lastCaptureTime >= CAPTURE_INTERVAL_MS) {
                lastCaptureTime = now
                try {
                    val bitmap = textureView.bitmap
                    if (bitmap != null) {
                        onBitmapFrame(bitmap)
                    }
                } catch (_: Exception) {}
            }
            mainHandler?.postDelayed(captureRunnable, CAPTURE_INTERVAL_MS)
        }
    }

    private val stateCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(camera: CameraDevice) {
            cameraDevice = camera
            startPreview(camera)
        }

        override fun onDisconnected(camera: CameraDevice) {
            camera.close()
            cameraDevice = null
            onError?.invoke("摄像头已断开连接")
        }

        override fun onError(camera: CameraDevice, error: Int) {
            camera.close()
            cameraDevice = null
            val msg = when (error) {
                CameraDevice.StateCallback.ERROR_CAMERA_DEVICE -> "摄像头设备错误"
                CameraDevice.StateCallback.ERROR_CAMERA_DISABLED -> "摄像头被禁用"
                CameraDevice.StateCallback.ERROR_CAMERA_IN_USE -> "摄像头已被占用"
                CameraDevice.StateCallback.ERROR_CAMERA_SERVICE -> "摄像头服务异常"
                else -> "摄像头错误($error)"
            }
            onError?.invoke(msg)
        }
    }

    fun start() {
        if (cameraThread != null) return
        try {
            cameraThread = HandlerThread("CameraThread").apply { start() }
            cameraHandler = Handler(cameraThread!!.looper)
            mainHandler = Handler(android.os.Looper.getMainLooper())

            if (textureView.isAvailable) {
                openCamera()
            } else {
                textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(s: SurfaceTexture, w: Int, h: Int) {
                        openCamera()
                    }
                    override fun onSurfaceTextureSizeChanged(s: SurfaceTexture, w: Int, h: Int) {}
                    override fun onSurfaceTextureDestroyed(s: SurfaceTexture): Boolean = true
                    override fun onSurfaceTextureUpdated(s: SurfaceTexture) {}
                }
            }
        } catch (e: Throwable) {
            onError?.invoke("启动相机失败: ${e.localizedMessage ?: "未知错误"}")
            stop()
        }
    }

    fun stop() {
        frameCaptureRunning = false
        try {
            cameraSession?.close()
            cameraSession = null
            cameraDevice?.close()
            cameraDevice = null
            cameraThread?.quitSafely()
            cameraThread = null
            cameraHandler = null
            previewSurface = null
        } catch (_: Exception) {}
    }

    // ── 内部方法 ──

    private fun openCamera() {
        try {
            val ctx = textureView.context
            val permission = android.Manifest.permission.CAMERA
            if (androidx.core.content.ContextCompat.checkSelfPermission(ctx, permission)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                onError?.invoke("未获得摄像头权限")
                return
            }

            val manager = ctx.getSystemService(android.content.Context.CAMERA_SERVICE)
                    as android.hardware.camera2.CameraManager

            val ids = manager.cameraIdList
            if (ids.isEmpty()) {
                onError?.invoke("未检测到摄像头")
                return
            }

            var targetId = ids[0]  // 默认第一个
            for (id in ids) {
                val chars = manager.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
                    targetId = id
                    break
                }
            }

            manager.openCamera(targetId, stateCallback, cameraHandler)
        } catch (e: SecurityException) {
            onError?.invoke("摄像头权限被拒")
            stop()
        } catch (e: Throwable) {
            onError?.invoke("打开摄像头失败: ${e.localizedMessage ?: "未知错误"}")
            stop()
        }
    }

    private fun startPreview(camera: CameraDevice) {
        try {
            val textureSurface = textureView.surfaceTexture ?: run {
                onError?.invoke("相机预览 Surface 未就绪")
                return
            }
            previewSurface = Surface(textureSurface)

            val captureRequestBuilder = camera.createCaptureRequest(
                CameraDevice.TEMPLATE_PREVIEW
            ).apply {
                addTarget(previewSurface!!)
                // 固定帧率
                set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                    android.util.Range(targetFps, targetFps))
                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE,
                    CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF)
                set(CaptureRequest.EDGE_MODE, CaptureRequest.EDGE_MODE_OFF)
                set(CaptureRequest.NOISE_REDUCTION_MODE,
                    CaptureRequest.NOISE_REDUCTION_MODE_OFF)
            }

            @Suppress("DEPRECATION")
            camera.createCaptureSession(
                listOf(previewSurface!!),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        cameraSession = session
                        frameCaptureRunning = true
                        lastCaptureTime = System.currentTimeMillis()
                        mainHandler?.post(captureRunnable)  // 启动截图循环
                        try {
                            session.setRepeatingRequest(
                                captureRequestBuilder.build(), null, cameraHandler
                            )
                        } catch (_: Exception) {}
                    }
                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        onError?.invoke("相机预览配置失败")
                    }
                },
                cameraHandler
            )
        } catch (e: Throwable) {
            onError?.invoke("启动预览失败: ${e.localizedMessage ?: "未知错误"}")
            stop()
        }
    }

    companion object {
        private const val CAPTURE_INTERVAL_MS = 120L  // ~8 FPS
    }
}
