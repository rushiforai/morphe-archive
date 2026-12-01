package app.template.patches.xodo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Xodo PDF — PackageManager signature spoof (optional companion patch).
 *
 * The audited mod ships `bin.ghost.yrf` (ApkSignatureKillerEx,
 * github.com/L-JINBIN, injected as classes6.dex): it replaces the static
 * `PackageInfo.CREATOR` with a delegating Parcelable.Creator that swaps the
 * signatures array for Xodo's original 2013 certificate whenever the queried
 * package is this app, then clears PackageManager/Parcel unmarshal caches.
 * Every PackageManager.getPackageInfo(..., GET_SIGNATURES) query afterwards —
 * from Java or from native code over binder — observes the stock signature.
 * The mod wires it in by redirecting G3/b's superclass to its own Application
 * subclass, which Morphe cannot replicate (it edits existing classes only).
 *
 * This patch replicates the behaviour bytecode-only, inside the app:
 *
 *   - host: `com.google.android.gms.stats.R` — a zero-reference marker class
 *     (R constants of a GMS module whose code is dead in Xodo; full-corpus
 *     type census shows the token appears only in its own definition) — is
 *     rewritten in place into the spoofing Parcelable.Creator + installer;
 *   - trigger: one `invoke-static` prepended to `G3/b.<init>`, the earliest
 *     construction point of Xodo's Application chain — the bytecode-only
 *     equivalent of the mod's superclass redirect;
 *   - the mod's killOpen / native open() hooks are NOT replicated (they are
 *     inert in the mod too: empty args, no native hook registered).
 *
 * OFF by default: the unlock patch now neuters Xodo's self-verification
 * helper (see xodoUnlockPatch stage B), so the unlock alone no longer
 * crashes on a re-signed build. This patch remains the defence-in-depth /
 * full-mod-parity layer: it makes EVERY PackageManager signature query
 * observe the stock certificate — covering any consumer the audit did not
 * enumerate (fk/z digests were the only self-check found in 11.4.0; the
 * field test proved it was real and load-bearing, not modder insurance).
 */
