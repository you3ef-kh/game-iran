package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkinCatalog
import com.example.ui.components.ArashLivePreview
import com.example.ui.components.PrimaryGameButton
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary

@Composable
fun CharacterSelectionScreen(
    initialGender: CharacterGender,
    onConfirmSelection: (CharacterGender) -> Unit
) {
    var selectedGender by remember { mutableStateOf(initialGender) }
    val previewSkin = remember { PlayerSkinCatalog.getById("hormozgan_bandari") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightBlue, DeepLapis)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "انتخاب شخصیت بازی",
                style = MaterialTheme.typography.displayMedium,
                color = SaffronGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "قهرمان خودت را برای سفر در ۱۲ استان ایران انتخاب کن (هر زمان از بخش «شخصیت بازی» قابل تغییر است)",
                style = MaterialTheme.typography.bodyMedium,
                color = TurquoiseLight,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            GenderOptionCard(
                gender = CharacterGender.BOY,
                badgeText = "سربند دلفین هرمزگان و لباس بومی",
                isSelected = selectedGender == CharacterGender.BOY,
                previewSkin = previewSkin,
                onClick = { selectedGender = CharacterGender.BOY },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                testTag = "select_gender_boy"
            )

            GenderOptionCard(
                gender = CharacterGender.GIRL,
                badgeText = "حجاب کامل و پوشش اصیل مناطق ایران",
                isSelected = selectedGender == CharacterGender.GIRL,
                previewSkin = previewSkin,
                onClick = { selectedGender = CharacterGender.GIRL },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                testTag = "select_gender_girl"
            )
        }

        PrimaryGameButton(
            text = "تایید و شروع ماجراجویی (${selectedGender.titleFa})",
            icon = Icons.Default.PlayArrow,
            onClick = { onConfirmSelection(selectedGender) },
            containerColor = EmeraldGarden,
            contentColor = MidnightBlue,
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(54.dp),
            testTag = "confirm_character_button"
        )
    }
}

@Composable
private fun GenderOptionCard(
    gender: CharacterGender,
    badgeText: String,
    isSelected: Boolean,
    previewSkin: com.example.features.player.PlayerSkin,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) DeepLapisLight else DeepLapis.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (isSelected) 2.6.dp else 1.2.dp,
            color = if (isSelected) SaffronGold else TurquoisePrimary.copy(alpha = 0.45f)
        ),
        tonalElevation = if (isSelected) 8.dp else 2.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = gender.titleFa,
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (isSelected) SaffronGold else SandCream
                )
                if (isSelected) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "انتخاب شده",
                            tint = EmeraldGarden
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "انتخاب شده",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldGarden
                        )
                    }
                }
            }

            ArashLivePreview(
                skin = previewSkin,
                animState = if (isSelected) PlayerAnimState.VICTORY else PlayerAnimState.IDLE,
                gender = gender,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = gender.subtitleFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SandCream,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightBlue.copy(alpha = 0.75f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TurquoiseLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
