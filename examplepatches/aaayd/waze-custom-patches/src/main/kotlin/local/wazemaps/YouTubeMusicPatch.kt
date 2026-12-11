package local.wazemaps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MUSIC_EXTENSION = "Llocal/wazemaps/music/PatchedYouTubeMusic;"
private const val NATIVE_MANAGER = "Lcom/waze/NativeManager;"

private fun loadsPartnerConfig(method: Method, index: Int): Boolean {
    val instruction = method.code()[index]
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) && ref.definingClass == NATIVE_MANAGER &&
        ref.parameterTypes.isEmpty() && ref.returnType == method.definingClass
}

/** The synchronized refresh that turns the native partner configuration into the audio app map. */
internal fun BytecodePatchContext.partnerRefresh(): Pair<MutableMethod, Int> {
    val refresh = findMethod("audio partner refresh") { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameters() && method.returnType == "V" &&
            method.strings().any { it.startsWith("updateAppList:") } && method.code().indices.any { loadsPartnerConfig(method, it) }
    }
    val code = refresh.code()
    val load = code.indices.filter { loadsPartnerConfig(refresh, it) }.singleOrNull()
        ?: throw PatchException("Waze structure changed: audio partner configuration is loaded more than once")
    if (code.getOrNull(load + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT)
        throw PatchException("Waze structure changed: audio partner configuration result is not stored")
    return refresh to load + 1
}

internal fun BytecodePatchContext.partnerIconUrl(owner: String): MutableMethod =
    mutableClassDefBy(owner).methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/lang/String;" &&
            method.parameters("Landroid/content/res/Resources;", "Ljava/lang/String;") && method.strings().any { ".png" in it }
    }.singleOrNull() ?: throw PatchException("Waze structure changed: audio partner icon URL builder not found")

@Suppress("unused")
val youTubeMusicPatch = bytecodePatch(
    name = "Patched YouTube Music support",
    description = "Offer a repackaged YouTube Music (patched with Morphe or ReVanced) in Waze's audio player. The original YouTube Music keeps working. Requires Waze's server list to include YouTube Music.",
    default = true
) {
    compatibleWith(Compatibility(
        packageName = "com.waze", name = "Waze", apkFileType = ApkFileType.XAPK,
        signatures = setOf("03637f6c5d8f604e6fdb79a6ffbfa578de4e318f8da22fc6106665247f8807d7"),
        targets = TESTED_WAZE_VERSIONS.map { AppTarget(it) }
    ))
    dependsOn(refreshWazeSkins)
    extendWith("extensions/youtube-music.dex")
    execute {
        val (refresh, result) = partnerRefresh()
        val config = (refresh.code()[result] as OneRegisterInstruction).registerA
        refresh.addInstructions(result + 1,
            "invoke-static/range {v$config .. v$config}, $MUSIC_EXTENSION->onConfigurationLoaded(Ljava/lang/Object;)V")
        partnerIconUrl(refresh.definingClass).addInstructions(0, """
            invoke-static/range {p1 .. p1}, $MUSIC_EXTENSION->iconPackage(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """)
    }
}
