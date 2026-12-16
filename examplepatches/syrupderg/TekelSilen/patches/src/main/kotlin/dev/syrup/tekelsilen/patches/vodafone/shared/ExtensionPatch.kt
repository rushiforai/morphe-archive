package dev.syrup.tekelsilen.patches.vodafone.shared

import app.morphe.patcher.patch.bytecodePatch

internal const val SETTINGS = "Ldev/syrup/tekelsilen/extension/Settings;"
internal const val FILTERS = "Ldev/syrup/tekelsilen/extension/Filters;"

/** Adds the code in the "extension" folder to the app. Not shown to the user. */
internal val extensionPatch = bytecodePatch { extendWith("extensions/vodafone.mpe") }
