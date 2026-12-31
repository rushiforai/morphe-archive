// Portions derived from zeldrisho/morphe-patches (GPL-3.0):
// patches/src/main/kotlin/com/zeldrisho/patches/zalo/{backup,microg}/
// Modified by Nezumi-2711 on <2026-10-20>: merged into a single patch, ...

package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private val driveCompatibility = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(AppTarget(version = "26.12.01")),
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
private const val RESTORE_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountMediaRestoreView;"
private const val ON_ACTIVITY_RESULT = "onActivityResult(IILandroid/content/Intent;)V"

/** Every Drive screen that asks for Contacts and handles the answer. */
private val CONTACTS_PERMISSION_VIEWS = listOf(
    MANAGE_VIEW, RESTORE_VIEW, ZCLOUD_LOGIN_SHEET,
    "Lcom/zing/zalo/ui/backuprestore/intro/BackupRestoreIntroView;",
    "Lcom/zing/zalo/ui/backuprestore/syncmessage/SyncRestoreExplainContactPermissionView;",
)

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

/** Replaces the const-string at [index] with the result of the extension's `MicroG.[getter]()`. */
private fun replaceString(method: MutableMethod, index: Int, register: Int, getter: String) {
    method.replaceInstruction(index, "invoke-static {}, $MICROG->$getter()Ljava/lang/String;")
    method.addInstructions(index + 1, "move-result-object v$register")
}

