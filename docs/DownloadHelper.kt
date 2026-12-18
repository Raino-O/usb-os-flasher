package eu.depau.etchdroid.catalog

import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment

/**
 * Thin wrapper around the system [DownloadManager]. Downloads go to the public
 * Downloads directory so the resulting content Uri can be handed straight to
 * EtchDroid's existing openUri()/write flow.
 */
object DownloadHelper {

    data class DownloadStatus(
        val id: Long,
        val status: Int,
        val progress: Int,
        val localUri: Uri?,
        val fileName: String,
        val reason: String,
    )

    private fun manager(context: Context): DownloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /** Enqueue a direct HTTP(S) download. Returns the DownloadManager id. */
    fun enqueue(context: Context, entry: CatalogEntry): Long? {
        if (!entry.canDownloadInApp) return null
        val fileName = entry.directFileName.ifBlank {
            entry.directUrl.substringAfterLast('/').substringBefore('?')
                .ifBlank { entry.id + ".iso" }
        }
        val request = DownloadManager.Request(Uri.parse(entry.directUrl))
            .setTitle(entry.name)
            .setDescription(fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
        return try {
            manager(context).enqueue(request)
        } catch (e: Exception) {
            null
        }
    }

    /** Query status/progress of a single download id. */
    fun query(context: Context, id: Long): DownloadStatus? {
        val query = DownloadManager.Query().setFilterById(id)
        val cursor: Cursor = try {
            manager(context).query(query) ?: return null
        } catch (e: Exception) {
            return null
        }
        cursor.use { c ->
            if (!c.moveToFirst()) return null
            val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val doneIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val uriIdx = c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
            val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
            val reasonIdx = c.getColumnIndex(DownloadManager.COLUMN_REASON)
            val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_FAILED
            val total = if (totalIdx >= 0) c.getLong(totalIdx) else -1L
            val done = if (doneIdx >= 0) c.getLong(doneIdx) else 0L
            val progress = if (total > 0) ((done * 100) / total).toInt() else -1
            val uriStr = if (uriIdx >= 0 && !c.isNull(uriIdx)) c.getString(uriIdx) else null
            val localUri = uriStr?.let { Uri.parse(it) }
            val title = if (titleIdx >= 0) (c.getString(titleIdx) ?: "") else ""
            val reason = if (reasonIdx >= 0) c.getInt(reasonIdx).toString() else ""
            return DownloadStatus(id, status, progress, localUri, title, reason)
        }
    }

    fun isSuccess(status: Int): Boolean = status == DownloadManager.STATUS_SUCCESSFUL
    fun isRunning(status: Int): Boolean =
        status == DownloadManager.STATUS_RUNNING || status == DownloadManager.STATUS_PENDING ||
                status == DownloadManager.STATUS_PAUSED

    /** Remove a completed/failed download record from the system download list. */
    fun remove(context: Context, id: Long) {
        try {
            manager(context).remove(id)
        } catch (_: Exception) {
        }
    }
}
