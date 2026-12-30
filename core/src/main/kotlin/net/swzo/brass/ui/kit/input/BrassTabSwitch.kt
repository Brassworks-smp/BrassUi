@file:Suppress("unused")
package net.swzo.brass.ui.kit.input

import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.dsl.*
import net.swzo.brass.ui.kit.base.BrassAccent
import net.swzo.brass.ui.kit.base.BrassState
import net.swzo.brass.ui.kit.base.BrassValue
import net.swzo.brass.ui.kit.base.BrassValueHolder
import net.swzo.brass.ui.kit.text.BrassFont
import net.swzo.brass.ui.kit.demo.BrassDemo
import net.swzo.brass.ui.kit.demo.BrassDemoSource

/**
 * A segmented row of keycap tabs, exactly one selected. The active tab animates to the brass accent,
 * the rest sit neutral; clicking a tab selects it and fires [onChange].
 * ### Width
 * Tabs size themselves to their **own label** by default, so "Shaders" does not get the same slab of
 * space as "Resource Packs" and short labels stop swimming in empty keycap. Two escapes from that:
 * - [equalWidths] splits the component's width evenly, the old behaviour, for a control that has to
 *   line up with something else.
 * - [widths] pins individual tabs by index; a null entry keeps the measured width. Use it when one
 *   segment must be a fixed size regardless of its text.
 * With the default sizing the row is as wide as its content, so give the component
 * `width = basicWidthConstraint { tabs.contentWidth() }` rather than a guess - see [contentWidth].
 */
