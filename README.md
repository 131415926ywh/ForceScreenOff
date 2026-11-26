# 强制息屏 ForceScreenOff

<p align="center">
  <img src="logo_512.png" width="128" alt="ForceScreenOff"/>
</p>

<p align="center">
  <a href="https://37m4karvz2wwpnplspk.traesite.cn/apk/ForceScreenOff-v1.0.0-debug.apk"><img src="https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD%20APK-v1.0.0%20%C2%B7%2011.6%20MB-007AFF?style=for-the-badge&logo=android" alt="下载 APK"/></a>
</p>

<p align="center">
  <b><a href="https://37m4karvz2wwpnplspk.traesite.cn">在线下载页</a></b> ｜ <b><a href="apk/ForceScreenOff-v1.0.0-debug.apk">GitHub 下载</a></b>（Android 9+，免 Root）
</p>

> 深夜刷抖音睡着了，视频还在一条条自动播，屏幕亮到天亮——**OLED 烧屏、整夜耗电、机身发烫**。强制息屏专治这个问题：只认你的手，不认屏幕上的动静，超时无触摸直接锁屏。

<p align="center">
  <img src="docs/screenshot.png" width="280" alt="真机截图（Redmi / HyperOS）"/>
</p>

## 为什么系统自带息屏救不了你

抖音、快手这类 App 在播放视频时会主动申请**屏幕常亮**（`FLAG_KEEP_SCREEN_ON`），并把画面更新伪装成"正在使用"。于是：

- 系统的"自动锁屏时间"永远等不到超时那一刻；
- 你睡着了，屏幕亮着，画面在同一个位置长时间停留（点赞按钮、进度条、直播贴纸），OLED 像素加速老化，留下**永久残影**。

## 强制息屏的解法

基于 Android 无障碍服务（`AccessibilityService` + `GLOBAL_ACTION_LOCK_SCREEN`），免 Root、免 Shizuku：

- **只监听真实用户交互**——点击、滑动、长按、输入。视频的自动播放、进度刷新、弹幕滚动一律无视；
- 连续 `N` 分钟没有真实触摸 → 直接调用系统级锁屏动作，无视任何 App 的屏幕常亮标志；
- 屏幕一旦点亮（手动唤醒），计时重新开始，正常使用零打扰。

## 功能

| 功能 | 说明 |
|------|------|
| 无操作息屏时间 | 1 / 3 / 5 / 10 分钟一键切换，或自定义任意分钟数 |
| 守护模式 | 全天（无触摸即息屏）/ 区间（如 07:00–21:00 白天不锁屏，其余时间守护）/ 关闭（暂停自动息屏） |
| MIUI / 澎湃 OS 适配 | 自启动、省电策略「无限制」权限直达页，3 步大字引导开启无障碍 |
| 状态一目了然 | 首页实时显示「守护中 / 未开启」 |

## 快速开始

### 安装

1. 直接下载 APK：[`apk/ForceScreenOff-v1.0.0-debug.apk`](apk/ForceScreenOff-v1.0.0-debug.apk)，传到手机安装；
2. 打开应用，按引导开启三项权限：
   - **无障碍服务**（核心权限，本应用的锁屏能力来源）
   - **自启动**（防止后台被杀）
   - **省电策略 → 无限制**（防止息屏守护被省电机制拦截）

### 子女代劳：ADB 一键免 10 秒倒计时开启无障碍

安装 APK 后，手机开启 USB 调试连接电脑，执行以下两行命令即可直接授权：

```bash
adb shell settings put secure enabled_accessibility_services com.forcescreenoff.app/com.forcescreenoff.app.ForceScreenOffService
adb shell settings put secure accessibility_enabled 1
```

## 编译方式

1. 使用 Android Studio 打开 `ForceScreenOff` 目录；
2. 等待 Gradle 同步完成后，点击 `Build -> Build Bundle(s) / APK(s) -> Build APK(s)` 即可生成安装包；
3. 图标源文件位于 `app/src/main/res/drawable/ic_launcher_foreground.xml`（矢量自适应图标）及各密度 `mipmap-*/ic_launcher.png`，根目录 `logo_512.png` 为高清预览图。

技术栈：Kotlin · AGP 8.5 · Gradle 8.7 · minSdk 28（Android 9）· targetSdk 34

## 隐私承诺

- Manifest 未申请 `INTERNET` 权限——**应用根本无法联网**；
- 不收集、不上传任何数据，配置仅保存在手机本地；
- 无障碍服务仅用于识别交互事件与执行锁屏动作，不读取、不存储任何屏幕内容。

## 适用场景

- 抖音 / 快手 / 视频号 / B 站刷着刷着睡着的人
- 睡前听小说、听播客，屏幕不该亮着的人
- 给家里长辈配置：配好一次，之后全自动
- OLED 手机防烧屏

## License

MIT
