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
    fun all21JsonLevelsHaveValidStructureAndDifficultyTiers() {
        val assetDir = File("src/main/assets/levels")
        val files = listOf("isfahan.json", "yazd.json", "shiraz.json")
        var total = 0
        val levelIdRegex = Regex("\"levelId\"\\s*:\\s*\"([^\"]+)\"")
        val levelNameRegex = Regex("\"levelName\"\\s*:\\s*\"([^\"]+)\"")
        val difficultyRegex = Regex("\"difficulty\"\\s*:\\s*\"([^\"]+)\"")
        val allowedDifficulties = setOf("EASY", "MEDIUM", "NORMAL", "HARD")

        for (fileName in files) {
            val file = File(assetDir, fileName)
            assertTrue("Missing level file: ${file.absolutePath}", file.exists())
            val text = file.readText()
            val ids = levelIdRegex.findAll(text).map { it.groupValues[1] }.toList()
            val names = levelNameRegex.findAll(text).map { it.groupValues[1] }.toList()
            val diffs = difficultyRegex.findAll(text).map { it.groupValues[1] }.toList()
            assertEquals(7, ids.size)
            assertEquals(7, names.size)
            assertEquals(7, diffs.size)
            assertTrue(diffs.all { allowedDifficulties.contains(it.uppercase()) })
            assertEquals("First level of $fileName should be EASY", "EASY", diffs.first().uppercase())
            assertTrue(text.contains("\"platforms\""))
            assertTrue(text.contains("\"exit\""))
            total += ids.size
        }
        assertEquals(21, total)
    }

    @Test
    fun hiddenSpikeTelegraphsFairlyBeforeBecomingDeadlyAndResetsCleanly() {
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

        val player = PlayerEntity(x = 185f, y = 380f)
        // Step 1: Enter trigger -> telegraph starts, NOT deadly yet during Easy 0.28s window
        spike.update(0.10f, player, playerStoodOn = false, onTrapActivated = {})
        assertTrue(spike.triggered)
        assertTrue(spike.telegraphProgress > 0f)
        assertFalse("Spike must not be deadly during telegraph reaction window", spike.isDeadly)

        // Step 2: Advance past delaySec + snap -> deadly
        repeat(10) {
            spike.update(0.05f, player, playerStoodOn = false, onTrapActivated = {})
        }
        assertTrue(spike.isDeadly)

        spike.reset()
        assertFalse(spike.triggered)
        assertFalse(spike.isDeadly)
        assertEquals(0f, spike.telegraphProgress, 0.001f)
    }

    @Test
    fun physicsSupportsCoyoteTimeJumpBufferAndSmoothQuickTap() {
        val physics = PhysicsSystem()
        val input = GameInputState()

        // 1. Coyote Time: player walks off ledge, grounded becomes false, jump still triggers within 0.14s
        val coyotePlayer = PlayerEntity(x = 100f, y = 300f, isGrounded = true)
        physics.stepPreCollision(coyotePlayer, input, 0.016f, allowDash = false, windForceX = 0f)
        coyotePlayer.isGrounded = false
        physics.stepPreCollision(coyotePlayer, input, 0.05f, allowDash = false, windForceX = 0f)
        input.onJumpDown()
        val coyoteEvent = physics.stepPreCollision(coyotePlayer, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue("Jump should succeed during Coyote Time window", coyoteEvent.jumped)
        assertEquals(PhysicsSystem.JUMP_FORCE, coyotePlayer.vy, 35f)

        // 2. Quick-tap jump release applies smooth gravity rather than halving velocity
        input.onJumpUp()
        val prevVy = coyotePlayer.vy
        physics.stepPreCollision(coyotePlayer, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue("Quick tap should remain strongly upward initially", coyotePlayer.vy < prevVy * 0.75f)

        // 3. Jump Buffer: pressing jump slightly before touching ground triggers on landing
        val bufferPlayer = PlayerEntity(x = 100f, y = 250f, isGrounded = false, coyoteTimer = 0f)
        input.onJumpDown()
        val midAirEvent = physics.stepPreCollision(bufferPlayer, input, 0.016f, allowDash = false, windForceX = 0f)
        assertFalse(midAirEvent.jumped)
        bufferPlayer.isGrounded = true
        val landedEvent = physics.stepPreCollision(bufferPlayer, input, 0.016f, allowDash = false, windForceX = 0f)
        assertTrue("Buffered jump should execute on touchdown", landedEvent.jumped)
    }

    @Test
    fun hybridCheckpointAndRetryChancesRespawnAndResetProperly() {
        val testLevel = LevelDefinition(
            levelId = "cp_test",
            regionId = RegionId.ISFAHAN,
            orderInRegion = 1,
            levelName = "تست چک‌پوینت",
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
        assertEquals(2, engine.hudState.value.maxChances)
        assertEquals(2, engine.hudState.value.remainingChances)
        assertFalse(engine.hudState.value.checkpointActivated)

        // Walk right past gem c1 (120) and checkpoint cp1 (250) into the pit (360..460)
        input.setMoveRight(true)
        var reachedCheckpoint = false
        var diedOnce = false
        for (step in 0 until 240) {
            engine.update(0.016f, 1280, 720)
            if (engine.hudState.value.checkpointActivated) reachedCheckpoint = true
            if (engine.hudState.value.deathsInRun == 1 && engine.hudState.value.phase == EnginePhase.PLAYING) {
                diedOnce = true
                break
            }
        }
        assertTrue("Checkpoint should activate along the path", reachedCheckpoint)
        assertTrue("Player should die in pit and respawn at checkpoint", diedOnce)
        assertEquals(1, engine.hudState.value.remainingChances)
        assertEquals("Collected gem before checkpoint should be preserved", 1, engine.hudState.value.gemsCollected)

        // Continue walking into pit until out of chances -> full restart to start of SAME level
        for (step in 0 until 500) {
            engine.update(0.016f, 1280, 720)
            if (!engine.hudState.value.checkpointActivated && engine.hudState.value.deathsInRun >= 3) break
        }
        assertFalse("After exhausting chances, checkpoint clears back to level start", engine.hudState.value.checkpointActivated)
        assertEquals(2, engine.hudState.value.remainingChances)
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
        val collision = CollisionSystem()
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
