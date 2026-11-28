# 保留 Compose / Kotlin 元数据
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
# 保留 org.json (Android 已内置，避免混淆告警)
-dontwarn org.json.**
# 保留应用自身类
-keep class com.ninja.bypass.** { *; }
