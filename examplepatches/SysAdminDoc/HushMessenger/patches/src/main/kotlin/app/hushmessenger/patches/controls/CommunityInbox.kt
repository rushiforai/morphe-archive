package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal const val COMMUNITY_INBOX = "community_inbox"
internal const val JOINED_COMMUNITY_ROW = "$HOST_SCREENS->isJoinedCommunityRow(Ljava/lang/Object;)Z"
internal const val MAIN_INBOX_SCOPE = "$HOST_SCREENS->isMainInboxScope(Ljava/lang/Object;Ljava/lang/Object;)Z"
internal const val COMMUNITY_LIST_COPY = "$IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST"
private const val SUMMARY = "Lcom/facebook/messaging/model/threads/ThreadSummary;"
private const val THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"

internal data class CommunityInboxContract(
    val render: Method,
    val capturedScope: String,
    val rowSummary: String,
    val joined: String,
    val requests: String,
    val identity: String,
    val capturedPrefix: String,
    val folderPath: List<String>,
    val folderGetter: String,
    val inbox: String,
)

private fun Method.communityCode() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.communityRef() = (this as? ReferenceInstruction)?.reference
private fun Instruction.communityArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.communityWrites(register: Int) = opcode.setsRegister() &&
    this is OneRegisterInstruction && (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))
private fun Instruction.communityReads(register: Int): Boolean {
    val name = opcode.toString()
    fun source(value: Int) = value == register || (("WIDE" in name || "LONG" in name || "DOUBLE" in name) && value + 1 == register)
    return when (this) {
        is FiveRegisterInstruction, is RegisterRangeInstruction -> communityArgs().any(::source)
        is ThreeRegisterInstruction -> source(registerB) || source(registerC) || (!opcode.setsRegister() && source(registerA))
        is TwoRegisterInstruction -> source(registerB) || ((!opcode.setsRegister() || "2ADDR" in name) && source(registerA))
        is OneRegisterInstruction -> (!opcode.setsRegister() || opcode == Opcode.CHECK_CAST) && source(registerA)
        else -> false
    }
}
private fun Method.communityString(value: String) = communityCode().any { (it.communityRef() as? StringReference)?.string == value }
private fun ClassDef.communityOriginal() = fields.singleOrNull { it.name == "__redex_internal_original_name" }
    ?.initialValue.let { (it as? StringEncodedValue)?.value }
private class CommunityChanged : RuntimeException()
private fun communityRequire(ok: Boolean) { if (!ok) throw CommunityChanged() }
private fun Instruction.communityRegister() = (this as? OneRegisterInstruction)?.registerA
private fun Instruction.communityLiteral(register: Int, value: Int) = opcode == Opcode.CONST_4 &&
    communityRegister() == register && (this as? NarrowLiteralInstruction)?.narrowLiteral == value
private fun <T> List<T>.communitySingle(): T { communityRequire(size == 1); return single() }
private fun communityEnums(cls: ClassDef): Map<String, FieldReference> {
    val result = linkedMapOf<String, FieldReference>()
    var label: String? = null
    for (i in cls.methods.filter { it.name == "<clinit>" }.communitySingle().communityCode()) {
        (i.communityRef() as? StringReference)?.let { label = it.string }
        if (i.opcode == Opcode.SPUT_OBJECT) (i.communityRef() as? FieldReference)?.let {
            if (it.type == cls.type && label != null) { result[label] = it; label = null }
        }
    }
    return result
}

/** An inlined null check's landing: a static call that makes the exception, its result, and the throw. */
private fun List<Instruction>.communityThrowingTail(at: Int) = at >= 0 && at + 2 < size && this[at].opcode == Opcode.INVOKE_STATIC &&
    this[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT && this[at + 2].opcode == Opcode.THROW &&
    this[at + 1].communityRegister() == this[at + 2].communityRegister()

/**
 * The folder switch that reads the lifecycle field inline and throws from a tail of three when it's null: 45 instructions, or
 * exactly the 41 of 591's armeabi-v7a builds (see [communityTrimmedSwitch]).
 */
private fun List<Instruction>.communityInlineLifecycleRead() = (size == 45 || communityTrimmedSwitch()) && this[0].opcode == Opcode.IGET_OBJECT && this[1].opcode == Opcode.IF_EQZ &&
    this[0].communityRegister() == 1 && this[1].communityRegister() == 1 && branchTarget(1) == size - 3 && communityThrowingTail(size - 3)

/**
 * 591's armeabi-v7a folder switch. Redex trimmed the config flag's constant and store and made the config's apply static, so the
 * arm64 builds' new config, constructor and call are one call here, four instructions fewer in all: the plugin
 * lifecycle read at 14 and the config made at 22 go to a void static helper at 30, and nothing stores a flag.
 */
private fun List<Instruction>.communityTrimmedSwitch(): Boolean {
    if (size != 41 || this[14].opcode != Opcode.IGET_OBJECT || this[22].opcode != Opcode.NEW_INSTANCE || this[30].opcode != Opcode.INVOKE_STATIC ||
        this[33].opcode != Opcode.RETURN_VOID || any { it.opcode == Opcode.IPUT_BOOLEAN }) return false
    val lifecycle = this[14].communityRef() as? FieldReference ?: return false
    val config = this[22].communityRef() as? TypeReference ?: return false
    val apply = this[30].communityRef() as? MethodReference ?: return false
    return apply.returnType == "V" && apply.parameterTypes.map(CharSequence::toString) == listOf(lifecycle.type, config.type) &&
        this[30].communityArgs() == listOf(this[14].communityRegister(), this[22].communityRegister())
}

/**
 * Family B's coordinator scope getter: its lifecycle field, a null test that throws, the lifecycle's config, and the
 * config's scope, with the result's own null test before the return. CompatReport's coordinatorScopeGetter matches the same shape.
 */
private fun Method.communityCoordinatorGetter(): Boolean {
    val c = communityCode()
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.isNotEmpty() || implementation == null || c.map { it.opcode } != listOf(
            Opcode.IGET_OBJECT, Opcode.IF_NEZ, Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
            Opcode.THROW, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_NEZ, Opcode.CONST_STRING,
            Opcode.INVOKE_STATIC, Opcode.GOTO, Opcode.RETURN_OBJECT)) return false
    val self = implementation!!.registerCount - 1
    val lifecycle = c[0].communityRef() as? FieldReference ?: return false
    val config = c[7].communityRef() as? FieldReference ?: return false
    val scope = c[8].communityRef() as? MethodReference ?: return false
    return lifecycle.definingClass == definingClass && config.definingClass == lifecycle.type && scope.definingClass == config.type &&
        scope.parameterTypes.isEmpty() && scope.returnType == returnType &&
        (c[0] as TwoRegisterInstruction).registerB == self && c[0].communityRegister() == c[1].communityRegister() &&
        (c[7] as TwoRegisterInstruction).registerB == c[0].communityRegister() && c[8].communityArgs() == listOf(c[7].communityRegister()) &&
        c[9].communityRegister() == c[10].communityRegister() && c[9].communityRegister() == c[14].communityRegister() &&
        c.branchTarget(1) == 7 && c.branchTarget(10) == 14
}

