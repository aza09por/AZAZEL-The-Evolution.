package com.azazel.evolution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azazel.evolution.data.CloudProgress
import com.azazel.evolution.data.Skill
import com.azazel.evolution.data.SkillCatalog
import kotlinx.coroutines.launch

private val Night = Color(0xFF100E16)
private val Panel = Color(0xFF1D1926)
private val Panel2 = Color(0xFF292132)
private val Gold = Color(0xFFD7AE63)
private val Violet = Color(0xFF8E68B5)
private val Muted = Color(0xFFB6AEBE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("azazel_progress", MODE_PRIVATE)
        setContent {
            var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
            var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()) }
            var page by remember { mutableStateOf("home") }
            var selected by remember { mutableStateOf<Skill?>(null) }
            var cloudStatus by remember { mutableStateOf("Облако не подключено") }
            var showCloud by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Gold, secondary = Violet)) {
                Surface(Modifier.fillMaxSize(), color = Night) {
                    Column {
                        Header(xp)
                        Box(Modifier.weight(1f)) {
                            when {
                                selected != null -> SkillDetail(selected!!, completed, onBack = { selected = null }, onComplete = { id ->
                                    if (id !in completed) {
                                        completed = completed + id
                                        xp += 50
                                        prefs.edit().putInt("xp", xp).putStringSet("completed", completed).apply()
                                        scope.launch { runCatching { CloudProgress().saveXp(xp, completed.toList()) } }
                                    }
                                })
                                page == "home" -> HomeScreen(xp, completed.size, onSkills = { page = "skills" }, onQuests = { page = "quests" }, onCloud = { showCloud = true })
                                page == "skills" -> SkillsScreen(onSelect = { selected = it })
                                page == "quests" -> QuestsScreen(completed, onComplete = { id ->
                                    if (id !in completed) {
                                        completed = completed + id
                                        xp += 50
                                        prefs.edit().putInt("xp", xp).putStringSet("completed", completed).apply()
                                        scope.launch { runCatching { CloudProgress().saveXp(xp, completed.toList()) } }
                                    }
                                })
                                else -> ProfileScreen(xp, completed.size, cloudStatus, onCloud = { showCloud = true })
                            }
                        }
                        if (selected == null) BottomBar(page, onPage = { page = it })
                    }
                }
                if (showCloud) CloudDialog(onDismiss = { showCloud = false }, onConnect = { email, password ->
                    scope.launch {
                        cloudStatus = "Подключаемся…"
                        try {
                            val cloud = CloudProgress()
                            cloud.signInOrCreate(email, password)
                            val remote = cloud.loadXp()
                            val mergedXp = maxOf(xp, remote.first)
                            val mergedCompleted = completed + remote.second
                            xp = mergedXp
                            completed = mergedCompleted
                            prefs.edit().putInt("xp", mergedXp).putStringSet("completed", mergedCompleted).apply()
                            cloud.saveXp(mergedXp, mergedCompleted.toList())
                            cloudStatus = "Облако подключено"
                        } catch (e: Exception) { cloudStatus = "Не удалось подключиться. Проверь Firebase и интернет." }
                    }
                })
            }
        }
    }
}

@Composable private fun Header(xp: Int) {
    Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF30233B), Night))).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text("AZAZEL", color = Gold, fontSize = 12.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("THE EVOLUTION", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Text("✦ $xp XP", color = Gold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun HomeScreen(xp: Int, completed: Int, onSkills: () -> Unit, onQuests: () -> Unit, onCloud: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF3A294A), Color(0xFF211A2C))), RoundedCornerShape(22.dp)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ПУТЬ НАЧИНАЕТСЯ", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text("Стань архитектором\nсобственной эволюции.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
                    Text("Каждое испытание — шаг к новой версии себя.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("РАНГ: НОВИЧОК  ·  ${xp} XP", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("ОПЫТ", "$xp", Modifier.weight(1f))
            StatCard("ИСПЫТАНИЯ", "$completed", Modifier.weight(1f))
            StatCard("НАВЫКИ", "19", Modifier.weight(1f))
        } }
        item { SectionTitle("ТВОЯ КАМПАНИЯ", "Выбери, что прокачать сегодня") }
        item { ActionCard("Дерево навыков", "19 направлений · собственные ветки развития", "✧", onSkills) }
        item { ActionCard("Журнал испытаний", "Задания, практика и награды", "⚔", onQuests) }
        item { ActionCard("Облачное сохранение", "Подключи аккаунт, чтобы синхронизировать прогресс", "☁", onCloud) }
        item { Text("ПРАВИЛО АЗАЗЕЛЯ", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold) }
        item { Text("Опыт начисляется за выполненные действия. Сложность должна расти вместе с твоими навыками, а не просто с календарём.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp) }
    }
}

@Composable private fun SkillsScreen(onSelect: (Skill) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("ДЕРЕВО НАВЫКОВ", "19 путей. Одна большая эволюция.") }
        items(SkillCatalog.all) { skill -> SkillCard(skill, onClick = { onSelect(skill) }) }
    }
}

