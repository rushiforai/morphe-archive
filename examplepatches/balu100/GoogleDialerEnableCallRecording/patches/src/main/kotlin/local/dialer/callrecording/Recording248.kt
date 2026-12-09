package local.dialer.callrecording

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ORIGINAL_PHONE_PACKAGE = "com.google.android.dialer"
internal const val CLONED_PHONE_PACKAGE = "com.google.android.dialer.morphe"
private const val PHONE_248_VERSION = "248.0.1022333004"
private const val PHONE_248_VERSION_CODE = 20264708
private val recordingDiagnostics = GATE_PROVENANCE + setOf(
    COUNTRY_DISABLED,
    FEATURE_ENABLED,
    FLAG_DISABLED,
    AUDIO_FEATURE,
    "Call recording is enabled by OEM override",
    "Call recording is supported",
)

internal fun BytecodePatchContext.requireOriginalPhone248() {
    if (packageMetadata.packageName != ORIGINAL_PHONE_PACKAGE ||
        packageMetadata.versionName != PHONE_248_VERSION ||
        packageMetadata.versionCode != PHONE_248_VERSION_CODE.toString()) {
        throw PatchException("Expected the original Google Phone $PHONE_248_VERSION APK (version code $PHONE_248_VERSION_CODE)")
    }
}

private val repairPhone248Connection = bytecodePatch(default = false) {
    execute {
        requireOriginalPhone248()
        handleDroidGuardRejection()
    }
}

@Suppress("unused")
val cloneAndRecordPhone248 = bytecodePatch(
    name = "Clone Google Phone and enable call recording (248 test)",
    description = "Build a separate Google Phone clone with the manual Record button and clone crash fixes. Direct call audio still requires system permission.",
) {
    compatibleWith(
        Compatibility(
            name = "Google Phone",
            packageName = ORIGINAL_PHONE_PACKAGE,
            appIconColor = 0x1A73E8,
            targets = listOf(AppTarget(
                PHONE_248_VERSION,
                versionCode = PHONE_248_VERSION_CODE,
                description = "Clone patch verified in Morphe Desktop. Direct call recording failed on the tested POCO.",
            )),
        ),
    )
    dependsOn(repairPhone248Connection, phoneLookup248, clonePhone248)
    execute {
        requireOriginalPhone248()
        val target = Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            filters = listOf(string(COUNTRY_DISABLED)),
            custom = { method, _ ->
                val body = method.implementation
                body != null && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    body.registerCount > 1 && body.tryBlocks.isEmpty() &&
                    method.exactStrings().containsAll(recordingDiagnostics)
            },
        ).matchAllOrNull().orEmpty().singleOrNull()
            ?: throw PatchException("Phone 248: missing or ambiguous manual recording availability method")
        target.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
