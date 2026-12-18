package me.toidicakhia.patches.gnav.integrity

import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import me.toidicakhia.patches.gnav.requireMinMatches
import me.toidicakhia.patches.gnav.stubReturnBoolean
import me.toidicakhia.patches.gnav.stubVoid
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val gnavBypassIntegrityPatch = bytecodePatch(
    name = "Disable signature & license verification",
    description = "Disables APK signing certificate verification, invalid-install redirect checks, and PairIP license verification, spoofs the release certificate for Xiaomi watch RPK/BLE and Huawei Wear Engine checks, and routes Xiaomi watch communication via Direct BLE/SPP when a direct pairing profile exists.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    val xiaomiDirectBleOption by booleanOption(
        key = "xiaomiDirectBle",
        default = true,
        title = "Use Direct BLE/SPP for Xiaomi transport",
        description = "Routes Xiaomi watch communication directly over BLE/SPP when a direct pairing profile exists, falling back to Mi Fitness XMS otherwise.",
    )

    execute {
        requireMinMatches(
            "App signature check",
            if (stubReturnBoolean(SignatureCertCheckFingerprint, true)) 1 else 0,
            minRequired = 1,
        )
        requireMinMatches(
            "Invalid install gate",
            if (stubReturnBoolean(InvalidInstallGateFingerprint, false)) 1 else 0,
            minRequired = 1,
        )

        var pairipMatched = 0
        if (stubVoid(PairipCheckLicenseFingerprint)) pairipMatched++
        if (stubVoid(PairipInitializeLicenseCheckFingerprint)) pairipMatched++
        if (stubReturnBoolean(PairipIsLocalCheckPassedFingerprint, true)) pairipMatched++
        if (stubReturnBoolean(PairipPerformLocalInstallerCheckFingerprint, true)) pairipMatched++

        requireMinMatches("PairIP license client", pairipMatched, minRequired = 2)

        val certProviderMatched = PhoneSigningCertDerFingerprint.methodOrNull
            ?.let { patchReleaseCertDer(it) } == true
        requireMinMatches(
            "Xiaomi watch signing certificate",
            if (certProviderMatched) 1 else 0,
            minRequired = 1,
        )

        var xiaomiInlineSha1Matched = 0
        XiaomiOfflinePresenceCertFingerprint.methodOrNull?.let {
            if (patchInlineXiaomiCertSha1(it)) xiaomiInlineSha1Matched++
        }
        XiaomiHandshakeCertFingerprint.methodOrNull?.let {
            if (patchInlineXiaomiCertSha1(it)) xiaomiInlineSha1Matched++
        }
        requireMinMatches("Xiaomi inline certificate SHA-1", xiaomiInlineSha1Matched, minRequired = 2)

        val huaweiWearEngineMatched = HuaweiWearEngineCertFingerprint.methodOrNull
            ?.let { patchHuaweiWearEngineFingerprint(it) } == true
        requireMinMatches(
            "Huawei Wear Engine signing fingerprint",
            if (huaweiWearEngineMatched) 1 else 0,
            minRequired = 1,
        )

        if (xiaomiDirectBleOption == true) {
            val symbols = resolveXiaomiDirectBleSymbols()
            val directBleMatched = XiaomiTransportFactoryFingerprint.methodOrNull
                ?.let { patchXiaomiDirectBleTransport(it, symbols) } == true
            requireMinMatches(
                "Xiaomi Direct BLE/SPP transport",
                if (directBleMatched) 1 else 0,
                minRequired = 1,
            )
            val lookupRewrites = patchXiaomiDirectTransportPairStoreLookups(
                mutableClassDefBy(symbols.directTransportType).methods,
                symbols,
            )
            requireMinMatches(
                "Xiaomi Direct transport pairing store lookup",
                lookupRewrites,
                minRequired = 2,
            )

            val watchPagePatched = patchXiaomiDirectWatchPageUri(
                mutableClassDefBy(symbols.directBleConfigType).methods,
            )
            requireMinMatches(
                "Xiaomi Direct watch app launch URI",
                if (watchPagePatched) 1 else 0,
                minRequired = 1,
            )

            val watchAppStatusPatched = XiaomiWatchAppStatusFingerprint.methodOrNull
                ?.let { patchXiaomiDirectWatchAppStatus(it) } == true
            requireMinMatches(
                "Xiaomi Direct watch app status",
                if (watchAppStatusPatched) 1 else 0,
                minRequired = 1,
            )

            val lifecycleSymbols = resolveXiaomiDirectLifecycleSymbols(symbols)
            val testLaunchPatched = XiaomiTestConnectionFingerprint.methodOrNull
                ?.let { patchXiaomiDirectLaunchOnTestConnection(it, symbols, lifecycleSymbols) } == true
            requireMinMatches(
                "Xiaomi Direct Test connection watch launch",
                if (testLaunchPatched) 1 else 0,
                minRequired = 1,
            )

            val autoReclaimPatched = patchXiaomiDirectSppAutoReclaim(
                mutableClassDefBy(symbols.directTransportType).methods,
                mutableClassDefBy(lifecycleSymbols.sessionCollectorType).methods,
                lifecycleSymbols,
            )
            requireMinMatches(
                "Xiaomi Direct SPP coexistence auto-reclaim",
                if (autoReclaimPatched) 1 else 0,
                minRequired = 1,
            )

            val mapSymbols = resolveXiaomiDirectMapSymbols(symbols, lifecycleSymbols)
            val velaProxyPatched = patchXiaomiDirectVelaTransportProxy(
                mutableClassDefBy(mapSymbols.velaTransportType),
                mapSymbols,
            )
            requireMinMatches(
                "Xiaomi Direct Vela map shadow proxy",
                if (velaProxyPatched) 1 else 0,
                minRequired = 1,
            )

            val directMapHooksPatched = patchXiaomiDirectTransportMapHooks(
                mutableClassDefBy(mapSymbols.directTransportType),
                mapSymbols,
            )
            requireMinMatches(
                "Xiaomi Direct transport map hooks",
                if (directMapHooksPatched) 1 else 0,
                minRequired = 1,
            )

            val mapLauncherMethod = mutableClassDefBy(mapSymbols.mapLauncherClassType).methods.singleOrNull { m ->
                m.name == mapSymbols.mapLauncherMethodName && m.parameterTypes.isEmpty() && m.returnType == "V"
            } ?: throw PatchException(
                "Missing map launcher ${mapSymbols.mapLauncherClassType}->${mapSymbols.mapLauncherMethodName}()V",
            )
            val mapLauncherPatched = patchXiaomiDirectMapLauncher(mapLauncherMethod, mapSymbols)
            requireMinMatches(
                "Xiaomi Direct map controller launcher",
                if (mapLauncherPatched) 1 else 0,
                minRequired = 1,
            )

            val mapControllerPatched = patchXiaomiDirectMapController(
                mutableClassDefBy(mapSymbols.mapControllerType).methods,
                mapSymbols,
            )
            requireMinMatches(
                "Xiaomi Direct map controller readiness",
                if (mapControllerPatched) 1 else 0,
                minRequired = 1,
            )
        }
    }
}

