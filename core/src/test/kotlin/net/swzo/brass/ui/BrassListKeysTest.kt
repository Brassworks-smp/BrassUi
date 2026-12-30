package net.swzo.brass.ui

import net.swzo.brass.ui.kit.layout.listKeyStep
import org.lwjgl.glfw.GLFW.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull

class BrassListKeysTest {
    @Test
    fun `keys walk the rows and stop at the ends`() {
        assertEquals(0, listKeyStep(GLFW_KEY_DOWN, -1, 10, 4), "the first press chooses the first row")
        assertEquals(0, listKeyStep(GLFW_KEY_UP, -1, 10, 4))
        assertEquals(6, listKeyStep(GLFW_KEY_DOWN, 5, 10, 4))
        assertEquals(9, listKeyStep(GLFW_KEY_DOWN, 9, 10, 4))
        assertEquals(1, listKeyStep(GLFW_KEY_PAGE_UP, 5, 10, 4))
        assertEquals(0, listKeyStep(GLFW_KEY_PAGE_UP, 2, 10, 4))
        assertEquals(3, listKeyStep(GLFW_KEY_PAGE_DOWN, -1, 10, 4))
        assertEquals(9, listKeyStep(GLFW_KEY_PAGE_DOWN, 7, 10, 4))
        assertEquals(0, listKeyStep(GLFW_KEY_HOME, 7, 10, 4))
        assertEquals(9, listKeyStep(GLFW_KEY_END, 0, 10, 4))
    }

    @Test
    fun `other keys and empty lists are left alone`() {
        assertNull(listKeyStep(GLFW_KEY_ENTER, 3, 10, 4))
        assertNull(listKeyStep(GLFW_KEY_DOWN, -1, 0, 4))
    }
}
