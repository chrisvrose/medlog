package me.kekvrose.medlog.data

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.format.DateTimeFormatter

// A standalone serializable mirror of Case for export — no Room annotations, plain types.
@Serializable
data class CaseExport(
    val id: String,
    val date: String,           // ISO-8601: yyyy-MM-dd
    val diagnosis: String,
    val surgery: String,
    val anaesthesia: String,
    val role: String,
    val anaesthesiologist: String,
    val events: String,
    val remarks: String,
    val imageUri: String?,
    val tags: List<String>,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
data class ExportEnvelope(
    val exportedAt: String,     // ISO-8601 datetime string
    val version: Int = 1,
    val cases: List<CaseExport>,
)

private val prettyJson = Json { prettyPrint = true }

class ExportRepository(private val dao: CaseDao) {

    /**
     * Exports all cases as a JSON file to the public Downloads folder.
     * Returns the file name on success, throws on failure.
     */
    suspend fun exportAllCasesToJson(context: Context): String {
        val cases = dao.getAllCases().first()
        val exports = cases.map { it.toExport() }

        val now = java.time.LocalDateTime.now()
        val nowIso = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val fileDate = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val fileName = "Medlog_export_$fileDate.json"

        val envelope = ExportEnvelope(exportedAt = nowIso, cases = exports)
        val json = prettyJson.encodeToString(envelope)

        writeToDownloads(context, fileName, json)
        return fileName
    }

    private fun writeToDownloads(context: Context, fileName: String, content: String) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/json")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values)
            ?: throw IllegalStateException("MediaStore insert returned null URI")

        try {
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("Could not open output stream for $uri")

            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }
}

private fun Case.toExport() = CaseExport(
    id = id.toString(),
    date = date.toString(),
    diagnosis = diagnosis,
    surgery = surgery,
    anaesthesia = anaesthesia,
    role = role,
    anaesthesiologist = anaesthesiologist,
    events = events,
    remarks = remarks,
    imageUri = imageUri,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
