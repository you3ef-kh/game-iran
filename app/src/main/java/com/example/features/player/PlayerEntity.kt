package com.example.features.player

import com.example.features.regions.RegionId

enum class CharacterGender(val id: String, val titleFa: String, val subtitleFa: String) {
    BOY("boy", "پسر", "قهرمان ماجراجو با پوشش بومی و استایل ساحلی خلیج فارس"),
    GIRL("girl", "دختر", "قهرمان باحجاب با پوشش اصیل و رنگارنگ استان‌های ایران");

    companion object {
        fun fromId(id: String?): CharacterGender =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: BOY
    }
}

enum class PlayerAnimState(val titleFa: String) {
    IDLE("ایستاده"),
    WALKING("راه‌رفتن"),
    RUNNING("دویدن"),
    JUMPING("پرش"),
    FALLING("سقوط"),
    LANDING("فرود"),
    DEATH("شکست"),
    VICTORY("پیروزی")
}

enum class OutfitMotif {
    CLASSIC_MODERN,
    ISFAHAN_ROSETTE,
    YAZD_DESERT_WRAP,
    SHIRAZ_CYPRESS,
    KHUZESTAN_KEFFIYEH,
    GILAN_FLORAL_VEST,
    MAZANDARAN_HIGHLAND,
    AZERBAIJAN_EMBROIDERED,
    HORMOZGAN_BANDARI,
    BEHBAHAN_ARJAN,
    KERMAN_PATEH
}

data class PlayerSkin(
    val id: String,
    val nameFa: String,
    val regionNameFa: String,
    val descriptionFa: String,
    val costGems: Int,
    val requiredRegionId: String? = null,
    val unlockRelicId: String? = null,
    val motif: OutfitMotif = OutfitMotif.CLASSIC_MODERN,
    val jacketColor: Int,
    val scarfColor: Int,
    val pantsColor: Int,
    val trimColor: Int,
    val shoeColor: Int
)