/**
 * Family B's joined predicate with the key test inlined: a null key, or a type that's neither of the two compared,
 * returns false; either type returns the subscribed flag. CompatReport's inlineJoinedShape matches the same shape.
 */
private fun Method.communityInlineJoined(): Boolean {
    val b = communityCode()
    if (implementation?.registerCount != 3 || implementation!!.tryBlocks.isNotEmpty() || !AccessFlags.STATIC.isSet(accessFlags) ||
        b.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_EQ,
            Opcode.SGET_OBJECT, Opcode.IF_NE, Opcode.CONST_4, Opcode.CONST_4, Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_EQZ,
            Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.GOTO)) return false
    val key = b[0].communityRef() as? FieldReference ?: return false
    val type = b[2].communityRef() as? FieldReference ?: return false
    val first = b[3].communityRef() as? FieldReference ?: return false
    val second = b[5].communityRef() as? FieldReference ?: return false
    val flag = b[10].communityRef() as? FieldReference ?: return false
    fun two(at: Int, a: Int, r: Int) = (b[at] as TwoRegisterInstruction).let { it.registerA == a && it.registerB == r }
    return key.definingClass == SUMMARY && key.type == THREAD_KEY && type.definingClass == THREAD_KEY &&
        listOf(first, second).all { it.definingClass == type.type && it.type == type.type } && flag.definingClass == SUMMARY && flag.type == "Z" &&
        two(0, 0, 2) && b[1].communityRegister() == 0 && b.branchTarget(1) == 14 && two(2, 1, 0) && b[3].communityRegister() == 0 &&
        two(4, 1, 0) && b.branchTarget(4) == 7 && b[5].communityRegister() == 0 && two(6, 1, 0) && b.branchTarget(6) == 14 &&
        b[7].communityLiteral(0, 1) && b[8].communityLiteral(1, 0) && b[9].communityRegister() == 0 && b.branchTarget(9) == 13 &&
        two(10, 0, 2) && b[11].communityRegister() == 0 && b.branchTarget(11) == 13 && b[12].communityLiteral(1, 1) &&
        b[13].communityRegister() == 1 && b[14].communityLiteral(0, 0) && b.branchTarget(15) == 8
}

