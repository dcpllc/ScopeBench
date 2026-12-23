package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

object RepairStatuses {
    const val OPEN = "Open"
    const val DOCUMENTED = "Documented"
    const val REPAIRED = "Repaired"
    val all = listOf(OPEN, DOCUMENTED, REPAIRED)
}

object DefectTags {
    val all = listOf(
        "Corrosion",
        "Torn Pad",
        "Missing IC",
        "Jumper Wire",
        "Short",
        "Connector"
    )
}

object PhotoSources {
    const val EXTERNAL_UVC = "External UVC"
    const val DEVICE_MACRO = "Device Macro"
    const val IMPORTED = "Imported Photo"
}

@Entity(tableName = "repair_logs")
data class RepairLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketCode: String,
    val customerName: String,
    val phoneModel: String,
    val microscopeModel: String,
    val connectionMode: String,
    val lensUsed: String,
    val defectTagsCsv: String,
    val status: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val defectTags: List<String>
        get() = defectTagsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

@Entity(
    tableName = "inspection_photos",
    foreignKeys = [
        ForeignKey(
            entity = RepairLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["logId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("logId")]
)
data class InspectionPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val logId: Long,
    val originalPath: String,
    val annotatedPath: String? = null,
    val caption: String = "",
    val annotationsJson: String = "[]",
    val sourceType: String = PhotoSources.DEVICE_MACRO,
    val capturedAt: Long = System.currentTimeMillis()
) {
    val displayPath: String
        get() = annotatedPath?.takeIf { it.isNotBlank() } ?: originalPath
}

@Entity(tableName = "checklist_progress")
data class ChecklistProgressEntity(
    @PrimaryKey val stepId: String,
    val groupKey: String,
    val completed: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class AnnotationTool(val label: String) {
    PIN("Pin"),
    CIRCLE("Circle"),
    ARROW("Arrow"),
    STROKE("Draw")
}

data class NormalizedPoint(val x: Float, val y: Float)

data class PhotoAnnotation(
    val id: String,
    val tool: AnnotationTool,
    val colorHex: Long,
    val points: List<NormalizedPoint>,
    val label: String = "",
    val pinNumber: Int = 0
)

object AnnotationCodec {
    fun encode(items: List<PhotoAnnotation>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("tool", item.tool.name)
                put("colorHex", item.colorHex)
                put("label", item.label)
                put("pinNumber", item.pinNumber)
                val pts = JSONArray()
                item.points.forEach { p ->
                    pts.put(JSONObject().put("x", p.x.toDouble()).put("y", p.y.toDouble()))
                }
                put("points", pts)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(json: String): List<PhotoAnnotation> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val toolName = obj.optString("tool", AnnotationTool.PIN.name)
                    val tool = AnnotationTool.entries.firstOrNull { it.name == toolName }
                        ?: AnnotationTool.PIN
                    val ptsArray = obj.optJSONArray("points") ?: JSONArray()
                    val pts = buildList {
                        for (j in 0 until ptsArray.length()) {
                            val p = ptsArray.getJSONObject(j)
                            add(
                                NormalizedPoint(
                                    x = p.optDouble("x", 0.5).toFloat(),
                                    y = p.optDouble("y", 0.5).toFloat()
                                )
                            )
                        }
                    }
                    add(
                        PhotoAnnotation(
                            id = obj.optString("id", "$i"),
                            tool = tool,
                            colorHex = obj.optLong("colorHex", 0xFFF5A623L),
                            points = pts,
                            label = obj.optString("label", ""),
                            pinNumber = obj.optInt("pinNumber", 0)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
