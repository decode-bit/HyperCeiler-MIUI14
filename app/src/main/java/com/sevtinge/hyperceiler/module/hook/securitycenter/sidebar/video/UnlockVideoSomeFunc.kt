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
package com.sevtinge.hyperceiler.module.hook.securitycenter.sidebar.video

import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.sevtinge.hyperceiler.module.base.*
import com.sevtinge.hyperceiler.module.base.dexkit.*
import org.luckypray.dexkit.query.enums.*
import java.lang.reflect.*

object UnlockVideoSomeFunc : BaseHook() {
    private val isSupportFrc by lazy<Method?> {
        DexKit.findMember("VideoEffectFrcSupport") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    paramCount = 0
                    returnType = "boolean"
                    addInvoke {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                }
            }.singleOrNull()
        }
    }

    private val isSupportFrcForApp by lazy<Method?> {
        val frc = isSupportFrc ?: return@lazy null
        DexKit.findMember("VideoEffectFrcApp") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    returnType = "boolean"
                    paramTypes("java.lang.String")
                    addInvoke {
                        name = frc.name
                        paramCount = 0
                        returnType = "boolean"
                    }
                }
            }.singleOrNull()
        }
    }

    private val isSupportVpp by lazy<Method?> {
        DexKit.findMember("VideoEffectVppSupport") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    paramCount = 0
                    returnType = "boolean"
                    addInvoke {
                        addUsingString("ro.vendor.media.video.vpp.support", StringMatchType.Equals)
                    }
                }
            }.singleOrNull()
        }
    }

    private val isSupportVppForApp by lazy<Method?> {
        val vpp = isSupportVpp ?: return@lazy null
        DexKit.findMember("VideoEffectVppApp") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    returnType = "boolean"
                    paramTypes("java.lang.String")
                    addInvoke {
                        name = vpp.name
                        paramCount = 0
                        returnType = "boolean"
                    }
                }
            }.singleOrNull()
        }
    }

    private val isSupportAis by lazy<Method?> {
        DexKit.findMember("VideoEffectAisSupport") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    paramCount = 0
                    returnType = "boolean"
                    addUsingString("debug.config.media.video.ais.support", StringMatchType.Equals)
                }
            }.singleOrNull()
        }
    }

    private val isSupportAisForApp by lazy<Method?> {
        val ais = isSupportAis ?: return@lazy null
        DexKit.findMember("VideoEffectAisApp") {
            it.findMethod {
                matcher {
                    declaredClass {
                        addUsingString("ro.vendor.media.video.frc.support", StringMatchType.Equals)
                    }
                    returnType = "boolean"
                    paramTypes("java.lang.String")
                    addInvoke {
                        name = ais.name
                        paramCount = 0
                        returnType = "boolean"
                    }
                }
            }.singleOrNull()
        }
    }

    private val memc by lazy {
        // 动态画面补偿 (FRC)
        mPrefsMap.getBoolean("security_center_unlock_memc")
    }
    private val enhance by lazy {
        // 影像轮廓增强 (AIS)
        mPrefsMap.getBoolean("security_center_unlock_enhance_contours")
    }
    private val resolution by lazy {
        // 极清播放 (VPP / AIE)
        mPrefsMap.getBoolean("security_center_unlock_s_resolution")
    }

    override fun init() {
        if (memc) {
            isSupportFrc?.let {
                logD(TAG, lpparam.packageName, "find MeMc support Method is $it")
                hook(it)
            }
            isSupportFrcForApp?.let {
                logD(TAG, lpparam.packageName, "find MeMc app Method is $it")
                hook(it)
            }
        }

        if (resolution) {
            isSupportVpp?.let {
                logD(TAG, lpparam.packageName, "find SuperResolution support Method is $it")
                hook(it)
            }
            isSupportVppForApp?.let {
                logD(TAG, lpparam.packageName, "find SuperResolution app Method is $it")
                hook(it)
            }
        }

        if (enhance) {
            isSupportAis?.let {
                logD(TAG, lpparam.packageName, "find EnhanceContours support Method is $it")
                hook(it)
            }
            isSupportAisForApp?.let {
                logD(TAG, lpparam.packageName, "find EnhanceContours app Method is $it")
                hook(it)
            }
        }
    }

    private fun hook(method: Method) {
        method.createHook {
            returnConstant(true)
        }
    }
}
