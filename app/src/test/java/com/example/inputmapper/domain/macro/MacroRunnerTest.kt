package com.example.inputmapper.domain.macro

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MacroRunnerTest {
    @Test fun downUpAreBalancedAndDuplicateTransitionsAreIgnored() = runTest {
        val events = mutableListOf<MacroEvent>()
        val sequence = MacroSequence("Hold", listOf(
            MacroStep(MacroAction.KEY_DOWN, 29),
            MacroStep(MacroAction.KEY_DOWN, 29),
            MacroStep(MacroAction.DELAY, delayMs = 10),
            MacroStep(MacroAction.KEY_UP, 29),
            MacroStep(MacroAction.KEY_UP, 29)
        ))
        MacroRunner().run(sequence) { events += it }
        assertEquals(listOf(MacroEvent.KeyDown(29), MacroEvent.Wait(10), MacroEvent.KeyUp(29)), events)
    }

    @Test fun outstandingKeysAreReleasedWhenPlaybackIsCancelled() = runTest {
        val events = mutableListOf<MacroEvent>()
        val sequence = MacroSequence("Cancel", listOf(
            MacroStep(MacroAction.KEY_DOWN, 29),
            MacroStep(MacroAction.DELAY, delayMs = 1_000)
        ))
        val job = launch { MacroRunner().run(sequence) { events += it } }
        runCurrent()
        job.cancel()
        runCurrent()
        assertEquals(listOf(MacroEvent.KeyDown(29), MacroEvent.KeyUp(29)), events)
    }

    @Test fun keyTapProducesBalancedPair() = runTest {
        val events = mutableListOf<MacroEvent>()
        MacroRunner().run(MacroSequence("Tap", listOf(MacroStep(MacroAction.KEY_TAP, 30)))) { events += it }
        assertEquals(listOf(MacroEvent.KeyDown(30), MacroEvent.KeyUp(30)), events)
    }
}
