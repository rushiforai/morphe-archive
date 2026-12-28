// Portions derived from zeldrisho/morphe-patches and Nezumi-2711/morphe-patches (GPL-3.0).

package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val TRANSFER = "Lapp/aqua/extension/zalo/backup/DriveTransfer;"
private val driveTargets = app.morphe.patcher.patch.Compatibility(
    name = "Zalo", packageName = "com.zing.zalo", apkFileType = app.morphe.patcher.patch.ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(app.morphe.patcher.patch.AppTarget(version = "26.12.02.r1")) + COMPATIBILITY_ZALO.targets,
)

// Optional bindings for the 26.12.02.r1 layout. Check the call sites, not just obfuscated names.
private fun wireTransfer(owner: ClassDef, mutable: () -> Iterable<MutableMethod>) {
    fun edit(method: Method, index: Int, call: String) {
        mutable().single { it.name == method.name && it.parameterTypes == method.parameterTypes &&
            it.returnType == method.returnType }.addInstructions(index, "invoke-static $call")
    }
    for (source in owner.methods) {
        val code = source.implementation?.instructions?.toList() ?: continue
        fun ref(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)?.reference?.toString()
        fun find(s: String) = code.indices.singleOrNull { ref(it) == s } ?: -1
        when (owner.type) {
            "Lz71;" -> {
                val start = find("Ljava/lang/Thread;->start()V")
                if (source.name == "s" && source.parameterTypes == listOf("I", "Z") &&
                    start > 0 && ref(start - 1) == "Lz71;->f:Lmlq;" &&
                    code.getOrNull(start + 1)?.opcode == Opcode.MONITOR_EXIT &&
                    code.getOrNull(start + 2)?.opcode == Opcode.RETURN) {
                    edit(source, start + 2, "{}, $TRANSFER->accepted()V")
                }
            }
            "Lg11;" -> {
                if (source.name != "D" || source.parameterTypes.isNotEmpty() ||
                    find("NEED_SHOW_SCREEN_EMPTY_BACKUP_INFO_${'$'}{UserID}") < 0) continue
                if (owner.methods.none { it.name == "W" && it.parameterTypes == listOf("I") &&
                        it.invokes { call -> call.definingClass == "Lg11;" && call.name == "X" } } ||
                    owner.methods.none { it.name == "O" && it.returnType == "Z" &&
                        it.invokes { call -> call.definingClass == "Lz71;" && call.name == "m" } }) continue
                edit(source, 0, "{p0}, $TRANSFER->attach(Ljava/lang/Object;)V")
            }
            "Lgak;" -> {
                val i = find("Li1y;->q(II)I")
                val call = code.getOrNull(i) as? FiveRegisterInstruction ?: continue
                if (source.name == "M" && source.parameterTypes == listOf("J", "J") &&
                    ref(i + 2) == "Lwc8;->a(II)V" && call.registerCount == 2) {
                    edit(source, i, "{v${call.registerD}}, $TRANSFER->progress(I)V")
                }
            }
            "Lmlq;" -> {
                val flag = find("Lqoq;->k:Z")
                if (source.name == "d" && flag >= 0 && code[flag].opcode == Opcode.IPUT_BOOLEAN &&
                    find("validToSyncMedia(): isSameAccount=") >= 0) {
                    val value = (code[flag] as OneRegisterInstruction).registerA
                    edit(source, flag + 1, "{v$value}, $TRANSFER->media(Z)V")
                }
                val sync = find("Lw5d;->f(Lqoq;Lilq;)V")
                val error = find("Lcom/zing/zalo/backuprestore/media/exception/BackupRestoreMediaException;->b:I")
                if (source.name == "y" && sync > 0 && error > sync && code[error].opcode == Opcode.IGET) {
                    val value = (code[error] as OneRegisterInstruction).registerA
                    edit(source, error + 1, "{v$value}, $TRANSFER->failure(I)V")
                    edit(source, sync + 1, "{}, $TRANSFER->returned()V")
                    edit(source, sync, "{}, $TRANSFER->syncing()V")
                }
            }
        }
    }
}

private object BackupConfiguration : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Lorg/json/JSONObject;", "Z"),
    filters = listOf(string("ENABLE_BACKUP_MEDIA")),
)

private object GoogleAuthTokenService : Fingerprint(
    filters = listOf(string("com.google.android.gms.auth.GetToken")),
)

