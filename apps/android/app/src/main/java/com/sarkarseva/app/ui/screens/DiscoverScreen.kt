package com.sarkarseva.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sarkarseva.app.core.AppLocale
import com.sarkarseva.app.core.LocalizedCopy
import com.sarkarseva.app.core.ReferenceData
import com.sarkarseva.app.ui.components.StatusPill
import com.sarkarseva.app.ui.theme.SevaColors
import com.sarkarseva.app.ui.viewmodel.MainViewModel
import com.sarkarseva.app.ui.viewmodel.ProfileMatchingUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    vm: MainViewModel,
    strings: LocalizedCopy,
    locale: AppLocale,
    state: ProfileMatchingUiState,
) {
    val context = LocalContext.current
    var showAdditional by remember { mutableStateOf(false) }
    var stateDropdownExpanded by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                vm.updatePromptText(spoken)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.discoverTitle, style = MaterialTheme.typography.headlineMedium)
                Text(strings.discoverLead, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Natural-language AI extraction card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                border = BorderStroke(1.dp, SevaColors.Line),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.describeLabel, style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = {
                            val langTag = when (locale) {
                                AppLocale.HI -> "hi-IN"
                                AppLocale.KN -> "kn-IN"
                                AppLocale.EN -> "en-IN"
                            }
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
                            }
                            runCatching { speechLauncher.launch(intent) }.onFailure {
                                Toast.makeText(context, "Voice input unavailable on this device", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Filled.Mic, contentDescription = "Voice input", tint = SevaColors.Primary)
                        }
                    }

                    OutlinedTextField(
                        value = state.promptText,
                        onValueChange = { vm.updatePromptText(it) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        placeholder = { Text(strings.describePlaceholder) },
                        shape = RoundedCornerShape(12.dp),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { vm.updatePromptText(strings.examplePrompt) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.tryExample)
                        }
                        Button(
                            onClick = { vm.extractFromPrompt() },
                            enabled = state.promptText.isNotBlank() && !state.extracting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Ink),
                        ) {
                            if (state.extracting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = androidx.compose.ui.graphics.Color.White,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(strings.findSchemes)
                            }
                        }
                    }
                }
            }
        }

        // Complete 12-field Citizen Profile Form & Confirmation
        item {
            val facts = state.draftFacts
            Card(
                colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                border = BorderStroke(1.dp, SevaColors.Line),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Your Citizen Details", style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            text = if (state.confirmed) "Confirmed" else "Draft",
                            containerColor = if (state.confirmed) SevaColors.EmeraldSoft else SevaColors.AmberSoft,
                            contentColor = if (state.confirmed) SevaColors.Emerald else SevaColors.Amber,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = facts.age?.toString().orEmpty(),
                            onValueChange = { raw ->
                                val parsed = raw.filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 120)
                                vm.updateDraftFacts { it.copy(age = parsed) }
                            },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        OutlinedTextField(
                            value = facts.familyIncomeInr?.toString().orEmpty(),
                            onValueChange = { raw ->
                                val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                                vm.updateDraftFacts { it.copy(familyIncomeInr = parsed) }
                            },
                            label = { Text("Annual Income (â‚¹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }

                    Text("Focus Category", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReferenceData.interestCategories.forEach { (key, label) ->
                            val selected = facts.category == key || facts.category.equals(label, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    vm.updateDraftFacts {
                                        it.copy(category = if (selected) null else key)
                                    }
                                },
                                label = { Text(label) },
                            )
                        }
                    }

                    // Expandable Additional Details
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdditional = !showAdditional },
                        color = SevaColors.SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "State, Occupation, Education, Social Category & More",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Icon(
                                imageVector = if (showAdditional) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                            )
                        }
                    }

                    AnimatedVisibility(visible = showAdditional) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = stateDropdownExpanded,
                                onExpandedChange = { stateDropdownExpanded = !stateDropdownExpanded },
                            ) {
                                OutlinedTextField(
                                    value = ReferenceData.stateName(facts.stateCode),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("State or Union Territory") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                ExposedDropdownMenu(
                                    expanded = stateDropdownExpanded,
                                    onDismissRequest = { stateDropdownExpanded = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Not set") },
                                        onClick = {
                                            vm.updateDraftFacts { it.copy(stateCode = null) }
                                            stateDropdownExpanded = false
                                        },
                                    )
                                    ReferenceData.states.forEach { (code, name) ->
                                        DropdownMenuItem(
                                            text = { Text("$name ($code)") },
                                            onClick = {
                                                vm.updateDraftFacts { it.copy(stateCode = code) }
                                                stateDropdownExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = facts.occupation.orEmpty(),
                                onValueChange = { raw ->
                                    vm.updateDraftFacts { it.copy(occupation = raw.ifBlank { null }) }
                                },
                                label = { Text("Occupation") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = facts.gender.orEmpty(),
                                    onValueChange = { raw ->
                                        vm.updateDraftFacts { it.copy(gender = raw.ifBlank { null }) }
                                    },
                                    label = { Text("Gender") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                OutlinedTextField(
                                    value = facts.socialCategory.orEmpty(),
                                    onValueChange = { raw ->
                                        vm.updateDraftFacts { it.copy(socialCategory = raw.ifBlank { null }) }
                                    },
                                    label = { Text("Social Category (e.g. SC/ST/OBC)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                            }

                            BooleanTriStateRow(
                                label = "Student",
                                value = facts.isStudent,
                                onSelect = { selected -> vm.updateDraftFacts { it.copy(isStudent = selected) } },
                            )

                            BooleanTriStateRow(
                                label = "Person with Disability",
                                value = facts.hasDisability,
                                onSelect = { selected -> vm.updateDraftFacts { it.copy(hasDisability = selected) } },
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = facts.landAreaAcres?.toString().orEmpty(),
                                    onValueChange = { raw ->
                                        vm.updateDraftFacts { it.copy(landAreaAcres = raw.toDoubleOrNull()) }
                                    },
                                    label = { Text("Land (Acres)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                            }

                            Text("Land Registration", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(null to "Unset", "yes" to "Yes", "no" to "No", "not_sure" to "Not sure").forEach { (v, l) ->
                                    FilterChip(
                                        selected = facts.landRegistration == v,
                                        onClick = { vm.updateDraftFacts { it.copy(landRegistration = v) } },
                                        label = { Text(l) },
                                    )
                                }
                            }
                        }
                    }

                    if (!state.profileError.isNullOrBlank()) {
                        Text(state.profileError, color = SevaColors.Crimson, style = MaterialTheme.typography.bodyMedium)
                    }

                    Button(
                        onClick = { vm.confirmProfileAndMatch(navigateToMatches = true) },
                        enabled = !state.confirming && !state.hydrating,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Primary),
                    ) {
                        if (state.confirming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = androidx.compose.ui.graphics.Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(strings.confirmAndMatch)
                        }
                    }

                    if (facts.hasAnyFact() || state.confirmed) {
                        OutlinedButton(
                            onClick = { vm.clearProfile() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(strings.clearProfile)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BooleanTriStateRow(
    label: String,
    value: Boolean?,
    onSelect: (Boolean?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null to "Unset", true to "Yes", false to "No").forEach { (v, text) ->
                FilterChip(
                    selected = value == v,
                    onClick = { onSelect(v) },
                    label = { Text(text) },
                )
            }
        }
    }
}
