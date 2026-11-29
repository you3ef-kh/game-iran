package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.GlassPanel
import com.example.ui.components.TopBarHeader
import com.example.ui.theme.DeepLapis
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary

@Composable
fun AboutScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue, DeepLapis)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopBarHeader(
            title = "درباره ما",
            subtitle = "معرفی بازی «ایرانگرد» و راه‌های ارتباط با سازنده",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = SaffronGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ایرانگرد (نسخه ${BuildConfig.VERSION_NAME})",
                            style = MaterialTheme.typography.titleLarge,
                            color = SaffronGold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "این بازی با هدف آشنایی بیشتر با ایران و معرفی بخش‌های مختلف کشورمان ساخته شده است.\n\nدر این بازی تلاش کرده‌ایم با ترکیب سرگرمی و ماجراجویی، فرصتی فراهم کنیم تا بازیکنان در کنار تجربه یک بازی جذاب، با استان‌ها، شهرها، جاذبه‌های طبیعی، مکان‌های تاریخی و ویژگی‌های فرهنگی مناطق مختلف ایران آشنا شوند.\n\nدر مسیر بازی، به نقاط مختلف ایران سفر می‌کنید، از چالش‌ها و موانع عبور می‌کنید و با محیط‌هایی الهام‌گرفته از طبیعت و فرهنگ مناطق گوناگون آشنا می‌شوید.\n\nامیدواریم این تجربه علاوه بر سرگرمی، باعث افزایش شناخت و علاقه شما به دیدن و کشف زیبایی‌های ایران شود.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SandCream
                    )
                }
            }

            item {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SaffronGold.copy(alpha = 0.55f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = TurquoiseLight,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "طراح و توسعه‌دهنده",
                            style = MaterialTheme.typography.titleLarge,
                            color = SaffronGold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "سازنده: یوسف خانی",
                        style = MaterialTheme.typography.titleMedium,
                        color = SandCream
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "برای ارسال پیشنهادها، گزارش اشکالات احتمالی یا همکاری می‌توانید مستقیماً از راه‌های زیر تماس بگیرید:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TurquoiseLight
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ContactActionCard(
                            icon = Icons.Default.Phone,
                            label = "شماره تماس",
                            value = "09167680121",
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:09167680121"))
                                try {
                                    context.startActivity(dialIntent)
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage("برنامه شماره‌گیر روی دستگاه یافت نشد: 09167680121")
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "about_phone_button"
                        )

                        ContactActionCard(
                            icon = Icons.Default.Email,
                            label = "ایمیل پشتیبانی",
                            value = "you3ef.kh@gmail.com",
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:you3ef.kh@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "بازخورد بازی ایرانگرد (${BuildConfig.VERSION_NAME})")
                                }
                                try {
                                    context.startActivity(emailIntent)
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage("برنامه ایمیل روی دستگاه یافت نشد: you3ef.kh@gmail.com")
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "about_email_button"
                        )
                    }
                }
            }

            item {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = EmeraldGarden,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "از همراهی شما سپاسگزاریم — نسخه عمومی ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SandCream
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactActionCard(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DeepLapisLight,
        border = BorderStroke(1.2.dp, TurquoisePrimary.copy(alpha = 0.6f)),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SaffronGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TurquoiseLight
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = SandCream
                )
            }
        }
    }
}
