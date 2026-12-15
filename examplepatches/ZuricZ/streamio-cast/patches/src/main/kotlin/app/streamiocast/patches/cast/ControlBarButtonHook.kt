package app.streamiocast.patches.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

internal const val EXTENSION_CAST_CLICK = "L$EXTENSION_PACKAGE/CastClick;"
private const val CAST_CLICK_PLACEHOLDER = "L$EXTENSION_PACKAGE/Function0Placeholder;"

/**
 * Puts the cast button into Stremio's player control bar. Stremio draws the bar's icons with one
 * composable, `(modifier, @DrawableRes icon, description, tint, enabled, onClick, composer, changed,
 * defaults)` (`jn.c` in 2.7.0); its last icon is the external player button
 * (`R.drawable.external_player`). Right after that call the patch calls CastButton.compose with the
 * same composer, which draws one more icon with the same function. Both are found by the drawable id
 * and the function's shape, not by obfuscated names.
 */
internal object ControlBarButtonHook {
    private val logger = Logger.getLogger(ControlBarButtonHook::class.java.name)

    /** @return The icon function as `class->method` for CastConfig.barButton(), or null. */
    fun apply(appTypes: Set<String>): String? {
        if (!hasResourceId(ResourceType.DRAWABLE, "external_player")) {
            logger.warning("Cast button: Stremio has no external_player icon, so no cast button in the control bar")
            return null
        }
        val iconId = resourceId(ResourceType.DRAWABLE, "external_player").toInt()

        data class Site(val type: String, val method: String, val index: Int, val composer: Int, val function: MethodReference)
        val sites = ArrayList<Site>()
        classDefForEach { classDef ->
            if (classDef.type !in appTypes) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                // The register that holds the icon id, and the call that gets it as its icon.
                var iconRegister = -1
                instructions.forEachIndexed { index, instruction ->
                    if (instruction is NarrowLiteralInstruction && instruction is OneRegisterInstruction &&
                        instruction.narrowLiteral == iconId
                    ) {
                        iconRegister = instruction.registerA
                        return@forEachIndexed
                    }
                    if (iconRegister < 0 || instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return@forEachIndexed
                    val call = instruction as RegisterRangeInstruction
                    val function = (instruction as ReferenceInstruction).reference as MethodReference
                    if (!isIconButton(function) || call.startRegister + 1 != iconRegister) return@forEachIndexed
                    sites += Site(classDef.type, key(method), index, call.startRegister + 6, function)
                    iconRegister = -1
                }
            }
        }

        val site = sites.singleOrNull() ?: run {
            logger.warning("Cast button: found ${sites.size} external player buttons in Stremio's control bar, expected 1")
            return null
        }
        mutableClassDefBy(site.type).methods.first { key(it) == site.method }.addInstructions(
            site.index + 1,
            "invoke-static/range { v${site.composer} .. v${site.composer} }, $EXTENSION_CAST_BUTTON->compose(Ljava/lang/Object;)V",
        )

        // The click handler implements the app's Function0 (the function's onClick type).
        val click = mutableClassDefBy(EXTENSION_CAST_CLICK)
        val function0 = site.function.parameterTypes[5].toString()
        val index = click.interfaces.indexOf(CAST_CLICK_PLACEHOLDER)
        if (index < 0) error("CastClick does not implement its Function0 placeholder")
        click.interfaces[index] = function0

        logger.info("Cast button: added to Stremio's control bar after the external player button (${site.function.definingClass}->${site.function.name}, onClick $function0)")
        val owner = site.function.definingClass
        return owner.substring(1, owner.length - 1).replace('/', '.') + "->" + site.function.name
    }

    /** `(L…;ILjava/lang/String;Ljava/lang/Integer;ZL…;L…;II)V`, static. */
    private fun isIconButton(function: MethodReference): Boolean {
        val p = function.parameterTypes.map(CharSequence::toString)
        return function.returnType == "V" && p.size == 9 &&
            p[0].startsWith("L") && p[1] == "I" && p[2] == "Ljava/lang/String;" && p[3] == "Ljava/lang/Integer;" &&
            p[4] == "Z" && p[5].startsWith("L") && p[6].startsWith("L") && p[7] == "I" && p[8] == "I"
    }

    private fun key(method: Method) = method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
}
