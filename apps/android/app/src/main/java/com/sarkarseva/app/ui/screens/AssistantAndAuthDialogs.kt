package com.sarkarseva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.sarkarseva.app.core.LocalizedCopy
import com.sarkarseva.app.domain.model.GuidanceResponse
import com.sarkarseva.app.ui.components.DisclaimerCard
import com.sarkarseva.app.ui.components.OfficialLinksRow
import com.sarkarseva.app.ui.theme.SevaColors
import com.sarkarseva.app.ui.viewmodel.AssistantUiState
import com.sarkarseva.app.ui.viewmodel.AuthUiState
import com.sarkarseva.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssistantSheet(
    vm: MainViewModel,
    strings: LocalizedCopy,
    state: AssistantUiState,
) {
    ModalBottomSheet(
        onDismissRequest = { vm.setAssistantOpen(false) },
        containerColor = SevaColors.CreamBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.assistantTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(strings.assistantSubtitle, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { vm.setAssistantOpen(false) }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close assistant")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    "Scholarship for female college students",
                    "Farmer PM-KISAN crop support",
                    "Housing subsidy for low income",
                ).forEach { sample ->
                    AssistChip(
                        onClick = { vm.askAssistant(sample) },
                        label = { Text(sample) },
                    )
                }
            }

            OutlinedTextField(
                value = state.question,
                onValueChange = { vm.updateAssistantQuestion(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.assistantPlaceholder) },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
            )

            Button(
                onClick = { vm.askAssistant() },
                enabled = state.question.isNotBlank() && !state.loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Primary),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (state.loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = androidx.compose.ui.graphics.Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(strings.askButton)
                }
            }

            if (!state.error.isNullOrBlank()) {
                Text(state.error, color = SevaColors.Crimson)
            }

            state.response?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                    border = BorderStroke(1.dp, SevaColors.Line),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(res.answer, style = MaterialTheme.typography.bodyLarge)
                        res.sources.forEach { src ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        vm.setAssistantOpen(false)
                                        vm.openSchemeDetail(src.slug)
                                    },
                                colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceMuted),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(src.name, style = MaterialTheme.typography.titleMedium)
                                    Text(src.excerpt, style = MaterialTheme.typography.bodyMedium, maxLines = 4)
                                    OfficialLinksRow(
                                        schemeUrl = src.schemeUrl,
                                        portalUrls = src.portalUrls,
                                        schemeButtonLabel = strings.openSchemeLink,
                                        portalButtonLabel = strings.openOfficialPortal,
                                    )
                                }
                            }
                        }
                        if (res.notice.isNotBlank()) {
                            DisclaimerCard(res.notice)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun AccountAuthDialog(
    vm: MainViewModel,
    strings: LocalizedCopy,
    state: AuthUiState,
) {
    Dialog(onDismissRequest = { vm.setAuthDialogVisible(false) }) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val user = state.user
                if (user != null) {
                    Text("Citizen Account", style = MaterialTheme.typography.headlineMedium)
                    Text(user.name, style = MaterialTheme.typography.titleMedium)
                    Text(user.email, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Your profile is synced with SarkarSeva's PostgreSQL account database across web and Android.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = {
                            vm.signOut()
                            vm.setAuthDialogVisible(false)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Crimson),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(strings.signOut)
                    }
                    OutlinedButton(
                        onClick = { vm.setAuthDialogVisible(false) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Close")
                    }
                } else {
                    var selectedTab by remember { mutableIntStateOf(0) }
                    var name by remember { mutableStateOf("") }
                    var email by remember { mutableStateOf("") }
                    var password by remember { mutableStateOf("") }
                    var confirmPassword by remember { mutableStateOf("") }

                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text(strings.signIn) },
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text(strings.signUp) },
                        )
                    }

                    if (selectedTab == 1) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                    )
                    if (selectedTab == 1) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }

                    if (!state.error.isNullOrBlank()) {
                        Text(state.error, color = SevaColors.Crimson, style = MaterialTheme.typography.bodyMedium)
                    }

                    Button(
                        onClick = {
                            if (selectedTab == 0) vm.signIn(email, password)
                            else vm.signUp(name, email, password, confirmPassword)
                        },
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Primary),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        if (state.busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = androidx.compose.ui.graphics.Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(if (selectedTab == 0) strings.signIn else strings.signUp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuidanceDialog(
    guidance: GuidanceResponse,
    strings: LocalizedCopy,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(guidance.schemeName, style = MaterialTheme.typography.titleLarge)
                OfficialLinksRow(
                    schemeUrl = null,
                    portalUrls = listOf(guidance.officialApplicationUrl),
                    schemeButtonLabel = strings.openSchemeLink,
                    portalButtonLabel = strings.openOfficialPortal,
                )
                if (guidance.documents.isNotEmpty()) {
                    Text("Documents Checklist", style = MaterialTheme.typography.titleMedium, color = SevaColors.Primary)
                    guidance.documents.forEach { doc ->
                        Text("â€¢ ${doc.name} (${doc.status})", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (guidance.steps.isNotEmpty()) {
                    Text("Application Steps", style = MaterialTheme.typography.titleMedium, color = SevaColors.Primary)
                    guidance.steps.forEach { step ->
                        Text("${step.stepNumber}. ${step.instruction}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                DisclaimerCard(guidance.disclaimer.ifBlank { strings.disclaimer })
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
