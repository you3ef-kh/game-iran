package com.example.features.levels

import com.example.features.regions.RegionId

enum class LevelDifficulty(
    val titleFa: String,
    val colorHex: Long,
    val defaultChances: Int,
    val airBoostImpulse: Float
) {
    EASY("آسان", 0xFF2A9D8F, 4, -485f),
    NORMAL("متوسط", 0xFFF4A261, 3, -455f),
    HARD("دشوار", 0xFFE63946, 2, -430f),
    EXPERT("دشوار", 0xFFE63946, 2, -430f);

    companion object {
        fun fromString(value: String): LevelDifficulty = when (value.uppercase()) {
            "MEDIUM", "NORMAL" -> NORMAL
            "HARD", "EXPERT" -> HARD
            else -> EASY
        }
    }
}

enum class StageVisualTheme {
    ISFAHAN_NAQSH_E_JAHAN,
    ISFAHAN_BRIDGE_RIVER,
    ISFAHAN_BAZAAR_ARCHES,
    YAZD_MUD_ALLEYS,
    YAZD_BADGIR_SKYLINE,
    YAZD_DESERT_MIRAGE,
    SHIRAZ_BAGH_ERAM,
    SHIRAZ_DARVAZEH_QURAN,
    SHIRAZ_TAKHT_E_JAMSHID,
    SHIRAZ_HAFEZIEH;

    companion object {
        fun resolve(rawTheme: String?, levelId: String, regionId: RegionId): StageVisualTheme {
            val explicit = rawTheme?.trim()?.uppercase()
            if (!explicit.isNullOrEmpty()) {
                entries.find { it.name == explicit }?.let { return it }
            }
            return when (levelId) {
                "isfahan_01", "isfahan_03", "isfahan_07" -> ISFAHAN_NAQSH_E_JAHAN
                "isfahan_02", "isfahan_04", "isfahan_06" -> ISFAHAN_BRIDGE_RIVER
                "isfahan_05" -> ISFAHAN_BAZAAR_ARCHES
                "yazd_01", "yazd_06" -> YAZD_MUD_ALLEYS
                "yazd_02", "yazd_05", "yazd_07" -> YAZD_BADGIR_SKYLINE
                "yazd_03", "yazd_04" -> YAZD_DESERT_MIRAGE
                "shiraz_01", "shiraz_02" -> SHIRAZ_BAGH_ERAM
                "shiraz_03" -> SHIRAZ_DARVAZEH_QURAN
                "shiraz_05" -> SHIRAZ_HAFEZIEH
                "shiraz_04", "shiraz_06", "shiraz_07" -> SHIRAZ_TAKHT_E_JAMSHID
                else -> when (regionId) {
                    RegionId.YAZD -> YAZD_BADGIR_SKYLINE
                    RegionId.SHIRAZ -> SHIRAZ_TAKHT_E_JAMSHID
                    else -> ISFAHAN_NAQSH_E_JAHAN
                }
            }
        }
    }
}

enum class PlatformStyle {
    SOLID_TILE,
    BRIDGE_WOOD,
    DESERT_BRICK,
    STONE_PILLAR,
    MUD_SLOW
}

data class PlatformDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val style: PlatformStyle = PlatformStyle.SOLID_TILE,
    val oneWay: Boolean = false,
    val moveDx: Float = 0f,
    val moveDy: Float = 0f,
    val moveSpeed: Float = 0f
)

enum class TrapType {
    DISAPPEARING_GROUND,
    FALLING_PLATFORM,
    HIDDEN_SPIKE,
    MOVING_WALL,
    FAKE_EXIT,
    FALLING_CEILING,
    SUDDEN_PIT,
    MOVING_OBSTACLE,
    TRIGGERED_TRAP,
    INVISIBLE_PLATFORM,
    MOVING_EXIT,
    DYNAMIC_ENVIRONMENT;

    companion object {
        fun fromString(raw: String): TrapType =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: HIDDEN_SPIKE
    }
}

data class TrapDef(
    val id: String,
    val type: TrapType,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val triggerX: Float = x,
    val triggerY: Float = y,
    val triggerRadius: Float = 90f,
    val moveDx: Float = 0f,
    val moveDy: Float = 0f,
    val speed: Float = 140f,
    val delaySec: Float = 0.25f,
    val cycleSec: Float = 0f,
    val initiallyVisible: Boolean = true,
    val labelFa: String = ""
)

data class CollectibleDef(
    val id: String,
    val x: Float,
    val y: Float
)

data class CheckpointDef(
    val id: String,
    val x: Float,
    val y: Float
)

data class ExitDef(
    val x: Float,
    val y: Float,
    val width: Float = 48f,
    val height: Float = 72f,
    val moveDx: Float = 0f,
    val moveDy: Float = 0f,
    val triggerDistance: Float = 0f,
    val speed: Float = 220f
)

data class EnvironmentEventDef(
    val type: String, // "WIND_GUST", "SAND_WAVE", "COLUMN_SHIFT"
    val forceX: Float = 0f,
    val periodSec: Float = 4.0f,
    val activeDurationSec: Float = 1.6f
)

data class LevelDefinition(
    val levelId: String,
    val regionId: RegionId,
    val orderInRegion: Int,
    val levelName: String,
    val difficulty: LevelDifficulty,
    val background: String,
    val visualTheme: StageVisualTheme = StageVisualTheme.resolve(background, levelId, regionId),
    val worldWidth: Float,
    val worldHeight: Float,
    val spawnX: Float,
    val spawnY: Float,
    val hasDash: Boolean,
    val parTimeSec: Float,
    val hintFa: String,
    val specialMechanicFa: String,
    val platforms: List<PlatformDef>,
    val traps: List<TrapDef>,
    val collectibles: List<CollectibleDef>,
    val exit: ExitDef,
    val environmentEvents: List<EnvironmentEventDef> = emptyList(),
    val checkpoints: List<CheckpointDef> = emptyList()
)
