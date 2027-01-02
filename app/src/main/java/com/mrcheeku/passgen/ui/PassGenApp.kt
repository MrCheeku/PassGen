package com.mrcheeku.passgen.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.mrcheeku.passgen.RemoteAppConfig
import com.mrcheeku.passgen.BuildConfig
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mrcheeku.passgen.ui.components.AddEditPasswordDialog
import com.mrcheeku.passgen.ui.screens.DashboardScreen
import com.mrcheeku.passgen.ui.screens.GeneratorScreen
import com.mrcheeku.passgen.ui.screens.MasterLockScreen
import com.mrcheeku.passgen.ui.screens.SettingsScreen
import com.mrcheeku.passgen.ui.screens.SplashScreen
import com.mrcheeku.passgen.ui.screens.TermsOfServiceScreen
import com.mrcheeku.passgen.ui.screens.VaultListScreen
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import com.mrcheeku.passgen.ui.theme.ElegantDarkBorder
import com.mrcheeku.passgen.ui.theme.PassGenTheme

enum class PassGenTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    VAULT("Vault", Icons.Filled.Lock, Icons.Outlined.Lock),
    GENERATOR("Generator", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun PassGenApp(
    viewModel: VaultViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    // Lock the vault whenever the app leaves the foreground. FLAG_SECURE
    // protects task previews; this observer also requires the PIN on return.
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.lockVault()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var currentTab by remember { mutableStateOf(PassGenTab.DASHBOARD) }
    var isSplashActive by remember { mutableStateOf(true) }
    val termsVersion = "1.0"
    val termsPrefs = remember(context) { context.getSharedPreferences("passgen_terms", android.content.Context.MODE_PRIVATE) }
    var hasAcceptedTerms by remember(termsPrefs) {
        mutableStateOf(termsPrefs.getString("accepted_version", null) == termsVersion)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    var updatePrompt by remember { mutableStateOf<RemoteAppConfig?>(null) }

    // Display reactive snackbar for copy, save, etc.
    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Fetch public app configuration at most once per 24 hours; cached values work offline.
    LaunchedEffect(Unit) {
        val remoteConfig = withContext(Dispatchers.IO) { RemoteAppConfig.load(context) }
        if (remoteConfig != null) {
            val updateAvailable = isVersionLower(BuildConfig.VERSION_NAME, remoteConfig.latestVersion)
            val updateRequired = isVersionLower(BuildConfig.VERSION_NAME, remoteConfig.minimumSupportedVersion)
            when {
                remoteConfig.maintenanceMode ->
                    snackbarHostState.showSnackbar("PassGen is temporarily under maintenance.")
                updateAvailable || updateRequired ->
                    updatePrompt = remoteConfig
                !remoteConfig.announcementMessage.isNullOrBlank() -> {
                    val announcement = listOfNotNull(remoteConfig.announcementTitle, remoteConfig.announcementMessage)
                        .joinToString(": ")
                    snackbarHostState.showSnackbar(announcement)
                }
            }
        }
    }

    PassGenTheme(appThemeSetting = state.appTheme) {
        if (isSplashActive) {
            SplashScreen(
                onSplashFinished = { isSplashActive = false }
            )
        } else if (!hasAcceptedTerms) {
            TermsOfServiceScreen(
                onAccept = {
                    termsPrefs.edit().putString("accepted_version", termsVersion).apply()
                    hasAcceptedTerms = true
                },
                onDecline = { (context as? Activity)?.finish() }
            )
        } else if (state.isMasterLockEnabled && !state.isVaultUnlocked) {
            MasterLockScreen(
                onUnlockAttempt = { pin -> viewModel.unlockVault(pin) },
                onLockoutRemainingMillis = { viewModel.getMasterLockRetryDelayMillis() }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        tonalElevation = 0.dp,
                        modifier = Modifier.drawBehind {
                            drawLine(
                                color = ElegantDarkBorder,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    ) {
                        for (tab in PassGenTab.entries) {
                            val isSelected = currentTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(text = tab.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.outline,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                },
                floatingActionButton = {
                    // Show FAB on Dashboard and Vault screens
                    if (currentTab == PassGenTab.DASHBOARD || currentTab == PassGenTab.VAULT) {
                        FloatingActionButton(
                            onClick = { viewModel.openAddDialog() },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("main_add_fab")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Password")
                        }
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "TabTransition"
                    ) { tab ->
                        when (tab) {
                            PassGenTab.DASHBOARD -> DashboardScreen(
                                state = state,
                                onNavigateToVault = { filter ->
                                    viewModel.setActiveFilter(filter)
                                    currentTab = PassGenTab.VAULT
                                },
                                onNavigateToGenerator = {
                                    currentTab = PassGenTab.GENERATOR
                                },
                                onAddPassword = { viewModel.openAddDialog() },
                                onCopyPassword = { pass -> viewModel.copyToClipboard(pass, "Password", isPassword = true) },
                                onCopyUsername = { user -> viewModel.copyToClipboard(user, "Username") },
                                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                                onEditItem = { item -> viewModel.openEditDialog(item) },
                                onDeleteItem = { item -> viewModel.deleteItem(item) }
                            )

                            PassGenTab.VAULT -> VaultListScreen(
                                state = state,
                                onSearchChange = { query -> viewModel.setSearchQuery(query) },
                                onFilterChange = { filter -> viewModel.setActiveFilter(filter) },
                                onSortChange = { sort -> viewModel.setSortOption(sort) },
                                onCopyPassword = { pass -> viewModel.copyToClipboard(pass, "Password", isPassword = true) },
                                onCopyUsername = { user -> viewModel.copyToClipboard(user, "Username") },
                                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                                onEditItem = { item -> viewModel.openEditDialog(item) },
                                onDeleteItem = { item -> viewModel.deleteItem(item) }
                            )

                            PassGenTab.GENERATOR -> GeneratorScreen(
                                generatedPassword = state.generatedPassword,
                                options = state.generatorOptions,
                                onOptionsChanged = { opts -> viewModel.updateGeneratorOptions(opts) },
                                onRegenerate = { viewModel.regeneratePassword() },
                                onCopy = { pass -> viewModel.copyToClipboard(pass, "Password", isPassword = true) },
                                onSaveToVault = { pass ->
                                    viewModel.openAddDialog(presetPassword = pass)
                                }
                            )

                            PassGenTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onEnableMasterLock = { pin -> viewModel.enableMasterLock(pin) },
                                onChangeMasterLock = { oldPin, newPin -> viewModel.changeMasterLock(oldPin, newPin) },
                                onDisableMasterLock = { pin -> viewModel.disableMasterLock(pin) },
                                onThemeSelected = { theme -> viewModel.setAppTheme(theme) },
                                onExportBackup = { passphrase -> viewModel.exportVault(passphrase) },
                                onImportBackup = { payload, passphrase -> viewModel.importVault(payload, passphrase) },
                                onClearAllData = { viewModel.clearAllVaultData() },
                                onCopyText = { text, label -> viewModel.copyToClipboard(text, label) },
                                onDocumentPickerActiveChanged = { active -> viewModel.setExternalDocumentPickerActive(active) }
                            )
                        }
                    }

                    // Add / Edit Credential Dialog
                    if (state.isAddEditSheetOpen) {
                        AddEditPasswordDialog(
                            item = state.editingItem,
                            onDismiss = { viewModel.closeAddEditDialog() },
                            onSave = { id, title, username, password, website, notes, isFavorite ->
                                viewModel.saveCredential(id, title, username, password, website, notes, isFavorite)
                            }
                        )
                    }
                }
            }
        }
        val pendingUpdate = updatePrompt
        if (pendingUpdate != null && !isSplashActive && hasAcceptedTerms) {
            val updateRequired = isVersionLower(BuildConfig.VERSION_NAME, pendingUpdate.minimumSupportedVersion)
            val updateUrl = pendingUpdate.updateUrl
                ?.trim()
                ?.let { candidate -> Uri.parse(candidate) }
                ?.takeIf {
                    it.scheme.equals("https", ignoreCase = true) &&
                        it.host.equals("github.com", ignoreCase = true) &&
                        it.path.orEmpty().startsWith("/MrCheeku/PassGen/releases")
                }
                ?.toString()

            AlertDialog(
                onDismissRequest = { if (!updateRequired) updatePrompt = null },
                title = {
                    Text(if (updateRequired) "Update required" else "Update available")
                },
                text = {
                    Text(
                        if (updateRequired) {
                            "PassGen v${pendingUpdate.minimumSupportedVersion} or later is required. Update PassGen to continue using the app."
                        } else {
                            "PassGen v${pendingUpdate.latestVersion} is available. Update now to get the latest improvements."
                        } + if (updateUrl == null) "\\nThe download link is not available right now." else ""
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = updateUrl != null,
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl)))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open the update link.", Toast.LENGTH_LONG).show()
                            }
                        }
                    ) {
                        Text("Download update")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            if (updateRequired) {
                                (context as? Activity)?.finish()
                            } else {
                                updatePrompt = null
                            }
                        }
                    ) {
                        Text(if (updateRequired) "Exit app" else "Later")
                    }
                }
            )
        }
    }
}

internal fun isVersionLower(currentVersion: String, targetVersion: String): Boolean {
    val current = currentVersion.trim().removePrefix("v").split(".")
        .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
    val target = targetVersion.trim().removePrefix("v").split(".")
        .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

    for (index in 0 until maxOf(current.size, target.size)) {
        val currentPart = current.getOrElse(index) { 0 }
        val targetPart = target.getOrElse(index) { 0 }
        if (currentPart != targetPart) return currentPart < targetPart
    }
    return false
}
