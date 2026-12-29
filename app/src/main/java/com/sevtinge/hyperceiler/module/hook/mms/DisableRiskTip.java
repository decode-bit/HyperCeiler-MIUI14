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

package com.sevtinge.hyperceiler.module.hook.mms;

import static de.robv.android.xposed.XposedHelpers.getObjectField;
import static de.robv.android.xposed.XposedHelpers.setObjectField;

import com.sevtinge.hyperceiler.module.base.BaseHook;
import com.sevtinge.hyperceiler.module.base.dexkit.DexKit;
import com.sevtinge.hyperceiler.module.base.dexkit.IDexKit;

import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.MethodData;
import org.luckypray.dexkit.result.base.BaseData;

import java.lang.reflect.Method;

public class DisableRiskTip extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        Method method1 = DexKit.findMember("Method1", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) throws ReflectiveOperationException {
                MethodData methodData = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .usingStrings("fillSmartContactByB2c: old smart contact is not null")
                        )).singleOrNull();
                return methodData;
            }
        });
        Method method2 = DexKit.findMember("Method2V2", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) throws ReflectiveOperationException {
                var list = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .usingStrings("11", "460", "12", "")
                                .returnType(void.class)
                                .paramCount(2)
                        ));
                for (MethodData md : list) {
                    var params = md.getParamTypes();
                    if (params.size() == 2 && "com.miui.smsextra.sdk.SmartContact".equals(params.get(0).getName())) {
                        return md;
                    }
                }
                return null;
            }
        });
        Class<?> smartContactCls = findClassIfExists("com.miui.smsextra.sdk.SmartContact");
        if (smartContactCls != null) {
            findAndHookMethod(smartContactCls, "isRiskyNumber", new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(false);
                }
            });
        }
        MethodHook riskTypeHook = new MethodHook() {
            @Override
            protected void after(MethodHookParam param) {
                if (param.args == null || param.args.length == 0 || param.args[0] == null) {
                    return;
                }
                Object riskType = getObjectField(param.args[0], "mRiskType");
                if ("11".equals(riskType) && mPrefsMap.getBoolean("mms_disable_overseas_risk_tip")) {
                    setObjectField(param.args[0], "mRiskType", "");
                } else if ("12".equals(riskType) && mPrefsMap.getBoolean("mms_disable_fraud_risk_tip")) {
                    setObjectField(param.args[0], "mRiskType", "");
                }
            }
        };
        if (method1 != null) {
            hookMethod(method1, riskTypeHook);
        } else {
            logW(TAG, lpparam.packageName, "fillSmartContactByB2c method not found");
        }
        if (method2 != null) {
            hookMethod(method2, riskTypeHook);
        } else {
            logW(TAG, lpparam.packageName, "SmartContact riskType setter method not found");
        }
    }
}
