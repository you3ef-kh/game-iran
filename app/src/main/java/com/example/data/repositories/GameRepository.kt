package com.example.data.repositories

import com.example.data.local.GameDao
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsEntity
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.levels.LevelDefinition
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    companion object {
        fun computeInitialUnlocked(
            lvl: LevelDefinition,
            allLevels: List<LevelDefinition>,
            completedLevelIds: Set<String>
        ): Boolean {
            if (lvl.orderInRegion != 1) return false
            val regionOrder = RegionCatalog.getById(lvl.regionId).order
            if (regionOrder <= 7) return true
            val prevRegion = RegionCatalog.regions.find { it.order == regionOrder - 1 } ?: return false
            val prevFinalLevel = allLevels
                .filter { it.regionId == prevRegion.id }
                .maxByOrNull { it.orderInRegion }
                ?: return false
            return completedLevelIds.contains(prevFinalLevel.levelId)
        }

        fun resolvePlayableLevelId(
            candidateId: String,
            levels: List<LevelDefinition>,
            progressMap: Map<String, LevelProgressEntity>
        ): String? {
            if (levels.isEmpty()) return null
            if (levels.any { it.levelId == candidateId }) return candidateId
            val isfahanUnfinished = levels.firstOrNull {
                it.regionId.id == "isfahan" &&
                    progressMap[it.levelId]?.unlocked == true &&
                    progressMap[it.levelId]?.completed != true
            }
            if (isfahanUnfinished != null && candidateId.startsWith("isfahan_")) {
                return isfahanUnfinished.levelId
            }
            val anyUnfinished = levels.lastOrNull {
                progressMap[it.levelId]?.unlocked == true && progressMap[it.levelId]?.completed != true
            }
            val anyUnlocked = levels.lastOrNull { progressMap[it.levelId]?.unlocked == true }
            return (anyUnfinished ?: anyUnlocked ?: levels.first()).levelId
        }
    }

    val levelProgressMap: Flow<Map<String, LevelProgressEntity>> =
        dao.observeAllLevelProgress().map { list -> list.associateBy { it.levelId } }

    val playerProfile: Flow<PlayerProfileEntity> =
        dao.observePlayerProfile().map { it ?: PlayerProfileEntity() }

    val settings: Flow<SettingsEntity> =
        dao.observeSettings().map { it ?: SettingsEntity() }

    suspend fun ensureInitialized(levels: List<LevelDefinition>) {
        if (dao.getSettings() == null) {
            dao.upsertSettings(SettingsEntity())
        }
        val existingList = dao.getAllLevelProgressList()
        val existingMap = existingList.associateBy { it.levelId }.toMutableMap()
        val completedIds = existingList.filter { it.completed }.map { it.levelId }.toSet()
        val toUpsert = mutableListOf<LevelProgressEntity>()

        val byRegion = levels.groupBy { it.regionId }
        for (lvl in levels) {
            val regionLevels = byRegion[lvl.regionId].orEmpty()
            val idx = regionLevels.indexOfFirst { it.levelId == lvl.levelId }
            val prevCompleted = idx > 0 && completedIds.contains(regionLevels[idx - 1].levelId)
            val existing = existingMap[lvl.levelId]
            val shouldUnlock = computeInitialUnlocked(lvl, levels, completedIds) || prevCompleted
            if (existing == null) {
                val created = LevelProgressEntity(
                    levelId = lvl.levelId,
                    regionId = lvl.regionId.id,
                    unlocked = shouldUnlock
                )
                toUpsert.add(created)
                existingMap[lvl.levelId] = created
            } else if (shouldUnlock && !existing.unlocked) {
                // Ensure newly unlocked or re-bridged stage opens cleanly without altering user progress
                val updated = existing.copy(unlocked = true)
                toUpsert.add(updated)
                existingMap[lvl.levelId] = updated
            }
        }
        if (toUpsert.isNotEmpty()) {
            dao.upsertAllLevelProgress(toUpsert)
        }

        val currentProfile = dao.getPlayerProfile()
        if (currentProfile == null) {
            dao.upsertPlayerProfile(
                PlayerProfileEntity(
                    lastUnlockedRegionId = levels.firstOrNull()?.regionId?.id ?: "isfahan",
                    lastUnlockedLevelId = levels.firstOrNull()?.levelId ?: "isfahan_01"
                )
            )
        } else {
            val resolvedId = resolvePlayableLevelId(currentProfile.lastUnlockedLevelId, levels, existingMap)
            if (resolvedId != null && resolvedId != currentProfile.lastUnlockedLevelId) {
                val resolvedLevel = levels.firstOrNull { it.levelId == resolvedId }
                dao.upsertPlayerProfile(
                    currentProfile.copy(
                        lastUnlockedLevelId = resolvedId,
                        lastUnlockedRegionId = resolvedLevel?.regionId?.id ?: currentProfile.lastUnlockedRegionId
                    )
                )
            }
        }
    }

    suspend fun recordAttemptStarted(level: LevelDefinition) {
        val current = dao.getLevelProgress(level.levelId) ?: LevelProgressEntity(
            levelId = level.levelId,
            regionId = level.regionId.id,
            unlocked = true
        )
        dao.upsertLevelProgress(current.copy(unlocked = true, attempts = current.attempts + 1))
    }

    suspend fun recordDeath(level: LevelDefinition) {
        val current = dao.getLevelProgress(level.levelId) ?: LevelProgressEntity(
            levelId = level.levelId,
            regionId = level.regionId.id,
            unlocked = true
        )
        dao.upsertLevelProgress(current.copy(deaths = current.deaths + 1))

        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(profile.copy(totalDeaths = profile.totalDeaths + 1))
    }

    suspend fun recordRelicDiscoveries(relicIds: List<String>): List<String> {
        if (relicIds.isEmpty()) return emptyList()
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        val relics = profile.unlockedRelicsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val unlockedSkins = profile.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val notifications = mutableListOf<String>()
        var bonusGems = 0

        for (relicId in relicIds) {
            if (relics.add(relicId)) {
                if (relicId == "arjan_ring") {
                    bonusGems += 5
                    unlockedSkins.add("behbahan_arjan")
                    notifications.add("حلقه طلایی ارجان یافت شد! ۵ زمرد جایزه + لباس «میراث ارجان» آزاد شد!")
                }
            }
        }

        if (notifications.isNotEmpty()) {
            dao.upsertPlayerProfile(
                profile.copy(
                    totalGems = profile.totalGems + bonusGems,
                    unlockedRelicsCsv = relics.joinToString(","),
                    unlockedSkinsCsv = unlockedSkins.joinToString(",")
                )
            )
        }
        return notifications
    }

    suspend fun recordLevelCompleted(
        level: LevelDefinition,
        allLevels: List<LevelDefinition>,
        elapsedMs: Long,
        deathsInRun: Int,
        gemsCollected: Int,
        totalGemsInLevel: Int
    ): Int {
        val timeBonus = ((level.parTimeSec * 1000f - elapsedMs).coerceAtLeast(0f) / 100f).toInt()
        val deathPenalty = (deathsInRun * 25).coerceAtMost(200)
        val earnedScore = (300 + timeBonus + gemsCollected * 50 - deathPenalty).coerceAtLeast(100)

        val stars = when {
            deathsInRun == 0 && (totalGemsInLevel == 0 || gemsCollected >= totalGemsInLevel) -> 3
            deathsInRun <= 2 -> 2
            else -> 1
        }

        val prev = dao.getLevelProgress(level.levelId) ?: LevelProgressEntity(
            levelId = level.levelId,
            regionId = level.regionId.id,
            unlocked = true
        )
        val newGemsDelta = (gemsCollected - prev.collectedGems).coerceAtLeast(0)
        val bestTime = if (prev.bestTimeMs == 0L) elapsedMs else minOf(prev.bestTimeMs, elapsedMs)
        val bestScore = maxOf(prev.bestScore, earnedScore)
        val bestStars = maxOf(prev.stars, stars)

        dao.upsertLevelProgress(
            prev.copy(
                unlocked = true,
                completed = true,
                bestTimeMs = bestTime,
                bestScore = bestScore,
                collectedGems = maxOf(prev.collectedGems, gemsCollected),
                stars = bestStars
            )
        )

        // Unlock next level within the same province (or overall next)
        val regionLevels = allLevels.filter { it.regionId == level.regionId }
        val idxInRegion = regionLevels.indexOfFirst { it.levelId == level.levelId }
        val nextInRegion = if (idxInRegion in 0 until regionLevels.lastIndex) regionLevels[idxInRegion + 1] else null

        val currentIdx = allLevels.indexOfFirst { it.levelId == level.levelId }
        val nextLevel = nextInRegion ?: if (currentIdx in 0 until allLevels.lastIndex) allLevels[currentIdx + 1] else null
        if (nextLevel != null) {
            val nextPrev = dao.getLevelProgress(nextLevel.levelId) ?: LevelProgressEntity(
                levelId = nextLevel.levelId,
                regionId = nextLevel.regionId.id
            )
            if (!nextPrev.unlocked) {
                dao.upsertLevelProgress(nextPrev.copy(unlocked = true))
            }
        }

        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        val scoreGain = (earnedScore - prev.bestScore).coerceAtLeast(0)
        val updatedLastRegion = nextLevel?.regionId?.id ?: profile.lastUnlockedRegionId
        val updatedLastLevel = nextLevel?.levelId ?: profile.lastUnlockedLevelId

        // Only advance lastUnlocked pointer if progressing forward
        val currentLastIdx = allLevels.indexOfFirst { it.levelId == profile.lastUnlockedLevelId }
        val nextIdx = nextLevel?.let { allLevels.indexOf(it) } ?: currentIdx

        dao.upsertPlayerProfile(
            profile.copy(
                lastUnlockedRegionId = if (nextIdx > currentLastIdx) updatedLastRegion else profile.lastUnlockedRegionId,
                lastUnlockedLevelId = if (nextIdx > currentLastIdx) updatedLastLevel else profile.lastUnlockedLevelId,
                totalGems = profile.totalGems + newGemsDelta,
                totalScore = profile.totalScore + scoreGain,
                levelsCompletedSinceAd = profile.levelsCompletedSinceAd + 1
            )
        )
        return stars
    }

    suspend fun recordSpouseDayChallengeCompleted(
        elapsedMs: Long,
        deathsInRun: Int,
        gemsCollected: Int,
        totalGemsInLevel: Int
    ): Pair<Int, Boolean> {
        val level = SpouseDayChallenge.challengeLevel
        val timeBonus = ((level.parTimeSec * 1000f - elapsedMs).coerceAtLeast(0f) / 100f).toInt()
        val deathPenalty = (deathsInRun * 25).coerceAtMost(200)
        val earnedScore = (350 + timeBonus + gemsCollected * 50 - deathPenalty).coerceAtLeast(120)

        val stars = when {
            deathsInRun == 0 && (totalGemsInLevel == 0 || gemsCollected >= totalGemsInLevel) -> 3
            deathsInRun <= 2 -> 2
            else -> 1
        }

        val prev = dao.getLevelProgress(level.levelId) ?: LevelProgressEntity(
            levelId = level.levelId,
            regionId = "challenge",
            unlocked = true
        )
        val bestTime = if (prev.bestTimeMs == 0L) elapsedMs else minOf(prev.bestTimeMs, elapsedMs)
        val bestScore = maxOf(prev.bestScore, earnedScore)
        val bestStars = maxOf(prev.stars, stars)

        dao.upsertLevelProgress(
            prev.copy(
                unlocked = true,
                completed = true,
                bestTimeMs = bestTime,
                bestScore = bestScore,
                collectedGems = maxOf(prev.collectedGems, gemsCollected),
                stars = bestStars
            )
        )

        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        val relics = profile.unlockedRelicsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val rewardGrantedNow = relics.add(SpouseDayChallenge.CHALLENGE_ID)
        val bonusGems = if (rewardGrantedNow) SpouseDayChallenge.REWARD_GEMS else 0
        val scoreGain = (earnedScore - prev.bestScore).coerceAtLeast(0)

        dao.upsertPlayerProfile(
            profile.copy(
                totalGems = profile.totalGems + bonusGems,
                totalScore = profile.totalScore + scoreGain,
                unlockedRelicsCsv = relics.joinToString(",")
            )
        )
        return stars to rewardGrantedNow
    }

    suspend fun grantBonusGems(amount: Int) {
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(profile.copy(totalGems = profile.totalGems + amount))
    }

    suspend fun resetAdCounter() {
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(profile.copy(levelsCompletedSinceAd = 0))
    }

    suspend fun setAdsRemoved() {
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(profile.copy(adsRemoved = true))
    }

    suspend fun unlockOrEquipSkin(skinId: String): Boolean {
        val skin = PlayerSkinCatalog.getById(skinId)
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        val unlocked = profile.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (unlocked.contains(skinId)) {
            dao.upsertPlayerProfile(
                profile.copy(
                    selectedSkinId = skinId,
                    autoRegionalOutfit = false
                )
            )
            return true
        }
        if (profile.totalGems >= skin.costGems) {
            unlocked.add(skinId)
            dao.upsertPlayerProfile(
                profile.copy(
                    totalGems = profile.totalGems - skin.costGems,
                    unlockedSkinsCsv = unlocked.joinToString(","),
                    selectedSkinId = skinId,
                    autoRegionalOutfit = false
                )
            )
            return true
        }
        return false
    }

    suspend fun setCharacterGender(gender: CharacterGender, completeSetup: Boolean = false) {
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(
            profile.copy(
                selectedGender = gender.id,
                hasCompletedCharacterSetup = profile.hasCompletedCharacterSetup || completeSetup
            )
        )
    }

    suspend fun setAutoRegionalOutfit(enabled: Boolean) {
        val profile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(profile.copy(autoRegionalOutfit = enabled))
    }

    suspend fun updateSettings(update: (SettingsEntity) -> SettingsEntity) {
        val current = dao.getSettings() ?: SettingsEntity()
        dao.upsertSettings(update(current))
    }

    suspend fun resetAllProgress(levels: List<LevelDefinition>) {
        dao.clearAllLevelProgress()
        val initialEntries = levels.map { lvl ->
            LevelProgressEntity(
                levelId = lvl.levelId,
                regionId = lvl.regionId.id,
                unlocked = (lvl.orderInRegion == 1)
            )
        }
        dao.upsertAllLevelProgress(initialEntries)
        val oldProfile = dao.getPlayerProfile() ?: PlayerProfileEntity()
        dao.upsertPlayerProfile(
            PlayerProfileEntity(
                adsRemoved = oldProfile.adsRemoved,
                selectedGender = oldProfile.selectedGender,
                hasCompletedCharacterSetup = oldProfile.hasCompletedCharacterSetup,
                autoRegionalOutfit = oldProfile.autoRegionalOutfit,
                lastUnlockedRegionId = levels.firstOrNull()?.regionId?.id ?: "isfahan",
                lastUnlockedLevelId = levels.firstOrNull()?.levelId ?: "isfahan_01"
            )
        )
    }
}
