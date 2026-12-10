package dev.betteronenote.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val ONENOTE_PACKAGE = "com.microsoft.office.onenote"
internal const val NON_ROOT_SPOOF_CLASS = "Ldev/betteronenote/extension/NonRootSpoof;"

internal val ONENOTE_COMPATIBILITY = Compatibility(
    packageName = ONENOTE_PACKAGE,
    name = "Microsoft OneNote",
    appIconColor = 0x7719AA,
    targets = listOf(
        AppTarget(version = "16.0.20625.20126"),
        AppTarget(version = "16.0.20625.20070"),
        AppTarget(version = "16.0.19725.20156"),
        AppTarget(version = null, isExperimental = true),
    ),
)

private val SUPPORTED_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64")

@Suppress("unused")
val nonRootNativePatch = rawResourcePatch(
    name = "OneNote Non-Root Native",
    description = "Patches libplat.so anti-tamper signature checks for re-signed non-root OneNote (arm64-v8a, armeabi-v7a, x86_64).",
) {
    compatibleWith(ONENOTE_COMPATIBILITY)

    execute {
        var patched = 0
        for (abi in SUPPORTED_ABIS) {
            val file = get("lib/$abi/libplat.so", copy = true)
            if (file.exists()) {
                file.writeBytes(LibPlatPatcher.patch(file.readBytes()))
                patched++
            }
        }
        if (patched == 0) {
            throw PatchException("No libplat.so found for any supported ABI")
        }
    }
}

internal val removeSharedUserIdPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.removeAttribute("android:sharedUserId")
            // Standalone arm64 20625 APKs use the 1807* versionCode track, which is lower than
            // 19725 universal/APKM builds (1808*). Normalize so in-place updates preserve user data.
            val vName = manifest.getAttribute("android:versionName")
            val vCode = manifest.getAttribute("android:versionCode").toLongOrNull() ?: 0L
            if (vName.startsWith("16.0.20625.") && vCode in 1L..1808020624L) {
                manifest.setAttribute("android:versionCode", "1808020625")
            }
        }
    }
}

