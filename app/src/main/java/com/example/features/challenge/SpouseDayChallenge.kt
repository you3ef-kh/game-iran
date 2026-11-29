package com.example.features.challenge

import com.example.features.levels.CheckpointDef
import com.example.features.levels.CollectibleDef
import com.example.features.levels.CollectibleKind
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.regions.RegionId

/**
 * Self-contained Spouse's Day seasonal challenge for version 1.0.0.
 * Automatically active in this release with no user toggle; designed cleanly for manual removal
 * in a subsequent version if desired.
 */
object SpouseDayChallenge {
    const val CHALLENGE_ID = "spouse_day_challenge"
    const val CHALLENGE_LEVEL_ID = "spouse_day_special"
    const val TITLE_FA = "چالش ویژه روز همسر"
    const val BADGE_FA = "رویداد روز همسر • +۱۰ فیروزه هدیه"
    const val SUBTITLE_FA = "به‌مناسبت روز همسر؛ مسیر باغ مهر و فیروزه را فتح کن و هدیه ویژه بگیر!"
    const val DESCRIPTION_FA =
        "به‌مناسبت روز همسر، یک مرحله ویژه در باغ‌های سرسبز ایرانگرد آماده شده است. " +
            "گل‌های نرگس، صدف و فیروزه‌های مسیر را جمع‌آوری کن و با رساندن هدیه به انتهای مسیر، " +
            "۱۰ فیروزه هدیه روز همسر را به‌عنوان پاداش دریافت کن."
    const val REWARD_GEMS = 10

    fun isChallengeLevel(levelId: String?): Boolean = levelId == CHALLENGE_LEVEL_ID

    fun isCompleted(unlockedRelicsCsv: String): Boolean =
        unlockedRelicsCsv.split(",").any { it.trim() == CHALLENGE_ID }

    val challengeLevel: LevelDefinition = LevelDefinition(
        levelId = CHALLENGE_LEVEL_ID,
        regionId = RegionId.SHIRAZ,
        orderInRegion = 1,
        levelName = "باغ مهر — هدیه روز همسر",
        subRegionFa = TITLE_FA,
        difficulty = LevelDifficulty.NORMAL,
        background = "shiraz",
        visualTheme = StageVisualTheme.SHIRAZ_BAGH_ERAM,
        worldWidth = 1480f,
        worldHeight = 540f,
        spawnX = 50f,
        spawnY = 384f,
        hasDash = true,
        parTimeSec = 28f,
        hintFa = "از فواره وسط باغ برای رسیدن به سکوی بالایی و جمع‌آوری گل‌های نرگس و مروارید استفاده کن!",
        specialMechanicFa = "چالش ویژه روز همسر",
        platforms = listOf(
            PlatformDef("sd_p1", 0f, 430f, 320f, 110f, PlatformStyle.SOLID_TILE),
            PlatformDef("sd_p2", 370f, 380f, 130f, 24f, PlatformStyle.BENDING_BRANCH),
            PlatformDef(
                id = "sd_p3",
                x = 550f,
                y = 370f,
                width = 130f,
                height = 24f,
                style = PlatformStyle.FLOATING_RAFT,
                moveDx = 65f,
                moveSpeed = 68f
            ),
            PlatformDef("sd_p4", 770f, 410f, 240f, 130f, PlatformStyle.SOLID_TILE),
            PlatformDef("sd_p5", 955f, 260f, 155f, 24f, PlatformStyle.STONE_PILLAR),
            PlatformDef("sd_p6", 1050f, 410f, 150f, 24f, PlatformStyle.BRIDGE_WOOD),
            PlatformDef("sd_p7", 1240f, 390f, 240f, 150f, PlatformStyle.SOLID_TILE)
        ),
        traps = listOf(
            TrapDef(
                id = "sd_t1",
                type = TrapType.HIDDEN_SPIKE,
                x = 225f,
                y = 406f,
                width = 40f,
                height = 24f,
                triggerX = 225f,
                triggerY = 406f,
                triggerRadius = 85f,
                delaySec = 0.25f
            ),
            TrapDef(
                id = "sd_f1",
                type = TrapType.FOUNTAIN_JET,
                x = 915f,
                y = 390f,
                width = 46f,
                height = 20f,
                cycleSec = 2.0f
            )
        ),
        collectibles = listOf(
            CollectibleDef("sd_c1", 175f, 392f, kind = CollectibleKind.NARCISSUS),
            CollectibleDef("sd_c2", 435f, 336f, kind = CollectibleKind.GEM),
            CollectibleDef("sd_c3", 615f, 326f, kind = CollectibleKind.NARCISSUS),
            CollectibleDef("sd_c4", 1015f, 218f, kind = CollectibleKind.PEARL),
            CollectibleDef("sd_c5", 1075f, 218f, kind = CollectibleKind.NARCISSUS),
            CollectibleDef("sd_c6", 1310f, 348f, kind = CollectibleKind.GEM)
        ),
        checkpoints = listOf(
            CheckpointDef("sd_cp1", 830f, 410f)
        ),
        exit = ExitDef(
            x = 1395f,
            y = 318f,
            width = 48f,
            height = 72f
        )
    )
}
