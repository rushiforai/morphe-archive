package app.godusopp.patches.netflix.household

import app.godusopp.patches.netflix.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val HELPER =
    "Lapp/godusopp/extension/netflix/household/HouseholdSuppression;"

/**
 * Suppresses Netflix Household / Misdetection / MHU / Travel prompts on Netflix Mobile
 * while preserving playback, parental PIN prompts, promos, and genuine error dialogs.
 */
@Suppress("unused")
val suppressHouseholdPromptPatch = patch(
    name = "Suppress Household Prompt",
    description = "Suppresses Netflix Household, misdetection, and travel verification prompts " +
        "across CLCS interstitials (Lolomo, Profile Gate, Playback, Playback Error) and legacy " +
        "UMA alerts.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_NETFLIX_MOBILE)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Filter GraphQL CLCS interstitial fetch coroutines as soon as Screen / Pair<Screen, ...> resumes.
        listOf(
            ClcsPlaybackV2FetchFingerprint,
            ClcsLolomoFetchFingerprint,
            ClcsProfileGateFetchFingerprint,
            ClcsPlaybackErrorFetchFingerprint,
        ).forEach { fp ->
            filterResumedCheckCastParam(fp.method)
        }

        // 2. Defense-in-depth at CLCS Screen presentation.
        ClcsPresentScreenFingerprint.method.apply {
            val first = getInstruction(0)
            addInstructions(
                0,
                """
                    invoke-static {p1}, $HELPER->shouldSuppress(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_keep_clcs_screen
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("morphe_keep_clcs_screen", first),
            )
        }

        // 3. Filter CLCSInterstitialLegacyUMA JSON parsing before constructing UmaAlert.
        LegacyUmaParseFingerprint.method.apply {
            val first = getInstruction(0)
            addInstructions(
                0,
                """
                    invoke-static {p1}, $HELPER->shouldSuppress(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_keep_legacy_json
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("morphe_keep_legacy_json", first),
            )
        }

        // 4. Filter legacy UMA UI eligibility checks (Home / Profile / Activity presenters).
        UmaUtilsEligibilityFingerprint.method.apply {
            val first = getInstruction(0)
            addInstructions(
                0,
                """
                    invoke-static {p1}, $HELPER->shouldSuppress(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_keep_uma_utils
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("morphe_keep_uma_utils", first),
            )
        }

        // 5. Drop Household UmaAlert at RefreshUserMessageRequest before storing into user-message state.
        RefreshUserMessageRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $HELPER->filterObject(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
            """.trimIndent(),
        )

        // 6. Filter playback-fragment UmaAlert dialog presentation.
        PlayerUmaShowFingerprint.method.apply {
            val first = getInstruction(0)
            addInstructions(
                0,
                """
                    invoke-static {p1}, $HELPER->shouldSuppress(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_keep_player_uma
                    return-void
                """.trimIndent(),
                ExternalLabel("morphe_keep_player_uma", first),
            )
        }
    }
}

internal fun filterResumedCheckCastParam(method: MutableMethod) {
    val impl = method.implementation
        ?: error("Missing implementation on ${method.definingClass}->${method.name}")
    val instructions = impl.instructions
    // Non-static single-arg suspend invokeSuspend(Object): p1 is always the top register.
    val paramReg = impl.registerCount - 1

    var targetType: String? = null
    val hookIndices = mutableListOf<Int>()

    for (idx in instructions.indices) {
        val insn = instructions[idx]
        if (insn.opcode != Opcode.CHECK_CAST) continue
        if ((insn as OneRegisterInstruction).registerA != paramReg) continue
        val ref = (insn as ReferenceInstruction).reference.toString()
        if (targetType == null) {
            targetType = ref
        }
        if (ref == targetType) {
            hookIndices += idx
        }
    }

    check(hookIndices.isNotEmpty()) {
        "No target check-cast instructions found on ${method.definingClass}->${method.name}"
    }

    val castType = checkNotNull(targetType)
    for (idx in hookIndices.asReversed()) {
        method.addInstructions(
            idx + 1,
            """
                invoke-static {p1}, $HELPER->filterObject(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $castType
            """.trimIndent(),
        )
    }
}
