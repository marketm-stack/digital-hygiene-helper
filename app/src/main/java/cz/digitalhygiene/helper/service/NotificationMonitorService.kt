package cz.digitalhygiene.helper.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.data.model.NotificationRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Listens to incoming status bar notifications to increment the notification count per application.
 */
class NotificationMonitorService : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)
        val packageName = sbn.packageName ?: return

        // Skip our own package to avoid feedback loop or redundant alerts
        if (packageName == this.packageName) {
            return
        }

        // Avoid incrementing for ongoing/persistent notifications (like music players or background services)
        if (sbn.isOngoing) {
            return
        }

        val app = applicationContext as? DigitalHygieneApplication ?: return
        val database = app.database
        val notificationDao = database.notificationDao()

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())

        scope.launch {
            val record = notificationDao.getNotificationForPackageAndDate(packageName, todayStr)
            if (record != null) {
                notificationDao.insertOrUpdateNotification(
                    record.copy(count = record.count + 1)
                )
            } else {
                notificationDao.insertOrUpdateNotification(
                    NotificationRecord(
                        packageName = packageName,
                        dateString = todayStr,
                        count = 1
                    )
                )
            }
        }
    }
}
