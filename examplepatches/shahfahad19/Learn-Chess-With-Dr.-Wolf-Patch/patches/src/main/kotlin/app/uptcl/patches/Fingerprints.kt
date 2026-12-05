package patches.uptcl

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val USER_ACTIVITY =
    "Lwork/space/superapp/presentation/activities/UserActivity;"
internal const val DAILY_REWARDS_VIEW_MODEL =
    "Lwork/space/superapp/presentation/viewModels/rewards/DailyRewardsViewModel;"
internal const val DAILY_REWARDS_VIEW_MODEL_PREFIX =
    "Lwork/space/superapp/presentation/viewModels/rewards/DailyRewardsViewModel$"
internal const val SPIN_WHEEL_VIEW_MODEL =
    "Lwork/space/superapp/presentation/activities/user/rewards/spin_wheel/SpinWheelViewModel;"
internal const val SPIN_WHEEL_VIEW_MODEL_PREFIX =
    "Lwork/space/superapp/presentation/activities/user/rewards/spin_wheel/SpinWheelViewModel$"
internal const val SPIN_WHEEL_USE_CASE =
    "Lwork/space/superapp/domain/usecases/spin_wheel/SpinWheelUseCase;"
internal const val CLAIM_REWARD_REQUEST_MODEL =
    "Lwork/space/superapp/domain/models/daily_rewards/request/ClaimRewardRequestModel;"
internal const val REWARD_HISTORY_REQUEST_MODEL =
    "Lwork/space/superapp/domain/models/daily_rewards/request/RewardHistoryRequestModel;"
internal const val CONTINUATION =
    "Lkotlin/coroutines/Continuation;"

internal val userActivityOnCreateFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { method, classDef ->
        classDef.type == USER_ACTIVITY && method.name == "onCreate"
    },
)

internal val dailyRewardsClaimCoroutineFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        val insns = method.implementation?.instructions
        if (!classDef.type.startsWith(DAILY_REWARDS_VIEW_MODEL_PREFIX) || method.name != "invokeSuspend" || insns == null) {
            false
        } else {
            insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                (ref is TypeReference && ref.type == CLAIM_REWARD_REQUEST_MODEL) ||
                    (ref is MethodReference && ref.definingClass == CLAIM_REWARD_REQUEST_MODEL)
            }
        }
    },
)

internal val dailyRewardsListCoroutineFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        val insns = method.implementation?.instructions
        if (!classDef.type.startsWith(DAILY_REWARDS_VIEW_MODEL_PREFIX) || method.name != "invokeSuspend" || insns == null) {
            false
        } else {
            val hasSuspendCall = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.returnType == "Ljava/lang/Object;" &&
                    ref.parameterTypes.map { it.toString() } == listOf(CONTINUATION)
            }
            val touchesClaimOrHistory = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                (ref is TypeReference && ref.type == CLAIM_REWARD_REQUEST_MODEL) ||
                    (ref is MethodReference &&
                        ref.parameterTypes.map { it.toString() } ==
                            listOf(REWARD_HISTORY_REQUEST_MODEL, CONTINUATION))
            }
            hasSuspendCall && !touchesClaimOrHistory
        }
    },
)

internal val spinWheelLoadCoroutineFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        val insns = method.implementation?.instructions
        if (!classDef.type.startsWith(SPIN_WHEEL_VIEW_MODEL_PREFIX) || method.name != "invokeSuspend" || insns == null) {
            false
        } else {
            insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == SPIN_WHEEL_USE_CASE &&
                    ref.parameterTypes.map { it.toString() } == listOf(CONTINUATION)
            }
        }
    },
)

internal val spinWheelResponseHandlerFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(
        string("Reward Claimed"),
        string("Spin the wheel"),
    ),
    custom = { _, classDef ->
        classDef.type == SPIN_WHEEL_VIEW_MODEL
    },
)
