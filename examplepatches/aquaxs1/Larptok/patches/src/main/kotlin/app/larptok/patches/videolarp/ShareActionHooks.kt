/*
 * The share sheet button is built the way Hushfeed builds its owned share actions
 * (https://github.com/SysAdminDoc/hushfeed, GPLv3): TikTok's native Report action is the carrier,
 * and its key, label, icon and click ask the extension first. Rewritten for Larptok so it works
 * next to the reference patches, which hook the same Report methods for their own buttons.
 */
package app.larptok.patches.videolarp

import app.larptok.patches.shared.extendsClass
import app.larptok.patches.shared.guardAtEntry
import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.larptok.patches.shared.locals
import app.larptok.patches.shared.requireLocals
import app.larptok.patches.shared.writes
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SHARE_ACTION = "Lapp/larptok/extension/videolarp/LarpShareAction;"
private const val BLOCK = "Video Larp (share button)"
private const val BASE_PACKAGE = "Lcom/ss/android/ugc/aweme/share/base/model/BaseSharePackage;"
private const val CONTEXT = "Landroid/content/Context;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val IMAGE = "Landroid/widget/ImageView;"
private const val TEXT = "Landroid/widget/TextView;"
private val CLICK_PARAMETERS = listOf(CONTEXT, BASE_PACKAGE)

/** The share model builder's actions row on TikTok 47.x (the reference names it the same). */
private const val BUILDER_ACTIONS = "LJFF"
/** How far after the builder's row is read its store into the snapshot may come. */
private const val STORE_REACH = 8

private fun Method.parameterList() = parameterTypes.map(CharSequence::toString)

/** Report's constructor: the post, a helper, two log strings, the activity and a fragment. */
private fun Method.isReportActionConstructor(): Boolean {
    val parameters = parameterList()
    return name == "<init>" && returnType == "V" && parameters.size == 6 &&
        parameters[0] == AWEME && parameters[1].startsWith("L") &&
        parameters.drop(2) == listOf(STRING, STRING, ACTIVITY, "Landroidx/fragment/app/Fragment;")
}

/**
 * A no-argument instance method whose last two instructions return a constant string. Only the
 * end is checked, because the reference patches may already have put their own guard in front.
 */
private fun Method.returnsConstant(value: String): Boolean {
    if (parameterTypes.isNotEmpty() || returnType != STRING || AccessFlags.STATIC.isSet(accessFlags)) return false
    val code = implementation?.instructions?.toList() ?: return false
    if (code.size < 2) return false
    val load = code[code.size - 2]
    val ret = code[code.size - 1]
    return load.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
        load.getReference<StringReference>()?.string == value && ret.opcode == Opcode.RETURN_OBJECT &&
        (load as OneRegisterInstruction).registerA == (ret as OneRegisterInstruction).registerA
}

private fun ClassDef.reportKey(): Method = methods.single { it.name == "key" && it.returnsConstant("report") }

/** The helper Report's label binder calls with the action and the TextView. */
private fun ClassDef.reportLabelHelper(): MethodReference {
    val binder = methods.single { it.returnType == "V" && it.parameterList() == listOf(TEXT) }
    return binder.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString).let { parameters ->
            parameters.size == 2 && parameters[0] in interfaces && parameters[1] == TEXT
        }
    }
}

