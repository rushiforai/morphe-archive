/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.layout.clutter.COMMUNITY_DRAWER_PRESENTER
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.misc.settings.morpheSettingsPatch
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.insns
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import app.morphe.patches.reddit.shared.setExtensionString
import app.morphe.patches.reddit.shared.usesString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

internal const val R_ALL_SIDEBAR = "Lapp/morphe/extension/reddit/RAllSidebar;"
internal const val BIND_LIST_ON_VIEW =
    "Lcom/reddit/screens/drawer/community/CommunityDrawerPresenter\$bindListOnView\$2;"
internal const val SIDEBAR_RALL_STRING = "redditpatch_sidebar_rall"
internal const val SIDEBAR_RANDOM_STRING = "redditpatch_sidebar_random"
internal const val SIDEBAR_RANDNSFW_STRING = "redditpatch_sidebar_randnsfw"

internal data class RAllSidebarTargets(
    /** The drawer presenter's List field holding the items on screen (N0 in 2649050). */
    val itemsField: FieldReference,
    /** The one method, besides the constructor, that stores a rebuilt item list in [itemsField] (W in 2649050). */
    val rebuildList: Method,
    /** The presenter's item-tap handler (e in 2649050), whose only parameter is the tap event. */
    val onItemClick: Method,
    /** The tap event's ()I method that gives the tapped position (a in 2649050). */
    val eventPosition: Method,
    /** Whether the tap event type is an interface (otherwise an abstract class). */
    val eventIsInterface: Boolean,
    /** GenericItemUiModel(id, titleResId, iconResId, isFavorite, isLoading, tintItem, itemType), a sidebar row. */
    val rowConstructor: Method,
)

