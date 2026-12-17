package app.morphe.patches.movielab

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val disableUpdatePatch = rawResourcePatch(
    name = "Отключение автообновления",
    description = "Отключение проверки и запроса обновлений приложения.",
    default = false,
) {
    compatibleWith(MOVIELAB_COMPATIBILITY, MOVIELAB_TV_COMPATIBILITY)

    execute {
        // Stub /app-version API endpoint in libapp.so so version check fails with 404
        val replacements = listOf(
            "/app-version".toByteArray(Charsets.US_ASCII) to "/no-version0".toByteArray(Charsets.US_ASCII),
        )

        patchLibApp(replacements)
    }
}
