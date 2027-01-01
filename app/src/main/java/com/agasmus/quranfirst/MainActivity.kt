package com.agasmus.quranfirst

import android.os.Bundle
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShieldMoon
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agasmus.quranfirst.application.onboarding.OnboardingCoordinator
import com.agasmus.quranfirst.data.local.PreferencesOnboardingRepository
import com.agasmus.quranfirst.navigation.StartDestination

private enum class AppScreen {
    WELCOME,
    ONBOARDING,
    DASHBOARD,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 26, 32)
        window.navigationBarColor = android.graphics.Color.rgb(8, 26, 32)
        setContent {
            MaterialTheme {
                QuranFirstApp()
            }
        }
    }
}

@Composable
private fun QuranFirstApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val onboardingCoordinator = remember {
        OnboardingCoordinator(PreferencesOnboardingRepository(context))
    }
    var screen by remember { mutableStateOf(AppScreen.WELCOME) }

    when (screen) {
        AppScreen.WELCOME -> WelcomeScreen(
            onContinue = {
                screen = when (onboardingCoordinator.startDestination()) {
                    StartDestination.ONBOARDING -> AppScreen.ONBOARDING
                    StartDestination.DASHBOARD -> AppScreen.DASHBOARD
                }
            },
        )

        AppScreen.ONBOARDING -> OnboardingScreen(
            onComplete = {
                onboardingCoordinator.completeOnboarding()
                screen = AppScreen.DASHBOARD
            },
        )

        AppScreen.DASHBOARD -> DashboardScreen()
    }
}

