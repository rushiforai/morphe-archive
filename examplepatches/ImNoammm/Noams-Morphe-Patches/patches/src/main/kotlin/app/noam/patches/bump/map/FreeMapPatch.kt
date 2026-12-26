package app.noam.patches.bump.map

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.Found
import app.noam.patches.bump.shared.caseOf
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.deadFrom
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MAPBOX = "Lcom/mapbox/"
private const val MAP_VIEW = "Lcom/mapbox/maps/MapView;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private val freeMapStylePatch = resourcePatch(
    description = "Adds the free map's style to the app.",
) {
    execute {
        val style = object {}.javaClass.getResourceAsStream("/bump/map.json")?.readBytes()
            ?: throw PatchException("The free map's style is missing")
        val asset = get("assets/noam/map.json", false)
        asset.parentFile.mkdirs()
        asset.writeBytes(style)
    }
}

/** One instruction of a method: where it is, and which case of a merged method it belongs to. */
private class Place(val method: Found, val index: Int, val instruction: Instruction, val case: Int?)

/** The only instruction like this in the app's own code. */
private fun BytecodePatchContext.place(what: String, matches: (Instruction) -> Boolean): Place {
    val found = findMethods { classDef, _, code -> !classDef.type.startsWith(MAPBOX) && code.any(matches) }.singleOrNull()
        ?: throw PatchException("Not one place that $what")
    val code = classDefBy(found.type).methods.single { it.key() == found.key }.code()
    val index = code.indexOfFirst(matches)
    return Place(found, index, code[index], caseOf(code, index))
}

