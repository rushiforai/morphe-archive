/*
 * Portions derived from https://github.com/zeldrisho/morphe-patches (GPL-3.0)
 * Intermediate source: https://github.com/Nezumi-2711/morphe-patches @ 10a2e203
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Nezumi-2711 combined the zeldrisho backup and microG patches on 2026-10-20.
 * KazeXor restored this intermediate credit on 2026-12-20.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val MICROG_GMS_PKG = "app.revanced.android.gms"
private const val MORPHE_GMS_PKG = "app.morphe.android.gms"
private const val EXPECTED_ACCOUNT_TYPE_REWRITES = 9

private const val SYNC_ACCOUNT_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountBaseView;"
private const val MANAGE_ACCOUNT_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/ManageGoogleAccountView;"
private const val RESTORE_MEDIA_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountMediaRestoreView;"
private const val CHOOSE_DRIVE_SHEET = "Lcom/zing/zalo/ui/backuprestore/encryption/setup/drive/ChooseDriveAccountBS;"
private const val ZCLOUD_MIGRATION_SHEET = "Lcom/zing/zalo/ui/zalocloud/migration/ZCloudDriveLoginBS;"

// Play Services version thresholds checked inside GoogleAuthUtil:
private const val GMS_TOKEN_API_MIN_VERSION = 17895000L
private const val GMS_AUTH_AVAILABILITY_MIN_VERSION = 8400000L

private const val STOCK_ZALO_CERT_HEX =
    "3082019d30820106a00302010202044f178971300d06092a864886f70d010105050030133111300f060355040313087a" +
        "696e6774616c6b301e170d3132303131393033303933375a170d3337303131323033303933375a30133111300f060355" +
        "040313087a696e6774616c6b30819f300d06092a864886f70d010101050003818d0030818902818100d8dc86eeaccd8d" +
        "7fe722391a3a1ae034082b24af0ca63244d2ff12cc9fda4d6a9c1bdff5c587c648ac3e99e54852ca52cee01203cb99f5" +
        "94593ab1e023bcd8a6be9b1e056c3de73631c56f85f5ed8576e850f67ddbca000b5338481df238a0d27c293b9e28b69a" +
        "ce24c9c9263063223832094c85201001b7be7f2107a452835f0203010001300d06092a864886f70d0101050500038181" +
        "00aebd8af27fc3178b6082d1db7a5f66aad1db55c823145c5dd21fe721e229f90b7702738654432b5c5e8667f4995e9d" +
        "206adb7d26c3db70f2c971638d44b762416df5d510a08526ed91fdd1c1e8e6751d8832ec32154c11680e647e605c0e86" +
        "12702c70524324a611424c69c4d3e43a2756551eec5f4e4de966331194c74484a1"

private val SUPPORTED_GET_TOKEN_PARAMS = setOf(
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;",
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;",
)

private object MediaBackupConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Z"),
    filters = listOf(string("ENABLE_BACKUP_MEDIA")),
)

private object TargetBackupEligibilityFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/zing/zalo/data/backuprestore/model/TargetBackupInfo;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty"),
        fieldAccess(definingClass = "Landroid/util/Patterns;", name = "EMAIL_ADDRESS"),
        methodCall(definingClass = "Ljava/util/regex/Matcher;", name = "matches"),
    ),
)

private object GmsGetTokenUtilFingerprint : Fingerprint(
    filters = listOf(string("com.google.android.gms.auth.GetToken")),
)

private object SmlAccountIdProviderFingerprint : Fingerprint(
    filters = listOf(string("^^_account_id_^^")),
)

private object DriveOAuthRefresherFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Check refresh Google Auth token: currToken="),
        string("com.google"),
        string("oauth2: https://www.googleapis.com/auth/drive.appdata"),
    ),
)

private object DriveTokenAccessorFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
    filters = listOf(string("appBackupGdriveToken")),
)

private fun overwriteCleanMethodBody(method: MutableMethod, smaliBody: String) {
    val impl = checkNotNull(method.implementation) { "Missing implementation for ${method.definingClass}->${method.name}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in ${method.definingClass}->${method.name}" }
    check(impl.registerCount >= 1) { "Method ${method.definingClass}->${method.name} has zero registers" }
    repeat(impl.instructions.size) { impl.removeInstruction(0) }
    method.addInstructionsWithLabels(0, smaliBody)
}

private fun Method.containsCallMatching(predicate: (MethodReference) -> Boolean): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
    } == true

internal val driveMicroGManifest = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val appEl = doc.getElementsByTagName("application").item(0) as Element
            val queriesEl = doc.manifestQueries()
            for (providerPkg in listOf(MICROG_GMS_PKG, MORPHE_GMS_PKG)) {
                val exists = (0 until queriesEl.childNodes.length).any { idx ->
                    val el = queriesEl.childNodes.item(idx) as? Element
                    el?.tagName == "package" && el.getAttribute("android:name") == providerPkg
                }
                if (!exists) {
                    queriesEl.appendChild(doc.createElement("package").apply {
                        setAttribute("android:name", providerPkg)
                    })
                }
            }
            val spoofEntries = linkedMapOf(
                "$MORPHE_GMS_PKG.SPOOFED_PACKAGE_NAME" to "com.zing.zalo",
                "$MORPHE_GMS_PKG.SPOOFED_PACKAGE_SIGNATURE" to STOCK_ZALO_CERT_HEX,
                "$MICROG_GMS_PKG.SPOOFED_PACKAGE_NAME" to "com.zing.zalo",
                "$MICROG_GMS_PKG.SPOOFED_PACKAGE_SIGNATURE" to STOCK_ZALO_CERT_HEX,
            )
            for ((metaKey, metaVal) in spoofEntries) {
                val existing = (0 until appEl.childNodes.length)
                    .mapNotNull { appEl.childNodes.item(it) as? Element }
                    .filter { it.tagName == "meta-data" && it.getAttribute("android:name") == metaKey }
                check(existing.size <= 1 && (existing.isEmpty() || existing.single().getAttribute("android:value") == metaVal)) {
                    "Conflicting microG spoof metadata entry: $metaKey"
                }
                if (existing.isEmpty()) {
                    appEl.appendChild(doc.createElement("meta-data").apply {
                        setAttribute("android:name", metaKey)
                        setAttribute("android:value", metaVal)
                    })
                }
            }
        }
    }
}

private fun forceEnableMediaBackupFlag(configMethod: MutableMethod) {
    val insns = configMethod.implementation!!.instructions.toList()
    val flagIndices = insns.indices.filter { idx ->
        ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == "ENABLE_BACKUP_MEDIA"
    }
    check(flagIndices.size == 1) { "Expected unique ENABLE_BACKUP_MEDIA literal, found ${flagIndices.size}" }
    val keyIdx = flagIndices.single()
    val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
    val setterInsn = insns.getOrNull(keyIdx + 1) as? FiveRegisterInstruction
        ?: error("ENABLE_BACKUP_MEDIA setter is not a FiveRegisterInstruction")
    val setterRef = (setterInsn as? ReferenceInstruction)?.reference as? MethodReference
    check(
        setterInsn.opcode == Opcode.INVOKE_STATIC &&
            setterInsn.registerCount == 3 &&
            setterInsn.registerC == keyReg &&
            setterInsn.registerD != setterInsn.registerE &&
            setterRef?.parameterTypes == listOf("Ljava/lang/String;", "Z", "Z") &&
            setterRef.returnType == "V",
    ) { "Unexpected ENABLE_BACKUP_MEDIA setter signature: $setterRef" }
    configMethod.addInstructions(keyIdx + 1, "const/4 v${setterInsn.registerD}, 0x1")
}

internal val driveBackupMicroGPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, driveMicroGManifest, browserQueriesPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.DRIVE_BACKUP_VIA_MICROG)

        check(MediaBackupConfigFingerprint.matchAll(1..1).size == 1)
        check(TargetBackupEligibilityFingerprint.matchAll(1..1).size == 1)
        check(GmsGetTokenUtilFingerprint.matchAll(1..1).size == 1)
        check(SmlAccountIdProviderFingerprint.matchAll(1..1).size == 1)
        check(DriveOAuthRefresherFingerprint.matchAll(1..1).size == 1)
        check(DriveTokenAccessorFingerprint.matchAll(1..1).size == 1)

        forceEnableMediaBackupFlag(MediaBackupConfigFingerprint.method)
        overwriteCleanMethodBody(
            TargetBackupEligibilityFingerprint.method,
            """
                if-eqz p0, :null_target
                const/4 v0, 0x1
                return v0
                :null_target
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val authOwnerTypes = setOf(
            GmsGetTokenUtilFingerprint.classDef.type,
            SmlAccountIdProviderFingerprint.classDef.type,
            DriveOAuthRefresherFingerprint.classDef.type,
        )
        val uiAccountTypes = setOf(
            SYNC_ACCOUNT_VIEW,
            MANAGE_ACCOUNT_VIEW,
            RESTORE_MEDIA_VIEW,
            CHOOSE_DRIVE_SHEET,
            ZCLOUD_MIGRATION_SHEET,
        )
        val targetOwnerTypes = authOwnerTypes + uiAccountTypes

        fun isStringVoidMethod(m: Method) = m.parameterTypes == listOf("Ljava/lang/String;") && m.returnType == "V"
        val syncPickerName = classDefBy(SYNC_ACCOUNT_VIEW).methods.single { m ->
            isStringVoidMethod(m) && m.containsCallMatching {
                it.definingClass == "Landroid/accounts/AccountManager;" && it.name == "addAccount"
            }
        }.name
        val managePickerName = classDefBy(MANAGE_ACCOUNT_VIEW).methods.single { m ->
            isStringVoidMethod(m) &&
                m.containsCallMatching { it.name == syncPickerName && it.parameterTypes == listOf("Ljava/lang/String;") } &&
                m.containsCallMatching { it.name == "getAccountsByType" } &&
                m.implementation!!.tryBlocks.isEmpty()
        }.name

        var bindingRewrites = 0
        var typeRewrites = 0
        var pickerRewrites = 0
        var refreshRewrites = 0
        var resultKeyRewrites = 0
        var resolvedRefreshName: String? = null
        val touchedMethods = LinkedHashSet<MutableMethod>()

        classDefForEach { cls ->
            if (cls.type !in targetOwnerTypes) return@classDefForEach
            val mutCls = mutableClassDefBy(cls)
            for (orig in cls.methods) {
                val origImpl = orig.implementation ?: continue
                val mut = mutCls.methods.single {
                    it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                }
                val isPicker = (
                    (cls.type == SYNC_ACCOUNT_VIEW && orig.name == syncPickerName) ||
                        (cls.type == MANAGE_ACCOUNT_VIEW && orig.name == managePickerName)
                    ) && isStringVoidMethod(orig)
                if (isPicker) {
                    // Clean zero-register-bloat delegation to ZaloMicroGSupport.openAccountPicker(this)
                    overwriteCleanMethodBody(
                        mut,
                        """
                            invoke-static/range { p0 .. p0 }, $MICROG_SUPPORT->openAccountPicker(Ljava/lang/Object;)V
                            return-void
                        """.trimIndent(),
                    )
                    pickerRewrites++
                    touchedMethods += mut
                    continue
                }
                // Process from the end so inserting move-result-object cannot shift a pending site.
                for ((idx, insn) in origImpl.instructions.withIndex().toList().asReversed()) {
                    val ref = (insn as? ReferenceInstruction)?.reference
                    val str = (ref as? StringReference)?.string
                    val reg = (insn as? OneRegisterInstruction)?.registerA
                    if (str != null && reg != null) {
                        when {
                            str == "authAccount" && cls.type == SYNC_ACCOUNT_VIEW && orig.name == "onActivityResult" -> {
                                mut.replaceInstruction(
                                    idx,
                                    "sget-object v$reg, Landroid/accounts/AccountManager;->KEY_ACCOUNT_NAME:Ljava/lang/String;",
                                )
                                resultKeyRewrites++
                                touchedMethods += mut
                            }
                            str == "com.google.android.gms" && cls.type in authOwnerTypes -> {
                                mut.replaceInstruction(idx, "invoke-static {}, $MICROG_SUPPORT->providerPackage()Ljava/lang/String;")
                                mut.addInstructions(idx + 1, "move-result-object v$reg")
                                bindingRewrites++
                                touchedMethods += mut
                            }
                            str == "com.google" && cls.type in targetOwnerTypes -> {
                                mut.replaceInstruction(idx, "invoke-static {}, $MICROG_SUPPORT->providerAccountType()Ljava/lang/String;")
                                mut.addInstructions(idx + 1, "move-result-object v$reg")
                                typeRewrites++
                                touchedMethods += mut
                            }
                        }
                    }
                    val callRef = ref as? MethodReference
                    if (cls.type == SYNC_ACCOUNT_VIEW && orig.name == "onActivityResult" &&
                        callRef?.definingClass == SYNC_ACCOUNT_VIEW &&
                        callRef.parameterTypes == listOf("Ljava/lang/String;") &&
                        callRef.returnType == "V"
                    ) {
                        val inv = insn as? FiveRegisterInstruction ?: error("Unexpected Sync refresh invoke")
                        check(inv.registerCount == 2)
                        resolvedRefreshName = callRef.name
                        mut.replaceInstruction(
                            idx,
                            "invoke-static {v${inv.registerC}, v${inv.registerD}}, " +
                                "$MICROG_SUPPORT->scheduleAccountRefresh(Ljava/lang/Object;Ljava/lang/String;)V",
                        )
                        refreshRewrites++
                        touchedMethods += mut
                    }
                }
            }
        }

        check(
            bindingRewrites == 1 &&
                typeRewrites == EXPECTED_ACCOUNT_TYPE_REWRITES &&
                pickerRewrites == 2 &&
                refreshRewrites == 1 &&
                resultKeyRewrites == 1,
        ) {
            "Unexpected Zalo Drive microG rewrite counts: binding=$bindingRewrites type=$typeRewrites " +
                "picker=$pickerRewrites refresh=$refreshRewrites result=$resultKeyRewrites"
        }

        val syncOnActivityResult = mutableClassDefBy(SYNC_ACCOUNT_VIEW).methods.single { m ->
            m.name == "onActivityResult" &&
                m.parameterTypes == listOf("I", "I", "Landroid/content/Intent;") &&
                m.returnType == "V"
        }
        val syncImpl = checkNotNull(syncOnActivityResult.implementation) { "Missing Sync onActivityResult body" }
        check(syncImpl.registerCount >= 5) { "Sync onActivityResult lacks local v0 (regs=${syncImpl.registerCount})" }
        syncOnActivityResult.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p3 }, $MICROG_SUPPORT->interceptSyncActivityResult(Ljava/lang/Object;IILandroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :kazexor_stock_sync_result
                return-void
            """.trimIndent(),
            ExternalLabel("kazexor_stock_sync_result", syncImpl.instructions.first()),
        )
        touchedMethods += syncOnActivityResult

        bakeStringStub(MICROG_SUPPORT, "refreshMethodName", checkNotNull(resolvedRefreshName))

        interceptDriveRefreshCall(
            DriveTokenAccessorFingerprint.method,
            DriveOAuthRefresherFingerprint.classDef.type,
            DriveOAuthRefresherFingerprint.method.name,
        )
        val authUtilHooks = wireAuthUtilGuards(
            DriveOAuthRefresherFingerprint.method,
            GmsGetTokenUtilFingerprint.originalClassDef,
        )

        registerHooks(
            PatchId.DRIVE_BACKUP_VIA_MICROG,
            MediaBackupConfigFingerprint.method,
            TargetBackupEligibilityFingerprint.method,
            *touchedMethods.toTypedArray(),
            DriveTokenAccessorFingerprint.method,
            DriveOAuthRefresherFingerprint.method,
            *authUtilHooks.toTypedArray(),
        )
    }
}

private fun interceptDriveRefreshCall(accessor: MutableMethod, refresherClass: String, refresherMethod: String) {
    val hits = accessor.implementation!!.instructions.withIndex().filter { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == refresherClass &&
            ref.name == refresherMethod &&
            ref.parameterTypes == listOf("Ljava/lang/Object;") &&
            ref.returnType == "Ljava/lang/Object;"
    }
    check(hits.size == 1) { "Expected 1 Drive refresh call, found ${hits.size}" }
    val (idx, insn) = hits.single()
    val inv = insn as FiveRegisterInstruction
    check(inv.registerCount == 2) { "Unexpected Drive refresh invoke register count: ${inv.registerCount}" }
    accessor.replaceInstruction(
        idx,
        "invoke-static {v${inv.registerC}, v${inv.registerD}}, " +
            "$DRIVE_TOKEN_RECOVERY->refresh(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
    )
}

private fun wireAuthUtilGuards(refresher: MutableMethod, authUtilDef: ClassDef): List<MutableMethod> {
    fun isStatic(m: Method) = AccessFlags.STATIC.isSet(m.accessFlags)

    val validOverloads = authUtilDef.methods
        .filter { isStatic(it) && it.returnType == "Ljava/lang/String;" && it.parameterTypes.joinToString("") in SUPPORTED_GET_TOKEN_PARAMS }
        .map { it.name to it.parameterTypes.joinToString("") }
        .toSet()

    val tokenCalls = refresher.implementation!!.instructions.withIndex().filter { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC &&
            ref?.definingClass == authUtilDef.type &&
            ref.returnType == "Ljava/lang/String;" &&
            (ref.name to ref.parameterTypes.joinToString("")) in validOverloads
    }
    check(tokenCalls.size == 2) { "Expected 2 getToken calls in refresher, found ${tokenCalls.size}" }

    val uniqueOverloads = tokenCalls.map { (_, insn) ->
        ((insn as ReferenceInstruction).reference as MethodReference).let { it.name to it.parameterTypes.joinToString("") }
    }.toSet()
    check(uniqueOverloads.size == 1) { "Inconsistent getToken overloads: $uniqueOverloads" }
    val (tokenMethodName, paramSig) = uniqueOverloads.single()

    tokenCalls.reversed().forEach { (idx, insn) ->
        val inv = insn as FiveRegisterInstruction
        val regs = listOf(inv.registerC, inv.registerD, inv.registerE, inv.registerF).take(inv.registerCount)
        check(regs.size in 3..4) { "Unexpected getToken register arity: ${regs.size}" }
        refresher.replaceInstruction(
            idx,
            "invoke-static {${regs.joinToString { "v$it" }}}, " +
                "$DRIVE_TOKEN_RECOVERY->getToken($paramSig)Ljava/lang/String;",
        )
    }

    val mutatedAuthMethods = mutableListOf<MutableMethod>()
    val mutAuthUtil = mutableClassDefBy(authUtilDef.type)

    // Force GoogleAuthUtil GMS GoogleApi token path check (17895000) to false so getToken/clearToken bind microG-RE (#27).
    val pathCheckMatch = authUtilDef.methods.single { m ->
        isStatic(m) &&
            m.returnType == "Z" &&
            m.parameterTypes.joinToString("") == "Landroid/content/Context;" &&
            m.implementation?.instructions?.any { (it as? WideLiteralInstruction)?.wideLiteral == GMS_TOKEN_API_MIN_VERSION } == true
    }
    val pathCheckMethod = mutAuthUtil.methods.single {
        it.name == pathCheckMatch.name && it.parameterTypes == pathCheckMatch.parameterTypes && it.returnType == pathCheckMatch.returnType
    }
    overwriteCleanMethodBody(pathCheckMethod, "const/4 v0, 0x0\nreturn v0")
    mutatedAuthMethods += pathCheckMethod

    // Guard GoogleAuthUtil.ensurePlayServicesAvailable (8400000) via ZaloMicroGSupport.ensureMicroGAvailable (#27).
    val availMatch = authUtilDef.methods.single { m ->
        isStatic(m) &&
            m.returnType == "V" &&
            m.parameterTypes.joinToString("") == "Landroid/content/Context;" &&
            m.implementation?.instructions?.any { (it as? WideLiteralInstruction)?.wideLiteral == GMS_AUTH_AVAILABILITY_MIN_VERSION } == true
    }
    val availMethod = mutAuthUtil.methods.single {
        it.name == availMatch.name && it.parameterTypes == availMatch.parameterTypes && it.returnType == availMatch.returnType
    }
    val availImpl = checkNotNull(availMethod.implementation) { "Missing availability check body" }
    check(availImpl.registerCount >= 2) { "Availability check lacks local v0 (regs=${availImpl.registerCount})" }
    availMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p0 }, $MICROG_SUPPORT->ensureMicroGAvailable(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :kazexor_gms_avail_fallback
            return-void
        """.trimIndent(),
        ExternalLabel("kazexor_gms_avail_fallback", availImpl.instructions.first()),
    )
    mutatedAuthMethods += availMethod

    bakeStringStub(DRIVE_TOKEN_RECOVERY, "googleAuthUtilClass", authUtilDef.type.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeStringStub(DRIVE_TOKEN_RECOVERY, "googleAuthGetTokenMethod", tokenMethodName)
    bakeStringStub(DRIVE_TOKEN_RECOVERY, "googleAuthPathMethod", pathCheckMatch.name)
    return mutatedAuthMethods
}
