package eu.depau.etchdroid.catalog

import org.json.JSONArray
import org.json.JSONObject

/**
 * Whether an entry can be written directly to a USB drive with dd-style raw imaging.
 *
 * DIRECT  - Official ISO/IMG, raw-written and boots on a standard x86 PC.
 * COMMUNITY - Community boot image (e.g. Synology bootloader); needs hardware-specific
 *             knowledge and is not officially supported by the vendor.
 * INFO    - Vendor ships an installer/package, not a bootable disk image. Cannot be
 *             raw-written to a USB stick; kept in the catalog so users understand why.
 */
enum class FlashCapability {
    DIRECT, COMMUNITY, INFO
}

data class CatalogEntry(
    val id: String,
    val name: String,
    val category: String,
    val capability: FlashCapability,
    val note: String,
    val downloadPage: String,
    val directUrl: String = "",
    val directFileName: String = "",
    /** 适配的主机/硬件平台 */
    val targetHost: String = "",
    /** 系统主要功能 */
    val features: String = "",
    /** 一般用来干什么（典型用途） */
    val useCase: String = "",
) {
    val canDownloadInApp: Boolean get() = directUrl.startsWith("http")
}

/**
 * Built-in seed catalog. Kept in code so the app works offline and out of the box.
 * Users can replace/extend it with an online JSON catalog (see [OnlineCatalog]).
 */
