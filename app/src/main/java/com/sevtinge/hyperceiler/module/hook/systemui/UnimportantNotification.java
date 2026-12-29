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
package com.sevtinge.hyperceiler.module.hook.systemui;

import static com.sevtinge.hyperceiler.utils.devicesdk.SystemSDKKt.isMoreAndroidVersion;

import android.service.notification.StatusBarNotification;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.util.ArrayList;

import de.robv.android.xposed.XposedHelpers;

public class UnimportantNotification extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        boolean hooked = false;
        Class<?> listenerCls = findClassIfExists("com.android.systemui.statusbar.notification.collection.coordinator.FoldCoordinator$shadeExpansionListener$1");
        String expandMethod = isMoreAndroidVersion(35) ? "onPanelExpansionChanged$1" : "onPanelExpansionChanged";
        Class<?> expandEventCls = findClassIfExists("com.android.systemui.shade.ShadeExpansionChangeEvent");
        if (listenerCls != null && expandEventCls != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(listenerCls, expandMethod, expandEventCls) != null) {
            findAndHookMethod(listenerCls, expandMethod, expandEventCls, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    Object FoldCoordinator = XposedHelpers.getObjectField(param.thisObject, "this$0");
                    XposedHelpers.setObjectField(FoldCoordinator, "mPendingNotifications", new ArrayList<>());
                }
            });
            hooked = true;
        }

        Class<?> foldCoordinatorCls = findClassIfExists("com.android.systemui.statusbar.notification.collection.coordinator.FoldCoordinator");
        Class<?> notifEntryCls = findClassIfExists("com.android.systemui.statusbar.notification.collection.NotificationEntry");
        if (foldCoordinatorCls != null && notifEntryCls != null && XposedHelpers.findMethodExactIfExists(foldCoordinatorCls, "access$shouldIgnoreEntry", foldCoordinatorCls, notifEntryCls) != null) {
            findAndHookMethod(foldCoordinatorCls,
                    "access$shouldIgnoreEntry",
                    foldCoordinatorCls,
                    notifEntryCls,
                    new MethodHook() {
                        @Override
                        protected void after(MethodHookParam param) {
                            param.setResult(true);
                        }
                    }
            );
            hooked = true;
        } else {
            Class<?> notifUtilCls = findClassIfExists("com.android.systemui.statusbar.notification.utils.NotificationUtil");
            if (notifUtilCls != null && notifEntryCls != null && XposedHelpers.findMethodExactIfExists(notifUtilCls, "shouldIgnoreEntry", notifEntryCls) != null) {
                findAndHookMethod(notifUtilCls,
                        "shouldIgnoreEntry",
                        notifEntryCls,
                        new MethodHook() {
                            @Override
                            protected void after(MethodHookParam param) {
                                param.setResult(true);
                            }
                        }
                );
                hooked = true;
            }
        }

        if (!hooked) {
            // MIUI 14 fallback: FoldManager$Companion.isSbnFold determines whether an SBN folds into unimportant
            Class<?> foldManagerCompanionCls = findClassIfExists("com.android.systemui.statusbar.notification.unimportant.FoldManager$Companion");
            if (foldManagerCompanionCls != null && XposedHelpers.findMethodExactIfExists(foldManagerCompanionCls, "isSbnFold", StatusBarNotification.class, boolean.class, int.class) != null) {
                findAndHookMethod(foldManagerCompanionCls,
                        "isSbnFold",
                        StatusBarNotification.class, boolean.class, int.class,
                        MethodHook.returnConstant(false));
            } else {
                logW(TAG, lpparam.packageName, "FoldCoordinator and FoldManager$Companion.isSbnFold not found");
            }
        }
    }
}
