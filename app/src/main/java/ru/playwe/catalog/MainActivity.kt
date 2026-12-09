package ru.playwe.catalog

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class Screen(val name: String, val category: String, val note: String) {
    val simple get() = name.substringAfterLast('.')
}

private data class ModuleInfo(val purpose: String, val functions: List<String>, val value: String)

private val moduleInfo = mapOf(
    "Основное" to ModuleInfo("Точка входа и переход к основным разделам приложения.", listOf("Запуск главного интерфейса", "Переход к лентам, комнатам и профилю", "Отображение актуальных разделов"), "Помогает начать работу и перейти к нужному сценарию."),
    "Аккаунт" to ModuleInfo("Вход и подтверждение личности пользователя.", listOf("Вход по телефону или email", "Подтверждение номера кодом", "Создание и завершение регистрации"), "Связывает действия приложения с учётной записью."),
    "Профиль" to ModuleInfo("Просмотр и редактирование публичных данных профиля.", listOf("Изменение имени и подписи", "Обновление данных пользователя", "Подготовка профиля к отображению другим"), "Позволяет управлять тем, как пользователь представлен в приложении."),
    "Друзья" to ModuleInfo("Поиск людей и управление контактами.", listOf("Поиск и добавление пользователей", "Просмотр списка друзей", "Работа с входящими запросами", "Открытие карточки пользователя"), "Упрощает создание круга общения и переход к профилям."),
    "Чаты" to ModuleInfo("Личные и групповые переписки.", listOf("Открытие диалога или группового чата", "Настройки и сведения о группе", "Переход к сообщениям и взаимодействию с участниками"), "Объединяет общение один на один и в сообществах."),
    "Игры и комнаты" to ModuleInfo("Поиск, создание и настройка игровых комнат.", listOf("Просмотр доступных и недавних комнат", "Создание голосовой комнаты", "Ввод пароля для закрытой комнаты", "Просмотр участников"), "Помогает собрать игроков и управлять доступом к игровой сессии."),
    "Голосовые комнаты" to ModuleInfo("Совместное общение в голосовом пространстве.", listOf("Просмотр и управление участниками", "Настройка названия и оформления", "Работа с режимами комнаты и PK-сценариями"), "Даёт инструменты для настройки комнаты и общения группы."),
    "Игры" to ModuleInfo("Вход в игровые режимы, подбор и соревновательные экраны.", listOf("Запуск мини-игр", "Создание или подбор игровой сессии", "Просмотр рейтингов и результатов"), "Собирает игровые сценарии и соревновательную часть."),
    "Магазин" to ModuleInfo("Каталог цифровых товаров и управление полученными предметами.", listOf("Просмотр каталога товаров", "Открытие карточек товаров", "Просмотр личного инвентаря", "Переход к VIP-предложениям"), "Помогает находить, приобретать и использовать цифровые предметы."),
    "Музыка" to ModuleInfo("Музыкальные страницы, песни и пользовательский вклад.", listOf("Просмотр сведений о песне", "Работа со своими песнями", "Подача песни или заявки на исполнение", "Игровые сценарии распознавания мелодии"), "Организует музыкальный контент и связанные с ним активности."),
    "Открытия" to ModuleInfo("Публикации, темы и социальная лента.", listOf("Выбор и поиск тем", "Просмотр публикации и реакций", "Просмотр сообщений сообщества"), "Помогает находить интересные темы и взаимодействовать с публикациями."),
    "Семья" to ModuleInfo("Создание и управление семейным сообществом.", listOf("Создание семьи и просмотр её главной страницы", "Управление участниками", "Просмотр информации и рейтинга семьи"), "Объединяет пользователей в постоянное сообщество."),
    "Отношения" to ModuleInfo("Разделы совместного статуса, близких отношений и церемоний.", listOf("Просмотр пространства пары", "Сценарии предложения и свадьбы", "Настройка совместных атрибутов и отношений"), "Собирает парные функции и связанные социальные события."),
    "Настройки" to ModuleInfo("Персональные настройки приложения и приватности.", listOf("Управление приватностью", "Выбор языка и темы оформления", "Настройка поведения приложения"), "Позволяет настроить приложение под предпочтения пользователя."),
    "Прочее" to ModuleInfo("Вспомогательные сценарии приложения.", listOf("Просмотр заданий", "Отправка жалобы", "Доступ к дополнительным служебным разделам"), "Дополняет основные сценарии задачами и поддержкой безопасности."),
    "Медиа" to ModuleInfo("Просмотр пользовательских медиафайлов.", listOf("Открытие изображений", "Просмотр выбранного медиа"), "Даёт отдельный экран для работы с визуальным контентом.")
)

