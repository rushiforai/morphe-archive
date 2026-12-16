package app.blurp76.patches.discogs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MODEL = "Lcom/discogs/app/database/realm/objects/profile/collection/CollectionInstance;"
private const val REALM_INTERFACE = "Lio/realm/e2;"
private const val PROXY = "Lio/realm/d2;"
private const val BUILDER = "Lio/realm/internal/objectstore/OsObjectBuilder;"
private const val GET_ID = "realmGet\$instance_id"
private const val SET_ID = "realmSet\$instance_id"

private object ModelFingerprint : Fingerprint(definingClass = MODEL, name = "getInstance_id", returnType = "I")
private object InterfaceFingerprint : Fingerprint(definingClass = REALM_INTERFACE, name = GET_ID, returnType = "I")
private object ProxyFingerprint : Fingerprint(definingClass = PROXY, name = GET_ID, returnType = "I")
private object BuilderFingerprint : Fingerprint(
    definingClass = BUILDER, name = "M", parameters = listOf("J", "Ljava/lang/Integer;"), returnType = "V",
)

private fun MutableClass.method(name: String, parameters: List<String>, returnType: String): MutableMethod =
    methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == returnType
    } ?: throw PatchException("Expected $type->$name(${parameters.joinToString("")})$returnType")

private fun MutableClass.redeclare(
    old: MutableMethod,
    parameters: List<String>,
    returnType: String,
    registerCount: Int? = null,
    body: String? = null,
): MutableMethod {
    val original = old.implementation
    val implementation = when {
        original == null -> null
        body != null -> ImmutableMethodImplementation(registerCount!!, emptyList(), emptyList(), emptyList())
        else -> ImmutableMethodImplementation(
            registerCount ?: original.registerCount, original.instructions, original.tryBlocks,
            if (parameters == old.parameterTypes.map(CharSequence::toString)) original.debugItems else emptyList(),
        )
    }
    val params: Iterable<MethodParameter> = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val replacement = MutableMethod(
        ImmutableMethod(type, old.name, params, returnType, old.accessFlags, old.annotations, old.hiddenApiRestrictions, implementation),
    )
    if (!methods.remove(old) || !methods.add(replacement)) throw PatchException("Could not replace $type->${old.name}")
    if (body != null) replacement.addInstructions(0, body)
    return replacement
}

private fun MutableMethod.instructions() = implementation?.instructions
    ?: throw PatchException("Missing implementation: $definingClass->$name")

