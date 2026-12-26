// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.aiflag

import app.sledgesune.extension.pixiv.AiBookmarksPage
import app.sledgesune.extension.pixiv.dpToPx
import app.sledgesune.extension.pixiv.ui.PageHost
import app.sledgesune.extension.pixiv.ui.Strings

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

object AiFilterSettingsView {

    @JvmStatic
    fun build(activity: Activity, onBack: () -> Unit): View? {
        try {
            val isDark = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

            val bgColor = if (isDark) 0xFF121212.toInt() else 0xFFF5F5F7.toInt()
            val cardBgColor = if (isDark) 0xFF1E1E1E.toInt() else 0xFFFFFFFF.toInt()
            val textPrimaryColor = if (isDark) 0xFFEEEEEE.toInt() else 0xFF1F2937.toInt()
            val textSecondaryColor = if (isDark) 0xFF9E9E9E.toInt() else 0xFF6B7280.toInt()
            val dividerColor = if (isDark) 0xFF2D2D2D.toInt() else 0xFFE5E7EB.toInt()
            val accentColor = 0xFF0096FA.toInt()
            val redColor = 0xFFDC2626.toInt()

            val root = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(bgColor)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            val toolbar = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(cardBgColor)
                val h = dpToPx(activity, 56f).toInt()
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, h)
                val p = dpToPx(activity, 16f).toInt()
                setPadding(p, 0, p, 0)
                elevation = dpToPx(activity, 2f)
            }

            val backButton = TextView(activity).apply {
                text = "←"
                textSize = 24f
                setTextColor(textPrimaryColor)
                val p = dpToPx(activity, 8f).toInt()
                setPadding(0, 0, p * 2, 0)
                setOnClickListener {
                    onBack()
                }
            }
            toolbar.addView(backButton)

