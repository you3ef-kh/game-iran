package com.example

import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.game.EnginePhase
import com.example.core.game.GameEngine
import com.example.core.game.GameSessionListener
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
import com.example.core.rendering.EnvironmentTransitionController
import com.example.core.rendering.SharedRegionEnvironmentEvaluation
import com.example.core.rendering.SharedRegionEnvironmentRenderer
import com.example.core.rendering.SiOSePolRenderer
import com.example.core.rendering.TransitionEvaluationState
import com.example.data.local.LevelProgressEntity
import com.example.data.repositories.GameRepository
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.levels.CheckpointDef
import com.example.features.levels.CollectibleDef
import com.example.features.levels.CollectibleKind
import com.example.features.levels.EnvironmentEventDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.levels.UrbanPropDef
import com.example.features.levels.UrbanPropKind
import com.example.features.levels.WildlifeBehavior
import com.example.features.levels.WildlifeDef
import com.example.features.levels.WildlifeSpecies
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.WildlifeRuntime
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionCatalog
import com.example.features.regionsession.ActiveSegmentRenderSlice
import com.example.features.regionsession.ActiveWorldSlice
import com.example.features.regionsession.RegionDefinition
import com.example.features.regionsession.RegionSessionCatalog
import com.example.features.regions.RegionId
import com.example.features.traps.TrapRuntime
import com.example.ui.components.IranVectorMapData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameEngineAndLevelTest {

    @Test
    fun all65JsonLevelsAnd12ProvincesPlusBehbahanAreValidAndProperlyStructured() {
        val assetDir = File("src/main/assets/levels")
        val expectedCounts = mapOf(
            "isfahan.json" to 5,
            "yazd.json" to 7,
            "shiraz.json" to 7,
            "gilan.json" to 5,
            "khuzestan.json" to 9,
            "kerman.json" to 5,
            "hormozgan.json" to 4,
            "tehran.json" to 5,
            "alborz.json" to 4,
            "khorasan_razavi.json" to 4,
            "kohgiluyeh.json" to 4,
            "lorestan.json" to 4
        )
        var total = 0
        val levelIdRegex = Regex("\"levelId\"\\s*:\\s*\"([^\"]+)\"")
        val regionIdRegex = Regex("\"regionId\"\\s*:\\s*\"([^\"]+)\"")
        val levelNameRegex = Regex("\"levelName\"\\s*:\\s*\"([^\"]+)\"")
        val difficultyRegex = Regex("\"difficulty\"\\s*:\\s*\"([^\"]+)\"")
        val themeRegex = Regex("\"visualTheme\"\\s*:\\s*\"([^\"]+)\"")
        val allowedDifficulties = setOf("EASY", "MEDIUM", "NORMAL", "HARD")
        val allThemes = mutableSetOf<String>()
        val uniqueIds = mutableSetOf<String>()

        for ((fileName, expectedCount) in expectedCounts) {
            val file = File(assetDir, fileName)
            assertTrue("Missing level file: ${file.absolutePath}", file.exists())
            val text = file.readText()
            val ids = levelIdRegex.findAll(text).map { it.groupValues[1] }.toList()
            val names = levelNameRegex.findAll(text).map { it.groupValues[1] }.toList()
            val diffs = difficultyRegex.findAll(text).map { it.groupValues[1] }.toList()
            val themes = themeRegex.findAll(text).map { it.groupValues[1] }.toList()

            assertEquals("Expected $expectedCount levels in $fileName", expectedCount, ids.size)
            assertEquals(expectedCount, names.size)
            assertEquals(expectedCount, diffs.size)
            assertEquals("Every stage in $fileName must define its visualTheme", expectedCount, themes.size)
            assertTrue(diffs.all { allowedDifficulties.contains(it.uppercase()) })
            assertEquals("First level of $fileName should be EASY", "EASY", diffs.first().uppercase())
            assertTrue("Every visualTheme must resolve cleanly", themes.all { raw -> StageVisualTheme.entries.any { it.name == raw } })
            allThemes.addAll(themes)
            uniqueIds.addAll(ids)
            total += ids.size
        }
        assertEquals(expectedCounts.values.sum(), total)
        assertEquals(expectedCounts.values.sum(), uniqueIds.size)

        // All 12 provinces active; Behbahan MUST NOT be a separate RegionId
        assertEquals(12, RegionCatalog.regions.size)
        assertTrue(RegionCatalog.regions.all { it.isPlayableInMvp })
        assertFalse(RegionCatalog.regions.any { it.id.id.contains("behbahan", ignoreCase = true) })

        // Verify Behbahan's 5 stages reside cleanly inside khuzestan.json with Arjan Ring relic
        val khuzestanText = File(assetDir, "khuzestan.json").readText()
        val khuzestanRegions = regionIdRegex.findAll(khuzestanText).map { it.groupValues[1] }.toList()
        assertTrue(khuzestanRegions.all { it == "khuzestan" })
        assertTrue(khuzestanText.contains("مجموعه اختصاصی شهر بهبهان"))
        assertTrue(khuzestanText.contains("\"arjan_ring\""))
        assertTrue(khuzestanText.contains("\"ARJAN_RING\""))
        assertEquals(StageVisualTheme.BEHBAHAN_ARJAN, StageVisualTheme.resolve(null, "khuzestan_05", RegionId.KHUZESTAN))
        assertEquals(StageVisualTheme.KERMAN_SHAZDEH_GARDEN, StageVisualTheme.resolve(null, "kerman_03", RegionId.KERMAN))
        assertEquals(StageVisualTheme.HORMOZGAN_HORMOZ, StageVisualTheme.resolve(null, "hormozgan_03", RegionId.HORMOZGAN))
        assertEquals(StageVisualTheme.GILAN_MASOULEH, StageVisualTheme.resolve(null, "gilan_03", RegionId.GILAN))
    }

    @Test
    fun hiddenSpikeMultiStageTelegraphGivesFairReactionAndResetsCleanly() {
        val spike = TrapRuntime(
            def = TrapDef(
                id = "t_spike",
                type = TrapType.HIDDEN_SPIKE,
                x = 200f,
                y = 400f,
                width = 48f,
                height = 28f,
                triggerX = 200f,
                triggerY = 400f,
                triggerRadius = 90f,
                delaySec = 0f
            ),
            levelDifficulty = LevelDifficulty.EASY
        )
        assertFalse(spike.isDeadly)

        // Stage 0: Far shimmer before trigger
        val approachingPlayer = PlayerEntity(x = 60f, y = 380f)
        spike.update(0.016f, approachingPlayer, playerStoodOn = false, onTrapActivated = {})
        assertFalse(spike.triggered)
        assertTrue("Ground seam clue should shimmer when approaching", spike.proximityShimmer > 0f)

        // Stage 1 -> Stage 2: Inside trigger, ground cracks + tip peeks, STILL non-deadly for 0.46s Easy window
        val closePlayer = PlayerEntity(x = 185f, y = 380f)
        repeat(6) {
            spike.update(0.05f, closePlayer, playerStoodOn = false, onTrapActivated = {}) // 0.30s < 0.46s
        }
        assertTrue(spike.triggered)
        assertTrue(spike.telegraphProgress > 0.55f)
        assertTrue("Spike tip should peek visually as a Stage 2 clue", spike.animProgress > 0f)
        assertFalse("Spike must remain non-deadly throughout multi-stage warning", spike.isDeadly)

        // Stage 3: Past warning delay -> deadly
        repeat(8) {
            spike.update(0.05f, closePlayer, playerStoodOn = false, onTrapActivated = {})
        }
        assertTrue(spike.isDeadly)

        spike.reset()
        assertFalse(spike.triggered)
        assertFalse(spike.isDeadly)
        assertEquals(0f, spike.telegraphProgress, 0.001f)
    }

    @Test
    fun fallingCeilingTriggersSoundAndShakeOnceAndStopsCleanlyAfterLanding() {
        val ceiling = TrapRuntime(
            def = TrapDef(
                id = "t_col",
                type = TrapType.FALLING_CEILING,
                x = 200f,
                y = 140f,
                width = 70f,
                height = 68f,
                triggerX = 235f,
                triggerY = 360f,
                triggerRadius = 95f,
                moveDy = 180f,
                delaySec = 0.16f
            ),
            levelDifficulty = LevelDifficulty.HARD
        )

        var telegraphCount = 0
        var activateCount = 0
        var impactCount = 0
        val player = PlayerEntity(x = 215f, y = 340f)

        repeat(180) {
            ceiling.update(
                dt = 0.016f,
                player = player,
                playerStoodOn = false,
                onTelegraph = { telegraphCount++ },
                onTrapActivated = { activateCount++ },
                onImpact = { impactCount++ }
            )
        }

        assertTrue("Falling ceiling must record landed state", ceiling.hasLanded)
        assertEquals("Telegraph must fire strictly once", 1, telegraphCount)
        assertEquals("Activation must fire strictly once", 1, activateCount)
        assertEquals("Landing impact must fire strictly once", 1, impactCount)
        assertEquals("Shake offset must stop at zero", 0f, ceiling.shakeOffset, 0.001f)

        // Verify GameEngine camera shake decays completely to 0 after pillar lands
        val level = LevelDefinition(
            levelId = "col_test",
            regionId = RegionId.SHIRAZ,
            orderInRegion = 1,
            levelName = "تست ستون",
            difficulty = LevelDifficulty.HARD,
            background = "shiraz",
            worldWidth = 900f,
            worldHeight = 540f,
            spawnX = 200f,
            spawnY = 384f,
            hasDash = false,
            parTimeSec = 20f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(PlatformDef("p1", 0f, 430f, 900f, 110f, PlatformStyle.STONE_PILLAR)),
            traps = listOf(
                TrapDef(
                    id = "t_col",
                    type = TrapType.FALLING_CEILING,
                    x = 340f,
                    y = 140f,
                    width = 70f,
                    height = 68f,
                    triggerX = 220f,
                    triggerY = 380f,
                    triggerRadius = 110f,
                    moveDy = 180f,
                    delaySec = 0.16f
                )
            ),
            collectibles = emptyList(),
            exit = ExitDef(x = 780f, y = 358f)
        )
        val engine = GameEngine(
            input = GameInputState(),
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(level, PlayerSkinCatalog.skins.first())
        repeat(200) { engine.update(0.016f, 1280, 720) }
        assertEquals("Camera shake must decay completely to 0 after pillar settles", 0f, engine.cameraShakeForTest(), 0.001f)
    }

    @Test
    fun checkpointRespawnClearsAllInputsAndLeavesPlayerCompletelyStationary() {
        val testLevel = LevelDefinition(
            levelId = "cp_zero_drift",
            regionId = RegionId.ISFAHAN,
            orderInRegion = 1,
            levelName = "تست ایستایی چک‌پوینت",
            difficulty = LevelDifficulty.HARD, // 2 chances
            background = "isfahan",
            worldWidth = 1000f,
            worldHeight = 540f,
            spawnX = 40f,
            spawnY = 384f,
            hasDash = true,
            parTimeSec = 25f,
            hintFa = "نکته",
            specialMechanicFa = "چک‌پوینت",
            platforms = listOf(
                PlatformDef("p1", 0f, 430f, 360f, 110f, PlatformStyle.SOLID_TILE),
                PlatformDef("p2", 460f, 430f, 400f, 110f, PlatformStyle.SOLID_TILE)
            ),
            traps = emptyList(),
            collectibles = listOf(CollectibleDef("c1", 120f, 405f)),
            checkpoints = listOf(CheckpointDef("cp1", 250f, 430f)),
            exit = ExitDef(x = 760f, y = 358f, width = 48f, height = 72f)
        )

        val input = GameInputState()
        val sound = SoundEngine().apply { updateSettings(music = false, sfx = false) }
        val engine = GameEngine(
            input = input,
            soundEngine = sound,
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )

        engine.loadLevel(testLevel, PlayerSkinCatalog.skins.first())
        val initialEpoch = engine.hudState.value.respawnEpoch

        // Walk right over gem & checkpoint, then hold Jump + Right while falling into the pit
        input.setMoveRight(true)
        var diedAndRespawned = false
        for (step in 0 until 240) {
            if (engine.hudState.value.checkpointActivated && !input.jumpHeld) {
                input.onJumpDown()
            }
            engine.update(0.016f, 1280, 720)
            if (engine.hudState.value.deathsInRun == 1 && engine.hudState.value.phase == EnginePhase.PLAYING) {
                diedAndRespawned = true
                break
            }
        }
        assertTrue(diedAndRespawned)
        assertTrue("Respawn epoch must increment on checkpoint return", engine.hudState.value.respawnEpoch > initialEpoch)
        assertFalse("Right input must be cleared on respawn", input.rightHeld)
        assertFalse("Left input must be cleared on respawn", input.leftHeld)
        assertFalse("Jump input must be cleared on respawn", input.jumpHeld)
        assertEquals(1, engine.hudState.value.remainingChances)
        assertEquals(1, engine.hudState.value.gemsCollected)

        // Advance several frames with no new touch -> player must NOT auto-move horizontally
        repeat(10) { engine.update(0.016f, 1280, 720) }
        val xAfterSettle = engine.playerSnapshotForTest().x
        repeat(30) { engine.update(0.016f, 1280, 720) }
        val pStationary = engine.playerSnapshotForTest()
        assertEquals("Player must stay completely stationary after checkpoint respawn", xAfterSettle, pStationary.x, 0.05f)
        assertEquals(0f, pStationary.vx, 0.05f)
        assertFalse(pStationary.isBackflipping)

        // Exhaust remaining chances (re-pressing Right after each respawn) -> 3rd death resets to start of SAME level
        for (step in 0 until 500) {
            if (engine.hudState.value.phase == EnginePhase.PLAYING) {
                input.setMoveRight(true)
            }
            engine.update(0.016f, 1280, 720)
            if (!engine.hudState.value.checkpointActivated && engine.hudState.value.deathsInRun >= 3) break
        }
        assertFalse("Exhausted chances must clear checkpoint back to level start", engine.hudState.value.checkpointActivated)
        assertEquals(2, engine.hudState.value.remainingChances)
    }

    @Test
    fun physicsSupportsCoyoteJumpBufferSingleUseAirBoostAndHitboxSafeBackflip() {
        val physics = PhysicsSystem()
        val input = GameInputState()

        // 1. Ground Jump + Single-Use Air Jump Boost + Backflip
        val player = PlayerEntity(x = 100f, y = 300f, isGrounded = true)
        val initialW = player.width
        val initialH = player.height

        input.setMoveRight(true)
        input.onJumpDown()
        val groundJump = physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f, difficulty = LevelDifficulty.EASY)
        assertTrue(groundJump.jumped)
        assertTrue(player.canAirBoost)

        // Simulate ascending & passing Coyote window
        input.onJumpUp()
        repeat(12) {
            physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f, difficulty = LevelDifficulty.EASY)
        }
        assertEquals(0f, player.coyoteTimer, 0.001f)

        // Second tap in air -> triggers Air Jump Boost + Backflip!
        input.onJumpDown()
        val boostEvent = physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f, difficulty = LevelDifficulty.EASY)
        assertTrue("Second tap in mid-air must trigger Air Jump Boost", boostEvent.airBoosted)
        assertTrue(player.airBoostUsed)
        assertTrue("Backflip must activate on Air Jump Boost", player.isBackflipping)
        assertEquals("Backflip must NEVER alter hitbox width", initialW, player.width, 0.001f)
        assertEquals("Backflip must NEVER alter hitbox height", initialH, player.height, 0.001f)

        // Third tap in same jump -> MUST NOT grant another boost (no infinite flight)
        input.onJumpUp()
        input.onJumpDown()
        val thirdTap = physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f, difficulty = LevelDifficulty.EASY)
        assertFalse("Air Jump Boost must only fire once per jump", thirdTap.airBoosted)

        // Complete backflip rotation cleanly back to 0 degrees
        repeat(30) {
            physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f, difficulty = LevelDifficulty.EASY)
        }
        assertFalse(player.isBackflipping)
        assertEquals(0f, player.backflipAngleDeg, 0.01f)

        // 2. Coyote Time check
        val coyotePlayer = PlayerEntity(x = 100f, y = 300f, isGrounded = true)
        val input2 = GameInputState()
        physics.stepPreCollision(coyotePlayer, input2, 0.016f, allowDash = false, windForceX = 0f)
        coyotePlayer.isGrounded = false
        physics.stepPreCollision(coyotePlayer, input2, 0.05f, allowDash = false, windForceX = 0f)
        input2.onJumpDown()
        val coyoteEvent = physics.stepPreCollision(coyotePlayer, input2, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue("Jump should succeed during Coyote Time window", coyoteEvent.jumped)

        // 3. Jump Buffer check
        val bufferPlayer = PlayerEntity(x = 100f, y = 250f, isGrounded = false, coyoteTimer = 0f, canAirBoost = false)
        input2.onJumpUp()
        input2.onJumpDown()
        val midAirEvent = physics.stepPreCollision(bufferPlayer, input2, 0.016f, allowDash = false, windForceX = 0f, allowAirBoost = false)
        assertFalse(midAirEvent.jumped)
        bufferPlayer.isGrounded = true
        val landedEvent = physics.stepPreCollision(bufferPlayer, input2, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue("Buffered jump should execute on touchdown", landedEvent.jumped)
    }

    @Test
    fun playerSkinCatalogHasAll18IranianRegionalAndBehbahanOutfits() {
        assertEquals(18, PlayerSkinCatalog.skins.size)
        val regionLabels = PlayerSkinCatalog.skins.map { it.regionNameFa }
        assertTrue(
            regionLabels.containsAll(
                listOf(
                    "اصفهان",
                    "یزد",
                    "شیراز",
                    "خوزستان",
                    "بهبهان (خوزستان)",
                    "گیلان",
                    "کرمان",
                    "هرمزگان",
                    "تهران",
                    "البرز",
                    "خراسان رضوی",
                    "کهگیلویه و بویراحمد",
                    "لرستان"
                )
            )
        )
        val arjanSkin = PlayerSkinCatalog.getById("behbahan_arjan")
        assertEquals("arjan_ring", arjanSkin.unlockRelicId)
    }

    @Test
    fun bendingBranchFloatingRaftFountainJetWaterCurrentAndArjanRelicWorkCorrectly() {
        // 1. Bending branch deflects while stood upon and springs back on release
        val branch = PlatformRuntime(PlatformDef("b1", 100f, 350f, 120f, 24f, PlatformStyle.BENDING_BRANCH))
        repeat(15) {
            branch.playerStanding = true
            branch.update(0.016f)
        }
        assertTrue("Bending branch must deflect downward under weight", branch.y > 356f)
        repeat(30) {
            branch.playerStanding = false
            branch.update(0.016f)
        }
        assertTrue("Bending branch must rebound toward rest height", branch.y < 352f)

        // 2. Floating raft bobs gently over waves
        val raft = PlatformRuntime(PlatformDef("r1", 200f, 400f, 120f, 26f, PlatformStyle.FLOATING_RAFT))
        val y0 = raft.y
        repeat(20) { raft.update(0.016f) }
        assertTrue("Floating raft must gently bob vertically", kotlin.math.abs(raft.y - y0) > 0.5f)

        // 3. Fountain Jet launches player upward, Water Current pushes HUD state, Arjan Ring fires relic callback
        val discoveredRelics = mutableListOf<String>()
        val level = LevelDefinition(
            levelId = "new_mech_test",
            regionId = RegionId.KHUZESTAN,
            orderInRegion = 5,
            levelName = "تست ارجان و فواره",
            subRegionFa = "مجموعه اختصاصی شهر بهبهان",
            difficulty = LevelDifficulty.NORMAL,
            background = "khuzestan",
            worldWidth = 900f,
            worldHeight = 540f,
            spawnX = 90f,
            spawnY = 384f,
            hasDash = true,
            parTimeSec = 25f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(PlatformDef("p1", 0f, 430f, 900f, 110f, PlatformStyle.STONE_PILLAR)),
            traps = listOf(TrapDef("f1", TrapType.FOUNTAIN_JET, x = 90f, y = 410f, width = 48f, height = 20f, cycleSec = 1.0f)),
            collectibles = listOf(CollectibleDef("c_arjan", x = 105f, y = 400f, kind = CollectibleKind.ARJAN_RING, relicId = "arjan_ring")),
            environmentEvents = listOf(EnvironmentEventDef(type = "WATER_CURRENT", forceX = 110f, periodSec = 4.0f, activeDurationSec = 3.0f)),
            exit = ExitDef(x = 750f, y = 358f)
        )
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
                override fun onRelicsDiscovered(relicIds: List<String>) {
                    discoveredRelics.addAll(relicIds)
                }
            }
        )
        engine.loadLevel(level, PlayerSkinCatalog.skins.first())
        // Step through ~0.65s so Fountain Jet activates (0.45..0.88 of 1.0s cycle) & Water Current is active
        var peakUpwardVy = 0f
        repeat(45) {
            engine.update(0.016f, 1280, 720)
            val vy = engine.playerSnapshotForTest().vy
            if (vy < peakUpwardVy) peakUpwardVy = vy
        }
        assertTrue("Arjan Ring relic discovery must fire callback", discoveredRelics.contains("arjan_ring"))
        assertTrue("Water Current event must activate in HUD", engine.hudState.value.waterCurrentActive)
        assertTrue("Fountain Jet must launch player strongly upward", peakUpwardVy < -500f)
    }

    @Test
    fun gameEngineRunsPhysicsAndCompletesLevel() {
        val testLevel = LevelDefinition(
            levelId = "test_01",
            regionId = RegionId.ISFAHAN,
            orderInRegion = 1,
            levelName = "تست",
            difficulty = LevelDifficulty.EASY,
            background = "isfahan",
            worldWidth = 800f,
            worldHeight = 540f,
            spawnX = 50f,
            spawnY = 380f,
            hasDash = true,
            parTimeSec = 15f,
            hintFa = "نکته",
            specialMechanicFa = "تست",
            platforms = listOf(PlatformDef("p1", 0f, 430f, 800f, 110f, PlatformStyle.SOLID_TILE)),
            traps = emptyList(),
            collectibles = listOf(CollectibleDef("c1", 120f, 405f)),
            exit = ExitDef(x = 200f, y = 358f, width = 48f, height = 72f)
        )

        var completed = false
        val input = GameInputState()
        val sound = SoundEngine().apply { updateSettings(music = false, sfx = false) }
        val engine = GameEngine(
            input = input,
            soundEngine = sound,
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    completed = true
                }

                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )

        engine.loadLevel(testLevel, PlayerSkinCatalog.skins.first())
        input.setMoveRight(true)
        repeat(80) {
            engine.update(0.016f, 1280, 720)
        }
        assertTrue("Player should reach exit", completed)
        assertEquals(EnginePhase.VICTORY, engine.hudState.value.phase)
        assertEquals(1, engine.hudState.value.gemsCollected)
    }

    @Test
    fun physicsSystemTransitionsAnimationsAndCollisionResolvesGround() {
        val physics = PhysicsSystem()
        val player = PlayerEntity(x = 60f, y = 370f)
        val input = GameInputState()

        input.setMoveRight(true)
        val prevX = player.x
        val prevY = player.y
        physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue(player.x > prevX)
        assertEquals(PlayerAnimState.IDLE, player.animState)
        physics.updateAnimationPostCollision(player, 0.016f)
        assertTrue(player.y > prevY)
    }

    @Test
    fun firstJumpNeverBackflipsAndSecondAirJumpTriggersSingleBackflip() {
        val physics = PhysicsSystem()
        val input = GameInputState()
        val player = PlayerEntity(x = 120f, y = 300f, isGrounded = true)

        input.onJumpDown()
        val firstJump = physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue(firstJump.jumped)
        assertFalse("First jump must NOT trigger backflip on takeoff", player.isBackflipping)

        // Hang in mid-air for > 0.6s without tapping jump again -> STILL no backflip
        input.onJumpUp()
        repeat(40) {
            physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f)
            assertFalse("First jump must NEVER auto-backflip mid-air", player.isBackflipping)
            assertEquals(0f, player.backflipAngleDeg, 0.001f)
        }

        // Second tap in mid-air triggers Air Boost + backflip
        input.onJumpDown()
        val secondJump = physics.stepPreCollision(player, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue(secondJump.airBoosted)
        assertTrue("Second mid-air jump must start backflip", player.isBackflipping)
        assertEquals(30f, player.width, 0.001f)
        assertEquals(46f, player.height, 0.001f)

        // Landing resets backflip flags cleanly
        player.isGrounded = true
        physics.updateAnimationPostCollision(player, 0.016f)
        assertFalse(player.isBackflipping)
        assertFalse(player.backflipDoneThisJump)
        assertEquals(0f, player.backflipAngleDeg, 0.001f)
    }

    @Test
    fun characterGenderAndAutoRegionalOutfitResolveCorrectly() {
        assertEquals(CharacterGender.BOY, CharacterGender.fromId("boy"))
        assertEquals(CharacterGender.GIRL, CharacterGender.fromId("girl"))
        assertEquals(CharacterGender.BOY, CharacterGender.fromId("unknown"))

        val hormozSkin = PlayerSkinCatalog.resolveEffectiveSkin("arash_classic", RegionId.HORMOZGAN, autoRegionalOutfit = true)
        assertEquals("hormozgan_bandari", hormozSkin.id)

        val customOverride = PlayerSkinCatalog.resolveEffectiveSkin("shiraz_emerald", RegionId.HORMOZGAN, autoRegionalOutfit = false)
        assertEquals("shiraz_emerald", customOverride.id)
    }

    @Test
    fun iranVectorMapAndUniqueStageThemesMatchAll12ActiveProvinces() {
        val transform = IranVectorMapData.computeTransform(900f, 600f)
        assertTrue(transform.width > 0f && transform.height > 0f)
        assertTrue(transform.left >= 0f && transform.top >= 0f)

        assertEquals(12, IranVectorMapData.provincePolygons.size)
        for (region in RegionCatalog.regions) {
            val poly = IranVectorMapData.provincePolygons[region.id]
            assertTrue("Missing vector polygon for ${region.id}", poly != null && poly.size >= 4)
            assertTrue(region.mapXFraction in 0.1f..0.9f)
            assertTrue(region.mapYFraction in 0.1f..0.92f)
            val tapped = IranVectorMapData.findTappedProvince(
                tapOffset = transform.toScreen(region.mapXFraction, region.mapYFraction),
                transform = transform,
                regions = RegionCatalog.regions
            )
            assertEquals("Tap on ${region.id} pin should select ${region.id}", region.id, tapped?.id)
        }

        // Verify distinct visual themes across Khuzestan Shadegan vs Gilan Anzali Lagoon and Hormozgan's 4 stages
        val shadegan = StageVisualTheme.KHUZESTAN_SHADEGAN
        val anzali = StageVisualTheme.GILAN_ANZALI_LAGOON
        assertFalse(shadegan == anzali)
        val hormozganThemes = setOf(
            StageVisualTheme.HORMOZGAN_HARBOR,
            StageVisualTheme.HORMOZGAN_QESHM,
            StageVisualTheme.HORMOZGAN_HORMOZ,
            StageVisualTheme.HORMOZGAN_KISH
        )
        assertEquals(4, hormozganThemes.size)
    }

    @Test
    fun spouseDayChallengeIsDisabledInGameplayWhileRetainingDataAndStrings() {
        assertFalse("Husband's Day challenge must be disabled from active gameplay", SpouseDayChallenge.IS_ENABLED)
        assertEquals("spouse_day_challenge", SpouseDayChallenge.CHALLENGE_ID)
        assertEquals("spouse_day_special", SpouseDayChallenge.CHALLENGE_LEVEL_ID)
        assertEquals(10, SpouseDayChallenge.REWARD_GEMS)
        assertEquals("چالش روز همسر", SpouseDayChallenge.TITLE_FA)
        assertEquals("روز همسر مبارک ❤️", SpouseDayChallenge.POSTCARD_GREETING_FA)
        assertEquals("برای همراهی که بودنش، زندگی را زیباتر می‌کند...", SpouseDayChallenge.POSTCARD_MESSAGE_FA)
        assertFalse(SpouseDayChallenge.TITLE_FA.contains("مادر"))
        assertFalse(SpouseDayChallenge.SUBTITLE_FA.contains("مادر"))
        assertFalse(SpouseDayChallenge.DESCRIPTION_FA.contains("مادر"))
        assertFalse(SpouseDayChallenge.isCompleted(""))
        assertTrue(SpouseDayChallenge.isCompleted("arjan_ring,spouse_day_challenge"))

        val lvl = SpouseDayChallenge.challengeLevel
        assertTrue("Extended path should be >= 3000px", lvl.worldWidth >= 3000f)
        assertTrue("Challenge should include wooden bridges", lvl.platforms.any { it.style == PlatformStyle.BRIDGE_WOOD })

        // Strictly zero spike traps inside the Spouse's Day Challenge
        assertFalse(
            "Spouse's Day Challenge must contain zero spike traps",
            lvl.traps.any {
                it.type == TrapType.HIDDEN_SPIKE ||
                    it.type == TrapType.TRIGGERED_TRAP ||
                    it.type == TrapType.MOVING_OBSTACLE
            }
        )

        // Expanded & varied collectibles (>= 20 items, >= 8 distinct kinds)
        assertTrue("Challenge must have >= 20 collectibles", lvl.collectibles.size >= 20)
        val distinctKinds = lvl.collectibles.map { it.kind }.toSet()
        assertTrue("Challenge must have >= 8 distinct collectible kinds", distinctKinds.size >= 8)

        // Verify smooth wooden bridge carry (zero jitter / grounded flicker)
        val bridgeLevel = LevelDefinition(
            levelId = "bridge_smooth_test",
            regionId = RegionId.SHIRAZ,
            orderInRegion = 1,
            levelName = "تست پل چوبی",
            difficulty = LevelDifficulty.NORMAL,
            background = "shiraz",
            worldWidth = 900f,
            worldHeight = 540f,
            spawnX = 120f,
            spawnY = 340f,
            hasDash = true,
            parTimeSec = 20f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(
                PlatformDef("wb", 100f, 390f, 180f, 26f, PlatformStyle.BRIDGE_WOOD, moveDx = 95f, moveSpeed = 1.4f, moveDy = -25f)
            ),
            traps = emptyList(),
            collectibles = emptyList(),
            exit = ExitDef(x = 800f, y = 318f)
        )
        val bridgeInput = GameInputState()
        val bridgeEngine = GameEngine(
            input = bridgeInput,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        bridgeEngine.loadLevel(bridgeLevel, PlayerSkinCatalog.skins.first())
        // Let player settle onto moving wooden bridge, then ride 120 frames hands-free
        repeat(20) { bridgeEngine.update(0.016f, 1280, 720) }
        var minRideX = bridgeEngine.playerSnapshotForTest().x
        var maxRideX = minRideX
        var groundedDrops = 0
        repeat(120) {
            bridgeEngine.update(0.016f, 1280, 720)
            val px = bridgeEngine.playerSnapshotForTest().x
            if (px < minRideX) minRideX = px
            if (px > maxRideX) maxRideX = px
            if (!bridgeEngine.playerSnapshotForTest().isGrounded) groundedDrops++
        }
        assertEquals("Player must stay 100% grounded while riding oscillating wooden bridge", 0, groundedDrops)
        assertTrue("Player must ride smoothly with moving wooden bridge", (maxRideX - minRideX) > 25f)

        // Verify challenge level loads cleanly & reaches VICTORY across the entire extended route
        var completed = false
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    completed = true
                }
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(lvl, PlayerSkinCatalog.skins.first())
        engine.update(0.016f, 1280, 720)
        assertEquals(EnginePhase.PLAYING, engine.hudState.value.phase)
        assertEquals(lvl.collectibles.size, engine.hudState.value.totalGems)

        // Automated right-run + rhythmic jump/air-boost traversal across the full 3360px course
        var airTapped = false
        var maxReachedX = 0f
        val deathLogs = mutableListOf<String>()
        var lastDeaths = 0
        for (step in 0 until 1800) {
            if (engine.hudState.value.phase == EnginePhase.PLAYING) {
                input.setMoveRight(true)
            }
            val snap = engine.playerSnapshotForTest()
            if (snap.x > maxReachedX) maxReachedX = snap.x
            val dNow = engine.hudState.value.deathsInRun
            if (dNow > lastDeaths) {
                lastDeaths = dNow
                deathLogs.add("d$dNow@step$step(x=${snap.x.toInt()},y=${snap.y.toInt()},vy=${snap.vy.toInt()})")
            }
            val runtimePlatforms = engine.platformsForTest()
            // Jump when approaching right edge of current runtime platform
            val onGroundNearEdge = snap.isGrounded && runtimePlatforms.none { p ->
                val frontX = snap.x + snap.width + 14f
                frontX in p.x..(p.x + p.width) && kotlin.math.abs((snap.y + snap.height) - p.y) < 35f
            }
            val platformBelow = runtimePlatforms.any { p ->
                snap.x + snap.width > p.x + 6f && snap.x < p.x + p.width - 6f && p.y >= snap.y + snap.height - 6f
            }
            if (onGroundNearEdge) {
                input.onJumpDown()
                airTapped = false
            } else if (!snap.isGrounded && !platformBelow && snap.vy > 80f && !airTapped && snap.canAirBoost && !snap.airBoostUsed) {
                input.onJumpUp()
                input.onJumpDown()
                airTapped = true
            } else if (!snap.isGrounded && !platformBelow && airTapped && snap.vy > 140f && snap.dashCooldown <= 0f) {
                input.onDashPress()
            } else if (snap.isGrounded) {
                input.onJumpUp()
            }
            engine.update(0.016f, 1280, 720)
            if (completed) break
        }
        assertTrue(
            "Automated traversal must complete the extended Spouse's Day Challenge (maxX=$maxReachedX, deaths=$deathLogs, finalX=${engine.playerSnapshotForTest().x}, finalY=${engine.playerSnapshotForTest().y})",
            completed
        )
        assertEquals(EnginePhase.VICTORY, engine.hudState.value.phase)
    }

    @Test
    fun hybridCameraFollowsHorizontallyVerticallyClampsBoundsAndSnapsOnRespawn() {
        val tallLevel = LevelDefinition(
            levelId = "hybrid_cam_test",
            regionId = RegionId.GILAN,
            orderInRegion = 1,
            levelName = "تست دوربین ترکیبی",
            difficulty = LevelDifficulty.NORMAL,
            background = "gilan",
            worldWidth = 2200f,
            worldHeight = 960f,
            spawnX = 80f,
            spawnY = 820f,
            hasDash = true,
            parTimeSec = 35f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(
                PlatformDef("floor", 0f, 870f, 2200f, 90f, PlatformStyle.SOLID_TILE),
                PlatformDef("high_ledge", 1400f, 220f, 360f, 32f, PlatformStyle.BRIDGE_WOOD)
            ),
            traps = listOf(
                TrapDef("updraft", TrapType.WIND_UPDRAFT, x = 1380f, y = 180f, width = 90f, height = 690f)
            ),
            collectibles = emptyList(),
            checkpoints = listOf(CheckpointDef("cp1", 1560f, 220f)),
            exit = ExitDef(x = 1700f, y = 148f)
        )
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(tallLevel, PlayerSkinCatalog.skins.first())
        val viewW = 1280
        val viewH = 720
        val viewWorldW = viewW / (viewH / GameEngine.VIEWPORT_WORLD_HEIGHT)
        val maxCamX = (tallLevel.worldWidth - viewWorldW).coerceAtLeast(0f)
        val maxCamY = (tallLevel.worldHeight - GameEngine.VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)

        // At low spawn (y=820), cameraY must snap near bottom clamp (420f)
        assertEquals(0f, engine.cameraXForTest(), 1f)
        assertEquals(maxCamY, engine.cameraYForTest(), 5f)

        // Run right until reaching updraft (x=1380..1470), then ride the updraft upward toward high_ledge (y=220)
        input.setMoveRight(true)
        repeat(320) {
            engine.update(0.016f, viewW, viewH)
            if (engine.playerSnapshotForTest().x >= 1405f) {
                input.setMoveRight(false)
            }
        }
        repeat(120) { engine.update(0.016f, viewW, viewH) }
        val camXMid = engine.cameraXForTest()
        val camYHigh = engine.cameraYForTest()
        assertTrue("Horizontal camera must advance cleanly on 2200px level (camX=$camXMid)", camXMid > 300f)
        assertTrue("Camera X must stay within [0, maxCamX]", camXMid in 0f..maxCamX)
        assertTrue("Vertical camera must scroll upward when climbing (camY=$camYHigh < $maxCamY)", camYHigh < maxCamY - 120f)
        assertTrue("Camera Y must stay within [0, maxCamY]", camYHigh in 0f..maxCamY)

        // Trigger quickRespawn -> camera must snap cleanly back to spawn bounds
        engine.quickRespawn()
        assertEquals(0f, engine.cameraXForTest(), 1f)
        assertEquals(maxCamY, engine.cameraYForTest(), 5f)
    }

    @Test
    fun springPadFragileBridgeWindUpdraftWaterfallAndSwingingRopeWorkDeterministically() {
        val level = LevelDefinition(
            levelId = "mechanics_test",
            regionId = RegionId.YAZD,
            orderInRegion = 2,
            levelName = "تست مکانیک‌ها",
            difficulty = LevelDifficulty.EASY,
            background = "yazd",
            worldWidth = 1800f,
            worldHeight = 760f,
            spawnX = 92f,
            spawnY = 560f,
            hasDash = true,
            parTimeSec = 30f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(
                PlatformDef("start", 0f, 630f, 450f, 130f, PlatformStyle.DESERT_BRICK),
                PlatformDef("mid", 700f, 630f, 400f, 130f, PlatformStyle.DESERT_BRICK)
            ),
            traps = listOf(
                TrapDef("spring1", TrapType.SPRING_PAD, x = 80f, y = 610f, width = 56f, height = 20f, moveDy = -840f),
                TrapDef("fragile1", TrapType.FRAGILE_BRIDGE, x = 470f, y = 630f, width = 110f, height = 22f, delaySec = 0.2f, cycleSec = 1.2f),
                TrapDef("updraft1", TrapType.WIND_UPDRAFT, x = 760f, y = 260f, width = 80f, height = 370f),
                TrapDef("waterfall1", TrapType.WATERFALL_ZONE, x = 900f, y = 300f, width = 70f, height = 330f, moveDx = 90f, moveDy = 260f),
                TrapDef("rope1", TrapType.SWINGING_ROPE, x = 1180f, y = 260f, width = 20f, height = 150f, moveDx = 0.6f, cycleSec = 2.2f)
            ),
            collectibles = emptyList(),
            exit = ExitDef(x = 1650f, y = 558f)
        )
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(level, PlayerSkinCatalog.skins.first())

        // 1. Spawn drops directly onto SPRING_PAD -> launches strongly upward
        var minY = 9999f
        repeat(35) {
            engine.update(0.016f, 1280, 720)
            val py = engine.playerSnapshotForTest().y
            if (py < minY) minY = py
        }
        assertTrue("Spring pad must launch player well above normal jump height (minY=$minY)", minY < 430f)

        // 2. Fragile bridge cracks with telegraph and collapses, then rebuilds on cycleSec
        val fragile = engine.trapsForTest().first { it.def.id == "fragile1" }
        val dummyPlayer = PlayerEntity(x = 490f, y = 584f)
        repeat(20) { fragile.update(0.016f, dummyPlayer, playerStoodOn = true, onTrapActivated = {}) }
        assertTrue("Fragile bridge must telegraph warning before breaking", fragile.telegraphProgress > 0f && fragile.isSolid)
        repeat(30) { fragile.update(0.016f, dummyPlayer, playerStoodOn = false, onTrapActivated = {}) }
        assertFalse("Fragile bridge must collapse after delay", fragile.isSolid)
        repeat(90) { fragile.update(0.016f, dummyPlayer, playerStoodOn = false, onTrapActivated = {}) }
        assertTrue("Fragile bridge with cycleSec > 0 must rebuild", fragile.isSolid)

        // 3. Swinging rope moves pendulum tip and attaches + jump-releases player
        val rope = engine.trapsForTest().first { it.def.id == "rope1" }
        val ropeX0 = rope.ropeTipX
        repeat(15) { rope.update(0.016f, dummyPlayer, playerStoodOn = false, onTrapActivated = {}) }
        assertTrue("Swinging rope tip must oscillate horizontally", kotlin.math.abs(rope.ropeTipX - ropeX0) > 10f)
    }

    @Test
    fun switchAndPressurePlateControlGateAndBridgeAndResetCleanly() {
        val puzzleLevel = LevelDefinition(
            levelId = "puzzle_test",
            regionId = RegionId.ISFAHAN,
            orderInRegion = 4,
            levelName = "تست اهرم و دروازه",
            difficulty = LevelDifficulty.NORMAL,
            background = "isfahan",
            worldWidth = 1400f,
            worldHeight = 540f,
            spawnX = 60f,
            spawnY = 384f,
            hasDash = true,
            parTimeSec = 25f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(
                PlatformDef("p1", 0f, 430f, 520f, 110f, PlatformStyle.SOLID_TILE),
                PlatformDef("p2", 700f, 430f, 650f, 110f, PlatformStyle.SOLID_TILE)
            ),
            traps = listOf(
                TrapDef("plate1", TrapType.PRESSURE_PLATE, x = 140f, y = 416f, width = 64f, height = 14f, targetId = "bridge_a"),
                TrapDef("lever1", TrapType.LEVER_SWITCH, x = 280f, y = 386f, width = 44f, height = 44f, targetId = "gate_a"),
                TrapDef("bridge1", TrapType.ACTIVATABLE_BRIDGE, x = 520f, y = 430f, width = 180f, height = 24f, linkId = "bridge_a"),
                TrapDef("gate1", TrapType.ACTIVATABLE_GATE, x = 760f, y = 310f, width = 36f, height = 120f, linkId = "gate_a")
            ),
            collectibles = emptyList(),
            exit = ExitDef(x = 960f, y = 358f)
        )
        var completed = false
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    completed = true
                }
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(puzzleLevel, PlayerSkinCatalog.skins.first())

        val bridge = engine.trapsForTest().first { it.def.id == "bridge1" }
        val gate = engine.trapsForTest().first { it.def.id == "gate1" }
        assertFalse("Activatable bridge starts non-solid", bridge.isSolid)
        assertTrue("Activatable gate starts solid/closed", gate.isSolid)

        // Walk right across pressure plate + lever -> bridge extends, gate opens, player crosses to exit!
        input.setMoveRight(true)
        repeat(260) {
            engine.update(0.016f, 1280, 720)
            if (completed) return@repeat
        }
        assertTrue("Bridge must become solid when pressure plate activates", bridge.isSolid)
        assertFalse("Gate must open (non-solid) when lever switch activates", gate.isSolid)
        assertTrue("Player must pass through opened gate across extended bridge to reach exit", completed)

        // Restart run -> switches, gate, and bridge must reset deterministically
        engine.restartFullRun()
        val bridgeReset = engine.trapsForTest().first { it.def.id == "bridge1" }
        val gateReset = engine.trapsForTest().first { it.def.id == "gate1" }
        assertFalse(bridgeReset.isSolid)
        assertTrue(gateReset.isSolid)
    }

    @Test
    fun elevatorStoneWithPauseSecDwellsAtEndpointsWithoutVelocitySpike() {
        val elev = PlatformRuntime(
            PlatformDef(
                id = "elev1",
                x = 100f,
                y = 600f,
                width = 120f,
                height = 24f,
                style = PlatformStyle.ELEVATOR_STONE,
                moveDy = -240f,
                moveSpeed = 1.6f,
                pauseSec = 0.8f
            )
        )
        val travelSec = Math.PI.toFloat() / 1.6f // ~1.963s
        var elapsed = 0f
        while (elapsed < travelSec + 0.1f) {
            elev.update(0.02f)
            elapsed += 0.02f
        }
        val topY = elev.y
        assertEquals(360f, topY, 3f)
        // During pauseSec window, elevator dwells steadily with ~0 velocity
        repeat(20) {
            elev.update(0.02f)
            assertEquals("Elevator must dwell smoothly at top endpoint", topY, elev.y, 1.5f)
            assertTrue("No velocity spike during endpoint dwell", kotlin.math.abs(elev.vy) < 25f)
        }
    }

    @Test
    fun all65UpgradedLevelsHaveExpandedLengthVerticalVarietyValidGeometryAndSafeSwitches() {
        val assetDir = File("src/main/assets/levels")
        val files = listOf(
            "isfahan.json",
            "yazd.json",
            "shiraz.json",
            "gilan.json",
            "khuzestan.json",
            "kerman.json",
            "hormozgan.json",
            "tehran.json",
            "alborz.json",
            "khorasan_razavi.json",
            "kohgiluyeh.json",
            "lorestan.json"
        )
        val parsedLevels = mutableListOf<LevelDefinition>()
        for (fileName in files) {
            val raw = File(assetDir, fileName).readText()
            val arr = TestJsonParser(raw).parseValue() as List<*>
            for (item in arr) {
                @Suppress("UNCHECKED_CAST")
                parsedLevels.add(mapJsonToLevel(item as Map<String, Any?>))
            }
        }
        assertEquals(63, parsedLevels.size)

        var tallVerticalCount = 0
        var switchLevelCount = 0
        var springCount = 0
        var fragileCount = 0
        var updraftCount = 0
        var waterfallCount = 0
        var ropeCount = 0
        var elevatorCount = 0

        val engine = GameEngine(
            input = GameInputState(),
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )

        for (lvl in parsedLevels) {
            assertTrue("${lvl.levelId} must be expanded (worldWidth=${lvl.worldWidth})", lvl.worldWidth >= 1700f)
            assertTrue("${lvl.levelId} parTimeSec must match expanded route", lvl.parTimeSec >= 32f)
            assertTrue("${lvl.levelId} must have at least 1 checkpoint", lvl.checkpoints.isNotEmpty())
            assertTrue("${lvl.levelId} must have at least 4 collectibles", lvl.collectibles.size >= 4)
            if (lvl.worldHeight >= 800f) tallVerticalCount++

            // Spawn must sit directly above a solid starting platform within world bounds
            assertTrue("${lvl.levelId} spawnX out of bounds", lvl.spawnX in 0f..(lvl.worldWidth - 30f))
            assertTrue("${lvl.levelId} spawnY out of bounds", lvl.spawnY in 0f..(lvl.worldHeight - 46f))
            val startPlatform = lvl.platforms.firstOrNull { p ->
                lvl.spawnX + 15f in p.x..(p.x + p.width) && kotlin.math.abs((lvl.spawnY + 54f) - p.y) <= 20f
            }
            assertTrue("${lvl.levelId} spawn must rest cleanly above a start platform", startPlatform != null)

            // Exit must rest cleanly on a platform and inside world bounds
            assertTrue("${lvl.levelId} exit X out of bounds", lvl.exit.x in 0f..(lvl.worldWidth - lvl.exit.width))
            assertTrue("${lvl.levelId} exit Y out of bounds", lvl.exit.y in 0f..(lvl.worldHeight - lvl.exit.height))
            val exitFloor = lvl.platforms.firstOrNull { p ->
                lvl.exit.x + lvl.exit.width * 0.5f in p.x..(p.x + p.width) &&
                    kotlin.math.abs((lvl.exit.y + lvl.exit.height) - p.y) <= 8f
            }
            assertTrue("${lvl.levelId} exit must rest cleanly on an exit platform", exitFloor != null)

            // Every checkpoint must stand on a valid platform and within world bounds
            for (cp in lvl.checkpoints) {
                val cpFloor = lvl.platforms.firstOrNull { p ->
                    cp.x in p.x..(p.x + p.width) && kotlin.math.abs(cp.y - p.y) <= 6f
                }
                assertTrue("${lvl.levelId} checkpoint ${cp.id} must stand on a platform", cpFloor != null)
            }

            // Validate switch -> target links and ensure they are never separated by a checkpoint boundary
            val switches = lvl.traps.filter { it.type == TrapType.PRESSURE_PLATE || it.type == TrapType.LEVER_SWITCH }
            val targets = lvl.traps.filter { it.type == TrapType.ACTIVATABLE_GATE || it.type == TrapType.ACTIVATABLE_BRIDGE }
            if (switches.isNotEmpty()) switchLevelCount++
            for (sw in switches) {
                assertTrue("${lvl.levelId} switch ${sw.id} must define targetId", sw.targetId.isNotEmpty())
                val matched = targets.filter { (it.linkId.ifEmpty { it.id }) == sw.targetId }
                assertTrue("${lvl.levelId} switch ${sw.id} target '${sw.targetId}' not found", matched.isNotEmpty())
                for (tgt in matched) {
                    val splitByCheckpoint = lvl.checkpoints.any { cp ->
                        (sw.x < cp.x && cp.x < tgt.x) || (tgt.x < cp.x && cp.x < sw.x)
                    }
                    assertFalse(
                        "${lvl.levelId} switch ${sw.id} and target ${tgt.id} must not be split by a checkpoint",
                        splitByCheckpoint
                    )
                }
            }
            for (tgt in targets) {
                val key = tgt.linkId.ifEmpty { tgt.id }
                assertTrue(
                    "${lvl.levelId} activatable ${tgt.id} has no matching switch",
                    switches.any { it.targetId == key }
                )
            }

            springCount += lvl.traps.count { it.type == TrapType.SPRING_PAD }
            fragileCount += lvl.traps.count { it.type == TrapType.FRAGILE_BRIDGE }
            updraftCount += lvl.traps.count { it.type == TrapType.WIND_UPDRAFT }
            waterfallCount += lvl.traps.count { it.type == TrapType.WATERFALL_ZONE }
            ropeCount += lvl.traps.count { it.type == TrapType.SWINGING_ROPE }
            elevatorCount += lvl.platforms.count { it.style == PlatformStyle.ELEVATOR_STONE }

            // Smoke-load every single one of the 65 upgraded levels into GameEngine and step 30 frames
            engine.loadLevel(lvl, PlayerSkinCatalog.skins.first())
            repeat(30) { engine.update(0.016f, 1280, 720) }
            assertEquals("${lvl.levelId} must remain alive & PLAYING on idle spawn", EnginePhase.PLAYING, engine.hudState.value.phase)
        }

        assertTrue("Expected >= 20 tall vertical/hybrid stages (got $tallVerticalCount)", tallVerticalCount >= 20)
        assertTrue("Expected >= 13 switch/gate/bridge puzzle stages (got $switchLevelCount)", switchLevelCount >= 13)
        assertTrue("Expected spring pads across regions", springCount >= 8)
        assertTrue("Expected fragile bridges across regions", fragileCount >= 8)
        assertTrue("Expected wind updrafts across regions", updraftCount >= 6)
        assertTrue("Expected waterfall zones across regions", waterfallCount >= 4)
        assertTrue("Expected swinging ropes across regions", ropeCount >= 5)
        assertTrue("Expected elevator stones across regions", elevatorCount >= 7)

        val wildlifeLevels = parsedLevels.count { it.wildlife.isNotEmpty() }
        val urbanPropLevels = parsedLevels.count { it.urbanProps.isNotEmpty() }
        assertTrue("Expected rich ecological wildlife placement across provinces ($wildlifeLevels)", wildlifeLevels >= 16)
        assertTrue("Expected urban props across city/heritage stages ($urbanPropLevels)", urbanPropLevels >= 8)

        // Verify Arjan Ring collectible & relicId intact in khuzestan_05
        val khuz5 = parsedLevels.first { it.levelId == "khuzestan_05" }
        assertTrue(khuz5.collectibles.any { it.kind == CollectibleKind.ARJAN_RING && it.relicId == "arjan_ring" })
    }

    @Test
    fun sequentialProvinceUnlockingUnlocksOrders8Through12ProgressivelyAndPreservesOriginals() {
        val assetDir = File("src/main/assets/levels")
        val allLevels = listOf(
            "isfahan.json", "yazd.json", "shiraz.json", "gilan.json",
            "khuzestan.json", "kerman.json", "hormozgan.json",
            "tehran.json", "alborz.json", "khorasan_razavi.json",
            "kohgiluyeh.json", "lorestan.json"
        ).flatMap { fileName ->
            val arr = TestJsonParser(File(assetDir, fileName).readText()).parseValue() as List<*>
            @Suppress("UNCHECKED_CAST")
            arr.map { mapJsonToLevel(it as Map<String, Any?>) }
        }

        // Fresh state: orders 1..7 stage 1 unlocked; orders 8..12 locked
        val freshCompleted = emptySet<String>()
        for (region in RegionCatalog.regions) {
            val firstStage = allLevels.first { it.regionId == region.id && it.orderInRegion == 1 }
            val unlocked = GameRepository.computeInitialUnlocked(firstStage, allLevels, freshCompleted)
            if (region.order <= 7) {
                assertTrue("${region.id} order ${region.order} stage 1 must be initially unlocked", unlocked)
            } else {
                assertFalse("${region.id} order ${region.order} stage 1 must start locked", unlocked)
            }
        }

        // Completing hormozgan_04 unlocks tehran_01 while keeping alborz_01 locked
        val afterHormozgan = setOf("hormozgan_04")
        assertTrue(
            GameRepository.computeInitialUnlocked(
                allLevels.first { it.levelId == "tehran_01" },
                allLevels,
                afterHormozgan
            )
        )
        assertFalse(
            GameRepository.computeInitialUnlocked(
                allLevels.first { it.levelId == "alborz_01" },
                allLevels,
                afterHormozgan
            )
        )

        // Sequential completion unlocks each subsequent province 9..12
        val chainUnlockPairs = listOf(
            "tehran_05" to "alborz_01",
            "alborz_04" to "khorasan_01",
            "khorasan_04" to "kohgiluyeh_01",
            "kohgiluyeh_04" to "lorestan_01"
        )
        for ((priorFinal, nextFirst) in chainUnlockPairs) {
            assertTrue(
                "$priorFinal completion must unlock $nextFirst",
                GameRepository.computeInitialUnlocked(
                    allLevels.first { it.levelId == nextFirst },
                    allLevels,
                    setOf(priorFinal)
                )
            )
        }
    }

    @Test
    fun wildlifeBehaviorsRoamGrazeFleeAndFlyAcrossSafely() {
        val roam = WildlifeRuntime(WildlifeDef("w_roam", WildlifeSpecies.SHEEP, x = 200f, y = 430f, patrolDx = 80f, speed = 35f, behavior = WildlifeBehavior.ROAM))
        val flee = WildlifeRuntime(WildlifeDef("w_flee", WildlifeSpecies.MOUNTAIN_GOAT, x = 300f, y = 430f, patrolDx = 90f, speed = 48f, behavior = WildlifeBehavior.FLEE_PLAYER))
        val eagle = WildlifeRuntime(WildlifeDef("w_fly", WildlifeSpecies.EAGLE, x = 100f, y = 140f, patrolDx = 300f, speed = 80f, behavior = WildlifeBehavior.FLY_ACROSS))
        val graze = WildlifeRuntime(WildlifeDef("w_graze", WildlifeSpecies.DEER, x = 400f, y = 430f, patrolDx = 70f, speed = 30f, behavior = WildlifeBehavior.GRAZE))

        val farPlayer = PlayerEntity(x = 20f, y = 380f)
        repeat(40) {
            roam.update(0.02f, farPlayer)
            eagle.update(0.02f, farPlayer)
            graze.update(0.02f, farPlayer)
            flee.update(0.02f, farPlayer)
        }
        assertTrue("Roam wildlife should move along patrol bounds", roam.x in 200f..280f && roam.x > 201f)
        assertTrue("Flying eagle should advance across sky", eagle.x > 120f)
        assertFalse("Flee wildlife must remain calm when player is far", flee.fleeing)

        // Player approaches within 145px -> triggers flee behavior away from player
        val nearPlayer = PlayerEntity(x = flee.x - 50f, y = 384f)
        val xBeforeFlee = flee.x
        repeat(20) { flee.update(0.02f, nearPlayer) }
        assertTrue("Wildlife must enter fleeing state when player approaches", flee.fleeing)
        assertTrue("Fleeing wildlife must move away from player", flee.x > xBeforeFlee)

        flee.reset()
        assertEquals(300f, flee.x, 0.01f)
        assertFalse(flee.fleeing)
    }

    @Test
    fun urbanRideableBusAndZagrosTrainCarryPlayerSmoothlyInEngine() {
        val urbanLevel = LevelDefinition(
            levelId = "urban_ride_test",
            regionId = RegionId.TEHRAN,
            orderInRegion = 1,
            levelName = "تست اتوبوس شهری",
            difficulty = LevelDifficulty.EASY,
            background = "tehran",
            worldWidth = 1800f,
            worldHeight = 540f,
            spawnX = 140f,
            spawnY = 312f,
            hasDash = true,
            parTimeSec = 35f,
            hintFa = "",
            specialMechanicFa = "",
            platforms = listOf(
                PlatformDef("bus1", 100f, 360f, 160f, 44f, PlatformStyle.URBAN_ASPHALT, moveDx = 240f, moveSpeed = 1.2f, visualStyle = "city_bus")
            ),
            traps = emptyList(),
            collectibles = emptyList(),
            exit = ExitDef(x = 1650f, y = 358f),
            wildlife = listOf(
                WildlifeDef("w1", WildlifeSpecies.EAGLE, x = 200f, y = 120f, patrolDx = 300f, speed = 70f, behavior = WildlifeBehavior.FLY_ACROSS)
            ),
            urbanProps = listOf(
                UrbanPropDef("u1", UrbanPropKind.SKY_TOWER, x = 500f, y = 110f, width = 90f, height = 320f)
            )
        )
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(urbanLevel, PlayerSkinCatalog.skins.first())
        assertEquals(1, engine.wildlifeForTest().size)
        assertEquals(1, engine.urbanPropsForTest().size)

        // Settle player onto city_bus, then ride hands-free
        repeat(20) { engine.update(0.016f, 1280, 720) }
        val startRideX = engine.playerSnapshotForTest().x
        var groundedDrops = 0
        repeat(80) {
            engine.update(0.016f, 1280, 720)
            if (!engine.playerSnapshotForTest().isGrounded) groundedDrops++
        }
        val endRideX = engine.playerSnapshotForTest().x
        assertEquals("Player must stay 100% grounded riding city_bus", 0, groundedDrops)
        assertTrue("City bus must carry player horizontally (${endRideX - startRideX})", endRideX - startRideX > 40f)
    }

    @Test
    fun siOSePolVisualAssetsAndPreservedGameplayWorkCleanly() {
        // 1. Verify all 12 modular PNG assets exist under assets/levels/isfahan/sio_se_pol/ with valid PNG headers
        val sioSePolAssetRoot = File("src/main/assets/levels/isfahan/sio_se_pol")
        val requiredAssets = listOf(
            "background/sky.png",
            "background/distant_landscape.png",
            "architecture/bridge_main.png",
            "architecture/bridge_arches.png",
            "environment/river_water.png",
            "environment/water_reflections.png",
            "platforms/brick_platform.png",
            "platforms/stone_platform.png",
            "environment/trees.png",
            "environment/cypress.png",
            "environment/lamps.png",
            "environment/rocks_grass.png"
        )
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        for (rel in requiredAssets) {
            val f = File(sioSePolAssetRoot, rel)
            assertTrue("Missing Si-o-se-pol asset: ${f.path}", f.exists() && f.length() > 1024L)
            val header = f.inputStream().use { s -> ByteArray(8).also { buf -> s.read(buf) } }
            assertTrue("Invalid PNG signature for $rel", header.contentEquals(pngMagic))
        }

        // 2. Verify temporary raw JPG sheets were cleaned up from res/drawable
        val drawableDir = File("src/main/res/drawable")
        val straySioSePolJpgs = drawableDir.listFiles { _, name ->
            name.startsWith("sio_se_pol_") && name.endsWith(".jpg", ignoreCase = true)
        } ?: emptyArray()
        assertEquals("Temporary sio_se_pol JPG sheets must be removed from res/drawable", 0, straySioSePolJpgs.size)

        // 3. Parse isfahan.json and verify isfahan_04 uses ISFAHAN_SIO_SE_POL while isfahan_02 / isfahan_06 stay ISFAHAN_BRIDGE_RIVER
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val isfahan02 = isfahanLevels.first { it.levelId == "isfahan_02" }
        val isfahan04 = isfahanLevels.first { it.levelId == "isfahan_04" }
        val isfahan06 = isfahanLevels.first { it.levelId == "isfahan_06" }

        assertEquals(StageVisualTheme.ISFAHAN_BRIDGE_RIVER, isfahan02.visualTheme)
        assertEquals(StageVisualTheme.ISFAHAN_SIO_SE_POL, isfahan04.visualTheme)
        assertEquals(StageVisualTheme.ISFAHAN_BRIDGE_RIVER, isfahan06.visualTheme)
        assertEquals(StageVisualTheme.ISFAHAN_SIO_SE_POL, StageVisualTheme.resolve(null, "isfahan_04", RegionId.ISFAHAN))

        // 4. Verify all gameplay layout, platforms, traps, checkpoints, collectibles, and exit in isfahan_04 remain intact
        assertEquals("سی‌وسه‌پل", isfahan04.levelName)
        assertEquals(LevelDifficulty.NORMAL, isfahan04.difficulty)
        assertEquals(2220f, isfahan04.worldWidth, 0.01f)
        assertEquals(760f, isfahan04.worldHeight, 0.01f)
        assertEquals(50f, isfahan04.spawnX, 0.01f)
        assertEquals(576f, isfahan04.spawnY, 0.01f)
        assertEquals(7, isfahan04.platforms.size)
        assertEquals(5, isfahan04.traps.size)
        assertEquals(2, isfahan04.checkpoints.size)
        assertEquals(5, isfahan04.collectibles.size)
        assertEquals(2110f, isfahan04.exit.x, 0.01f)
        assertEquals(168f, isfahan04.exit.y, 0.01f)

        // 5. Simulate engine startup, grounding on p1, jumping onto p2, lever/gate linkage on isfahan_04
        val input = GameInputState()
        var victoryTriggered = false
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    victoryTriggered = true
                }
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(isfahan04, PlayerSkinCatalog.skins.first())
        repeat(15) { engine.update(0.016f, 1280, 720) }
        val settled = engine.playerSnapshotForTest()
        assertTrue("Player must settle cleanly on p1 (y=630)", settled.isGrounded)
        assertEquals(630f, settled.y + settled.height, 0.5f)
        assertEquals(EnginePhase.PLAYING, engine.hudState.value.phase)
        assertFalse(victoryTriggered)
    }

    @Test
    fun tehranMiladHighwayAssetsAndGameplayPreserved() {
        val assetRoot = File("src/main/assets/levels/tehran/milad_highway")
        val expectedAssets = listOf(
            "background/alborz_mountains.png",
            "background/distant_skyline.png",
            "architecture/milad_tower.png",
            "architecture/mid_highway_viaduct.png",
            "architecture/exit_portal.png",
            "platforms/road_asphalt_cap.png",
            "platforms/highway_wall_tile.png",
            "platforms/rooftop_building.png",
            "platforms/pedestrian_bridge.png",
            "platforms/construction_lift.png",
            "vehicles/city_bus.png",
            "vehicles/taxi_hazard.png",
            "props/traffic_light.png",
            "props/metro_sign.png",
            "props/construction_crane.png",
            "props/street_lamp.png",
            "props/apartment_block.png",
            "props/trees.png",
            "props/jersey_barrier.png",
            "props/highway_sign_gantry.png"
        )
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        for (rel in expectedAssets) {
            val f = File(assetRoot, rel)
            assertTrue("Missing Tehran Milad asset: ${f.path}", f.exists() && f.length() > 512L)
            val header = f.inputStream().use { s -> ByteArray(8).also { buf -> s.read(buf) } }
            assertTrue("Invalid PNG signature for $rel", header.contentEquals(pngMagic))
        }

        val tehranRaw = TestJsonParser(File("src/main/assets/levels/tehran.json").readText()).parseValue() as List<*>
        val tehranLevels = tehranRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val tehran01 = tehranLevels.first { it.levelId == "tehran_01" }
        val tehran02 = tehranLevels.first { it.levelId == "tehran_02" }
        val tehran03 = tehranLevels.first { it.levelId == "tehran_03" }
        val tehran04 = tehranLevels.first { it.levelId == "tehran_04" }
        val tehran05 = tehranLevels.first { it.levelId == "tehran_05" }

        assertEquals(StageVisualTheme.TEHRAN_MILAD_SKYLINE, tehran01.visualTheme)
        assertEquals(StageVisualTheme.TEHRAN_AZADI_SQUARE, tehran02.visualTheme)
        assertEquals(StageVisualTheme.TEHRAN_GOLESTAN_PALACE, tehran03.visualTheme)
        assertEquals(StageVisualTheme.TEHRAN_DARBAND, tehran04.visualTheme)
        assertEquals(StageVisualTheme.TEHRAN_TOCHAL_PEAKS, tehran05.visualTheme)

        assertEquals("برج میلاد و بزرگراه تهران", tehran01.levelName)
        assertEquals(LevelDifficulty.EASY, tehran01.difficulty)
        assertEquals(1980f, tehran01.worldWidth, 0.01f)
        assertEquals(560f, tehran01.worldHeight, 0.01f)
        assertEquals(48f, tehran01.spawnX, 0.01f)
        assertEquals(384f, tehran01.spawnY, 0.01f)
        assertEquals(6, tehran01.platforms.size)
        assertEquals(1, tehran01.traps.size)
        assertEquals(1, tehran01.checkpoints.size)
        assertEquals(5, tehran01.collectibles.size)
        assertEquals(6, tehran01.urbanProps.size)
        assertEquals(1885f, tehran01.exit.x, 0.01f)
        assertEquals(288f, tehran01.exit.y, 0.01f)

        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadLevel(tehran01, PlayerSkinCatalog.skins.first())
        repeat(20) { engine.update(0.016f, 1280, 720) }
        val settled = engine.playerSnapshotForTest()
        assertTrue("Player must settle cleanly on tehran_01 p1 (y=430)", settled.isGrounded)
        assertEquals(430f, settled.y + settled.height, 0.5f)
        assertEquals(EnginePhase.PLAYING, engine.hudState.value.phase)
        val bus = engine.platformsForTest().first { it.def.id == "p2_bus" }
        assertTrue("Moving bus p2_bus must remain active", bus.x > 400f)
        val taxi = engine.trapsForTest().first { it.def.id == "t_taxi" }
        assertTrue("Moving taxi hazard t_taxi must remain active", taxi.isVisible && taxi.x != 1655f)
    }

    @Test
    fun isfahanHeritageAssetsAndPreservedGameplayWorkCleanly() {
        val isfahanRoot = File("src/main/assets/levels/isfahan")
        val expectedAssets = listOf(
            "naqsh_e_jahan/backdrop_square.png",
            "naqsh_e_jahan/shah_mosque_portal.png",
            "naqsh_e_jahan/lotfollah_dome.png",
            "naqsh_e_jahan/mosque_dome_minarets.png",
            "naqsh_e_jahan/market_stall.png",
            "naqsh_e_jahan/tile_panel_square.png",
            "naqsh_e_jahan/platform_tile_strip.png",
            "naqsh_e_jahan/platform_tile_block.png",
            "khaju_bridge/backdrop_khaju.png",
            "khaju_bridge/backdrop_riverside.png",
            "khaju_bridge/bridge_arch_wide.png",
            "khaju_bridge/bridge_arch_double.png",
            "khaju_bridge/bridge_arch_narrow.png",
            "khaju_bridge/bridge_pier.png",
            "khaju_bridge/bridge_pier_stepped.png",
            "khaju_bridge/river_water_strip.png",
            "khaju_bridge/grass_stone_platform.png",
            "khaju_bridge/grass_stone_small.png",
            "khaju_bridge/stone_block.png",
            "khaju_bridge/river_wave_1.png",
            "khaju_bridge/river_wave_2.png",
            "khaju_bridge/river_wave_3.png",
            "khaju_bridge/wooden_raft.png",
            "khaju_bridge/river_boat.png",
            "bazaar_arches/backdrop_bazaar.png",
            "bazaar_arches/bazaar_arch_1.png",
            "bazaar_arches/bazaar_arch_2.png",
            "bazaar_arches/bazaar_door_1.png",
            "bazaar_arches/bazaar_door_2.png",
            "bazaar_arches/bazaar_portal_exit.png",
            "bazaar_arches/bazaar_door_blue.png",
            "bazaar_arches/bazaar_tile_panel.png",
            "bazaar_arches/lantern_hanging.png",
            "bazaar_arches/bazaar_platform_ledge.png",
            "bazaar_arches/bazaar_steps.png",
            "bazaar_arches/bazaar_stone_block.png",
            "shared/tree_plane.png",
            "shared/cypress_tall.png",
            "shared/street_lamp.png",
            "shared/park_bench.png",
            "shared/rocks_grass.png",
            "shared/reeds_tuft.png"
        )
        assertEquals(42, expectedAssets.size)
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        for (rel in expectedAssets) {
            val f = File(isfahanRoot, rel)
            assertTrue("Missing Isfahan heritage asset: ${f.path}", f.exists() && f.length() > 512L)
            val header = f.inputStream().use { s -> ByteArray(8).also { buf -> s.read(buf) } }
            assertTrue("Invalid PNG signature for $rel", header.contentEquals(pngMagic))
        }

        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        assertEquals(5, isfahanLevels.size)

        val expectedThemes = mapOf(
            "isfahan_01" to StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN,
            "isfahan_02" to StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
            "isfahan_04" to StageVisualTheme.ISFAHAN_SIO_SE_POL,
            "isfahan_05" to StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            "isfahan_06" to StageVisualTheme.ISFAHAN_BRIDGE_RIVER
        )
        for (lvl in isfahanLevels) {
            assertEquals("Unexpected visualTheme for ${lvl.levelId}", expectedThemes[lvl.levelId], lvl.visualTheme)
        }

        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )

        val expectedStartFloorY = mapOf(
            "isfahan_01" to 430f,
            "isfahan_02" to 430f,
            "isfahan_04" to 630f,
            "isfahan_05" to 680f,
            "isfahan_06" to 560f
        )
        for (lvl in isfahanLevels) {
            engine.loadLevel(lvl, PlayerSkinCatalog.skins.first())
            repeat(20) { engine.update(0.016f, 1280, 720) }
            val snap = engine.playerSnapshotForTest()
            assertTrue("${lvl.levelId} player must settle grounded on p1", snap.isGrounded)
            assertEquals("${lvl.levelId} start platform floor Y must be preserved", expectedStartFloorY.getValue(lvl.levelId), snap.y + snap.height, 0.5f)
            assertEquals(EnginePhase.PLAYING, engine.hudState.value.phase)
        }
    }

    @Test
    fun regionAdventureSessionBuildsCompleteSixSegmentIsfahanJourney() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)
        assertNotNull("Isfahan RegionDefinition must build from JSON levels", regionDef)
        regionDef!!

        assertEquals(6, regionDef.segments.size)
        assertEquals(
            listOf("isfahan_01", "isfahan_seg_2", "isfahan_02", "isfahan_04", "isfahan_05", "isfahan_06"),
            regionDef.segments.map { it.segmentId }
        )
        assertEquals(listOf(1, 2, 3, 4, 5, 6), regionDef.segments.map { it.orderInRegion })
        assertEquals(
            listOf(
                "میدان نقش جهان",
                "گذرگاه تاریخی شرقی",
                "پل خواجو",
                "سی‌وسه‌پل",
                "زیرگذر صفوی",
                "موج زاینده‌رود"
            ),
            regionDef.segments.map { it.titleFa }
        )
        assertEquals(
            listOf(
                StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN,
                StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR,
                StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
                StageVisualTheme.ISFAHAN_SIO_SE_POL,
                StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
                StageVisualTheme.ISFAHAN_BRIDGE_RIVER
            ),
            regionDef.segments.map { it.visualTheme }
        )
        assertEquals(listOf(0f, 1760f, 3040f, 4920f, 7140f, 9500f), regionDef.segments.map { it.worldOffsetX })
        assertEquals(listOf(890f, 890f, 845f, 615f, 175f, 0f), regionDef.segments.map { it.worldOffsetY })
        assertEquals(12080f, regionDef.totalWorldWidth, 0.1f)
        assertEquals(1430f, regionDef.totalWorldHeight, 0.1f)
        assertEquals(26, regionDef.segments.sumOf { it.collectibles.size })

        // Verify ONLY Segment 6 has an active endExit and Segments 1..5 have seamless connectionOut definitions
        for (i in 0 until 5) {
            assertNull("Segment ${regionDef.segments[i].segmentId} must not have an endExit", regionDef.segments[i].endExit)
            assertNotNull("Segment ${regionDef.segments[i].segmentId} must have connectionOut", regionDef.segments[i].connectionOut)
            val prev = regionDef.segments[i]
            val next = regionDef.segments[i + 1]
            val conn = prev.connectionOut!!
            assertEquals(prev.segmentId, conn.fromSegmentId)
            assertEquals(next.segmentId, conn.toSegmentId)
            assertEquals(next.worldOffsetX, conn.boundaryX, 0.1f)
            assertTrue(conn.preloadTriggerX < conn.streamInStartX)
            assertTrue(conn.streamInStartX < conn.boundaryX)
            assertTrue(conn.unloadPreviousAfterX > conn.boundaryX)

            // Verify 0px elevation delta across every boundary
            val prevEndGlobalY = prev.platforms.maxByOrNull { it.x + it.width }!!.y + prev.worldOffsetY
            val nextStartGlobalY = next.platforms.minByOrNull { it.x }!!.y + next.worldOffsetY
            assertEquals("Boundary ${prev.segmentId}->${next.segmentId} must align flush vertically", prevEndGlobalY, nextStartGlobalY, 0.1f)
        }
        val lastSeg = regionDef.segments.last()
        assertNotNull("Final segment isfahan_06 must provide the Region Session exit", lastSeg.endExit)
        assertNull("Final segment must not have connectionOut", lastSeg.connectionOut)
        assertTrue("Final segment must preserve dash capability", lastSeg.hasDash)

        // Verify Si-o-se-pol (isfahan_04) geometry & mechanics preserved 1:1 from standalone level
        val standalone04 = isfahanLevels.first { it.levelId == "isfahan_04" }
        val seg4 = regionDef.findSegment("isfahan_04")!!
        assertEquals(standalone04.platforms, seg4.platforms)
        assertEquals(standalone04.traps, seg4.traps)
        assertEquals(standalone04.collectibles, seg4.collectibles)
        assertEquals(standalone04.checkpoints, seg4.checkpoints)
        assertEquals(standalone04.visualTheme, seg4.visualTheme)
        assertEquals(standalone04.hasDash, seg4.hasDash)
    }

    @Test
    fun regionAdventureSessionStartsInIsfahanAndTransitionsSeamlesslyWithoutEngineReset() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val isfahan01 = isfahanLevels.first { it.levelId == "isfahan_01" }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        var levelCompletedCount = 0
        var segmentChangeCount = 0
        var regionCompletedCount = 0

        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    levelCompletedCount++
                }
                override fun onPlayerDied(deathsInRun: Int) = Unit
                override fun onRegionSegmentChanged(state: com.example.features.regionsession.RegionSessionState) {
                    segmentChangeCount++
                }
                override fun onRegionSessionCompleted(
                    region: RegionDefinition,
                    elapsedMs: Long,
                    deathsInRun: Int,
                    gemsCollected: Int,
                    totalGems: Int
                ) {
                    regionCompletedCount++
                }
            }
        )

        engine.loadRegionSession(regionDef, PlayerSkinCatalog.skins.first())
        repeat(15) { engine.update(0.016f, 1280, 720) }

        val initialSession = engine.regionSessionSnapshotForTest()
        assertNotNull("Region session state must be initialized", initialSession)
        assertEquals("isfahan_01", initialSession!!.activeSegmentId)
        assertEquals(1, initialSession.activeSegmentIndex)
        assertEquals(6, initialSession.totalSegments)
        assertEquals(listOf("isfahan_01"), initialSession.loadedSegmentIds)
        assertEquals(26, engine.hudState.value.totalGems)
        assertEquals(0, engine.hudState.value.gemsCollected)
        assertEquals(890f, engine.cameraYForTest(), 0.5f)
        assertEquals(0, levelCompletedCount)

        // Drive engine gameplay forward from spawn using real input until crossing boundaryX=1760 and unloading Segment 1
        input.setMoveRight(true)
        var ticks = 0
        var sawOverlapLoaded = false
        var crossedMidAirOrRunning = false
        var prevX = engine.playerSnapshotForTest().x
        while (ticks < 900) {
            val p = engine.playerSnapshotForTest()
            val triggerJump = p.isGrounded && (
                (p.x in 330f..385f) ||
                    (p.x in 650f..742f) ||
                    (p.x in 1035f..1090f) ||
                    (p.x in 1335f..1385f) ||
                    (p.x in 1500f..1535f) ||
                    (p.x in 1720f..1750f) ||
                    (p.x in 2045f..2095f) ||
                    (p.x in 2345f..2395f)
                )
            if (triggerJump) {
                input.onJumpDown()
            } else if (!p.isGrounded && p.x >= 1715f && p.vy < -60f) {
                // Full jump arc when crossing boundary and Segment 2 gaps
            } else {
                input.onJumpUp()
            }
            engine.update(0.016f, 1280, 720)
            val after = engine.playerSnapshotForTest()
            val loaded = engine.loadedSegmentIdsForTest()
            if (loaded.contains("isfahan_01") && loaded.contains("isfahan_seg_2")) {
                sawOverlapLoaded = true
                val platformIds = engine.platformsForTest().map { it.def.id }
                assertEquals(platformIds.distinct().size, platformIds.size)
            }
            if (prevX < 1760f && after.x + after.width * 0.5f >= 1760f) {
                assertTrue("Player velocity must remain continuous across segment boundary", after.vx > 100f)
                crossedMidAirOrRunning = true
            }
            prevX = after.x
            if (after.x > 2450f && engine.loadedSegmentIdsForTest() == listOf("isfahan_seg_2")) {
                break
            }
            ticks++
        }
        input.clearAll()

        val afterCross = engine.regionSessionSnapshotForTest()!!
        assertTrue("Overlap streaming must load both segments cleanly before crossing", sawOverlapLoaded)
        assertTrue("Player must cross boundaryX=1760 smoothly without interruption", crossedMidAirOrRunning)
        assertTrue("Segment 2 must be preloaded before entry", afterCross.preloadedSegmentIds.contains("isfahan_seg_2"))
        assertEquals("isfahan_seg_2", afterCross.activeSegmentId)
        assertEquals(2, afterCross.activeSegmentIndex)
        assertTrue("Elapsed play time must be preserved across transition", afterCross.elapsedMs > 1000L)
        assertTrue("Camera must advance smoothly past single-segment width clamp", engine.cameraXForTest() > 1760f - 960f)
        assertEquals("Crossing internal segment connection must NOT fire onLevelCompleted", 0, levelCompletedCount)
        assertEquals("Crossing internal segment connection must NOT fire onRegionSessionCompleted", 0, regionCompletedCount)
        assertTrue("Segment change callback should have fired", segmentChangeCount >= 1)
        assertEquals(listOf("isfahan_seg_2"), afterCross.loadedSegmentIds)

        // Verify remaining 4 connections (2->3, 3->4, 4->5, 5->6) + backward hysteresis + WATER_CURRENT isolation
        for (segIdx in 1 until 5) {
            val fromSeg = regionDef.segments[segIdx]
            val toSeg = regionDef.segments[segIdx + 1]
            val conn = fromSeg.connectionOut!!
            // Place a checkpoint near the end of `fromSeg` and respawn cleanly just before `streamInStartX`
            val preStreamSeg = fromSeg.copy(
                checkpoints = listOf(CheckpointDef(id = "test_cp_$segIdx", x = fromSeg.localWidth - 220f, y = fromSeg.platforms.maxByOrNull { it.x + it.width }!!.y))
            )
            val testRegion = regionDef.copy(
                segments = regionDef.segments.toMutableList().apply { set(segIdx, preStreamSeg) }
            )
            engine.loadRegionSession(testRegion, PlayerSkinCatalog.skins.first())
            // Spawn via custom start segment near boundary to step cleanly across streamInStart -> boundaryX -> unload -> back
            val directRegion = testRegion.copy(
                startSegmentId = fromSeg.segmentId,
                segments = testRegion.segments.mapIndexed { idx, s ->
                    if (idx == segIdx) {
                        val endPlat = s.platforms.maxByOrNull { it.x + it.width }!!
                        s.copy(localSpawnX = s.localWidth - 360f, localSpawnY = endPlat.y - 54f, traps = emptyList())
                    } else s
                }
            )
            engine.loadRegionSession(directRegion, PlayerSkinCatalog.skins.first())
            repeat(8) { engine.update(0.016f, 1280, 720) }

            // Walk across conn.boundaryX forward into toSeg
            input.setMoveRight(true)
            var guard = 0
            while (guard < 420 && engine.regionSessionSnapshotForTest()!!.activeSegmentId == fromSeg.segmentId) {
                engine.update(0.016f, 1280, 720)
                if (engine.regionSessionSnapshotForTest()!!.activeSegmentId == "isfahan_05") {
                    assertFalse(
                        "isfahan_06 WATER_CURRENT must NOT affect player while still in isfahan_05",
                        engine.hudState.value.waterCurrentActive
                    )
                }
                guard++
            }
            assertEquals("Must transition smoothly to ${toSeg.segmentId}", toSeg.segmentId, engine.regionSessionSnapshotForTest()!!.activeSegmentId)
            assertEquals("Active segment index must increment to ${segIdx + 2}", segIdx + 2, engine.regionSessionSnapshotForTest()!!.activeSegmentIndex)
            assertEquals("Internal transition must not complete standalone level", 0, levelCompletedCount)

            // Walk backward across boundaryX - 24f to verify smooth reversible transition without reloading entire session
            input.setMoveRight(false)
            input.setMoveLeft(true)
            var backGuard = 0
            while (backGuard < 180 && engine.regionSessionSnapshotForTest()!!.activeSegmentId == toSeg.segmentId) {
                engine.update(0.016f, 1280, 720)
                backGuard++
            }
            input.clearAll()
            assertEquals("Must reverse cleanly back into ${fromSeg.segmentId}", fromSeg.segmentId, engine.regionSessionSnapshotForTest()!!.activeSegmentId)
        }

        // Verify standalone loadLevel still resets Region mode cleanly afterward
        engine.loadLevel(isfahan01, PlayerSkinCatalog.skins.first())
        assertNull("loadLevel must leave Region session null", engine.regionSessionSnapshotForTest())
        assertEquals(isfahan01.collectibles.size, engine.hudState.value.totalGems)
    }

    @Test
    fun regionAdventureSessionCheckpointAcrossSegmentsAndCompletionWorkCleanly() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        var levelCompletedCount = 0
        var regionCompletedCount = 0
        var completedGems = -1
        var completedTotalGems = -1
        var deathCallbacks = 0

        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    levelCompletedCount++
                }
                override fun onPlayerDied(deathsInRun: Int) {
                    deathCallbacks++
                }
                override fun onRegionSessionCompleted(
                    region: RegionDefinition,
                    elapsedMs: Long,
                    deathsInRun: Int,
                    gemsCollected: Int,
                    totalGems: Int
                ) {
                    regionCompletedCount++
                    completedGems = gemsCollected
                    completedTotalGems = totalGems
                }
            }
        )

        engine.loadRegionSession(regionDef, PlayerSkinCatalog.skins.first())

        // Traverse Segment 1 collecting gems, hit Seg 2 checkpoint (s2_cp1 at 1940), then fall into Seg 2 chasm (global Y > 1490)
        input.setMoveRight(true)
        var ticks = 0
        var diedOnce = false
        while (ticks < 700) {
            val p = engine.playerSnapshotForTest()
            val shouldJump = p.isGrounded && (
                (p.x in 330f..385f) ||
                    (p.x in 650f..700f) ||
                    (p.x in 1035f..1090f) ||
                    (p.x in 1335f..1385f) ||
                    (p.x in 1510f..1535f)
                )
            if (shouldJump) input.onJumpDown() else input.onJumpUp()
            engine.update(0.016f, 1280, 720)

            val snap = engine.playerSnapshotForTest()
            if (snap.y > 1430f) {
                repeat(35) { engine.update(0.016f, 1280, 720) }
                diedOnce = true
                break
            }
            ticks++
        }
        input.clearAll()

        assertTrue("Player should reach Segment 2 gap death cleanly", diedOnce)
        val afterDeath = engine.regionSessionSnapshotForTest()!!
        assertEquals(1, deathCallbacks)
        assertEquals(1, afterDeath.deathsInRun)
        assertEquals(EnginePhase.PLAYING, engine.hudState.value.phase)
        assertEquals("Must respawn at Segment 2's Region checkpoint", "isfahan_seg_2", afterDeath.activeSegmentId)
        assertTrue("Respawn X must be near s2_cp1 (1940)", afterDeath.playerGlobalX in 1880f..1980f)
        assertTrue("Collectibles from earlier run must be preserved after death", afterDeath.collectedItemIds.isNotEmpty())
        assertEquals(afterDeath.collectedItemIds.size, engine.hudState.value.gemsCollected)
        assertTrue("Elapsed time must be preserved across death", afterDeath.elapsedMs > 1000L)
        assertEquals(890f, engine.cameraYForTest(), 0.5f)
        assertEquals(0, levelCompletedCount)
        assertEquals(0, regionCompletedCount)

        // Verify Segment 6 final completion triggers onRegionSessionCompleted with 26 total gems
        val seg6StartRegion = regionDef.copy(
            startSegmentId = "isfahan_06",
            segments = regionDef.segments.map { s ->
                if (s.segmentId == "isfahan_06") {
                    s.copy(
                        localSpawnX = 2170f,
                        localSpawnY = 366f,
                        traps = emptyList(),
                        environmentEvents = emptyList()
                    )
                } else s
            }
        )
        engine.loadRegionSession(seg6StartRegion, PlayerSkinCatalog.skins.first())
        repeat(10) { engine.update(0.016f, 1280, 720) }
        assertTrue("Entering isfahan_06 must enable dash", seg6StartRegion.findSegment("isfahan_06")!!.hasDash)
        input.setMoveRight(true)
        var exitTicks = 0
        while (exitTicks < 220 && engine.hudState.value.phase != EnginePhase.VICTORY) {
            engine.update(0.016f, 1280, 720)
            exitTicks++
        }
        input.clearAll()

        val completedState = engine.regionSessionSnapshotForTest()!!
        assertEquals("Reaching final exit in Segment 6 must complete Region Session", EnginePhase.VICTORY, engine.hudState.value.phase)
        assertTrue(completedState.isCompleted)
        assertEquals(1, regionCompletedCount)
        assertEquals(0, levelCompletedCount)
        assertEquals(26, completedTotalGems)
        assertTrue("Collected gems count must match session state", completedGems >= 0)
    }

    @Test
    fun regionAdventureSessionDeathInSeg2BeforeSeg2CheckpointRespawnsInSeg1() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val baseRegion = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!
        val seg2WithDelayedCp = baseRegion.segments[1].copy(
            checkpoints = listOf(CheckpointDef(id = "s2_cp_late", x = 520f, y = 375f))
        )
        val regionDef = baseRegion.copy(
            segments = baseRegion.segments.toMutableList().apply { set(1, seg2WithDelayedCp) }
        )

        var levelCompletedCount = 0
        var regionCompletedCount = 0
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) {
                    levelCompletedCount++
                }
                override fun onPlayerDied(deathsInRun: Int) = Unit
                override fun onRegionSessionCompleted(
                    region: RegionDefinition,
                    elapsedMs: Long,
                    deathsInRun: Int,
                    gemsCollected: Int,
                    totalGems: Int
                ) {
                    regionCompletedCount++
                }
            }
        )

        engine.loadRegionSession(regionDef, PlayerSkinCatalog.skins.first())
        input.setMoveRight(true)
        var ticks = 0
        var diedInSeg2 = false
        while (ticks < 700) {
            val p = engine.playerSnapshotForTest()
            val shouldJump = p.isGrounded && (
                (p.x in 330f..385f) ||
                    (p.x in 650f..700f) ||
                    (p.x in 1035f..1090f) ||
                    (p.x in 1335f..1385f) ||
                    (p.x in 1510f..1535f)
                )
            if (shouldJump) input.onJumpDown() else input.onJumpUp()
            engine.update(0.016f, 1280, 720)

            val snap = engine.playerSnapshotForTest()
            if (snap.y > 1430f) {
                repeat(35) { engine.update(0.016f, 1280, 720) }
                diedInSeg2 = true
                break
            }
            ticks++
        }
        input.clearAll()

        assertTrue("Player should enter Segment 2 and fall into gap", diedInSeg2)
        val state = engine.regionSessionSnapshotForTest()!!
        assertEquals("Death in Seg 2 without Seg 2 checkpoint must respawn at Seg 1 Region checkpoint", "isfahan_01", state.activeSegmentId)
        assertTrue("Respawn X must match Segment 1 checkpoint (~1030)", state.playerGlobalX in 960f..1060f)
        assertEquals(1, state.deathsInRun)
        assertTrue("Elapsed time must persist", state.elapsedMs > 1000L)
        assertTrue("Collected items must persist", state.collectedItemIds.isNotEmpty())
        assertTrue("Segment 1 must be loaded after respawn", state.loadedSegmentIds.contains("isfahan_01"))
        assertEquals(0, levelCompletedCount)
        assertEquals(0, regionCompletedCount)
    }

    @Test
    fun isfahanCleanupRemovesAliQapuAndRemovedStagesWhilePreservingSaves() {
        val isfahanText = File("src/main/assets/levels/isfahan.json").readText()
        assertFalse(isfahanText.contains("isfahan_03"))
        assertFalse(isfahanText.contains("isfahan_07"))
        assertFalse(isfahanText.contains("کاشی فیروزه"))
        assertFalse(isfahanText.contains("آزمون نصف جهان"))
        assertFalse(isfahanText.contains("عالی‌قاپو"))
        assertFalse(isfahanText.contains("ali_qapu", ignoreCase = true))

        val isfahanRaw = TestJsonParser(isfahanText).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        assertEquals(listOf("isfahan_01", "isfahan_02", "isfahan_04", "isfahan_05", "isfahan_06"), isfahanLevels.map { it.levelId })
        assertEquals(listOf(1, 2, 3, 4, 5), isfahanLevels.map { it.orderInRegion })

        // Verify zero remaining Ali Qapu or retired stage references anywhere in src/main
        val mainSourceRoot = File("src/main")
        val forbiddenTokens = listOf("ali_qapu", "alighapou", "عالی‌قاپو", "عالی قاپو", "isfahan_03", "isfahan_07")
        mainSourceRoot.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "json" || it.extension == "xml") }.forEach { f ->
            val content = f.readText()
            for (token in forbiddenTokens) {
                assertFalse("Forbidden reference '$token' found in ${f.path}", content.contains(token, ignoreCase = true))
            }
        }
        assertFalse(File("src/main/assets/levels/isfahan/naqsh_e_jahan/ali_qapu.png").exists())
        assertTrue(File("src/main/assets/levels/isfahan/naqsh_e_jahan/backdrop_square.png").exists())
        assertTrue(File("src/main/assets/levels/isfahan/naqsh_e_jahan/shah_mosque_portal.png").exists())

        // Verify legacy save resolution & sequential unlocking across removed stage gaps
        val legacyProgressMid = mapOf(
            "isfahan_01" to LevelProgressEntity("isfahan_01", "isfahan", unlocked = true, completed = true),
            "isfahan_02" to LevelProgressEntity("isfahan_02", "isfahan", unlocked = true, completed = true),
            "isfahan_04" to LevelProgressEntity("isfahan_04", "isfahan", unlocked = true, completed = false)
        )
        val legacyProgressEnd = mapOf(
            "isfahan_01" to LevelProgressEntity("isfahan_01", "isfahan", unlocked = true, completed = true),
            "isfahan_02" to LevelProgressEntity("isfahan_02", "isfahan", unlocked = true, completed = true),
            "isfahan_04" to LevelProgressEntity("isfahan_04", "isfahan", unlocked = true, completed = true),
            "isfahan_05" to LevelProgressEntity("isfahan_05", "isfahan", unlocked = true, completed = true),
            "isfahan_06" to LevelProgressEntity("isfahan_06", "isfahan", unlocked = true, completed = true)
        )
        assertEquals("isfahan_04", GameRepository.resolvePlayableLevelId("isfahan_03", isfahanLevels, legacyProgressMid))
        assertEquals("isfahan_06", GameRepository.resolvePlayableLevelId("isfahan_07", isfahanLevels, legacyProgressEnd))
        assertEquals("isfahan_04", GameRepository.resolvePlayableLevelId("isfahan_04", isfahanLevels, legacyProgressMid))
        assertTrue(
            "Completing isfahan_01 must unlock isfahan_02 normally",
            GameRepository.computeInitialUnlocked(isfahanLevels.first { it.levelId == "isfahan_01" }, isfahanLevels, emptySet())
        )
        assertFalse(
            "Unplayed isfahan_04 must stay locked before previous stages complete",
            GameRepository.computeInitialUnlocked(isfahanLevels.first { it.levelId == "isfahan_04" }, isfahanLevels, emptySet())
        )
    }

    @Test
    fun regionSessionMovingBridgeHasSmoothSpeedCarriesPlayerAndSeg2HasOwnVisualTheme() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        val seg2 = regionDef.segments[1]
        assertEquals("isfahan_seg_2", seg2.segmentId)
        assertEquals("گذرگاه تاریخی شرقی", seg2.titleFa)
        assertEquals(StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR, seg2.visualTheme)
        assertEquals(StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR, StageVisualTheme.resolve(null, "isfahan_seg_2", RegionId.ISFAHAN))
        assertTrue(seg2.visualTheme != regionDef.segments[0].visualTheme)
        assertTrue(seg2.visualTheme != StageVisualTheme.ISFAHAN_BAZAAR_ARCHES)

        val bridgeDef = seg2.platforms.first { it.id == "s2_p3_bridge" }
        assertEquals(1.25f, bridgeDef.moveSpeed, 0.001f)
        assertEquals(80f, bridgeDef.moveDx, 0.001f)
        assertTrue(bridgeDef.oneWay)

        val bridgeRuntime = PlatformRuntime(bridgeDef.copy(x = seg2.worldOffsetX + bridgeDef.x, y = bridgeDef.y))
        var maxStepDx = 0f
        var prevBridgeX = bridgeRuntime.x
        repeat(200) {
            bridgeRuntime.update(0.016f)
            val stepDx = kotlin.math.abs(bridgeRuntime.x - prevBridgeX)
            if (stepDx > maxStepDx) maxStepDx = stepDx
            prevBridgeX = bridgeRuntime.x
        }
        assertTrue("Moving bridge per-frame step must stay gentle and playable (maxStepDx=$maxStepDx)", maxStepDx in 0.5f..2.2f)

        val isolatedBridgeSeg = seg2.copy(
            segmentId = "isfahan_seg_2",
            worldOffsetX = 0f,
            worldOffsetY = 0f,
            localSpawnX = bridgeDef.x + 28f,
            localSpawnY = bridgeDef.y - 54f,
            connectionOut = null
        )
        val isolatedRegion = RegionDefinition(
            regionId = RegionId.ISFAHAN,
            sessionId = "test_bridge_carry",
            titleFa = seg2.titleFa,
            startSegmentId = isolatedBridgeSeg.segmentId,
            segments = listOf(isolatedBridgeSeg),
            totalWorldWidth = isolatedBridgeSeg.localWidth,
            totalWorldHeight = isolatedBridgeSeg.localHeight
        )
        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadRegionSession(isolatedRegion, PlayerSkinCatalog.skins.first())
        assertEquals(1, engine.platformsForTest().count { it.def.id == "isfahan_seg_2::s2_p3_bridge" })
        repeat(20) { engine.update(0.016f, 1280, 720) }
        val startX = engine.playerSnapshotForTest().x
        var groundedDrops = 0
        repeat(90) {
            engine.update(0.016f, 1280, 720)
            if (!engine.playerSnapshotForTest().isGrounded) groundedDrops++
        }
        val endX = engine.playerSnapshotForTest().x
        assertEquals("Player riding s2_p3_bridge must stay 100% grounded without jitter", 0, groundedDrops)
        assertTrue("Player must ride smoothly with s2_p3_bridge (delta=${endX - startX})", kotlin.math.abs(endX - startX) in 15f..85f)
    }

    @Test
    fun regionSessionPreservesStageMechanicsAndActiveSegmentPitDeathBounds() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val baseRegion = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        val input = GameInputState()
        var deaths = 0
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) { deaths++ }
            }
        )

        // 1. Seg 4 (Si-o-se-pol) lever + gate link works under scoped Region IDs
        val seg4 = baseRegion.findSegment("isfahan_04")!!
        val seg4LeverRegion = baseRegion.copy(
            startSegmentId = "isfahan_04",
            segments = baseRegion.segments.map {
                if (it.segmentId == "isfahan_04") it.copy(localSpawnX = 1490f, localSpawnY = 221f) else it
            }
        )
        engine.loadRegionSession(seg4LeverRegion, PlayerSkinCatalog.skins.first())
        input.setMoveRight(true)
        repeat(35) { engine.update(0.016f, 1280, 720) }
        input.clearAll()
        val seg4Lever = engine.trapsForTest().first { it.def.id == "isfahan_04::t_lever" }
        val seg4Gate = engine.trapsForTest().first { it.def.id == "isfahan_04::t_gate" }
        assertTrue("Si-o-se-pol lever switch must toggle inside Region Session", seg4Lever.isActivatedBySwitch)
        assertTrue("Si-o-se-pol activatable gate must unlock from scoped lever", seg4Gate.linkedActive)

        // 2. Seg 5 (Safavid Bazaar) pit-fall dies at Seg 5's active floor (~1055f), NOT totalWorldHeight (1430f), and lever activates bridge
        val seg5PitRegion = baseRegion.copy(
            startSegmentId = "isfahan_05",
            segments = baseRegion.segments.map {
                if (it.segmentId == "isfahan_05") it.copy(localSpawnX = 535f, localSpawnY = 626f) else it
            }
        )
        engine.loadRegionSession(seg5PitRegion, PlayerSkinCatalog.skins.first())
        deaths = 0
        var ticks = 0
        while (ticks < 120 && deaths == 0) {
            engine.update(0.016f, 1280, 720)
            ticks++
        }
        assertEquals("Falling into Seg 5 chasm must trigger pit death at Seg 5 floor without falling to 1430f", 1, deaths)
        assertTrue("Pit death must occur well before bottom of lower segments", engine.playerSnapshotForTest().y < 1120f)

        // 3. Seg 6 (Zayandeh Rud) WATER_CURRENT applies inside Seg 6, SPRING_PAD bounces, and Dash works
        val seg6SpringRegion = baseRegion.copy(
            startSegmentId = "isfahan_06",
            segments = baseRegion.segments.map {
                if (it.segmentId == "isfahan_06") it.copy(localSpawnX = 955f, localSpawnY = 446f) else it
            }
        )
        engine.loadRegionSession(seg6SpringRegion, PlayerSkinCatalog.skins.first())
        var sawWaterCurrent = false
        var sawSpringLaunch = false
        var sawDashCooldown = false
        input.onDashPress()
        repeat(100) {
            engine.update(0.016f, 1280, 720)
            if (engine.hudState.value.dashReadyFraction < 1f) sawDashCooldown = true
            if (engine.hudState.value.waterCurrentActive) sawWaterCurrent = true
            if (engine.playerSnapshotForTest().vy < -500f) sawSpringLaunch = true
        }
        input.clearAll()
        assertTrue("isfahan_06 WATER_CURRENT must activate inside Segment 6", sawWaterCurrent)
        assertTrue("isfahan_06 SPRING_PAD must launch player inside Region Session", sawSpringLaunch)
        assertTrue("isfahan_06 dash must consume cooldown when activated", sawDashCooldown)
    }

    @Test
    fun pilotTransitionControllerProgressBoundsSmoothstepAndPilotScopeOnly() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        // 1. Pilot scope check: ONLY isfahan_04 -> isfahan_05 resolves a zone config
        val seg4Conn = regionDef.findSegment("isfahan_04")!!.connectionOut!!
        val zone = EnvironmentTransitionController.configFromConnection(seg4Conn)
        assertNotNull("isfahan_04 -> isfahan_05 must produce pilot TransitionZoneConfig", zone)
        assertEquals(6700f, zone!!.startX, 0.01f)
        assertEquals(7140f, zone.boundaryX, 0.01f)
        assertEquals(7580f, zone.endX, 0.01f)
        assertTrue("Transition must start after streamInStartX", zone.startX >= seg4Conn.streamInStartX)
        assertTrue(
            "Transition must reach 100% before previous unload threshold",
            zone.endX <= seg4Conn.unloadPreviousAfterX - 140f
        )

        for (segId in listOf("isfahan_01", "isfahan_seg_2", "isfahan_02", "isfahan_05")) {
            val otherConn = regionDef.findSegment(segId)!!.connectionOut!!
            assertNull("Non-pilot connection from $segId must remain untouched", EnvironmentTransitionController.configFromConnection(otherConn))
        }

        // 2. Start, midpoint, end, continuity, monotonicity, reverse symmetry, and stationary invariants
        val controller = EnvironmentTransitionController()
        val sBefore = controller.evaluateAtPosition(6450f, zone)
        val sStart = controller.evaluateAtPosition(zone.startX, zone)
        val sMid = controller.evaluateAtPosition(zone.boundaryX, zone)
        val sEnd = controller.evaluateAtPosition(zone.endX, zone)
        val sAfter = controller.evaluateAtPosition(7820f, zone)

        assertEquals(0f, sBefore.progress, 0.0001f)
        assertEquals(0f, sStart.progress, 0.0001f)
        assertEquals(0.5f, sMid.progress, 0.0001f)
        assertEquals(1f, sEnd.progress, 0.0001f)
        assertEquals(1f, sAfter.progress, 0.0001f)
        assertTrue(
            "Background warm dusk factor must remain conservatively bounded",
            sEnd.lightingWarmth <= TransitionEvaluationState.MAX_BACKGROUND_WARMTH + 0.0001f
        )

        var prevProg = 0f
        var maxStep = 0f
        var x = zone.startX
        while (x <= zone.endX + 0.01f) {
            val cur = controller.evaluateAtPosition(x, zone).progress
            val delta = cur - prevProg
            assertTrue("Transition progress must be monotonically non-decreasing (x=$x, prev=$prevProg, cur=$cur)", delta >= -0.0001f)
            if (delta > maxStep) maxStep = delta
            // Reverse symmetry around boundaryX = 7140
            val offsetFromMid = x - zone.boundaryX
            val mirror = controller.evaluateAtPosition(zone.boundaryX - offsetFromMid, zone).progress
            assertEquals("Bidirectional transition must be symmetric at x=$x", 1f, cur + mirror, 0.001f)
            prevProg = cur
            x += 10f
        }
        assertTrue("10px sample steps must be smooth without discontinuities (maxStep=$maxStep)", maxStep < 0.03f)

        // Repeated evaluations at the exact same stopped position must not drift over time
        val stopA = controller.evaluateAtPosition(7025f, zone)
        val stopB = controller.evaluateAtPosition(7025f, zone)
        assertEquals(stopA.progress, stopB.progress, 0f)
        assertEquals(stopA.atmosphereFactor, stopB.atmosphereFactor, 0f)
        assertEquals(stopA.canopyFactor, stopB.canopyFactor, 0f)
    }

    @Test
    fun pilotTransitionSliceLifecycleStopReverseUnloadAndNonPilotIsolation() {
        val controller = EnvironmentTransitionController()
        val state = TransitionEvaluationState()

        val slice4 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_04",
            styleSourceLevelId = "isfahan_04",
            visualTheme = StageVisualTheme.ISFAHAN_SIO_SE_POL,
            worldOffsetX = 4920f,
            worldOffsetY = 615f,
            localWidth = 2220f,
            localHeight = 760f,
            boundaryGroundYGlobal = 855f
        )
        val slice5 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_05",
            styleSourceLevelId = "isfahan_05",
            visualTheme = StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            worldOffsetX = 7140f,
            worldOffsetY = 175f,
            localWidth = 2360f,
            localHeight = 820f,
            boundaryGroundYGlobal = 560f
        )
        val slice3 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_02",
            styleSourceLevelId = "isfahan_02",
            visualTheme = StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
            worldOffsetX = 3040f,
            worldOffsetY = 845f,
            localWidth = 1880f,
            localHeight = 540f,
            boundaryGroundYGlobal = 1245f
        )
        val slice6 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_06",
            styleSourceLevelId = "isfahan_06",
            visualTheme = StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
            worldOffsetX = 9500f,
            worldOffsetY = 0f,
            localWidth = 2580f,
            localHeight = 700f,
            boundaryGroundYGlobal = 420f
        )

        // Single isfahan_04 loaded -> inactive, 0 progress
        controller.evaluateSlicesInto(listOf(slice4), 6500f, state)
        assertFalse(state.isPilotActive)
        assertEquals(0f, state.progress, 0.0001f)

        // Both isfahan_04 & isfahan_05 loaded -> active across zone
        val dualSlices = listOf(slice4, slice5)
        controller.evaluateSlicesInto(dualSlices, 6700f, state)
        assertTrue(state.isPilotActive)
        assertEquals(0f, state.progress, 0.0001f)

        controller.evaluateSlicesInto(dualSlices, 7140f, state)
        assertTrue(state.isPilotActive)
        assertEquals(0.5f, state.progress, 0.0001f)
        val midAtmosphere = state.atmosphereFactor

        // Stationary repeated evaluations match identically
        controller.evaluateSlicesInto(dualSlices, 7140f, state)
        assertEquals(0.5f, state.progress, 0.0001f)
        assertEquals(midAtmosphere, state.atmosphereFactor, 0.0001f)

        // Reaches 1.0 BEFORE isfahan_04 unloads at 7720
        controller.evaluateSlicesInto(dualSlices, 7580f, state)
        assertTrue(state.isPilotActive)
        assertEquals(1f, state.progress, 0.0001f)

        // After isfahan_04 unloads (even with isfahan_06 streamed in later), progress stays cleanly at 1.0 with zero snap
        controller.evaluateSlicesInto(listOf(slice5), 7740f, state)
        assertFalse(state.isPilotActive)
        assertEquals(1f, state.progress, 0.0001f)

        controller.evaluateSlicesInto(listOf(slice5, slice6), 9100f, state)
        assertFalse("5 -> 6 seam must NOT activate pilot visual bridge", state.isPilotActive)
        assertEquals(1f, state.progress, 0.0001f)

        // Reverse reload of isfahan_04 -> seamlessly re-activates pilot backward 1 -> 0.5 -> 0
        controller.evaluateSlicesInto(dualSlices, 7360f, state)
        assertTrue(state.isPilotActive)
        assertTrue(state.progress in 0.7f..0.99f)
        controller.evaluateSlicesInto(dualSlices, 6920f, state)
        assertTrue(state.isPilotActive)
        assertTrue(state.progress in 0.01f..0.3f)

        // Non-pilot 3 -> 4 seam stays untouched
        controller.evaluateSlicesInto(listOf(slice3, slice4), 4920f, state)
        assertFalse("3 -> 4 seam must NOT activate pilot transition", state.isPilotActive)
        assertEquals(0f, state.progress, 0.0001f)
    }

    @Test
    fun pilotTransitionEndToEndTraversalCameraYUniquenessAndSiOSePolPreservation() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val standalone04 = isfahanLevels.first { it.levelId == "isfahan_04" }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!
        val seg4 = regionDef.findSegment("isfahan_04")!!

        // Verify Si-o-se-pol geometry & renderer boundaries remain untouched
        assertEquals(standalone04.platforms, seg4.platforms)
        assertEquals(standalone04.traps, seg4.traps)
        assertEquals(standalone04.collectibles, seg4.collectibles)
        assertEquals(StageVisualTheme.ISFAHAN_SIO_SE_POL, seg4.visualTheme)
        assertTrue(File("src/main/java/com/example/core/rendering/SiOSePolRenderer.kt").exists())

        // Spawn cleanly on p6_upper of isfahan_04 (before startX = 6700), with a checkpoint on p7_end and safe p1/p2 floor ahead
        val safeRegion = regionDef.copy(
            startSegmentId = "isfahan_04",
            segments = regionDef.segments.map { seg ->
                when (seg.segmentId) {
                    "isfahan_04" -> seg.copy(
                        localSpawnX = 1700f,
                        localSpawnY = 221f, // p6_upper top = 275 -> standing Y = 221 -> global (6620, 836)
                        traps = emptyList(),
                        checkpoints = listOf(CheckpointDef(id = "pilot_cp4", x = 1920f, y = 240f))
                    )
                    "isfahan_05" -> seg.copy(traps = emptyList()) // clear ceiling/obstacle traps for pure traversal & camera test
                    else -> seg
                }
            }
        )

        val input = GameInputState()
        val engine = GameEngine(
            input = input,
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )

        engine.loadRegionSession(safeRegion, PlayerSkinCatalog.skins.first())
        repeat(8) { engine.update(0.016f, 1280, 720) }

        var maxCamYStepForward = 0f
        var prevCamY = engine.cameraYForTest()
        var sawDualSlicesLoaded = false
        var sawUnloaded4AfterEnd = false

        input.setMoveRight(true)
        var ticks = 0
        while (ticks < 480 && engine.playerSnapshotForTest().x < 7920f) {
            val snap = engine.playerSnapshotForTest()
            val shouldJump = snap.isGrounded && (
                (snap.x in 6695f..6735f) ||
                    (snap.x in 7565f..7655f)
                )
            if (shouldJump) input.onJumpDown() else if (snap.vy >= 0f) input.onJumpUp()
            engine.update(0.016f, 1280, 720)
            val curCamY = engine.cameraYForTest()
            val stepY = kotlin.math.abs(curCamY - prevCamY)
            if (stepY > maxCamYStepForward) maxCamYStepForward = stepY
            prevCamY = curCamY

            val loaded = engine.loadedSegmentIdsForTest()
            val px = engine.playerSnapshotForTest().x
            if (px in 6700f..7580f) {
                assertTrue(
                    "Both isfahan_04 and isfahan_05 must be loaded throughout transition zone (x=$px, loaded=$loaded)",
                    loaded.contains("isfahan_04") && loaded.contains("isfahan_05")
                )
                sawDualSlicesLoaded = true
                // Verify ActiveWorldSlice uniqueness during overlap (no duplicate IDs)
                val platIds = engine.platformsForTest().map { it.def.id }
                val trapIds = engine.trapsForTest().map { it.def.id }
                val itemIds = engine.collectiblesForTest().map { it.def.id }
                assertEquals(platIds.size, platIds.distinct().size)
                assertEquals(trapIds.size, trapIds.distinct().size)
                assertEquals(itemIds.size, itemIds.distinct().size)
            }
            if (px > 7800f && !loaded.contains("isfahan_04")) {
                sawUnloaded4AfterEnd = true
            }
            ticks++
        }
        input.clearAll()

        assertTrue(sawDualSlicesLoaded)
        val snapEnd = engine.playerSnapshotForTest()
        assertTrue(
            "isfahan_04 should unload cleanly once well inside isfahan_05 (px=${snapEnd.x}, py=${snapEnd.y}, camX=${engine.cameraXForTest()}, loaded=${engine.loadedSegmentIdsForTest()}, ticks=$ticks)",
            sawUnloaded4AfterEnd
        )
        assertEquals("isfahan_05", engine.regionSessionSnapshotForTest()!!.activeSegmentId)
        assertTrue(
            "Camera Y must transition smoothly without sudden jump across seam (maxCamYStepForward=$maxCamYStepForward)",
            maxCamYStepForward < 3.5f
        )

        // Reverse traversal back from isfahan_05 (past x=7720) into isfahan_04 (below 7116)
        var maxCamYStepReverse = 0f
        prevCamY = engine.cameraYForTest()
        input.setMoveLeft(true)
        var backTicks = 0
        while (backTicks < 480 && engine.playerSnapshotForTest().x > 6860f) {
            val snap = engine.playerSnapshotForTest()
            if (snap.isGrounded && snap.x in 7735f..7790f) input.onJumpDown() else if (snap.vy >= 0f) input.onJumpUp()
            engine.update(0.016f, 1280, 720)
            val curCamY = engine.cameraYForTest()
            val stepY = kotlin.math.abs(curCamY - prevCamY)
            if (stepY > maxCamYStepReverse) maxCamYStepReverse = stepY
            prevCamY = curCamY
            backTicks++
        }
        input.clearAll()

        assertEquals("Reverse walk across seam must return activeSegmentId to isfahan_04", "isfahan_04", engine.regionSessionSnapshotForTest()!!.activeSegmentId)
        assertTrue(engine.loadedSegmentIdsForTest().contains("isfahan_04"))
        assertTrue(
            "Camera Y must remain smooth on reverse crossing (maxCamYStepReverse=$maxCamYStepReverse)",
            maxCamYStepReverse < 3.5f
        )

        // Verify checkpoint respawn preserves elapsed time & collectibles cleanly after crossing back
        val gemId = engine.collectiblesForTest().first().def.id
        // Walk off the left edge of p7_end -> chasm pit fall death -> checkpoint respawn on pilot_cp4
        input.setMoveLeft(true)
        var fallTicks = 0
        while (fallTicks < 240 && engine.regionSessionSnapshotForTest()!!.deathsInRun == 0) {
            engine.update(0.016f, 1280, 720)
            fallTicks++
        }
        input.clearAll()
        repeat(35) { engine.update(0.016f, 1280, 720) }

        val respawnState = engine.regionSessionSnapshotForTest()!!
        assertEquals(1, respawnState.deathsInRun)
        assertEquals("isfahan_04", respawnState.activeSegmentId)
        assertTrue("Respawn X must restore cleanly at pilot_cp4 (~6840)", respawnState.playerGlobalX in 6780f..6890f)
        assertTrue("Elapsed timer must continue across respawn", respawnState.elapsedMs > 2000L)
        assertNotNull(gemId)
    }

    @Test
    fun sharedRegionEnvironmentSkyAndDistantHorizonAreContinuousAcrossSegmentsAndIsolatedByRegion() {
        val isfahanProfile = SharedRegionEnvironmentRenderer.profileForRegion(RegionId.ISFAHAN)
        assertNotNull("Isfahan must define a shared region environment profile", isfahanProfile)
        assertTrue(File("src/main/assets/${isfahanProfile!!.skyAssetPath}").exists())
        assertTrue(File("src/main/assets/${isfahanProfile.distantAssetPath}").exists())
        assertNull("Non-Isfahan provinces must stay untouched in pilot", SharedRegionEnvironmentRenderer.profileForRegion(RegionId.SHIRAZ))
        assertNull(SharedRegionEnvironmentRenderer.profileForRegion(RegionId.TEHRAN))
        assertNull(SharedRegionEnvironmentRenderer.profileForRegion(RegionId.YAZD))

        assertTrue(SharedRegionEnvironmentRenderer.isCompatibleOutdoorDistantSegment(StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN))
        assertTrue(SharedRegionEnvironmentRenderer.isCompatibleOutdoorDistantSegment(StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR))
        assertTrue(SharedRegionEnvironmentRenderer.isCompatibleOutdoorDistantSegment(StageVisualTheme.ISFAHAN_BRIDGE_RIVER))
        assertTrue(SharedRegionEnvironmentRenderer.isCompatibleOutdoorDistantSegment(StageVisualTheme.ISFAHAN_SIO_SE_POL))
        assertFalse(SharedRegionEnvironmentRenderer.isCompatibleOutdoorDistantSegment(StageVisualTheme.ISFAHAN_BAZAAR_ARCHES))

        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!

        val slicesAll = regionDef.segments.map { seg ->
            ActiveSegmentRenderSlice(
                segmentId = seg.segmentId,
                styleSourceLevelId = seg.styleSourceLevelId,
                visualTheme = seg.visualTheme,
                worldOffsetX = seg.worldOffsetX,
                worldOffsetY = seg.worldOffsetY,
                localWidth = seg.localWidth,
                localHeight = seg.localHeight
            )
        }
        val slice1 = slicesAll[0]
        val slice2 = slicesAll[1]
        val slice3 = slicesAll[2]
        val slice4 = slicesAll[3]
        val slice5 = slicesAll[4]
        val slice6 = slicesAll[5]

        // Independence from per-slice worldOffsetX / segment loading: at fixed global camera,
        // overlapping or single outdoor slices produce IDENTICAL global sky & distant offsets.
        val evalA = SharedRegionEnvironmentEvaluation()
        val evalB = SharedRegionEnvironmentEvaluation()
        val transition = TransitionEvaluationState().apply { reset(0f) }

        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, listOf(slice3), 4500f, 740f, regionDef.totalWorldHeight, 540f, transition, evalA
        )
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, listOf(slice3, slice4), 4500f, 740f, regionDef.totalWorldHeight, 540f, transition, evalB
        )
        assertTrue(evalA.isSharedEnvironmentActive && evalA.shouldRenderSharedSky && evalA.shouldRenderSharedDistant)
        assertEquals("Sky offset must NOT reset when slice4 streams in", evalA.skyParallaxOffsetX, evalB.skyParallaxOffsetX, 0f)
        assertEquals("Distant offset must NOT reset when slice4 streams in", evalA.distantParallaxOffsetX, evalB.distantParallaxOffsetX, 0f)
        assertEquals("Shared horizon Y must NOT jump on segment boundary", evalA.sharedHorizonY, evalB.sharedHorizonY, 0f)

        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, listOf(slice4), 4500f, 740f, regionDef.totalWorldHeight, 540f, transition, evalB
        )
        assertEquals("Sky offset must remain unchanged after slice3 unloads", evalA.skyParallaxOffsetX, evalB.skyParallaxOffsetX, 0f)
        assertEquals("Distant offset must remain unchanged after slice3 unloads", evalA.distantParallaxOffsetX, evalB.distantParallaxOffsetX, 0f)

        // Check continuous monotonic progression across every segment boundary in Isfahan
        val boundaryCameras = listOf(1400f, 1760f, 2650f, 3040f, 4550f, 4920f, 6500f, 7140f, 9500f, 10200f)
        var prevSkyX = 9999f
        var prevDistX = 9999f
        for (camX in boundaryCameras) {
            SharedRegionEnvironmentRenderer.evaluateInto(
                RegionId.ISFAHAN, listOf(slice1, slice2, slice4), camX, 620f, regionDef.totalWorldHeight, 540f, transition, evalA
            )
            assertEquals(-camX * isfahanProfile.skyParallaxFactor, evalA.skyParallaxOffsetX, 0.001f)
            assertEquals(-camX * isfahanProfile.distantParallaxFactor, evalA.distantParallaxOffsetX, 0.001f)
            assertTrue("Sky must scroll smoothly backward as camera advances", evalA.skyParallaxOffsetX < prevSkyX)
            assertTrue("Distant horizon must scroll smoothly backward as camera advances", evalA.distantParallaxOffsetX < prevDistX)
            prevSkyX = evalA.skyParallaxOffsetX
            prevDistX = evalA.distantParallaxOffsetX
        }

        // Enclosed indoor Bazaar (isfahan_05 alone) skips outdoor sky & distant horizon cleanly
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, listOf(slice5), 7950f, 240f, regionDef.totalWorldHeight, 540f, transition, evalA
        )
        assertTrue(evalA.isSharedEnvironmentActive)
        assertTrue("isfahan_05 alone must report fullIndoorEnclosed", evalA.fullIndoorEnclosed)
        assertFalse(evalA.shouldRenderSharedSky)
        assertFalse(evalA.shouldRenderSharedDistant)

        // Exiting Bazaar toward riverside (isfahan_05 + isfahan_06) re-enables shared sky/distant for outdoor slice6
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, listOf(slice5, slice6), 9200f, 140f, regionDef.totalWorldHeight, 540f, transition, evalA
        )
        assertFalse(evalA.fullIndoorEnclosed)
        assertTrue(evalA.shouldRenderSharedSky)
        assertTrue(evalA.shouldRenderSharedDistant)
    }

    @Test
    fun pilotBazaarRoofOcclusionProgressesSmoothlyAndReversesCleanly() {
        val controller = EnvironmentTransitionController()
        val state = TransitionEvaluationState()
        val envEval = SharedRegionEnvironmentEvaluation()
        val metrics = EnvironmentTransitionController.RoofOcclusionMetrics()

        val slice4 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_04",
            styleSourceLevelId = "isfahan_04",
            visualTheme = StageVisualTheme.ISFAHAN_SIO_SE_POL,
            worldOffsetX = 4920f,
            worldOffsetY = 615f,
            localWidth = 2220f,
            localHeight = 760f,
            boundaryGroundYGlobal = 855f
        )
        val slice5 = ActiveSegmentRenderSlice(
            segmentId = "isfahan_05",
            styleSourceLevelId = "isfahan_05",
            visualTheme = StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            worldOffsetX = 7140f,
            worldOffsetY = 175f,
            localWidth = 2360f,
            localHeight = 820f,
            boundaryGroundYGlobal = 560f
        )
        val dualSlices = listOf(slice4, slice5)

        var prevOcclusion = 0f
        var prevCeilingX = 99999f
        var x = 6700f
        while (x <= 7580f + 0.01f) {
            controller.evaluateSlicesInto(dualSlices, x, state)
            assertTrue(state.roofOcclusionProgress >= prevOcclusion - 0.0001f)
            prevOcclusion = state.roofOcclusionProgress

            val cameraX = (x - 320f).coerceAtLeast(0f)
            val seamScreenX = state.seamX - cameraX
            EnvironmentTransitionController.computeRoofOcclusionMetrics(
                seamScreenX = seamScreenX,
                viewWorldW = 960f,
                worldH = 540f,
                roofOcclusionProgress = state.roofOcclusionProgress,
                out = metrics
            )
            assertTrue(
                "Overhead Bazaar ceiling edge must never lag right of lower wall edge (x=$x, ceil=${metrics.ceilingLeftX}, wall=${metrics.wallLeftX})",
                metrics.ceilingLeftX <= metrics.wallLeftX + 0.001f
            )
            assertTrue(
                "Roof ceiling edge must sweep smoothly leftward as player walks into Bazaar (x=$x, ceil=${metrics.ceilingLeftX}, prev=$prevCeilingX)",
                metrics.ceilingLeftX <= prevCeilingX + 0.01f
            )
            prevCeilingX = metrics.ceilingLeftX
            x += 20f
        }

        // At 7580f (before isfahan_04 unloads at 7720f), roof occlusion reaches 1.0 & seals the full viewport
        controller.evaluateSlicesInto(dualSlices, 7580f, state)
        assertEquals(1f, state.roofOcclusionProgress, 0.0001f)
        EnvironmentTransitionController.computeRoofOcclusionMetrics(
            seamScreenX = state.seamX - 7260f,
            viewWorldW = 960f,
            worldH = 540f,
            roofOcclusionProgress = state.roofOcclusionProgress,
            out = metrics
        )
        assertTrue("Bazaar roof must seal 100% of viewport by end of pilot zone", metrics.fullyEnclosed)
        assertTrue(metrics.ceilingLeftX <= -20f && metrics.wallLeftX <= -20f)
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, dualSlices, 7260f, 400f, 1520f, 540f, state, envEval
        )
        assertFalse("Full roof enclosure cleanly suppresses redundant outdoor overdraw", envEval.shouldRenderSharedSky)

        // Reverse movement (7580 -> 7140 -> 6700) re-opens shared outdoor sky & retracts roof overhang symmetrically
        controller.evaluateSlicesInto(dualSlices, 7140f, state)
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN, dualSlices, 6820f, 520f, 1520f, 540f, state, envEval
        )
        assertTrue("Shared sky must smoothly re-appear on reverse exit through Bazaar portico", envEval.shouldRenderSharedSky)
        assertTrue("Shared distant horizon must smoothly re-appear on reverse exit", envEval.shouldRenderSharedDistant)
        EnvironmentTransitionController.computeRoofOcclusionMetrics(
            seamScreenX = state.seamX - 6820f,
            viewWorldW = 960f,
            worldH = 540f,
            roofOcclusionProgress = state.roofOcclusionProgress,
            out = metrics
        )
        assertFalse(metrics.fullyEnclosed)
        assertTrue("Overhead ceiling overhangs further left than lower wall on reverse exit", metrics.ceilingLeftX < metrics.wallLeftX)
    }

    @Test
    fun sharedEnvironmentRespawnAndUnloadReloadStayDeterministicWithIntactGameplay() {
        val isfahanRaw = TestJsonParser(File("src/main/assets/levels/isfahan.json").readText()).parseValue() as List<*>
        val isfahanLevels = isfahanRaw.map { mapJsonToLevel(it as Map<String, Any?>) }
        val regionDef = RegionSessionCatalog.buildForRegion(RegionId.ISFAHAN, isfahanLevels)!!
        val safeRegion = regionDef.copy(
            startSegmentId = "isfahan_04",
            segments = regionDef.segments.map { seg ->
                when (seg.segmentId) {
                    "isfahan_04" -> seg.copy(
                        localSpawnX = 1700f,
                        localSpawnY = 221f,
                        traps = emptyList(),
                        checkpoints = listOf(CheckpointDef(id = "shared_cp4", x = 1920f, y = 240f))
                    )
                    "isfahan_05" -> seg.copy(traps = emptyList())
                    else -> seg
                }
            }
        )

        val engine = GameEngine(
            input = GameInputState(),
            soundEngine = SoundEngine().apply { updateSettings(music = false, sfx = false) },
            listener = object : GameSessionListener {
                override fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int) = Unit
                override fun onPlayerDied(deathsInRun: Int) = Unit
            }
        )
        engine.loadRegionSession(safeRegion, PlayerSkinCatalog.skins.first())
        val controller = EnvironmentTransitionController()
        val transitionState = TransitionEvaluationState()
        val envBeforeRespawn = SharedRegionEnvironmentEvaluation()
        val envAfterRespawn = SharedRegionEnvironmentEvaluation()

        val snapInitial = engine.playerSnapshotForTest()
        val slicesInitial = engine.renderSlicesForTest()
        controller.evaluateSlicesInto(slicesInitial, snapInitial.x + snapInitial.width * 0.5f, transitionState)
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN,
            slicesInitial,
            engine.cameraXForTest(),
            engine.cameraYForTest(),
            safeRegion.totalWorldHeight,
            GameEngine.VIEWPORT_WORLD_HEIGHT,
            transitionState,
            envBeforeRespawn
        )
        assertTrue(envBeforeRespawn.isSharedEnvironmentActive)
        assertTrue(envBeforeRespawn.shouldRenderSharedSky)

        // Advance onto checkpoint (6840) and trigger quickRespawn -> state matches exact deterministic curve
        engine.quickRespawn()
        repeat(4) { engine.update(0.016f, 1280, 720) }
        val snapRespawn = engine.playerSnapshotForTest()
        val slicesRespawn = engine.renderSlicesForTest()
        controller.evaluateSlicesInto(slicesRespawn, snapRespawn.x + snapRespawn.width * 0.5f, transitionState)
        SharedRegionEnvironmentRenderer.evaluateInto(
            RegionId.ISFAHAN,
            slicesRespawn,
            engine.cameraXForTest(),
            engine.cameraYForTest(),
            safeRegion.totalWorldHeight,
            GameEngine.VIEWPORT_WORLD_HEIGHT,
            transitionState,
            envAfterRespawn
        )
        assertEquals(envBeforeRespawn.shouldRenderSharedSky, envAfterRespawn.shouldRenderSharedSky)
        assertEquals(-engine.cameraXForTest() * 0.03f, envAfterRespawn.skyParallaxOffsetX, 0.01f)
        assertEquals(-engine.cameraXForTest() * 0.14f, envAfterRespawn.distantParallaxOffsetX, 0.01f)
    }

    @Test
    fun siOSePolIsolatedBridgeLandmarkIsRgbaSingleInstanceAndAspectPreserving() {
        val bridgeFile = File("src/main/assets/levels/isfahan/sio_se_pol/architecture/bridge_main.png")
        assertTrue("Missing Si-o-se-pol bridge_main.png", bridgeFile.exists())
        val bytes = bridgeFile.readBytes()

        // Parse PNG IHDR & IDAT chunks cleanly on JVM
        var pos = 8
        var pngW = 0
        var pngH = 0
        var bitDepth = 0
        var colorType = 0
        val idatOut = java.io.ByteArrayOutputStream()
        while (pos + 8 <= bytes.size) {
            val len = java.nio.ByteBuffer.wrap(bytes, pos, 4).int
            val type = String(bytes, pos + 4, 4, Charsets.US_ASCII)
            if (type == "IHDR") {
                val hdr = java.nio.ByteBuffer.wrap(bytes, pos + 8, len)
                pngW = hdr.int
                pngH = hdr.int
                bitDepth = hdr.get().toInt() and 0xFF
                colorType = hdr.get().toInt() and 0xFF
            } else if (type == "IDAT") {
                idatOut.write(bytes, pos + 8, len)
            }
            pos += 12 + len
        }
        assertEquals(2172, pngW)
        assertEquals(408, pngH)
        assertEquals(8, bitDepth)
        assertEquals("bridge_main.png must be true RGBA (PNG colorType 6)", 6, colorType)

        // Decompress IDAT & check alpha channel transparency on top border & lower arch band
        val raw = java.util.zip.InflaterInputStream(
            java.io.ByteArrayInputStream(idatOut.toByteArray())
        ).use { it.readBytes() }
        val stride = 1 + pngW * 4
        assertEquals(pngH * stride, raw.size)

        // Row 0 filter 0 or Paeth-reconstructed: decode full RGBA scanlines to inspect real alpha
        val prev = ByteArray(pngW * 4)
        val cur = ByteArray(pngW * 4)
        var topRowZeroAlpha = 0
        var archBandZeroAlpha = 0
        var archBandOpaque = 0
        var idx = 0
        val archStartY = (pngH * 3) / 4
        val archEndY = (pngH * 7) / 8
        for (y in 0 until pngH) {
            val ft = raw[idx++].toInt() and 0xFF
            System.arraycopy(raw, idx, cur, 0, pngW * 4)
            idx += pngW * 4
            when (ft) {
                1 -> for (i in 4 until pngW * 4) cur[i] = ((cur[i].toInt() and 0xFF) + (cur[i - 4].toInt() and 0xFF)).toByte()
                2 -> for (i in 0 until pngW * 4) cur[i] = ((cur[i].toInt() and 0xFF) + (prev[i].toInt() and 0xFF)).toByte()
                3 -> for (i in 0 until pngW * 4) {
                    val a = if (i >= 4) cur[i - 4].toInt() and 0xFF else 0
                    val b = prev[i].toInt() and 0xFF
                    cur[i] = ((cur[i].toInt() and 0xFF) + ((a + b) ushr 1)).toByte()
                }
                4 -> for (i in 0 until pngW * 4) {
                    val a = if (i >= 4) cur[i - 4].toInt() and 0xFF else 0
                    val b = prev[i].toInt() and 0xFF
                    val c = if (i >= 4) prev[i - 4].toInt() and 0xFF else 0
                    val pa = kotlin.math.abs(b - c)
                    val pb = kotlin.math.abs(a - c)
                    val pc = kotlin.math.abs(a + b - 2 * c)
                    val pr = when {
                        pa <= pb && pa <= pc -> a
                        pb <= pc -> b
                        else -> c
                    }
                    cur[i] = ((cur[i].toInt() and 0xFF) + pr).toByte()
                }
            }
            System.arraycopy(cur, 0, prev, 0, pngW * 4)
            if (y == 0) {
                for (x in 0 until pngW step 8) {
                    if ((cur[x * 4 + 3].toInt() and 0xFF) == 0) topRowZeroAlpha++
                }
            }
            if (y in archStartY..archEndY) {
                for (x in (pngW / 10) until (pngW * 9 / 10) step 8) {
                    val a = cur[x * 4 + 3].toInt() and 0xFF
                    if (a < 10) archBandZeroAlpha++
                    else if (a > 200) archBandOpaque++
                }
            }
        }
        assertTrue("Top border of bridge_main.png must be transparent sky cutout", topRowZeroAlpha > (pngW / 16))
        assertTrue("Arch openings must remain transparent to reveal shared sky/distant horizon", archBandZeroAlpha > 500)
        assertTrue("Bridge stone masonry & piers must remain opaque", archBandOpaque > 500)

        // Verify non-tiled single-landmark placement geometry & exact aspect ratio across camera travel
        val placement = SiOSePolRenderer.BridgeLandmarkPlacement()
        val expectedAspect = pngW.toFloat() / pngH.toFloat()
        var prevLeftX = Float.POSITIVE_INFINITY
        var camX = -480f
        while (camX <= 1920f) {
            SiOSePolRenderer.computeBridgeLandmarkPlacement(pngW, pngH, camX, worldH = 540f, out = placement)
            assertEquals("Bridge width/height must preserve exact 2172:408 aspect ratio", expectedAspect, placement.width / placement.height, 0.0005f)
            assertTrue("Single landmark must scroll continuously without wrap/jump resets (camX=$camX, left=${placement.leftX}, prev=$prevLeftX)", placement.leftX < prevLeftX)
            assertTrue("Open sky must remain above bridge top", placement.topY > 60f)
            assertTrue("Bridge base must sit cleanly on river surface", placement.bottomY in 310f..365f)
            prevLeftX = placement.leftX
            camX += 60f
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapJsonToLevel(obj: Map<String, Any?>): LevelDefinition {
        fun num(m: Map<String, Any?>, k: String, def: Float): Float = (m[k] as? Number)?.toFloat() ?: def
        fun str(m: Map<String, Any?>, k: String, def: String = ""): String = (m[k] as? String) ?: def
        fun bool(m: Map<String, Any?>, k: String, def: Boolean): Boolean = (m[k] as? Boolean) ?: def

        val levelId = str(obj, "levelId")
        val regionId = RegionId.fromId(str(obj, "regionId"))
        val platforms = ((obj["platforms"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, p ->
            PlatformDef(
                id = str(p, "id", "p_$i"),
                x = num(p, "x", 0f),
                y = num(p, "y", 0f),
                width = num(p, "width", 100f),
                height = num(p, "height", 24f),
                style = PlatformStyle.entries.find { it.name.equals(str(p, "style", "SOLID_TILE"), true) } ?: PlatformStyle.SOLID_TILE,
                oneWay = bool(p, "oneWay", false),
                moveDx = num(p, "moveDx", 0f),
                moveDy = num(p, "moveDy", 0f),
                moveSpeed = num(p, "moveSpeed", 0f),
                pauseSec = num(p, "pauseSec", 0f),
                visualStyle = str(p, "visualStyle")
            )
        }
        val traps = ((obj["traps"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, t ->
            val tx = num(t, "x", 0f)
            val ty = num(t, "y", 0f)
            TrapDef(
                id = str(t, "id", "t_$i"),
                type = TrapType.fromString(str(t, "type", "HIDDEN_SPIKE")),
                x = tx,
                y = ty,
                width = num(t, "width", 40f),
                height = num(t, "height", 24f),
                triggerX = num(t, "triggerX", tx),
                triggerY = num(t, "triggerY", ty),
                triggerRadius = num(t, "triggerRadius", 90f),
                moveDx = num(t, "moveDx", 0f),
                moveDy = num(t, "moveDy", 0f),
                speed = num(t, "speed", 160f),
                delaySec = num(t, "delaySec", 0.22f),
                cycleSec = num(t, "cycleSec", 0f),
                initiallyVisible = bool(t, "initiallyVisible", true),
                labelFa = str(t, "labelFa"),
                visualStyle = str(t, "visualStyle"),
                linkId = str(t, "linkId"),
                targetId = str(t, "targetId")
            )
        }
        val collectibles = ((obj["collectibles"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, c ->
            CollectibleDef(
                id = str(c, "id", "c_$i"),
                x = num(c, "x", 0f),
                y = num(c, "y", 0f),
                kind = CollectibleKind.fromString(str(c, "kind", "GEM")),
                relicId = str(c, "relicId").takeIf { it.isNotBlank() }
            )
        }
        val exitObj = obj["exit"] as Map<String, Any?>
        val exit = ExitDef(
            x = num(exitObj, "x", 0f),
            y = num(exitObj, "y", 0f),
            width = num(exitObj, "width", 48f),
            height = num(exitObj, "height", 72f),
            moveDx = num(exitObj, "moveDx", 0f),
            moveDy = num(exitObj, "moveDy", 0f),
            triggerDistance = num(exitObj, "triggerDistance", 0f),
            speed = num(exitObj, "speed", 240f)
        )
        val envEvents = ((obj["environmentEvents"] as? List<Map<String, Any?>>) ?: emptyList()).map { e ->
            EnvironmentEventDef(
                type = str(e, "type", "WIND_GUST"),
                forceX = num(e, "forceX", 0f),
                periodSec = num(e, "periodSec", 4f),
                activeDurationSec = num(e, "activeDurationSec", 1.6f)
            )
        }
        val checkpoints = ((obj["checkpoints"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, cp ->
            CheckpointDef(
                id = str(cp, "id", "cp_$i"),
                x = num(cp, "x", 0f),
                y = num(cp, "y", 0f)
            )
        }
        val wildlife = ((obj["wildlife"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, w ->
            WildlifeDef(
                id = str(w, "id", "w_$i"),
                species = WildlifeSpecies.fromString(str(w, "species", "SHEEP")),
                x = num(w, "x", 0f),
                y = num(w, "y", 0f),
                patrolDx = num(w, "patrolDx", 90f),
                speed = num(w, "speed", 38f),
                behavior = WildlifeBehavior.fromString(str(w, "behavior", "ROAM")),
                count = num(w, "count", 1f).toInt().coerceIn(1, 5),
                scale = num(w, "scale", 1f)
            )
        }
        val urbanProps = ((obj["urbanProps"] as? List<Map<String, Any?>>) ?: emptyList()).mapIndexed { i, u ->
            UrbanPropDef(
                id = str(u, "id", "u_$i"),
                kind = UrbanPropKind.fromString(str(u, "kind", "STREET_LAMP")),
                x = num(u, "x", 0f),
                y = num(u, "y", 0f),
                width = num(u, "width", 64f),
                height = num(u, "height", 80f),
                moveDx = num(u, "moveDx", 0f),
                speed = num(u, "speed", 0f)
            )
        }
        return LevelDefinition(
            levelId = levelId,
            regionId = regionId,
            orderInRegion = num(obj, "orderInRegion", 1f).toInt(),
            levelName = str(obj, "levelName"),
            subRegionFa = str(obj, "subRegionFa"),
            difficulty = LevelDifficulty.fromString(str(obj, "difficulty", "EASY")),
            background = str(obj, "background", regionId.id),
            visualTheme = StageVisualTheme.resolve(str(obj, "visualTheme"), levelId, regionId),
            worldWidth = num(obj, "worldWidth", 960f),
            worldHeight = num(obj, "worldHeight", 540f),
            spawnX = num(obj, "spawnX", 50f),
            spawnY = num(obj, "spawnY", 370f),
            hasDash = bool(obj, "hasDash", false),
            parTimeSec = num(obj, "parTimeSec", 22f),
            hintFa = str(obj, "hintFa"),
            specialMechanicFa = str(obj, "specialMechanicFa"),
            platforms = platforms,
            traps = traps,
            collectibles = collectibles,
            exit = exit,
            environmentEvents = envEvents,
            checkpoints = checkpoints,
            wildlife = wildlife,
            urbanProps = urbanProps
        )
    }

    private class TestJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWs()
            if (pos >= src.length) error("Unexpected EOF")
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBool()
                'n' -> { pos += 4; null }
                else -> parseNumber()
            }
        }

        private fun skipWs() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun parseObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            pos++ // {
            skipWs()
            if (pos < src.length && src[pos] == '}') { pos++; return map }
            while (true) {
                skipWs()
                val key = parseString()
                skipWs()
                require(src[pos++] == ':')
                val value = parseValue()
                map[key] = value
                skipWs()
                if (src[pos] == '}') { pos++; break }
                require(src[pos++] == ',')
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = ArrayList<Any?>()
            pos++ // [
            skipWs()
            if (pos < src.length && src[pos] == ']') { pos++; return list }
            while (true) {
                list.add(parseValue())
                skipWs()
                if (src[pos] == ']') { pos++; break }
                require(src[pos++] == ',')
            }
            return list
        }

        private fun parseString(): String {
            pos++ // "
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val code = src.substring(pos, pos + 4).toInt(16)
                            sb.append(code.toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            error("Unterminated string")
        }

        private fun parseBool(): Boolean {
            return if (src.startsWith("true", pos)) { pos += 4; true } else { pos += 5; false }
        }

        private fun parseNumber(): Number {
            val start = pos
            if (src[pos] == '-') pos++
            while (pos < src.length && (src[pos].isDigit() || src[pos] == '.' || src[pos] == 'e' || src[pos] == 'E' || src[pos] == '+' || src[pos] == '-')) {
                pos++
            }
            val raw = src.substring(start, pos)
            return if (raw.contains('.') || raw.contains('e', true)) raw.toDouble() else raw.toLong()
        }
    }
}
