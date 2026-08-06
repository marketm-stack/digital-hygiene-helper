package cz.digitalhygiene.helper.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.data.model.UnlockRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Listens for system screen unlocks (ACTION_USER_PRESENT) and increments the unlock count for today.
 */
class UnlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_USER_PRESENT || intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as? DigitalHygieneApplication ?: return
            val database = app.database
            val unlockDao = database.unlockDao()

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(Date())

            CoroutineScope(Dispatchers.IO).launch {
                val existingRecord = unlockDao.getUnlockRecordForDate(todayStr)
                if (existingRecord != null) {
                    unlockDao.insertOrUpdateUnlock(
                        existingRecord.copy(count = existingRecord.count + 1)
                    )
                } else {
                    unlockDao.insertOrUpdateUnlock(
                        UnlockRecord(dateString = todayStr, count = 1)
                    )
                }
            }
        }
    }
}
