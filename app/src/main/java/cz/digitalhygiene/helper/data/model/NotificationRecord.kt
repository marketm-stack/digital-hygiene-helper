package cz.digitalhygiene.helper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks the notification events from different apps on a specific date.
 */
@Entity(tableName = "notification_records")
data class NotificationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val dateString: String, // format: "YYYY-MM-DD"
    val count: Int
)
