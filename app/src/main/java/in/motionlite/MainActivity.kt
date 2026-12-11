package `in`.motionlite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.motionlite.ui.theme.MotionLiteTheme

private val Moss = Color(0xFF526B45)
private val MossDark = Color(0xFF263B2B)
private val Sage = Color(0xFFDCE8D4)
private val Parchment = Color(0xFFF6F7F1)
private val Ink = Color(0xFF18231B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MotionLiteTheme {
                MotionLiteApp()
            }
        }
    }
}

private enum class Screen { Login, Home, Series, Instructions, Test, Result }

private data class TestItem(
    val title: String,
    val subtitle: String,
    val duration: String,
    val questions: Int,
    val status: String
)

private val previewTests = listOf(
    TestItem("JEE Main Mock Test 01", "Full syllabus · Physics, Chemistry, Mathematics", "3 hours", 90, "Available"),
    TestItem("JEE Main Mock Test 02", "Full syllabus · Physics, Chemistry, Mathematics", "3 hours", 90, "Upcoming"),
    TestItem("Part Test 01", "Physics and Mathematics", "90 minutes", 45, "Available")
)

@Composable
private fun MotionLiteApp() {
    var screen by remember { mutableStateOf(Screen.Login) }
    var selectedTest by remember { mutableStateOf(previewTests.first()) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }

    Surface(color = MaterialTheme.colorScheme.background) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(180)) + slideInHorizontally { it / 18 }) togetherWith
                    (fadeOut(tween(120)) + slideOutHorizontally { -it / 24 })
            },
            label = "screen-transition"
        ) { target ->
            when (target) {
                Screen.Login -> LoginScreen(onContinue = { screen = Screen.Home })
                Screen.Home -> HomeScreen(
                    onOpenSeries = { screen = Screen.Series },
                    onSignOut = { screen = Screen.Login }
                )
                Screen.Series -> SeriesScreen(
                    onBack = { screen = Screen.Home },
                    onSelect = {
                        selectedTest = it
                        screen = Screen.Instructions
                    }
                )
                Screen.Instructions -> InstructionsScreen(
                    test = selectedTest,
                    onBack = { screen = Screen.Series },
                    onStart = {
                        questionIndex = 0
                        answered = 0
                        screen = Screen.Test
                    }
                )
                Screen.Test -> TestScreen(
                    questionIndex = questionIndex,
                    onAnswer = { answered = maxOf(answered, questionIndex + 1) },
                    onNavigate = { questionIndex = it.coerceIn(0, 4) },
                    onNext = {
                        if (questionIndex >= 4) screen = Screen.Result
                        else questionIndex += 1
                    },
                    onSubmit = { screen = Screen.Result },
                    onExit = { screen = Screen.Instructions }
                )
                Screen.Result -> ResultScreen(
                    answered = answered,
                    onDone = { screen = Screen.Home }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    var mobile by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Moss),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            }
            Text("Motion Lite", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MossDark)
            Text("Your exams. Nothing else.", style = MaterialTheme.typography.titleMedium, color = Moss)
            Spacer(Modifier.height(8.dp))
            Text("Sign in", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Use your Motion Learning account to access your test series.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it.filter(Char::isDigit).take(10) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mobile number") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(20.dp)
            )
            Button(
                onClick = onContinue,
                enabled = mobile.length == 10,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Moss)
            ) {
                Text("Continue", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
            Text(
                "UI preview · Live Motion authentication is not connected yet.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (onBack != null) {
                        androidx.compose.material3.IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) { content() }
    }
}