/** A Main-only closure, the current native folder/filter, and the stock subscribed-channel predicate. */
internal fun findCommunityInbox(classes: Iterable<ClassDef>): CommunityInboxContract? {
    val all = classes.toList()
    val main = all.singleOrNull { it.communityOriginal() == "InboxFragment" } ?: return null
    val byType = classes.classesByType()
    fun publicStatic(field: FieldReference) {
        val cls = byType[field.definingClass] ?: throw CommunityChanged()
        val native = cls.fields.filter { it.name == field.name && it.type == field.type }.communitySingle()
        communityRequire(AccessFlags.PUBLIC.isSet(cls.accessFlags) && AccessFlags.PUBLIC.isSet(native.accessFlags) && AccessFlags.STATIC.isSet(native.accessFlags))
    }
    fun definition(ref: MethodReference): Method = communityDefinition(byType, ref)
    fun calls(m: Method) = communityCalls(m)
    try {
        val immutable = byType[IMMUTABLE_LIST] ?: throw CommunityChanged()
        val copy = immutable.methods.filter { it.hookId() == COMMUNITY_LIST_COPY }.communitySingle()
        communityRequire(AccessFlags.PUBLIC.isSet(immutable.accessFlags) && AccessFlags.PUBLIC.isSet(copy.accessFlags) && AccessFlags.STATIC.isSet(copy.accessFlags))
        val update = main.methods.filter { it.communityString("InboxFragment_updateSectionTree") }.communitySingle()
        val u = update.communityCode()
        communityRequire(update.returnType == "V" && update.parameterTypes.size == 4 && update.parameterTypes.first().toString() == main.type)
        val ctor = definition(calls(update).filter { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString).contains(IMMUTABLE_LIST) }.communitySingle())
        val ctorId = ctor.hookId()
        val closure = byType[ctor.definingClass] ?: throw CommunityChanged()
        val c = ctor.communityCode()
        // The closure takes an $onThreadInViewport Function1 before the trailing flag, which then needs a move/from16 to be stored.
        val params = ctor.parameterTypes.map(CharSequence::toString)
        communityRequire(params.size == 15 && params[11] == IMMUTABLE_LIST && params[13] == "Lkotlin/jvm/functions/Function1;" && params[14] == "Z" &&
            c.size == 19 && ctor.implementation!!.registerCount == 17 && ctor.implementation!!.tryBlocks.isEmpty())
        val captured = c[0].communityRef() as? FieldReference ?: throw CommunityChanged()
        // The session capture comes first, in slot 2, so the scope capture is in slot 5.
        communityRequire(c[2].opcode == Opcode.IPUT_OBJECT && (c[2].communityRef() as? FieldReference)?.let { it.name == "\$fbUserSession" && it.type == FB_USER_SESSION } == true &&
            (c[2] as? TwoRegisterInstruction)?.let { it.registerA == 2 && it.registerB == 1 } == true)
        val scopeAt = 5
        val scope = c[scopeAt].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(c[0].opcode == Opcode.IPUT_OBJECT && (c[0] as? TwoRegisterInstruction)?.let { it.registerA == 13 && it.registerB == 1 } == true &&
            captured.name == "\$inboxUnitItems" && captured.type == IMMUTABLE_LIST && c[scopeAt].opcode == Opcode.IPUT_OBJECT &&
            (c[scopeAt] as? TwoRegisterInstruction)?.let { it.registerA == 10 && it.registerB == 1 } == true && scope.name == "\$threadTypeFilter")
        val ctorCall = u.indices.filter { u[it].communityRef().toString() == ctorId }.communitySingle()
        val ctorArgs = u[ctorCall].communityArgs()
        communityRequire(ctorArgs.size == params.size + 1)
        fun previousWrite(register: Int) = (ctorCall - 1 downTo 0).firstOrNull { u[it].communityWrites(register) } ?: throw CommunityChanged()
        val listWrite = previousWrite(ctorArgs[12])
        val alias = u[listWrite] as? TwoRegisterInstruction ?: throw CommunityChanged()
        val source = u.getOrNull(listWrite - 1) as? TwoRegisterInstruction ?: throw CommunityChanged()
        val modelRows = u[listWrite - 1].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(u[listWrite].opcode == Opcode.MOVE_OBJECT_FROM16 && u[listWrite - 1].opcode == Opcode.IGET_OBJECT &&
            source.registerA == alias.registerB && modelRows.definingClass == update.parameterTypes[1].toString() && modelRows.type == IMMUTABLE_LIST)
        val scopeWrite = previousWrite(ctorArgs[9])
        communityRequire(u[scopeWrite].opcode == Opcode.MOVE_RESULT_OBJECT)
        val scopeGetter = definition(u[scopeWrite - 1].communityRef() as? MethodReference ?: throw CommunityChanged())
        // 348 calls the loader's 13-instruction getter, which walks the loader's coordinator and lifecycle to the config.
        // Family B reads the loader's coordinator in the render and calls the coordinator's own 15-instruction getter.
        val coordinatorRead = scopeGetter.communityCoordinatorGetter()
        communityRequire(scopeGetter.returnType == scope.type && (coordinatorRead || scopeGetter.communityCode().size == 13))
        val (mainLoader, getterPath) = communityLoaderPath(u, scopeWrite - 1, scopeGetter, coordinatorRead)
        val loaderType = mainLoader.type
        val configScopeGetter = definition(calls(scopeGetter).filter { it.returnType == scope.type }.communitySingle())
        val config = byType[configScopeGetter.definingClass] ?: throw CommunityChanged()
        val folderGetter = config.methods.filter { it.communityString("folderName") }.communitySingle()
        val folders = communityEnums(byType[folderGetter.returnType] ?: throw CommunityChanged())
        communityRequire(folderGetter.communityCode().any { it.opcode == Opcode.SGET_OBJECT && it.communityRef().toString() == folders["INBOX"].toString() })
        val switch = main.methods.filter { it.communityString("folderName") }.communitySingle()
        val s = switch.communityCode()
        val requests = communityEnums(byType[scope.type] ?: throw CommunityChanged())["MESSAGE_REQUESTS"] ?: throw CommunityChanged()
        communitySwitchChecks(switch, s, main, scope, requests, folders, folderGetter)
        communityConfigBuilder(byType, main, loaderType, config)
        val prefixAt = scopeAt + 4
        val prefix = c[prefixAt].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(prefix.name == "\$prefixOffsetCallback" && c[prefixAt].opcode == Opcode.IPUT_OBJECT &&
            (c[prefixAt] as TwoRegisterInstruction).registerA == 8)
        val prefixMove = previousWrite(ctorArgs[7])
        communityRequire(u[prefixMove].opcode == Opcode.MOVE_OBJECT_FROM16)
        val prefixRegister = (u[prefixMove] as TwoRegisterInstruction).registerB
        val prefixRead = (prefixMove - 1 downTo 0).firstOrNull { u[it].communityWrites(prefixRegister) } ?: throw CommunityChanged()
        communityRequire(u[prefixRead].opcode == Opcode.IGET_OBJECT)
        val mainPrefix = u[prefixRead].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(mainPrefix.definingClass == main.type && mainPrefix.type == prefix.type)
        val stores = communityStores(all, MemberMatch(mainPrefix.toString())).communitySingle()
        val mainCtorCode = stores.first.communityCode()
        communityRequire(stores.first.definingClass == main.type && stores.first.name == "<init>" && stores.second >= 2)
        val callbackCtor = definition(mainCtorCode[stores.second - 1].communityRef() as? MethodReference ?: throw CommunityChanged())
        val cb = callbackCtor.communityCode()
        communityRequire(callbackCtor.parameterTypes.map(CharSequence::toString) == listOf(main.type) && cb.size == 3 && cb[0].opcode == Opcode.IPUT_OBJECT &&
            (cb[0] as TwoRegisterInstruction).let { it.registerA == 1 && it.registerB == 0 })
        val folderPath = (listOf(cb[0].communityRef(), mainLoader) + getterPath).map { it as? FieldReference ?: throw CommunityChanged() }
        communityFolderGetterChecks(communityPublicPath(byType, callbackCtor.definingClass, folderPath), folderGetter, config, folders)
        publicStatic(requests)
        publicStatic(folders.getValue("INBOX"))
        communityClosureUses(all, update.hookId(), ctorId, closure.type, listOf(captured.toString(), scope.toString()), scopeAt)
        communityRequire(communityHasSearchScreens(all, main.type))
        val render = closure.methods.filter { it.name == "invoke" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") }.communitySingle()
        render.communityReadSite(scope.toString())
        val rowSummary = communityRowSummary(byType, u)
        // 348 asks a null-safe key wrapper, then the subscribed flag, in nine instructions. Family B inlines the key test.
        val predicate = communityPredicates(all).communitySingle()
        val p = predicate.communityCode()
        val inlineJoined = predicate.communityInlineJoined()
        communityRequire(AccessFlags.PUBLIC.isSet(byType.getValue(predicate.definingClass).accessFlags) && AccessFlags.PUBLIC.isSet(predicate.accessFlags) && AccessFlags.STATIC.isSet(predicate.accessFlags))
        val subscribed = p[if (inlineJoined) 10 else 5].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(communityReadsSubscribed(all, subscribed))
        val (keyRef, keyTypes, keyParts) = if (inlineJoined) Triple(p[2].communityRef() as? FieldReference ?: throw CommunityChanged(),
            listOf(p[3].communityRef().toString(), p[5].communityRef().toString()), emptyList<String>())
        else communitySplitKey(byType, predicate, p)
        // The key's own and only instance field of that enum type, as CompatReport checks.
        val keyFields = (byType[THREAD_KEY] ?: throw CommunityChanged()).instanceFields.filter { it.type == keyRef.type }
        communityRequire(keyRef.definingClass == THREAD_KEY && keyFields.size == 1 && keyFields[0].name == keyRef.name)
        val keyType = keyRef.type
        val keyEnums = communityEnums(byType[keyType] ?: throw CommunityChanged())
        val community = listOf(keyEnums["COMMUNITY_CHANNEL"].toString(), keyEnums["COMMUNITY_ANNOUNCEMENT_CHANNEL"].toString())
        // The inlined test compares the two types in either order. 348's split test asks the channel type first.
        communityRequire(if (inlineJoined) keyTypes.distinct().size == 2 && keyTypes.toSet() == community.toSet() else keyTypes == community)
        val identity = (listOf(update.hookId(), ctor.hookId(), scopeGetter.hookId(), switch.hookId(), rowSummary.toString(),
            predicate.hookId()) + keyParts + listOf(requests.toString(), prefix.toString()) +
            folderPath.map { it.toString() } + listOf(folderGetter.hookId(), folders.getValue("INBOX").toString())).joinToString("|")
        return CommunityInboxContract(render, scope.toString(), rowSummary.toString(), predicate.hookId(), requests.toString(), identity,
            prefix.toString(), folderPath.map { it.toString() }, folderGetter.hookId(), folders.getValue("INBOX").toString())
    } catch (_: CommunityChanged) { return null }
}

