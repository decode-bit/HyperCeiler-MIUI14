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
package com.sevtinge.hyperceiler.module.hook.securityadd;

import com.sevtinge.hyperceiler.module.base.BaseHook;
import com.sevtinge.hyperceiler.module.base.dexkit.DexKit;
import com.sevtinge.hyperceiler.module.base.dexkit.IDexKit;

import org.json.JSONObject;
import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.MethodData;
import org.luckypray.dexkit.result.base.BaseData;

import java.lang.reflect.Method;

public class DisableGameBoosterAds extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        Method method1 = DexKit.findMember("IsInternational", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) throws ReflectiveOperationException {
                MethodData methodData = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .usingStrings("is_international")
                                .returnType(String.class)
                        )).singleOrNull();
                if (methodData == null) {
                    methodData = bridge.findMethod(FindMethod.create()
                            .matcher(MethodMatcher.create()
                                    .usingStrings("is_international")
                            )).singleOrNull();
                }
                return methodData;
            }
        });
        if (method1 != null && method1.getReturnType() == String.class) {
            hookMethod(method1, new MethodHook() {
                @Override
                protected void after(MethodHookParam param) {
                    Object result = param.getResult();
                    if (result instanceof String jsonStr) {
                        try {
                            JSONObject json = new JSONObject(jsonStr);
                            if (json.has("is_international")) {
                                json.put("is_international", true);
                                param.setResult(json.toString());
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            });
        } else {
            logW(TAG, lpparam.packageName, "IsInternational String method not found: " + method1);
        }

        Method method2 = DexKit.findMember("XunyouGuideSwitch", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) throws ReflectiveOperationException {
                MethodData methodData = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .usingStrings("gt_xunyou_net_privacy_alter_not_show", "gamebooster_free_send_netbooster_open_nomore")
                                .returnType(boolean.class)
                        )).singleOrNull();
                if (methodData == null) {
                    methodData = bridge.findMethod(FindMethod.create()
                            .matcher(MethodMatcher.create()
                                    .usingStrings("gt_xunyou_net_privacy_alter_not_show")
                                    .returnType(boolean.class)
                            )).singleOrNull();
                }
                return methodData;
            }
        });
        if (method2 != null) {
            hookMethod(method2, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(true);
                }
            });
        } else {
            logW(TAG, lpparam.packageName, "Xunyou guide dialog boolean method not found");
        }
    }
}
