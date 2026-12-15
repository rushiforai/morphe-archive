package app.morphe.patches.reddit.customclients.sync.syncforreddit.ultra

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.util.drawableNamed
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ultra/PaintsAndTags;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

/** The page each row opens, drawn like Sync's own list sheet. */
private const val PAGE_CLASS_DESCRIPTOR = "Lapp/morphe/extension/syncforreddit/ultra/UsersPage;"

/** An empty screen of preferences, which the page draws over. */
private const val PAGE_XML = "res/xml/cat_sync_up_users.xml"

private const val YES_METHOD = "yes()Z"

private const val TRIM_MENU_METHOD = "onlyOnThePhone(Landroid/view/Menu;)V"

/** Sync's own settings screen, which every one of its screens is. */
private const val SETTINGS_SCREEN = "Lpa/d;"

/**
 * The screen *Settings > Comments* opens, where the two rows go, after Sync's own *Highlighting*.
 *
 * <p>A paint and a tag are both given from a comment's own menu and drawn on the name beside it,
 * which is what this screen is about, and it is one of the twenty-five Sync's settings search
 * reaches. Note it is not `cat_comments.xml`, which is the screen for moving through a thread.
 * Sync kept the rows on its Ultra screen, which this bundle hides because the rest of it needs
 * Sync's servers.
 */
private const val COMMENTS_SCREEN = "res/xml/cat_comment_view_customization.xml"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val SYNC_PREFERENCE =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

private const val CATEGORY_TITLE = "Painted and tagged users"

/** Whether the copy is paid for, which a list's *Clear all* asks before doing anything. */
private const val PAID_FOR = "Luc/b;"

private const val PAID_FOR_METHOD = "j"

/** Who is signed in. The class keeps its name and its members do not. */
private const val ACCOUNT = "Lcom/laurencedawson/reddit_sync/singleton/a;"

/** Sync's helper that shows a sheet, which a *Clear all* confirmation calls to go on. */
private const val SHOWS_A_SHEET = "Ls9/g;"

private const val BOTTOM_SHEET =
    "Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;"

/** Each row: its key, its title, what it says underneath, and its icon. */
private data class Row(val key: String, val title: String, val summary: String, val icon: String)

/**
 * Both icons are 24dp vectors tinted from the theme, which the shrinker left whole. The paint
 * one is the brush Sync draws on its own paint chip.
 */
private val ROWS = listOf(
    Row(
        "sync_up_users_painted",
        "Painted users",
        "Everyone you have painted, and the color of each",
        "format_paint",
    ),
    Row(
        "sync_up_users_tagged",
        "Tagged users",
        "Everyone you have tagged, and the tag of each",
        "outline_label_24",
    ),
)

/**
 * Puts the two rows in a category of their own at the end of the Comments screen, and gathers
 * them onto the Sync Up screen.
 *
 * <p>Hidden until the extension has given them something to do, so a build where the bytecode
 * half did not apply shows no row rather than one that does nothing.
 */
internal val paintsAndTagsSettingsPatch = resourcePatch(
    description = "Adds the rows that open the lists of painted and tagged users.",
) {
    execute {
        GatheredSettings.gather(
            CATEGORY_TITLE,
            ours = listOf("sync_up_users_"),
            icon = "outline_label_24",
        )

        get(PAGE_XML).writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\" />\n",
        )

        document(COMMENTS_SCREEN).use { document ->
            val screen = document.documentElement

            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
            category.appendChild(header)

            ROWS.forEach { (key, title, summary, icon) ->
                val row = document.createElement(SYNC_PREFERENCE)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", summary)
                drawableNamed(icon)?.let { row.setAttribute("android:icon", it) }
                row.setAttribute("app:isPreferenceVisible", "false")
                category.appendChild(row)
            }

            screen.appendChild(category)
        }
    }
}

private fun MethodReference.smali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

