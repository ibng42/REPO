package com.example.inputmapper.mapping

import com.example.inputmapper.mapping.zones.KeyActionMode
import com.example.inputmapper.mapping.zones.KeymapDocument
import com.example.inputmapper.mapping.zones.MappingZone
import com.example.inputmapper.mapping.zones.NormRect
import com.example.inputmapper.mapping.zones.ZoneType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Documented JSON keymap format (v1). No external JSON library required.
 */
object KeymapJson {

    fun toJson(doc: KeymapDocument): String {
        val root = JSONObject()
        root.put("version", doc.version)
        root.put("name", doc.name)
        root.put("packageName", doc.packageName ?: JSONObject.NULL)
        root.put("mouseSensitivityX", doc.mouseSensitivityX.toDouble())
        root.put("mouseSensitivityY", doc.mouseSensitivityY.toDouble())
        root.put("lookZoneId", doc.lookZoneId ?: JSONObject.NULL)
        root.put("cursorVisible", doc.cursorVisible)
        val arr = JSONArray()
        doc.zones.forEach { z -> arr.put(zoneToJson(z)) }
        root.put("zones", arr)
        return root.toString(2)
    }

    fun fromJson(json: String): KeymapDocument {
        val root = JSONObject(json)
        val version = root.optInt("version", 1)
        val name = root.optString("name", "Untitled")

        val packageName: String? =
            if (root.isNull("packageName")) null else root.getString("packageName")

        val zonesArr = root.optJSONArray("zones") ?: JSONArray()
        val zones = mutableListOf<MappingZone>()
        for (i in 0 until zonesArr.length()) {
            zones += zoneFromJson(zonesArr.getJSONObject(i))
        }

        val lookZoneId: String? =
            if (root.isNull("lookZoneId")) null else root.getString("lookZoneId")

        return KeymapDocument(
            version = version,
            name = name,
            packageName = packageName,
            zones = zones,
            mouseSensitivityX = root.optDouble("mouseSensitivityX", 1.0).toFloat(),
            mouseSensitivityY = root.optDouble("mouseSensitivityY", 1.0).toFloat(),
            lookZoneId = lookZoneId,
            cursorVisible = root.optBoolean("cursorVisible", true)
        )
    }

    private fun zoneToJson(z: MappingZone): JSONObject {
        val o = JSONObject()
        o.put("id", z.id)
        o.put("type", z.type.name)
        o.put("name", z.name)
        o.put("enabled", z.enabled)
        o.put("x", z.rect.x.toDouble())
        o.put("y", z.rect.y.toDouble())
        o.put("w", z.rect.w.toDouble())
        o.put("h", z.rect.h.toDouble())
        o.put("actionMode", z.actionMode.name)
        o.put("sensitivityX", z.sensitivityX.toDouble())
        o.put("sensitivityY", z.sensitivityY.toDouble())
        o.put("deadZone", z.deadZone.toDouble())
        o.put("analogRadius", z.analogRadius.toDouble())
        o.put("macroId", z.macroId ?: JSONObject.NULL)
        o.put("notes", z.notes)
        val keys = JSONArray()
        z.keyCodes.forEach { keys.put(it) }
        o.put("keyCodes", keys)
        return o
    }

    private fun zoneFromJson(o: JSONObject): MappingZone {
        val type = try {
            ZoneType.valueOf(o.optString("type", "KEY"))
        } catch (_: Exception) {
            ZoneType.KEY
        }
        val mode = try {
            KeyActionMode.valueOf(o.optString("actionMode", "HOLD"))
        } catch (_: Exception) {
            KeyActionMode.HOLD
        }
        val keysArr = o.optJSONArray("keyCodes") ?: JSONArray()
        val keys = mutableListOf<Int>()
        for (i in 0 until keysArr.length()) keys += keysArr.getInt(i)

        val macroId: String? =
            if (o.isNull("macroId")) null else o.getString("macroId")

        return MappingZone(
            id = o.optString("id", java.util.UUID.randomUUID().toString()),
            type = type,
            name = o.optString("name", "Zone"),
            enabled = o.optBoolean("enabled", true),
            rect = NormRect(
                x = o.optDouble("x", 0.4).toFloat(),
                y = o.optDouble("y", 0.4).toFloat(),
                w = o.optDouble("w", 0.12).toFloat(),
                h = o.optDouble("h", 0.12).toFloat()
            ),
            keyCodes = keys,
            actionMode = mode,
            sensitivityX = o.optDouble("sensitivityX", 1.0).toFloat(),
            sensitivityY = o.optDouble("sensitivityY", 1.0).toFloat(),
            deadZone = o.optDouble("deadZone", 0.05).toFloat(),
            analogRadius = o.optDouble("analogRadius", 0.1).toFloat(),
            macroId = macroId,
            notes = o.optString("notes", "")
        )
    }

    /**
     * Schema check: বাধ্যতামূলক ফিল্ড (version + zones array) থাকতে হবে,
     * এবং সব zone-এর rect ধনাত্মক হতে হবে। খালি object রিজেক্ট করবে।
     */
    fun validate(json: String): Boolean {
        return try {
            val root = JSONObject(json)

            // বাধ্যতামূলক ফিল্ড
            if (!root.has("version") || root.isNull("version")) return false
            if (!root.has("zones") || root.isNull("zones")) return false
            if (root.getJSONArray("zones").length() == 0 && root.length() <= 1) return false

            val doc = fromJson(json)
            doc.version >= 1 && doc.zones.all { it.rect.w > 0f && it.rect.h > 0f }
        } catch (_: Exception) {
            false
        }
    }
}