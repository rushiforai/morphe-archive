/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.cosmetics

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.themePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val SKELETON = "Lapp/mix/extension/syncforreddit/ui/LoadingSkeleton;"
private const val REFRESH_LAYOUT = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"

@Suppress("unused")
val loadingPlaceholdersPatch = patch(
    name = "Show loading placeholders",
    description = "Shows the outlines of posts, comments and messages while they load, instead of a spinner.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, themePatch)

    execute {
        // Every screen with a refreshable list reports its loading and errors to this helper.
        val helper = mutableClassDefBy { classDef ->
            classDef.sourceFile == "LoadingViewHelper.java" && classDef.fields.any { it.type == REFRESH_LAYOUT }
        }
        val refresh = helper.fields.single { it.type == REFRESH_LAYOUT }
        helper.methods.single { it.parameterTypes == listOf("Z", "Z") }.addInstructions(
            0,
            """
                iget-object t0, p0, $refresh
                invoke-static { t0, p1 }, $SKELETON->loading(Landroid/view/View;Z)V
            """,
        )
        helper.methods.single {
            it.parameterTypes == listOf("Lcom/android/volley/VolleyError;") && it.returnType == "V"
        }.addInstructions(
            0,
            """
                iget-object t0, p0, $refresh
                invoke-static { t0 }, $SKELETON->hide(Landroid/view/View;)V
            """,
        )

        val recycler = classDefBy { it.type == RECYCLER }
        val getAnimator = recycler.methods.single { method ->
            method.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                method.returnType.startsWith("Landroidx/recyclerview/") &&
                classDefBy(method.returnType).methods.any { it.name == "endAnimations" }
        }
        mutableClassDefBy(SKELETON).define(
            "endAnimations", listOf("Landroid/view/ViewGroup;"), "V",
            """
                check-cast p0, $RECYCLER
                invoke-virtual {p0}, $getAnimator
                move-result-object v0
                if-eqz v0, :none
                invoke-virtual {v0}, ${getAnimator.returnType}->endAnimations()V
                :none
                return-void
            """.trimIndent(),
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        )
    }
}
