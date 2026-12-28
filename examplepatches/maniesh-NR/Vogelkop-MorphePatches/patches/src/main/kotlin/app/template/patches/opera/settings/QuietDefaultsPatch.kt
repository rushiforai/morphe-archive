package app.template.patches.opera.settings

import app.template.patches.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n

import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22b
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.opera.SNAPSHOT_BETA
import app.template.patches.opera.SNAPSHOT_STABLE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Use an existing literal register. Reject ambiguous layouts instead of
// allocating a scratch register or shifting the constructor's parameters.
private fun literalAt(code: List<Instruction>, end: Int, reg: Int, value: Int): Boolean {
    for (i in end - 1 downTo 0) {
        val ins = code[i]
        if (!ins.opcode.setsRegister()) continue
        val dst = (ins as? OneRegisterInstruction)?.registerA ?: return false
        if (ins.opcode.setsWideRegister() && dst + 1 == reg) return false
        if (dst != reg) continue
        if (ins.opcode != Opcode.CONST_4 || (ins as NarrowLiteralInstruction).narrowLiteral != value) return false
        // Every direct jump into the interval must originate inside it.
        val starts = code.runningFold(0) { pos, op -> pos + op.codeUnits }
        return code.indices.none { index ->
            val branch = code[index] as? OffsetInstruction ?: return@none false
            val target = starts[index] + branch.codeOffset
            (index < i || index > end) && target > starts[i] && target <= starts[end]
        }
    }
    return false
}

@Suppress("unused")
val operaQuietDefaultsPatch = defaultsPatch(
    name = "Quiet suggestions and notification defaults",
    description = "Defaults trending searches, Rewards alerts and eSIM alerts to off. Keeps configuration from resetting the trending choice.",
    keys = setOf("enable_trending_searches", "rewards_notifications", "esim_notifications"),
)

@Suppress("unused")
val operaPromotionalDefaultsPatch = defaultsPatch(
    name = "Quiet promotional defaults",
    description = "Defaults in-app offers, wallpaper prompts, feedback requests, feature tips and product suggestions to off.",
    keys = setOf(
        "vpn_pro_in_app_notification",
        "wallpaper_in_app_notification",
        "feedback_in_app_notification",
        "product_and_service_in_app_notification",
        "feature_tips_notification",
        "enable_product_suggestion",
    ),
)

@Suppress("unused")
val operaPrivacyDefaultsPatch = defaultsPatch(
    name = "Private usage and suggestion defaults",
    description = "Defaults usage statistics, clipboard suggestions, search recommendations " +
        "and suggested Speed Dials to off. Does not change saved preferences or consent.",
    keys = setOf(
        "ga_usage_statistics",
        "enable_suggestion_provider_clipboard",
        "enable_suggestion_provider_recommendations",
        "enable_suggested_speed_dials",
    ),
)

@Suppress("unused")
val adDefaults = defaultsPatch("Enable ad blocking on first use", "Start with the ad blocker enabled. Saved preferences take priority.", setOf("ad_blocking"), enabled = true)

@Suppress("unused")
val quietScores = defaultsPatch("Disable live scores by default", "Default live scores and betting odds to off.", setOf("live_scores_enabled", "live_scores_odds_enabled"))

@Suppress("unused")
val quietNews = defaultsPatch("Disable news feed by default", "Start with the news feed disabled on all screen sizes.", setOf("enable_newsfeed"))

@Suppress("unused")
val quietRewards = defaultsPatch("Disable Rewards by default", "Start with Rewards disabled.", setOf("enable_rewards"))

