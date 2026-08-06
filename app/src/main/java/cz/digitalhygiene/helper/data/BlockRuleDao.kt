package cz.digitalhygiene.helper.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cz.digitalhygiene.helper.data.model.BlockRule
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockRuleDao {
    @Query("SELECT * FROM block_rules")
    fun getAllRulesFlow(): Flow<List<BlockRule>>

    @Query("SELECT * FROM block_rules")
    suspend fun getAllRules(): List<BlockRule>

    @Query("SELECT * FROM block_rules WHERE isEnabled = 1")
    suspend fun getEnabledRules(): List<BlockRule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: BlockRule): Long

    @Update
    suspend fun updateRule(rule: BlockRule)

    @Delete
    suspend fun deleteRule(rule: BlockRule)
}
