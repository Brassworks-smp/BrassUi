package net.swzo.brass.ui.kit.input

/** Where the tabs of a [BrassTabSwitch] go when they don't fit on one row. No drawing in here, so it can be tested. */
internal object BrassTabRows {
    /** Which row each tab of these [widths] is on in [room]: in order, a new row when the next doesn't fit. */
    fun of(widths: FloatArray, room: Float, gap: Float): IntArray {
        var row = 0
        var used = 0f
        return IntArray(widths.size) { i ->
            if (used > 0f && used + widths[i] > room + 0.01f) { row++; used = 0f }
            used += widths[i] + gap
            row
        }
    }
}
