/*
 * Rambler Bangla - Bengali-first Rambler voice typing & phonetic Bangla patches
 * for Gboard 18.5.4+ (Morphe patch module).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import java.security.MessageDigest

internal const val BANGLA_LITE_RUNTIME_TYPE = "Lcom/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime;"
internal const val HINGLISH_OVERRIDE_SHA256 = "a024513458b73f915c78438cea2a9457b9c5aed28da3644030c3dc76cd0ac6e9"
internal const val LITE_CLEANUP_PROMPT_SHA256_18_3_1 = "347a9484392763d5fb16660bc3ca9bbceb1851c96f2024f96c1e9327f504696e"
internal const val LITE_CLEANUP_PROMPT_SHA256_18_5_4 = "adcb7fd5fd4b07872039c80d80091da66055e855b86a5b5bcc2725a30d0a3cab"
internal val VERIFIED_LITE_CLEANUP_PROMPT_SHA256S = setOf(LITE_CLEANUP_PROMPT_SHA256_18_3_1, LITE_CLEANUP_PROMPT_SHA256_18_5_4)
private const val ENABLED_LANGUAGES_PLACEHOLDER = "{ENABLED_LANGUAGES}"
private const val STRING_REPLACE_DESCRIPTOR = "Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;"

@Suppress("unused")
val ramblerBanglaLiteScriptPatch = bytecodePatch(
    name = "Rambler Bangla Lite Script Policy",
    description = "Fail-closed, SHA-256 fingerprint-guarded Bengali Unicode script policy for Gboard Rambler / Jetson Lite cleanup. Replaces the unconditional Hinglish/Banglish Romanization override with native-script preservation for bn-BD, bn-IN, and bn-Beng while preserving explicit bn-Latn Romanization. Verified on Gboard 18.5.4.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, ramblerBanglaLiteScriptResourcePatch)
    execute { RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.BANGLA_LITE_SCRIPT); installBanglaLiteScriptHooks(resolveBanglaLiteTargets(this)) }
}

@Suppress("unused")
val ramblerBanglaPhoneticEnginePatch = ramblerFeaturePatch(
    name = "Rambler Bangla Phonetic & Multilingual Engine",
    description = "Full 3-mode Bangla / Mixed / English voice typing & post-ASR Bengali orthography engine: live Gemini Rambler+ Bangla Academy script prompting, 150,887-word BD lexicon, 20,607 CMU-validated Aksharantar English→Bengali loanwords, 25,074 Shift-free Banglish words, RBLM v5 Context LM (160k bigrams, 64k skip-bigrams, 112k trigrams, 1,809 compound merges, 116 BanglaBERT-calibrated zero-FP confusables), Pure-Java RBCS v2 Code-Switch & RBPN v2 Auto-Punctuation CRFs, Spoken Bangla ITN, Spoken Edit Commands, protected spans (#hashtags, @handles, URLs, emails, times), Unicode NFC normalization, fail-closed sensitive-field bypass, and native Settings toggles. Verified on Gboard 18.5.4.",
    feature = RamblerFeature.BANGLA_PHONETIC,
    ramblerBanglaPhoneticResourcePatch,
    ramblerBanglaLocalizedDigitsResourcePatch,
)

internal data class BanglaLiteTargets(
    val cleanupBuilderMethod: MutableMethod, val ruleSiteIndex: Int, val ruleRegister: Int,
    val replaceInvokeIndex: Int, val replaceMoveResultIndex: Int, val languagesRegister: Int, val promptResultRegister: Int,
)
private data class ConstStringSite(val index: Int, val register: Int, val value: String)

private fun sha256Hex(value: String): String =
    MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

private fun Method.constStringSites(): List<ConstStringSite> = insns.mapIndexedNotNull { index, insn ->
    val str = insn.stringRefOrNull ?: return@mapIndexedNotNull null
    val reg = (insn as? OneRegisterInstruction)?.registerA ?: return@mapIndexedNotNull null
    ConstStringSite(index, reg, str)
}

internal fun resolveBanglaLiteTargets(context: BytecodePatchContext): BanglaLiteTargets {
    val dex = RamblerDynamicResolver.dexIndex(context)
    val promptOwnerMatches = dex.longStrings15kTo22k.count { sha256Hex(it) in VERIFIED_LITE_CLEANUP_PROMPT_SHA256S }
    if (promptOwnerMatches != 1) failPatch("FAIL-CLOSED: Expected exactly 1 verified Rambler Lite cleanup prompt constant (sha256 in $VERIFIED_LITE_CLEANUP_PROMPT_SHA256S), found $promptOwnerMatches.")
    val builderMatches = dex.classesWithString(ENABLED_LANGUAGES_PLACEHOLDER).flatMap { cls ->
        cls.methods.filter { m -> m.containsString(ENABLED_LANGUAGES_PLACEHOLDER) && m.constStringSites().any { it.value.length in 200..400 && sha256Hex(it.value) == HINGLISH_OVERRIDE_SHA256 } }
            .map { cls to it }
    }
    val (builderCls, builderDef) = builderMatches.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Expected exactly 1 Rambler Lite cleanup builder owning Hinglish override (sha256=$HINGLISH_OVERRIDE_SHA256) and $ENABLED_LANGUAGES_PLACEHOLDER, found ${builderMatches.size}.")
    return analyzeBanglaLiteBuilder(context.mutableMethod(builderCls.type, builderDef))
}

internal fun analyzeBanglaLiteBuilder(builder: MutableMethod, expectedHinglishSha256: String = HINGLISH_OVERRIDE_SHA256): BanglaLiteTargets {
    val insns = builder.insns.takeIf { it.isNotEmpty() } ?: failPatch("FAIL-CLOSED: Cleanup builder ${builder.definingClass}->${builder.name} has no body")
    if (builder.hasMethodRefContaining("GboardRamblerLiteScriptRuntime")) failPatch("FAIL-CLOSED: Bengali script hooks already installed; refusing double-patch")
    val sites = builder.constStringSites()
    val ruleSite = sites.singleOrNull { it.value.length in 200..400 && sha256Hex(it.value) == expectedHinglishSha256 }
        ?: failPatch("FAIL-CLOSED: Hinglish override constant not uniquely found in ${builder.definingClass}->${builder.name}")
    val placeholderSite = sites.firstOrNull { it.value == ENABLED_LANGUAGES_PLACEHOLDER }
        ?: failPatch("FAIL-CLOSED: $ENABLED_LANGUAGES_PLACEHOLDER constant missing in ${builder.definingClass}->${builder.name}")
    for (idx in (placeholderSite.index + 1) until insns.size) {
        val insn = insns[idx]; if (!insn.isExactMethodRef(STRING_REPLACE_DESCRIPTOR)) continue
        val regs = insn.invokeRegisters()?.takeIf { it.size == 3 && it[1] == placeholderSite.register } ?: continue
        val nextIdx = idx + 1; val nextInsn = insns.getOrNull(nextIdx)
        if (nextInsn !is Instruction11x || nextInsn.opcode != Opcode.MOVE_RESULT_OBJECT) failPatch("FAIL-CLOSED: Missing immediate move-result-object at @$nextIdx after {ENABLED_LANGUAGES} String.replace (@$idx)")
        return BanglaLiteTargets(builder, ruleSite.index, ruleSite.register, idx, nextIdx, regs[2], nextInsn.registerA)
    }
    failPatch("FAIL-CLOSED: No String.replace consuming $ENABLED_LANGUAGES_PLACEHOLDER")
}

internal fun installBanglaLiteScriptHooks(targets: BanglaLiteTargets) {
    val builder = targets.cleanupBuilderMethod
    val insns = builder.requireImpl("FAIL-CLOSED: Cleanup builder").instructions.toList()
    val ruleReg = targets.ruleRegister; val langReg = targets.languagesRegister; val promptReg = targets.promptResultRegister
    if (ruleReg > 15 || langReg > 15 || promptReg > 15) failPatch("FAIL-CLOSED: Cleanup builder registers exceed 4-bit invoke range: rule=v$ruleReg, langs=v$langReg, prompt=v$promptReg")
    if (promptReg == langReg) failPatch("FAIL-CLOSED: Prompt result register v$promptReg aliases enabled-languages register v$langReg")
    if (ruleReg == langReg) failPatch("FAIL-CLOSED: Hinglish rule register v$ruleReg aliases enabled-languages register v$langReg")
    val checkRange = when {
        targets.ruleSiteIndex < targets.replaceInvokeIndex -> targets.ruleSiteIndex until targets.replaceInvokeIndex
        targets.ruleSiteIndex > targets.replaceMoveResultIndex -> (targets.replaceMoveResultIndex + 1) until targets.ruleSiteIndex
        else -> failPatch("FAIL-CLOSED: Overlapping Hinglish override and {ENABLED_LANGUAGES} anchor indices")
    }
    for (idx in checkRange) if (insns[idx].writesRegister(langReg)) failPatch("FAIL-CLOSED: Enabled-languages register v$langReg is written between Hinglish override (@${targets.ruleSiteIndex}) and {ENABLED_LANGUAGES} replace (@${targets.replaceInvokeIndex}) at @$idx")
    listOf(
        (targets.replaceMoveResultIndex + 1) to "invoke-static {v$promptReg, v$langReg}, $BANGLA_LITE_RUNTIME_TYPE->rewriteCleanupPromptScriptGate(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$promptReg",
        (targets.ruleSiteIndex + 1) to "invoke-static {v$ruleReg, v$langReg}, $BANGLA_LITE_RUNTIME_TYPE->selectHinglishOverrideRule(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$ruleReg",
    ).sortedByDescending { it.first }.forEach { (insertIdx, smali) -> builder.addInstructions(insertIdx, smali) }
}
