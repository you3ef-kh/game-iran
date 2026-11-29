package com.example

import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.game.EnginePhase
import com.example.core.game.GameEngine
import com.example.core.game.GameSessionListener
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
import com.example.features.levels.CheckpointDef
import com.example.features.levels.CollectibleDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionId
import com.example.features.traps.TrapRuntime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameEngineAndLevelTest {

    @Test
    fun all21JsonLevelsHaveValidStructureDifficultyAndDistinctVisualThemes() {
        val assetDir = File("src/main/assets/levels")
        val files = listOf("isfahan.json", "yazd.json", "shiraz.json")
        var total = 0
        val levelIdRegex = Regex("\"levelId\"\\s*:\\s*\"([^\"]+)\"")
        val levelNameRegex = Regex("\"levelName\"\\s*:\\s*\"([^\"]+)\"")
        val difficultyRegex = Regex("\"difficulty\"\\s*:\\s*\"([^\"]+)\"")
        val themeRegex = Regex("\"visualTheme\"\\s*:\\s*\"([^\"]+)\"")
        val allowedDifficulties = setOf("EASY", "MEDIUM", "NORMAL", "HARD")
        val allThemes = mutableSetOf<String>()

        for (fileName in files) {
            val file = File(assetDir, fileName)
            assertTrue("Missing level file: ${file.absolutePath}", file.exists())
            val text = file.readText()
            val ids = levelIdRegex.findAll(text).map { it.groupValues[1] }.toList()
            val names = levelNameRegex.findAll(text).map { it.groupValues[1] }.toList()
            val diffs = difficultyRegex.findAll(text).map { it.groupValues[1] }.toList()
            val themes = themeRegex.findAll(text).map { it.groupValues[1] }.toList()

            assertEquals(7, ids.size)
            assertEquals(7, names.size)
            assertEquals(7, diffs.size)
            assertEquals("Every stage in $fileName must define its visualTheme", 7, themes.size)
            assertTrue(diffs.all { allowedDifficulties.contains(it.uppercase()) })
            assertEquals("First level of $fileName should be EASY", "EASY", diffs.first().uppercase())
            allThemes.addAll(themes)
            total += ids.size
        }
        assertEquals(21, total)
        assertTrue(
            "Shiraz distinct landmark themes must all be represented",
            allThemes.containsAll(
                listOf(
                    "SHIRAZ_BAGH_ERAM",
                    "SHIRAZ_DARVAZEH_QURAN",
                    "SHIRAZ_TAKHT_E_JAMSHID",
                    "SHIRAZ_HAFEZIEH"
                )
            )
        )
        assertEquals(StageVisualTheme.SHIRAZ_DARVAZEH_QURAN, StageVisualTheme.resolve(null, "shiraz_03", RegionId.SHIRAZ))
        assertEquals(StageVisualTheme.SHIRAZ_HAFEZIEH, StageVisualTheme.resolve(null, "shiraz_05", RegionId.SHIRAZ))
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
    fun playerSkinCatalogHasAllNineIranianRegionalOutfits() {
        assertEquals(9, PlayerSkinCatalog.skins.size)
        val regionLabels = PlayerSkinCatalog.skins.map { it.regionNameFa }
        assertTrue(regionLabels.containsAll(listOf("اصفهان", "یزد", "شیراز", "خوزستان", "گیلان", "مازندران", "آذربایجان", "هرمزگان")))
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
}
