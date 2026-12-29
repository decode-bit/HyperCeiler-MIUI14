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
package com.sevtinge.hyperceiler.module.hook.systemui.statusbar.network

import android.net.TrafficStats
import com.github.kyuubiran.ezxhelper.HookFactory.`-Static`.createHook
import com.github.kyuubiran.ezxhelper.finders.MethodFinder.`-Static`.methodFinder
import com.sevtinge.hyperceiler.module.base.BaseHook
import de.robv.android.xposed.XposedHelpers
import java.net.NetworkInterface
import java.util.Locale
import kotlin.math.max

object FixVpnNetworkSpeed : BaseHook() {
    private val EXCLUDED_PREFIXES = arrayOf(
        "lo", "tun", "tap", "wg", "ppp", "pptp", "l2tp", "ipsec", "xfrm",
        "dummy", "ifb", "sit", "gre", "erspan", "ip_vti", "ip6", "clat",
        "v4-", "rmnet_ipa", "r_rmnet", "vt_data", "p2p", "wifi-aware",
        "miw_oem", "ap", "swlan", "softap"
    )

    private val lock = Any()
    private val lastIfaceRx = HashMap<String, Long>()
    private val lastIfaceTx = HashMap<String, Long>()
    private var accRx = 1L
    private var accTx = 1L

    fun isPhysicalInterface(iface: NetworkInterface): Boolean {
        if (!iface.isUp || iface.isLoopback || iface.isVirtual || iface.isPointToPoint) {
            return false
        }
        val rawName = iface.name
        if (rawName.isNullOrEmpty()) return false
        val name = rawName.lowercase(Locale.ROOT)
        for (prefix in EXCLUDED_PREFIXES) {
            if (name.startsWith(prefix)) return false
        }
        return true
    }

    @JvmStatic
    fun getPhysicalTrafficBytes(): Pair<Long, Long> {
        synchronized(lock) {
            var foundAny = false
            try {
                val ifaces = NetworkInterface.getNetworkInterfaces()
                while (ifaces != null && ifaces.hasMoreElements()) {
                    val iface = ifaces.nextElement()
                    if (!isPhysicalInterface(iface)) continue
                    val name = iface.name ?: continue
                    val rx = (XposedHelpers.callStaticMethod(TrafficStats::class.java, "getRxBytes", name) as? Long) ?: -1L
                    val tx = (XposedHelpers.callStaticMethod(TrafficStats::class.java, "getTxBytes", name) as? Long) ?: -1L
                    if (rx >= 0L) {
                        val prevRx = lastIfaceRx[name]
                        if (prevRx != null && rx > prevRx) {
                            accRx += rx - prevRx
                        }
                        lastIfaceRx[name] = rx
                        foundAny = true
                    }
                    if (tx >= 0L) {
                        val prevTx = lastIfaceTx[name]
                        if (prevTx != null && tx > prevTx) {
                            accTx += tx - prevTx
                        }
                        lastIfaceTx[name] = tx
                        foundAny = true
                    }
                }
            } catch (t: Throwable) {
                if (lpparam != null) {
                    logW(TAG, lpparam.packageName, "getPhysicalTrafficBytes fallback: $t")
                }
            }

            if (foundAny) {
                return Pair(accTx, accRx)
            }

            return try {
                val totalTx = max(0L, TrafficStats.getTotalTxBytes())
                val totalRx = max(0L, TrafficStats.getTotalRxBytes())
                val loTx = max(0L, runCatching {
                    (XposedHelpers.callStaticMethod(TrafficStats::class.java, "getLoopbackTxBytes") as? Long) ?: 0L
                }.getOrDefault(0L))
                val loRx = max(0L, runCatching {
                    (XposedHelpers.callStaticMethod(TrafficStats::class.java, "getLoopbackRxBytes") as? Long) ?: 0L
                }.getOrDefault(0L))
                Pair(max(0L, totalTx - loTx), max(0L, totalRx - loRx))
            } catch (_: Throwable) {
                Pair(accTx, accRx)
            }
        }
    }

    @JvmStatic
    fun getPhysicalTotalBytes(): Long {
        val (tx, rx) = getPhysicalTrafficBytes()
        return tx + rx
    }

    override fun init() {
        val nscCls = findClassIfExists(
            "com.android.systemui.statusbar.policy.NetworkSpeedController",
            lpparam.classLoader
        )
        if (nscCls == null) {
            logW(TAG, lpparam.packageName, "NetworkSpeedController not found")
            return
        }
        nscCls.methodFinder()
            .filterByName("getTotalByte")
            .firstOrNull()?.createHook {
                before {
                    val total = getPhysicalTotalBytes()
                    if (total > 0L) {
                        it.result = total
                    }
                }
            } ?: logW(TAG, lpparam.packageName, "NetworkSpeedController.getTotalByte not found")
    }
}
