package app.yologurt.patches.vivaldi.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val GAME_KEY = "show_vivaldi_game_in_menu"
private const val SAVE_DEFAULT_METHOD = "patch_saveGameMenuDefault"

/** The Vivaldia game switch in Settings, which also reads the setting. */
internal object GamePreferenceFingerprint : Fingerprint(
    definingClass = "Lorg/vivaldi/browser/preferences/VivaldiGamePreference;",
    filters = listOf(
        string(GAME_KEY),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean", location = MatchAfterWithin(5)),
    )
)

@Suppress("unused")
val hideGameByDefaultPatch = patch(
    name = "Hide Vivaldia Games by default",
    description = "Turns off \"Show Vivaldia Game In Menu\" by default. You can still reenable it in settings if you're weird.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    execute {
        val menuMethod = AppMenuItemsFingerprint.method
        val menuClass = AppMenuItemsFingerprint.classDef

        // Saves "off" for the setting if it has never been saved, so every place that reads it
        // with a default of "on" (and the Settings switch) sees "off" instead.
        menuClass.methods.add(
            ImmutableMethod(
                menuClass.type,
                SAVE_DEFAULT_METHOD,
                listOf(
                    ImmutableMethodParameter("Landroid/content/SharedPreferences;", null, null),
                    ImmutableMethodParameter("Ljava/lang/String;", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-interface { p0, p1 }, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :done
                        invoke-interface { p0 }, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                        move-result-object v0
                        const/4 v1, 0x0
                        invoke-interface { v0, p1, v1 }, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                        move-result-object v0
                        invoke-interface { v0 }, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                        :done
                        return-void
                    """
                )
            }
        )

        // Call it right before each read of the setting.
        fun MutableMethod.saveDefaultBeforeRead() {
            val instructions = implementation!!.instructions
            val keyIndex = instructions.indexOfFirst {
                it is Instruction21c && (it.reference as? StringReference)?.string == GAME_KEY
            }
            if (keyIndex < 0) throw PatchException("Could not find the game setting in $name")
            val readIndex = (keyIndex + 1 until minOf(instructions.size, keyIndex + 6)).firstOrNull {
                ((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getBoolean"
            } ?: throw PatchException("Could not find where the game setting is read in $name")

            val read = getInstruction<FiveRegisterInstruction>(readIndex)
            if (read.registerC > 15 || read.registerD > 15) {
                throw PatchException("Unexpected registers in $name")
            }
            addInstructions(
                readIndex,
                "invoke-static { v${read.registerC}, v${read.registerD} }, " +
                    "${menuClass.type}->$SAVE_DEFAULT_METHOD(Landroid/content/SharedPreferences;Ljava/lang/String;)V"
            )
        }

        menuMethod.saveDefaultBeforeRead()
        GamePreferenceFingerprint.method.saveDefaultBeforeRead()
    }
}
