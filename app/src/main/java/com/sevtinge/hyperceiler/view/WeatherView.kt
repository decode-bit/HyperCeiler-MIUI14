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
package com.sevtinge.hyperceiler.view

import android.annotation.SuppressLint
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.Message
import android.text.TextUtils
import android.widget.TextView

@SuppressLint("ViewConstructor")
class WeatherView(context: Context?, private val showCity: Boolean) : TextView(context) {

    /** Shared background worker used to execute weather ContentResolver queries off the main thread. */
    companion object {
        private val workerThread by lazy {
            HandlerThread("WeatherViewWorker").apply { start() }
        }
        private val workerHandler by lazy {
            Handler(workerThread.looper)
        }
    }

    private val mContext: Context = context!!
    private val weatherUri = Uri.parse("content://weather/weather")
    private val mHandler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(message: Message) {
            val str = message.obj as? String ?: ""
            this@WeatherView.text = if (TextUtils.isEmpty(str)) " " else str
        }
    }
    private val mWeatherObserver: ContentObserver = WeatherContentObserver(workerHandler)
    private val mWeatherRunnable: WeatherRunnable = WeatherRunnable()

    init {
        mContext.contentResolver.registerContentObserver(weatherUri, true, mWeatherObserver)
        updateWeatherInfo()
    }

    private inner class WeatherContentObserver(handler: Handler?) : ContentObserver(handler) {
        override fun onChange(z: Boolean) {
            updateWeatherInfo()
        }
    }

    inner class WeatherRunnable : Runnable {
        override fun run() {
            val str = try {
                var result = ""
                mContext.contentResolver.query(weatherUri, null, null, null, null)?.use { query ->
                    if (query.moveToFirst()) {
                        val description = query.getString(query.getColumnIndexOrThrow("description"))
                        val temperature = query.getString(query.getColumnIndexOrThrow("temperature"))
                        result = if (showCity) {
                            val city = query.getString(query.getColumnIndexOrThrow("city_name"))
                            "$city $description $temperature"
                        } else {
                            "$description $temperature"
                        }
                    }
                }
                result
            } catch (_: Exception) {
                ""
            }

            mHandler.obtainMessage().apply {
                what = 100
                obj = str
                mHandler.sendMessage(this)
            }
        }
    }

    private fun updateWeatherInfo() {
        workerHandler.removeCallbacks(mWeatherRunnable)
        workerHandler.postDelayed(mWeatherRunnable, 200)
    }

    public override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        workerHandler.removeCallbacks(mWeatherRunnable)
        mHandler.removeCallbacksAndMessages(null)
        try {
            mContext.contentResolver.unregisterContentObserver(mWeatherObserver)
        } catch (_: Exception) {
        }
    }

}
