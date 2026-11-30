package com.lifequest.app.core.utils

import com.lifequest.app.domain.models.SubtaskItem

object SubtaskSerializer {
    private const val ENTRY_SEP = "\n;;\n"
    private const val FIELD_SEP = "|::|"

    fun serialize(items: List<SubtaskItem>): String {
        if (items.isEmpty()) return ""
        return items.joinToString(ENTRY_SEP) { item ->
            val safeTitle = item.title.replace(ENTRY_SEP, " ").replace(FIELD_SEP, " ")
            "${item.id}$FIELD_SEP${if (item.isDone) "1" else "0"}$FIELD_SEP$safeTitle"
        }
    }

    fun deserialize(raw: String): List<SubtaskItem> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ENTRY_SEP).mapNotNull { entry ->
            val parts = entry.split(FIELD_SEP)
            if (parts.size >= 3) {
                SubtaskItem(
                    id = parts[0],
                    isDone = parts[1] == "1",
                    title = parts[2]
                )
            } else null
        }
    }

    fun parseCsvIds(csv: String): List<Long> =
        csv.split(",").mapNotNull { it.trim().toLongOrNull() }

    fun toCsvIds(ids: Collection<Long>): String =
        ids.distinct().joinToString(",")
}