private object GoogleAccountIdProvider : Fingerprint(
    filters = listOf(string("^^_account_id_^^")),
)

private object DriveTokenRefresher : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("Check refresh Google Auth token: currToken="),
        string("com.google"),
        string("oauth2: https://www.googleapis.com/auth/drive.appdata"),
    ),
)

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
    method.addInstructions(0, body)
}

private fun replaceAccountPicker(method: MutableMethod, contextOwner: String) = replaceBody(
    method,
    10,
    """
        invoke-virtual {p0}, $contextOwner->getContext()Landroid/content/Context;
        move-result-object v2
        check-cast v2, Landroid/app/Activity;
        invoke-static {v2}, $MICROG_SUPPORT->checkGmsCore(Landroid/app/Activity;)Z
        move-result v1
        if-eqz v1, :microg_missing
        const/4 v0, 0x1
        new-array v3, v0, [Ljava/lang/String;
        const/4 v1, 0x0
        const/4 v2, 0x0
        invoke-static {}, $MICROG_SUPPORT->accountType()Ljava/lang/String;
        move-result-object v4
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
        const/16 v1, 0x3eb
        invoke-virtual {v2, v0, v1}, Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V
        :microg_missing
        return-void
    """.trimIndent(),
)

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

private val driveMicroGManifest = patch {
    compatibleWith(driveTargets)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val queries = document.manifestQueries()
            val providers = listOf("app.morphe.android.gms", "app.revanced.android.gms")
            for (providerPackage in providers) {
                if ((0 until queries.childNodes.length).none {
                        val node = queries.childNodes.item(it) as? Element
                        node?.tagName == "package" && node.getAttribute("android:name") == providerPackage
                    }
                ) {
                    queries.appendChild(
                        document.createElement("package").apply {
                            setAttribute("android:name", providerPackage)
                        },
                    )
                }
            }
            // Both MicroG generations read the same Zalo client metadata in their own namespace.
            val metadata = buildMap {
                for (providerPackage in providers) {
                    put("$providerPackage.SPOOFED_PACKAGE_NAME", "com.zing.zalo")
                    put("$providerPackage.SPOOFED_PACKAGE_SIGNATURE", STOCK_ZALO_CERT)
                }
            }
            metadata.forEach { (name, value) ->
                val entries = (0 until application.childNodes.length).map { application.childNodes.item(it) }
                    .filterIsInstance<Element>().filter {
                        it.tagName == "meta-data" && it.getAttribute("android:name") == name
                    }
                check(entries.size <= 1 && (entries.isEmpty() || entries.single().getAttribute("android:value") == value)) {
                    "Conflicting microG identity metadata: $name"
                }
                if (entries.isEmpty()) {
                    application.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        },
                    )
                }
            }
        }
    }
}

private fun enableDriveMediaBackup(method: MutableMethod) {
    val instructions = method.implementation!!.instructions.toList()
    val keys = instructions.indices.filter { index ->
        ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == "ENABLE_BACKUP_MEDIA"
    }
    check(keys.size == 1) { "Expected one ENABLE_BACKUP_MEDIA key" }
    val index = keys.single()
    val keyRegister = (instructions[index] as OneRegisterInstruction).registerA
    val invoke = instructions.getOrNull(index + 1) as? FiveRegisterInstruction
        ?: error("Backup flag setter is not a fixed-register invoke")
    val reference = (invoke as? ReferenceInstruction)?.reference as? MethodReference
    check(
        invoke.opcode == Opcode.INVOKE_STATIC && invoke.registerCount == 3 &&
            invoke.registerC == keyRegister && invoke.registerD != invoke.registerE &&
            reference?.parameterTypes == listOf("Ljava/lang/String;", "Z", "Z") && reference.returnType == "V",
    ) {
        "Unexpected backup flag setter"
    }
    method.addInstructions(index + 1, "const/4 v${invoke.registerD}, 0x1")
}

private fun Method.invokes(predicate: (MethodReference) -> Boolean) =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
    } == true

private fun MethodReference.isBackupTextSetter() = name == "setText" && returnType == "V" &&
    parameterTypes.firstOrNull()?.toString() in listOf("Ljava/lang/CharSequence;", "Ljava/lang/String;", "I")

