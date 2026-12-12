package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val BUTTON_MODE = "LIIllIIlIlIllII;"
private const val SHUFFLE = "LIIllIIlIlIllII;->IlIIllllllIIIl:$BUTTON_MODE"
private const val COLLECTION_TYPE = "LIIllIlIIlllIlI;"
private const val PLAYBACK_SCOPE = "LIlIIlIllIIIlIlII;"
private const val CONTAINER = "LIlIIIIIllIlIlIII;"
private const val CONTAINER_STATE = "LllIIlllIlllIIIl;"
private const val CONTAINER_TYPE = "LIIlIllIIIllIIlll;"
private const val PLAYING_STATE = "LlIIIllIllIlllll;"

internal val collectionButtonsPatch = patch {
    compatibleWith(deezerCompatibility)

    execute {
        val playlistButton = mutableClassDefBy("LIIIIIlIlIIIlllII;").methods.single {
            it.name == "invokeSuspend" && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        val playlistInstructions = checkNotNull(playlistButton.implementation).instructions
        val shuffleLoad = playlistInstructions.indices.single { index ->
            val instruction = playlistInstructions[index]
            instruction.opcode == Opcode.SGET_OBJECT && (instruction as ReferenceInstruction).reference.toString() == SHUFFLE
        }
        val visibleButton = playlistInstructions[shuffleLoad + 2] as FiveRegisterInstruction
        check(visibleButton.opcode == Opcode.INVOKE_DIRECT && (visibleButton as ReferenceInstruction).reference.toString() ==
            "LlIIlIIllIIlIlII;-><init>(Z$BUTTON_MODE)V")
        // The click handler reads the same mode as the model driving the visible icon.
        playlistButton.addInstructions(shuffleLoad + 2, "sget-object v${visibleButton.registerE}, $SHUFFLE")

        val playlistState = mutableClassDefBy("LIllIIlIIlIIIlIl;").methods.single {
            it.name == "llIlIIlIIIIlIIl" && it.returnType == PLAYING_STATE &&
                it.parameterTypes == listOf(CONTAINER_STATE, "Ljava/lang/String;", CONTAINER_TYPE, "[$CONTAINER_TYPE")
        }
        val stateInstructions = checkNotNull(playlistState.implementation).instructions
        val loading = stateInstructions.indices.single { index ->
            stateInstructions[index].opcode == Opcode.SGET_OBJECT &&
                (stateInstructions[index] as ReferenceInstruction).reference.toString() ==
                "LlIIIllIllIlllll;->IIIIIllllllllllI:$PLAYING_STATE"
        }
        check(playlistState.implementation?.registerCount == 7 && stateInstructions[loading - 1].opcode == Opcode.IF_EQZ)
        // A pending request for the playing playlist can linger across row selections.
        // Prefer the settled player state when the pending and active containers are identical.
        playlistState.addInstructionsWithLabels(
            loading,
            """
                sget-object v0, LIIlIllIIIllIIlll;->IIIlIlIlIlIllI:$CONTAINER_TYPE
                if-ne v5, v0, :loading
                iget-object v0, p0, LllIIlllIlllIIIl;->lIIlllIllIll:$CONTAINER
                iget-object v1, p0, LllIIlllIlllIIIl;->lIIIIIlIllIIlIll:$CONTAINER
                invoke-static {v0, v1}, LIIllllIIIllIII;->IIlllIIIlllIl(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :loading
                iget-object v1, p0, LllIIlllIlllIIIl;->llIllIIlIlI:$PLAYING_STATE
                sget-object v0, LlIIIllIllIlllll;->lIllIlllIllIllI:$PLAYING_STATE
                if-eq v1, v0, :settled
                sget-object v0, LlIIIllIllIlllll;->IlIIllllllIIIl:$PLAYING_STATE
                if-ne v1, v0, :loading
                :settled
                return-object v1
                :loading
                nop
            """.trimIndent(),
        )

        // The scope at ordinal 5 selects native playback for a non-null collection ID.
        // Album and playlist requests keep their own IDs, track lists and shuffle flags.
        val collectionPolicy = mutableClassDefBy("LIIIlllllIllIlll;").methods.single {
            it.name == "IIllIIllIlllIlII" && it.parameterTypes == listOf("Ljava/lang/String;", COLLECTION_TYPE) &&
                it.returnType == "Z"
        }
        val policyInstructions = checkNotNull(collectionPolicy.implementation).instructions
        for (scope in listOf("llllIIIIlIIIlI", "IIIlIlIlIlIllI")) {
            val scopeLoad = policyInstructions.indices.single { index ->
                val instruction = policyInstructions[index]
                instruction.opcode == Opcode.SGET_OBJECT && (instruction as ReferenceInstruction).reference.toString() ==
                    "$PLAYBACK_SCOPE->$scope:$PLAYBACK_SCOPE"
            }
            val register = (policyInstructions[scopeLoad] as OneRegisterInstruction).registerA
            collectionPolicy.replaceInstruction(
                scopeLoad, "sget-object v$register, LIlIIlIllIIIlIlII;->IlIIIIlIlllIl:$PLAYBACK_SCOPE",
            )
        }
    }
}