object SeedCatalog {
    val entries: List<CatalogEntry> = listOf(
        // ---- 飞牛 OS / 国产 NAS ----
        CatalogEntry(
            id = "fnos",
            name = "飞牛 OS (fnOS)",
            category = "NAS / 国产系统",
            capability = FlashCapability.DIRECT,
            note = "官方提供 x86_64 ISO 安装镜像，可直接写入 U 盘启动安装。到官网下载页选择最新 ISO，再用本地文件烧录。",
            downloadPage = "https://www.fnos.com/",
            targetHost = "x86_64 架构的 NAS 主机 / 迷你主机 / 旧电脑（支持 U 盘启动）",
            features = "国产 NAS 系统：私有云盘、相册备份、影音中心、Docker 容器、远程访问",
            useCase = "把闲置电脑/迷你主机变成家用 NAS，集中存照片视频、7×24 下载、家庭影音与文件共享",
        ),
        CatalogEntry(
            id = "fnos-cn",
            name = "飞牛 OS 下载中心",
            category = "NAS / 国产系统",
            capability = FlashCapability.DIRECT,
            note = "飞牛 NAS 系统官方 ISO 下载入口。下载 ISO 后回到主界面选择『写入镜像』即可烧录。",
            downloadPage = "https://www.fnos.net/",
            targetHost = "x86_64 NAS 主机 / 迷你主机 / 支持 U 盘启动的 PC",
            features = "同上：存储管理、相册、影音、Docker、远程访问；此条为官网下载入口",
            useCase = "从官方渠道获取最新 ISO，再配合本 App 烧录安装飞牛 NAS",
        ),

        // ---- 群晖 Synology ----
        CatalogEntry(
            id = "synology-dsm",
            name = "群晖 DSM（官方）",
            category = "NAS / 群晖",
            capability = FlashCapability.INFO,
            note = "官网提供的是 .pat 安装包，不是可引导磁盘镜像，无法直接写入 U 盘启动。安装需在群晖硬件上通过 DSM 界面完成。",
            downloadPage = "https://www.synology.com/zh-cn/support/download",
            targetHost = "群晖原厂 NAS 机器（DS 系列等）",
            features = "成熟的 NAS 系统：_file_ station、Drive 同步、套件中心、 Surveillance 监控、备份容灾",
            useCase = "企业/家庭网络存储、自动备份、多人文件协作、搭建私有云与监控中心",
        ),
        CatalogEntry(
            id = "synology-bootloader",
            name = "黑群晖引导（社区）",
            category = "NAS / 群晖",
            capability = FlashCapability.COMMUNITY,
            note = "非官方引导镜像（如 Redpill/XPEnoboot 的 .img）。属于社区项目，需要匹配机型与网卡，兼容性因硬件而异；写入 U 盘后用作引导盘。请自行到项目页选择与你硬件匹配的版本。",
            downloadPage = "https://github.com/RedPill-TTG/redpill-load",
            targetHost = "x86_64 普通 PC / 迷你主机 / 工控机（非群晖原厂硬件）",
            features = "社区引导程序，让普通电脑加载 DSM 系统；需匹配机型与网卡驱动",
            useCase = "在自组装 NAS 硬件上运行群晖 DSM（俗称黑群晖），低成本体验 DSM 生态；兼容性需自行验证",
        ),

        // ---- 可直接烧录的主流 Linux / BSD ----
        CatalogEntry(
            id = "ubuntu-2404",
            name = "Ubuntu 24.04 LTS",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方桌面版 ISO，可直接写入 U 盘并启动安装。",
            downloadPage = "https://ubuntu.com/download/desktop",
            directUrl = "https://releases.ubuntu.com/noble/ubuntu-24.04.4-desktop-amd64.iso",
            directFileName = "ubuntu-24.04.4-desktop-amd64.iso",
            targetHost = "x86_64 / ARM 的台式机、笔记本、迷你主机、服务器；支持 UEFI 与 Legacy BIOS",
            features = "最流行的通用 Linux：桌面办公、开发、服务器，软件生态丰富、长期支持到 2029 年",
            useCase = "日常办公上网、程序设计开发、搭建服务器、替换 Windows 的通用操作系统",
        ),
        CatalogEntry(
            id = "ubuntu-2204",
            name = "Ubuntu 22.04 LTS",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "长期支持版 ISO，可直接写入 U 盘并启动安装。",
            downloadPage = "https://ubuntu.com/download/desktop",
            directUrl = "https://releases.ubuntu.com/jammy/ubuntu-22.04.5-desktop-amd64.iso",
            directFileName = "ubuntu-22.04.5-desktop-amd64.iso",
            targetHost = "x86_64 / ARM 的 PC 与服务器，兼容性广、对老硬件友好",
            features = "稳定长期支持版，软件兼容性极佳，大量教程与社区资源",
            useCase = "需要稳定环境的生产服务器、老旧电脑复活、教学与入门 Linux",
        ),
        CatalogEntry(
            id = "debian",
            name = "Debian",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方 netinst ISO，可选择 amd64 架构下载后烧录。",
            downloadPage = "https://www.debian.org/CD/netinst/",
            targetHost = "x86_64 等架构的 PC 与服务器，从老机器到高端服务器均可",
            features = "以稳定、自由著称的发行版，软件包极多，是 Ubuntu 等众多发行版的基础",
            useCase = "追求稳定的服务器、追求纯净自由系统的用户、作为二次开发的基础系统",
        ),
        CatalogEntry(
            id = "linuxmint",
            name = "Linux Mint",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方 ISO，到下载页选择 Cinnamon/MATE/XFCE 版本后烧录。",
            downloadPage = "https://linuxmint.com/download.php",
            targetHost = "x86_64 PC / 笔记本，尤其适合从 Windows 转过来的普通用户",
            features = "基于 Ubuntu 的友好桌面：开箱即用、界面接近 Windows、内置多媒体编解码",
            useCase = "家庭日常电脑、老旧笔记本提速、Windows 用户的 Linux 入门替代品",
        ),
        CatalogEntry(
            id = "fedora",
            name = "Fedora Workstation",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方 Live ISO，可直接写入 U 盘启动。",
            downloadPage = "https://fedoraproject.org/workstation/download/",
            targetHost = "x86_64 现代 PC / 笔记本 / 开发工作站",
            features = "红帽系前沿发行版，新内核与新软件更新快，Wayland/GNOME 体验新",
            useCase = "开发者尝鲜最新技术、GNOME 桌面体验、学习与软件新特性测试",
        ),
        CatalogEntry(
            id = "opensuse",
            name = "openSUSE",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方 DVD/Live ISO，可直接写入 U 盘启动。",
            downloadPage = "https://get.opensuse.org/",
            targetHost = "x86_64 PC / 笔记本 / 服务器",
            features = "YaST 强大的图形化系统管理，Tumbleweed 滚动版与 Leap 稳定版并存",
            useCase = "喜欢图形化配置的服务器管理、欧洲地区常用发行版、稳定桌面环境",
        ),
        CatalogEntry(
            id = "archlinux",
            name = "Arch Linux",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "官方滚动发布 ISO，可直接写入 U 盘启动。",
            downloadPage = "https://archlinux.org/download/",
            targetHost = "x86_64 PC，适合有一定 Linux 基础的用户",
            features = "极简、滚动更新、pacman 包管理、Wiki 文档极强，系统完全可定制",
            useCase = "进阶用户打造个性化系统、学习 Linux 内部机制、追求最新软件版本",
        ),
        // ---- Kali Linux（安全渗透发行版）----
        CatalogEntry(
            id = "kali-linux",
            name = "Kali Linux (netinst)",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "Kali Linux 官方安装镜像（amd64 网络安装版），可直接写入 U 盘启动安装。完整版/合规版 Live 请到官网下载。",
            downloadPage = "https://www.kali.org/get-kali/#kali-installer-images",
            directUrl = "https://cdimage.kali.org/kali-images/kali-2026.3/kali-linux-2026.3-installer-netinst-amd64.iso",
            directFileName = "kali-linux-2026.3-installer-netinst-amd64.iso",
            targetHost = "x86_64 PC / 笔记本（也支持 ARM 与虚拟机），建议有独立显卡与足够内存",
            features = "渗透测试专用发行版，预装数百款安全工具：信息收集、漏洞扫描、密码攻击、无线安全、逆向工程",
            useCase = "网络安全学习、授权范围内的渗透测试、CTF 竞赛、漏洞研究与数字取证",
        ),
        CatalogEntry(
            id = "kali-linux-live",
            name = "Kali Linux (Live)",
            category = "Linux 发行版",
            capability = FlashCapability.DIRECT,
            note = "Kali Live 官方镜像，可直接写入 U 盘启动体验（不安装到硬盘）。官网还有 everything / purple 等变体。",
            downloadPage = "https://www.kali.org/get-kali/#kali-live",
            targetHost = "x86_64 PC / 笔记本，支持 U 盘启动即插即用",
            features = "免安装 Live 系统，携带整套 Kali 工具到处使用；可选持久化存储保存改动",
            useCase = "临时安全检测、在不改动目标硬盘的情况下使用安全工具、安全课程实训",
        ),
        CatalogEntry(
            id = "freebsd",
            name = "FreeBSD",
            category = "BSD 系统",
            capability = FlashCapability.DIRECT,
            note = "官方 memstick/DVD 镜像，可直接写入 U 盘启动。",
            downloadPage = "https://www.freebsd.org/where/",
            targetHost = "x86_64 服务器 / PC，虚拟机与云平台也广泛支持",
            features = "类 Unix 系统：ZFS 文件系统、jail 容器、高性能网络栈，以稳定与许可宽松著称",
            useCase = "高可靠服务器、网络/存储设备、文件系统研究、作为服务器操作系统底座",
        ),
        // ---- 树莓派系列（镜像为 .img.xz，需先解压成 .img 再烧录）----
        CatalogEntry(
            id = "raspios-full",
            name = "Raspberry Pi OS (完整版 64-bit)",
            category = "树莓派 / 单板机",
            capability = FlashCapability.DIRECT,
            note = "官方完整版系统（.img.xz），需先用解压工具解成 .img 再写入 TF 卡/U 盘。带桌面与常用软件。",
            downloadPage = "https://www.raspberrypi.com/software/operating-systems/",
            directUrl = "https://downloads.raspberrypi.org/raspios_full_arm64_latest",
            directFileName = "raspios-full-arm64.img.xz",
            targetHost = "树莓派 3/4/5（64 位 ARM），需 TF 卡或 USB 启动介质",
            features = "官方完整桌面系统，预装浏览器、办公、编程工具与大量软件",
            useCase = "树莓派桌面入门、教育学习、家用小电脑、带屏幕的 DIY 项目",
        ),
        CatalogEntry(
            id = "raspios-desktop",
            name = "Raspberry Pi OS (桌面版 64-bit)",
            category = "树莓派 / 单板机",
            capability = FlashCapability.DIRECT,
            note = "官方桌面版系统（.img.xz），解压成 .img 后写入 TF 卡。适合大多数树莓派 3/4/5。",
            downloadPage = "https://www.raspberrypi.com/software/operating-systems/",
            directUrl = "https://downloads.raspberrypi.org/raspios_arm64_latest",
            directFileName = "raspios-arm64.img.xz",
            targetHost = "树莓派 3/4/5 及兼容 64 位 ARM 开发板",
            features = "标准桌面环境 + 常用软件，蓝牙/Wi-Fi/外设支持完善",
            useCase = "树莓派通用桌面、编程学习（Scratch/Python）、家庭媒体中心、带 GUI 的项目",
        ),
        CatalogEntry(
            id = "raspios-lite",
            name = "Raspberry Pi OS Lite (无桌面 64-bit)",
            category = "树莓派 / 单板机",
            capability = FlashCapability.DIRECT,
            note = "官方精简版（.img.xz），无桌面、占用小，适合服务器/软路由/项目。解压后写入 TF 卡。",
            downloadPage = "https://www.raspberrypi.com/software/operating-systems/",
            directUrl = "https://downloads.raspberrypi.org/raspios_lite_arm64_latest",
            directFileName = "raspios-lite-arm64.img.xz",
            targetHost = "树莓派 3/4/5 裸机，无显示器场景下通过 SSH 管理",
            features = "无图形界面、占用小、启动快，命令行环境 + Python/GPIO 支持",
            useCase = "树莓派服务器、物联网网关、软路由、自动化控制、7×24 后台项目",
        ),
        CatalogEntry(
            id = "raspios-32bit",
            name = "Raspberry Pi OS (32-bit)",
            category = "树莓派 / 单板机",
            capability = FlashCapability.DIRECT,
            note = "官方 32 位系统，兼容老款树莓派/Zero W。下载 .img.xz 后解压成 .img 再烧录。",
            downloadPage = "https://www.raspberrypi.com/software/operating-systems/",
            targetHost = "老款树莓派 1/2/Zero W/Zero 2 W 及所有 32 位兼容板",
            features = "32 位兼容性强，支持老硬件与部分只能 32 位运行的扩展板",
            useCase = "老款树莓派复活、Zero W 小型项目、需要兼容老外设的场景",
        ),
        CatalogEntry(
            id = "raspberrypi-imager",
            name = "Raspberry Pi Imager（官方烧录工具说明）",
            category = "树莓派 / 单板机",
            capability = FlashCapability.INFO,
            note = "树莓派官方推荐用 Imager 烧录 TF 卡（Windows/macOS/Linux）。本 APK 可直接写解压后的 .img 到 U 盘/TF 卡；若用 OTG 读卡器写 TF 卡，先解压镜像。",
            downloadPage = "https://www.raspberrypi.com/software/",
            targetHost = "PC/Mac/Linux 电脑（Imager 运行环境）；本 App 用于手机 OTG 写卡",
            features = "官方图形化烧录工具，内含众多系统镜像，可预设 Wi-Fi/SSH/主机名",
            useCase = "了解官方烧录方式；在电脑上用 Imager 一键写卡，本 App 适合手机端直接写镜像",
        ),
        CatalogEntry(
            id = "blissos",
            name = "BlissOS (Android x86)",
            category = "Android x86",
            capability = FlashCapability.DIRECT,
            note = "开源 Android x86 项目，官方 ISO 可直接写入 U 盘在 PC 上启动。EtchDroid 官方测试镜像。",
            downloadPage = "https://github.com/blissos-oss/blissOS/releases",
            targetHost = "x86_64 PC / 笔记本 / 迷你主机（部分支持触屏与平板）",
            features = "把 Android 桌面系统跑到 PC 上：安卓 App、Google Play、多窗口、键鼠适配",
            useCase = "在电脑上玩安卓游戏、使用只有安卓版的应用、老旧电脑变安卓平板/电视盒子",
        ),
        CatalogEntry(
            id = "android-x86",
            name = "Android-x86",
            category = "Android x86",
            capability = FlashCapability.DIRECT,
            note = "Android-x86 官方 ISO，可直接写入 U 盘启动。",
            downloadPage = "https://www.android-x86.org/download",
            targetHost = "x86_64 PC / 笔记本 / 虚拟机",
            features = "开源 Android x86 项目，让 Android 系统原生运行在 PC 硬件上",
            useCase = "电脑体验安卓环境、安卓应用开发测试、老电脑改造为安卓上网机",
        ),

        // ---- 服务器 / 软路由 ----
        CatalogEntry(
            id = "proxmox",
            name = "Proxmox VE",
            category = "服务器 / 虚拟化",
            capability = FlashCapability.DIRECT,
            note = "官方 ISO 安装镜像，可直接写入 U 盘安装虚拟化服务器。",
            downloadPage = "https://www.proxmox.com/en/downloads",
            targetHost = "x86_64 服务器 / 工作站（建议 64 位 CPU +  virtualization 支持 VT-x/AMD-V，至少 2GB 内存）",
            features = "基于 Debian 的虚拟化平台：KVM 虚拟机 + LXC 容器 + Web 管理界面 + 集群/备份",
            useCase = "一台物理机跑多台虚拟机/容器，搭建家庭实验室(All-in-One)、服务器整合、学习云计算",
        ),
        CatalogEntry(
            id = "truenas",
            name = "TrueNAS",
            category = "NAS / 存储",
            capability = FlashCapability.DIRECT,
            note = "官方 ISO 安装镜像，可直接写入 U 盘安装。",
            downloadPage = "https://www.truenas.com/download/",
            targetHost = "x86_64 服务器 / NAS 主机（建议大内存 + 多盘位，ECC 内存更佳）",
            features = "企业级存储系统：ZFS 文件系统、RAID 管理、iSCSI/NFS/SMB 共享、快照与数据保护",
            useCase = "大容量网络存储、家庭/企业 NAS、虚拟机数据存储、专业数据备份与容灾",
        ),
        CatalogEntry(
            id = "pfsense",
            name = "pfSense",
            category = "软路由 / 防火墙",
            capability = FlashCapability.DIRECT,
            note = "官方安装镜像，选择 amd64 USB Memstick 版本可写入 U 盘安装。",
            downloadPage = "https://www.pfsense.org/download/",
            targetHost = "x86_64 软路由主机 / 工控机 / 旧电脑（至少双网卡，建议 2GB+ 内存）",
            features = "开源防火墙/路由器：路由转发、NAT、VPN、流量整形、入侵检测、Web 管理",
            useCase = "把电脑变成专业路由器/防火墙，家庭或企业网关、VPN 服务器、网络流量管控",
        ),
        CatalogEntry(
            id = "openmediavault",
            name = "OpenMediaVault",
            category = "NAS / 存储",
            capability = FlashCapability.DIRECT,
            note = "官方 ISO 安装镜像，可直接写入 U 盘安装。",
            downloadPage = "https://www.openmediavault.org/",
            targetHost = "x86_64 / ARM 的 PC、迷你主机、ARM 开发板（基于 Debian）",
            features = "轻量 NAS 系统：共享文件夹、RAID、磁盘管理、Docker、插件扩展、Web 管理",
            useCase = "旧电脑/ARM 板改造为家庭 NAS，文件共享、下载机、轻量存储服务器",
        ),

        // ---- 明确不支持直接烧录的系统（解释用） ----
        CatalogEntry(
            id = "windows",
            name = "Windows（官方 ISO）",
            category = "不支持直接烧录",
            capability = FlashCapability.INFO,
            note = "微软官方 ISO 使用特殊引导结构，普通 dd 写入 U 盘无法启动，EtchDroid 不支持。请勿直接烧录官方 ISO。",
            downloadPage = "https://www.microsoft.com/software-download/",
            targetHost = "x86_64 / ARM PC（官方 ISO 面向标准电脑）",
            features = "微软桌面操作系统，生态最广；但官方 ISO 需专用工具（Rufus/微软媒体创建工具）制作启动盘",
            useCase = "个人电脑办公娱乐；本 App 无法直接写官方 ISO 启动盘，需用 Windows 官方工具或 Rufus",
        ),
        CatalogEntry(
            id = "macos",
            name = "Apple macOS",
            category = "不支持直接烧录",
            capability = FlashCapability.INFO,
            note = "macOS 以 DMG 分发并使用 Apple 专有引导流程，无法在安卓上通过 raw 写盘制作可启动安装盘；EtchDroid 已移除 DMG 支持。",
            downloadPage = "https://support.apple.com/zh-cn/102655",
            targetHost = "苹果 Mac 电脑（iMac/MacBook/Mac mini/Mac Pro）",
            features = "苹果桌面操作系统；官方提供『创建启动安装器』命令制作 U 盘，需在 Mac 上完成",
            useCase = "Mac 电脑重装/升级系统；本 App 无法制作 macOS 启动盘，需在 Mac 上使用官方 createinstallmedia",
        ),
    )
}