@Suppress("unused")
val driveBackupMicroGPatch = patch(
    name = "Drive backup via microG",
    description = "Enable Google Drive photo backup with Morphe MicroG 8 or legacy microG-RE 7.6.",
    default = true,
) {
    compatibleWith(driveTargets)
    dependsOn(nativeSignaturePatch, driveMicroGManifest, browserQueriesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        attachAquaSettings("attachDriveBackup")
        check(BackupConfiguration.matchAll(1..1).size == 1)
        enableDriveMediaBackup(BackupConfiguration.method)
        // Preserve Zalo's validation of the prior backup target, including the first-backup case.
        check(GoogleAuthTokenService.matchAll(1..1).size == 1)
        check(GoogleAccountIdProvider.matchAll(1..1).size == 1)
        check(DriveTokenRefresher.matchAll(1..1).size == 1)
        val googleAuth = GoogleAuthTokenService.classDef
        // This feature selector chooses the Play services API or the existing explicit
        // GetToken service. Keep the application's account and consent checks intact.
        val apiSelector = googleAuth.methods.singleOrNull { method ->
            method.accessFlags and AccessFlags.STATIC.value != 0 && method.returnType == "Z" &&
                method.parameterTypes == listOf("Landroid/content/Context;") &&
                method.implementation?.instructions?.any {
                    (it as? WideLiteralInstruction)?.wideLiteral == GMS_TOKEN_API_MIN_VERSION
                } == true
        }
        val authOwners = setOf(
            GoogleAuthTokenService.classDef.type,
            GoogleAccountIdProvider.classDef.type,
            DriveTokenRefresher.classDef.type,
        )
        val scopedAccounts = setOf(
            SYNC_VIEW,
            MANAGE_VIEW,
            "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountMediaRestoreView;",
            CHOOSE_ACCOUNT_SHEET,
            ZCLOUD_LOGIN_SHEET,
        )
        val owners = scopedAccounts + authOwners + "Lcom/zing/zalo/ui/ZaloLauncherActivity;"

        fun isStringConsumer(m: Method) = m.parameterTypes == listOf("Ljava/lang/String;") && m.returnType == "V"
        val syncPicker = classDefBy(SYNC_VIEW).methods.single { m ->
            isStringConsumer(m) && m.invokes {
                it.definingClass == "Landroid/accounts/AccountManager;" && it.name == "addAccount"
            }
        }.name
        val managePicker = classDefBy(MANAGE_VIEW).methods.single { m ->
            isStringConsumer(m) &&
                m.invokes { it.name == syncPicker && it.parameterTypes == listOf("Ljava/lang/String;") } &&
                m.invokes { it.name == "getAccountsByType" } &&
                m.implementation!!.tryBlocks.isEmpty()
        }.name

        val counts = mutableMapOf("binding" to 0, "type" to 0, "picker" to 0, "refresh" to 0, "result" to 0, "launch" to 0)
        var refreshMethodName: String? = null
        classDefForEach { classDef ->
            if (classDef.type == "Lz71;" || classDef.type == "Lg11;" || classDef.type == "Lgak;" || classDef.type == "Lmlq;") {
                wireTransfer(classDef) { mutableClassDefBy(classDef).methods }
            }
            // Account views also render backup status. Apply both edits in one reverse
            // pass so added diagnostics never shift the original account-hook indices.
            val backupUi = classDef.type.startsWith("Lcom/zing/zalo/ui/backuprestore/")
            val accountOwner = classDef.type in owners
            if (!accountOwner && !backupUi) return@classDefForEach
            val mutableClass by lazy { mutableClassDefBy(classDef) }
            classDef.methods.filter { it.implementation != null }.forEach { original ->
                if (!accountOwner && !original.invokes { it.isBackupTextSetter() }) return@forEach
                val method = mutableClass.methods.single {
                    it.name == original.name &&
                        it.parameterTypes == original.parameterTypes &&
                        it.returnType == original.returnType
                }
                val picker = (
                    classDef.type == SYNC_VIEW && original.name == syncPicker ||
                        classDef.type == MANAGE_VIEW && original.name == managePicker
                    ) && original.parameterTypes == listOf("Ljava/lang/String;") && original.returnType == "V"
                if (picker) {
                    replaceAccountPicker(method, classDef.type)
                    counts["picker"] = counts.getValue("picker") + 1
                    return@forEach
                }
                // A provider call uses two instructions. Walk backwards to preserve original offsets.
                val originalCode = original.implementation!!.instructions.toList()
                for (index in originalCode.indices.reversed()) {
                    val instruction = originalCode[index]
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    if (accountOwner && classDef.type in authOwners && apiSelector != null &&
                        reference is MethodReference && reference.definingClass == googleAuth.type &&
                        reference.name == apiSelector.name && reference.parameterTypes == apiSelector.parameterTypes &&
                        reference.returnType == "Z" && instruction.opcode == Opcode.INVOKE_STATIC &&
                        originalCode.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT &&
                        originalCode.getOrNull(index + 2)?.opcode == Opcode.IF_EQZ
                    ) {
                        val result = (originalCode[index + 1] as OneRegisterInstruction).registerA
                        method.addInstructions(
                            index + 2,
                            "invoke-static/range {v$result .. v$result}, $MICROG_SUPPORT->usePlayServicesApi(Z)Z\n" +
                                "move-result v$result",
                        )
                    }
                    if (classDef.type in authOwners && instruction.opcode == Opcode.SGET_OBJECT &&
                        reference is FieldReference && reference.definingClass == googleAuth.type &&
                        reference.type == "Landroid/content/ComponentName;" &&
                        (originalCode.getOrNull(index + 1) as? ReferenceInstruction)?.reference.let {
                            it is MethodReference && it.definingClass == googleAuth.type &&
                                it.parameterTypes.getOrNull(1)?.toString() == "Landroid/content/ComponentName;"
                        }
                    ) {
                        val result = (instruction as OneRegisterInstruction).registerA
                        method.addInstructions(
                            index + 1,
                            "invoke-static/range {v$result .. v$result}, $MICROG_SUPPORT->currentService(" +
                                "Landroid/content/ComponentName;)Landroid/content/ComponentName;\nmove-result-object v$result",
                        )
                    }
                    if (backupUi && reference is MethodReference && reference.isBackupTextSetter()) {
                        val receiver = when (instruction.opcode) {
                            Opcode.INVOKE_VIRTUAL -> (instruction as FiveRegisterInstruction).registerC
                            Opcode.INVOKE_VIRTUAL_RANGE -> (instruction as RegisterRangeInstruction).startRegister
                            else -> continue
                        }
                        method.addInstructions(
                            index + 1,
                            "invoke-static/range {v$receiver .. v$receiver}, " +
                                "Lapp/aqua/extension/zalo/backup/DriveBackupCard;->bind(Ljava/lang/Object;)V",
                        )
                        continue
                    }
                    if (!accountOwner) continue
                    val literal = (reference as? StringReference)?.string
                    val register = (instruction as? OneRegisterInstruction)?.registerA
                    if (literal == "authAccount" && classDef.type == SYNC_VIEW && original.name == "onActivityResult") {
                        method.replaceInstruction(
                            index,
                            "sget-object v$register, Landroid/accounts/AccountManager;->KEY_ACCOUNT_NAME:Ljava/lang/String;",
                        )
                        counts["result"] = counts.getValue("result") + 1
                    } else if (literal == "com.google.android.gms" && classDef.type in authOwners) {
                        method.replaceInstruction(index, "invoke-static {}, $MICROG_SUPPORT->packageName()Ljava/lang/String;")
                        method.addInstructions(index + 1, "move-result-object v$register")
                        counts["binding"] = counts.getValue("binding") + 1
                    } else if (literal == "com.google" && classDef.type in scopedAccounts + authOwners) {
                        method.replaceInstruction(index, "invoke-static {}, $MICROG_SUPPORT->accountType()Ljava/lang/String;")
                        method.addInstructions(index + 1, "move-result-object v$register")
                        counts["type"] = counts.getValue("type") + 1
                    }
                    val call = reference as? MethodReference
                    if (classDef.type == SYNC_VIEW && original.name == "onActivityResult" &&
                        call?.definingClass == SYNC_VIEW &&
                        call.parameterTypes == listOf("Ljava/lang/String;") &&
                        call.returnType == "V"
                    ) {
                        val invoke = instruction as? FiveRegisterInstruction ?: error("Unexpected account refresh invoke")
                        check(invoke.registerCount == 2)
                        refreshMethodName = call.name
                        method.replaceInstruction(
                            index,
                            "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, " +
                                "$MICROG_SUPPORT->scheduleAccountRefresh(Ljava/lang/Object;Ljava/lang/String;)V",
                        )
                        counts["refresh"] = counts.getValue("refresh") + 1
                    }
                }
                if (classDef.type == "Lcom/zing/zalo/ui/ZaloLauncherActivity;" &&
                    original.name == "onCreate" &&
                    original.parameterTypes == listOf("Landroid/os/Bundle;")
                ) {
                    check(method.implementation!!.registerCount > 2)
                    method.addInstructions(
                        0,
                        "move-object/from16 v0, p0\n" +
                            "invoke-static {v0}, $MICROG_SUPPORT->checkGmsCore(Landroid/app/Activity;)Z\n" +
                            "move-result v0",
                    )
                    counts["launch"] = counts.getValue("launch") + 1
                }
            }
        }
        check(counts == mapOf("binding" to 1, "type" to TYPES_LATEST, "picker" to 2, "refresh" to 1, "result" to 1, "launch" to 1)) {
            "Unexpected Zalo Drive microG targets: $counts"
        }
        val support = mutableClassDefBy(MICROG_SUPPORT)
        val refreshStub = support.methods.single { it.name == "refreshMethodName" && it.parameterTypes.isEmpty() }
        repeat(refreshStub.implementation!!.instructions.size) { refreshStub.implementation!!.removeInstruction(0) }
        refreshStub.addInstructions(0, "const-string v0, \"${checkNotNull(refreshMethodName)}\"\nreturn-object v0")
        wrapDriveTokenRefresh(
            DriveTokenGetter.also { check(it.matchAll(1..1).size == 1) }.method,
            DriveTokenRefresher.classDef.type,
            DriveTokenRefresher.method.name,
        )
        wrapDriveGetToken(DriveTokenRefresher.method, GoogleAuthTokenService.originalClassDef)
    }
}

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
    getter.replaceInstruction(
        index,
        "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, " +
            "$DRIVE_TOKEN_RECOVERY->refresh(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
    )
}

