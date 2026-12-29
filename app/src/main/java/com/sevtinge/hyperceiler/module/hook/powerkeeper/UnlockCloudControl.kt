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
 * Copyright (C) 2023-2026 HyperCeiler Contributions
 */
package com.sevtinge.hyperceiler.module.hook.powerkeeper

import android.content.Context
import android.content.Intent
import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.BaseHook
import java.lang.reflect.Field

object UnlockCloudControl : BaseHook() {
    override fun init() {
        val receiverClass = loadClassOrNull("com.miui.powerkeeper.cloudcontrol.CloudUpdateReceiver") ?: return
        val miuiBuildClass = loadClassOrNull("miui.os.Build") ?: return
        val stableField: Field = runCatching {
            miuiBuildClass.getDeclaredField("IS_STABLE_VERSION").apply { isAccessible = true }
        }.getOrNull() ?: return

        val onReceiveMethod = receiverClass.methodFinder()
            .filterByName("onReceive")
            .filterByParamTypes(Context::class.java, Intent::class.java)
            .firstOrNull() ?: return

        val savedStable = ThreadLocal<Boolean?>()
        onReceiveMethod.createHook {
            before {
                runCatching {
                    if (stableField.getBoolean(null)) {
                        stableField.setBoolean(null, false)
                        savedStable.set(true)
                    }
                }.onFailure {
                    logW(TAG, lpparam.packageName, "Failed to override IS_STABLE_VERSION: ${it.message}")
                }
            }
            after {
                if (savedStable.get() == true) {
                    savedStable.remove()
                    runCatching {
                        stableField.setBoolean(null, true)
                    }.onFailure {
                        logW(TAG, lpparam.packageName, "Failed to restore IS_STABLE_VERSION: ${it.message}")
                    }
                }
            }
        }
    }
}
