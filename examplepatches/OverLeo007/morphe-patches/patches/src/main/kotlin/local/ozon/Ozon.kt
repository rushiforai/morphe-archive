package local.ozon

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PACKAGE = "ru.ozon.app.android"
internal const val APP = "Lru/ozon/app/android/"

internal val ozon = Compatibility(
    name = "Ozon",
    packageName = PACKAGE,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x005BFF,
    targets = listOf(AppTarget(version = VERSION, versionCode = CODE, minSdk = 26)),
)

internal fun target(
    type: String, name: String, result: String, vararg args: String?,
    filters: List<InstructionFilter>? = null,
): MutableMethod {
    val apk = packageMetadata
    check(apk.packageName == PACKAGE && apk.versionName == VERSION && apk.versionCode == CODE.toString()) {
        "Unsupported APK: " + apk.packageName + " " + apk.versionName + " (" + apk.versionCode + ")"
    }
    return Fingerprint(
        definingClass = type,
        name = name,
        returnType = result,
        parameters = args.map { it ?: "L" },
        filters = filters,
    ).method
}

internal fun MutableMethod.referenceIndex(descriptor: String): Int {
    val hits = instructions.indices.filter {
        (instructions[it] as? ReferenceInstruction)?.reference?.toString() == descriptor
    }
    return checkNotNull(hits.singleOrNull()) {
        "Expected one reference to $descriptor in $definingClass->$name, found " + hits.size
    }
}
