package app.template.patches.fctv33

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * fctv33 3.0.324 — make the launch-time self-signature check pass on a re-signed build.
 *
 * `SplashActivity.onCreate` opens with
 *
 *     SignatureUtils.getSignature(context) -> if false: log "signature wrong", finish(), return
 *
 * and `getSignature` SHA-1s the app's first signing certificate and compares it to the constant
 * `SIGNATURE = "0AD61B69…F92F"`. Morphe re-signs its output — the Xodo patch in this repo says so in
 * as many words — so on stock behaviour that check fails and the app closes itself on launch.
 *
 * The fix is the one CRICZ, SK Tech, PlayZ, CricFy, Xodo and MX Player all use in some form:
 * neutralise the check rather than try to keep the certificate. Here it is cheap, because the whole
 * surface is one method: `getSignature` has exactly one caller (the splash screen), the `SIGNATURE`
 * field is read only by `getSignature` and by the unreferenced `SIGNATURE` getter, and
 * `getSIGNATURE()` is called from nowhere.
 *
 * `getSignature` becomes `const/4 v0, 0x1; return v0`.
 *
 * The patch is deliberately fail-closed. "Always report the signature as valid" is only safe while
 * the only thing that ever asks is a splash screen deciding whether to close the app. If a future
 * build points a licence check or a feature gate at the same method, granting it silently would be
 * worse than refusing to patch, so the reference picture is asserted before anything is rewritten.
 */
@Suppress("unused")
val fctv33SignatureCheckPatch = bytecodePatch(
    name = "Allow patched install",
    description = "Lets the app open after it has been re-signed. " +
        "Without this it closes itself on the splash screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)
    dependsOn(fctv33UniversalManifestPatch)

    execute {
        val checkMethod = SignatureCheckFingerprint.method

        // Idempotency first: this same bundle may be applied to an APK it already patched, and the
        // reference picture below no longer holds once the body has been replaced. Stock starts
        // `const/4 v0, 0x0`; ours is the two-instruction `const/4 v0, 0x1 / return v0`. Nothing is
        // renamed or wrapped, so a second run converges rather than nesting.
        if (checkMethod.returnsBooleanLiteral(1)) {
            println("fctv33: signature check already disabled — nothing to do.")
            return@execute
        }

        // ---- guard 1: the caller still exists and still gates on this method --------------------
        //
        // Fingerprinted on the splash screen's "signature wrong" log line, which appears once in the
        // APK. Its body must still call `getSignature`; if that call is gone, the check has moved and
        // stubbing this method would quietly do nothing while the app still refuses to open.
        val splashCallsCheck = SplashSignatureGuardFingerprint.method
            .implementation
            ?.instructions
            ?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == SIGNATURE_UTILS_CLASS &&
                    ref.name == "getSignature"
            }
            ?: false
        if (!splashCallsCheck) {
            throw PatchException(
                "SplashActivity.onCreate no longer calls SignatureUtils->getSignature. The " +
                    "self-check has moved; refusing to stub a method that nothing asks.",
            )
        }

        // ---- guard 0: this really is the class that pins the stock certificate ------------------
        //
        // The class and method are matched by name, which survives re-patching; that makes the proof
        // that we are looking at the right code come from the constant instead. `SignatureUtils`
        // carries `0AD61B69…` in `<clinit>` and nothing else in the APK does.
        SignatureConstantFingerprint.method

        // ---- guard 2: nothing else in the app reads the certificate -----------------------------
        //
        // Measured baseline on 3.0.324: `SIGNATURE` is read twice (once in `getSignature`, once in
        // the uncalled `getSIGNATURE`), written once in `<clinit>`, and `getSIGNATURE()` is called
        // zero times. A reader beyond that is a new consumer — a licence gate, a feature flag — and
        // blanket-approving `getSignature` would hand it an unconditional "valid".
        var fieldReads = 0
        var getterCalls = 0
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val body = method.implementation?.instructions ?: continue
                for (insn in body) {
                    val ref = (insn as? ReferenceInstruction)?.reference ?: continue
                    if (ref is FieldReference &&
                        ref.definingClass == SIGNATURE_UTILS_CLASS &&
                        ref.name == "SIGNATURE" &&
                        insn.opcode == Opcode.SGET_OBJECT
                    ) {
                        fieldReads++
                    }
                    if (ref is MethodReference &&
                        ref.definingClass == SIGNATURE_UTILS_CLASS &&
                        ref.name == "getSIGNATURE"
                    ) {
                        getterCalls++
                    }
                }
            }
        }
        val expectedFieldReads = 2
        if (fieldReads != expectedFieldReads || getterCalls != 0) {
            throw PatchException(
                "Unexpected certificate reference picture: SIGNATURE read $fieldReads time(s) " +
                    "(expected $expectedFieldReads), getSIGNATURE() called $getterCalls time(s) " +
                    "(expected 0). Something beyond the splash screen now checks the certificate; " +
                    "a blanket approval would grant it too. Re-audit before patching.",
            )
        }

        // ---- the patch ------------------------------------------------------------------------
        //
        // The body is replaced wholesale rather than edited, so neither the SDK>=28 branch
        // (`getApkContentsSigners`) nor the legacy `GET_SIGNATURES` branch nor the hex loop can leave
        // a dangling label behind.
        if (AccessFlags.ABSTRACT.isSet(checkMethod.accessFlags) ||
            AccessFlags.NATIVE.isSet(checkMethod.accessFlags)
        ) {
            throw PatchException(
                "SignatureUtils->getSignature is abstract/native in this build; nothing to rewrite.",
            )
        }

        // Register frame: p0 = this, p1 = context, one local (v0) for the return value.
        // `replaceWithCleanBody` drops the stock method wholesale and installs a fresh one under the
        // same name and descriptor, so no label from the discarded comparison path survives.
        val signatureUtils = mutableClassDefBy(SIGNATURE_UTILS_CLASS)
        val mutableCheck = signatureUtils.methods.firstOrNull { candidate ->
            candidate.name == checkMethod.name && candidate.parameterTypes == checkMethod.parameterTypes
        } ?: throw PatchException(
            "SignatureUtils->getSignature is not mutable in this build; refusing to continue.",
        )
        mutableCheck.replaceWithCleanBody(
            owner = signatureUtils,
            registerCount = 3,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """,
        )

        println(
            "fctv33: signature check disabled — getSignature() now returns true " +
                "(1 caller, no other certificate reader).",
        )
    }
}
