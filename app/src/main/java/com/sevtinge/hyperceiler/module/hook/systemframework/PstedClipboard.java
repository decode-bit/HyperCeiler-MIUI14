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

import android.util.ArraySet;

import com.sevtinge.hyperceiler.module.base.BaseHook;

public class PstedClipboard extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        Class<?> cls = findClassIfExists("com.android.server.clipboard.ClipboardService");
        if (cls == null) {
            logW(TAG, lpparam.packageName, "ClipboardService not found");
            return;
        }
        int count = 0;
        for (java.lang.reflect.Method m : cls.getDeclaredMethods()) {
            if (m.getName().startsWith("lambda$showAccessNotificationLocked$")) {
                hookMethod(m, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        param.setResult(null);
                    }
                });
                count++;
            }
        }
        if (count == 0) {
            logW(TAG, lpparam.packageName, "lambda$showAccessNotificationLocked$* not found in ClipboardService");
        }
    }
}
