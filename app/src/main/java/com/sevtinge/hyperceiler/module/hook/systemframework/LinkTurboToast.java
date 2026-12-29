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

public class LinkTurboToast extends BaseHook {
    @Override
    public void init() {
        Class<?> cls = findClassIfExists("com.xiaomi.NetworkBoost.slaservice.SLAToast");
        if (cls != null) {
            findAndHookMethod(cls,
                "setLinkTurboStatus", boolean.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.args[0] = false;
                    }
                }
            );
            return;
        }

        if ("android".equals(lpparam.packageName)) {
            Class<?> nmsCls = findClassIfExists("com.android.server.notification.NotificationManagerService");
            if (nmsCls == null) {
                logW(TAG, lpparam.packageName, "Neither SLAToast nor NotificationManagerService found");
                return;
            }
            hookAllMethods(nmsCls, "tryShowToast", new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    if (param.args == null || param.args.length == 0 || param.args[0] == null) {
                        return;
                    }
                    Object pkg = XposedHelpers.getObjectField(param.args[0], "pkg");
                    if ("com.xiaomi.NetworkBoost".equals(pkg)) {
                        param.setResult(false);
                    }
                }
            });
            logI(TAG, lpparam.packageName, "SLAToast not in android classpath; hooked NotificationManagerService.tryShowToast for com.xiaomi.NetworkBoost");
            return;
        }

        logW(TAG, lpparam.packageName, "SLAToast not found in " + lpparam.packageName);
    }
}
