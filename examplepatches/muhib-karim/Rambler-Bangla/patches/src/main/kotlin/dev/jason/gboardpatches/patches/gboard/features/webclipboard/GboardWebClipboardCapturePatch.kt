package dev.jason.gboardpatches.patches.gboard.features.webclipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val LATIN_IME_SERVICE_CLASS = "Lphr;"
private const val TARGET_DESCRIPTOR = "$LATIN_IME_SERVICE_CLASS->onCreate()V"
private const val SUPER_ON_CREATE_DESCRIPTOR = "Landroid/inputmethodservice/InputMethodService;->onCreate()V"
private val PUBLIC_FINAL = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
private val CAPTURE_CALL = RuntimeCallId.WEB_CLIPBOARD_CAPTURE_BOOTSTRAP_AFTER_LATIN_IME_ON_CREATE
private val CAPTURE_ABI = RuntimeAbiCatalog.abi(CAPTURE_CALL)
private val CAPTURE_DESCRIPTOR = CAPTURE_ABI.reference
private const val CLIPBOARD_PROVIDER_CLASS = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardContentProvider;"
private val PROVIDER_PARAMS = listOf("Landroid/net/Uri;", "Landroid/content/ContentValues;")
private const val PROVIDER_DESC = "$CLIPBOARD_PROVIDER_CLASS->insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;"
private const val SQLITE_INSERT = "Landroid/database/sqlite/SQLiteDatabase;->insertWithOnConflict(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;I)J"
private const val SQLITE_EX = "Landroid/database/sqlite/SQLiteException;"
private val PROVIDER_CALL = RuntimeCallId.WEB_CLIPBOARD_CAPTURE_BOOTSTRAP_AFTER_CLIPBOARD_PROVIDER_INSERT
private val PROVIDER_DESCRIPTOR = RuntimeAbiCatalog.abi(PROVIDER_CALL).reference

internal val gboardWebClipboardCapturePatch = bytecodePatch(description = "在 phr.onCreate() 與 ClipboardContentProvider.insert() 掛上 Web Clipboard capture bootstrap。") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        mutableClass(LATIN_IME_SERVICE_CLASS).let { selectWebClipboardCaptureOnCreate(it, it.methods.toList()) }.applyWebClipboardCaptureBootstrap()
        mutableClass(CLIPBOARD_PROVIDER_CLASS).let { selectClipboardProviderInsert(it, it.methods.toList()) }.applyClipboardProviderInsertCapture()
    }
}

private fun selectUniquePublicFinal(owner: MutableClass, cls: String, superCls: String, name: String, params: List<String>, ret: String, methods: List<MutableMethod>, errLabel: String): MutableMethod {
    check(owner.type == cls && owner.accessFlags == AccessFlags.PUBLIC.value && owner.superclass == superCls) { "Expected public $cls to directly extend $superCls" }
    return methods.filter { it.definingClass == cls && it.name == name && it.parameterTypes == params && it.returnType == ret && it.accessFlags == PUBLIC_FINAL }
        .also { check(it.size == 1) { "Expected exactly one public final instance $errLabel target" } }.single()
}

internal fun selectWebClipboardCaptureOnCreate(owner: MutableClass, methods: List<MutableMethod>) =
    selectUniquePublicFinal(owner, LATIN_IME_SERVICE_CLASS, "Landroid/inputmethodservice/InputMethodService;", "onCreate", emptyList(), "V", methods, "void $TARGET_DESCRIPTOR")

internal fun selectClipboardProviderInsert(owner: MutableClass, methods: List<MutableMethod>) =
    selectUniquePublicFinal(owner, CLIPBOARD_PROVIDER_CLASS, "Landroid/content/ContentProvider;", "insert", PROVIDER_PARAMS, "Landroid/net/Uri;", methods, PROVIDER_DESC)

