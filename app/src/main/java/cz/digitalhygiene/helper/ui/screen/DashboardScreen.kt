package cz.digitalhygiene.helper.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as? DigitalHygieneApplication
    val database = app?.database

    var totalUsageMinutes by remember { mutableLongStateOf(0L) }
    var totalNotifications by remember { mutableIntStateOf(0) }
    var totalUnlocks by remember { mutableIntStateOf(0) }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayStr = sdf.format(Date())

    // Mock weekly metrics trends (percentage compared to previous week)
    val screenTimeTrend = -8  // 8% decrease (positive trend for digital hygiene)
    val notificationTrend = -14 // 14% decrease
    val unlockTrend = 5        // 5% increase

    // Weekly screen time history (last 7 days in minutes)
    val weeklyHistory = remember {
        listOf(
            DayUsage("Po", 55L),
            DayUsage("Út", 42L),
            DayUsage("St", 68L),
            DayUsage("Čt", 30L),
            DayUsage("Pá", 48L),
            DayUsage("So", 25L),
            DayUsage("Ne", 35L)
        )
    }

    LaunchedEffect(Unit) {
        if (database != null) {
            val usageList = database.usageDao().getUsageForDate(todayStr)
            val notificationList = database.notificationDao().getNotificationsForDate(todayStr)
            val unlockRecord = database.unlockDao().getUnlockRecordForDate(todayStr)

            totalUsageMinutes = usageList.sumOf { it.durationMinutes }
            totalNotifications = notificationList.sumOf { it.count }
            totalUnlocks = unlockRecord?.count ?: 0
        }

        // Mock values for the first launch or visual preview state if empty
        if (totalUsageMinutes == 0L && totalNotifications == 0 && totalUnlocks == 0) {
            totalUsageMinutes = 45L
            totalNotifications = 12
            totalUnlocks = 8
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.dashboard_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Screen Time Card
        DashboardCard(
            title = stringResource(id = R.string.dashboard_screen_time),
            value = stringResource(id = R.string.minutes_suffix, totalUsageMinutes),
            description = stringResource(id = R.string.dashboard_screen_time_desc),
            trendPercent = screenTimeTrend,
            color = MaterialTheme.colorScheme.surface
        )

        // Notifications Card
        DashboardCard(
            title = stringResource(id = R.string.dashboard_notifications),
            value = totalNotifications.toString(),
            description = stringResource(id = R.string.dashboard_notifications_desc),
            trendPercent = notificationTrend,
            color = MaterialTheme.colorScheme.surface
        )

        // Unlocks Card
        DashboardCard(
            title = stringResource(id = R.string.dashboard_unlocks),
            value = stringResource(id = R.string.unlocks_suffix, totalUnlocks),
            description = stringResource(id = R.string.dashboard_unlocks_desc),
            trendPercent = unlockTrend,
            color = MaterialTheme.colorScheme.surface
        )

        // Weekly Screen Time Bar Chart Card
        WeeklyUsageChartCard(
            history = weeklyHistory
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String,
    description: String,
    trendPercent: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Weekly Trend Indicator (using forest green for good trends, red for bad)
                val trendText = if (trendPercent >= 0) {
                    stringResource(id = R.string.dashboard_trend_up, trendPercent)
                } else {
                    stringResource(id = R.string.dashboard_trend_down, -trendPercent)
                }
                val trendColor = if (trendPercent <= 0) {
                    Color(0xFF3A5A40) // Forest Green for decreased (good) screen time/notifications
                } else {
                    Color(0xFFC62828) // Crimson Red for increased (bad) trends
                }

                Text(
                    text = trendText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = trendColor,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Text(
                text = description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun WeeklyUsageChartCard(
    history: List<DayUsage>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.dashboard_weekly_chart_title),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Bar Chart Plotting
            val maxMinutes = (history.maxOfOrNull { it.minutes } ?: 100L).coerceAtLeast(1L)
            val minMinutes = history.minOfOrNull { it.minutes } ?: 0L
            val maxUsageDay = history.maxByOrNull { it.minutes }
            val minUsageDay = history.minByOrNull { it.minutes }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                history.forEach { dayUsage ->
                    val barHeightFraction = (dayUsage.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.1f, 1.0f)

                    // Dynamic Bar Highlighting Colors:
                    // Highest -> Warning Red (#C62828)
                    // Lowest -> Success Green (#3A5A40)
                    // Neutral -> Secondary / Accent
                    val barColor = when {
                        dayUsage == maxUsageDay -> Color(0xFFC62828)
                        dayUsage == minUsageDay -> Color(0xFF3A5A40)
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f) // Responsive full X-axis alignment
                    ) {
                        Text(
                            text = "${dayUsage.minutes}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxHeight(barHeightFraction)
                                .width(20.dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dayUsage.dayLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = stringResource(id = R.string.dashboard_weekly_chart_desc),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

data class DayUsage(val dayLabel: String, val minutes: Long)
