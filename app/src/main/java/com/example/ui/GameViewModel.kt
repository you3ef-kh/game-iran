package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.assets.AssetLoader
import com.example.core.audio.SoundEngine
import com.example.core.game.GameEngine
import com.example.core.game.GameSessionListener
import com.example.core.game.HudSnapshot
import com.example.core.input.GameInputState
import com.example.data.local.AppDatabase
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsEntity
import com.example.data.repositories.GameRepository
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.levels.LevelDefinition
import com.example.features.levels.StageVisualTheme
import com.example.features.monetization.AdResult
import com.example.features.monetization.AdService
import com.example.features.monetization.OfflineBazaarMyketAdService
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.regionsession.RegionDefinition
import com.example.features.regionsession.RegionSessionCatalog
import com.example.features.regionsession.RegionSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Splash : AppScreen
    data object MainMenu : AppScreen
    data object IranMap : AppScreen
    data object RegionSelection : AppScreen
    data class LevelSelection(val regionId: RegionId) : AppScreen
    data class Gameplay(val levelId: String) : AppScreen
    data object Settings : AppScreen
    data object Help : AppScreen
    data object CharacterSelection : AppScreen
    data object CharacterCustomization : AppScreen
    data object SpouseChallenge : AppScreen
    data object About : AppScreen
}

