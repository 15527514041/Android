package com.yida.bear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yida.bear.ui.navigation.YidaNavGraph
import com.yida.bear.ui.theme.YidaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YidaTheme(darkTheme = false) {
                YidaNavGraph()
            }
        }
    }
}
