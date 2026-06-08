# ProGuard rules for YidaBear
# MVP phase - no minification needed yet

-keepattributes Signature
-keepattributes *Annotation*

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Compose
-dontwarn androidx.compose.**

# ── MediaPipe Tasks Vision ──
-keep class com.google.mediapipe.** { *; }
-keep class com.google.mediapipe.tasks.** { *; }
-dontwarn com.google.mediapipe.**
