package cz.digitalhygiene.helper.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.digitalhygiene.helper.R
import cz.digitalhygiene.helper.service.AppLockAccessibilityService
import cz.digitalhygiene.helper.ui.theme.DigitalHygieneTheme
import java.util.Calendar

class LockScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val ruleId = intent.getLongExtra("RULE_ID", -1)
        val appLabel = intent.getStringExtra("APP_LABEL") ?: "Aplikace"
        val lockMechanism = intent.getStringExtra("LOCK_MECHANISM") ?: "none"
        val pinCode = intent.getStringExtra("PIN_CODE") ?: ""
        val emailAddress = intent.getStringExtra("EMAIL_ADDRESS") ?: ""
        val lockStartHour = intent.getIntExtra("LOCK_START_HOUR", 12)
        val lockEndHour = intent.getIntExtra("LOCK_END_HOUR", 14)

        setContent {
            DigitalHygieneTheme {
                LockScreenContent(
                    appLabel = appLabel,
                    lockMechanism = lockMechanism,
                    pinCode = pinCode,
                    emailAddress = emailAddress,
                    lockStartHour = lockStartHour,
                    lockEndHour = lockEndHour,
                    onUnlockSuccess = {
                        if (ruleId != -1L) {
                            AppLockAccessibilityService.bypassRule(ruleId)
                        }
                        finish()
                    },
                    onGoHome = {
                        val startMain = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(startMain)
                        finish()
                    }
                )
            }
        }
    }

    override fun onBackPressed() {
        val startMain = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(startMain)
        finish()
    }
}

@Composable
fun LockScreenContent(
    appLabel: String,
    lockMechanism: String,
    pinCode: String,
    emailAddress: String,
    lockStartHour: Int,
    lockEndHour: Int,
    onUnlockSuccess: () -> Unit,
    onGoHome: () -> Unit
) {
    var pinValue by remember { mutableStateOf("") }
    var emailValue by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val errorPinMsg = stringResource(id = R.string.lock_error_pin)
    val errorEmailMsg = stringResource(id = R.string.lock_error_email)
    val errorTimeMsg = stringResource(id = R.string.lock_error_time_lock_failed)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.lock_blocked_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = stringResource(id = R.string.lock_blocked_desc, appLabel),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            when (lockMechanism) {
                "pin" -> {
                    Text(text = stringResource(id = R.string.lock_pin_prompt))
                    OutlinedTextField(
                        value = pinValue,
                        onValueChange = { pinValue = it },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )
                    Button(
                        onClick = {
                            if (pinValue == pinCode) {
                                onUnlockSuccess()
                            } else {
                                errorMessage = errorPinMsg
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(id = R.string.lock_btn_unlock))
                    }
                }
                "email" -> {
                    Text(text = stringResource(id = R.string.lock_email_prompt))
                    OutlinedTextField(
                        value = emailValue,
                        onValueChange = { emailValue = it },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )
                    Button(
                        onClick = {
                            if (emailValue.trim().equals(emailAddress.trim(), ignoreCase = true)) {
                                onUnlockSuccess()
                            } else {
                                errorMessage = errorEmailMsg
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(id = R.string.lock_btn_unlock))
                    }
                }
                "time" -> {
                    Text(
                        text = stringResource(id = R.string.lock_time_lock_prompt),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.lock_time_lock_active_hours, lockStartHour, lockEndHour),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    Button(
                        onClick = {
                            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                            if (currentHour in lockStartHour until lockEndHour) {
                                onUnlockSuccess()
                            } else {
                                errorMessage = errorTimeMsg
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(id = R.string.lock_btn_unlock))
                    }
                }
                else -> {
                    Text(
                        text = stringResource(id = R.string.lock_no_unlock_method),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onGoHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.lock_btn_home))
            }
        }
    }
}
