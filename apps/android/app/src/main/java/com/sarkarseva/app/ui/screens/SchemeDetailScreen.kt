package com.sarkarseva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sarkarseva.app.core.AppLocale
import com.sarkarseva.app.core.LocalizedCopy
import com.sarkarseva.app.domain.model.CatalogueDetail
import com.sarkarseva.app.domain.model.CatalogueSummary
import com.sarkarseva.app.domain.model.SavedSchemeItem
import com.sarkarseva.app.ui.components.DisclaimerCard
import com.sarkarseva.app.ui.components.OfficialLinksRow
import com.sarkarseva.app.ui.components.SaveIconButton
import com.sarkarseva.app.ui.components.StatusPill
import com.sarkarseva.app.ui.theme.SevaColors
import com.sarkarseva.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeDetailScreen(
    vm: MainViewModel,
    locale: AppLocale,
    strings: LocalizedCopy,
    detail: CatalogueDetail?,
    loading: Boolean,
    error: String?,
    savedSchemes: List<SavedSchemeItem>,
) {
    Scaffold(
        containerColor = SevaColors.CreamBg,
        topBar = {
            TopAppBar(
                title = { Text(strings.schemeDetailsTitle, maxLines = 1) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SevaColors.SurfaceWhite),
                navigationIcon = {
                    IconButton(onClick = { vm.closeSchemeDetail() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel)
                    }
                },
                actions = {
                    if (detail != null) {
                        val isSaved = savedSchemes.any { it.slug == detail.slug }
                        SaveIconButton(
                            saved = isSaved,
                            onToggle = {
                                vm.toggleSavedCatalogue(
                                    CatalogueSummary(
                                        slug = detail.slug,
                                        name = detail.name,
                                        category = detail.category,
                                        governmentLevel = detail.governmentLevel,
                                        summary = detail.summary,
                                        verificationStatus = detail.verificationStatus,
                                        schemeUrl = detail.schemeUrl,
                                        portalUrls = detail.portalUrls,
                                    )
                                )
                            },
                        )
                    }
                },
            )
        },
    ) { padding ->
        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(color = SevaColors.Primary)
                        Text(strings.loadingSchemes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            error != null || detail == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                ) {
                    Text(error ?: strings.unavailableText, color = SevaColors.Crimson)
                }
            }
            else -> {
                val levelLabel = if (detail.governmentLevel == "central") strings.central else strings.state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = levelLabel,
                            containerColor = SevaColors.SurfaceMuted,
                            contentColor = SevaColors.Ink,
                        )
                        StatusPill(
                            text = detail.category,
                            containerColor = SevaColors.EmeraldSoft,
                            contentColor = SevaColors.Emerald,
                        )
                        StatusPill(
                            text = strings.unverifiedBadge,
                            containerColor = SevaColors.AmberSoft,
                            contentColor = SevaColors.Amber,
                        )
                    }

                    Text(detail.name, style = MaterialTheme.typography.headlineMedium)

                    OfficialLinksRow(
                        schemeUrl = detail.schemeUrl,
                        portalUrls = detail.portalUrls,
                        schemeButtonLabel = strings.openSchemeLink,
                        portalButtonLabel = strings.openOfficialPortal,
                    )

                    DetailSectionCard(strings.overviewHeading, detail.summary)
                    if (detail.benefits.isNotBlank()) {
                        DetailSectionCard(strings.benefitsHeading, detail.benefits)
                    }
                    if (detail.eligibility.isNotBlank()) {
                        DetailSectionCard(strings.eligibilityHeading, detail.eligibility)
                    }
                    if (detail.documents.isNotBlank()) {
                        DetailSectionCard(strings.documentsHeading, detail.documents)
                    }
                    if (detail.application.isNotBlank()) {
                        DetailSectionCard(strings.applicationHeading, detail.application)
                    }

                    DisclaimerCard(strings.disclaimer)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SevaColors.SurfaceWhite),
        border = BorderStroke(1.dp, SevaColors.Line),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SevaColors.Primary)
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
