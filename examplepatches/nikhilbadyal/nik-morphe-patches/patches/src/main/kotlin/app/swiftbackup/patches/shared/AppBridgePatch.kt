package app.swiftbackup.patches.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.swiftbackup.patches.premium.AuthStateRootFingerprint
import app.swiftbackup.patches.blacklist.BlacklistStorageLimitFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val APP_BRIDGE = "Lapp/morphe/extension/swiftbackup/AppBridge;"
private const val LOCAL_DB = "Lapp/morphe/extension/swiftbackup/LocalDb;"
private const val CLOUD_FILE_NAME = "morphe_local_db.json"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val PREFERENCE_GROUP = "Landroidx/preference/PreferenceGroup;"

/**
 * Implements the extension's AppBridge with the app's own code. Every obfuscated class and member is
 * derived here from the anchors in Anchors.kt, so the extension and the feature patches stay free of
 * R8 names and a new app release needs no renaming.
 */
val appBridgePatch = bytecodePatch(
    description = "Connects the Swift Backup extension to the app's obfuscated code."
) {
    extendWith("extensions/swiftbackup.mpe")

    execute {
        val bridge = mutableClassDefBy(APP_BRIDGE)
        fun implement(name: String, registers: Int, smali: String) = bridge.implementStatic(name, registers, smali)

        // Account and serialization.

        val authRoot = AuthStateRootFingerprint.originalMethod
        implement("currentUser", 1, """
            invoke-static {}, ${expose(authRoot.smaliRef())}
            move-result-object v0
            return-object v0
        """)

        val (exportGson, toJson) = gson(SettingsExportFingerprint.originalMethod, listOf(OBJECT), STRING)
        implement("toJson", 2, """
            invoke-static {}, ${expose(exportGson)}
            move-result-object v0
            invoke-virtual {v0, v1}, ${expose(toJson)}
            move-result-object v0
            return-object v0
        """)

        val (importGson, fromJson) = gson(SettingsImportFingerprint.originalMethod, listOf(STRING, "Ljava/lang/Class;"), OBJECT)
        implement("fromJson", 3, """
            invoke-static {}, ${expose(importGson)}
            move-result-object v0
            invoke-virtual {v0, v1, v2}, ${expose(fromJson)}
            move-result-object v0
            return-object v0
        """)

        // Blacklist repository: the setter's class holds the singleton and the in-memory list.

        val save = BlacklistSaveFingerprint.originalMethod
        val repoClass = classDefBy(save.definingClass)
        val repoInstance = repoClass.staticFields.singleOrNull { it.type == repoClass.type }
            ?: fail("blacklist repository ${repoClass.type} has no single instance field")
        val currentList = repoClass.staticFields.singleOrNull { it.type == BLACKLIST_DATA }
            ?: fail("blacklist repository ${repoClass.type} has no single list field")
        implement("blacklistRepo", 1, """
            sget-object v0, ${expose(repoInstance.smaliRef())}
            return-object v0
        """)
        implement("currentBlacklist", 1, """
            sget-object v0, ${expose(currentList.smaliRef())}
            return-object v0
        """)
        // The cloud flag stays false: the journal, not Firebase, owns account copies.
        implement("saveBlacklist", 3, """
            check-cast v1, ${repoClass.type}
            check-cast v2, $BLACKLIST_DATA
            const/4 v0, 0x0
            invoke-virtual {v1, v2, v0}, ${expose(save.smaliRef())}
            return-void
        """)
        implement("normalizeBlacklist", 1, """
            check-cast v0, $BLACKLIST_DATA
            invoke-static {v0}, ${expose(BlacklistStorageLimitFingerprint.originalMethod.smaliRef())}
            move-result-object v0
            return-object v0
        """)

        // Connected cloud.

        val authorized = CloudAuthorizedFingerprint.originalMethod
        val manager = classDefBy(authorized.definingClass)
        // The generic file interface is what the app's id-file writer uploads through; the generic client is
        // the cloud client that hands it out (every client logs the same delete message).
        val upload = CloudIdUploadFingerprint.originalMethod
        val filesType = upload.params.firstOrNull()?.takeIf { classDefByOrNull(it)?.isInterface == true }
            ?: fail("id-file writer ${upload.smali} does not take the file interface first")
        val genericClient = getAllClassesWithString(GENERIC_DELETE_LOG).singleOrNull { c ->
            c.methods.any { it.params.isEmpty() && it.returnType == filesType }
        } ?: fail("expected one cloud client exposing $filesType")
        val clientBase = genericClient.superclass ?: fail("${genericClient.type} has no superclass")
        val currentClient = singleMethod(manager, "current cloud client getter") {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.params.isEmpty() && it.returnType == clientBase
        }
        val folderId = CloudFolderIdFingerprint.originalMethod

        // The generic client's delete path: files interface, existence check and the main folder setting.
        val delete = GenericCloudDeleteFingerprint.match(genericClient).originalMethod
        val files = singleCall(delete, "file interface getter") { i, ref ->
            i.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == genericClient.type && ref.params.isEmpty() &&
                ref.returnType == filesType
        }
        val exists = singleCall(delete, "existence check") { i, ref ->
            i.opcode == Opcode.INVOKE_INTERFACE && ref.definingClass == filesType && ref.params == listOf(STRING) &&
                ref.returnType == "Z"
        }
        val folderName = singleCall(delete, "main folder name") { _, ref -> ref.name == "getMainCloudFolderName" }
        val filesConfig = singleMethod(classDefBy(filesType), "settings getter") {
            it.params.isEmpty() && it.returnType == folderName.definingClass
        }

        implement("cloudClientFiles", 2, """
            invoke-static {}, ${expose(authorized.smaliRef())}
            move-result v0
            if-eqz v0, :none
            invoke-static {}, ${expose(currentClient.smaliRef())}
            move-result-object v0
            instance-of v1, v0, ${genericClient.type}
            if-eqz v1, :none
            check-cast v0, ${genericClient.type}
            invoke-virtual {v0}, ${expose(files)}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        implement("cloudFilePath", 3, """
            check-cast v2, $filesType
            invoke-interface {v2}, ${expose(filesConfig.smaliRef())}
            move-result-object v0
            invoke-virtual {v0}, ${expose(folderName)}
            move-result-object v0
            const-string v1, "/$CLOUD_FILE_NAME"
            invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """)

        // The app's own id-file reader and writer, which sit side by side.
        val io = classDefBy(upload.definingClass)
        val write = singleCall(upload, "file upload") { _, ref ->
            ref.definingClass == filesType && ref.returnType == "V" && ref.params.size == 4 &&
                ref.params[1] == STRING && ref.params[2] == "J"
        }
        val sourceType = write.params[0]
        val sourceInit = singleCall(upload, "upload source constructor") { i, ref ->
            i.opcode == Opcode.INVOKE_DIRECT && ref.definingClass == sourceType && ref.name == "<init>"
        }
        // The source wraps a byte-array lambda: new Lambda(bytes, case) where the case number selects it.
        if (sourceInit.params.size != 1) fail("unexpected upload source ${sourceInit.smali}")
        val upInstructions = upload.instructionList
        val lambdaIndex = upInstructions.indexOfFirst { i ->
            i.opcode == Opcode.INVOKE_DIRECT && i.methodRef?.let {
                it.name == "<init>" && it.params == listOf(OBJECT, "I")
            } == true
        }.takeIf { it >= 0 } ?: fail("no byte-array lambda in ${upload.smali}")
        val lambdaInit = upInstructions[lambdaIndex].methodRef!!
        val caseRegister = (upInstructions[lambdaIndex] as FiveRegisterInstruction).registerE
        val lambdaCase = upInstructions.subList(0, lambdaIndex).lastOrNull {
            it is OneRegisterInstruction && it.registerA == caseRegister
        }.let { it as? NarrowLiteralInstruction ?: fail("byte-array lambda case is not a constant in ${upload.smali}") }
            .narrowLiteral

        val read = io.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.params == listOf(filesType, STRING) &&
                calls(it) { i, ref -> i.opcode == Opcode.INVOKE_INTERFACE && ref.definingClass == filesType &&
                    ref.params.firstOrNull() == STRING && ref.params.size == 2 }.isNotEmpty()
        }.singleOrNull() ?: fail("no single id-file reader in ${io.type}")
        val open = singleCall(read, "file open") { i, ref ->
            i.opcode == Opcode.INVOKE_INTERFACE && ref.definingClass == filesType && ref.params.size == 2
        }
        val streamField = singleField(read, "download stream") { i, ref ->
            i.opcode == Opcode.IGET_OBJECT && ref.definingClass == open.returnType && ref.type == "Ljava/io/InputStream;"
        }
        val readAll = singleCall(read, "stream reader") { _, ref ->
            ref.params == listOf("Ljava/io/InputStream;") && ref.returnType == "[B"
        }
        val close = singleCall(read, "download close") { _, ref ->
            ref.definingClass == open.returnType && ref.name == "close"
        }

        // null: no generic file cloud. Empty array: connected, but nothing stored yet.
        implement("cloudDownload", 3, """
            invoke-static {}, $APP_BRIDGE->cloudClientFiles()Ljava/lang/Object;
            move-result-object v0
            if-nez v0, :client
            const/4 v0, 0x0
            return-object v0
            :client
            invoke-static {v0}, $APP_BRIDGE->cloudFilePath(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v1
            check-cast v0, $filesType
            invoke-interface {v0, v1}, ${expose(exists)}
            move-result v2
            if-nez v2, :exists
            const/4 v0, 0x0
            new-array v0, v0, [B
            return-object v0
            :exists
            const/4 v2, 0x0
            invoke-interface {v0, v1, v2}, ${expose(open)}
            move-result-object v0
            iget-object v1, v0, ${expose(streamField)}
            invoke-static {v1}, ${expose(readAll)}
            move-result-object v1
            invoke-virtual {v0}, ${expose(close)}
            return-object v1
        """)

        // v0..v5 are laid out for the range call: files, source, path, length (wide), null.
        implement("cloudUpload", 8, """
            invoke-static {}, $APP_BRIDGE->cloudClientFiles()Ljava/lang/Object;
            move-result-object v0
            if-nez v0, :client
            const/4 v0, 0x0
            return v0
            :client
            invoke-static {v0}, $APP_BRIDGE->cloudFilePath(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v2
            check-cast v0, $filesType
            new-instance v6, ${lambdaInit.definingClass}
            const v1, $lambdaCase
            invoke-direct {v6, v7, v1}, ${expose(lambdaInit)}
            new-instance v1, $sourceType
            invoke-direct {v1, v6}, ${expose(sourceInit)}
            array-length v3, v7
            int-to-long v3, v3
            const/4 v5, 0x0
            invoke-interface/range {v0 .. v5}, ${expose(write)}
            const/4 v0, 0x1
            return v0
        """)

        // Google Drive.

        val driveClient = classDefBy(DriveClientFingerprint.originalMethod.definingClass)
        val tokenMethod = DriveTokenFingerprint.originalMethod
        val restType = tokenMethod.definingClass
        val restField = driveClient.fields.singleOrNull { it.type == restType }
            ?: fail("${driveClient.type} has no single $restType field")
        implement("driveRest", 2, """
            invoke-static {}, ${expose(authorized.smaliRef())}
            move-result v0
            if-eqz v0, :none
            invoke-static {}, ${expose(currentClient.smaliRef())}
            move-result-object v0
            instance-of v1, v0, ${driveClient.type}
            if-eqz v1, :none
            check-cast v0, ${driveClient.type}
            iget-object v0, v0, ${expose(restField.smaliRef())}
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        implement("driveFolderId", 1, """
            invoke-static {}, ${expose(folderId.smaliRef())}
            move-result-object v0
            return-object v0
        """)
        val (tokenField, tokenInvoke) = providerCall(DriveTokenFingerprint.originalMethod, restType, "Ljava/lang/String;")
        val (refreshField, refreshInvoke) = providerCall(DriveRefreshFingerprint.originalMethod, restType, "Ljava/lang/Boolean;")
        for ((name, field, invoke) in listOf(
            Triple("driveToken", tokenField, tokenInvoke),
            Triple("driveRefresh", refreshField, refreshInvoke)
        )) implement(name, 2, """
            check-cast v1, $restType
            iget-object v0, v1, ${expose(field)}
            ${invokeOf(invoke)} {v0}, ${expose(invoke)}
            move-result-object v0
            return-object v0
        """)

        // Wi-Fi backups.

        val wifiList = WifiCloudListFingerprint.originalMethod
        val listCall = singleCall(wifiList, "cloud Wi-Fi file listing") { i, ref ->
            i.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == clientBase && ref.params.isEmpty() &&
                wifiList.instructionList.any { it.fieldRef?.let { f -> f.definingClass == ref.returnType && f.type == LIST } == true }
        }
        val listField = singleField(wifiList, "cloud file list") { i, ref ->
            i.opcode == Opcode.IGET_OBJECT && ref.definingClass == listCall.returnType && ref.type == LIST
        }
        // The first listed file is cast to the cloud item type, whose long field is read as the backup size.
        val listRead = wifiList.instructionList.indexOfFirst { it.fieldRef?.smali == listField.smali }
        val fileType = wifiList.instructionList.drop(listRead).firstOrNull { it.opcode == Opcode.CHECK_CAST }?.typeRef
            ?: fail("cloud file list in ${wifiList.smali} is not cast to an item type")
        val sizeField = singleField(wifiList, "cloud file size") { i, ref ->
            i.opcode == Opcode.IGET_WIDE && ref.definingClass == fileType
        }
        val fileIdField = cloudFileId(classDefBy(fileType))
        implement("cloudWifiFile", 4, """
            invoke-static {}, ${expose(authorized.smaliRef())}
            move-result v0
            if-eqz v0, :none
            invoke-static {}, ${expose(currentClient.smaliRef())}
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual {v0}, ${expose(listCall)}
            move-result-object v0
            if-eqz v0, :none
            iget-object v0, v0, ${expose(listField)}
            if-eqz v0, :none
            invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
            move-result v1
            if-nez v1, :none
            const/4 v1, 0x0
            invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $fileType
            const/4 v1, 0x2
            new-array v1, v1, [Ljava/lang/Object;
            iget-object v2, v0, ${expose(fileIdField)}
            const/4 v3, 0x0
            aput-object v2, v1, v3
            iget-wide v2, v0, ${expose(sizeField)}
            invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v2
            const/4 v3, 0x1
            aput-object v2, v1, v3
            return-object v1
            :none
            const/4 v0, 0x0
            return-object v0
        """)

        // users/<uid>/cloud_v1/<dir>/wifi, the same reference the native lookup reads.
        val lookup = app.swiftbackup.patches.cloud.WifiCloudDetailsLookupFingerprint.originalMethod
        val child = singleCall(lookup, "reference child") { i, ref ->
            i.opcode == Opcode.INVOKE_VIRTUAL && ref.params == listOf(STRING) && ref.returnType == ref.definingClass
        }
        val databaseRef = child.definingClass
        val cloudRef = singleCall(lookup, "cloud reference getter") { i, ref ->
            i.opcode == Opcode.INVOKE_STATIC && ref.params.isEmpty() && ref.returnType == databaseRef
        }
        val get = singleCall(lookup, "reference read") { i, ref ->
            i.opcode == Opcode.INVOKE_STATIC && ref.params.firstOrNull() == databaseRef
        }
        val set = singleMethod(classDefBy(get.definingClass), "reference write") {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.params == listOf(databaseRef, OBJECT)
        }
        implement("cacheWifiDetails", 3, """
            invoke-static {}, ${expose(cloudRef)}
            move-result-object v0
            const-string v1, "wifi"
            invoke-virtual {v0, v1}, ${expose(child)}
            move-result-object v0
            invoke-static {v0, v2}, ${expose(set.smaliRef())}
            return-void
        """)

        // Firebase Realtime Database client.

        val updateInfo = RepoUpdateInfoFingerprint.originalMethod
        val repo = updateInfo.definingClass
        val nodeFromJson = singleCall(updateInfo, "node conversion") { i, ref ->
            i.opcode == Opcode.INVOKE_STATIC && ref.params.size == 2 && ref.params[0] == OBJECT &&
                ref.params[1] == ref.returnType
        }
        val node = nodeFromJson.returnType
        val nodeIndex = updateInfo.instructionList.indexOfFirst { it.methodRef?.smali == nodeFromJson.smali }
        val priority = updateInfo.instructionList[nodeIndex - 1].takeIf { it.opcode == Opcode.SGET_OBJECT }?.fieldRef
            ?: fail("node conversion in ${updateInfo.smali} has no constant priority")
        val overwrite = singleCall(updateInfo, "sync tree overwrite") { i, ref ->
            i.opcode == Opcode.INVOKE_VIRTUAL && ref.params.size == 2 && ref.params[1] == node &&
                ref.returnType == LIST
        }
        val syncTree = overwrite.definingClass
        val path = overwrite.params[0]
        val postEvents = singleCall(updateInfo, "event posting") { _, ref ->
            ref.definingClass == repo && ref.params == listOf(LIST) && ref.returnType == "V"
        }
        val pathClass = classDefBy(path)
        val emptyPath = pathClass.staticFields.singleOrNull { it.type == path } ?: fail("$path has no single empty path")
        val pathInit = pathClass.methods.singleOrNull { it.name == "<init>" && it.params == listOf(LIST) }
            ?: fail("$path has no list constructor")
        val repoClass2 = classDefBy(repo)
        val scheduleNow = singleMethod(repoClass2, "run loop scheduler") { m ->
            m.params == listOf("Ljava/lang/Runnable;") && m.returnType == "V" &&
                calls(m) { _, ref -> ref.name == "execute" && ref.params == listOf("Ljava/lang/Runnable;") }.isNotEmpty()
        }
        val serverTree = RepoDeferredInitFingerprint.originalMethod.instructionList.lastOrNull {
            it.opcode == Opcode.IPUT_OBJECT && it.fieldRef?.let { f -> f.definingClass == repo && f.type == syncTree } == true
        }?.fieldRef ?: fail("no server sync tree assignment in deferred initialization")

        val interrupt = ConnectionInterruptFingerprint.originalMethod
        val connection = interrupt.definingClass
        val connectionField = repoClass2.fields.singleOrNull { it.type == connection }
            ?: fail("$repo has no single $connection field")
        val connectionRepo = classDefBy(connection).fields.singleOrNull { it.type == repo }
            ?: fail("$connection has no single $repo field")

        // Value listener registration at the root keeps the whole tree in the server sync tree.
        fun isValueListener(type: String) = classDefByOrNull(type)?.let { c ->
            c.isInterface && c.methods.map { it.name }.sorted() == listOf("onCancelled", "onDataChange")
        } == true
        val registrationInits = mutableListOf<Method>()
        classDefForEach { c ->
            c.methods.filterTo(registrationInits) {
                it.name == "<init>" && it.params.size == 3 && it.params[0] == repo
            }
        }
        val registrationInit = registrationInits.filter { isValueListener(it.params[1]) }.singleOrNull()
            ?: fail("expected one value event registration, found ${registrationInits.map { it.smali }}")
        val registration = classDefBy(registrationInit.definingClass)
        val listener = registrationInit.params[1]
        val querySpec = registrationInit.params[2]
        val defaultQuery = singleMethod(classDefBy(querySpec), "default query") {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.params == listOf(path) && it.returnType == querySpec
        }
        val register = singleMethod(classDefBy(syncTree), "event registration") {
            it.params == listOf(registration.superclass, "Z") && it.returnType == LIST
        }

        implement("seedRepo", 4, """
            check-cast v3, $repo
            invoke-static {}, $LOCAL_DB->load()Ljava/lang/Object;
            move-result-object v0
            sget-object v1, ${expose(priority)}
            invoke-static {v0, v1}, ${expose(nodeFromJson)}
            move-result-object v0
            iget-object v1, v3, ${expose(serverTree)}
            sget-object v2, ${expose(emptyPath.smaliRef())}
            invoke-virtual {v1, v2, v0}, ${expose(overwrite)}
            move-result-object v0
            invoke-virtual {v3, v0}, ${expose(postEvents)}
            return-void
        """)
        implement("postToRepo", 2, """
            check-cast v0, $repo
            invoke-virtual {v0, v1}, ${expose(scheduleNow.smaliRef())}
            return-void
        """)
        // Interrupt the connection for good, pin a root listener, seed, then hand the Repo to the extension.
        implement("initRepo", 6, """
            check-cast v5, $repo
            iget-object v0, v5, ${expose(connectionField.smaliRef())}
            const-string v1, "morphe-local-db"
            invoke-virtual {v0, v1}, ${expose(interrupt.smaliRef())}
            sget-object v0, ${expose(emptyPath.smaliRef())}
            invoke-static {v0}, ${expose(defaultQuery.smaliRef())}
            move-result-object v1
            const-class v2, $listener
            invoke-static {v2}, $LOCAL_DB->noopListener(Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $listener
            new-instance v3, ${registration.type}
            invoke-direct {v3, v5, v2, v1}, ${expose(registrationInit.smaliRef())}
            iget-object v4, v5, ${expose(serverTree)}
            const/4 v1, 0x0
            invoke-virtual {v4, v3, v1}, ${expose(register.smaliRef())}
            move-result-object v1
            invoke-virtual {v5, v1}, ${expose(postEvents)}
            invoke-static {v5}, $APP_BRIDGE->seedRepo(Ljava/lang/Object;)V
            invoke-static {v5}, $LOCAL_DB->attach(Ljava/lang/Object;)V
            return-void
        """)
        // A put stored locally, echoed back as a server overwrite and acked. v3..v8: connection, action,
        // path, data, hash, callback.
        implement("localPut", 9, """
            invoke-static {v4, v5, v6}, $LOCAL_DB->write(Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v3, $connection
            iget-object v1, v3, ${expose(connectionRepo.smaliRef())}
            new-instance v2, $path
            invoke-direct {v2, v5}, ${expose(pathInit.smaliRef())}
            sget-object v3, ${expose(priority)}
            invoke-static {v0, v3}, ${expose(nodeFromJson)}
            move-result-object v0
            iget-object v3, v1, ${expose(serverTree)}
            invoke-virtual {v3, v2, v0}, ${expose(overwrite)}
            move-result-object v0
            invoke-virtual {v1, v0}, ${expose(postEvents)}
            if-eqz v8, :done
            invoke-static {v8}, $LOCAL_DB->ack(Ljava/lang/Object;)Ljava/lang/Runnable;
            move-result-object v0
            invoke-virtual {v1, v0}, ${expose(scheduleNow.smaliRef())}
            :done
            return-void
        """)

        // Settings screen.

        val visibility = SettingsTransferVisibilityFingerprint.originalMethod
        val visibilityInstructions = visibility.instructionList
        val exportKeyIndex = visibilityInstructions.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() == "export_settings"
        }
        val findPreference = visibilityInstructions.drop(exportKeyIndex + 1).firstOrNull { it.opcode.isInvoke }?.methodRef
            ?.takeIf { it.params.size == 1 }
            ?: fail("export_settings is not looked up right away in ${visibility.smali}")
        implement("findPreference", 3, """
            check-cast v1, ${findPreference.definingClass}
            invoke-virtual {v1, v2}, ${expose(findPreference)}
            move-result-object v0
            return-object v0
        """)
        val click = SettingsTransferClickFingerprint.originalMethod
        val clickListener = classDefBy(click.definingClass).interfaces.singleOrNull { type ->
            classDefBy(type).methods.singleOrNull()?.let { it.name == click.name && it.params == click.params } == true
        } ?: fail("no click listener interface on ${click.definingClass}")
        implement("preferenceClickListener", 1, """
            const-class v0, $clickListener
            return-object v0
        """)
        implement("preferenceClickMethod", 1, """
            const-string v0, "${click.name}"
            return-object v0
        """)

        // androidx Preference internals. The library is R8-renamed with the app, so every member the settings
        // row needs is identified by what the library itself does with it.
        val preference = classDefBy(PREFERENCE)
        val preferenceGroup = classDefBy(PREFERENCE_GROUP)
        fun instanceFields(c: ClassDef, type: String) =
            c.fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
        fun onlyField(c: ClassDef, type: String, what: String) =
            instanceFields(c, type).singleOrNull() ?: fail("expected one $what ($type) field in ${c.type}")
        fun fieldReadAfter(method: Method, text: String, type: String): FieldReference {
            val instructions = method.instructionList
            val start = instructions.indexOfFirst { it.stringRef == text }.takeIf { it >= 0 }
                ?: fail("no \"$text\" in ${method.smali}")
            return instructions.drop(start).firstOrNull {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.let { f -> f.definingClass == PREFERENCE && f.type == type } == true
            }?.fieldRef ?: fail("no $type read after \"$text\" in ${method.smali}")
        }

        // Dependency errors name the preference by key and title.
        val dependency = singleMethod(preference, "dependency check") { m ->
            m.instructionList.any { it.stringRef == "\" not found for preference \"" }
        }
        val keyField = fieldReadAfter(dependency, "\" not found for preference \"", STRING)
        val titleField = fieldReadAfter(dependency, "\" (title: \"", "Ljava/lang/CharSequence;")
        val summaryField = instanceFields(preference, "Ljava/lang/CharSequence;").singleOrNull { it.name != titleField.name }
            ?: fail("expected one summary field in $PREFERENCE")
        // The bind method loads the icon from its resource id when no drawable is set.
        val iconField = onlyField(preference, "Landroid/graphics/drawable/Drawable;", "icon")
        val bind = singleMethod(preference, "view binding") { m ->
            m.instructionList.any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.name == iconField.name }
        }
        val iconResField = bind.instructionList.mapNotNull { i ->
            i.fieldRef?.takeIf { i.opcode == Opcode.IGET && it.definingClass == PREFERENCE && it.type == "I" }
        }.distinctBy { it.name }.singleOrNull() ?: fail("expected one icon resource read in ${bind.smali}")
        // Attaching to the hierarchy stores the manager and assigns an id unless one is set.
        val attach = singleMethod(preference, "hierarchy attach") { m ->
            m.params.size == 1 && m.returnType == "V" && !m.params[0].startsWith("Ljava/") && !m.params[0].startsWith("Landroid") &&
                m.instructionList.any { i ->
                    i.opcode == Opcode.IPUT_OBJECT && i.fieldRef?.let { it.definingClass == PREFERENCE && it.type == m.params[0] } == true
                }
        }
        val managerField = onlyField(preference, attach.params[0], "preference manager")
        val hasIdField = attach.instructionList.mapNotNull { i ->
            i.fieldRef?.takeIf { i.opcode == Opcode.IGET_BOOLEAN && it.definingClass == PREFERENCE }
        }.distinctBy { it.name }.singleOrNull() ?: fail("expected one id flag in ${attach.smali}")
        val listenerField = onlyField(preference, clickListener, "click listener")
        val parentField = onlyField(preference, PREFERENCE_GROUP, "parent")
        val childrenField = (instanceFields(preferenceGroup, "Ljava/util/ArrayList;") + instanceFields(preferenceGroup, LIST))
            .singleOrNull() ?: fail("expected one children list in $PREFERENCE_GROUP")
        // setVisible posts the adapter's hierarchy rebuild; the extension asks for the same after adding its row.
        val setVisible = singleMethod(preference, "hierarchy change notification") { m ->
            calls(m) { _, ref -> ref.definingClass == "Landroid/os/Handler;" && ref.name == "post" }.isNotEmpty()
        }
        val adapterField = setVisible.instructionList.mapNotNull { i ->
            i.fieldRef?.takeIf { i.opcode == Opcode.IGET_OBJECT && it.definingClass == PREFERENCE }
        }.singleOrNull() ?: fail("expected one adapter read in ${setVisible.smali}")
        val handlerField = setVisible.instructionList.mapNotNull { it.fieldRef }
            .singleOrNull { it.definingClass == adapterField.type && it.type == "Landroid/os/Handler;" }
            ?: fail("no adapter handler in ${setVisible.smali}")
        val rebuildField = setVisible.instructionList.mapNotNull { it.fieldRef }
            .singleOrNull { it.definingClass == adapterField.type && it.type != "Landroid/os/Handler;" }
            ?: fail("no adapter rebuild task in ${setVisible.smali}")

        val roles = listOf(keyField, titleField, summaryField, iconField, iconResField, managerField, listenerField,
            parentField, hasIdField, childrenField)
        roles.forEach { expose(it) }
        implement("preferenceFields", 3, buildString {
            appendLine("const/16 v0, ${roles.size}")
            appendLine("new-array v0, v0, [Ljava/lang/String;")
            roles.forEachIndexed { index, field ->
                appendLine("const/16 v1, $index")
                appendLine("const-string v2, \"${field.name}\"")
                appendLine("aput-object v2, v0, v1")
            }
            append("return-object v0")
        })
        implement("preferenceAttach", 2, """
            check-cast v0, $PREFERENCE
            check-cast v1, ${attach.params[0]}
            invoke-virtual {v0, v1}, ${expose(attach)}
            return-void
        """)
        implement("preferenceHierarchyChanged", 3, """
            check-cast v2, $PREFERENCE
            iget-object v0, v2, ${expose(adapterField)}
            if-eqz v0, :done
            iget-object v1, v0, ${expose(handlerField)}
            iget-object v0, v0, ${expose(rebuildField)}
            invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
            invoke-virtual {v1, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
            :done
            return-void
        """)
    }
}

private val ClassDef.isInterface get() = AccessFlags.INTERFACE.isSet(accessFlags)

private fun Method.smaliRef(): MethodReference = this

private fun com.android.tools.smali.dexlib2.iface.Field.smaliRef(): FieldReference = this

private fun BytecodePatchContext.invokeOf(ref: MethodReference) =
    if (classDefByOrNull(ref.definingClass)?.isInterface == true) "invoke-interface" else "invoke-virtual"

/**
 * Renders [ref] for smali and makes it reachable from the extension package: R8 may leave classes or
 * members package-private, which the app's own classes could use but AppBridge cannot.
 */
private fun BytecodePatchContext.expose(ref: MethodReference): String {
    exposeClass(ref.definingClass)
    val hidden = classDefByOrNull(ref.definingClass)?.methods?.firstOrNull {
        it.name == ref.name && it.params == ref.params && it.returnType == ref.returnType
    }?.takeUnless { AccessFlags.PUBLIC.isSet(it.accessFlags) }
    if (hidden != null) {
        if (AccessFlags.PRIVATE.isSet(hidden.accessFlags) && ref.name != "<init>") {
            fail("${ref.smali} is private and cannot be called from the extension")
        }
        mutableClassDefBy(ref.definingClass).methods.first {
            it.name == ref.name && it.params == ref.params && it.returnType == ref.returnType
        }.let { it.accessFlags = it.accessFlags.public() }
    }
    return ref.smali
}

private fun BytecodePatchContext.expose(ref: FieldReference): String {
    exposeClass(ref.definingClass)
    val hidden = classDefByOrNull(ref.definingClass)?.fields?.firstOrNull { it.name == ref.name && it.type == ref.type }
        ?.takeUnless { AccessFlags.PUBLIC.isSet(it.accessFlags) }
    if (hidden != null) {
        mutableClassDefBy(ref.definingClass).fields.first { it.name == ref.name && it.type == ref.type }
            .let { it.accessFlags = it.accessFlags.public() }
    }
    return ref.smali
}

private fun BytecodePatchContext.exposeClass(type: String) {
    val classDef = classDefByOrNull(type) ?: return
    if (!AccessFlags.PUBLIC.isSet(classDef.accessFlags)) {
        mutableClassDefBy(classDef).let { it.accessFlags = it.accessFlags.public() }
    }
}

private fun Int.public() =
    (this and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value

/** Gson getter and the Gson call with the given signature in a native settings coroutine. */
private fun BytecodePatchContext.gson(method: Method, parameters: List<String>, returnType: String): Pair<MethodReference, MethodReference> {
    val call = singleCall(method, "Gson call") { i, ref ->
        i.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass.startsWith("Lcom/google/gson/") &&
            ref.params == parameters && ref.returnType == returnType
    }
    val getter = singleCall(method, "Gson getter") { i, ref ->
        i.opcode == Opcode.INVOKE_STATIC && ref.params.isEmpty() && ref.returnType == call.definingClass
    }
    return getter to call
}

/** The provider field of [owner] whose invoke() result [method] casts to [castType], and that invoke(). */
private fun providerCall(method: Method, owner: String, castType: String): Pair<FieldReference, MethodReference> {
    val instructions = method.instructionList
    for ((index, instruction) in instructions.withIndex()) {
        val field = instruction.fieldRef ?: continue
        if (instruction.opcode != Opcode.IGET_OBJECT || field.definingClass != owner) continue
        val invokeIndex = (index + 1 until instructions.size).firstOrNull {
            instructions[it].methodRef?.let { m -> m.definingClass == field.type && m.name == "invoke" && m.params.isEmpty() } == true
        } ?: continue
        val invoke = instructions[invokeIndex].methodRef!!
        val cast = instructions.drop(invokeIndex + 1).take(3).firstOrNull { it.opcode == Opcode.CHECK_CAST }?.typeRef
        val accepted = if (castType == "Ljava/lang/String;") listOf(castType, "Ljava/lang/CharSequence;") else listOf(castType)
        if (cast in accepted) return field to invoke
    }
    fail("no $castType provider of $owner in ${method.smali}")
}

/** The cloud file id: the second String constructor parameter (after the name). */
private fun cloudFileId(file: ClassDef): FieldReference {
    val init = file.methods.filter { it.name == "<init>" && it.params.count { p -> p == STRING } >= 2 }.singleOrNull()
        ?: fail("${file.type} has no single constructor with a name and an id")
    val stringParams = init.params.withIndex().filter { it.value == STRING }.map { it.index }
    val idParam = stringParams[1]
    val registers = init.implementation!!.registerCount
    // Parameter registers follow `this`; wide parameters take two.
    val words = init.params.map { if (it == "J" || it == "D") 2 else 1 }
    val firstParam = registers - words.sum()
    val idRegister = firstParam + words.take(idParam).sum()
    return init.instructionList.firstOrNull {
        it.opcode == Opcode.IPUT_OBJECT && (it as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)
            .registerA == idRegister && it.fieldRef?.definingClass == file.type
    }?.fieldRef ?: fail("${file.type} does not store its id parameter")
}
