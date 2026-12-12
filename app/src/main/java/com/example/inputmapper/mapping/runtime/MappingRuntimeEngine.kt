package com.example.inputmapper.mapping.runtime

import com.example.inputmapper.domain.model.MappedInputEvent
import com.example.inputmapper.mapping.zones.KeyActionMode
import com.example.inputmapper.mapping.zones.KeymapDocument
import com.example.inputmapper.mapping.zones.MappingZone
import com.example.inputmapper.mapping.zones.ZoneType
import kotlin.math.roundToInt

/** Converts captured hardware events into bounded screen actions. */
class MappingRuntimeEngine {
    sealed interface Action {
        data class Tap(val x: Int, val y: Int) : Action
        data class Swipe(val startX: Int, val startY: Int, val endX: Int, val endY: Int) : Action
        data class TouchDown(val x: Int, val y: Int) : Action
        data class TouchMove(val x: Int, val y: Int) : Action
        data class TouchUp(val x: Int, val y: Int) : Action
        data class LongPressStart(val zoneId: String, val x: Int, val y: Int) : Action
        data class RepeatStart(val zoneId: String, val x: Int, val y: Int) : Action
        data class CancelScheduled(val zoneId: String) : Action
        data class RunMacro(val zoneId: String, val macroId: String) : Action
    }

    private val pressedKeys = mutableSetOf<Int>()
    private val zonesByPressedKey = mutableMapOf<Int, List<MappingZone>>()
    private val toggledZones = mutableMapOf<String, Pair<Int, Int>>()
    private val heldZones = mutableMapOf<String, Pair<Int, Int>>()
    private var activeLookZoneId: String? = null
    private var lookX: Int? = null
    private var lookY: Int? = null

    @Synchronized
    fun process(event: MappedInputEvent, document: KeymapDocument, width: Int, height: Int): List<Action> {
        if (width <= 0 || height <= 0) return emptyList()
        if (event is MappedInputEvent.MouseMove) return processLookMove(event.dx, event.dy, document, width, height)
        val key = event as? MappedInputEvent.Key ?: return emptyList()
        if (key.down) {
            if (!pressedKeys.add(key.keyCode)) return emptyList()
            val matches = document.zones.filter { candidate ->
                candidate.enabled && (candidate.type == ZoneType.KEY || candidate.type == ZoneType.MACRO) && key.keyCode in candidate.keyCodes
            }
            zonesByPressedKey[key.keyCode] = matches
            val actions = mutableListOf<Action>()
            matches.forEach { zone ->
                val point = zoneCenter(zone, width, height) ?: return@forEach
                val (x, y) = point
                if (zone.type == ZoneType.MACRO) {
                    zone.macroId?.takeIf { it.isNotBlank() }?.let { actions += Action.RunMacro(zone.id, it) }
                    return@forEach
                }
                when (zone.actionMode) {
                    KeyActionMode.TAP -> actions += Action.Tap(x, y)
                    KeyActionMode.DOUBLE_TAP -> { actions += Action.Tap(x, y); actions += Action.Tap(x, y) }
                    KeyActionMode.HOLD -> {
                        heldZones[zone.id] = point
                        actions += Action.TouchDown(x, y)
                    }
                    KeyActionMode.TOGGLE -> {
                        if (toggledZones.remove(zone.id) != null) actions += Action.TouchUp(x, y)
                        else { toggledZones[zone.id] = point; actions += Action.TouchDown(x, y) }
                    }
                    KeyActionMode.LONG_PRESS -> actions += Action.LongPressStart(zone.id, x, y)
                    KeyActionMode.REPEAT -> actions += Action.RepeatStart(zone.id, x, y)
                }
            }
            return actions
        }
        if (!pressedKeys.remove(key.keyCode)) return emptyList()
        val actions = mutableListOf<Action>()
        zonesByPressedKey.remove(key.keyCode).orEmpty().forEach { zone ->
            actions += Action.CancelScheduled(zone.id)
            heldZones.remove(zone.id)?.let { actions += Action.TouchUp(it.first, it.second) }
        }
        return actions
    }