class BrassTabSwitch(
    private val options: List<String>,
    initialIndex: Int = 0,
    private val equalWidths: Boolean = false,
    private val widths: List<Float?> = emptyList(),
    var accent: BrassAccent = BrassAccent.BRASS,
    private val onChange: (Int) -> Unit = {},
) : UIContainer(), BrassValue<Int> {

    private val tabs = ArrayList<BrassButton>()

    private val holder = BrassValueHolder(initialIndex) { i -> applySelection(i) }

    override var value: Int
        get() = holder.value
        set(v) { if (v in options.indices) holder.value = v }

    override fun setSilently(value: Int) { if (value in options.indices) holder.setSilently(value) }
    override fun onChange(listener: (Int) -> Unit) = holder.onChange(listener)
    override fun bind(state: BrassState<Int>) = holder.bind(this, state)

    val selectedIndex: Int get() = holder.value

    var shrinkToFit: Boolean = false

    /**
     * Tabs that don't fit go on a further row, with their whole names, instead of being cut short. Give the
     * component the height it needs: `basicHeightConstraint { tabs.heightFor(18f) }`.
     */
    var wrap: Boolean = false

    private fun rows(): IntArray = BrassTabRows.of(FloatArray(options.size) { tabWidth(it) }, getWidth(), GAP)

    private fun rowCount(): Int = if (wrap && options.isNotEmpty()) rows().last() + 1 else 1

    /** How tall it is with rows of [rowHeight]: one row, or as many as [wrap] needs at its width. */
    fun heightFor(rowHeight: Float): Float = rowCount().let { it * rowHeight + (it - 1) * ROW_GAP }

    private fun shrink(): Float {
        if (wrap || !shrinkToFit || options.isEmpty()) return 1f
        val gaps = GAP * (options.size - 1)
        val natural = contentWidth() - gaps
        return if (natural <= 0f) 1f else ((getWidth() - gaps) / natural).coerceIn(0f, 1f)
    }

    /**
     * Measured label widths, filled on first use.
     * Width constraints resolve every frame, and measuring a string through the font provider is not
     * free - but the labels never change, so one measurement each is enough for the component's life.
     */
    private val measured = FloatArray(options.size) { -1f }

    init {
        constrain { height = 18.pixels() }
        val n = options.size.coerceAtLeast(1)
        options.forEachIndexed { i, opt ->
            val tab = BrassButton(opt, if (i == initialIndex) accent else BrassAccent.DEFAULT) { clicked(i) }
            tab.selectable = true
            tab.selected = i == initialIndex
            tab.constrain {
                x = basicXConstraint { left(i) }
                y = basicYConstraint { this@BrassTabSwitch.getTop() + if (wrap) rows()[i] * (rowHeight() + ROW_GAP) else 0f }
                width = if (equalWidths) {
                    basicWidthConstraint { ((this@BrassTabSwitch.getWidth() - GAP * (n - 1)) / n).coerceAtLeast(0f) }
                } else {
                    basicWidthConstraint { (tabWidth(i) * shrink()).let { if (wrap) it.coerceAtMost(this@BrassTabSwitch.getWidth()) else it } }
                }
                height = basicHeightConstraint { rowHeight() }
            } childOf this
            tabs.add(tab)
        }
        holder.onChange(onChange)
    }

    private fun rowHeight(): Float = rowCount().let { (getHeight() - (it - 1) * ROW_GAP) / it }

    private fun left(index: Int): Float {
        val rows = if (wrap) rows() else null
        var x = getLeft()
        for (i in 0 until index) if (rows == null || rows[i] == rows[index]) x += tabs[i].getWidth() + GAP
        return x
    }

    private fun tabWidth(index: Int): Float {
        widths.getOrNull(index)?.let { return it }
        if (measured[index] < 0f) {
            val w = BrassFont.width(this, options[index])
            // Only cache once we are in a tree. getFontProvider() resolves by walking up the parent
            // chain, so measuring before `childOf` answers from Elementa's default provider - and
            // because this cache is never invalidated, that wrong width would be kept for the
            // component's whole life. contentWidth() is public and documented as the thing you feed
            // to the width constraint, so calling it before parenting is an easy, silent mistake.
            if (!hasParent) return (w + PAD * 2f).coerceAtLeast(MIN_W)
            measured[index] = w
        }
        return (measured[index] + PAD * 2f).coerceAtLeast(MIN_W)
    }

    /** A tooltip on one tab: its [title] (usually the tab's label) and what the tab holds. */
    fun tooltip(index: Int, title: String, body: String? = null): BrassTabSwitch = apply {
        tabs.getOrNull(index)?.let { net.swzo.brass.ui.kit.surface.BrassTooltip.attach(it, title, body?.ifEmpty { null }) }
    }

    fun contentWidth(): Float {
        if (options.isEmpty()) return 0f
        var total = 0f
        for (i in options.indices) total += tabWidth(i)
        return total + GAP * (options.size - 1)
    }

    fun onArrow(forward: Boolean) {
        val n = options.size
        if (n == 0) return
        value = ((selectedIndex + if (forward) 1 else -1) % n + n) % n
    }

    fun select(index: Int) { value = index }

    /** Set while the player's click selects a tab: only that eases into its new colours. */
    private var clicking = false

    private fun clicked(index: Int) {
        clicking = true
        try { select(index) } finally { clicking = false }
    }

    private fun applySelection(index: Int) {
        tabs.forEachIndexed { i, tab ->
            tab.selected = i == index
            tab.accent = if (i == index) accent else BrassAccent.DEFAULT
            // A selection set in code (restored after a rebuild, from bound state) lands at once.
            if (!clicking) tab.settleColors()
        }
    }

    companion object : BrassDemoSource {

        override fun demo() = BrassDemo("tab-switch", "Tab switch", 190f, 20f) {
            BrassTabSwitch(listOf("Overview", "Details", "History"))
        }

        // Private individually rather than on the companion, which has to be public now that
        // it carries the demo. Same visibility as before for everything below.

        private const val PAD = 9f
        private const val MIN_W = 28f
        private const val GAP = 1f
        /** A keycap's lip reaches below it. */
        private const val ROW_GAP = 5f

    }
}
