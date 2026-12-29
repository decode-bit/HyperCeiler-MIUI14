<div align="center">

<img src="/imgs/icon.png" width="160" height="160" style="display: block; margin: 0 auto;" alt="icon">

# HyperCeiler-MIUI14

### HyperCeiler 的 MIUI 14.0.23（Android 13）适配版

简体中文&nbsp;&nbsp;|&nbsp;&nbsp;[English](/README_en-US.md)

</div>

基于 [ReChronoRain/HyperCeiler](https://github.com/ReChronoRain/HyperCeiler) 的 `a13_eol` 分支（基线 `9bf481f5a`）维护，面向 **MIUI 14.0.23（Android 13）** 及设备上的新旧混合系统应用版本完成全量适配，并保留高版本双版本兼容分支。

## 适配系统

| 项目 | 版本 |
|:---|:---|
| 机型 | Redmi Note 12 Turbo（`marble` / `23049RAD8C`） |
| 系统 | MIUI 14.0.23（`14.0.23.0.TMRCNXM` / Android 13 / SDK 33） |
| 分支 | `a13_eol` |

## 适配软件版本

| 应用名 | 包名 | 适配版本 |
|:---|:---|:---|
| 系统框架 | `android` (`system`) | Android 13 (`33`) / MIUI 14.0.23 |
| 系统界面 | `com.android.systemui` | `20220714.0` (`202207140`) |
| 控制中心插件 | `miui.systemui.plugin` | `14.0.0.93.0` (`140009300`) |
| 手机管家 | `com.miui.securitycenter` | `10.5.2-260718.0.1` (`40001052`) |
| 设置 | `com.android.settings` | `13` (`33`) |
| NetworkBoost | `com.xiaomi.NetworkBoost` | `13` (`33`) |
| 电量与性能 | `com.miui.powerkeeper` | `4.2.00` (`40200`) |
| 系统服务组件 | `com.miui.securityadd` | `9.11.40-230328.0.1` (`91140`) |
| 应用商店 | `com.xiaomi.market` | `4.54.1` (`40005121`) |
| 小爱翻译 | `com.xiaomi.aiasst.vision` | `5.2.0.0` (`500002000`) |
| 相册 | `com.miui.gallery` | `3.5.7.10` (`403690`) |
| 截屏 | `com.miui.screenshot` | `RELEASE-1.4.34-12151541` (`10400034`) |
| 小米互传 | `com.miui.mishare.connectivity` | `2.16.0` (`21600`) |
| 小米智能卡 | `com.miui.tsmclient` | `25.06.13.1.f` (`1755`) |
| 短信 | `com.android.mms` | `14.0.0.16` (`14000016`) |
| 备份 | `com.miui.backup` | `6.4.0.4` (`6403`) |
| 系统安全组件 | `com.miui.guardprovider` | `1.5.0-20221228.0` (`152`) |
| Joyose | `com.xiaomi.joyose` | `2.2.74` (`274`) |
| 小米设置 | `com.xiaomi.misettings` | `2.9.9.42` (`230222013`) |
| 小米云服务 | `com.miui.cloudservice` | `1.12.0.0.60` (`112000060`) |
| 权限管理服务 | `com.lbe.security.miui` | `1.8.3` (`183`) |
| 电话 | `com.android.incallui` | `1.0.34` (`202`) |
| 电话服务 | `com.android.phone` | `13` (`33`) |
| NFC 服务 | `com.android.nfc` | `13` (`33`) |
| 外部存储设备 | `com.android.externalstorage` | `13` (`33`) |
| HTML 查看器 | `com.android.htmlviewer` | `13` (`33`) |

> 无需勾选 `com.miui.rom`（纯资源包，无代码）与 `com.xiaomi.mirror`（未恢复 `UnlockMiuiPlus`）。其余未列出的应用未在本次真机适配范围内。

## 相比上游的主要改动

- 适配手机管家 `10.5.2-260718` 及上表内已更新的应用版本
- 恢复 MIUI 14.0.23 下 `android`、`com.android.systemui`、`miui.systemui.plugin` 与 `TileUtils` 兼容
- 选择性回迁上游 `a13_eol` 后续提交：DexKit 缓存/安全模式/防崩溃稳定性修复、既有 Hook 修复，以及经实机 DEX 核验适配的新增功能（如通知全部清除隐藏、自动收起展开悬浮通知、省电触摸反馈/锁帧、Millet 保守墓碑策略、禁用 AIGC 水印、超高 JPEG 画质、相册回收站 365 天等，新开关默认关闭）
- 修复 **系统框架 → 其他 → 隐藏正在使用流量加速 Toast** 在 MIUI 14 失效的问题（`NotificationManagerService.tryShowToast` 兜底 + 恢复 `com.xiaomi.NetworkBoost` 作用域）
- 新增 **系统界面 → 状态栏 → 网速指示器 → 修复开启 VPN 后网速虚高**（默认开启，排除 `lo` / `tun` 等虚拟接口）
- 修复全局搜索会索引隐藏项（如仅 HyperOS 2+ 可见的「焦点歌词」等）及 `isPreferenceVisible` 判断反转的问题
- 修复 `hooktool` JitPack 构建依赖与部分 HyperOS 专属 Hook 在 MIUI 14 下的报错/崩溃

## 使用说明

1. 在 [LSPosed](https://github.com/LSPosed/LSPosed/releases) 中启用本模块并勾选上表需要的应用（建议重启手机生效）。
2. 本仓库 Release 提供的是 **Debug 签名包**，开启“禁用软件包管理器签名验证”后可直接覆盖安装；否则需先卸载不同签名的旧版本。
3. 反馈问题时请附带 LSPosed 日志（建议至少 Warn 等级）及对应应用版本号。

## 致谢

- 上游项目：[ReChronoRain/HyperCeiler](https://github.com/ReChronoRain/HyperCeiler)
- 许可证：GNU AGPL v3.0（详见 [LICENSE](/LICENSE)）

<details>
    <summary>上游开源致谢</summary>

- [「Accompanist」 by Android Open Source Project, Google Inc.](https://google.github.io/accompanist)
- [「Android」 by Android Open Source Project, Google Inc.](https://source.android.google.cn/license)
- [「AndroidHiddenApiBypass」 by LSPosed](https://github.com/LSPosed/AndroidHiddenApiBypass)
- [「AndroidX」 by Android Open Source Project, Google Inc.](https://github.com/androidx/androidx)
- [「AutoSEffSwitch」 by 焕晨 HChen](https://github.com/HChenX/AutoSEffSwitch)
- [「AntiAntiDefraud」 by MinaMichita](https://github.com/MinaMichita/AntiAntiDefraud)
- [「Auto NFC」 by GSWXXN](https://github.com/GSWXXN/AutoNFC)
- [「BypassSignCheck」 by Weverses](https://github.com/Weverses/BypassSignCheck)
- [「CorePatch」 by LSPosed](https://github.com/LSPosed/CorePatch)
- [「CustoMIUIzer」 by MonwF](https://github.com/MonwF/customiuizer)
- [「CustoMIUIzerMod」 by liyafe1997](https://github.com/liyafe1997/CustoMIUIzerMod)
- [「ClipboardList」 by 焕晨HChen](https://github.com/HChenX/ClipboardList)
- [「DexKit」 by LuckyPray](https://github.com/LuckyPray/DexKit)
- [「Disable app link verify」 by tehcneko](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.applinkverify)
- [「DisableFlagSecure」 by LSPosed](https://github.com/LSPosed/DisableFlagSecure)
- [「DisableLogRequest」 by QueallyTech](https://github.com/QueallyTech/DisableLogRequest)
- [「EzXHelper」 by KyuubiRan](https://github.com/KyuubiRan/EzXHelper)
- [「FixMiuiMediaControlPanel」 by qqlittleice](https://github.com/qqlittleice/FixMiuiMediaControlPanel)
- [「FocusNotifLyric」 by wuyou-123](https://github.com/wuyou-123/FocusNotifLyric)
- [「ForegroundPin」 by 焕晨HChen](https://github.com/HChenX/ForegroundPin)
- [「FuckNFC」 by xiaowine](https://github.com/xiaowine/FuckNFC)
- [「Gson」 by Android Open Source Project, Google Inc.](https://github.com/google/gson)
- [「Hyper Helper」 by HowieHChen](https://github.com/HowieHChen/XiaomiHelper)
- [「HideMiuiClipboardDialog」 by zerorooot](https://github.com/zerorooot/HideMiuiClipboardDialog)
- [「HyperSmartCharge」 by buffcow](https://github.com/buffcow/HyperSmartCharge)
- [「HyperStar」 by YunZiA](https://github.com/YunZiA/HyperStar)
- [「Kotlin」 by JetBrains](https://github.com/JetBrains/kotlin)
- [「Lyric-Getter」 by xiaowine](https://github.com/xiaowine/Lyric-Getter)
- [「MaxFreeForm」 by YifePlayte](https://github.com/YifePlayte/MaxFreeForm)
- [「MediaControl-BlurBg」 by YuKongA](https://github.com/YuKongA/MediaControl-BlurBg)
- [「Miui Feature」 by MoralNorm](https://github.com/moralnorm/miui_feature)
- [「MiuiHomeR」 by qqlittleice](https://github.com/qqlittleice/MiuiHome_R)
- [「MIUI IME Unlock」 by RC1844](https://github.com/RC1844/MIUI_IME_Unlock)
- [「MIUI QOL」 by chsbuffer](https://github.com/chsbuffer/MIUIQOL)
- [「Miui XXL」 by Wine-Network](https://github.com/Wine-Network/Miui_XXL)
- [「Miui XXL」 by YuKongA](https://github.com/YuKongA/Miui_XXL)
- [「MIUI 通知修复」 by tehcneko](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.miuinotificationfix)
- [「ModemPro」 by Weverse](https://github.com/Weverses/ModemPro)
- [「NoStorageRestrict」 by DanGLES3](https://github.com/Xposed-Modules-Repo/com.github.dan.nostoragerestrict)
- [「Portal Hook」 by Haocen2004](https://github.com/Haocen2004/PortalHook)
- [「PinningApp」 by 焕晨HChen](https://github.com/HChenX/PinningApp)
- [「RemoveMiuiSystemSelfProtection」 by gfbjngjibn](https://github.com/gfbjngjibn/RemoveMiuiSystemSelfProtection)
- [「SettingsDontThroughTheList」 by weixiansen574](https://github.com/weixiansen574/settingsdontthroughthelist)
- [「StarVoyager」 by hosizoraru](https://github.com/hosizoraru/StarVoyager)
- [「WINI」 by ouhoukyo](https://github.com/ouhoukyo/WINI)
- [「WOMMO」 by YifePlayte](https://github.com/YifePlayte/WOMMO)
- [「Woobox For MIUI」 by hosizoraru](https://github.com/hosizoraru/WooBoxForMIUI)
- [「Woobox For MIUI」 by Simplicity-Team](https://github.com/Simplicity-Team/WooBoxForMIUI)
- [「Xposed」 by rovo89, Tungstwenty](https://github.com/rovo89/XposedBridge)
- [「XposedBridge」 by rovo89](https://github.com/rovo89/XposedBridge)
- [「.xlDownload」 by Kr328](https://github.com/Kr328/.xlDownload)

</details>
