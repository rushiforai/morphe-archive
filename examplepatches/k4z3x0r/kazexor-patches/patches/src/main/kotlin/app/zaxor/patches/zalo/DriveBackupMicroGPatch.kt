/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// Portions derived from https://github.com/zeldrisho/morphe-patches (GPL-3.0):
// patches/src/main/kotlin/com/zeldrisho/patches/zalo/{backup,microg}/
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Changes: unified Drive backup and microG-RE hooks into one patch, added Android 13-15 foreground OAuth consent recovery (#27), and integrated Aurora X0R settings.

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import org.w3c.dom.Element

private val driveCompatibility = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
)

private object BackupConfiguration : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Z"),
    filters = listOf(string("ENABLE_BACKUP_MEDIA")),
)

private object BackupEligibility : Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/zing/zalo/data/backuprestore/model/TargetBackupInfo;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty"),
        fieldAccess(definingClass = "Landroid/util/Patterns;", name = "EMAIL_ADDRESS"),
        methodCall(definingClass = "Ljava/util/regex/Matcher;", name = "matches"),
    ),
)

// GMS auth helpers are located by their string constants instead of obfuscated names.
// GoogleAuthUtil internals: binds "com.google.android.gms.auth.GetToken" and validates account types.
private object GoogleAuthTokenService : Fingerprint(
    filters = listOf(string("com.google.android.gms.auth.GetToken")),
)

// Zalo's SMLGoogleAuthProvider: builds Account(name, "com.google") to fetch the Drive account id.
private object GoogleAccountIdProvider : Fingerprint(
    filters = listOf(string("^^_account_id_^^")),
)

// Drive token refresh used by media backup: builds Account(email, "com.google") for the drive.appdata scope.
// Without the account-type rewrite microG rejects it and media backup stops with gdrive_token_invalid.
private object DriveTokenRefresher : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Check refresh Google Auth token: currToken="),
        string("com.google"),
        string("oauth2: https://www.googleapis.com/auth/drive.appdata"),
    ),
)

// Drive token getter used by every backup/restore path: reuses the cached token or calls the refresher above.
private object DriveTokenGetter : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
    filters = listOf(string("appBackupGdriveToken")),
)

private const val TYPES_LATEST = 9
private const val SYNC_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountBaseView;"
private const val MANAGE_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/ManageGoogleAccountView;"
private const val CHOOSE_ACCOUNT_SHEET = "Lcom/zing/zalo/ui/backuprestore/encryption/setup/drive/ChooseDriveAccountBS;"
private const val ZCLOUD_LOGIN_SHEET = "Lcom/zing/zalo/ui/zalocloud/migration/ZCloudDriveLoginBS;"
private fun replaceBody(method: MutableMethod, minRegisters: Int, body: String) {
    val implementation = method.implementation ?: error("Missing Drive method body")
    check(implementation.tryBlocks.isEmpty()) { "Drive method has unexpected try blocks" }
    if (implementation.registerCount < minRegisters) {
        val registerCount = MutableMethodImplementation::class.java.getDeclaredField("registerCount")
        registerCount.isAccessible = true
        registerCount.setInt(implementation, minRegisters)
    }
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    method.addInstructionsWithLabels(0, body)
}

private fun replaceAccountPicker(method: MutableMethod, contextOwner: String) = replaceBody(method, 10, """
    const/4 v0, 0x1
    new-array v3, v0, [Ljava/lang/String;
    const/4 v1, 0x0
    const/4 v2, 0x0
    const-string v4, "app.revanced"
    aput-object v4, v3, v1
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/4 v6, 0x0
    const/4 v7, 0x0
    invoke-static/range {v1 .. v7}, Landroid/accounts/AccountManager;->newChooseAccountIntent(Landroid/accounts/Account;Ljava/util/List;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/content/Intent;
    move-result-object v0
    invoke-virtual {p0}, $contextOwner->getContext()Landroid/content/Context;
    move-result-object v2
    check-cast v2, Landroid/app/Activity;
    invoke-static {v2}, $MICROG_SUPPORT->checkGmsCore(Landroid/app/Activity;)Z
    move-result v1
    if-eqz v1, :microg_missing
    const/16 v1, 0x3eb
    invoke-virtual {v2, v0, v1}, Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V
    :microg_missing
    return-void
""".trimIndent())

