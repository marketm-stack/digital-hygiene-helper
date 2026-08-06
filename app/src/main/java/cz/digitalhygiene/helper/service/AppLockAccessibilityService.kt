package cz.digitalhygiene.helper.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.data.model.BlockRule
import cz.digitalhygiene.helper.ui.LockScreenActivity
import cz.digitalhygiene.helper.util.UsageStatsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Monitors active window transitions and intercepts foreground applications.
 * Safely evaluates group-level App Limits and Time Schedule Blocks.
 */
class AppLockAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        private val bypassedRuleIds = mutableSetOf<Long>()

        fun bypassRule(ruleId: Long) {
            bypassedRuleIds.add(ruleId)
        }

        fun isBypassed(ruleId: Long): Boolean {
            return bypassedRuleIds.contains(ruleId)
        }

        fun clearBypasses() {
            bypassedRuleIds.clear()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            if (packageName == this.packageName) {
                return
            }

            val app = applicationContext as? DigitalHygieneApplication ?: return
            val blockRuleDao = app.database.blockRuleDao()

            scope.launch {
                val rules = blockRuleDao.getEnabledRules()
                for (rule in rules) {
                    if (isBypassed(rule.id)) continue

                    // Check if current focused app package belongs to the rule's comma-separated app group
                    val targetPackages = rule.packageName.split(",").map { it.trim() }
                    if (packageName in targetPackages) {
                        if (shouldBlock(rule)) {
                            triggerLock(rule, packageName)
                            break
                        }
                    }
                }
            }
        }
    }

    private fun shouldBlock(rule: BlockRule): Boolean {
        return when (rule.ruleType) {
            "time" -> {
                isTimeActive(rule.startHour, rule.startMinute, rule.endHour, rule.endMinute)
            }
            "limit" -> {
                // Calculate the combined sum of foreground minutes for all packages in this app group
                val packages = rule.packageName.split(",").map { it.trim() }
                var totalUsageMinutes = 0L
                for (pkg in packages) {
                    totalUsageMinutes += UsageStatsHelper.getAppUsageMinutesToday(applicationContext, pkg)
                }
                totalUsageMinutes >= rule.limitMinutes
            }
            else -> false
        }
    }

    private fun isTimeActive(startH: Int, startM: Int, endH: Int, endM: Int): Boolean {
        val calendar = Calendar.getInstance()
        val currentH = calendar.get(Calendar.HOUR_OF_DAY)
        val currentM = calendar.get(Calendar.MINUTE)

        val currentVal = currentH * 60 + currentM
        val startVal = startH * 60 + startM
        val endVal = endH * 60 + endM

        return if (startVal <= endVal) {
            currentVal in startVal..endVal
        } else {
            // Overlapping midnight
            currentVal >= startVal || currentVal <= endVal
        }
    }

    private fun triggerLock(rule: BlockRule, packageName: String) {
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("RULE_ID", rule.id)
            putExtra("PACKAGE_NAME", packageName)
            putExtra("APP_LABEL", rule.appLabel)
            putExtra("LOCK_MECHANISM", rule.lockMechanism)
            putExtra("PIN_CODE", rule.pinCode)
            putExtra("EMAIL_ADDRESS", rule.emailAddress)
            putExtra("LOCK_START_HOUR", rule.lockStartHour)
            putExtra("LOCK_END_HOUR", rule.lockEndHour)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        // Accessibility requirement
    }
}