private fun MutableMethod.call(owner: String, name: String, parameters: List<String>, result: String): Int {
    val matches = instructions().indices.filter { i ->
        val ref = (instructions()[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == owner && ref.name == name &&
            ref.parameterTypes.map(CharSequence::toString) == parameters && ref.returnType == result
    }
    return matches.singleOrNull() ?: throw PatchException("Expected one $owner->$name in $definingClass->$name")
}

private fun MutableMethod.expect(index: Int, opcode: Opcode, a: Int? = null, b: Int? = null) {
    val instruction = instructions().getOrNull(index) ?: throw PatchException("Missing instruction in $definingClass->$name")
    if (instruction.opcode != opcode ||
        (a != null && (instruction as? OneRegisterInstruction)?.registerA != a) ||
        (b != null && (instruction as? TwoRegisterInstruction)?.registerB != b)
    ) throw PatchException("Unexpected instruction at $definingClass->$name[$index]")
}

private fun MutableMethod.expectInvoke(index: Int, opcode: Opcode, vararg registers: Int) {
    val instruction = instructions().getOrNull(index) as? FiveRegisterInstruction
        ?: throw PatchException("Missing invoke in $definingClass->$name")
    val actual = listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG)
    if (instruction.opcode != opcode || instruction.registerCount != registers.size ||
        actual.take(registers.size) != registers.toList()
    ) throw PatchException("Unexpected invoke registers at $definingClass->$name[$index]")
}

private fun MutableMethod.expectCall(index: Int, owner: String, name: String, parameters: List<String>, result: String) {
    val ref = (instructions().getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
    if (ref == null || ref.definingClass != owner || ref.name != name ||
        ref.parameterTypes.map(CharSequence::toString) != parameters || ref.returnType != result
    ) throw PatchException("Unexpected method reference at $definingClass->${this.name}[$index]")
}

private fun MutableMethod.builderCopy(getterRegister: Int, builderRegister: Int, columnRegister: Int, wideRegister: Int) {
    val i = call(REALM_INTERFACE, GET_ID, emptyList(), "I")
    expect(i + 1, Opcode.MOVE_RESULT, getterRegister)
    expectCall(i + 2, "Ljava/lang/Integer;", "valueOf", listOf("I"), "Ljava/lang/Integer;")
    expectCall(i + 4, BUILDER, "M", listOf("J", "Ljava/lang/Integer;"), "V")
    expectInvoke(i + 2, Opcode.INVOKE_STATIC, getterRegister)
    expect(i + 3, Opcode.MOVE_RESULT_OBJECT, getterRegister)
    expectInvoke(i + 4, Opcode.INVOKE_VIRTUAL, builderRegister, columnRegister, columnRegister + 1, getterRegister)
    val receiver = if (name == "c") "p2" else "p3"
    replaceInstruction(i, "invoke-interface/range {$receiver .. $receiver}, $REALM_INTERFACE->$GET_ID()J")
    replaceInstruction(i + 1, "move-result-wide v$wideRegister")
    replaceInstruction(i + 2, "nop")
    replaceInstruction(i + 3, "nop")
    replaceInstruction(i + 4, "invoke-virtual {v$builderRegister, v$columnRegister, v${columnRegister + 1}, v$wideRegister, v${wideRegister + 1}}, $BUILDER->addCollectionInstanceId(JJ)V")
}

internal val collectionRealmPatch = patch {
    compatibleWith(discogsCompatibility)

    execute {
        val model = ModelFingerprint.classDef
        val realmInterface = InterfaceFingerprint.classDef
        val proxy = ProxyFingerprint.classDef
        val builder = BuilderFingerprint.classDef

        val field = model.fields.singleOrNull { it.name == "instance_id" && it.type == "I" }
            ?: throw PatchException("Missing CollectionInstance.instance_id:I")
        val modelGetter = model.method(GET_ID, emptyList(), "I")
        val modelSetter = model.method(SET_ID, listOf("I"), "V")
        val publicGetter = model.method("getInstance_id", emptyList(), "I")
        val interfaceGetter = realmInterface.method(GET_ID, emptyList(), "I")
        val interfaceSetter = realmInterface.method(SET_ID, listOf("I"), "V")
        val proxyGetter = proxy.method(GET_ID, emptyList(), "I")
        val proxySetter = proxy.method(SET_ID, listOf("I"), "V")

        modelGetter.expect(0, Opcode.IGET, 0, 1)
        modelGetter.expect(1, Opcode.RETURN, 0)
        modelSetter.expect(0, Opcode.IPUT, 1, 0)
        modelSetter.expect(1, Opcode.RETURN_VOID)
        listOf(modelGetter, modelSetter).forEach {
            val ref = (it.instructions()[0] as? ReferenceInstruction)?.reference as? FieldReference
            if (ref?.definingClass != MODEL || ref.name != "instance_id" || ref.type != "I") {
                throw PatchException("Unexpected CollectionInstance field access in ${it.name}")
            }
        }
        publicGetter.expectInvoke(0, Opcode.INVOKE_VIRTUAL, 1)
        publicGetter.expectCall(0, MODEL, GET_ID, emptyList(), "I")
        publicGetter.expect(1, Opcode.MOVE_RESULT, 0)
        publicGetter.expect(2, Opcode.RETURN, 0)
        if (modelGetter.instructions().size != 2 || modelSetter.instructions().size != 2 ||
            publicGetter.instructions().size != 3 || proxySetter.implementation?.registerCount != 3
        ) throw PatchException("Unexpected Realm ID accessor implementation")

        if (builder.fields.none { it.name == "builderPtr" && it.type == "J" } ||
            builder.methods.none {
                it.name == "nativeAddInteger" && it.parameterTypes.map(CharSequence::toString) == listOf("J", "J", "J") &&
                    it.returnType == "V" && it.accessFlags and 0x108 == 0x108
            }
        ) throw PatchException("Missing Realm native integer builder")
        if (builder.methods.any { it.name == "addCollectionInstanceId" }) throw PatchException("Realm builder helper already exists")
        val params: Iterable<MethodParameter> = listOf("J", "J").map { ImmutableMethodParameter(it, emptySet(), null) }
        val helper = MutableMethod(ImmutableMethod(
            BUILDER, "addCollectionInstanceId", params, "V", 1, emptySet(), emptySet(),
            ImmutableMethodImplementation(11, emptyList(), emptyList(), emptyList()),
        ))
        if (!builder.methods.add(helper)) throw PatchException("Could not add Realm builder helper")
        helper.addInstructions(0,
            """
            iget-wide v0, p0, $BUILDER->builderPtr:J
            move-wide/from16 v2, p1
            move-wide/from16 v4, p3
            invoke-static/range {v0 .. v5}, $BUILDER->nativeAddInteger(JJJ)V
            return-void
            """,
        )

        val copy = proxy.methods.singleOrNull { it.name == "c" } ?: throw PatchException("Missing Realm copy")
        val update = proxy.methods.singleOrNull { it.name == "u" } ?: throw PatchException("Missing Realm update")
        copy.builderCopy(1, 2, 3, 10)
        update.builderCopy(3, 9, 1, 3)

        val find = proxy.methods.singleOrNull { it.name == "h" } ?: throw PatchException("Missing Realm copyOrUpdate")
        var i = find.call(REALM_INTERFACE, GET_ID, emptyList(), "I")
        find.expect(i + 1, Opcode.MOVE_RESULT, 5)
        find.expect(i + 2, Opcode.INT_TO_LONG, 5, 5)
        find.replaceInstruction(i, "invoke-interface {p2}, $REALM_INTERFACE->$GET_ID()J")
        find.replaceInstruction(i + 1, "move-result-wide v5")
        find.replaceInstruction(i + 2, "nop")

        val detached = proxy.methods.singleOrNull { it.name == "k" } ?: throw PatchException("Missing Realm detached copy")
        i = detached.call(REALM_INTERFACE, GET_ID, emptyList(), "I")
        detached.expect(i + 1, Opcode.MOVE_RESULT, 2)
        if (detached.call(REALM_INTERFACE, SET_ID, listOf("I"), "V") != i + 2) throw PatchException("Missing detached ID setter")
        detached.expectInvoke(i + 2, Opcode.INVOKE_INTERFACE, 1, 2)
        detached.replaceInstruction(i, "invoke-interface {p0}, $REALM_INTERFACE->$GET_ID()J")
        detached.replaceInstruction(i + 1, "move-result-wide v2")
        detached.replaceInstruction(i + 2, "invoke-interface {v1, v2, v3}, $REALM_INTERFACE->$SET_ID(J)V")

        val json = proxy.methods.singleOrNull { it.name == "o" } ?: throw PatchException("Missing Realm JSON creation")
        val jsonKeyCalls = json.instructions().indices.filter { index ->
            val insn = json.instructions()[index] as? FiveRegisterInstruction
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn?.opcode == Opcode.INVOKE_VIRTUAL && insn.registerCount == 2 &&
                insn.registerC == 7 && insn.registerD == 10 &&
                ref?.definingClass == "Lorg/json/JSONObject;" && ref.name == "getInt" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && ref.returnType == "I"
        }
        i = jsonKeyCalls.singleOrNull() ?: throw PatchException("Missing Realm JSON primary key read")
        json.expectInvoke(i, Opcode.INVOKE_VIRTUAL, 7, 10)
        json.expect(i + 1, Opcode.MOVE_RESULT, 1)
        json.expectInvoke(i + 2, Opcode.INVOKE_STATIC, 1)
        json.expect(i + 3, Opcode.MOVE_RESULT_OBJECT, 1)
        val box = (json.instructions()[i + 2] as? ReferenceInstruction)?.reference as? MethodReference
        if (box?.definingClass != "Ljava/lang/Integer;" || box.name != "valueOf") throw PatchException("Unexpected JSON primary key boxing")
        json.replaceInstruction(i, "invoke-virtual {v7, v10}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J")
        // v2 contains a JSON field name needed after this branch.
        json.replaceInstruction(i + 1, "move-result-wide v13")
        json.replaceInstruction(i + 2, "invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;")

        val text = proxy.method("toString", emptyList(), "Ljava/lang/String;")
        i = text.call(PROXY, GET_ID, emptyList(), "I")
        text.expect(i + 1, Opcode.MOVE_RESULT, 1)
        text.expectInvoke(i + 2, Opcode.INVOKE_VIRTUAL, 0, 1)
        val append = (text.instructions()[i + 2] as? ReferenceInstruction)?.reference as? MethodReference
        if (append?.name != "append" || append.parameterTypes.map(CharSequence::toString) != listOf("I")) throw PatchException("Unexpected proxy ID formatting")
        text.replaceInstruction(i, "invoke-virtual {p0}, $PROXY->$GET_ID()J")
        text.replaceInstruction(i + 1, "move-result-wide v1")
        text.replaceInstruction(i + 2, "invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;")

        i = proxyGetter.call("Lio/realm/internal/q;", "N", listOf("J"), "J")
        proxyGetter.expect(i + 1, Opcode.MOVE_RESULT_WIDE, 0)
        proxyGetter.expect(i + 2, Opcode.LONG_TO_INT, 1, 0)
        proxyGetter.expect(i + 3, Opcode.RETURN, 1)
        proxyGetter.replaceInstruction(i + 2, "nop")
        proxyGetter.replaceInstruction(i + 3, "return-wide v0")

        field.type = "J"
        model.redeclare(modelGetter, emptyList(), "J", 3, "iget-wide v0, p0, $MODEL->instance_id:J\nreturn-wide v0")
        model.redeclare(modelSetter, listOf("J"), "V", 3, "iput-wide p1, p0, $MODEL->instance_id:J\nreturn-void")
        model.redeclare(publicGetter, emptyList(), "J", 3, "invoke-virtual {p0}, $MODEL->$GET_ID()J\nmove-result-wide v0\nreturn-wide v0")
        realmInterface.redeclare(interfaceGetter, emptyList(), "J")
        realmInterface.redeclare(interfaceSetter, listOf("J"), "V")
        proxy.redeclare(proxyGetter, emptyList(), "J")
        proxy.redeclare(proxySetter, listOf("J"), "V", proxySetter.implementation!!.registerCount + 1)
    }
}
