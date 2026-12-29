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

package com.sevtinge.hyperceiler.module.hook.powerkeeper;

import android.content.Context;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.lang.reflect.Field;
import java.util.List;

import de.robv.android.xposed.XposedHelpers;

public class GmsDozeFix extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        Class<?> gmsObserver = findClassIfExists("com.miui.powerkeeper.utils.GmsObserver");
        if (gmsObserver != null) {
            findAndHookMethod(gmsObserver, "isGmsControlEnabled", new MethodHook() {
                @Override
                protected void after(MethodHookParam param) {
                    param.setResult(false);
                }
            });
        }

        // from https://github.com/kooritea/fcmfix/blob/master/app/src/main/java/com/kooritea/fcmfix/xposed/PowerkeeperFix.java
        Class<?> MilletConfig = XposedHelpers.findClassIfExists("com.miui.powerkeeper.millet.MilletConfig", lpparam.classLoader);
        if (MilletConfig != null) {
            try {
                XposedHelpers.setStaticBooleanField(MilletConfig, "isGlobal", true);
            } catch (Throwable t) {
                logW(TAG, lpparam.packageName, "Failed to set MilletConfig.isGlobal: " + t);
            }
        }

        Class<?> Misc = XposedHelpers.findClassIfExists("com.miui.powerkeeper.provider.SimpleSettings$Misc", lpparam.classLoader);
        if (Misc != null) {
            MethodHook gmsControlHook = new MethodHook() {
                @Override
                protected void after(MethodHookParam methodHookParam) {
                    if ("gms_control".equals(methodHookParam.args[1])) {
                        methodHookParam.setResult(false);
                    }
                }
            };
            if (XposedHelpers.findMethodExactIfExists(Misc, "getBoolean", Context.class, String.class, boolean.class) != null) {
                findAndHookMethod(Misc, "getBoolean", Context.class, String.class, boolean.class, gmsControlHook);
            }
            if (XposedHelpers.findMethodExactIfExists(Misc, "getBooleanForUser", Context.class, String.class, boolean.class, int.class) != null) {
                findAndHookMethod(Misc, "getBooleanForUser", Context.class, String.class, boolean.class, int.class, gmsControlHook);
            }
        } else {
            logW(TAG, lpparam.packageName, "SimpleSettings$Misc not found");
        }

        Class<?> MilletPolicy = XposedHelpers.findClassIfExists("com.miui.powerkeeper.millet.MilletPolicy", lpparam.classLoader);
        if (MilletPolicy != null) {
            boolean hasSystemBlackList = false;
            boolean hasWhiteApps = false;
            boolean hasDataWhiteList = false;
            for (Field field : MilletPolicy.getDeclaredFields()) {
                if (field.getName().equals("mSystemBlackList")) {
                    hasSystemBlackList = true;
                } else if (field.getName().equals("whiteApps")) {
                    hasWhiteApps = true;
                } else if (field.getName().equals("mDataWhiteList")) {
                    hasDataWhiteList = true;
                }
            }
            final boolean fSystemBlackList = hasSystemBlackList;
            final boolean fWhiteApps = hasWhiteApps;
            final boolean fDataWhiteList = hasDataWhiteList;

            MethodHook methodHook = new MethodHook() {
                @Override
                @SuppressWarnings("unchecked")
                protected void before(MethodHook.MethodHookParam methodHookParam) {
                    if (fSystemBlackList) {
                        List<String> blackList = (List<String>) XposedHelpers.getObjectField(methodHookParam.thisObject, "mSystemBlackList");
                        if (blackList != null) {
                            blackList.remove("com.google.android.gms");
                        }
                    }
                    if (fWhiteApps) {
                        List<String> whiteAppList = (List<String>) XposedHelpers.getObjectField(methodHookParam.thisObject, "whiteApps");
                        if (whiteAppList != null) {
                            whiteAppList.remove("com.google.android.gms");
                            whiteAppList.remove("com.google.android.ext.services");
                        }
                    }
                    if (fDataWhiteList) {
                        List<String> dataWhiteList = (List<String>) XposedHelpers.getObjectField(methodHookParam.thisObject, "mDataWhiteList");
                        if (dataWhiteList != null && !dataWhiteList.contains("com.google.android.gms")) {
                            dataWhiteList.add("com.google.android.gms");
                        }
                    }
                }
            };
            XposedHelpers.findAndHookConstructor(MilletPolicy, Context.class, methodHook);
        }
    }
}
