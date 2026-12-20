package com.huang1988pioneer.mediaconverter.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.runtime.remember
import com.huang1988pioneer.mediaconverter.BuildConfig
import com.huang1988pioneer.mediaconverter.Session
import com.huang1988pioneer.mediaconverter.engine.DownloadPolicy
import com.huang1988pioneer.mediaconverter.model.DownloadTask
import com.huang1988pioneer.mediaconverter.model.SearchHit
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(shareVersion: Int) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val state by Session.state.collectAsState()
    var page by rememberSaveable(shareVersion) { mutableStateOf(0) }
    var clearDialog by rememberSaveable { mutableStateOf(false) }
    var recentOpen by rememberSaveable { mutableStateOf(false) }
    val urls = DownloadPolicy.splitUrls(state.urlText)
    if (clearDialog)
        AlertDialog(
            onDismissRequest = { clearDialog = false },
            title = { Text("清除下載紀錄？") },
            text = { Text("將清除已結束的任務和最近連結。已下載檔案、進行中的任務、最愛與設定都會保留。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        Session.clearHistory()
                        clearDialog = false
                    }
                ) {
                    Text("確認清除", color = Danger)
                }
            },
            dismissButton = { TextButton(onClick = { clearDialog = false }) { Text("取消") } },
        )
    var advanced by rememberSaveable { mutableStateOf(false) }
    val tabs =
        listOf(
            "轉換" to Icons.Filled.GraphicEq,
            "搜尋" to Icons.Filled.Search,
            "下載" to Icons.Filled.Download,
            "最愛" to Icons.Filled.Star,
        )
    val active = state.tasks.filter { it.status == "queued" || it.status == "running" }
    BackHandler(page != 0) { page = 0 }

    val cookiesPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) Session.importCookies(context, uri)
        }
    val notificationPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            Session.enqueueAndStart(context)
        }

    fun startConvert() {
        if (!Session.hasValidInput()) return
        val needsNotification =
            Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
        if (needsNotification) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Session.enqueueAndStart(context)
        }
    }

    Scaffold(
        containerColor = BgApp,
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                tabs.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = page == index,
                        onClick = { page = index },
                        icon = { Icon(icon, null) },
                        label = {
                            Text(
                                if (index == 2 && active.isNotEmpty()) "下載 (${active.size})"
                                else label
                            )
                        },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            key(page) {
                Column(
                    modifier =
                        Modifier.widthIn(max = 620.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val title = listOf("影音轉換大師", "搜尋影片", "我的下載", "我的最愛")[page]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                title,
                                fontSize = 26.sp,
                                lineHeight = 34.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (page == 0)
                                Text("YouTube  /  Bilibili", color = Teal, fontSize = 14.sp)
                        }
                        val wave = Teal
                        Canvas(Modifier.width(86.dp).height(44.dp)) {
                            val bars = listOf(2, 4, 7, 3, 6, 10, 7, 4, 8, 5, 3, 6, 2)
                            bars.forEachIndexed { i, h ->
                                val x = size.width * (i + .5f) / bars.size
                                val y = size.height * h / 22f
                                drawLine(
                                    if (i in 4..7) wave else wave.copy(alpha = .42f),
                                    Offset(x, center.y - y),
                                    Offset(x, center.y + y),
                                    4.dp.toPx(),
                                    StrokeCap.Round,
                                )
                            }
                        }
                    }
                    if (page == 0 || state.prepareError != null) {
                        Text(
                            state.status,
                            color = if (state.prepareError != null) Danger else TextSecondary,
                            fontSize = 14.sp,
                        )
                        if (state.prepareError != null) {
                            OutlinedButton(
                                onClick = { Session.prepare(context, manualUpdate = true) }
                            ) {
                                Text("重試準備")
                            }
                        }
                    }
                    if (page == 0) {
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "影片網址",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        val text = clipboard.getText()?.text.orEmpty()
                                        val updated =
                                            DownloadPolicy.appendLinks(state.urlText, text)
                                        if (updated != state.urlText) Session.setUrl(updated)
                                    }
                                ) {
                                    Icon(Icons.Filled.ContentPaste, null)
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (urls.isEmpty()) "貼上" else "追加")
                                }
                                TextButton(
                                    onClick = { Session.parse(context) },
                                    enabled = !state.parsing && state.ready,
                                ) {
                                    Text(if (state.parsing) "解析中…" else "解析網址")
                                }
                            }
                            OutlinedTextField(
                                value = state.urlText,
                                onValueChange = Session::setUrl,
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                placeholder = { Text("貼上影片連結，每行一個網址") },
                            )
                            if (state.urlText.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "共 ${urls.size} 個連結",
                                        color = TextSecondary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { Session.setUrl("") }) { Text("清空") }
                                }
                            }
                            urls.forEachIndexed { index, url ->
                                state.previewFailures[url]?.let { error ->
                                    HorizontalDivider()
                                    Text(
                                        "${index + 1}. ${platformOf(url)}",
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        url,
                                        modifier =
                                            Modifier.clickable { Session.openPage(context, url) },
                                        color = Teal,
                                    )
                                    Text(error, color = Danger)
                                }
                                state.previews[url]?.let { preview ->
                                    HorizontalDivider()
                                    Text(
                                        "${index + 1}. ${platformOf(url)}",
                                        color = Teal,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Cover(preview.thumbnailUrl, Modifier.fillMaxWidth().height(144.dp), true)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            preview.title,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            listOfNotNull(
                                                    preview.uploader,
                                                    preview.durationSeconds?.let {
                                                        formatDuration(it)
                                                    },
                                                    preview.viewCount?.let {
                                                        "${formatCount(it)} 次觀看"
                                                    },
                                                    preview.uploadDate,
                                                    preview.accessLabel,
                                                )
                                                .joinToString("  ·  "),
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                        )
                                        Row {
                                            TextButton(
                                                onClick = { Session.openPage(context, preview.url) }
                                            ) {
                                                Text("開啟原片")
                                            }
                                            TextButton(
                                                onClick = {
                                                    Session.favorite(
                                                        preview.title,
                                                        preview.url,
                                                        platformOf(preview.url),
                                                    )
                                                }
                                            ) {
                                                Text("加入最愛")
                                            }
                                        }
                                    }
                                }
                            }
                            state.previewError?.let { Text(it, color = Danger, fontSize = 13.sp) }
                        }
                        Panel {
                            Text("輸出格式", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("MP4", "MP3").forEach { format ->
                                    val video = format == "MP4"
                                    FilterChip(
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        selected = state.format == format,
                                        onClick = { Session.setFormat(format, state.quality) },
                                        leadingIcon = {
                                            Icon(
                                                if (video) Icons.Filled.Movie
                                                else Icons.Filled.MusicNote,
                                                null,
                                            )
                                        },
                                        label = { Text(format, fontWeight = FontWeight.Bold) },
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                }
                            }
                            if (state.format == "MP4") {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("480P", "720P", "1080P", "4K").forEach { quality ->
                                        FilterChip(
                                            selected = state.quality == quality,
                                            onClick = { Session.setFormat("MP4", quality) },
                                            label = { Text(quality) },
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { startConvert() },
                            enabled = state.ready && !state.preparing,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 16.dp),
                        ) {
                            Icon(Icons.Filled.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (state.preparing) "正在準備工具…"
                                else if (urls.size > 1) "開始轉換（${urls.size} 筆）" else "開始轉換",
                                fontSize = 17.sp,
                            )
                        }
                        if (state.recentLinks.isNotEmpty()) {
                            SectionCard("最近連結", recentOpen, { recentOpen = !recentOpen }) {
                                state.recentLinks.forEach { group ->
                                    TextButton(
                                        onClick = {
                                            Session.setUrl(group)
                                            recentOpen = false
                                        }
                                    ) {
                                        Text(
                                            "${group.lines().size} 筆  ${group.substringBefore('\n')}",
                                            maxLines = 2,
                                        )
                                    }
                                }
                            }
                        }
                        SectionCard(
                            listOfNotNull(
                                    "進階設定",
                                    if (state.subtitles) "字幕" else null,
                                    if (state.playlist) "播放清單" else null,
                                )
                                .joinToString("  /  "),
                            advanced,
                            { advanced = !advanced },
                        ) {
                            Text("外觀", fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("system" to "跟隨系統", "light" to "淺色", "dark" to "深色")
                                    .forEach { (id, label) ->
                                        FilterChip(
                                            selected = state.theme == id,
                                            onClick = { Session.setTheme(id) },
                                            label = { Text(label) },
                                        )
                                    }
                            }
                            ToggleRow(
                                "字幕搭配",
                                "中文優先 .srt；MP4 內嵌，MP3 另存 .lrc",
                                state.subtitles,
                                Session::setSubtitles,
                            )
                            ToggleRow(
                                "播放清單",
                                "下載整份清單，預設只轉單一影片",
                                state.playlist,
                                Session::setPlaylist,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Cookies",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        state.cookiesLabel ?: "未設定。會員或登入限制的影片才需要。",
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        cookiesPicker.launch(
                                            arrayOf("text/plain", "application/octet-stream", "*/*")
                                        )
                                    }
                                ) {
                                    Text("匯入")
                                }
                                TextButton(
                                    onClick = { Session.clearCookies(context) },
                                    enabled = state.cookiesLabel != null,
                                ) {
                                    Text("清除")
                                }
                            }
                            Text(
                                "v${BuildConfig.VERSION_NAME}  /  yt-dlp ${state.ytdlpVersion ?: "—"}",
                                color = TextMuted,
                                fontSize = 13.sp,
                            )
                            TextButton(
                                onClick = { Session.prepare(context, manualUpdate = true) },
                                enabled = !state.preparing,
                            ) {
                                Text("更新 yt-dlp")
                            }
                        }
                    }

                    if (page == 1) {
                        Panel {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = Session::setSearchQuery,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text("關鍵字") },
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                        "both" to "兩者",
                                        "youtube" to "YouTube",
                                        "bilibili" to "Bilibili",
                                    )
                                    .forEach { (id, label) ->
                                        FilterChip(
                                            selected = state.searchPlatform == id,
                                            onClick = { Session.setSearchPlatform(id) },
                                            label = { Text(label) },
                                        )
                                    }
                            }
                            Text("顯示筆數", color = TextSecondary, fontSize = 14.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(5, 8, 12).forEach { count ->
                                    FilterChip(
                                        selected = state.searchLimit == count,
                                        onClick = { Session.setSearchLimit(count) },
                                        label = { Text("$count 筆") },
                                    )
                                }
                            }
                            Button(
                                onClick = { Session.search() },
                                enabled = state.ready && !state.searching,
                            ) {
                                Text(if (state.searching) "搜尋中…" else "搜尋")
                            }
                            if (state.searchStatus.isNotBlank()) {
                                Text(state.searchStatus, color = TextSecondary, fontSize = 13.sp)
                            }
                            if (state.recentSearches.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "最近搜尋",
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = Session::clearRecent) { Text("清除全部") }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.recentSearches.forEach { recent ->
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                Session.setSearchQuery(recent.query)
                                                Session.setSearchPlatform(recent.platform)
                                                Session.search()
                                            },
                                            label = { Text(recent.query) },
                                            trailingIcon = {
                                                IconButton(
                                                    onClick = {
                                                        Session.removeRecent(
                                                            recent.query,
                                                            recent.platform,
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Delete,
                                                        contentDescription = "移除",
                                                        tint = TextMuted,
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            state.searchResults.forEach { hit ->
                                SearchRow(hit, { page = 0 }, { startConvert() })
                            }
                        }
                    }

                    if (page == 2) {
                        if (state.todayCount > 0) Text("今日轉換 ${state.todayCount} 筆", color = Teal)
                        Text("進行中 (${active.size})", fontWeight = FontWeight.Bold)
                        Panel {
                            if (active.isEmpty()) {
                                Text("還沒有進行中的轉換", color = TextMuted, fontSize = 13.sp)
                            }
                            active.forEach { task -> TaskRow(task) }
                        }

                        val done =
                            state.tasks.filter {
                                it.status == "done" ||
                                    it.status == "failed" ||
                                    it.status == "canceled"
                            }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "下載紀錄 (${done.size})",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            if (done.isNotEmpty() || state.recentLinks.isNotEmpty()) {
                                TextButton(onClick = { clearDialog = true }) { Text("清除紀錄") }
                            }
                        }
                        val failed = done.filter { it.status == "failed" }.map { it.url }.distinct()
                        if (failed.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    Session.setUrl(failed.joinToString("\n"))
                                    page = 0
                                }
                            ) {
                                Text("帶入失敗連結（${failed.size} 筆）")
                            }
                        }
                        Panel {
                            if (done.isEmpty()) {
                                Text(
                                    "完成的檔案會出現在這裡，也會存到「下載/影音轉換大師」。",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                )
                            }
                            done.forEachIndexed { index, task ->
                                if (index > 0) HorizontalDivider()
                                TaskRow(task) {
                                    Session.setUrl(task.url)
                                    page = 0
                                }
                            }
                        }
                    }
                    if (page == 3) {
                        Panel {
                            if (state.favorites.isEmpty()) {
                                Text("解析或搜尋後可以加入最愛。", color = TextMuted, fontSize = 13.sp)
                            }
                            state.favorites.forEach { fav ->
                                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Text(fav.title, fontWeight = FontWeight.Medium)
                                    Text(fav.url, color = TextMuted, fontSize = 12.sp, maxLines = 1)
                                    Row {
                                        TextButton(
                                            onClick = {
                                                Session.setUrl(fav.url)
                                                page = 0
                                            }
                                        ) {
                                            Text("使用網址")
                                        }
                                        TextButton(
                                            onClick = {
                                                Session.setUrl(fav.url)
                                                page = 0
                                                Session.parse(context)
                                            }
                                        ) {
                                            Text("解析")
                                        }
                                        TextButton(onClick = { Session.removeFavorite(fav.url) }) {
                                            Text("移除")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextMuted, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SectionCard(
    title: String,
    open: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Panel {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(
                if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (open) "收合" else "展開",
            )
        }
        if (open) content()
    }
}

@Composable
private fun SearchRow(hit: SearchHit, showConverter: () -> Unit, convert: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            hit.platform,
            color = if (hit.platform == "Bilibili") Pink else Teal,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(hit.title, fontWeight = FontWeight.Medium, color = TextPrimary)
        Text(
            listOfNotNull(
                    hit.uploader,
                    hit.durationSeconds?.let { formatDuration(it) },
                    hit.viewCount?.let { "${formatCount(it)} 次觀看" },
                )
                .joinToString("  ·  "),
            color = TextSecondary,
            fontSize = 12.sp,
        )
        Row {
            TextButton(
                onClick = {
                    Session.useSearchHit(hit)
                    showConverter()
                }
            ) {
                Text("使用網址")
            }
            TextButton(
                onClick = {
                    Session.useSearchHit(hit)
                    showConverter()
                    Session.parse(context)
                }
            ) {
                Text("解析")
            }
            TextButton(
                onClick = {
                    Session.setUrl(hit.url)
                    showConverter()
                    convert()
                }
            ) {
                Text("轉換")
            }
            IconButton(onClick = { Session.favorite(hit.title, hit.url, hit.platform) }) {
                Icon(Icons.Filled.Star, contentDescription = "加入最愛", tint = Pink)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskRow(task: DownloadTask, reuse: (() -> Unit)? = null) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Cover(task.thumbnail, Modifier.width(88.dp).height(50.dp), false)
            Text(task.outputName ?: task.title, fontWeight = FontWeight.Medium, maxLines = 2)
        }
        task.resolution?.let { Text("實際解析度 $it", color = Teal, fontSize = 14.sp) }
        if (task.status == "failed") {
            Text(
                task.url,
                modifier = Modifier.clickable { Session.openPage(context, task.url) },
                color = Teal,
            )
        }
        Text(
            buildString {
                append(if (task.format == "MP3") "MP3" else "MP4 目標 ${task.quality}")
                append("  ·  ")
                append(statusLabel(task.status))
                if (task.status == "running") append(" ${task.progress.toInt()}%")
                if (task.detail.isNotBlank()) {
                    append("  ·  ")
                    append(task.detail)
                }
            },
            color = TextSecondary,
            fontSize = 12.sp,
        )
        if (task.status == "running" || task.status == "queued") {
            LinearProgressIndicator(
                progress = { (task.progress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        task.error?.let { Text(it, color = Danger, fontSize = 12.sp) }
        FlowRow {
            if (task.status == "failed") {
                TextButton(onClick = { Session.retry(context, task.id) }) { Text("重試") }
            }
            if (reuse != null)
                TextButton(onClick = reuse) {
                    Text(if (task.status == "failed") "重新設定" else "帶入網址")
                }
            if (task.status == "queued" || task.status == "running") {
                TextButton(onClick = { Session.cancel(task.id) }) { Text("取消") }
            }
            if (task.status == "done") {
                TextButton(onClick = { Session.openOutput(context, task) }) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                    Text("開啟")
                }
                TextButton(onClick = { Session.shareOutput(context, task) }) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text("分享")
                }
            }
            if (task.status != "running") {
                TextButton(onClick = { Session.removeTask(task.id) }) { Text("移除") }
            }
        }
    }
}

private fun statusLabel(status: String) =
    when (status) {
        "queued" -> "排隊"
        "running" -> "轉換中"
        "done" -> "完成"
        "failed" -> "失敗"
        "canceled" -> "已取消"
        else -> status
    }

private fun platformOf(url: String) =
    if (url.contains("bilibili.com", true) || url.contains("b23.tv", true)) "Bilibili"
    else "YouTube"

private fun formatDuration(seconds: Double): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val secs = total % 60
    return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    else String.format(Locale.US, "%d:%02d", minutes, secs)
}

private fun formatCount(value: Long): String {
    return when {
        value >= 100_000_000 -> String.format(Locale.US, "%.1f億", value / 100_000_000.0)
        value >= 10_000 -> String.format(Locale.US, "%.1f萬", value / 10_000.0)
        else -> String.format(Locale.US, "%,d", value)
    }
}

@Composable
private fun Cover(url: String?, modifier: Modifier, showMissing: Boolean) {
    val context = LocalContext.current
    if (url.isNullOrBlank()) {
        if (showMissing) Text("無預覽圖", color = TextMuted)
        return
    }
    val request = remember(url, context) {
        val secure = url.replaceFirst(Regex("^http://"), "https://")
        ImageRequest.Builder(context).data(secure).apply {
            if (android.net.Uri.parse(secure).host?.endsWith(".hdslb.com") == true) {
                addHeader("Referer", "https://www.bilibili.com/")
            }
        }.build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        error = { if (showMissing) Text("無預覽圖", color = TextMuted) },
    )
}
