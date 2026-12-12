package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val profileTrackSelectionPatch = patch {
    compatibleWith(deezerCompatibility)
    dependsOn(trackCellDisplayRightsPatch)

    execute {
        val rows = mutableClassDefBy("LIlIlIlIllIIlIIl;").methods.single {
            it.name == "invokeSuspend" && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        rows.showSelectableTrackCellsBeforeMapping(expectedCount = 2)

        // The profile's native Top tracks queue starts with the selected track ID.
        val tap = mutableClassDefBy("LlllIlIlIlIlIlII;").methods.single {
            it.name == "invoke" && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        val actions = checkNotNull(tap.implementation).instructions
        val recommendationPlayback = actions.indices.first { index ->
            (actions[index] as? ReferenceInstruction)?.reference.toString() ==
                "LllIIIIllllllIlI;->IIlllIIIlllIl:LIIIIlIlIllIllIl;"
        }
        check(actions[recommendationPlayback - 1].opcode == Opcode.IF_EQZ)
        tap.replaceInstruction(recommendationPlayback - 1, "nop")

        // The single-track router can still substitute a preview for the recommendation.
        // Keep the full-track action for profile recommendations and search.
        // ExactSearchTrackPatch replaces the search action's mix-backed fetch.
        mutableClassDefBy("LIIIlllllllllIlll;").methods.single {
            it.name == "IIllIIllIlllIlII" && it.parameterTypes == listOf("LIIIIIlllIlllIlI;")
        }.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, LIIIlllllllllIlll;->llIllIIlIlI:LIlIlIlIIIllIIIII;
                iget-object v1, v0, LIlIlIlIIIllIIIII;->IIlllllIIIII:LlIIlllllIlIllll;
                iget-object v1, v1, LlIIlllllIlIllll;->lIIlllIllIll:LIIIIlIIIIllIllll;
                sget-object v2, LIIIIlIIIIllIllll;->IIlIlllIlIlIllll:LIIIIlIIIIllIllll;
                if-eq v1, v2, :full_track
                sget-object v2, LIIIIlIIIIllIllll;->IIlIIIlllIIlllI:LIIIIlIIIIllIllll;
                if-eq v1, v2, :full_track
                sget-object v2, LIIIIlIIIIllIllll;->llIIIlIIlIIIlI:LIIIIlIIIIllIllll;
                if-eq v1, v2, :full_track
                sget-object v2, LIIIIlIIIIllIllll;->lIlIIIIllllIIll:LIIIIlIIIIllIllll;
                if-ne v1, v2, :original
                :full_track
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        val policy = actions.indices.single { index ->
            actions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                (actions[index] as ReferenceInstruction).reference.toString() ==
                "LIIIlllllIllIlll;->IIllIIllIlllIlII(Ljava/lang/String;LIIllIlIIlllIlI;)Z" &&
                (actions.getOrNull(index + 2) as? ReferenceInstruction)?.reference.toString() ==
                "LIIIIlIIIIllIllll;->IlIIlllIIIlIlll:LIIIIlIIIIllIllll;"
        }
        val result = actions[policy + 1] as OneRegisterInstruction
        check(result.opcode == Opcode.MOVE_RESULT && actions[policy + 3].opcode == Opcode.CONST_STRING && actions[policy + 4].opcode == Opcode.NOP)
        tap.replaceInstruction(policy, "nop")
        tap.replaceInstruction(policy + 1, "const/4 v${result.registerA}, 0x1")

        // The full list uses legacy rows. Only change the playback policy for its callback.
        val legacyRows = mutableClassDefBy("LlllIIlIIllIIlll;").methods.single {
            it.name == "IIllIIllIlllIlII" && it.parameterTypes == listOf("LIIllIIlllIIlIIlI;")
        }
        val legacyInstructions = checkNotNull(legacyRows.implementation).instructions
        val legacyPolicy = legacyInstructions.indices.single { index ->
            (legacyInstructions[index] as? ReferenceInstruction)?.reference.toString() ==
                "LlllIIlIlIlIIll;->lIIIIIlIllIIlIll(LIlIIlIllIIIlIlII;Ljava/lang/String;)Z"
        }
        val legacyResult = legacyInstructions[legacyPolicy + 1] as OneRegisterInstruction
        check(legacyResult.opcode == Opcode.MOVE_RESULT &&
            (legacyInstructions[legacyPolicy + 2] as? ReferenceInstruction)?.reference.toString() ==
            "LlllIIlIIllIIlll;->IIlllllIIIII:LIIIIIIlIlIllllI;")
        legacyRows.addInstructionsWithLabels(
            legacyPolicy + 2,
            """
                move-object/from16 v8, p0
                iget-object v8, v8, LlllIIlIIllIIlll;->IIlllIIIlllIl:LIIIIIllIlllllllI;
                instance-of v8, v8, LIlIIIIllIlllIIIl;
                if-eqz v8, :keep_policy
                const/4 v${legacyResult.registerA}, 0x1
                :keep_policy
                nop
            """.trimIndent(),
        )

        val legacyTap = mutableClassDefBy("LIlIIIIllIlllIIIl;").methods.single {
            it.name == "llIIIllllIlllll" && it.parameterTypes == listOf("Landroid/view/View;", "Ljava/lang/Object;")
        }
        val legacyActions = checkNotNull(legacyTap.implementation).instructions
        val route = legacyActions.indices.single { index ->
            (legacyActions[index] as? ReferenceInstruction)?.reference.toString() ==
                "LIllIIlIllIIlIIII;->IIllIIllIlllIlII(Ljava/lang/String;)LIllllIIllIlIIl;"
        }
        val routeResult = legacyActions[route + 1] as OneRegisterInstruction
        check(routeResult.opcode == Opcode.MOVE_RESULT_OBJECT)
        val routeRegister = routeResult.registerA
        // Keep the native paths for replaying a mix and starting the profile queue.
        legacyTap.addInstructionsWithLabels(
            route + 2,
            """
                instance-of v3, v$routeRegister, LIIlIIllllllIllll;
                if-eqz v3, :keep_route
                sget-object v$routeRegister, LIlllIlllIllIIll;->lIIIIIlIllIIlIll:LIlllIlllIllIIll;
                :keep_route
                nop
            """.trimIndent(),
        )
    }
}
