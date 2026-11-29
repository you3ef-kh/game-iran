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

data class PlayerSkin(
    val id: String,
    val nameFa: String,
    val descriptionFa: String,
    val costGems: Int,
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
            descriptionFa = "هودی فیروزه‌ای مدرن با شال زعفرانی و حاشیه هندسی ایرانی",
            costGems = 0,
            jacketColor = 0xFF00A8B5.toInt(),
            scarfColor = 0xFFF4A261.toInt(),
            pantsColor = 0xFF1D3557.toInt(),
            trimColor = 0xFFFFCA3A.toInt(),
            shoeColor = 0xFFE76F51.toInt()
        ),
        PlayerSkin(
            id = "isfahan_lapis",
            nameFa = "لاجورد اصفهان",
            descriptionFa = "الهام‌گرفته از کاشی‌کاری‌های میدان نقش جهان",
            costGems = 8,
            jacketColor = 0xFF1B4965.toInt(),
            scarfColor = 0xFF5FA8D3.toInt(),
            pantsColor = 0xFF0E2F3D.toInt(),
            trimColor = 0xFFFFD166.toInt(),
            shoeColor = 0xFFF4A261.toInt()
        ),
        PlayerSkin(
            id = "yazd_saffron",
            nameFa = "زعفران کویر",
            descriptionFa = "رنگ‌های گرم خشت و آفتاب یزد برای ماجراجویی در طوفان شن",
            costGems = 15,
            jacketColor = 0xFFE76F51.toInt(),
            scarfColor = 0xFFFFCA3A.toInt(),
            pantsColor = 0xFF4A3728.toInt(),
            trimColor = 0xFFFFF8EE.toInt(),
            shoeColor = 0xFF264653.toInt()
        ),
        PlayerSkin(
            id = "shiraz_emerald",
            nameFa = "زمرد باغ ارم",
            descriptionFa = "پوشش سبز سرو شیراز با شال ارغوانی",
            costGems = 22,
            jacketColor = 0xFF2A9D8F.toInt(),
            scarfColor = 0xFFB56576.toInt(),
            pantsColor = 0xFF1F2D3D.toInt(),
            trimColor = 0xFFE9C46A.toInt(),
            shoeColor = 0xFFE76F51.toInt()
        ),
        PlayerSkin(
            id = "cyrus_gold",
            nameFa = "تندیس طلایی",
            descriptionFa = "لباس ویژه قهرمانان سه منطقه با رگه‌های زرین تخت جمشید",
            costGems = 30,
            jacketColor = 0xFFD4A373.toInt(),
            scarfColor = 0xFFE63946.toInt(),
            pantsColor = 0xFF2B2D42.toInt(),
            trimColor = 0xFFFFD700.toInt(),
            shoeColor = 0xFF8D99AE.toInt()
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
    var inSlowMud: Boolean = false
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
    }
}