/**
 * Replaces the phone signing certificate lookup with the decoded release X.509 DER bytes
 * so Xiaomi `.rpk` signature block verification, installed watch-app checks, and BLE/SPP handshakes pass on re-signed builds.
 */
internal fun patchReleaseCertDer(method: MutableMethod): Boolean {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (impl.registerCount < 3) {
        throw PatchException(
            "Expected at least 3 registers in ${method.definingClass}->${method.name}, found ${impl.registerCount}",
        )
    }
    method.addInstructions(
        0,
        """
            const-string v0, "${GNAV_RELEASE_CERT_DER_BASE64}"
            const/4 v1, 0x0
            invoke-static {v0, v1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
    return true
}

/**
 * Replaces the inline `Signature.toByteArray()` -> `MessageDigest("SHA-1").digest(byte[])` result
 * in Xiaomi watch communication methods with the release certificate's 20-byte SHA-1 digest.
 */
internal fun patchInlineXiaomiCertSha1(method: MutableMethod): Boolean {
    val insns = method.implementation?.instructions
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")

    val toByteArrayIdx = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == "Landroid/content/pm/Signature;" &&
            ref.name == "toByteArray" &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "[B"
    }
    if (toByteArrayIdx < 0) {
        throw PatchException(
            "Missing Signature.toByteArray()[B in ${method.definingClass}->${method.name}",
        )
    }

    val digestIdx = ((toByteArrayIdx + 1)..minOf(toByteArrayIdx + 6, insns.lastIndex)).firstOrNull { idx ->
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == "Ljava/security/MessageDigest;" &&
            ref.name == "digest" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "[B" &&
            ref.returnType == "[B"
    } ?: throw PatchException(
        "Missing MessageDigest.digest([B)[B after Signature.toByteArray() in ${method.definingClass}->${method.name}",
    )

    val moveResultIdx = digestIdx + 1
    if (moveResultIdx > insns.lastIndex || insns[moveResultIdx].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException(
            "Expected MOVE_RESULT_OBJECT after MessageDigest.digest in ${method.definingClass}->${method.name}",
        )
    }

    val destReg = (insns[moveResultIdx] as OneRegisterInstruction).registerA
    val digestInsn = insns[digestIdx]
    val mdReg = when (digestInsn) {
        is FiveRegisterInstruction -> {
            if (digestInsn.registerCount != 2) {
                throw PatchException(
                    "Unexpected register count ${digestInsn.registerCount} for MessageDigest.digest at $digestIdx",
                )
            }
            digestInsn.registerC
        }
        is RegisterRangeInstruction -> {
            if (digestInsn.registerCount != 2) {
                throw PatchException(
                    "Unexpected range register count ${digestInsn.registerCount} for MessageDigest.digest at $digestIdx",
                )
            }
            digestInsn.startRegister
        }
        else -> throw PatchException(
            "Unsupported invoke instruction ${digestInsn.opcode} for MessageDigest.digest at $digestIdx",
        )
    }

    if (destReg >= 16 || mdReg >= 16) {
        throw PatchException(
            "Expected registers < 16 for Base64.decode injection in ${method.definingClass}->${method.name}, found dest=v$destReg, md=v$mdReg",
        )
    }
    if (destReg == mdReg) {
        throw PatchException(
            "Expected distinct registers for dest and MessageDigest in ${method.definingClass}->${method.name}, both v$destReg",
        )
    }

    method.addInstructions(
        moveResultIdx + 1,
        """
            const-string v$destReg, "${GNAV_SIGNATURE_SHA1_BASE64}"
            const/4 v$mdReg, 0x0
            invoke-static {v$destReg, v$mdReg}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
            move-result-object v$destReg
        """.trimIndent(),
    )
    return true
}