@Composable private fun SkillDetail(skill: Skill, completed: Set<String>, onBack: () -> Unit, onComplete: (String) -> Unit) {
    val questId = "skill_${skill.id}_intro"
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("‹ НАЗАД", color = Gold, modifier = Modifier.clickable { onBack() }.padding(vertical = 4.dp)) }
        item {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF3A294A), Panel)), RoundedCornerShape(20.dp)).padding(20.dp)) {
                Text(skill.icon, color = Gold, fontSize = 30.sp)
                Text(skill.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(skill.subtitle, color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp)); Text("ВЕТКА НАВЫКА · УРОВЕНЬ 1", color = Gold, fontSize = 11.sp, letterSpacing = 1.sp)
            }
        }
        item { SectionTitle("ПОДНАВЫКИ", "Будущие узлы твоего дерева") }
        items(skill.subtopics) { sub -> Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text("◇", color = Gold); Spacer(Modifier.width(12.dp)); Text(sub, color = Color.White, fontSize = 14.sp) } }
        item { SectionTitle("ПЕРВОЕ ИСПЫТАНИЕ", "Практика вместо теории") }
        item {
            Column(Modifier.fillMaxWidth().background(Panel2, RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("⚔  Разведывательная миссия", color = Gold, fontWeight = FontWeight.Bold)
                Text(skill.firstQuest, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                Text("Награда: +50 XP", color = Muted, fontSize = 12.sp)
                Button(onClick = { onComplete(questId) }, enabled = questId !in completed, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night), modifier = Modifier.fillMaxWidth()) {
                    Text(if (questId in completed) "ИСПЫТАНИЕ ПРОЙДЕНО" else "ОТМЕТИТЬ ВЫПОЛНЕНИЕ", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Следующий этап: персональные задания, оценка результата и адаптивная сложность.", color = Muted, fontSize = 12.sp) }
    }
}

@Composable private fun QuestsScreen(completed: Set<String>, onComplete: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("ЖУРНАЛ ИСПЫТАНИЙ", "Тренируйся регулярно, но без перегруза") }
        items(SkillCatalog.all.take(6)) { skill ->
            val id = "skill_${skill.id}_intro"
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
                Text(skill.title, color = Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp)); Text(skill.firstQuest, color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp)); TextButton(onClick = { onComplete(id) }, enabled = id !in completed) { Text(if (id in completed) "ВЫПОЛНЕНО · +50 XP" else "ЗАВЕРШИТЬ · +50 XP", color = if (id in completed) Muted else Gold) }
            }
        }
        item { Text("Это стартовый набор. Персональные ежедневные миссии и проверка качества выполнения будут следующим этапом разработки.", color = Muted, fontSize = 12.sp) }
    }
}

@Composable private fun ProfileScreen(xp: Int, completed: Int, cloud: String, onCloud: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle("ПЕРСОНАЖ", "Твоя хроника развития")
        StatCard("ОБЩИЙ ОПЫТ", "$xp XP", Modifier.fillMaxWidth())
        StatCard("ЗАВЕРШЁННЫЕ ИСПЫТАНИЯ", "$completed", Modifier.fillMaxWidth())
        Text("СИНХРОНИЗАЦИЯ", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(cloud, color = Muted)
        Button(onClick = onCloud, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) { Text("НАСТРОИТЬ ОБЛАКО") }
    }
}

@Composable private fun CloudDialog(onDismiss: () -> Unit, onConnect: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel2, title = { Text("Облачное сохранение", color = Gold) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Войди или создай аккаунт. Для работы нужен настроенный Firebase-проект.", color = Muted, fontSize = 12.sp)
            OutlinedTextField(email, { email = it }, label = { Text("Электронная почта") }, singleLine = true)
            OutlinedTextField(password, { password = it }, label = { Text("Пароль") }, singleLine = true)
        }
    }, confirmButton = { TextButton(onClick = { if (email.isNotBlank() && password.length >= 6) { onConnect(email, password); onDismiss() } }) { Text("ПОДКЛЮЧИТЬ", color = Gold) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("ПОЗЖЕ", color = Muted) } })
}

@Composable private fun BottomBar(page: String, onPage: (String) -> Unit) {
    NavigationBar(containerColor = Color(0xFF17131E)) {
        listOf(Triple("home", "Главная", Icons.Default.Home), Triple("skills", "Навыки", Icons.Default.AccountTree), Triple("quests", "Миссии", Icons.Default.Flag), Triple("profile", "Персонаж", Icons.Default.Person)).forEach { (key, label, icon) ->
            NavigationBarItem(selected = page == key, onClick = { onPage(key) }, icon = { Icon(icon, null) }, label = { Text(label, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Panel2, unselectedIconColor = Muted, unselectedTextColor = Muted))
        }
    }
}

@Composable private fun SkillCard(skill: Skill, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Panel2, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(skill.icon, color = Gold, fontSize = 21.sp) }
        Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(skill.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(skill.subtitle, color = Muted, fontSize = 11.sp, maxLines = 2) }
        Text("›", color = Gold, fontSize = 24.sp)
    }
}
@Composable private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) { Column(modifier.background(Panel, RoundedCornerShape(14.dp)).padding(12.dp)) { Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp); Spacer(Modifier.height(5.dp)); Text(value, color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold) } }
@Composable private fun ActionCard(title: String, desc: String, symbol: String, onClick: () -> Unit) { Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Text(symbol, color = Gold, fontSize = 25.sp); Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold); Text(desc, color = Muted, fontSize = 11.sp) }; Text("›", color = Gold, fontSize = 24.sp) } }
@Composable private fun SectionTitle(title: String, subtitle: String) { Column(verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(title, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text(subtitle, color = Muted, fontSize = 12.sp) } }
