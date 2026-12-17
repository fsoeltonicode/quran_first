package com.agasmus.quranfirst

import org.junit.Assert.assertEquals
import org.junit.Test

class InteractionCounterTest {
    @Test
    fun firstTapChangesCountFromZeroToOne() {
        assertEquals(1, nextTapCount(0))
    }

    @Test
    fun subsequentTapIncrementsExistingCount() {
        assertEquals(4, nextTapCount(3))
    }
}
