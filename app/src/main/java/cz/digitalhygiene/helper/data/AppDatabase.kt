package cz.digitalhygiene.helper.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cz.digitalhygiene.helper.data.model.AppUsageRecord
import cz.digitalhygiene.helper.data.model.BlockRule
import cz.digitalhygiene.helper.data.model.NotificationRecord
import cz.digitalhygiene.helper.data.model.UnlockRecord

@Database(
    entities = [BlockRule::class, AppUsageRecord::class, NotificationRecord::class, UnlockRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockRuleDao(): BlockRuleDao
    abstract fun usageDao(): UsageDao
    abstract fun notificationDao(): NotificationDao
    abstract fun unlockDao(): UnlockDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "digital_hygiene_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
