package com.example.ui.screens

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.game.EnginePhase
import com.example.core.game.GameEngine
import com.example.core.game.GameSurfaceView
import com.example.core.game.HudSnapshot
import com.example.core.input.GameInputState
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.levels.LevelDefinition
import com.example.features.regionsession.RegionSessionState
import com.example.ui.CompletionSummary
import com.example.ui.components.GlassPanel
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.SpouseChallengeCelebrationOverlay
import com.example.ui.theme.CrimsonTrap
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary

@Composable
fun GameplayScreen(
    level: LevelDefinition,
    engine: GameEngine,
    input: GameInputState,
    hud: HudSnapshot,
    regionSession: RegionSessionState? = null,
    hapticsEnabled: Boolean,
    controlScale: Float = 1.0f,
    completionSummary: CompletionSummary?,
    showGameOverModal: Boolean,
    revealedHint: String?,
    onPauseToggle: (Boolean) -> Unit,
    onRestartLevel: () -> Unit,
    onDismissGameOver: () -> Unit,
    onRequestHint: () -> Unit,
    onNextLevel: (String) -> Unit,
    onExitToLevels: () -> Unit,
    onExitToMap: () -> Unit,
    onExitToMenu: () -> Unit
) {
    BackHandler {
        if (hud.phase == EnginePhase.PAUSED) {
            onPauseToggle(false)
        } else {
            onPauseToggle(true)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var surfaceRef by remember { mutableStateOf<GameSurfaceView?>(null) }

    DisposableEffect(hud.phase) {
        if (hud.phase != EnginePhase.PLAYING) {
            input.clearAll()
        }
        onDispose { }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    input.clearAll()
                    engine.setPaused(true)
                    surfaceRef?.pauseLoop()
                }
                Lifecycle.Event.ON_RESUME -> {
                    surfaceRef?.resumeLoop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            input.clearAll()
            lifecycleOwner.lifecycle.removeObserver(observer)
            surfaceRef?.pauseLoop()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlue)
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                val isDown = native.action == KeyEvent.ACTION_DOWN
                val isUp = native.action == KeyEvent.ACTION_UP
                when (native.keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                        if (isDown) input.setMoveLeft(true) else if (isUp) input.setMoveLeft(false)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                        if (isDown) input.setMoveRight(true) else if (isUp) input.setMoveRight(false)
                        true
                    }
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> {
                        if (isDown) input.onJumpDown() else if (isUp) input.onJumpUp()
                        true
                    }
                    KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_K -> {
                        if (isDown) input.onDashPress()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Native SurfaceView 60 FPS Canvas (kept stable across Region Session segments; recreated cleanly per standalone levelId)
        val surfaceKey = regionSession?.sessionId ?: level.levelId
        key(surfaceKey) {
            AndroidView(
                factory = { ctx ->
                    GameSurfaceView(ctx, engine).also { surfaceRef = it }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top HUD Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightBlue.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = when {
                            regionSession != null ->
                                "بخش ${regionSession.activeSegmentIndex}/${regionSession.totalSegments}: ${regionSession.activeSegmentTitleFa}"
                            SpouseDayChallenge.isChallengeLevel(level.levelId) ->
                                SpouseDayChallenge.TITLE_FA
                            else ->
                                "${level.orderInRegion}. ${level.levelName}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = SandCream,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                HudPill(
                    icon = Icons.Default.Timer,
                    text = "${String.format("%.1f", hud.elapsedMs / 1000f)}ث",
                    tint = TurquoiseLight
                )
                HudPill(
                    icon = Icons.Default.HeartBroken,
                    text = "${hud.deathsInRun}",
                    tint = CrimsonTrap
                )
                HudPill(
                    icon = Icons.Default.Diamond,
                    text = "${hud.gemsCollected}/${hud.totalGems}",
                    tint = SaffronGold
                )
                if (hud.checkpointActivated) {
                    HudPill(
                        icon = Icons.Default.Star,
                        text = "فرصت: ${hud.remainingChances}",
                        tint = EmeraldGarden
                    )
                }
                if (hud.windActive || hud.waterCurrentActive || hud.sandstormActive) {
                    val envLabel = hud.envEventLabelFa.ifEmpty { "باد شدید!" }
                    val envTint = if (hud.waterCurrentActive) TurquoiseLight else SaffronGold
                    HudPill(
                        icon = Icons.Default.Air,
                        text = envLabel,
                        tint = envTint
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudIconButton(
                    icon = Icons.Default.Lightbulb,
                    contentDescription = "راهنمای مرحله",
                    tint = SaffronGold,
                    onClick = onRequestHint,
                    testTag = "hud_hint_button"
                )
                HudIconButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = "شروع مجدد",
                    tint = TurquoiseLight,
                    onClick = onRestartLevel,
                    testTag = "hud_restart_button"
                )
                HudIconButton(
                    icon = Icons.Default.Pause,
                    contentDescription = "توقف",
                    tint = SandCream,
                    onClick = { onPauseToggle(true) },
                    testTag = "hud_pause_button"
                )
            }
        }

        // Optional Revealed Hint Toast
        if (!revealedHint.isNullOrEmpty() && hud.phase == EnginePhase.PLAYING) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepLapis.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, SaffronGold),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 56.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(
                    text = "راهنما: $revealedHint",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SaffronGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Ergonomic Multi-Touch Landscape Controls (LTR layout for directional muscle memory)
        if (hud.phase == EnginePhase.PLAYING) {
            val scaleClamped = controlScale.coerceIn(0.85f, 1.30f)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Unified slideable Left / Right directional pad with fresh-touch respawn guard
                    DirectionalPadControl(
                        scale = scaleClamped,
                        hapticsEnabled = hapticsEnabled,
                        respawnEpoch = hud.respawnEpoch,
                        onDirectionChange = { left, right ->
                            input.setMoveDirection(left, right)
                        }
                    )

                    // Right thumb: Dash + Jump with expanded invisible hit boxes
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (level.hasDash) {
                            HoldActionButton(
                                icon = Icons.Default.Bolt,
                                contentDescription = "شتاب سریع",
                                hapticsEnabled = hapticsEnabled,
                                respawnEpoch = hud.respawnEpoch,
                                visualSizeDp = (64 * scaleClamped).toInt(),
                                touchPaddingDp = 12,
                                accentColor = if (hud.dashReadyFraction >= 1f) SaffronGold else MutedSlate,
                                onDown = { input.onDashPress() },
                                onUp = {},
                                testTag = "ctrl_dash"
                            )
                        }
                        HoldActionButton(
                            icon = Icons.Default.VerticalAlignTop,
                            contentDescription = "پرش",
                            hapticsEnabled = hapticsEnabled,
                            respawnEpoch = hud.respawnEpoch,
                            visualSizeDp = (78 * scaleClamped).toInt(),
                            touchPaddingDp = 14,
                            accentColor = if (hud.airBoostReady) TurquoisePrimary else SaffronGold,
                            onDown = { input.onJumpDown() },
                            onUp = { input.onJumpUp() },
                            testTag = "ctrl_jump"
                        )
                    }
                }
            }
        }

        // Pause Menu Dialog
        if (hud.phase == EnginePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightBlue.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(modifier = Modifier.width(360.dp)) {
                    Text(
                        text = "بازی متوقف شد",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SaffronGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${level.levelName} (${level.difficulty.titleFa})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandCream
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryGameButton(
                        text = "ادامه بازی",
                        onClick = { onPauseToggle(false) },
                        containerColor = EmeraldGarden,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pause_resume_button"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PrimaryGameButton(
                        text = "شروع مجدد",
                        onClick = onRestartLevel,
                        containerColor = TurquoisePrimary,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pause_restart_button"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryGameButton(
                            text = "فهرست مراحل",
                            onClick = onExitToLevels,
                            containerColor = DeepLapisLight,
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryGameButton(
                            text = "منوی اصلی",
                            onClick = onExitToMenu,
                            containerColor = DeepLapisLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Game Over / Trial-and-Error Helper Modal
        if (showGameOverModal && completionSummary == null && hud.phase != EnginePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightBlue.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(
                    modifier = Modifier.width(380.dp),
                    borderColor = CrimsonTrap
                ) {
                    Text(
                        text = "ای وای! غافلگیر شدی",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CrimsonTrap
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تا اینجا ${hud.deathsInRun} بار در این مرحله شکست خوردی. ناامید نشو، الگوها را یاد بگیر!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandCream
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryGameButton(
                        text = "تلاش دوباره",
                        icon = Icons.Default.Refresh,
                        onClick = onDismissGameOver,
                        containerColor = TurquoisePrimary,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "gameover_retry_button"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PrimaryGameButton(
                        text = "دریافت راهنمایی (تبلیغ تشویقی)",
                        icon = Icons.Default.Lightbulb,
                        onClick = {
                            onRequestHint()
                            onDismissGameOver()
                        },
                        containerColor = SaffronGold,
                        contentColor = MidnightBlue,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Level Completed Overlay — Dedicated 3-Stage Flower & Postcard Sequence for Spouse's Day Challenge
        if (completionSummary != null) {
            if (completionSummary.isChallenge) {
                SpouseChallengeCelebrationOverlay(
                    summary = completionSummary,
                    onExitToMap = onExitToMap,
                    onRestartLevel = onRestartLevel
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightBlue.copy(alpha = 0.82f))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                GlassPanel(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 72.dp)
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                    borderColor = SaffronGold
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                completionSummary.isChallenge -> "تبریک! چالش روز همسر تکمیل شد"
                                completionSummary.isRegionSession -> "آفرین! سفر پیوسته استان تکمیل شد"
                                else -> "آفرین! مرحله تکمیل شد"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = SaffronGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (completionSummary.challengeRewardGranted) {
                                "${level.levelName} • +${SpouseDayChallenge.REWARD_GEMS} فیروزه هدیه روز همسر!"
                            } else {
                                level.levelName
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (completionSummary.challengeRewardGranted) EmeraldGarden else TurquoiseLight
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (idx < completionSummary.stars) SaffronGold else MutedSlate.copy(alpha = 0.3f),
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            VictoryStatPill("زمان", "${String.format("%.1f", completionSummary.elapsedMs / 1000f)} ث")
                            VictoryStatPill("شکست", "${completionSummary.deathsInRun}")
                            VictoryStatPill("فیروزه", "${completionSummary.gemsCollected}/${completionSummary.totalGems}")
                        }
                    }
                }

                // Bottom-thumb dock — easily reachable in one-handed or two-handed landscape hold
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (completionSummary.hasNextLevel && completionSummary.nextLevelId != null) {
                        PrimaryGameButton(
                            text = "مرحله بعد",
                            onClick = { onNextLevel(completionSummary.nextLevelId) },
                            containerColor = EmeraldGarden,
                            contentColor = MidnightBlue,
                            modifier = Modifier
                                .weight(1.45f)
                                .height(56.dp),
                            testTag = "victory_next_button"
                        )
                    }
                    PrimaryGameButton(
                        text = "بازگشت به نقشه",
                        onClick = onExitToMap,
                        containerColor = if (completionSummary.hasNextLevel) TurquoisePrimary else EmeraldGarden,
                        contentColor = if (completionSummary.hasNextLevel) Color.White else MidnightBlue,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(54.dp),
                        testTag = "victory_map_button"
                    )
                    PrimaryGameButton(
                        text = "تکرار",
                        icon = Icons.Default.Refresh,
                        onClick = onRestartLevel,
                        containerColor = DeepLapisLight,
                        contentColor = SandCream,
                        modifier = Modifier
                            .weight(0.95f)
                            .height(54.dp),
                        testTag = "victory_retry_button"
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun VictoryStatPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MidnightBlue.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.35f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TurquoiseLight)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = SandCream)
        }
    }
}

@Composable
private fun HudPill(icon: ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MidnightBlue.copy(alpha = 0.80f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = SandCream)
        }
    }
}

@Composable
private fun HudIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = MidnightBlue.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.55f)),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun DirectionalPadControl(
    scale: Float,
    hapticsEnabled: Boolean,
    respawnEpoch: Int,
    onDirectionChange: (left: Boolean, right: Boolean) -> Unit
) {
    var leftActive by remember(respawnEpoch) { mutableStateOf(false) }
    var rightActive by remember(respawnEpoch) { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val btnSizeDp = (72 * scale).toInt()
    val gapDp = (16 * scale).toInt()

    // Generous outer touch container; tracks ONLY fresh pointer downs after respawnEpoch
    Box(
        modifier = Modifier
            .padding(4.dp)
            .pointerInput(hapticsEnabled, respawnEpoch) {
                val trackedPointers = mutableSetOf<PointerId>()
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        var nextLeft = false
                        var nextRight = false
                        val margin = 28f
                        for (change in event.changes) {
                            val inBounds = change.position.x in -margin..(w + margin) &&
                                change.position.y in -margin..(h + margin)
                            if (change.changedToDown() && inBounds) {
                                trackedPointers.add(change.id)
                            }
                            if (!change.pressed) {
                                trackedPointers.remove(change.id)
                            } else if (trackedPointers.contains(change.id)) {
                                if (inBounds) {
                                    if (change.position.x < w * 0.5f) {
                                        nextLeft = true
                                    } else {
                                        nextRight = true
                                    }
                                    change.consume()
                                }
                            }
                        }
                        if (nextLeft != leftActive || nextRight != rightActive) {
                            if ((nextLeft || nextRight) && hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            leftActive = nextLeft
                            rightActive = nextRight
                            onDirectionChange(nextLeft, nextRight)
                        }
                    }
                }
            }
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(gapDp.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            VisualPadButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "حرکت به چپ",
                pressed = leftActive,
                visualSizeDp = btnSizeDp,
                accentColor = TurquoisePrimary,
                testTag = "ctrl_left"
            )
            VisualPadButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "حرکت به راست",
                pressed = rightActive,
                visualSizeDp = btnSizeDp,
                accentColor = TurquoisePrimary,
                testTag = "ctrl_right"
            )
        }
    }
}

@Composable
private fun VisualPadButton(
    icon: ImageVector,
    contentDescription: String,
    pressed: Boolean,
    visualSizeDp: Int,
    accentColor: Color,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (pressed) accentColor.copy(alpha = 0.88f) else DeepLapis.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (pressed) 3.dp else 2.dp,
            color = if (pressed) SandCream else accentColor.copy(alpha = 0.95f)
        ),
        shadowElevation = if (pressed) 2.dp else 6.dp,
        modifier = Modifier
            .size(visualSizeDp.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (pressed) MidnightBlue else SandCream,
                modifier = Modifier.size((visualSizeDp * 0.54f).dp)
            )
        }
    }
}

