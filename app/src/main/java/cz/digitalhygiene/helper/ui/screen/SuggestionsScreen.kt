package cz.digitalhygiene.helper.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.digitalhygiene.helper.DigitalHygieneApplication
import cz.digitalhygiene.helper.R
import cz.digitalhygiene.helper.data.model.BlockRule
import kotlinx.coroutines.launch

@Composable
fun SuggestionsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as? DigitalHygieneApplication
    val blockRuleDao = app?.database?.blockRuleDao()
    val scope = rememberCoroutineScope()

    var suggestionsList by remember { mutableStateOf(emptyList<SuggestionItem>()) }
    var actionStatus by remember { mutableStateOf("") }

    val sug1Title = stringResource(id = R.string.suggestion_1_title)
    val sug1Desc = stringResource(id = R.string.suggestion_1_desc)
    val sug2Title = stringResource(id = R.string.suggestion_2_title)
    val sug2Desc = stringResource(id = R.string.suggestion_2_desc)
    val sug3Title = stringResource(id = R.string.suggestion_3_title)
    val sug3Desc = stringResource(id = R.string.suggestion_3_desc)

    // Load translated recommendations
    LaunchedEffect(sug1Title, sug2Title, sug3Title) {
        suggestionsList = listOf(
            SuggestionItem(
                id = 1,
                title = sug1Title,
                description = sug1Desc,
                packageName = "com.instagram.android",
                appLabel = "Instagram",
                suggestedType = "time",
                startHour = 20,
                endHour = 8
            ),
            SuggestionItem(
                id = 2,
                title = sug2Title,
                description = sug2Desc,
                packageName = "com.google.android.youtube",
                appLabel = "YouTube",
                suggestedType = "limit",
                limitMinutes = 30
            ),
            SuggestionItem(
                id = 3,
                title = sug3Title,
                description = sug3Desc,
                packageName = "com.twitter.android",
                appLabel = "X (Twitter)",
                suggestedType = "time",
                startHour = 9,
                endHour = 17
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.suggestions_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(id = R.string.suggestions_desc),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )

        if (actionStatus.isNotEmpty()) {
            Snackbar(
                action = {
                    TextButton(onClick = { actionStatus = "" }) {
                        Text(stringResource(id = R.string.btn_close), color = MaterialTheme.colorScheme.inversePrimary)
                    }
                }
            ) {
                Text(actionStatus)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(suggestionsList) { suggestion ->
                SuggestionCard(
                    suggestion = suggestion,
                    onAccept = {
                        scope.launch {
                            if (blockRuleDao != null) {
                                val newRule = BlockRule(
                                    packageName = suggestion.packageName,
                                    appLabel = suggestion.appLabel,
                                    ruleType = suggestion.suggestedType,
                                    startHour = suggestion.startHour,
                                    endHour = suggestion.endHour,
                                    limitMinutes = suggestion.limitMinutes,
                                    lockMechanism = "none"
                                )
                                blockRuleDao.insertRule(newRule)
                                actionStatus = context.getString(R.string.suggestions_success, suggestion.appLabel)
                                suggestionsList = suggestionsList.filter { it.id != suggestion.id }
                            }
                        }
                    },
                    onDismiss = {
                        suggestionsList = suggestionsList.filter { it.id != suggestion.id }
                        actionStatus = context.getString(R.string.suggestions_dismissed)
                    }
                )
            }
        }
    }
}

@Composable
fun SuggestionCard(
    suggestion: SuggestionItem,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = suggestion.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = suggestion.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(id = R.string.suggestions_hide))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onAccept) {
                    Text(stringResource(id = R.string.suggestions_accept))
                }
            }
        }
    }
}

data class SuggestionItem(
    val id: Int,
    val title: String,
    val description: String,
    val packageName: String,
    val appLabel: String,
    val suggestedType: String,
    val startHour: Int = 0,
    val endHour: Int = 0,
    val limitMinutes: Int = 0
)
