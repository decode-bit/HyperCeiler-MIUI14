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
 * Copyright (C) 2023-2025 HyperCeiler Contributions
 */
package com.sevtinge.hyperceiler.module.hook.systemframework;

import android.content.Intent;
import android.util.Log;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.lang.reflect.Method;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public class BypassForceDownloadui extends BaseHook {
    @Override
    public void init() {
        try {
            Class<?> cls = XposedHelpers.findClass(
                    "com.android.server.wm.ActivityStartController", lpparam.classLoader);
            for (Method method : cls.getDeclaredMethods()) {
                if (!"startActivityInPackage".equals(method.getName())) continue;
                Class<?>[] paramTypes = method.getParameterTypes();
                int intentIndex = -1;
                for (int i = 0; i < paramTypes.length; i++) {
                    if (Intent.class.equals(paramTypes[i])) {
                        intentIndex = i;
                        break;
                    }
                }
                if (intentIndex == -1) continue;
                final int index = intentIndex;
                XposedBridge.hookMethod(method, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        try {
                            Intent intent = (Intent) param.args[index];
                            if (intent == null || !"android.intent.action.VIEW_DOWNLOADS".equals(intent.getAction())) return;
                            intent.setPackage(null);
                            param.args[index] = Intent.createChooser(intent, null);
                        } catch (Throwable t) {
                            logE(TAG, "android", "Error - " + Log.getStackTraceString(t));
                        }
                    }
                });
                break;
            }
        } catch (Throwable t) {
            logE(TAG, "android", "Failed to hook - " + Log.getStackTraceString(t));
        }
    }
}
