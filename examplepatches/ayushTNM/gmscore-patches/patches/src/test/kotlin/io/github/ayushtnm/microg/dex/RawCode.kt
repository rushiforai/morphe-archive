package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.selectVersion
import io.github.ayushtnm.microg.core.since19
import io.github.ayushtnm.microg.dex.CodeSites as Release

/*
 * The raw code_item header of every method, read from the DEX bytes rather than from the public dexlib2 view, and
 * the frozen raw outs_size expectations of CONTRACT G1 *Writer-derived outs of relocated unmapped methods*.
 * Raw outs and ins are writer facts that the token view (methodTokens) does not hold.
 */

/** The raw code_item header fields: registers_size, ins_size, outs_size, tries_size and insns_size (code units). */
internal data class RawCode(
    val registers: Int,
    val ins: Int,
    val outs: Int,
    val tries: Int,
    val units: Int,
)

/** A member as located in one DEX file, with its raw code header (null without code). */
internal data class RawEntry(
    val dex: String,
    val raw: RawCode?,
)

/** The size of the code_item header that precedes the instructions. */
private const val CODE_ITEM_HEADER = 16

/** The raw header of the code item of [method], decoded from its DEX bytes; null without code. */
internal fun rawCode(method: Method): RawCode? {
    val implementation = method.implementation ?: return null
    val backed = implementation as DexBackedMethodImplementation
    val buffer = backed.dexFile.dataBuffer
    val item = backed.instructionsStartOffset - CODE_ITEM_HEADER
    val raw =
        RawCode(
            buffer.readUshort(item),
            buffer.readUshort(item + 2),
            buffer.readUshort(item + 4),
            buffer.readUshort(item + 6),
            buffer.readSmallUint(item + 12),
        )
    // The offsets are checked against the public decode of the same item.
    check(raw.registers == backed.registerCount && raw.units == backed.instructionsSize && raw.tries == backed.tryBlocks.size) {
        "raw/header ${method.definingClass}->${memberKey(method)} $raw"
    }
    return raw
}

/** The resolved member key used throughout: class descriptor and concrete member. */
internal fun rawKey(
    type: String,
    member: String,
) = "$type->$member"

/** The raw table of every method of [classes] by resolved member, with the DEX file that holds it. */
internal fun rawTable(classes: Map<String, Pair<String, ClassDef>>): Map<String, RawEntry> {
    val table = LinkedHashMap<String, RawEntry>()
    classes.forEach { (type, located) ->
        located.second.methods.forEach { method ->
            check(table.put(rawKey(type, memberKey(method)), RawEntry(located.first, rawCode(method))) == null) { "Duplicate member $type->${memberKey(method)}" }
        }
    }
    return table
}

/** The argument words of an invoke instruction (invoke-*, invoke-*-range, polymorphic and custom); null otherwise. */
internal fun invokeWords(instruction: Instruction): Int? = if (instruction.opcode.name.startsWith("invoke-")) registerWords(instruction) else null

/** The argument words of filled-new-array and filled-new-array/range; null otherwise. */
internal fun filledNewArrayWords(instruction: Instruction): Int? = when (instruction.opcode) {
    Opcode.FILLED_NEW_ARRAY, Opcode.FILLED_NEW_ARRAY_RANGE -> registerWords(instruction)
    else -> null
}

private fun registerWords(instruction: Instruction): Int = when (instruction) {
    is FiveRegisterInstruction -> instruction.registerCount
    is RegisterRangeInstruction -> instruction.registerCount
    else -> throw IllegalArgumentException("No argument registers in ${instruction.opcode}")
}

/**
 * One frozen raw outs expectation: [kind] root, mapped, added or relocated; [input] null for an added member. An added
 * member has no input header to compare against, so its other pinned raw output fields ([registers], [ins], [tries])
 * are given here; null where the contract pins none.
 */