internal fun MutableMethod.applyWebClipboardCaptureBootstrap(): MutableMethod {
    requireTarget(LATIN_IME_SERVICE_CLASS, "onCreate", emptyList(), "V", "Web Clipboard")
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifyWebClipboardCapture) { m ->
        val insns = m.implementation?.instructions ?: error("No instructions in $TARGET_DESCRIPTOR")
        m.addInstructions(receiverSaveInsertionIndex(insns), "move-object v10, p0")
        m.addInstructions(singleNormalReturnIndex(m.implementation?.instructions ?: error("No instructions in $TARGET_DESCRIPTOR")), RuntimeCallEmitter.invoke(CAPTURE_CALL, "v10 .. v10"))
        m
    })
}

internal fun MutableMethod.applyClipboardProviderInsertCapture(): MutableMethod {
    requireTarget(CLIPBOARD_PROVIDER_CLASS, "insert", PROVIDER_PARAMS, "Landroid/net/Uri;", "Web Clipboard provider")
    return applyVerified(VerifiedTransformationPlan(PROVIDER_DESC, MutableMethod::classifyProviderInsert) { m ->
        m.addInstructions(0, "move-object v3, p0")
        val insns = m.implementation?.instructions ?: error("No instructions in $PROVIDER_DESC")
        m.addInstructions(singleSqliteInsertIndex(insns) + 1, RuntimeCallEmitter.invoke(PROVIDER_CALL, "v3, p2"))
        m
    })
}