object PlayerSkinCatalog {
    val skins: List<PlayerSkin> = listOf(
        PlayerSkin(
            id = "arash_classic",
            nameFa = "آرش کلاسیک",
            regionNameFa = "پوشش پایه",
            descriptionFa = "هودی فیروزه‌ای مدرن با شال زعفرانی و نقوش هندسی ایرانی",
            costGems = 0,
            motif = OutfitMotif.CLASSIC_MODERN,
            jacketColor = 0xFF00A8B5.toInt(),
            scarfColor = 0xFFF4A261.toInt(),
            pantsColor = 0xFF1D3557.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFFE76F51.toInt()
        ),
        PlayerSkin(
            id = "isfahan_lapis",
            nameFa = "فیروزه‌پوش اصفهان",
            regionNameFa = "اصفهان",
            descriptionFa = "پوشش شهری مدرن با نشان شمسه فیروزه‌ای و حاشیه لاجوردی نقش جهان",
            costGems = 6,
            requiredRegionId = "isfahan",
            motif = OutfitMotif.ISFAHAN_ROSETTE,
            jacketColor = 0xFF1B4965.toInt(),
            scarfColor = 0xFF48CAE4.toInt(),
            pantsColor = 0xFF0E2F3D.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFFF4A261.toInt()
        ),
        PlayerSkin(
            id = "yazd_saffron",
            nameFa = "کویرنورد یزد",
            regionNameFa = "یزد",
            descriptionFa = "الهام‌گرفته از اقلیم کویری یزد با شال محافظ باد و رنگ کاهگل و زعفران",
            costGems = 12,
            requiredRegionId = "yazd",
            motif = OutfitMotif.YAZD_DESERT_WRAP,
            jacketColor = 0xFFD97742.toInt(),
            scarfColor = 0xFFFFCA3A.toInt(),
            pantsColor = 0xFF4A3728.toInt(),
            trimColor = 0xFFFFF8EE.toInt(),
            shoeColor = 0xFF264653.toInt()
        ),
        PlayerSkin(
            id = "shiraz_emerald",
            nameFa = "سروستان شیراز",
            regionNameFa = "شیراز",
            descriptionFa = "الهام‌گرفته از باغ ارم و نقش سرو شیرازی با رنگ زمردی و ارغوانی",
            costGems = 18,
            requiredRegionId = "shiraz",
            motif = OutfitMotif.SHIRAZ_CYPRESS,
            jacketColor = 0xFF2A9D8F.toInt(),
            scarfColor = 0xFFB56576.toInt(),
            pantsColor = 0xFF1F2D3D.toInt(),
            trimColor = 0xFFE9C46A.toInt(),
            shoeColor = 0xFFE76F51.toInt()
        ),
        PlayerSkin(
            id = "khuzestan_noble",
            nameFa = "نجابت کارون",
            regionNameFa = "خوزستان",
            descriptionFa = "پوشش محترمانه الهام‌گرفته از چفیه و عقال عربی خوزستان با حاشیه طلایی",
            costGems = 24,
            requiredRegionId = "khuzestan",
            motif = OutfitMotif.KHUZESTAN_KEFFIYEH,
            jacketColor = 0xFFF4F1DE.toInt(),
            scarfColor = 0xFFE07A5F.toInt(),
            pantsColor = 0xFF3D405B.toInt(),
            trimColor = 0xFFF2CC8F.toInt(),
            shoeColor = 0xFF6D4C3D.toInt()
        ),
        PlayerSkin(
            id = "behbahan_arjan",
            nameFa = "میراث ارجان",
            regionNameFa = "بهبهان (خوزستان)",
            descriptionFa = "قبای تشریفاتی الهام‌گرفته از تمدن ارجان و نشان حلقه طلایی (با یافتن حلقه ارجان آزاد می‌شود)",
            costGems = 26,
            requiredRegionId = "khuzestan",
            unlockRelicId = "arjan_ring",
            motif = OutfitMotif.BEHBAHAN_ARJAN,
            jacketColor = 0xFF7B241C.toInt(),
            scarfColor = 0xFFFFCA3A.toInt(),
            pantsColor = 0xFF2C2320.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFF9C6644.toInt()
        ),
        PlayerSkin(
            id = "gilan_forest",
            nameFa = "سبزپوش گیلان",
            regionNameFa = "گیلان",
            descriptionFa = "الهام‌گرفته از جلیقه سنتی و چادرشب رنگارنگ جنگل‌های هیرکانی گیلان",
            costGems = 28,
            requiredRegionId = "gilan",
            motif = OutfitMotif.GILAN_FLORAL_VEST,
            jacketColor = 0xFF2D6A4F.toInt(),
            scarfColor = 0xFFE63946.toInt(),
            pantsColor = 0xFF1B4332.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFF8D5B34.toInt()
        ),
        PlayerSkin(
            id = "gilan_masouleh",
            nameFa = "چوپان ماسوله",
            regionNameFa = "گیلان",
            descriptionFa = "جلیقه پشمی کوهستانی و کلاه نمدی الهام‌گرفته از روستای پلکانی ماسوله",
            costGems = 22,
            requiredRegionId = "gilan",
            motif = OutfitMotif.MAZANDARAN_HIGHLAND,
            jacketColor = 0xFF3B6E52.toInt(),
            scarfColor = 0xFFF4A261.toInt(),
            pantsColor = 0xFF2B2D42.toInt(),
            trimColor = 0xFFD8F3DC.toInt(),
            shoeColor = 0xFF5C4033.toInt()
        ),
        PlayerSkin(
            id = "kerman_citadel",
            nameFa = "پته‌دوز ارگ بم",
            regionNameFa = "کرمان",
            descriptionFa = "لباس اصیل کرمانی با نقوش سنتی پته‌دوزی عنابی، فیروزه‌ای و کلاه خشتی",
            costGems = 30,
            requiredRegionId = "kerman",
            motif = OutfitMotif.KERMAN_PATEH,
            jacketColor = 0xFF8C2D19.toInt(),
            scarfColor = 0xFF2A9D8F.toInt(),
            pantsColor = 0xFF3D281D.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFF5C3317.toInt()
        ),
        PlayerSkin(
            id = "mazandaran_highland",
            nameFa = "کوهسار مازندران",
            regionNameFa = "مازندران",
            descriptionFa = "پوشش پشمی کوهستانی الهام‌گرفته از لباس محلی البرز و مازندران",
            costGems = 32,
            motif = OutfitMotif.MAZANDARAN_HIGHLAND,
            jacketColor = 0xFF5C4033.toInt(),
            scarfColor = 0xFF52B788.toInt(),
            pantsColor = 0xFF2B2D42.toInt(),
            trimColor = 0xFFF4A261.toInt(),
            shoeColor = 0xFF3D2B1F.toInt()
        ),
        PlayerSkin(
            id = "azerbaijan_heritage",
            nameFa = "آذربایجان اصیل",
            regionNameFa = "آذربایجان",
            descriptionFa = "لباس سنتی گلدوزی‌شده با نقوش اصیل آذری و شال سرخ",
            costGems = 36,
            motif = OutfitMotif.AZERBAIJAN_EMBROIDERED,
            jacketColor = 0xFF1D3557.toInt(),
            scarfColor = 0xFFD90429.toInt(),
            pantsColor = 0xFF111D24.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFF4A3728.toInt()
        ),
        PlayerSkin(
            id = "hormozgan_bandari",
            nameFa = "ساحل‌نشین هرمزگان",
            regionNameFa = "هرمزگان",
            descriptionFa = "پوشش رنگارنگ بندری با حاشیه گلابتون‌دوزی الهام‌گرفته از جزیره هرمز",
            costGems = 40,
            requiredRegionId = "hormozgan",
            motif = OutfitMotif.HORMOZGAN_BANDARI,
            jacketColor = 0xFFEE9B00.toInt(),
            scarfColor = 0xFF0A9396.toInt(),
            pantsColor = 0xFF005F73.toInt(),
            trimColor = 0xFFAE2012.toInt(),
            shoeColor = 0xFFE9D8A6.toInt()
        ),
        PlayerSkin(
            id = "hormozgan_captain",
            nameFa = "ناخدای خلیج فارس",
            regionNameFa = "هرمزگان",
            descriptionFa = "لباس دریایی ناخداهای لنج‌های سنتی قشم و بندر با سربند نیلی و طلایی",
            costGems = 34,
            requiredRegionId = "hormozgan",
            motif = OutfitMotif.HORMOZGAN_BANDARI,
            jacketColor = 0xFF005F73.toInt(),
            scarfColor = 0xFFEE9B00.toInt(),
            pantsColor = 0xFF0A2A38.toInt(),
            trimColor = 0xFFE9D8A6.toInt(),
            shoeColor = 0xFF9B2226.toInt()
        ),
        PlayerSkin(
            id = "tehran_modern",
            nameFa = "تهرانگرد مدرن",
            regionNameFa = "تهران",
            descriptionFa = "پوشش شهری پایتخت با الهام از برج میلاد، آزادی و کوهپایه توچال",
            costGems = 42,
            requiredRegionId = "tehran",
            motif = OutfitMotif.CLASSIC_MODERN,
            jacketColor = 0xFF2B4C7E.toInt(),
            scarfColor = 0xFF48CAE4.toInt(),
            pantsColor = 0xFF1A2536.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFFE63946.toInt()
        ),
        PlayerSkin(
            id = "alborz_chalus",
            nameFa = "کوه‌نورد البرز",
            regionNameFa = "البرز",
            descriptionFa = "لباس کوهستانی جاده چالوس و قله‌های البرز با شال سبز و کلاه نمدی",
            costGems = 44,
            requiredRegionId = "alborz",
            motif = OutfitMotif.MAZANDARAN_HIGHLAND,
            jacketColor = 0xFF2D6A4F.toInt(),
            scarfColor = 0xFFE9C46A.toInt(),
            pantsColor = 0xFF2B2D42.toInt(),
            trimColor = 0xFF74C69D.toInt(),
            shoeColor = 0xFF5C4033.toInt()
        ),
        PlayerSkin(
            id = "khorasan_tus",
            nameFa = "شه‌نامه خراسان",
            regionNameFa = "خراسان رضوی",
            descriptionFa = "قبای فیروزه‌ای خراسان و توس با نقش شمسه و حاشیه زعفرانی",
            costGems = 46,
            requiredRegionId = "khorasan_razavi",
            motif = OutfitMotif.ISFAHAN_ROSETTE,
            jacketColor = 0xFF1B3B5A.toInt(),
            scarfColor = 0xFF00B4D8.toInt(),
            pantsColor = 0xFF222D3D.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFF8D5B34.toInt()
        ),
        PlayerSkin(
            id = "kohgiluyeh_dena",
            nameFa = "سوار دنا و یاسوج",
            regionNameFa = "کهگیلویه و بویراحمد",
            descriptionFa = "لباس سنتی زاگرس و دنا با شال فیروزه‌ای آبشار مارگون",
            costGems = 48,
            requiredRegionId = "kohgiluyeh",
            motif = OutfitMotif.SHIRAZ_CYPRESS,
            jacketColor = 0xFF1D4E4E.toInt(),
            scarfColor = 0xFF4CC9F0.toInt(),
            pantsColor = 0xFF2C2A29.toInt(),
            trimColor = 0xFFD8F3DC.toInt(),
            shoeColor = 0xFF6B4226.toInt()
        ),
        PlayerSkin(
            id = "lorestan_zagros",
            nameFa = "دلیر زاگرس لرستان",
            regionNameFa = "لرستان",
            descriptionFa = "چوغا و پوشش اصیل لرستان با حاشیه طلایی فلک‌الافلاک",
            costGems = 50,
            requiredRegionId = "lorestan",
            motif = OutfitMotif.AZERBAIJAN_EMBROIDERED,
            jacketColor = 0xFF3A5A40.toInt(),
            scarfColor = 0xFFF4A261.toInt(),
            pantsColor = 0xFF222831.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFF5C4033.toInt()
        )
    )