@Composable
private fun HoldActionButton(
    icon: ImageVector,
    contentDescription: String,
    hapticsEnabled: Boolean,
    respawnEpoch: Int,
    visualSizeDp: Int = 72,
    touchPaddingDp: Int = 14,
    accentColor: Color = TurquoisePrimary,
    onDown: () -> Unit,
    onUp: () -> Unit,
    testTag: String
) {
    var pressed by remember(respawnEpoch) { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    // Larger invisible touch hitbox + fresh-touch requirement across respawns
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(2.dp)
            .size((visualSizeDp + touchPaddingDp * 2).dp)
            .testTag(testTag)
            .pointerInput(hapticsEnabled, respawnEpoch) {
                val trackedPointers = mutableSetOf<PointerId>()
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val margin = 24f
                        var anyTrackedInside = false
                        for (c in event.changes) {
                            val inBounds = c.position.x in -margin..(w + margin) &&
                                c.position.y in -margin..(h + margin)
                            if (c.changedToDown() && inBounds) {
                                trackedPointers.add(c.id)
                            }
                            if (!c.pressed) {
                                trackedPointers.remove(c.id)
                            } else if (trackedPointers.contains(c.id) && inBounds) {
                                anyTrackedInside = true
                                c.consume()
                            }
                        }
                        if (anyTrackedInside != pressed) {
                            pressed = anyTrackedInside
                            if (anyTrackedInside) {
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onDown()
                            } else {
                                onUp()
                            }
                        }
                    }
                }
            }
    ) {
        VisualPadButton(
            icon = icon,
            contentDescription = contentDescription,
            pressed = pressed,
            visualSizeDp = visualSizeDp,
            accentColor = accentColor,
            testTag = "${testTag}_visual"
        )
    }
}