private fun defaultsPatch(name: String, description: String, keys: Set<String>, enabled: Boolean = false) = patch(
    name = name,
    description = description,
    default = false,
) {
    compatibleWith(SNAPSHOT_STABLE, SNAPSHOT_BETA)
    execute {
        var changed = false
        classDefForEach { cls ->
            if (cls.type != "Lcom/opera/android/settings/SettingsManager;") return@classDefForEach
            for (method in mutableClassDefBy(cls).methods) {
                if (method.name != "<init>") continue
                val impl = method.implementation ?: continue
                val code = impl.instructions.toList()
                val edits = mutableMapOf<String, Pair<Int, Instruction35c>>()
                for (i in 0 until code.lastIndex) {
                    val literal = code[i]
                    val key = ((literal as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                    if (key !in keys) continue
                    val call = code[i + 1] as? Instruction35c ?: continue
                    val ref = call.reference as? MethodReference ?: continue
                    if (call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 3 ||
                        ref.definingClass != "Landroid/os/BaseBundle;" || ref.name != "putInt" ||
                        ref.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "I") ||
                        ref.returnType != "V" || call.registerD != (literal as OneRegisterInstruction).registerA) continue
                    if (edits.put(key, i + 1 to call) != null) throw PatchException("Duplicate default for $key")
                }
                if (edits.isEmpty()) continue
                if (changed || edits.keys != keys || impl.tryBlocks.isNotEmpty() ||
                    code.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) {
                    throw PatchException("Unsupported settings constructor: ${edits.keys}")
                }
                val zero = (0..minOf(15, impl.registerCount - 1)).firstOrNull { reg ->
                    edits.values.all { (index, _) -> literalAt(code, index, reg, 0) }
                } ?: throw PatchException("No shared verified zero register")
                for ((key, pair) in edits) {
                    val (index, call) = pair
                    if (enabled) {
                        // v4 is dead between app_theme_accent and accept_cookies.
                        val offsets = code.runningFold(0) { a, b -> a + b.codeUnits }
                        val next = (code.getOrNull(index + 1) as? ReferenceInstruction)?.reference as? StringReference
                        val kill = code.getOrNull(index + 2) as? OneRegisterInstruction
                        if (key != "ad_blocking" || next?.string != "accept_cookies" ||
                            kill?.opcode != Opcode.CONST_4 || kill.registerA != 4 ||
                            call.registerC != 1 || call.registerD != 0 || call.registerE != zero ||
                            code.indices.any { j -> (code[j] as? OffsetInstruction)?.let { offsets[j] + it.codeOffset in offsets[index - 1]..offsets[index] } == true }
                        ) throw PatchException("Unexpected ad blocking layout")
                        method.replaceInstruction(index, BuilderInstruction35c(
                            Opcode.INVOKE_VIRTUAL, 3, 1, 0, 4, 0, 0, call.reference))
                        impl.addInstruction(index - 1, BuilderInstruction11n(Opcode.CONST_4, 4, 1))
                        continue
                    }
                    if (key == "enable_newsfeed") {
                        if (call.registerE != 0 || code[index - 2].opcode != Opcode.XOR_INT_2ADDR)
                            throw PatchException("Unexpected news default")
                    } else if (!literalAt(code, index, call.registerE, 1)) throw PatchException("Unexpected default: $key")
                    method.replaceInstruction(index, BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL, 3, call.registerC, call.registerD, zero, 0, 0, call.reference,
                    ))
                    patchLog.info("Quiet default $key: v${call.registerE} -> v$zero")
                }
                changed = true
            }
        }
        if (!changed) throw PatchException("No exact Opera default settings group found")
        // Configuration refresh also sets a default outside the constructor.
        for (key in keys.intersect(setOf("ad_blocking", "live_scores_enabled"))) {
            var overrides = 0
            classDefForEach { cls ->
                if (cls.type !in setOf("Lrvh;", "Lgyh;")) return@classDefForEach
                for (m in mutableClassDefBy(cls).methods) {
                    if (m.name != "v" || m.returnType != "V") continue
                    val ops = m.implementation?.instructions?.toList() ?: continue
                    for ((i, op) in ops.withIndex()) {
                        if (((op as? ReferenceInstruction)?.reference as? StringReference)?.string != key) continue
                        val call = ops.getOrNull(i+1) as? Instruction35c ?: continue
                        val ref = call.reference as? MethodReference ?: continue
                        if (call.opcode != Opcode.INVOKE_VIRTUAL || ref.name != "R" ||
                            ref.definingClass != "Lcom/opera/android/settings/SettingsManager;" || ref.returnType != "V" ||
                            ref.parameterTypes.map { it.toString() } != listOf("I", "Ljava/lang/String;") ||
                            call.registerE != (op as OneRegisterInstruction).registerA ||
                            ops[i-1].opcode != Opcode.MOVE_RESULT ||
                            (ops[i-1] as OneRegisterInstruction).registerA != call.registerD) continue
                        m.replaceInstruction(i+1, BuilderInstruction10x(Opcode.NOP))
                        overrides++
                    }
                }
            }
            if (overrides != 1) throw PatchException("Unexpected configuration writes for $key: $overrides")
        }
        if ("enable_trending_searches" in keys) {
            // A configuration update writes the inverse of a feature flag after
            // initialization. Keep its evaluation, skip only that void setter.
            // The interactive preference setter and the recent-search flag stay intact.
            var writes = 0
            string("enable_trending_searches").matchAllMethodIndicesForEach(requireMatches = false) { i ->
                if (i < 3 || i + 1 >= (implementation?.instructions?.size ?: 0)) return@matchAllMethodIndicesForEach
                val call = getInstruction<Instruction>(i + 1) as? Instruction35c ?: return@matchAllMethodIndicesForEach
                val setter = call.reference as? MethodReference ?: return@matchAllMethodIndicesForEach
                val key = getInstruction<Instruction>(i) as? OneRegisterInstruction ?: return@matchAllMethodIndicesForEach
                val inv = getInstruction<Instruction>(i - 1) as? Instruction22b ?: return@matchAllMethodIndicesForEach
                val result = getInstruction<Instruction>(i - 2) as? OneRegisterInstruction ?: return@matchAllMethodIndicesForEach
                val test = getInstruction<Instruction>(i - 3) as? Instruction35c ?: return@matchAllMethodIndicesForEach
                val flag = test.reference as? MethodReference ?: return@matchAllMethodIndicesForEach
                if (call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 3 ||
                    setter.definingClass != "Lcom/opera/android/settings/SettingsManager;" ||
                    setter.parameterTypes.map { it.toString() } != listOf("I", "Ljava/lang/String;") ||
                    setter.returnType != "V" || key.registerA != call.registerE ||
                    inv.opcode != Opcode.XOR_INT_LIT8 || inv.narrowLiteral != 1 ||
                    inv.registerA != call.registerD || inv.registerB != result.registerA ||
                    result.opcode != Opcode.MOVE_RESULT || test.opcode != Opcode.INVOKE_VIRTUAL ||
                    flag.returnType != "Z" || flag.parameterTypes.map { it.toString() } != listOf("I")
                ) return@matchAllMethodIndicesForEach
                replaceInstruction(i + 1, BuilderInstruction10x(Opcode.NOP))
                writes++
            }
            if (writes != 1) throw PatchException("Expected one trending configuration write, found $writes")
            patchLog.info("Retained trending preference during configuration")
        }
    }
}
