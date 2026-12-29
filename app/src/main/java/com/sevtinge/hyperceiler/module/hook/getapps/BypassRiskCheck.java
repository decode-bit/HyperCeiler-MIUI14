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

package com.sevtinge.hyperceiler.module.hook.getapps;

import static com.sevtinge.hyperceiler.module.base.tool.AppsTool.getPackageVersionCode;
import static de.robv.android.xposed.XposedHelpers.getStaticObjectField;
import static de.robv.android.xposed.XposedHelpers.setObjectField;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.util.ArrayList;

public class BypassRiskCheck extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        boolean isNew = getPackageVersionCode(lpparam) >= 40005740;
        Class<?> totalResultClass = findClassIfExists("com.xiaomi.market.common.component.componentbeans.TotalResult");
        Class<?> riskViewClass = findClassIfExists("com.xiaomi.market.business_ui.main.mine.app_security.check_page.risk_app.AppSecurityRiskAppView");
        Class<?> checkManagerClass = findClassIfExists("com.xiaomi.market.business_ui.main.mine.app_security.AppSecurityCheckManager");
        int hookedCount = 0;

        if (isNew) {
            if (riskViewClass != null) {
                findAndHookMethod(riskViewClass, "updateResultStatus", int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.args[0] = 0;
                    }
                });
                hookedCount++;
            }
            Class<?> rulesCompanion = findClassIfExists("com.xiaomi.market.common.component.componentbeans.AppSecurityCheckRules$Companion");
            if (rulesCompanion != null && totalResultClass != null) {
                findAndHookMethod(rulesCompanion, "getTotalResult", "com.xiaomi.market.common.component.componentbeans.AppSecurityCheckRules", int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.setResult(getStaticObjectField(totalResultClass, "TOTAL_EXCELLENT"));
                    }
                });
                hookedCount++;
            }
            if (checkManagerClass != null) {
                findAndHookMethod(checkManagerClass, "getRiskResultTxtByMine", int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.args[1] = 0;
                    }
                });
                hookedCount++;
            }
        } else {
            Class<?> unknownAppResult = findClassIfExists("com.xiaomi.market.common.component.componentbeans.UnknownAppResult");
            if (unknownAppResult != null) {
                findAndHookMethod(unknownAppResult, "isExcellent", new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.setResult(true);
                    }
                });
                hookedCount++;
            }
            Class<?> riskAppResult = findClassIfExists("com.xiaomi.market.common.component.componentbeans.RiskAppResult");
            if (riskAppResult != null) {
                findAndHookMethod(riskAppResult, "isExcellent", new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.setResult(true);
                    }
                });
                hookedCount++;
            }
            Class<?> unknownViewClass = findClassIfExists("com.xiaomi.market.business_ui.main.mine.app_security.check_page.unknown_app.AppSecurityUnknownAppView");
            if (unknownViewClass != null) {
                findAndHookMethod(unknownViewClass, "setListOpenImageStatus", new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        setObjectField(param.thisObject, "unknownModelList", new ArrayList<>());
                    }
                });
                hookedCount++;
            }
            Class<?> rulesCompanion = findClassIfExists("com.xiaomi.market.common.component.componentbeans.AppSecurityCheckRules$Companion");
            if (rulesCompanion != null && totalResultClass != null) {
                findAndHookMethod(rulesCompanion, "getTotalResult", "com.xiaomi.market.common.component.componentbeans.AppSecurityCheckRules", "com.xiaomi.market.common.component.componentbeans.GuardResult", "com.xiaomi.market.common.component.componentbeans.RiskAppResult", "com.xiaomi.market.common.component.componentbeans.UnknownAppResult", new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) throws Throwable {
                        param.setResult(getStaticObjectField(totalResultClass, "TOTAL_EXCELLENT"));
                    }
                });
                hookedCount++;
            }
        }
        if (riskViewClass != null) {
            findAndHookMethod(riskViewClass, "setListOpenImageStatus", new MethodHook() {
                @Override
                protected void before(MethodHookParam param) throws Throwable {
                    setObjectField(param.thisObject, "riskModelList", new ArrayList<>());
                }
            });
            hookedCount++;
        }
        if (checkManagerClass != null && totalResultClass != null) {
            findAndHookMethod(checkManagerClass, "getSecurityResultTxtByPage", "com.xiaomi.market.common.component.componentbeans.TotalResult", int.class, int.class, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) throws Throwable {
                    param.args[0] = getStaticObjectField(totalResultClass, "TOTAL_EXCELLENT");
                    param.args[2] = 0;
                }
            });
            hookedCount++;
        }
        if (hookedCount == 0) {
            logW(TAG, lpparam.packageName, "app_security check classes not found in current GetApps version (" + getPackageVersionCode(lpparam) + ")");
        }
    }
}
