package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Block background trackers (issue 130). Zalo's servers can turn each of these off, and Zalo then skips the whole
// tracker, so its own setting is answered with "off". Location the user shares and the map picker do not read them.
private val TRACKER_SETTINGS = listOf(
    "platform.location.allow_startup_passive_location",
    "platform.location.enable_gallery_submit_device_location",
    "platform.cpu_tracker.enable",
    "platform.memory_tracker.enable",
    // Reports that a phone call with a friend was seen; the call's line in the chat does not depend on it.
    "features@voip@log_for_native_call",
    "features@sync_messages@logging@enable_daily_log",
)

/** Reports each new photo in the gallery, with the coordinates stored in it next to the device's own. */
private object GalleryReportFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("lon_img"), string("lat_img"), string("lat_device")),
)

private fun MutableMethod.indexOfString(value: String) = implementation!!.instructions.withIndex().single {
    ((it.value as? ReferenceInstruction)?.reference as? StringReference)?.string == value
}.index

@Suppress("unused")
val blockBackgroundTrackersPatch = patch(
    name = "Block background trackers",
    description = "Blocks the location, CPU, memory, phone call and backup reports Zalo makes in the background, " +
        "with a switch in Nezumi's Settings.",
    default = true,
) {
    category("Privacy & security")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BLOCK_BACKGROUND_TRACKERS)

        val readers = TRACKER_SETTINGS.map { setting ->
            val reader = Fingerprint(filters = listOf(string(setting)))
            check(reader.matchAll(1..1).size == 1) { "Expected one reader of $setting" }
            reader.method.also { it.filterResultAfter(it.indexOfString(setting), "$BACKGROUND_TRACKERS->setting(I)I") }
        }

        check(GalleryReportFingerprint.matchAll(1..1).size == 1)
        val report = GalleryReportFingerprint.method
        listOf("lon_img", "lat_img").forEach { name ->
            // put(name, value): the double is in the call's last two registers.
            val index = report.indexOfString(name) + 1
            val put = report.getInstruction<FiveRegisterInstruction>(index)
            check(put.opcode == Opcode.INVOKE_VIRTUAL && put.registerCount == 4) { "$name is not put right away" }
            val value = put.registerE
            check(put.registerF == value + 1)
            report.addInstructions(index, """
                invoke-static/range {v$value .. v${put.registerF}}, $BACKGROUND_TRACKERS->photoCoordinate(D)D
                move-result-wide v$value
            """.trimIndent())
        }

        registerHooks(PatchId.BLOCK_BACKGROUND_TRACKERS, *readers.distinct().toTypedArray())
        registerTouched(PatchId.BLOCK_BACKGROUND_TRACKERS, report)
        attachNezumiSettings("attachBlockBackgroundTrackers")
    }
}
