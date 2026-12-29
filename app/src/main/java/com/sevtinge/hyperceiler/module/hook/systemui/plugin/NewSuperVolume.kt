package com.sevtinge.hyperceiler.module.hook.systemui.plugin

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.utils.log.XposedLogUtils

object NewSuperVolume {

    @JvmStatic
    fun initSuperVolume(classLoader: ClassLoader) {
        // 注：只显示 UI ，没提示，要提示等后续有缘人解决（
        val newVolumeClazz = loadClassOrNull("miui.systemui.util.VolumeUtils", classLoader)
        if (newVolumeClazz != null) {
            newVolumeClazz.methodFinder().filterByName("getSUPER_VOLUME_PERCENT").firstOrNull()?.createHook {
                returnConstant(200)
            }
            newVolumeClazz.methodFinder().filterByName("getSUPER_VOLUME_SUPPORTED").firstOrNull()?.createHook {
                returnConstant(true)
            }
            newVolumeClazz.methodFinder().filterByName("getSUPER_VOLUME_VOICE_CALL_SUPPORTED").firstOrNull()?.createHook {
                returnConstant(true)
            }
            return
        }

        val oldVolumeClazz = loadClassOrNull("miui.systemui.util.CommonUtils", classLoader)
        val supportMethod = oldVolumeClazz?.methodFinder()?.filterByName("supportSuperVolume")?.firstOrNull()
        val voiceMethod = oldVolumeClazz?.methodFinder()?.filterByName("voiceSupportSuperVolume")?.firstOrNull()
        if (supportMethod == null && voiceMethod == null) {
            XposedLogUtils.logW("NewSuperVolume", "miui.systemui.plugin", "SuperVolume methods not found on current plugin version")
            return
        }
        supportMethod?.createHook {
            returnConstant(true)
        }
        voiceMethod?.createHook {
            returnConstant(true)
        }
    }
}