// findCommunityInbox's whole-app scans and long shape checks live in the functions below. Inlined into it they made it
// over 8000 bytes of bytecode, which the JVM never compiles (ART skips methods that size too), so it ran interpreted (#148, #150).

private fun communityDefinition(byType: Map<String, ClassDef>, ref: MethodReference): Method =
    byType[ref.definingClass]?.methods?.filter { it.hookId() == ref.toString() }?.communitySingle() ?: throw CommunityChanged()

private fun communityCalls(m: Method) = m.communityCode().mapNotNull { it.communityRef() as? MethodReference }

/** The loader field the render reads, and the getter path from the loader to the live folder config, for both getter shapes. */
private fun communityLoaderPath(u: List<Instruction>, getterCall: Int, scopeGetter: Method,
    coordinatorRead: Boolean): Pair<FieldReference, List<Reference?>> {
    val receiver = u[getterCall].communityArgs().communitySingle()
    val g = scopeGetter.communityCode()
    if (coordinatorRead) {
        // The loader field, a null test that jumps to a throwing tail, then the loader's coordinator field.
        communityRequire(getterCall >= 3 && u[getterCall - 1].opcode == Opcode.IGET_OBJECT && u[getterCall - 1].communityRegister() == receiver &&
            (u[getterCall - 1] as TwoRegisterInstruction).registerB == receiver && u[getterCall - 2].opcode == Opcode.IF_EQZ &&
            u[getterCall - 2].communityRegister() == receiver && u.communityThrowingTail(u.branchTarget(getterCall - 2)) &&
            u[getterCall - 3].opcode == Opcode.IGET_OBJECT && u[getterCall - 3].communityRegister() == receiver)
        val mainLoader = u[getterCall - 3].communityRef() as? FieldReference ?: throw CommunityChanged()
        val coordinatorField = u[getterCall - 1].communityRef() as? FieldReference ?: throw CommunityChanged()
        communityRequire(coordinatorField.definingClass == mainLoader.type && coordinatorField.type == scopeGetter.definingClass)
        return mainLoader to listOf(coordinatorField, g[0].communityRef(), g[7].communityRef())
    }
    // 591 reads the loader field on Main, tests it with a jump to a throwing tail, then calls the loader's own getter.
    communityRequire(getterCall >= 2 && u[getterCall - 1].opcode == Opcode.IF_EQZ && u[getterCall - 1].communityRegister() == receiver &&
        u.communityThrowingTail(u.branchTarget(getterCall - 1)) &&
        u[getterCall - 2].opcode == Opcode.IGET_OBJECT && u[getterCall - 2].communityRegister() == receiver)
    val mainLoader = u[getterCall - 2].communityRef() as? FieldReference ?: throw CommunityChanged()
    communityRequire(scopeGetter.definingClass == mainLoader.type)
    return mainLoader to listOf(g[0].communityRef(), g[1].communityRef(), g[8].communityRef())
}

