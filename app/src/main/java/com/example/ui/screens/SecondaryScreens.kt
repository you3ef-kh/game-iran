package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsEntity
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkinCatalog
import com.example.ui.components.ArashLivePreview
import com.example.ui.components.GlassPanel
import com.example.ui.components.PrimaryGameButton
import com.example.ui.components.StatBadge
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
fun SettingsScreen(
    settings: SettingsEntity,
    profile: PlayerProfileEntity,
    onMusicChange: (Boolean) -> Unit,
    onSfxChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onClaimBonusGems: () -> Unit,
    onPurchaseRemoveAds: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "تنظیمات و فروشگاه",
            subtitle = "کنترل صدا، لرزش و امکانات کافه‌بازار / مایکت",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("صدا و کنترل", style = MaterialTheme.typography.titleLarge, color = SaffronGold)
                Spacer(modifier = Modifier.height(10.dp))

                SettingToggleRow("موسیقی مناطق ایران", settings.musicEnabled, onMusicChange, "switch_music")
                SettingToggleRow("افکت‌های صوتی بازی", settings.sfxEnabled, onSfxChange, "switch_sfx")
                SettingToggleRow("لرزش دکمه‌های لمسی", settings.hapticsEnabled, onHapticsChange, "switch_haptics")

                Spacer(modifier = Modifier.weight(1f))
                PrimaryGameButton(
                    text = "بازنشانی تمام پیشرفت‌ها",
                    icon = Icons.Default.DeleteForever,
                    onClick = { showResetConfirm = true },
                    containerColor = CrimsonTrap.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_progress_button"
                )
            }

            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("حمایت و امکانات ویژه", style = MaterialTheme.typography.titleLarge, color = SaffronGold)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "موجودی فیروزه: ${profile.totalGems}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TurquoiseLight
                )
                Spacer(modifier = Modifier.height(10.dp))

                PrimaryGameButton(
                    text = "دریافت ۵ فیروزه رایگان (تبلیغ تشویقی)",
                    icon = Icons.Default.VideoLibrary,
                    onClick = onClaimBonusGems,
                    containerColor = TurquoisePrimary,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "rewarded_gems_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (profile.adsRemoved) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldGarden.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, EmeraldGarden),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "نسخه بدون تبلیغات برای شما فعال است!",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldGarden,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    PrimaryGameButton(
                        text = "حذف همیشگی تبلیغات (پرداخت درون‌برنامه‌ای)",
                        icon = Icons.Default.ShoppingBag,
                        onClick = onPurchaseRemoveAds,
                        containerColor = SaffronGold,
                        contentColor = MidnightBlue,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "remove_ads_button"
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "بازی در حالت کاملاً آفلاین نیز بدون محدودیت قابل اجراست.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بازنشانی پیشرفت؟") },
            text = { Text("تمام مراحل بازشده، رکوردها و امتیازات به حالت اول برمی‌گردند.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CrimsonTrap)
                ) { Text("بله، بازنشانی کن") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = SandCream)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightBlue,
                checkedTrackColor = TurquoisePrimary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    val tips = listOf(
        "کنترل‌های لمسی" to "با دکمه‌های سمت چپ صفحه به چپ و راست حرکت کن و با دکمه بزرگ سمت راست بپر. نگه داشتن دکمه پرش، پرش بلندتری می‌سازد!",
        "شتاب سریع (Dash)" to "در مراحل سخت‌تر دکمه صاعقه (Dash) فعال می‌شود که یک جهش افقی سریع برای عبور از شکاف‌های عریض و فرار از تیغ‌هاست.",
        "دنیای غافلگیرکننده" to "زمین زیر پایت ممکن است ناپدید شود، دیوارها حرکت کنند یا دروازه خروج از دستت فرار کند! با هر شکست، الگوی مرحله را یاد بگیر.",
        "باد کویر و ستون‌ها" to "در یزد جریان باد تو را جابه‌جا می‌کند و در شیراز ستون‌های سنگی بالا و پایین می‌روند. زمان‌بندی کلید پیروزی است!",
        "شروع مجدد سریع" to "پس از برخورد به تله، بازی در کمتر از نیم ثانیه تو را به ابتدای مرحله برمی‌گرداند تا ریتم بازی حفظ شود."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "راهنمای بازی",
            subtitle = "آشنایی با کنترل‌ها، تله‌ها و نکات حرفه‌ای",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            items(tips) { (title, body) ->
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = SaffronGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = body, style = MaterialTheme.typography.bodyMedium, color = SandCream)
                }
            }
        }
    }
}

@Composable
fun CharacterCustomizationScreen(
    profile: PlayerProfileEntity,
    onSelectOrUnlockSkin: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val equippedSkin = PlayerSkinCatalog.getById(profile.selectedSkinId)
    val unlockedSet = remember(profile.unlockedSkinsCsv) {
        profile.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var previewState by remember { mutableStateOf(PlayerAnimState.IDLE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "برگه شخصیت و لباس‌های آرش",
            subtitle = "مشاهده تمام ۸ حالت انیمیشن و انتخاب پوشش ایرانی مدرن",
            onBack = onBack,
            trailingContent = {
                StatBadge(
                    label = "فیروزه",
                    value = "${profile.totalGems}",
                    icon = Icons.Default.Diamond,
                    tint = TurquoiseLight
                )
            }
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left: Character Sheet Preview + 8 Animation States
            GlassPanel(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = equippedSkin.nameFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = SaffronGold
                    )
                    Text(
                        text = "حالت: ${previewState.titleFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TurquoiseLight
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                ArashLivePreview(
                    skin = equippedSkin,
                    animState = previewState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(PlayerAnimState.entries) { state ->
                        val active = previewState == state
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SaffronGold else DeepLapisLight,
                            modifier = Modifier
                                .clickable { previewState = state }
                                .testTag("anim_state_${state.name}")
                        ) {
                            Text(
                                text = state.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MidnightBlue else SandCream,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Right: Outfit Skins Selector
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                items(PlayerSkinCatalog.skins, key = { it.id }) { skin ->
                    val isUnlocked = unlockedSet.contains(skin.id) || skin.costGems == 0
                    val isEquipped = profile.selectedSkinId == skin.id

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isEquipped) DeepLapisLight else DeepLapis.copy(alpha = 0.85f),
                        border = BorderStroke(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) SaffronGold else TurquoisePrimary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectOrUnlockSkin(skin.id) }
                            .testTag("skin_item_${skin.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(skin.jacketColor), RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = skin.nameFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SandCream
                                    )
                                    Text(
                                        text = skin.descriptionFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            when {
                                isEquipped -> Icon(Icons.Default.Check, contentDescription = "فعال", tint = EmeraldGarden)
                                isUnlocked -> Text("انتخاب", style = MaterialTheme.typography.labelLarge, color = TurquoiseLight)
                                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${skin.costGems} فیروزه", style = MaterialTheme.typography.labelLarge, color = SaffronGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
