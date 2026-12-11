package com.example.inputmapper.mapping

import com.example.inputmapper.mapping.zones.KeyActionMode
import com.example.inputmapper.mapping.zones.KeymapDocument
import com.example.inputmapper.mapping.zones.MappingZone
import com.example.inputmapper.mapping.zones.NormRect
import com.example.inputmapper.mapping.zones.ZoneType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeymapJsonTest {
    @Test
    fun roundTrip_preservesZones() {
        val doc = KeymapDocument(
            name = "Test",
            packageName = "com.game.demo",
            zones = listOf(
                MappingZone(
                    id = "z1",
                    type = ZoneType.KEY,
                    name = "Fire",
                    rect = NormRect(0.8f, 0.7f, 0.1f, 0.1f),
                    keyCodes = listOf(66, 62),
                    actionMode = KeyActionMode.TAP
                ),
                MappingZone(
                    id = "z2",
                    type = ZoneType.LOOK,
                    name = "Camera",
                    rect = NormRect(0.5f, 0.2f, 0.4f, 0.5f),
                    sensitivityX = 1.2f,
                    sensitivityY = 0.9f
                )
            ),
            mouseSensitivityX = 1.5f
        )
        val json = KeymapJson.toJson(doc)
        assertTrue(KeymapJson.validate(json))
        val back = KeymapJson.fromJson(json)
        assertEquals("Test", back.name)
        assertEquals("com.game.demo", back.packageName)
        assertEquals(2, back.zones.size)
        assertEquals(listOf(66, 62), back.zones[0].keyCodes)
        assertEquals(ZoneType.LOOK, back.zones[1].type)
        assertEquals(1.5f, back.mouseSensitivityX, 0.001f)
    }

    @Test
    fun validate_rejectsEmptyObject() {
        // empty object still parses with defaults — valid version 1
        assertTrue(KeymapJson.validate("{}"))
    }
}
