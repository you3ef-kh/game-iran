package com.example.features.regionsession

import com.example.features.levels.CheckpointDef
import com.example.features.levels.CollectibleDef
import com.example.features.levels.EnvironmentEventDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.PlatformDef
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapDef
import com.example.features.levels.UrbanPropDef
import com.example.features.levels.WildlifeDef
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.obstacles.WildlifeRuntime
import com.example.features.regions.RegionId
import com.example.features.traps.CheckpointRuntime
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime

data class SegmentConnection(
    val fromSegmentId: String,
    val toSegmentId: String,
    val boundaryX: Float,
    val preloadTriggerX: Float,
    val streamInStartX: Float,
    val unloadPreviousAfterX: Float
)

data class SegmentDefinition(
    val segmentId: String,
    val regionId: RegionId,
    val orderInRegion: Int,
    val titleFa: String,
    val visualTheme: StageVisualTheme,
    val styleSourceLevelId: String,
    val worldOffsetX: Float,
    val worldOffsetY: Float,
    val localWidth: Float,
    val localHeight: Float,
    val localSpawnX: Float,
    val localSpawnY: Float,
    val hasDash: Boolean,
    val difficulty: LevelDifficulty,
    val hintFa: String,
    val platforms: List<PlatformDef>,
    val traps: List<TrapDef>,
    val collectibles: List<CollectibleDef>,
    val checkpoints: List<CheckpointDef>,
    val environmentEvents: List<EnvironmentEventDef> = emptyList(),
    val wildlife: List<WildlifeDef> = emptyList(),
    val urbanProps: List<UrbanPropDef> = emptyList(),
    val endExit: ExitDef? = null,
    val connectionOut: SegmentConnection? = null
) {
    val globalStartX: Float get() = worldOffsetX
    val globalEndX: Float get() = worldOffsetX + localWidth
}

data class RegionDefinition(
    val regionId: RegionId,
    val sessionId: String,
    val titleFa: String,
    val startSegmentId: String,
    val segments: List<SegmentDefinition>,
    val totalWorldWidth: Float,
    val totalWorldHeight: Float
) {
    fun findSegment(segmentId: String): SegmentDefinition? =
        segments.find { it.segmentId == segmentId }

    fun indexOfSegment(segmentId: String): Int =
        segments.indexOfFirst { it.segmentId == segmentId }

    fun toSyntheticLevelDefinition(activeSegment: SegmentDefinition = segments.first()): LevelDefinition {
        val lastExit = segments.lastOrNull { it.endExit != null }
        val exitDef = lastExit?.endExit?.let { ex ->
            ex.copy(x = ex.x + lastExit.worldOffsetX, y = ex.y + lastExit.worldOffsetY)
        } ?: ExitDef(x = totalWorldWidth - 90f, y = totalWorldHeight - 140f)
        return LevelDefinition(
            levelId = sessionId,
            regionId = regionId,
            orderInRegion = activeSegment.orderInRegion,
            levelName = titleFa,
            difficulty = activeSegment.difficulty,
            background = regionId.id,
            visualTheme = activeSegment.visualTheme,
            worldWidth = totalWorldWidth,
            worldHeight = totalWorldHeight,
            spawnX = segments.first().localSpawnX + segments.first().worldOffsetX,
            spawnY = segments.first().localSpawnY + segments.first().worldOffsetY,
            hasDash = activeSegment.hasDash,
            parTimeSec = if (segments.size > 2) 220f else 55f,
            hintFa = activeSegment.hintFa,
            specialMechanicFa = "سفر پیوسته بین بخش‌های استان",
            platforms = emptyList(),
            traps = emptyList(),
            collectibles = emptyList(),
            exit = exitDef
        )
    }
}

data class RegionSessionState(
    val regionId: RegionId,
    val sessionId: String,
    val activeSegmentId: String,
    val activeSegmentTitleFa: String,
    val activeSegmentIndex: Int,
    val totalSegments: Int,
    val loadedSegmentIds: List<String>,
    val preloadedSegmentIds: Set<String>,
    val visitedSegmentIds: Set<String>,
    val playerGlobalX: Float,
    val playerGlobalY: Float,
    val elapsedMs: Long,
    val deathsInRun: Int,
    val collectedItemIds: Set<String>,
    val totalItemsInRegion: Int,
    val discoveredCheckpointIds: Set<String>,
    val activeCheckpointId: String?,
    val activeCheckpointGlobalX: Float?,
    val activeCheckpointGlobalY: Float?,
    val activeCheckpointSegmentId: String?,
    val isCompleted: Boolean
)

