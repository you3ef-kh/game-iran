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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.features.player.CharacterGender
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
    onAmbientEffectsChange: (Boolean) -> Unit,
    onControlScaleChange: (Float) -> Unit,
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
            subtitle = "کنترل صدا، افکت محیطی، لرزش و امکانات کافه‌بازار / مایکت",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassPanel(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("صدا، کنترل و گرافیک", style = MaterialTheme.typography.titleLarge, color = SaffronGold)
                Spacer(modifier = Modifier.height(6.dp))

                SettingToggleRow("موسیقی مناطق ایران", settings.musicEnabled, onMusicChange, "switch_music")
                SettingToggleRow("افکت‌های صوتی بازی", settings.sfxEnabled, onSfxChange, "switch_sfx")
                SettingToggleRow("لرزش دکمه‌های لمسی", settings.hapticsEnabled, onHapticsChange, "switch_haptics")
                SettingToggleRow("جزئیات زنده محیط (پرندگان و افکت‌ها)", settings.ambientEffectsEnabled, onAmbientEffectsChange, "switch_ambient")

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("اندازه دکمه‌های کنترل", style = MaterialTheme.typography.bodyMedium, color = SandCream)
                    Text("${(settings.controlScale * 100).toInt()}٪", style = MaterialTheme.typography.labelLarge, color = SaffronGold)
                }
                Slider(
                    value = settings.controlScale,
                    onValueChange = onControlScaleChange,
                    valueRange = 0.85f..1.30f,
                    colors = SliderDefaults.colors(
                        thumbColor = SaffronGold,
                        activeTrackColor = TurquoisePrimary
                    )
                )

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
        "کنترل‌های لمسی و پرش هوایی" to "با دکمه‌های سمت چپ حرکت کن و با دکمه بزرگ سمت راست بپر. ضربه دوم در هوا (Air Boost) با چرخش پشتک تو را از شکاف‌های عریض عبور می‌دهد!",
        "شتاب سریع (Dash)" to "در مراحل پیشرفته‌تر دکمه صاعقه (Dash) یک جهش افقی سریع برای فرار از تیغ‌ها و طوفان‌ها می‌سازد.",
        "گیلان: جنگل و شاخه‌های خم‌شونده" to "در جنگل‌های گیلان شاخه‌های انعطاف‌پذیر زیر پای آرش خم می‌شوند و در تالاب انزلی کلک‌های چوبی روی آب موج می‌خورند.",
        "خوزستان و مجموعه بهبهان" to "در نخلستان‌ها و سازه‌های آبی شوشتر جریان آب را مهار کن. در بخش اختصاصی بهبهان، حلقه طلایی ارجان را پیدا کن تا لباس ویژه «میراث ارجان» رایگان آزاد شود!",
        "کرمان: فواره‌های باغ شازده و کلوت‌ها" to "در باغ شازده ماهان از فواره‌های آب برای پرش بلند به ارتفاعات استفاده کن و در کلوت‌های شهداد مقابل طوفان شن با دقت حرکت کن.",
        "هرمزگان و خلیج فارس" to "روی اسکله‌های چوبی و قایق‌های شناور بین موج‌ها و تورهای صیادی بپر و صدف و مروارید خلیج فارس را جمع‌آوری کن.",
        "تهران و البرز (شهر، تله‌کابین و چالوس)" to "از پشت بام اتوبوس‌های شهری، تاکسی‌ها و تله‌کابین توچال به‌عنوان سکوی متحرک استفاده کن و مراقب خودروهای عبوری و صخره‌های جاده چالوس باش!",
        "خراسان رضوی، کهگیلویه و بویراحمد و لرستان" to "با تکمیل استان‌های قبلی، مسیرهای جدید تا توس، دنا و آبشار بیشه باز می‌شوند؛ روی قطار زاگرس بپر و حیات‌وحش بومی ایران را در مسیر تماشا کن."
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
    onSelectGender: (CharacterGender) -> Unit,
    onAutoRegionalOutfitChange: (Boolean) -> Unit,
    onSelectOrUnlockSkin: (String) -> Unit,
    onClaimBonusGems: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val currentGender = CharacterGender.fromId(profile.selectedGender)
    val unlockedSet = remember(profile.unlockedSkinsCsv) {
        profile.unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var inspectedSkinId by remember(profile.selectedSkinId) { mutableStateOf(profile.selectedSkinId) }
    val inspectedSkin = PlayerSkinCatalog.getById(inspectedSkinId)
    val isInspectedUnlocked = unlockedSet.contains(inspectedSkin.id) || inspectedSkin.costGems == 0
    val isInspectedEquipped = profile.selectedSkinId == inspectedSkin.id && !profile.autoRegionalOutfit
    val missingGems = (inspectedSkin.costGems - profile.totalGems).coerceAtLeast(0)

    var previewState by remember { mutableStateOf(PlayerAnimState.IDLE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "شخصیت بازی و لباس‌های مناطق ایران",
            subtitle = "انتخاب شخصیت پسر/دختر و پیش‌نمایش زنده همه لباس‌های بومی",
            onBack = onBack,
            trailingContent = {
                StatBadge(
                    label = "زمرد فعلی",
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
            // Left: Live Character Sheet Preview for ANY selected skin (locked or unlocked!)
            GlassPanel(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            ) {
                // Boy / Girl selector bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CharacterGender.entries.forEach { g ->
                        val active = currentGender == g
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) SaffronGold else DeepLapisLight,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (active) SandCream else TurquoisePrimary.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectGender(g) }
                                .testTag("gender_${g.id}_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            ) {
                                Text(
                                    text = "شخصیت ${g.titleFa}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MidnightBlue else SandCream
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = inspectedSkin.nameFa,
                            style = MaterialTheme.typography.titleLarge,
                            color = SaffronGold
                        )
                        Text(
                            text = "منطقه: ${inspectedSkin.regionNameFa}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TurquoiseLight
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isInspectedUnlocked) EmeraldGarden.copy(alpha = 0.22f) else DeepLapisLight
                    ) {
                        Text(
                            text = when {
                                isInspectedEquipped -> "پوشیده شده"
                                isInspectedUnlocked -> "آزاد شده"
                                else -> "قیمت: ${inspectedSkin.costGems} زمرد"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isInspectedUnlocked) EmeraldGarden else SaffronGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                ArashLivePreview(
                    skin = inspectedSkin,
                    animState = previewState,
                    gender = currentGender,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(6.dp))

                // 8 Animation States Selector
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Constant-height single action bar: NEVER resizes ArashLivePreview when locked!
                when {
                    isInspectedEquipped -> {
                        PrimaryGameButton(
                            text = "این لباس هم‌اکنون فعال است",
                            icon = Icons.Default.Check,
                            onClick = {},
                            containerColor = EmeraldGarden.copy(alpha = 0.35f),
                            contentColor = SandCream,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    isInspectedUnlocked -> {
                        PrimaryGameButton(
                            text = "انتخاب و پوشیدن لباس",
                            icon = Icons.Default.Check,
                            onClick = { onSelectOrUnlockSkin(inspectedSkin.id) },
                            containerColor = TurquoisePrimary,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "equip_skin_button"
                        )
                    }
                    missingGems == 0 -> {
                        PrimaryGameButton(
                            text = "خرید و پوشیدن (${inspectedSkin.costGems} زمرد)",
                            icon = Icons.Default.ShoppingBag,
                            onClick = { onSelectOrUnlockSkin(inspectedSkin.id) },
                            containerColor = SaffronGold,
                            contentColor = MidnightBlue,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "buy_skin_button"
                        )
                    }
                    else -> {
                        PrimaryGameButton(
                            text = "کسب ۵ زمرد رایگان (نیاز به $missingGems زمرد بیشتر)",
                            icon = Icons.Default.VideoLibrary,
                            onClick = onClaimBonusGems,
                            containerColor = SaffronGold,
                            contentColor = MidnightBlue,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "skin_earn_gems_button"
                        )
                    }
                }
            }

            // Right: Auto-Regional Toggle + Status Banner + All 13 Regional Skins List
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepLapis.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "هماهنگی خودکار لباس با استان",
                                style = MaterialTheme.typography.titleSmall,
                                color = SaffronGold
                            )
                            Text(
                                text = "در هر استان پوشش بومی همان منطقه خودکار فعال شود",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                        Switch(
                            checked = profile.autoRegionalOutfit,
                            onCheckedChange = onAutoRegionalOutfitChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightBlue,
                                checkedTrackColor = TurquoisePrimary
                            ),
                            modifier = Modifier.testTag("auto_regional_outfit_switch")
                        )
                    }
                }
                if (!isInspectedUnlocked && missingGems > 0) {
                    val relicHint = if (inspectedSkin.unlockRelicId == "arjan_ring") {
                        " یا با یافتن «حلقه طلایی ارجان» در مرحله ارجان بهبهان (خوزستان) رایگان آزاد کن!"
                    } else ""
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonTrap.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "برای «${inspectedSkin.nameFa}» به ${inspectedSkin.costGems} زمرد نیاز است ($missingGems زمرد کم دارید).$relicHint",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandCream,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(PlayerSkinCatalog.skins, key = { it.id }) { skin ->
                    val isUnlocked = unlockedSet.contains(skin.id) || skin.costGems == 0
                    val isEquipped = profile.selectedSkinId == skin.id
                    val isInspected = inspectedSkinId == skin.id

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isInspected) DeepLapisLight else DeepLapis.copy(alpha = 0.85f),
                        border = BorderStroke(
                            width = if (isInspected) 2.2.dp else 1.dp,
                            color = when {
                                isInspected -> SaffronGold
                                isEquipped -> EmeraldGarden
                                else -> TurquoisePrimary.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inspectedSkinId = skin.id }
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
                                        .size(36.dp)
                                        .background(Color(skin.jacketColor), RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = skin.nameFa,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SandCream
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MidnightBlue.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                text = skin.regionNameFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TurquoiseLight,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = skin.descriptionFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate,
                                        maxLines = 2
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            when {
                                isEquipped -> Icon(Icons.Default.Check, contentDescription = "فعال", tint = EmeraldGarden)
                                isUnlocked -> Text("آزاد", style = MaterialTheme.typography.labelLarge, color = TurquoiseLight)
                                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = "قفل", tint = SaffronGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${skin.costGems}", style = MaterialTheme.typography.labelLarge, color = SaffronGold)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
