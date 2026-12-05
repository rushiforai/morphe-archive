package dev.utaa.linimal.patches.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.patchStatusCollector
import dev.utaa.linimal.patches.util.isSafeInjectionIndex

private const val LIST_TYPE = "Ljava/util/List;"
private const val OBJECT_ARRAY_TYPE = "[Ljava/lang/Object;"
private const val ENUM_TYPE = "Ljava/lang/Enum;"
private const val APPEND_ENTRY_METHOD =
    "Ldev/utaa/linimal/extension/settings/SettingsEntryHooks;->appendEntry(Ljava/util/List;)Ljava/util/List;"

/**
 * 設定一覧を組み立てる static initializer を、難読化名ではなく初期化内に残る
 * 関数参照名の並びと、リスト生成の呼び出しで特定します。
 */
internal val mainSettingsListFingerprint = Fingerprint(
    name = "<clinit>",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("createLypPremiumItemDescription"),
        string("getSettingsPremiumSubscriptionStatus"),
        string("shouldShowCustomAppIconSettings"),
        string("openIapPurchaseHistory"),
        methodCall(
            parameters = listOf(OBJECT_ARRAY_TYPE),
            returnType = LIST_TYPE,
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

/**
 * 設定項目モデルの constructor を、難読化名や Compose 型解決に依存せず
 * `SettingsEntryFactory.matchesModelShape` と同じ 14 引数の型構造で特定します。
 */
private fun settingsItemConstructorFingerprint(
    classLookup: (String) -> ClassDef?,
) = Fingerprint(
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes.map(CharSequence::toString)
        if (params.size != 14) return@Fingerprint false
        val function2Type = params[3]
        val function1Type = params[9]
        params[0] == "Ljava/lang/String;" &&
            params[1] == "Ljava/lang/Integer;" &&
            params[2] == "I" &&
            params[4] == function2Type &&
            params[5] == "Ljava/lang/Integer;" &&
            params[6] == function2Type &&
            params[7] == function2Type &&
            classLookup(params[8])?.superclass == ENUM_TYPE &&
            params[10] == function1Type &&
            params[11].startsWith("L") &&
            classLookup(params[11])?.let { !AccessFlags.INTERFACE.isSet(it.accessFlags) } == true &&
            params[12] == function2Type &&
            params[13] == "Z" &&
            isFunctionArityInterface(classLookup(function1Type), arity = 1) &&
            isFunctionArityInterface(classLookup(function2Type), arity = 2)
    },
)

private fun isFunctionArityInterface(classDef: ClassDef?, arity: Int): Boolean {
    if (classDef == null || !AccessFlags.INTERFACE.isSet(classDef.accessFlags)) {
        return false
    }
    val method = classDef.virtualMethods.singleOrNull() ?: return false
    return method.returnType == "Ljava/lang/Object;" &&
        method.parameterTypes.size == arity &&
        method.parameterTypes.all { it.toString() == "Ljava/lang/Object;" }
}

/** LINE の既存項目を差し替えず、Linimal の設定項目を 1 件だけ追加します。 */
val settingsEntryPatch = bytecodePatch(
    name = "Linimal settings entry",
    description = "LINE の設定画面へ Linimal の設定項目を追加します。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) {
            PatchAvailability.REQUIRED
        } else {
            PatchAvailability.UNAVAILABLE
        }
    }
    dependsOn(linimalSettingsResourcePatch)

    execute {
        val listMatches = mainSettingsListFingerprint.matchAllOrNull().orEmpty()
        val constructorMatches = settingsItemConstructorFingerprint(
            classLookup = { classDefByOrNull(it) },
        ).matchAllOrNull().orEmpty()
        val actualTargetCount = listMatches.size + constructorMatches.size
        if (listMatches.size != 1 || constructorMatches.size != 1) {
            settingsFailure(
                "SettingsFingerprintMismatch",
                actualTargetCount,
                "list=${listMatches.size}, constructor=${constructorMatches.size}",
            )
        }

        val match = listMatches.single()
        val method = match.method
        val listBuilderIndex = match.instructionMatches[4].index
        val moveResult = method.getInstruction<OneRegisterInstruction>(listBuilderIndex + 1)
        val storeField = method.getInstruction<ReferenceInstruction>(listBuilderIndex + 2)
        val listField = storeField.reference as? FieldReference
        val resultRegister = moveResult.registerA

        // 生成したリストを static field へ保存する直前の 3 命令が想定どおりの場合だけ変更します。
        if (
            moveResult.opcode != Opcode.MOVE_RESULT_OBJECT ||
            storeField.opcode != Opcode.SPUT_OBJECT ||
            listField?.type != LIST_TYPE ||
            listField.definingClass != match.originalClassDef.type ||
            resultRegister > 15 ||
            !isSafeInjectionIndex(method.implementation, listBuilderIndex + 2)
        ) {
            settingsFailure("SettingsListInstructionShapeMismatch", actualTargetCount, "list tail")
        }

        // 元のリストは変更せず、追加済みのリストで同じ register を置き換えます。
        // static field への保存自体は LINE 側の命令のまま残ります。
        method.addInstructions(
            listBuilderIndex + 2,
            """
                invoke-static { v$resultRegister }, $APPEND_ENTRY_METHOD
                move-result-object v$resultRegister
            """.trimIndent(),
        )

        patchStatusCollector.record(
            patchId = PatchId.SETTINGS_ENTRY,
            expectedTargetCount = 2,
            actualTargetCount = 2,
            reason = "SettingsEntryAppended",
        )
    }
}

/** 設定画面へ到達できない build を出荷しないため、設定入口の失敗は必須失敗として扱います。 */
private fun settingsFailure(reason: String, actualTargetCount: Int, detail: String): Nothing {
    patchStatusCollector.record(
        patchId = PatchId.SETTINGS_ENTRY,
        expectedTargetCount = 2,
        actualTargetCount = actualTargetCount,
        reason = reason,
    )
    throw PatchException("Linimal Settings entry target is not uniquely matched ($detail).")
}
