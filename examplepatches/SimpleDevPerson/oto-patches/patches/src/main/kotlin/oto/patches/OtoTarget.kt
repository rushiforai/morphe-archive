package oto.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SERVICE = "Lcom/piyush/music/service/MusicService;"
internal const val SONG = "Lcom/piyush/music/models/Song;"
internal const val ROW = "Lcom/piyush/music/models/QueueSong;"
internal const val SETTINGS = "Lcom/piyush/music/fragments/settings/SettingsMainFragment;"
internal const val VERSION = "5.1.8"
internal const val VERSION_CODE = 280050108
private const val PACKAGE = "com.piyush.music"

internal val otoTarget = Compatibility(
    packageName = PACKAGE,
    name = "Oto Music",
    apkFileType = ApkFileType.APKM,
    targets = listOf(AppTarget(version = VERSION, versionCode = VERSION_CODE, minSdk = 28)),
)

internal fun verifyTarget() {
    val metadata = packageMetadata
    if (metadata.packageName != PACKAGE || metadata.versionName != VERSION ||
        metadata.versionCode != VERSION_CODE.toString()
    ) {
        throw PatchException("Richiesto $PACKAGE $VERSION ($VERSION_CODE), trovato " +
            "${metadata.packageName} ${metadata.versionName} (${metadata.versionCode})")
    }
}

internal fun method(
    label: String,
    owner: String,
    signature: String,
    vararg anchors: String,
): MutableMethod {
    val type = mutableClassDefByOrNull(owner)
        ?: throw PatchException("Fingerprint $label: classe assente ($owner)")
    val matches = type.methods.filter {
        it.name + "(" + it.parameterTypes.joinToString("") + ")" + it.returnType == signature
    }
    val match = matches.singleOrNull()
        ?: throw PatchException("Fingerprint $label: trovati ${matches.size} metodi per $owner->$signature")
    val references = match.implementation?.instructions.orEmpty().mapNotNull {
        val reference = (it as? ReferenceInstruction)?.reference
        (reference as? StringReference)?.string ?: reference?.toString()
    }.toSet()
    val missing = anchors.filterNot(references::contains)
    if (match.implementation == null || missing.isNotEmpty()) {
        throw PatchException("Fingerprint $label ($owner->$signature): riferimenti assenti $missing")
    }
    return match
}

internal fun MutableMethod.reference(label: String, reference: String, occurrence: Int = 0, count: Int = 1): Int {
    val matches = implementation!!.instructions.mapIndexedNotNull { index, instruction ->
        if ((instruction as? ReferenceInstruction)?.reference?.toString() == reference) index else null
    }
    if (matches.size != count) throw PatchException("Fingerprint $label: $reference compare ${matches.size} volte, attese $count")
    return matches[occurrence]
}

internal fun MutableMethod.uniqueReturn(label: String): Int {
    val matches = implementation!!.instructions.indices.filter { implementation!!.instructions[it].opcode == Opcode.RETURN_VOID }
    return matches.singleOrNull() ?: throw PatchException("Fingerprint $label: atteso un solo return-void, trovati ${matches.size}")
}
