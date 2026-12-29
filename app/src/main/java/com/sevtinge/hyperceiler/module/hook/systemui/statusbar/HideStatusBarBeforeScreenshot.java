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
package com.sevtinge.hyperceiler.module.hook.systemui.statusbar;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class HideStatusBarBeforeScreenshot extends BaseHook {
    public static final String collapsedStatusBar = "com.android.systemui.statusbar.phone.MiuiCollapsedStatusBarFragment";

    private static final Object STATE_LOCK = new Object();
    private static final Map<View, Integer> HIDDEN_STATUS_BARS = new WeakHashMap<>();
    private static final Set<View> REGISTERED_VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());

    @Override
    public void init() {
        try {
            findClass(collapsedStatusBar).getDeclaredMethod("initMiuiViewsOnViewCreated", View.class);
            findAndHookMethod(collapsedStatusBar,
                "initMiuiViewsOnViewCreated", View.class, new MethodHook() {

                    @Override
                    protected void after(MethodHookParam param) {
                        View view = (View) param.args[0];
                        setCollapsedStatusBar(view);
                    }
                }
            );
        } catch (NoSuchMethodException e) {
            try {
                findClass(collapsedStatusBar).getDeclaredMethod("onViewCreated", View.class, Bundle.class);
                findAndHookMethod(collapsedStatusBar,
                    "onViewCreated", View.class, Bundle.class,
                    new MethodHook() {
                        @Override
                        protected void after(MethodHookParam param) {
                            View view = (View) param.args[0];
                            setCollapsedStatusBar(view);
                        }
                    }
                );
            } catch (NoSuchMethodException f) {
                logE(TAG, "No such: " + collapsedStatusBar + " method initMiuiViewsOnViewCreated and onViewCreated");
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    public void setCollapsedStatusBar(View view) {
        if (view == null || view.getContext() == null) return;
        synchronized (STATE_LOCK) {
            if (!REGISTERED_VIEWS.add(view)) {
                return;
            }
        }
        BroadcastReceiver br = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!"miui.intent.TAKE_SCREENSHOT".equals(intent.getAction())) return;
                boolean finished = intent.getBooleanExtra("IsFinished", true);
                if (finished) {
                    restoreAllHiddenViews();
                } else {
                    hideView(view);
                }
            }
        };
        view.getContext().registerReceiver(br, new IntentFilter("miui.intent.TAKE_SCREENSHOT"));
    }

    private static void hideView(View view) {
        synchronized (STATE_LOCK) {
            if (HIDDEN_STATUS_BARS.containsKey(view)) return;
            int prev = view.getVisibility();
            if (prev == View.INVISIBLE || prev == View.GONE) {
                HIDDEN_STATUS_BARS.put(view, View.VISIBLE);
            } else {
                HIDDEN_STATUS_BARS.put(view, prev);
            }
        }
        view.setVisibility(View.INVISIBLE);
    }

    private static void restoreAllHiddenViews() {
        List<Map.Entry<View, Integer>> snapshot;
        synchronized (STATE_LOCK) {
            if (HIDDEN_STATUS_BARS.isEmpty()) return;
            snapshot = new ArrayList<>(HIDDEN_STATUS_BARS.entrySet());
            HIDDEN_STATUS_BARS.clear();
        }
        for (Map.Entry<View, Integer> entry : snapshot) {
            View v = entry.getKey();
            if (v != null) {
                v.setVisibility(entry.getValue());
            }
        }
    }
}
