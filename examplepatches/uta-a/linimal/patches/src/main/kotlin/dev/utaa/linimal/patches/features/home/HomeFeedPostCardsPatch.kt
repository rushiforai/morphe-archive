package dev.utaa.linimal.patches.features.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.utaa.linimal.patches.features.agenti.agentIChatListSearchPatch
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.PatchStatus
import dev.utaa.linimal.patches.status.PatchStatusRecord
import dev.utaa.linimal.patches.status.patchStatusCollector
import dev.utaa.linimal.patches.status.unsafeFeatureStatus
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.ComposeCoreRuntimeTypes
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.isDivertedInjectionIndex
import dev.utaa.linimal.patches.util.composeSkipReachesGroupEnd
import dev.utaa.linimal.patches.util.resolveComposeCoreRuntimeTypes

private const val HOME_FEED_POST_CARD_HOOK =
    "Ldev/utaa/linimal/extension/features/HomeFeedPostCardHooks;->shouldSuppress()Z"

/**
 * Home Feed の下部に投稿カードを描く module の view data が `toString()` に残す marker。
 * error module と、別 feature が扱う Matome module は含めません。
 *
 * <p>26.16.0 では UnitSingle と BigVisual の module から coroutine がなくなり、DebugMetadata を
 * anchor にできません。data class の `toString()` は R8 後も平文で残るため、module の種類を
 * ここから特定します。BigVisual だけは sealed 型の wrapper をそのまま受け取るので、wrapper 側の
 * marker を使います。</p>
 */
private const val HOME_FEED_POST_MARKER = "GcsHomeFeedPost(postId="
private const val HOME_FEED_UNIT_SINGLE_MARKER = "GcsHomeFeedUnitSingle(id="
private const val HOME_FEED_BIG_VISUAL_MARKER = "HomeFeedUnitBigVisual(homeFeedUnitBigVisual="
private const val HOME_FEED_MARKETING_SINGLE_MARKER =
    "HomeFeedUnitMarketingSingle(homeFeedUnitMarketingSingle="

/** card を描く module の数。1件でも解決できなければ一切注入しません。 */
internal const val HOME_FEED_POST_CARDS_TARGET_COUNT = 3

/**
 * module の restartable composable。難読化された class / method 名ではなく、その module の
 * view data を受け取る引数の並びと composer lifecycle の呼出しで一意に絞り込みます。
 */