private val GET_TOKEN_SIGNATURES = setOf(
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;",
    "Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;",
)

private const val GMS_TOKEN_API_MIN_VERSION = 17895000L

private fun wrapDriveGetToken(refresher: MutableMethod, authUtil: ClassDef) {
    fun isStatic(m: Method) = m.accessFlags and AccessFlags.STATIC.value != 0
    val getTokens = authUtil.methods.filter {
        isStatic(it) && it.returnType == "Ljava/lang/String;" &&
            it.parameterTypes.joinToString("") in GET_TOKEN_SIGNATURES
    }.map { it.name to it.parameterTypes.joinToString("") }.toSet()
    val calls = refresher.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == authUtil.type &&
            reference.returnType == "Ljava/lang/String;" &&
            (reference.name to reference.parameterTypes.joinToString("")) in getTokens
    }
    check(calls.size == 2) { "Expected two Drive getToken calls, found ${calls.size}" }
    val targets = calls.map { (_, instruction) ->
        ((instruction as ReferenceInstruction).reference as MethodReference).let {
            it.name to it.parameterTypes.joinToString("")
        }
    }.toSet()
    check(targets.size == 1) { "Drive getToken calls use different overloads: $targets" }
    val (getTokenName, parameters) = targets.single()
    calls.reversed().forEach { (index, instruction) ->
        val invoke = instruction as FiveRegisterInstruction
        val registers = listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF)
            .take(invoke.registerCount)
        check(invoke.registerCount == registers.size && registers.size in 3..4) { "Unexpected Drive getToken invoke" }
        refresher.replaceInstruction(
            index,
            "invoke-static {${registers.joinToString { "v$it" }}}, " +
                "$DRIVE_TOKEN_RECOVERY->getToken($parameters)Ljava/lang/String;",
        )
    }

    val recovery = mutableClassDefBy(DRIVE_TOKEN_RECOVERY)
    fun bakeString(stub: String, value: String) {
        val method = recovery.methods.single { it.name == stub && it.parameterTypes.isEmpty() }
        repeat(method.implementation!!.instructions.size) { method.implementation!!.removeInstruction(0) }
        method.addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
    }
    bakeString("googleAuthUtilClass", authUtil.type.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeString("googleAuthGetTokenMethod", getTokenName)
}
