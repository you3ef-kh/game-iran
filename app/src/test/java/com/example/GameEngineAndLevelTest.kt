package com.example

import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.game.EnginePhase
import com.example.core.game.GameEngine
import com.example.core.game.GameSessionListener
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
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
import com.example.features.obstacles.PlatformRuntime
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.traps.TrapRuntime
import com.example.ui.components.IranVectorMapData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameEngineAndLevelTest {

    @Test
    fun all44JsonLevelsAnd7ProvincesPlusBehbahanAreValidAndProperlyStructured() {
        val assetDir = File("src/main/assets/levels")
        val expectedCounts = mapOf(
            "isfahan.json" to 7,
            "yazd.json" to 7,
            "shiraz.json" to 7,
            "gilan.json" to 5,
            "khuzestan.json" to 9,
            "kerman.json" to 5,
            "hormozgan.json" to 4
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
        assertEquals(44, total)
        assertEquals(44, uniqueIds.size)

        // All 7 provinces active; Behbahan MUST NOT be a separate RegionId
        assertEquals(7, RegionCatalog.regions.size)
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
    fun playerSkinCatalogHasAll13IranianRegionalAndBehbahanOutfits() {
        assertEquals(13, PlayerSkinCatalog.skins.size)
        val regionLabels = PlayerSkinCatalog.skins.map { it.regionNameFa }
        assertTrue(
            regionLabels.containsAll(
                listOf("اصفهان", "یزد", "شیراز", "خوزستان", "بهبهان (خوزستان)", "گیلان", "کرمان", "هرمزگان")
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
    fun iranVectorMapAndUniqueStageThemesMatchAll7ActiveProvinces() {
        val transform = IranVectorMapData.computeTransform(900f, 600f)
        assertTrue(transform.width > 0f && transform.height > 0f)
        assertTrue(transform.left >= 0f && transform.top >= 0f)

        assertEquals(7, IranVectorMapData.provincePolygons.size)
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
    fun spouseDayChallengeIsPlayableExtendedSpikeFreeAndRefersOnlyToSpouse() {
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
}
