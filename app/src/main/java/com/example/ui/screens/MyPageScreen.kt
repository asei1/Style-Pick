package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.OutfitPostEntity
import com.example.ui.viewmodel.FashionViewModel
import com.example.ui.viewmodel.GeminiUIState
import com.example.ui.viewmodel.WeatherUIState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPageScreen(
    viewModel: FashionViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    val posts by viewModel.outfitPosts.collectAsState()
    val weatherState by viewModel.weatherState.collectAsState()
    val geminiState by viewModel.geminiState.collectAsState()

    var showAddDiaryDialog by remember { mutableStateOf(false) }

    // Statistics
    val totalLogs = posts.size
    val averageSatisfaction = if (posts.isNotEmpty()) {
        posts.map { it.satisfaction }.average()
    } else {
        0.0
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "My Page",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "마이 페이지 & 코디 일기",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Profile Settings Card
            item {
                ProfileSettingsCard(
                    currentGender = profile.gender,
                    currentAgeGroup = profile.ageGroup,
                    onProfileUpdate = { gender, age ->
                        viewModel.updateProfile(gender, age)
                        Toast.makeText(context, "추천 타겟 프로필이 업데이트되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // 1.5. Theme Settings Card
            item {
                ThemeSettingsCard(
                    currentThemeMode = profile.themeMode,
                    onThemeUpdate = { themeMode ->
                        viewModel.updateThemeMode(themeMode)
                        Toast.makeText(context, "화면 테마가 변경되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // 2. Diary Stats Row
            item {
                DiaryStatsSection(
                    totalLogs = totalLogs,
                    avgSatisfaction = averageSatisfaction
                )
            }

            // 3. Section Header for Outfit Diary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👚 내 코디 다이어리",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Button(
                        onClick = { showAddDiaryDialog = true },
                        modifier = Modifier.testTag("add_diary_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditCalendar,
                            contentDescription = "Add Diary Entry",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "오늘의 옷 기록", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 4. List of Outfit Posts
            if (posts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.HistoryEdu,
                                contentDescription = "No posts",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "아직 기록된 코디 일기가 없습니다.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "위의 '오늘의 옷 기록' 버튼을 눌러 오늘 입은 나만의 옷과 날씨, 만족도를 기록해 소중한 나만의 패션 캘린더를 완성해 보세요!",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    OutfitDiaryCardItem(
                        post = post,
                        onDeleteClick = {
                            viewModel.deleteOutfitDiary(post.id)
                            Toast.makeText(context, "기록이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        if (showAddDiaryDialog) {
            AddOutfitDiaryDialog(
                weatherState = weatherState,
                geminiState = geminiState,
                onDismiss = { showAddDiaryDialog = false },
                onAdd = { date, temp, weather, top, bottom, outer, footwear, accessory, memo, satisfaction ->
                    viewModel.registerOutfitDiary(
                        date = date,
                        temp = temp,
                        weatherDesc = weather,
                        top = top,
                        bottom = bottom,
                        outer = outer,
                        footwear = footwear,
                        accessory = accessory,
                        memo = memo,
                        satisfaction = satisfaction
                    )
                    showAddDiaryDialog = false
                    Toast.makeText(context, "오늘의 코디 일기가 성공적으로 저장되었습니다!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun ProfileSettingsCard(
    currentGender: String,
    currentAgeGroup: String,
    onProfileUpdate: (gender: String, age: String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "🎯 AI 추천 프로필 구성",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "성별과 연령대를 변경하시면 AI가 실시간 옷차림 추천 생성 시 타겟 패션 스타일에 완벽 반영합니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Gender Segment
            Text(
                text = "성별",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val genders = listOf("남성", "여성", "기타")
                genders.forEach { gender ->
                    val selected = currentGender == gender
                    FilterChip(
                        selected = selected,
                        onClick = { onProfileUpdate(gender, currentAgeGroup) },
                        label = { Text(gender) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gender_chip_$gender")
                    )
                }
            }

            // Age Group Segment
            Text(
                text = "연령대",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val ageGroups = listOf("10대", "20대", "30대", "40대 이상")
                ageGroups.forEach { age ->
                    val selected = currentAgeGroup == age
                    FilterChip(
                        selected = selected,
                        onClick = { onProfileUpdate(currentGender, age) },
                        label = { Text(age) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("age_chip_$age")
                    )
                }
            }
        }
    }
}

@Composable
fun DiaryStatsSection(
    totalLogs: Int,
    avgSatisfaction: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "누적 기록 수",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalLogs 개",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "평균 코디 만족도",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (totalLogs > 0) String.format("%.1f", avgSatisfaction) else "0.0",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun OutfitDiaryCardItem(
    post: OutfitPostEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = post.date,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${post.weatherDescription} · ${post.temperature.toInt()}°C",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Star rating display
                    Row {
                        for (i in 1..5) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "*",
                                tint = if (i <= post.satisfaction) Color(0xFFFFB300) else Color.LightGray.copy(alpha = 0.4f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("delete_diary_entry_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete log",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clothes layout inside Polaroid style content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiaryDetailLine(emoji = "👕", label = "상의", value = post.top)
                DiaryDetailLine(emoji = "👖", label = "하의", value = post.bottom)
                if (post.outer.isNotEmpty()) {
                    DiaryDetailLine(emoji = "🧥", label = "아우터", value = post.outer)
                }
                if (post.footwear.isNotEmpty()) {
                    DiaryDetailLine(emoji = "👟", label = "신발", value = post.footwear)
                }
                if (post.accessory.isNotEmpty()) {
                    DiaryDetailLine(emoji = "👜", label = "소품", value = post.accessory)
                }
            }

            if (post.memo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "✍️ 기록: ${post.memo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun DiaryDetailLine(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.width(36.dp)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOutfitDiaryDialog(
    weatherState: WeatherUIState,
    geminiState: GeminiUIState,
    onDismiss: () -> Unit,
    onAdd: (
        date: String,
        temperature: Float,
        weatherDesc: String,
        top: String,
        bottom: String,
        outer: String,
        footwear: String,
        accessory: String,
        memo: String,
        satisfaction: Int
    ) -> Unit
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
    var date by remember { mutableStateOf(sdf.format(Date())) }
    
    // Auto-populate from weather state
    val defaultTemp = if (weatherState is WeatherUIState.Success) weatherState.temp else 20f
    val defaultWeather = if (weatherState is WeatherUIState.Success) {
        val codeDesc = when (weatherState.weatherCode) {
            0 -> "맑음"
            1, 2, 3 -> "흐림"
            45, 48 -> "안개"
            51, 53, 55 -> "이슬비"
            61, 63, 65 -> "비"
            71, 73, 75 -> "눈"
            80, 81, 82 -> "소나기"
            95, 96, 99 -> "뇌우"
            else -> "흐림"
        }
        "$codeDesc (${weatherState.temp.toInt()}°C)"
    } else {
        "맑음 (20°C)"
    }

    var temperatureInput by remember { mutableStateOf(defaultTemp.toString()) }
    var weatherDescInput by remember { mutableStateOf(defaultWeather) }

    // Auto-populate from active Gemini suggestion if available
    val prefillTop = if (geminiState is GeminiUIState.Success) geminiState.top else ""
    val prefillBottom = if (geminiState is GeminiUIState.Success) geminiState.bottom else ""
    val prefillOuter = if (geminiState is GeminiUIState.Success) geminiState.outer else ""
    val prefillFootwear = if (geminiState is GeminiUIState.Success) geminiState.footwear else ""
    val prefillAccessory = if (geminiState is GeminiUIState.Success) geminiState.accessory else ""

    var top by remember { mutableStateOf(prefillTop) }
    var bottom by remember { mutableStateOf(prefillBottom) }
    var outer by remember { mutableStateOf(prefillOuter) }
    var footwear by remember { mutableStateOf(prefillFootwear) }
    var accessory by remember { mutableStateOf(prefillAccessory) }
    var memo by remember { mutableStateOf("") }
    var satisfaction by remember { mutableStateOf(5) }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "오늘의 옷차림 기록", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("날짜 (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth().testTag("diary_date_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = temperatureInput,
                            onValueChange = { temperatureInput = it },
                            label = { Text("기온 (°C)") },
                            modifier = Modifier.weight(1f).testTag("diary_temp_input")
                        )
                        OutlinedTextField(
                            value = weatherDescInput,
                            onValueChange = { weatherDescInput = it },
                            label = { Text("날씨 설명") },
                            modifier = Modifier.weight(1.5f).testTag("diary_weather_input")
                        )
                    }
                }

                item {
                    Text(
                        text = "👕 코디 품목",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    OutlinedTextField(
                        value = top,
                        onValueChange = { top = it },
                        label = { Text("상의 (기본 또는 프리필)") },
                        modifier = Modifier.fillMaxWidth().testTag("diary_top_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = bottom,
                        onValueChange = { bottom = it },
                        label = { Text("하의") },
                        modifier = Modifier.fillMaxWidth().testTag("diary_bottom_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = outer,
                        onValueChange = { outer = it },
                        label = { Text("아우터 (외투)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = footwear,
                        onValueChange = { footwear = it },
                        label = { Text("신발") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = accessory,
                        onValueChange = { accessory = it },
                        label = { Text("소품 / 액세서리") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = memo,
                        onValueChange = { memo = it },
                        label = { Text("오늘 옷에 대한 짧은 일기/메모") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Star Picker
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "코디 만족도",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..5) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$i Stars",
                                    tint = if (i <= satisfaction) Color(0xFFFFB300) else Color.LightGray.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { satisfaction = i }
                                        .testTag("star_picker_$i")
                                )
                            }
                        }
                    }
                }

                if (isError) {
                    item {
                        Text(
                            text = "상의와 하의는 반드시 기록해 주세요.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = temperatureInput.toFloatOrNull() ?: defaultTemp
                    if (top.isBlank() || bottom.isBlank()) {
                        isError = true
                    } else {
                        onAdd(date, t, weatherDescInput, top, bottom, outer, footwear, accessory, memo, satisfaction)
                    }
                },
                modifier = Modifier.testTag("confirm_add_diary_button")
            ) {
                Text("기록하기")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsCard(
    currentThemeMode: String,
    onThemeUpdate: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "Theme Palette",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🎨 화면 테마 설정",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "앱의 화면 색상 모드를 원하는 스타일로 변경할 수 있습니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val themes = listOf(
                    "SYSTEM" to "시스템 기본",
                    "LIGHT" to "라이트 모드",
                    "DARK" to "다크 모드"
                )
                themes.forEach { (mode, label) ->
                    val selected = currentThemeMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onThemeUpdate(mode) },
                        label = { 
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val icon = when (mode) {
                                    "SYSTEM" -> Icons.Default.Settings
                                    "LIGHT" -> Icons.Default.WbSunny
                                    "DARK" -> Icons.Default.NightsStay
                                    else -> Icons.Default.Settings
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, fontSize = 11.sp)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_chip_$mode")
                    )
                }
            }
        }
    }
}
