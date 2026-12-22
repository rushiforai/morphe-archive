package app.polishapps.patches.biedronka.shakeomat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.polishapps.patches.inpost.shared.createsInstanceOf
import app.polishapps.patches.inpost.shared.findClasses
import app.polishapps.patches.inpost.shared.mutableMethod
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIEW_MODEL_SOURCE = "ShakeomatViewModel.kt"
private const val SCREEN_SOURCE = "ShakeomatScreen.kt"
private const val AUTO_SHAKEOMAT = "Lapp/polishapps/extension/biedronka/AutoShakeomat;"

@Suppress("unused")
val autoShakeomatPatch = bytecodePatch(
    name = "Auto Shakeomat",
    description = "Plays the Shakeomat as soon as its screen opens, so there is no need to shake the phone or tap the button.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    execute {
        // Every class of ShakeomatViewModel.kt: the view model, its state and two coroutines. The view model
        // is the only one whose constructor creates instances of the others.
        val inFile = findClasses { it.sourceFile == VIEW_MODEL_SOURCE }
        val viewModel = inFile.singleOrNull { candidate ->
            candidate.methods.any { it.name == "<init>" && inFile.any { other -> other !== candidate && it.createsInstanceOf(other.type) } }
        } ?: throw PatchException("Shakeomat view model not found among ${inFile.map { it.type }}")

        // Two coroutines take (viewModel, Continuation): `fetchAd`, which the constructor starts itself, and
        // `activate`, which is what the shake and the button run. The one the constructor does not create is it.
        val constructor = viewModel.methods.single { method ->
            method.name == "<init>" && inFile.any { method.createsInstanceOf(it.type) }
        }
        val coroutines = inFile.filter { classDef ->
            classDef.methods.any { it.name == "<init>" && it.parameterTypeNames().let { p -> p.size == 2 && p[0] == viewModel.type } }
        }
        val activate = coroutines.singleOrNull { !constructor.createsInstanceOf(it.type) }
            ?: throw PatchException("Shakeomat activate coroutine not found among ${coroutines.map { it.type }}")
        val continuationType = activate.methods.single { it.name == "<init>" }.parameterTypeNames()[1]

        // The constructor already launches `fetchAd` as `viewModelScope.launch { ... }`: reuse its two calls.
        val calls = constructor.implementation!!.instructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC) return@mapNotNull null
            (instruction as ReferenceInstruction).reference as? MethodReference
        }
        val launch = calls.singleOrNull { it.parameterTypes.size == 5 && it.parameterTypes[3] == "Lkotlin/jvm/functions/Function2;" }
            ?: throw PatchException("viewModelScope.launch call not found in ${viewModel.type}.<init>")
        val scope = calls.singleOrNull { it.parameterTypes == listOf(viewModel.superclass) }
            ?: throw PatchException("viewModelScope accessor not found in ${viewModel.type}.<init>")

        // The screen's effect collects the view model's one-shot navigation events. That flow does not replay,
        // so the draw is started from inside the effect, right before it subscribes: the launch runs until its
        // first suspension (the network call) and the subscription follows in the same main-thread task, so the
        // result can never arrive before anyone listens. Starting it from the view model constructor lost the
        // navigation event and left a black screen.
        val effect = findClasses { classDef ->
            classDef.sourceFile == SCREEN_SOURCE && classDef.methods.any { method ->
                method.name == "<init>" && method.parameterTypeNames().let { it.size == 4 && it[0] == viewModel.type }
            }
        }.singleOrNull() ?: throw PatchException("Shakeomat screen effect not found")
        val resume = effect.methods.single { it.name == "z" && it.parameterTypeNames() == listOf("Ljava/lang/Object;") }
        val method = mutableMethod(effect, resume)
        val collect = method.instructions.indexOfLast { it.opcode == Opcode.INVOKE_VIRTUAL }
        if (collect < 0) throw PatchException("${effect.type}->z has no collect call")
        val viewModelField = effect.fields.singleOrNull { it.type == viewModel.type }
            ?: throw PatchException("${effect.type} has no ${viewModel.type} field")

        // v0, v1, v3 and v4 are free here: the original body only reads p0, p1 and v2 from this point on.
        method.addInstructionsWithLabels(
            collect,
            """
                iget-object v0, p0, ${effect.type}->${viewModelField.name}:${viewModel.type}
                invoke-static {v0}, $AUTO_SHAKEOMAT->claim(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :already_started
                invoke-static {v0}, ${scope.definingClass}->${scope.name}(${scope.parameterTypes[0]})${scope.returnType}
                move-result-object v1
                new-instance v3, ${activate.type}
                const/4 v4, 0x0
                invoke-direct {v3, v0, v4}, ${activate.type}-><init>(${viewModel.type}$continuationType)V
                const/4 v0, 0x3
                invoke-static {v1, v4, v4, v3, v0}, ${launch.definingClass}->${launch.name}(${launch.parameterTypes.joinToString("")})${launch.returnType}
            """,
            ExternalLabel("already_started", method.getInstruction(collect)),
        )
    }
}
