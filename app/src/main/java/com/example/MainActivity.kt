package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.player.CharacterGender
import com.example.features.regions.RegionCatalog
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CharacterCustomizationScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.IranMapScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.RegionSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SpouseChallengeScreen
import com.example.ui.theme.IranAdventureTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveLandscapeBars()

        setContent {
            IranAdventureTheme {
                val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val profile by viewModel.playerProfile.collectAsStateWithLifecycle()
                val progressMap by viewModel.levelProgressMap.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val activeLevel by viewModel.activeLevel.collectAsStateWithLifecycle()
                val hud by viewModel.hudState.collectAsStateWithLifecycle()
                val regionSession by viewModel.regionSessionState.collectAsStateWithLifecycle()
                val completionSummary by viewModel.completionSummary.collectAsStateWithLifecycle()
                val showGameOverModal by viewModel.showGameOverModal.collectAsStateWithLifecycle()
                val revealedHint by viewModel.revealedHint.collectAsStateWithLifecycle()
                val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(statusBanner) {
                    val msg = statusBanner
                    if (!msg.isNullOrEmpty()) {
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearStatusBanner()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = {
                            if (targetState is AppScreen.Gameplay || initialState is AppScreen.Gameplay) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                fadeIn() togetherWith fadeOut()
                            }
                        },
                        label = "ScreenTransition"
                    ) { target ->
                        when (target) {
                            is AppScreen.Splash -> SplashScreen(
                                gender = CharacterGender.fromId(profile.selectedGender),
                                onFinished = {
                                    val next = if (profile.hasCompletedCharacterSetup) {
                                        AppScreen.MainMenu
                                    } else {
                                        AppScreen.CharacterSelection
                                    }
                                    viewModel.navigateTo(next)
                                }
                            )

                            is AppScreen.CharacterSelection -> CharacterSelectionScreen(
                                initialGender = CharacterGender.fromId(profile.selectedGender),
                                onConfirmSelection = { chosenGender ->
                                    viewModel.selectCharacterGender(
                                        gender = chosenGender,
                                        completeSetupAndGoMenu = true
                                    )
                                }
                            )

                            is AppScreen.MainMenu -> MainMenuScreen(
                                profile = profile,
                                progressMap = progressMap,
                                totalLevelsCount = viewModel.allLevels.size,
                                validLevelIds = remember(viewModel.allLevels) {
                                    viewModel.allLevels.map { it.levelId }.toSet()
                                },
                                onContinueClick = { viewModel.continueLastUnlocked() },
                                onChallengeClick = { viewModel.navigateTo(AppScreen.SpouseChallenge) },
                                onMapClick = { viewModel.navigateTo(AppScreen.IranMap) },
                                onRegionsClick = { viewModel.navigateTo(AppScreen.RegionSelection) },
                                onCustomizationClick = { viewModel.navigateTo(AppScreen.CharacterCustomization) },
                                onSettingsClick = { viewModel.navigateTo(AppScreen.Settings) },
                                onHelpClick = { viewModel.navigateTo(AppScreen.Help) },
                                onAboutClick = { viewModel.navigateTo(AppScreen.About) }
                            )

                            is AppScreen.SpouseChallenge -> {
                                if (SpouseDayChallenge.IS_ENABLED) {
                                    SpouseChallengeScreen(
                                        profile = profile,
                                        challengeProgress = progressMap[SpouseDayChallenge.CHALLENGE_LEVEL_ID],
                                        onStartChallenge = { viewModel.startSpouseDayChallenge() },
                                        onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                                    )
                                } else {
                                    LaunchedEffect(Unit) {
                                        viewModel.navigateTo(AppScreen.MainMenu)
                                    }
                                }
                            }

                            is AppScreen.IranMap -> IranMapScreen(
                                allLevels = viewModel.allLevels,
                                progressMap = progressMap,
                                onSelectRegion = { regionId ->
                                    viewModel.navigateTo(AppScreen.LevelSelection(regionId))
                                },
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )

                            is AppScreen.RegionSelection -> RegionSelectionScreen(
                                allLevels = viewModel.allLevels,
                                progressMap = progressMap,
                                onSelectRegion = { regionId ->
                                    viewModel.navigateTo(AppScreen.LevelSelection(regionId))
                                },
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )

                            is AppScreen.LevelSelection -> {
                                val region = RegionCatalog.getById(target.regionId)
                                val regionLevels = viewModel.levelsForRegion(target.regionId)
                                LevelSelectionScreen(
                                    region = region,
                                    levels = regionLevels,
                                    progressMap = progressMap,
                                    arjanRingFound = profile.unlockedRelicsCsv.contains("arjan_ring"),
                                    hasRegionAdventure = viewModel.hasRegionAdventure(target.regionId),
                                    onStartRegionAdventure = { viewModel.startRegionSession(target.regionId) },
                                    onSelectLevel = { levelId -> viewModel.startLevel(levelId) },
                                    onBack = { viewModel.navigateTo(AppScreen.RegionSelection) }
                                )
                            }

                            is AppScreen.Gameplay -> {
                                val level = activeLevel ?: viewModel.allLevels.first()
                                GameplayScreen(
                                    level = level,
                                    engine = viewModel.gameEngine,
                                    input = viewModel.inputState,
                                    hud = hud,
                                    regionSession = regionSession,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    controlScale = settings.controlScale,
                                    completionSummary = completionSummary,
                                    showGameOverModal = showGameOverModal,
                                    revealedHint = revealedHint,
                                    onPauseToggle = { paused -> viewModel.togglePause(paused) },
                                    onRestartLevel = { viewModel.restartCurrentLevel() },
                                    onDismissGameOver = { viewModel.dismissGameOverAndRespawn() },
                                    onRequestHint = { viewModel.requestHintViaRewardedAd() },
                                    onNextLevel = { nextId -> viewModel.startLevel(nextId) },
                                    onExitToLevels = {
                                        viewModel.navigateTo(AppScreen.LevelSelection(level.regionId))
                                    },
                                    onExitToMap = { viewModel.navigateTo(AppScreen.IranMap) },
                                    onExitToMenu = { viewModel.navigateTo(AppScreen.MainMenu) }
                                )
                            }

                            is AppScreen.Settings -> SettingsScreen(
                                settings = settings,
                                profile = profile,
                                onMusicChange = { viewModel.updateMusicEnabled(it) },
                                onSfxChange = { viewModel.updateSfxEnabled(it) },
                                onHapticsChange = { viewModel.updateHapticsEnabled(it) },
                                onAmbientEffectsChange = { viewModel.updateAmbientEffectsEnabled(it) },
                                onControlScaleChange = { viewModel.updateControlScale(it) },
                                onClaimBonusGems = { viewModel.claimBonusGemsViaRewardedAd() },
                                onPurchaseRemoveAds = { viewModel.purchaseRemoveAds() },
                                onResetProgress = { viewModel.resetProgress() },
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )

                            is AppScreen.Help -> HelpScreen(
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )

                            is AppScreen.About -> AboutScreen(
                                onShowMessage = { msg -> viewModel.showStatusMessage(msg) },
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )

                            is AppScreen.CharacterCustomization -> CharacterCustomizationScreen(
                                profile = profile,
                                onSelectGender = { gender -> viewModel.selectCharacterGender(gender) },
                                onAutoRegionalOutfitChange = { enabled ->
                                    viewModel.updateAutoRegionalOutfit(enabled)
                                },
                                onSelectOrUnlockSkin = { skinId -> viewModel.selectOrUnlockSkin(skinId) },
                                onClaimBonusGems = { viewModel.claimBonusGemsViaRewardedAd() },
                                onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    private fun configureImmersiveLandscapeBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
}
