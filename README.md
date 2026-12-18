# 系统烧录助手（USB OS Flasher）

一款安卓应用：在线搜索并下载开源系统镜像，通过 OTG 烧录到 U 盘；带在线系统目录、每台系统的适配说明，以及可选的「手机当 U 盘」模式。

本项目基于 [EtchDroid](https://github.com/EtchDroid/EtchDroid)（GPLv3）二次开发，本仓库发布编译好的 APK 与本分支新增的源码文件。

> 应用界面为简体中文；仓库名与代码为英文，本文档为中文。

## 功能特点

- **在线系统目录**：29 个系统的可搜索/筛选列表，带可用直链和官网入口。
- **每台系统说明**：每条都标注「适配主机 / 主要功能 / 典型用途」，并标出烧录能力：
  - `可直接烧录` —— 原始镜像，写入 U 盘后可直接启动。
  - `社区镜像` —— 社区引导镜像（如黑群晖 Redpill），需匹配硬件。
  - `不支持直写` —— 厂商只提供安装包而非可引导镜像（Windows 官方 ISO、macOS、官方群晖 DSM）。
- **应用内下载**：调用系统 DownloadManager，下载完成后自动接回 EtchDroid 的烧录流程。
- **手机当 U 盘**（需 Root）：通过 ConfigFS 把手机模拟成真正的 USB 大容量存储设备，电脑识别为原生块设备/光驱，可直接从挂载的 ISO/IMG 启动。
- **科技风界面**：霓虹青/深空黑配色、网格背景、发光标题、芯片风桌面图标。
- **关于页面 Star 按钮**：点击直接打开本项目 GitHub 页面，任何人登录自己的账号后即可点亮 Star（不涉及任何 API 或 Token）。

## 目录覆盖

NAS/国产：飞牛 OS、群晖 DSM（官方）、黑群晖引导（社区） ·
Linux：Ubuntu 24.04/22.04 LTS、Debian、Linux Mint、Fedora、openSUSE、Arch、Kali Linux（安装版 + Live） ·
BSD：FreeBSD ·
树莓派：完整版 / 桌面版 / Lite（64 位）、32 位、Imager 说明 ·
Android x86：BlissOS、Android-x86 ·
服务器/软路由：Proxmox VE、TrueNAS、pfSense、OpenMediaVault ·
说明条目：Windows 官方 ISO、Apple macOS。

注：树莓派镜像官方以 `.img.xz` 分发，烧录前需解压为 `.img`（或用 OTG 读卡器直接写 TF 卡）。

## APK

从 [`apk/usb-os-flasher-v3.0.apk`](apk/usb-os-flasher-v3.0.apk) 下载签名安装包。

- 版本 3.0-webstar（versionCode 36）
- minSdk 23，targetSdk 36
- 需要设备支持 USB OTG
- SHA256：`c5e922f4b1f962cd675c71a2b3ac4b56368c1300ccb149ae890387d0028c894a`

## 本分支新增/修改的源码

完整上游 EtchDroid 源码不在此重复，仅提供本分支新增文件于 [`docs/`](docs/)：

| 文件 | 用途 |
|---|---|
| `CatalogData.kt` | 内置系统目录、数据模型、在线 JSON 解析 |
| `CatalogSheet.kt` | 目录界面：搜索/筛选、每台系统说明 |
| `DownloadHelper.kt` | DownloadManager 下载封装 |
| `GadgetManager.kt` | Root/ConfigFS USB gadget 大容量存储实现 |
| `GadgetSheet.kt` | 手机当 U 盘界面与能力检测 |

要编译完整应用，请将本分支源码覆盖到 EtchDroid v2.3 源码树，再运行 `./gradlew assembleFossDebug`。

## 手机当 U 盘的前提

该模式需要以下条件，应用会逐项检测并显示：

- 通过 `su` 获取 Root（KernelSU / Magisk / APatch）
- 内核支持 `configfs`、USB gadget `mass_storage` function 与 loop 驱动
- `/sys/class/udc` 下存在 USB 设备控制器
- 建议 Android 12 及以上

它不是 MTP/文件传输：电脑看到的是原生 U 盘，可直接从挂载镜像启动。此模式用于「让手机给别的电脑当启动盘」，不是给手机自身刷系统。

## 致谢

本应用站在众多开源项目与社区的肩膀上，衷心感谢：

- **[EtchDroid](https://github.com/EtchDroid/EtchDroid)** 及其作者 **Davide Depau** 和所有贡献者——免 Root OTG 写盘的核心实现与本应用的基础，GPLv3。
- **[libaums](https://github.com/magnusja/libaums)**（magnusja）——Android USB 大容量存储库，由 EtchDroid 使用。
- **[GadgetDisk](https://github.com/u9521/gadget-disk)**、**[UsbMassStorage](https://github.com/Enginex0/UsbMassStorage)**、**[Swyter/android-usb-mass-storage-enable](https://github.com/Swyter/android-usb-mass-storage-enable)** ——「手机当 U 盘」ConfigFS 方案的参考实现与灵感来源。
- **[RedPill-TTG](https://github.com/RedPill-TTG/redpill-load)** 等黑群晖社区——引导方案资料。
- **Kali Linux、Ubuntu、Debian、Arch、Fedora、openSUSE、Linux Mint、FreeBSD、Raspberry Pi Foundation、BlissOS、Android-x86、Proxmox、TrueNAS、pfSense、OpenMediaVault、飞牛 OS** 等所有发行版与项目——提供开放的系统镜像。
- **JetBrains Kotlin / Google Jetpack Compose**——应用开发框架。

## 许可

GPLv3，详见 [LICENSE](LICENSE)。上游 EtchDroid 版权归其原作者所有。
