package app.voidhack.patches.applemusic.fixes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.shared.appleMusic710Compatibility
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RESPONSE = "Lcom/apple/android/music/mediaapi/repository/MediaApiResponse;"
private const val ATTRIBUTES = "Lcom/apple/android/music/mediaapi/models/internals/Attributes;"

private object PlaylistResponseMerge : Fingerprint(
    parameters = listOf(RESPONSE, RESPONSE, "Ljava/util/Set;", "Ljava/util/Set;", "L"),
    returnType = "Ljava/lang/Object;",
    filters = listOf("setDurationInMillis", "getTrackCount", "setTrackCount", "setDescription", "setAudioTraits").map {
        methodCall(definingClass = ATTRIBUTES, name = it)
    },
)

@Suppress("unused")
val playlistHeaderMetadataPatch = appleMusicBytecodePatch(
    name = "Fix playlist header metadata",
    description = "Keeps audio badges and the updated date when a playlist refresh omits them from the catalog response.",
    default = false,
) {
    category("Fixes")

    compatibleWith(appleMusic710Compatibility)

    execute {
        val merge = PlaylistResponseMerge.method
        val code = merge.instructions.toList()
        val getter = code.indices.single { index ->
            val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == ATTRIBUTES && call.name == "getTrackCount"
        }
        val source = (code[getter] as FiveRegisterInstruction).registerC
        val setter = (code[getter + 4] as ReferenceInstruction).reference as MethodReference
        check(setter.definingClass == ATTRIBUTES && setter.name == "setTrackCount")
        val target = (code[getter + 4] as FiveRegisterInstruction).registerC
        for ((offset, register) in listOf(1 to source, 4 to target)) {
            val guard = code[getter - offset]
            check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == register)
        }

        val helper = ImmutableMethod(
            merge.definingClass, "voidhackMergePlaylistHeader", List(2) { ImmutableMethodParameter(ATTRIBUTES, null, null) },
            "V", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(4),
        ).toMutable()
        helper.addInstructions(0, """
            invoke-virtual {p0}, $ATTRIBUTES->getAudioTraits()Ljava/lang/Integer;
            move-result-object v0
            if-eqz v0, :traits
            invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
            move-result v0
            if-nez v0, :date
            :traits
            invoke-virtual {p1}, $ATTRIBUTES->getAudioTraits()Ljava/lang/Integer;
            move-result-object v0
            if-eqz v0, :date
            invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
            move-result v1
            if-lez v1, :date
            invoke-virtual {p0, v0}, $ATTRIBUTES->setAudioTraits(Ljava/lang/Integer;)V
            :date
            invoke-virtual {p0}, $ATTRIBUTES->getLastModifiedDate()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p1}, $ATTRIBUTES->getLastModifiedDate()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v1
            if-nez v1, :done
            invoke-virtual {p0, v0}, $ATTRIBUTES->setLastModifiedDate(Ljava/lang/String;)V
            :done
            return-void
        """)
        mutableClassDefBy(merge.definingClass).methods.add(helper)
        merge.addInstruction(getter, "invoke-static {v$target, v$source}, ${merge.definingClass}->${helper.name}($ATTRIBUTES$ATTRIBUTES)V")
    }
}
