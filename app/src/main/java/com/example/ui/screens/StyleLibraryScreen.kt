package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.SavedStyleEntity
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleLibraryScreen(
    viewModel: FashionViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val styles by viewModel.styleLibrary.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Style Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "스타일 보관소",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_style_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add New Style")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Description Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💡 나만의 기온별 추천 공식 만들기",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "여기에 저장된 스타일 데이터는 오늘의 기온과 날씨 상황에 부합할 때 홈 화면 하단의 '내 스타일 라이브러리 추천' 목록에 자동 제안됩니다. 상단의 플러스 버튼을 클릭해 기온 대역별 추천 의상을 직접 추가해 보세요!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }

            if (styles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "보관된 스타일이 없습니다. 우측 하단의 + 버튼을 눌러 자신만의 맞춤 기온 코디를 등록해 보세요!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(styles, key = { it.id }) { style ->
                        StyleLibraryCardItem(
                            style = style,
                            onDeleteClick = {
                                viewModel.deleteCustomStyle(style.id)
                                Toast.makeText(context, "스타일이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddCustomStyleDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, minT, maxT, top, bottom, outer, footwear, accessory, desc ->
                    viewModel.saveCustomStyle(
                        name = name,
                        tempMin = minT,
                        tempMax = maxT,
                        top = top,
                        bottom = bottom,
                        outer = outer,
                        footwear = footwear,
                        accessory = accessory,
                        description = desc
                    )
                    showAddDialog = false
                    Toast.makeText(context, "새 스타일이 성공적으로 등록되었습니다!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun StyleLibraryCardItem(
    style: SavedStyleEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = style.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${style.gender} · ${style.ageGroup}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        if (style.isCustom) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "사용자 등록",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("${style.tempMin.toInt()}°C ~ ${style.tempMax.toInt()}°C") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )

                    if (style.isCustom) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("delete_style_button_${style.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete style",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clothes details grid block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val clothingItems = buildList {
                    add(Triple("👕", "상의", style.top))
                    add(Triple("👖", "하의", style.bottom))
                    if (style.outer.isNotEmpty()) {
                        add(Triple("🧥", "아우터", style.outer))
                    }
                    if (style.footwear.isNotEmpty()) {
                        add(Triple("👟", "신발", style.footwear))
                    }
                    if (style.accessory.isNotEmpty()) {
                        add(Triple("👜", "소품", style.accessory))
                    }
                }

                clothingItems.forEachIndexed { index, (emoji, label, value) ->
                    StyleDetailRow(emoji = emoji, label = label, value = value)
                    if (index < clothingItems.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 2.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                            thickness = 1.dp
                        )
                    }
                }
            }

            if (style.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = style.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun StyleDetailRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.width(44.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomStyleDialog(
    onDismiss: () -> Unit,
    onAdd: (
        name: String,
        tempMin: Float,
        tempMax: Float,
        top: String,
        bottom: String,
        outer: String,
        footwear: String,
        accessory: String,
        description: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var tempMin by remember { mutableStateOf("15") }
    var tempMax by remember { mutableStateOf("22") }
    var top by remember { mutableStateOf("") }
    var bottom by remember { mutableStateOf("") }
    var outer by remember { mutableStateOf("") }
    var footwear by remember { mutableStateOf("") }
    var accessory by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "나만의 기온 코디 등록", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("코디 룩 이름 (예: 데이트 데일리룩)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_style_name_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tempMin,
                            onValueChange = { tempMin = it },
                            label = { Text("최저 온도 (°C)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("add_style_temp_min_input")
                        )
                        OutlinedTextField(
                            value = tempMax,
                            onValueChange = { tempMax = it },
                            label = { Text("최고 온도 (°C)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("add_style_temp_max_input")
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = top,
                        onValueChange = { top = it },
                        label = { Text("추천 상의 (예: 화이트 셔츠)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_style_top_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = bottom,
                        onValueChange = { bottom = it },
                        label = { Text("추천 하의 (예: 슬림핏 슬랙스)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_style_bottom_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = outer,
                        onValueChange = { outer = it },
                        label = { Text("추천 아우터 (예: 오버핏 니트 카디건)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = footwear,
                        onValueChange = { footwear = it },
                        label = { Text("추천 신발 (예: 가죽 더비 로퍼)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = accessory,
                        onValueChange = { accessory = it },
                        label = { Text("추천 액세서리 (예: 크로스백)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("코디 룩 소개/스타일 가이드") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isError) {
                    item {
                        Text(
                            text = "코디 룩 이름, 최저/최고 온도, 상의, 하의는 필수 항목입니다.",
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
                    val minT = tempMin.toFloatOrNull()
                    val maxT = tempMax.toFloatOrNull()
                    if (name.isBlank() || minT == null || maxT == null || top.isBlank() || bottom.isBlank()) {
                        isError = true
                    } else {
                        onAdd(name, minT, maxT, top, bottom, outer, footwear, accessory, description)
                    }
                },
                modifier = Modifier.testTag("confirm_add_style_button")
            ) {
                Text("등록")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}
