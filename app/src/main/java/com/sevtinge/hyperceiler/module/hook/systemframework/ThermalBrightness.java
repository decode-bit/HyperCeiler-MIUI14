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
package com.sevtinge.hyperceiler.module.hook.systemframework;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XposedHelpers;

public class ThermalBrightness extends BaseHook {
    public final String displayPowerControllerImpl = "com.android.server.display.DisplayPowerControllerImpl";
    public final String automaticBrightnessControllerImpl = "com.android.server.display.AutomaticBrightnessControllerImpl";
    public final String thermalBrightnessController = "com.android.server.display.ThermalBrightnessController";
    public final String temperatureController = "com.android.server.display.TemperatureController";

    @Override
    public void init() {
        Class<?> dpcCls = findClassIfExists(displayPowerControllerImpl);
        if (dpcCls != null) {
            findAndHookConstructor(dpcCls,
                    new MethodHook() {
                        @Override
                        protected void after(MethodHookParam param) {
                            setDeclaredField(param, "SUPPORT_TEMEPERATURE_CONTROL", false);
                            setDeclaredField(param, "mThermalBrightnessControlAvailable", false);
                            setDeclaredField(param, "mApplyThermalBrightnessRate", false);
                        }
                    }
            );
            if (XposedHelpers.findMethodExactIfExists(dpcCls, "adjustBrightnessByTemperature", float.class) != null) {
                findAndHookMethod(dpcCls, "adjustBrightnessByTemperature", float.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.setResult(param.args[0]);
                    }
                });
            }
            if (XposedHelpers.findMethodExactIfExists(dpcCls, "updateThermalBrightness", float.class) != null) {
                findAndHookMethod(dpcCls, "updateThermalBrightness", float.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.setResult(null);
                    }
                });
            }
        } else {
            logW(TAG, "android", "Class not found: " + displayPowerControllerImpl);
        }

        Class<?> abcCls = findClassIfExists(automaticBrightnessControllerImpl);
        if (abcCls != null) {
            findAndHookConstructor(abcCls,
                    new MethodHook() {
                        @Override
                        protected void after(MethodHookParam param) {
                            setDeclaredField(param, "SUPPORT_TEMEPERATURE_CONTROL", false);
                        }
                    }
            );
        } else {
            logW(TAG, "android", "Class not found: " + automaticBrightnessControllerImpl);
        }

        Class<?> tempCls = findClassIfExists(temperatureController);
        if (tempCls != null && XposedHelpers.findMethodExactIfExists(tempCls, "updateTemperature") != null) {
            findAndHookMethod(tempCls, "updateTemperature", new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(null);
                }
            });
        }

        Class<?> tbcCls = findClassIfExists(thermalBrightnessController);
        if (tbcCls != null && XposedHelpers.findMethodExactIfExists(tbcCls, "updateThermalBrightnessIfNeeded") != null) {
            findAndHookMethod(tbcCls, "updateThermalBrightnessIfNeeded", new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(false);
                }
            });
        }
    }
}
