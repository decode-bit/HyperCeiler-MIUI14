package com.sevtinge.hyperceiler.module.hook.systemui.plugin;

import static com.sevtinge.hyperceiler.utils.log.XposedLogUtils.logW;
import static de.robv.android.xposed.XC_MethodReplacement.returnConstant;

import de.robv.android.xposed.XposedHelpers;

public class HideEditButton {
    public static void initHideEditButton(ClassLoader classLoader) {
        Class<?> cls = XposedHelpers.findClassIfExists("miui.systemui.controlcenter.panel.main.qs.EditButtonController", classLoader);
        if (cls == null) {
            logW("HideEditButton", "miui.systemui.plugin", "EditButtonController not found on current plugin version");
            return;
        }
        if (XposedHelpers.findMethodExactIfExists(cls, "available", boolean.class) != null) {
            XposedHelpers.findAndHookMethod(cls, "available", boolean.class, returnConstant(false));
        }
        Class<?> modeCls = XposedHelpers.findClassIfExists("miui.systemui.controlcenter.panel.main.MainPanelModeController$MainPanelMode", classLoader);
        if (modeCls != null && XposedHelpers.findMethodExactIfExists(cls, "available", boolean.class, modeCls) != null) {
            XposedHelpers.findAndHookMethod(cls, "available", boolean.class, modeCls, returnConstant(false));
        }
    }
}
