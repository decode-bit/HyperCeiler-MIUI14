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
package com.sevtinge.hyperceiler.module.hook.securitycenter.battery

import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.sevtinge.hyperceiler.module.base.BaseHook
import com.sevtinge.hyperceiler.module.base.dexkit.DexKit
import java.lang.reflect.Method
import java.lang.reflect.Modifier

object BatterySaverLockFps : BaseHook() {
    private val lockFpsMethod by lazy<Method?> {
        DexKit.findMember("BatterySaverLockFps") { bridge ->
            bridge.findMethod {
                matcher {
                    declaredClass {
                        usingStrings("LowFpsPowerMode", "user_refresh_rate", "miui_refresh_rate")
                    }
                    usingStrings("user_refresh_rate", "miui_refresh_rate")
                    modifiers = Modifier.PRIVATE
                    returnType = "void"
                    paramCount = 2
                    paramTypes("android.content.Context", "int")
                }
            }.singleOrNull()
        }
    }

    override fun init() {
        runCatching {
            lockFpsMethod?.createHook {
                returnConstant(null)
            }
        }.onFailure {
            logW(TAG, lpparam.packageName, "BatterySaverLockFps failed: ${it.message}")
        }
    }
}