private fun screenFunctions(screen: Screen): List<String> = when (screen.simple) {
    "MainActivity" -> listOf("Открывает главный экран", "Служит переходом к ключевым разделам", "Собирает основной пользовательский маршрут")
    "StartActivity" -> listOf("Показывает начальный сценарий", "Предлагает перейти ко входу или регистрации")
    "VerifyPhoneNumberActivity" -> listOf("Запрашивает подтверждение номера", "Проверяет код подтверждения")
    "WejoyPhoneLoginActivity" -> listOf("Ввод номера телефона", "Начало входа по SMS")
    "EmailLoginActivity" -> listOf("Ввод email-данных", "Начало входа через почту")
    "EditUserInfoActivity" -> listOf("Редактирование основных полей профиля", "Переход к настройке отдельных атрибутов")
    "EditNickNameActivity" -> listOf("Изменение отображаемого имени", "Сохранение нового имени профиля")
    "EditSignatureActivity" -> listOf("Изменение короткой подписи", "Настройка текста, видимого в профиле")
    "UserInfoDetailActivity" -> listOf("Просмотр карточки другого пользователя", "Переход к социальным действиям и связанной информации")
    "FriendsListActivity" -> listOf("Просмотр списка контактов", "Открытие карточек друзей")
    "AddFriendActivity" -> listOf("Поиск пользователя", "Инициирование добавления в друзья")
    "NewFriendActivity" -> listOf("Просмотр новых запросов", "Обработка входящих социальных приглашений")
    "ChatActivity" -> listOf("Личная переписка", "Общение с одним собеседником")
    "GroupChatActivity" -> listOf("Переписка нескольких участников", "Общение в общем пространстве")
    "GroupChatSettingActivity" -> listOf("Настройка группового чата", "Управление параметрами беседы")
    "RoomListActivity" -> listOf("Просмотр списка комнат", "Выбор комнаты для входа")
    "CreateVoiceRoomActivity" -> listOf("Создание новой комнаты", "Подготовка голосового игрового пространства")
    "RoomSecretActivity" -> listOf("Настройка приватности комнаты", "Управление доступом по секрету или паролю")
    "PasswordInputActivity" -> listOf("Ввод пароля закрытой комнаты", "Проверка возможности присоединиться")
    "RoomUserActivity" -> listOf("Просмотр участников комнаты", "Переход к сведениям об игроках")
    "LastRoomListActivity" -> listOf("Просмотр недавно посещённых комнат", "Быстрый возврат в предыдущую сессию")
    "BaseVoiceRoomActivity" -> listOf("Основное голосовое пространство", "Участие в общей комнате")
    "VoiceRoomSettingActivity" -> listOf("Управление параметрами комнаты", "Переход к настройкам участников и оформления")
    "VoiceRoomMemberActivity" -> listOf("Просмотр участников", "Управление составом комнаты")
    "VoiceRoomThemeActivity" -> listOf("Выбор оформления комнаты", "Настройка визуальной темы")
    "VoiceRoomPkActivity" -> listOf("Запуск голосового соревновательного сценария", "Участие в PK-режиме")
    "CocosMainActivity" -> listOf("Вход в мини-игру", "Переход к игровым режимам")
    "GameRankActivity" -> listOf("Просмотр рейтинга", "Сравнение игровых результатов")
    "MoreGameActivity" -> listOf("Просмотр дополнительных игр", "Переход к игровому контенту")
    "ShopActivity" -> listOf("Просмотр магазина", "Навигация по цифровым предложениям")
    "MyPropActivity" -> listOf("Просмотр принадлежащих предметов", "Управление личным инвентарём")
    "AllGoodsActivity" -> listOf("Просмотр полного каталога", "Поиск доступных товаров")
    "SongActivity" -> listOf("Открытие музыкального раздела", "Переход к связанным песенным сценариям")
    "VocMySongActivity" -> listOf("Просмотр собственных песен", "Управление личным музыкальным списком")
    "VocSongInfoActivity" -> listOf("Просмотр страницы песни", "Знакомство с информацией о музыкальном элементе")
    "SquareTopicSelectActivity" -> listOf("Выбор темы сообщества", "Настройка тематики просмотра или публикации")
    "DiscoverPostDetailActivity" -> listOf("Просмотр полной публикации", "Открытие социального контекста и реакций")
    "DiscoverMsgActivity" -> listOf("Просмотр сообщений сообщества", "Отслеживание активности в разделе открытий")
    "FamilyMainActivity" -> listOf("Главная страница семьи", "Переход к семейным функциям")
    "FamilyCreateActivity" -> listOf("Создание семейного сообщества", "Настройка начальных параметров семьи")
    "FamilyMemberActivity" -> listOf("Просмотр участников семьи", "Знакомство с составом сообщества")
    "LoverHomeActivity" -> listOf("Совместное пространство пары", "Доступ к парным настройкам и материалам")
    "ChurchActivity" -> listOf("Церемониальный сценарий отношений", "Переход к соответствующим событиям")
    "WeddingActivity" -> listOf("Свадебный сценарий", "Организация или просмотр свадебной активности")
    "LocationPrivacyActivity" -> listOf("Управление приватностью геолокации", "Настройка доступности данных о местоположении")
    "WeJoySettingActivity" -> listOf("Открытие системных настроек приложения", "Переход к персональным параметрам")
    "WejoyDarkModeSettingActivity" -> listOf("Выбор режима оформления", "Настройка тёмной темы")
    "WejoyChangeLangActivity" -> listOf("Выбор языка интерфейса", "Переключение локали приложения")
    "TaskActivity" -> listOf("Просмотр списка заданий", "Переход к активности и её условиям")
    "ReportMainActivity" -> listOf("Открытие центра жалоб", "Переход к сценариям сообщения о проблеме")
    "BrowseImageActivity" -> listOf("Просмотр изображения", "Открытие медиа в отдельном просмотрщике")
    "MusicHumMatchStartActivity" -> listOf("Запуск распознавания мелодии", "Сопоставление напетого фрагмента с песней")
    "IntimateRelationshipActivity" -> listOf("Просмотр близких отношений", "Управление статусом связи между пользователями")
    "VipMainActivity" -> listOf("Просмотр VIP-статуса и предложений", "Переход к преимуществам и вариантам подписки")
    else -> listOf(screen.note, "Открывает специализированный раздел «${screen.category.lowercase()}»", "Связан с классом Activity: ${screen.simple}")
}

