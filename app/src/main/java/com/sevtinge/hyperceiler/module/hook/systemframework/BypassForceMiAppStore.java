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
import android.net.Uri;
import android.util.Log;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

public class BypassForceMiAppStore extends BaseHook {
    @Override
    public void init() {
        try {
            Class<?> cls = XposedHelpers.findClass(
                    "com.android.server.wm.ActivityTaskManagerService", lpparam.classLoader);
            for (Method method : cls.getDeclaredMethods()) {
                if (!"startActivity".equals(method.getName()) || !Modifier.isPublic(method.getModifiers())) continue;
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
                            if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return;
                            Uri data = intent.getData();
                            if (data == null) return;
                            String uriStr = data.toString();
                            boolean useBypass = mPrefsMap.getBoolean("system_framework_bypass_force_mi_appstore");
                            boolean useDetailMini = mPrefsMap.getBoolean("system_framework_market_use_detailmini");
                            if (useBypass) {
                                uriStr = uriStr.replaceFirst("^mimarket://", "market://");
                            }
                            if (useDetailMini) {
                                uriStr = uriStr.replaceFirst("(?<=market://)(details)(?!/detailmini)", "details/detailmini");
                            }
                            Uri updated = Uri.parse(uriStr);
                            intent.setData(updated);
                            if (useBypass && "market".equals(updated.getScheme())
                                    && ("details".equals(updated.getHost()) || "details/detailmini".equals(updated.getHost()))
                                    && updated.getQueryParameter("id") != null) {
                                intent.setPackage(null);
                                intent.removeFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                                param.args[index] = Intent.createChooser(intent, null);
                            }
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
