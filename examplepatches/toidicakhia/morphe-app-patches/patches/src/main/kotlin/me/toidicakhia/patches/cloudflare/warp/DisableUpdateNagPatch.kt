package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Disable update nag"
private const val UPDATE_MANAGER = "Lcom/cloudflare/app/presentation/appupdate/AppUpdateManager;"

@Suppress("unused")
val disableUpdateNagPatch = patch(
    name = PATCH,
    description = "Neutralizes AppUpdateManager entry points that register Play update listeners and show update prompts.",
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val classDef = mutableClassDefBy(UPDATE_MANAGER)
        val targets = classDef.methods.filter { method ->
            val params = method.parameterTypes
            (method.name == "e" && method.returnType == "V" && params.size == 1 &&
                params[0] == "Landroidx/lifecycle/LifecycleOwner;") ||
                (method.name == "g" && method.returnType == "V" && params.size == 1 &&
                    params[0] == "Lcom/cloudflare/app/presentation/main/MainActivity;") ||
                (method.name == "h" && method.returnType == "V" && params.size == 1 &&
                    params[0] == "Landroidx/appcompat/app/AppCompatActivity;")
        }
        if (targets.size != 3) {
            throw PatchException("$PATCH: expected 3 AppUpdateManager methods, found ${targets.size}")
        }
        for (method in targets) {
            method.addVoidSwitchGate("disableUpdateNag", "warp_extra_update_nag_continue")
        }
    }
}
