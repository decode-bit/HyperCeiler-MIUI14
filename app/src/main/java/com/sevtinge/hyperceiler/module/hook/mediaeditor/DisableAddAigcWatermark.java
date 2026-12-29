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
package com.sevtinge.hyperceiler.module.hook.mediaeditor;

import com.sevtinge.hyperceiler.module.base.BaseHook;
import com.sevtinge.hyperceiler.module.base.dexkit.DexKit;
import com.sevtinge.hyperceiler.module.base.dexkit.IDexKit;

import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.base.BaseData;

import java.lang.reflect.Method;

public class DisableAddAigcWatermark extends BaseHook {
    @Override
    public void init() {
        Method method = DexKit.findMember("AIGCWaterMarkUtils", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) {
                return bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .usingStrings("AIGCWaterMarkUtils")
                        )).singleOrNull();
            }
        });
        if (method == null) {
            logW(TAG, lpparam.packageName, "AIGCWaterMarkUtils method not found");
            return;
        }
        hookMethod(method, new MethodHook() {
            @Override
            protected void before(MethodHookParam param) {
                param.setResult(null);
            }
        });
    }
}