internal data class OutsRule(
    val kind: String,
    val type: String,
    val member: String,
    val input: Int?,
    val output: Int,
    val sourceDex: String? = null,
    val registers: Int? = null,
    val ins: Int? = null,
    val tries: Int? = null,
) {
    val key get() = rawKey(type, member)
}

internal object RawOuts {
    init {
        // The rules below are those of the release under test.
        selectVersion(StandardInput.release.versionName)
    }

    /** The DEX files the stage writes into when it relocates the edited classes. */
    const val RELOCATED_DEX = "classes7.dex"

    /** Every input DEX and the Patcher-generated one: the complete output DEX set. */
    val OUTPUT_DEXES: List<String> = Release.DEXES + RELOCATED_DEX

    /** The two roots: exactly outs_size=2 (CONTRACT *Outs exception*), input pinned. */
    val ROOTS =
        listOf(
            OutsRule("root", Release.HISTORY, Release.HISTORY_MEMBER, 3, 2),
            OutsRule("root", Release.SHARING, Release.SHARING_MEMBER, 3, 2),
        )

    /**
     * The writer-derived outs of the frozen mapped bodies, input and output as pinned by L in
     * evidence/bytecode/run.X09g7a/fp/all.txt and fp/out.txt (clarification (12)/(12a)).
     */
    val MAPPED =
        listOf(
            OutsRule("mapped", Release.BROKER, Release.GET_SERVICE, 4, 4),
            OutsRule("mapped", Release.ABOUT, Release.SELF_VERSION, 1, 0),
            OutsRule("mapped", Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE, 4, 4),
            OutsRule("mapped", Release.LOGIN, Release.LOGIN_SUCCESS, 3, 3),
            OutsRule("mapped", Release.AUTH_MANAGER, Release.SET_TOKEN, 4, 4),
            OutsRule("mapped", Release.AUTH_MANAGER, Release.SET_PERMITTED, 4, 3),
            OutsRule("mapped", Release.AUTH_SERVICE, Release.REQUEST_ACCESS, 4, 3),
            OutsRule("mapped", Release.AUTH_SERVICE, Release.GET_ACCOUNTS, 5, 5),
            OutsRule("mapped", Release.AUTH_MANAGER, Release.REQUEST_AUTH, 3, 4),
            OutsRule("mapped", Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL, 4, 3),
            OutsRule("mapped", Release.CLIENT, Release.CLIENT_MEMBER, 6, 6),
            OutsRule("mapped", Release.AUTHENTICATOR, Release.P1, 3, 5),
            OutsRule("mapped", Release.AUTHENTICATOR, Release.P2, 3, 5),
            OutsRule("mapped", Release.LOGIN, Release.A2, since19(4, 3), 3),
            OutsRule("mapped", Release.PUSH_REQUEST, Release.PUSH_PREPARE, 3, 3),
            OutsRule("mapped", Release.PUSH_MANAGER, Release.PUSH_COMPLETE, 5, 5),
            OutsRule("mapped", Release.PUSH_MANAGER, Release.PUSH_RESPONSE, 4, 4),
            OutsRule("mapped", Release.PUSH_MANAGER, Release.PUSH_UNREGISTER, 3, 3),
            OutsRule("mapped", Release.MCS, Release.PUSH_DELIVER, 3, 3),
            OutsRule("mapped", Release.PUSH_SERVICE, Release.PUSH_BIND, 4, 4),
            OutsRule("mapped", Release.LOGIN_CLIENT, Release.CLIENT_MEMBER, 3, 3),
            OutsRule("mapped", Release.PAYMENT, Release.W, 4, 4),
            OutsRule("mapped", Release.LOOKUP, Release.GCM_K1, 4, 4),
            OutsRule("mapped", Release.SERVICE, Release.GCM_S1, 6, 6),
        )

