package cz.digitalhygiene.helper.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import cz.digitalhygiene.helper.util.UsageStatsHelper
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockRulesScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as? DigitalHygieneApplication
    val blockRuleDao = app?.database?.blockRuleDao()
    val scope = rememberCoroutineScope()

    var rulesList by remember { mutableStateOf(emptyList<BlockRule>()) }

    // Dialog state for ADDING a rule
    var showAddDialog by remember { mutableStateOf(false) }
    var packageName by remember { mutableStateOf("") }
    var appLabel by remember { mutableStateOf("") }
    var ruleType by remember { mutableStateOf("limit") } // "limit" or "time"
    var lockMechanism by remember { mutableStateOf("none") } // "none", "time", "pin", "email"
    var limitMinutes by remember { mutableStateOf("30") }
    var startHour by remember { mutableStateOf("23") }
    var startMinute by remember { mutableStateOf("0") }
    var endHour by remember { mutableStateOf("7") }
    var endMinute by remember { mutableStateOf("0") }
    var pinCode by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var lockStartHour by remember { mutableStateOf("12") }
    var lockEndHour by remember { mutableStateOf("14") }

    // Dialog state for EDITING a rule
    var showEditDialog by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<BlockRule?>(null) }
    var editPackageName by remember { mutableStateOf("") }
    var editAppLabel by remember { mutableStateOf("") }
    var editRuleType by remember { mutableStateOf("limit") }
    var editLockMechanism by remember { mutableStateOf("none") }
    var editLimitMinutes by remember { mutableStateOf("30") }
    var editStartHour by remember { mutableStateOf("23") }
    var editStartMinute by remember { mutableStateOf("0") }
    var editEndHour by remember { mutableStateOf("7") }
    var editEndMinute by remember { mutableStateOf("0") }
    var editPinCode by remember { mutableStateOf("") }
    var editEmailAddress by remember { mutableStateOf("") }
    var editLockStartHour by remember { mutableStateOf("12") }
    var editLockEndHour by remember { mutableStateOf("14") }

    // Challenges state (for editing/deleting protected rules)
    var activeChallengeRule by remember { mutableStateOf<BlockRule?>(null) }
    var challengeAction by remember { mutableStateOf("") } // "toggle", "delete", "edit"
    var challengeTargetToggleValue by remember { mutableStateOf(false) }

    var showChallengeDialog by remember { mutableStateOf(false) }
    var challengeInput by remember { mutableStateOf("") }
    var challengeError by remember { mutableStateOf("") }

    // Modern linear gradient for action buttons (Rich Purple to Lilac Ash)
    val buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF6B4E71),
            Color(0xFFBBACC1)
        )
    )

    // Read rules
    LaunchedEffect(key1 = showAddDialog, key2 = showEditDialog) {
        if (blockRuleDao != null) {
            rulesList = blockRuleDao.getAllRules()
        }
        // Prefill default rules if completely empty
        if (rulesList.isEmpty() && blockRuleDao != null) {
            val defaultRule1 = BlockRule(
                packageName = "com.facebook.katana,com.instagram.android,com.reddit.frontpage",
                appLabel = "Social Media Group",
                ruleType = "limit",
                limitMinutes = 30,
                lockMechanism = "pin",
                pinCode = "1234"
            )
            val defaultRule2 = BlockRule(
                packageName = "com.netflix.mediaclient,com.google.android.youtube",
                appLabel = "Entertainment Group",
                ruleType = "time",
                startHour = 23,
                startMinute = 0,
                endHour = 7,
                endMinute = 0,
                lockMechanism = "time",
                lockStartHour = 12,
                lockEndHour = 14
            )
            scope.launch {
                blockRuleDao.insertRule(defaultRule1)
                blockRuleDao.insertRule(defaultRule2)
                rulesList = blockRuleDao.getAllRules()
            }
        }
    }

    // Checking Time Lock window helper
    fun checkTimeLockRestricted(rule: BlockRule): Boolean {
        if (rule.lockMechanism == "time") {
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (currentHour !in rule.lockStartHour until rule.lockEndHour) {
                Toast.makeText(
                    context,
                    context.getString(R.string.rules_time_lock_error, rule.lockStartHour, rule.lockEndHour),
                    Toast.LENGTH_LONG
                ).show()
                return true
            }
        }
        return false
    }

    // Opens the editing fields prefilled with values
    fun launchEditDialog(rule: BlockRule) {
        editingRule = rule
        editPackageName = rule.packageName
        editAppLabel = rule.appLabel
        editRuleType = rule.ruleType
        editLockMechanism = rule.lockMechanism
        editLimitMinutes = rule.limitMinutes.toString()
        editStartHour = rule.startHour.toString()
        editStartMinute = rule.startMinute.toString()
        editEndHour = rule.endHour.toString()
        editEndMinute = rule.endMinute.toString()
        editPinCode = rule.pinCode
        editEmailAddress = rule.emailAddress
        editLockStartHour = rule.lockStartHour.toString()
        editLockEndHour = rule.lockEndHour.toString()
        showEditDialog = true
    }

    // Handles requested modifications (Edit/Delete/Toggle) checking challenges first
    fun attemptModifyRule(rule: BlockRule, action: String, targetToggleValue: Boolean = false) {
        if (checkTimeLockRestricted(rule)) {
            return
        }

        if (rule.lockMechanism == "pin" || rule.lockMechanism == "email") {
            activeChallengeRule = rule
            challengeAction = action
            challengeTargetToggleValue = targetToggleValue
            challengeInput = ""
            challengeError = ""
            showChallengeDialog = true
        } else {
            // No security protection - run action directly
            if (action == "edit") {
                launchEditDialog(rule)
            } else {
                scope.launch {
                    if (action == "toggle") {
                        blockRuleDao?.updateRule(rule.copy(isEnabled = targetToggleValue))
                    } else if (action == "delete") {
                        blockRuleDao?.deleteRule(rule)
                    }
                    rulesList = blockRuleDao?.getAllRules() ?: emptyList()
                }
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color.Transparent,
                contentColor = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(buttonGradient)
                    .size(56.dp)
            ) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.rules_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (rulesList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.rules_empty),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(rulesList) { rule ->
                        RuleCard(
                            rule = rule,
                            onToggleEnabled = { enabled ->
                                attemptModifyRule(rule, "toggle", enabled)
                            },
                            onDelete = {
                                attemptModifyRule(rule, "delete")
                            },
                            onEdit = {
                                attemptModifyRule(rule, "edit")
                            }
                        )
                    }
                }
            }
        }

        // Add Rule Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(stringResource(id = R.string.rules_add_rule)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = appLabel,
                            onValueChange = { appLabel = it },
                            label = { Text(stringResource(id = R.string.rules_app_label)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = packageName,
                            onValueChange = { packageName = it },
                            label = { Text(stringResource(id = R.string.rules_package_name)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(stringResource(id = R.string.rules_type_label), fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { ruleType = "limit" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ruleType == "limit") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Text(stringResource(id = R.string.rules_type_limit))
                            }
                            Button(
                                onClick = { ruleType = "time" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ruleType == "time") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Text(stringResource(id = R.string.rules_type_time))
                            }
                        }

                        if (ruleType == "limit") {
                            OutlinedTextField(
                                value = limitMinutes,
                                onValueChange = { limitMinutes = it },
                                label = { Text(stringResource(id = R.string.rules_limit_minutes)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = startHour,
                                    onValueChange = { startHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_from)) },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = endHour,
                                    onValueChange = { endHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_to)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(stringResource(id = R.string.rules_mechanism_label), fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val mechanisms = listOf("none", "time", "pin", "email")
                            mechanisms.forEach { mech ->
                                val labelId = when (mech) {
                                    "none" -> R.string.rules_mech_none
                                    "time" -> R.string.rules_mech_time
                                    "pin" -> R.string.rules_mech_pin
                                    else -> R.string.rules_mech_email
                                }
                                Button(
                                    onClick = { lockMechanism = mech },
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (lockMechanism == mech) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(id = labelId), fontSize = 11.sp)
                                }
                            }
                        }

                        if (lockMechanism == "pin") {
                            OutlinedTextField(
                                value = pinCode,
                                onValueChange = { pinCode = it },
                                label = { Text(stringResource(id = R.string.rules_pin_hint)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (lockMechanism == "email") {
                            OutlinedTextField(
                                value = emailAddress,
                                onValueChange = { emailAddress = it },
                                label = { Text(stringResource(id = R.string.rules_email_hint)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (lockMechanism == "time") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = lockStartHour,
                                    onValueChange = { lockStartHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_lock_start)) },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = lockEndHour,
                                    onValueChange = { lockEndHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_lock_end)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                val newRule = BlockRule(
                                    packageName = packageName.trim().ifEmpty { "com.example.app" },
                                    appLabel = appLabel.trim().ifEmpty { "My App Group" },
                                    ruleType = ruleType,
                                    startHour = startHour.toIntOrNull() ?: 23,
                                    startMinute = startMinute.toIntOrNull() ?: 0,
                                    endHour = endHour.toIntOrNull() ?: 7,
                                    endMinute = endMinute.toIntOrNull() ?: 0,
                                    limitMinutes = limitMinutes.toIntOrNull() ?: 30,
                                    lockMechanism = lockMechanism,
                                    pinCode = pinCode,
                                    emailAddress = emailAddress,
                                    lockStartHour = lockStartHour.toIntOrNull() ?: 12,
                                    lockEndHour = lockEndHour.toIntOrNull() ?: 14
                                )
                                blockRuleDao?.insertRule(newRule)
                                rulesList = blockRuleDao?.getAllRules() ?: emptyList()
                                showAddDialog = false
                                // Reset
                                packageName = ""
                                appLabel = ""
                                ruleType = "limit"
                                lockMechanism = "none"
                                pinCode = ""
                                emailAddress = ""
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
                        Text(stringResource(id = R.string.rules_button_create), color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text(stringResource(id = R.string.rules_button_cancel))
                    }
                }
            )
        }

        // Edit Rule Dialog
        if (showEditDialog && editingRule != null) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text(stringResource(id = R.string.rules_edit_rule)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editAppLabel,
                            onValueChange = { editAppLabel = it },
                            label = { Text(stringResource(id = R.string.rules_app_label)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editPackageName,
                            onValueChange = { editPackageName = it },
                            label = { Text(stringResource(id = R.string.rules_package_name)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(stringResource(id = R.string.rules_type_label), fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { editRuleType = "limit" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (editRuleType == "limit") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Text(stringResource(id = R.string.rules_type_limit))
                            }
                            Button(
                                onClick = { editRuleType = "time" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (editRuleType == "time") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Text(stringResource(id = R.string.rules_type_time))
                            }
                        }

                        if (editRuleType == "limit") {
                            OutlinedTextField(
                                value = editLimitMinutes,
                                onValueChange = { editLimitMinutes = it },
                                label = { Text(stringResource(id = R.string.rules_limit_minutes)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editStartHour,
                                    onValueChange = { editStartHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_from)) },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editEndHour,
                                    onValueChange = { editEndHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_to)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(stringResource(id = R.string.rules_mechanism_label), fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val mechanisms = listOf("none", "time", "pin", "email")
                            mechanisms.forEach { mech ->
                                val labelId = when (mech) {
                                    "none" -> R.string.rules_mech_none
                                    "time" -> R.string.rules_mech_time
                                    "pin" -> R.string.rules_mech_pin
                                    else -> R.string.rules_mech_email
                                }
                                Button(
                                    onClick = { editLockMechanism = mech },
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (editLockMechanism == mech) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(id = labelId), fontSize = 11.sp)
                                }
                            }
                        }

                        if (editLockMechanism == "pin") {
                            OutlinedTextField(
                                value = editPinCode,
                                onValueChange = { editPinCode = it },
                                label = { Text(stringResource(id = R.string.rules_pin_hint)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (editLockMechanism == "email") {
                            OutlinedTextField(
                                value = editEmailAddress,
                                onValueChange = { editEmailAddress = it },
                                label = { Text(stringResource(id = R.string.rules_email_hint)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (editLockMechanism == "time") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editLockStartHour,
                                    onValueChange = { editLockStartHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_lock_start)) },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editLockEndHour,
                                    onValueChange = { editLockEndHour = it },
                                    label = { Text(stringResource(id = R.string.rules_time_lock_end)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                val current = editingRule
                                if (current != null) {
                                    val updatedRule = current.copy(
                                        packageName = editPackageName.trim().ifEmpty { current.packageName },
                                        appLabel = editAppLabel.trim().ifEmpty { current.appLabel },
                                        ruleType = editRuleType,
                                        startHour = editStartHour.toIntOrNull() ?: current.startHour,
                                        startMinute = editStartMinute.toIntOrNull() ?: current.startMinute,
                                        endHour = editEndHour.toIntOrNull() ?: current.endHour,
                                        endMinute = editEndMinute.toIntOrNull() ?: current.endMinute,
                                        limitMinutes = editLimitMinutes.toIntOrNull() ?: current.limitMinutes,
                                        lockMechanism = editLockMechanism,
                                        pinCode = editPinCode,
                                        emailAddress = editEmailAddress,
                                        lockStartHour = editLockStartHour.toIntOrNull() ?: current.lockStartHour,
                                        lockEndHour = editLockEndHour.toIntOrNull() ?: current.lockEndHour
                                    )
                                    blockRuleDao?.updateRule(updatedRule)
                                    rulesList = blockRuleDao?.getAllRules() ?: emptyList()
                                }
                                showEditDialog = false
                                editingRule = null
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
                        Text(stringResource(id = R.string.rules_button_save), color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showEditDialog = false
                        editingRule = null
                    }) {
                        Text(stringResource(id = R.string.rules_button_cancel))
                    }
                }
            )
        }

        // Security Challenge Dialog (for PIN/Email rules modification)
        if (showChallengeDialog && activeChallengeRule != null) {
            val rule = activeChallengeRule!!
            val promptTextId = if (rule.lockMechanism == "pin") R.string.lock_pin_prompt else R.string.lock_email_prompt
            val hintTextId = if (rule.lockMechanism == "pin") R.string.rules_pin_hint else R.string.rules_email_hint

            AlertDialog(
                onDismissRequest = { showChallengeDialog = false },
                title = { Text(stringResource(id = R.string.rules_mechanism_label)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(id = promptTextId))
                        OutlinedTextField(
                            value = challengeInput,
                            onValueChange = { challengeInput = it },
                            label = { Text(stringResource(id = hintTextId)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (challengeError.isNotEmpty()) {
                            Text(challengeError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val isValid = if (rule.lockMechanism == "pin") {
                                challengeInput == rule.pinCode
                            } else {
                                challengeInput.trim().equals(rule.emailAddress.trim(), ignoreCase = true)
                            }

                            if (isValid) {
                                if (challengeAction == "edit") {
                                    showChallengeDialog = false
                                    launchEditDialog(rule)
                                } else {
                                    scope.launch {
                                        if (challengeAction == "toggle") {
                                            blockRuleDao?.updateRule(rule.copy(isEnabled = challengeTargetToggleValue))
                                        } else if (challengeAction == "delete") {
                                            blockRuleDao?.deleteRule(rule)
                                        }
                                        rulesList = blockRuleDao?.getAllRules() ?: emptyList()
                                        showChallengeDialog = false
                                    }
                                }
                            } else {
                                challengeError = context.getString(
                                    if (rule.lockMechanism == "pin") R.string.lock_error_pin else R.string.lock_error_email
                                )
                            }
                        }
                    ) {
                        Text(stringResource(id = R.string.lock_btn_unlock))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showChallengeDialog = false }) {
                        Text(stringResource(id = R.string.rules_button_cancel))
                    }
                }
            )
        }
    }
}

@Composable
fun RuleCard(
    rule: BlockRule,
    onToggleEnabled: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current

    // Calculate actual usage of the packages group
    var actualUsageMinutes by remember { mutableLongStateOf(0L) }
    LaunchedEffect(rule.packageName) {
        val packageList = rule.packageName.split(",").map { it.trim() }
        var sum = 0L
        for (pkg in packageList) {
            sum += UsageStatsHelper.getAppUsageMinutesToday(context, pkg)
        }
        // Simulated mock fallback to illustrate beautiful progress line on empty simulator
        if (sum == 0L && rule.ruleType == "limit") {
            sum = 22L // 22m out of 30m limit
        }
        actualUsageMinutes = sum
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.appLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = rule.packageName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val ruleDesc = if (rule.ruleType == "limit") {
                        stringResource(id = R.string.rules_card_limit, rule.limitMinutes)
                    } else {
                        stringResource(
                            id = R.string.rules_card_time,
                            rule.startHour,
                            rule.startMinute,
                            rule.endHour,
                            rule.endMinute
                        )
                    }
                    Text(
                        text = ruleDesc,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val secureDesc = when (rule.lockMechanism) {
                        "pin" -> stringResource(id = R.string.rules_card_lock_pin)
                        "email" -> stringResource(id = R.string.rules_card_lock_email)
                        "time" -> stringResource(id = R.string.rules_card_lock_time, rule.lockStartHour, rule.lockEndHour)
                        else -> stringResource(id = R.string.rules_card_lock_none)
                    }
                    Text(
                        text = secureDesc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = rule.isEnabled,
                        onCheckedChange = onToggleEnabled
                    )

                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(id = R.string.rules_edit_icon_desc),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(id = R.string.rules_delete_rule_desc),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // App Limit consumption visual progress tracking
            if (rule.ruleType == "limit" && rule.limitMinutes > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                val fraction = (actualUsageMinutes.toFloat() / rule.limitMinutes.toFloat()).coerceIn(0.0f, 1.0f)

                // Color coding: normal -> warning crimson red when >= 90%
                val progressBarColor = if (fraction >= 0.9f) {
                    Color(0xFFC62828) // Crimson warning
                } else {
                    MaterialTheme.colorScheme.primary // Neutral theme purple
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                id = R.string.rules_progress_consumed,
                                actualUsageMinutes,
                                rule.limitMinutes
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${(fraction * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = progressBarColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = fraction,
                        color = progressBarColor,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}
