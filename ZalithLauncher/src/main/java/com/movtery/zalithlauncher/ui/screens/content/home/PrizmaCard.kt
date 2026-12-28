package com.movtery.zalithlauncher.ui.screens.content.home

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
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.components.BackgroundCard

/** Переходы меню Prizma на главном экране */
class PrizmaMenu(
    val versions: () -> Unit,
    val downloads: () -> Unit,
    val account: () -> Unit
)

val LocalPrizmaMenu = staticCompositionLocalOf<PrizmaMenu?> { null }

private val tips = listOf(
    "Игра тормозит? Уменьшите дальность прорисовки.",
    "Шейдеры лучше ставить на мощный телефон.",
    "Для модов выбирайте Fabric или Forge под нужную версию игры.",
    "Перед установкой модов сделайте копию мира."
)

private val answers = listOf(
    "Игра не запускается" to "Проверьте, что версия установлена до конца и выбран аккаунт. Затем попробуйте другую версию.",
    "Ошибка 403 в мирах или шейдерах" to "Это каталог CurseForge: ему нужен ключ. Для шейдеров выберите платформу Modrinth.",
    "Всё лагает" to "Выключите стекло кнопкой на главном экране и уменьшите дальность прорисовки.",
    "Версия недоступна" to "Не все загрузчики модов есть для каждой версии игры. Выберите другой загрузчик или версию."
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrizmaCard() {
    val menu = LocalPrizmaMenu.current
    val glass = LauncherSettings.backgroundBlur.state > 0
    var support by remember { mutableStateOf(false) }
    val tip = remember { tips.random() }

    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Prizma: поехали играть!", style = MaterialTheme.typography.titleLarge)
            Text(text = "Совет: $tip", style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (menu != null) {
                    FilledTonalButton(onClick = menu.versions) { Text("Версии") }
                    FilledTonalButton(onClick = menu.downloads) { Text("Скачать") }
                    FilledTonalButton(onClick = menu.account) { Text("Аккаунт") }
                }
                FilledTonalButton(
                    onClick = {
                        LauncherSettings.backgroundBlur.save(if (glass) 0 else 24)
                        LauncherSettings.launcherBackgroundOpacity.save(if (glass) 100 else 55)
                    }
                ) { Text(if (glass) "Убрать стекло" else "Вернуть стекло") }
                FilledTonalButton(onClick = { support = true }) { Text("Помощь") }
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