    /**
     * The added definitions with their frozen raw output header; G registers/ins/outs 9/4/5 (*Exact G map* item 1).
     */
    val ADDED =
        listOf(
            OutsRule("added", Release.LOGIN, Release.ADMIT, null, 3, registers = 7, ins = 1, tries = 0),
            OutsRule("added", Release.LOGIN, Release.LOGIN_TICKET, null, 4, registers = 5, ins = 2, tries = 0),
            OutsRule("added", Release.LOGIN, Release.OFFER_LOGIN, null, 3, registers = 10, ins = 5, tries = 0),
            OutsRule("added", Release.PUSH_REQUEST, Release.AS_ORIGINAL_APP, null, 2, registers = 6, ins = 2, tries = 0),
            OutsRule("added", Release.PUSH_REQUEST, Release.ORIGINAL_APP, null, 2, registers = 4, ins = 2, tries = 0),
            OutsRule("added", Release.MCS, Release.INSTALLED_APP, null, 2, registers = 6, ins = 2, tries = 0),
            OutsRule("added", Release.MCS, Release.RECEIVE_ACTION, null, 2, registers = 3, ins = 2, tries = 0),
            OutsRule("added", Release.SERVICE, Release.GCM_G, null, 5, registers = 9, ins = 4),
            OutsRule("added", Release.AUTH_MANAGER, Release.TRUSTED_CLIENT, null, 3, registers = 6, ins = 2, tries = 1),
            OutsRule("added", Release.AUTH_MANAGER, Release.ACCOUNT_CLIENT, null, 2, registers = 3, ins = 2),
            OutsRule("added", Release.AUTH_MANAGER, Release.CLIENT_REQUEST, null, 3, registers = 6, ins = 4, tries = 0),
            OutsRule("added", Release.AUTH_MANAGER, Release.ASSERT_ACCESS, null, 2, registers = 3, ins = 2, tries = 0),
            OutsRule("added", Release.AUTH_MANAGER, Release.ACCESS_RESULT, null, 3, registers = 4, ins = 1, tries = 0),
        )

    /** CONTRACT G1 *Writer-derived outs of relocated unmapped methods*: exactly these five, input and output pinned. */
    val RELOCATED =
        listOf(
            OutsRule("relocated", "Lorg/microg/gms/common/MultiConnectionKeeper;", "<clinit>()V", 2, 0, "classes.dex"),
            OutsRule("relocated", "Lorg/microg/gms/common/PackageUtils;", "<clinit>()V", 3, 0, "classes.dex"),
            OutsRule("relocated", "Lorg/microg/gms/games/FirstPartyGamesServiceKt;", "<clinit>()V", 2, 1, "classes5.dex"),
            OutsRule("relocated", "Lorg/microg/gms/gcm/McsService;", "<clinit>()V", 2, 0, "classes5.dex"),
            OutsRule(
                "relocated",
                "Lorg/microg/gms/location/reporting/ExtensionsKt;",
                "notifyReportingSettingsChanged(Landroid/content/Context;Ljava/lang/String;)V",
                3,
                2,
                "classes5.dex",
            ),
        )

    val RULES: List<OutsRule> = ROOTS + MAPPED + ADDED + RELOCATED

    /**
     * Members whose body the maps change (roots, mapped bodies, the split insertion): their tries and code units are
     * checked by the token tests, not here. Registers and ins stay raw-equal for them too.
     */
    val BODY_CHANGED: Set<String> =
        (ROOTS + MAPPED).map { it.key }.toSet() + Release.SITES.single { it.kind == "split" }.let { rawKey(it.type, it.member) }

