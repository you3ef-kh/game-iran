package com.example.features.regionsession

import com.example.features.levels.CheckpointDef
import com.example.features.levels.CollectibleDef
import com.example.features.levels.CollectibleKind
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.levels.UrbanPropDef
import com.example.features.levels.UrbanPropKind
import com.example.features.regions.RegionId

object RegionSessionCatalog {
    const val ISFAHAN_SESSION_ID = "region_session_isfahan"
    const val ISFAHAN_SEG_1_ID = "isfahan_01"
    const val ISFAHAN_SEG_2_ID = "isfahan_seg_2"

    fun buildForRegion(regionId: RegionId, allLevels: List<LevelDefinition>): RegionDefinition? {
        if (regionId != RegionId.ISFAHAN) return null
        val isfahan01 = allLevels.find { it.levelId == ISFAHAN_SEG_1_ID } ?: return null
        return buildIsfahanPrototype(isfahan01)
    }

    fun buildIsfahanPrototype(isfahan01: LevelDefinition): RegionDefinition {
        val seg1Width = isfahan01.worldWidth
        val seg2Width = 1280f
        val boundaryX = seg1Width

        val segment1 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_1_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 1,
            titleFa = isfahan01.levelName,
            visualTheme = isfahan01.visualTheme,
            styleSourceLevelId = isfahan01.levelId,
            worldOffsetX = 0f,
            worldOffsetY = 0f,
            localWidth = seg1Width,
            localHeight = isfahan01.worldHeight,
            localSpawnX = isfahan01.spawnX,
            localSpawnY = isfahan01.spawnY,
            hasDash = isfahan01.hasDash,
            difficulty = isfahan01.difficulty,
            hintFa = isfahan01.hintFa,
            platforms = isfahan01.platforms,
            traps = isfahan01.traps,
            collectibles = isfahan01.collectibles,
            checkpoints = isfahan01.checkpoints,
            environmentEvents = isfahan01.environmentEvents,
            wildlife = isfahan01.wildlife,
            urbanProps = isfahan01.urbanProps,
            endExit = null, // Internal connection transitions directly to Segment 2
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_1_ID,
                toSegmentId = ISFAHAN_SEG_2_ID,
                boundaryX = boundaryX,
                preloadTriggerX = 1050f,
                streamInStartX = 1220f,
                unloadPreviousAfterX = boundaryX + 560f
            )
        )

        // Connected Region Session Segment 2: "گذرگاه تاریخی شرقی" with its own twilight covered corridor theme.
        // Local x=0..340 at y=415 sits flush with Segment 1's final p5 (1455..1760, y=415).
        val segment2 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_2_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 2,
            titleFa = "گذرگاه تاریخی شرقی",
            visualTheme = StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR,
            styleSourceLevelId = ISFAHAN_SEG_2_ID,
            worldOffsetX = boundaryX,
            worldOffsetY = 0f,
            localWidth = seg2Width,
            localHeight = isfahan01.worldHeight,
            localSpawnX = 64f,
            localSpawnY = 361f,
            hasDash = isfahan01.hasDash,
            difficulty = isfahan01.difficulty,
            hintFa = "از گذرگاه تاریخی شرقی و سکوی چوبی متحرک عبور کن و به دروازه پایانی سفر اصفهان برس!",
            platforms = listOf(
                PlatformDef(
                    id = "s2_p1",
                    x = 0f,
                    y = 415f,
                    width = 340f,
                    height = 125f,
                    style = PlatformStyle.SOLID_TILE
                ),
                PlatformDef(
                    id = "s2_p2",
                    x = 420f,
                    y = 375f,
                    width = 220f,
                    height = 165f,
                    style = PlatformStyle.SOLID_TILE
                ),
                PlatformDef(
                    id = "s2_p3_bridge",
                    x = 700f,
                    y = 335f,
                    width = 150f,
                    height = 22f,
                    style = PlatformStyle.BRIDGE_WOOD,
                    oneWay = true,
                    moveDx = 80f,
                    moveSpeed = 1.25f
                ),
                PlatformDef(
                    id = "s2_p4_end",
                    x = 920f,
                    y = 385f,
                    width = 360f,
                    height = 155f,
                    style = PlatformStyle.SOLID_TILE
                )
            ),
            traps = listOf(
                TrapDef(
                    id = "s2_spike",
                    type = TrapType.HIDDEN_SPIKE,
                    x = 1000f,
                    y = 357f,
                    width = 44f,
                    height = 28f,
                    triggerX = 980f,
                    triggerY = 365f,
                    triggerRadius = 90f,
                    delaySec = 0.34f
                )
            ),
            collectibles = listOf(
                CollectibleDef(id = "s2_c1", x = 380f, y = 325f, kind = CollectibleKind.GEM),
                CollectibleDef(id = "s2_c2", x = 530f, y = 315f, kind = CollectibleKind.GEM),
                CollectibleDef(id = "s2_c3", x = 800f, y = 275f, kind = CollectibleKind.GEM)
            ),
            checkpoints = listOf(
                CheckpointDef(id = "s2_cp1", x = 180f, y = 415f)
            ),
            urbanProps = listOf(
                UrbanPropDef(id = "s2_u1", kind = UrbanPropKind.PARK_BENCH, x = 96f, y = 385f, width = 52f, height = 30f),
                UrbanPropDef(id = "s2_u2", kind = UrbanPropKind.STREET_LAMP, x = 955f, y = 280f, width = 32f, height = 105f)
            ),
            endExit = ExitDef(x = 1170f, y = 313f, width = 48f, height = 72f),
            connectionOut = null
        )

        return RegionDefinition(
            regionId = RegionId.ISFAHAN,
            sessionId = ISFAHAN_SESSION_ID,
            titleFa = "سفر پیوسته اصفهان",
            startSegmentId = ISFAHAN_SEG_1_ID,
            segments = listOf(segment1, segment2),
            totalWorldWidth = seg1Width + seg2Width,
            totalWorldHeight = isfahan01.worldHeight
        )
    }
}