/** The interface getter whose String the helper hands straight to TextView.setText, as Report implements it. */
private fun ClassDef.reportLabel(helper: Method): Method {
    val code = helper.implementation!!.instructions.toList()
    val getter = code.indices.mapNotNull { index ->
        if (index < 2 || code[index].opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        val setter = code[index].getReference<MethodReference>() ?: return@mapNotNull null
        val target = code[index] as? FiveRegisterInstruction ?: return@mapNotNull null
        if (setter.definingClass != TEXT || setter.name != "setText" ||
            setter.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/CharSequence;")) return@mapNotNull null
        val result = code[index - 1] as? OneRegisterInstruction ?: return@mapNotNull null
        if (code[index - 1].opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != target.registerD ||
            code[index - 2].opcode != Opcode.INVOKE_INTERFACE) return@mapNotNull null
        code[index - 2].getReference<MethodReference>()?.takeIf {
            it.definingClass in interfaces && it.returnType == STRING && it.parameterTypes.isEmpty()
        }
    }.distinctBy { it.toString() }.single()
    return methods.single { it.name == getter.name && it.returnsConstant("") }
}

/** Report's own click: it calls another (Context, BaseSharePackage) method of its class. */
private fun ClassDef.reportClick(): Method = methods.single { method ->
    AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.returnType == "V" && method.parameterList() == CLICK_PARAMETERS &&
        method.implementation?.instructions?.any { instruction ->
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) false
            else instruction.getReference<MethodReference>()?.let { called ->
                called.definingClass == type && called.returnType == "V" &&
                    called.parameterTypes.map(CharSequence::toString) == CLICK_PARAMETERS && called.name != method.name
            } == true
        } == true
}

private fun ClassDef.isNativeReportAction(): Boolean {
    if (!AccessFlags.PUBLIC.isSet(accessFlags) || AccessFlags.INTERFACE.isSet(accessFlags) ||
        AccessFlags.ABSTRACT.isSet(accessFlags)) return false
    if (methods.count { it.isReportActionConstructor() && AccessFlags.PUBLIC.isSet(it.accessFlags) } != 1 ||
        methods.none { it.name == "key" && it.returnsConstant("report") } ||
        fields.none { it.type == AWEME && !AccessFlags.STATIC.isSet(it.accessFlags) }) return false
    return methods.any { it.returnsConstant("") } && runCatching { reportLabelHelper(); reportClick() }.isSuccess
}

internal object NativeReportActionFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef -> method.isReportActionConstructor() && classDef.isNativeReportAction() },
)

/** The share sheet snapshot: built from one builder, it holds the finished actions row. */
internal object ShareSnapshotFingerprint : Fingerprint(
    filters = listOf("click_to_respond_duration", "config_duration").map { string(it, StringComparisonType.CONTAINS) },
    custom = { method, _ -> method.name == "<init>" && method.parameterTypes.size == 1 },
)

private data class IconBind(val index: Int, val actionRegister: Int, val imageRegister: Int)

