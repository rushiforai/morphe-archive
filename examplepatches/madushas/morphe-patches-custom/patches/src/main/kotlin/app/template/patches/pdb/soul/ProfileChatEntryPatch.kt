package app.template.patches.pdb.soul

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXT_PREFIX = "Lapp/template/extension/pdb/"
private const val VIEW = "Landroid/view/View;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val INT = "I"

/** Parameter types of the menu-row constructor, in order. */
private val ROW_CTOR_PARAMS = listOf(
    INT, STRING, "Ljava/lang/Integer;", "Ljava/lang/Integer;", INT, "Ljava/lang/Integer;", INT, INT,
)

/** Parameter types of the click-capture constructor, in order. */
private val CAPTURE_CTOR_PARAMS = listOf(INT, OBJECT, OBJECT)

/**
 * The profile screen (`/user/profile/detail`) has no chat entry in the stock app:
 * chats only exist for server-created channels (Soul matches, Thought-Bubble
 * messages, Wonder chat), so Pdb never offers "chat with this user" on a profile.
 * We add it honestly:
 *
 *  1. a "Chat" row in the profile's ⋯ overflow menu (the block / share / report
 *     list), and
 *  2. a branch in that menu's click dispatcher routing our row id to the
 *     extension: an existing channel opens the real chat
 *     (`pdb://pdb.app/chat/{type}:{id}`); without one it falls back to the
 *     profile — no fake channel creation (channels are server-made).
 *
 * Everything is resolved by walking the stable chain in [ProfileChatAnchors]
 * rather than by pinning obfuscated class names, which all went stale between
 * 2.135.1 and 2.143.0.
 */
