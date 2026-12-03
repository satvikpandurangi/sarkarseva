package com.sarkarseva.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sarkarseva.app.core.AppLocale
import com.sarkarseva.app.core.AppStrings
import com.sarkarseva.app.ui.components.BrandHeader
import com.sarkarseva.app.ui.screens.AccountAuthDialog
import com.sarkarseva.app.ui.screens.AssistantSheet
import com.sarkarseva.app.ui.screens.BrowseScreen
import com.sarkarseva.app.ui.screens.DiscoverScreen
import com.sarkarseva.app.ui.screens.GuidanceDialog
import com.sarkarseva.app.ui.screens.HomeScreen
import com.sarkarseva.app.ui.screens.MatchesScreen
import com.sarkarseva.app.ui.screens.SavedScreen
import com.sarkarseva.app.ui.screens.SchemeDetailScreen
import com.sarkarseva.app.ui.theme.SarkarSevaTheme
import com.sarkarseva.app.ui.theme.SevaColors
import com.sarkarseva.app.ui.viewmodel.AppTab
import com.sarkarseva.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as SarkarSevaApplication
        setContent {
            SarkarSevaTheme {
                val vm: MainViewModel = viewModel(factory = MainViewModel.factory(app.container))
                SarkarSevaRoot(vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SarkarSevaRoot(vm: MainViewModel) {
    val locale by vm.locale.collectAsStateWithLifecycle()
    val strings = remember(locale) { AppStrings.forLocale(locale) }
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val assistantOpen by vm.assistantOpen.collectAsStateWithLifecycle()
    val authState by vm.authState.collectAsStateWithLifecycle()
    val catalogueState by vm.catalogueState.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val assistantState by vm.assistantState.collectAsStateWithLifecycle()
    val savedSchemes by vm.savedSchemes.collectAsStateWithLifecycle()

    if (catalogueState.activeDetail != null || catalogueState.detailLoading || catalogueState.detailError != null) {
        BackHandler { vm.closeSchemeDetail() }
        SchemeDetailScreen(
            vm = vm,
            locale = locale,
            strings = strings,
            detail = catalogueState.activeDetail,
            loading = catalogueState.detailLoading,
            error = catalogueState.detailError,
            savedSchemes = savedSchemes,
        )
    } else {
        val navItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = SevaColors.Primary,
            selectedTextColor = SevaColors.Primary,
            indicatorColor = Color(0xFFFFEDE0),
            unselectedIconColor = SevaColors.Ink,
            unselectedTextColor = SevaColors.MutedInk,
        )

        Scaffold(
            containerColor = SevaColors.CreamBg,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SevaColors.SurfaceWhite,
                        titleContentColor = SevaColors.Ink,
                        actionIconContentColor = SevaColors.Ink,
                    ),
                    title = { BrandHeader(strings.brandTagline) },
                    actions = {
                        IconButton(onClick = { vm.setAssistantOpen(true) }) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = strings.assistantTitle,
                                tint = SevaColors.Primary,
                            )
                        }
                        var langMenu by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { langMenu = true }) {
                                Text(
                                    text = locale.shortLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = SevaColors.Primary,
                                )
                            }
                            DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                                AppLocale.entries.forEach { entry ->
                                    DropdownMenuItem(
                                        text = { Text("${entry.label} (${entry.shortLabel})", color = SevaColors.Ink) },
                                        onClick = {
                                            vm.setLocale(entry)
                                            langMenu = false
                                        },
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { vm.setAuthDialogVisible(true) }) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = strings.accountTitle,
                                tint = if (authState.user != null) SevaColors.Emerald else SevaColors.Ink,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = SevaColors.SurfaceWhite,
                    tonalElevation = 4.dp,
                ) {
                    NavigationBarItem(
                        selected = currentTab == AppTab.HOME,
                        onClick = { vm.selectTab(AppTab.HOME) },
                        colors = navItemColors,
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(strings.navHome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.BROWSE,
                        onClick = { vm.selectTab(AppTab.BROWSE) },
                        colors = navItemColors,
                        icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        label = { Text(strings.navBrowse, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.DISCOVER,
                        onClick = { vm.selectTab(AppTab.DISCOVER) },
                        colors = navItemColors,
                        icon = { Icon(Icons.Filled.Tune, contentDescription = null) },
                        label = { Text(strings.navDiscover, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.MATCHES,
                        onClick = { vm.selectTab(AppTab.MATCHES) },
                        colors = navItemColors,
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
                        label = { Text(strings.navMatches, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.SAVED,
                        onClick = { vm.selectTab(AppTab.SAVED) },
                        colors = navItemColors,
                        icon = { Icon(Icons.Filled.Bookmark, contentDescription = null) },
                        label = { Text(strings.navSaved, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        vm = vm,
                        locale = locale,
                        strings = strings,
                        authState = authState,
                        profileState = profileState,
                        savedCount = savedSchemes.size,
                    )
                    AppTab.BROWSE -> BrowseScreen(
                        vm = vm,
                        locale = locale,
                        strings = strings,
                        state = catalogueState,
                        savedSchemes = savedSchemes,
                    )
                    AppTab.DISCOVER -> DiscoverScreen(
                        vm = vm,
                        strings = strings,
                        locale = locale,
                        state = profileState,
                    )
                    AppTab.MATCHES -> MatchesScreen(
                        vm = vm,
                        locale = locale,
                        strings = strings,
                        state = profileState,
                        savedSchemes = savedSchemes,
                    )
                    AppTab.SAVED -> SavedScreen(
                        vm = vm,
                        locale = locale,
                        strings = strings,
                        savedSchemes = savedSchemes,
                    )
                }
            }
        }
    }

    if (assistantOpen) {
        AssistantSheet(vm = vm, strings = strings, state = assistantState)
    }

    if (authState.dialogVisible) {
        AccountAuthDialog(vm = vm, strings = strings, state = authState)
    }

    profileState.guidance?.let { guidance ->
        GuidanceDialog(
            guidance = guidance,
            strings = strings,
            onDismiss = { vm.dismissGuidance() },
        )
    }
}
