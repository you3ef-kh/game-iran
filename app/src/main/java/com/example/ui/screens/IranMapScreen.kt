package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelProgressEntity
import com.example.features.levels.LevelDefinition
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.ui.components.GlassPanel
import com.example.ui.components.IranVectorMapData
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.TopBarHeader
import com.example.ui.components.drawIranVectorMap
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import kotlin.math.roundToInt

@Composable
fun IranMapScreen(
    allLevels: List<LevelDefinition>,
    progressMap: Map<String, LevelProgressEntity>,
    onSelectRegion: (RegionId) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedRegion by remember { mutableStateOf(RegionCatalog.regions.first()) }
    val regions = RegionCatalog.regions

    val validIds = remember(allLevels) { allLevels.map { it.levelId }.toSet() }
    val totalPlayable = allLevels.size
    val totalDone = progressMap.values.count { it.completed && validIds.contains(it.levelId) }
    val unlockedRegionsSet = remember(allLevels, progressMap) {
        regions.filter { region ->
            val rLevels = allLevels.filter { it.regionId == region.id }
            region.isPlayableInMvp && rLevels.any { progressMap[it.levelId]?.unlocked == true }
        }.map { it.id }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "نقشه ایرانگرد",
            subtitle = "پیشرفت کلی: $totalDone از $totalPlayable مرحله تکمیل شده",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Geographically Accurate Interactive Vector Map of Iran (7 Active Provinces Only)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(DeepLapisLight, MidnightBlue)
                        )
                    )
            ) {
                val mapWidthPx = constraints.maxWidth.toFloat()
                val mapHeightPx = constraints.maxHeight.toFloat()
                val transform = remember(mapWidthPx, mapHeightPx) {
                    IranVectorMapData.computeTransform(mapWidthPx, mapHeightPx)
                }
                val density = LocalDensity.current
                val pinHalfWidthPx = with(density) { 35.dp.toPx() }
                val pinCircleRadiusPx = with(density) { 16.dp.toPx() }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(regions, transform) {
                            detectTapGestures { tapOffset ->
                                IranVectorMapData.findTappedProvince(
                                    tapOffset = tapOffset,
                                    transform = transform,
                                    regions = regions
                                )?.let { tapped ->
                                    selectedRegion = tapped
                                }
                            }
                        }
                ) {
                    drawIranVectorMap(
                        transform = transform,
                        regions = regions,
                        selectedRegionId = selectedRegion.id,
                        unlockedRegionIds = unlockedRegionsSet
                    )
                }

                // Sea & Strait geographic labels
                val caspianLabelPt = transform.toScreen(0.37f, 0.08f)
                Text(
                    text = "دریای خزر",
                    style = MaterialTheme.typography.labelSmall,
                    color = TurquoiseLight.copy(alpha = 0.85f),
                    modifier = Modifier.offset {
                        IntOffset(
                            (caspianLabelPt.x - with(density) { 26.dp.toPx() }).roundToInt(),
                            (caspianLabelPt.y - with(density) { 8.dp.toPx() }).roundToInt()
                        )
                    }
                )

                val gulfLabelPt = transform.toScreen(0.42f, 0.91f)
                Text(
                    text = "خلیج فارس و تنگه هرمز",
                    style = MaterialTheme.typography.labelSmall,
                    color = TurquoiseLight.copy(alpha = 0.88f),
                    modifier = Modifier.offset {
                        IntOffset(
                            (gulfLabelPt.x - with(density) { 54.dp.toPx() }).roundToInt(),
                            (gulfLabelPt.y - with(density) { 8.dp.toPx() }).roundToInt()
                        )
                    }
                )

                // Interactive regional pin nodes (12 provinces; Behbahan stays inside Khuzestan)
                regions.forEach { region ->
                    val regionLevels = allLevels.filter { it.regionId == region.id }
                    val unlocked = unlockedRegionsSet.contains(region.id)
                    val completed = regionLevels.count { progressMap[it.levelId]?.completed == true }
                    val isSelected = selectedRegion.id == region.id

                    val screenPt = transform.toScreen(region.mapXFraction, region.mapYFraction)
                    val pinX = (screenPt.x - pinHalfWidthPx).roundToInt()
                    val pinY = (screenPt.y - pinCircleRadiusPx).roundToInt()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(70.dp)
                            .offset { IntOffset(pinX, pinY) }
                            .clickable { selectedRegion = region }
                            .testTag("map_region_${region.id.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isSelected -> SaffronGold
                                unlocked -> Color(region.palette.badgeColorHex)
                                else -> DeepLapis
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                color = if (isSelected) SandCream else MutedSlate
                            ),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = region.titleFa,
                                        tint = MutedSlate,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${region.order}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MidnightBlue
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MidnightBlue.copy(alpha = 0.90f),
                            border = if (isSelected) BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f)) else null
                        ) {
                            Text(
                                text = "${region.titleFa} ($completed/${regionLevels.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) SandCream else MutedSlate,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Right: Selected Region Details Panel
            val selLevels = allLevels.filter { it.regionId == selectedRegion.id }
            val selCompleted = selLevels.count { progressMap[it.levelId]?.completed == true }
            val selUnlocked = selectedRegion.isPlayableInMvp && selLevels.any { progressMap[it.levelId]?.unlocked == true }

            GlassPanel(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                borderColor = Color(selectedRegion.palette.badgeColorHex).copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedRegion.titleFa,
                        style = MaterialTheme.typography.displayMedium,
                        color = SaffronGold
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selUnlocked) EmeraldGarden.copy(alpha = 0.25f) else DeepLapisLight
                    ) {
                        Text(
                            text = when {
                                !selectedRegion.isPlayableInMvp -> "به‌زودی"
                                selUnlocked -> "آزاد شده"
                                else -> "قفل"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selUnlocked) TurquoiseLight else MutedSlate,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = selectedRegion.subtitleFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SandCream
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "نمادها: ${selectedRegion.landmarksFa.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TurquoiseLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "مکانیزم‌ها: ${selectedRegion.mechanicsFa.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SaffronGold.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.weight(1f))

                if (selectedRegion.isPlayableInMvp) {
                    Text(
                        text = "مراحل تکمیل‌شده: $selCompleted از ${selLevels.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SandCream
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (selUnlocked) {
                        PrimaryGameButton(
                            text = "ورود به ${selectedRegion.titleFa}",
                            icon = Icons.Default.PlayArrow,
                            onClick = { onSelectRegion(selectedRegion.id) },
                            containerColor = Color(selectedRegion.palette.badgeColorHex),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "map_enter_region_button"
                        )
                    } else {
                        PrimaryGameButton(
                            text = "ابتدا منطقه قبلی را کامل کن",
                            icon = Icons.Default.Lock,
                            onClick = {},
                            containerColor = DeepLapisLight,
                            contentColor = MutedSlate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Text(
                        text = "این منطقه در به‌روزرسانی‌های بعدی به نقشه سفر اضافه می‌شود!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}
