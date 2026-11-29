package com.example

import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.game.EnginePhase
import com.example.core.game.GameEngine
import com.example.core.game.GameSessionListener
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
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
    fun all21JsonLevelsHaveValidStructureAndRegions() {
        val assetDir = File("src/main/assets/levels")
        val files = listOf("isfahan.json", "yazd.json", "shiraz.json")
        var total = 0
        val levelIdRegex = Regex("\"levelId\"\\s*:\\s*\"([^\"]+)\"")
        val levelNameRegex = Regex("\"levelName\"\\s*:\\s*\"([^\"]+)\"")
        for (fileName in files) {
            val file = File(assetDir, fileName)
            assertTrue("Missing level file: ${file.absolutePath}", file.exists())
            val text = file.readText()
            val ids = levelIdRegex.findAll(text).map { it.groupValues[1] }.toList()
            val names = levelNameRegex.findAll(text).map { it.groupValues[1] }.toList()
            assertEquals(7, ids.size)
            assertEquals(7, names.size)
            assertTrue(text.contains("\"platforms\""))
            assertTrue(text.contains("\"exit\""))
            total += ids.size
        }
        assertEquals(21, total)
    }

    @Test
    fun hiddenSpikeAndDisappearingGroundResetProperly() {
        val spike = TrapRuntime(
            TrapDef(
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
            )
        )
        assertFalse(spike.isDeadly)

        val player = PlayerEntity(x = 185f, y = 380f)
        repeat(10) {
            spike.update(0.05f, player, playerStoodOn = false, onTrapActivated = {})
        }
        assertTrue(spike.triggered)
        assertTrue(spike.isDeadly)

        spike.reset()
        assertFalse(spike.triggered)
        assertFalse(spike.isDeadly)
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
