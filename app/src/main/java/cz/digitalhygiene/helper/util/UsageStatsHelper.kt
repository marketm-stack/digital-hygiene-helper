package cz.digitalhygiene.helper.util

import android.app.usage.UsageStatsManager
import android.content.Context
import cz.digitalhygiene.helper.data.model.AppUsageRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object UsageStatsHelper {

    /**
     * Obtains the actual device-tracked foreground usage duration of an app for today.
     * Fallback is provided if UsageStats permission is not granted yet.
     */
    fun getAppUsageMinutesToday(context: Context, packageName: String): Long {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return 0

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val stats = usageStatsManager.queryAndAggregateUsageStats(startTime, endTime)
        val usageStats = stats[packageName]
        return if (usageStats != null) {
            usageStats.totalTimeInForeground / 1000 / 60
        } else {
            0
        }
    }

    /**
     * Utility to check whether current location falls within a specified rule radius.
     */
    fun isWithinRadius(
        currentLat: Double,
        currentLng: Double,
        targetLat: Double,
        targetLng: Double,
        radiusMeters: Double
    ): Boolean {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            currentLat, currentLng,
            targetLat, targetLng,
            results
        )
        return results[0] <= radiusMeters
    }
}
