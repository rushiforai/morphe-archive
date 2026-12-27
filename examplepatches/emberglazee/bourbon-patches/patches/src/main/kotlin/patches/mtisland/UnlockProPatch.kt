package patches.mtisland

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.fieldRef
import patches.common.isConst4
import patches.common.planPatchPass

/*
 * Material Capsule stores its Pro entitlement as an AES-encrypted "yes"/"no" string in a DataStore
 * preference (`SECURE_DATA`), keyed by an AndroidKeyStore key (`pro_version_key`). Every consumer
 * reads it back through one class (the "pro store": `Lt22;` in 20.8, `Lg32;` in 20.9) that exposes
 * these entry points, all forced here:
 *
 *   1. a suspend one-shot read `c(Continuation)Object`  -> returns Boolean.TRUE at entry
 *   2. a Flow `d()` whose collector decrypts and boxes  -> its Flow source lambda class (`Lp22;`
 *      20.8 / `Lc32;` 20.9) is short-circuited to emit Boolean.TRUE downstream
 *   3. a suspend write `e(Z, Continuation)Object`       -> the boolean argument is forced true, so
 *      the billing refresh stores "yes" instead of "no"
 *
 * plus the billing purchase predicate (the only static `(billing, Continuation)Object` method of
 * the class whose ctor holds the `sku_five_dollars` / `sku_one_dollar_with_trial` product IDs;
 * `Lu30;` 20.8 / `Lx30;` 20.9), which is forced to Boolean.TRUE so the app's own purchase refresh
 * reports Pro as well.
 *
 * There is no server-side entitlement: the only network check nearby is Play Integrity
 * (anti-tamper), which merely forces the LOCAL pro read false — irrelevant once both local reads
 * are hard-wired true. No purchase is faked against Google Play.
 *
 * Every anchor is a string literal or an instruction shape, never an R8 name: the obfuscated
 * names drift every release while the fingerprints below stayed stable across 20.8 and 20.9.
 */
private const val PATCH_NAME = "Unlock Pro (Material Capsule)"
private const val BOOLEAN_TYPE = "Ljava/lang/Boolean;"
private const val TRUE_RETURN =
    "sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;\nreturn-object v0"

/** `static SecretKey getOrCreateSecretKey()` of the pro store class. */
private object SecretKeyFingerprint : Fingerprint(
    returnType = "Ljavax/crypto/SecretKey;",
    parameters = emptyList(),
    strings = listOf("AndroidKeyStore", "pro_version_key", "AES", "CBC", "PKCS7Padding"),
)

/** `static String decrypt(String, SecretKey)` of the same class. */
private object DecryptFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljavax/crypto/SecretKey;"),
    returnType = "Ljava/lang/String;",
    filters = listOf(
        methodCall(smali = "Landroid/util/Base64;->decode(Ljava/lang/String;I)[B"),
        string("AES/CBC/PKCS7Padding"),
        methodCall(
            smali = "Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;",
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * The store's `Flow<Boolean> proStatusFlow()`:
 *
 * ```
 * new-instance      v1, <lambda>
 * const/4           v2, 0x1
 * invoke-direct     {v1, v0, p0, v2}, <lambda>-><init>(Flow, this, int)V
 * invoke-static     {v1}, <FlowKt>->distinctUntilChanged(Flow)Flow
 * move-result-object p0
 * return-object     p0
 * ```
 *
 * Filter 2 is the `invoke-direct`; its method reference names the lambda class.
 */
private object ProStatusFlowFingerprint : Fingerprint(
    returnType = "L",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        literal(0x1, opcodes = listOf(Opcode.CONST_4), location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_DIRECT, location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_STATIC, location = MatchAfterWithin(1)),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterWithin(1)),
    ),
)

/** The billing repository: its constructor builds the Play product-ID literal list. */
private object BillingProductsFingerprint : Fingerprint(
    strings = listOf("sku_five_dollars", "sku_one_dollar_with_trial"),
)

private fun Instruction.isSgetBooleanTrue(): Boolean {
    val field = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return opcode == Opcode.SGET_OBJECT &&
        field.definingClass == BOOLEAN_TYPE &&
        field.name == "TRUE" &&
        field.type == BOOLEAN_TYPE
}

private fun anchorState(stock: Boolean, patched: Boolean): AnchorState = when {
    patched -> AnchorState.ALREADY_PATCHED
    stock -> AnchorState.STOCK
    else -> AnchorState.UNRECOGNIZED
}

