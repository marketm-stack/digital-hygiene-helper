package cz.digitalhygiene.helper.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cz.digitalhygiene.helper.data.model.AppUsageRecord

@Dao
interface UsageDao {
    @Query("SELECT * FROM app_usage_records WHERE dateString = :dateString")
    suspend fun getUsageForDate(dateString: String): List<AppUsageRecord>

    @Query("SELECT * FROM app_usage_records WHERE packageName = :packageName AND dateString = :dateString LIMIT 1")
    suspend fun getUsageForPackageAndDate(packageName: String, dateString: String): AppUsageRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUsage(record: AppUsageRecord)
}
