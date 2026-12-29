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
package com.sevtinge.hyperceiler.module.hook.gallery;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XC_MethodHook;

public class EnablePhotoMovie extends BaseHook {
    @Override
    public void init() {
        Class<?> apiHelper = findClassIfExists("com.miui.mediaeditor.api.MediaEditorApiHelper");
        if (apiHelper != null) {
            if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(apiHelper, "isPhotoMovieAvailable") != null) {
                findAndHookMethod(apiHelper, "isPhotoMovieAvailable", new BaseHook.MethodHook() {
                    @Override
                    protected void before(XC_MethodHook.MethodHookParam param) {
                        param.setResult(true);
                    }
                });
            }
            if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(apiHelper, "isDeviceSupportPhotoMovie") != null) {
                findAndHookMethod(apiHelper, "isDeviceSupportPhotoMovie", new BaseHook.MethodHook() {
                    @Override
                    protected void before(XC_MethodHook.MethodHookParam param) {
                        param.setResult(true);
                    }
                });
            }
        }
        Class<?> deviceFeature = findClassIfExists("com.miui.gallery.domain.DeviceFeature");
        if (deviceFeature != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(deviceFeature, "isDeviceSupportPhotoMovie") != null) {
            findAndHookMethod(deviceFeature, "isDeviceSupportPhotoMovie", new BaseHook.MethodHook() {
                @Override
                protected void before(XC_MethodHook.MethodHookParam param) {
                    param.setResult(true);
                }
            });
        }
    }
}
