package com.sarkarseva.app.ui.screens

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarkarseva.app.core.AppStrings
import com.sarkarseva.app.core.ReferenceData
import com.sarkarseva.app.ui.components.DisclaimerCard
import com.sarkarseva.app.ui.components.StatusPill
import com.sarkarseva.app.ui.theme.SevaColors
import com.sarkarseva.app.ui.viewmodel.AppTab
import com.sarkarseva.app.ui.viewmodel.AuthUiState
import com.sarkarseva.app.ui.viewmodel.CatalogueUiState
import com.sarkarseva.app.ui.viewmodel.MainViewModel
import com.sarkarseva.app.ui.viewmodel.ProfileMatchingUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    strings: com.sarkarseva.app.core.LocalizedCopy,
    authState: AuthUiState,
    profileState: ProfileMatchingUiState,
    catalogueState: CatalogueUiState,
    savedCount: Int,
) {
    var quickQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                border = BorderStroke(1.dp, SevaColors.Line),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.heroEyebrow,
                        style = MaterialTheme.typography.labelMedium,
                        color = SevaColors.Primary,
                    )
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = quickQuery,
                        onValueChange = { quickQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(strings.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SevaColors.Primary,
                            unfocusedBorderColor = SevaColors.Line,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { vm.searchCatalogueAndNavigate(query = quickQuery) }
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { vm.searchCatalogueAndNavigate(query = quickQuery) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Primary),
                        ) {
                            Text(strings.searchButton)
                        }
                        OutlinedButton(
                            onClick = { vm.setAssistantOpen(true) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SevaColors.Ink),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.assistantTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Account & Profile Sync Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                border = BorderStroke(1.dp, SevaColors.Line),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (profileState.confirmed) Icons.Filled.CheckCircle else Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = if (profileState.confirmed) SevaColors.Emerald else SevaColors.Primary,
                                modifier = Modifier.size(26.dp),
                            )
                            Column {
                                Text(
                                    text = authState.user?.name ?: "Citizen Profile",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                val subtitle = when {
                                    profileState.hydrating -> "Restoring saved profile..."
                                    profileState.confirmed -> "Profile confirmed â€¢ Ready for matches"
                                    profileState.draftFacts.hasAnyFact() -> "Draft details ready to confirm"
                                    authState.user != null -> "Signed in â€¢ Synced with account"
                                    else -> "Sign in to sync profile across web & app"
                                }
                                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (authState.user == null) {
                            OutlinedButton(onClick = { vm.setAuthDialogVisible(true) }) {
                                Text(strings.signIn)
                            }
                        } else {
                            StatusPill("Synced", SevaColors.EmeraldSoft, SevaColors.Emerald)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                if (profileState.confirmed) vm.selectTab(AppTab.MATCHES)
                                else vm.selectTab(AppTab.DISCOVER)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SevaColors.Ink),
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (profileState.confirmed) strings.navMatches else strings.createProfileAction,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = { vm.selectTab(AppTab.SAVED) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("${strings.navSaved} ($savedCount)")
                        }
                    }
                }
            }
        }

        // Category Browse Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Explore by category",
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReferenceData.catalogueCategories.take(8).forEach { cat ->
                        AssistChip(
                            onClick = { vm.searchCatalogueAndNavigate(query = "", category = cat) },
                            label = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        }

        // Featured Live Schemes Preview
        if (catalogueState.items.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Featured live schemes (${catalogueState.total})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Surface(
                            modifier = Modifier.clickable { vm.selectTab(AppTab.BROWSE) },
                            color = Color.Transparent,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("See all", color = SevaColors.Primary, fontWeight = FontWeight.SemiBold)
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = SevaColors.Primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    catalogueState.items.take(3).forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.openSchemeDetail(item.slug) },
                            colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
                            border = BorderStroke(1.dp, SevaColors.Line),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusPill(
                                        text = item.governmentLevel.replaceFirstChar { it.uppercase() },
                                        containerColor = SevaColors.SurfaceMuted,
                                        contentColor = SevaColors.Ink,
                                    )
                                    StatusPill(
                                        text = item.category,
                                        containerColor = SevaColors.EmeraldSoft,
                                        contentColor = SevaColors.Emerald,
                                    )
                                }
                                Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(item.summary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        item {
            DisclaimerCard(strings.disclaimer)
        }
    }
}
