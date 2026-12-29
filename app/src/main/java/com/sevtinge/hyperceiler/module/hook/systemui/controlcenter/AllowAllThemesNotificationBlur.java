/*
  * This file is part of HyperCeiler.

  * HyperCeiler is free software: you can redistribute it and/or modify
  * it under the terms of the GNU Affero General Public License as
  * published by the Free Software Foundation, either version 3 of the
  * License.

  * This program is distributed in the hope that it will be useful,
  * but WITHOUT ANY WARRANTY; without even the implied warranty of
  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
  * GNU Affero General Public License for more details.

  * You should have received a copy of the GNU Affero General Public License
  * along with this program.  If not, see <https://www.gnu.org/licenses/>.

  * Copyright (C) 2023-2025 HyperCeiler Contributions
*/
package com.sevtinge.hyperceiler.module.hook.systemui.controlcenter;

import android.content.Context;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

public class AllowAllThemesNotificationBlur extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        // MIUI 14 fallback (restored from d32bbdf10)
        Class<?> themeChangedCls = findClassIfExists("com.android.systemui.statusbar.phone.ConfigurationControllerImpl$onMiuiThemeChanged$1");
        if (themeChangedCls != null && XposedHelpers.findConstructorExactIfExists(themeChangedCls, boolean.class, boolean.class) != null) {
            findAndHookConstructor(themeChangedCls, boolean.class, boolean.class, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.args[0] = true; // isDefaultLockScreenTheme
                    param.args[1] = true; // sDefaultSysUiTheme
                }
            });
        }

        Class<?> miuiThemeUtilsCls = findClassIfExists("com.miui.utils.MiuiThemeUtils", "com.miui.systemui.util.MiuiThemeUtils");

        Class<?> miuiConfigListenerCls = findClassIfExists("com.android.systemui.shade.MiuiNotificationPanelViewController$MiuiConfigurationListener");
        if (miuiConfigListenerCls != null && XposedHelpers.findMethodExactIfExists(miuiConfigListenerCls, "onMiBlurChanged", boolean.class) != null) {
            findAndHookMethod(miuiConfigListenerCls, "onMiBlurChanged", boolean.class, new MethodHook() {
                XC_MethodHook.Unhook isDefaultLockScreenThemeHook;

                @Override
                protected void before(MethodHookParam param) {
                    if (miuiThemeUtilsCls != null) {
                        XposedHelpers.setStaticBooleanField(miuiThemeUtilsCls, "sDefaultSysUiTheme", true);
                    }
                    if (findClassIfExists("com.miui.systemui.util.CommonUtil") != null) {
                        isDefaultLockScreenThemeHook = findAndHookMethodUseUnhook("com.miui.systemui.util.CommonUtil", lpparam.classLoader, "isDefaultLockScreenTheme", new MethodHook() {
                            @Override
                            protected void before(MethodHookParam param) {
                                param.setResult(true);
                            }
                        });
                    }
                }

                @Override
                protected void after(MethodHookParam param) {
                    if (isDefaultLockScreenThemeHook != null) isDefaultLockScreenThemeHook.unhook();
                    isDefaultLockScreenThemeHook = null;
                }
            });
        }

        Class<?> miBlurCompatCls = findClassIfExists("com.miui.systemui.util.MiBlurCompat");
        if (miBlurCompatCls != null && XposedHelpers.findMethodExactIfExists(miBlurCompatCls, "getBackgroundBlurOpened", Context.class) != null) {
            findAndHookMethod(miBlurCompatCls, "getBackgroundBlurOpened", Context.class, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(true);
                }
            });
        }

        Class<?> notificationUtilCls = findClassIfExists("com.android.systemui.statusbar.notification.NotificationUtil");
        if (notificationUtilCls != null && XposedHelpers.findMethodExactIfExists(notificationUtilCls, "isBackgroundBlurOpened", Context.class) != null) {
            findAndHookMethod(notificationUtilCls, "isBackgroundBlurOpened", Context.class, new MethodHook() {
                XC_MethodHook.Unhook isDefaultLockScreenThemeHook;

                @Override
                protected void before(MethodHookParam param) {
                    if (miuiThemeUtilsCls != null) {
                        XposedHelpers.setStaticBooleanField(miuiThemeUtilsCls, "sDefaultSysUiTheme", true);
                    }
                    if (findClassIfExists("com.miui.systemui.util.CommonUtil") != null) {
                        isDefaultLockScreenThemeHook = findAndHookMethodUseUnhook("com.miui.systemui.util.CommonUtil", lpparam.classLoader, "isDefaultLockScreenTheme", new MethodHook() {
                            @Override
                            protected void before(MethodHookParam param) {
                                param.setResult(true);
                            }
                        });
                    }
                }

                @Override
                protected void after(MethodHookParam param) {
                    if (isDefaultLockScreenThemeHook != null) isDefaultLockScreenThemeHook.unhook();
                    isDefaultLockScreenThemeHook = null;
                }
            });
        }
    }
}
