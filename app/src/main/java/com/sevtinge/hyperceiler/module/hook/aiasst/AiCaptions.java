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
package com.sevtinge.hyperceiler.module.hook.aiasst;

import android.content.Context;

import com.sevtinge.hyperceiler.module.base.BaseHook;

import de.robv.android.xposed.XposedHelpers;

public class AiCaptions extends BaseHook {
    private void hookReturnTrue(Class<?> clazz, String methodName, Object... paramTypes) {
        if (clazz == null) return;
        try {
            Object[] args = new Object[paramTypes.length + 1];
            System.arraycopy(paramTypes, 0, args, 0, paramTypes.length);
            args[paramTypes.length] = new MethodHook() {
                @Override
                protected void before(MethodHookParam param) {
                    param.setResult(true);
                }
            };
            findAndHookMethod(clazz, methodName, args);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void init() throws NoSuchMethodException {
        Class<?> mSupportAiSubtitlesUtils = findClassIfExists("com.xiaomi.aiasst.vision.utils.SupportAiSubtitlesUtils");
        Class<?> mSystemUtils = findClassIfExists("com.xiaomi.aiasst.vision.utils.SystemUtils");
        Class<?> mWhitelistChecker = findClassIfExists("com.xiaomi.aiasst.vision.picksound.whitelist.WhitelistChecker");
        Class<?> mMMKVUtils = findClassIfExists("com.xiaomi.aiasst.vision.utils.MMKVUtils");

        if (mWhitelistChecker != null) {
            try {
                XposedHelpers.setStaticBooleanField(mWhitelistChecker, "mVerified", true);
            } catch (Throwable ignored) {
            }
        }

        hookReturnTrue(mSupportAiSubtitlesUtils, "isSupportAiSubtitles", Context.class);
        hookReturnTrue(mSupportAiSubtitlesUtils, "isSupportOfflineAiSubtitles", Context.class);
        hookReturnTrue(mSupportAiSubtitlesUtils, "deviceWhetherSupportOfflineSubtitles", Context.class);
        hookReturnTrue(mSupportAiSubtitlesUtils, "isSupportJapanKorea", Context.class);
        hookReturnTrue(mSupportAiSubtitlesUtils, "isSupportJapanKoreaTranslation", Context.class);

        hookReturnTrue(mMMKVUtils, "isSupportJapanKoreaTranslation");
        hookReturnTrue(mMMKVUtils, "isSupportSubtitleTranslation");
        hookReturnTrue(mMMKVUtils, "isSupportNewSimultaneousInterpretation");

        hookReturnTrue(mSystemUtils, "isSupportAiPickSoundDevice");
    }
}
