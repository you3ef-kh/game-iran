package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: String,
    val regionId: String,
    val unlocked: Boolean = false,
    val completed: Boolean = false,
    val bestTimeMs: Long = 0L,
    val deaths: Int = 0,
    val attempts: Int = 0,
    val bestScore: Int = 0,
    val collectedGems: Int = 0,
    val stars: Int = 0
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val lastUnlockedRegionId: String = "isfahan",
    val lastUnlockedLevelId: String = "isfahan_01",
    val totalGems: Int = 0,
    val totalDeaths: Int = 0,
    val totalScore: Int = 0,
    val selectedSkinId: String = "arash_classic",
    val unlockedSkinsCsv: String = "arash_classic",
    val adsRemoved: Boolean = false,
    val levelsCompletedSinceAd: Int = 0,
    val unlockedRelicsCsv: String = "",
    val selectedGender: String = "boy",
    val hasCompletedCharacterSetup: Boolean = false,
    val autoRegionalOutfit: Boolean = true
)

@Entity(tableName = "game_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val controlScale: Float = 1.0f,
    val ambientEffectsEnabled: Boolean = true
)
