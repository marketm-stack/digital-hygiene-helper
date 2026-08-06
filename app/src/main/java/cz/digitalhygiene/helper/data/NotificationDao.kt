package cz.digitalhygiene.helper.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cz.digitalhygiene.helper.data.model.NotificationRecord

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notification_records WHERE dateString = :dateString")
    suspend fun getNotificationsForDate(dateString: String): List<NotificationRecord>

    @Query("SELECT * FROM notification_records WHERE packageName = :packageName AND dateString = :dateString LIMIT 1")
    suspend fun getNotificationForPackageAndDate(packageName: String, dateString: String): NotificationRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateNotification(record: NotificationRecord)
}