private fun MutableMethod.requireTarget(cls: String, mName: String, params: List<String>, ret: String, label: String) {
    check(definingClass == cls && name == mName && parameterTypes == params && returnType == ret && accessFlags == PUBLIC_FINAL) {
        "Refusing non-target $label method $definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    }
}

private fun MutableMethod.classifyWebClipboardCapture(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $TARGET_DESCRIPTOR")
    val refs = insns.filter { it.isMethodReferenceInClass(CAPTURE_ABI.owner) }
    return when {
        refs.isEmpty() -> VerifiedTransformationState.STOCK.also { validateOnCreateStock() }
        refs.size == 1 && refs.single().isMethodReference(CAPTURE_DESCRIPTOR) -> VerifiedTransformationState.PATCHED.also { validateOnCreatePatched() }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.validateOnCreateStock() {
    val impl = implementation ?: error("No instructions in $TARGET_DESCRIPTOR")
    check(impl.registerCount == 12) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.instructions.none { it.isMethodReferenceInClass(CAPTURE_ABI.owner) }) { "$TARGET_DESCRIPTOR contains an orphan Web Clipboard runtime reference" }
    receiverSaveInsertionIndex(impl.instructions.toList()); validateOnCreateControlFlow(impl)
}

private fun MutableMethod.validateOnCreatePatched() {
    requireTarget(LATIN_IME_SERVICE_CLASS, "onCreate", emptyList(), "V", "Web Clipboard")
    val impl = implementation ?: error("No instructions in $TARGET_DESCRIPTOR")
    check(impl.registerCount == 12)
    val insns = impl.instructions.toList(); val retIdx = singleNormalReturnIndex(insns)
    val saves = insns.indices.filter { insns[it].isExactMove("MOVE_OBJECT", 10, 11) }
    check(saves.size == 1) { "$TARGET_DESCRIPTOR must contain exactly one receiver save" }
    val saveIdx = saves.single()
    check(insns.getOrNull(saveIdx - 1).isLastSavedLocalUse()) { "$TARGET_DESCRIPTOR receiver save is missing or misplaced" }
    check(insns.getOrNull(retIdx - 1)?.isInvoke("INVOKE_STATIC_RANGE", CAPTURE_DESCRIPTOR, 10) == true) { "$TARGET_DESCRIPTOR delegate is missing, misplaced, or malformed" }
    val delIdx = retIdx - 1
    check(saveIdx < delIdx && insns.subList(saveIdx + 1, delIdx).none { 10 in it.mentionedRegisters() }) { "$TARGET_DESCRIPTOR saved receiver local is invalid or redefined before delegate" }
    val clobber = insns.indices.firstOrNull { insns[it].definesRegister(11) } ?: error("$TARGET_DESCRIPTOR must retain its p0 clobber")
    check(saveIdx < clobber && clobber < delIdx) { "$TARGET_DESCRIPTOR must save the receiver before p0 is clobbered" }
    check(insns.count { it.isMethodReference(CAPTURE_DESCRIPTOR) } == 1 && insns.count { it.isMethodReferenceInClass(CAPTURE_ABI.owner) } == 1) {
        "$TARGET_DESCRIPTOR delegate or runtime reference count mismatch"
    }
    validateOnCreateControlFlow(impl)
    val saveAddr = insns.codeAddressOf(saveIdx); val delAddr = insns.codeAddressOf(delIdx)
    check(impl.tryBlocks.count { saveAddr in it.startCodeAddress until (it.startCodeAddress + it.codeUnitCount) } == 1) { "$TARGET_DESCRIPTOR receiver save must remain inside its single stock try region" }
    check(impl.tryBlocks.none { delAddr in it.startCodeAddress until (it.startCodeAddress + it.codeUnitCount) }) { "$TARGET_DESCRIPTOR delegate must not run on the exceptional exit" }
}

private fun MutableMethod.validateOnCreateControlFlow(impl: MethodImplementation) {
    val insns = impl.instructions.toList(); val retIdx = singleNormalReturnIndex(insns)
    val throws = insns.indices.filter { insns[it].isOpcode("THROW") }
    check(throws.size == 3 && throws.count { it < retIdx } == 2 && throws.count { it > retIdx } == 1 && throws.all { (insns[it] as? OneRegisterInstruction)?.registerA == 11 }) { "$TARGET_DESCRIPTOR catchall THROW layout drifted" }
    val supers = insns.indices.filter { insns[it].isMethodReference(SUPER_ON_CREATE_DESCRIPTOR) }
    check(supers.size == 1 && supers.single() < retIdx) { "$TARGET_DESCRIPTOR must call InputMethodService.onCreate() before normal return" }
    val tbs = impl.tryBlocks
    check(tbs.size == 5 && tbs.all { it.exceptionHandlers.size == 1 && it.exceptionHandlers.single().exceptionType == null }) { "$TARGET_DESCRIPTOR try/catchall layout drifted" }
    val handlerAddrs = tbs.mapTo(mutableSetOf()) { it.exceptionHandlers.single().handlerCodeAddress }
    val moveExs = insns.indices.filter { insns[it].isOpcode("MOVE_EXCEPTION") && (insns[it] as? OneRegisterInstruction)?.registerA == 11 }
    check(handlerAddrs.size == 3 && moveExs.size == 3 && moveExs.mapTo(mutableSetOf(), insns::codeAddressOf) == handlerAddrs) { "$TARGET_DESCRIPTOR catchall handler addresses drifted" }
    check(moveExs.indices.all { ord -> throws.count { it in (moveExs[ord] + 1) until (moveExs.getOrNull(ord + 1) ?: insns.size) } == 1 }) {
        "$TARGET_DESCRIPTOR catchall handlers must each terminate in one THROW"
    }
}

private fun singleNormalReturnIndex(insns: List<Instruction>): Int =
    insns.indices.filter { insns[it].isOpcode("RETURN_VOID") }.also { check(it.size == 1) { "$TARGET_DESCRIPTOR must contain exactly one normal RETURN_VOID" } }.single()

private fun receiverSaveInsertionIndex(insns: List<Instruction>): Int {
    val accesses = insns.indices.filter { 10 in insns[it].mentionedRegisters() }
    check(accesses.isNotEmpty() && insns[accesses.last()].isLastSavedLocalUse()) { "$TARGET_DESCRIPTOR v10 liveness anchor drifted" }
    val insIdx = accesses.last() + 1
    val clobber = insns.indices.firstOrNull { insns[it].definesRegister(11) } ?: error("$TARGET_DESCRIPTOR must retain its p0 clobber")
    check(insIdx < clobber) { "$TARGET_DESCRIPTOR has no proven-dead local before p0 clobber" }
    return insIdx
}

private fun MutableMethod.classifyProviderInsert(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $PROVIDER_DESC")
    val refs = insns.filter { it.isMethodReferenceInClass(CAPTURE_ABI.owner) }
    return when {
        refs.isEmpty() -> VerifiedTransformationState.STOCK.also { validateProviderStock() }
        refs.size == 1 && refs.single().isMethodReference(PROVIDER_DESCRIPTOR) -> VerifiedTransformationState.PATCHED.also { validateProviderPatched() }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.validateProviderStock() {
    val impl = implementation ?: error("No instructions in $PROVIDER_DESC")
    check(impl.registerCount == 10) { "Unexpected register count in $PROVIDER_DESC: ${impl.registerCount}" }
    val insns = impl.instructions
    check(insns.none { it.isMethodReferenceInClass(CAPTURE_ABI.owner) }) { "$PROVIDER_DESC contains an orphan Web Clipboard runtime reference" }
    check(insns.none { it.isExactMove("MOVE_OBJECT", 3, 7) }) { "$PROVIDER_DESC contains an orphan receiver save" }
    val insertIdx = singleSqliteInsertIndex(insns); validateProviderTryBlock(impl, insns, insertIdx)
    check(insns.subList(0, insertIdx + 1).none { 3 in it.mentionedRegisters() }) { "$PROVIDER_DESC v3 is live before insertWithOnConflict" }
}

private fun MutableMethod.validateProviderPatched() {
    requireTarget(CLIPBOARD_PROVIDER_CLASS, "insert", PROVIDER_PARAMS, "Landroid/net/Uri;", "Web Clipboard provider")
    val impl = implementation ?: error("No instructions in $PROVIDER_DESC")
    check(impl.registerCount == 10)
    val insns = impl.instructions
    check(insns.indices.filter { insns[it].isExactMove("MOVE_OBJECT", 3, 7) } == listOf(0)) { "$PROVIDER_DESC must contain exactly one entry receiver save at index 0" }
    val insertIdx = singleSqliteInsertIndex(insns); validateProviderTryBlock(impl, insns, insertIdx)
    val delIdx = insertIdx + 1
    check(insns.getOrNull(delIdx)?.isInvoke("INVOKE_STATIC", PROVIDER_DESCRIPTOR, 3, 9) == true) { "$PROVIDER_DESC delegate is missing, misplaced, or malformed" }
    check(insns.subList(1, delIdx).none { 3 in it.mentionedRegisters() }) { "$PROVIDER_DESC saved receiver local is modified before delegate" }
    check(insns.count { it.isMethodReference(PROVIDER_DESCRIPTOR) } == 1 && insns.count { it.isMethodReferenceInClass(CAPTURE_ABI.owner) } == 1) {
        "$PROVIDER_DESC delegate or runtime reference count mismatch"
    }
}

private fun validateProviderTryBlock(impl: MethodImplementation, insns: List<Instruction>, insertIdx: Int) {
    check(impl.tryBlocks.size == 1) { "$PROVIDER_DESC must retain exactly 1 SQLiteException try block" }
    val tb = impl.tryBlocks.single()
    check(tb.exceptionHandlers.size == 1 && tb.exceptionHandlers.single().exceptionType == SQLITE_EX) { "$PROVIDER_DESC must retain a single $SQLITE_EX handler" }
    check(insns.codeAddressOf(insertIdx) in tb.startCodeAddress until (tb.startCodeAddress + tb.codeUnitCount)) { "$PROVIDER_DESC insertWithOnConflict must remain inside its SQLiteException try block" }
}

private fun singleSqliteInsertIndex(insns: List<Instruction>): Int {
    val indices = insns.indices.filter { insns[it].isMethodReference(SQLITE_INSERT) }
    check(indices.size == 1) { "$PROVIDER_DESC must contain exactly one SQLiteDatabase.insertWithOnConflict call" }
    val insIdx = indices.single()
    val inv = insns[insIdx] as? FiveRegisterInstruction ?: error("$PROVIDER_DESC insertWithOnConflict must use 5-register invoke form")
    check(inv.registerCount == 5 && inv.registerF == 9) { "$PROVIDER_DESC insertWithOnConflict must pass p2 (v9) as ContentValues" }
    return insIdx
}

private fun Instruction?.isLastSavedLocalUse(): Boolean =
    this?.isOpcode("APUT_OBJECT") == true && this is ThreeRegisterInstruction && registerA == 1 && registerB == 2 && registerC == 10
