package io.github.luckylunch6727.twitch.patches.theatre

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.luckylunch6727.twitch.patches.shared.Constants.THEATRE_HOOKS_CLASS
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch

private const val BASE_VIEW_DELEGATE_CLASS = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

/** `isPortrait` field of `TheatreViewState`, such as `Ldd40;->a:Z`. */
internal fun BytecodePatchContext.theatreIsPortraitField(): FieldReference =
    TheatreViewStateToStringFingerprint.instructionMatches[1].fieldReference

/**
 * Opens streams in the native theatre instead of the React Native theatre.
 * The other hooks of this file are in the native theatre, so they do nothing in the RN theatre.
 * The app already falls back to the native theatre when RN is not available, so this uses that path.
 */
val nativeTheatrePatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        RNTheatreRouteDecisionFingerprint.method.apply {
            val decisionType = RNTheatreRouteDecisionFingerprint.originalMethod.returnType
            // The method has no free registers, so replace the value where it is loaded:
            // sget-object vX, RNTheatreRouteDecision->Route; return-object vX
            val loadIndex = implementation!!.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.SGET_OBJECT &&
                    instruction.getReference<FieldReference>()?.let {
                        it.definingClass == decisionType && it.name == "Route"
                    } == true
            }
            if (loadIndex < 0) throw PatchException("RNTheatreRouteDecision.Route not found")
            val register = getInstruction<OneRegisterInstruction>(loadIndex).registerA

            addInstructions(
                loadIndex + 1,
                """
                    invoke-static { v$register }, $THEATRE_HOOKS_CLASS->rnTheatreRoute(Ljava/lang/Enum;)Ljava/lang/Enum;
                    move-result-object v$register
                    check-cast v$register, $decisionType
                """,
            )
        }
    }
}

/**
 * Calls `TheatreHooks.afterRender(View root, boolean isPortrait)` every time the theatre is rendered.
 * The call is added to the bridge method that the presenter calls, right after the real render method.
 */
val theatreRenderHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, nativeTheatrePatch)

    execute {
        val isPortraitField = theatreIsPortraitField()
        val stateType = TheatreViewStateToStringFingerprint.originalClassDef.type

        // The root view of a view delegate. It is the only View field of BaseViewDelegate.
        val rootViewField = classDefBy(BASE_VIEW_DELEGATE_CLASS).fields
            .singleOrNull { it.type == "Landroid/view/View;" }
            ?: throw PatchException("BaseViewDelegate root view field not found")

        val renderMethod = TheatreRenderFingerprint.originalMethod
        val delegateClass = TheatreRenderFingerprint.classDef

        val helper = delegateClass.addMethod(
            name = "patch_afterRender",
            parameters = listOf(stateType),
            smali = """
                iget-object v0, p0, $rootViewField
                iget-boolean v1, p1, $isPortraitField
                invoke-static { v0, v1 }, $THEATRE_HOOKS_CLASS->afterRender(Landroid/view/View;Z)V
                return-void
            """,
        )

        // The presenter calls the render method directly, not only through the
        // ViewDelegateState bridge, so call the helper at every return of the render method.
        // The method never writes p0 and p1. A return-void is replaced (not inserted before),
        // so branches that jump to it also reach the helper.
        TheatreRenderFingerprint.method.apply {
            val returnIndices = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            if (returnIndices.isEmpty()) throw PatchException("Theatre render method has no return-void")
            if (renderMethod.parameterTypes.size != 1) throw PatchException("Unexpected render method parameters")

            returnIndices.asReversed().forEach { index ->
                replaceInstruction(index, "invoke-virtual/range { p0 .. p1 }, $helper")
                addInstruction(index + 1, "return-void")
            }
        }
    }
}

/**
 * Calls `TheatreHooks.onTheatreViewCreated(fragment, view)` and `onTheatreViewDestroyed(fragment)`.
 */
val theatreFragmentHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, nativeTheatrePatch)

    execute {
        TheatreFragmentOnViewCreatedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $THEATRE_HOOKS_CLASS->onTheatreViewCreated(Ljava/lang/Object;Landroid/view/View;)V
            """,
        )

        TheatreFragmentOnDestroyViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $THEATRE_HOOKS_CLASS->onTheatreViewDestroyed(Ljava/lang/Object;)V
            """,
        )
    }
}
