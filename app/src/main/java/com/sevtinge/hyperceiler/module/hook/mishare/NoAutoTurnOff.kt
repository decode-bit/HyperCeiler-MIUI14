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
package com.sevtinge.hyperceiler.module.hook.mishare

import android.content.*
import android.provider.Settings
import android.util.*
import android.widget.*
import com.github.kyuubiran.ezxhelper.EzXHelper
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHooks
import com.sevtinge.hyperceiler.R
import com.sevtinge.hyperceiler.module.base.*
import com.sevtinge.hyperceiler.module.base.dexkit.*
import com.sevtinge.hyperceiler.module.base.tool.*
import com.sevtinge.hyperceiler.module.base.tool.HookTool.*
import com.sevtinge.hyperceiler.utils.*
import com.sevtinge.hyperceiler.utils.devicesdk.*
import com.sevtinge.hyperceiler.utils.log.*
import de.robv.android.xposed.*
import org.luckypray.dexkit.*
import org.luckypray.dexkit.query.*
import org.luckypray.dexkit.query.matchers.*
import org.luckypray.dexkit.result.*
import java.lang.reflect.*

object NoAutoTurnOff : BaseHook() {
    private val nullMethod by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff1V2") {
            it.findMethod {
                matcher {
                    usingStrings("MiShareService", "EnabledState")
                    usingNumbers(600000L)
                }
            }.singleOrNull() ?: it.findMethod {
                matcher {
                    usingStrings("MiShareService", "EnabledState")
                    usingNumbers(600000)
                }
            }.singleOrNull()
        }
    }

    private val nullMethodNew by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff1N") {
            it.findMethod {
                matcher {
                    usingStrings("UnionShare", "EnabledState")
                }
            }.singleOrNull()
        }
    }

    private val null2Method by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff2") {
            it.findMethod {
                matcher {
                    declaredClass {
                        usingStrings("mishare:advertise_lock")
                    }
                    paramCount = 2
                    modifiers = Modifier.STATIC
                }
            }.singleOrNull()
        }
    }

    private val null3Method by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff3") {
            it.findMethod {
                matcher {
                    usingStrings("com.miui.mishare.action.GRANT_NFC_TOUCH_PERMISSION")
                    usingNumbers(600000L)
                    modifiers = Modifier.PRIVATE
                }
            }.singleOrNull()
        }
    }

    private val stopAdvertAllMethod by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff9") {
            it.findMethod {
                matcher {
                    usingStrings("stopAdvertAll timeout. try stop ")
                }
            }.singleOrNull()
        }
    }

    private val toastMethod by lazy<List<Method>> {
        DexKit.findMemberList("NoAutoTurnOff4") {
            it.findMethod {
                matcher {
                    declaredClass {
                        usingStrings("EnablingState processMessage(0x%X)", "MiShareService")
                    }
                    returnType = "boolean"
                    paramTypes = listOf("android.os.Message")
                }
            }
        }
    }

    private val toastMethodNew by lazy<List<Method>> {
        DexKit.findMemberList("NoAutoTurnOff4N") {
            it.findMethod {
                matcher {
                    declaredClass {
                        usingStrings("MiShareStateMachine")
                    }
                    paramCount = 0
                }
            }
        }
    }

    private val showToastMethod by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff5") {
            it.findMethod {
                matcher {
                    declaredClass {
                        fieldCount(0)
                        methodCount(2)
                    }
                    returnType = "void"
                    paramTypes = listOf("android.content.Context", "java.lang.CharSequence", "int")
                    modifiers = Modifier.STATIC
                }
            }.singleOrNull()
        }
    }

    private val nullField by lazy<Field?> {
        DexKit.findMember("NoAutoTurnOff6") {
            it.findField {
                matcher {
                    addReadMethod {
                        usingStrings("NfcShareTaskManager")
                        returnType = "void"
                        paramCount = 1
                        modifiers = Modifier.PRIVATE
                    }
                    modifiers = Modifier.PRIVATE or Modifier.STATIC or Modifier.FINAL
                    type = "int"
                }
            }.singleOrNull()
        }
    }

    private val null2Field by lazy<Field?> {
        DexKit.findMember("NoAutoTurnOff7") {
            it.findField {
                matcher {
                    addReadMethod {
                        usingStrings("stopAdvertAllDelay")
                        returnType = "void"
                        paramCount = 0
                        modifiers = Modifier.PRIVATE
                    }
                    modifiers = Modifier.PRIVATE or Modifier.FINAL
                    type = "int"
                }
            }.singleOrNull()
        }
    }

    private val null2FieldMethod by lazy<Method?> {
        DexKit.findMember("NoAutoTurnOff8") {
            it.findMethod {
                matcher {
                    usingStrings("stopAdvertAllDelay")
                    returnType = "void"
                    paramCount = 0
                    modifiers = Modifier.PRIVATE
                }
            }.singleOrNull()
        }
    }

    override fun init() {
        // 禁用小米互传功能自动关闭部分
        if (isMoreHyperOSVersion(2f)) {
            stopAdvertAllMethod?.let {
                hookMethod(it, object : MethodHook() {
                    override fun before(param: MethodHookParam?) {
                        param!!.result = null
                    }
                })
            } ?: logW(TAG, lpparam.packageName, "stopAdvertAllMethod not found")
        } else {
            val targetEnabled = nullMethod ?: nullMethodNew
            targetEnabled?.let {
                it.createHook {
                    before { param ->
                        // On MIUI 14 MiShare 2.16.0, EnabledState.a() sets mishare_enabled=1 and schedules msg 32 for 600000ms.
                        // Keep normal hook behavior for newer versions while avoiding skipping unrelated state updates if possible.
                        if (it.parameterCount == 0 && it.name == "a") {
                            val outer = runCatching { param.thisObject.getObjectField("this\$0") }.getOrNull()
                            val parent = outer?.let { o -> runCatching { o.getObjectField("this\$0") }.getOrNull() }
                            if (parent != null) {
                                runCatching {
                                    Settings.System.putInt(
                                        (parent as Context).contentResolver,
                                        "mishare_enabled",
                                        1
                                    )
                                }
                            }
                        }
                        param.result = null
                    }
                }
            }
            null2Method?.createHook {
                returnConstant(null)
            }

            null3Method?.let { m ->
                runCatching {
                    m.createHook {
                        after {
                            val d = it.thisObject.getObjectField("d")
                            XposedHelpers.callMethod(d, "removeCallbacks", it.thisObject)
                            logI(
                                TAG, this@NoAutoTurnOff.lpparam.packageName,
                                "null3Method hook success, $d"
                            )
                        }
                    }
                }
            }

            nullField?.let { f ->
                runCatching {
                    findAndHookConstructor(f.declaringClass, object : MethodHook() {
                        override fun after(param: MethodHookParam) {
                            XposedHelpers.setObjectField(param.thisObject, f.name, 2147483647)
                            logI(TAG, lpparam.packageName, "nullField hook success, $f")
                        }
                    })
                }
            }

            val f2 = null2Field
            val m2 = null2FieldMethod
            if (f2 != null && m2 != null) {
                runCatching {
                    hookMethod(m2, object : MethodHook() {
                        override fun before(param: MethodHookParam) {
                            XposedHelpers.setObjectField(
                                param.thisObject,
                                f2.name,
                                2147483647
                            )
                        }
                    })
                }
            }
        }

        // 干掉小米互传十分钟倒计时 Toast
        var toastHooked = false
        val suppressAutoCloseToast: (String) -> Unit = { targetResName ->
            val hookedGetString = arrayOf(false)
            val installOnce = {
                if (!hookedGetString[0]) {
                    hookedGetString[0] = true
                    findAndHookMethod(
                        Context::class.java,
                        "getString",
                        Int::class.java,
                        object : MethodHook() {
                            override fun before(param: MethodHookParam) {
                                val resId = param.args[0] as Int
                                val resName = runCatching {
                                    (param.thisObject as Context).resources.getResourceName(resId)
                                }.getOrNull()
                                if (resName == targetResName) param.result = "Modify by HyperCeiler"
                            }
                        }
                    )
                }
            }
            if (toastMethod.isNotEmpty()) {
                toastMethod.createHooks {
                    before { installOnce() }
                }
                toastHooked = true
            } else if (toastMethodNew.isNotEmpty()) {
                toastMethodNew.createHooks {
                    before { installOnce() }
                }
                toastHooked = true
            }
            if (toastHooked) {
                showToastMethod?.let { m ->
                    hookMethod(m, object : MethodHook() {
                        override fun before(param: MethodHookParam) {
                            if (param.args[1]?.toString() == "Modify by HyperCeiler") param.result = null
                        }
                    })
                }
            }
        }

        if (toastMethod.isNotEmpty()) {
            suppressAutoCloseToast("com.miui.mishare.connectivity:string/toast_auto_close_in_minutes")
        } else {
            // In MIUI 14 2.16.0, toast_auto_close_in_minutes is formatted in MiSharePermissionActivity/MiShareTileService
            suppressAutoCloseToast("com.miui.mishare.connectivity:string/toast_auto_close_in_minutes")
            val hasAdvertAllOpen = runCatching {
                val res = EzXHelper.appContext.resources
                res.getIdentifier("switch_mode_all", "string", lpparam.packageName) != 0
            }.getOrDefault(false)
            if (hasAdvertAllOpen) {
                mResHook.setResReplacement("com.miui.mishare.connectivity", "string", "switch_mode_all", R.string.mishare_hook_switch_mode_all)
            }
        }
    }
}
