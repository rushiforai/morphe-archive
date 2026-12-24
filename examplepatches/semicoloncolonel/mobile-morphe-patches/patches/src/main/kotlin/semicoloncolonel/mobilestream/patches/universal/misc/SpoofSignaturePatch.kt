/*
 * "Spoof signature" — a universal patch (applies to any app).
 *
 * Adapted from Morphe's Reddit "Spoof signature" patch (GPL-3.0):
 * https://github.com/MorpheApp/morphe-patches
 * Copyright 2026 Morphe. See the NOTICE file for the GPLv3 Section 7 terms that
 * apply to Morphe contributions.
 * It in turn adapts ApkSignatureKillerEx by L-JINBIN (no license stated,
 * https://github.com/L-JINBIN/ApkSignatureKillerEx), itself from MT Manager's
 * bin.mt.signature.KillerApplication. ALL CREDIT FOR THE DESIGN GOES TO THEM.
 *
 * Morphe's own universal `all/misc/signature` patch keeps the capture-and-hook
 * logic in its morphe-patches-library
 * (https://github.com/MorpheApp/morphe-patches-library). This is an independent
 * implementation of the same idea: capture the input APK's original signing
 * certificate at build time and make the app report it to its own signature
 * checks. See SpoofSignature in the extension for the runtime side.
 *
 * Scope: this only answers the app's queries about its OWN signature, so a self
 * tamper/integrity check that expects the stock certificate passes. It does NOT
 * change the app's identity to Google, FCM, or any server (those still see the
 * re-signed certificate, or the original one through "GmsCore support"), so it
 * does not by itself restore push notifications on a de-Googled phone.
 */

package semicoloncolonel.mobilestream.patches.universal.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.privacy.smaliEscaped
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Base64

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/misc/SpoofSignature;"
private const val EXTENSION_DOTTED = "semicoloncolonel.mobilestream.extension.shared.misc.SpoofSignature"
// install() with the app's original package; install(Context) with the actual
// running package, so the spoof still matches after "Clone app" renames it.
private const val INSTALL = "$EXTENSION->install()V"
private const val INSTALL_CONTEXT = "$EXTENSION->install(Landroid/content/Context;)V"

// The app's own Application class, read from the manifest by the setup patch
// below and consumed by the main patch. Null when the app declares no custom
// Application class (the extension is set as the Application instead, and its
// static initializer installs the swap).
private var applicationClass: String? = null

// APK signing block IDs (APK Signature Scheme v3 and v3.1).
private const val SIGNATURE_SCHEME_V3_ID = 0xf05368c0.toInt()
private const val SIGNATURE_SCHEME_V31_ID = 0x1b93ad61

// Fallback for an app signed with the v3 (or v3.1) scheme only. The patcher
// derives packageMetadata.signingCertificates through ARSCLib, whose build here
// reads certificates from the v2 block alone, so a v3-only app (for example
// T-Life) surfaces no certificate and the patch would otherwise fail. This
// parses the leaf certificate straight out of the v3/v3.1 signing block,
// preferring v3.1, which carries the current certificate after a key rotation.
// Returns the DER encoding, or null if the block is absent or unparseable, so
// the caller falls back to the clear "no signing certificate" error. Reflection
// is used because the signing block is not part of the patcher's public API; any
// failure is swallowed, leaving behavior unchanged for every app that already
// yields a certificate.
private fun certificateFromV3SigningBlock(packageMetadata: Any): ByteArray? = try {
    val field = packageMetadata.javaClass.getDeclaredField("signatureBlock")
        .apply { isAccessible = true }
    val blocks = (field.get(packageMetadata) as? Iterable<*>)?.filterNotNull().orEmpty()
    val bytesById = HashMap<Int, ByteArray>()
    for (info in blocks) {
        val id = info.javaClass.getMethod("getIdValue").invoke(info) as Int
        if (id == SIGNATURE_SCHEME_V3_ID || id == SIGNATURE_SCHEME_V31_ID) {
            val bytes = info.javaClass.getMethod("getBytes").invoke(info) as ByteArray
            bytesById.putIfAbsent(id, bytes)
        }
    }
    val block = bytesById[SIGNATURE_SCHEME_V31_ID] ?: bytesById[SIGNATURE_SCHEME_V3_ID]
    block?.let(::leafCertificateOfSigningBlock)
} catch (_: Throwable) {
    null
}

// Pulls the first signer's leaf certificate (DER) out of a v3/v3.1 signing
// block. The block is [uint64 pair length][uint32 id][value]; value is a
// length-prefixed list of signers; each signer begins with its signed data,
// which is [uint32 len][digests][certificates][...]; certificates is a
// length-prefixed list of [uint32 len][DER certificate]. All lengths are
// little-endian. Returns null on any inconsistency rather than throwing.
private fun leafCertificateOfSigningBlock(block: ByteArray): ByteArray? = try {
    val buffer = ByteBuffer.wrap(block).order(ByteOrder.LITTLE_ENDIAN)
    buffer.position(8 + 4) // skip the uint64 pair length and the 4-byte block id
    buffer.int // length of the signer list
    buffer.int // length of the first signer
    buffer.int // length of the first signer's signed data
    val digestsLength = buffer.int // skip the digests list
    if (digestsLength < 0 || digestsLength > buffer.remaining()) {
        null
    } else {
        buffer.position(buffer.position() + digestsLength)
        buffer.int // length of the certificates list
        val certificateLength = buffer.int
        if (certificateLength <= 0 || certificateLength > buffer.remaining()) {
            null
        } else {
            val der = ByteArray(certificateLength)
            buffer.get(der)
            // Parse it to confirm it is a real certificate before using it.
            CertificateFactory.getInstance("X.509")
                .generateCertificate(der.inputStream()) as X509Certificate
            der
        }
    }
} catch (_: Throwable) {
    null
}

