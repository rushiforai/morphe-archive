package app.template.patches.opera.gx

import app.template.patches.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.opera.OPERA_GX_DIRECT_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.*

/** Pinned to the direct GX 3.3.19 preference classes. No writes to stored settings. */
@Suppress("unused")
val gxStartPage = gxDefaults("GX quiet start page", "Start with Highlights and Top sites off.", mapOf(
    "Lph8;" to ("show_top_sites" to 1),
    "Lwg8;" to ("highlights" to 1),
))

@Suppress("unused")
val gxPrivacyDefaultsPatch = gxDefaults(
    name = "GX ad blocking and promotion defaults",
    description = "Enables ad blocking by default. Disables promotional notifications, trending and extended statistics by default in GX 3.3.19.",
    targets = mapOf(
            "Lxf8;" to ("ad_blocking" to 0),
            "Ljh8;" to ("promotional_notification" to 1),
            "Lpg8;" to ("extended_statistics" to 1),
            "Lqh8;" to ("show_trending" to 1),
    ),
)

private fun gxDefaults(name: String, description: String, targets: Map<String, Pair<String, Int>>) = patch(
    name = name, description = description, default = false,
) {
    compatibleWith(OPERA_GX_DIRECT_COMPATIBILITY)
    execute {
        val seen = mutableSetOf<String>()
        classDefForEach { cls ->
            val (key, old) = targets[cls.type] ?: return@classDefForEach
            fun reject(): Nothing = throw PatchException("Unknown GX preference layout for $key")
            if (!seen.add(cls.type) || cls.superclass != "Lgi8;") reject()
            val m = mutableClassDefBy(cls).methods.singleOrNull { it.name == "<clinit>" } ?: reject()
            val impl = m.implementation ?: reject()
            val code = impl.instructions.toList()
            if (impl.registerCount != 4 || impl.tryBlocks.isNotEmpty() ||
                code.map { it.opcode } != listOf(Opcode.NEW_INSTANCE, Opcode.SGET_OBJECT, Opcode.CONST_4,
                    Opcode.CONST_STRING, Opcode.INVOKE_DIRECT, Opcode.SPUT_OBJECT, Opcode.RETURN_VOID)) reject()
            fun reg(i: Int) = (code[i] as OneRegisterInstruction).registerA
            fun ref(i: Int) = (code[i] as ReferenceInstruction).reference
            val call = code[4] as Instruction35c
            val init = call.reference as? MethodReference ?: reject()
            val source = ref(1) as? FieldReference ?: reject()
            val dest = ref(5) as? FieldReference ?: reject()
            if ((ref(0) as? TypeReference)?.type != cls.type || reg(0) != 0 ||
                source.definingClass != "Lal8;" || source.name != "P" || source.type != "Lal8;" ||
                reg(1) != 1 || reg(2) != 2 || (code[2] as NarrowLiteralInstruction).narrowLiteral != old ||
                reg(3) != 3 || (ref(3) as? StringReference)?.string != key ||
                init.definingClass != "Lgi8;" || init.name != "<init>" || init.returnType != "V" ||
                init.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Lal8;", "Z") ||
                call.registerCount != 4 || call.registerC != 0 || call.registerD != 3 ||
                call.registerE != 1 || call.registerF != 2 || reg(5) != 0 ||
                dest.definingClass != cls.type || dest.type != cls.type || dest.name != "V") reject()
            m.replaceInstruction(2, BuilderInstruction11n(Opcode.CONST_4, 2, 1 - old))
            patchLog.info("GX default $key changed from $old to ${1 - old}")
        }
        if (seen != targets.keys) throw PatchException("Missing GX 3.3.19 preference definitions")
    }
}
