package com.example.ui.screens

import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AppLanguage
import com.example.data.local.OfflineBookEntity
import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.ReadingProgress
import com.example.data.model.VideoProgress
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan

@Composable
fun LibraryScreen(
    studentSubjects: List<CurriculumSubject>,
    publishedContent: List<ContentItem>,
    offlineBooks: List<OfflineBookEntity>,
    videoProgress: List<VideoProgress>,
    readingProgress: List<ReadingProgress>,
    language: AppLanguage,
    onDownloadOffline: (ContentItem) -> Unit,
    onRemoveOffline: (String) -> Unit,
    onOpenBook: (ContentItem) -> Unit,
    onOpenVideo: (ContentItem) -> Unit
) {
    val isAr = language.isArabic
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectId by remember { mutableStateOf("all") }
    var selectedCategory by remember { mutableStateOf("all") }

    val subjectIds = remember(studentSubjects) { studentSubjects.map { it.id }.toSet() }
    val offlineIds = remember(offlineBooks) { offlineBooks.map { it.contentId }.toSet() }

    val categories = remember(isAr) {
        listOf(
            "all" to (if (isAr) "الكل" else "All"),
            "video" to (if (isAr) "دروس فيديو" else "Videos"),
            "pdf_book" to (if (isAr) "كتب المنهج" else "Books & PDFs"),
            "summary" to (if (isAr) "ملخصات" else "Summaries"),
            "exam_model" to (if (isAr) "نماذج امتحانات" else "Exam Models"),
            "lesson_note" to (if (isAr) "مذكرات" else "Notes"),
            "offline" to (if (isAr) "دون إنترنت" else "Offline")
        )
    }

    val filteredItems = remember(publishedContent, offlineBooks, subjectIds, selectedSubjectId, selectedCategory, searchQuery) {
        val onlineFiltered = publishedContent.filter { item ->
            item.subjectId in subjectIds &&
                (selectedSubjectId == "all" || item.subjectId == selectedSubjectId) &&
                when (selectedCategory) {
                    "all" -> true
                    "offline" -> item.id in offlineIds
                    else -> item.contentType == selectedCategory
                } &&
                (searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.unitTitle.contains(searchQuery, ignoreCase = true) ||
                    item.lessonTitle.contains(searchQuery, ignoreCase = true))
        }
        if (selectedCategory == "offline" && onlineFiltered.isEmpty()) {
            offlineBooks.map { ob ->
                ContentItem(
                    id = ob.contentId,
                    subjectId = ob.subjectId,
                    title = ob.title,
                    description = ob.description,
                    contentType = ob.contentType,
                    bodyText = ob.bodyText,
                    pageCount = ob.pageCount.toLong()
                )
            }
        } else onlineFiltered
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isAr) "المكتبة الرقمية ومحتوى المنهج" else "Digital Library & Curriculum",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (isAr) "ابحث في الكتب والدروس والملخصات..." else "Search books, videos, units, notes...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("library_search_input")
            )
        }

        // Subject Filter Chips (strictly student's track + specialization + shared core)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubjectId == "all",
                        onClick = { selectedSubjectId = "all" },
                        label = { Text(if (isAr) "كل موادي" else "My Subjects") }
                    )
                }
                items(studentSubjects, key = { it.id }) { sub ->
                    FilterChip(
                        selected = selectedSubjectId == sub.id,
                        onClick = { selectedSubjectId = sub.id },
                        label = { Text(if (isAr) sub.nameAr else sub.nameEn) }
                    )
                }
            }
        }

        // Category Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.first }) { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(40.dp))
                        Text(if (isAr) "لا يوجد محتوى مطابق" else "No matching curriculum resources")
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                val isVideo = item.contentType == "video"
                val isDownloaded = item.id in offlineIds
                val vp = videoProgress.firstOrNull { it.contentId == item.id }
                val rp = readingProgress.firstOrNull { it.contentId == item.id }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (isVideo) onOpenVideo(item) else onOpenBook(item) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isVideo) Icons.Default.VideoLibrary else Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${item.unitTitle} → ${item.lessonTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (vp?.completed == true) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = EmeraldSuccess)
                            } else if (isDownloaded) {
                                Icon(Icons.Default.OfflinePin, contentDescription = "Downloaded Offline", tint = EmeraldSuccess)
                            }
                        }

                        if (item.description.isNotBlank()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (rp != null && rp.totalPages > 0) {
                            LinearProgressIndicator(
                                progress = { (rp.currentPage.toFloat() / rp.totalPages).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = {},
                                label = { Text("${item.contentType.uppercase()} • ${item.difficulty}") }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!isVideo) {
                                    if (isDownloaded) {
                                        IconButton(onClick = { onRemoveOffline(item.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove Offline")
                                        }
                                    } else {
                                        IconButton(onClick = { onDownloadOffline(item) }) {
                                            Icon(Icons.Default.Download, contentDescription = "Download Offline")
                                        }
                                    }
                                }
                                Button(
                                    onClick = { if (isVideo) onOpenVideo(item) else onOpenBook(item) }
                                ) {
                                    if (isVideo) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isAr) "تشغيل" else "Watch")
                                    } else {
                                        Text(if (isAr) "قراءة" else "Read")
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
fun BookReaderDialog(
    content: ContentItem,
    initialProgress: ReadingProgress?,
    offlineBook: OfflineBookEntity?,
    language: AppLanguage,
    onSaveProgress: (Int, Int, List<Long>, String, Boolean) -> Unit,
    onDownloadOffline: () -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = language.isArabic
    val sourceText = offlineBook?.bodyText?.ifBlank { content.bodyText } ?: content.bodyText.ifBlank { content.description }
    val chunks = remember(sourceText) {
        val lines = sourceText.split("\n").filter { it.isNotBlank() }
        if (lines.isEmpty()) listOf(content.description)
        else lines.chunked(4).map { it.joinToString("\n\n") }
    }
    val totalPages = chunks.size.coerceAtLeast(1)
    var currentPage by remember {
        mutableIntStateOf((offlineBook?.currentPage ?: initialProgress?.currentPage?.toInt() ?: 1).coerceIn(1, totalPages))
    }
    var zoomSp by remember { mutableFloatStateOf(16f) }
    var searchInDoc by remember { mutableStateOf("") }
    var bookmarks by remember {
        mutableStateOf(
            initialProgress?.bookmarks
                ?: offlineBook?.bookmarksCsv?.split(",")?.mapNotNull { it.toLongOrNull() }
                ?: emptyList()
        )
    }
    var notesText by remember {
        mutableStateOf(offlineBook?.notesText ?: initialProgress?.notesText ?: "")
    }
    var showNotesPanel by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = {
            onSaveProgress(currentPage, totalPages, bookmarks, notesText, offlineBook != null)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        onSaveProgress(currentPage, totalPages, bookmarks, notesText, offlineBook != null)
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Close Reader")
                    }
                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val pageLong = currentPage.toLong()
                        bookmarks = if (pageLong in bookmarks) bookmarks - pageLong else bookmarks + pageLong
                        onSaveProgress(currentPage, totalPages, bookmarks, notesText, offlineBook != null)
                    }) {
                        Icon(
                            imageVector = if (currentPage.toLong() in bookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Toggle Bookmark",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (offlineBook == null) {
                        IconButton(onClick = onDownloadOffline) {
                            Icon(Icons.Default.Download, contentDescription = "Save Offline")
                        }
                    } else {
                        Icon(Icons.Default.OfflinePin, contentDescription = "Offline Available", tint = EmeraldSuccess)
                    }
                }

                // In-document search + Zoom + Notes toggle
                OutlinedTextField(
                    value = searchInDoc,
                    onValueChange = { q ->
                        searchInDoc = q
                        if (q.isNotBlank()) {
                            val matchIdx = chunks.indexOfFirst { it.contains(q, ignoreCase = true) }
                            if (matchIdx >= 0) currentPage = matchIdx + 1
                        }
                    },
                    placeholder = { Text(if (isAr) "بحث داخل المستند..." else "Search inside document...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (isAr) "تكبير:" else "Zoom:", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = zoomSp,
                        onValueChange = { zoomSp = it },
                        valueRange = 13f..26f,
                        modifier = Modifier.weight(1f)
                    )
                    AssistChip(
                        onClick = { showNotesPanel = !showNotesPanel },
                        label = { Text(if (isAr) "ملاحظاتي" else "Notes") }
                    )
                }

                if (showNotesPanel) {
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(if (isAr) "ملاحظاتك على هذا الكتاب" else "Your Study Notes") },
                        modifier = Modifier.fillMaxWidth().height(110.dp)
                    )
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${content.unitTitle} • ${content.lessonTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = chunks[currentPage - 1],
                            fontSize = zoomSp.sp,
                            lineHeight = (zoomSp * 1.5f).sp
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { currentPage.toFloat() / totalPages },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentPage > 1) {
                                currentPage--
                                onSaveProgress(currentPage, totalPages, bookmarks, notesText, offlineBook != null)
                            }
                        },
                        enabled = currentPage > 1
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (isAr) "السابق" else "Prev")
                    }
                    Text(
                        text = if (isAr) "صفحة $currentPage من $totalPages" else "Page $currentPage / $totalPages",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = {
                            if (currentPage < totalPages) {
                                currentPage++
                                onSaveProgress(currentPage, totalPages, bookmarks, notesText, offlineBook != null)
                            }
                        },
                        enabled = currentPage < totalPages
                    ) {
                        Text(if (isAr) "التالي" else "Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    content: ContentItem,
    allVideos: List<ContentItem>,
    initialProgress: VideoProgress?,
    language: AppLanguage,
    onSelectVideo: (ContentItem) -> Unit,
    onSaveProgress: (ContentItem, Long, Long, Boolean, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = language.isArabic
    var speed by remember(content.id) { mutableStateOf((initialProgress?.playbackSpeed ?: 1.0).toFloat()) }
    var qualityLabel by remember { mutableStateOf("720p HD") }
    var isFullscreen by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val currentIdx = allVideos.indexOfFirst { it.id == content.id }
    val prevVideo = if (currentIdx > 0) allVideos[currentIdx - 1] else null
    val nextVideo = if (currentIdx in 0 until allVideos.lastIndex) allVideos[currentIdx + 1] else null

    fun persistProgress(completed: Boolean) {
        val vv = videoViewRef
        val pos = vv?.currentPosition?.toLong() ?: initialProgress?.positionMs ?: 0L
        val dur = vv?.duration?.toLong()?.takeIf { it > 0L } ?: (content.durationSeconds * 1000L).coerceAtLeast(1000L)
        onSaveProgress(content, pos, dur, completed, speed.toDouble())
    }

    DisposableEffect(content.id) {
        onDispose {
            persistProgress(false)
        }
    }

    Dialog(
        onDismissRequest = {
            persistProgress(false)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                if (!isFullscreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            persistProgress(false)
                            onDismiss()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Player")
                        }
                        Text(
                            text = content.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { isFullscreen = true }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen")
                        }
                    }
                }

                // Online Video Streaming Surface
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isFullscreen) Modifier.weight(1f) else Modifier.height(230.dp))
                        .background(MidnightNavy),
                    contentAlignment = Alignment.Center
                ) {
                    val streamUrl = content.mediaUrl.ifBlank {
                        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
                    }
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(Uri.parse(streamUrl))
                                setOnPreparedListener { mp ->
                                    mediaPlayerRef = mp
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        try {
                                            mp.playbackParams = PlaybackParams().setSpeed(speed)
                                        } catch (_: Exception) {}
                                    }
                                    val resumeMs = initialProgress?.positionMs?.toInt() ?: 0
                                    if (resumeMs > 1000) seekTo(resumeMs)
                                    start()
                                }
                                setOnCompletionListener {
                                    persistProgress(true)
                                }
                                videoViewRef = this
                            }
                        },
                        update = { vv ->
                            videoViewRef = vv
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isFullscreen) {
                        IconButton(
                            onClick = { isFullscreen = false },
                            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                        ) {
                            Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Fullscreen", tint = QuantumCyan)
                        }
                    }
                }

                if (!isFullscreen) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Speed + Quality + Mark Complete
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            listOf(1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                FilterChip(
                                    selected = speed == spd,
                                    onClick = {
                                        speed = spd
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            try {
                                                mediaPlayerRef?.playbackParams = PlaybackParams().setSpeed(spd)
                                            } catch (_: Exception) {}
                                        }
                                    },
                                    label = { Text("${spd}x") }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("720p HD", "480p SD", "Auto").forEach { q ->
                                    FilterChip(
                                        selected = qualityLabel == q,
                                        onClick = { qualityLabel = q },
                                        label = { Text(q) }
                                    )
                                }
                            }
                            Button(onClick = { persistProgress(true) }) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isAr) "إتمام الدرس" else "Complete")
                            }
                        }

                        // Next & Previous Lesson
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (prevVideo != null) { persistProgress(false); onSelectVideo(prevVideo) } },
                                enabled = prevVideo != null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isAr) "الدرس السابق" else "Previous Lesson")
                            }
                            Button(
                                onClick = { if (nextVideo != null) { persistProgress(false); onSelectVideo(nextVideo) } },
                                enabled = nextVideo != null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isAr) "الدرس التالي" else "Next Lesson")
                            }
                        }

                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${content.unitTitle} → ${content.lessonTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(content.description, style = MaterialTheme.typography.bodyLarge)
                                if (content.bodyText.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (isAr) "مصادر وملخص الدرس:" else "Related Lesson Notes & Resources:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(content.bodyText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
