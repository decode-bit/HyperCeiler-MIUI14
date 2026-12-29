package com.sevtinge.hyperceiler.module.hook.getapps

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.*
import java.lang.reflect.Method

object DisableStartPushDialog : BaseHook() {
    override fun init() {
        var hooked = false
        loadClassOrNull("com.xiaomi.market.data.NotificationRecallController")?.let { cls ->
            cls.methodFinder().filterByName("tryShowDialog").firstOrNull()?.let {
                it.hookSuppressDialog()
                hooked = true
            }
            cls.methodFinder().filterByName("checkAndTryShowDialog").firstOrNull()?.let {
                it.hookSuppressDialog()
                hooked = true
            }
        }
        if (!hooked) {
            loadClassOrNull("com.xiaomi.market.ui.UpdateListFragment")?.let { cls ->
                cls.methodFinder().filterByName("tryShowDialog").firstOrNull()?.let {
                    it.hookSuppressDialog()
                    hooked = true
                }
            }
            loadClassOrNull("com.xiaomi.market.ui.update.UpdatePushDialogManager")?.let { cls ->
                cls.methodFinder().filterByName("tryShowDialog").firstOrNull()?.let {
                    it.hookSuppressDialog()
                    hooked = true
                }
            }
        }
        if (!hooked) {
            loadClassOrNull("com.xiaomi.market.util.NotificationUtils")?.methodFinder()
                ?.filterByName("isNotificationEnabled")
                ?.filterByParamTypes(String::class.java)
                ?.firstOrNull()?.createHook {
                    returnConstant(true)
                }
            loadClassOrNull("com.xiaomi.market.util.SettingsUtils")?.methodFinder()
                ?.filterByName("shouldNotifyUpdate")
                ?.firstOrNull()?.createHook {
                    returnConstant(true)
                }
        }
    }

    private fun Method.hookSuppressDialog() {
        val returnsBoolean =
            returnType == Boolean::class.javaPrimitiveType ||
                returnType == Boolean::class.javaObjectType
        createHook {
            if (returnsBoolean) {
                returnConstant(false)
            } else {
                interrupt()
            }
        }
    }
}
