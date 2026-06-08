package com.yida.bear.monitor.engine

import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage

/**
 * 帧处理器 —— 将 Bitmap 转为 MediaPipe MPImage
 *
 * 现在 CameraManager 通过 TextureView.getBitmap() 获取帧，
 * 直接从 Bitmap 构建 MPImage，无需 YUV 转换。
 */
object FrameProcessor {

    /**
     * 将 Bitmap 转为 MediaPipe MPImage
     */
    fun fromBitmap(bitmap: Bitmap): MPImage {
        // 确保是 ARGB_8888 格式
        val rgbBitmap = if (bitmap.config != Bitmap.Config.ARGB_8888) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        return BitmapImageBuilder(rgbBitmap).build()
    }
}
