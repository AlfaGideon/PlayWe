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
    val filtered = screens.filter { (selected == "Все" || it.category == selected) && (!favoritesOnly || it.name in favorites) && (query.isBlank() || it.name.contains(query, true) || it.category.contains(query, true) || it.note.contains(query, true)) }
    MaterialTheme(colorScheme = lightColorScheme(primary = green, background = bg, surface = Color.White, onBackground = ink)) {
        if (detail != null) {
            val item = detail!!
            Scaffold(topBar = { TopAppBar(title = { Text("Экран", fontWeight = FontWeight.Bold) }, navigationIcon = { Text("‹", Modifier.clickable { detail = null }.padding(horizontal = 18.dp), color = green, style = MaterialTheme.typography.headlineMedium) }) }) { p ->
                Column(Modifier.fillMaxSize().padding(p).padding(22.dp)) {
                    Text(item.category.uppercase(), color = green, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(10.dp)); Text(item.simple, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp)); Text(item.note, style = MaterialTheme.typography.bodyLarge)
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
