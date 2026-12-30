package net.swzo.brass.ui

import net.swzo.brass.ui.kit.input.BrassTabRows
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BrassTabRowsTest {
    private fun rows(room: Float, vararg widths: Float) = BrassTabRows.of(widths, room, 1f).toList()

    @Test
    fun `tabs that fit stay on one row`() {
        assertEquals(listOf(0, 0, 0), rows(92f, 30f, 30f, 30f)) // with the pixel between them
        assertEquals(emptyList<Int>(), rows(92f))
    }

    @Test
    fun `the next one starts a row where it does not fit`() {
        assertEquals(listOf(0, 0, 1), rows(91f, 30f, 30f, 30f))
        assertEquals(listOf(0, 1, 1, 2), rows(50f, 40f, 20f, 20f, 40f))
    }

    @Test
    fun `one wider than everything has a row of its own`() {
        assertEquals(listOf(0, 1, 2), rows(50f, 20f, 80f, 20f))
        assertEquals(listOf(0, 1), rows(0f, 20f, 20f))
    }
}
