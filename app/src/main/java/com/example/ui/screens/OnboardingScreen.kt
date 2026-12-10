package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestBright
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    val primaryIcon: ImageVector,
    val secondaryIcon: ImageVector
)

@Composable
fun GateOnboardingScreen(
    onFinished: () -> Unit
) {
    val colors = GateThemeColors.current
    val scope = rememberCoroutineScope()

    val pages = remember {
        listOf(
            OnboardingPage(
                badge = "Order & Survei Lapangan",
                title = "Kelola Proyek Folding Gate Lebih Presisi",
                description = "Catat order pelanggan, atur pemegang proyek & tim pekerja, lengkapi sketsa ukuran real-time dan multi-foto progres.",
                highlights = listOf("Sketsa ukuran animatif", "Kontak WhatsApp langsung"),
                primaryIcon = Icons.Rounded.Architecture,
                secondaryIcon = Icons.Rounded.Engineering
            ),
            OnboardingPage(
                badge = "Stok Bahan & Upah Tim",
                title = "Pantau Stok, Gaji & Kasbon Tanpa Rumit",
                description = "Dapatkan peringatan stok menipis otomatis serta catat upah harian, borongan, dan potongan kasbon secara terhubung.",
                highlights = listOf("Notifikasi stok kritis", "Sinkron dengan keuangan"),
                primaryIcon = Icons.Rounded.Inventory2,
                secondaryIcon = Icons.Rounded.Payments
            ),
            OnboardingPage(
                badge = "Keuangan & 100% Offline",
                title = "Laporan Laba Rugi Aman di Perangkat",
                description = "Pantau arus kas harian, ekspor PDF & Excel profesional, serta backup data offline tanpa memerlukan internet atau server.",
                highlights = listOf("Ekspor PDF & Excel", "Privasi offline dengan PIN & Biometrik"),
                primaryIcon = Icons.Rounded.AccountBalanceWallet,
                secondaryIcon = Icons.Rounded.Shield
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (colors.isOledDark) {
                        listOf(GateForestDark, Color(0xFF071A12), colors.background)
                    } else {
                        listOf(GateForestDark, GateForestMid, colors.background)
                    }
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Brand + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = GateForestDark.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.2f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_splash_logo),
                            contentDescription = "Logo GATE",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(36.dp)
                                .padding(6.dp)
                        )
                    }
                    Text(
                        text = "GATE.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GateWhite
                    )
                }

                TextButton(
                    onClick = onFinished,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Lewati",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = GateWhite.copy(alpha = 0.86f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                OnboardingPageView(
                    page = page,
                    pageIndex = pageIndex
                )
            }

            // Bottom Indicator & CTA Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Animated Page Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { idx ->
                        val selected = pagerState.currentPage == idx
                        val pillWidth by animateDpAsState(
                            targetValue = if (selected) 28.dp else 8.dp,
                            animationSpec = spring(),
                            label = "indicator_width"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(
                                    if (selected) GateEmerald else colors.textSecondary.copy(alpha = 0.35f)
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinished()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .animateContentSize()
                        .testTag("onboarding_next_button")
                ) {
                    AnimatedContent(
                        targetState = isLastPage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "onboarding_cta_text"
                    ) { last ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (last) "Mulai Sekarang" else "Lanjut",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageView(
    page: OnboardingPage,
    pageIndex: Int
) {
    val colors = GateThemeColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_float_$pageIndex")
    val floatScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Modern Geometric Vector Illustration Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            GateForestDark.copy(alpha = 0.94f),
                            GateForestMid.copy(alpha = 0.9f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Decorative geometric blueprint grid & folding gate accents
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GateEmerald.copy(alpha = 0.25f), Color.Transparent)
                    ),
                    radius = size.minDimension * 0.56f,
                    center = Offset(size.width * 0.5f, size.height * 0.48f)
                )

                val gridColor = GateWhite.copy(alpha = 0.08f)
                val step = 42f
                var x = step
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }

                when (pageIndex) {
                    0 -> {
                        // Stylized Folding Gate frame + slats
                        val rectW = size.width * 0.54f
                        val rectH = size.height * 0.54f
                        val left = (size.width - rectW) / 2f
                        val top = (size.height - rectH) / 2f
                        drawRoundRect(
                            color = GateEmerald.copy(alpha = 0.65f),
                            topLeft = Offset(left, top),
                            size = Size(rectW, rectH),
                            cornerRadius = CornerRadius(18f, 18f),
                            style = Stroke(width = 3f)
                        )
                        val slats = 5
                        val slatStep = rectW / slats
                        for (i in 1 until slats) {
                            drawLine(
                                color = GateWhite.copy(alpha = 0.25f),
                                start = Offset(left + slatStep * i, top + 8f),
                                end = Offset(left + slatStep * i, top + rectH - 8f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                            )
                        }
                    }

                    1 -> {
                        // Stylized Material Bars & Payroll Nodes
                        val barW = 26f
                        val baseY = size.height * 0.78f
                        val heights = listOf(64f, 110f, 84f, 132f)
                        heights.forEachIndexed { idx, h ->
                            val bx = size.width * 0.26f + idx * (barW + 24f)
                            drawRoundRect(
                                color = if (idx == 3) GateEmerald.copy(alpha = 0.8f) else GateWhite.copy(alpha = 0.24f),
                                topLeft = Offset(bx, baseY - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    else -> {
                        // Stylized Rising Cashflow Arc & Concentric Offline Shield Rings
                        drawCircle(
                            color = GateEmerald.copy(alpha = 0.35f),
                            radius = size.minDimension * 0.32f,
                            style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                        )
                        drawCircle(
                            color = GateWhite.copy(alpha = 0.18f),
                            radius = size.minDimension * 0.43f,
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
            }

            // Center Floating Dual Icon Cards
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    color = GateForestDark.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, GateEmerald.copy(alpha = 0.7f)),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .size(92.dp)
                        .scale(floatScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = page.primaryIcon,
                            contentDescription = null,
                            tint = GateEmerald,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Surface(
                    color = GateEmerald,
                    shape = CircleShape,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(start = 74.dp, top = 74.dp)
                        .size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = page.secondaryIcon,
                            contentDescription = null,
                            tint = GateCharcoal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Text Card Content
        Surface(
            color = colors.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.outline),
            shadowElevation = if (colors.isOledDark) 0.dp else 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = colors.emeraldSoft,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = page.badge,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.accentGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    page.highlights.forEachIndexed { idx, item ->
                        if (idx > 0) Spacer(Modifier.width(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = GateForestBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
