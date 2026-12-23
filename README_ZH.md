<div align="center">

# 🔓 HyperBhosdi

### 受够了“名额已满”？

**HyperBhosdi 会在每日名额重置的准确时刻——北京时间 00:00（印度时间晚上 9:30）——替你申请 HyperOS 的 Bootloader 解锁权限，你不用再守在那里拼命点了。**

[![Version](https://img.shields.io/badge/version-1.6.1-ff6900)](https://github.com/SumitRaWhat/HizruHyperBhosdi/releases)
[![Telegram](https://img.shields.io/badge/Telegram-HizruModules-26A5E4?logo=telegram&logoColor=white)](https://t.me/HizruModules)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

[下载](#-安装) · [功能](#-功能) · [使用方法](#-使用方法) · [截图](#-截图)

</div>

---

## 📖 关于

Xiaomi 每天只开放少量 Bootloader 解锁权限名额，北京时间午夜一重置，几秒内就会被抢完。手动申请的话，你得在印度时间晚上 9:30 整严阵以待，还得祈祷自己点得比所有人都快。

HyperBhosdi 替你干这件事。用你的 Xiaomi 账号登录，点一下开始，应用就会在后台等着，保持与 Xiaomi 的连接畅通，用 Xiaomi 自己的服务器校准时钟，名额一开放就立刻发出申请。

等权限获批、等待期也结束了，你甚至不需要电脑——用一根 OTG 线把另一部手机连到你手上这部，HyperBhosdi 就能直接把它解锁。

> [!NOTE]
> HyperBhosdi 是一款独立应用，与 Xiaomi 没有任何关联。它只是替你发送标准的申请请求；权限是否获批、要等多久，完全由 Xiaomi 决定。

> [!WARNING]
> **显示“名额已满”，不一定就是失败了。**
>
> 有时候 Xiaomi 回复“名额已满”，但其实你的账号已经拿到权限了。HyperBhosdi 每次尝试后都会重新检查你账号的真实状态，就是为了发现这种情况——不过，唯一 100% 可靠的确认方法还是在手机上自己看：
>
> **设置 → 更多设置 → 开发者选项 → Mi Unlock status → 添加账号和设备**
>
> 如果账号绑定成功、等待期开始计时，那就说明权限已经获批了——不管那条名额提示说了什么。所以每次尝试之后，先去那里确认一下，别急着以为没成功。

---

## ✨ 功能

### 🚀 申请权限
- **自动卡点申请** — 在名额重置的准确时刻（北京时间 00:00 / 印度时间晚上 9:30）发送申请，提前预热连接并用 Xiaomi 服务器校准时钟，关键时刻没有 DNS/TCP/TLS 延迟
- **真实状态检查** — 每次尝试后重新检查你账号的真实权限状态，“名额已满”的回复不会掩盖已经获批的权限
- **名额倒计时** — 主页上的实时倒计时和桌面小部件，还有名额开放前 10 分钟的提醒通知
- **次日自动重试** — 名额已经抢完了？应用可以自动安排到明天的重置时间再试
- **资格检查** — 申请前先检查账号年龄、登录状态和权限状态
- **等待期倒计时** — 准确告诉你手机什么时候可以解锁
- **结果通知** — 结果一出来就通知你，息屏状态下也不错过

### 👤 个人资料与账号
- **Mi 账号登录** 就在个人资料页里——登录一次，申请和状态检查都能用
- **最多保存 3 个账号** — 点一下就能切换
- **姓名和头像** — 尽量从你的 Mi 账号获取，也可以从相册或 Telegram 用户名手动设置
- **申请记录与统计** — 每一次尝试、结果、总尝试次数和花费的天数
- **分享结果卡片** — 权限获批了？生成一张卡片晒出来

### 🧭 内置帮助
- **分步指南** — 权限是怎么回事、如何绑定账号、等待期规则、安全解锁步骤
- **常见问题** — 名额误报、账号年龄、地区、数据清除等常见疑问
- **备份清单** — 解锁清空手机之前，逐项勾选确认
- **设备信息卡片** — 型号、HyperOS 版本和 Bootloader 状态一目了然

### 🎨 外观与体验
- **4 种主题** — M3 Expressive（默认）、Mi Orange、Material You 和 AMOLED Black
- 从壁纸提取的**动态取色**、**浅色/深色模式**和**字体大小**选项
- 启动画面、触感反馈，还有能适配大屏幕的布局

### 🔧 其他
- **通过 OTG 解锁 Bootloader** — 不用电脑就能解锁连接的手机
- **更新检查** — 有新版本时提醒你
- **一键导出日志** — 出问题了？一键分享调试日志
- 顶部有 **Telegram 按钮**，直达 [HizruModules](https://t.me/HizruModules) 频道
- 界面支持英语、俄语、乌克兰语和中文
- 可选的 HTTP 代理支持，用于登录和申请请求

---

## 📸 截图

<div align="center">
  <img src="Screenshots/home.jpg" width="170" alt="主页——账号状态和解锁申请">
  <img src="Screenshots/home-scroll.jpg" width="170" alt="名额倒计时和设备信息">
  <img src="Screenshots/profile.jpg" width="170" alt="个人资料和已保存的账号">
  <img src="Screenshots/profile-appearance.jpg" width="170" alt="外观主题和关于">
</div>

---

## 📥 安装

1. 从 [Releases](https://github.com/SumitRaWhat/HizruHyperBhosdi/releases) 下载最新版 APK。
2. 允许通过你下载它时用的应用进行安装。
3. 安装后打开 HyperBhosdi，用你的 Xiaomi 账号登录。

手机可能会提示该应用“无法验证”——那是系统内置扫描器对应用商店外安装的 APK 的反应。问题出在应用的来源上，跟你的数据无关。

---

## 🛠 使用方法

### 申请权限

1. 用你的 Xiaomi 账号登录（主页或个人资料页都可以，是同一个会话）。
2. 查看**账号状态**卡片和资格。账号必须注册满 30 天以上，社区地区设置为全球（Global）。
3. 允许通知，关闭电池优化；在 Xiaomi 手机上还要允许自启动，并把电池用量设为**无限制**——不然系统可能会在等待期间把应用杀掉。
4. 在印度时间晚上 9:30 之前点**提交申请** / 开始，然后就别管它了。它会在后台等着，名额一重置就发送申请。
5. 不管结果怎么显示，都去**设置 → 开发者选项 → Mi Unlock status** 里确认一下（见上方警告）。

### 权限获批之后

1. 在你要解锁的手机上登录**同一个**账号并绑定：**设置 → 更多设置 → 开发者选项 → Mi Unlock status → 添加账号和设备**。
2. 绑定后，Xiaomi 规定的等待期就开始了。**等待期间不要重复绑定、不要退出登录、不要恢复出厂设置**——倒计时可能会重新开始。
3. 备份所有数据。解锁会把手机完全清空。
4. 等待期结束后，用电脑上的官方 Mi Unlock 工具解锁，或者用 HyperBhosdi 的 **Bootloader 解锁**模式：目标手机进入 fastboot，通过 OTG 连接，点**查找设备**，再点**解锁**并确认清除数据。

---

## 📱 兼容性

- Android 8.0（API 26）或更高版本
- arm64-v8a、armeabi-v7a 和 x86_64 设备
- OTG 解锁模式需要运行本应用的手机支持 USB 主机功能

<details>
<summary>在 Waydroid / Chromebook 上运行？</summary>

Waydroid 默认不向容器暴露 USB 设备，所以 OTG 解锁模式看不到连接的手机，除非先在 Android 内部声明 USB 主机功能、把 USB 节点绑定进 LXC 容器，并用 udev 规则允许 fastboot 设备（Google 18d1、Xiaomi 2717、Qualcomm 05c6、MediaTek 0e8d）。在 ChromeOS（ARCVM）上，USB 直通由 ChromeOS 本身处理，本应用还没有在上面测试过。

</details>

---

## ⚠️ 重要事项

- 只用**你自己的** Xiaomi 账号使用本应用。
- 应用等待期间保持手机联网，不要从最近任务里把它划掉。
- 解锁会**清除**目标手机上的**所有数据**。先备份。
- **运行自定义 ROM 时千万不要重新锁定 Bootloader**——那基本就是变砖的前奏。
- OTG 解锁模式下，解锁中途不要拔线。
- 权限、名额和等待期都由 Xiaomi 控制。没有任何应用能跳过它们。

## 🔒 隐私

- 你的密码和验证码只在登录时使用，绝不保存。
- 申请所需的会话只留在你的设备上；账号信息只发送给 Xiaomi。
- 如果你配置了代理，它的地址和凭据保存在本地——而且那个代理能看到连接元数据，所以只用你信任的代理。

---

## 💬 社区

问题、测试版和反馈：**[Telegram 上的 HizruModules](https://t.me/HizruModules)**

## 📄 许可证

基于 [MIT 许可证](LICENSE)发布。

## 🙏 致谢

HyperBhosdi 由 **Sumit Rawat**（[@SumitRaWhat](https://t.me/SumitRaWhat)）开发和维护。

基于 Matvel007 的 [MiUnlockApp](https://github.com/Matvel007/MiUnlockApp)——原项目让核心解锁流程成为可能。沿途帮过忙的每一个人，见应用内的特别致谢部分。
