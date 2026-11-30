package com.lifequest.app.core.utils

import com.lifequest.app.domain.models.SubtaskItem
import org.junit.Assert.assertEquals
import org.junit.Test

class SubtaskSerializerTest {

    @Test
    fun `serialize and deserialize roundtrip preserves subtasks`() {
        val items = listOf(
            SubtaskItem(id = "1", title = "Draft outline", isDone = true),
            SubtaskItem(id = "2", title = "Write tests", isDone = false)
        )
        val raw = SubtaskSerializer.serialize(items)
        val restored = SubtaskSerializer.deserialize(raw)
        assertEquals(items, restored)
    }
}