/** The loader's coordinator builds the config from a builder whose default holds an empty set of filters. */
private fun communityConfigBuilder(byType: Map<String, ClassDef>, main: ClassDef, loaderType: String, config: ClassDef) {
    val loaderCtor = communityCalls(main.methods.filter { communityCalls(it).any { call -> call.definingClass == loaderType && call.name == "<init>" } }
        .communitySingle()).filter { it.definingClass == loaderType && it.name == "<init>" }.communitySingle()
    val coordinator = communityDefinition(byType, communityCalls(communityDefinition(byType, loaderCtor)).filter { it.name == "<init>" && byType[it.definingClass]?.communityOriginal() == "InboxLoaderCoordinator" }.communitySingle())
    val configCtor = communityDefinition(byType, communityCalls(coordinator).filter { it.name == "<init>" && it.definingClass == config.type }.communitySingle())
    val builder = byType[configCtor.parameterTypes.toList().communitySingle().toString()] ?: throw CommunityChanged()
    val defaultBuilder = builder.methods.filter { it.name == "<init>" && it.parameterTypes.isEmpty() }.communitySingle()
    communityRequire(coordinator.communityString("threadTypeFilter") && !coordinator.communityString("folderName") &&
        defaultBuilder.communityCode().size == 5 && communityCalls(defaultBuilder).any { it.definingClass == "Ljava/util/HashSet;" && it.name == "<init>" && it.parameterTypes.isEmpty() })
}

/** Every field on the path is a public instance field of a public class, each held by the one before. Returns the last field's type. */
private fun communityPublicPath(byType: Map<String, ClassDef>, start: String, path: List<FieldReference>): String {
    var owner = start
    for (field in path) {
        communityRequire(field.definingClass == owner)
        val cls = byType[owner] ?: throw CommunityChanged()
        val native = cls.fields.filter { it.name == field.name && it.type == field.type }.communitySingle()
        communityRequire(AccessFlags.PUBLIC.isSet(cls.accessFlags) && AccessFlags.PUBLIC.isSet(native.accessFlags) && !AccessFlags.STATIC.isSet(native.accessFlags))
        owner = field.type
    }
    return owner
}

/** The section rows' public final thread summary field, on the one row type the update tests for that has one. */
private fun communityRowSummary(byType: Map<String, ClassDef>, u: List<Instruction>): String {
    val rowType = u.filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { (it.communityRef() as? TypeReference)?.type }
        .distinct().filter { type -> byType[type]?.fields?.any { it.type == SUMMARY && !AccessFlags.STATIC.isSet(it.accessFlags) } == true }.communitySingle()
    val row = byType[rowType] ?: throw CommunityChanged()
    val rowSummary = row.fields.filter { it.type == SUMMARY && !AccessFlags.STATIC.isSet(it.accessFlags) }.communitySingle()
    communityRequire(AccessFlags.PUBLIC.isSet(row.accessFlags) && AccessFlags.PUBLIC.isSet(rowSummary.accessFlags) && AccessFlags.FINAL.isSet(rowSummary.accessFlags))
    return rowSummary.toString()
}

/** The folder switch: the requests scope picks PENDING, anything else INBOX, and both go into the new config. */
private fun communitySwitchChecks(switch: Method, s: List<Instruction>, main: ClassDef, scope: FieldReference, requests: FieldReference,
    folders: Map<String, FieldReference>, folderGetter: Method) {
    // Some 584.1 arm64 builds drop a flag store and move the config's apply into a static helper: 38 instructions, not 42.
    // 591's builds read the lifecycle field inline and throw from a tail of three when it's null: 45, or 41 on armeabi-v7a.
    // Either way the switch's own scope parameter and the chosen folder are the two values stored into the new config.
    fun stores(type: String) = s.indices.filter { s[it].opcode == Opcode.IPUT_OBJECT && (s[it].communityRef() as? FieldReference)?.type == type }
        .communitySingle().let { s[it] as TwoRegisterInstruction }
    communityRequire((s.communityInlineLifecycleRead() || ((s.size == 42 || s.size == 38) && s[0].opcode == Opcode.INVOKE_STATIC && s[1].opcode == Opcode.MOVE_RESULT_OBJECT)) &&
        switch.communityString("InboxLoaderCoordinator.setFolderAndFilter") &&
        switch.parameterTypes.map(CharSequence::toString) == listOf(main.type, scope.type) && s[2].communityRef().toString() == requests.toString() &&
        s[3].opcode == Opcode.IF_NE && s[4].communityRef().toString() == folders["PENDING"].toString() &&
        s[7].communityRef().toString() == folders["PENDING"].toString() && s[s.branchTarget(3)].communityRef().toString() == folders["INBOX"].toString())
    val folderRegister = s[4].communityRegister() ?: throw CommunityChanged()
    val scopeStore = stores(scope.type)
    val folderStore = stores(folderGetter.returnType)
    communityRequire(listOf(4, 7, s.branchTarget(3)).all { s[it].communityRegister() == folderRegister } &&
        scopeStore.registerA == switch.implementation!!.registerCount - 1 && folderStore.registerA == folderRegister &&
        scopeStore.registerB == folderStore.registerB)
}

/** Every object store into the field [store] names, as the method and the instruction's index. */
private fun communityStores(all: List<ClassDef>, store: MemberMatch): List<Pair<Method, Int>> =
    all.flatMap { cls -> cls.methods.flatMap { m -> m.communityCode().mapIndexedNotNull { at, i ->
        if (i.opcode == Opcode.IPUT_OBJECT && store.matches(i.communityRef())) m to at else null
    } } }

