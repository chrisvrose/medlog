package me.kekvrose.medlog.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "cases")
@TypeConverters(Converters::class)
data class Case(
    @PrimaryKey
    val id: UUID = UUID.randomUUID(),
    val date: LocalDate = LocalDate.now(),
    val diagnosis: String = "",
    val surgery: String = "",
    val anaesthesia: String = "",
    val role: String = "",
    val anaesthesiologist: String = "",
    val events: String = "",
    val remarks: String = "",
    val imageUri: String? = null,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

class Converters {
    @TypeConverter
    fun fromUUID(uuid: UUID): String = uuid.toString()

    @TypeConverter
    fun toUUID(value: String): UUID = UUID.fromString(value)

    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString() // ISO-8601: yyyy-MM-dd

    @TypeConverter
    fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)

    @TypeConverter
    fun fromTagList(tags: List<String>): String = Json.encodeToString(tags)

    @TypeConverter
    fun toTagList(value: String): List<String> = Json.decodeFromString(value)
}