private val screens = listOf(
    Screen("com.wepie.wespy.module.main.MainActivity", "Основное", "Главный экран приложения"),
    Screen("com.wepie.wespy.module.login.start.StartActivity", "Аккаунт", "Старт и вход"),
    Screen("com.wepie.wespy.module.login.register.VerifyPhoneNumberActivity", "Аккаунт", "Подтверждение номера телефона"),
    Screen("com.wejoy.weplay.login.WejoyPhoneLoginActivity", "Аккаунт", "Вход по номеру телефона"),
    Screen("com.wejoy.weplay.login.email.EmailLoginActivity", "Аккаунт", "Вход по электронной почте"),
    Screen("com.wepie.wespy.module.settings.edituser.EditUserInfoActivity", "Профиль", "Редактирование профиля"),
    Screen("com.wepie.wespy.module.settings.edituser.EditNickNameActivity", "Профиль", "Изменение имени"),
    Screen("com.wepie.wespy.module.settings.edituser.EditSignatureActivity", "Профиль", "Изменение подписи"),
    Screen("com.wepie.wespy.module.contact.detail.UserInfoDetailActivity", "Друзья", "Информация о пользователе"),
    Screen("com.wepie.wespy.module.contact.friendlist.FriendsListActivity", "Друзья", "Список друзей"),
    Screen("com.wepie.wespy.module.contact.searchuser.AddFriendActivity", "Друзья", "Добавление друга"),
    Screen("com.wepie.wespy.module.contact.newfriend.NewFriendActivity", "Друзья", "Новые запросы в друзья"),
    Screen("com.wepie.wespy.module.chat.ui.single.ChatActivity", "Чаты", "Личная переписка"),
    Screen("com.wepie.wespy.module.chat.ui.group.GroupChatActivity", "Чаты", "Групповая переписка"),
    Screen("com.wepie.wespy.module.chat.ui.group.GroupChatSettingActivity", "Чаты", "Настройки группового чата"),
    Screen("com.wejoy.weplay.module.chat.conversation.bottle.MyBottleAct", "Чаты", "Раздел «Бутылка»"),
    Screen("com.wepie.wespy.module.game.room.roomlist.RoomListActivity", "Игры и комнаты", "Список игровых комнат"),
    Screen("com.wepie.wespy.module.game.room.roomcreate.CreateVoiceRoomActivity", "Игры и комнаты", "Создание голосовой комнаты"),
    Screen("com.wepie.wespy.module.game.room.roomcreate.RoomSecretActivity", "Игры и комнаты", "Параметры приватной комнаты"),
    Screen("com.wepie.wespy.module.game.room.PasswordInputActivity", "Игры и комнаты", "Ввод пароля комнаты"),
    Screen("com.wepie.wespy.module.game.room.roominfo.RoomUserActivity", "Игры и комнаты", "Участники комнаты"),
    Screen("com.wepie.wespy.module.game.room.roomlist.recent.LastRoomListActivity", "Игры и комнаты", "Недавние комнаты"),
    Screen("com.wepie.wespy.module.voiceroom.main.BaseVoiceRoomActivity", "Голосовые комнаты", "Основной экран голосовой комнаты"),
    Screen("com.wepie.wespy.module.voiceroom.setting.VoiceRoomSettingActivity", "Голосовые комнаты", "Настройки комнаты"),
    Screen("com.wepie.wespy.module.voiceroom.setting.VoiceRoomMemberActivity", "Голосовые комнаты", "Участники комнаты"),
    Screen("com.wepie.wespy.module.voiceroom.setting.VoiceRoomThemeActivity", "Голосовые комнаты", "Тема комнаты"),
    Screen("com.wepie.wespy.module.voiceroom.pk.VoiceRoomPkActivity", "Голосовые комнаты", "Голосовое PK"),
    Screen("com.wepie.wespy.cocosnew.match.main.CocosMainActivity", "Игры", "Главный экран мини-игры"),
    Screen("com.wepie.wespy.cocosnew.match.rank.GameRankActivity", "Игры", "Рейтинг игроков"),
    Screen("com.wepie.wespy.module.home.MoreGameActivity", "Игры", "Другие игры"),
    Screen("com.wepie.wespy.module.shop.activity.ShopActivity", "Магазин", "Магазин"),
    Screen("com.wepie.wespy.module.shop.activity.MyPropActivity", "Магазин", "Мои предметы"),
    Screen("com.wepie.wespy.module.shop.activity.AllGoodsActivity", "Магазин", "Все товары"),
    Screen("com.wepie.wespy.module.song.SongActivity", "Музыка", "Раздел песен"),
    Screen("com.wepie.wespy.module.voc.song.VocMySongActivity", "Музыка", "Мои песни"),
    Screen("com.wepie.wespy.module.voc.song.VocSongInfoActivity", "Музыка", "Информация о песне"),
    Screen("com.wepie.wespy.module.discover.square.SquareTopicSelectActivity", "Открытия", "Выбор темы"),
    Screen("com.wepie.wespy.module.discover.post.DiscoverPostDetailActivity", "Открытия", "Публикация сообщества"),
    Screen("com.wepie.wespy.module.discover.msg.DiscoverMsgActivity", "Открытия", "Сообщения сообщества"),
    Screen("com.wepie.wespy.module.family.main.FamilyMainActivity", "Семья", "Главная страница семьи"),
    Screen("com.wepie.wespy.module.family.main.FamilyCreateActivity", "Семья", "Создание семьи"),
    Screen("com.wepie.wespy.module.family.member.FamilyMemberActivity", "Семья", "Участники семьи"),
    Screen("com.wepie.wespy.module.marry.lover_home.LoverHomeActivity", "Отношения", "Дом пары"),
    Screen("com.wepie.wespy.module.marry.church.ChurchActivity", "Отношения", "Церемония"),
    Screen("com.wepie.wespy.module.marry.wedding.main.WeddingActivity", "Отношения", "Свадебный экран"),
    Screen("com.wepie.wespy.module.settings.main.LocationPrivacyActivity", "Настройки", "Настройки приватности геолокации"),
    Screen("com.wejoy.weplay.module.settings.main.WeJoySettingActivity", "Настройки", "Основные настройки"),
    Screen("com.wejoy.weplay.module.settings.main.WejoyDarkModeSettingActivity", "Настройки", "Настройка тёмной темы"),
    Screen("com.wejoy.weplay.module.settings.main.WejoyChangeLangActivity", "Настройки", "Выбор языка"),
    Screen("com.wepie.wespy.module.task.view.TaskActivity", "Прочее", "Задания"),
    Screen("com.wepie.wespy.module.report.ReportMainActivity", "Прочее", "Центр жалоб"),
    Screen("com.wepie.wespy.module.album.BrowseImageActivity", "Медиа", "Просмотр изображений"),
    Screen("com.wepie.wespy.module.musichum.match.MusicHumMatchStartActivity", "Музыка", "Распознавание мелодии"),
    Screen("com.wepie.wespy.module.intimacy.myrelationship.IntimateRelationshipActivity", "Отношения", "Близкие отношения"),
    Screen("com.wepie.wespy.module.vip.main.VipMainActivity", "Магазин", "Страница VIP")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { CatalogApp(::openRelease) } }
    private fun openRelease(url: String) { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogApp(openRelease: (String) -> Unit) {
    val ink = Color(0xFF18221E); val green = Color(0xFF167653); val bg = Color(0xFFF5F7F4)
    var query by remember { mutableStateOf("") }; var selected by remember { mutableStateOf("Все") }
    var favoritesOnly by remember { mutableStateOf(false) }; val favorites = remember { mutableStateListOf<String>() }
    var detail by remember { mutableStateOf<Screen?>(null) }; var update by remember { mutableStateOf("Проверить обновления") }; var releaseUrl by remember { mutableStateOf("") }
    val categories = listOf("Все") + screens.map { it.category }.distinct()
    val filtered = screens.filter { screen -> (selected == "Все" || screen.category == selected) && (!favoritesOnly || screen.name in favorites) && (query.isBlank() || screen.name.contains(query, true) || screen.category.contains(query, true) || screen.note.contains(query, true) || screenFunctions(screen).any { it.contains(query, true) } || moduleInfo[screen.category]?.let { info -> info.purpose.contains(query, true) || info.functions.any { it.contains(query, true) } } == true) }
    MaterialTheme(colorScheme = lightColorScheme(primary = green, background = bg, surface = Color.White, onBackground = ink)) {
        if (detail != null) {
            val item = detail!!
            Scaffold(topBar = { TopAppBar(title = { Text("Экран", fontWeight = FontWeight.Bold) }, navigationIcon = { Text("‹", Modifier.clickable { detail = null }.padding(horizontal = 18.dp), color = green, style = MaterialTheme.typography.headlineMedium) }) }) { p ->
                Column(Modifier.fillMaxSize().padding(p).padding(22.dp)) {
                    Text(item.category.uppercase(), color = green, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(10.dp)); Text(item.simple, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp)); Text(item.note, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(18.dp)); Text("Функции экрана", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    screenFunctions(item).forEach { feature -> Text("•  $feature", Modifier.padding(top = 7.dp), style = MaterialTheme.typography.bodyMedium) }
                    val module = moduleInfo[item.category]
                    if (module != null) {
                        Spacer(Modifier.height(18.dp)); Text("Польза раздела", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(module.value, Modifier.padding(top = 6.dp), color = Color.DarkGray, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(20.dp)); Text("Полное имя Activity", style = MaterialTheme.typography.labelLarge, color = green)
                    Spacer(Modifier.height(8.dp)); Surface(shape = RoundedCornerShape(16.dp), color = bg) { Text(item.name, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(18.dp)); Button(onClick = { if (item.name in favorites) favorites.remove(item.name) else favorites.add(item.name) }) { Text(if (item.name in favorites) "★ В избранном" else "☆ В избранное") }
                    Spacer(Modifier.height(8.dp)); Text("Справочная запись. Эта Activity не запускается из каталога без исходного приложения.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else Scaffold(containerColor = bg) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 18.dp, top = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("WEPLAY / INDEX", color = green, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold); Text("Карта экранов", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold) }
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFE3F2E9)) { Text("${screens.size} экранов", Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = green, style = MaterialTheme.typography.labelLarge) }
                }
                Text("Справочник Activity из предоставленного списка", Modifier.padding(start = 22.dp, top = 5.dp, bottom = 16.dp), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 18.dp), placeholder = { Text("Название, пакет или раздел") }, singleLine = true, shape = RoundedCornerShape(18.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${filtered.size} результатов", color = Color.Gray, modifier = Modifier.weight(1f))
                    FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = !favoritesOnly }, label = { Text(if (favoritesOnly) "★ Избранное" else "☆ Избранное") })
                }
                androidx.compose.foundation.lazy.LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { c -> FilterChip(selected = c == selected, onClick = { selected = c }, label = { Text(c) }) }
                }
                val selectedModule = moduleInfo[selected]
                if (selectedModule != null) {
                    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), shadowElevation = 1.dp) {
                        Column(Modifier.padding(16.dp)) {
                            Text("О РАЗДЕЛЕ", color = green, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(selectedModule.purpose, Modifier.padding(top = 5.dp), style = MaterialTheme.typography.bodyMedium)
                            Text("Что входит", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            selectedModule.functions.forEach { Text("•  $it", Modifier.padding(top = 3.dp), color = Color.DarkGray, style = MaterialTheme.typography.bodySmall) }
                            Text(selectedModule.value, Modifier.padding(top = 9.dp), color = green, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.name }) { s ->
                        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth().clickable { detail = s }, shadowElevation = 1.dp) {
                            Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text(s.category.uppercase(), color = green, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold); Spacer(Modifier.height(4.dp)); Text(s.simple, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); Text(s.note, color = Color.Gray, style = MaterialTheme.typography.bodySmall, maxLines = 1) }
                                Text(if (s.name in favorites) "★" else "☆", Modifier.clickable { if (s.name in favorites) favorites.remove(s.name) else favorites.add(s.name) }.padding(8.dp), color = green)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(4.dp)); OutlinedButton(onClick = { update = "Проверяем релиз…" }) { Text(update) }
                        LaunchedEffect(update) { if (update == "Проверяем релиз…") { val result = withContext(Dispatchers.IO) { runCatching {
                            val c = URL("https://api.github.com/repos/AlfaGideon/PlayWe/releases/latest").openConnection() as HttpURLConnection
                            c.connectTimeout = 8000; c.readTimeout = 8000; c.setRequestProperty("Accept", "application/vnd.github+json")
                            val json = JSONObject(c.inputStream.bufferedReader().use { it.readText() }); c.disconnect(); json.getString("tag_name") to json.getString("html_url")
                        } }; if (result.isSuccess) { val (tag, url) = result.getOrThrow(); releaseUrl = url; update = "Доступен релиз $tag · открыть" } else update = "Релиз не найден или сеть недоступна" } }
                        if (releaseUrl.isNotBlank() && update.startsWith("Доступен")) TextButton(onClick = { openRelease(releaseUrl) }) { Text("Открыть страницу релиза и APK") }
                        Text("Обновление APK публикуется через GitHub Releases. Здесь проверяется наличие релиза; установка выполняется пользователем.", Modifier.padding(top = 8.dp), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