/** The config's folder getter: the requested folder name when set, else a lazily made INBOX default. */
private fun communityFolderGetterChecks(owner: String, folderGetter: Method, config: ClassDef, folders: Map<String, FieldReference>) {
    communityRequire(owner == folderGetter.definingClass && AccessFlags.PUBLIC.isSet(config.accessFlags) && AccessFlags.PUBLIC.isSet(folderGetter.accessFlags) && !AccessFlags.STATIC.isSet(folderGetter.accessFlags) &&
        folderGetter.parameterTypes.isEmpty() && folderGetter.communityCode().size == 21 &&
        communityCalls(folderGetter).map { it.toString() } == listOf("Ljava/util/Set;->contains(Ljava/lang/Object;)Z"))
    val f = folderGetter.communityCode()
    // 589 loads the key with const-string/jumbo; either form reads the same string.
    communityRequire(folderGetter.implementation!!.registerCount == 3 && f.map { if (it.opcode == Opcode.CONST_STRING_JUMBO) Opcode.CONST_STRING else it.opcode } == listOf(
        Opcode.IGET_OBJECT, Opcode.CONST_STRING, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
        Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_NEZ, Opcode.MONITOR_ENTER,
        Opcode.SGET_OBJECT, Opcode.IF_NEZ, Opcode.SGET_OBJECT, Opcode.SPUT_OBJECT, Opcode.MONITOR_EXIT,
        Opcode.GOTO, Opcode.MOVE_EXCEPTION, Opcode.MONITOR_EXIT, Opcode.THROW, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT) &&
        f.branchTarget(4) == 7 && f.branchTarget(8) == 19 && f.branchTarget(11) == 14 && f.branchTarget(15) == 19 &&
        (f[0].communityRef() as? FieldReference)?.let { it.definingClass == config.type && it.type == "Ljava/util/Set;" } == true &&
        (f[5].communityRef() as? FieldReference)?.let { it.definingClass == config.type && it.type == folderGetter.returnType } == true &&
        (f[7].communityRef() as? FieldReference)?.let { it.definingClass == config.type && it.type == folderGetter.returnType } == true &&
        listOf(10, 13, 19).all { f[it].communityRef().toString() == f[7].communityRef().toString() } &&
        f[12].communityRef().toString() == folders.getValue("INBOX").toString() &&
        (f[0] as TwoRegisterInstruction).let { it.registerA == 1 && it.registerB == 2 } &&
        (f[5] as TwoRegisterInstruction).let { it.registerA == 0 && it.registerB == 2 } &&
        (f[1].communityRef() as? StringReference)?.string == "folderName" && f[2].communityArgs() == listOf(1, 0) &&
        listOf(1, 3, 4, 6, 7, 8, 10, 11, 12, 13, 16, 18, 19, 20).all { f[it].communityRegister() == 0 } &&
        listOf(9, 14, 17).all { f[it].communityRegister() == 2 })
}

/** The closure is made, and its list and scope captures written, only by the section update and the closure's constructor. */
private fun communityClosureUses(all: List<ClassDef>, updateId: String, ctorId: String, closureType: String, captured: List<String>, scopeAt: Int) {
    val captures = captured.map { MemberMatch(it) }
    val closureCtor = MemberMatch(ctorId)
    val closureMatch = TypeMatch(closureType)
    var callers = 0; var allocations = 0; var writes = 0
    for (cls in all) for (m in cls.methods) for ((at, i) in m.communityCode().withIndex()) {
        val ref = i.communityRef() ?: continue
        if (closureCtor.matches(ref)) { communityRequire(m.hookId() == updateId); callers++ }
        if (i.opcode == Opcode.NEW_INSTANCE && closureMatch.matches(ref)) { communityRequire(m.hookId() == updateId); allocations++ }
        if (i.opcode.toString().startsWith("IPUT") && captures.any { it.matches(ref) }) {
            communityRequire(m.hookId() == ctorId && at in setOf(0, scopeAt)); writes++
        }
    }
    communityRequire(callers == 1 && allocations == 1 && writes == 2)
}

private fun communityHasSearchScreens(all: List<ClassDef>, mainType: String) =
    setOf("MessagingTabbedSearchFragment", "SearchListItemFragment", "FoldersFragment").all { name ->
        all.any { it.communityOriginal() == name && it.type != mainType } }

/** Static methods that take a thread summary and answer a boolean in either predicate shape. */
private fun communityPredicates(all: List<ClassDef>): List<Method> =
    all.flatMap { it.methods }.filter { m -> m.parameterTypes.size == 1 && m.returnType == "Z" && m.parameterTypes[0].toString() == SUMMARY &&
        ((m.communityCode().size == 9 && m.communityCode()[1].communityRef().let { it is MethodReference && it.definingClass == THREAD_KEY }) ||
            m.communityInlineJoined()) }

/** Some method logs the thread's subscribed state and reads [subscribed] itself. */
private fun communityReadsSubscribed(all: List<ClassDef>, subscribed: FieldReference): Boolean {
    val subscribedName = StringMatch("thread.isSubscribed")
    val subscribedRead = MemberMatch(subscribed.toString())
    return all.any { cls -> cls.methods.any { m -> val c = m.communityCode()
        c.any { subscribedName.matches(it.communityRef()) } && c.any { subscribedRead.matches(it.communityRef()) } } }
}

/**
 * 348's split community test: a null-safe key wrapper, the key's own channel test, then the announcement type compared
 * inline. Returns the key field, the two channel types in the order asked, and the three parts' ids.
 */
