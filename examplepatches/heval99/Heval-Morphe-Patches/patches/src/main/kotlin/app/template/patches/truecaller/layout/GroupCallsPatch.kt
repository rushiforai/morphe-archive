package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val GROUP_CALLS_PERSON = "truecaller.group_calls_person"
internal const val GROUP_CALLS_PERSON_DAY = "truecaller.group_calls_person_day"
internal const val GROUP_CALLS_NONE = "truecaller.group_calls_none"
internal const val GROUP_CALLS_HELPER = "morpheGroupCalls"

/** Log text of the method that loads the new call log, a loaded call, and a row with the calls joined in it. */
internal const val MERGED_INTO = "Merged into "
internal const val CALL_TO_STRING = "RawCallHistoryEntity(id="
internal const val MERGED_ROW_TO_STRING = "MergedCallHistoryEntity(primaryEntry="

private const val OBJECT = "Ljava/lang/Object;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val HASH_SET = "Ljava/util/HashSet;"
private const val ITERATOR = "Ljava/util/Iterator;"

/** The experiment the app picks the grouping with (the class name is kept). */
private const val VARIANT = "Lcom/truecaller/abtest/confidence/Variant;"

private fun choice(id: String, name: String, description: String) = HevalFeature(
    id = id,
    name = name,
    description = description,
    category = TruecallerControlsCategory.CALL_LOG,
    default = false,
    restartRequired = true,
    choice = "Group calls",
)

/** One choice in Patch settings; "Normal" leaves the grouping to the app. */
internal val GROUP_CALLS_FEATURES: List<HevalFeature> = listOf(
    choice(GROUP_CALLS_PERSON, "Group calls per person", "One row per person in the new call log, with all their calls."),
    choice(GROUP_CALLS_PERSON_DAY, "Group calls per person and day", "Joins calls in a row with the same person, one day at a time."),
    choice(GROUP_CALLS_NONE, "Don't group calls", "Every call gets its own row in the new call log."),
)

