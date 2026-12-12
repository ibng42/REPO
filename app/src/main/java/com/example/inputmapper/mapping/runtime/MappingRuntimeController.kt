package com.example.inputmapper.mapping.runtime

import com.example.inputmapper.input.InputEventHub
import com.example.inputmapper.mapping.zones.KeymapDocument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Lifecycle-owned bridge from InputEventHub to the authorized root touch injector. */
class MappingRuntimeController(
    private val scope: CoroutineScope,
    private val hub: InputEventHub,
    private val documentProvider: () -> KeymapDocument,
    private val screenSizeProvider: () -> Pair<Int, Int>,
    private val tap: (x: Int, y: Int) -> Unit,
    private val swipe: (startX: Int, startY: Int, endX: Int, endY: Int, durationMs: Int) -> Unit = { _, _, _, _, _ -> },
    private val onError: (Throwable) -> Unit = {}
) {
    private val engine = MappingRuntimeEngine()
    private var collection: Job? = null

    @Synchronized
    fun start() {
        if (collection?.isActive == true) return
        engine.reset()
        collection = scope.launch {
            hub.events.collect { event ->
                try {
                    val (width, height) = screenSizeProvider()
                    engine.process(event, documentProvider(), width, height).forEach { action ->
                        when (action) {
                            is MappingRuntimeEngine.Action.Tap -> tap(action.x, action.y)
                            is MappingRuntimeEngine.Action.Swipe -> swipe(
                                action.startX, action.startY, action.endX, action.endY, LOOK_SWIPE_DURATION_MS
                            )
                        }
                    }
                } catch (error: Throwable) {
                    if (error is kotlinx.coroutines.CancellationException) throw error
                    onError(error)
                }
            }
        }
    }

    @Synchronized
    fun stop() {
        collection?.cancel()
        collection = null
        engine.reset()
    }

    companion object {
        const val LOOK_SWIPE_DURATION_MS = 24
    }
}
