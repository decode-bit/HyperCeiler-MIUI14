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
package com.sevtinge.hyperceiler.module.hook.nfc

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createAfterHook
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createBeforeHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.BaseHook

class AllowInformationScreen : BaseHook() {
    companion object {
        private const val SCREEN_STATE_OFF_UNLOCKED = 1
        private const val SCREEN_STATE_OFF_LOCKED = 2
        private const val SCREEN_STATE_ON_LOCKED = 4
        private const val SCREEN_STATE_ON_UNLOCKED = 8
    }

    private fun shouldRewriteScreenState(state: Int): Boolean {
        return state == SCREEN_STATE_OFF_UNLOCKED ||
            state == SCREEN_STATE_OFF_LOCKED ||
            state == SCREEN_STATE_ON_LOCKED
    }

    override fun init() {
        findClassIfExists("com.android.nfc.ScreenStateHelper")?.let { helperCls ->
            helperCls.methodFinder().filterByName("checkScreenState")
                .filter { returnType == Int::class.javaPrimitiveType }
                .forEach { method ->
                    method.createAfterHook { param ->
                        val state = param.result as? Int ?: return@createAfterHook
                        if (shouldRewriteScreenState(state)) {
                            param.result = SCREEN_STATE_ON_UNLOCKED
                        }
                    }
                }
        }
        loadClassOrNull("com.android.nfc.NfcService")?.methodFinder()
            ?.filterByName("sendMessage")?.firstOrNull()?.createBeforeHook {
                if (it.args.size > 1 && (it.args[1] == SCREEN_STATE_OFF_LOCKED || it.args[1] == SCREEN_STATE_ON_LOCKED)) {
                    it.args[1] = SCREEN_STATE_ON_UNLOCKED
                }
            }
    }
}
