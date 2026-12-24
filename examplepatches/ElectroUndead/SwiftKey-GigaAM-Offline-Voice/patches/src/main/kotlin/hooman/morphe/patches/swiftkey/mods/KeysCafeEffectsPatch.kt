package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import hooman.morphe.patches.swiftkey.voice.gigaAmVoiceInputPatch

private const val KEYS_CAFE_CLASS =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeysCafeEffects;"

@Suppress("unused")
val keysCafeEffectsPatch = bytecodePatch(
    name = "Keys Cafe effects",
    description = "Adds selectable Keys Cafe style touch and swipe effects (sparks, ripple, bubbles, comet trail, neon glow) with live style switching in Mod settings.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    dependsOn(gigaAmVoiceInputPatch)

    extendWith("extensions/swiftkey.mpe")

    execute {
        val effectsClass = mutableClassDefBy(KEYS_CAFE_CLASS)
        val isPatchEnabled = effectsClass.methods.singleOrNull { it.name == "isPatchEnabled" }
            ?: throw PatchException("Could not find KeysCafeEffects.isPatchEnabled()")

        isPatchEnabled.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