@Composable
private fun HomeScreen(onOpenSeries: () -> Unit, onSignOut: () -> Unit) {
    AppScaffold("Motion Lite") {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = MossDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("YOUR LEARNING SPACE", color = Sage, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text("Ready for your next test?", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Pick up where your preparation matters.", color = Color(0xFFD8E3D5))
                        FilledTonalButton(onClick = onOpenSeries, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Sage, contentColor = MossDark)) {
                            Text("Explore test series")
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
            item { Text("My Exams", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
            item {
                FeatureCard(
                    icon = Icons.Rounded.Assignment,
                    title = "Test Series",
                    description = "Mock tests, part tests and scheduled exams",
                    action = "Open test series",
                    onClick = onOpenSeries
                )
            }
            item {
                FeatureCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "My test attempts",
                    description = "Your completed attempts and results",
                    action = "View attempts",
                    onClick = onOpenSeries
                )
            }
            item {
                FilledTonalButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign out")
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Sage), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MossDark)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(action, style = MaterialTheme.typography.labelLarge, color = Moss, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Moss)
        }
    }
}

@Composable
private fun SeriesScreen(onBack: () -> Unit, onSelect: (TestItem) -> Unit) {
    AppScaffold("Test Series", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Your enrolled exams", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Choose a test to view its instructions.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
            }
            items(previewTests) { test ->
                Card(
                    onClick = { if (test.status == "Available") onSelect(test) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(test.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            StatusPill(test.status)
                        }
                        Text(test.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            MetaItem(Icons.Rounded.Timer, test.duration)
                            MetaItem(Icons.Rounded.Quiz, "${test.questions} questions")
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (test.status == "Available") "View instructions" else "Not available", color = Moss, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Moss, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            item {
                Text("Preview data only. Actual test-series data will load after the Motion API is integrated.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    val color = if (text == "Available") Moss else Color(0xFF8A6A35)
    Box(Modifier.clip(CircleShape).background(if (text == "Available") Sage else Color(0xFFF3E9D5)).padding(horizontal = 11.dp, vertical = 6.dp)) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetaItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = Moss, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InstructionsScreen(test: TestItem, onBack: () -> Unit, onStart: () -> Unit) {
    AppScaffold("Instructions", onBack) {
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(test.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetaItem(Icons.Rounded.Timer, test.duration)
                    MetaItem(Icons.Rounded.Quiz, "${test.questions} questions")
                    MetaItem(Icons.Rounded.CheckCircle, "Read all instructions before starting")
                }
            }
            Text("Before you begin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            listOf(
                "Keep a stable internet connection throughout the test.",
                "Your answers should be saved before you submit.",
                "Use the question palette to review unanswered questions.",
                "Submit only when you have finished your attempt."
            ).forEachIndexed { index, line ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Sage), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", color = MossDark, fontWeight = FontWeight.Bold)
                    }
                    Text(line, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.weight(1f))
            Text("The exam engine is a UI preview. Live question retrieval, answer saving and submission are not connected.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Moss)) {
                Text("Start preview")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestScreen(
    questionIndex: Int,
    onAnswer: () -> Unit,
    onNavigate: (Int) -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    var selected by remember(questionIndex) { mutableIntStateOf(-1) }
    var markedForReview by remember(questionIndex) { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    val sectionNames = listOf("Physics A", "Physics B", "Chemistry A", "Chemistry B", "Mathematics")
    var selectedSection by remember { mutableIntStateOf(0) }
    val options = listOf("Option A", "Option B", "Option C", "Option D")
    val paletteScroll = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    androidx.compose.material3.IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit preview")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("PRACTICE SESSION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.1.sp)
                        Text("Preview mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { showSubmitDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) { Text("Finish") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sectionNames.forEachIndexed { index, name ->
                        val active = selectedSection == index
                        Surface(
                            onClick = { selectedSection = index },
                            shape = RoundedCornerShape(50),
                            color = if (active) Moss else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = if (active) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                name,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(paletteScroll).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    repeat(5) { index ->
                        val isCurrent = index == questionIndex
                        val isAnswered = index < questionIndex
                        Surface(
                            onClick = { onNavigate(index) },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> Moss
                                isAnswered -> Sage
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = if (isCurrent) androidx.compose.foundation.BorderStroke(2.dp, MossDark) else null
                        ) {
                            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "${index + 1}",
                                    color = when {
                                        isCurrent -> Color.White
                                        isAnswered -> MossDark
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onNavigate((questionIndex - 1).coerceAtLeast(0)) },
                            enabled = questionIndex > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Previous") }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { markedForReview = !markedForReview },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text(if (markedForReview) "Marked ✓" else "Mark for review") }
                    }
                    Button(
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Moss)
                    ) {
                        Text(if (questionIndex == 4) "Save & finish preview" else "Save & next", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 18.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Question ${questionIndex + 1} of 5", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Single correct answer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill(if (markedForReview) "Review" else "Practice")
                }
                Spacer(Modifier.height(12.dp))
                LinearProgress(questionIndex + 1, 5)
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("QUESTION", style = MaterialTheme.typography.labelSmall, color = Moss, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text(
                            "The actual Motion question content will appear here after the exam API is connected.",
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 27.sp
                        )
                    }
                }
            }
            item {
                Text("Select one option", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            items(options.size) { index ->
                val selectedNow = selected == index
                val shape by animateDpAsState(if (selectedNow) 20.dp else 16.dp, spring(stiffness = Spring.StiffnessMedium), label = "answer-shape")
                val container by animateColorAsState(
                    if (selectedNow) Sage else MaterialTheme.colorScheme.surfaceContainerLow,
                    label = "answer-container"
                )
                Surface(
                    onClick = { selected = index; onAnswer() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(shape),
                    color = container,
                    border = androidx.compose.foundation.BorderStroke(
                        if (selectedNow) 1.6.dp else 1.dp,
                        if (selectedNow) Moss else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(if (selectedNow) Moss else MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(('A' + index).toString(), color = if (selectedNow) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(optionLabel(index), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        if (selectedNow) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Moss)
                    }
                }
            }
            item {
                Text(
                    "This is a visual preview. Answers, section changes and submission are not yet connected to Motion's live exam service.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showSubmitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Finish practice preview?") },
            text = { Text("This will end the local preview. It will not submit anything to Motion.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showSubmitDialog = false; onSubmit() }) {
                    Text("Finish preview")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Continue")
                }
            }
        )
    }
}

private fun optionLabel(index: Int): String = "Sample answer option ${('A' + index)}"

@Composable
private fun LinearProgress(current: Int, total: Int) {
    Row(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Sage)) {
        Box(Modifier.fillMaxWidth(current.toFloat() / total).height(8.dp).clip(CircleShape).background(Moss))
    }
}

@Composable
private fun ResultScreen(answered: Int, onDone: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(Sage), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Moss, modifier = Modifier.size(42.dp))
            }
            Text("Preview submitted", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("You selected an answer ${answered} times in this local preview.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Official scoring and result analysis will come from the Motion test service.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Moss)) {
                Text("Back to My Exams")
            }
        }
    }
}
