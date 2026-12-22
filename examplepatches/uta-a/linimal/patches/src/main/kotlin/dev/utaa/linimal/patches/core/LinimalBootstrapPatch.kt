package dev.utaa.linimal.patches.core

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.patchStatusCollector
import dev.utaa.linimal.patches.util.exceptionHandlerAddresses
import dev.utaa.linimal.patches.util.isDivertedInjectionIndex

private const val BOOTSTRAP_TARGETS = 2
private const val LINE_APPLICATION = "Ljp/naver/line/android/LineApplication;"
private const val ANDROID_APPLICATION = "Landroid/app/Application;"
private const val BOOTSTRAP_METHOD =
    "Ldev/utaa/linimal/extension/core/LinimalBootstrap;->initialize(Landroid/content/Context;)V"

private const val RESTART_APPLICATION_HOOK =
    "Ldev/utaa/linimal/extension/settings/RestartHandoff;->applicationClass(Ljava/lang/String;)Ljava/lang/String;"
private const val APP_FACTORY = "Landroid/app/AppComponentFactory;"
private val applicationFactoryFingerprint = Fingerprint(
    definingClass = "Landroidx/core/app/CoreComponentFactory;",
    name = "instantiateApplication",
    parameters = listOf("Ljava/lang/ClassLoader;", "Ljava/lang/String;"),
    returnType = ANDROID_APPLICATION,
    filters = listOf(
        methodCall(
            "$APP_FACTORY->instantiateApplication(Ljava/lang/ClassLoader;Ljava/lang/String;)$ANDROID_APPLICATION",
            Opcode.INVOKE_SUPER,
        ),
    ),
    custom = { method, cls -> cls.superclass == APP_FACTORY && !AccessFlags.STATIC.isSet(method.accessFlags) },
)

/**
 * LINE の Application 初期化本体を、難読化名ではなく次の複合条件で特定します。
 * すなわち Application を継承する宣言クラス、static な signature、`Application.onCreate` の呼び出し、
 * process を判定する `Process.myUid`、および初期化順序を示す 2 つの文字列です。
 */
internal val lineApplicationInitializeFingerprint = Fingerprint(
    definingClass = LINE_APPLICATION,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(LINE_APPLICATION),
    filters = listOf(
        methodCall("$ANDROID_APPLICATION->onCreate()V", Opcode.INVOKE_SUPER),
        methodCall("Landroid/os/Process;->myUid()I", Opcode.INVOKE_STATIC),
        string("ApplicationGraph.init"),
        string("LineApplication.disableSystemOutAndErr"),
    ),
    custom = { _, classDef -> classDef.superclass == ANDROID_APPLICATION },
)

/** LINE の process 判定を通過した後に、Linimal の設定を初期化します。 */
val linimalBootstrapPatch = bytecodePatch(
    name = "Linimal bootstrap",
    description = "LINE の起動処理へ Linimal の初期化を差し込みます。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) {
            PatchAvailability.REQUIRED
        } else {
            PatchAvailability.UNAVAILABLE
        }
    }
    dependsOn(linimalExtensionMergePatch)

    execute {
        val matches = lineApplicationInitializeFingerprint.matchAllOrNull().orEmpty()
        if (matches.size != 1) {
            bootstrapFailure("BootstrapFingerprintMismatch")
        }

        val match = matches.single()
        val method = match.method
        val graphInitIndex = match.instructionMatches[2].index
        val uidGuardIndex = match.instructionMatches[1].index
        val graphInitInstruction = match.instructionMatches[2].instruction
        val implementation = method.implementation
            ?: bootstrapFailure("BootstrapImplementationMissing")

        // process 判定より後、かつ ApplicationGraph の初期化より前であることを確認します。
        // この位置では p0 がまだ Application を保持しています。
        if (
            graphInitIndex <= uidGuardIndex ||
            graphInitInstruction.opcode != Opcode.CONST_STRING ||
            method.parameterTypes.size != 1 ||
            implementation.registerCount < method.parameterTypes.size
        ) {
            bootstrapFailure("BootstrapInstructionShapeMismatch")
        }

        // 注入位置そのものの安全性は、mutable 側の label 配置ではなく transform 前の
        // instruction / exception table で判定します。
        val originalImplementation = match.originalMethod.implementation
            ?: bootstrapFailure("BootstrapImplementationMissing")
        val insertionIndex = bootstrapInjectionIndex(
            originalImplementation.instructions.toList(),
            graphInitIndex,
            exceptionHandlerAddresses(originalImplementation),
        ) ?: bootstrapFailure("BootstrapInjectionIndexDiverted")

        // 中継 Activity の onCreate では既に LINE の初期化が済んでいるため、Application の生成前に分けます。
        val factory = applicationFactoryFingerprint.matchAllOrNull().orEmpty().singleOrNull()
            ?: bootstrapFailure("RestartApplicationFactoryNotUnique")
        val impl = factory.originalMethod.implementation ?: bootstrapFailure("RestartApplicationFactoryMissing")
        if (impl.tryBlocks.isNotEmpty() || factory.instructionMatches.singleOrNull()?.index != 0 ||
            !isDirectApplicationFactoryCall(impl.registerCount, impl.instructions.firstOrNull())
        ) {
            bootstrapFailure("RestartApplicationFactoryShapeMismatch")
        }

        factory.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $RESTART_APPLICATION_HOOK
                move-result-object p2
            """.trimIndent(),
        )
        method.addInstructions(insertionIndex, "invoke-static/range { p0 .. p0 }, $BOOTSTRAP_METHOD")

        patchStatusCollector.record(
            patchId = PatchId.BOOTSTRAP,
            expectedTargetCount = BOOTSTRAP_TARGETS,
            actualTargetCount = BOOTSTRAP_TARGETS,
            reason = "BootstrapInjectedAndRestartProcessIsolated",
        )
    }
}

/** 先頭の super 呼び出しが this、ClassLoader、クラス名をそのまま渡すときだけ p2 を差し替えます。 */
internal fun isDirectApplicationFactoryCall(registers: Int, first: Instruction?): Boolean =
    first is Instruction35c && first.opcode == Opcode.INVOKE_SUPER && first.registerCount == 3 &&
        registers >= 3 && first.registerC == registers - 3 && first.registerD == registers - 2 &&
        first.registerE == registers - 1

/**
 * bootstrap の注入位置。process 判定を通ったすべての経路が初期化を通る必要があるため、
 * 既存の分岐先や例外 handler の先頭と一致する位置は拒否します。
 *
 * <p>dexlib2 の `addInstructions(index, ...)` は新しい location を挿入し、既存 location は Label を
 * 保持したまま後ろへずれます。注入位置がその Label の付いた location だった場合、その経路だけが
 * bootstrap を飛び越し、設定が未初期化のまま機能 hook が動きます。</p>
 */
internal fun bootstrapInjectionIndex(
    instructions: List<Instruction>,
    graphInitIndex: Int,
    handlerAddresses: Set<Int>,
): Int? = graphInitIndex.takeUnless { isDivertedInjectionIndex(instructions, it, handlerAddresses) }

/** 設定を読み込めない状態で機能 hook を入れないため、bootstrap の失敗は必須失敗として扱います。 */
private fun bootstrapFailure(reason: String): Nothing {
    patchStatusCollector.record(
        patchId = PatchId.BOOTSTRAP,
        expectedTargetCount = BOOTSTRAP_TARGETS,
        actualTargetCount = 0,
        reason = reason,
    )
    throw PatchException("Linimal bootstrap target is not uniquely matched.")
}
