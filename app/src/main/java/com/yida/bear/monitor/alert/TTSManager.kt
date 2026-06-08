package com.yida.bear.monitor.alert

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * TTS 语音提醒管理器
 *
 * 使用 Android 原生 TTS 引擎，离线语音播报
 * - 设置中文（普通话）
 * - 儿童友好语速（0.9x）
 * - QUEUE_FLUSH 模式：新提醒立即打断旧提醒
 */
class TTSManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.CHINESE)
                if (result == TextToSpeech.LANG_MISSING_DATA
                    || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // 中文语音数据不可用，静默退化
                    isReady = false
                } else {
                    tts?.setSpeechRate(0.9f)    // 儿童语速稍慢
                    tts?.setPitch(1.1f)          // 稍高音调，更亲切
                    isReady = true
                }
            }
        }
    }

    /**
     * 播报语音
     * @param text 播报文本
     */
    fun speak(text: String) {
        if (isReady && tts != null) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    /**
     * 停止当前播报
     */
    fun stop() {
        tts?.stop()
    }

    /**
     * 释放资源
     */
    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isReady = false
    }
}
