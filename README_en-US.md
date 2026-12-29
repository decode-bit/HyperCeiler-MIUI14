<div align="center">

<img src="/imgs/icon.png" width="160" height="160" style="display: block; margin: 0 auto;" alt="icon">

# HyperCeiler-MIUI14

### MIUI 14.0.23 (Android 13) adaptation of HyperCeiler

[简体中文](/README.md)&nbsp;&nbsp;|&nbsp;&nbsp;English

</div>

Maintained on the `a13_eol` branch of [ReChronoRain/HyperCeiler](https://github.com/ReChronoRain/HyperCeiler) (base `9bf481f5a`), adapted for **MIUI 14.0.23 (Android 13)** and its mix of system and updated apps while keeping dual-version compatibility.

## Target System

| Item | Version |
|:---|:---|
| Device | Redmi Note 12 Turbo (`marble` / `23049RAD8C`) |
| ROM | MIUI 14.0.23 (`14.0.23.0.TMRCNXM` / Android 13 / SDK 33) |
| Branch | `a13_eol` |

## Adapted App Versions

| App | Package | Adapted Version |
|:---|:---|:---|
| System Framework | `android` (`system`) | Android 13 (`33`) / MIUI 14.0.23 |
| System UI | `com.android.systemui` | `20220714.0` (`202207140`) |
| Control Center Plugin | `miui.systemui.plugin` | `14.0.0.93.0` (`140009300`) |
| Security | `com.miui.securitycenter` | `10.5.2-260718.0.1` (`40001052`) |
| Settings | `com.android.settings` | `13` (`33`) |
| NetworkBoost | `com.xiaomi.NetworkBoost` | `13` (`33`) |
| Battery & Performance | `com.miui.powerkeeper` | `4.2.00` (`40200`) |
| System Service Plugin | `com.miui.securityadd` | `9.11.40-230328.0.1` (`91140`) |
| GetApps | `com.xiaomi.market` | `4.54.1` (`40005121`) |
| Mi AI Translate | `com.xiaomi.aiasst.vision` | `5.2.0.0` (`500002000`) |
| Gallery | `com.miui.gallery` | `3.5.7.10` (`403690`) |
| Screenshot | `com.miui.screenshot` | `RELEASE-1.4.34-12151541` (`10400034`) |
| Xiaomi Share | `com.miui.mishare.connectivity` | `2.16.0` (`21600`) |
| Smart Cards | `com.miui.tsmclient` | `25.06.13.1.f` (`1755`) |
| Messaging | `com.android.mms` | `14.0.0.16` (`14000016`) |
| Backup | `com.miui.backup` | `6.4.0.4` (`6403`) |
| Security Components | `com.miui.guardprovider` | `1.5.0-20221228.0` (`152`) |
| Joyose | `com.xiaomi.joyose` | `2.2.74` (`274`) |
| Mi Settings | `com.xiaomi.misettings` | `2.9.9.42` (`230222013`) |
| Xiaomi Cloud | `com.miui.cloudservice` | `1.12.0.0.60` (`112000060`) |
| Permissions | `com.lbe.security.miui` | `1.8.3` (`183`) |
| InCallUI | `com.android.incallui` | `1.0.34` (`202`) |
| Phone Service | `com.android.phone` | `13` (`33`) |
| NFC Service | `com.android.nfc` | `13` (`33`) |
| External Storage | `com.android.externalstorage` | `13` (`33`) |
| HTML Viewer | `com.android.htmlviewer` | `13` (`33`) |

> `com.miui.rom` (resource-only package) and `com.xiaomi.mirror` (`UnlockMiuiPlus` not restored) are not required. Unlisted apps are out of scope for this device adaptation.

## Key Changes vs Upstream

- Adapted Security `10.5.2-260718` and updated apps listed above
- Restored MIUI 14.0.23 compatibility for `android`, `com.android.systemui`, `miui.systemui.plugin`, and `TileUtils`
- Selectively backported post-`a13_eol` upstream commits: DexKit cache/safe-mode/crash stability fixes, existing hook fixes, and DEX-verified features (e.g., hide dismiss-all notification button, auto-dismiss expanded popups, battery saver haptics/FPS lock, conservative Millet freezer, disable AIGC watermark, super-high JPEG quality, 365-day Gallery trashbin — all new toggles default OFF)
- Fixed **System Framework → Other → Hide LinkTurbo toast** on MIUI 14 (`NotificationManagerService.tryShowToast` fallback + restored `com.xiaomi.NetworkBoost` scope)
- Added **System UI → Status bar → Network speed indicator → Fix inflated speed with VPN** (ON by default; excludes `lo`, `tun`, and virtual interfaces)
- Filtered version-hidden and XML-hidden entries (e.g., HyperOS 2+-only Focus Lyrics) from global search and fixed the inverted `isPreferenceVisible` check
- Fixed `hooktool` JitPack dependency and guarded HyperOS-only hooks against crashes/errors on MIUI 14

## Usage

1. Enable this module in [LSPosed](https://github.com/LSPosed/LSPosed/releases), check the apps listed above, and reboot.
2. Releases are **Debug-signed** APKs. Install directly with signature verification disabled, or uninstall any differently signed build first.
3. Include LSPosed logs (Warn or lower) and target app versions when reporting issues.

## Credits

- Upstream: [ReChronoRain/HyperCeiler](https://github.com/ReChronoRain/HyperCeiler)
- License: GNU AGPL v3.0 (see [LICENSE](/LICENSE))

<details>
    <summary>Upstream Open Source Credits</summary>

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
