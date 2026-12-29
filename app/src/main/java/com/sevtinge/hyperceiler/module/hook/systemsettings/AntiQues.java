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
package com.sevtinge.hyperceiler.module.hook.systemsettings;

import static de.robv.android.xposed.XposedHelpers.getStaticBooleanField;
import static de.robv.android.xposed.XposedHelpers.setStaticBooleanField;

import android.content.Context;

import com.sevtinge.hyperceiler.module.base.BaseHook;

public class AntiQues extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        Class<?> miuiBuild = findClassIfExists("miui.os.Build");
        MethodHook intlGuardHook = new MethodHook() {
            @Override
            protected void before(MethodHookParam param) {
                if (miuiBuild == null) return;
                boolean originalValue = getStaticBooleanField(miuiBuild, "IS_INTERNATIONAL_BUILD");
                setStaticBooleanField(miuiBuild, "IS_INTERNATIONAL_BUILD", true);
                param.setObjectExtra("originalValue", originalValue);
            }

            @Override
            protected void after(MethodHookParam param) {
                if (miuiBuild == null) return;
                Object orig = param.getObjectExtra("originalValue");
                if (orig instanceof Boolean) {
                    setStaticBooleanField(miuiBuild, "IS_INTERNATIONAL_BUILD", (boolean) orig);
                }
            }
        };

        Class<?> devNameFrag = findClassIfExists("com.android.settings.MiuiDeviceNameEditFragment");
        if (devNameFrag != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(devNameFrag, "onSave") != null) {
            findAndHookMethod(devNameFrag, "onSave", intlGuardHook);
        }
        Class<?> editTetherFrag = findClassIfExists("com.android.settings.wifi.EditTetherFragment");
        if (editTetherFrag != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(editTetherFrag, "onSave") != null) {
            findAndHookMethod(editTetherFrag, "onSave", intlGuardHook);
        }
        Class<?> checkMgr = findClassIfExists("com.android.settings.DeviceNameCheckManager");
        if (checkMgr != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(
                checkMgr, "getDeviceNameCheckResult", Context.class, String.class, int.class, "com.android.settings.DeviceNameCheckManager$GetResultSuccessCallback") != null) {
            findAndHookMethod(checkMgr, "getDeviceNameCheckResult", Context.class, String.class, int.class, "com.android.settings.DeviceNameCheckManager$GetResultSuccessCallback", intlGuardHook);
        }
        Class<?> btUtils = findClassIfExists("com.android.settings.bluetooth.MiuiBTUtils");
        if (btUtils != null) {
            if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(btUtils, "isSupportNameComplianceCheck", Context.class) != null) {
                findAndHookMethod(btUtils, "isSupportNameComplianceCheck", Context.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.setResult(false);
                    }
                });
            }
            if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(btUtils, "isInternationalBuild") != null) {
                findAndHookMethod(btUtils, "isInternationalBuild", new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.setResult(true);
                    }
                });
            }
        }
    }
}
