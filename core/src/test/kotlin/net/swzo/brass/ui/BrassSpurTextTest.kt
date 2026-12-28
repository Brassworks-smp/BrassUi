package net.swzo.brass.ui

import net.swzo.brass.ui.kit.text.BrassFont
import net.swzo.brass.ui.kit.text.BrassFont.SPUR
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BrassSpurTextTest {
    private fun runs(s: String) = BrassFont.spurRuns(s).map { it.text + if (it.spur) "*" else "" }

    @Test
    fun `an amount belongs to its sign, the rest to the text`() {
        assertEquals(listOf("from Anna, ", "1,250*", ", 3 left"), runs("from Anna, 1,250$SPUR, 3 left"))
        assertEquals(listOf("+30*"), runs("+30$SPUR"))
        assertEquals(listOf("5*", " to ", "10–20*"), runs("5$SPUR to 10–20$SPUR"))
    }

    @Test
    fun `a sign alone or text without one`() {
        assertEquals(listOf("*"), runs("$SPUR"))
        assertEquals(listOf("1,2..."), runs("1,2..."))
        assertEquals(emptyList<String>(), runs(""))
    }
}
