package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelProgressEntity
import com.example.features.levels.LevelDefinition
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.ui.components.GlassPanel
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.TopBarHeader
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary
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

    val totalPlayable = allLevels.size
    val totalDone = progressMap.values.count { it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "نقشه سفر ایران",
            subtitle = "پیشرفت کلی: $totalDone از $totalPlayable مرحله تکمیل شده",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Stylized Interactive Map of Iran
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

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Stylized Persian Gulf & Caspian Sea waters
                    drawCircle(
                        color = Color(0xFF006D77).copy(alpha = 0.45f),
                        radius = w * 0.17f,
                        center = Offset(w * 0.34f, h * 0.12f)
                    )
                    drawCircle(
                        color = Color(0xFF006D77).copy(alpha = 0.45f),
                        radius = w * 0.24f,
                        center = Offset(w * 0.48f, h * 0.92f)
                    )

                    // Stylized artistic polygon silhouette of Iran
                    val iranShape = Path().apply {
                        moveTo(w * 0.14f, h * 0.24f) // NW Tabriz/Urmia
                        lineTo(w * 0.28f, h * 0.16f) // Gilan coast
                        lineTo(w * 0.46f, h * 0.23f) // Golestan
                        lineTo(w * 0.72f, h * 0.18f) // Khorasan NE
                        lineTo(w * 0.84f, h * 0.35f) // East border
                        lineTo(w * 0.82f, h * 0.78f) // SE Balochistan
                        lineTo(w * 0.62f, h * 0.84f) // Hormozgan strait
                        lineTo(w * 0.42f, h * 0.76f) // Bushehr/Shiraz coast
                        lineTo(w * 0.26f, h * 0.62f) // Khuzestan
                        lineTo(w * 0.18f, h * 0.42f) // Zagros west
                        close()
                    }
                    drawPath(
                        path = iranShape,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF28556B), Color(0xFF3A6A7C), Color(0xFF8C6239))
                        )
                    )
                    drawPath(
                        path = iranShape,
                        color = SaffronGold.copy(alpha = 0.7f),
                        style = Stroke(width = 4f)
                    )

                    // Travel caravan route connecting the 7 regions
                    val routePath = Path()
                    regions.forEachIndexed { idx, r ->
                        val pt = Offset(w * r.mapXFraction, h * r.mapYFraction)
                        if (idx == 0) routePath.moveTo(pt.x, pt.y) else routePath.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = routePath,
                        color = SandCream.copy(alpha = 0.65f),
                        style = Stroke(
                            width = 4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                        )
                    )
                }

                // Interactive regional pin nodes
                regions.forEach { region ->
                    val regionLevels = allLevels.filter { it.regionId == region.id }
                    val unlocked = region.isPlayableInMvp && regionLevels.any { progressMap[it.levelId]?.unlocked == true }
                    val completed = regionLevels.count { progressMap[it.levelId]?.completed == true }
                    val isSelected = selectedRegion.id == region.id

                    val pinX = (mapWidthPx * region.mapXFraction).roundToInt() - 48
                    val pinY = (mapHeightPx * region.mapYFraction).roundToInt() - 44

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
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
                                width = if (isSelected) 3.dp else 1.5.dp,
                                color = if (isSelected) SandCream else MutedSlate
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = region.titleFa,
                                        tint = MutedSlate,
                                        modifier = Modifier.size(18.dp)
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
                            color = MidnightBlue.copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = if (region.isPlayableInMvp) {
                                    "${region.titleFa} ($completed/${regionLevels.size})"
                                } else {
                                    region.titleFa
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) SandCream else MutedSlate,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
