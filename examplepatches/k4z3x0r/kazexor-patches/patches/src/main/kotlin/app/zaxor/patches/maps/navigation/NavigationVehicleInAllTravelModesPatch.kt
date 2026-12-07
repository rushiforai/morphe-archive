package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val NAVATAR_MODES = "Lapp/danielthemaniel/patches/googlemaps/extension/NavatarModes;"

private fun BytecodePatchContext.findEnumWith(vararg names: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { c ->
        if (c.superclass != "Ljava/lang/Enum;") return@classDefForEach
        val strings = c.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
        if (names.all { it in strings }) found += c
    }
    return found.singleOrNull()
        ?: throw PatchException("expected one enum with ${names.toList()}, found ${found.map { it.type }}")
}

private fun findEnumField(enumCls: ClassDef, name: String): String {
    val insns = enumCls.methods.first { it.name == "<clinit>" }.implementation!!.instructions.toList()
    val at = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == name }
    if (at < 0) throw PatchException("${enumCls.type} has no $name")
    return insns.drop(at).firstNotNullOfOrNull { insn ->
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { insn.opcode == Opcode.SPUT_OBJECT && it.type == enumCls.type }?.name
    } ?: throw PatchException("${enumCls.type}.$name is never stored")
}

private fun Method.readsField(owner: String, field: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? FieldReference)
        ?.let { f -> f.definingClass == owner && f.name == field } == true
} == true

private fun Method.invokesOrdinal() = implementation?.instructions?.any {
    it.opcode == Opcode.INVOKE_VIRTUAL &&
        ((it as ReferenceInstruction).reference as? MethodReference)?.name == "ordinal"
} == true

/**
 * Enables the user's chosen 3D driving vehicle (or custom navatar) in walking, cycling,
 * two-wheeler, taxi, and transit navigation modes too. Toggleable live in Customization Hub.
 * Based on Dan1elTheMan1el/Morphe-Patches (GPL-3.0).
 */
@Suppress("unused")
val navatarAllTravelModesPatch = bytecodePatch(
    name = "Navigation vehicle in all travel modes",
    description = "Shows your chosen 3D driving vehicle while navigating on foot, by bike, two-wheeler, taxi, " +
        "or transit instead of the plain blue arrow. Toggleable live in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val puckMode = findEnumWith("NAVIGATION_CUSTOM_3D_CHEVRON_BICYCLE")
        val bicycle = findEnumField(puckMode, "NAVIGATION_CUSTOM_3D_CHEVRON_BICYCLE")

        val selectors = mutableListOf<Pair<String, String>>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            c.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == puckMode.type &&
                    m.parameterTypes.size == 1 && m.readsField(puckMode.type, bicycle) && m.invokesOrdinal()
            }.forEach { selectors += c.type to it.parameterTypes[0].toString() }
        }
        val (owner, travel) = selectors.singleOrNull()
            ?: throw PatchException("expected one travel mode -> marker selector, found $selectors")

        val ownerDef = mutableClassDefBy(owner)
        val select = ownerDef.methods.single { m ->
            m.returnType == puckMode.type && m.parameterTypes.map(CharSequence::toString) == listOf(travel) &&
                m.readsField(puckMode.type, bicycle)
        }
        val allowed = ownerDef.methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == travel && m.invokesOrdinal()
        }.singleOrNull() ?: throw PatchException("$owner has no single (route, travel mode) gate")

        listOf(select to "p1", allowed to "p2").forEach { (m, r) ->
            m.addInstructions(
                0,
                """
                    invoke-static/range { $r .. $r }, $NAVATAR_MODES->travel(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object $r
                    check-cast $r, $travel
                """,
            )
        }
        markZaxorPatched("navatarAllModesPatched")
    }
}
