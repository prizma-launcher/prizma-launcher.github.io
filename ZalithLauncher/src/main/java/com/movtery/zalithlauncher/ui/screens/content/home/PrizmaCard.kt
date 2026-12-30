package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.components.BackgroundCard

/** Переходы меню Prizma на главном экране */
class PrizmaMenu(
    val versions: () -> Unit,
    val downloads: () -> Unit,
    val account: () -> Unit
)

val LocalPrizmaMenu = staticCompositionLocalOf<PrizmaMenu?> { null }

/** Кнопки, убранные из верхней панели */
class PrizmaExtras(
    val online: () -> Unit,
    val files: () -> Unit
)

val LocalPrizmaExtras = staticCompositionLocalOf<PrizmaExtras?> { null }

private val tips = listOf(
    "Игра тормозит? Уменьшите дальность прорисовки.",
    "Шейдеры лучше ставить на мощный телефон.",
    "Для модов выбирайте Fabric или Forge под нужную версию игры.",
    "Перед установкой модов сделайте копию мира."
)

private val answers = listOf(
    "Игра не запускается" to "Проверьте, что версия установлена до конца и выбран аккаунт. Затем попробуйте другую версию.",
    "Ошибка 403 в мирах или шейдерах" to "Это каталог CurseForge: ему нужен ключ. Для шейдеров выберите платформу Modrinth.",
    "Всё лагает" to "Уменьшите дальность прорисовки и выберите версию игры постарше.",
    "Версия недоступна" to "Не все загрузчики модов есть для каждой версии игры. Выберите другой загрузчик или версию."
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrizmaCard() {
    val menu = LocalPrizmaMenu.current
    val extras = LocalPrizmaExtras.current
    var support by remember { mutableStateOf(false) }
    val tip = remember { tips.random() }

    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(2f)) {
                Canvas(modifier = Modifier.matchParentSize().clip(MaterialTheme.shapes.large)) { drawPrizmaLand() }
                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "Java Edition · Prizma · БЕТА", color = Color(0xFFFFD166), style = MaterialTheme.typography.labelMedium)
                    Text(text = "Моё приключение", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (menu != null) {
                    Button(
                        onClick = menu.versions,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD166), contentColor = Color(0xFF2A1C00))
                    ) { Text("Выбрать версию и играть", fontWeight = FontWeight.Bold) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (menu != null) {
                        FilledTonalButton(onClick = menu.downloads) { Text("Моды и сборки") }
                        FilledTonalButton(onClick = menu.account) { Text("Аккаунт") }
                    }
                    if (extras != null) {
                        FilledTonalButton(onClick = extras.online) { Text("Игра по сети") }
                        FilledTonalButton(onClick = extras.files) { Text("Файлы") }
                    }
                    FilledTonalButton(onClick = { support = true }) { Text("Помощь") }
                }
                Text(text = "Друзья и кланы: скоро", style = MaterialTheme.typography.labelLarge)
                Text(text = "Совет: $tip", style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    if (support) {
        var answer by remember { mutableStateOf("Выберите вопрос.") }
        AlertDialog(
            onDismissRequest = { support = false },
            title = { Text("Бот-помощник") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(answer)
                    answers.forEach { (question, reply) ->
                        TextButton(onClick = { answer = reply }) { Text(question) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { support = false }) { Text("Закрыть") } }
        )
    }
}

/** Пиксельный пейзаж Prizma: закат, дом и кристалл */
private fun DrawScope.drawPrizmaLand() {
    val u = size.width / 96f
    val ground = size.height - 9f * u
    fun block(x: Float, y: Float, w: Float, h: Float, color: Long) =
        drawRect(Color(color), Offset(x * u, y), Size(w * u, h * u))

    drawRect(Brush.verticalGradient(listOf(Color(0xFF181C52), Color(0xFFC46A8A))))
    listOf(8 to 30, 31 to 4, 47 to 17, 58 to 6, 72 to 12, 88 to 22).forEach { (x, y) ->
        block(x.toFloat(), y * u * 0.6f, 0.7f, 0.7f, 0xFFFFFFFF)
    }
    block(84f, 4f * u, 6f, 6f, 0xFFFDF0CF)
    block(0f, ground, 96f, 2.5f, 0xFF4F9A45)
    block(0f, ground + 2.5f * u, 96f, 7f, 0xFF6E452B)
    listOf(4f, 40f, 87f).forEach { x ->
        block(x + 2f, ground - 7f * u, 2f, 7f, 0xFF4A3020)
        block(x, ground - 13f * u, 6f, 6f, 0xFF2F7A44)
    }
    block(50f, ground - 10f * u, 16f, 10f, 0xFFB98A5C)
    block(48f, ground - 13f * u, 20f, 3f, 0xFFA83C36)
    block(51f, ground - 16f * u, 14f, 3f, 0xFFA83C36)
    block(53f, ground - 7f * u, 4f, 4f, 0xFFFFE08A)
    block(60f, ground - 7f * u, 4f, 7f, 0xFF3A2420)
    block(75f, ground - 22f * u, 2f, 3f, 0xFFC98BFF)
    block(74f, ground - 19f * u, 4f, 4f, 0xFFA64DFF)
    block(73f, ground - 15f * u, 6f, 11f, 0xFF8A2BE2)
    block(74f, ground - 4f * u, 4f, 4f, 0xFF7020C0)
    listOf(0xFFFF5A5A, 0xFFFFB02E, 0xFFFFE84A, 0xFF4EE66A, 0xFF4EC9FF, 0xFFB06CFF).forEachIndexed { i, color ->
        for (n in 0..4) block(79f + n * 3f, ground - (15f + n * 1.5f - i) * u, 3f, 1f, color)
    }
}
