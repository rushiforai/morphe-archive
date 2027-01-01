/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.sort

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val BEST_POST_SORT = "Lapp/mix/extension/syncforreddit/sort/BestPostSort;"

@Suppress("unused")
val bestPostSortPatch = patch(
    name = "Add Best post sort",
    description = "Adds Best to the default post sort and subreddit sort menus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        document("res/values/arrays.xml").use { document ->
            val arrays = document.getElementsByTagName("string-array")
            val byName = (0 until arrays.length).map { arrays.item(it) as Element }
                .associateBy { it.getAttribute("name") }
            // Keep the override menus in their existing order.
            for ((suffix, value) in listOf("" to "Best", "_values" to "sort_999")) {
                val override = byName.getValue("post_sort$suffix")
                val settings = override.cloneNode(true) as Element
                val best = document.createElement("item").also { it.textContent = value }
                override.appendChild(best)
                settings.setAttribute("name", "default_post_sort$suffix")
                settings.insertBefore(best.cloneNode(true), settings.getElementsByTagName("item").item(1))
                document.documentElement.appendChild(settings)
            }
        }
        document("res/xml/cat_posts.xml").use { document ->
            val elements = document.getElementsByTagName("com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference")
            val preference = (0 until elements.length).map { elements.item(it) as Element }
                .single { it.getAttribute("android:key") == "post_sort_preference" }
            preference.setAttribute("android:entries", "@array/default_post_sort")
            preference.setAttribute("android:entryValues", "@array/default_post_sort_values")
        }

        SubredditSortOptionsFingerprint.method.apply {
            val frontpage = indexOfFirstInstructionOrThrow { getReference<StringReference>()?.string == "frontpage" }
            val route = getInstruction<ThreeRegisterInstruction>(frontpage - 1).registerA
            replaceInstruction(frontpage + 1, "invoke-static {v$route}, $BEST_POST_SORT->supports(Ljava/lang/String;)Z")
        }

        PerFeedSortFingerprint.method.apply {
            // Stock per-feed overrides take priority. Only scope the default returned by the fallback.
            val fallbackCalls = implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                val call = instruction.getReference<MethodReference>()
                index.takeIf { call?.definingClass == definingClass && call.returnType == returnType }
            }
            check(fallbackCalls.isNotEmpty())
            fallbackCalls.asReversed().forEach { index ->
                addInstructions(index + 1, """
                    move-result-object t0
                    invoke-static {p0, t0}, $BEST_POST_SORT->forFeed(Ljava/lang/String;Landroid/util/Pair;)Landroid/util/Pair;
                """)
            }
        }
    }
}
