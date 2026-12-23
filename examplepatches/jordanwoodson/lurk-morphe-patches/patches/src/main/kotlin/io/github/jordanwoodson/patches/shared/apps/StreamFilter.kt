package io.github.jordanwoodson.patches.shared.apps

import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.Setting
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.TextSetting

/** Smali descriptor of extensions/shared StreamFilter, which decides what Hide streams leaves out. */
internal const val STREAM_FILTER = "Lio/github/jordanwoodson/extension/shared/StreamFilter;"

/** Name and description of each app's "Hide streams" patch, the same in Manager for all of them. */
internal const val STREAM_FILTER_NAME = "Hide streams"
internal const val STREAM_FILTER_DESCRIPTION =
    "Leaves streams and videos out of lists by channel, category or words in the title. Off until you turn it on."

/** The settings of "Hide streams". [where] says which of the app's lists it covers, as a full sentence. */
internal fun streamFilterSettings(where: String): Array<Setting> {
    val parent = "stream_filter"
    return arrayOf(
        SwitchSetting(
            parent, STREAM_FILTER_NAME,
            "Leaves streams and videos out of lists by the channels, categories and words below. $where",
            Section.INTERFACE, default = false,
        ),
        TextSetting(
            "stream_blocked_channels", "Hidden channels", "Channel names, separated by commas.",
            Section.INTERFACE, parent = parent,
        ),
        TextSetting(
            "stream_blocked_categories", "Hidden categories",
            "Games and categories by their full name, separated by commas.",
            Section.INTERFACE, parent = parent,
        ),
        TextSetting(
            "stream_blocked_words", "Hidden words",
            "Words or phrases in a title or tag, separated by commas. Whole words, any case.",
            Section.INTERFACE, parent = parent,
        ),
    )
}