@Suppress("unused")
val freeMapPatch = bytecodePatch(
    name = "Map without root",
    description = "Google only sends Bump's map to an app signed by amo, so without root it stays empty. This shows a " +
        "free map from OpenStreetMap instead, in Bump's own colors, with satellite photos too. With root (Root mount " +
        "mode) Bump keeps Google's map.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, freeMapStylePatch)

    execute {
        markFeature("freeMap")

        // Bump draws every map through one interface with two engines behind it: Google's, and Mapbox's for the globe
        // of its recap. Both come out of merged providers. Mapbox's engine takes the object that sets Mapbox's token.
        val token = place("sets Mapbox's token") {
            it.methodReference?.let { ref -> ref.definingClass == "Lcom/mapbox/common/MapboxOptions;" && ref.name == "setAccessToken" } == true
        }.method.type
        val tokenProvider = place("makes the object with Mapbox's token") { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == token }
        val engineProvider = place("makes Mapbox's engine") {
            it.opcode == Opcode.INVOKE_DIRECT && it.methodReference?.parameterTypes?.firstOrNull()?.toString() == token
        }
        val engine = classDefBy(engineProvider.instruction.methodReference!!.definingClass)
        val (engines, draw) = engine.interfaces.flatMap { type -> classDefBy(type).methods.map { type to it } }
            .singleOrNull { (_, method) -> method.parameterTypes.any { it.toString() == "Lkotlin/jvm/functions/Function1;" } }
            ?: throw PatchException("Mapbox's engine has not one method that draws a map")

        // Google's engine is the other one behind that interface, and names the same group of map plugins.
        val plugins = engine.methods.single { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == token }
            .code().firstOrNull { it.opcode == Opcode.CONST_CLASS }?.typeReference
        val google = buildList { classDefForEach { if (it.type != engine.type && engines in it.interfaces) add(it.type) } }
            .singleOrNull() ?: throw PatchException("Not one other map engine")
        fun Instruction.namesPlugins() = opcode == Opcode.CONST_CLASS && typeReference == plugins
        val googleProvider = findMethods { _, method, code ->
            method.parameterTypes.isEmpty() && method.returnType == OBJECT && code.any { it.namesPlugins() } &&
                code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == google }
        }.singleOrNull() ?: throw PatchException("Not one provider of Google's engine")

        // Without root it hands out a Mapbox engine instead.
        val source = classDefBy(engineProvider.method.type).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "B"
        }?.parameterTypes?.first() ?: throw PatchException("Unknown provider of Mapbox's engine")
        mutable(googleProvider).apply {
            val code = code()
            val end = (code.indexOfFirst { it.namesPlugins() } until code.size).first { code[it].opcode == Opcode.RETURN_OBJECT }
            val result = (code[end] as OneRegisterInstruction).registerA
            // Nothing else is needed anymore right before the return.
            val (provider, case) = (0..2).filter { it != result }
            addInstructionsWithLabels(
                end,
                """
                    invoke-static { }, ${Constants.FREE_MAP}->needed()Z
                    move-result v$provider
                    if-eqz v$provider, :noam_google
                    new-instance v$provider, ${tokenProvider.method.type}
                    const/16 v$case, ${tokenProvider.case}
                    invoke-direct { v$provider, v$case }, ${tokenProvider.method.type}-><init>(B)V
                    new-instance v$result, ${engineProvider.method.type}
                    const/16 v$case, ${engineProvider.case}
                    invoke-direct { v$result, v$provider, v$case }, ${engineProvider.method.type}-><init>(${source}B)V
                    invoke-virtual { v$result }, ${engineProvider.method.type}->invoke()$OBJECT
                    move-result-object v$result
                    invoke-static { v$result }, ${Constants.FREE_MAP}->engine($OBJECT)V
                """,
                ExternalLabel("noam_google", getInstruction(end)),
            )
        }

        // Its users take it by the interface; the one that takes it as Google's class only passes it on.
        fun List<Instruction>.takesGoogle(index: Int) = index > 1 && this[index].opcode == Opcode.CHECK_CAST &&
            this[index].typeReference == google && this[index - 2].methodReference?.definingClass == googleProvider.type
        findMethods { _, _, code -> code.indices.any { code.takesGoogle(it) } }.forEach { found ->
            mutable(found).apply {
                val code = code()
                code.indices.filter { code.takesGoogle(it) }.forEach {
                    replaceInstruction(it, "check-cast v${(code[it] as OneRegisterInstruction).registerA}, $engines")
                }
            }
        }

        mutableClassDefBy(engine.type).methods.single { it.key() == draw.key() }
            .addInstruction(0, "invoke-static/range { p0 .. p0 }, ${Constants.FREE_MAP}->drawing($OBJECT)V")

        // The map's style: loader = load(null, look, ...), then style = (String) loader.getValue().
        val styles = findMethods { classDef, method, code ->
            !classDef.type.startsWith(MAPBOX) && AccessFlags.STATIC.isSet(method.accessFlags) &&
                code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == "Lcom/mapbox/maps/TransitionOptions\$Builder;" }
        }.singleOrNull() ?: throw PatchException("Not one place that styles Mapbox's map")
        mutable(styles).apply {
            val code = code()
            val cast = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.typeReference == STRING }
            if (cast < 4 || code[cast - 4].opcode != Opcode.INVOKE_STATIC || code[cast - 2].opcode != Opcode.INVOKE_INTERFACE) {
                throw PatchException("Unknown way to load the map's style")
            }
            val look = (code[cast - 4] as FiveRegisterInstruction).registerD
            val style = (code[cast] as OneRegisterInstruction).registerA
            val loader = (0..15).firstOrNull { it != look && it != style && code.deadFrom(it, cast + 1) }
                ?: throw PatchException("No free register for the map's style")
            addInstructions(
                cast + 1,
                """
                    invoke-static { v$loader, v$look, v$style }, ${Constants.FREE_MAP}->style($OBJECT$OBJECT$STRING)$STRING
                    move-result-object v$style
                """,
            )
            addInstruction(cast - 2, "move-object v$loader, v$style")
        }

        val view = place("makes Mapbox's view") {
            it.opcode == Opcode.INVOKE_DIRECT && it.methodReference?.let { ref -> ref.definingClass == MAP_VIEW && ref.name == "<init>" } == true
        }
        val register = (view.instruction as FiveRegisterInstruction).registerC
        mutable(view.method).addInstruction(
            view.index + 1,
            "invoke-static/range { v$register .. v$register }, ${Constants.FREE_MAP}->made(Landroid/widget/FrameLayout;)V",
        )
    }
}
