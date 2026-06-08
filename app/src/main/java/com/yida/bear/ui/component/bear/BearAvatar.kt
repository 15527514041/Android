package com.yida.bear.ui.component.bear

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.yida.bear.ui.theme.Brown
import com.yida.bear.ui.theme.BrownDark
import com.yida.bear.ui.theme.BrownLight
import com.yida.bear.ui.theme.White

/**
 * 熊宝「达达」— Canvas 手绘 2D 形象
 *
 * 圆润、温暖、永远微笑的小熊
 * 带呼吸动画和随机眨眼
 */
@Composable
fun BearAvatar(
    modifier: Modifier = Modifier,
    size: Float = 200f
) {
    // 呼吸动画
    val infiniteTransition = rememberInfiniteTransition(label = "bear_breathe")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    // 眨眼动画
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0f at 0
                1f at 100
                0.1f at 200
                1f at 400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    Canvas(
        modifier = modifier.size(size.dp)
    ) {
        val w = size
        val h = size
        val cx = w / 2
        val cy = h / 2
        val baseScale = breathScale

        // ── 身体（椭圆） ──
        val bodyW = w * 0.55f * baseScale
        val bodyH = h * 0.45f * baseScale
        drawOval(
            color = BrownLight,
            topLeft = Offset(cx - bodyW / 2, cy + h * 0.05f * baseScale),
            size = Size(bodyW, bodyH)
        )

        // ── 头（大圆） ──
        val headR = w * 0.28f * baseScale
        val headY = cy - h * 0.08f * baseScale
        drawCircle(
            color = Brown,
            radius = headR,
            center = Offset(cx, headY)
        )

        // ── 左耳 ──
        val earR = headR * 0.45f
        val earOffsetX = headR * 0.7f
        drawCircle(
            color = Brown,
            radius = earR,
            center = Offset(cx - earOffsetX, headY - headR * 0.75f)
        )
        drawCircle(
            color = BrownLight,
            radius = earR * 0.55f,
            center = Offset(cx - earOffsetX, headY - headR * 0.75f)
        )

        // ── 右耳 ──
        drawCircle(
            color = Brown,
            radius = earR,
            center = Offset(cx + earOffsetX, headY - headR * 0.75f)
        )
        drawCircle(
            color = BrownLight,
            radius = earR * 0.55f,
            center = Offset(cx + earOffsetX, headY - headR * 0.75f)
        )

        // ── 面部白色区域 ──
        drawOval(
            color = White,
            topLeft = Offset(cx - headR * 0.55f, headY - headR * 0.15f),
            size = Size(headR * 1.1f, headR * 0.85f)
        )

        // ── 左眼 ──
        val eyeR = headR * 0.1f
        val eyeY = headY - headR * 0.08f
        val eyeOffsetX = headR * 0.25f
        drawCircle(
            color = BrownDark,
            radius = eyeR,
            center = Offset(cx - eyeOffsetX, eyeY)
        )
        // 眼睛高光
        drawCircle(
            color = White,
            radius = eyeR * 0.4f,
            center = Offset(cx - eyeOffsetX - eyeR * 0.2f, eyeY - eyeR * 0.2f)
        )

        // ── 右眼 ──
        drawCircle(
            color = BrownDark,
            radius = eyeR,
            center = Offset(cx + eyeOffsetX, eyeY)
        )
        drawCircle(
            color = White,
            radius = eyeR * 0.4f,
            center = Offset(cx + eyeOffsetX - eyeR * 0.2f, eyeY - eyeR * 0.2f)
        )

        // ── 眨眼（覆盖白色椭圆） ──
        if (blinkAlpha < 0.5f) {
            drawOval(
                color = Brown.copy(alpha = 1f - blinkAlpha),
                topLeft = Offset(cx - eyeOffsetX - eyeR * 1.2f, eyeY - eyeR * 0.3f),
                size = Size(eyeR * 2.4f, eyeR * 2.5f)
            )
            drawOval(
                color = Brown.copy(alpha = 1f - blinkAlpha),
                topLeft = Offset(cx + eyeOffsetX - eyeR * 1.2f, eyeY - eyeR * 0.3f),
                size = Size(eyeR * 2.4f, eyeR * 2.5f)
            )
        }

        // ── 鼻子（小椭圆） ──
        val noseY = headY + headR * 0.15f
        drawOval(
            color = BrownDark,
            topLeft = Offset(cx - headR * 0.08f, noseY - headR * 0.05f),
            size = Size(headR * 0.16f, headR * 0.12f)
        )

        // ── 嘴巴（微笑弧线） ──
        val mouthY = noseY + headR * 0.15f
        drawArc(
            color = BrownDark,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - headR * 0.13f, mouthY - headR * 0.06f),
            size = Size(headR * 0.26f, headR * 0.2f),
            style = Stroke(width = headR * 0.04f)
        )

        // ── 腮红 ──
        val blushR = headR * 0.12f
        val blushY = headY + headR * 0.1f
        val blushX = headR * 0.42f
        drawCircle(
            color = Color(0x30FF6B6B),
            radius = blushR,
            center = Offset(cx - blushX, blushY)
        )
        drawCircle(
            color = Color(0x30FF6B6B),
            radius = blushR,
            center = Offset(cx + blushX, blushY)
        )
    }
}