// The new call log loads its calls and hands them to a grouper: one that joins all calls of a person, or one that joins
// neighbouring calls of the same person, direction and day. An experiment picks between the two when the call log is first
// used, and "Group calls" in the app's own settings is hidden with the new call log. The first two choices pick the grouper
// at that same place. "No grouping" replaces the one call to the grouper: each call becomes a row with the method the day
// grouper itself starts a row with, so it looks exactly like a stock row that holds one call.
@Suppress("unused")
val groupCallsPatch = bytecodePatch(
    name = "Group calls",
    description = "Lets you choose how the new call log groups calls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)

    dependsOn(truecallerControls.patch)

    execute {
        // 1. A loaded call and a row, by what they print, and the one place that asks the grouper.
        val (call, callToString) = printing(CALL_TO_STRING)
        val (row, _) = printing(MERGED_ROW_TO_STRING)
        val loaders = methodsWhere { method -> method.code().any { it.string() == MERGED_INTO } }
        val loader = mutable(loaders.singleOrNull() ?: throw PatchException("Expected one call log loader, found ${loaders.names()}"))
        val label = "${loader.definingClass}->${loader.name}"
        val asks = loader.instructions.withIndex().filter { (_, instruction) -> instruction.asksGrouper() }.map { it.index }
        val ask = asks.singleOrNull() ?: throw PatchException("$label asks a grouper ${asks.size} times, expected once")
        val invoke = loader.instructions.elementAt(ask)
        val group = (invoke as ReferenceInstruction).reference as MethodReference
        if (invoke !is FiveRegisterInstruction) throw PatchException("$label: the grouper call is ${invoke.opcode}, expected invoke-interface")
        val grouper = group.definingClass

        // 2. The factory ends with "if-..; return one grouper; return the other". The day grouper is the one with the
        // static (call) -> row method.
        val factories = methodsWhere { it.returnType == grouper && it.parameterTypes.isEmpty() && it.implementation != null }
        val factory = mutable(factories.singleOrNull() ?: throw PatchException("Expected one $grouper factory, found ${factories.names()}"))
        val where = "${factory.definingClass}->${factory.name}"
        val code = factory.instructions.toList()
        val branch = code.lastIndex - 2
        if (branch < 0 || code.none { it.opcode == Opcode.CHECK_CAST && it.type() == VARIANT }) throw PatchException("$where reads no experiment")
        val test = code[branch]
        val returns = listOf(code.lastIndex - 1, code.lastIndex)
        if (test.opcode !in IF_TESTS || returns.any { code[it].opcode != Opcode.RETURN_OBJECT } ||
            (test as BuilderOffsetInstruction).target.location.index != code.lastIndex
        ) {
            throw PatchException("$where does not end with one test and two returns")
        }
        factory.requireNoBranchTargetAt(branch, "Group calls")
        val converters = returns.map { index ->
            val register = (code[index] as OneRegisterInstruction).registerA
            val created = code.subList(0, branch).lastOrNull { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register }
            val type = created?.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.type()
                ?: throw PatchException("$where returns something else than a new grouper (${created?.opcode})")
            classDefBy(type).methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == row && it.parameterTypes.map(CharSequence::toString) == listOf(call)
            }
        }
        val day = converters.indexOfFirst { it.size == 1 }
        if (day < 0 || converters[1 - day].isNotEmpty()) throw PatchException("$where: the day grouper is not clear (${converters.map { it.names() }})")
        val toRow = converters[day].single()
        if (!AccessFlags.PUBLIC.isSet(toRow.accessFlags)) throw PatchException("${toRow.definingClass}->${toRow.name} is not public")

        // 3. The helper, asked instead of the grouper with the same three arguments. The same call is never added
        // twice, because the list needs a different id for each row.
        val id = toStringFields(callToString, call).singleOrNull { (name, field) -> name == "id" && field.type == "J" }?.second
            ?: throw PatchException("$call prints no single long id")
        val owner = mutableClassDefBy(loader.definingClass)
        if (owner.methods.any { it.name == GROUP_CALLS_HELPER }) throw PatchException("${owner.type} already has $GROUP_CALLS_HELPER")
        val parameters = listOf(grouper) + group.parameterTypes.map(CharSequence::toString)
        val helper = ImmutableMethod(
            owner.type,
            GROUP_CALLS_HELPER,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            OBJECT,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(9), // v0..v5, then p0..p2
        ).toMutable().apply {
            addInstructionsWithLabelsChecked(
                0,
                """
                    const-string v0, "$GROUP_CALLS_NONE"
                    invoke-static { v0 }, $HEVAL_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :single
                    invoke-interface { p0, p1, p2 }, $grouper->${group.name}(${parameters.drop(1).joinToString("")})$OBJECT
                    move-result-object v0
                    return-object v0
                    :single
                    new-instance v0, $ARRAY_LIST
                    invoke-direct { v0 }, $ARRAY_LIST-><init>()V
                    new-instance v1, $HASH_SET
                    invoke-direct { v1 }, $HASH_SET-><init>()V
                    invoke-virtual { p1 }, $ARRAY_LIST->iterator()$ITERATOR
                    move-result-object v2
                    :next
                    invoke-interface { v2 }, $ITERATOR->hasNext()Z
                    move-result v3
                    if-eqz v3, :done
                    invoke-interface { v2 }, $ITERATOR->next()$OBJECT
                    move-result-object v3
                    check-cast v3, $call
                    iget-wide v4, v3, $call->${id.name}:J
                    invoke-static { v4, v5 }, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                    move-result-object v4
                    invoke-virtual { v1, v4 }, $HASH_SET->add($OBJECT)Z
                    move-result v4
                    if-eqz v4, :next
                    invoke-static { v3 }, ${toRow.definingClass}->${toRow.name}($call)$row
                    move-result-object v3
                    invoke-virtual { v0, v3 }, $ARRAY_LIST->add($OBJECT)Z
                    goto :next
                    :done
                    return-object v0
                """,
            )
        }
        owner.methods.add(helper)
        loader.replaceInstruction(
            ask,
            "invoke-static { v${invoke.registerC}, v${invoke.registerD}, v${invoke.registerE} }, " +
                "${owner.type}->$GROUP_CALLS_HELPER(${parameters.joinToString("")})$OBJECT",
        )

        // 4. Before the factory's own test: a choice returns its grouper. Only returns follow, so any register the test
        // and the returns do not read is free.
        val used = returns.map { (code[it] as OneRegisterInstruction).registerA } +
            listOfNotNull((test as OneRegisterInstruction).registerA, (test as? TwoRegisterInstruction)?.registerB)
        val free = (0 until minOf(factory.implementation!!.registerCount, 16)).firstOrNull { it !in used }
            ?: throw PatchException("$where has no free register")
        factory.addInstructionsWithLabelsChecked(
            branch,
            """
                const-string v$free, "$GROUP_CALLS_PERSON"
                invoke-static { v$free }, $HEVAL_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
                move-result v$free
                if-nez v$free, :heval_person
                const-string v$free, "$GROUP_CALLS_PERSON_DAY"
                invoke-static { v$free }, $HEVAL_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
                move-result v$free
                if-nez v$free, :heval_day
            """,
            ExternalLabel("heval_person", factory.getInstruction(returns[1 - day])),
            ExternalLabel("heval_day", factory.getInstruction(returns[day])),
        )

        GROUP_CALLS_FEATURES.forEach { truecallerControls.register(it) }
    }
}

private val IF_TESTS = setOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_EQZ, Opcode.IF_NEZ)

/** The one class whose toString() prints [prefix] first, and that toString(). */
private fun BytecodePatchContext.printing(prefix: String): Pair<String, Method> {
    val found = methodsWhere { method ->
        method.name == "toString" && method.parameterTypes.isEmpty() && method.code().any { it.string()?.startsWith(prefix) == true }
    }
    val method = found.singleOrNull() ?: throw PatchException("Expected one class printing \"$prefix\", found ${found.names()}")
    return method.definingClass to method
}

private fun BytecodePatchContext.methodsWhere(predicate: (Method) -> Boolean): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { classDef -> found += classDef.methods.filter(predicate) }
    return found
}

private fun BytecodePatchContext.mutable(method: Method): MutableMethod = mutableClassDefBy(method.definingClass).methods.single {
    it.name == method.name && it.returnType == method.returnType &&
        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
}

private fun List<Method>.names() = map { "${it.definingClass}->${it.name}" }

private fun Method.code(): Iterable<Instruction> = implementation?.instructions ?: emptyList()

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.type() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** `invoke-interface grouper.group(ArrayList, Continuation)Object`. */
private fun Instruction.asksGrouper(): Boolean {
    if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_INTERFACE_RANGE) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.returnType == OBJECT && call.parameterTypes.size == 2 && call.parameterTypes[0].toString() == ARRAY_LIST
}
