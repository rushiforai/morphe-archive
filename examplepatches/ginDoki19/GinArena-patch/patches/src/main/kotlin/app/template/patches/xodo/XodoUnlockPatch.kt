package app.template.patches.xodo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Xodo PDF — Pro unlock + tamper-check neuter.
 *
 * Two independent, individually idempotent stages:
 *
 * **A. Pro unlock** — the audited 11.4.0 mod's single functional edit:
 *
 *   Ud/n.u()Z  (= com.xodo.utilities.misc.XodoProStatus.isPro, via Kotlin @Metadata)
 *     stock:   iget-boolean vX, e:Z / if-eqz ... (loggedIn ? (q() || t()) : q())
 *     mod:     const/16 v0, 0x1 / return v0
 *
 * All 30 premium-gated consumers read this one method; no licence data is
 * forged anywhere. The obfuscated type is derived from a readable caller and
 * cross-checked against a second independent caller, with fail-closed shape
 * guards.
 *
 * **B. Tamper-check neuter** (field-verified): `util.XodoVerificationHelper`
 * (R8: fk/z, derived dynamically) digests the app's signing certificates
 * (getApkContentsSigners on SDK >= 28), compares against a zlib-embedded
 * expected hash, and on mismatch schedules a RANDOMLY-DELAYED (0–14 s)
 * native crash: AHBreakpadHelper.nativeCrash(0). On a Morphe-re-signed build
 * this fires seconds after entering the app. The verification helper class
 * carries no strings, so it is derived from the
 * `->g(Lviewer/CompleteReaderMainActivity;)V` invoke inside
 * `CompleteReaderMainActivity.onCreate` (anchored on the app-specific
 * "xodo.login://callback" OIDC scheme) and verifyXodo is turned into a
 * no-op. Without this, the unlock alone cannot survive on a re-signed build.
 */