    private fun processLookMove(dx: Float, dy: Float, document: KeymapDocument, width: Int, height: Int): List<Action> {
        if (!dx.isFinite() || !dy.isFinite() || (dx == 0f && dy == 0f)) return emptyList()
        val zone = document.zones.firstOrNull {
            it.enabled && (it.type == ZoneType.LOOK || it.type == ZoneType.FREE_LOOK) &&
                (document.lookZoneId == null || it.id == document.lookZoneId)
        } ?: return releaseLookTouch()
        val bounds = zoneBounds(zone, width, height) ?: return releaseLookTouch()
        val sx = (document.mouseSensitivityX * zone.sensitivityX).coerceIn(0.05f, 10f)
        val sy = (document.mouseSensitivityY * zone.sensitivityY).coerceIn(0.05f, 10f)
        val actions = mutableListOf<Action>()
        if (activeLookZoneId != zone.id || lookX == null || lookY == null) {
            actions += releaseLookTouch()
            val cx = (bounds.left + (bounds.right - bounds.left) / 2f).roundToInt().coerceIn(bounds.left, bounds.right)
            val cy = (bounds.top + (bounds.bottom - bounds.top) / 2f).roundToInt().coerceIn(bounds.top, bounds.bottom)
            activeLookZoneId = zone.id; lookX = cx; lookY = cy
            actions += Action.TouchDown(cx, cy)
        }
        val oldX = lookX ?: return actions
        val oldY = lookY ?: return actions
        val nx = (oldX + dx * sx).roundToInt().coerceIn(bounds.left, bounds.right)
        val ny = (oldY + dy * sy).roundToInt().coerceIn(bounds.top, bounds.bottom)
        if (nx != oldX || ny != oldY) { lookX = nx; lookY = ny; actions += Action.TouchMove(nx, ny) }
        return actions
    }

    @Synchronized fun releaseLookTouch(): List<Action> {
        val x = lookX; val y = lookY
        val hadTouch = activeLookZoneId != null && x != null && y != null
        activeLookZoneId = null; lookX = null; lookY = null
        return if (hadTouch) listOf(Action.TouchUp(x!!, y!!)) else emptyList()
    }

    @Synchronized fun reset(): List<Action> {
        val actions = mutableListOf<Action>()
        zonesByPressedKey.values.flatten().forEach { actions += Action.CancelScheduled(it.id) }
        heldZones.values.forEach { actions += Action.TouchUp(it.first, it.second) }
        toggledZones.values.forEach { actions += Action.TouchUp(it.first, it.second) }
        pressedKeys.clear(); zonesByPressedKey.clear(); heldZones.clear(); toggledZones.clear()
        actions += releaseLookTouch()
        return actions
    }

    private fun zoneCenter(zone: MappingZone, width: Int, height: Int): Pair<Int, Int>? {
        val x = (zone.rect.centerX() * width).roundToInt().coerceIn(0, width - 1)
        val y = (zone.rect.centerY() * height).roundToInt().coerceIn(0, height - 1)
        return x to y
    }

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int)
    private fun zoneBounds(zone: MappingZone, width: Int, height: Int): Bounds? {
        val left = (zone.rect.x.coerceIn(0f, 1f) * width).roundToInt().coerceIn(0, width - 1)
        val top = (zone.rect.y.coerceIn(0f, 1f) * height).roundToInt().coerceIn(0, height - 1)
        val right = (((zone.rect.x + zone.rect.w).coerceIn(0f, 1f) * width).roundToInt() - 1).coerceIn(left, width - 1)
        val bottom = (((zone.rect.y + zone.rect.h).coerceIn(0f, 1f) * height).roundToInt() - 1).coerceIn(top, height - 1)
        return Bounds(left, top, right, bottom)
    }
}
