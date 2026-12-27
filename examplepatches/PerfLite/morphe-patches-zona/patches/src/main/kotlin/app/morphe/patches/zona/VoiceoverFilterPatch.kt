package app.morphe.patches.zona

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private object TranslationScoreCalculatorFingerprint : Fingerprint(
    strings = listOf("TranslationScoreCalculator(translation="),
)

private object FilterChainScoredFingerprint : Fingerprint(
    parameters = listOf("Ljava/util/List;"),
    returnType = "Ljava/util/List;",
    strings = listOf("Try find better of "),
)

private object FilterChainStrictFingerprint : Fingerprint(
    parameters = listOf("Ljava/util/List;"),
    returnType = "Ljava/util/List;",
    strings = listOf("Try find BEST of "),
)

private fun parseKeywords(raw: String?): String = raw
    ?.split(',')
    ?.map { it.trim().lowercase() }
    ?.filter { it.isNotEmpty() }
    ?.distinct()
    ?.joinToString("\n")
    .orEmpty()

private fun escapeSmaliString(value: String): String = buildString(value.length) {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

private fun MutableClass.addStaticHelper(
    name: String,
    paramTypes: List<String>,
    returnType: String,
    registerCount: Int,
    smali: String,
): MutableMethod {
    val method = ImmutableMethod(
        type,
        name,
        paramTypes.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        ImmutableMethodImplementation(registerCount, emptyList(), null, null),
    ).toMutable()
    method.addInstructions(0, smali.trimIndent())
    methods.add(method)
    return method
}

@Suppress("unused")
val voiceoverFilterPatch = bytecodePatch(
    name = "Voiceover filter",
    description = "Filters audio tracks/voiceovers by preferred and excluded keywords during autoplay.",
    default = true,
) {
    compatibleWith(ZONA_COMPATIBILITY)

    val preferredVoiceoversOption = stringOption(
        key = "preferredVoiceovers",
        default = "",
        title = "Preferred voiceovers",
        description = "Comma-separated keywords for preferred voiceovers/translations in priority order (case-insensitive, e.g. \"LostFilm, HDRezka, Дубляж\").",
        required = false,
    )

    val excludedVoiceoversOption = stringOption(
        key = "excludedVoiceovers",
        default = "",
        title = "Excluded voiceovers",
        description = "Comma-separated keywords for voiceovers/translations to exclude from autoplay (case-insensitive, e.g. \"казино, 1xbet\").",
        required = false,
    )

    execute {
        val preferred = parseKeywords(preferredVoiceoversOption.value)
        val excluded = parseKeywords(excludedVoiceoversOption.value)
        if (preferred.isEmpty() && excluded.isEmpty()) return@execute

        // Locate getStream() and Lopd.translation from TranslationScoreCalculator.
        val translationClass = TranslationScoreCalculatorFingerprint.classDef
        val predicateMethod = translationClass.methods.first {
            it.returnType == "Z" && it.parameterTypes.size == 1
        }
        val instructions = predicateMethod.implementation!!.instructions
        val getStreamInsn = instructions
            .filterIsInstance<ReferenceInstruction>()
            .first {
                val ref = it.reference as? MethodReference ?: return@first false
                ref.parameterTypes.isEmpty() && ref.returnType != "Ljava/lang/String;"
            }
        val getStreamRef = getStreamInsn.reference as MethodReference
        val getStreamOpcode = if (getStreamInsn.opcode == Opcode.INVOKE_INTERFACE) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }
        val translationFieldRef = instructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? FieldReference }
            .first { it.definingClass == getStreamRef.returnType && it.type == "Ljava/lang/String;" }

        val filterChainClass = mutableClassDefBy(FilterChainScoredFingerprint.classDef)
        val chainType = filterChainClass.type

        val streamClass = getStreamRef.definingClass
        val getStreamCall = "$getStreamOpcode {v0}, ${getStreamRef.definingClass}->${getStreamRef.name}()${getStreamRef.returnType}"
        val getFieldInstr = "iget-object v0, v0, ${translationFieldRef.definingClass}->${translationFieldRef.name}:Ljava/lang/String;"

        // Add helper: private static morpheGetTranslationLower(Object item): String
        filterChainClass.addStaticHelper(
            name = "morpheGetTranslationLower",
            paramTypes = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/String;",
            registerCount = 3,
            smali = """
                const-string v1, ""
                if-nez p0, :cond_not_null
                return-object v1
                :cond_not_null
                check-cast p0, $streamClass
                move-object v0, p0
                $getStreamCall
                move-result-object v0
                if-nez v0, :cond_has_stream
                return-object v1
                :cond_has_stream
                $getFieldInstr
                if-nez v0, :cond_has_str
                return-object v1
                :cond_has_str
                invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
                move-result-object v0
                sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
                invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )

        // Add helper: private static morpheFilterExcluded(List items, boolean allowFallback): List
        filterChainClass.addStaticHelper(
            name = "morpheFilterExcluded",
            paramTypes = listOf("Ljava/util/List;", "Z"),
            returnType = "Ljava/util/List;",
            registerCount = 10,
            smali = """
                const-string v0, "${escapeSmaliString(excluded)}"
                invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
                move-result v1
                if-nez v1, :cond_return_orig
                invoke-interface {p0}, Ljava/util/List;->isEmpty()Z
                move-result v1
                if-eqz v1, :cond_start
                :cond_return_orig
                return-object p0
                :cond_start
                const-string v1, "\n"
                invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
                move-result-object v0
                new-instance v1, Ljava/util/ArrayList;
                invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v2
                :goto_items
                invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
                move-result v3
                if-eqz v3, :cond_done_items
                invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v3
                invoke-static {v3}, $chainType->morpheGetTranslationLower(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v4
                array-length v5, v0
                const/4 v6, 0x0
                :goto_kws
                if-ge v6, v5, :cond_keep
                aget-object v7, v0, v6
                invoke-virtual {v4, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v7
                if-eqz v7, :cond_next_kw
                goto :goto_items
                :cond_next_kw
                add-int/lit8 v6, v6, 0x1
                goto :goto_kws
                :cond_keep
                invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                goto :goto_items
                :cond_done_items
                if-eqz p1, :cond_return_filtered
                invoke-interface {v1}, Ljava/util/List;->isEmpty()Z
                move-result v0
                if-eqz v0, :cond_return_filtered
                return-object p0
                :cond_return_filtered
                return-object v1
            """,
        )

        // Add helper: private static morpheFilterPreferred(List items, boolean allowFallback): List
        filterChainClass.addStaticHelper(
            name = "morpheFilterPreferred",
            paramTypes = listOf("Ljava/util/List;", "Z"),
            returnType = "Ljava/util/List;",
            registerCount = 10,
            smali = """
                const-string v0, "${escapeSmaliString(preferred)}"
                invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
                move-result v1
                if-nez v1, :cond_return_orig
                invoke-interface {p0}, Ljava/util/List;->isEmpty()Z
                move-result v1
                if-eqz v1, :cond_start
                :cond_return_orig
                return-object p0
                :cond_start
                const-string v1, "\n"
                invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
                move-result-object v0
                array-length v1, v0
                # In strict chain (allowFallback=false), only accept the #1 preferred keyword
                # so the player waits for the highest priority voiceover across async providers.
                if-nez p1, :cond_loop_all
                const/4 v1, 0x1
                :cond_loop_all
                const/4 v2, 0x0
                :goto_kws
                if-ge v2, v1, :cond_no_match
                aget-object v3, v0, v2

                # Pass 1: prefer exact translation match (e.g. "Дубляж" over "DubMoviePro (Дубляж)").
                new-instance v4, Ljava/util/ArrayList;
                invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v5
                :goto_exact
                invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z
                move-result v6
                if-eqz v6, :cond_done_exact
                invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v6
                invoke-static {v6}, $chainType->morpheGetTranslationLower(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v7
                invoke-virtual {v7, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v7
                if-eqz v7, :goto_exact
                invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                goto :goto_exact
                :cond_done_exact
                invoke-interface {v4}, Ljava/util/List;->isEmpty()Z
                move-result v5
                if-nez v5, :cond_after_exact
                return-object v4

                # In strict chain (allowFallback=false), wait for exact match before falling back to contains.
                :cond_after_exact
                if-nez p1, :cond_pass_contains
                goto :cond_next_kw

                # Pass 2: substring match fallback.
                :cond_pass_contains
                new-instance v4, Ljava/util/ArrayList;
                invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v5
                :goto_items
                invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z
                move-result v6
                if-eqz v6, :cond_done_items
                invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v6
                invoke-static {v6}, $chainType->morpheGetTranslationLower(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v7
                invoke-virtual {v7, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v7
                if-eqz v7, :goto_items
                invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                goto :goto_items
                :cond_done_items
                invoke-interface {v4}, Ljava/util/List;->isEmpty()Z
                move-result v5
                if-nez v5, :cond_next_kw
                return-object v4

                :cond_next_kw
                add-int/lit8 v2, v2, 0x1
                goto :goto_kws
                :cond_no_match
                if-nez p1, :cond_return_orig
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                return-object v0
            """,
        )

        // Hook entry and exit of both scored (Laec.a, allowFallback=true) and strict (Laec.b, allowFallback=false) chains.
        val chainHooks = listOf(
            FilterChainScoredFingerprint.method to 1,
            FilterChainStrictFingerprint.method to 0,
        )

        for ((method, allowFallback) in chainHooks) {
            if (excluded.isNotEmpty()) {
                method.addInstructions(
                    0,
                    """
                        const/4 v0, $allowFallback
                        invoke-static {p1, v0}, $chainType->morpheFilterExcluded(Ljava/util/List;Z)Ljava/util/List;
                        move-result-object p1
                    """.trimIndent(),
                )
            }
            if (preferred.isNotEmpty()) {
                val insns = method.implementation!!.instructions
                for (index in insns.indices.reversed()) {
                    val insn = insns[index]
                    if (insn.opcode == Opcode.RETURN_OBJECT) {
                        val reg = (insn as OneRegisterInstruction).registerA
                        val flagReg = if (reg == 0) 1 else 0
                        method.replaceInstruction(index, "const/4 v$flagReg, $allowFallback")
                        method.addInstruction(
                            index + 1,
                            "invoke-static {v$reg, v$flagReg}, $chainType->morpheFilterPreferred(Ljava/util/List;Z)Ljava/util/List;",
                        )
                        method.addInstruction(index + 2, "move-result-object v$reg")
                        method.addInstruction(index + 3, "return-object v$reg")
                    }
                }
            }
        }
    }
}