internal val nonRootSignaturePatch = bytecodePatch {
    dependsOn(nonRootNativePatch, removeSharedUserIdPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Disable bundle code-transparency check (optional across APK vs APKM)
        patchConstBool("Lcom/microsoft/office/apphost/b0;", "b", listOf("Landroid/content/Context;"), false)
        patchConstBool("Lcom/microsoft/office/android/transparencyverification/a;", "n", listOf("Landroid/content/Context;"), true)

        // 2. Skip Microsoft Authenticator broker (re-signed app cannot share broker signature)
        patchConstBool("Lcom/microsoft/authentication/AadConfiguration;", "g", emptyList(), false)
        patchConstBool("Lcom/microsoft/identity/common/adal/internal/AuthenticationSettings;", "getSkipBroker", emptyList(), true)
        patchConstBool("Lcom/microsoft/identity/common/adal/internal/AuthenticationSettings;", "getUseBroker", emptyList(), false)
        patchConstBool("Lcom/microsoft/aad/adal/AuthenticationSettings;", "getSkipBroker", emptyList(), true)
        patchConstBool("Lcom/microsoft/aad/adal/AuthenticationSettings;", "getUseBroker", emptyList(), false)

        // 3. Reject broker eligibility cleanly
        findMethod(
            "Lcom/microsoft/identity/internal/broker/BrokerClient;",
            "isAuthorizationTypeSupported",
            listOf("Lcom/microsoft/identity/internal/AuthParametersInternal;", "Lcom/microsoft/identity/internal/TelemetryInternal;"),
        )?.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $NON_ROOT_SPOOF_CLASS->createBrokerRejection(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :keep_broker
                check-cast v0, Lcom/microsoft/identity/internal/BrokerEligibilityResponse;
                return-object v0
                :keep_broker
                nop
            """.trimIndent(),
        )

        // 4. Spoof PlatformAccessImpl.getCertificateHash()
        findMethod("Lcom/microsoft/authentication/internal/PlatformAccessImpl;", "getCertificateHash", emptyList())
            ?.addInstructions(
                0,
                """
                    invoke-static {}, $NON_ROOT_SPOOF_CLASS->sha256ColonHex()Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )

        // 5. Spoof MAMPackageManagement.getPackageInfo (both int and PackageInfoFlags overloads)
        for (params in listOf(
            listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;", "I"),
            listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;", "Landroid/content/pm/PackageManager\$PackageInfoFlags;"),
        )) {
            findMethod("Lcom/microsoft/intune/mam/client/content/pm/MAMPackageManagement;", "getPackageInfo", params)
                ?.let { method ->
                    val returnIndices = method.instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                        .map { it.index to (it.value as OneRegisterInstruction).registerA }
                        .reversed()
                    for ((idx, reg) in returnIndices) {
                        method.addInstructions(
                            idx,
                            """
                                invoke-static/range {v$reg .. v$reg}, $NON_ROOT_SPOOF_CLASS->spoofPackageInfo(Landroid/content/pm/PackageInfo;)Landroid/content/pm/PackageInfo;
                                move-result-object v$reg
                            """.trimIndent(),
                        )
                    }
                }
        }

        // 6. Spoof PackageHelper.getSignatures / getSha1SignatureForPackage / getSha512SignatureForPackage
        findMethod("Lcom/microsoft/identity/common/internal/broker/PackageHelper;", "getSignatures", listOf("Landroid/content/pm/PackageInfo;"))
            ?.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p0}, $NON_ROOT_SPOOF_CLASS->spoofSignatures(Landroid/content/pm/PackageInfo;)[Landroid/content/pm/Signature;
                    move-result-object v0
                    if-eqz v0, :keep_sigs
                    return-object v0
                    :keep_sigs
                    nop
                """.trimIndent(),
            )

        findMethod("Lcom/microsoft/identity/common/internal/broker/PackageHelper;", "getSha1SignatureForPackage", listOf("Ljava/lang/String;"))
            ?.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $NON_ROOT_SPOOF_CLASS->sha1ForPackage(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :keep_sha1
                    return-object v0
                    :keep_sha1
                    nop
                """.trimIndent(),
            )

        findMethod("Lcom/microsoft/identity/common/internal/broker/PackageHelper;", "getSha512SignatureForPackage", listOf("Ljava/lang/String;"))
            ?.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $NON_ROOT_SPOOF_CLASS->sha512ForPackage(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :keep_sha512
                    return-object v0
                    :keep_sha512
                    nop
                """.trimIndent(),
            )

        // 7. Spoof expansionfiles and sharedprefservice SHA-256 cert checks
        findMethod("Lcom/microsoft/office/plat/expansionfiles/b;", "e", listOf("Landroid/content/Context;"))
            ?.addInstructions(
                0,
                """
                    const/4 v1, 0x0
                    invoke-static {p0, v1}, $NON_ROOT_SPOOF_CLASS->sha256UrlArray(Landroid/content/Context;Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :keep_exp
                    return-object v0
                    :keep_exp
                    nop
                """.trimIndent(),
            )

        findMethod("Lcom/microsoft/office/plat/sharedprefservice/e;", "b", listOf("Landroid/content/Context;", "Ljava/lang/String;"))
            ?.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, $NON_ROOT_SPOOF_CLASS->sha256UrlArray(Landroid/content/Context;Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :keep_sp
                    return-object v0
                    :keep_sp
                    nop
                """.trimIndent(),
            )
    }
}

private fun BytecodePatchContext.findMethod(
    classType: String,
    methodName: String,
    params: List<String>,
) = mutableClassDefByOrNull(classType)?.methods?.firstOrNull { m ->
    m.name == methodName && m.parameterTypes.map { it.toString() } == params
}

private fun BytecodePatchContext.mutableClassDefByOrNull(classType: String) =
    runCatching { mutableClassDefBy(classType) }.getOrNull()

private fun BytecodePatchContext.patchConstBool(
    classType: String,
    methodName: String,
    params: List<String>,
    value: Boolean,
) {
    val v = if (value) "0x1" else "0x0"
    findMethod(classType, methodName, params)?.addInstructions(
        0,
        """
            const/4 v0, $v
            return v0
        """.trimIndent(),
    )
}
