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

package com.sevtinge.hyperceiler.module.hook.systemsettings;

import static com.sevtinge.hyperceiler.module.base.tool.OtherTool.getModuleRes;
import static com.sevtinge.hyperceiler.utils.devicesdk.SystemSDKKt.isMoreAndroidVersion;
import static de.robv.android.xposed.XposedHelpers.callMethod;
import static de.robv.android.xposed.XposedHelpers.findFieldIfExists;
import static de.robv.android.xposed.XposedHelpers.findMethodExactIfExists;
import static de.robv.android.xposed.XposedHelpers.setStaticObjectField;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.util.List;

public class MoreVpnTypes extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        findAndHookMethod("com.android.internal.net.VpnProfile", "isLegacyType", int.class, new MethodHook() {
            @Override
            protected void before(MethodHookParam param) throws Throwable {
                param.setResult(true);
            }
        });
        if (isMoreAndroidVersion(35)) {
            Class<?> editFragment = findClassIfExists("com.android.settings.vpn2.MiuiVpnEditFragment");
            Class<?> configDialog = findClassIfExists("com.android.settings.vpn2.ConfigDialog");
            Class<?> miuiSpinner = findClassIfExists("miuix.appcompat.widget.Spinner");
            if (editFragment != null && findFieldIfExists(editFragment, "VPN_TYPES") != null) {
                setStaticObjectField(editFragment, "VPN_TYPES", List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
            }
            if (configDialog != null && findFieldIfExists(configDialog, "VPN_TYPES") != null) {
                setStaticObjectField(configDialog, "VPN_TYPES", List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
            }
            if (canHookTypeSpinner(editFragment, miuiSpinner) || canHookTypeSpinner(configDialog, Spinner.class)) {
                hookTypeSpinner(editFragment, miuiSpinner, true);
                hookTypeSpinner(configDialog, Spinner.class, false);
            } else {
                mResHook.setResReplacement("com.android.settings", "array", "vpn_types", R.array.hook_system_settings_vpn_types);
            }
        }
    }

    private boolean canHookTypeSpinner(Class<?> clazz, Class<?> spinnerClass) {
        return clazz != null && spinnerClass != null
                && findMethodExactIfExists(clazz, "setTypesByFeature", spinnerClass) != null;
    }

    private void hookTypeSpinner(Class<?> clazz, Class<?> spinnerClass, boolean useMiuiLayout) {
        if (!canHookTypeSpinner(clazz, spinnerClass)) return;
        findAndHookMethod(clazz, "setTypesByFeature", spinnerClass, new MethodHook() {
            @Override
            protected void after(MethodHookParam param) throws Throwable {
                if (!(param.args[0] instanceof Spinner spinner)) return;
                Context context = (Context) callMethod(param.thisObject, "getContext");
                if (context == null) return;
                String[] vpnTypes = getModuleRes(context).getStringArray(R.array.hook_system_settings_vpn_types);
                ArrayAdapter<String> adapter;
                if (useMiuiLayout) {
                    int itemLayout = context.getResources().getIdentifier(
                            "miuix_appcompat_simple_spinner_layout_integrated", "layout", "com.android.settings");
                    int dropDownLayout = context.getResources().getIdentifier(
                            "miuix_appcompat_simple_spinner_dropdown_item", "layout", "com.android.settings");
                    if (itemLayout == 0 || dropDownLayout == 0) {
                        itemLayout = android.R.layout.simple_spinner_item;
                        dropDownLayout = android.R.layout.simple_spinner_dropdown_item;
                    }
                    adapter = new ArrayAdapter<>(context, itemLayout, android.R.id.text1, vpnTypes);
                    adapter.setDropDownViewResource(dropDownLayout);
                } else {
                    adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, vpnTypes);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                }
                spinner.setAdapter(adapter);
            }
        });
    }
}