@Suppress("unused")
val pdbProfileChatEntryPatch = bytecodePatch(
    name = "Chat button on profiles",
    description = "Adds a 'Chat' entry to the profile screen's ⋯ menu: opens " +
        "your conversation with that user when one exists, otherwise their " +
        "profile (channels are server-created — no fake channel making).",
    default = false,
) {
    compatibleWith(PDB_COMPATIBILITY)

    execute {
        // ── 1. resolve the whole chain from stable signals ──────────────────────
        val rowModel = rowModelType()

        val screen = profileScreen(rowModel)
        val screenType = screen.type

        val onClick = screen.methods.firstOrNull {
            it.name == "onClick" && it.parameterTypes == listOf(VIEW)
        } ?: throw IllegalStateException(
            "Pdb profile screen $screenType has no onClick($VIEW) — RE-AUDIT the menu builder",
        )

        val rowNew = onClick.indexOfFirstInstruction {
            opcode == Opcode.NEW_INSTANCE &&
                (this as? ReferenceInstruction)?.reference?.let {
                it is TypeReference && it.type == rowModel
            } == true
        }
        if (rowNew < 0) {
            throw IllegalStateException(
                "Pdb profile menu row (new-instance $rowModel) not found in onClick — " +
                    "RE-AUDIT the menu row model",
            )
        }

        val show = onClick.indexOfFirstInstruction {
            opcode == Opcode.INVOKE_VIRTUAL &&
                (this as? ReferenceInstruction)?.reference?.let {
                it is MethodReference &&
                    it.definingClass != screenType &&
                    methodDescriptor(it.name, it.parameterTypes, it.returnType) ==
                    ProfileChatAnchors.MENU_HOST_SHOW
            } == true
        }
        if (show < 0) {
            throw IllegalStateException(
                "Pdb profile menu host call (${ProfileChatAnchors.MENU_HOST_SHOW}) not found in " +
                    "onClick — RE-AUDIT: the menu may have moved off a list+listener host",
            )
        }

        val capture = clickCapture(onClick, show)
        val captureType = capture.type
        val caseField = caseField(capture)
        val captureCase = captureCaseIndex(onClick, captureType)
        val dispatch = capture.onClickOrNull()
            ?: throw IllegalStateException(
                "Pdb profile menu listener $captureType has no onClick($VIEW)",
            )
        val screenField = screenCaptureField(dispatch, captureType, screenType)
        val idField = profileIdField(dispatch, screenType)

        // ── 2. inject the "Chat" row into the menu list ─────────────────────────
        // The register window [row .. row + 8] is dead at the insertion point: the
        // very next instruction is `new-instance <row>, <rowModel>` and the ones
        // after it rebuild the window from scratch. `row + 1` doubles as the only
        // 35c-safe boxing scratch (invoke-static needs 4-bit registers) and is
        // re-set as the row id after the last boxing.
        val row = onClick.getInstruction<OneRegisterInstruction>(rowNew).registerA
        if (row + 1 > 0xf) {
            throw IllegalStateException(
                "Pdb profile menu row window v$row..v${row + 8} leaves no 4-bit register " +
                    "for the boxing scratch — RE-AUDIT the row constructor signature",
            )
        }
        val addCall = onClick.indexOfFirstInstruction(rowNew) {
            opcode == Opcode.INVOKE_VIRTUAL &&
                (this as? ReferenceInstruction)?.reference?.let {
                it is MethodReference && it.name == "add" && it.parameterTypes == listOf(OBJECT)
            } == true
        }
        if (addCall < 0) {
            throw IllegalStateException("Pdb profile menu list.add call not found")
        }
        val listReg = onClick.getInstruction<FiveRegisterInstruction>(addCall).registerC

        onClick.addInstructions(
            rowNew,
            """
            new-instance v$row, $rowModel
            const-string v${row + 2}, "Chat"
            const v${row + 1}, ${ProfileChatAnchors.ICON_CHAT}
            invoke-static {v${row + 1}}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v${row + 3}
            const/4 v${row + 1}, 0x0
            invoke-static {v${row + 1}}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v${row + 4}
            const/4 v${row + 5}, 0x0
            const/4 v${row + 6}, 0x0
            const/4 v${row + 7}, 0x0
            const/16 v${row + 8}, ${ProfileChatAnchors.MENU_FLAGS}
            const v${row + 1}, ${ProfileChatAnchors.MENU_ID_HEX}
            invoke-direct/range {v$row .. v${row + 8}}, $rowModel->${ProfileChatAnchors.MENU_ROW_CTOR.replaceFirst(":", "")}
            invoke-virtual {v$listReg, v$row}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            """.trimIndent(),
        )

        // ── 3. dispatch the row id in the shared click listener ─────────────────
        // Injected at method entry and guarded by the capture case index, so only
        // the profile menu is reached. Only v0..v4 are touched and the dispatch
        // method reassigns all of them in its own first instructions; the 35c
        // operands stay inside the 4-bit window.
        dispatch.addInstructionsWithLabels(
            0,
            """
            move-object/from16 v0, p0
            move-object/from16 v1, p1
            iget v2, v0, $captureType->$caseField:$INT
            const/4 v3, $captureCase
            if-ne v2, v3, :morphe_chat_skip
            invoke-virtual {v1}, $VIEW->getId()I
            move-result v2
            const v3, ${ProfileChatAnchors.MENU_ID_HEX}
            if-ne v2, v3, :morphe_chat_skip
            invoke-virtual {v1}, $VIEW->getContext()$CONTEXT
            move-result-object v2
            iget-object v3, v0, $captureType->$screenField:$OBJECT
            check-cast v3, $screenType
            iget-object v4, v3, $screenType->$idField:$STRING
            invoke-static {v2, v4}, ${EXT_PREFIX}PdbTools;->openChat($CONTEXT$STRING)V
            return-void
            """.trimIndent(),
            ExternalLabel(
                "morphe_chat_skip",
                dispatch.implementation?.instructions?.first() ?: throw IllegalStateException(
                    "profile menu dispatch has no body",
                ),
            ),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Resolution helpers — every one fails closed with a named re-audit message.
// Resolving by chain rather than by obfuscated name is the whole point: the
// 2.135.1 names (Lscf; Lm9f; Lcra; Ldra; Lfaf;) all went stale in 2.143.0.
// ─────────────────────────────────────────────────────────────────────────────

/** The single class declaring the menu-row constructor. */
private fun BytecodePatchContext.rowModelType(): String {
    val matches = mutableListOf<String>()
    classDefForEach { def ->
        val hasCtor = def.methods.any { m ->
            m.name == "<init>" && m.parameterTypes == ROW_CTOR_PARAMS
        }
        if (hasCtor) matches += def.type
    }
    return matches.singleOrNull() ?: throw IllegalStateException(
        "Pdb menu-row constructor (${ProfileChatAnchors.MENU_ROW_CTOR}) matched " +
            "${matches.size} classes (${matches.take(4)}) — RE-AUDIT the row model",
    )
}

/**
 * The profile screen: the class the kept
 * [ProfileChatAnchors.PROFILE_HOST_ACTIVITY] instantiates. It is verified to
 * build menu rows, so a future refactor cannot silently retarget this.
 */
internal fun filterPresentClassTypes(
    instantiatedTypes: Iterable<String>,
    presentClassTypes: Set<String>,
): Set<String> = instantiatedTypes
    .filterTo(linkedSetOf()) { it in presentClassTypes }

internal fun methodDescriptor(
    name: String,
    parameterTypes: List<CharSequence>,
    returnType: String,
): String = name + ":" + parameterTypes.joinToString("", prefix = "(", postfix = ")") + returnType

private fun BytecodePatchContext.profileScreen(rowModel: String): MutableClass {
    val host = mutableClassDefBy(ProfileChatAnchors.PROFILE_HOST_ACTIVITY)
    val presentClassTypes = hashSetOf<String>()
    classDefForEach { presentClassTypes += it.type }
    val instantiated = linkedSetOf<String>()
    host.methods.forEach { m ->
        m.implementation?.instructions?.forEach { ins ->
            if (ins.opcode != Opcode.NEW_INSTANCE) return@forEach
            instantiated += ((ins as ReferenceInstruction).reference as TypeReference).type
        }
    }
    val builders = filterPresentClassTypes(instantiated, presentClassTypes).filter { type ->
        mutableClassDefBy(type).methods.any { m ->
            m.implementation?.instructions?.any { ins ->
                ins.opcode == Opcode.NEW_INSTANCE &&
                    (ins as? ReferenceInstruction)?.reference?.let {
                    it is TypeReference && it.type == rowModel
                } == true
            } == true
        }
    }
    return builders.singleOrNull()?.let { mutableClassDefBy(it) }
        ?: throw IllegalStateException(
            "Pdb profile screen (row builder instantiated by " +
                "${ProfileChatAnchors.PROFILE_HOST_ACTIVITY}) matched ${builders.size} classes " +
                "($builders) — RE-AUDIT the profile host chain",
        )
}

/** The `View$OnClickListener` class the menu host is handed. */
private fun BytecodePatchContext.clickCapture(
    onClick: MutableMethod,
    showCall: Int,
): MutableClass {
    val instrs = onClick.instructionsOrNull
        ?: throw IllegalStateException("profile screen onClick has no body")
    // Walk back from the host call to the nearest `new-instance` — that is the
    // listener capture the host receives.
    for (i in showCall - 1 downTo 0) {
        val ins = instrs[i]
        if (ins.opcode != Opcode.NEW_INSTANCE) continue
        val type = ((ins as ReferenceInstruction).reference as TypeReference).type
        val isCapture = instrs.any { other ->
            val ref = (other as? ReferenceInstruction)?.reference
            ref is MethodReference && ref.definingClass == type && ref.name == "<init>" &&
                ref.parameterTypes == CAPTURE_CTOR_PARAMS
        }
        if (isCapture) return mutableClassDefBy(type)
    }
    throw IllegalStateException(
        "Pdb profile menu listener capture (new-instance … " +
            "${ProfileChatAnchors.CLICK_CAPTURE_CTOR}) not found before the menu host call — " +
            "RE-AUDIT the menu host wiring",
    )
}

/** The capture's `I` field — the shared switch's case-index selector. */
private fun caseField(capture: MutableClass): String {
    val fields = capture.fields.filter { it.type == INT }
    return fields.singleOrNull()?.name ?: throw IllegalStateException(
        "Pdb profile menu listener ${capture.type} has ${fields.size} int fields " +
            "(${fields.map { it.name }}) — RE-AUDIT the capture shape",
    )
}

/** The int the capture is constructed with — the shared switch's case index. */
private fun captureCaseIndex(onClick: MutableMethod, captureType: String): Int {
    val instrs = onClick.instructionsOrNull
        ?: throw IllegalStateException("profile screen onClick has no body")
    for (i in instrs.indices) {
        val ref = (instrs[i] as? ReferenceInstruction)?.reference
        if (ref !is MethodReference || ref.definingClass != captureType ||
            ref.name != "<init>" || ref.parameterTypes != CAPTURE_CTOR_PARAMS
        ) continue
        val argReg = (instrs[i] as? FiveRegisterInstruction)?.registerD ?: continue
        for (j in i - 1 downTo 0) {
            val ins = instrs[j]
            if (ins !is OneRegisterInstruction || ins.registerA != argReg) continue
            if (ins is BuilderInstruction11n) return ins.narrowLiteral.toInt()
        }
    }
    throw IllegalStateException(
        "Pdb profile menu capture index not found — RE-AUDIT the menu host wiring",
    )
}

/**
 * The capture object field that holds the screen — read straight off the
 * `check-cast` the dispatcher itself performs.
 */
private fun screenCaptureField(
    dispatch: MutableMethod,
    captureType: String,
    screenType: String,
): String {
    val instrs = dispatch.instructionsOrNull
        ?: throw IllegalStateException("profile menu dispatch has no body")
    for (i in instrs.indices) {
        val cast = instrs[i]
        if (cast.opcode != Opcode.CHECK_CAST) continue
        if (((cast as ReferenceInstruction).reference as? TypeReference)?.type != screenType) continue
        val reg = (cast as OneRegisterInstruction).registerA
        // Walk back to the `iget-object` that filled the register off the capture.
        for (j in i - 1 downTo 0) {
            val ins = instrs[j]
            if (ins !is OneRegisterInstruction || ins.registerA != reg) continue
            if (ins.opcode != Opcode.IGET_OBJECT) continue
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
            if (ref.definingClass == captureType && ref.type == OBJECT) return ref.name
        }
    }
    throw IllegalStateException(
        "Pdb profile menu capture field for $screenType not found — " +
            "RE-AUDIT: the dispatcher may no longer cast the capture",
    )
}

/**
 * The screen instance field holding the profile id — the only `String` field of
 * the screen the dispatcher reads.
 */
private fun profileIdField(dispatch: MutableMethod, screenType: String): String {
    val names = linkedSetOf<String>()
    dispatch.implementation?.instructions?.forEach { ins ->
        if (ins.opcode != Opcode.IGET_OBJECT) return@forEach
        val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@forEach
        if (ref.definingClass == screenType && ref.type == STRING) names += ref.name
    }
    return names.singleOrNull() ?: throw IllegalStateException(
        "Pdb profile id field matched ${names.size} candidates ($names) on $screenType — " +
            "RE-AUDIT: pass the profile id some other way",
    )
}

private val MutableMethod.instructionsOrNull: List<Instruction>?
    get() = implementation?.instructions?.toList()

private fun MutableClass.onClickOrNull(): MutableMethod? =
    methods.firstOrNull { it.name == "onClick" && it.parameterTypes == listOf(VIEW) }