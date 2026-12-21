package app.swiftbackup.patches.cloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.swiftbackup.patches.shared.Constants.COMPATIBILITY_SWIFTBACKUP
import app.swiftbackup.patches.shared.WIFI_DETAILS
import app.swiftbackup.patches.shared.appBridgePatch
import app.swiftbackup.patches.shared.instructionList
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val WIFI_FALLBACK = "Lapp/morphe/extension/swiftbackup/WifiFallback;"

/**
 * Swift Backup finds the Wi-Fi backup through Firebase metadata at users/<uid>/cloud_v1/<cloudDir>/wifi
 * (driveId and fileSize). When that entry is missing or has no file id, as after a reinstall or with
 * metadata kept locally, WifiActivity reports "No backup in cloud" although wifi_networks.wfi exists
 * in Google Drive, WebDAV, SMB, etc.
 *
 * Every result of the native lookup now passes through WifiFallback, which keeps a result that has a
 * file id and otherwise lists the Wi-Fi backup files in the connected cloud, caches the first one in
 * the metadata and returns it.
 */
@Suppress("unused")
val swiftBackupCloudWifiPatch = bytecodePatch(
    name = "Swift Backup Cloud WiFi Backups",
    description = "Detects and restores existing WiFi backups from cloud storage when metadata is missing from the local database.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWIFTBACKUP)
    dependsOn(appBridgePatch)

    execute {
        val method = WifiCloudDetailsLookupFingerprint.method
        val returns = method.instructionList.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }

        // Replace each return in place so branch labels on it stay valid, then return the resolved details.
        for (index in returns.reversed()) {
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA
            method.replaceInstruction(
                index,
                "invoke-static {v$register}, $WIFI_FALLBACK->resolve(Ljava/lang/Object;)Ljava/lang/Object;"
            )
            method.addInstructions(index + 1, """
                move-result-object v$register
                check-cast v$register, $WIFI_DETAILS
                return-object v$register
            """.trimIndent())
        }

        println("SwiftBackup: Cloud WiFi metadata fallback hooked (${returns.size} lookup results)")
    }
}
