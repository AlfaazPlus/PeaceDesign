package com.alfaazplus.peacedesign.device

import android.app.ActivityManager
import android.content.Context

@Volatile
private var cachedProfile: DeviceProfile? = null

fun DeviceProfile.Companion.of(context: Context): DeviceProfile {
    cachedProfile?.let { return it }

    return synchronized(DeviceProfile) {
        cachedProfile ?: resolve(context.applicationContext).also { cachedProfile = it }
    }
}

private fun resolve(context: Context): DeviceProfile {
    val activityManager = context.getSystemService(ActivityManager::class.java)
    val cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

    if (activityManager == null) {
        // No memory stats: stay on the conservative tier.
        return DeviceProfile.forTier(
            tier = DeviceTier.LOW,
            totalRamMb = 0,
            memoryClassMb = 0,
            cpuCores = cpuCores,
            isLowRamDevice = true,
        )
    }

    val memoryInfo = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memoryInfo)

    val totalRamMb = (memoryInfo.totalMem / DeviceProfile.BYTES_PER_MB).toInt()
    val memoryClassMb = activityManager.memoryClass
    val isLowRamDevice = activityManager.isLowRamDevice

    val tier = DeviceProfile.resolveTier(
        totalRamMb = totalRamMb,
        memoryClassMb = memoryClassMb,
        cpuCores = cpuCores,
        isLowRamDevice = isLowRamDevice,
    )

    return DeviceProfile.forTier(
        tier = tier,
        totalRamMb = totalRamMb,
        memoryClassMb = memoryClassMb,
        cpuCores = cpuCores,
        isLowRamDevice = isLowRamDevice,
    )
}
