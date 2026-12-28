package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId

internal val satinHapticsValues = google178215Ve.hooks.getValue(HookId.GEMINI_HAPTICS).values + mapOf(
    "applicationClass" to "Lcom/google/android/apps/gsa/binaries/satin/app/SatinMultiprocessRoot_Application;"
)