@Suppress("unused")
val xodoUnlockPatch = bytecodePatch(
    name = "Unlock Xodo PDF Pro",
    description = "Forces XodoProStatus.isPro() to always return true, exactly like the " +
        "audited 11.4.0 mod, and neuters the hidden self-signature check that would " +
        "otherwise natively crash the re-signed app seconds after launch. Pro feature " +
        "gates unlock; signing, billing and every other component stay stock.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_XODO)

    execute {
        // =========================================================================
        // Stage A: XodoProStatus.isPro() -> true
        // =========================================================================

        // -- A1. derive XodoProStatus's obfuscated type from two independent callers
        val proType = (ProStatusCallerPreference.methodOrNull ?: throw PatchException(
            "PostUpgradeViewerProPreference caller not found (\"1GB\" anchor gone) — " +
                "Xodo renamed the upsell; re-derive the isPro() caller"
        )).deriveProStatusType("1GB")
        val priceType = (ProStatusCallerPrice.methodOrNull ?: throw PatchException(
            "Price-dialog caller not found (\"\$59.99\" anchor gone) — cross-check anchor renamed"
        )).deriveProStatusType("\$59.99")
        if (proType != priceType) {
            throw PatchException(
                "isPro() callers disagree: $proType vs $priceType — refusing to guess"
            )
        }

        // -- A2. pin the method on the derived class ----------------------------------
        val proStatusClass = mutableClassDefBy(proType)
        val proStatus = proStatusClass.virtualMethods.singleOrNull {
            it.name == "u" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException(
            "$proType: expected exactly one public final u()Z (isPro), found none or several — " +
                "method may have been renamed/inlined; re-derive"
        )
        requirePublicFinalInstance(proStatus, "$proType->u")

        // -- A3. re-patch guard FIRST (a patched u() opens const/4 v0,1 / return v0) --
        val proInsns = proStatus.implementation?.instructions?.toList()
            ?: throw PatchException("$proType->u has no code")
        val alreadyPro = proInsns.size >= 2 &&
            proInsns[0].opcode == Opcode.CONST_4 &&
            (proInsns[0] as WideLiteralInstruction).wideLiteral == 1L &&
            proInsns[1].opcode == Opcode.RETURN

        if (!alreadyPro) {
            // -- A4. pristine-shape guards (fail closed before touching anything) ----
            val first = proInsns.firstOrNull() ?: throw PatchException("$proType->u has an empty body")
            if (first.opcode != Opcode.IGET_BOOLEAN) {
                throw PatchException(
                    "$proType->u shape drifted: first instruction is ${first.opcode.name}, " +
                        "expected iget-boolean of the loggedIn flag"
                )
            }
            val field = (first as ReferenceInstruction).reference as FieldReference
            if (field.type != "Z") {
                throw PatchException("$proType->u reads a non-boolean field ($field) — shape drifted")
            }

            // -- A5. edit: const/4 v0, 1 / return v0 (unreachable stock tail, mod parity)
            if (proStatus.implementation!!.registerCount < 1) {
                throw PatchException("$proType->u has no v-register to reuse")
            }
            proStatus.addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )

            // -- A6. post-write verification ------------------------------------------
            val after = proStatus.implementation?.instructions?.toList()
                ?: throw PatchException("$proType->u lost its implementation after writing")
            if (after.size < 2 ||
                after[0].opcode != Opcode.CONST_4 ||
                (after[0] as WideLiteralInstruction).wideLiteral != 1L ||
                after[1].opcode != Opcode.RETURN
            ) {
                throw PatchException("$proType->u post-write verification failed")
            }
        }

        // =========================================================================
        // Stage B: neuter XodoVerificationHelper.verifyXodo (native tamper crash)
        // =========================================================================

        // -- B1. derive the helper type from the onCreate invoke reference -----------
        // onCreate passes `this` to a dozen same-shaped helpers, so the shape
        // filter alone is ambiguous: the discriminator is that the verification
        // helper is the ONLY candidate referencing the Breakpad native-crash
        // entry point (whole-APK census: exactly one class invokes it).
        val caller = TamperCheckCaller.methodOrNull ?: throw PatchException(
            "CompleteReaderMainActivity.onCreate not found (\"xodo.login://callback\" anchor gone)"
        )
        val impl = caller.implementation ?: throw PatchException("onCreate has no code")
        val shapeCandidates = impl.instructions.mapNotNull { insn ->
            (insn as? ReferenceInstruction)?.reference as? MethodReference
        }.filter { ref ->
            ref.returnType == "V" &&
                ref.parameterTypes == listOf(MAIN_ACTIVITY_TYPE) &&
                ref.definingClass != caller.definingClass
        }.map { it.definingClass }.toSet()
        if (shapeCandidates.isEmpty()) {
            throw PatchException("onCreate no longer invokes any verifyXodo-shaped helper — re-derive")
        }
        val tamperCandidates = shapeCandidates.filter { type ->
            classDefBy(type)?.methods?.any { method -> method.referencesBreakpadCrash() } == true
        }
        if (tamperCandidates.size != 1) {
            throw PatchException(
                "expected exactly 1 verifyXodo-shaped helper referencing $BREAKPAD_HELPER_TYPE, " +
                    "found ${tamperCandidates.size} of ${shapeCandidates.size} candidates — re-derive"
            )
        }
        val tamperType = tamperCandidates.single()

        // -- B2. pin verifyXodo on the derived class ---------------------------------
        val tamperClass = mutableClassDefBy(tamperType)
        val verifyXodo = tamperClass.virtualMethods.singleOrNull {
            it.returnType == "V" && it.parameterTypes == listOf(MAIN_ACTIVITY_TYPE)
        } ?: throw PatchException(
            "$tamperType: expected exactly one verifyXodo($MAIN_ACTIVITY_TYPE)V — shape drifted"
        )
        requirePublicFinalInstance(verifyXodo, "$tamperType->verifyXodo")

        // -- B3. re-patch guard FIRST (a neutered verifyXodo opens return-void) ------
        val tamperInsns = verifyXodo.implementation?.instructions?.toList()
            ?: throw PatchException("$tamperType->verifyXodo has no code")

        if (tamperInsns.firstOrNull()?.opcode != Opcode.RETURN_VOID) {
            // -- B4. edit: return-void head (stock tail becomes unreachable) ----------
            verifyXodo.addInstructions(0, "return-void")

            // -- B5. post-write verification ------------------------------------------
            val after = verifyXodo.implementation?.instructions?.toList()
                ?: throw PatchException("$tamperType->verifyXodo lost its implementation")
            if (after.firstOrNull()?.opcode != Opcode.RETURN_VOID) {
                throw PatchException("$tamperType->verifyXodo post-write verification failed")
            }
        }
    }
}

/** Fail-closed shape guard shared by both pinned methods. */
private fun requirePublicFinalInstance(method: MutableMethod, label: String) {
    val flags = method.accessFlags
    if (flags and AccessFlags.PUBLIC.value == 0 ||
        flags and AccessFlags.FINAL.value == 0 ||
        flags and AccessFlags.STATIC.value != 0
    ) {
        throw PatchException("$label shape drifted: access flags 0x${flags.toString(16)}")
    }
}

/** Does this method contain an invoke into the Breakpad native-crash entry point? */
private fun Method.referencesBreakpadCrash(): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == BREAKPAD_HELPER_TYPE && ref.name == "nativeCrash"
    } == true

/**
 * The single `->g(CompleteReaderMainActivity)V` invoke inside a caller method
 * defines the tamper helper's obfuscated type. [anchor] is for error messages.
 */
private fun Method.deriveProStatusType(anchor: String): String {
    val impl = implementation ?: throw PatchException("isPro caller (\"$anchor\") has no code")
    val refs = impl.instructions.mapNotNull { insn ->
        (insn as? ReferenceInstruction)?.reference as? MethodReference
    }.filter { it.name == "u" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
    if (refs.isEmpty()) {
        throw PatchException("isPro caller (\"$anchor\") no longer invokes u()Z — re-derive the anchor")
    }
    val types = refs.map { it.definingClass }.toSet()
    if (types.size != 1) {
        throw PatchException(
            "isPro caller (\"$anchor\") invokes u()Z on ${types.size} different types — ambiguous anchor"
        )
    }
    return types.single()
}