// Both methods take the e-mail Zalo asks for (or null); the picker preselects it.
private fun replaceAccountPicker(method: MutableMethod, contextOwner: String) = replaceBody(method, 10, """
    const/4 v0, 0x1
    new-array v3, v0, [Ljava/lang/String;
    const/4 v1, 0x0
    const/4 v2, 0x0
    invoke-static {}, $MICROG->accountType()Ljava/lang/String;
    move-result-object v4
    aput-object v4, v3, v1
    invoke-static {p1}, $MICROG_SUPPORT->requestedAccount(Ljava/lang/String;)Landroid/accounts/Account;
    move-result-object v1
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

private val driveMicroGManifest = patch{
    compatibleWith(driveCompatibility)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            // microG 8 still reads the metadata names of microG 7.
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
val replaceGoogleServicesMicroGPatch = patch(
    name = "Replace Google services via microG",
    description = "Uses microG for Google Drive photo backup, without asking for Contacts. Requires microG 7 or newer.",
    default = true,
) {
    category("Backup & export")

    // A root mount keeps Zalo's own signature, so Google's services work there without microG.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    compatibleWith(driveCompatibility)
    dependsOn(nativeSignaturePatch)
    dependsOn(driveMicroGManifest, browserQueriesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.REPLACE_GOOGLE_SERVICES_VIA_MICROG)
        // Google Maps through microG is part of the core, so this patch alone has it too.
        installNezumiCore()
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
            SYNC_VIEW, MANAGE_VIEW, RESTORE_VIEW,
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
                // Last to first: a replaced string becomes two instructions, which shifts the ones after it.
                original.implementation!!.instructions.toList().withIndex().reversed().forEach { (index, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    val literal = (reference as? StringReference)?.string
                    val register = (instruction as? OneRegisterInstruction)?.registerA
                    if (literal == "authAccount" && classDef.type == SYNC_VIEW && original.name == "onActivityResult") {
                        method.replaceInstruction(index, "sget-object v$register, Landroid/accounts/AccountManager;->KEY_ACCOUNT_NAME:Ljava/lang/String;")
                        counts["result"] = counts.getValue("result") + 1
                        modified += method
                    } else if (literal == "com.google.android.gms" && classDef.type in authOwners) {
                        replaceString(method, index, register!!, "packageName")
                        counts["binding"] = counts.getValue("binding") + 1
                        modified += method
                    } else if (literal == "com.google" && classDef.type in scopedAccounts + authOwners) {
                        replaceString(method, index, register!!, "accountType")
                        counts["type"] = counts.getValue("type") + 1
                        modified += method
                    }
                    val call = reference as? MethodReference
                    if (classDef.type == SYNC_VIEW && original.name == "onActivityResult" &&
                        call?.definingClass == SYNC_VIEW && call.parameterTypes == listOf("Ljava/lang/String;") && call.returnType == "V") {
                        val invoke = instruction as? FiveRegisterInstruction ?: error("Unexpected account refresh invoke")
                        check(invoke.registerCount == 2)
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
        modified += skipContactsPermission()
        modified += useAccountPickerForZCloud()
        wrapDriveTokenRefresh(DriveTokenGetter.also { check(it.matchAll(1..1).size == 1) }.method,
            DriveTokenRefresher.classDef.type, DriveTokenRefresher.method.name)
        wrapDriveGetToken(DriveTokenRefresher.method, GoogleAuthTokenService.originalClassDef)
        wrapDriveClearToken(DriveTokenRefresher.method, GoogleAccountIdProvider.classDef.type)
        bakeTokenRepository(DriveTokenGetter.originalClassDef, DriveTokenGetter.method.name)
        registerHooks(PatchId.REPLACE_GOOGLE_SERVICES_VIA_MICROG, BackupConfiguration.method, eligibility, *modified.toTypedArray(),
            DriveTokenGetter.method, DriveTokenRefresher.method)
    }
}

/**
 * The Contacts check shared by the Drive screens (and by nothing else) always passes: the system's account picker
 * needs no permission, and Android lets Zalo see an account that was picked there.
 */
private fun skipContactsPermission(): MutableMethod {
    val check = CONTACTS_PERMISSION_VIEWS.map { view ->
        val onPermissionResult = classDefBy(view).methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "[Ljava/lang/String;", "[I")
        }
        onPermissionResult.implementation!!.instructions.filter { it.opcode == Opcode.INVOKE_STATIC }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter { it.returnType == "Z" && it.parameterTypes.singleOrNull()?.toString() !in listOf(null, "Ljava/lang/String;") }
            .distinctBy { it.toString() }.single()
    }.distinctBy { it.toString() }.single()
    val method = mutableClassDefBy(check.definingClass).methods.single {
        it.name == check.name && it.returnType == "Z" && it.parameterTypes == check.parameterTypes
    }
    check(method.implementation!!.registerCount >= 2) { "Contacts check has no free register" }
    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    return method
}

/**
 * The zCloud sheet looks the account up in the account list and adds it when it is missing. Without Contacts an account
 * microG already has can be missing there, and microG refuses to add it twice, so the sheet opens the picker instead.
 */
private fun useAccountPickerForZCloud(): Set<MutableMethod> {
    val sheet = mutableClassDefBy(ZCLOUD_LOGIN_SHEET)
    val login = sheet.methods.single { m -> m.invokes { it.definingClass == "Landroid/accounts/AccountManager;" && it.name == "addAccount" } }
    val instructions = login.implementation!!.instructions.toList()
    val accountChosen = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.single {
        it.definingClass == ZCLOUD_LOGIN_SHEET && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    }.name
    val addAccount = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addAccount"
    }
    // addAccount(this, type, tokenType, features, options, activity, callback, handler)
    val first = (instructions[addAccount] as RegisterRangeInstruction).startRegister
    login.replaceInstruction(addAccount, "invoke-static/range {v${first + 4} .. v${first + 5}}, " +
        "$MICROG_SUPPORT->pickAccount(Landroid/os/Bundle;Landroid/app/Activity;)V")

    check(sheet.methods.none { it.name == "onActivityResult" }) { "The zCloud sheet handles activity results itself" }
    val onResult = ImmutableMethod(
        sheet.type, "onActivityResult",
        listOf("I", "I", "Landroid/content/Intent;").map { ImmutableMethodParameter(it, null, null) },
        "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(5),
    ).toMutable()
    onResult.addInstructionsWithLabels(0, """
        invoke-super {p0, p1, p2, p3}, ${sheet.superclass}->$ON_ACTIVITY_RESULT
        invoke-static {p1, p2, p3}, $MICROG_SUPPORT->pickedAccount(IILandroid/content/Intent;)Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :none
        invoke-virtual {p0, v0}, ${sheet.type}->$accountChosen(Ljava/lang/String;)V
        :none
        return-void
    """.trimIndent())
    sheet.methods.add(onResult)
    return setOf(login, onResult)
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

// Routes the refresher's GoogleAuthUtil.getToken calls through DriveTokenRecovery.getToken, which calls the
// original and rethrows its exception unchanged but logs the cause that Zalo's catch blocks swallow.
private fun wrapDriveGetToken(refresher: MutableMethod, authUtil: ClassDef) {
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

    // Bake the GoogleAuthUtil class, getToken overload and token-path check into the extension for the
    // failure log. The path check is optional: without it the log says path=unknown.
    val pathCheck = authUtil.methods.filter { method ->
        isStatic(method) && method.returnType == "Z" && method.parameterTypes.joinToString("") == "Landroid/content/Context;" &&
            method.implementation?.instructions?.any {
                (it as? WideLiteralInstruction)?.wideLiteral == GMS_TOKEN_API_MIN_VERSION
            } == true
    }
    bakeString("googleAuthUtilClass", authUtil.type.toJavaName())
    bakeString("googleAuthGetTokenMethod", getTokenName)
    if (pathCheck.size == 1) bakeString("googleAuthPathMethod", pathCheck.single().name)
}

private fun String.toJavaName() = removePrefix("L").removeSuffix(";").replace('/', '.')

/** Makes DriveTokenRecovery's [stub] return [value]. */
private fun bakeString(stub: String, value: String) {
    val method = mutableClassDefBy(DRIVE_TOKEN_RECOVERY).methods.single { it.name == stub && it.parameterTypes.isEmpty() }
    repeat(method.implementation!!.instructions.size) { method.implementation!!.removeInstruction(0) }
    method.addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
}

// Zalo clears a token whose last refresh failed before it fetches a new one. GoogleAuthUtil binds microG for that
// too, so a refused bind would end the refresh before getToken is reached.
private fun wrapDriveClearToken(refresher: MutableMethod, authProvider: String) {
    val calls = refresher.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == authProvider &&
            reference.parameterTypes == listOf("Landroid/content/Context;", "Ljava/lang/String;") && reference.returnType == "V"
    }
    check(calls.size == 1) { "Expected one Drive clearToken call, found ${calls.size}" }
    val (index, instruction) = calls.single()
    val invoke = instruction as FiveRegisterInstruction
    refresher.replaceInstruction(index, "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, " +
        "$DRIVE_TOKEN_RECOVERY->clearToken(Landroid/content/Context;Ljava/lang/String;)V")
}

// The repository is a singleton behind a static no-argument method of its companion class. The extension calls its
// token getter when Zalo is opened after a failed background refresh.
private fun bakeTokenRepository(repository: ClassDef, getter: String) {
    val holders = repository.staticFields.map { it.type }.distinct().filter { it.startsWith("L") }
        .mapNotNull { type -> classDefByOrNull(type) }
        .flatMap { it.methods }
        .filter { it.accessFlags and AccessFlags.STATIC.value != 0 && it.parameterTypes.isEmpty() && it.returnType == repository.type }
    check(holders.size == 1) { "Expected one Drive token repository accessor, found ${holders.size}" }
    bakeString("tokenRepositoryHolderClass", holders.single().definingClass.toJavaName())
    bakeString("tokenRepositoryHolderMethod", holders.single().name)
    bakeString("tokenGetterMethod", getter)
}