/**
 * Online catalog loader. Parses a JSON array of entries. Schema:
 * [
 *   {
 *     "id":"ubuntu-2404",
 *     "name":"Ubuntu 24.04",
 *     "category":"Linux",
 *     "capability":"DIRECT",   // DIRECT | COMMUNITY | INFO
 *     "note":"...",
 *     "downloadPage":"https://...",
 *     "directUrl":"https://...",   // optional
 *     "directFileName":"xxx.iso", // optional
 *     "targetHost":"...", "features":"...", "useCase":"..."
 *   }
 * ]
 */
object OnlineCatalog {
    const val DEFAULT_URL = ""

    fun parse(json: String): List<CatalogEntry> {
        val arr = JSONArray(json)
        val out = mutableListOf<CatalogEntry>()
        for (i in 0 until arr.length()) {
            val o: JSONObject = arr.getJSONObject(i)
            val cap = when (o.optString("capability", "DIRECT").uppercase()) {
                "COMMUNITY" -> FlashCapability.COMMUNITY
                "INFO" -> FlashCapability.INFO
                else -> FlashCapability.DIRECT
            }
            out.add(
                CatalogEntry(
                    id = o.optString("id", "entry-$i"),
                    name = o.optString("name", "Unnamed"),
                    category = o.optString("category", "Other"),
                    capability = cap,
                    note = o.optString("note", ""),
                    downloadPage = o.optString("downloadPage", ""),
                    directUrl = o.optString("directUrl", ""),
                    directFileName = o.optString("directFileName", ""),
                    targetHost = o.optString("targetHost", ""),
                    features = o.optString("features", ""),
                    useCase = o.optString("useCase", ""),
                )
            )
        }
        return out
    }
}
