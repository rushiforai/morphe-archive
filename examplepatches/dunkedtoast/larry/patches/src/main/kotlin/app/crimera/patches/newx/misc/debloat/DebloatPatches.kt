package app.crimera.patches.newx.misc.debloat

import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

/** Document scanner, face check and their models. Only the identity checks of X load them. */
private val IDENTITY_CHECK_FILES =
    listOf(
        Regex("""lib/[^/]+/libopencv_java4\.so"""),
        Regex("""lib/[^/]+/libtensorflowlite_jni\.so"""),
        Regex("""lib/[^/]+/libliveness_opengl_renderer_jni\.so"""),
        Regex("""lib/[^/]+/libverysdk\.so"""),
        Regex("""assets/(idd_model|glare_model|blur_model|light_intensity_model|face_detection_short_range)\.tflite"""),
    )

@Suppress("unused")
val removeIdentityChecksPatch =
    patch(
        name = "NewX: Remove identity checks",
        description = "Removes the document scanner and face check to make the app smaller. " +
            "Identity verification then only works on the website.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        execute {
            val files = (listApkEntries("lib/") + listApkEntries("assets/")).filter { path -> IDENTITY_CHECK_FILES.any { it.matches(path) } }
            if (files.isEmpty()) throw PatchException("NewX has no identity check files")
            files.forEach { deleteResource(it) }
            Logger.getLogger("Debloat").info("Removed ${files.size} identity check files")
        }
    }

/** Reads the text in pictures. Only uploads to Grok use it. */
private val TEXT_SCANNER_FILES =
    listOf(
        Regex("""lib/[^/]+/libmlkit_google_ocr_pipeline\.so"""),
        Regex("""assets/mlkit-google-ocr-models/.*"""),
    )

@Suppress("unused")
val removeTextScannerPatch =
    patch(
        name = "NewX: Remove Grok's text scanner",
        description = "Removes the scanner that reads text in pictures you send to Grok, to make the app 12 MB smaller.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        execute {
            val files = (listApkEntries("lib/") + listApkEntries("assets/")).filter { path -> TEXT_SCANNER_FILES.any { it.matches(path) } }
            if (files.isEmpty()) throw PatchException("NewX has no text scanner files")
            files.forEach { deleteResource(it) }
            Logger.getLogger("Debloat").info("Removed ${files.size} text scanner files")
        }
    }

@Suppress("unused")
val removeLanguagesPatch =
    patch(
        name = "NewX: Remove languages",
        description = "Removes the translations you do not need to make the app smaller. Texts fall back to English.",
        default = false,
    ) {
        unsupportedOnMount(default = false)
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        val languages by stringOption(
            key = "languages",
            default = "en",
            title = "Languages to keep",
            description = "Language codes separated by commas, for example: en,hi",
            required = true,
        ) { value -> value?.split(',')?.all { it.trim().matches(Regex("[a-z]{2,3}")) } == true }

        execute {
            val keep = languages!!.split(',').map(String::trim).toSet()
            // values-hi, values-pt-rBR, values-b+sr+Latn; other qualifiers such as values-night do not match.
            val locale = Regex("""res/values-(?:b\+)?([a-z]{2,3})(?:[-+](?:r[A-Z]{2}|[A-Za-z0-9+]+))?/[^/]+""")
            val files =
                listDecodableFiles("res/values-*/*.xml").filter { path ->
                    val language = locale.matchEntire(path)?.groupValues?.get(1)
                    language != null && language !in keep && language !in NOT_LANGUAGES
                }
            if (files.isEmpty()) throw PatchException("NewX has no translations to remove")
            files.forEach { deleteResource(it) }
            Logger.getLogger("Debloat").info("Removed ${files.size} translation files")
        }
    }

/** Three letter configuration qualifiers that look like a language. */
private val NOT_LANGUAGES = setOf("car", "mcc", "mnc")
