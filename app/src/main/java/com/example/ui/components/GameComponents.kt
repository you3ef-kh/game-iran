package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.rendering.CharacterRenderer
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkin
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseDark
import com.example.ui.theme.TurquoisePrimary
import kotlinx.coroutines.delay

@Composable
fun PrimaryGameButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = TurquoisePrimary,
    contentColor: Color = Color.White,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = TurquoisePrimary.copy(alpha = 0.45f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = DeepLapis.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatBadge(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color = SaffronGold,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightBlue.copy(alpha = 0.78f))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.labelLarge,
            color = SandCream
        )
    }
}

@Composable
fun TopBarHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    backTestTag: String = "back_button",
    trailingContent: @Composable () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepLapisLight,
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(onClick = onBack)
                    .testTag(backTestTag)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "بازگشت",
                        style = MaterialTheme.typography.labelLarge,
                        color = SandCream
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = SandCream
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SaffronGold
                    )
                }
            }
        }
        trailingContent()
    }
}

@Composable
fun ArashLivePreview(
    skin: PlayerSkin,
    animState: PlayerAnimState,
    modifier: Modifier = Modifier,
    gender: CharacterGender = CharacterGender.BOY
) {
    val renderer = remember { CharacterRenderer() }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(animState) {
        animTime = 0f
        while (true) {
            delay(16L)
            animTime += 0.016f
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(MidnightBlue, TurquoiseDark.copy(alpha = 0.45f))
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val scale = (size.height / 76f).coerceIn(1.2f, 3.6f)
            val charW = 30f
            val charH = 46f
            val native = drawContext.canvas.nativeCanvas
            native.save()
            native.translate(size.width * 0.5f, size.height * 0.78f)
            native.scale(scale, scale)
            renderer.drawCharacter(
                canvas = native,
                x = -charW * 0.5f,
                y = -charH,
                width = charW,
                height = charH,
                facingRight = true,
                animState = animState,
                animTime = animTime,
                skin = skin,
                gender = gender
            )
            native.restore()
        }
    }
}
