package app.blurp76.patches.discogs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ACTION_REALM_MODEL = "Lcom/discogs/app/database/realm/objects/profile/collection/CollectionInstance;"
private const val ACTION_RELEASE = "Lcom/discogs/app/objects/account/collection/Release;"
private const val ACTION_INSTANCE = "Lcom/discogs/app/objects/Instance;"
private const val ACTION_FRAGMENT = "Lcom/discogs/app/fragments/profile/collection/CollectionFragment;"
private const val ACTION_ITEMS = "Lcom/discogs/app/fragments/profile/collection/CollectionItemsFragment;"
private const val ACTION_DELETE = "Lcom/discogs/app/tasks/profile/CollectionDeleteTask;"
private const val ACTION_MOVE = "Lcom/discogs/app/tasks/profile/CollectionMoveTask;"
private const val ACTION_DELETE_LISTENER = "Lcom/discogs/app/tasks/profile/CollectionDeleteTask\$CollectionDeleteListener;"
private const val ACTION_MOVE_LISTENER = "Lcom/discogs/app/tasks/profile/CollectionMoveTask\$CollectionMoveListener;"
private const val ACTION_DIALOG = "Lcom/discogs/app/fragments/profile/collection/CollectionFragment\$16\$1;"
private const val ACTION_LONG = "Ljava/lang/Long;"
private const val ACTION_INT = "Ljava/lang/Integer;"
private const val ACTION_STRING = "Ljava/lang/String;"
private const val ACTION_QUERY = "Lio/realm/RealmQuery;"

private fun MutableClass.actionMethod(name: String, parameters: List<String>, result: String): MutableMethod =
    methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result
    } ?: throw PatchException("Expected $type->$name(${parameters.joinToString("")})$result")

private fun MutableMethod.actionInstructions() = implementation?.instructions
    ?: throw PatchException("Missing implementation of $definingClass->$name")

private fun MutableClass.actionRedeclare(
    old: MutableMethod,
    parameters: List<String>,
    result: String = old.returnType,
    registers: Int? = null,
    body: String? = null,
): MutableMethod {
    val original = old.implementation
    val implementation = when {
        original == null -> null
        body != null -> ImmutableMethodImplementation(registers!!, emptyList(), emptyList(), emptyList())
        else -> ImmutableMethodImplementation(
            registers ?: original.registerCount, original.instructions, original.tryBlocks, emptyList(),
        )
    }
    val params: Iterable<MethodParameter> = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val replacement = MutableMethod(
        ImmutableMethod(type, old.name, params, result, old.accessFlags, old.annotations, old.hiddenApiRestrictions, implementation),
    )
    if (!methods.remove(old) || !methods.add(replacement)) {
        throw PatchException("Could not redeclare $type->${old.name}")
    }
    if (body != null) replacement.addInstructions(0, body)
    return replacement
}