    /**
     * Every finding of the whole-output raw comparison of [input] against [output], both directions, against [rules].
     * Empty means: complete DEX and member coverage, raw registers and ins equal everywhere, tries and units equal
     * outside the changed bodies, raw outs equal except exactly the frozen rules with their exact values, and the
     * pinned raw registers, ins and tries of the added members.
     */
    fun findings(
        input: Map<String, RawEntry>,
        output: Map<String, RawEntry>,
        rules: List<OutsRule> = RULES,
        outputDexes: List<String> = OUTPUT_DEXES,
    ): List<String> {
        val found = ArrayList<String>()
        val byKey = rules.associateBy { it.key }
        check(byKey.size == rules.size) { "Duplicate rule" }

        // DEX coverage: every input DEX and every output DEX holds members, and no member lies elsewhere.
        val inputDexes = input.values.map { it.dex }.toSet()
        Release.DEXES.filter { it !in inputDexes }.forEach { found += "outs/dex-uncovered input $it" }
        (inputDexes - Release.DEXES.toSet()).sorted().forEach { found += "outs/dex-unknown input $it" }
        val writtenDexes = output.values.map { it.dex }.toSet()
        outputDexes.filter { it !in writtenDexes }.forEach { found += "outs/dex-uncovered output $it" }
        (writtenDexes - outputDexes.toSet()).sorted().forEach { found += "outs/dex-unknown output $it" }

        // Member coverage in both directions.
        input.keys.filter { it !in output }.sorted().forEach { found += "outs/missing $it" }
        output.keys.filter { it !in input && byKey[it]?.kind != "added" }.sorted().forEach { found += "outs/extra $it" }

        // Every rule is present with its exact values.
        rules.forEach { rule ->
            val before = input[rule.key]
            val after = output[rule.key]
            if (rule.input == null) {
                if (before != null) found += "outs/${rule.kind}-in-input ${rule.key}"
            } else if (before?.raw == null) {
                found += "outs/${rule.kind}-absent-input ${rule.key}"
            } else if (before.raw.outs != rule.input) {
                found += "outs/${rule.kind}-input ${rule.key} expected ${rule.input} actual ${before.raw.outs}"
            }
            if (after?.raw == null) {
                found += "outs/${rule.kind}-absent ${rule.key}"
            } else if (after.raw.outs != rule.output) {
                found += "outs/${rule.kind}-output ${rule.key} expected ${rule.output} actual ${after.raw.outs}"
            }
            // The raw header of an added member is pinned, since the input-to-output comparison below cannot see it.
            if (after?.raw != null) {
                val raw = after.raw
                rule.registers?.let { if (raw.registers != it) found += "raw/${rule.kind}-registers ${rule.key} expected $it actual ${raw.registers}" }
                rule.ins?.let { if (raw.ins != it) found += "raw/${rule.kind}-ins ${rule.key} expected $it actual ${raw.ins}" }
                rule.tries?.let { if (raw.tries != it) found += "raw/${rule.kind}-tries ${rule.key} expected $it actual ${raw.tries}" }
            }
            if (rule.sourceDex != null && before != null && after != null && (before.dex != rule.sourceDex || after.dex != RELOCATED_DEX)) {
                found += "outs/${rule.kind}-placement ${rule.key} expected ${rule.sourceDex}->$RELOCATED_DEX actual ${before.dex}->${after.dex}"
            }
        }

        input.keys.filter { it in output }.sorted().forEach { key ->
            val before = input.getValue(key)
            val after = output.getValue(key)
            val a = before.raw
            val b = after.raw
            if ((a == null) != (b == null)) {
                found += "outs/code-presence $key"
                return@forEach
            }
            if (a == null || b == null) return@forEach
            if (a.registers != b.registers) found += "raw/registers $key ${a.registers}->${b.registers}"
            if (a.ins != b.ins) found += "raw/ins $key ${a.ins}->${b.ins}"
            if (key !in BODY_CHANGED) {
                if (a.tries != b.tries) found += "raw/tries $key ${a.tries}->${b.tries}"
                if (a.units != b.units) found += "raw/units $key ${a.units}->${b.units}"
            }
            if (key !in byKey && a.outs != b.outs) {
                val placement = if (before.dex == after.dex) "unrelocated" else "relocated"
                found += "outs/unlisted-$placement $key ${before.dex}->${after.dex} ${a.outs}->${b.outs}"
            }
        }
        return found
    }
}
