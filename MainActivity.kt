package com.greenmusicai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF0B1510)
private val Panel = Color(0xFF14231A)
private val Green = Color(0xFF42D889)
private val Muted = Color(0xFF9DB5A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GreenMusicApp() }
    }
}

@Composable
fun GreenMusicApp() {
    var prompt by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Поп") }
    var voice by remember { mutableStateOf("Мужской") }
    var instrumental by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    val genres = listOf("Поп", "Рок", "Рэп", "Шансон", "Электронная", "Романтическая", "Фолк")

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Green,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Green) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.MusicNote, null) }, label = { Text("Создать") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.LibraryMusic, null) }, label = { Text("Моя музыка") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Настройки") })
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 28.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("GREEN MUSIC AI", color = Green, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("Твоя музыка начинается здесь", color = Muted, fontSize = 13.sp)
                }
                if (tab == 0) {
                    item { SectionTitle("Создать песню") }
                    item {
                        CardBlock {
                            Text("Опиши свою музыку", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(10.dp))
                            InputBox(prompt, { prompt = it }, "Например: душевная поп-песня о дороге домой...")
                        }
                    }
                    item {
                        CardBlock {
                            Text("Музыкальный жанр", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(10.dp))
                            FlowChips(genres, genre) { genre = it }
                        }
                    }
                    item {
                        CardBlock {
                            Text("Вокал", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Мужской", "Женский", "Без вокала").forEach {
                                    ChoiceChip(it, voice == it && !instrumental) {
                                        voice = it; instrumental = it == "Без вокала"
                                    }
                                }
                            }
                        }
                    }
                    item {
                        CardBlock {
                            Text("Текст песни (необязательно)", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(10.dp))
                            InputBox(lyrics, { lyrics = it }, "Вставь свой текст или оставь пустым...")
                        }
                    }
                    item {
                        Button(
                            onClick = { notice = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Bg),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text("СОЗДАТЬ МУЗЫКУ", fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        Text("Пока это первая версия интерфейса. Музыкальная нейросеть ещё не подключена.",
                            color = Muted, fontSize = 12.sp)
                    }
                } else if (tab == 1) {
                    item { SectionTitle("Моя музыка") }
                    item {
                        CardBlock {
                            Icon(Icons.Default.LibraryMusic, null, tint = Green, modifier = Modifier.size(34.dp))
                            Text("Здесь будут храниться созданные композиции.", color = Muted)
                            Text("Библиотека пока пуста.", color = Color.White)
                        }
                    }
                } else {
                    item { SectionTitle("Настройки") }
                    item {
                        CardBlock {
                            Text("Green Music AI", fontWeight = FontWeight.Bold)
                            Text("Версия 0.1.0 — первая сборка интерфейса", color = Muted)
                            Text("Цель: локальная/самостоятельно размещённая генерация на открытой модели.",
                                color = Muted)
                        }
                    }
                }
            }
            if (notice) {
                AlertDialog(
                    onDismissRequest = { notice = false },
                    confirmButton = { TextButton(onClick = { notice = false }) { Text("Понятно") } },
                    title = { Text("Генератор ещё не подключён") },
                    text = { Text("Это первая рабочая заготовка приложения. Следующий этап — подобрать и подключить открытую музыкальную модель. Сейчас кнопка не запускает генерацию и не создаёт аудиофайл.") },
                    containerColor = Panel
                )
            }
        }
    }
}

@Composable
fun SectionTitle(s: String) { Text(s, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold) }

@Composable
fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
}

@Composable
fun InputBox(value: String, onValue: (String) -> Unit, hint: String) {
    Box(Modifier.fillMaxWidth().background(Color(0xFF203329), RoundedCornerShape(12.dp)).padding(12.dp).heightIn(min = 90.dp)) {
        if (value.isEmpty()) Text(hint, color = Muted, fontSize = 14.sp)
        BasicTextField(value, onValue, modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
            minLines = 3)
    }
}

@Composable
fun FlowChips(items: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { ChoiceChip(it, selected == it, { onSelect(it) }) }
            }
        }
    }
}

@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) Green else Color(0xFF203329),
        contentColor = if (selected) Bg else Color.White,
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable { onClick() }
    ) { Text(label, modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), fontSize = 12.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) }
}
