package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Backup frequency (issue 83): lets the user shorten Zalo's automatic backup interval from Nezumi
// Settings. Both hooks clamp the interval Zalo just read (ms) to min(server, choice) right before
// its "elapsed >= interval" comparison; every other backup gate (server switch, Wi-Fi-only, battery,
// Backup Division pending time, restore/migration state) is left as is.

/**
 * Chat DB auto-backup pre-check (b51.e(I)Z). Reads the SERVER_CONFIG_SYNC_MESSAGE_INTERVAL_<uid>
 * pref (default 86400000 ms) through the generic pref-long getter and compares it with the time
 * since the last DB upload. Match index 3 is the move-result-wide holding the interval.
 */
private object DbBackupIntervalFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(
        string("SERVER_CONFIG_SYNC_MESSAGE_INTERVAL_"),
        literal(86400000L),
        methodCall(
            returnType = "J",
            parameters = listOf("J", "Z", "Ljava/lang/String;"),
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.CMP_LONG, InstructionLocation.MatchAfterImmediately()),
        string("AUTO_BACKUP_PENDING_TIME"),
        string("Not reach Backup Division pending time"),
    ),
)

/**
 * Drive media (zip) backup decision of a backup session (pmp.d()V). The server auto_interval
 * (seconds) is multiplied by 1000 and compared with the time since LAST_TIME_BACKUP_MEDIA_${UserID}.
 * Match index 6 is the mul-long/2addr whose first register holds the interval in ms. Four
 * instructions (config getter call and result moves) sit between the elapsed read and the iget-wide.
 */
private object MediaBackupIntervalFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("fillDataCurrentSessionInfo(): uid="),
        string("LAST_TIME_BACKUP_MEDIA_\${UserID}"),
        methodCall(
            returnType = "J",
            parameters = listOf("Ljava/lang/String;", "Z", "J", "J"),
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J", location = InstructionLocation.MatchAfterWithin(4)),
        literal(1000L, location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.MUL_LONG_2ADDR, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.CMP_LONG, InstructionLocation.MatchAfterImmediately()),
        string("validToSyncMedia(): isSameAccount="),
    ),
)

@Suppress("unused")
val backupFrequencyPatch = patch(
    name = "Backup frequency",
    description = "Adds an auto-backup frequency option to Nezumi Settings (every 1, 2, 6 or 12 hours) " +
        "for chat and media backups. Zalo's own interval is used when it is shorter.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BACKUP_FREQUENCY)
        check(DbBackupIntervalFingerprint.matchAll(1..1).size == 1)
        check(MediaBackupIntervalFingerprint.matchAll(1..1).size == 1)

        val dbMethod = DbBackupIntervalFingerprint.method
        val dbResult = DbBackupIntervalFingerprint.instructionMatches[3]
        val dbRegister = (dbResult.instruction as OneRegisterInstruction).registerA
        check(dbRegister + 1 < 16)
        dbMethod.addInstructions(dbResult.index + 1, """
            invoke-static {v$dbRegister, v${dbRegister + 1}}, $BACKUP_FREQUENCY->dbInterval(J)J
            move-result-wide v$dbRegister
        """.trimIndent())

        val mediaMethod = MediaBackupIntervalFingerprint.method
        val mediaMul = MediaBackupIntervalFingerprint.instructionMatches[6]
        val mediaRegister = (mediaMul.instruction as OneRegisterInstruction).registerA
        check(mediaRegister + 1 < 16)
        mediaMethod.addInstructions(mediaMul.index + 1, """
            invoke-static {v$mediaRegister, v${mediaRegister + 1}}, $BACKUP_FREQUENCY->mediaInterval(J)J
            move-result-wide v$mediaRegister
        """.trimIndent())

        registerHooks(PatchId.BACKUP_FREQUENCY, dbMethod, mediaMethod)
        attachNezumiSettings("attachBackupFrequency")
    }
}
