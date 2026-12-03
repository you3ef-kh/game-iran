package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelProgressEntity
import com.example.features.levels.LevelDefinition
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.ui.components.RegionBannerArt
import com.example.ui.components.StageThumbnailArt
import com.example.ui.components.TopBarHeader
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
fun RegionSelectionScreen(
    allLevels: List<LevelDefinition>,
    progressMap: Map<String, LevelProgressEntity>,
    onSelectRegion: (RegionId) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "انتخاب استان و منطقه",
            subtitle = "۱۲ استان ایران: از اصفهان تا تهران، البرز، خراسان، کهگیلویه و لرستان",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            items(RegionCatalog.regions, key = { it.id.id }) { region ->
                val regionLevels = allLevels.filter { it.regionId == region.id }
                val unlocked = region.isPlayableInMvp && (regionLevels.any { progressMap[it.levelId]?.unlocked == true } || (region.order <= 7 && regionLevels.isNotEmpty()))
                val completed = regionLevels.count { progressMap[it.levelId]?.completed == true }

                RegionCard(
                    region = region,
                    unlocked = unlocked,
                    completedCount = completed,
                    totalCount = regionLevels.size,
                    onClick = {
                        if (unlocked) onSelectRegion(region.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun RegionCard(
    region: RegionInfo,
    unlocked: Boolean,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val accent = Color(region.palette.badgeColorHex)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = DeepLapisLight,
        border = BorderStroke(2.dp, if (unlocked) accent else MutedSlate.copy(alpha = 0.35f)),
        modifier = Modifier
            .width(285.dp)
            .fillMaxHeight()
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("region_card_${region.id.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(Color(region.palette.skyTopColor))
            ) {
                if (region.bannerRes != null) {
                    Image(
                        painter = painterResource(id = region.bannerRes),
                        contentDescription = region.titleFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RegionBannerArt(
                        region = region,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, DeepLapisLight.copy(alpha = 0.92f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightBlue.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = when {
                            !region.isPlayableInMvp -> "به‌زودی"
                            unlocked -> "استان ${region.order}"
                            else -> "قفل"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unlocked) SaffronGold else MutedSlate,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "قفل",
                        tint = SandCream.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(34.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = region.titleFa,
                        style = MaterialTheme.typography.headlineLarge,
                        color = SandCream
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = region.subtitleFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = region.mechanicsFa.take(3).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = TurquoiseLight,
                        maxLines = 2
                    )
                }

                if (region.isPlayableInMvp && totalCount > 0) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completedCount از $totalCount مرحله",
                                style = MaterialTheme.typography.labelLarge,
                                color = SandCream
                            )
                            Text(
                                text = "${(completedCount * 100 / totalCount)}٪",
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronGold
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / totalCount.toFloat() },
                            color = accent,
                            trackColor = MidnightBlue,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                } else {
                    Text(
                        text = "در فصل‌های بعدی اضافه می‌شود",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
fun LevelSelectionScreen(
    region: RegionInfo,
    levels: List<LevelDefinition>,
    progressMap: Map<String, LevelProgressEntity>,
    arjanRingFound: Boolean = false,
    hasRegionAdventure: Boolean = false,
    onStartRegionAdventure: () -> Unit = {},
    onSelectLevel: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val coreLevels = levels.filter { it.subRegionFa.isBlank() }
    val subRegionGroups = levels.filter { it.subRegionFa.isNotBlank() }.groupBy { it.subRegionFa }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "مراحل ${region.titleFa}",
            subtitle = region.landmarksFa.joinToString(" • "),
            onBack = onBack
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 235.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (hasRegionAdventure) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "region_adventure_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SaffronGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, SaffronGold.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onStartRegionAdventure)
                            .testTag("region_session_launch_${region.id.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سفر پیوسته ${region.titleFa} (نمونه آزمایشی)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SaffronGold
                                )
                                Text(
                                    text = "شروع از میدان نقش جهان با عبور پیوسته به گذرگاه بعدی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SandCream
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldGarden
                            ) {
                                Text(
                                    text = "شروع سفر",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MidnightBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (subRegionGroups.isNotEmpty() && coreLevels.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "header_core") {
                    SectionBanner(
                        title = "مناطق و سازه‌های آبی ${region.titleFa}",
                        badgeText = "${coreLevels.size} مرحله"
                    )
                }
            }

            items(coreLevels, key = { it.levelId }) { lvl ->
                LevelCardItem(
                    lvl = lvl,
                    region = region,
                    prog = progressMap[lvl.levelId],
                    onSelectLevel = onSelectLevel
                )
            }

            subRegionGroups.forEach { (subTitle, groupLevels) ->
                item(span = { GridItemSpan(maxLineSpan) }, key = "header_$subTitle") {
                    SectionBanner(
                        title = subTitle,
                        badgeText = if (arjanRingFound) "حلقه طلایی ارجان یافت شد" else "راز حلقه ارجان + ${groupLevels.size} مرحله",
                        highlight = true
                    )
                }
                items(groupLevels, key = { it.levelId }) { lvl ->
                    LevelCardItem(
                        lvl = lvl,
                        region = region,
                        prog = progressMap[lvl.levelId],
                        onSelectLevel = onSelectLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionBanner(
    title: String,
    badgeText: String,
    highlight: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) SaffronGold.copy(alpha = 0.14f) else DeepLapisLight.copy(alpha = 0.75f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlight) SaffronGold.copy(alpha = 0.7f) else TurquoisePrimary.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (highlight) SaffronGold else SandCream
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MidnightBlue.copy(alpha = 0.85f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlight) SaffronGold else TurquoiseLight,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LevelCardItem(
    lvl: LevelDefinition,
    region: RegionInfo,
    prog: LevelProgressEntity?,
    onSelectLevel: (String) -> Unit
) {
    val isUnlocked = prog?.unlocked == true || (lvl.orderInRegion == 1 && region.order <= 7)
    val isCompleted = prog?.completed == true

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isUnlocked) DeepLapisLight else DeepLapis.copy(alpha = 0.7f),
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                isCompleted -> EmeraldGarden
                isUnlocked -> TurquoisePrimary
                else -> MutedSlate.copy(alpha = 0.3f)
            }
        ),
        modifier = Modifier
            .height(148.dp)
            .clickable(enabled = isUnlocked) { onSelectLevel(lvl.levelId) }
            .testTag("level_card_${lvl.levelId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Miniature Stage Visual Thumbnail
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                StageThumbnailArt(
                    theme = lvl.visualTheme,
                    palette = region.palette,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(MidnightBlue.copy(alpha = 0.72f))
                        .padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "مرحله ${lvl.orderInRegion}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandCream
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(lvl.difficulty.colorHex).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = lvl.difficulty.titleFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(lvl.difficulty.colorHex),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (!isUnlocked) {
                        Icon(Icons.Default.Lock, contentDescription = "قفل", tint = MutedSlate, modifier = Modifier.size(18.dp))
                    } else if (isCompleted) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "تکمیل", tint = EmeraldGarden, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = "شروع", tint = SaffronGold, modifier = Modifier.size(20.dp))
                    }
                }

                Column {
                    Text(
                        text = lvl.levelName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isUnlocked) SandCream else MutedSlate,
                        maxLines = 1
                    )
                    Text(
                        text = lvl.specialMechanicFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = TurquoiseLight.copy(alpha = 0.88f),
                        maxLines = 2
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        val stars = prog?.stars ?: 0
                        repeat(3) { idx ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (idx < stars) SaffronGold else MutedSlate.copy(alpha = 0.3f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    if (prog != null && prog.bestTimeMs > 0L) {
                        Text(
                            text = "${String.format("%.1f", prog.bestTimeMs / 1000f)}ث",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandCream
                        )
                    } else if (prog != null && prog.deaths > 0) {
                        Text(
                            text = "${prog.deaths} شکست",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonTrap
                        )
                    }
                }
            }
        }
    }
}