private fun MutableClass.actionAdd(
    name: String, parameters: List<String>, result: String, flags: Int, registers: Int, body: String,
) {
    if (methods.any {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result
    }) throw PatchException("Helper already exists: $type->$name")
    val params: Iterable<MethodParameter> = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val method = MutableMethod(
        ImmutableMethod(
            type, name, params, result, flags, emptySet(), emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    )
    if (!methods.add(method)) throw PatchException("Could not add $type->$name")
    method.addInstructions(0, body)
}

private fun MutableMethod.actionRef(index: Int): MethodReference? =
    (actionInstructions().getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.actionIs(owner: String, method: String, params: List<String>, result: String) =
    definingClass == owner && name == method && parameterTypes.map(CharSequence::toString) == params && returnType == result

private fun MutableMethod.actionCalls(owner: String, method: String, params: List<String>, result: String): List<Int> =
    actionInstructions().indices.filter { actionRef(it)?.actionIs(owner, method, params, result) == true }

private fun MutableMethod.actionInvoke(index: Int, opcode: Opcode, count: Int): FiveRegisterInstruction {
    val insn = actionInstructions().getOrNull(index) as? FiveRegisterInstruction
        ?: throw PatchException("Expected invoke at $definingClass->$name[$index]")
    if (insn.opcode != opcode || insn.registerCount != count) {
        throw PatchException("Unexpected invoke at $definingClass->$name[$index]")
    }
    return insn
}

private fun MutableMethod.actionRegister(index: Int, opcode: Opcode): Int {
    val insn = actionInstructions().getOrNull(index) as? OneRegisterInstruction
        ?: throw PatchException("Expected register at $definingClass->$name[$index]")
    if (insn.opcode != opcode) throw PatchException("Unexpected opcode at $definingClass->$name[$index]")
    return insn.registerA
}

private fun MutableClass.actionHelpers() {
    actionAdd("patchInstanceIdString", emptyList(), ACTION_STRING, 1, 3,
        """
        invoke-virtual {p0}, $type->getInstance_id()J
        move-result-wide v0
        invoke-static {v0, v1}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v0
        return-object v0
        """)
    actionAdd("patchInstanceIdBoxed", emptyList(), ACTION_LONG, 1, 3,
        """
        invoke-virtual {p0}, $type->getInstance_id()J
        move-result-wide v0
        invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v0
        return-object v0
        """)
}

private fun MutableMethod.actionGetterUses(owner: String, expected: Int, dialogCapture: Boolean = false) {
    val calls = actionCalls(owner, "getInstance_id", emptyList(), "I")
    if (calls.size != expected) throw PatchException("Unexpected ID getter count in $definingClass->$name")
    for (i in calls) {
        val receiver = actionInvoke(i, Opcode.INVOKE_VIRTUAL, 1).registerC
        val result = actionRegister(i + 1, Opcode.MOVE_RESULT)
        val next = actionRef(i + 2)
        val kind = when {
            next?.actionIs("Ljava/lang/StringBuilder;", "append", listOf("I"), "Ljava/lang/StringBuilder;") == true -> "append"
            next?.actionIs("Ljava/lang/String;", "valueOf", listOf("I"), ACTION_STRING) == true -> "string"
            next?.actionIs("Ljava/lang/Integer;", "valueOf", listOf("I"), ACTION_INT) == true -> "boxed"
            dialogCapture && calls.size == 1 && result == 7 &&
                actionInstructions().getOrNull(i + 2)?.opcode == Opcode.IGET_OBJECT -> "capture"
            else -> throw PatchException("Unexpected ID consumer at $definingClass->$name[$i]")
        }
        val helper = if (kind == "boxed" || kind == "capture") "patchInstanceIdBoxed()$ACTION_LONG" else "patchInstanceIdString()$ACTION_STRING"
        replaceInstruction(i, "invoke-virtual {v$receiver}, $owner->$helper")
        replaceInstruction(i + 1, "move-result-object v$result")
        when (kind) {
            "append" -> {
                val invoke = actionInvoke(i + 2, Opcode.INVOKE_VIRTUAL, 2)
                if (invoke.registerD != result) throw PatchException("Unexpected append register")
                replaceInstruction(i + 2, "invoke-virtual {v${invoke.registerC}, v$result}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;")
            }
            "string" -> {
                val invoke = actionInvoke(i + 2, Opcode.INVOKE_STATIC, 1)
                if (invoke.registerC != result) throw PatchException("Unexpected valueOf register")
                replaceInstruction(i + 2, "invoke-static {v$result}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;")
            }
            "boxed" -> {
                val invoke = actionInvoke(i + 2, Opcode.INVOKE_STATIC, 1)
                if (invoke.registerC != result || actionRegister(i + 3, Opcode.MOVE_RESULT_OBJECT) != result) {
                    throw PatchException("Unexpected boxing registers")
                }
                replaceInstruction(i + 2, "nop")
                replaceInstruction(i + 3, "nop")
            }
        }
    }
}

private fun MutableMethod.actionFieldRefs(owner: String, fieldName: String, expected: Int) {
    val indices = actionInstructions().indices.filter { i ->
        val ref = (actionInstructions()[i] as? ReferenceInstruction)?.reference as? FieldReference
        ref?.definingClass == owner && ref.name == fieldName && ref.type == ACTION_INT
    }
    if (indices.size != expected) throw PatchException("Unexpected field reference count: $owner->$fieldName in $name")
    for (i in indices) {
        val insn = actionInstructions()[i] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected field instruction")
        val opcode = when (insn.opcode) {
            Opcode.IGET_OBJECT -> "iget-object"
            Opcode.IPUT_OBJECT -> "iput-object"
            else -> throw PatchException("Unexpected boxed field access")
        }
        replaceInstruction(i, "$opcode v${insn.registerA}, v${insn.registerB}, $owner->$fieldName:$ACTION_LONG")
    }
}

private fun MutableMethod.actionChangeCall(
    oldOwner: String, oldName: String, oldParams: List<String>, oldResult: String,
    newParams: List<String>, expected: Int,
) {
    val indices = actionCalls(oldOwner, oldName, oldParams, oldResult)
    if (indices.size != expected) throw PatchException("Unexpected call count: $oldOwner->$oldName in $definingClass->$name")
    for (i in indices) {
        val insn = actionInstructions()[i] as? FiveRegisterInstruction
            ?: throw PatchException("Unsupported call format at $definingClass->$name[$i]")
        val op = when (insn.opcode) {
            Opcode.INVOKE_DIRECT -> "invoke-direct"
            Opcode.INVOKE_INTERFACE -> "invoke-interface"
            else -> throw PatchException("Unexpected invocation at $definingClass->$name[$i]")
        }
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount).joinToString(", ") { "v$it" }
        replaceInstruction(i, "$op {$regs}, $oldOwner->$oldName(${newParams.joinToString("")})$oldResult")
    }
}

private fun MutableMethod.actionQuery(expected: Int) {
    val indices = actionCalls(ACTION_QUERY, "m", listOf(ACTION_STRING, ACTION_INT), ACTION_QUERY)
    if (indices.size != expected) throw PatchException("Unexpected query count in $definingClass->$name")
    for (i in indices) {
        val keys = (maxOf(0, i - 6) until i).count { j ->
            val insn = actionInstructions()[j]
            val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "instance_id"
        }
        if (keys != 1) throw PatchException("Missing instance_id query key in $definingClass->$name")
        val invoke = actionInvoke(i, Opcode.INVOKE_VIRTUAL, 3)
        replaceInstruction(i, "invoke-static {v${invoke.registerC}, v${invoke.registerD}, v${invoke.registerE}}, $ACTION_RELEASE->patchInstanceIdQuery($ACTION_QUERY$ACTION_STRING$ACTION_LONG)$ACTION_QUERY")
    }
}

internal val collectionActionsPatch = patch {
    execute {
        val release = mutableClassDefBy(ACTION_RELEASE)
        val instance = mutableClassDefBy(ACTION_INSTANCE)
        val realm = mutableClassDefBy(ACTION_REALM_MODEL)
        val fragment = mutableClassDefBy(ACTION_FRAGMENT)
        val items = mutableClassDefBy(ACTION_ITEMS)
        val delete = mutableClassDefBy(ACTION_DELETE)
        val move = mutableClassDefBy(ACTION_MOVE)
        val deleteListener = mutableClassDefBy(ACTION_DELETE_LISTENER)
        val moveListener = mutableClassDefBy(ACTION_MOVE_LISTENER)
        val dialog = mutableClassDefBy(ACTION_DIALOG)

        for (model in listOf(release, instance)) {
            val field = model.fields.singleOrNull { it.name == "instance_id" && it.type == "I" }
                ?: throw PatchException("Missing ${model.type}->instance_id:I")
            val getter = model.actionMethod("getInstance_id", emptyList(), "I")
            if (getter.actionInstructions().map { it.opcode } != listOf(Opcode.IGET, Opcode.RETURN)) {
                throw PatchException("Unexpected model getter in ${model.type}")
            }
            val getField = getter.actionInstructions()[0] as? TwoRegisterInstruction
                ?: throw PatchException("Unexpected model getter registers")
            val getRef = (getField as? ReferenceInstruction)?.reference as? FieldReference
            if (getter.implementation!!.registerCount != 2 || getField.registerA != 0 || getField.registerB != 1 ||
                getter.actionRegister(1, Opcode.RETURN) != 0 || getRef?.definingClass != model.type ||
                getRef.name != "instance_id" || getRef.type != "I"
            ) throw PatchException("Unexpected model getter field in ${model.type}")
            field.type = "J"
            model.actionRedeclare(getter, emptyList(), "J", 3, "iget-wide v0, p0, ${model.type}->instance_id:J\nreturn-wide v0")
        }
        val setter = release.actionMethod("setInstance_id", listOf("I"), "V")
        if (setter.actionInstructions().map { it.opcode } != listOf(Opcode.IPUT, Opcode.RETURN_VOID)) {
            throw PatchException("Unexpected release setter")
        }
        val setField = setter.actionInstructions()[0] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected release setter registers")
        val setRef = (setField as? ReferenceInstruction)?.reference as? FieldReference
        if (setter.implementation!!.registerCount != 2 || setField.registerA != 1 || setField.registerB != 0 ||
            setRef?.definingClass != ACTION_RELEASE || setRef.name != "instance_id" || setRef.type != "I"
        ) throw PatchException("Unexpected release setter field")
        release.actionRedeclare(setter, listOf("J"), "V", 3, "iput-wide p1, p0, $ACTION_RELEASE->instance_id:J\nreturn-void")
        val constructor = instance.actionMethod("<init>", listOf("I", ACTION_STRING), "V")
        if (constructor.actionInstructions().map { it.opcode } != listOf(Opcode.INVOKE_DIRECT, Opcode.IPUT, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID)) {
            throw PatchException("Unexpected Instance constructor")
        }
        val idWrite = constructor.actionInstructions()[1] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected Instance ID write")
        val idWriteRef = (idWrite as? ReferenceInstruction)?.reference as? FieldReference
        val urlWrite = constructor.actionInstructions()[2] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected Instance URL write")
        val urlWriteRef = (urlWrite as? ReferenceInstruction)?.reference as? FieldReference
        if (constructor.implementation!!.registerCount != 3 || idWrite.registerA != 1 || idWrite.registerB != 0 ||
            idWriteRef?.definingClass != ACTION_INSTANCE || idWriteRef.name != "instance_id" || idWriteRef.type != "I" ||
            urlWrite.registerA != 2 || urlWrite.registerB != 0 || urlWriteRef?.definingClass != ACTION_INSTANCE ||
            urlWriteRef.name != "resource_url" || urlWriteRef.type != ACTION_STRING
        ) throw PatchException("Unexpected Instance constructor fields")
        instance.actionRedeclare(constructor, listOf("I", ACTION_STRING), "V", 5,
            "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nint-to-long v0, p1\niput-wide v0, p0, $ACTION_INSTANCE->instance_id:J\niput-object p2, p0, $ACTION_INSTANCE->resource_url:$ACTION_STRING\nreturn-void")
        instance.actionAdd("<init>", listOf("J", ACTION_STRING), "V", 0x10001, 4,
            "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\niput-wide p1, p0, $ACTION_INSTANCE->instance_id:J\niput-object p3, p0, $ACTION_INSTANCE->resource_url:$ACTION_STRING\nreturn-void")
        release.actionHelpers()
        realm.actionHelpers()
        release.actionAdd("patchInstanceIdQuery", listOf(ACTION_QUERY, ACTION_STRING, ACTION_LONG), ACTION_QUERY, 9, 5,
            """
            invoke-static {p2}, Lio/realm/q0;->j(Ljava/lang/Long;)Lio/realm/q0;
            move-result-object v0
            sget-object v1, Lio/realm/f;->a:Lio/realm/f;
            invoke-virtual {p0, p1, v0, v1}, Lio/realm/RealmQuery;->l(Ljava/lang/String;Lio/realm/q0;Lio/realm/f;)Lio/realm/RealmQuery;
            move-result-object v0
            return-object v0
            """)

        val deleteParams = listOf(ACTION_DELETE_LISTENER, "Landroid/content/Context;", ACTION_INT)
        val moveParams = listOf(ACTION_MOVE_LISTENER, "Landroid/content/Context;", ACTION_STRING, ACTION_INT)
        val deleteLong = deleteParams.dropLast(1) + ACTION_LONG
        val moveLong = moveParams.dropLast(1) + ACTION_LONG
        for ((task, params, newParams) in listOf(Triple(delete, deleteParams, deleteLong), Triple(move, moveParams, moveLong))) {
            val field = task.fields.singleOrNull { it.name == "instanceId" && it.type == ACTION_INT }
                ?: throw PatchException("Missing ${task.type}->instanceId")
            val ctor = task.actionMethod("<init>", params, "V")
            val done = task.actionMethod("onPostExecute", listOf("Ljava/lang/Boolean;"), "V")
            ctor.actionFieldRefs(task.type, "instanceId", 1)
            done.actionFieldRefs(task.type, "instanceId", 1)
            field.type = ACTION_LONG
            task.actionRedeclare(ctor, newParams)
        }
        val delCallback = listOf("Z", ACTION_INT)
        val delCallbackLong = listOf("Z", ACTION_LONG)
        val moveCallback = listOf(ACTION_INT, ACTION_INT)
        val moveCallbackLong = listOf(ACTION_LONG, ACTION_INT)
        delete.actionMethod("onPostExecute", listOf("Ljava/lang/Boolean;"), "V")
            .actionChangeCall(ACTION_DELETE_LISTENER, "collectionDeleteComplete", delCallback, "V", delCallbackLong, 1)
        move.actionMethod("onPostExecute", listOf("Ljava/lang/Boolean;"), "V")
            .actionChangeCall(ACTION_MOVE_LISTENER, "collectionMoveComplete", moveCallback, "V", moveCallbackLong, 1)
        deleteListener.actionRedeclare(deleteListener.actionMethod("collectionDeleteComplete", delCallback, "V"), delCallbackLong)
        moveListener.actionRedeclare(moveListener.actionMethod("collectionMoveComplete", moveCallback, "V"), moveCallbackLong)

        for (host in listOf(fragment, items)) {
            val del = host.actionMethod("collectionDeleteComplete", delCallback, "V")
            del.actionQuery(1)
            host.actionRedeclare(del, delCallbackLong)
            val moved = host.actionMethod("collectionMoveComplete", moveCallback, "V")
            moved.actionQuery(1)
            host.actionRedeclare(moved, moveCallbackLong)
        }

        val adapter = mutableClassDefBy("Lcom/discogs/app/adapters/CollectionRecyclerViewAdapter;")
            .actionMethod("getItemId", listOf("I"), "J")
        val idCall = adapter.actionCalls(ACTION_REALM_MODEL, "getInstance_id", emptyList(), "I").singleOrNull()
            ?: throw PatchException("Missing stable ID getter")
        val conversion = adapter.actionInstructions().getOrNull(idCall + 2) as? TwoRegisterInstruction
        if (adapter.actionInvoke(idCall, Opcode.INVOKE_VIRTUAL, 1).registerC != 0 ||
            adapter.actionRegister(idCall + 1, Opcode.MOVE_RESULT) != 3 ||
            adapter.implementation!!.registerCount != 4 || conversion?.opcode != Opcode.INT_TO_LONG ||
            conversion.registerA != 0 || conversion.registerB != 3 ||
            adapter.actionRegister(idCall + 3, Opcode.RETURN_WIDE) != 0
        ) throw PatchException("Unexpected stable ID register layout")
        adapter.replaceInstruction(idCall, "invoke-virtual {v0}, $ACTION_REALM_MODEL->getInstance_id()J")
        adapter.replaceInstruction(idCall + 1, "move-result-wide v0")
        adapter.replaceInstruction(idCall + 2, "nop")

        fragment.actionMethod("openRandom", emptyList(), "V").actionGetterUses(ACTION_REALM_MODEL, 1)
        val deleteDialog = mutableClassDefBy("Lcom/discogs/app/fragments/profile/collection/CollectionFragment\$15;")
            .actionMethod("onClick", listOf("Landroid/view/View;"), "V")
        deleteDialog.actionGetterUses(ACTION_REALM_MODEL, 2)
        deleteDialog.actionChangeCall(ACTION_DELETE, "<init>", deleteParams, "V", deleteLong, 1)
        val collectionClick = mutableClassDefBy("Lcom/discogs/app/fragments/profile/collection/CollectionFragment\$16;")
            .actionMethod("onClick", listOf("Landroid/view/View;"), "V")
        collectionClick.actionGetterUses(ACTION_REALM_MODEL, 1, true)
        val itemDelete = mutableClassDefBy("Lcom/discogs/app/fragments/profile/collection/CollectionItemsFragment\$4;")
            .actionMethod("onClick", listOf("Landroid/view/View;"), "V")
        itemDelete.actionGetterUses(ACTION_RELEASE, 2)
        itemDelete.actionChangeCall(ACTION_DELETE, "<init>", deleteParams, "V", deleteLong, 1)
        mutableClassDefBy("Lcom/discogs/app/fragments/profile/collection/CollectionItemsFragment\$6;")
            .actionMethod("onSelection", listOf("Lcom/afollestad/materialdialogs/f;", "Landroid/view/View;", "I", "Ljava/lang/CharSequence;"), "V")
            .actionGetterUses(ACTION_RELEASE, 2)
        items.actionMethod("updateNote", listOf(ACTION_RELEASE, "Lcom/discogs/app/database/realm/objects/profile/collection/Field;", ACTION_STRING), "V")
            .actionGetterUses(ACTION_RELEASE, 2)
        val fieldComplete = items.actionMethod("fieldComplete", listOf(ACTION_REALM_MODEL), "V")
        fieldComplete.actionGetterUses(ACTION_REALM_MODEL, 1)
        fieldComplete.actionQuery(1)
        val moveItem = items.actionMethod("moveToFolder", listOf(ACTION_RELEASE, "I"), "V")
        moveItem.actionGetterUses(ACTION_RELEASE, 3)
        moveItem.actionChangeCall(ACTION_MOVE, "<init>", moveParams, "V", moveLong, 1)

        // The list fragment's original callback treats the arguments in reverse order.
        val fragmentMove = fragment.actionMethod("collectionMoveComplete", moveCallbackLong, "V")
        val queryIndex = fragmentMove.actionCalls(ACTION_RELEASE, "patchInstanceIdQuery", listOf(ACTION_QUERY, ACTION_STRING, ACTION_LONG), ACTION_QUERY).singleOrNull()
            ?: throw PatchException("Missing collection move query")
        val queryInvoke = fragmentMove.actionInvoke(queryIndex, Opcode.INVOKE_STATIC, 3)
        val p1 = fragmentMove.implementation!!.registerCount - 2
        val p2 = p1 + 1
        if (queryInvoke.registerE != p2 ||
            fragmentMove.actionRegister(queryIndex + 1, Opcode.MOVE_RESULT_OBJECT) != p2 ||
            fragmentMove.actionRef(queryIndex + 2)?.actionIs(ACTION_QUERY, "q", emptyList(), "Ljava/lang/Object;") != true ||
            fragmentMove.actionInvoke(queryIndex + 2, Opcode.INVOKE_VIRTUAL, 1).registerC != p2 ||
            fragmentMove.actionRegister(queryIndex + 3, Opcode.MOVE_RESULT_OBJECT) != p2 ||
            fragmentMove.actionRegister(queryIndex + 4, Opcode.CHECK_CAST) != p2 ||
            fragmentMove.actionInvoke(queryIndex + 5, Opcode.INVOKE_VIRTUAL, 1).registerC != p1 ||
            fragmentMove.actionRef(queryIndex + 5)?.actionIs(ACTION_INT, "intValue", emptyList(), "I") != true ||
            fragmentMove.actionRegister(queryIndex + 6, Opcode.MOVE_RESULT) != p1 ||
            fragmentMove.actionRef(queryIndex + 7)?.actionIs(ACTION_REALM_MODEL, "setFolder_id", listOf("I"), "V") != true ||
            fragmentMove.actionInvoke(queryIndex + 7, Opcode.INVOKE_VIRTUAL, 2).let { it.registerC != p2 || it.registerD != p1 }
        ) throw PatchException("Unexpected collection move callback register layout")
        fragmentMove.replaceInstruction(queryIndex, "invoke-static {v${queryInvoke.registerC}, v${queryInvoke.registerD}, v$p1}, $ACTION_RELEASE->patchInstanceIdQuery($ACTION_QUERY$ACTION_STRING$ACTION_LONG)$ACTION_QUERY")
        fragmentMove.replaceInstruction(queryIndex + 1, "move-result-object v$p1")
        fragmentMove.replaceInstruction(queryIndex + 2, "invoke-virtual {v$p1}, $ACTION_QUERY->q()Ljava/lang/Object;")
        fragmentMove.replaceInstruction(queryIndex + 3, "move-result-object v$p1")
        fragmentMove.replaceInstruction(queryIndex + 4, "check-cast v$p1, $ACTION_REALM_MODEL")
        fragmentMove.replaceInstruction(queryIndex + 5, "invoke-virtual {v$p2}, Ljava/lang/Integer;->intValue()I")
        fragmentMove.replaceInstruction(queryIndex + 6, "move-result v$p2")
        fragmentMove.replaceInstruction(queryIndex + 7, "invoke-virtual {v$p1, v$p2}, $ACTION_REALM_MODEL->setFolder_id(I)V")

        val dialogField = dialog.fields.singleOrNull { it.name == "val\$instanceId" && it.type == "I" }
            ?: throw PatchException("Missing dialog instance ID")
        val dialogParams = listOf("Lcom/discogs/app/fragments/profile/collection/CollectionFragment\$16;", "I", "I", "I", "[Ljava/lang/Integer;", "[Ljava/lang/String;")
        val dialogLong = dialogParams.toMutableList().apply { this[3] = ACTION_LONG }
        val dialogCtor = dialog.actionMethod("<init>", dialogParams, "V")
        val fieldIndex = dialogCtor.actionInstructions().indices.singleOrNull { i ->
            val ref = (dialogCtor.actionInstructions()[i] as? ReferenceInstruction)?.reference as? FieldReference
            ref?.definingClass == ACTION_DIALOG && ref.name == "val\$instanceId" && ref.type == "I"
        } ?: throw PatchException("Missing dialog constructor ID write")
        val write = dialogCtor.actionInstructions()[fieldIndex] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected dialog constructor")
        if (write.opcode != Opcode.IPUT || dialogCtor.implementation!!.registerCount != 7 ||
            write.registerA != 4 || write.registerB != 0
        ) throw PatchException("Unexpected dialog ID write")
        dialogCtor.replaceInstruction(fieldIndex, "iput-object v${write.registerA}, v${write.registerB}, $ACTION_DIALOG->val\$instanceId:$ACTION_LONG")
        dialogField.type = ACTION_LONG
        dialog.actionRedeclare(dialogCtor, dialogLong)

        val dialogCall = collectionClick.actionCalls(ACTION_DIALOG, "<init>", dialogParams, "V").singleOrNull()
            ?: throw PatchException("Missing dialog constructor call")
        val range = collectionClick.actionInstructions()[dialogCall] as? RegisterRangeInstruction
            ?: throw PatchException("Unexpected dialog constructor invoke")
        if (range.opcode != Opcode.INVOKE_DIRECT_RANGE || range.startRegister != 3 || range.registerCount != 7) {
            throw PatchException("Unexpected dialog constructor registers")
        }
        collectionClick.replaceInstruction(dialogCall, "invoke-direct/range {v3 .. v9}, $ACTION_DIALOG-><init>(${dialogLong.joinToString("")})V")

        val selection = dialog.actionMethod("onSelection", listOf("Lcom/afollestad/materialdialogs/f;", "Landroid/view/View;", "I", "Ljava/lang/CharSequence;"), "V")
        val reads = selection.actionInstructions().indices.filter { i ->
            val ref = (selection.actionInstructions()[i] as? ReferenceInstruction)?.reference as? FieldReference
            ref?.definingClass == ACTION_DIALOG && ref.name == "val\$instanceId" && ref.type == "I"
        }
        if (reads.size != 2) throw PatchException("Unexpected dialog ID reads")
        for (i in reads) {
            val read = selection.actionInstructions()[i] as? TwoRegisterInstruction
                ?: throw PatchException("Unexpected dialog ID read")
            if (read.opcode != Opcode.IGET) throw PatchException("Unexpected dialog ID opcode")
            val ref = selection.actionRef(i + 1) ?: throw PatchException("Missing dialog ID formatter")
            val invoke = selection.actionInstructions()[i + 1] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected dialog ID formatter")
            val newCall = when {
                ref.actionIs("Ljava/lang/StringBuilder;", "append", listOf("I"), "Ljava/lang/StringBuilder;") &&
                    invoke.opcode == Opcode.INVOKE_VIRTUAL && invoke.registerCount == 2 && invoke.registerD == read.registerA ->
                    "invoke-virtual {v${invoke.registerC}, v${invoke.registerD}}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;"
                ref.actionIs("Ljava/lang/String;", "valueOf", listOf("I"), ACTION_STRING) &&
                    invoke.opcode == Opcode.INVOKE_STATIC && invoke.registerCount == 1 && invoke.registerC == read.registerA ->
                    "invoke-static {v${invoke.registerC}}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;"
                else -> throw PatchException("Unexpected dialog formatter")
            }
            selection.replaceInstruction(i, "iget-object v${read.registerA}, v${read.registerB}, $ACTION_DIALOG->val\$instanceId:$ACTION_LONG")
            selection.replaceInstruction(i + 1, newCall)
        }
        val moveCtorCall = selection.actionCalls(ACTION_MOVE, "<init>", moveParams, "V").singleOrNull()
            ?: throw PatchException("Missing dialog move task")
        val args = selection.actionInvoke(moveCtorCall, Opcode.INVOKE_DIRECT, 5)
        val previous = selection.actionInstructions().getOrNull(moveCtorCall - 1) as? ThreeRegisterInstruction
        val selectionP3 = selection.implementation!!.registerCount - 2
        if (previous?.opcode != Opcode.AGET_OBJECT || previous.registerA != 2 || previous.registerB != 2 ||
            previous.registerC != selectionP3 || args.registerG != 2
        ) throw PatchException("Unexpected dialog move arguments")
        selection.replaceInstruction(moveCtorCall - 1, "iget-object v2, p0, $ACTION_DIALOG->val\$instanceId:$ACTION_LONG")
        selection.actionChangeCall(ACTION_MOVE, "<init>", moveParams, "V", moveLong, 1)
    }
}
