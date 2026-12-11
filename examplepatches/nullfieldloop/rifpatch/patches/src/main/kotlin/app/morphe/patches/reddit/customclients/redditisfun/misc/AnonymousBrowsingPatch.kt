/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE and NOTICE).
 */

package app.morphe.patches.reddit.customclients.redditisfun.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import org.w3c.dom.Element
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.PatchCategory
import app.morphe.patches.reddit.customclients.AppCompatibility
import app.morphe.patches.reddit.customclients.ExtensionPatches
import app.morphe.patches.reddit.customclients.morpheBytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HOOK = "Lapp/morphe/extension/redditisfun/privacy/AnonymousBrowsing;"
private const val BASE_PROVIDER = "Lcom/talklittle/basecontentprovider/BaseContentProvider;"
private const val MAIN_ACTIVITY = "Lcom/andrewshu/android/reddit/MainActivity;"

@Suppress("unused")
val anonymousBrowsingPatch = morpheBytecodePatch(
    name = "Anonymous browsing",
    description = "Adds an Anonymous browsing toggle (browses without your account, cookies, or local history) and a Search subreddits option with an NSFW toggle under Search posts in the 3-dots menu.",
    extensionPatch = ExtensionPatches.RIF,
    category = PatchCategory.FEED,
    preferenceKey = "morphe_patch_anonymous_browsing",
    defaultEnabled = false,
) {
    compatibleWith(*AppCompatibility.RedditIsFun)

    dependsOn(resourcePatch {
        execute {
            document("res/menu/mainmenu.xml").use { menu ->
                val items = menu.getElementsByTagName("item")
                val searchPosts = (0 until items.length)
                    .map { items.item(it) as Element }
                    .single { it.getAttribute("android:id").endsWith("/menu_search") }
                val searchSubreddits = menu.createElement("item").apply {
                    setAttribute("android:id", "@+id/morphe_menu_search_subreddits")
                    setAttribute("android:title", "Search subreddits")
                }
                searchPosts.parentNode.insertBefore(searchSubreddits, searchPosts.nextSibling)
            }
            document("AndroidManifest.xml").use { manifest ->
                val application = manifest.getElementsByTagName("application").item(0) as Element
                application.appendChild(manifest.createElement("activity").apply {
                    setAttribute("android:name", "app.morphe.extension.redditisfun.privacy.SubredditSearchActivity")
                    setAttribute("android:exported", "false")
                })
            }
        }
    })

    execute {
        val baseProvider = mutableClassDefBy(BASE_PROVIDER)
        baseProvider.methods.firstOrNull {
            it.name == "insert" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/net/Uri;", "Landroid/content/ContentValues;")
        }?.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOK->shouldSuppressInsert(Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :normal_insert
                const/4 v0, 0x0
                return-object v0
                :normal_insert
                nop
            """.trimIndent(),
        )
        baseProvider.methods.firstOrNull {
            it.name == "bulkInsert" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/net/Uri;", "[Landroid/content/ContentValues;")
        }?.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOK->shouldSuppressInsert(Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :normal_bulk_insert
                const/4 v0, 0x0
                return v0
                :normal_bulk_insert
                nop
            """.trimIndent(),
        )
        baseProvider.methods.firstOrNull {
            it.name == "update" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/net/Uri;", "Landroid/content/ContentValues;", "Ljava/lang/String;", "[Ljava/lang/String;")
        }?.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOK->shouldSuppressInsert(Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :normal_update
                const/4 v0, 0x0
                return v0
                :normal_update
                nop
            """.trimIndent(),
        )
        baseProvider.methods.firstOrNull {
            it.name == "applyBatch" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/util/ArrayList;")
        }?.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOK->suppressBatchIfNeeded(Ljava/util/ArrayList;)[Landroid/content/ContentProviderResult;
                move-result-object v0
                if-eqz v0, :normal_batch
                return-object v0
                :normal_batch
                nop
            """.trimIndent(),
        )

        // Dynamically hook RIF's cached settings getters for visited-subreddit & history prefs
        // so Anonymous browsing suppresses them live without poisoning the cached SharedPreferences value.
        val suppressedPrefKeys = setOf(
            "REMEMBER_VISITED_SUBREDDITS",
            "REMEMBER_NSFW_SUBREDDITS",
            "SAVE_NSFW_HISTORY",
            "REDDIT_VISITED_ENABLED",
            "SAVE_HISTORY",
        )
        val classes = buildList { classDefForEach(::add) }
        for (classDef in classes) {
            if (classDef.type.startsWith("Lapp/morphe/")) continue
            val setterNames = mutableSetOf<String>()
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                val hasKey = insns.any {
                    it.getReference<StringReference>()?.string in suppressedPrefKeys
                }
                if (!hasKey) continue
                for (insn in insns) {
                    val mref = insn.getReference<MethodReference>() ?: continue
                    if (mref.definingClass == classDef.type &&
                        mref.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                        mref.returnType == "V"
                    ) {
                        setterNames += mref.name
                    }
                }
            }
            if (setterNames.isEmpty()) continue
            val fieldNames = mutableSetOf<String>()
            for (method in classDef.methods) {
                if (method.name !in setterNames) continue
                val insns = method.implementation?.instructions ?: continue
                for (insn in insns) {
                    if (insn.opcode == Opcode.IPUT_BOOLEAN) {
                        val fref = insn.getReference<FieldReference>()
                        if (fref != null && fref.definingClass == classDef.type) {
                            fieldNames += fref.name
                        }
                    }
                }
            }
            if (fieldNames.isEmpty()) continue
            val mc = mutableClassDefBy(classDef.type)
            for (mm in mc.methods) {
                if (mm.parameterTypes.isNotEmpty() || mm.returnType != "Z") continue
                val insns = mm.implementation?.instructions ?: continue
                val readsSuppressedField = insns.any {
                    it.opcode == Opcode.IGET_BOOLEAN &&
                        it.getReference<FieldReference>()?.let { f ->
                            f.definingClass == classDef.type && f.name in fieldNames
                        } == true
                }
                if (readsSuppressedField) {
                    mm.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $HOOK->isEnabled()Z
                            move-result v0
                            if-eqz v0, :normal_pref
                            const/4 v0, 0x0
                            return v0
                            :normal_pref
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        val mainActivity = mutableClassDefBy(MAIN_ACTIVITY)
        val superClass = mainActivity.superclass ?: "Landroid/app/Activity;"

        val prepare = mainActivity.methods.firstOrNull {
            it.name == "onPrepareOptionsMenu" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/Menu;") &&
                it.returnType == "Z"
        }
        if (prepare != null) {
            prepare.addInstructions(
                0,
                "invoke-static {p1}, $HOOK->onPrepareOptionsMenu(Landroid/view/Menu;)V",
            )
        } else {
            mainActivity.methods.add(
                ImmutableMethod(
                    MAIN_ACTIVITY,
                    "onPrepareOptionsMenu",
                    listOf(ImmutableMethodParameter("Landroid/view/Menu;", emptySet(), null)),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            invoke-super {p0, p1}, $superClass->onPrepareOptionsMenu(Landroid/view/Menu;)Z
                            move-result v0
                            invoke-static {p1}, $HOOK->onPrepareOptionsMenu(Landroid/view/Menu;)V
                            return v0
                        """.trimIndent(),
                    )
                },
            )
        }

        val selected = mainActivity.methods.firstOrNull {
            it.name == "onOptionsItemSelected" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MenuItem;") &&
                it.returnType == "Z"
        }
        if (selected != null) {
            selected.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, $HOOK->onOptionsItemSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                    move-result v0
                    if-eqz v0, :normal_select
                    const/4 v0, 0x1
                    return v0
                    :normal_select
                    nop
                """.trimIndent(),
            )
        } else {
            mainActivity.methods.add(
                ImmutableMethod(
                    MAIN_ACTIVITY,
                    "onOptionsItemSelected",
                    listOf(ImmutableMethodParameter("Landroid/view/MenuItem;", emptySet(), null)),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {p0, p1}, $HOOK->onOptionsItemSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                            move-result v0
                            if-eqz v0, :super_select
                            const/4 v0, 0x1
                            return v0
                            :super_select
                            invoke-super {p0, p1}, $superClass->onOptionsItemSelected(Landroid/view/MenuItem;)Z
                            move-result v0
                            return v0
                        """.trimIndent(),
                    )
                },
            )
        }
    }
}