private fun moduleRendererFingerprint(
    payloadType: String,
    feedModuleState: String,
    compose: ComposeCoreRuntimeTypes,
) = Fingerprint(
    returnType = VOID,
    custom = { method, _ -> isModuleRendererSignature(method, payloadType, feedModuleState, compose.composer) },
    filters = listOf(
        methodCall(
            definingClass = compose.composerImpl,
            name = compose.shouldExecuteMethod,
            parameters = listOf("I", BOOLEAN),
            returnType = BOOLEAN,
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            definingClass = compose.composerImpl,
            name = compose.skipToGroupEndMethod,
            parameters = emptyList(),
            returnType = VOID,
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            definingClass = compose.composerImpl,
            name = compose.endRestartGroupMethod,
            parameters = emptyList(),
            returnType = compose.endRestartGroupResult,
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

/**
 * Home 下部の投稿カードを、LINE 自身の skip 経路へ倒して描かせません。
 *
 * <p>composable が本体を実行するかどうかを決める `Composer.shouldExecute` の結果だけを書き換えます。
 * 抑制時に通るのは、LINE が再 composition で本体を省くときと同じ `skipToGroupEnd` と
 * `endRestartGroup` の経路です。設定 OFF・未初期化・例外時は元の結果をそのまま使います。</p>
 */
val homeFeedPostCardsPatch = bytecodePatch(
    name = "Home feed post cards",
    description = "ホーム下部にある投稿カードを、実行時設定で非表示にできるようにします。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) {
            PatchAvailability.REQUIRED
        } else {
            PatchAvailability.UNAVAILABLE
        }
    }
    // 機能パッチは単一の直列チェーンを成し、この patch の後段に premiumSettingsRowPatch が続きます。
    dependsOn(agentIChatListSearchPatch)

    execute {
        val compose = resolveComposeCoreRuntimeTypes()
        val feedModuleState = compose?.let { resolveHomeFeedModuleState(it) }
        if (compose == null || feedModuleState == null) {
            patchStatusCollector.record(
                homeFeedPostCardsUnappliedRecord(0, "HomeFeedPostRuntimeTypesNotResolved"),
            )
            return@execute
        }

        fun resolvePayloadType(marker: String): String? =
            Fingerprint(strings = listOf(marker)).matchAllOrNull().orEmpty()
                .map { it.originalClassDef.type }
                .toSet()
                .singleOrNull()

        val postPayloadType = resolvePayloadType(HOME_FEED_POST_MARKER)
        val unitSinglePayloadType = resolvePayloadType(HOME_FEED_UNIT_SINGLE_MARKER)
        val bigVisualPayloadType = resolvePayloadType(HOME_FEED_BIG_VISUAL_MARKER)
        val marketingSinglePayloadType = resolvePayloadType(HOME_FEED_MARKETING_SINGLE_MARKER)

        // 26.16.0 では Post / UnitSingle / BigVisual の 3 Payload が各 1 renderer を持ちます。
        // 26.19.2 では BigVisual が MarketingSingle に置き換わり、MarketingSingle の唯一のフィールドが
        // GcsHomeFeedPost を保持し、GcsHomeFeedPost を引数に取る 2 つの独立した module renderer を持ちます（合計 3 renderer）。
        val usesMarketingSingle = bigVisualPayloadType == null && marketingSinglePayloadType != null
        val requiredPayloads = listOf(
            postPayloadType,
            unitSinglePayloadType,
            if (usesMarketingSingle) marketingSinglePayloadType else bigVisualPayloadType,
        )
        val marketingWrapperMatchesPost = !usesMarketingSingle || run {
            val wrappedType = classDefByOrNull(marketingSinglePayloadType)
                ?.instanceFields
                ?.singleOrNull()
                ?.type
                ?: return@run false
            wrappedType == postPayloadType ||
                classDefByOrNull(wrappedType)?.instanceFields?.any { it.type == postPayloadType } == true
        }
        if (requiredPayloads.any { it == null } || !marketingWrapperMatchesPost) {
            patchStatusCollector.record(
                homeFeedPostCardsUnappliedRecord(
                    requiredPayloads.count { it != null },
                    "HomeFeedPostPayloadTypeNotUnique",
                ),
            )
            return@execute
        }

        val postRenderers = moduleRendererFingerprint(postPayloadType!!, feedModuleState, compose)
            .matchAllOrNull()
            .orEmpty()
        val unitSingleRenderers = moduleRendererFingerprint(unitSinglePayloadType!!, feedModuleState, compose)
            .matchAllOrNull()
            .orEmpty()
        val expectedPostRendererCount = if (usesMarketingSingle) 2 else 1
        val extraRenderers = if (usesMarketingSingle) {
            emptyList()
        } else {
            moduleRendererFingerprint(bigVisualPayloadType!!, feedModuleState, compose)
                .matchAllOrNull()
                .orEmpty()
        }

        val allRenderers = postRenderers + unitSingleRenderers + extraRenderers
        if (
            postRenderers.size != expectedPostRendererCount ||
            unitSingleRenderers.size != 1 ||
            (!usesMarketingSingle && extraRenderers.size != 1) ||
            allRenderers.distinctBy { "${it.originalClassDef.type}->${it.originalMethod.name}" }.size != HOME_FEED_POST_CARDS_TARGET_COUNT
        ) {
            if (allRenderers.size > HOME_FEED_POST_CARDS_TARGET_COUNT) {
                patchStatusCollector.record(
                    unsafeFeatureStatus(
                        patchId = PatchId.HOME_FEED_POST_CARDS,
                        expectedTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
                        actualTargetCount = allRenderers.size,
                        reason = "HomeFeedPostRendererNotUnique",
                    ),
                )
            } else {
                patchStatusCollector.record(
                    homeFeedPostCardsUnappliedRecord(
                        allRenderers.size.coerceAtMost(HOME_FEED_POST_CARDS_TARGET_COUNT - 1),
                        "HomeFeedPostRendererNotUnique",
                    ),
                )
            }
            return@execute
        }

        val methods = allRenderers.map { it.method }
        val gates = methods.map { homeFeedPostModuleGate(it, compose) }
        if (gates.any { it == null }) {
            // cardinality は揃っていても注入位置の shape が崩れている場合は、1件も変更しません。
            patchStatusCollector.record(
                unsafeFeatureStatus(
                    patchId = PatchId.HOME_FEED_POST_CARDS,
                    expectedTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
                    actualTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
                    reason = "HomeFeedPostCardShapeMismatch",
                ),
            )
            return@execute
        }

        methods.zip(gates.filterNotNull()).forEach { (method, gate) ->
            // 元の結果が false のときは何もしません。true のときだけ hook を読み、
            // 抑制時は 0、非抑制時は shouldExecute が返すのと同じ 1 に戻します。
            method.addInstructionsWithLabels(
                gate.branchIndex,
                """
                    if-eqz v${gate.shouldExecuteRegister}, :linimalKeep
                    invoke-static { }, $HOME_FEED_POST_CARD_HOOK
                    move-result v${gate.shouldExecuteRegister}
                    if-eqz v${gate.shouldExecuteRegister}, :linimalRestore
                    const/4 v${gate.shouldExecuteRegister}, 0x0
                    goto :linimalKeep
                    :linimalRestore
                    const/4 v${gate.shouldExecuteRegister}, 0x1
                    :linimalKeep
                    nop
                """.trimIndent(),
            )
        }

        patchStatusCollector.record(
            patchId = PatchId.HOME_FEED_POST_CARDS,
            expectedTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
            actualTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
            reason = "HomeFeedPostCardSuppressionGuarded",
        )
    }
}

/**
 * 対象を見つけられなかった場合の記録。0 件は TARGET_NOT_FOUND、一部だけ解決できた場合は
 * PARTIAL とし、解決できた module 数をそのまま残します。
 */
internal fun homeFeedPostCardsUnappliedRecord(resolvedCount: Int, reason: String) = PatchStatusRecord(
    patchId = PatchId.HOME_FEED_POST_CARDS,
    status = if (resolvedCount == 0) PatchStatus.TARGET_NOT_FOUND else PatchStatus.PARTIAL,
    expectedTargetCount = HOME_FEED_POST_CARDS_TARGET_COUNT,
    actualTargetCount = resolvedCount,
    reason = reason,
)

/** `(id, view data, feed module state, Composer, $$changed)` の並びと view data の型を検証します。 */
internal fun isModuleRendererSignature(
    method: Method,
    payloadType: String,
    feedModuleState: String,
    composerType: String,
): Boolean {
    val parameters = method.parameterTypes.map { it.toString() }
    return parameters.size == 5 &&
        parameters[0] == "Ljava/lang/String;" &&
        parameters[1] == payloadType &&
        parameters[2] == feedModuleState &&
        parameters[3] == composerType &&
        parameters[4] == "I"
}

internal data class HomeFeedPostModuleGate(
    val branchIndex: Int,
    val shouldExecuteRegister: Int,
)

private fun homeFeedPostModuleGate(method: Method, compose: ComposeCoreRuntimeTypes): HomeFeedPostModuleGate? {
    val implementation = method.implementation ?: return null
    return homeFeedPostModuleGateShape(
        instructions = implementation.instructions.toList(),
        hasTryBlocks = implementation.tryBlocks.isNotEmpty(),
        compose = compose,
    )
}

/**
 * `shouldExecute` → `move-result` → `if-eqz` の並びを検証します。
 *
 * <p>`shouldExecute` の戻り値は `Z` なので元の値は 0 か 1 に限られ、注入後に 1 へ戻しても
 * 情報は失われません。分岐先が `if-eqz` と一致する場合は注入が飛び越される可能性があるため、
 * その shape は意図的に拒否します。</p>
 */
internal fun homeFeedPostModuleGateShape(
    instructions: List<Instruction>,
    hasTryBlocks: Boolean,
    compose: ComposeCoreRuntimeTypes,
): HomeFeedPostModuleGate? {
    if (hasTryBlocks) {
        return null
    }
    val skips = composerCallIndices(instructions, compose.composerImpl, compose.skipToGroupEndMethod, VOID)
    if (skips.size != 1) {
        return null
    }
    val ends = composerCallIndices(
        instructions,
        compose.composerImpl,
        compose.endRestartGroupMethod,
        compose.endRestartGroupResult,
    )
    if (ends.size != 1) {
        return null
    }

    val shouldExecuteIndex = composerCallIndices(
        instructions,
        compose.composerImpl,
        compose.shouldExecuteMethod,
        BOOLEAN,
    ).singleOrNull() ?: return null
    val resultMove = instructions.getOrNull(shouldExecuteIndex + 1) as? OneRegisterInstruction ?: return null
    val branchIndex = shouldExecuteIndex + 2
    val branch = instructions.getOrNull(branchIndex) as? OneRegisterInstruction ?: return null

    if (
        instructions[shouldExecuteIndex + 1].opcode != Opcode.MOVE_RESULT ||
        instructions[branchIndex].opcode != Opcode.IF_EQZ ||
        branch.registerA != resultMove.registerA ||
        // 抑制と復元に使う const/4 は 4bit register しか取れません。
        resultMove.registerA !in 0..15
    ) {
        return null
    }

    // false 側が同じ composer の skipToGroupEnd → endRestartGroup へ一本道で進む形だけを受け入れます。
    if (
        !composeSkipReachesGroupEnd(
            instructions,
            shouldExecuteIndex,
            branchIndex,
            skipIndex = skips.single(),
            endIndex = ends.single(),
        )
    ) {
        return null
    }

    if (isDivertedInjectionIndex(instructions, branchIndex)) {
        return null
    }
    return HomeFeedPostModuleGate(branchIndex, resultMove.registerA)
}

private fun composerCallIndices(
    instructions: List<Instruction>,
    composerImpl: String,
    name: String,
    returnType: String,
): List<Int> = instructions.indices.filter { index ->
    val instruction = instructions[index]
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL) {
        false
    } else {
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == composerImpl &&
            reference.name == name &&
            reference.returnType == returnType
    }
}