@Suppress("unused")
val xodoSignatureSpoofPatch = bytecodePatch(
    name = "Spoof Xodo APK signature",
    description = "Hooks PackageManager so every signature query observes Xodo's original " +
        "certificate (bytecode-only replica of the mod's ApkSignatureKillerEx, no dex " +
        "additions). Optional — the Pro unlock works without it on 11.4.0.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_XODO)

    execute {
        val installRef = "${SPOOF_HOST_TYPE}->install()V"

        // -- 1. guards + re-patch triage (a fully patched input must be a no-op) --
        val host = SpoofHostCtor.classDefOrNull ?: throw PatchException(
            "$SPOOF_HOST_TYPE missing — re-run the zero-reference census and pick a new host"
        )
        val installPresent = host.directMethods.any { it.name == "install" }
        val hostRewritten = CREATOR_IFACE in host.interfaces

        val ctor = ApplicationChainCtor.methodOrNull ?: throw PatchException(
            "G3/b.<init> not found — Application chain renamed; re-derive (MainApplication -> Q0 -> U0 -> Jd/a -> G3/b)"
        )
        val chainClass = ApplicationChainCtor.classDefOrNull ?: throw PatchException("G3/b class not resolvable")
        if (chainClass.superclass != "Landroid/app/Application;") {
            throw PatchException(
                "G3/b no longer extends Application (super=${chainClass.superclass}) — chain drifted"
            )
        }
        val ctorInsns = ctor.implementation?.instructions?.toList()
            ?: throw PatchException("G3/b.<init> has no code")
        val alreadyTriggered = ctorInsns.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == installRef
        }
        if (hostRewritten != installPresent || alreadyTriggered != hostRewritten) {
            throw PatchException(
                "inconsistent spoof state (host=$hostRewritten, install=$installPresent, " +
                    "trigger=$alreadyTriggered) — a previous run died mid-write; re-patch from a clean APK"
            )
        }
        if (alreadyTriggered) return@execute

        // -- 2a. host census guard ------------------------------------------------
        if (host.fields.isNotEmpty() || host.virtualMethods.isNotEmpty() || host.directMethods.size != 1) {
            throw PatchException(
                "$SPOOF_HOST_TYPE is no longer a bare marker class (fields=${host.fields.size}, " +
                    "virtual=${host.virtualMethods.size}, direct=${host.directMethods.size}) — host census stale"
            )
        }

        // -- 2b. rewrite the host class into the spoof creator --------------------
        host.interfaces.add(CREATOR_IFACE)
        host.staticFields.add(
            ImmutableField(
                SPOOF_HOST_TYPE, FIELD_TARGET, "Ljava/lang/String;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                ImmutableStringEncodedValue(XODO_PACKAGE), emptySet(), emptySet(),
            ).toMutable()
        )
        host.staticFields.add(
            ImmutableField(
                SPOOF_HOST_TYPE, FIELD_PEM, "Ljava/lang/String;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                ImmutableStringEncodedValue(STOCK_CERT_PEM), emptySet(), emptySet(),
            ).toMutable()
        )
        host.staticFields.add(
            ImmutableField(
                SPOOF_HOST_TYPE, FIELD_ORIGINAL, CREATOR_IFACE,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null, emptySet(), emptySet(),
            ).toMutable()
        )
        host.staticFields.add(
            ImmutableField(
                SPOOF_HOST_TYPE, FIELD_INSTALLED, "Z",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null, emptySet(), emptySet(),
            ).toMutable()
        )

        val install = ImmutableMethod(
            SPOOF_HOST_TYPE, "install", emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        install.addInstructions(0, installBody())
        // Programmatic catch-all (the inline smali compiler silently DROPS textual
        // .catchall directives — verified: a text directive produced tries=0 in the
        // output dex). Try range = first const-class .. move-exception, handler =
        // move-exception block, so a missing hidden field on some API level degrades
        // to genuine behaviour instead of crashing Application init.
        run {
            val impl = install.implementation ?: throw PatchException("install() lost its implementation")
            val insns = impl.instructions.toList()
            val startIdx = insns.indexOfFirst { it.opcode == Opcode.CONST_CLASS }
            val handlerIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
            if (startIdx <= 0 || handlerIdx <= startIdx) {
                throw PatchException("install() body layout unexpected (tryStart=$startIdx, handler=$handlerIdx)")
            }
            impl.addCatch(
                impl.newLabelForIndex(startIdx),
                impl.newLabelForIndex(handlerIdx),
                impl.newLabelForIndex(handlerIdx),
            )
        }
        host.directMethods.add(install)

        val createFromParcel = ImmutableMethod(
            SPOOF_HOST_TYPE, "createFromParcel",
            listOf(ImmutableMethodParameter("Landroid/os/Parcel;", emptySet(), null)),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(7, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        createFromParcel.addInstructions(0, createFromParcelBody())
        host.virtualMethods.add(createFromParcel)

        val newArray = ImmutableMethod(
            SPOOF_HOST_TYPE, "newArray",
            listOf(ImmutableMethodParameter("I", emptySet(), null)),
            "[Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        newArray.addInstructions(0, newArrayBody())
        host.virtualMethods.add(newArray)

        // -- 3. trigger: call install() at the base of the Application chain ------
        ctor.addInstructions(0, "invoke-static {}, $installRef")

        // -- 4. post-write verification -------------------------------------------
        val verify = host.directMethods.firstOrNull { it.name == "install" }
            ?: throw PatchException("install() vanished after writing")
        val written = verify.implementation?.instructions?.toList().orEmpty()
        if (written.none { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getField"
            }
        ) {
            throw PatchException("$SPOOF_HOST_TYPE->install post-write verification failed")
        }
        if (verify.implementation?.tryBlocks?.size != 1) {
            throw PatchException("$SPOOF_HOST_TYPE->install catch-all did not survive the write")
        }
        val writtenTrigger = ctor.implementation?.instructions?.firstOrNull()
        if (((writtenTrigger as? ReferenceInstruction)?.reference as? MethodReference)?.toString() != installRef) {
            throw PatchException("G3/b.<init> post-write verification failed")
        }
    }
}

// ---------------------------------------------------------------------------
// Injected bodies. Straight-line bytecode; the installer is wrapped in one
// programmatic catch-all (see the addCatch block above) so a missing hidden
// field on some API level degrades to genuine behaviour instead of crashing
// Application init. Host fields: a=target package,
// b=stock cert PEM, c=saved original creator, d=installed flag.
// ---------------------------------------------------------------------------

private const val XODO_PACKAGE = "com.xodo.pdf.reader"

/** Base64 X.509 of the stock signing cert (SHA-256 4b64ff7b…b10a3), identical to the PEM embedded in the mod's killer. */
private const val STOCK_CERT_PEM =
    "MIIDmzCCAoOgAwIBAgIEBr/B+zANBgkqhkiG9w0BAQsFADB+MQswCQYDVQQGEwJDQTEZMBcGA1UECBMQQnJpdGlzaCBDb2x1bWJpYTESMBAGA1UEBxMJVmFuY291dmVyMR8wHQYDVQQKExZYb2RvIFRlY2hub2xvZ2llcyBJbmMuMR8wHQYDVQQDExZYb2RvIFRlY2hub2xvZ2llcyBJbmMuMB4XDTEzMTIyMDAxNDMxOVoXDTQ4MTIxMTAxNDMxOVowfjELMAkGA1UEBhMCQ0ExGTAXBgNVBAgTEEJyaXRpc2ggQ29sdW1iaWExEjAQBgNVBAcTCVZhbmNvdXZlcjEfMB0GA1UEChMWWG9kbyBUZWNobm9sb2dpZXMgSW5jLjEfMB0GA1UEAxMWWG9kbyBUZWNobm9sb2dpZXMgSW5jLjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAJ7kpWwD6usBaVCQ6HLXJ+pygRLV9037raNWBDf3KwZwt0pI50nqfxWppSUKf4Ig4ENLNrKsiagULUZFLbsOflaEEC5DJz+jSQbt3fbbqiS2jwIQb55xeZ6K/Ps6n8wOBtlyJz71MFCjkaL1W9IGLDwkRm7B6eTRR6uRP80UR4WQOQTX+zTHJzGp/v4cdEf4nd2sHeVHcVdfK6j6qIDyWNn0+QciM47ZNsFrAM1WJNzdiU1P9Z/FLFNz5vmk7fL5EBr5uC4sHrPL/wiHUQ9vzN/COHLUov/afDbqlZjvZ0vffGEMiKf1glMj/UuPM/7Q4XX3j8WEaSa8EHequTXkiOUCAwEAAaMhMB8wHQYDVR0OBBYEFIrpZSdy/GGp21R76LdXTq80aroGMA0GCSqGSIb3DQEBCwUAA4IBAQBxHkIZQXfQA7AuGfu+nqgJMm5alLAIYpivvLw5yaSzhk4bygC10W3TrbrrZauoz3RVmMCdy3ZFh68W1aCtRvGIXANootv8d2lEAzM0gKrkgbCup3S8y0cbFfIhnFYYzBlmEc/t3heroMtPOOjLuAkKJbpP7i/TKsny4Ie/wOcVI+Gy84GY8IhguwrFKqGP1bI2M5n4uVIa2otVPMvWxM44MvSlwDnHND0/+p7T+PY1IyBp4UjA5e4ZPM4cdmYGfvAE0rfXVxQam7M0q6sUxiaSLPcYJvYCz5nYVgMVAqkSOELUFzND+FyBo+CZjSGaNHuk+3Y8/sIH1sfA6zLtXKFQ"

private const val FIELD_TARGET = "a"
private const val FIELD_PEM = "b"
private const val FIELD_ORIGINAL = "c"
private const val FIELD_INSTALLED = "d"

private const val CREATOR_IFACE = "Landroid/os/Parcelable\$Creator;"

/**
 * Replace `PackageInfo.CREATOR` with a fresh host instance (the class itself
 * implements the creator interface), saving the original first, then mark
 * installed (before any fallible cache step — a re-run must never re-read the
 * already-hooked CREATOR as the "original") and clear the unmarshal caches.
 */
private fun installBody(): String = """
    sget-boolean v0, $SPOOF_HOST_TYPE->$FIELD_INSTALLED:Z
    if-eqz v0, :xodo_sig_go
    return-void
    :xodo_sig_go
    const/4 v0, 0x0
    const/4 v1, 0x1
    :xodo_sig_try
    const-class v2, Landroid/content/pm/PackageInfo;
    const-string v3, "CREATOR"
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getField(Ljava/lang/String;)Ljava/lang/reflect/Field;
    move-result-object v2
    invoke-virtual {v2, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    invoke-virtual {v2, v0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, $CREATOR_IFACE
    sput-object v4, $SPOOF_HOST_TYPE->$FIELD_ORIGINAL:$CREATOR_IFACE
    new-instance v4, $SPOOF_HOST_TYPE
    invoke-direct {v4}, $SPOOF_HOST_TYPE-><init>()V
    invoke-virtual {v2, v0, v4}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V
    const/4 v4, 0x1
    sput-boolean v4, $SPOOF_HOST_TYPE->$FIELD_INSTALLED:Z
    const-class v2, Landroid/content/pm/PackageManager;
    const-string v3, "sPackageInfoCache"
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;
    move-result-object v2
    invoke-virtual {v2, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    invoke-virtual {v2, v0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/util/Map;
    invoke-interface {v4}, Ljava/util/Map;->clear()V
    const-class v2, Landroid/os/Parcel;
    const-string v3, "mCreators"
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;
    move-result-object v2
    invoke-virtual {v2, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    invoke-virtual {v2, v0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/util/Map;
    invoke-interface {v4}, Ljava/util/Map;->clear()V
    const-class v2, Landroid/os/Parcel;
    const-string v3, "sPairedCreators"
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;
    move-result-object v2
    invoke-virtual {v2, v1}, Ljava/lang/reflect/Field;->setAccessible(Z)V
    invoke-virtual {v2, v0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/util/Map;
    invoke-interface {v4}, Ljava/util/Map;->clear()V
    return-void
    move-exception v5
    return-void
""".trimIndent()

/**
 * Unmarshal through the saved original creator; for this package, overwrite
 * element [0] of the signature arrays with the stock certificate — exactly
 * the audited killer's semantics (yrf$l/yrf$k):
 *
 *   1. `PackageInfo.signatures[0]` (only when the array is non-null/empty);
 *   2. on SDK >= 28, `PackageInfo.signingInfo.getApkContentsSigners()[0]` —
 *      this is the array `util.XodoVerificationHelper` digests (all public
 *      API, no reflection; getApkContentsSigners backs
 *      getSigningCertificateHistory for single-signer apps).
 *
 * Field-verified: swapping (1) alone is NOT sufficient — the 11.4.0 tamper
 * check reads (2), which is why the first revision of this patch still
 * crashed. If never installed, delegate to the (untouched) static CREATOR —
 * that path cannot recurse because the static field is only replaced after
 * [FIELD_ORIGINAL] is saved.
 */
private fun createFromParcelBody(): String = """
    sget-object v0, $SPOOF_HOST_TYPE->$FIELD_ORIGINAL:$CREATOR_IFACE
    if-eqz v0, :xodo_sig_plain
    invoke-interface {v0, p1}, $CREATOR_IFACE->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/content/pm/PackageInfo;
    iget-object v1, v0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
    sget-object v2, $SPOOF_HOST_TYPE->$FIELD_TARGET:Ljava/lang/String;
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :xodo_sig_ret
    new-instance v3, Landroid/content/pm/Signature;
    sget-object v4, $SPOOF_HOST_TYPE->$FIELD_PEM:Ljava/lang/String;
    const/4 v2, 0x0
    invoke-static {v4, v2}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
    move-result-object v4
    invoke-direct {v3, v4}, Landroid/content/pm/Signature;-><init>([B)V
    iget-object v1, v0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;
    if-eqz v1, :xodo_sig_si
    array-length v4, v1
    if-lez v4, :xodo_sig_si
    const/4 v4, 0x0
    aput-object v3, v1, v4
    :xodo_sig_si
    sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v4, 0x1c
    if-lt v1, v4, :xodo_sig_ret
    iget-object v1, v0, Landroid/content/pm/PackageInfo;->signingInfo:Landroid/content/pm/SigningInfo;
    if-eqz v1, :xodo_sig_ret
    invoke-virtual {v1}, Landroid/content/pm/SigningInfo;->getApkContentsSigners()[Landroid/content/pm/Signature;
    move-result-object v1
    if-eqz v1, :xodo_sig_ret
    array-length v4, v1
    if-lez v4, :xodo_sig_ret
    const/4 v4, 0x0
    aput-object v3, v1, v4
    :xodo_sig_ret
    return-object v0
    :xodo_sig_plain
    sget-object v0, Landroid/content/pm/PackageInfo;->CREATOR:$CREATOR_IFACE
    invoke-interface {v0, p1}, $CREATOR_IFACE->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
""".trimIndent()

private fun newArrayBody(): String = """
    new-array v0, p1, [Ljava/lang/Object;
    return-object v0
""".trimIndent()