data class CompletionSummary(
    val level: LevelDefinition,
    val elapsedMs: Long,
    val deathsInRun: Int,
    val gemsCollected: Int,
    val totalGems: Int,
    val stars: Int,
    val hasNextLevel: Boolean,
    val nextLevelId: String?,
    val isChallenge: Boolean = false,
    val challengeRewardGranted: Boolean = false,
    val isRegionSession: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application), GameSessionListener {

    private val database = AppDatabase.getInstance(application)
    private val repository = GameRepository(database.gameDao())
    private val assetLoader = AssetLoader(application)
    val soundEngine = SoundEngine()
    val inputState = GameInputState()
    val adService: AdService = OfflineBazaarMyketAdService()

    val allLevels: List<LevelDefinition> = assetLoader.loadAllLevels()

    val gameEngine = GameEngine(
        input = inputState,
        soundEngine = soundEngine,
        listener = this
    )

    val levelProgressMap: StateFlow<Map<String, LevelProgressEntity>> =
        repository.levelProgressMap.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val playerProfile: StateFlow<PlayerProfileEntity> =
        repository.playerProfile.stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProfileEntity())

    val settings: StateFlow<SettingsEntity> =
        repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsEntity())

    val hudState: StateFlow<HudSnapshot> = gameEngine.hudState
    val regionSessionState: StateFlow<RegionSessionState?> = gameEngine.regionSessionState

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeLevel = MutableStateFlow<LevelDefinition?>(null)
    val activeLevel: StateFlow<LevelDefinition?> = _activeLevel.asStateFlow()

    private val _completionSummary = MutableStateFlow<CompletionSummary?>(null)
    val completionSummary: StateFlow<CompletionSummary?> = _completionSummary.asStateFlow()

    private val _showGameOverModal = MutableStateFlow(false)
    val showGameOverModal: StateFlow<Boolean> = _showGameOverModal.asStateFlow()

    private val _revealedHint = MutableStateFlow<String?>(null)
    val revealedHint: StateFlow<String?> = _revealedHint.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var lastInterstitialLevelId: String? = null

    init {
        viewModelScope.launch {
            repository.ensureInitialized(allLevels)
        }
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.updateSettings(s.musicEnabled, s.sfxEnabled)
                gameEngine.ambientEffectsEnabled = s.ambientEffectsEnabled
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen is AppScreen.SpouseChallenge && !SpouseDayChallenge.IS_ENABLED) {
            return
        }
        soundEngine.playClick()
        _currentScreen.value = screen
        if (screen !is AppScreen.Gameplay) {
            soundEngine.stopMusic()
            gameEngine.clearSession()
            _completionSummary.value = null
            _showGameOverModal.value = false
            _revealedHint.value = null
        }
    }

    fun continueLastUnlocked() {
        val rawId = playerProfile.value.lastUnlockedLevelId
        val targetId = if (SpouseDayChallenge.isChallengeLevel(rawId) && !SpouseDayChallenge.IS_ENABLED) {
            allLevels.firstOrNull()?.levelId ?: return
        } else {
            GameRepository.resolvePlayableLevelId(rawId, allLevels, levelProgressMap.value) ?: return
        }
        startLevel(targetId)
    }

    fun startSpouseDayChallenge() {
        if (!SpouseDayChallenge.IS_ENABLED) return
        startLevel(SpouseDayChallenge.CHALLENGE_LEVEL_ID)
    }

    fun startLevel(levelId: String) {
        val level = if (SpouseDayChallenge.isChallengeLevel(levelId) && SpouseDayChallenge.IS_ENABLED) {
            SpouseDayChallenge.challengeLevel
        } else {
            allLevels.find { it.levelId == levelId } ?: allLevels.firstOrNull() ?: return
        }
        val profile = playerProfile.value
        val skin = PlayerSkinCatalog.resolveEffectiveSkin(
            selectedSkinId = profile.selectedSkinId,
            regionId = level.regionId,
            autoRegionalOutfit = profile.autoRegionalOutfit
        )
        val gender = CharacterGender.fromId(profile.selectedGender)
        _activeLevel.value = level
        _completionSummary.value = null
        _showGameOverModal.value = false
        _revealedHint.value = null
        gameEngine.loadLevel(level, skin, gender)
        _currentScreen.value = AppScreen.Gameplay(level.levelId)
        val region = RegionCatalog.getById(level.regionId)
        soundEngine.startRegionMusic(region.musicScaleMode)
        viewModelScope.launch {
            repository.recordAttemptStarted(level)
        }
    }

    fun hasRegionAdventure(regionId: RegionId): Boolean =
        RegionSessionCatalog.buildForRegion(regionId, allLevels) != null

    fun startRegionSession(regionId: RegionId) {
        val regionDef = RegionSessionCatalog.buildForRegion(regionId, allLevels) ?: return
        val profile = playerProfile.value
        val skin = PlayerSkinCatalog.resolveEffectiveSkin(
            selectedSkinId = profile.selectedSkinId,
            regionId = regionId,
            autoRegionalOutfit = profile.autoRegionalOutfit
        )
        val gender = CharacterGender.fromId(profile.selectedGender)
        val synthetic = regionDef.toSyntheticLevelDefinition()
        _activeLevel.value = synthetic
        _completionSummary.value = null
        _showGameOverModal.value = false
        _revealedHint.value = null
        gameEngine.loadRegionSession(regionDef, skin, gender)
        _currentScreen.value = AppScreen.Gameplay(regionDef.sessionId)
        val regionInfo = RegionCatalog.getById(regionId)
        soundEngine.startRegionMusic(regionInfo.musicScaleMode)
    }

    fun restartCurrentLevel() {
        soundEngine.playClick()
        _completionSummary.value = null
        _showGameOverModal.value = false
        val level = _activeLevel.value ?: return
        val activeRegionSession = regionSessionState.value
        gameEngine.restartFullRun()
        if (activeRegionSession == null) {
            viewModelScope.launch {
                repository.recordAttemptStarted(level)
            }
        }
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playClick()
        gameEngine.setPaused(paused)
    }

    fun dismissGameOverAndRespawn() {
        _showGameOverModal.value = false
        gameEngine.quickRespawn()
    }

    override fun onPlayerDied(deathsInRun: Int) {
        val level = _activeLevel.value ?: return
        if (regionSessionState.value == null) {
            viewModelScope.launch {
                repository.recordDeath(level)
            }
        }
        // Fast auto-respawn handles normal deaths seamlessly; after every 5 deaths in a run, offer quick Game Over / Hint card
        if (deathsInRun > 0 && deathsInRun % 5 == 0) {
            _showGameOverModal.value = true
        }
    }

    override fun onRegionSegmentChanged(state: RegionSessionState) {
        val regionDef = RegionSessionCatalog.buildForRegion(state.regionId, allLevels) ?: return
        val seg = regionDef.findSegment(state.activeSegmentId) ?: return
        _activeLevel.value = regionDef.toSyntheticLevelDefinition(seg)
    }

    override fun onRegionSessionCompleted(
        region: RegionDefinition,
        elapsedMs: Long,
        deathsInRun: Int,
        gemsCollected: Int,
        totalGems: Int
    ) {
        val synthetic = _activeLevel.value ?: region.toSyntheticLevelDefinition()
        val stars = when {
            deathsInRun == 0 && gemsCollected >= totalGems -> 3
            deathsInRun <= 3 -> 2
            else -> 1
        }
        _completionSummary.value = CompletionSummary(
            level = synthetic,
            elapsedMs = elapsedMs,
            deathsInRun = deathsInRun,
            gemsCollected = gemsCollected,
            totalGems = totalGems,
            stars = stars,
            hasNextLevel = false,
            nextLevelId = null,
            isRegionSession = true
        )
    }

    override fun onRelicsDiscovered(relicIds: List<String>) {
        if (relicIds.isEmpty()) return
        viewModelScope.launch {
            val messages = repository.recordRelicDiscoveries(relicIds)
            if (messages.isNotEmpty()) {
                _statusBanner.value = messages.first()
            }
        }
    }

    override fun onLevelCompleted(
        elapsedMs: Long,
        deathsInRun: Int,
        gemsCollected: Int,
        totalGems: Int
    ) {
        val level = _activeLevel.value ?: return
        viewModelScope.launch {
            if (SpouseDayChallenge.isChallengeLevel(level.levelId)) {
                val (stars, grantedNow) = repository.recordSpouseDayChallengeCompleted(
                    elapsedMs = elapsedMs,
                    deathsInRun = deathsInRun,
                    gemsCollected = gemsCollected,
                    totalGemsInLevel = totalGems
                )
                if (grantedNow) {
                    _statusBanner.value = "${SpouseDayChallenge.TITLE_FA} تکمیل شد! +${SpouseDayChallenge.REWARD_GEMS} فیروزه هدیه"
                }
                _completionSummary.value = CompletionSummary(
                    level = level,
                    elapsedMs = elapsedMs,
                    deathsInRun = deathsInRun,
                    gemsCollected = gemsCollected,
                    totalGems = totalGems,
                    stars = stars,
                    hasNextLevel = false,
                    nextLevelId = null,
                    isChallenge = true,
                    challengeRewardGranted = grantedNow
                )
                return@launch
            }

            val stars = repository.recordLevelCompleted(
                level = level,
                allLevels = allLevels,
                elapsedMs = elapsedMs,
                deathsInRun = deathsInRun,
                gemsCollected = gemsCollected,
                totalGemsInLevel = totalGems
            )
            val idx = allLevels.indexOfFirst { it.levelId == level.levelId }
            val nextLevel = if (idx in 0 until allLevels.lastIndex) allLevels[idx + 1] else null

            val profile = playerProfile.value
            if (lastInterstitialLevelId != level.levelId &&
                adService.showInterstitialIfEligible(profile.adsRemoved, profile.levelsCompletedSinceAd)
            ) {
                lastInterstitialLevelId = level.levelId
                repository.resetAdCounter()
                _statusBanner.value = "نمایش تبلیغ میان‌مرحله‌ای (نسخه آفلاین بدون وقفه)"
            }

            _completionSummary.value = CompletionSummary(
                level = level,
                elapsedMs = elapsedMs,
                deathsInRun = deathsInRun,
                gemsCollected = gemsCollected,
                totalGems = totalGems,
                stars = stars,
                hasNextLevel = nextLevel != null,
                nextLevelId = nextLevel?.levelId
            )
        }
    }

    fun requestHintViaRewardedAd() {
        val level = _activeLevel.value ?: return
        viewModelScope.launch {
            when (adService.showRewardedAd("level_hint")) {
                is AdResult.RewardEarned -> {
                    _revealedHint.value = level.hintFa
                    repository.grantBonusGems(1)
                }
                else -> _statusBanner.value = "خطا در دریافت راهنمایی"
            }
        }
    }

    fun claimBonusGemsViaRewardedAd() {
        viewModelScope.launch {
            when (adService.showRewardedAd("bonus_gems")) {
                is AdResult.RewardEarned -> {
                    repository.grantBonusGems(5)
                    _statusBanner.value = "۵ فیروزه هدیه به حساب شما اضافه شد!"
                }
                else -> Unit
            }
        }
    }

    fun purchaseRemoveAds() {
        viewModelScope.launch {
            if (adService.purchaseRemoveAds()) {
                repository.setAdsRemoved()
                _statusBanner.value = "تبلیغات با موفقیت برای همیشه حذف شد!"
            }
        }
    }

    fun selectOrUnlockSkin(skinId: String) {
        soundEngine.playClick()
        viewModelScope.launch {
            val ok = repository.unlockOrEquipSkin(skinId)
            if (ok) {
                gameEngine.updateSkin(PlayerSkinCatalog.getById(skinId))
            } else {
                _statusBanner.value = "فیروزه کافی برای باز کردن این لباس نداری!"
            }
        }
    }

    fun selectCharacterGender(gender: CharacterGender, completeSetupAndGoMenu: Boolean = false) {
        soundEngine.playClick()
        gameEngine.updateGender(gender)
        viewModelScope.launch {
            repository.setCharacterGender(gender, completeSetup = completeSetupAndGoMenu)
            if (completeSetupAndGoMenu) {
                _currentScreen.value = AppScreen.MainMenu
            }
        }
    }

    fun updateAutoRegionalOutfit(enabled: Boolean) {
        soundEngine.playClick()
        viewModelScope.launch {
            repository.setAutoRegionalOutfit(enabled)
            val activeLvl = _activeLevel.value
            val profile = playerProfile.value
            val effective = PlayerSkinCatalog.resolveEffectiveSkin(
                selectedSkinId = profile.selectedSkinId,
                regionId = activeLvl?.regionId,
                autoRegionalOutfit = enabled
            )
            gameEngine.updateSkin(effective)
        }
    }

    fun showStatusMessage(message: String) {
        _statusBanner.value = message
    }

    fun updateMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicEnabled = enabled) }
        }
    }

    fun updateSfxEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(sfxEnabled = enabled) }
        }
    }

    fun updateHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(hapticsEnabled = enabled) }
        }
    }

    fun updateControlScale(scale: Float) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(controlScale = scale.coerceIn(0.85f, 1.30f)) }
        }
    }

    fun updateAmbientEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(ambientEffectsEnabled = enabled) }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress(allLevels)
            _statusBanner.value = "پیشرفت بازی بازنشانی شد."
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun levelsForRegion(regionId: RegionId): List<LevelDefinition> =
        allLevels.filter { it.regionId == regionId }

    fun isRegionUnlocked(regionId: RegionId): Boolean {
        val regionLevels = levelsForRegion(regionId)
        if (regionLevels.isEmpty()) return false
        val progress = levelProgressMap.value
        return regionLevels.any { progress[it.levelId]?.unlocked == true }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
