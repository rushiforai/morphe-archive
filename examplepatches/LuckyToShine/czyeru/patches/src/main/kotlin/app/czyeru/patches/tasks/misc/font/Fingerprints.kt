package app.czyeru.patches.tasks.misc.font

import app.morphe.patcher.Fingerprint

internal const val PLATFORM_TYPEFACES = "Landroidx/compose/ui/text/font/PlatformTypefacesApi28;"

/**
 * Compose's typeface factory for Android 9 and up. Both FontFamily.Default (createDefault) and
 * the generic families (createNamed) end here with the family name, null for the default.
 */
internal object CreateAndroidTypefaceFingerprint : Fingerprint(
    definingClass = PLATFORM_TYPEFACES,
    name = "createAndroidTypefaceApi28-RetOiIg",
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Ljava/lang/String;", "Landroidx/compose/ui/text/font/FontWeight;", "I"),
)

internal object TasksApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lorg/tasks/TasksApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)