    fun getById(id: String): PlayerSkin = skins.find { it.id == id } ?: skins.first()

    fun regionalDefaultSkin(regionId: RegionId): PlayerSkin = when (regionId) {
        RegionId.ISFAHAN -> getById("isfahan_lapis")
        RegionId.YAZD -> getById("yazd_saffron")
        RegionId.SHIRAZ -> getById("shiraz_emerald")
        RegionId.GILAN -> getById("gilan_forest")
        RegionId.KHUZESTAN -> getById("khuzestan_noble")
        RegionId.KERMAN -> getById("kerman_citadel")
        RegionId.HORMOZGAN -> getById("hormozgan_bandari")
        RegionId.TEHRAN -> getById("tehran_modern")
        RegionId.ALBORZ -> getById("alborz_chalus")
        RegionId.KHORASAN_RAZAVI -> getById("khorasan_tus")
        RegionId.KOHGILUYEH -> getById("kohgiluyeh_dena")
        RegionId.LORESTAN -> getById("lorestan_zagros")
    }

    fun resolveEffectiveSkin(
        selectedSkinId: String,
        regionId: RegionId?,
        autoRegionalOutfit: Boolean
    ): PlayerSkin {
        if (autoRegionalOutfit && regionId != null) {
            return regionalDefaultSkin(regionId)
        }
        return getById(selectedSkinId)
    }
}