data class ActiveSegmentRenderSlice(
    val segmentId: String,
    val styleSourceLevelId: String,
    val visualTheme: StageVisualTheme,
    val worldOffsetX: Float,
    val worldOffsetY: Float,
    val localWidth: Float,
    val localHeight: Float = 540f,
    val boundaryGroundYGlobal: Float = 415f
)

/**
 * Single authoritative active-world container for Region Adventure Session.
 * Ensures streamed segments share one physics/collision/render runtime without duplicate updates,
 * duplicate colliders, or duplicate draw passes when adjacent segments overlap near transitions.
 */
class ActiveWorldSlice {
    companion object {
        fun scopedId(segmentId: String, localId: String): String = "$segmentId::$localId"
    }

    private val loadedSegments = LinkedHashMap<String, SegmentDefinition>()
    private val segmentRenderSlices = ArrayList<ActiveSegmentRenderSlice>(4)

    private val segmentPlatforms = HashMap<String, List<PlatformRuntime>>()
    private val segmentTraps = HashMap<String, List<TrapRuntime>>()
    private val segmentCollectibles = HashMap<String, List<CollectibleRuntime>>()
    private val segmentCheckpoints = HashMap<String, List<CheckpointRuntime>>()
    private val segmentWildlife = HashMap<String, List<WildlifeRuntime>>()
    private val segmentUrbanProps = HashMap<String, List<UrbanPropRuntime>>()
    private val segmentExits = HashMap<String, ExitRuntime>()

    val platforms = ArrayList<PlatformRuntime>(32)
    val traps = ArrayList<TrapRuntime>(32)
    val collectibles = ArrayList<CollectibleRuntime>(32)
    val checkpoints = ArrayList<CheckpointRuntime>(8)
    val wildlife = ArrayList<WildlifeRuntime>(8)
    val urbanProps = ArrayList<UrbanPropRuntime>(16)
    val environmentEvents = ArrayList<EnvironmentEventDef>(4)
    var exit: ExitRuntime? = null
        private set

    fun isLoaded(segmentId: String): Boolean = loadedSegments.containsKey(segmentId)

    fun loadedSegmentIds(): List<String> = loadedSegments.keys.toList()

    fun renderSlices(): List<ActiveSegmentRenderSlice> = segmentRenderSlices

    fun clear() {
        loadedSegments.clear()
        segmentRenderSlices.clear()
        segmentPlatforms.clear()
        segmentTraps.clear()
        segmentCollectibles.clear()
        segmentCheckpoints.clear()
        segmentWildlife.clear()
        segmentUrbanProps.clear()
        segmentExits.clear()
        platforms.clear()
        traps.clear()
        collectibles.clear()
        checkpoints.clear()
        wildlife.clear()
        urbanProps.clear()
        environmentEvents.clear()
        exit = null
    }

