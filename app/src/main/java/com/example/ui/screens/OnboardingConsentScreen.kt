package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.BentoAmberAccent
import com.example.ui.theme.BentoAmberContainer
import com.example.ui.theme.BentoAmberText
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCoralAccent
import com.example.ui.theme.BentoCoralContainer
import com.example.ui.theme.BentoCoralText
import com.example.ui.theme.BentoDarkForest
import com.example.ui.theme.BentoForestGreen
import com.example.ui.theme.BentoLavenderAccent
import com.example.ui.theme.BentoLavenderContainer
import com.example.ui.theme.BentoOliveContainer
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSkyAccent
import com.example.ui.theme.BentoSkyContainer
import com.example.ui.theme.BentoSkyText
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextSecondary

@Composable
fun OnboardingConsentScreen(
    lang: AppLanguage,
    onLanguageToggle: (AppLanguage) -> Unit,
    onConsentComplete: (userId: String, alias: String, deviceId: String) -> Unit
) {
    var userId by remember { mutableStateOf("USER-RESEARCH-01") }
    var alias by remember { mutableStateOf("Research Participant") }
    var deviceId by remember { mutableStateOf("AEROPIK-ESP32-9A4F") }
    var consentChecked by remember { mutableStateOf(false) }
    var privacyChecked by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Language Selector Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Language",
                    tint = BentoDarkForest,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                OutlinedButton(
                    onClick = {
                        onLanguageToggle(
                            if (lang == AppLanguage.ENGLISH) AppLanguage.ARABIC else AppLanguage.ENGLISH
                        )
                    },
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoDarkForest),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier.testTag("language_toggle_button")
                ) {
                    Text(
                        text = if (lang == AppLanguage.ENGLISH) "العربية (Arabic RTL)" else "English (LTR)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logo & Title
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(BentoSageContainer)
                    .border(2.dp, BentoForestGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.aeropik_icon_1788197820951),
                    contentDescription = "AEROPIK Logo",
                    modifier = Modifier.size(68.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = AppStrings.appTitle(lang),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = BentoTextDark,
                letterSpacing = 1.sp
            )

            Text(
                text = AppStrings.appSubtitle(lang),
                fontSize = 14.sp,
                color = BentoForestGreen,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Registration Form Bento Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (lang == AppLanguage.ENGLISH) "User & Device Registration" else "تسجيل المستخدم والجهاز",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = if (lang == AppLanguage.ENGLISH) "Privacy-conscious local architecture" else "بنية رقمية آمنة ومحلية لحماية الخصوصية",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = userId,
                        onValueChange = { userId = it },
                        label = { Text("User / Subject ID") },
                        modifier = Modifier.fillMaxWidth().testTag("input_user_id"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoForestGreen,
                            focusedLabelColor = BentoForestGreen,
                            unfocusedBorderColor = BentoBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = alias,
                        onValueChange = { alias = it },
                        label = { Text("Alias / Research Name") },
                        modifier = Modifier.fillMaxWidth().testTag("input_alias"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoForestGreen,
                            focusedLabelColor = BentoForestGreen,
                            unfocusedBorderColor = BentoBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = deviceId,
                        onValueChange = { deviceId = it },
                        label = { Text("AEROPIK Hardware BLE ID") },
                        modifier = Modifier.fillMaxWidth().testTag("input_device_id"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoForestGreen,
                            focusedLabelColor = BentoForestGreen,
                            unfocusedBorderColor = BentoBorder
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Medical & Scientific Disclaimer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoCoralContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = "Medical Notice",
                            tint = BentoCoralText,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.medicalDisclaimerTitle(lang),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = BentoCoralText
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = AppStrings.medicalDisclaimerText(lang),
                        fontSize = 12.sp,
                        color = BentoTextDark,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Consent Checkboxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = consentChecked,
                    onCheckedChange = { consentChecked = it },
                    colors = CheckboxDefaults.colors(checkedColor = BentoForestGreen),
                    modifier = Modifier.testTag("checkbox_medical_consent")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.ENGLISH)
                        "I understand this is an experimental research and monitoring tool and does not provide medical diagnosis."
                    else
                        "أفهم أن هذا التطبيق منصة أبحاث ومراقبة تجريبية ولا يقدم تشخيصاً طبياً.",
                    fontSize = 12.sp,
                    color = BentoTextDark
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = privacyChecked,
                    onCheckedChange = { privacyChecked = it },
                    colors = CheckboxDefaults.colors(checkedColor = BentoForestGreen),
                    modifier = Modifier.testTag("checkbox_privacy_consent")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.ENGLISH)
                        "I agree to local recording of experimental respiratory telemetry."
                    else
                        "أوافق على التسجيل المحلي لبيانات القياسات التنفسية للأبحاث.",
                    fontSize = 12.sp,
                    color = BentoTextDark
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (consentChecked && privacyChecked) {
                        onConsentComplete(userId, alias, deviceId)
                    }
                },
                enabled = consentChecked && privacyChecked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_enter_platform"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BentoDarkForest,
                    contentColor = Color.White,
                    disabledContainerColor = BentoBorder
                )
            ) {
                Text(
                    text = AppStrings.consentButton(lang),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
