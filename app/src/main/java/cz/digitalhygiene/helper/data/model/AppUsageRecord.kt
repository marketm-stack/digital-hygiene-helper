package cz.digitalhygiene.helper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks the amount of minutes a specific app was used on a specific date.
 */
@Entity(tableName = "app_usage_records")
data class AppUsageRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val dateString: String, // format: "YYYY-MM-DD"
    val durationMinutes: Long
)
