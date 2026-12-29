/*
 * This file is part of HyperCeiler.
 *
 * HyperCeiler is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (C) 2023-2026 HyperCeiler Contributions
 */
package com.sevtinge.hyperceiler.module.hook.securitycenter.sidebar;

import android.app.Instrumentation;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook.MethodHookParam;

public class RedirectBgmRecognition extends BaseHook {
    public static final String PREF_ENABLED = "security_center_sidebar_bgm_enable";
    private static final String PREF_TARGET_ACTIVITY = "security_center_sidebar_bgm_target_activity";

    @Override
    public void init() {
        MethodHook redirectHook = new MethodHook() {
            @Override
            protected void before(MethodHookParam param) {
                redirectIntentArguments(param);
            }
        };
        hookAllMethods(Instrumentation.class, "execStartActivity", redirectHook);
        Class<?> proxyClass = findClassIfExists("android.app.IActivityTaskManager$Stub$Proxy", lpparam.classLoader);
        if (proxyClass != null) {
            for (Method method : proxyClass.getDeclaredMethods()) {
                if (method.getName().startsWith("startActivity")) {
                    hookMethod(method, redirectHook);
                }
            }
        }
    }

    private void redirectIntentArguments(MethodHookParam param) {
        Object[] args = param.args;
        if (args == null) return;
        for (int i = 0; i < args.length; i++) {
            if (!(args[i] instanceof Intent intent) || !isRadarRecognitionRequest(intent)) {
                continue;
            }
            String target = mPrefsMap.getString(PREF_TARGET_ACTIVITY, "");
            if (target == null || TextUtils.isEmpty(target.trim())) {
                return;
            }
            ComponentName targetComponent = ComponentName.unflattenFromString(target.trim());
            if (targetComponent == null) {
                logW(TAG, lpparam.packageName, "Invalid BGM recognition target component: " + target);
                return;
            }
            Intent redirectedIntent = new Intent().setComponent(targetComponent);
            redirectedIntent.addFlags(intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);
            args[i] = redirectedIntent;
            return;
        }
    }

    private static boolean isRadarRecognitionRequest(Intent intent) {
        if (!Intent.ACTION_VIEW.equals(intent.getAction())) {
            return false;
        }
        Uri data = intent.getData();
        return data != null
                && "miui-music".equalsIgnoreCase(data.getScheme())
                && "radar".equalsIgnoreCase(data.getHost());
    }
}
