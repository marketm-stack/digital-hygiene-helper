package cz.digitalhygiene.helper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a rule used to block specific applications.
 *
 * Types of rules:
 * - "limit" (App Limit): Set a maximum daily usage time per app group (e.g. Social Media -> 30 mins total per day)
 * - "time" (Time Schedule Block): Block selected apps during specific time windows (e.g. Sleep block: 23:00 - 07:00)
 *
 * Lock Mechanisms (Protection for each rule):
 * - "time" (Time Lock): Rule settings can only be edited/unlocked during predefined hours.
 * - "pin" (PIN Lock): Rule requires a custom PIN code to modify or disable.
 * - "email" (Email Authorization Lock): Rule modification requires confirmation via a partner/guardian email verification flow.
 * - "none": No protection.
 */
@Entity(tableName = "block_rules")
data class BlockRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String, // Comma-separated list of package names
    val appLabel: String,    // Comma-separated or group label
    val ruleType: String,    // "limit", "time"
    val isEnabled: Boolean = true,

    // Time Schedule details
    val startHour: Int = 0,
    val startMinute: Int = 0,
    val endHour: Int = 0,
    val endMinute: Int = 0,

    // Usage limits (in minutes)
    val limitMinutes: Int = 0,

    // Security challenge lock mechanism
    val lockMechanism: String = "none", // "none", "time", "pin", "email"

    // Time Lock parameters (allowed edit window start and end hours)
    val lockStartHour: Int = 12,
    val lockEndHour: Int = 14,

    // PIN Lock parameters
    val pinCode: String = "",

    // Email Authorization parameters
    val emailAddress: String = ""
)
