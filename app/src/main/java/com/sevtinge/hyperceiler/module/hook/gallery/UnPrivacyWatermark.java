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
package com.sevtinge.hyperceiler.module.hook.gallery;

import static com.hchen.hooktool.tool.CoreTool.callStaticMethod;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextUtils;

import com.sevtinge.hyperceiler.module.base.BaseHook;

public class UnPrivacyWatermark extends BaseHook {

    public int num = mPrefsMap.getInt("gallery_enable_un_privacy_watermark_value", 14);


    @Override
    public void init() {
        Class<?> oldPrivacyWatermarkActivity = findClassIfExists("com.miui.gallery.editor.photo.app.PrivacyWatermarkActivity");
        if (oldPrivacyWatermarkActivity != null) {
            findAndHookMethod(oldPrivacyWatermarkActivity, "setWordMaxLength", int.class, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    // In Gallery 3.5.7.10 setWordMaxLength(int) returns void and applies InputFilter.LengthFilter(i)
                    param.args[0] = num;
                }
            });
            Class<?> helperCls = findClassIfExists("com.miui.gallery.editor.photo.app.privacy.PrivacyWatermarkHelper");
            if (helperCls != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(
                    helperCls, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class) != null) {
                findAndHookMethod(helperCls, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        drawWatermark((Canvas) param.args[0], (String) param.args[1], (int) param.args[2], (int) param.args[3], (int) param.args[4], true);
                        param.setResult(null);
                    }
                });
            } else if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(
                    oldPrivacyWatermarkActivity, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class) != null) {
                findAndHookMethod(oldPrivacyWatermarkActivity, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        drawWatermark((Canvas) param.args[0], (String) param.args[1], (int) param.args[2], (int) param.args[3], (int) param.args[4], true);
                        param.setResult(null);
                    }
                });
            }
        } else {
            Class<?> newActivity = findClassIfExists("com.miui.gallery.privacywatermark.PrivacyWatermarkActivity");
            if (newActivity == null) {
                logW(TAG, lpparam.packageName, "PrivacyWatermarkActivity not found");
                return;
            }
            findAndHookMethod(newActivity, "setWordMaxLength", int.class, new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.args[0] = num;
                }
            });
            Class<?> helperCls = findClassIfExists("com.miui.gallery.privacywatermark.PrivacyWatermarkHelper");
            if (helperCls != null && de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(
                    helperCls, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class) != null) {
                findAndHookMethod(helperCls, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        drawWatermark((Canvas) param.args[0], (String) param.args[1], (int) param.args[2], (int) param.args[3], (int) param.args[4], false);
                        param.setResult(null);
                    }
                });
            } else if (de.robv.android.xposed.XposedHelpers.findMethodExactIfExists(
                    newActivity, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class) != null) {
                findAndHookMethod(newActivity, "drawWatermark", Canvas.class, String.class, int.class, int.class, int.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        drawWatermark((Canvas) param.args[0], (String) param.args[1], (int) param.args[2], (int) param.args[3], (int) param.args[4], false);
                        param.setResult(null);
                    }
                });
            }
        }
    }

    public void drawWatermark(Canvas canvas, String text, int mWidth, int mHeight, int angle, boolean is) {
        // logE(TAG, "can: " + canvas + " text: " + text + " wid: " + mWidth + " hei: " + mHeight + " an: " + angle);
        int i4 = 0;
        int i5 = 0;
        int i6 = mWidth;
        if (canvas == null || TextUtils.isEmpty(text)) {
            return;
        }
        float min = Math.min(mWidth, mHeight) * 0.02037037f;
        float f2 = 7.0f * min;
        Paint initialPaint = (Paint) (is ? callStaticMethod(
                "com.miui.gallery.editor.photo.app.privacy.PrivacyWatermarkHelper",
                "getInitialPaint"
        ) : callStaticMethod(
                "com.miui.gallery.privacywatermark.PrivacyWatermarkHelper",
                "getInitialPaint"
        ));
        Rect rect = new Rect();
        initialPaint.setTextSize(min);
        initialPaint.getTextBounds(text, 0, text.length(), rect);
        double abs = (float) ((Math.abs(-30.0f) / 180.0f) * 3.141592653589793d);
        int width = (int) ((rect.width() + f2) * 2.0f * Math.sin(abs) * Math.cos(abs));
        int height = (int) ((rect.height() + width) * Math.tan(abs));
        float height2 = (float) (rect.height() * Math.sin(abs));
        float height3 = (float) ((rect.height() * Math.cos(abs)) + (rect.width() * Math.sin(abs)));
        float max = (float) ((Math.max(i6 / mHeight, mHeight / i6) * Math.sin(abs)) + 1.0d);
        if (angle != 90) {
            if (angle == 180) {
                i4 = (int) (max * (float) mHeight);
                canvas.translate(i6 - height2, (float) mHeight - height3);
            } else if (angle == 270) {
                float f4 = i6;
                i4 = (int) (max * f4);
                canvas.translate(f4 - height3, height2);
                i6 = mHeight;
            } else {
                if (angle != 0) {
                    logE(TAG, "Not standard orientation degree: " + angle);
                }
                i4 = (int) (mHeight * max);
                canvas.translate(height2, height3);
            }
            // i4 = i5;
        } else {
            canvas.translate(height3, mHeight - height2);
            i4 = (int) (i6 * max);
            i6 = mHeight;
        }
        canvas.rotate((-30.0f) - angle);
        int i7 = 0;
        int i8 = 0;
        while (i7 <= i4) {
            int i9 = i8;
            while (i9 <= i6) {
                float f5 = i9;
                canvas.drawText(text, f5, i7, initialPaint);
                i9 = (int) (f5 + rect.width() + f2);
            }
            i7 = (i7 + rect.height() + width / 2);
            // logE(TAG, "i7: " + i7 + " re: " + rect.height() + " wid: " + width + " i4: " + i4);
            i8 = i8 - height;
        }
    }
}