            val titleView = TextView(activity).apply {
                text = Strings.aiTitle
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimaryColor)
            }
            toolbar.addView(titleView)

            root.addView(toolbar)

            val scrollView = ScrollView(activity).apply {
                isFillViewport = true
                isSmoothScrollingEnabled = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }

            val content = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val pad = dpToPx(activity, 16f).toInt()
                setPadding(pad, pad, pad, pad * 2)
            }

            content.addView(createSectionHeader(activity, Strings.aiDisplaySection, accentColor))

            val displayCard = createCard(activity, cardBgColor)

            val hideSwitchRow = createSwitchRow(
                activity,
                Strings.aiHideWorks,
                Strings.aiHideWorksDesc,
                textPrimaryColor,
                textSecondaryColor,
                AiFilterConfig.getHideCompletely(activity)
            ) { isChecked ->
                AiFilterConfig.setHideCompletely(activity, isChecked)
            }

            val autoBlockSwitchRow = createSwitchRow(
                activity,
                Strings.aiAutoBlock,
                Strings.aiAutoBlockDesc,
                textPrimaryColor,
                textSecondaryColor,
                AiFilterConfig.getAutoBlockArtists(activity)
            ) { isChecked ->
                AiFilterConfig.setAutoBlockArtists(activity, isChecked)
            }

            val enabledSwitchRow = createSwitchRow(
                activity,
                Strings.aiEnabled,
                Strings.aiEnabledDesc,
                textPrimaryColor,
                textSecondaryColor,
                AiFilterConfig.getEnabled(activity)
            ) { isChecked ->
                AiFilterConfig.setEnabled(activity, isChecked)
                // The two rows below only steer a filter that is now off; grey them out rather than
                // leaving switches that look live but do nothing.
                setRowEnabled(hideSwitchRow, isChecked)
                setRowEnabled(autoBlockSwitchRow, isChecked)
            }

            displayCard.addView(enabledSwitchRow)
            displayCard.addView(createDivider(activity, dividerColor))
            displayCard.addView(hideSwitchRow)
            displayCard.addView(createDivider(activity, dividerColor))
            displayCard.addView(autoBlockSwitchRow)

            val enabled = AiFilterConfig.getEnabled(activity)
            setRowEnabled(hideSwitchRow, enabled)
            setRowEnabled(autoBlockSwitchRow, enabled)

            content.addView(displayCard)

            val bookmarksCard = createCard(activity, cardBgColor)
            bookmarksCard.addView(TextView(activity).apply {
                text = "${Strings.aiBookmarks}  ›"
                textSize = 15f
                setTextColor(textPrimaryColor)
                val p = dpToPx(activity, 16f).toInt()
                setPadding(p, p, p, p)
                setOnClickListener { PageHost.push(AiBookmarksPage.build(activity) { PageHost.pop() }) }
            })
            content.addView(bookmarksCard)

            content.addView(createSectionHeader(activity, Strings.aiBlockedSection, accentColor))

            val blockedCard = createCard(activity, cardBgColor)
            val blockedRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val p = dpToPx(activity, 16f).toInt()
                setPadding(p, p, p, p)
            }

            val blockedCountView = TextView(activity).apply {
                text = ""
                textSize = 15f
                setTextColor(textPrimaryColor)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            blockedRow.addView(blockedCountView)

            val flaggedFlow = artistFlow(activity)
            val trustedFlow = artistFlow(activity)

            fun refreshArtists() {
                val flagged = AiFilterConfig.flaggedArtists(activity)
                blockedCountView.text = Strings.aiBlockedCount(flagged.size)
                for ((flow, artists) in listOf(flaggedFlow to flagged, trustedFlow to AiFilterConfig.trustedArtists(activity))) {
                    flow.removeAllViews()
                    // shortcut: shows 200 artists, page or search the list if anyone needs more.
                    for ((id, name) in artists.take(200)) {
                        flow.addView(createChip(activity, name.ifEmpty { "#$id" }, isDark) {
                            AiFilterConfig.forgetArtist(activity, id)
                            refreshArtists()
                        })
                    }
                }
            }

            val clearButton = TextView(activity).apply {
                text = Strings.aiClearAll
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(redColor)
                val hp = dpToPx(activity, 12f).toInt()
                val vp = dpToPx(activity, 6f).toInt()
                setPadding(hp, vp, hp, vp)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setColor(0x15DC2626)
                    cornerRadius = dpToPx(activity, 6f)
                    setStroke(dpToPx(activity, 1f).toInt(), redColor)
                }
                setOnClickListener {
                    AlertDialog.Builder(activity)
                        .setTitle(Strings.aiClearTitle)
                        .setMessage(Strings.aiClearConfirm)
                        .setPositiveButton(Strings.aiClear) { _, _ ->
                            AiFilterConfig.clearFlaggedArtists(activity)
                            refreshArtists()
                            Toast.makeText(activity, Strings.aiCleared, Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton(Strings.aiCancel, null)
                        .show()
                }
            }
            blockedRow.addView(clearButton)
            blockedCard.addView(blockedRow)
            blockedCard.addView(flaggedFlow)
            content.addView(blockedCard)

            content.addView(createSectionHeader(activity, Strings.aiTrustedSection, accentColor))
            val trustedCard = createCard(activity, cardBgColor)
            trustedCard.addView(TextView(activity).apply {
                text = Strings.aiTrustedHint
                textSize = 12f
                setTextColor(textSecondaryColor)
                val p = dpToPx(activity, 16f).toInt()
                setPadding(p, p, p, p / 2)
            })
            trustedCard.addView(trustedFlow)
            content.addView(trustedCard)
            refreshArtists()

            content.addView(createSectionHeader(activity, Strings.aiSubstringSection, accentColor))
            val subCard = createCard(activity, cardBgColor)
            val subFlow = FlowLayout(activity).apply {
                val p = dpToPx(activity, 12f).toInt()
                setPadding(p, 0, p, p)
            }

            fun refreshSubChips() {
                subFlow.removeAllViews()
                val tags = AiFilterConfig.getSubstringBlocklist(activity)
                for (tag in tags) {
                    subFlow.addView(createChip(activity, tag, isDark) {
                        AiFilterConfig.removeSubstringBlocklistTag(activity, tag)
                        refreshSubChips()
                    })
                }
            }

            val subInputRow = createAddTagInputRow(activity, Strings.aiAddKeyword, accentColor, textPrimaryColor, isDark) { newTag ->
                AiFilterConfig.addSubstringBlocklistTag(activity, newTag)
                refreshSubChips()
            }
            subCard.addView(subInputRow)
            subCard.addView(subFlow)
            refreshSubChips()
            content.addView(subCard)

            content.addView(createSectionHeader(activity, Strings.aiExactSection, accentColor))
            val exactCard = createCard(activity, cardBgColor)
            val exactFlow = FlowLayout(activity).apply {
                val p = dpToPx(activity, 12f).toInt()
                setPadding(p, 0, p, p)
            }

            fun refreshExactChips() {
                exactFlow.removeAllViews()
                val tags = AiFilterConfig.getExactBlocklist(activity)
                for (tag in tags) {
                    exactFlow.addView(createChip(activity, tag, isDark) {
                        AiFilterConfig.removeExactBlocklistTag(activity, tag)
                        refreshExactChips()
                    })
                }
            }

            val exactInputRow = createAddTagInputRow(activity, Strings.aiAddExact, accentColor, textPrimaryColor, isDark) { newTag ->
                AiFilterConfig.addExactBlocklistTag(activity, newTag)
                refreshExactChips()
            }
            exactCard.addView(exactInputRow)
            exactCard.addView(exactFlow)
            refreshExactChips()
            content.addView(exactCard)

            content.addView(createSectionHeader(activity, Strings.aiWhitelistSection, accentColor))
            val whiteCard = createCard(activity, cardBgColor)
            val whiteFlow = FlowLayout(activity).apply {
                val p = dpToPx(activity, 12f).toInt()
                setPadding(p, 0, p, p)
            }

            fun refreshWhiteChips() {
                whiteFlow.removeAllViews()
                val tags = AiFilterConfig.getWhitelist(activity)
                for (tag in tags) {
                    whiteFlow.addView(createChip(activity, tag, isDark) {
                        AiFilterConfig.removeWhitelistTag(activity, tag)
                        refreshWhiteChips()
                    })
                }
            }

            val whiteInputRow = createAddTagInputRow(activity, Strings.aiAddWhitelist, accentColor, textPrimaryColor, isDark) { newTag ->
                AiFilterConfig.addWhitelistTag(activity, newTag)
                refreshWhiteChips()
            }
            whiteCard.addView(whiteInputRow)
            whiteCard.addView(whiteFlow)
            refreshWhiteChips()
            content.addView(whiteCard)


            val resetRow = LinearLayout(activity).apply {
                gravity = Gravity.CENTER
                val topP = dpToPx(activity, 20f).toInt()
                setPadding(0, topP, 0, 0)
            }
            val resetButton = TextView(activity).apply {
                text = Strings.aiResetTags
                textSize = 14f
                setTextColor(textSecondaryColor)
                val hp = dpToPx(activity, 16f).toInt()
                val vp = dpToPx(activity, 8f).toInt()
                setPadding(hp, vp, hp, vp)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPx(activity, 6f)
                    setStroke(dpToPx(activity, 1f).toInt(), dividerColor)
                }
                setOnClickListener {
                    AlertDialog.Builder(activity)
                        .setTitle(Strings.aiResetTitle)
                        .setMessage(Strings.aiResetConfirm)
                        .setPositiveButton(Strings.aiReset) { _, _ ->
                            AiFilterConfig.resetDefaultTags(activity)
                            refreshSubChips()
                            refreshExactChips()
                            refreshWhiteChips()
                            Toast.makeText(activity, Strings.aiResetDone, Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton(Strings.aiCancel, null)
                        .show()
                }
            }
            resetRow.addView(resetButton)
            content.addView(resetRow)

            scrollView.addView(content)
            root.addView(scrollView)

            return root
        } catch (t: Throwable) {
            android.util.Log.e("AiFilterSettingsView", "Failed to setup AI filter settings view", t)
            return null
        }
    }

    private fun artistFlow(context: Context) = FlowLayout(context).apply {
        val p = dpToPx(context, 12f).toInt()
        setPadding(p, 0, p, p)
    }

    private fun createSectionHeader(context: Context, title: String, color: Int): TextView {
        return TextView(context).apply {
            text = title
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            val topP = dpToPx(context, 18f).toInt()
            val botP = dpToPx(context, 8f).toInt()
            val sideP = dpToPx(context, 4f).toInt()
            setPadding(sideP, topP, sideP, botP)
        }
    }

    private fun createCard(context: Context, bgColor: Int): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(bgColor)
                cornerRadius = dpToPx(context, 10f)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
    }

    private fun createDivider(context: Context, color: Int): View {
        return View(context).apply {
            setBackgroundColor(color)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(context, 1f).toInt()
            )
        }
    }

    /** Greys a row out and stops it taking touches, including the switch it holds one level down. */
    private fun setRowEnabled(row: LinearLayout, enabled: Boolean) {
        row.alpha = if (enabled) 1f else 0.4f
        row.isEnabled = enabled
        row.isClickable = enabled
        for (index in 0 until row.childCount) {
            val child = row.getChildAt(index)
            child.isEnabled = enabled
            if (child is ViewGroup) {
                for (inner in 0 until child.childCount) child.getChildAt(inner).isEnabled = enabled
            }
        }
    }

    private fun createSwitchRow(
        context: Context,
        title: String,
        description: String,
        titleColor: Int,
        descColor: Int,
        initialValue: Boolean,
        onChecked: (Boolean) -> Unit
    ): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val p = dpToPx(context, 16f).toInt()
            setPadding(p, p, p, p)
        }

        val textCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitle = TextView(context).apply {
            text = title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(titleColor)
        }
        textCol.addView(tvTitle)

        val tvDesc = TextView(context).apply {
            text = description
            textSize = 12f
            setTextColor(descColor)
            val topP = dpToPx(context, 4f).toInt()
            setPadding(0, topP, 0, 0)
        }
        textCol.addView(tvDesc)

        row.addView(textCol)

        val sw = Switch(context).apply {
            isChecked = initialValue
            setOnCheckedChangeListener { _, isChecked ->
                onChecked(isChecked)
            }
        }
        row.addView(sw)

        row.setOnClickListener {
            sw.isChecked = !sw.isChecked
        }

        return row
    }

    private fun createAddTagInputRow(
        context: Context,
        hintText: String,
        accentColor: Int,
        textColor: Int,
        isDark: Boolean,
        onAdd: (String) -> Unit
    ): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val p = dpToPx(context, 12f).toInt()
            setPadding(p, p, p, p)
        }

        val editText = EditText(context).apply {
            hint = hintText
            setHintTextColor(if (isDark) 0xFF666666.toInt() else 0xFFAAAAAA.toInt())
            setTextColor(textColor)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT
            val p = dpToPx(context, 10f).toInt()
            setPadding(p, p, p, p)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(if (isDark) 0xFF2A2A2A.toInt() else 0xFFF0F0F2.toInt())
                cornerRadius = dpToPx(context, 6f)
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.postDelayed({
                        var parentView = view.parent
                        while (parentView != null && parentView !is ScrollView) {
                            parentView = parentView.parent
                        }
                        val scroll = parentView as? ScrollView
                        val topOffset = (view.parent as? View)?.top ?: 0
                        scroll?.smoothScrollTo(0, view.bottom + topOffset + 120)
                    }, 250)
                }
            }
        }
        row.addView(editText)

        val addButton = TextView(context).apply {
            text = Strings.aiAdd
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(accentColor)
                cornerRadius = dpToPx(context, 6f)
            }
            val hp = dpToPx(context, 16f).toInt()
            val vp = dpToPx(context, 10f).toInt()
            setPadding(hp, vp, hp, vp)
            val margin = dpToPx(context, 8f).toInt()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = margin
                marginStart = margin
            }
            setOnClickListener {
                val text = editText.text.toString().trim()
                if (text.isNotEmpty()) {
                    onAdd(text)
                    editText.setText("")
                }
            }
        }
        row.addView(addButton)

        return row
    }

    private fun createChip(context: Context, tag: String, isDark: Boolean, onRemove: () -> Unit): View {
        val chip = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(if (isDark) 0xFF2C2C2C.toInt() else 0xFFE9E9EB.toInt())
                cornerRadius = dpToPx(context, 16f)
            }
            val hp = dpToPx(context, 10f).toInt()
            val vp = dpToPx(context, 5f).toInt()
            setPadding(hp, vp, hp, vp)
            val margin = dpToPx(context, 4f).toInt()
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(margin, margin, margin, margin)
            }
        }

        val label = TextView(context).apply {
            text = tag
            textSize = 13f
            setTextColor(if (isDark) 0xFFEEEEEE.toInt() else 0xFF222222.toInt())
        }
        chip.addView(label)

        val close = TextView(context).apply {
            text = "  ✕"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (isDark) 0xFF888888.toInt() else 0xFF666666.toInt())
            setOnClickListener {
                onRemove()
            }
        }
        chip.addView(close)

        return chip
    }

    class FlowLayout(context: Context) : ViewGroup(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            var x = paddingLeft
            var y = paddingTop
            var rowHeight = 0

            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child.visibility != GONE) {
                    measureChild(child, widthMeasureSpec, heightMeasureSpec)
                    val lp = (child.layoutParams as? MarginLayoutParams) ?: MarginLayoutParams(child.layoutParams)
                    val childWidth = child.measuredWidth + lp.leftMargin + lp.rightMargin
                    val childHeight = child.measuredHeight + lp.topMargin + lp.bottomMargin

                    if (x + childWidth > width - paddingRight && x > paddingLeft) {
                        x = paddingLeft
                        y += rowHeight
                        rowHeight = 0
                    }
                    x += childWidth
                    rowHeight = maxOf(rowHeight, childHeight)
                }
            }
            y += rowHeight + paddingBottom
            setMeasuredDimension(width, resolveSize(y, heightMeasureSpec))
        }

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            val width = r - l
            var x = paddingLeft
            var y = paddingTop
            var rowHeight = 0

            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child.visibility != GONE) {
                    val lp = (child.layoutParams as? MarginLayoutParams) ?: MarginLayoutParams(child.layoutParams)
                    val childWidth = child.measuredWidth
                    val childHeight = child.measuredHeight

                    if (x + childWidth + lp.leftMargin + lp.rightMargin > width - paddingRight && x > paddingLeft) {
                        x = paddingLeft
                        y += rowHeight
                        rowHeight = 0
                    }
                    val cl = x + lp.leftMargin
                    val ct = y + lp.topMargin
                    child.layout(cl, ct, cl + childWidth, ct + childHeight)

                    x += childWidth + lp.leftMargin + lp.rightMargin
                    rowHeight = maxOf(rowHeight, childHeight + lp.topMargin + lp.bottomMargin)
                }
            }
        }

        override fun checkLayoutParams(p: LayoutParams?): Boolean {
            return p is MarginLayoutParams
        }

        override fun generateDefaultLayoutParams(): LayoutParams {
            return MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        }

        override fun generateLayoutParams(p: LayoutParams?): LayoutParams {
            return MarginLayoutParams(p)
        }
    }
}
