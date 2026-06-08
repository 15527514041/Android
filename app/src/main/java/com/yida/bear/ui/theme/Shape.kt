package com.yida.bear.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 儿童友好圆角系统
 * 所有组件都是大圆角，柔和、亲切、有趣
 */
val YidaShapes = Shapes(
    // 大组件（对话框、底部表单）
    extraLarge = RoundedCornerShape(28.dp),
    // 卡片
    large = RoundedCornerShape(20.dp),
    // 按钮
    medium = RoundedCornerShape(16.dp),
    // 小元素（标签、提示）
    small = RoundedCornerShape(12.dp),
    // 极小区（进度条端点）
    extraSmall = RoundedCornerShape(8.dp)
)

/** 胶囊按钮专用：全圆角 */
val CapsuleShape = RoundedCornerShape(50.dp)