/** In a share action list binder: the single setImageDrawable that stores the action's icon. */
private fun BytecodePatchContext.iconBind(method: Method, action: ClassDef, isImageView: (String) -> Boolean): IconBind? {
    if (method.name != "onBindViewHolder" || method.returnType != "V" ||
        method.parameterList() != listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I")) return null
    val code = method.implementation?.instructions?.toList() ?: return null
    val stores = code.indices.filter { index ->
        val called = code[index].getReference<MethodReference>()
        code[index].opcode == Opcode.INVOKE_VIRTUAL && called != null && called.name == "setImageDrawable" &&
            called.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/drawable/Drawable;") &&
            isImageView(called.definingClass)
    }
    if (stores.size != 1) return null
    val index = stores.single()
    if (index < 2) return null
    val store = code[index] as? FiveRegisterInstruction ?: return null
    val image = code[index - 1] as? TwoRegisterInstruction ?: return null
    val field = code[index - 1].getReference<FieldReference>() ?: return null
    val callback = code[index - 2].getReference<MethodReference>() ?: return null
    val invocation = code[index - 2] as? FiveRegisterInstruction ?: return null
    if (code[index - 1].opcode != Opcode.IGET_OBJECT || !isImageView(field.type) || image.registerA != store.registerC ||
        code[index - 2].opcode != Opcode.INVOKE_INTERFACE || callback.definingClass !in action.interfaces ||
        callback.returnType != "V" || callback.parameterTypes.map(CharSequence::toString) != listOf(BASE_PACKAGE) ||
        invocation.registerC == store.registerC) return null
    return IconBind(index, invocation.registerC, store.registerC)
}

/**
 * Where a binder reads the action's key to look it up in its framed-icon list: `sget-object`
 * of a String[], then `key()`, then its move-result. Returns the move-result's index.
 */
private fun Method.frameKeyRead(action: ClassDef): Pair<Int, Pair<Int, Int>>? {
    val code = implementation?.instructions?.toList() ?: return null
    val reads = (0 until code.size - 2).mapNotNull { at ->
        if (code[at].opcode != Opcode.SGET_OBJECT || code[at].getReference<FieldReference>()?.type != "[$STRING") {
            return@mapNotNull null
        }
        val read = code[at + 1] as? FiveRegisterInstruction ?: return@mapNotNull null
        val key = code[at + 1].getReference<MethodReference>()
        if (code[at + 1].opcode != Opcode.INVOKE_INTERFACE || key?.name != "key" || key.returnType != STRING ||
            key.parameterTypes.isNotEmpty() || key.definingClass !in action.interfaces) return@mapNotNull null
        val result = code[at + 2].takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
            ?: return@mapNotNull null
        if (read.registerC == result.registerA || read.registerC > 15 || result.registerA > 15) return@mapNotNull null
        (at + 2) to (read.registerC to result.registerA)
    }
    return reads.singleOrNull()
}

/** The snapshot field holding its BaseSharePackage, and the one its finished actions row is stored in. */
private fun Method.snapshotFields(snapshot: ClassDef): Pair<String, String> {
    val builder = parameterTypes.singleOrNull()?.toString()
        ?: throw PatchException("$BLOCK: the share sheet snapshot no longer takes one builder")
    val sharePackage = snapshot.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == BASE_PACKAGE }
        .singleOrNull() ?: throw PatchException("$BLOCK: the snapshot's BaseSharePackage field is not unique")
    val code = implementation?.instructions?.toList() ?: throw PatchException("$BLOCK: the snapshot has no code")
    val stores = mutableSetOf<String>()
    code.forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@forEachIndexed
        val read = (instruction as ReferenceInstruction).reference as? FieldReference ?: return@forEachIndexed
        if (read.definingClass != builder || read.name != BUILDER_ACTIONS || read.type != LIST) return@forEachIndexed
        val register = (instruction as TwoRegisterInstruction).registerA
        val window = code.subList(index + 1, minOf(code.size, index + 1 + STORE_REACH))
        val reach = window.indices.takeWhile { at ->
            val next = window[at]
            next !is OffsetInstruction && next.opcode.canContinue() && (!next.writes(register) ||
                next.opcode == Opcode.CHECK_CAST ||
                next.opcode == Opcode.MOVE_RESULT_OBJECT && at > 0 && window[at - 1].passes(register))
        }.map { window[it] }
        val store = reach.firstOrNull { next ->
            next.opcode == Opcode.IPUT_OBJECT && (next as TwoRegisterInstruction).registerA == register &&
                ((next as ReferenceInstruction).reference as? FieldReference)
                    ?.let { it.definingClass == definingClass && it.type == LIST } == true
        } ?: return@forEachIndexed
        stores += ((store as ReferenceInstruction).reference as FieldReference).name
    }
    val actions = stores.singleOrNull()
        ?: throw PatchException("$BLOCK: the snapshot stores its builder's actions in ${stores.size} fields $stores")
    return sharePackage.name to actions
}

private fun Instruction.passes(register: Int): Boolean {
    if ((this as? ReferenceInstruction)?.reference !is MethodReference) return false
    return when (this) {
        is RegisterRangeInstruction -> register in startRegister until startRegister + registerCount
        is FiveRegisterInstruction -> register in listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> false
    }
}

