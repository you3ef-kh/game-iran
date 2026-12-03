package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkinCatalog
import com.example.ui.components.ArashLivePreview
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.StatBadge
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    gender: CharacterGender = CharacterGender.BOY,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(450))
        delay(950)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(DeepLapisLight, MidnightBlue)
                )
            )
            .clickable { onFinished() }
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DeepLapis,
                border = BorderStroke(2.dp, SaffronGold),
                modifier = Modifier.size(110.dp)
            ) {
                ArashLivePreview(
                    skin = PlayerSkinCatalog.skins.first(),
                    animState = PlayerAnimState.VICTORY,
                    gender = gender,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = SaffronGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = TurquoiseLight
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    progressMap: Map<String, LevelProgressEntity>,
    totalLevelsCount: Int,
    validLevelIds: Set<String> = emptySet(),
    onContinueClick: () -> Unit,
    onChallengeClick: () -> Unit,
    onMapClick: () -> Unit,
    onRegionsClick: () -> Unit,
    onCustomizationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val completedCount = progressMap.values.count {
        it.completed &&
            !SpouseDayChallenge.isChallengeLevel(it.levelId) &&
            (validLevelIds.isEmpty() || validLevelIds.contains(it.levelId))
    }
    val equippedSkin = PlayerSkinCatalog.getById(profile.selectedSkinId)
    val currentGender = CharacterGender.fromId(profile.selectedGender)
    val challengeCompleted = SpouseDayChallenge.isCompleted(profile.unlockedRelicsCsv)

    Box(modifier = Modifier.fillMaxSize()) {
        // Generated hero artwork background
        Image(
            painter = painterResource(id = R.drawable.img_hero_menu),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MidnightBlue.copy(alpha = 0.92f),
                            DeepLapis.copy(alpha = 0.78f),
                            MidnightBlue.copy(alpha = 0.62f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with title & stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayMedium,
                        color = SaffronGold
                    )
                    Text(
                        text = "پلتفرمر غافلگیرکننده در شهرهای ایران",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandCream.copy(alpha = 0.88f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadge(
                        label = "مراحل",
                        value = "$completedCount/$totalLevelsCount",
                        icon = Icons.Default.EmojiEvents,
                        tint = EmeraldGarden
                    )
                    StatBadge(
                        label = "فیروزه",
                        value = "${profile.totalGems}",
                        icon = Icons.Default.Diamond,
                        tint = TurquoiseLight
                    )
                }
            }

            // Center landscape split: Primary Action Buttons + Animated Arash Showcase
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Action menu column
                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryGameButton(
                            text = stringResource(R.string.menu_continue),
                            icon = Icons.Default.PlayArrow,
                            onClick = onContinueClick,
                            containerColor = SaffronGold,
                            contentColor = MidnightBlue,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_continue_button"
                        )
                        if (SpouseDayChallenge.IS_ENABLED) {
                            PrimaryGameButton(
                                text = if (challengeCompleted) {
                                    "${SpouseDayChallenge.TITLE_FA} ✓"
                                } else {
                                    SpouseDayChallenge.TITLE_FA
                                },
                                icon = Icons.Default.Favorite,
                                onClick = onChallengeClick,
                                containerColor = Color(0xFFB5385A),
                                contentColor = Color.White,
                                modifier = Modifier.weight(1.1f),
                                testTag = "menu_spouse_challenge_button"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryGameButton(
                            text = stringResource(R.string.menu_play_map),
                            icon = Icons.Default.Map,
                            onClick = onMapClick,
                            containerColor = TurquoisePrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_map_button"
                        )
                        PrimaryGameButton(
                            text = stringResource(R.string.menu_regions),
                            icon = Icons.Default.Explore,
                            onClick = onRegionsClick,
                            containerColor = TerracottaAccent,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_regions_button"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuSecondaryTile(
                            text = stringResource(R.string.menu_character),
                            icon = Icons.Default.Checkroom,
                            onClick = onCustomizationClick,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_character_button"
                        )
                        MenuSecondaryTile(
                            text = stringResource(R.string.menu_settings),
                            icon = Icons.Default.Settings,
                            onClick = onSettingsClick,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_settings_button"
                        )
                        MenuSecondaryTile(
                            text = stringResource(R.string.menu_help),
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            onClick = onHelpClick,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_help_button"
                        )
                        MenuSecondaryTile(
                            text = stringResource(R.string.menu_about),
                            icon = Icons.Default.Info,
                            onClick = onAboutClick,
                            modifier = Modifier.weight(1f),
                            testTag = "menu_about_button"
                        )
                    }
                }

                // Live animated character showcase card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepLapis.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, TurquoisePrimary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight()
                        .clickable(onClick = onCustomizationClick)
                        .testTag("menu_arash_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = equippedSkin.nameFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = SaffronGold
                        )
                        ArashLivePreview(
                            skin = equippedSkin,
                            animState = PlayerAnimState.RUNNING,
                            gender = currentGender,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 6.dp)
                        )
                        Text(
                            text = "امتیاز کل: ${profile.totalScore}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SandCream
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuSecondaryTile(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepLapis.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.45f)),
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = text, tint = TurquoiseLight, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = SandCream,
                maxLines = 1
            )
        }
    }
}