    fun activateSegment(
        segment: SegmentDefinition,
        collectedItemIds: Set<String>,
        discoveredCheckpointIds: Set<String>
    ): Boolean {
        val segId = segment.segmentId
        if (loadedSegments.containsKey(segId)) return false

        val ox = segment.worldOffsetX
        val oy = segment.worldOffsetY

        loadedSegments[segId] = segment

        segmentPlatforms[segId] = segment.platforms.map { p ->
            PlatformRuntime(
                p.copy(
                    id = scopedId(segId, p.id),
                    x = p.x + ox,
                    y = p.y + oy
                )
            )
        }

        segmentTraps[segId] = segment.traps.map { t ->
            TrapRuntime(
                def = t.copy(
                    id = scopedId(segId, t.id),
                    x = t.x + ox,
                    y = t.y + oy,
                    triggerX = t.triggerX + ox,
                    triggerY = t.triggerY + oy,
                    linkId = if (t.linkId.isNotBlank()) scopedId(segId, t.linkId) else "",
                    targetId = if (t.targetId.isNotBlank()) scopedId(segId, t.targetId) else ""
                ),
                levelDifficulty = segment.difficulty
            )
        }

        segmentCollectibles[segId] = segment.collectibles.map { c ->
            val gid = scopedId(segId, c.id)
            CollectibleRuntime(
                c.copy(
                    id = gid,
                    x = c.x + ox,
                    y = c.y + oy
                )
            ).apply {
                collected = collectedItemIds.contains(gid)
            }
        }

        segmentCheckpoints[segId] = segment.checkpoints.map { cp ->
            val gid = scopedId(segId, cp.id)
            CheckpointRuntime(
                cp.copy(
                    id = gid,
                    x = cp.x + ox,
                    y = cp.y + oy
                )
            ).apply {
                activated = discoveredCheckpointIds.contains(gid)
            }
        }

        segmentWildlife[segId] = segment.wildlife.map { w ->
            WildlifeRuntime(
                w.copy(
                    id = scopedId(segId, w.id),
                    x = w.x + ox,
                    y = w.y + oy
                )
            )
        }

        segmentUrbanProps[segId] = segment.urbanProps.map { u ->
            UrbanPropRuntime(
                u.copy(
                    id = scopedId(segId, u.id),
                    x = u.x + ox,
                    y = u.y + oy
                )
            )
        }

        val endExitDef = segment.endExit
        if (endExitDef != null) {
            segmentExits[segId] = ExitRuntime(
                endExitDef.copy(
                    x = endExitDef.x + ox,
                    y = endExitDef.y + oy
                )
            )
        }

        rebuildUnifiedViews()
        return true
    }

    fun unloadSegment(segmentId: String): Boolean {
        if (!loadedSegments.containsKey(segmentId)) return false
        loadedSegments.remove(segmentId)
        segmentPlatforms.remove(segmentId)
        segmentTraps.remove(segmentId)
        segmentCollectibles.remove(segmentId)
        segmentCheckpoints.remove(segmentId)
        segmentWildlife.remove(segmentId)
        segmentUrbanProps.remove(segmentId)
        segmentExits.remove(segmentId)
        rebuildUnifiedViews()
        return true
    }

    fun resetDynamicObjects(collectedItemIds: Set<String>, discoveredCheckpointIds: Set<String>) {
        platforms.forEach { it.reset() }
        traps.forEach { it.reset() }
        wildlife.forEach { it.reset() }
        urbanProps.forEach { it.reset() }
        exit?.reset()
        collectibles.forEach { c ->
            c.reset()
            c.collected = collectedItemIds.contains(c.def.id)
        }
        checkpoints.forEach { cp ->
            cp.reset()
            cp.activated = discoveredCheckpointIds.contains(cp.def.id)
        }
    }

    private fun rebuildUnifiedViews() {
        val orderedIds = loadedSegments.values.sortedBy { it.worldOffsetX }.map { it.segmentId }

        segmentRenderSlices.clear()
        platforms.clear()
        traps.clear()
        collectibles.clear()
        checkpoints.clear()
        wildlife.clear()
        urbanProps.clear()
        environmentEvents.clear()
        exit = null

        for (segId in orderedIds) {
            val seg = loadedSegments[segId] ?: continue
            val endPlatformY = seg.platforms.maxByOrNull { it.x + it.width }?.y ?: (seg.localHeight - 125f)
            segmentRenderSlices.add(
                ActiveSegmentRenderSlice(
                    segmentId = seg.segmentId,
                    styleSourceLevelId = seg.styleSourceLevelId,
                    visualTheme = seg.visualTheme,
                    worldOffsetX = seg.worldOffsetX,
                    worldOffsetY = seg.worldOffsetY,
                    localWidth = seg.localWidth,
                    localHeight = seg.localHeight,
                    boundaryGroundYGlobal = endPlatformY + seg.worldOffsetY
                )
            )
            segmentPlatforms[segId]?.let { platforms.addAll(it) }
            segmentTraps[segId]?.let { traps.addAll(it) }
            segmentCollectibles[segId]?.let { collectibles.addAll(it) }
            segmentCheckpoints[segId]?.let { checkpoints.addAll(it) }
            segmentWildlife[segId]?.let { wildlife.addAll(it) }
            segmentUrbanProps[segId]?.let { urbanProps.addAll(it) }
            environmentEvents.addAll(seg.environmentEvents)
            segmentExits[segId]?.let { exit = it }
        }
    }
}
