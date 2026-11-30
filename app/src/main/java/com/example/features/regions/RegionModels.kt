package com.example.features.regions

import androidx.annotation.DrawableRes
import com.example.R

enum class RegionId(val id: String) {
    ISFAHAN("isfahan"),
    YAZD("yazd"),
    SHIRAZ("shiraz"),
    GILAN("gilan"),
    KHUZESTAN("khuzestan"),
    KERMAN("kerman"),
    HORMOZGAN("hormozgan"),
    TEHRAN("tehran"),
    ALBORZ("alborz"),
    KHORASAN_RAZAVI("khorasan_razavi"),
    KOHGILUYEH("kohgiluyeh"),
    LORESTAN("lorestan");

    companion object {
        fun fromId(id: String): RegionId = entries.find { it.id == id } ?: ISFAHAN
    }
}

data class RegionThemePalette(
    val skyTopColor: Int,
    val skyBottomColor: Int,
    val farMountainColor: Int,
    val midLandmarkColor: Int,
    val nearAccentColor: Int,
    val platformTopColor: Int,
    val platformBodyColor: Int,
    val platformTrimColor: Int,
    val hazardColor: Int,
    val badgeColorHex: Long
)

data class RegionInfo(
    val id: RegionId,
    val order: Int,
    val titleFa: String,
    val subtitleFa: String,
    val landmarksFa: List<String>,
    val mechanicsFa: List<String>,
    val isPlayableInMvp: Boolean,
    @DrawableRes val bannerRes: Int?,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val musicScaleMode: Int,
    val palette: RegionThemePalette
)

