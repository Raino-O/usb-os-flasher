package eu.depau.etchdroid.gadget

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GadgetBottomSheet(onDismissRequest: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val accent = Color(0xFF4ED9E8)

    var checking by remember { mutableStateOf(true) }
    var rootOk by remember { mutableStateOf(false) }
    var configfsOk by remember { mutableStateOf(false) }
    var massOk by remember { mutableStateOf(false) }
    var udc by remember { mutableStateOf<String?>(null) }
    var images by remember { mutableStateOf<List<GadgetManager.ImageFile>>(emptyList()) }
    var selected by remember { mutableStateOf<GadgetManager.ImageFile?>(null) }
    var cdrom by remember { mutableStateOf(false) }
    var mounted by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val r = GadgetManager.isRootAvailable()
            rootOk = r
            if (r) {
                configfsOk = GadgetManager.configfsSupported()
                massOk = GadgetManager.massStorageSupported()
                udc = GadgetManager.getUdc()
                mounted = GadgetManager.currentUdc().isNotEmpty()
                images = GadgetManager.listImages()
            }
            checking = false
        }
    }

    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("手机当 U 盘", style = MaterialTheme.typography.titleLarge, color = accent)
            Text(
                "把手机模拟成 USB 磁盘插到电脑上，电脑从手机启动安装系统",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            if (checking) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accent)
                }
            } else {
                // 状态卡片
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusRow("Root 权限", rootOk, accent)
                        StatusRow("ConfigFS 支持", configfsOk, accent)
                        StatusRow("mass_storage 内核支持", massOk, accent)
                        StatusRow("USB 控制器", udc != null, accent, udc ?: "未检测到")
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (!rootOk) {
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(
                                Icons.Default.Warning, contentDescription = null,
                                tint = Color(0xFFFF6B8A)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                "需要 Root：本机未检测到 su。该功能要求 KernelSU / Magisk / APatch 授权，且内核支持 USB gadget mass_storage。普通未 root 手机无法使用。",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                } else if (!configfsOk || !massOk || udc == null) {
                    Text(
                        "当前内核缺少必要支持（configfs / mass_storage / UDC），无法把手机模拟成 U 盘。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFF6B8A),
                    )
                } else {
                    Text("选择镜像文件", style = MaterialTheme.typography.titleMedium)
                    if (images.isEmpty()) {
                        Text(
                            "未找到 .img / .iso 镜像。先把镜像下载到手机「下载」目录再回来。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyColumn(Modifier.height(180.dp)) {
                            items(images) { img ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                ) {
                                    Row(
                                        Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        androidx.compose.material3.RadioButton(
                                            selected = selected?.path == img.path,
                                            onClick = { selected = img },
                                        )
                                        Column(Modifier.weight(1f)) {
                                            Text(img.name, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${img.sizeMb} MB",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = cdrom, onCheckedChange = { cdrom = it })
                        Spacer(Modifier.size(8.dp))
                        Text("以 CD-ROM 模式导出（ISO 启动盘需开启）")
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = selected != null && !busy && !mounted,
                            onClick = {
                                busy = true
                                val img = selected!!
                                val u = udc!!
                                log = "正在挂载…"
                                Thread {
                                    val res = GadgetManager.mount(img.path, u, cdrom)
                                    val bound = GadgetManager.currentUdc().isNotEmpty()
                                    busy = false
                                    mounted = bound
                                    log = if (res.ok && bound) {
                                        "已挂载：把手机插到电脑，电脑会识别为 USB 磁盘 / 光驱。用完点「卸载」。"
                                    } else {
                                        "挂载失败：${res.err.take(200)} / ${res.out.take(200)}"
                                    }
                                }.start()
                            },
                        ) {
                            androidx.compose.material3.Icon(Icons.Default.Usb, contentDescription = null)
                            Spacer(Modifier.size(4.dp))
                            Text("挂载为 U 盘")
                        }
                        OutlinedButton(
                            enabled = !busy,
                            onClick = {
                                busy = true
                                Thread {
                                    val res = GadgetManager.unmount()
                                    busy = false
                                    mounted = GadgetManager.currentUdc().isNotEmpty()
                                    log = if (res.ok) "已卸载，手机恢复正常 USB 模式。" else "卸载失败：${res.err}"
                                }.start()
                            },
                        ) { Text("卸载") }
                    }

                    if (busy) {
                        Spacer(Modifier.size(8.dp))
                        CircularProgressIndicator(color = accent, strokeWidth = 2.dp)
                    }
                    if (log.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(log, style = MaterialTheme.typography.bodySmall)
                    }
                    if (mounted) {
                        Spacer(Modifier.height(6.dp))
                        AssistChip(onClick = {}, enabled = false, label = {
                            Text("● 正在作为 U 盘导出", color = accent)
                        })
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatusRow(label: String, ok: Boolean, accent: Color, detail: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Icon(
            if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (ok) accent else Color(0xFFFF6B8A),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        detail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = accent) }
    }
}
