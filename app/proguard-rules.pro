# Media3 / ExoPlayer 混淆保留规则
-keep class androidx.media3.** { *; }
-keep interface androidx.media3.** { *; }

# 保留软解引擎接入所需的抽象实现类（后续接入预编译 AAR 时按需补充）
-keep class com.example.videoplayer.player.** { *; }

# Kotlin 元数据
-keepattributes *Annotation*, InnerClasses, EnclosingMethod
