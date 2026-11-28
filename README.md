# 忍者绕过 (Ninja Bypass)

原生 Android 应用，用于安全地绕过 Platoboost 链接校验并提取关卡通行凭证。

## 功能

- 输入框仅接受 `https://auth.platorelay.com/a?d=` 开头的链接，其他输入不会发起请求
- 点击「绕过」调用接口，解析并展示 `author` / `key` / `qq_group`
- 深色渐变 + 液态玻璃卡片（Material Design 3 / Compose）
- 结果一键复制

## 技术栈

- Kotlin + Jetpack Compose (Material 3)
- ViewModel + StateFlow 管理界面状态
- 系统 `HttpURLConnection` 发起请求，无额外网络依赖
- JSON 解析使用 Android 内置 `org.json`

## 本地构建

```bash
./gradlew assembleDebug
```

产物位于 `app/build/outputs/apk/debug/app-debug.apk`。

## CI

每次 push / PR 会自动执行单元测试并构建 Debug / Release APK；
推 `v*` tag 时自动发布到 GitHub Releases。