object RegionCatalog {
    val regions: List<RegionInfo> = listOf(
        RegionInfo(
            id = RegionId.ISFAHAN,
            order = 1,
            titleFa = "اصفهان",
            subtitleFa = "نصف جهان؛ پل‌های فیروزه‌ای و تله‌های کاشی‌کاری",
            landmarksFa = listOf("میدان نقش جهان", "سی‌وسه‌پل", "پل خواجو"),
            mechanicsFa = listOf("پل‌های متحرک", "سکوهای ناپایدار", "تله‌های زیرزمینی", "مسیرهای فریبنده"),
            isPlayableInMvp = true,
            bannerRes = R.drawable.img_isfahan_banner,
            mapXFraction = 0.40f,
            mapYFraction = 0.47f,
            musicScaleMode = 0,
            palette = RegionThemePalette(
                skyTopColor = 0xFF0E3B52.toInt(),
                skyBottomColor = 0xFF287D93.toInt(),
                farMountainColor = 0xFF195168.toInt(),
                midLandmarkColor = 0xFF134054.toInt(),
                nearAccentColor = 0xFF00A8B5.toInt(),
                platformTopColor = 0xFF00B4C5.toInt(),
                platformBodyColor = 0xFFC89F6E.toInt(),
                platformTrimColor = 0xFFF4A261.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF00A8B5
            )
        ),
        RegionInfo(
            id = RegionId.YAZD,
            order = 2,
            titleFa = "یزد",
            subtitleFa = "شهر بادگیرها؛ طوفان شن و دیوارهای خشتی",
            landmarksFa = listOf("بادگیرهای تاریخی", "خانه‌های خشتی", "کوچه‌های آشتی‌کنان"),
            mechanicsFa = listOf("جریان باد", "ریزش دیوار", "شن‌های متحرک", "سکوهای متغیر"),
            isPlayableInMvp = true,
            bannerRes = R.drawable.img_yazd_banner,
            mapXFraction = 0.55f,
            mapYFraction = 0.52f,
            musicScaleMode = 1,
            palette = RegionThemePalette(
                skyTopColor = 0xFF6B2D26.toInt(),
                skyBottomColor = 0xFFE07A3C.toInt(),
                farMountainColor = 0xFF8C432B.toInt(),
                midLandmarkColor = 0xFF6E3320.toInt(),
                nearAccentColor = 0xFFF4A261.toInt(),
                platformTopColor = 0xFFE8B06B.toInt(),
                platformBodyColor = 0xFFB06C3B.toInt(),
                platformTrimColor = 0xFFFFCA3A.toInt(),
                hazardColor = 0xFFD90429.toInt(),
                badgeColorHex = 0xFFF4A261
            )
        ),
        RegionInfo(
            id = RegionId.SHIRAZ,
            order = 3,
            titleFa = "شیراز",
            subtitleFa = "باغ‌های ارم و ستون‌های اسرارآمیز تخت جمشید",
            landmarksFa = listOf("تخت جمشید", "حافظیه", "باغ ارم"),
            mechanicsFa = listOf("ستون‌های متحرک", "سکوهای سقوط‌کننده", "تله‌های سنگی", "مسیرهای مخفی"),
            isPlayableInMvp = true,
            bannerRes = R.drawable.img_shiraz_banner,
            mapXFraction = 0.44f,
            mapYFraction = 0.73f,
            musicScaleMode = 2,
            palette = RegionThemePalette(
                skyTopColor = 0xFF2B193D.toInt(),
                skyBottomColor = 0xFF9E4770.toInt(),
                farMountainColor = 0xFF472856.toInt(),
                midLandmarkColor = 0xFF331D40.toInt(),
                nearAccentColor = 0xFF2A9D8F.toInt(),
                platformTopColor = 0xFF2A9D8F.toInt(),
                platformBodyColor = 0xFF8A8070.toInt(),
                platformTrimColor = 0xFFE9C46A.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF2A9D8F
            )
        ),
        RegionInfo(
            id = RegionId.GILAN,
            order = 4,
            titleFa = "گیلان",
            subtitleFa = "جنگل‌های هیرکانی، ماسوله پلکانی و قلعه رودخان",
            landmarksFa = listOf("جنگل هیرکانی", "ماسوله", "قلعه رودخان", "تالاب انزلی"),
            mechanicsFa = listOf("جریان آب", "سکوهای شناور", "شاخه‌های خم‌شونده"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.25f,
            mapYFraction = 0.14f,
            musicScaleMode = 3,
            palette = RegionThemePalette(
                skyTopColor = 0xFF173D2D.toInt(),
                skyBottomColor = 0xFF52B788.toInt(),
                farMountainColor = 0xFF2D6A4F.toInt(),
                midLandmarkColor = 0xFF1B4332.toInt(),
                nearAccentColor = 0xFF74C69D.toInt(),
                platformTopColor = 0xFF40916C.toInt(),
                platformBodyColor = 0xFF6B4F35.toInt(),
                platformTrimColor = 0xFFD8F3DC.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF40916C
            )
        ),
        RegionInfo(
            id = RegionId.KHUZESTAN,
            order = 5,
            titleFa = "خوزستان",
            subtitleFa = "کارون، سازه‌های آبی شوشتر و مجموعه تاریخی بهبهان",
            landmarksFa = listOf("نخلستان‌ها", "تالاب شادگان", "شوشتر", "ارجان و بهبهان"),
            mechanicsFa = listOf("جریان آب", "سکوهای شناور", "مجموعه بهبهان و حلقه ارجان"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.21f,
            mapYFraction = 0.58f,
            musicScaleMode = 4,
            palette = RegionThemePalette(
                skyTopColor = 0xFF164A6E.toInt(),
                skyBottomColor = 0xFFE9C46A.toInt(),
                farMountainColor = 0xFF2B6777.toInt(),
                midLandmarkColor = 0xFF1E556B.toInt(),
                nearAccentColor = 0xFF34A0A4.toInt(),
                platformTopColor = 0xFF34A0A4.toInt(),
                platformBodyColor = 0xFF9C6644.toInt(),
                platformTrimColor = 0xFFFFCA3A.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF34A0A4
            )
        ),
        RegionInfo(
            id = RegionId.KERMAN,
            order = 6,
            titleFa = "کرمان",
            subtitleFa = "ارگ بم، باغ شاهزاده ماهان و کلوت‌های کویر لوت",
            landmarksFa = listOf("ارگ بم", "ارگ راین", "باغ شاهزاده", "کلوت شهداد", "میمند"),
            mechanicsFa = listOf("طوفان شن", "فواره‌های باغ", "دیوارهای خشتی"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.68f,
            mapYFraction = 0.63f,
            musicScaleMode = 5,
            palette = RegionThemePalette(
                skyTopColor = 0xFF4A2511.toInt(),
                skyBottomColor = 0xFFE9A05B.toInt(),
                farMountainColor = 0xFF774936.toInt(),
                midLandmarkColor = 0xFF5C3317.toInt(),
                nearAccentColor = 0xFFF4A261.toInt(),
                platformTopColor = 0xFFDDA15E.toInt(),
                platformBodyColor = 0xFF9C6644.toInt(),
                platformTrimColor = 0xFFFEFAE0.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFFDDA15E
            )
        ),
        RegionInfo(
            id = RegionId.HORMOZGAN,
            order = 7,
            titleFa = "هرمزگان",
            subtitleFa = "بندر صیادی، جنگل حرا قشم، خاک سرخ هرمز و کیش",
            landmarksFa = listOf("اسکله صیادی", "جزیره قشم", "جزیره هرمز", "جزیره کیش"),
            mechanicsFa = listOf("موج دریا", "قایق‌های متحرک", "تورهای صیادی"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.64f,
            mapYFraction = 0.85f,
            musicScaleMode = 6,
            palette = RegionThemePalette(
                skyTopColor = 0xFF005F73.toInt(),
                skyBottomColor = 0xFF94D2BD.toInt(),
                farMountainColor = 0xFF0A9396.toInt(),
                midLandmarkColor = 0xFFAE2012.toInt(),
                nearAccentColor = 0xFFEE9B00.toInt(),
                platformTopColor = 0xFF0A9396.toInt(),
                platformBodyColor = 0xFF9B2226.toInt(),
                platformTrimColor = 0xFFE9D8A6.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFFEE9B00
            )
        ),
        RegionInfo(
            id = RegionId.TEHRAN,
            order = 8,
            titleFa = "تهران",
            subtitleFa = "پایتخت مدرن و تاریخی؛ برج میلاد، آزادی، گلستان تا قله توچال",
            landmarksFa = listOf("برج میلاد", "برج آزادی و مهرآباد", "کاخ گلستان", "دربند", "توچال"),
            mechanicsFa = listOf("ترافیک شهری و اتوبوس", "پرواز هواپیما", "تله‌کابین و صعود کوهستان"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.40f,
            mapYFraction = 0.29f,
            musicScaleMode = 7,
            palette = RegionThemePalette(
                skyTopColor = 0xFF1A2A4A.toInt(),
                skyBottomColor = 0xFF5FA8D3.toInt(),
                farMountainColor = 0xFF334E68.toInt(),
                midLandmarkColor = 0xFF243B53.toInt(),
                nearAccentColor = 0xFF48CAE4.toInt(),
                platformTopColor = 0xFF48CAE4.toInt(),
                platformBodyColor = 0xFF4A5568.toInt(),
                platformTrimColor = 0xFFFFCA3A.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF48CAE4
            )
        ),
        RegionInfo(
            id = RegionId.ALBORZ,
            order = 9,
            titleFa = "البرز",
            subtitleFa = "پیچ‌وخم‌های جاده چالوس، سد امیرکبیر و طبیعت طالقان",
            landmarksFa = listOf("جاده چالوس", "سد امیرکبیر", "کاخ شهرستانک", "طالقان"),
            mechanicsFa = listOf("جاده کوهستانی", "آسانسور سد", "حیات‌وحش البرز", "بادهای گردنه"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.29f,
            mapYFraction = 0.25f,
            musicScaleMode = 8,
            palette = RegionThemePalette(
                skyTopColor = 0xFF1B4965.toInt(),
                skyBottomColor = 0xFF7FD1AE.toInt(),
                farMountainColor = 0xFF2D6A4F.toInt(),
                midLandmarkColor = 0xFF1D4E56.toInt(),
                nearAccentColor = 0xFF52B788.toInt(),
                platformTopColor = 0xFF52B788.toInt(),
                platformBodyColor = 0xFF5D534A.toInt(),
                platformTrimColor = 0xFFE9C46A.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF52B788
            )
        ),
        RegionInfo(
            id = RegionId.KHORASAN_RAZAVI,
            order = 10,
            titleFa = "خراسان رضوی",
            subtitleFa = "آرامگاه فردوسی توس، کوهسنگی، بافت تاریخی مشهد و روستای کنگ",
            landmarksFa = listOf("آرامگاه فردوسی (توس)", "کوهسنگی", "بازار و میراث مشهد", "روستای پلکانی کنگ"),
            mechanicsFa = listOf("سکوهای پلکانی", "طاق‌های بازار", "کلید و دروازه سنگی"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.73f,
            mapYFraction = 0.27f,
            musicScaleMode = 9,
            palette = RegionThemePalette(
                skyTopColor = 0xFF1B3B5A.toInt(),
                skyBottomColor = 0xFFDFB87E.toInt(),
                farMountainColor = 0xFF4F5D75.toInt(),
                midLandmarkColor = 0xFF3A445D.toInt(),
                nearAccentColor = 0xFF00B4D8.toInt(),
                platformTopColor = 0xFF00B4D8.toInt(),
                platformBodyColor = 0xFFB8926A.toInt(),
                platformTrimColor = 0xFFFFD166.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF00B4D8
            )
        ),
        RegionInfo(
            id = RegionId.KOHGILUYEH,
            order = 11,
            titleFa = "کهگیلویه و بویراحمد",
            subtitleFa = "سرزمین آبشارهای یاسوج، سی‌سخت، دنا و آبشار باشکوه مارگون",
            landmarksFa = listOf("آبشار یاسوج", "تاکستان‌های سی‌سخت", "رشته‌کوه دنا", "آبشار مارگون"),
            mechanicsFa = listOf("مه‌پاش آبشار", "شاخه‌های جنگلی بلوط", "پرش‌های صخره‌ای و کل وحشی"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.32f,
            mapYFraction = 0.65f,
            musicScaleMode = 10,
            palette = RegionThemePalette(
                skyTopColor = 0xFF104547.toInt(),
                skyBottomColor = 0xFF97D8B2.toInt(),
                farMountainColor = 0xFF285943.toInt(),
                midLandmarkColor = 0xFF1E4438.toInt(),
                nearAccentColor = 0xFF4CC9F0.toInt(),
                platformTopColor = 0xFF4EA8DE.toInt(),
                platformBodyColor = 0xFF6B5B45.toInt(),
                platformTrimColor = 0xFFD8F3DC.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF4EA8DE
            )
        ),
        RegionInfo(
            id = RegionId.LORESTAN,
            order = 12,
            titleFa = "لرستان",
            subtitleFa = "دریاچه کیو، پل شاپوری، قلعه فلک‌الافلاک و آبشار بیشه",
            landmarksFa = listOf("دریاچه کیو", "پل شاپوری", "قلعه فلک‌الافلاک", "آبشار و راه‌آهن بیشه"),
            mechanicsFa = listOf("پل‌های سنگی باستان", "قطار کوهستانی زاگرس", "موج دریاچه و آبشار"),
            isPlayableInMvp = true,
            bannerRes = null,
            mapXFraction = 0.21f,
            mapYFraction = 0.42f,
            musicScaleMode = 11,
            palette = RegionThemePalette(
                skyTopColor = 0xFF22333B.toInt(),
                skyBottomColor = 0xFF76B4BD.toInt(),
                farMountainColor = 0xFF3A5A40.toInt(),
                midLandmarkColor = 0xFF4A4036.toInt(),
                nearAccentColor = 0xFFF4A261.toInt(),
                platformTopColor = 0xFF588157.toInt(),
                platformBodyColor = 0xFF8C6D4F.toInt(),
                platformTrimColor = 0xFFFFCA3A.toInt(),
                hazardColor = 0xFFE63946.toInt(),
                badgeColorHex = 0xFF588157
            )
        )
    )

    val playableRegions: List<RegionInfo> = regions.filter { it.isPlayableInMvp }

    fun getById(id: RegionId): RegionInfo = regions.first { it.id == id }
    fun getByIdString(id: String): RegionInfo = regions.find { it.id.id == id } ?: regions.first()
}