@Composable
private fun WelcomeScreen(onContinue: () -> Unit) {
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            BrandHeader()

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size(104.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = Mint,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(34.dp))
                Text(
                    text = "Make room for\nwhat matters.",
                    color = Color.White,
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Bangun kebiasaan membaca dan menghafal Al-Qur’an. Satu langkah kecil, setiap hari.",
                    color = SoftText,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Spacer(Modifier.height(28.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.ShieldMoon, null, tint = Mint)
                        Column {
                            Text("Your focus. Your journey.", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Privat, personal, dan dimulai dari perangkatmu.", color = SoftText, fontSize = 12.sp)
                        }
                    }
                }
            }

            Column {
                PrimaryButton(text = "Mulai perjalanan", onClick = onContinue)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "QURAN FIRST  •  A MORE INTENTIONAL DAY",
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OnboardingScreen(onComplete: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var currentStep by remember { mutableStateOf(0) }
    var usageAccessGranted by remember { mutableStateOf(hasUsageAccess(context)) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    LaunchedEffect(currentStep) {
        usageAccessGranted = hasUsageAccess(context)
        overlayGranted = Settings.canDrawOverlays(context)
    }

    val steps = listOf("Fokus", "Izin", "Aplikasi", "Durasi", "Review")
    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            BrandHeader()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PENGATURAN AWAL", color = Mint, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Text("Siapkan ruang untuk Quran.", color = Color.White, fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
                HorizontalOnboardingStepper(currentStep, steps)
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (currentStep) {
                        0 -> {
                            StepEyebrow("01 / FOCUS CONTROL")
                            Text("Fokus tanpa kehilangan kendali.", color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Quran First dirancang membantumu mengurangi gangguan saat waktu tilawah atau hafalan. Pembatasan aplikasi bekerja sebagai overlay di layar, bukan menangguhkan atau mengunci sistem Android.", color = SoftText, fontSize = 14.sp, lineHeight = 22.sp)
                            InfoLine("Kamu tetap mengendalikan perangkat dan pengaturan Android.")
                            InfoLine("Navigasi sistem, notifikasi, atau pencabutan izin dapat membatasi Focus Control.")
                            InfoLine("Fitur Quran tetap dapat digunakan meskipun Focus Control belum tersedia.")
                        }
                        1 -> {
                            StepEyebrow("02 / PERMISSIONS")
                            Text("Periksa akses perangkat.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Akses berikut adalah kandidat untuk pengujian Focus Control. Status diperiksa di perangkat; izin tidak akan diberikan otomatis.", color = SoftText, fontSize = 13.sp, lineHeight = 20.sp)
                            PermissionStatusCard("Usage Access", "Membantu aplikasi mengenali aplikasi yang sedang digunakan.", usageAccessGranted) {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                            PermissionStatusCard("Display over other apps", "Mengizinkan tampilan overlay di atas aplikasi lain.", overlayGranted) {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)))
                            }
                            Text("Kebutuhan akhir izin masih mengikuti validasi Focus Control pada perangkat.", color = SoftText, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        2 -> {
                            StepEyebrow("03 / APP SELECTION")
                            Text("Pilih aplikasi yang ingin dibatasi.", color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Pemilih aplikasi belum diaktifkan pada build ini. Daftar aplikasi dan mekanisme pemilihannya masih menunggu validasi kompatibilitas Android.", color = SoftText, fontSize = 14.sp, lineHeight = 22.sp)
                            InfoLine("Belum ada aplikasi yang dipilih.")
                            InfoLine("Quran First tidak akan mengklaim pembatasan aktif sebelum fitur ini benar-benar tersedia.")
                        }
                        3 -> {
                            StepEyebrow("04 / TEMPORARY ACCESS")
                            Text("Atur durasi akses sementara.", color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                            Text("Durasi akses sementara digunakan setelah aktivitas Quran berhasil diverifikasi. Pilihan durasi belum ditetapkan pada spesifikasi produk, jadi belum ada nilai yang bisa dipilih di build ini.", color = SoftText, fontSize = 14.sp, lineHeight = 22.sp)
                            InfoLine("Belum ada durasi yang dikonfigurasi.")
                            InfoLine("Timer tidak akan dimulai sebelum syarat pelepasan akses tervalidasi.")
                        }
                        else -> {
                            StepEyebrow("05 / REVIEW")
                            Text("Periksa pengaturan awalmu.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            ReviewStatus("Usage Access", if (usageAccessGranted) "Terdeteksi aktif" else "Belum aktif")
                            ReviewStatus("Display over other apps", if (overlayGranted) "Terdeteksi aktif" else "Belum aktif")
                            ReviewStatus("Aplikasi dibatasi", "Belum dikonfigurasi")
                            ReviewStatus("Durasi akses", "Belum dikonfigurasi")
                            Text("Focus Control belum dinyatakan siap. Kamu tetap bisa masuk dan menggunakan fitur Quran yang tersedia.", color = SoftText, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (currentStep > 0) {
                    Button(
                        onClick = { currentStep -= 1 },
                        modifier = Modifier.weight(0.9f).height(56.dp),
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White),
                    ) { Text("Kembali", fontWeight = FontWeight.SemiBold) }
                }
                Button(
                    onClick = { if (currentStep < steps.lastIndex) currentStep += 1 else onComplete() },
                    modifier = Modifier.weight(1.4f).height(56.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = DeepGreen),
                ) {
                    Text(if (currentStep == steps.lastIndex) "Masuk ke Quran First" else "Lanjut", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(8.dp))
                    Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
            Text("Langkah " + (currentStep + 1) + " dari " + steps.size, color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun HorizontalOnboardingStepper(currentStep: Int, steps: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            steps.forEachIndexed { index, _ ->
                Surface(
                    modifier = Modifier.size(27.dp),
                    shape = CircleShape,
                    color = when { index < currentStep -> Mint; index == currentStep -> Mint.copy(alpha = 0.22f); else -> Color.White.copy(alpha = 0.08f) },
                    border = BorderStroke(1.dp, if (index <= currentStep) Mint.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.18f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (index < currentStep) "✓" else (index + 1).toString(), color = if (index < currentStep) DeepGreen else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (index < steps.lastIndex) Box(modifier = Modifier.weight(1f).height(2.dp).background(if (index < currentStep) Mint else Color.White.copy(alpha = 0.15f)))
            }
        }
        Row {
            steps.forEachIndexed { index, label ->
                Text(label, modifier = Modifier.weight(1f), color = if (index == currentStep) Mint else SoftText.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal, textAlign = when (index) { 0 -> TextAlign.Start; steps.lastIndex -> TextAlign.End; else -> TextAlign.Center }, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StepEyebrow(text: String) {
    Text(text, color = Mint, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun InfoLine(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.CheckCircle, null, tint = Mint.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
        Text(text, color = SoftText, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun PermissionStatusCard(title: String, description: String, granted: Boolean, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(if (granted) "AKTIF" else "PERLU CEK", color = if (granted) Mint else Color(0xFFFFD28A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text(description, color = SoftText, fontSize = 11.sp, lineHeight = 16.sp)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(42.dp), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Mint)) {
                Text(if (granted) "Buka pengaturan" else "Periksa / aktifkan", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ReviewStatus(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = SoftText, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    return appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
}

@Composable
private fun OnboardingFeature(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Mint.copy(alpha = 0.13f),
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Mint)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = SoftText, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Icon(Icons.Filled.CheckCircle, null, tint = Mint.copy(alpha = 0.75f), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun DashboardScreen() {
    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            BrandHeader()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Assalamu’alaikum 👋", color = SoftText, fontSize = 14.sp)
                Text(
                    "Hari yang baik\nuntuk dekat dengan Quran.",
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PERJALANAN HARI INI", color = Mint, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Filled.AutoAwesome, null, tint = Mint, modifier = Modifier.size(18.dp))
                    }
                    Text("Mulai dari satu ayat.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Jadikan waktu bersama Al-Qur’an sebagai bagian paling bermakna dari harimu.",
                        color = SoftText,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                    PrimaryButton(text = "Mulai tilawah", onClick = { })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardMetric(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.MenuBook,
                    title = "Tilawah",
                    subtitle = "Siap dimulai",
                )
                DashboardMetric(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Timer,
                    title = "Focus",
                    subtitle = "Atur waktumu",
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                "Versi awal • Fitur perjalanan Quran akan hadir bertahap",
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DashboardMetric(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = Mint)
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = SoftText, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = Mint.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, Mint.copy(alpha = 0.25f)),
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.MenuBook, null, tint = Mint, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.size(11.dp))
        Column {
            Text("QURAN FIRST", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.8.sp)
            Text("A more intentional day", color = SoftText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Mint,
            contentColor = DeepGreen,
        ),
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.size(9.dp))
        Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.075f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.13f)), RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.035f), Color.White.copy(alpha = 0.005f)),
                ),
            )
            .then(Modifier)
            .padding(0.dp),
        content = content,
    )
}

@Composable
private fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF081A20),
                        Color(0xFF102C32),
                        Color(0xFF102C28),
                        Color(0xFF07171D),
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2DBE91).copy(alpha = 0.23f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.12f),
                    radius = size.minDimension * 0.65f,
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.88f, size.height * 0.12f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF427BCE).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.82f),
                    radius = size.minDimension * 0.58f,
                ),
                radius = size.minDimension * 0.58f,
                center = Offset(size.width * 0.05f, size.height * 0.82f),
            )
        }
        content()
    }
}

private val Mint = Color(0xFFB8F4D5)
private val DeepGreen = Color(0xFF08261F)
private val SoftText = Color(0xFFC1D1D0)
