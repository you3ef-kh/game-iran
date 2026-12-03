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
    const val ISFAHAN_SEG_3_ID = "isfahan_02"
    const val ISFAHAN_SEG_4_ID = "isfahan_04"
    const val ISFAHAN_SEG_5_ID = "isfahan_05"
    const val ISFAHAN_SEG_6_ID = "isfahan_06"

    fun buildForRegion(regionId: RegionId, allLevels: List<LevelDefinition>): RegionDefinition? {
        if (regionId != RegionId.ISFAHAN) return null
        val isfahan01 = allLevels.find { it.levelId == ISFAHAN_SEG_1_ID } ?: return null
        val isfahan02 = allLevels.find { it.levelId == ISFAHAN_SEG_3_ID } ?: return null
        val isfahan04 = allLevels.find { it.levelId == ISFAHAN_SEG_4_ID } ?: return null
        val isfahan05 = allLevels.find { it.levelId == ISFAHAN_SEG_5_ID } ?: return null
        val isfahan06 = allLevels.find { it.levelId == ISFAHAN_SEG_6_ID } ?: return null
        return buildIsfahanSession(isfahan01, isfahan02, isfahan04, isfahan05, isfahan06)
    }

    fun buildIsfahanSession(
        isfahan01: LevelDefinition,
        isfahan02: LevelDefinition,
        isfahan04: LevelDefinition,
        isfahan05: LevelDefinition,
        isfahan06: LevelDefinition
    ): RegionDefinition {
        // Global X/Y offsets chosen so all 5 segment boundaries sit flush (0px height step) and global Y >= 0.
        val seg1OffsetX = 0f
        val seg1OffsetY = 890f
        val seg1Width = isfahan01.worldWidth // 1760

        val seg2OffsetX = seg1OffsetX + seg1Width // 1760
        val seg2OffsetY = 890f
        val seg2Width = 1280f

        val seg3OffsetX = seg2OffsetX + seg2Width // 3040
        val seg3OffsetY = 845f
        val seg3Width = isfahan02.worldWidth // 1880

        val seg4OffsetX = seg3OffsetX + seg3Width // 4920
        val seg4OffsetY = 615f
        val seg4Width = isfahan04.worldWidth // 2220

        val seg5OffsetX = seg4OffsetX + seg4Width // 7140
        val seg5OffsetY = 175f
        val seg5Width = isfahan05.worldWidth // 2360

        val seg6OffsetX = seg5OffsetX + seg5Width // 9500
        val seg6OffsetY = 0f
        val seg6Width = isfahan06.worldWidth // 2580

        val segment1 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_1_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 1,
            titleFa = isfahan01.levelName,
            visualTheme = isfahan01.visualTheme,
            styleSourceLevelId = isfahan01.levelId,
            worldOffsetX = seg1OffsetX,
            worldOffsetY = seg1OffsetY,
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
            endExit = null,
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_1_ID,
                toSegmentId = ISFAHAN_SEG_2_ID,
                boundaryX = seg2OffsetX,
                preloadTriggerX = seg2OffsetX - 710f, // 1050
                streamInStartX = seg2OffsetX - 540f,  // 1220
                unloadPreviousAfterX = seg2OffsetX + 560f // 2320
            )
        )

        // Segment 2: "گذرگاه تاریخی شرقی" — connects flush from Seg 1 (global y=1305) to Seg 3 Khaju Bridge (global y=1275).
        val segment2 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_2_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 2,
            titleFa = "گذرگاه تاریخی شرقی",
            visualTheme = StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR,
            styleSourceLevelId = ISFAHAN_SEG_2_ID,
            worldOffsetX = seg2OffsetX,
            worldOffsetY = seg2OffsetY,
            localWidth = seg2Width,
            localHeight = 540f,
            localSpawnX = 64f,
            localSpawnY = 361f,
            hasDash = false,
            difficulty = isfahan01.difficulty,
            hintFa = "از گذرگاه تاریخی شرقی و سکوی چوبی متحرک عبور کن و به سوی پل خواجو پیش برو!",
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
            endExit = null,
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_2_ID,
                toSegmentId = ISFAHAN_SEG_3_ID,
                boundaryX = seg3OffsetX,
                preloadTriggerX = seg3OffsetX - 720f, // 2320
                streamInStartX = seg3OffsetX - 540f,  // 2500
                unloadPreviousAfterX = seg3OffsetX + 580f // 3620
            )
        )

        // Segment 3: پل خواجو (isfahan_02)
        val segment3 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_3_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 3,
            titleFa = isfahan02.levelName,
            visualTheme = isfahan02.visualTheme,
            styleSourceLevelId = isfahan02.levelId,
            worldOffsetX = seg3OffsetX,
            worldOffsetY = seg3OffsetY,
            localWidth = seg3Width,
            localHeight = isfahan02.worldHeight,
            localSpawnX = isfahan02.spawnX,
            localSpawnY = isfahan02.spawnY,
            hasDash = isfahan02.hasDash,
            difficulty = isfahan02.difficulty,
            hintFa = isfahan02.hintFa,
            platforms = isfahan02.platforms,
            traps = isfahan02.traps,
            collectibles = isfahan02.collectibles,
            checkpoints = isfahan02.checkpoints,
            environmentEvents = isfahan02.environmentEvents,
            wildlife = isfahan02.wildlife,
            urbanProps = isfahan02.urbanProps,
            endExit = null,
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_3_ID,
                toSegmentId = ISFAHAN_SEG_4_ID,
                boundaryX = seg4OffsetX,
                preloadTriggerX = seg4OffsetX - 720f, // 4200
                streamInStartX = seg4OffsetX - 540f,  // 4380
                unloadPreviousAfterX = seg4OffsetX + 580f // 5500
            )
        )

        // Segment 4: سی‌وسه‌پل (isfahan_04) — geometry, traps, visualTheme & renderer 100% untouched.
        val segment4 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_4_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 4,
            titleFa = isfahan04.levelName,
            visualTheme = isfahan04.visualTheme,
            styleSourceLevelId = isfahan04.levelId,
            worldOffsetX = seg4OffsetX,
            worldOffsetY = seg4OffsetY,
            localWidth = seg4Width,
            localHeight = isfahan04.worldHeight,
            localSpawnX = isfahan04.spawnX,
            localSpawnY = isfahan04.spawnY,
            hasDash = isfahan04.hasDash,
            difficulty = isfahan04.difficulty,
            hintFa = isfahan04.hintFa,
            platforms = isfahan04.platforms,
            traps = isfahan04.traps,
            collectibles = isfahan04.collectibles,
            checkpoints = isfahan04.checkpoints,
            environmentEvents = isfahan04.environmentEvents,
            wildlife = isfahan04.wildlife,
            urbanProps = isfahan04.urbanProps,
            endExit = null,
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_4_ID,
                toSegmentId = ISFAHAN_SEG_5_ID,
                boundaryX = seg5OffsetX,
                preloadTriggerX = seg5OffsetX - 720f, // 6420
                streamInStartX = seg5OffsetX - 540f,  // 6600
                unloadPreviousAfterX = seg5OffsetX + 580f // 7720
            )
        )

        // Segment 5: زیرگذر صفوی (isfahan_05)
        val segment5 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_5_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 5,
            titleFa = isfahan05.levelName,
            visualTheme = isfahan05.visualTheme,
            styleSourceLevelId = isfahan05.levelId,
            worldOffsetX = seg5OffsetX,
            worldOffsetY = seg5OffsetY,
            localWidth = seg5Width,
            localHeight = isfahan05.worldHeight,
            localSpawnX = isfahan05.spawnX,
            localSpawnY = isfahan05.spawnY,
            hasDash = isfahan05.hasDash,
            difficulty = isfahan05.difficulty,
            hintFa = isfahan05.hintFa,
            platforms = isfahan05.platforms,
            traps = isfahan05.traps,
            collectibles = isfahan05.collectibles,
            checkpoints = isfahan05.checkpoints,
            environmentEvents = isfahan05.environmentEvents,
            wildlife = isfahan05.wildlife,
            urbanProps = isfahan05.urbanProps,
            endExit = null,
            connectionOut = SegmentConnection(
                fromSegmentId = ISFAHAN_SEG_5_ID,
                toSegmentId = ISFAHAN_SEG_6_ID,
                boundaryX = seg6OffsetX,
                preloadTriggerX = seg6OffsetX - 720f, // 8780
                streamInStartX = seg6OffsetX - 540f,  // 8960
                unloadPreviousAfterX = seg6OffsetX + 580f // 10080
            )
        )

        // Segment 6: موج زاینده‌رود (isfahan_06) — final segment with the ONLY active endExit in the Region Session.
        val segment6 = SegmentDefinition(
            segmentId = ISFAHAN_SEG_6_ID,
            regionId = RegionId.ISFAHAN,
            orderInRegion = 6,
            titleFa = isfahan06.levelName,
            visualTheme = isfahan06.visualTheme,
            styleSourceLevelId = isfahan06.levelId,
            worldOffsetX = seg6OffsetX,
            worldOffsetY = seg6OffsetY,
            localWidth = seg6Width,
            localHeight = isfahan06.worldHeight,
            localSpawnX = isfahan06.spawnX,
            localSpawnY = isfahan06.spawnY,
            hasDash = isfahan06.hasDash,
            difficulty = isfahan06.difficulty,
            hintFa = isfahan06.hintFa,
            platforms = isfahan06.platforms,
            traps = isfahan06.traps,
            collectibles = isfahan06.collectibles,
            checkpoints = isfahan06.checkpoints,
            environmentEvents = isfahan06.environmentEvents,
            wildlife = isfahan06.wildlife,
            urbanProps = isfahan06.urbanProps,
            endExit = isfahan06.exit,
            connectionOut = null
        )

        val segments = listOf(segment1, segment2, segment3, segment4, segment5, segment6)
        val totalWorldWidth = segments.maxOf { it.globalEndX }
        val totalWorldHeight = segments.maxOf { it.worldOffsetY + it.localHeight }

        return RegionDefinition(
            regionId = RegionId.ISFAHAN,
            sessionId = ISFAHAN_SESSION_ID,
            titleFa = "سفر پیوسته اصفهان",
            startSegmentId = ISFAHAN_SEG_1_ID,
            segments = segments,
            totalWorldWidth = totalWorldWidth,
            totalWorldHeight = totalWorldHeight
        )
    }
}
