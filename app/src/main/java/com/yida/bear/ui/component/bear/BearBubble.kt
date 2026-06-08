package com.yida.bear.ui.component.bear

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yida.bear.ui.theme.*

/**
 * 熊宝对话气泡
 */
@Composable
fun BearBubble(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(YidaShapes.medium)
            .background(BrownLight.copy(alpha = 0.2f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = message,
            style = YidaTypography.bodyMedium,
            color = DarkBrown
        )
    }
}

/**
 * 熊宝 + 气泡组合
 */
@Composable
fun BearWithBubble(
    message: String,
    bearSize: Float = 160f,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BearAvatar(size = bearSize)
        Spacer(modifier = Modifier.height(8.dp))
        BearBubble(message = "🐻 \"$message\"")
    }
}
