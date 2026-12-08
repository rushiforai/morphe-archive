package com.custom.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val FAVEMOJI_HELPER_CLASS = "Lcom/custom/gboard/extension/FavemojiHelper;"
private const val EMOJI_SHARES_TABLE = "emoji_shares"

private val favemojiStartInputViewFingerprint = Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

// Targeted fingerprints for actual emoji_shares write methods (avoiding CREATE TABLE / SELECT matches).
private val emojiSharesInsertFingerprint = Fingerprint(
    strings = listOf(EMOJI_SHARES_TABLE, "INSERT"),
)

private val emojiSharesUpdateFingerprint = Fingerprint(
    strings = listOf(EMOJI_SHARES_TABLE, "UPDATE"),
)

private val emojiSharesContentValuesFingerprint = Fingerprint(
    strings = listOf(EMOJI_SHARES_TABLE, "last_event_millis", "shares"),
)

private val emojiSharesGenericFingerprint = Fingerprint(
    strings = listOf(EMOJI_SHARES_TABLE),
)

@Suppress("unused")
val favemojiPatch = bytecodePatch(
    name = "Favemoji",
    description = "Pins your favorite emojis in Gboard's Recent Emojis tab in exact order, configured via Tweaks -> Favemoji Settings.",
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = GBOARD_PACKAGE))
    extendWith("extensions/gboard-custom-actions.mpe")

    execute {
        // 1. Ensure favorites are synced once on Gboard startup when Favemoji is enabled.
        runCatching {
            favemojiStartInputViewFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $FAVEMOJI_HELPER_CLASS->ensureSyncedOnStartup(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        // 2. Collect every class that performs writes to emoji_shares and freeze writes while Favemoji is active.
        val candidateClassTypes = linkedSetOf<String>()
        val writeFingerprints = listOf(
            emojiSharesInsertFingerprint,
            emojiSharesUpdateFingerprint,
            emojiSharesContentValuesFingerprint,
            emojiSharesGenericFingerprint,
        )
        for (fp in writeFingerprints) {
            runCatching {
                candidateClassTypes.add(fp.classDef.type)
            }
        }

        val hookedMethods = mutableSetOf<String>()
        for (classType in candidateClassTypes) {
            val daoClass = runCatching { mutableClassDefBy(classType) }.getOrNull() ?: continue

            for (method in daoClass.methods) {
                if (method.name == "<init>" || method.name == "<clinit>") {
                    continue
                }
                if ((method.accessFlags and (AccessFlags.ABSTRACT.value or AccessFlags.NATIVE.value)) != 0) {
                    continue
                }
                val impl = method.implementation ?: continue

                var referencesTable = false
                var isSchemaOrReadOnly = false
                var isWriteOperation = false

                for (instruction in impl.instructions) {
                    val ref = (instruction as? ReferenceInstruction)?.reference ?: continue
                    when (ref) {
                        is StringReference -> {
                            val str = ref.string
                            if (str.contains(EMOJI_SHARES_TABLE, ignoreCase = true)) {
                                referencesTable = true
                            }
                            if (str.contains("CREATE TABLE", ignoreCase = true) ||
                                str.contains("DROP TABLE", ignoreCase = true) ||
                                str.contains("ALTER TABLE", ignoreCase = true) ||
                                str.contains("SELECT ", ignoreCase = true)
                            ) {
                                isSchemaOrReadOnly = true
                            }
                            if (str.contains("INSERT", ignoreCase = true) ||
                                str.contains("UPDATE ", ignoreCase = true) ||
                                str.contains("REPLACE ", ignoreCase = true) ||
                                str == "last_event_millis" ||
                                str == "shares"
                            ) {
                                isWriteOperation = true
                            }
                        }
                        is MethodReference -> {
                            val methodName = ref.name
                            if (methodName == "insert" ||
                                methodName == "insertOrThrow" ||
                                methodName == "insertWithOnConflict" ||
                                methodName == "replace" ||
                                methodName == "replaceOrThrow" ||
                                methodName == "update" ||
                                methodName == "updateWithOnConflict" ||
                                methodName == "execSQL"
                            ) {
                                isWriteOperation = true
                            }
                        }
                    }
                }

                if (!referencesTable || !isWriteOperation || isSchemaOrReadOnly) {
                    continue
                }

                val methodKey = "${daoClass.type}->${method.name}${method.parameterTypes}"
                if (!hookedMethods.add(methodKey)) {
                    continue
                }

                // Calculate parameter register count to ensure v0 (or v0..v1) never aliases parameters.
                val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
                var paramRegs = if (isStatic) 0 else 1
                for (param in method.parameterTypes) {
                    paramRegs += if (param == "J" || param == "D") 2 else 1
                }
                val localRegs = impl.registerCount - paramRegs

                when (method.returnType) {
                    "V" -> if (localRegs >= 1) {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $FAVEMOJI_HELPER_CLASS->shouldBlockEmojiHistoryWrites()Z
                                move-result v0
                                if-eqz v0, :original_write
                                return-void
                                :original_write
                            """.trimIndent(),
                        )
                    }
                    "Z", "I" -> if (localRegs >= 1) {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $FAVEMOJI_HELPER_CLASS->shouldBlockEmojiHistoryWrites()Z
                                move-result v0
                                if-eqz v0, :original_write
                                const/4 v0, 0x0
                                return v0
                                :original_write
                            """.trimIndent(),
                        )
                    }
                    "J" -> if (localRegs >= 2) {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $FAVEMOJI_HELPER_CLASS->shouldBlockEmojiHistoryWrites()Z
                                move-result v0
                                if-eqz v0, :original_write
                                const-wide/16 v0, 0x0
                                return-wide v0
                                :original_write
                            """.trimIndent(),
                        )
                    }
                    "Ljava/lang/Void;" -> if (localRegs >= 1) {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $FAVEMOJI_HELPER_CLASS->shouldBlockEmojiHistoryWrites()Z
                                move-result v0
                                if-eqz v0, :original_write
                                const/4 v0, 0x0
                                return-object v0
                                :original_write
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}
