package app.morphe.extension.shared.patches

import android.content.Context
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.storyfonts.FontBindings
import app.morphe.extension.shared.patches.storyfonts.FontCatalog
import app.morphe.extension.shared.patches.storyfonts.FontPlan
import app.morphe.extension.shared.patches.storyfonts.FontStore
import app.morphe.extension.shared.patches.storyfonts.StoryRenderModel
import app.morphe.extension.shared.patches.storyfonts.SystemFont
import java.io.File

/**
 * Real Google Sans and Google Fonts for Skottie stories and memory cards, which otherwise fall back
 * to Roboto when the GMS font provider is missing. StoryFontsAndMemoriesPatch calls these hooks.
 */
@Suppress("FunctionOnlyReturningConstant") // the patch rewrites these bodies, found by name
object StoryFontResolver {
    private const val ROBOTO_PATH = "/system/fonts/Roboto-Regular.ttf"

    private val models =
        StoryRenderModel(
            FontBindings(
                getBoundRenderTargetEnumMethod(),
                getBoundFontNameField(),
                getBoundFontWeightField(),
                getBoundFontItalicField(),
            )
        )

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** Extracts the bundled Google Sans files off the main thread; downloads nothing. */
    @JvmStatic
    fun ensureFontsAsync(context: Context?) {
        context ?: return
        Utils.runOnBackgroundThread {
            FontStore.extractBundledFonts(context, FontStore.dir(context))
        }
    }

    /**
     * Skottie font loader hook (bgsx.q): the font for [fontDescriptor] drawn on [renderModel], or
     * null to let Photos load it.
     */
    @JvmStatic
    fun resolveFontBytesForTarget(
        context: Context?,
        fontDescriptor: Any?,
        renderModel: Any?,
    ): ByteArray? {
        val ctx = FontStore.anyContext(context)
        val target = models.target(renderModel)
        val dir = FontStore.dir(ctx)
        return runCatching {
                val request = models.request(fontDescriptor)
                val fileName = FontCatalog.fileForRender(request, target)
                Logger.printDebug { "$target render: $request -> $fileName" }
                FontStore.bytes(ctx, dir, fileName)
                    ?: FontStore.bytes(ctx, dir, FontCatalog.TEXT_BOLD)
            }
            .onFailure { Logger.printDebug { "resolveFontBytesForTarget error: ${it.message}" } }
            .getOrNull()
    }

    /** Story font URI hook; never null, falling back to a system font. */
    @JvmStatic
    fun resolveFontUri(query: String?): Uri {
        val context = Utils.getContext() ?: Utils.getActivity()
        if (context == null) {
            Logger.printInfo { "No context available, using a system font for: $query" }
            return Uri.parse(FontCatalog.fallbackForQuery(query).uri)
        }
        val dir = FontStore.dir(context)
        val plan =
            if (query.isNullOrEmpty()) {
                FontPlan.System(SystemFont.ROBOTO)
            } else {
                FontCatalog.planForQuery(query)
            }
        return uriFor(context, dir, plan)
    }

    /** Story font data hook for URIs from [resolveFontUri]; Roboto's bytes when unreadable. */
    @JvmStatic
    fun readFontBytes(uri: Uri?): ByteArray =
        uri?.let(::readUri)?.takeIf { it.isNotEmpty() }
            ?: FontStore.readFile(File(ROBOTO_PATH))
            ?: ByteArray(0)

    private fun uriFor(context: Context, dir: File, plan: FontPlan): Uri {
        val file =
            when (plan) {
                is FontPlan.GoogleSans ->
                    listOf(plan.preferred, FontCatalog.TEXT_BOLD, FontCatalog.TEXT_MEDIUM)
                        .firstNotNullOfOrNull { name -> FontStore.fileOrFetch(context, dir, name) }
                is FontPlan.Catalog -> FontStore.fileOrFetch(context, dir, plan.font.fileName)
                is FontPlan.Serif -> FontStore.fileOrFetch(context, dir, plan.fileName)
                is FontPlan.System -> null
            }
        return if (file != null) {
            Logger.printDebug { "Story font resolved: ${file.name}" }
            Uri.fromFile(file)
        } else {
            Uri.parse(interimFont(plan).uri)
        }
    }

    private fun interimFont(plan: FontPlan): SystemFont =
        when (plan) {
            is FontPlan.GoogleSans -> SystemFont.ROBOTO
            is FontPlan.Catalog -> plan.interim
            is FontPlan.Serif -> SystemFont.NOTO_SERIF
            is FontPlan.System -> plan.font
        }

    private fun readUri(uri: Uri): ByteArray? =
        when {
            uri.scheme.equals("file", ignoreCase = true) ->
                uri.path?.let(::File)?.let(FontStore::readFile)
            uri.scheme.equals("content", ignoreCase = true) ->
                runCatching {
                        Utils.getContext()?.contentResolver?.openInputStream(uri)?.use {
                            it.readBytes()
                        }
                    }
                    .getOrNull()
            else -> null
        }

    // Rewritten by StoryFontsAndMemoriesPatch via returnEarly; the defaults are current builds'
    // names.
    @JvmStatic private fun getBoundRenderTargetEnumMethod(): String = "b"

    @JvmStatic private fun getBoundFontNameField(): String = "a"

    @JvmStatic private fun getBoundFontWeightField(): String = "b"

    @JvmStatic private fun getBoundFontItalicField(): String = "c"
}
