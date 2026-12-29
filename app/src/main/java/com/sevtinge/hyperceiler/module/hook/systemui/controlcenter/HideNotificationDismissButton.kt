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
package com.sevtinge.hyperceiler.module.hook.systemui.controlcenter

import android.view.View
import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.BaseHook
import com.sevtinge.hyperceiler.utils.getObjectFieldOrNullAs
import com.sevtinge.hyperceiler.utils.setBooleanField

/** Hides the clear-all notifications button in the notification shade (MIUI 14 + HyperOS). */
object HideNotificationDismissButton : BaseHook() {
    override fun init() {
        // HyperOS controller path
        val controllerClass = loadClassOrNull("com.android.systemui.shade.NotificationDismissViewController")
        if (controllerClass != null) {
            listOf("onInit", "updateShow", "performAnimComplete").forEach { name ->
                controllerClass.methodFinder().filterByName(name).firstOrNull()?.createHook {
                    after { suppressDismissView(it.thisObject) }
                }
            }
            val appearance = controllerClass.methodFinder().filterByName("updateAppearance\$1").firstOrNull()
                ?: controllerClass.methodFinder().filterByName("updateAppearance").firstOrNull()
            appearance?.createHook {
                before { suppressDismissView(it.thisObject) }
            }
            return
        }

        // MIUI 14 DismissView path
        val dismissViewClass = loadClassOrNull("com.android.systemui.statusbar.views.DismissView") ?: return
        dismissViewClass.methodFinder().filterByName("onAttachedToWindow").firstOrNull()?.createHook {
            after { hideView(it.thisObject as? View) }
        }
        View::class.java.methodFinder().filterByName("setVisibility").firstOrNull()?.createHook {
            before { param ->
                val v = param.thisObject
                if (dismissViewClass.isInstance(v) && param.args.isNotEmpty() && param.args[0] == View.VISIBLE) {
                    param.args[0] = View.GONE
                    (v as? View)?.let {
                        it.alpha = 0f
                        it.isClickable = false
                    }
                }
            }
        }
    }

    private fun suppressDismissView(controller: Any) {
        runCatching { controller.setBooleanField("show", false) }
        hideView(controller.getObjectFieldOrNullAs<View>("dismissView"))
    }

    private fun hideView(view: View?) {
        view ?: return
        view.visibility = View.GONE
        view.alpha = 0f
        view.isClickable = false
    }
}