internal val driveMicroGManifest = patch{
    compatibleWith(driveCompatibility)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val queries = document.manifestQueries()
            for (pkg in listOf("app.revanced.android.gms")) {
                if ((0 until queries.childNodes.length).none {
                        val node = queries.childNodes.item(it) as? Element
                        node?.tagName == "package" && node.getAttribute("android:name") == pkg
                    }) {
                    queries.appendChild(document.createElement("package").apply {
                        setAttribute("android:name", pkg)
                    })
                }
            }
            val metadata = mapOf(
                "app.revanced.android.gms.SPOOFED_PACKAGE_NAME" to "com.zing.zalo",
                "app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE" to STOCK_ZALO_CERT,
            )
            metadata.forEach { (name, value) ->
                val entries = (0 until application.childNodes.length).map { application.childNodes.item(it) }
                    .filterIsInstance<Element>().filter {
                        it.tagName == "meta-data" && it.getAttribute("android:name") == name
                    }
                check(entries.size <= 1 && (entries.isEmpty() || entries.single().getAttribute("android:value") == value)) {
                    "Conflicting microG identity metadata: $name"
                }
                if (entries.isEmpty()) application.appendChild(document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                })
            }
        }
    }
}

private const val STOCK_ZALO_CERT =
    "3082019d30820106a00302010202044f178971300d06092a864886f70d010105050030133111300f060355040313087a" +
        "696e6774616c6b301e170d3132303131393033303933375a170d3337303131323033303933375a30133111300f060355" +
        "040313087a696e6774616c6b30819f300d06092a864886f70d010101050003818d0030818902818100d8dc86eeaccd8d" +
        "7fe722391a3a1ae034082b24af0ca63244d2ff12cc9fda4d6a9c1bdff5c587c648ac3e99e54852ca52cee01203cb99f5" +
        "94593ab1e023bcd8a6be9b1e056c3de73631c56f85f5ed8576e850f67ddbca000b5338481df238a0d27c293b9e28b69a" +
        "ce24c9c9263063223832094c85201001b7be7f2107a452835f0203010001300d06092a864886f70d0101050500038181" +
        "00aebd8af27fc3178b6082d1db7a5f66aad1db55c823145c5dd21fe721e229f90b7702738654432b5c5e8667f4995e9d" +
        "206adb7d26c3db70f2c971638d44b762416df5d510a08526ed91fdd1c1e8e6751d8832ec32154c11680e647e605c0e86" +
        "12702c70524324a611424c69c4d3e43a2756551eec5f4e4de966331194c74484a1"

private fun enableDriveMediaBackup(method: MutableMethod) {
    val instructions = method.implementation!!.instructions.toList()
    val keys = instructions.indices.filter { index ->
        (instructions[index] as? ReferenceInstruction)?.reference.let { it as? StringReference }
            ?.string == "ENABLE_BACKUP_MEDIA"
    }
    check(keys.size == 1) { "Expected one ENABLE_BACKUP_MEDIA key" }
    val index = keys.single()
    val keyRegister = (instructions[index] as OneRegisterInstruction).registerA
    val invoke = instructions.getOrNull(index + 1) as? FiveRegisterInstruction
        ?: error("Backup flag setter is not a fixed-register invoke")
    val reference = (invoke as? ReferenceInstruction)?.reference as? MethodReference
    check(invoke.opcode == Opcode.INVOKE_STATIC && invoke.registerCount == 3 &&
        invoke.registerC == keyRegister && invoke.registerD != invoke.registerE &&
        reference?.parameterTypes == listOf("Ljava/lang/String;", "Z", "Z") && reference.returnType == "V") {
        "Unexpected backup flag setter"
    }
    method.addInstructions(index + 1, "const/4 v${invoke.registerD}, 0x1")
}

private fun Method.invokes(predicate: (MethodReference) -> Boolean) =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
    } == true