data class PlayerEntity(
    var x: Float = 64f,
    var y: Float = 360f,
    val width: Float = 30f,
    val height: Float = 46f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var isGrounded: Boolean = false,
    var wasGrounded: Boolean = false,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var landingTimer: Float = 0f,
    var animState: PlayerAnimState = PlayerAnimState.IDLE,
    var animTime: Float = 0f,
    var ridingPlatformVx: Float = 0f,
    var ridingPlatformVy: Float = 0f,
    var ridingPlatform: com.example.features.obstacles.PlatformRuntime? = null,
    var inSlowMud: Boolean = false,
    var canAirBoost: Boolean = true,
    var airBoostUsed: Boolean = false,
    var airTime: Float = 0f,
    var isBackflipping: Boolean = false,
    var backflipTimer: Float = 0f,
    var backflipAngleDeg: Float = 0f,
    var backflipDoneThisJump: Boolean = false,
    var attachedRopeId: String? = null,
    var ropeCooldownTimer: Float = 0f,
    var envLaunchNoCut: Boolean = false
) {
    fun resetTo(spawnX: Float, spawnY: Float) {
        x = spawnX
        y = spawnY
        vx = 0f
        vy = 0f
        facingRight = true
        isGrounded = false
        wasGrounded = false
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        dashTimer = 0f
        dashCooldown = 0f
        landingTimer = 0f
        animState = PlayerAnimState.IDLE
        animTime = 0f
        ridingPlatformVx = 0f
        ridingPlatformVy = 0f
        ridingPlatform = null
        inSlowMud = false
        canAirBoost = true
        airBoostUsed = false
        airTime = 0f
        isBackflipping = false
        backflipTimer = 0f
        backflipAngleDeg = 0f
        backflipDoneThisJump = false
        attachedRopeId = null
        ropeCooldownTimer = 0f
        envLaunchNoCut = false
    }
}
