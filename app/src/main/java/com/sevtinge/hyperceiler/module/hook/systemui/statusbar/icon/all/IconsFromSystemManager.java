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
package com.sevtinge.hyperceiler.module.hook.systemui.statusbar.icon.all;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XposedHelpers;

public class IconsFromSystemManager extends BaseHook {

    @Override
    public void init() {
        Class<?> statusBarIconControllerImpl = findClassIfExists(
                "com.android.systemui.statusbar.phone.ui.StatusBarIconControllerImpl",
                "com.android.systemui.statusbar.phone.StatusBarIconControllerImpl"
        );
        if (statusBarIconControllerImpl == null) {
            logW(TAG, lpparam.packageName, "StatusBarIconControllerImpl not found");
            return;
        }

        Class<?> statusBarIconCls = findClassIfExists("com.android.internal.statusbar.StatusBarIcon");
        boolean successHooked = false;
        if (statusBarIconCls != null) {
            successHooked = findAndHookMethodSilently(statusBarIconControllerImpl,
                "setIcon",
                String.class, statusBarIconCls,
                new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        String slotName = (String) param.args[0];
                        if (checkSlot(slotName)) {
                            XposedHelpers.setObjectField(param.args[1], "visible", false);
                        }
                    }
                }
            );
        }

        if (!successHooked) {
            Class<?> statusBarIconHolderCls = findClassIfExists("com.android.systemui.statusbar.phone.StatusBarIconHolder");
            if (statusBarIconHolderCls == null) {
                logW(TAG, lpparam.packageName, "Neither StatusBarIcon nor StatusBarIconHolder found for setIcon");
                return;
            }
            findAndHookMethod(statusBarIconControllerImpl,
                "setIcon",
                String.class, statusBarIconHolderCls,
                new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        String slotName = (String) param.args[0];
                        if (checkSlot(slotName)) {
                            Object statusBarIconInstance = XposedHelpers.getObjectField(param.args[1], "mIcon");
                            XposedHelpers.setObjectField(statusBarIconInstance, "visible", false);
                        }
                    }
                });
        }

    }

    public boolean checkSlot(String slotName) {
        switch (slotName) {
            case "stealth" -> {
                return mPrefsMap.getBoolean("system_ui_status_bar_hide_icon_stealth");
            }
            case "mute" -> {
                return mPrefsMap.getBoolean("system_ui_status_bar_hide_icon_mute");
            }
            case "speakerphone" -> {
                return mPrefsMap.getBoolean("system_ui_status_bar_hide_icon_speakerphone");
            }
            case "call_record" -> {
                return mPrefsMap.getBoolean("system_ui_status_bar_hide_icon_call_record");
            }
            default -> {
                return false;
            }
        }
    }
}
