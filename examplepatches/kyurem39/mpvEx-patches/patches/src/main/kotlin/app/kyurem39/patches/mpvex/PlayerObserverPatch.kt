package app.kyurem39.patches.mpvex

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val PLAYER_OBSERVER = "Lapp/marlboroadvance/mpvex/ui/player/PlayerObserver;"
private const val MORPHE_HOOK = "Lapp/kyurem39/extension/MorpheHook;"

internal val playerObserverPatch = bytecodePatch {
    dependsOn(patchSettingsPatch)

    execute {
        val playerEvent = mutableClassDefBy(PLAYER_OBSERVER).methods.singleOrNull { method ->
            method.name == "event" &&
                method.parameterTypes.map { it.toString() } == listOf("I", "Lis/xyz/mpv/MPVNode;") &&
                method.returnType == "V"
        } ?: throw PatchException("$PLAYER_OBSERVER has no event(int, MPVNode).")

        playerEvent.addInstructions(
            0,
            "invoke-static {p0, p1}, $MORPHE_HOOK->onPlayerEvent(Ljava/lang/Object;I)V",
        )
    }
}
