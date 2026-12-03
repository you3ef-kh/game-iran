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
    ISFAHAN_SIO_SE_POL,
    ISFAHAN_BAZAAR_ARCHES,
    ISFAHAN_EASTERN_CORRIDOR,
    YAZD_MUD_ALLEYS,
    YAZD_BADGIR_SKYLINE,
    YAZD_DESERT_MIRAGE,
    SHIRAZ_BAGH_ERAM,
    SHIRAZ_DARVAZEH_QURAN,
    SHIRAZ_TAKHT_E_JAMSHID,
    SHIRAZ_HAFEZIEH,
    GILAN_HYRCANIAN_FOREST,
    GILAN_WATERFALL_RIVER,
    GILAN_MASOULEH,
    GILAN_QALEH_RUDKHAN,
    GILAN_ANZALI_LAGOON,
    KHUZESTAN_PALMS,
    KHUZESTAN_VILLAGE,
    KHUZESTAN_SHADEGAN,
    KHUZESTAN_SHUSHTAR,
    BEHBAHAN_ARJAN,
    BEHBAHAN_CHAHARTAQI,
    BEHBAHAN_QALEH_MADRESEH,
    BEHBAHAN_MARUN_DAM,
    BEHBAHAN_NARGES,
    KERMAN_ARG_BAM,
    KERMAN_ARG_RAYEN,
    KERMAN_SHAZDEH_GARDEN,
    KERMAN_KALUTS,
    KERMAN_MEYMAND,
    HORMOZGAN_HARBOR,
    HORMOZGAN_QESHM,
    HORMOZGAN_HORMOZ,
    HORMOZGAN_KISH,
    TEHRAN_MILAD_SKYLINE,
    TEHRAN_AZADI_SQUARE,
    TEHRAN_GOLESTAN_PALACE,
    TEHRAN_DARBAND,
    TEHRAN_TOCHAL_PEAKS,
    ALBORZ_CHALOUS_ROAD,
    ALBORZ_AMIR_KABIR_DAM,
    ALBORZ_SHAHRESTANAK,
    ALBORZ_TALEQAN,
    KHORASAN_TUS_FERDOWSI,
    KHORASAN_KOOH_SANGI,
    KHORASAN_MASHHAD_HERITAGE,
    KHORASAN_KANG_VILLAGE,
    KOHGILUYEH_YASUJ,
    KOHGILUYEH_SISAKHT,
    KOHGILUYEH_DENA_RANGE,
    KOHGILUYEH_MARGOON,
    LORESTAN_KIYU_LAKE,
    LORESTAN_SHAPOURI_BRIDGE,
    LORESTAN_FALAK_OL_AFLAK,
    LORESTAN_BISHEH_WATERFALL;

    companion object {
        fun resolve(rawTheme: String?, levelId: String, regionId: RegionId): StageVisualTheme {
            val explicit = rawTheme?.trim()?.uppercase()
            if (!explicit.isNullOrEmpty()) {
                entries.find { it.name == explicit }?.let { return it }
            }
            return when (levelId) {
                "isfahan_01" -> ISFAHAN_NAQSH_E_JAHAN
                "isfahan_02", "isfahan_06" -> ISFAHAN_BRIDGE_RIVER
                "isfahan_04" -> ISFAHAN_SIO_SE_POL
                "isfahan_05" -> ISFAHAN_BAZAAR_ARCHES
                "isfahan_seg_2" -> ISFAHAN_EASTERN_CORRIDOR
                "yazd_01", "yazd_06" -> YAZD_MUD_ALLEYS
                "yazd_02", "yazd_05", "yazd_07" -> YAZD_BADGIR_SKYLINE
                "yazd_03", "yazd_04" -> YAZD_DESERT_MIRAGE
                "shiraz_01", "shiraz_02" -> SHIRAZ_BAGH_ERAM
                "shiraz_03" -> SHIRAZ_DARVAZEH_QURAN
                "shiraz_05" -> SHIRAZ_HAFEZIEH
                "shiraz_04", "shiraz_06", "shiraz_07" -> SHIRAZ_TAKHT_E_JAMSHID
                "gilan_01" -> GILAN_HYRCANIAN_FOREST
                "gilan_02" -> GILAN_WATERFALL_RIVER
                "gilan_03" -> GILAN_MASOULEH
                "gilan_04" -> GILAN_QALEH_RUDKHAN
                "gilan_05" -> GILAN_ANZALI_LAGOON
                "khuzestan_01" -> KHUZESTAN_PALMS
                "khuzestan_02" -> KHUZESTAN_VILLAGE
                "khuzestan_03" -> KHUZESTAN_SHADEGAN
                "khuzestan_04" -> KHUZESTAN_SHUSHTAR
                "khuzestan_05" -> BEHBAHAN_ARJAN
                "khuzestan_06" -> BEHBAHAN_CHAHARTAQI
                "khuzestan_07" -> BEHBAHAN_QALEH_MADRESEH
                "khuzestan_08" -> BEHBAHAN_MARUN_DAM
                "khuzestan_09" -> BEHBAHAN_NARGES
                "kerman_01" -> KERMAN_ARG_BAM
                "kerman_02" -> KERMAN_ARG_RAYEN
                "kerman_03" -> KERMAN_SHAZDEH_GARDEN
                "kerman_04" -> KERMAN_KALUTS
                "kerman_05" -> KERMAN_MEYMAND
                "hormozgan_01" -> HORMOZGAN_HARBOR
                "hormozgan_02" -> HORMOZGAN_QESHM
                "hormozgan_03" -> HORMOZGAN_HORMOZ
                "hormozgan_04" -> HORMOZGAN_KISH
                "tehran_01" -> TEHRAN_MILAD_SKYLINE
                "tehran_02" -> TEHRAN_AZADI_SQUARE
                "tehran_03" -> TEHRAN_GOLESTAN_PALACE
                "tehran_04" -> TEHRAN_DARBAND
                "tehran_05" -> TEHRAN_TOCHAL_PEAKS
                "alborz_01" -> ALBORZ_CHALOUS_ROAD
                "alborz_02" -> ALBORZ_AMIR_KABIR_DAM
                "alborz_03" -> ALBORZ_SHAHRESTANAK
                "alborz_04" -> ALBORZ_TALEQAN
                "khorasan_01" -> KHORASAN_TUS_FERDOWSI
                "khorasan_02" -> KHORASAN_KOOH_SANGI
                "khorasan_03" -> KHORASAN_MASHHAD_HERITAGE
                "khorasan_04" -> KHORASAN_KANG_VILLAGE
                "kohgiluyeh_01" -> KOHGILUYEH_YASUJ
                "kohgiluyeh_02" -> KOHGILUYEH_SISAKHT
                "kohgiluyeh_03" -> KOHGILUYEH_DENA_RANGE
                "kohgiluyeh_04" -> KOHGILUYEH_MARGOON
                "lorestan_01" -> LORESTAN_KIYU_LAKE
                "lorestan_02" -> LORESTAN_SHAPOURI_BRIDGE
                "lorestan_03" -> LORESTAN_FALAK_OL_AFLAK
                "lorestan_04" -> LORESTAN_BISHEH_WATERFALL
                else -> when (regionId) {
                    RegionId.YAZD -> YAZD_BADGIR_SKYLINE
                    RegionId.SHIRAZ -> SHIRAZ_TAKHT_E_JAMSHID
                    RegionId.GILAN -> GILAN_HYRCANIAN_FOREST
                    RegionId.KHUZESTAN -> KHUZESTAN_PALMS
                    RegionId.KERMAN -> KERMAN_ARG_BAM
                    RegionId.HORMOZGAN -> HORMOZGAN_HARBOR
                    RegionId.TEHRAN -> TEHRAN_MILAD_SKYLINE
                    RegionId.ALBORZ -> ALBORZ_CHALOUS_ROAD
                    RegionId.KHORASAN_RAZAVI -> KHORASAN_TUS_FERDOWSI
                    RegionId.KOHGILUYEH -> KOHGILUYEH_YASUJ
                    RegionId.LORESTAN -> LORESTAN_KIYU_LAKE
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
    MUD_SLOW,
    FLOATING_RAFT,
    BENDING_BRANCH,
    WOOD_DOCK,
    CORAL_ROCK,
    RED_SOIL,
    ELEVATOR_STONE,
    URBAN_ASPHALT,
    STEEL_BEAM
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
    val moveSpeed: Float = 0f,
    val pauseSec: Float = 0f,
    val visualStyle: String = ""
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
    DYNAMIC_ENVIRONMENT,
    FOUNTAIN_JET,
    SPRING_PAD,
    FRAGILE_BRIDGE,
    WIND_UPDRAFT,
    WATERFALL_ZONE,
    SWINGING_ROPE,
    PRESSURE_PLATE,
    LEVER_SWITCH,
    ACTIVATABLE_GATE,
    ACTIVATABLE_BRIDGE;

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
    val labelFa: String = "",
    val visualStyle: String = "",
    val linkId: String = "",
    val targetId: String = ""
)

enum class CollectibleKind(val titleFa: String) {
    GEM("فیروزه"),
    TEA_LEAF("برگ چای و جنگل"),
    DATE("خرما"),
    NARCISSUS("گل نرگس"),
    ARJAN_RING("حلقه طلایی ارجان"),
    PISTACHIO("پسته کرمان"),
    SHELL("صدف دریایی"),
    PEARL("مروارید خلیج فارس"),
    FISH_SHRIMP("ماهی و میگو"),
    ROSE_FLOWER("گل رز باغ مهر"),
    BLOSSOM("شکوفه بهاری"),
    PETAL_CLUSTER("گلبرگ‌های گل"),
    SCALLOP_SHELL("گوشماهی صدفی"),
    STARFISH("ستاره دریایی"),
    AUTUMN_LEAF("برگ رنگی"),
    BUTTERFLY("پروانه زرین"),
    SAFFRON("زعفران خراسان"),
    APPLE("سیب کوهستان"),
    OAK_ACORN("بلوط زاگرس"),
    POMEGRANATE("انار بهاری");

    companion object {
        fun fromString(raw: String): CollectibleKind =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: GEM
    }
}

data class CollectibleDef(
    val id: String,
    val x: Float,
    val y: Float,
    val kind: CollectibleKind = CollectibleKind.GEM,
    val relicId: String? = null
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
    val type: String, // "WIND_GUST", "SAND_WAVE", "COLUMN_SHIFT", "WATER_CURRENT", "SAND_STORM"
    val forceX: Float = 0f,
    val periodSec: Float = 4.0f,
    val activeDurationSec: Float = 1.6f
)

enum class WildlifeSpecies(val isWild: Boolean) {
    MOUNTAIN_GOAT(true),
    WILD_RAM(true),
    FOX(true),
    WOLF(true),
    BROWN_BEAR(true),
    EAGLE(true),
    WILD_BOAR(true),
    DEER(true),
    SHEEP(false),
    DOMESTIC_GOAT(false),
    COW(false),
    HORSE(false),
    DONKEY(false),
    PASTORAL_DOG(false);

    companion object {
        fun fromString(raw: String): WildlifeSpecies =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: SHEEP
    }
}

enum class WildlifeBehavior {
    ROAM,
    GRAZE,
    FLEE_PLAYER,
    FLY_ACROSS,
    REST;

    companion object {
        fun fromString(raw: String): WildlifeBehavior =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: ROAM
    }
}

data class WildlifeDef(
    val id: String,
    val species: WildlifeSpecies,
    val x: Float,
    val y: Float,
    val patrolDx: Float = 90f,
    val speed: Float = 38f,
    val behavior: WildlifeBehavior = WildlifeBehavior.ROAM,
    val count: Int = 1,
    val scale: Float = 1.0f
)

enum class UrbanPropKind {
    SKY_TOWER,
    APARTMENT_BLOCK,
    TRAFFIC_LIGHT,
    STREET_LAMP,
    OVERPASS_PILLAR,
    PARK_BENCH,
    CONSTRUCTION_CRANE,
    BILLBOARD,
    TAXI_DECOR,
    CITY_BUS_DECOR,
    AIRPLANE_FLYOVER,
    RUNWAY_LIGHTS,
    METRO_SIGN;

    companion object {
        fun fromString(raw: String): UrbanPropKind =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: STREET_LAMP
    }
}

data class UrbanPropDef(
    val id: String,
    val kind: UrbanPropKind,
    val x: Float,
    val y: Float,
    val width: Float = 64f,
    val height: Float = 80f,
    val moveDx: Float = 0f,
    val speed: Float = 0f
)

data class LevelDefinition(
    val levelId: String,
    val regionId: RegionId,
    val orderInRegion: Int,
    val levelName: String,
    val subRegionFa: String = "",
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
    val checkpoints: List<CheckpointDef> = emptyList(),
    val wildlife: List<WildlifeDef> = emptyList(),
    val urbanProps: List<UrbanPropDef> = emptyList()
)
