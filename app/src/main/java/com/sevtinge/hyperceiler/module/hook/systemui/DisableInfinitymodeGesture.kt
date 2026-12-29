package com.sevtinge.hyperceiler.module.hook.systemui

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.*
import com.sevtinge.hyperceiler.utils.devicesdk.*


object DisableInfinitymodeGesture : BaseHook() {
    override fun init() {
        val cls = if (isMoreAndroidVersion(35)) {
            loadClassOrNull("com.android.wm.shell.multitasking.miuiinfinitymode.MiuiInfinityModeSizesPolicy", lpparam.classLoader)
        } else {
            loadClassOrNull("com.android.wm.shell.miuifreeform.MiuiInfinityModeSizesPolicy", lpparam.classLoader)
        } ?: run {
            logW(TAG, lpparam.packageName, "MiuiInfinityModeSizesPolicy not found on current SystemUI version")
            return
        }
        cls.methodFinder().filterByName("isForbiddenWindow").firstOrNull()?.createHook {
            returnConstant(true)
        } ?: logW(TAG, lpparam.packageName, "MiuiInfinityModeSizesPolicy.isForbiddenWindow not found")
    }
}