@Suppress("unused")
val mtCapsuleUnlockProPatch = patch(
    name = PATCH_NAME,
    description = "Unlocks Material Capsule Pro on-device without a Play purchase.",
) {
    compatibleWith(COMPATIBILITY_MT_CAPSULE)

    execute {
        // ── locate every anchor first (matching before any mutation) ────────────────
        val storeClass = SecretKeyFingerprint.match().originalClassDef
        val decryptMethod = DecryptFingerprint.match(storeClass).originalMethod

        // One-shot suspend read: references the secret-key helper, the decrypt helper
        // (the move-result-object between them puts it within 2 instructions), the
        // literal "yes" and the single Boolean boxing.
        val getter = Fingerprint(
            parameters = listOf("L"),
            returnType = "Ljava/lang/Object;",
            filters = listOf(
                methodCall(reference = SecretKeyFingerprint.originalMethod),
                methodCall(reference = decryptMethod, location = MatchAfterWithin(2)),
                string("yes"),
                methodCall(smali = "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"),
            ),
        ).match(storeClass).method

        // Suspend write(Z, Continuation): same secret-key helper plus the Cipher.
        val setter = Fingerprint(
            parameters = listOf("Z", "L"),
            returnType = "Ljava/lang/Object;",
            filters = listOf(
                methodCall(reference = SecretKeyFingerprint.originalMethod),
                methodCall(smali = "Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;"),
            ),
        ).match(storeClass).method

        // The flow source lambda's class, taken from the `invoke-direct` constructor
        // call inside the store's flow getter.
        val flowGetter = ProStatusFlowFingerprint.match(storeClass)
        val lambdaType = flowGetter.instructionMatches[2].methodReference.definingClass
        val flowClass = mutableClassDefBy(lambdaType)
        val collect = flowClass.methods.firstOrNull { m ->
            m.name != "<init>" && m.parameterTypes.size == 2 &&
                m.returnType == "Ljava/lang/Object;"
        } ?: error("Material Capsule: Flow source collect method not found in $lambdaType")
        val collectorType = collect.parameterTypes[0].toString()
        val contType = collect.parameterTypes[1].toString()
        val emitName = mutableClassDefBy(collectorType).methods.firstOrNull { m ->
            m.parameterTypes.size == 2 && m.returnType == "Ljava/lang/Object;"
        }?.name ?: error("Material Capsule: collector interface $collectorType has no emit method")

        // Billing purchase predicate: the only static (billing, Continuation)Object method.
        val billingClass = BillingProductsFingerprint.match().originalClassDef
        val billingPredicate = mutableClassDefBy(billingClass.type).methods.firstOrNull { m ->
            m.name != "<init>" &&
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == billingClass.type &&
                m.returnType == "Ljava/lang/Object;"
        } ?: error("Material Capsule: billing purchase predicate not found in ${billingClass.type}")

        // ── classify each anchor: STOCK / ALREADY_PATCHED / UNRECOGNIZED ───────────
        val getterInsns = getter.instructions
        val getterPatched = getterInsns.size >= 2 && getterInsns[0].isSgetBooleanTrue() &&
            getterInsns[1].opcode == Opcode.RETURN_OBJECT
        val getterStock = getterInsns.firstOrNull()?.opcode == Opcode.INSTANCE_OF

        val setterInsns = setter.instructions
        val p1Register = (setter.implementation?.registerCount ?: 0) - setter.parameterTypes.size
        val setterPatched = setterInsns.firstOrNull()?.let { insn ->
            isConst4(insn, 1, p1Register)
        } == true
        val setterStock = setterInsns.firstOrNull()?.opcode == Opcode.INSTANCE_OF

        val collectInsns = collect.instructions
        val collectPatched = collectInsns.size >= 2 &&
            collectInsns[0].isSgetBooleanTrue() &&
            collectInsns[1].opcode == Opcode.INVOKE_INTERFACE &&
            (collectInsns[1] as? ReferenceInstruction)?.reference.let { ref ->
                ref is MethodReference && ref.definingClass == collectorType &&
                    ref.name == emitName && ref.parameterTypes.size == 2
            }
        val collectStock = collectInsns.firstOrNull()?.opcode == Opcode.IGET

        val billingInsns = billingPredicate.instructions
        val billingPatched = billingInsns.size >= 2 &&
            billingInsns[0].isSgetBooleanTrue() && billingInsns[1].opcode == Opcode.RETURN_OBJECT
        val billingStock = billingInsns.firstOrNull()?.opcode == Opcode.INVOKE_VIRTUAL

        val anchors = linkedMapOf(
            "store read ${storeClass.type}" to anchorState(getterStock, getterPatched),
            "store write ${storeClass.type}" to anchorState(setterStock, setterPatched),
            "flow source $lambdaType" to anchorState(collectStock, collectPatched),
            "billing predicate ${billingClass.type}" to anchorState(billingStock, billingPatched),
        )
        if (planPatchPass(PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@execute

        // ── apply (stock anchors only) ──────────────────────────────────────────────
        if (!getterPatched) {
            getter.addInstructions(0, TRUE_RETURN)
        }
        if (!setterPatched) {
            setter.addInstructions(0, "const/4 p1, 0x1")
        }
        if (!collectPatched) {
            collect.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    invoke-interface {p1, v0, p2}, $collectorType->$emitName(Ljava/lang/Object;$contType)Ljava/lang/Object;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        if (!billingPatched) {
            billingPredicate.addInstructions(0, TRUE_RETURN)
        }
    }
}
