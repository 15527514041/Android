package com.yida.bear.ui.component.bear

import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import kotlin.math.pow

/**
 * 自定义 EaseOutBack（弹性回弹缓动）
 * Compose 新版移除了内置 EaseOutBack，这里手动实现
 */
private val EaseOutBack: Easing = Easing { x ->
    val c1 = 1.70158f
    val c3 = c1 + 1
    1 + c3 * (x - 1).pow(3) + c1 * (x - 1).pow(2)
}

/**
 * 熊宝动画预设
 */
object BearAnimationPresets {

    /** 弹入弹性动画 */
    @Composable
    fun bounceEnter(): Float {
        val anim by rememberInfiniteTransition(label = "bounce").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = EaseOutBack),
                repeatMode = RepeatMode.Restart
            ),
            label = "enter"
        )
        return anim
    }

    /** 左右摇摆 */
    @Composable
    fun sway(): Float {
        val anim by rememberInfiniteTransition(label = "sway").animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sway"
        )
        return anim
    }
}

/**
 * 给 Modifier 添加熊宝摇摆效果
 */
@Composable
fun Modifier.bearSway(): Modifier {
    val swayAngle = BearAnimationPresets.sway()
    return this.rotate(swayAngle)
}
