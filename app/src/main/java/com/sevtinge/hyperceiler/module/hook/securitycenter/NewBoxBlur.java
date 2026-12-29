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
package com.sevtinge.hyperceiler.module.hook.securitycenter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.sevtinge.hyperceiler.module.base.BaseHook;
import com.sevtinge.hyperceiler.module.base.dexkit.DexKit;
import com.sevtinge.hyperceiler.module.base.dexkit.IDexKit;
import com.sevtinge.hyperceiler.utils.blur.BlurUtils;
import com.sevtinge.hyperceiler.utils.devicesdk.DisplayUtils;

import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.matchers.ClassMatcher;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.MethodDataList;
import org.luckypray.dexkit.result.base.BaseData;

import java.lang.reflect.Method;

import de.robv.android.xposed.XposedHelpers;

public class NewBoxBlur extends BaseHook {

    Class<?> mTurboaLayout;
    Class<?> mTurboLayout;
    Class<?> mDockLayout;

    @Override
    public void init() {

        mTurboLayout = findClassIfExists("com.miui.gamebooster.windowmanager.newbox.TurboLayout");
        if (mTurboLayout != null) {
            for (Method m : mTurboLayout.getMethods()) {
                if ("getDockLayout".equals(m.getName())) {
                    mDockLayout = m.getReturnType();
                    break;
                }
            }
        }
        if (mDockLayout == null) {
            mDockLayout = findClassIfExists("com.miui.gamebooster.windowmanager.newbox.e");
        }
        if (mDockLayout == null) {
            mDockLayout = findClassIfExists("com.miui.gamebooster.windowmanager.newbox.j");
        }

        mTurboaLayout = findClassIfExists("com.miui.gamebooster.windowmanager.newbox.NewToolBoxTopView");

        if (mDockLayout != null) {
            hookAllConstructors(mDockLayout, new MethodHook() {
                @Override
                protected void after(MethodHookParam param) {
                    ViewGroup view = (ViewGroup) param.thisObject;
                    int paddingVertical = DisplayUtils.dp2px(mPrefsMap.getInt("security_center_newbox_bg_padding_vertical", 10));
                    int paddingHorizontal = DisplayUtils.dp2px(mPrefsMap.getInt("security_center_newbox_bg_padding_horizontal", 10));
                    view.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, paddingVertical);
                    new BlurUtils(view, "security_center_newbox_bg_custom");
                }
            });
        } else {
            logW(TAG, lpparam.packageName, "DockLayout class not found");
        }

        if (mTurboLayout != null) {
            hookAllConstructors(mTurboLayout, new MethodHook() {
                @Override
                protected void after(MethodHookParam param) throws Throwable {
                    ViewGroup view = (ViewGroup) XposedHelpers.callMethod(param.thisObject, "getDockLayout");
                    if (view != null) {
                        new BlurUtils(view, "security_center_newbox_bg_custom");
                    }
                }
            });
        }

        if (mTurboaLayout != null) {
            Method topLineMethod = null;
            for (Method m : mTurboaLayout.getDeclaredMethods()) {
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 2 && params[0] == boolean.class && params[1] == boolean.class) {
                    topLineMethod = m;
                    break;
                }
            }
            if (topLineMethod != null) {
                hookMethod(topLineMethod, new MethodHook() {
                    @Override
                    protected void after(MethodHookParam param) throws Throwable {
                        View root = (View) param.thisObject;
                        ImageView view = null;
                        int bgId = root.getResources().getIdentifier("game_turbo_top_line_bg", "id", lpparam.packageName);
                        if (bgId != 0) {
                            view = root.findViewById(bgId);
                        }
                        if (view == null) {
                            view = (ImageView) getObjectFieldSilently(param.thisObject, "j");
                        }
                        if (view != null) {
                            GradientDrawable shapeDrawable = new GradientDrawable();
                            shapeDrawable.setColor(Color.TRANSPARENT);
                            view.setImageDrawable(shapeDrawable);
                        }
                    }
                });
            } else {
                logW(TAG, lpparam.packageName, "NewToolBoxTopView (boolean, boolean) method not found");
            }

            findAndHookMethod(mTurboaLayout, "onAttachedToWindow", new MethodHook() {
                @Override
                protected void after(MethodHookParam param) throws Throwable {
                    View view = (View) param.thisObject;
                    new BlurUtils(view, "security_center_newbox_bg_custom");
                }
            });
        }

        Method videoBoxMethod = DexKit.findMember("NewBoxBlurVideoBox", new IDexKit() {
            @Override
            public BaseData dexkit(DexKitBridge bridge) throws ReflectiveOperationException {
                MethodDataList list = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .declaredClass(ClassMatcher.create().usingStrings("VideoBoxViewAdapter"))
                                .returnType(View.class)
                                .paramTypes(Context.class, boolean.class, boolean.class)
                        ));
                if (!list.isEmpty()) return list.get(0);
                list = bridge.findMethod(FindMethod.create()
                        .matcher(MethodMatcher.create()
                                .declaredClass(ClassMatcher.create().usingStrings("VideoBoxViewAdapter"))
                                .returnType(View.class)
                                .paramTypes(Context.class, boolean.class)
                        ));
                return list.isEmpty() ? null : list.get(0);
            }
        });
        if (videoBoxMethod != null) {
            hookMethod(videoBoxMethod, new MethodHook() {
                @Override
                protected void after(MethodHookParam param) throws Throwable {
                    ViewGroup viewGroup = null;
                    if (param.getResult() instanceof View root) {
                        int mainId = root.getResources().getIdentifier("main_content", "id", lpparam.packageName);
                        if (mainId != 0) {
                            viewGroup = root.findViewById(mainId);
                        }
                    }
                    if (viewGroup == null) {
                        viewGroup = (ViewGroup) getObjectFieldSilently(param.thisObject, "b");
                    }
                    if (viewGroup != null) {
                        new BlurUtils(viewGroup, "security_center_newbox_bg_custom");
                    }
                }
            });
        } else {
            logW(TAG, lpparam.packageName, "VideoBoxViewAdapter inflate method not found");
        }

    }
}