@Suppress("unused")
val driveBackupMicroGPatch = patch(
    name = "Drive backup via microG",
    description = "Enable Google Drive photo backup and use microG for Drive accounts and authentication.",
    default = true,
) {
    compatibleWith(driveCompatibility)
    dependsOn(nativeSignaturePatch)
    dependsOn(driveMicroGManifest, browserQueriesPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.DRIVE_BACKUP_VIA_MICROG)
        check(BackupConfiguration.matchAll(1..1).size == 1)
        check(BackupEligibility.matchAll(1..1).size == 1)
        enableDriveMediaBackup(BackupConfiguration.method)
        val eligibility = BackupEligibility.method
        check(eligibility.implementation?.registerCount ?: 0 >= 1)
        check(eligibility.implementation!!.tryBlocks.isEmpty())
        repeat(eligibility.implementation!!.instructions.size) {
            eligibility.implementation!!.removeInstruction(0)
        }
        eligibility.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        check(GoogleAuthTokenService.matchAll(1..1).size == 1)
        check(GoogleAccountIdProvider.matchAll(1..1).size == 1)
        check(DriveTokenRefresher.matchAll(1..1).size == 1)
        val authOwners = setOf(
            GoogleAuthTokenService.classDef.type, GoogleAccountIdProvider.classDef.type, DriveTokenRefresher.classDef.type,
        )
        val scopedAccounts = setOf(
            SYNC_VIEW, MANAGE_VIEW, "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountMediaRestoreView;",
            CHOOSE_ACCOUNT_SHEET, ZCLOUD_LOGIN_SHEET,
        )
        val owners = scopedAccounts + authOwners
        // Account picker methods, found by shape: the Sync view's (String)V that calls
        // AccountManager.addAccount, and the Manage view's try-free (String)V that looks up accounts and delegates to it.
        fun isStringConsumer(m: Method) = m.parameterTypes == listOf("Ljava/lang/String;") && m.returnType == "V"
        val syncPicker = classDefBy(SYNC_VIEW).methods.single { m ->
            isStringConsumer(m) && m.invokes { it.definingClass == "Landroid/accounts/AccountManager;" && it.name == "addAccount" }
        }.name
        val managePicker = classDefBy(MANAGE_VIEW).methods.single { m ->
            isStringConsumer(m) && m.invokes { it.name == syncPicker && it.parameterTypes == listOf("Ljava/lang/String;") } &&
                m.invokes { it.name == "getAccountsByType" } && m.implementation!!.tryBlocks.isEmpty()
        }.name
        val counts = mutableMapOf("binding" to 0, "type" to 0, "picker" to 0, "refresh" to 0, "result" to 0)
        var refreshMethodName: String? = null
        val modified = LinkedHashSet<MutableMethod>()
        classDefForEach { classDef ->
            if (classDef.type !in owners) return@classDefForEach
            val mutableClass = mutableClassDefBy(classDef)
            classDef.methods.filter { it.implementation != null }.forEach { original ->
                val method = mutableClass.methods.single { it.name == original.name &&
                    it.parameterTypes == original.parameterTypes && it.returnType == original.returnType }
                val picker = (classDef.type == SYNC_VIEW && original.name == syncPicker ||
                    classDef.type == MANAGE_VIEW && original.name == managePicker) &&
                    original.parameterTypes == listOf("Ljava/lang/String;") && original.returnType == "V"
                if (picker) {
                    replaceAccountPicker(method, classDef.type)
                    counts["picker"] = counts.getValue("picker") + 1
                    modified += method
                    return@forEach
                }
                original.implementation!!.instructions.forEachIndexed { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    val literal = (reference as? StringReference)?.string
                    val register = (instruction as? OneRegisterInstruction)?.registerA
                    if (literal == "authAccount" && classDef.type == SYNC_VIEW && original.name == "onActivityResult") {
                        method.replaceInstruction(index, "sget-object v$register, Landroid/accounts/AccountManager;->KEY_ACCOUNT_NAME:Ljava/lang/String;")
                        counts["result"] = counts.getValue("result") + 1
                        modified += method
                    } else if (literal == "com.google.android.gms" && classDef.type in authOwners) {
                        method.replaceInstruction(index, "const-string v$register, \"app.revanced.android.gms\"")
                        counts["binding"] = counts.getValue("binding") + 1
                        modified += method
                    } else if (literal == "com.google" && classDef.type in scopedAccounts + authOwners) {
                        method.replaceInstruction(index, "const-string v$register, \"app.revanced\"")
                        counts["type"] = counts.getValue("type") + 1
                        modified += method
                    }
                    val call = reference as? MethodReference
                    if (classDef.type == SYNC_VIEW && original.name == "onActivityResult" &&
                        call?.definingClass == SYNC_VIEW && call.parameterTypes == listOf("Ljava/lang/String;") && call.returnType == "V") {
                        val invoke = instruction as? FiveRegisterInstruction ?: error("Unexpected account refresh invoke")
                        check(invoke.registerCount == 2)
                        refreshMethodName = call.name
                        method.replaceInstruction(index, "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, $MICROG_SUPPORT->scheduleAccountRefresh(Ljava/lang/Object;Ljava/lang/String;)V")
                        counts["refresh"] = counts.getValue("refresh") + 1
                        modified += method
                    }
                }
            }
        }
        check(counts == mapOf("binding" to 1, "type" to TYPES_LATEST, "picker" to 2, "refresh" to 1, "result" to 1)) {
            "Unexpected Zalo Drive microG targets: $counts"
        }
        // Intercept SyncGoogleAccountBaseView.onActivityResult so returning RESULT_OK from microG's
        // OAuth consent screen without KEY_ACCOUNT_NAME (or with null data Intent) recovers the
        // pending account email and completes Drive sync instead of throwing NPE or aborting (#27).
        val syncOnResult = mutableClassDefBy(SYNC_VIEW).methods.single { m ->
            m.name == "onActivityResult" &&
                m.parameterTypes == listOf("I", "I", "Landroid/content/Intent;") &&
                m.returnType == "V"
        }
        val syncOnResultImpl = checkNotNull(syncOnResult.implementation) {
            "Missing SyncGoogleAccountBaseView.onActivityResult body"
        }
        check(syncOnResultImpl.registerCount >= 5) {
            "SyncGoogleAccountBaseView.onActivityResult lacks local register v0 (regs=${syncOnResultImpl.registerCount})"
        }
        syncOnResult.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p3 }, $MICROG_SUPPORT->interceptSyncActivityResult(Ljava/lang/Object;IILandroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :zaxor_stock_sync_result
                return-void
            """.trimIndent(),
            app.morphe.patcher.util.smali.ExternalLabel("zaxor_stock_sync_result", syncOnResultImpl.instructions.first()),
        )
        modified += syncOnResult
        val resolvedRefresh = checkNotNull(refreshMethodName) { "Missing SyncGoogleAccountBaseView refresh method" }
        val microGSupport = mutableClassDefBy(MICROG_SUPPORT)
        val refreshStub = microGSupport.methods.single { it.name == "refreshMethodName" && it.parameterTypes.isEmpty() }
        repeat(refreshStub.implementation!!.instructions.size) { refreshStub.implementation!!.removeInstruction(0) }
        refreshStub.addInstructions(0, "const-string v0, \"$resolvedRefresh\"\nreturn-object v0")
        wrapDriveTokenRefresh(DriveTokenGetter.also { check(it.matchAll(1..1).size == 1) }.method,
            DriveTokenRefresher.classDef.type, DriveTokenRefresher.method.name)
        val extraAuthHooks = wrapDriveGetToken(DriveTokenRefresher.method, GoogleAuthTokenService.originalClassDef)
        registerHooks(PatchId.DRIVE_BACKUP_VIA_MICROG, BackupConfiguration.method, eligibility, *modified.toTypedArray(),
            DriveTokenGetter.method, DriveTokenRefresher.method, *extraAuthHooks.toTypedArray())
    }
}

// Routes the background token refresh through DriveTokenRecovery: retries transient failures with a forced
// refresh and posts a notification that opens microG's consent screen when user action is required.
private fun wrapDriveTokenRefresh(getter: MutableMethod, refresherType: String, refreshName: String) {
    val calls = getter.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == refresherType &&
            reference.name == refreshName && reference.parameterTypes == listOf("Ljava/lang/Object;") &&
            reference.returnType == "Ljava/lang/Object;"
    }
    check(calls.size == 1) { "Expected one Drive token refresh call, found ${calls.size}" }
    val (index, instruction) = calls.single()
    val invoke = instruction as FiveRegisterInstruction
    check(invoke.registerCount == 2) { "Unexpected Drive token refresh invoke" }
    getter.replaceInstruction(index, "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, " +
        "$DRIVE_TOKEN_RECOVERY->refresh(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
}

// GoogleAuthUtil.getToken(Context, Account, String[, Bundle]); 26.11.01 inlines the 3-arg overload into the
// refresher, which then calls the Bundle overload directly.
private val GET_TOKEN_SIGNATURES = setOf(
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;",
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;",
)

// Minimum Play services version (17895000) GoogleAuthUtil requires before using its GoogleApi token client.
private const val GMS_TOKEN_API_MIN_VERSION = 17895000L

// Minimum Play services version (8400000) GoogleAuthUtil.ensurePlayServicesAvailable checks.
private const val GMS_AUTH_AVAILABILITY_MIN_VERSION = 8400000L

// Routes the refresher's GoogleAuthUtil.getToken calls through DriveTokenRecovery.getToken, which calls the
// original and rethrows its exception unchanged but logs the cause that Zalo's catch blocks swallow.
// Also forces GoogleAuthUtil's token/clearToken path to always bind microG-RE (legacy-bind) instead of real
// com.google.android.gms, and replaces ensurePlayServicesAvailable with a microG-RE availability check (#27).
private fun wrapDriveGetToken(refresher: MutableMethod, authUtil: ClassDef): List<MutableMethod> {
    fun isStatic(m: Method) = m.accessFlags and AccessFlags.STATIC.value != 0
    val getTokens = authUtil.methods.filter {
        isStatic(it) && it.returnType == "Ljava/lang/String;" && it.parameterTypes.joinToString("") in GET_TOKEN_SIGNATURES
    }.map { it.name to it.parameterTypes.joinToString("") }.toSet()
    val calls = refresher.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == authUtil.type &&
            reference.returnType == "Ljava/lang/String;" &&
            (reference.name to reference.parameterTypes.joinToString("")) in getTokens
    }
    check(calls.size == 2) { "Expected two Drive getToken calls, found ${calls.size}" }
    val targets = calls.map { (_, instruction) ->
        ((instruction as ReferenceInstruction).reference as MethodReference).let { it.name to it.parameterTypes.joinToString("") }
    }.toSet()
    check(targets.size == 1) { "Drive getToken calls use different overloads: $targets" }
    val (getTokenName, parameters) = targets.single()
    calls.reversed().forEach { (index, instruction) ->
        val invoke = instruction as FiveRegisterInstruction
        val registers = listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF)
            .take(invoke.registerCount)
        check(invoke.registerCount == registers.size && registers.size in 3..4) { "Unexpected Drive getToken invoke" }
        refresher.replaceInstruction(index, "invoke-static {${registers.joinToString { "v$it" }}}, " +
            "$DRIVE_TOKEN_RECOVERY->getToken($parameters)Ljava/lang/String;")
    }

    val extraModified = mutableListOf<MutableMethod>()
    val mutableAuthUtil = mutableClassDefBy(authUtil.type)

    // 1. Force GoogleAuthUtil's GMS GoogleApiClient path check (17895000) to return false so both getToken()
    //    and clearToken() always bind microG-RE's GetToken service instead of real com.google.android.gms (#27).
    val pathCheck = authUtil.methods.filter { method ->
        isStatic(method) && method.returnType == "Z" && method.parameterTypes.joinToString("") == "Landroid/content/Context;" &&
            method.implementation?.instructions?.any {
                (it as? WideLiteralInstruction)?.wideLiteral == GMS_TOKEN_API_MIN_VERSION
            } == true
    }
    check(pathCheck.size == 1) { "Expected one GoogleAuthUtil GMS path check (17895000), found ${pathCheck.size}" }
    val pathCheckMethod = mutableAuthUtil.methods.single {
        it.name == pathCheck.single().name && it.parameterTypes == pathCheck.single().parameterTypes &&
            it.returnType == pathCheck.single().returnType
    }
    replaceBody(pathCheckMethod, 1, "const/4 v0, 0x0\nreturn v0")
    extraModified += pathCheckMethod

    // 2. Guard GoogleAuthUtil.ensurePlayServicesAvailable (8400000) to validate microG-RE instead of real GMS,
    //    so de-Googled / Huawei devices work cleanly while genuine missing-microG states still fail cleanly (#27).
    val availCheck = authUtil.methods.filter { method ->
        isStatic(method) && method.returnType == "V" && method.parameterTypes.joinToString("") == "Landroid/content/Context;" &&
            method.implementation?.instructions?.any {
                (it as? WideLiteralInstruction)?.wideLiteral == GMS_AUTH_AVAILABILITY_MIN_VERSION
            } == true
    }
    check(availCheck.size == 1) { "Expected one GoogleAuthUtil availability check (8400000), found ${availCheck.size}" }
    val availMethod = mutableAuthUtil.methods.single {
        it.name == availCheck.single().name && it.parameterTypes == availCheck.single().parameterTypes &&
            it.returnType == availCheck.single().returnType
    }
    val availImpl = checkNotNull(availMethod.implementation) { "Missing ensurePlayServicesAvailable body" }
    check(availImpl.registerCount >= 2) {
        "GoogleAuthUtil availability check lacks local register v0: regs=${availImpl.registerCount}"
    }
    availMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p0 }, $MICROG_SUPPORT->ensureMicroGAvailable(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :zaxor_microg_gms_fallback
            return-void
        """.trimIndent(),
        app.morphe.patcher.util.smali.ExternalLabel("zaxor_microg_gms_fallback", availImpl.instructions.first()),
    )
    extraModified += availMethod

    val recovery = mutableClassDefBy(DRIVE_TOKEN_RECOVERY)
    fun bakeString(stub: String, value: String) {
        val method = recovery.methods.single { it.name == stub && it.parameterTypes.isEmpty() }
        repeat(method.implementation!!.instructions.size) { method.implementation!!.removeInstruction(0) }
        method.addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
    }
    bakeString("googleAuthUtilClass", authUtil.type.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeString("googleAuthGetTokenMethod", getTokenName)
    bakeString("googleAuthPathMethod", pathCheck.single().name)
    return extraModified
}
