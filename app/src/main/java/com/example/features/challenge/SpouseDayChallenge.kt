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
 * Self-contained Spouse's Day seasonal challenge.
 * Disabled in normal gameplay via IS_ENABLED = false while keeping its definition,
 * screens, assets, reward IDs, and saved player progress intact for future reactivation.
 */
object SpouseDayChallenge {
    const val IS_ENABLED = false
    const val CHALLENGE_ID = "spouse_day_challenge"
    const val CHALLENGE_LEVEL_ID = "spouse_day_special"
    const val TITLE_FA = "چالش روز همسر"
    const val BADGE_FA = "رویداد روز همسر • +۱۰ فیروزه هدیه"
    const val SUBTITLE_FA = "به‌مناسبت روز همسر؛ در باغ مهر قدم بزن، گل‌ها و یادگاری‌ها را جمع کن و کارت‌پستال هدیه را باز کن!"
    const val DESCRIPTION_FA =
        "به‌مناسبت روز همسر، یک مسیر ویژه و آرام در باغ‌های سرسبز ایرانگرد طراحی شده است. " +
            "از پل‌های چوبی، کلک‌های آرام، شاخه‌های بهاری و فواره‌های باغ عبور کن، گل‌ها، گلبرگ‌ها، " +
            "گوشماهی‌ها، ستاره‌های دریایی و پروانه‌های مسیر را جمع‌آوری کن و با رسیدن به گل نهایی، " +
            "کارت‌پستال روز همسر و ۱۰ فیروزه هدیه دریافت کن."
    const val POSTCARD_GREETING_FA = "روز همسر مبارک ❤️"
    const val POSTCARD_MESSAGE_FA = "برای همراهی که بودنش، زندگی را زیباتر می‌کند..."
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
        worldWidth = 3360f,
        worldHeight = 540f,
        spawnX = 50f,
        spawnY = 384f,
        hasDash = true,
        parTimeSec = 58f,
        hintFa = "از فواره‌های باغ برای رسیدن به پل‌های بالایی استفاده کن و تا گل نهایی پیش برو!",
        specialMechanicFa = "چالش روز همسر",
        platforms = listOf(
            // Section 1: Garden entrance & elevated floral ledge
            PlatformDef("sd_p1", 0f, 430f, 310f, 110f, PlatformStyle.SOLID_TILE),
            PlatformDef("sd_p1_ledge", 155f, 330f, 135f, 22f, PlatformStyle.BENDING_BRANCH, oneWay = true),
            PlatformDef("sd_p2", 375f, 385f, 135f, 24f, PlatformStyle.BENDING_BRANCH),

            // Section 2: Turquoise pond & gentle floating raft + stone terrace
            PlatformDef(
                id = "sd_p3",
                x = 570f,
                y = 375f,
                width = 145f,
                height = 24f,
                style = PlatformStyle.FLOATING_RAFT,
                moveDx = 75f,
                moveSpeed = 1.45f
            ),
            PlatformDef("sd_p4", 845f, 400f, 195f, 140f, PlatformStyle.STONE_PILLAR),
            PlatformDef("sd_p4_upper", 875f, 275f, 140f, 22f, PlatformStyle.BRIDGE_WOOD, oneWay = true),

            // Section 3: Long scenic wooden bridge + checkpoint 1 + Fountain 1 sky terrace
            PlatformDef("sd_p5", 1105f, 395f, 235f, 26f, PlatformStyle.BRIDGE_WOOD),
            PlatformDef("sd_p6", 1405f, 410f, 275f, 130f, PlatformStyle.SOLID_TILE),
            PlatformDef("sd_p7_high", 1530f, 250f, 175f, 24f, PlatformStyle.STONE_PILLAR, oneWay = true),

            // Section 4: Spring branch & smooth gliding suspension wooden bridge + checkpoint 2
            PlatformDef("sd_p8", 1755f, 385f, 135f, 24f, PlatformStyle.BENDING_BRANCH),
            PlatformDef(
                id = "sd_p9",
                x = 1955f,
                y = 365f,
                width = 175f,
                height = 26f,
                style = PlatformStyle.BRIDGE_WOOD,
                moveDx = 75f,
                moveSpeed = 1.35f
            ),
            PlatformDef("sd_p10", 2270f, 400f, 215f, 140f, PlatformStyle.SOLID_TILE),

            // Section 5: Garden dock + Fountain 2 + upper sky wooden bridge & floating bridge
            PlatformDef("sd_p11", 2550f, 395f, 165f, 26f, PlatformStyle.WOOD_DOCK),
            PlatformDef("sd_p12_sky", 2675f, 245f, 185f, 24f, PlatformStyle.BRIDGE_WOOD, oneWay = true),
            PlatformDef(
                id = "sd_p13",
                x = 2785f,
                y = 395f,
                width = 175f,
                height = 26f,
                style = PlatformStyle.BRIDGE_WOOD,
                moveDy = -42f,
                moveSpeed = 1.45f
            ),

            // Section 6: Grand destination terrace & celebratory flower gate
            PlatformDef("sd_p14", 3025f, 385f, 335f, 155f, PlatformStyle.SOLID_TILE)
        ),
        traps = listOf(
            // Zero spikes in Spouse's Day Challenge — only friendly garden water fountains!
            TrapDef(
                id = "sd_f1",
                type = TrapType.FOUNTAIN_JET,
                x = 1580f,
                y = 390f,
                width = 48f,
                height = 20f,
                cycleSec = 2.0f
            ),
            TrapDef(
                id = "sd_f2",
                type = TrapType.FOUNTAIN_JET,
                x = 2610f,
                y = 375f,
                width = 48f,
                height = 20f,
                cycleSec = 1.9f
            )
        ),
        collectibles = listOf(
            CollectibleDef("sd_c1", 145f, 392f, kind = CollectibleKind.PETAL_CLUSTER),
            CollectibleDef("sd_c2", 222f, 290f, kind = CollectibleKind.ROSE_FLOWER),
            CollectibleDef("sd_c3", 342f, 336f, kind = CollectibleKind.BLOSSOM),
            CollectibleDef("sd_c4", 442f, 344f, kind = CollectibleKind.NARCISSUS),
            CollectibleDef("sd_c5", 540f, 326f, kind = CollectibleKind.AUTUMN_LEAF),
            CollectibleDef("sd_c6", 655f, 334f, kind = CollectibleKind.SCALLOP_SHELL),
            CollectibleDef("sd_c7", 815f, 340f, kind = CollectibleKind.BUTTERFLY),
            CollectibleDef("sd_c8", 945f, 232f, kind = CollectibleKind.PEARL),
            CollectibleDef("sd_c9", 915f, 358f, kind = CollectibleKind.STARFISH),
            CollectibleDef("sd_c10", 1175f, 354f, kind = CollectibleKind.ROSE_FLOWER),
            CollectibleDef("sd_c11", 1245f, 338f, kind = CollectibleKind.PETAL_CLUSTER),
            CollectibleDef("sd_c12", 1310f, 354f, kind = CollectibleKind.GEM),
            CollectibleDef("sd_c13", 1568f, 206f, kind = CollectibleKind.BUTTERFLY),
            CollectibleDef("sd_c14", 1632f, 206f, kind = CollectibleKind.PEARL),
            CollectibleDef("sd_c15", 1822f, 344f, kind = CollectibleKind.BLOSSOM),
            CollectibleDef("sd_c16", 2045f, 322f, kind = CollectibleKind.AUTUMN_LEAF),
            CollectibleDef("sd_c17", 2120f, 310f, kind = CollectibleKind.GEM),
            CollectibleDef("sd_c18", 2415f, 358f, kind = CollectibleKind.SCALLOP_SHELL),
            CollectibleDef("sd_c19", 2735f, 202f, kind = CollectibleKind.ROSE_FLOWER),
            CollectibleDef("sd_c20", 2805f, 202f, kind = CollectibleKind.STARFISH),
            CollectibleDef("sd_c21", 2872f, 320f, kind = CollectibleKind.NARCISSUS),
            CollectibleDef("sd_c22", 3130f, 342f, kind = CollectibleKind.BUTTERFLY),
            CollectibleDef("sd_c23", 3190f, 342f, kind = CollectibleKind.ROSE_FLOWER)
        ),
        checkpoints = listOf(
            CheckpointDef("sd_cp1", 1455f, 410f),
            CheckpointDef("sd_cp2", 2350f, 400f)
        ),
        exit = ExitDef(
            x = 3255f,
            y = 313f,
            width = 48f,
            height = 72f
        )
    )
}
