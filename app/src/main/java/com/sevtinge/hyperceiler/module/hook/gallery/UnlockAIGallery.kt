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
package com.sevtinge.hyperceiler.module.hook.gallery

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClass
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.*

object UnlockAIGallery : BaseHook() {
    override fun init() {
        // by 聖小熊
        val utilClass = findClassIfExists("com.miui.gallery.ai.utils.AiGalleryUtil\$Companion")
        val widgetClass = findClassIfExists("com.miui.gallery.ai.widget.AiEntranceView")
        if (utilClass == null && widgetClass == null) {
            logW(TAG, lpparam.packageName, "AI Gallery classes not found in current Gallery version")
            return
        }
        utilClass?.methodFinder()
            ?.filterByName("hasUseAccess")
            ?.firstOrNull()?.createHook {
                returnConstant(true)
            }

        widgetClass?.methodFinder()
            ?.filterByName("setVisibility")
            ?.firstOrNull()?.createHook {
                returnConstant(null)
            }
    }
}