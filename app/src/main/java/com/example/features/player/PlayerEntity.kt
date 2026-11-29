package com.example.features.player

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
    HORMOZGAN_BANDARI
}

data class PlayerSkin(
    val id: String,
    val nameFa: String,
    val regionNameFa: String,
    val descriptionFa: String,
    val costGems: Int,
    val requiredRegionId: String? = null,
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
            motif = OutfitMotif.KHUZESTAN_KEFFIYEH,
            jacketColor = 0xFFF4F1DE.toInt(),
            scarfColor = 0xFFE07A5F.toInt(),
            pantsColor = 0xFF3D405B.toInt(),
            trimColor = 0xFFF2CC8F.toInt(),
            shoeColor = 0xFF6D4C3D.toInt()
        ),
        PlayerSkin(
            id = "gilan_forest",
            nameFa = "سبزپوش گیلان",
            regionNameFa = "گیلان",
            descriptionFa = "الهام‌گرفته از جلیقه سنتی و چادرشب رنگارنگ جنگل‌های هیرکانی گیلان",
            costGems = 28,
            motif = OutfitMotif.GILAN_FLORAL_VEST,
            jacketColor = 0xFF2D6A4F.toInt(),
            scarfColor = 0xFFE63946.toInt(),
            pantsColor = 0xFF1B4332.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFF8D5B34.toInt()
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
            motif = OutfitMotif.HORMOZGAN_BANDARI,
            jacketColor = 0xFFEE9B00.toInt(),
            scarfColor = 0xFF0A9396.toInt(),
            pantsColor = 0xFF005F73.toInt(),
            trimColor = 0xFFAE2012.toInt(),
            shoeColor = 0xFFE9D8A6.toInt()
        )
    )

    fun getById(id: String): PlayerSkin = skins.find { it.id == id } ?: skins.first()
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
    var inSlowMud: Boolean = false,
    var canAirBoost: Boolean = true,
    var airBoostUsed: Boolean = false,
    var airTime: Float = 0f,
    var isBackflipping: Boolean = false,
    var backflipTimer: Float = 0f,
    var backflipAngleDeg: Float = 0f,
    var backflipDoneThisJump: Boolean = false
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
        inSlowMud = false
        canAirBoost = true
        airBoostUsed = false
        airTime = 0f
        isBackflipping = false
        backflipTimer = 0f
        backflipAngleDeg = 0f
        backflipDoneThisJump = false
    }
}
