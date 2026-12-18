ءpackage com.omar.omardaily

import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class HomeSection(
    val icon: String,
    val title: String,
    val subtitle: String,
    val accent: Color
)

private val homeSections = listOf(
    HomeSection("◉", "الصلاة", "متابعة الصلوات وما يتفرع عنها", Color(0xFF6C63FF)),
    HomeSection("☾", "القرآن والأذكار", "الورد والأذكار في أوقاتها", Color(0xFF159A9C)),
    HomeSection("♡", "الإيمان والقلب", "النية والدعاء ومراجعة القلب", Color(0xFFE07A5F)),
    HomeSection("✦", "العلم والدراسة", "الدراسة والتعلم والتطوير المستقل", Color(0xFF3D7EFF)),
    HomeSection("⌁", "الصحة والعناية", "النوم والغذاء والنظافة والنشاط", Color(0xFF4CAF70)),
    HomeSection("▦", "التنظيم والإنجاز", "التجهيز والترتيب وإنجاز الأعمال", Color(0xFFB7791F)),
    HomeSection("♧", "العلاقات والمجتمع", "التواصل وبناء العلاقات والمحافظة عليها", Color(0xFF9B59B6)),
    HomeSection("◇", "النشاط والحياة", "الأنشطة والترويح وتجديد النشاط", Color(0xFFCE5A8D))
)

@Composable
private fun AppTheme(content: @Composable () -> Unit) {
    val light = lightColorScheme(
        primary = Color(0xFF4C3BCF),
        secondary = Color(0xFF159A9C),
        background = Color(0xFFF7F7FB),
        surface = Color.White
    )
    MaterialTheme(colorScheme = light, content = content)
}

@Composable
private fun OpeningScreen(onStart: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(180),
        label = "startScale"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.splash_omar),
            contentDescription = "واجهة البداية",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // زر فعلي فوق زر "المتابعة اليومية" المرسوم في الخلفية.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight * 0.115f)
                .align(Alignment.BottomCenter)
                .offset(y = -(maxHeight * 0.105f))
                .padding(horizontal = maxWidth * 0.16f)
                .scale(scale)
                .clickable {
                    pressed = true
                    onStart()
                }
        )
    }
}

@Composable
private fun HomeScreen(onSectionClick: (HomeSection) -> Unit) {
    var showToday by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("السلام عليكم 👋", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text("ماذا نتابع الآن؟", fontSize = 29.sp, fontWeight = FontWeight.Black)
            Text(
                "التطبيق يفتح لك ما يناسب وقتك بدل أن يضع يومك كله أمامك دفعة واحدة.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        item {
            CurrentMomentCard(onClick = { showToday = !showToday }, expanded = showToday)
        }

        item {
            Text("مساحات المتابعة", fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
        }

        items(homeSections) { section ->
            HomeSectionCard(section, onClick = { onSectionClick(section) })
        }

        item {
            NightReviewCard()
        }
    }
}

@Composable
private fun CurrentMomentCard(onClick: () -> Unit, expanded: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF17123D))
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("الآن", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("✦", color = Color(0xFFB7AEFF), fontSize = 22.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text("مساحة المتابعة الحالية", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(
                if (expanded) "هنا ستظهر لاحقًا الصلاة أو الذكر أو المهمة المرتبطة بالوقت الحالي." else "اضغط للدخول إلى ما يناسب هذه اللحظة.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

@Composable
private fun HomeSectionCard(section: HomeSection, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = section.accent.copy(alpha = 0.12f)) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Text(section.icon, color = section.accent, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(section.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(section.subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp)
            }
            Text("‹", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NightReviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0EEF9))
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("🌙 مراجعة اليوم", fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text(
                "في الليل تتجمع المحاور المرنة: الدراسة، العلاقات، النشاط، النية، القلب، والانطباع عن اليوم — في مراجعة قصيرة وذكية.",
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

@Composable
private fun MainApp() {
    var tab by remember { mutableStateOf(0) }
    var openingDone by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf<HomeSection?>(null) }

    AnimatedVisibility(
        visible = !openingDone,
        exit = fadeOut(tween(450)) + scaleIn(tween(450), initialScale = 1.04f)
    ) {
        OpeningScreen { openingDone = true }
    }

    AnimatedVisibility(
        visible = openingDone,
        enter = fadeIn(tween(600)) + slideInHorizontally(tween(650, easing = FastOutSlowInEasing)) { it / 3 }
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf("الرئيسية", "السجل", "التحليل", "الإعدادات").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Text(listOf("⌂", "▣", "✦", "⚙")[index], fontSize = 20.sp) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    0 -> HomeScreen { selectedSection = it }
                    1 -> ArchivePlaceholder()
                    2 -> AnalysisPlaceholder()
                    3 -> SettingsPlaceholder()
                }

                AnimatedVisibility(
                    visible = selectedSection != null,
                    enter = fadeIn(tween(250)) + scaleIn(tween(300), initialScale = 0.96f),
                    exit = fadeOut(tween(180))
                ) {
                    selectedSection?.let { SectionPreview(it) { selectedSection = null } }
                }
            }
        }
    }
}

@Composable
private fun SectionPreview(section: HomeSection, onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            TextButton(onClick = onBack) { Text("رجوع") }
            Spacer(Modifier.height(18.dp))
            Text(section.icon, fontSize = 38.sp, color = section.accent)
            Text(section.title, fontSize = 31.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
            Text(section.subtitle, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(28.dp))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("هذه هي بوابة المحور", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "التفرعات الفعلية ستُبنى هنا في المرحلة القادمة: لا تظهر إلا الأسئلة المناسبة لما اختاره المستخدم.",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchivePlaceholder() = Placeholder("السجل", "سنحوّله إلى أرشيف هرمي: سنة ← شهر ← يوم.")

@Composable
private fun AnalysisPlaceholder() = Placeholder("التحليل", "هنا ستظهر التقييمات والاتجاهات اليومية والأسبوعية والشهرية.")

@Composable
private fun SettingsPlaceholder() = Placeholder("الإعدادات", "هنا سيصبح التطبيق شخصيًا لأي مستخدم: الاسم، الموقع، الحالة، التنبيهات والأمان.")

@Composable
private fun Placeholder(title: String, description: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(60.dp))
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(12.dp))
        Text(description, fontSize = 16.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        setContent { AppTheme { MainApp() } }
    }
}
