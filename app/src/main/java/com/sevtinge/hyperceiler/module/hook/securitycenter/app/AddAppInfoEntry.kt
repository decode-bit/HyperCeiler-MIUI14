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
package com.sevtinge.hyperceiler.module.hook.securitycenter.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.UserHandle
import android.view.Menu
import android.view.MenuItem
import com.github.kyuubiran.ezxhelper.ClassUtils.invokeStaticMethodBestMatch
import com.github.kyuubiran.ezxhelper.ClassUtils.loadClass
import com.github.kyuubiran.ezxhelper.EzXHelper.initAppContext
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.R
import com.sevtinge.hyperceiler.module.base.BaseHook

@SuppressLint("DiscouragedApi")
object AddAppInfoEntry : BaseHook() {
    override fun init() {
        val clazzApplicationsDetailsActivity =
            loadClass("com.miui.appmanager.ApplicationsDetailsActivity")
        clazzApplicationsDetailsActivity.methodFinder().filterByName("onCreateOptionsMenu").first()
            .createHook {
                after {
                    val activity = it.thisObject as Activity
                    initAppContext(activity, true)
                    val pkgName = activity.intent.getStringExtra("package_name") ?: return@after
                    val myUserId =
                        invokeStaticMethodBestMatch(UserHandle::class.java, "myUserId") as Int
                    val uid = activity.intent.getIntExtra("miui.intent.extra.USER_ID", myUserId)
                    val res = activity.resources
                    val hostPkg = activity.packageName
                    val idEndMenuGroup = res.getIdentifier("miuix_action_end_menu_group", "id", hostPkg)
                    val idIconSettings = res.getIdentifier("icon_settings", "drawable", hostPkg)
                    val idAppInfoLabel = res.getIdentifier("app_manager_app_info_label", "string", hostPkg)
                    val menuItem = (it.args[0] as Menu).add(
                        idEndMenuGroup, 0, 0, R.string.security_center_aosp_app_info_label
                    )
                    menuItem.intent = Intent(Intent.ACTION_MAIN).apply {
                        val bundle = Bundle().apply {
                            putString("package", pkgName)
                            putInt("uid", uid)
                        }
                        val stringAppManagerAppInfoLabel =
                            if (idAppInfoLabel != 0) activity.getString(idAppInfoLabel) else ""
                        setClassName("com.android.settings", "com.android.settings.SubSettings")
                        putExtra(
                            ":settings:show_fragment",
                            "com.android.settings.applications.appinfo.AppInfoDashboardFragment"
                        )
                        putExtra(":settings:show_fragment_title", stringAppManagerAppInfoLabel)
                        putExtra(":settings:show_fragment_args", bundle)
                    }
                    if (idIconSettings != 0) {
                        menuItem.setIcon(idIconSettings)
                    }
                    menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                }
            }
    }
}