@Suppress("unused")
val paintsAndTagsPatch = bytecodePatch(
    name = "Lists of painted and tagged users",
    description = "Adds pages to the Comments settings listing the users you have painted and " +
            "tagged, where each can be searched for, changed, or removed.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, paintsAndTagsSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$YES_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$TRIM_MENU_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->paintsSheet()Ljava/lang/Class;",
            "$EXTENSION_CLASS_DESCRIPTOR->tagsSheet()Ljava/lang/Class;",
            "$EXTENSION_CLASS_DESCRIPTOR->paintAdder()Ljava/lang/Class;",
            "$EXTENSION_CLASS_DESCRIPTOR->tagEditor()Ljava/lang/Class;",
            "$EXTENSION_CLASS_DESCRIPTOR->paintsClearer()Ljava/lang/Class;",
            "$EXTENSION_CLASS_DESCRIPTOR->tagsClearer()Ljava/lang/Class;",
            "$PAGE_CLASS_DESCRIPTOR->screenFor(I)Lpa/d;",
            "$PAGE_CLASS_DESCRIPTOR->titleFor(I)Ljava/lang/String;",
        )

        fun answer(getter: String, type: String) {
            Fingerprint(
                definingClass = EXTENSION_CLASS_DESCRIPTOR,
                name = getter,
            ).method.addInstructions(
                0,
                """
                const-class v0, $type
                return-object v0
                """,
            )
        }

        data class List(
            val fingerprint: Fingerprint,
            val getter: String,
            val adder: String,
            val clearer: String,
        )

        listOf(
            List(paintsListFingerprint, "paintsSheet", "paintAdder", "paintsClearer"),
            List(tagsListFingerprint, "tagsSheet", "tagEditor", "tagsClearer"),
        ).forEach { (fingerprint, getter, adder, clearer) ->
            val list = fingerprint.originalClassDef.type
            val sheet = mutableClassDefBy(list)

            // Which sheet each piece is, written here so the extension names no class the
            // minifier chose: the list itself, which a held chip still opens where there is no
            // page; the sheet its add button opens, which for tags is also the editor; and the
            // confirmation its Clear all opens.
            answer(getter, list)

            fun instructionsOf(method: com.android.tools.smali.dexlib2.iface.Method) =
                method.implementation?.instructions?.toList().orEmpty()

            fun writes(method: com.android.tools.smali.dexlib2.iface.Method, string: String) =
                instructionsOf(method).any { it.getReference<StringReference>()?.string == string }

            // **What the menu's entries do.** *Clear all* asks whether the copy is paid for
            // and says "TODO" where it is not, so it is answered yes, which shows Sync's own
            // "Clear all user paints?" confirmation.
            val answersTheMenu = sheet.methods.singleOrNull { writes(it, "Refreshing") }
                ?: throw PatchException("$list has no menu to answer")
            val answers = instructionsOf(answersTheMenu)
            val paidAt = answers.indexOfFirst {
                val called = it.getReference<MethodReference>()
                called?.definingClass == PAID_FOR && called.name == PAID_FOR_METHOD
            }
            if (paidAt < 0) throw PatchException("$list clears without asking about a purchase")
            val confirm = answers.drop(paidAt)
                .firstOrNull { it.opcode == Opcode.CONST_CLASS }
                ?.getReference<TypeReference>()?.type
                ?: throw PatchException("$list has no confirmation to clear with")
            val refreshingAt = answers.indexOfFirst {
                it.getReference<StringReference>()?.string == "Refreshing"
            }
            val says = answers[refreshingAt + 1].getReference<MethodReference>()
                ?: throw PatchException("$list says Refreshing without saying it")
            answer(clearer, confirm)

            // The add button: the one sheet the list opens after checking it is online.
            val adds = sheet.methods.firstNotNullOfOrNull { method ->
                val instructions = instructionsOf(method)
                if (instructions.none {
                        it.getReference<StringReference>()?.string ==
                                "You must be online to perform this action"
                    }) return@firstNotNullOfOrNull null
                instructions.firstOrNull { it.opcode == Opcode.CONST_CLASS }
                    ?.getReference<TypeReference>()?.type
            } ?: throw PatchException("$list adds nothing")
            answer(adder, adds)

            answersTheMenu.replaceInstruction(
                paidAt,
                "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->$YES_METHOD",
            )

            // **And what confirming does.** It shows a sheet that asks Sync's servers to clear
            // the list, which never answer, and only then would the list on the phone be
            // emptied. So confirming clears the phone's list with Sync's own method, says what
            // Sync says on success, and closes, all before anything is asked of a server.
            //
            // The list's manager is the singleton the list reads from, and its clearing method
            // is the one taking an account's name and emptying a map — `Ld8/z;->l` for paints
            // and `Ld8/m;->n` for tags — which saves the empty list and tells the open list to
            // draw itself again.
            val listing = sheet.methods.firstOrNull { method ->
                instructionsOf(method).any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                            it.getReference<TypeReference>()?.type == "Ljava/util/TreeSet;"
                }
            } ?: throw PatchException("$list lists nothing")
            val manager = instructionsOf(listing).firstNotNullOfOrNull {
                val called = it.getReference<MethodReference>()
                called?.takeIf { c ->
                    it.opcode == Opcode.INVOKE_STATIC &&
                            c.parameterTypes.isEmpty() &&
                            c.returnType == c.definingClass
                }
            } ?: throw PatchException("$list lists nothing it was handed")
            val clear = classDefBy(manager.definingClass).methods.singleOrNull { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.returnType == "V" &&
                        method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                        instructionsOf(method).any {
                            val called = it.getReference<MethodReference>()
                            called?.definingClass == "Ljava/util/Map;" && called.name == "clear"
                        }
            } ?: throw PatchException("${manager.definingClass} has no way to clear a list")
            val clearing = "${clear.definingClass}->${clear.name}(Ljava/lang/String;)V"

            val accountCalls = sheet.methods.flatMap { instructionsOf(it) }
                .mapNotNull { it.getReference<MethodReference>() }
                .filter { it.definingClass == ACCOUNT && it.parameterTypes.isEmpty() }
            val signedIn = accountCalls.firstOrNull { it.returnType == ACCOUNT }
                ?: throw PatchException("$list never asks who is signed in")
            val named = accountCalls.firstOrNull { it.returnType == "Ljava/lang/String;" }
                ?: throw PatchException("$list never asks the signed-in account's name")

            val confirmed = mutableClassDefBy(confirm).methods.singleOrNull { method ->
                instructionsOf(method).any {
                    it.getReference<MethodReference>()?.definingClass == SHOWS_A_SHEET
                }
            } ?: throw PatchException("$confirm does not go on to anything")
            val goesOn = instructionsOf(confirmed)
            val progress = goesOn.firstOrNull { it.opcode == Opcode.CONST_CLASS }
                ?.getReference<TypeReference>()?.type
                ?: throw PatchException("$confirm goes on to nothing")
            val closes = goesOn.firstNotNullOfOrNull {
                it.getReference<MethodReference>()?.takeIf { c ->
                    c.definingClass == BOTTOM_SHEET && c.returnType == "V" &&
                            c.parameterTypes.isEmpty()
                }
            } ?: throw PatchException("$confirm never closes")
            val cleared = classDefBy(progress).methods.flatMap { instructionsOf(it) }
                .mapNotNull { it.getReference<StringReference>()?.string }
                .firstOrNull { it.endsWith(" cleared!") }
                ?: throw PatchException("$progress never says it cleared anything")

            val registers = confirmed.implementation!!.registerCount
            if (registers - 1 < 2) {
                throw PatchException("$confirm has no room to clear in")
            }
            confirmed.addInstructions(
                0,
                """
                invoke-static { }, ${manager.smali()}
                move-result-object v0
                invoke-static { }, ${signedIn.smali()}
                move-result-object v1
                invoke-virtual { v1 }, ${named.smali()}
                move-result-object v1
                invoke-virtual { v0, v1 }, $clearing
                const-string v0, "$cleared"
                invoke-static { v0 }, ${says.smali()}
                invoke-virtual { p0 }, ${closes.smali()}
                return-void
                """,
            )

            // **And what the menu offers.** *Force refresh* and *Import local* only ever spoke
            // to Sync's servers. Taken out just before the menu is shown, by their words.
            val buildsTheMenu = sheet.methods.singleOrNull { writes(it, "Clear all") }
                ?: throw PatchException("$list builds no menu")
            val built = instructionsOf(buildsTheMenu)
            val menuOf = built.firstNotNullOfOrNull {
                it.getReference<MethodReference>()?.takeIf { c ->
                    c.returnType == "Landroid/view/Menu;" && c.parameterTypes.isEmpty()
                }
            } ?: throw PatchException("$list builds no menu")
            val showAt = built.indices.lastOrNull { at ->
                val called = built[at].getReference<MethodReference>()
                built[at].opcode == Opcode.INVOKE_VIRTUAL &&
                        called?.definingClass == menuOf.definingClass &&
                        called.returnType == "V" && called.parameterTypes.isEmpty()
            } ?: throw PatchException("$list never shows its menu")
            if (built.drop(showAt + 1).any { it.opcode != Opcode.RETURN_VOID }) {
                throw PatchException("$list does more after showing its menu")
            }
            val popup = (built[showAt] as FiveRegisterInstruction).registerC
            val free = if (popup == 0) 1 else 0
            buildsTheMenu.addInstructions(
                showAt,
                """
                invoke-virtual { v$popup }, ${menuOf.smali()}
                move-result-object v$free
                invoke-static { v$free }, $EXTENSION_CLASS_DESCRIPTOR->$TRIM_MENU_METHOD
                """,
            )
        }

        // The two pages, answered where Sync looks a screen up by its number.
        answerTheScreenLookupWith(PAGE_CLASS_DESCRIPTOR)

        // The rows, readied as a screen finishes loading its rows. Every screen comes through
        // here and one that does not hold them is left alone.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                implementation!!.instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            )
        }
    }
}
