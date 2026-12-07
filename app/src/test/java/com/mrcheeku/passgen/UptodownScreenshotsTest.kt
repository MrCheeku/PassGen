package com.mrcheeku.passgen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.mrcheeku.passgen.data.VaultItem
import com.mrcheeku.passgen.security.PasswordGenerator
import com.mrcheeku.passgen.security.PasswordHealthAnalyzer
import com.mrcheeku.passgen.ui.VaultUiState
import com.mrcheeku.passgen.ui.screens.DashboardScreen
import com.mrcheeku.passgen.ui.screens.GeneratorScreen
import com.mrcheeku.passgen.ui.screens.MasterLockScreen
import com.mrcheeku.passgen.ui.screens.SettingsScreen
import com.mrcheeku.passgen.ui.screens.VaultListScreen
import com.mrcheeku.passgen.ui.theme.PassGenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class UptodownScreenshotsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val demoItems = listOf(
        VaultItem(
            id = 1,
            title = "Personal Email",
            username = "demo@example.com",
            password = "M9!rQ2@vP7#tL4",
            website = "mail.example.com",
            notes = "",
            isFavorite = true
        ),
        VaultItem(
            id = 2,
            title = "Shopping Account",
            username = "shop-demo@example.com",
            password = "welcome123",
            website = "shop.example.com",
            notes = ""
        ),
        VaultItem(
            id = 3,
            title = "Community Forum",
            username = "member@example.com",
            password = "welcome123",
            website = "community.example.com",
            notes = ""
        )
    )

    private val demoState: VaultUiState
        get() = VaultUiState(
            items = demoItems,
            filteredItems = demoItems,
            healthReport = PasswordHealthAnalyzer.analyze(demoItems),
            isMasterLockEnabled = true,
            appTheme = "dark",
            generatedPassword = "M9!rQ2@vP7#tL4",
            generatorOptions = PasswordGenerator.GeneratorOptions(
                length = 16,
                includeUppercase = true,
                includeLowercase = true,
                includeNumbers = true,
                includeSymbols = true
            )
        )

    @Test
    fun dashboardScreenshot() {
        captureScreen("dashboard", ScreenshotTab.DASHBOARD) {
            DashboardScreen(
                state = demoState,
                onNavigateToVault = {},
                onNavigateToGenerator = {},
                onAddPassword = {},
                onCopyPassword = {},
                onCopyUsername = {},
                onToggleFavorite = {},
                onEditItem = {},
                onDeleteItem = {}
            )
        }
    }

    @Test
    fun generatorScreenshot() {
        captureScreen("generator", ScreenshotTab.GENERATOR) {
            GeneratorScreen(
                generatedPassword = demoState.generatedPassword,
                options = demoState.generatorOptions,
                onOptionsChanged = {},
                onRegenerate = {},
                onCopy = {},
                onSaveToVault = {}
            )
        }
    }

    @Test
    fun vaultScreenshot() {
        captureScreen("vault", ScreenshotTab.VAULT) {
            VaultListScreen(
                state = demoState,
                onSearchChange = {},
                onFilterChange = {},
                onSortChange = {},
                onCopyPassword = {},
                onCopyUsername = {},
                onToggleFavorite = {},
                onEditItem = {},
                onDeleteItem = {}
            )
        }
    }

    @Test
    fun settingsScreenshot() {
        captureScreen("settings", ScreenshotTab.SETTINGS) {
            SettingsScreen(
                state = demoState,
                onEnableMasterLock = { true },
                onChangeMasterLock = { _, _ -> true },
                onDisableMasterLock = { true },
                onThemeSelected = {},
                onExportBackup = { Result.success("") },
                onImportBackup = { _, _ -> Result.success(0) },
                onClearAllData = {},
                onCopyText = { _, _ -> }
            )
        }
    }

    @Test
    fun masterPinScreenshot() {
        captureScreen("master-pin", ScreenshotTab.SETTINGS, showNavigationBar = false) {
            MasterLockScreen(
                onUnlockAttempt = { false },
                onLockoutRemainingMillis = { 0L }
            )
        }
    }

    private fun captureScreen(
        filename: String,
        selectedTab: ScreenshotTab,
        showNavigationBar: Boolean = true,
        screen: @Composable () -> Unit
    ) {
        composeTestRule.setContent {
            PassGenTheme(appThemeSetting = "dark") {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (showNavigationBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentColor = MaterialTheme.colorScheme.onBackground,
                                tonalElevation = 0.dp
                            ) {
                                ScreenshotTab.entries.forEach { tab ->
                                    val selected = tab == selectedTab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {},
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.title
                                            )
                                        },
                                        label = { Text(tab.title) }
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        screen()
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        val outputDirectory = File(
            System.getProperty("passgen.screenshot.outputDir")
                ?: "build/uptodown-screenshots"
        )
        check(outputDirectory.exists() || outputDirectory.mkdirs()) {
            "Unable to create the Uptodown screenshot output directory."
        }
        val outputFile = File(outputDirectory, "$filename.png")
        composeTestRule.onRoot().captureRoboImage(filePath = outputFile.absolutePath)
        check(outputFile.isFile && outputFile.length() > 0L) {
            "Roborazzi did not write the $filename screenshot to ${outputFile.absolutePath}."
        }
        println("Created Uptodown preview: ${outputFile.absolutePath} (${outputFile.length()} bytes)")
    }

    private enum class ScreenshotTab(val title: String, val icon: ImageVector) {
        DASHBOARD("Home", Icons.Default.Dashboard),
        VAULT("Vault", Icons.Default.Lock),
        GENERATOR("Generator", Icons.Default.AutoAwesome),
        SETTINGS("Settings", Icons.Default.Settings)
    }
}
