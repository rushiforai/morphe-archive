package app.swiftbackup.patches.cloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.swiftbackup.patches.shared.APP_BRIDGE
import app.swiftbackup.patches.shared.BlacklistFetchFingerprint
import app.swiftbackup.patches.shared.BlacklistSaveFingerprint
import app.swiftbackup.patches.shared.ConnectionInterruptFingerprint
import app.swiftbackup.patches.shared.Constants.COMPATIBILITY_SWIFTBACKUP
import app.swiftbackup.patches.shared.RepoDeferredInitFingerprint
import app.swiftbackup.patches.shared.RepoUpdateInfoFingerprint
import app.swiftbackup.patches.shared.appBridgePatch
import app.swiftbackup.patches.shared.fail
import app.swiftbackup.patches.shared.fieldRef
import app.swiftbackup.patches.shared.instructionList
import app.swiftbackup.patches.shared.methodRef
import app.swiftbackup.patches.shared.params
import app.swiftbackup.patches.shared.smali
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BLACKLIST_SYNC = "Lapp/morphe/extension/swiftbackup/BlacklistSync;"

/**
 * Cloud-backup metadata lives in the vendor's Firebase Realtime Database, whose rules reject
 * accounts without a server-verified purchase ("Permission denied" on every read/write under users/<uid>).
 * This keeps the database client permanently offline and backs it with a local JSON store:
 * the tree is seeded as server data on Repo init and every outgoing write is stored locally,
 * echoed back as a server overwrite and acked.
 *
 * Persistence & Sync Architecture:
 * 1. A self-contained journal commits catalog data, pending replacements/deletions, and recovery status
 *    before publishing private and shared-storage JSON snapshots. Deferred recovery survives process death;
 *    access to the shared mirror is required for offline reinstall recovery.
 * 2. Cloud Sync Bridge: Reconciles morphe_local_db.json with the connected cloud root folder.
 *    Supports generic file clouds (SMB, WebDAV, Nextcloud) via AppBridge and Google Drive
 *    via its REST API v3 client. Reconciliation replays pending paths over the downloaded snapshot.
 */
@Suppress("unused")
val swiftBackupLocalCloudMetadataPatch = bytecodePatch(
    name = "Swift Backup Local Cloud Metadata",
    description = "Makes cloud backups work by keeping their metadata on persistent local storage and syncing to the connected cloud.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWIFTBACKUP)

    dependsOn(appBridgePatch)

    execute {
        // Use the journal directly for signed-in onboarding reads, even before the Firebase cache is seeded.
        BlacklistFetchFingerprint.method.addInstructionsWithLabels(0, """
            invoke-static {}, $BLACKLIST_SYNC->restore()Z
            move-result v0
            if-eqz v0, :stock
            return v0
            :stock
            nop
        """.trimIndent())

        // Only user edits need a journal write. Native local-only writes also drive the restore observers.
        BlacklistSaveFingerprint.method.addInstructionsWithLabels(0, """
            if-eqz p2, :stock
            invoke-static {p0, p1}, $BLACKLIST_SYNC->edit(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock
            return-void
            :stock
            nop
        """.trimIndent())

        // Both native callers pass the repository and list in the first two invoke registers.
        val blacklistSave = BlacklistSaveFingerprint.originalMethod
        fun MutableMethod.blacklistWriteIndex() = indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.smali == blacklistSave.smali
        }

        // Keep the removed app in the free local v3 before the stock handler reuses p0 for its mode check.
        val remove = BlacklistRemoveFingerprint.method
        val blacklistRemoveIndex = remove.blacklistWriteIndex()
        val blacklistRemove = remove.getInstruction<FiveRegisterInstruction>(blacklistRemoveIndex)
        remove.replaceInstruction(blacklistRemoveIndex, """
            invoke-static {v${blacklistRemove.registerC}, v${blacklistRemove.registerD}, v3}, $BLACKLIST_SYNC->removeApp(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        remove.addInstructions(0, "move-object v3, p0")

        // Publish explicit imports to the account so the next install can recover the same list automatically.
        val importer = BlacklistImportFingerprint.method
        val blacklistImportIndex = importer.blacklistWriteIndex()
        val blacklistImport = importer.getInstruction<FiveRegisterInstruction>(blacklistImportIndex)
        importer.replaceInstruction(blacklistImportIndex, """
            invoke-static {v${blacklistImport.registerC}, v${blacklistImport.registerD}}, $BLACKLIST_SYNC->importList(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        // PersistentConnection's single outgoing write (setValue, updateChildren and transactions all funnel
        // through it): put(action, path, data, hash, callback). The bridge stores it locally instead.
        val connection = ConnectionInterruptFingerprint.classDef
        val put = connection.methods.singleOrNull {
            it.returnType == "V" && it.params.size == 5 &&
                it.params.take(4) == listOf("Ljava/lang/String;", "Ljava/util/ArrayList;", "Ljava/lang/Object;", "Ljava/lang/String;")
        } ?: fail("expected one put method in ${connection.type}")
        put.addInstructions(0, """
            invoke-static/range {p0 .. p5}, $APP_BRIDGE->localPut(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V
            return-void
        """.trimIndent())

        val initMethod = RepoDeferredInitFingerprint.method
        val updateInfo = RepoUpdateInfoFingerprint.originalMethod
        val repo = updateInfo.definingClass

        // Init ends with updateInfo(".info/connected", false); repeat it with true so the app's connection
        // watcher reports Firebase as connected. Patched first: higher index.
        val updateInfoIndex = initMethod.instructionList.indexOfLast { it.methodRef?.smali == updateInfo.smali }
            .takeIf { it >= 0 } ?: fail("deferred initialization does not reset .info/connected")
        val reset = initMethod.getInstruction<FiveRegisterInstruction>(updateInfoIndex)
        val (repoRegister, key, value) = Triple(reset.registerC, reset.registerD, reset.registerE)
        initMethod.addInstructions(updateInfoIndex + 1, """
            sget-object v$value, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {v$repoRegister, v$key, v$value}, ${updateInfo.smali}
        """.trimIndent())

        // Take over once the server sync tree, the last sync tree assigned, exists.
        val serverTreeIndex = initMethod.instructionList.indexOfLast { i ->
            i.opcode == Opcode.IPUT_OBJECT && i.fieldRef?.let { f ->
                f.definingClass == repo && initMethod.instructionList.count { o ->
                    o.opcode == Opcode.IPUT_OBJECT && o.fieldRef?.let { g -> g.definingClass == repo && g.type == f.type } == true
                } == 2
            } == true
        }.takeIf { it >= 0 } ?: fail("deferred initialization does not create two sync trees")
        val repoInstance = initMethod.getInstruction<TwoRegisterInstruction>(serverTreeIndex).registerB
        initMethod.addInstructions(serverTreeIndex + 1, "invoke-static {v$repoInstance}, $APP_BRIDGE->initRepo(Ljava/lang/Object;)V")

        println("SwiftBackup: Firebase database client redirected to local store (connection interrupted, metadata synced to the connected cloud)")
    }
}
