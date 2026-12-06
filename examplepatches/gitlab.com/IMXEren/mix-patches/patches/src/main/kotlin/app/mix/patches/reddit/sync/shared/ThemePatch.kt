/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.shared

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val SYNC_THEME = "Lapp/mix/extension/syncforreddit/SyncTheme;"
private const val NEW_INDICATOR = "Lcom/laurencedawson/reddit_sync/ui/views/responsive/NewIndicator;"
private const val SYNC_VIEWS = "Lapp/mix/extension/syncforreddit/SyncViews;"
private const val PROGRESS = "Lcom/laurencedawson/reddit_sync/ui/views/monet/MonetLinearProgressIndicator;"
private const val FAB = "Lcom/laurencedawson/reddit_sync/ui/views/monet/MonetFab;"
private const val BASE_ACTIVITY = "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;"
private const val CONTEXT = "Landroid/content/Context;"
private val STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

/** Lets extension code use the chosen palette's colours and Sync's own views, as Sync's screens do. */
internal val themePatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Sync's new comment indicator takes its colour from the palette's accent.
        val accent = classDefBy(NEW_INDICATOR).methods.flatMap { it.references() }.first { reference ->
            reference.parameterTypes.isEmpty() && reference.returnType == "I" &&
                !reference.definingClass.startsWith("Landroid/") &&
                classDefBy(reference.definingClass).sourceFile == "MonetUtil.java"
        }
        // Sync's screens paint their window with the palette's background.
        val background = classDefBy(BASE_ACTIVITY).methods.map { it.references() }.single { references ->
            references.any { it.name == "getDecorView" } && references.any { it.name == "setBackgroundColor" }
        }.first { it.parameterTypes.isEmpty() && it.returnType == "I" && it.definingClass == accent.definingClass }
        // Sync's text views take their colour from StyleSingleton, primary or secondary.
        val text = classDefBy { it.sourceFile == "StyleSingleton.java" }.methods.single {
            it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "Z") && it.returnType == "I"
        }
        mutableClassDefBy(SYNC_VIEWS).apply {
            define("progress", listOf(CONTEXT), "Landroid/view/View;", """
                new-instance v0, $PROGRESS
                const/4 v1, 0x0
                invoke-direct {v0, p0, v1}, $PROGRESS-><init>(${CONTEXT}Landroid/util/AttributeSet;)V
                return-object v0
            """.trimIndent(), STATIC)
            define("fab", listOf(CONTEXT), "Landroid/widget/ImageView;", """
                new-instance v0, $FAB
                const/4 v1, 0x0
                invoke-direct {v0, p0, v1}, $FAB-><init>(${CONTEXT}Landroid/util/AttributeSet;)V
                return-object v0
            """.trimIndent(), STATIC)
        }
        mutableClassDefBy(SYNC_THEME).apply {
            define("accent", listOf(), "I", """
                invoke-static {}, ${accent.definingClass}->${accent.name}()I
                move-result v0
                return v0
            """.trimIndent(), STATIC)
            define("background", listOf(), "I", """
                invoke-static {}, ${background.definingClass}->${background.name}()I
                move-result v0
                return v0
            """.trimIndent(), STATIC)
            define("text", listOf(CONTEXT, "Z"), "I", """
                invoke-static {p0, p1}, ${text.definingClass}->${text.name}(${CONTEXT}Z)I
                move-result p0
                return p0
            """.trimIndent(), STATIC)
        }
    }
}