private fun communitySplitKey(byType: Map<String, ClassDef>, predicate: Method, p: List<Instruction>): Triple<FieldReference, List<String>, List<String>> {
    communityRequire(p.map { it.opcode } ==
        listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.CONST_4, Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN) &&
        p.branchTarget(4) == 8 && p.branchTarget(6) == 8 && (p[0].communityRef() as? FieldReference)?.type == THREAD_KEY)
    communityRequire(predicate.implementation!!.registerCount == 3 && predicate.implementation!!.tryBlocks.isEmpty() &&
        (p[0] as TwoRegisterInstruction).let { it.registerA == 0 && it.registerB == 2 } && p[1].communityArgs() == listOf(0) &&
        p[2].communityRegister() == 0 && p[3].communityLiteral(1, 0) && p[4].communityRegister() == 0 &&
        (p[5] as TwoRegisterInstruction).let { it.registerA == 0 && it.registerB == 2 } && p[6].communityRegister() == 0 &&
        p[7].communityLiteral(1, 1) && p[8].communityRegister() == 1)
    val nullable = communityDefinition(byType, p[1].communityRef() as MethodReference)
    val any = communityDefinition(byType, communityCalls(nullable).filter { it.definingClass == THREAD_KEY && it.parameterTypes.isEmpty() && it.returnType == "Z" }.communitySingle())
    val n = nullable.communityCode(); val a = any.communityCode()
    communityRequire(n.map { it.opcode } == listOf(Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
        Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN) && n.branchTarget(0) == 6 && n.branchTarget(3) == 6 &&
        nullable.implementation!!.registerCount == 1 && n[1].communityArgs() == listOf(0) && n[4].communityLiteral(0, 1) && n[6].communityLiteral(0, 0))
    // The community check is split: the key's own channel test first, then the announcement type compared inline.
    fun TwoRegisterInstruction.reads(a: Int, b: Int) = registerA == a && registerB == b
    val channelCall = a.firstOrNull()?.communityRef() as? MethodReference ?: throw CommunityChanged()
    communityRequire(a.map { it.opcode } == listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.IGET_OBJECT,
            Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN) &&
        any.implementation!!.registerCount == 3 && any.implementation!!.tryBlocks.isEmpty() &&
        a.branchTarget(2) == 8 && a.branchTarget(5) == 8 && a[6].communityLiteral(0, 0) && a[8].communityLiteral(0, 1) &&
        a[0].communityArgs() == listOf(2) && a[1].communityRegister() == 0 && a[2].communityRegister() == 0 &&
        (a[3] as TwoRegisterInstruction).reads(1, 2) && a[4].communityRegister() == 0 && (a[5] as TwoRegisterInstruction).reads(1, 0) &&
        a[7].communityRegister() == 0 && a[9].communityRegister() == 0 &&
        channelCall.definingClass == THREAD_KEY && channelCall.parameterTypes.isEmpty() && channelCall.returnType == "Z")
    val channel = communityDefinition(byType, channelCall); val k = channel.communityCode()
    communityRequire(!AccessFlags.STATIC.isSet(channel.accessFlags) && channel.implementation!!.registerCount == 3 &&
        channel.implementation!!.tryBlocks.isEmpty() && k.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_NE,
            Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN) &&
        k[0].communityRef().toString() == a[3].communityRef().toString() && (k[0] as TwoRegisterInstruction).reads(1, 2) &&
        k[1].communityRegister() == 0 && (k[2] as TwoRegisterInstruction).reads(1, 0) && k.branchTarget(2) == 5 &&
        k[3].communityLiteral(0, 1) && k[4].communityRegister() == 0 && k[5].communityLiteral(0, 0) && k[6].communityRegister() == 0)
    return Triple(a[3].communityRef() as? FieldReference ?: throw CommunityChanged(),
        listOf(k[1].communityRef().toString(), a[4].communityRef().toString()), listOf(nullable.hookId(), any.hookId(), channel.hookId()))
}

/**
 * A closure body's pinned layout: the second read, the list, its alias (null when the read lands in the sink's own
 * slot), the moves after the alias, the sink's list argument and the hook's two scratch registers.
 */
internal data class CommunityLayout(val read: Int, val list: Int, val alias: Int?, val moves: Int, val slot: Int, val scratch: List<Int>)

/**
 * Two pinned layouts, picked by the body's register count. 589's builds (21 registers) read the list at 60 straight
 * into v15, the sink's tenth argument, which takes an ImmutableList, with v0 and v3 free. 588 read it at 63, before the
 * search icon flag moved into one static getter; 587 read it into v1, aliased it into v17 for the sink's twelfth and
 * moved the $onThreadInViewport after it. Family B (22 registers)
 * inlines the section builder's helpers, reads the list into v2 at 76, aliases it into v18 and moves the callback and
 * the data key after it, with v3 holding the builder and v0 and v1 free. CompatReport's communityLayout keeps the same table.
 */
internal fun Method.communityLayout(): CommunityLayout? = if (implementation == null || AccessFlags.STATIC.isSet(accessFlags)) null
    else when (implementation!!.registerCount) {
        21 -> CommunityLayout(60, 15, null, 0, 9, listOf(0, 3))
        22 -> CommunityLayout(76, 2, 18, 2, 11, listOf(0, 1))
        else -> null
    }

private val COMMUNITY_SINK_LISTS = setOf("Ljava/util/List;", IMMUTABLE_LIST)

/** Preserve the first empty/header read and capture, and prove scratch liveness along every successor. */
internal fun Method.communityReadSite(scope: String): Int {
    val c = communityCode()
    val layout = communityLayout() ?: throw CommunityChanged()
    val listField = "$definingClass->\$inboxUnitItems:$IMMUTABLE_LIST"
    val reads = c.indices.filter { c[it].opcode == Opcode.IGET_OBJECT && c[it].communityRef().toString() == listField }
    // The second read follows a session-gated block before the search bar, with the search icon flag asked through a getter.
    communityRequire(reads.size == 2 && reads.first() == 5 && reads.last() == layout.read)
    val at = reads.last()
    // The sink takes an $onThreadInViewport after the list (and family B the data key after that), moved into place after the alias.
    val list = (c[at] as? TwoRegisterInstruction)?.takeIf { it.registerA == layout.list && it.registerB == 4 }?.registerA ?: throw CommunityChanged()
    // The register the sink reads the list from, and the last index before the sink where nothing may overwrite the list.
    val aliasRegister = layout.alias
    val (passed, kept, sink) = if (aliasRegister == null) Triple(list, c.size - 8, c.size - 8) else {
        val alias = (at + 1 until c.size).firstOrNull { c[it].opcode == Opcode.MOVE_OBJECT_FROM16 && (c[it] as TwoRegisterInstruction).registerA == aliasRegister }
            ?: throw CommunityChanged()
        communityRequire((c[alias] as TwoRegisterInstruction).registerB == list &&
            (1..layout.moves).all { c.getOrNull(alias + it)?.opcode == Opcode.MOVE_OBJECT_FROM16 })
        Triple(aliasRegister, alias, alias + layout.moves + 1)
    }
    val sinkTypes = (c.getOrNull(sink)?.communityRef() as? MethodReference)?.parameterTypes?.map(CharSequence::toString) ?: throw CommunityChanged()
    communityRequire(implementation!!.tryBlocks.isEmpty() && c.size == sink + 8 &&
        c[6].opcode == Opcode.INVOKE_VIRTUAL && c[6].communityRef().toString() == "Ljava/util/AbstractCollection;->isEmpty()Z" && c[6].communityArgs() == listOf(0) &&
        communityString("searchBarSection") && c.any { it.opcode == Opcode.IGET_OBJECT && it.communityRef().toString() == scope } &&
        c[sink].opcode == Opcode.INVOKE_STATIC_RANGE && sinkTypes.size == 13 && sinkTypes[layout.slot] in COMMUNITY_SINK_LISTS &&
        c[sink].communityArgs()[layout.slot] == passed && (at + 1 until kept).none { c[it].communityWrites(list) } &&
        jumpTargets().none { it in at + 1..sink })
    val addresses = IntArray(c.size + 1)
    for (index in c.indices) addresses[index + 1] = addresses[index] + c[index].codeUnits
    val indexAt = c.indices.associateBy { addresses[it] }
    // The hook's two scratch registers are the layout's pair.
    for (register in layout.scratch) {
        val pending = ArrayDeque<Int>()
        val seen = mutableSetOf<Int>()
        pending.add(at + 1)
        while (pending.isNotEmpty()) {
            val index = pending.removeFirst()
            if (!seen.add(index)) continue
            val instruction = c[index]
            communityRequire(!instruction.communityReads(register))
            if (instruction.communityWrites(register)) continue
            if (instruction is OffsetInstruction && instruction.opcode != Opcode.FILL_ARRAY_DATA) {
                val landing = indexAt[addresses[index] + instruction.codeOffset] ?: throw CommunityChanged()
                if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
                    val payload = c[landing] as? SwitchPayload ?: throw CommunityChanged()
                    for (element in payload.switchElements) {
                        pending.add(indexAt[addresses[index] + element.offset] ?: throw CommunityChanged())
                    }
                } else pending.add(landing)
            }
            if (instruction.opcode.canContinue()) {
                communityRequire(index + 1 < c.size)
                pending.add(index + 1)
            }
        }
    }
    return at
}

