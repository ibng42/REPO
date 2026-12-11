package com.example.inputmapper.domain.macro

import org.junit.Assert.*
import org.junit.Test

class MacroSequenceCodecTest {
    @Test fun roundTripPreservesSteps() {
        val source = MacroSequence("Jump", listOf(
            MacroStep(MacroAction.KEY_TAP, keyCode = 62),
            MacroStep(MacroAction.DELAY, delayMs = 150),
            MacroStep(MacroAction.KEY_DOWN, keyCode = 29),
            MacroStep(MacroAction.KEY_UP, keyCode = 29)
        ))
        assertEquals(source, MacroSequenceCodec.decode(MacroSequenceCodec.encode(source)))
    }

    @Test fun rejectsEmptySequence() {
        assertNotNull(MacroSequenceCodec.validate(MacroSequence("Empty", emptyList())))
    }

    @Test fun rejectsOutOfRangeKeyCode() {
        val sequence = MacroSequence("Bad key", listOf(MacroStep(MacroAction.KEY_TAP, keyCode = 999)))
        assertNotNull(MacroSequenceCodec.validate(sequence))
    }

    @Test fun rejectsExcessiveDelay() {
        val sequence = MacroSequence("Slow", listOf(MacroStep(MacroAction.DELAY, delayMs = 10_001)))
        assertNotNull(MacroSequenceCodec.validate(sequence))
    }
}
