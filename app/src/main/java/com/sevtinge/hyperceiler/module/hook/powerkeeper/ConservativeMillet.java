package com.sevtinge.hyperceiler.module.hook.powerkeeper;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XposedHelpers;

public class ConservativeMillet extends BaseHook {
    @Override
    public void init() {
        Class<?> milletConfig = XposedHelpers.findClassIfExists("com.miui.powerkeeper.millet.MilletConfig", lpparam.classLoader);
        if (milletConfig != null) {
            XposedHelpers.setStaticBooleanField(milletConfig, "isGlobal", true);
        }
    }
}
