package com.turboready.engine

import kotlinx.coroutines.flow.MutableStateFlow

/** True while the full-screen dashboard is visible (e.g. in a split-screen pane). */
object UiVisibility {
    val dashboardVisible = MutableStateFlow(false)
}