// Decides how the extension's install() reaches app start: either by naming the
// extension as the app's Application class (when there is none), or by recording
// the existing one so the main patch can inject an install() call into it.
private val spoofSignatureSetupPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val declared = application.getAttribute("android:name")
            if (declared.isNullOrBlank() || declared == "android.app.Application") {
                // No custom Application, or the framework class named explicitly
                // (which is not in the APK): set the extension as the Application.
                application.setAttribute("android:name", EXTENSION_DOTTED)
                applicationClass = null
            } else {
                // Android resolves a name beginning with a dot, or with no dot
                // at all, against the app's package (PackageParser.buildClassName).
                val pkg = packageMetadata.packageName
                val fqn = when {
                    declared.startsWith(".") -> pkg + declared
                    !declared.contains(".") -> "$pkg.$declared"
                    else -> declared
                }
                applicationClass = "L" + fqn.replace('.', '/') + ";"
            }
        }
    }
}

@Suppress("unused")
val spoofSignaturePatch = bytecodePatch(
    name = "Spoof signature",
    description = "Reports the app's original signing certificate to its own signature checks, so a self " +
        "tamper check that expects the stock certificate still passes. It does not change the app's identity " +
        "to Google or any server, so on its own it does not restore push on a de-Googled phone.",
    default = false,
) {
    category("Universal")

    dependsOn(spoofSignatureSetupPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // The original signing certificate, captured from the input APK before
        // it is re-signed, and the app's package name.
        val certificateDer = packageMetadata.signingCertificates.values
            .firstOrNull { it.isNotEmpty() }
            ?.first()
            ?.encoded
            ?: certificateFromV3SigningBlock(packageMetadata)
            ?: throw PatchException(
                "The input APK has no signing certificate to spoof. This can happen with an app signed " +
                    "with the v3 scheme only; patch the full bundle or the installed app rather than a base.apk.",
            )
        val certificateBase64 = Base64.getEncoder().encodeToString(certificateDer)
        val packageName = packageMetadata.packageName

        // Bake the captured values into the extension's stub methods.
        forEachMatchingMethod(
            { it.type == EXTENSION },
            { it.name == "targetPackageName" },
        ) { it.addInstructions(0, "const-string v0, \"${packageName.smaliEscaped()}\"\nreturn-object v0") }
        forEachMatchingMethod(
            { it.type == EXTENSION },
            { it.name == "certificateBase64" },
        ) { it.addInstructions(0, "const-string v0, \"${certificateBase64.smaliEscaped()}\"\nreturn-object v0") }

        // When the app declares no custom Application class, the extension is set
        // as the Application (see the setup patch) and its static initializer
        // installs the swap, so there is nothing to inject here.
        val appClass = applicationClass ?: return@execute

        // Otherwise run the swap from the app's own Application class by injecting
        // invoke-static calls, without touching the class hierarchy. install() is
        // idempotent. <init> (right after the super() call) is the earliest hook,
        // like RouteThroughProxyPatch. onCreate and attachBaseContext pass a valid
        // context to install(Context), which matches the app's actual running
        // package, so the spoof still applies when "Clone app" renames it.
        mutableClassDefByOrNull(appClass)
            ?: throw PatchException(
                "The app's Application class ($appClass) is not in this input, so the signature spoof " +
                    "cannot be installed. Patch the full bundle or the installed app rather than a base.apk.",
            )

        // Count real insertions, not matched methods: a matched <init> whose
        // super() call is not found inserts nothing, and onCreate may be inherited.
        var installed = 0

        forEachMatchingMethod(
            { it.type == appClass },
            { it.name == "<init>" && it.implementation != null },
        ) { method ->
            // The super() call: invoke-direct, or its /range form for a
            // constructor with many registers.
            val superCall = method.implementation!!.instructions.indexOfFirst {
                (it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "<init>"
            }
            if (superCall != -1) {
                method.addInstruction(superCall + 1, "invoke-static {}, $INSTALL")
                installed++
            }
        }

        forEachMatchingMethod(
            { it.type == appClass },
            {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                    it.implementation != null
            },
        ) {
            // /range: a 4-bit invoke cannot encode a parameter register above v15,
            // which onCreate may use, and the patcher silently drops it.
            it.addInstructions(0, "invoke-static/range { p0 .. p0 }, $INSTALL_CONTEXT")
            installed++
        }

        forEachMatchingMethod(
            { it.type == appClass },
            {
                it.name == "attachBaseContext" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                    it.returnType == "V" &&
                    it.implementation != null
            },
        ) {
            // /range, for the same reason as onCreate above.
            it.addInstructions(0, "invoke-static/range { p1 .. p1 }, $INSTALL_CONTEXT")
            installed++
        }

        if (installed == 0) {
            throw PatchException(
                "Found the Application class $appClass but could not install the signature spoof: no <init> " +
                    "with a super() call, onCreate(), or attachBaseContext(Context) to hook.",
            )
        }
    }
}
