package app.zaxor.patches.maps.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel

/** The package the Maps API key is restricted to. */
private const val GENUINE_PACKAGE = "com.google.android.apps.maps"

/**
 * SHA-1 of the certificate the key is restricted to, as Maps sends it: Google's
 * shared legacy app-signing certificate, upper-case hex without separators.
 */
private const val GENUINE_CERT = "38918A453D07199354F8B19AF05EC6562CED5788"

/** Lower-case hex variant used by XRPC ApiKeyStrategy (`BaseEncoding.base16().lowerCase()`). */
private const val GENUINE_CERT_LOWER = "38918a453d07199354f8b19af05ec6562ced5788"

internal val restoreMapDataPatch = bytecodePatch(
    description = "Lets a re-signed Maps load tiles, search and routing, by sending Google's own " +
        "package and certificate in the identity headers the Maps backend checks, and by " +
        "degrading instead of crashing when Play services rejects the re-signed app -- including " +
        "skipping a view property that fails for that reason instead of crashing the screen.",
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        // 1. Identity headers. Make whichever getter supplies each header return
        //    the genuine value. The getters are one-register methods (only
        //    `this`), so v0 is p0 — safe to overwrite because we return at once.
        val headers = IdentityHeadersFingerprint.instructionMatches
        listOf(
            headers[1] to GENUINE_PACKAGE, // X-Android-Package
            headers[3] to GENUINE_CERT,    // X-Android-Cert
        ).forEach { (supplier, genuineValue) ->
            supplier.getMethodCalled().addInstructions(
                0,
                """
                    const-string v0, "$genuineValue"
                    return-object v0
                """,
            )
        }

        // 2. SecurityException from Play services. Route that handler into the
        //    RemoteException handler, which reports the failure to the client
        //    and returns. Both handlers are found through the method's own
        //    try-table by exception type, so no obfuscated name is involved.
        GetRemoteServiceFingerprint.method.apply {
            val tryBlocks = implementation!!.tryBlocks
            fun handlerFor(type: String) = tryBlocks
                .firstOrNull { it.exceptionHandler.exceptionType == type }
                ?.exceptionHandler?.handler?.location
                ?: throw PatchException("getRemoteService has no $type handler")

            val securityHandler = handlerFor("Ljava/lang/SecurityException;")
            val degradeHandler = handlerFor("Landroid/os/RemoteException;").instruction
                ?: throw PatchException("RemoteException handler has no instruction")

            // The handler is `move-exception vX` followed by `throw vX`.
            val throwIndex = securityHandler.index + 1
            if (getInstruction(throwIndex).opcode != Opcode.THROW) {
                throw PatchException("SecurityException handler no longer just rethrows")
            }
            removeInstruction(throwIndex)
            addInstructionsWithLabels(
                throwIndex,
                "goto :degrade",
                ExternalLabel("degrade", degradeHandler),
            )
        }

        // 3. The view DSL's property binder. Its catch handler rethrows any failure
        //    to apply one property as a fatal exception; send it to the loop's
        //    increment instead, so the failing property is skipped and the rest are
        //    still applied. (Returning instead would abandon every remaining property
        //    on the view -- measurably worse: the search field never took focus.)
        //    Only the handler's first instruction is replaced; the rest of it is left
        //    behind as unreachable code, so no label moves.
        ViewPropertyBinderFingerprint.method.apply {
            val tryBlock = implementation!!.tryBlocks.singleOrNull { it.exceptionHandler.exceptionType == "Ljava/lang/Exception;" }
                ?: throw PatchException("property binder no longer has exactly one Exception handler")
            val handler = tryBlock.exceptionHandler.handler.location.index
            val increment = tryBlock.end.location.index
            val instructions = implementation!!.instructions
            if (instructions[handler].opcode != Opcode.MOVE_EXCEPTION) throw PatchException("property binder's handler no longer starts with move-exception")
            if (instructions[increment].opcode != Opcode.ADD_INT_LIT8) throw PatchException("property binder's try range is no longer followed by the loop increment")
            implementation!!.replaceInstruction(handler, BuilderInstruction10t(Opcode.GOTO, implementation!!.newLabelForIndex(increment)))
        }

        // 4. The API key. Maps reads it from the manifest of the package the
        //    X-Android-Package getter names -- Google's, after step 1 -- so it was
        //    really reading stock Maps' manifest, and with stock Maps not installed
        //    the lookup threw and the app died on start. Read it from the app's own
        //    manifest instead, as unpatched Maps does: same key, no dependency on
        //    stock Maps. Inserted ahead of the method's monitor-enter, where p1 is
        //    still the Context (the method reuses that register right after).
        ApiKeyReaderFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p1 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
                move-result-object p2
            """,
        )

        // 5. Secondary Google SDK HTTP/gRPC identity headers (Issue #9).
        //    In addition to Maps' primary gRPC interceptor (step 1), Maps bundles three secondary
        //    API-key / Firebase clients that still read the re-signed package name and signing cert
        //    directly from Context/PackageManager, causing Google API key checks to reject requests
        //    (notably Driving/Directions & sync calls under MicroG-RE or renamed packages).
        //
        // 5a. XRPC ApiKeyStrategy: spoof cert helper (lower-case SHA-1 hex) and X-Android-Package.
        check(ApiKeyStrategyCertFingerprint.matchAll(1..1).size == 1) {
            "Expected unique ApiKeyStrategyCertFingerprint match"
        }
        ApiKeyStrategyCertFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$GENUINE_CERT_LOWER"
                return-object v0
            """,
        )
        check(ApiKeyStrategyPackageFingerprint.matchAll(1..1).size == 1) {
            "Expected unique ApiKeyStrategyPackageFingerprint match"
        }
        ApiKeyStrategyPackageFingerprint.method.apply {
            val getPkgIdx = ApiKeyStrategyPackageFingerprint.instructionMatches[2].index
            val moveIdx = getPkgIdx + 1
            val moveInsn = implementation!!.instructions.getOrNull(moveIdx)
                ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
                ?: throw PatchException("ApiKeyStrategy getPackageName no longer followed by move-result-object")
            addInstructions(
                moveIdx + 1,
                """
                    const-string v${moveInsn.registerA}, "$GENUINE_PACKAGE"
                """,
            )
        }

        // 5b. Firebase Installations HTTP client: spoof X-Android-Package and X-Android-Cert right
        //     before HttpURLConnection.addRequestProperty(key, value).
        check(FirebaseInstallationsConnectionFingerprint.matchAll(1..1).size == 1) {
            "Expected unique FirebaseInstallationsConnectionFingerprint match"
        }
        FirebaseInstallationsConnectionFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            val pkgStrIdx = FirebaseInstallationsConnectionFingerprint.instructionMatches[0].index
            val certStrIdx = FirebaseInstallationsConnectionFingerprint.instructionMatches[1].index

            fun findAddProperty(afterIdx: Int, window: Int, header: String): Pair<Int, FiveRegisterInstruction> {
                val headerReg = (insns[afterIdx] as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("Firebase Installations $header const-string has no destination register")
                val end = minOf(insns.size - 1, afterIdx + window)
                for (i in (afterIdx + 1)..end) {
                    val insn = insns[i] as? FiveRegisterInstruction ?: continue
                    if (insn.registerCount != 3 || insn.registerD != headerReg) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Ljava/net/HttpURLConnection;" &&
                        ref.name == "addRequestProperty" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;")
                    ) {
                        return i to insn
                    }
                }
                throw PatchException("Firebase Installations $header addRequestProperty not found")
            }

            val (pkgAddIdx, pkgAdd) = findAddProperty(pkgStrIdx, 6, "X-Android-Package")
            val (certAddIdx, certAdd) = findAddProperty(certStrIdx, 3, "X-Android-Cert")
            if (pkgAdd.registerE == pkgAdd.registerC || pkgAdd.registerE == pkgAdd.registerD) {
                throw PatchException("Firebase Installations X-Android-Package value register aliases receiver/key")
            }
            if (certAdd.registerE == certAdd.registerC || certAdd.registerE == certAdd.registerD) {
                throw PatchException("Firebase Installations X-Android-Cert value register aliases receiver/key")
            }
            // Apply higher index first so lower index remains valid.
            check(certAddIdx > pkgAddIdx) { "Expected X-Android-Cert after X-Android-Package in Firebase Installations" }
            addInstructionsAtLabel(certAddIdx, """const-string v${certAdd.registerE}, "$GENUINE_CERT"""")
            addInstructionsAtLabel(pkgAddIdx, """const-string v${pkgAdd.registerE}, "$GENUINE_PACKAGE"""")
        }

        // 5c. Secondary API-key gRPC client: spoof X-Android-Package and X-Android-Cert directly and
        //     skip the PackageManager signature lookup (which would throw NameNotFoundException if
        //     stock com.google.android.apps.maps is not installed alongside a renamed package).
        check(SecondaryApiKeyClientFingerprint.matchAll(1..1).size == 1) {
            "Expected unique SecondaryApiKeyClientFingerprint match"
        }
        SecondaryApiKeyClientFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            val pkgStrIdx = SecondaryApiKeyClientFingerprint.instructionMatches[2].index
            val certStrIdx = SecondaryApiKeyClientFingerprint.instructionMatches[3].index

            fun findMapPut(afterIdx: Int, header: String): Pair<Int, FiveRegisterInstruction> {
                val headerReg = (insns[afterIdx] as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("Secondary API-key client $header const-string has no destination register")
                val end = minOf(insns.size - 1, afterIdx + 3)
                for (i in (afterIdx + 1)..end) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL || insn !is FiveRegisterInstruction) continue
                    if (insn.registerCount != 3 || insn.registerD != headerReg) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val params = ref.parameterTypes.map { it.toString() }
                    if (params == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") ||
                        params == listOf("Ljava/lang/String;", "Ljava/lang/String;")
                    ) {
                        return i to insn
                    }
                }
                throw PatchException("Secondary API-key client $header map put not found")
            }

            val (pkgPutIdx, pkgPut) = findMapPut(pkgStrIdx, "X-Android-Package")
            val (certPutIdx, certPut) = findMapPut(certStrIdx, "X-Android-Cert")
            if (certPutIdx <= pkgPutIdx) {
                throw PatchException("Secondary API-key client expected X-Android-Cert put after X-Android-Package put")
            }
            val pkgMethodRef = (pkgPut as ReferenceInstruction).reference as MethodReference
            val putMethodRef = (certPut as ReferenceInstruction).reference as MethodReference
            if (pkgMethodRef != putMethodRef) {
                throw PatchException("Secondary API-key client uses mismatched map put methods: $pkgMethodRef vs $putMethodRef")
            }
            val mapReg = pkgPut.registerC
            val pkgKeyReg = pkgPut.registerD
            val pkgValReg = pkgPut.registerE
            val certKeyReg = certPut.registerD
            val certValReg = certPut.registerE
            if (certPut.registerC != mapReg) {
                throw PatchException("Secondary API-key client uses different map receivers for package and cert")
            }
            if (maxOf(mapReg, pkgKeyReg, pkgValReg, certKeyReg, certValReg) >= 16) {
                throw PatchException("Secondary API-key client registers exceed invoke-virtual 4-bit range")
            }
            if (pkgValReg == mapReg || pkgValReg == pkgKeyReg || certValReg == mapReg || certValReg == certKeyReg ||
                certKeyReg == mapReg
            ) {
                throw PatchException("Secondary API-key client value/key registers alias map receiver")
            }
            // Verify no monitor acquire/release lives inside the skipped signature-lookup range.
            for (i in (pkgPutIdx + 1)..certPutIdx) {
                val op = insns[i].opcode
                if (op == Opcode.MONITOR_ENTER || op == Opcode.MONITOR_EXIT) {
                    throw PatchException("Secondary API-key client skipped region contains $op")
                }
            }
            val putMethodSig = "${putMethodRef.definingClass}->${putMethodRef.name}(" +
                putMethodRef.parameterTypes.joinToString("") { it.toString() } + ")${putMethodRef.returnType}"
            val afterCertInsn = implementation!!.instructions.getOrNull(certPutIdx + 1)
                ?: throw PatchException("Secondary API-key client missing continuation after X-Android-Cert put")
            if (afterCertInsn.opcode == Opcode.MOVE_RESULT ||
                afterCertInsn.opcode == Opcode.MOVE_RESULT_WIDE ||
                afterCertInsn.opcode == Opcode.MOVE_RESULT_OBJECT
            ) {
                throw PatchException("Secondary API-key client continuation starts with ${afterCertInsn.opcode}")
            }

            // Add continuation jump (goto/16 avoids 8-bit branch overflow) + cert put right after the
            // package put first, then spoof pkgValReg right before the package put so pkgPutIdx stays valid.
            addInstructionsWithLabels(
                pkgPutIdx + 1,
                """
                    const-string v$certKeyReg, "X-Android-Cert"
                    const-string v$certValReg, "$GENUINE_CERT"
                    invoke-virtual { v$mapReg, v$certKeyReg, v$certValReg }, $putMethodSig
                    goto/16 :after_secondary_cert
                """,
                ExternalLabel("after_secondary_cert", afterCertInsn),
            )
            addInstructionsAtLabel(pkgPutIdx, """const-string v$pkgValReg, "$GENUINE_PACKAGE"""")
        }
    }
}
