package com.richme.batteryhot

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KRApplication : Application() {

    init {
        application = this
    }

    override fun onCreate() {
        super.onCreate()
        startBatteryMonitoring(this)
    }

    private var batteryMonitorJob: Job? = null
    fun startBatteryMonitoring(context: Context) {
        if (batteryMonitorJob?.isActive == true) return

        batteryMonitorJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(5000L) // 每5秒执行一次
                val temperature = getBatteryTemperature(context)
                Log.i("Batter"," ${temperature}°C")
            }
        }
    }

    private fun getBatteryTemperature(context: Context): Float {
        val batteryIntent = context.registerReceiver(null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val temperature = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        return temperature / 10.0f // 转换为摄氏度
    }
    companion object {
        lateinit var application: Application
    }
}