internal fun BytecodePatchContext.hookShareAction() {
    val action = NativeReportActionFingerprint.classDef

    // Key, label and click: answered by the extension for the buttons it built.
    val helperReference = action.reportLabelHelper()
    val helper = classDefBy(helperReference.definingClass).methods.single {
        it.name == helperReference.name && it.returnType == helperReference.returnType &&
            it.parameterTypes.map(CharSequence::toString) == helperReference.parameterTypes.map(CharSequence::toString)
    }
    val mutableAction = mutableClassDefBy(action)
    val key = mutableAction.findMutableMethodOf(action.reportKey())
    val label = mutableAction.findMutableMethodOf(action.reportLabel(helper))
    val click = mutableAction.findMutableMethodOf(action.reportClick())
    listOf(key to "key", label to "label").forEach { (method, member) ->
        method.guardAtEntry(
            BLOCK,
            "invoke-static/range { p0 .. p0 }, $SHARE_ACTION->owns($OBJECT)Z",
            """
                invoke-static/range { p0 .. p0 }, $SHARE_ACTION->$member($OBJECT)$STRING
                move-result-object v0
                return-object v0
            """,
        )
    }
    click.guardAtEntry(
        BLOCK,
        "invoke-static/range { p0 .. p2 }, $SHARE_ACTION->click($OBJECT$CONTEXT$OBJECT)Z",
        "return-void",
    )

    // Icon: every binder that draws share actions gets our glyph after it stores TikTok's.
    val imageViews = mutableMapOf<String, Boolean>()
    val isImageView = { type: String -> imageViews.getOrPut(type) { extendsClass(type, IMAGE) } }
    val binders = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.name == "onBindViewHolder" && iconBind(method, action, isImageView) != null) {
                binders += classDef to method
            }
        }
    }
    if (binders.isEmpty()) throw PatchException("$BLOCK: found no share action icon binder")
    binders.forEach { (owner, original) ->
        val method = mutableClassDefBy(owner).findMutableMethodOf(original)
        val bind = iconBind(method, action, isImageView) ?: return@forEach
        val frame = method.frameKeyRead(action)
        method.addInstructions(
            bind.index + 1,
            "invoke-static { v${bind.actionRegister}, v${bind.imageRegister} }, $SHARE_ACTION->bindIcon($OBJECT$IMAGE)V",
        )
        // Our key is not on TikTok's framed-icon list; for that one test it reads as "report".
        if (frame != null && frame.first < bind.index) {
            val (actionRegister, keyRegister) = frame.second
            method.addInstructions(
                frame.first + 1,
                """
                    invoke-static { v$actionRegister, v$keyRegister }, $SHARE_ACTION->framedKey($OBJECT$STRING)$STRING
                    move-result-object v$keyRegister
                """,
            )
        }
    }

    // The constructor bridge: LarpShareAction.newAction(Activity, Object) builds a Report action.
    val constructor = action.methods.single { it.isReportActionConstructor() }
    val bridges = mutableClassDefBy(SHARE_ACTION)
    val original = bridges.methods.singleOrNull {
        it.name == "newAction" && it.parameterList() == listOf(ACTIVITY, OBJECT) && it.returnType == OBJECT
    } ?: throw PatchException("$BLOCK: LarpShareAction has no newAction(Activity, Object)")
    val bridge = ImmutableMethod(
        original.definingClass, original.name, original.parameters, original.returnType,
        original.accessFlags, original.annotations, original.hiddenApiRestrictions,
        MutableMethodImplementation(9),
    ).toMutable()
    bridge.addInstructions(
        0,
        """
            check-cast p1, $AWEME
            new-instance v0, ${action.type}
            move-object/from16 v1, p1
            const/4 v2, 0x0
            const-string v3, ""
            move-object v4, v3
            move-object/from16 v5, p0
            const/4 v6, 0x0
            invoke-direct/range { v0 .. v6 }, ${action.type}-><init>(${constructor.parameterTypes.joinToString("")})V
            return-object v0
        """,
    )
    bridges.methods.remove(original)
    bridges.methods.add(bridge)

    // The finished actions row of every share sheet passes through LarpShareAction.actions.
    val snapshot = ShareSnapshotFingerprint.method
    val (sharePackage, actions) = snapshot.snapshotFields(ShareSnapshotFingerprint.classDef)
    addToSnapshot(snapshot, sharePackage, actions)
}

private fun addToSnapshot(snapshot: MutableMethod, sharePackageField: String, actionsField: String) {
    val code = snapshot.implementation!!.instructions.toList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    if (returns.isEmpty()) throw PatchException("$BLOCK: the share sheet snapshot never returns")
    val self = if (snapshot.locals <= 15) "p0" else "v2"
    snapshot.requireLocals(BLOCK, if (self == "p0") 2 else 3)
    val copy = if (self == "p0") "" else "move-object/from16 v2, p0"
    val owner = snapshot.definingClass
    for (index in returns.asReversed()) {
        snapshot.addInstructionsAtControlFlowLabel(
            index,
            """
                $copy
                iget-object v0, $self, $owner->$sharePackageField:$BASE_PACKAGE
                iget-object v1, $self, $owner->$actionsField:$LIST
                invoke-static { v0, v1 }, $SHARE_ACTION->actions($OBJECT$LIST)$LIST
                move-result-object v1
                iput-object v1, $self, $owner->$actionsField:$LIST
            """,
        )
    }
}
