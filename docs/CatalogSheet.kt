package eu.depau.etchdroid.catalog

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private fun capabilityLabel(cap: FlashCapability): String = when (cap) {
    FlashCapability.DIRECT -> "可直接烧录"
    FlashCapability.COMMUNITY -> "社区镜像"
    FlashCapability.INFO -> "不支持直写"
}

private fun capabilityColor(cap: FlashCapability): Color = when (cap) {
    FlashCapability.DIRECT -> Color(0xFF2E7D32)
    FlashCapability.COMMUNITY -> Color(0xFFEF6C00)
    FlashCapability.INFO -> Color(0xFFC62828)
}

private fun openInBrowser(context: Context, url: String) {
    if (url.isBlank()) return
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
    }
}

/**
 * Bottom sheet listing all known systems. Downloading uses the system DownloadManager;
 * completed downloads call [onImageReady] with the resulting content Uri, which is fed
 * into EtchDroid's existing openUri() flash flow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogBottomSheet(
    onDismissRequest: () -> Unit,
    onImageReady: (Uri) -> Unit,
    extraEntries: List<CatalogEntry> = emptyList(),
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    val entries = remember(extraEntries) { SeedCatalog.entries + extraEntries }
    val categories = remember(entries) {
        listOf("全部") + entries.map { it.category }.distinct().sorted()
    }
    val downloads = remember { mutableStateMapOf<String, Long>() }
    val statuses = remember { mutableStateMapOf<Long, DownloadHelper.DownloadStatus>() }

    // Poll active downloads.
    LaunchedEffect(downloads.keys.toSet()) {
        while (downloads.isNotEmpty()) {
            downloads.forEach { (key, id) ->
                DownloadHelper.query(context, id)?.let { st ->
                    statuses[id] = st
                    if (DownloadHelper.isSuccess(st.status)) {
                        st.localUri?.let { onImageReady(it) }
                        downloads.remove(key)
                    } else if (st.status == DownloadManager.STATUS_FAILED) {
                        downloads.remove(key)
                    }
                }
            }
            delay(700)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "在线系统目录",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            Text(
                text = "搜索开源系统，选择后下载，烧录到 U 盘（OTG）",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索系统名称 / 分类") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Show at most a handful of category chips, scroll not needed for this seed set.
                categories.take(6).forEach { cat ->
                    FilterChip(
                        selected = categoryFilter == cat || (cat == "全部" && categoryFilter == null),
                        onClick = { categoryFilter = if (cat == "全部") null else cat },
                        label = { Text(cat, maxLines = 1) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val filtered = entries.filter { e ->
                (categoryFilter == null || e.category == categoryFilter) &&
                        (query.isBlank() || e.name.contains(query, true) ||
                                e.category.contains(query, true) || e.note.contains(query, true))
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { it.id }) { entry ->
                    CatalogItem(
                        entry = entry,
                        downloadId = downloads[entry.id],
                        status = downloads[entry.id]?.let { statuses[it] },
                        onDownload = {
                            DownloadHelper.enqueue(context, entry)?.let { downloads[entry.id] = it }
                        },
                        onOpenPage = { openInBrowser(context, entry.downloadPage) },
                    )
                }
                item {
                    Text(
                        text = "说明：标为『不支持直写』的系统（Windows 官方 ISO、macOS、官方群晖 DSM）无法用 U 盘 raw 写盘制作启动盘。请查看其官网了解正确的安装方式。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, labelColor: Color) {
    Row(modifier = Modifier.padding(top = 2.dp)) {
        Text(
            text = "$label：",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = labelColor,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CatalogItem(
    entry: CatalogEntry,
    downloadId: Long?,
    status: DownloadHelper.DownloadStatus?,
    onDownload: () -> Unit,
    onOpenPage: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = {
                        Text(
                            capabilityLabel(entry.capability),
                            style = MaterialTheme.typography.labelSmall,
                            color = capabilityColor(entry.capability),
                        )
                    },
                )
            }
            Text(
                text = entry.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.note,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            if (entry.targetHost.isNotBlank()) {
                InfoLine(label = "适配主机", value = entry.targetHost, labelColor = Color(0xFF4ED9E8))
            }
            if (entry.features.isNotBlank()) {
                InfoLine(label = "主要功能", value = entry.features, labelColor = Color(0xFF4ED9E8))
            }
            if (entry.useCase.isNotBlank()) {
                InfoLine(label = "典型用途", value = entry.useCase, labelColor = Color(0xFFFF6B8A))
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.canDownloadInApp) {
                    if (downloadId != null && status != null && DownloadHelper.isRunning(status.status)) {
                        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { if (status.progress >= 0) status.progress / 100f else 0f },
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "下载中 ${if (status.progress >= 0) "${status.progress}%" else "…"}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Button(onClick = onDownload) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.size(4.dp))
                            Text("下载")
                        }
                    }
                }
                Spacer(Modifier.size(8.dp))
                AssistChip(
                    onClick = onOpenPage,
                    enabled = entry.downloadPage.isNotBlank(),
                    label = { Text("官网") },
                    leadingIcon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Launch,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }
        }
    }
}
