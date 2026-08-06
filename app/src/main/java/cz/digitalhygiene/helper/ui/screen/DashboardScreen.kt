package cz.digitalhygiene.helper.ui.screen

import android.widget.Toast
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.R
import cz.digitalhygiene.helper.data.model.BlockRule
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as? DigitalHygieneApplication
    val database = app?.database
    val scope = rememberCoroutineScope()

    var totalUsageMinutes by remember { mutableLongStateOf(0L) }
    var actionStatus by remember { mutableStateOf("") }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayStr = sdf.format(Date())

    // Weekly metrics trends (percentage compared to previous week)
    val screenTimeTrend = -8  // 8% decrease (positive trend for digital hygiene)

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
            totalUsageMinutes = usageList.sumOf { it.durationMinutes }
        }

        // Mock value if empty
        if (totalUsageMinutes == 0L) {
            totalUsageMinutes = 45L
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

        // Screen Time Card (with beautiful gradient background blending soft purple, blush pink, and warm yellow)
        val pastelRainbowGradient = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFE8D7F1), // Soft lavender/purple
                Color(0xFFF3D5D9), // Blush pink
                Color(0xFFE2E7C6), // Olive/pastel green
                Color(0xFFF8E7C9)  // Warm yellow
            )
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(pastelRainbowGradient)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(id = R.string.dashboard_screen_time),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF545643) // High contrast Ebony
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = stringResource(id = R.string.minutes_suffix, totalUsageMinutes),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF545643)
                        )

                        // Trend indicator (positive decrease in forest green)
                        val trendText = stringResource(id = R.string.dashboard_trend_down, -screenTimeTrend)
                        Text(
                            text = trendText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3A5A40), // Success Forest Green
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.dashboard_screen_time_desc),
                        fontSize = 12.sp,
                        color = Color(0xFF545643).copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Top Used App Card (Last 7 Days)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.dashboard_top_app_title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YouTube",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "com.google.android.youtube",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = R.string.dashboard_top_app_desc, "12h 45m"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Button with modern linear gradient
                    val buttonGradient = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF6B4E71), // Rich Purple
                            Color(0xFFBBACC1)  // Lilac Ash
                        )
                    )

                    Button(
                        onClick = {
                            // Quick Action: Pre-create an App Limit rule for YouTube in Database
                            scope.launch {
                                if (database != null) {
                                    val rule = BlockRule(
                                        packageName = "com.google.android.youtube",
                                        appLabel = "YouTube",
                                        ruleType = "limit",
                                        limitMinutes = 30,
                                        lockMechanism = "none"
                                    )
                                    database.blockRuleDao().insertRule(rule)
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.suggestions_success, "YouTube"),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(buttonGradient)
                            .height(36.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.dashboard_top_app_set_limit),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Weekly Screen Time Bar Chart Card
        WeeklyUsageChartCard(
            history = weeklyHistory
        )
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
            val maxUsageDay = history.maxByOrNull { it.minutes }
            val minUsageDay = history.minByOrNull { it.minutes }

            // Vibrant warning gradient for highest usage day
            val warningGradient = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF5252), // Light warning red
                    Color(0xFFC62828)  // Crimson red
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom // ZERO X-axis Baseline alignment
            ) {
                history.forEach { dayUsage ->
                    // Calculate bar heights strictly growing upwards from baseline Y=0
                    val barHeightFraction = (dayUsage.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.1f, 1.0f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f) // Strict 7-Day layout with equal weights (no scroll)
                    ) {
                        Text(
                            text = "${dayUsage.minutes}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dayUsage == maxUsageDay) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        if (dayUsage == maxUsageDay) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(barHeightFraction)
                                    .width(20.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(warningGradient)
                            )
                        } else {
                            val barColor = if (dayUsage == minUsageDay) {
                                Color(0xFF3A5A40) // Soft success green
                            } else {
                                MaterialTheme.colorScheme.primary // Neutral
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(barHeightFraction)
                                    .width(20.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(barColor)
                            )
                        }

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