private fun ref(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (insn as? ReferenceInstruction)?.reference

internal fun resolveRAllSidebarTargets(classes: Collection<ClassDef>): RAllSidebarTargets {
    val byType = classes.associateBy { it.type }
    val presenter = byType[COMMUNITY_DRAWER_PRESENTER]
        ?: throw PatchException("Missing community drawer presenter: $COMMUNITY_DRAWER_PRESENTER")

    // bindListOnView hands the presenter's item list to the screen; the List field it reads is that list.
    val bind = byType[BIND_LIST_ON_VIEW]?.methods?.singleOrNull { it.name == "invokeSuspend" }
        ?: throw PatchException("Missing $BIND_LIST_ON_VIEW->invokeSuspend")
    val itemsField = bind.insns.firstNotNullOfOrNull { insn ->
        (ref(insn) as? FieldReference)?.takeIf {
            insn.opcode == Opcode.IGET_OBJECT && it.definingClass == COMMUNITY_DRAWER_PRESENTER && it.type == "Ljava/util/List;"
        }
    } ?: throw PatchException("Could not find the drawer item list read in $BIND_LIST_ON_VIEW")

    fun Method.storesItems() = insns.any {
        it.opcode == Opcode.IPUT_OBJECT && (ref(it) as? FieldReference)?.let { f ->
            f.definingClass == itemsField.definingClass && f.name == itemsField.name
        } == true
    }
    val rebuilds = presenter.methods.filter { it.name != "<init>" && it.storesItems() }
    val rebuildList = rebuilds.singleOrNull()
        ?: throw PatchException("Expected one drawer list rebuild, found ${rebuilds.size}: ${rebuilds.joinToString { it.name }}")

    // The tap handler takes one event, an abstract type whose only method is the abstract ()I position, and reads
    // the list.
    fun positionOf(type: String): Method? {
        val cls = byType[type] ?: return null
        if (!AccessFlags.ABSTRACT.isSet(cls.accessFlags)) return null
        val m = cls.methods.singleOrNull() ?: return null
        if (!AccessFlags.ABSTRACT.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "I") return null
        return m
    }
    val clicks = presenter.methods.filter { m ->
        m.parameterTypes.size == 1 && m.returnType == "V" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            positionOf(m.params[0]) != null && m.insns.any {
                it.opcode == Opcode.IGET_OBJECT && (ref(it) as? FieldReference)?.name == itemsField.name
            }
    }
    val onItemClick = clicks.singleOrNull()
        ?: throw PatchException("Expected one drawer item tap handler, found ${clicks.size}: ${clicks.joinToString { it.name }}")
    val eventPosition = positionOf(onItemClick.params[0])!!
    val eventIsInterface = AccessFlags.INTERFACE.isSet(byType.getValue(onItemClick.params[0]).accessFlags)

    val rowClass = classes.singleOrNull { cls ->
        cls.methods.any { it.name == "toString" && it.usesString("GenericItemUiModel(uniqueId=") }
    } ?: throw PatchException("Missing GenericItemUiModel")
    val rowConstructor = rowClass.methods.singleOrNull {
        it.name == "<init>" && it.params.size == 7 &&
            it.params.subList(0, 6) == listOf("J", "I", "I", "Ljava/lang/Boolean;", "Z", "Z")
    } ?: throw PatchException("Expected GenericItemUiModel(J, I, I, Boolean, Z, Z, type) in ${rowClass.type}")

    return RAllSidebarTargets(itemsField, rebuildList, onItemClick, eventPosition, eventIsInterface, rowConstructor)
}

@Suppress("unused")
val rAllSidebarPatch = patch(
    name = "Add/restore r/all in sidebar",
    description = "Adds an r/all row to the top of Reddit's sidebar that opens r/all, so it can be reached when Home " +
        "has no feed tabs, an r/random row under it that opens a random subreddit in r/all, and an r/randnsfw row " +
        "when Random NSFW is allowed. Each row can be switched off in redditpatch settings.",
    default = true,
) {
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch, morpheSettingsPatch, restoreRAllPatch)

    execute {
        val targets = resolveRAllSidebarTargets(allClasses())

        // Tell the extension which class is a sidebar row, and its item-type class, since both are obfuscated.
        fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
        setExtensionString(R_ALL_SIDEBAR, "rowClass", javaName(targets.rowConstructor.definingClass))
        setExtensionString(R_ALL_SIDEBAR, "rowItemTypeClass", javaName(targets.rowConstructor.params[6]))

        // Add the row as the drawer stores its rebuilt list, so the screen and the tap handler see the same list.
        val rebuild = mutable(targets.rebuildList)
        val store = rebuild.instructions.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT && (ref(it) as? FieldReference)?.name == targets.itemsField.name
        }
        val listReg = (rebuild.instructions.elementAt(store) as OneRegisterInstruction).registerA
        rebuild.addInstructions(
            store,
            """
                invoke-static/range { v$listReg .. v$listReg }, $R_ALL_SIDEBAR->addRow(Ljava/util/List;)Ljava/util/List;
                move-result-object v$listReg
            """.trimIndent(),
        )

        // A tap on the row opens r/all instead of reaching Reddit's handler. The handler has many registers, so copy
        // p0/p1 into low ones that every instruction can address; v0-v2 are free at its start.
        val pos = targets.eventPosition
        val invoke = if (targets.eventIsInterface) "invoke-interface" else "invoke-virtual"
        mutable(targets.onItemClick).addInstructions(
            0,
            """
                move-object/from16 v1, p0
                move-object/from16 v2, p1
                $invoke { v2 }, ${pos.definingClass}->${pos.name}()I
                move-result v0
                iget-object v1, v1, ${targets.itemsField}
                invoke-static { v1, v0 }, $R_ALL_SIDEBAR->onItemClick(Ljava/util/List;I)Z
                move-result v0
                if-eqz v0, :reddit_sidebar_item
                return-void
                :reddit_sidebar_item
                nop
            """.trimIndent(),
        )

        // The rows' titles. The extension falls back to Reddit's own "All" if the r/all one is missing.
        document("res/values/strings.xml").use { strings ->
            val resources = strings.documentElement
            fun addString(name: String, text: String) {
                val exists = (0 until resources.childNodes.length).any {
                    (resources.childNodes.item(it) as? Element)?.getAttribute("name") == name
                }
                if (!exists) {
                    resources.appendChild(
                        strings.createElement("string").apply {
                            setAttribute("name", name)
                            textContent = text
                        },
                    )
                }
            }
            addString(SIDEBAR_RALL_STRING, "r/all")
            addString(SIDEBAR_RANDOM_STRING, "r/random")
            addString(SIDEBAR_RANDNSFW_STRING, "r/randnsfw")
        }
    }
}
