package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regions.RegionId
import com.example.ui.components.ArashLivePreview
import com.example.ui.components.GlassPanel
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.TopBarHeader
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary

@Composable
fun SpouseChallengeScreen(
    profile: PlayerProfileEntity,
    challengeProgress: LevelProgressEntity?,
    onStartChallenge: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val completed = SpouseDayChallenge.isCompleted(profile.unlockedRelicsCsv)
    val gender = CharacterGender.fromId(profile.selectedGender)
    val previewSkin = PlayerSkinCatalog.resolveEffectiveSkin(
        selectedSkinId = profile.selectedSkinId,
        regionId = RegionId.SHIRAZ,
        autoRegionalOutfit = profile.autoRegionalOutfit
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightBlue, Color(0xFF2B193D), DeepLapis)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = SpouseDayChallenge.TITLE_FA,
            subtitle = SpouseDayChallenge.SUBTITLE_FA,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Live Hero Showcase in Festive Garden Mood
            GlassPanel(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                borderColor = SaffronGold.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFFF758F),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ویژه روز همسر",
                            style = MaterialTheme.typography.titleMedium,
                            color = SaffronGold
                        )
                    }

                    ArashLivePreview(
                        skin = previewSkin,
                        animState = if (completed) PlayerAnimState.VICTORY else PlayerAnimState.RUNNING,
                        gender = gender,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (completed) EmeraldGarden.copy(alpha = 0.22f) else MidnightBlue.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.dp,
                            if (completed) EmeraldGarden else SaffronGold.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.Diamond,
                                contentDescription = null,
                                tint = if (completed) EmeraldGarden else TurquoiseLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (completed) {
                                    "تکمیل شده • هدیه دریافت شد"
                                } else {
                                    "پاداش: ${SpouseDayChallenge.REWARD_GEMS} فیروزه هدیه"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (completed) EmeraldGarden else SandCream
                            )
                        }
                    }
                }
            }

            // Right: Challenge Details & Start Button
            GlassPanel(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
                borderColor = Color(0xFFFF758F).copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFF758F).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFFFF758F).copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = SpouseDayChallenge.BADGE_FA,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFB3C1),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = SpouseDayChallenge.challengeLevel.levelName,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SaffronGold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = SpouseDayChallenge.DESCRIPTION_FA,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SandCream
                        )

                        if (challengeProgress != null && challengeProgress.completed) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("بهترین رکورد:", style = MaterialTheme.typography.labelLarge, color = TurquoiseLight)
                                repeat(3) { idx ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (idx < challengeProgress.stars) SaffronGold else MutedSlate.copy(alpha = 0.3f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (challengeProgress.bestTimeMs > 0L) {
                                    Text(
                                        text = "${String.format("%.1f", challengeProgress.bestTimeMs / 1000f)} ثانیه",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SandCream
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryGameButton(
                        text = if (completed) "تکرار چالش ویژه روز همسر" else "شروع چالش روز همسر",
                        icon = Icons.Default.PlayArrow,
                        onClick = onStartChallenge,
                        containerColor = if (completed) TurquoisePrimary else TerracottaAccent,
                        contentColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        testTag = "start_spouse_challenge_button"
                    )
                }
            }
        }
    }
}
