/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.shared

import android.content.Context
import android.content.res.Configuration
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.HorizontalScrollView
import app.morphe.extension.shared.utils.ResourceType
import app.morphe.extension.shared.utils.ResourceUtils
import app.morphe.extension.youtube.settings.Settings

class ScrollableOverlayButtonsContainer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    var topRow = false
    private val viewport = Capacity()
    private var measuredOrientation = Configuration.ORIENTATION_UNDEFINED
    private var availableWidth = 0
    private var anchors: BottomAnchors? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!topRow && tag == "morphe_modern_overlay" && parent is ViewGroup) {
            anchors = BottomAnchors(parent as ViewGroup)
        }
    }

    override fun onDetachedFromWindow() {
        anchors?.dispose()
        anchors = null
        super.onDetachedFromWindow()
    }

    /**
     * The row is constrained only at its right edge. ConstraintLayout first offers the whole
     * player width, even when the fullscreen slot, timestamps and native actions occupy it.
     * Resolve the interval after layout, independently of the optional fullscreen styling hook.
     */
    private inner class BottomAnchors(private val host: ViewGroup) : ViewTreeObserver.OnPreDrawListener {
        private val fullscreenId = idOf("fullscreen_button")
        private val stubId = idOf("youtube_controls_fullscreen_button_stub")
        private val timestampsId = idOf("timestamps_container")
        private val muteId = idOf("mute_toggle_button")
        private val endId = idOf("bottom_end_container")
        private val multiviewId = idOf("multiview_button")
        private var fullscreen: View? = null
        private var timestamps: View? = null
        private var mute: View? = null
        private var end: View? = null
        private var multiview: View? = null
        private val reservation = sibling(idOf("revanced_overlay_buttons_anchor"))
        private val timeBarId = idOf("time_bar_reference_view")
        private var timeBar: View? = null
        private val gap = (4 * resources.displayMetrics.density + 0.5f).toInt()
        private val listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> resolve() }
        private var inlineWidth = -1
        var interval = Int.MAX_VALUE
            private set

        init {
            resolve()
            host.addOnLayoutChangeListener(listener)
            viewTreeObserver.addOnPreDrawListener(this)
        }

        private fun idOf(name: String) = ResourceUtils.getIdentifier(name, ResourceType.ID, context)

        private fun sibling(id: Int): View? {
            if (id == 0) return null
            return host.findViewById<View>(id)?.takeIf { it.parent === host }
        }

        private fun resolve() {
            fullscreen = sibling(fullscreenId) ?: sibling(stubId)
            timestamps = sibling(timestampsId)
            mute = sibling(muteId)
            end = sibling(endId)
            multiview = sibling(multiviewId)
            timeBar = sibling(timeBarId)
        }

        private fun span(view: View?): Int {
            if (view == null || view.visibility == GONE) return 0
            val params = view.layoutParams as? ViewGroup.MarginLayoutParams ?: return view.width
            return view.width + params.leftMargin + params.rightMargin
        }

        override fun onPreDraw(): Boolean {
            if (host.width <= 0 || visibility == GONE) return true
            // Hiding the bold fullscreen icon changes only Y. Its 60dp horizontal slot remains.
            val button = fullscreen
            val hostEnd = host.width - host.paddingRight
            val anchor = when {
                button == null -> hostEnd
                button.visibility == GONE -> minOf(hostEnd, right)
                else -> minOf(hostEnd, right, button.x.toInt())
            }

            // Native mute sits before our row. The end container and multiview share its left
            // anchor; the chapter label flexes to fill the remaining space after timestamps.
            val nativeWidth = span(mute) + maxOf(span(end), span(multiview))
            val timestamp = timestamps
            var start = host.paddingLeft
            if (timestamp != null && timestamp.visibility != GONE) {
                start = maxOf(start, kotlin.math.ceil(timestamp.x).toInt())
                start += timestamp.width
            }
            inlineWidth = (anchor - start - nativeWidth).coerceAtLeast(0)
            val stacked = needsRaisedSlot(firstSlot)
            val budget = slotBudget(firstSlot)
            val above = if (stacked) clearance() else 0
            val xOffset = if (stacked) hostEnd - right else minOf(0, anchor - right)
            val reserveChanged = reserve(if (stacked || width == 0) 0 else width - xOffset, above)
            val yOffset = when {
                stacked -> -above.toFloat()
                button != null -> (button.paddingTop - button.paddingBottom) / 2f
                else -> 0f
            }
            if (translationX != xOffset.toFloat()) translationX = xOffset.toFloat()
            if (translationY != yOffset) translationY = yOffset
            if (interval == budget) return !reserveChanged
            interval = budget
            requestLayout()
            return !reserveChanged && width <= budget
        }

        private fun needsRaisedSlot(slot: Int) = reservation != null && inlineWidth >= 0 && slot > inlineWidth

        // A draft may have a different first action or populate a previously empty viewport.
        // Project from the measured native interval, never from the currently applied row width.
        fun slotBudget(slot: Int): Int {
            if (inlineWidth < 0) return availableWidth
            if (!needsRaisedSlot(slot)) return inlineWidth
            val hostWidth = (host.width - host.paddingLeft - host.paddingRight).coerceAtLeast(0)
            return minOf(slot, hostWidth)
        }

        private fun clearance(): Int {
            var edge = top
            val stamp = timestamps
            if (stamp != null && stamp.visibility != GONE) edge = minOf(edge, stamp.y.toInt())
            val bar = timeBar
            if (bar != null && bar.visibility != GONE && bar.bottom > edge - height - gap) {
                edge = minOf(edge, bar.top)
            }
            return height + gap + (top - edge)
        }

        // The host wraps its children. A vertical reservation gives the raised viewport real
        // layout and touch space. In normal mode the same anchor holds the native mute slot
        // just before the scroll view. WRAP_CONTENT on Space has zero intrinsic size; 0dp
        // would instead mean MATCH_CONSTRAINT in YouTube's layout.
        private fun reserve(inline: Int, raised: Int): Boolean {
            val space = reservation ?: return false
            val params = space.layoutParams
            val w = if (inline > 0) inline else ViewGroup.LayoutParams.WRAP_CONTENT
            val h = if (raised > 0) raised else ViewGroup.LayoutParams.WRAP_CONTENT
            if (params.width == w && params.height == h) return false
            params.width = w
            params.height = h
            space.layoutParams = params
            return true
        }

        fun dispose() {
            host.removeOnLayoutChangeListener(listener)
            viewTreeObserver.removeOnPreDrawListener(this)
            reserve(0, 0)
        }
    }

    /** Account for the draft's first slot even if no action currently occupies the bottom row. */
    fun availableWidth(orientation: Int, firstAction: Int): Int {
        if (measuredOrientation != orientation) return -1
        return anchors?.slotBudget(firstAction + rowPadding()) ?: availableWidth
    }

    private fun rowPadding(): Int {
        val row = getChildAt(0)
        return paddingLeft + paddingRight + row.paddingLeft + row.paddingRight
    }

    /** The player and the editor feed the same fitting rule in their respective button orders. */
    class Capacity {
        private var budget = 0
        private var limit = 0
        var occupied = 0
            private set
        var count = 0
            private set

        fun reset(top: Boolean, available: Int, maximum: Int, padding: Int) {
            budget = if (top) available / 2 else available
            limit = maximum
            occupied = padding.coerceAtMost(budget)
            count = 0
        }

        fun add(slot: Int): Boolean {
            if (count >= limit) return false
            if (slot > budget - occupied) {
                // Leave even a very narrow player scrollable rather than losing its only action.
                if (count == 0) occupied = budget
                return false
            }
            occupied += slot
            count++
            return count < limit
        }
    }

    companion object {
        @JvmStatic
        fun bottomSlot(density: Float): Int {
            val dip = if (Settings.OVERLAY_BUTTONS_WIDER_SPACE.get()) 56 else 48
            return (dip * density + 0.5f).toInt()
        }

        @JvmStatic
        fun slotWidth(child: View): Int {
            val params = child.layoutParams as? ViewGroup.MarginLayoutParams ?: return child.measuredWidth
            val width = if (params.width > 0) params.width else child.measuredWidth
            return width + params.leftMargin + params.rightMargin
        }

        @JvmStatic
        fun limit(top: Boolean, orientation: Int): Int {
            val landscape = orientation == Configuration.ORIENTATION_LANDSCAPE
            return when {
                top && landscape -> Settings.OVERLAY_BUTTONS_TOP_MAX_LANDSCAPE
                top -> Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT
                landscape -> Settings.OVERLAY_BUTTONS_MAX_LANDSCAPE
                else -> Settings.OVERLAY_BUTTONS_MAX_PORTRAIT
            }.get().coerceAtLeast(0)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        requestLayout()
    }

    private var firstSlot = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val orientation = resources.configuration.orientation
        val mode = MeasureSpec.getMode(widthMeasureSpec)
        if (mode == MeasureSpec.AT_MOST) {
            measuredOrientation = orientation
            val offered = MeasureSpec.getSize(widthMeasureSpec)
            availableWidth = when {
                topRow -> offered
                tag == "morphe_modern_overlay" -> minOf(offered, anchors?.interval ?: offered)
                Settings.HIDE_PLAYER_FULLSCREEN_BUTTON.get() -> offered
                else -> (offered - bottomSlot(resources.displayMetrics.density)).coerceAtLeast(0)
            }
        }
        val count = limit(topRow, orientation)
        if (count == 0) {
            // GONE children are skipped during the next measurement, even after rotation.
            firstSlot = 0
            setMeasuredDimension(0, 0)
            return
        }

        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        // Both native parents may repeat the pass with EXACTLY the width we just chose.
        if (mode == MeasureSpec.EXACTLY) {
            val interval = anchors?.interval ?: return
            if (measuredWidth <= interval) return
            measuredOrientation = orientation
            availableWidth = interval
        }
        val row = getChildAt(0) as? ViewGroup ?: return
        val available = if (mode == MeasureSpec.UNSPECIFIED) Int.MAX_VALUE else availableWidth
        val padding = rowPadding()
        viewport.reset(topRow, available, count, padding)
        firstSlot = 0
        for (i in 0 until row.childCount) {
            val child = row.getChildAt(i)
            if (child.visibility == GONE) continue
            val slot = slotWidth(child)
            if (firstSlot == 0) firstSlot = slot + padding
            if (!viewport.add(slot)) break
        }
        if (viewport.occupied < measuredWidth) {
            super.onMeasure(MeasureSpec.makeMeasureSpec(viewport.occupied, MeasureSpec.EXACTLY), heightMeasureSpec)
        }
    }
}
