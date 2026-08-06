package cz.digitalhygiene.helper.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cz.digitalhygiene.helper.data.model.UnlockRecord

@Dao
interface UnlockDao {
    @Query("SELECT * FROM unlock_records WHERE dateString = :dateString LIMIT 1")
    suspend fun getUnlockRecordForDate(dateString: String): UnlockRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUnlock(record: UnlockRecord)
}
