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
package com.sevtinge.hyperceiler.module.hook.systemui.controlcenter

import com.github.kyuubiran.ezxhelper.ClassUtils.loadClassOrNull
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.BaseHook
import com.sevtinge.hyperceiler.utils.callMethod
import com.sevtinge.hyperceiler.utils.getBooleanFieldOrNull
import com.sevtinge.hyperceiler.utils.getObjectFieldOrNull

object AutoDismissExpandedPopupsHook : BaseHook() {
    override fun init() {
        val entryCls = loadClassOrNull("com.android.systemui.statusbar.notification.headsup.HeadsUpManagerImpl\$HeadsUpEntry")
            ?: loadClassOrNull("com.android.systemui.statusbar.phone.HeadsUpManagerPhone\$HeadsUpEntryPhone")
            ?: return

        entryCls.methodFinder().filterByName("updateEntry").filterByParamTypes(Boolean::class.javaPrimitiveType!!).firstOrNull()?.createHook {
            after { param ->
                val entry = param.thisObject ?: return@after
                val expanded = entry.getBooleanFieldOrNull("mExpanded") ?: entry.getBooleanFieldOrNull("expanded") ?: false
                val remoteInput = entry.getBooleanFieldOrNull("mRemoteInputActive") ?: entry.getBooleanFieldOrNull("remoteInputActive") ?: false
                if (!expanded || remoteInput) return@after
                val mEntry = entry.getObjectFieldOrNull("mEntry") ?: return@after
                val isPinned = mEntry.callMethod("isRowPinned") as? Boolean ?: false
                if (!isPinned) {
                    runCatching { entry.callMethod("removeAutoRemovalCallbacks") }
                    runCatching { entry.callMethod("scheduleAutoRemovalCallback") }
                }
            }
        }
    }
}
