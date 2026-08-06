package cz.digitalhygiene.helper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks the device unlocks on a specific date.
 */
@Entity(tableName = "unlock_records")
data class UnlockRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // format: "YYYY-MM-DD"
    val count: Int
)