private fun MutableMethod.validateCommunityStub(id: String) {
    val c = communityCode()
    if (hookId() != id || AccessFlags.PRIVATE.isSet(accessFlags) || !AccessFlags.STATIC.isSet(accessFlags) || c.map { it.opcode } != listOf(Opcode.CONST_4, Opcode.RETURN) ||
        (c[0] as? NarrowLiteralInstruction)?.narrowLiteral != 0 || c[0].communityRegister() != c[1].communityRegister() || implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the community extension stub changed")
}

internal fun injectCommunityInbox(contract: CommunityInboxContract, render: MutableMethod, joined: MutableMethod, scope: MutableMethod): List<MutableMethod> {
    if (contract.identity != activeProfile.nativeCommunityInbox || render.hookId() !in activeProfile.hooks.getValue(COMMUNITY_INBOX))
        throw PatchException("Messenger controls: the native community inbox route changed")
    val at = try { render.communityReadSite(contract.capturedScope) } catch (_: CommunityChanged) {
        throw PatchException("Messenger controls: the community inbox list read changed")
    }
    joined.validateCommunityStub(JOINED_COMMUNITY_ROW)
    scope.validateCommunityStub(MAIN_INBOX_SCOPE)
    // Validate every target before editing any body. These helpers only read native typed values.
    fun helper(original: MutableMethod, registers: Int) = MutableMethod(ImmutableMethod(original.definingClass, original.name, original.parameters,
        original.returnType, original.accessFlags, original.annotations, original.hiddenApiRestrictions,
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())))
    val joinedHelper = helper(joined, 2)
    joinedHelper.addInstructionsWithLabels(0, """
        instance-of v0, p0, ${contract.rowSummary.substringBefore("->")}
        if-eqz v0, :keep
        check-cast p0, ${contract.rowSummary.substringBefore("->")}
        iget-object v0, p0, ${contract.rowSummary}
        if-eqz v0, :keep
        invoke-static {v0}, ${contract.joined}
        move-result v0
        return v0
        :keep
        const/4 v0, 0x0
        return v0
    """.trimIndent())
    val scopeHelper = helper(scope, 3)
    scopeHelper.addInstructionsWithLabels(0, """
        instance-of v0, p1, ${contract.requests.substringBefore("->")}
        if-eqz v0, :keep
        sget-object v0, ${contract.requests}
        if-eq p1, v0, :keep
        instance-of v0, p0, ${contract.folderPath.first().substringBefore("->")}
        if-eqz v0, :keep
        check-cast p0, ${contract.folderPath.first().substringBefore("->")}
        ${contract.folderPath.mapIndexed { index, field -> "iget-object v0, ${if (index == 0) "p0" else "v0"}, $field\nif-eqz v0, :keep" }.joinToString("\n")}
        invoke-virtual {v0}, ${contract.folderGetter}
        move-result-object v0
        sget-object p0, ${contract.inbox}
        if-ne v0, p0, :keep
        const/4 v0, 0x1
        return v0
        :keep
        const/4 v0, 0x0
        return v0
    """.trimIndent())
    val list = (render.communityCode()[at] as TwoRegisterInstruction).registerA
    val (prefix, scopeValue) = render.communityLayout()!!.scratch
    render.addInstructionsWithLabels(at + 1, """
        iget-object v$prefix, v4, ${contract.capturedPrefix}
        iget-object v$scopeValue, v4, ${contract.capturedScope}
        invoke-static {v$list, v$prefix, v$scopeValue}, $SETTINGS->filterJoinedCommunityInboxRows(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;
        move-result-object v$list
        iget-object v$prefix, v4, ${render.definingClass}->${'$'}inboxUnitItems:$IMMUTABLE_LIST
        if-eq v$list, v$prefix, :stock_list
        invoke-static {v$list}, $COMMUNITY_LIST_COPY
        move-result-object v$list
        :stock_list
        check-cast v$list, $IMMUTABLE_LIST
    """.trimIndent())
    return listOf(joinedHelper, scopeHelper)
}
