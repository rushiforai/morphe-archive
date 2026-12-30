package app.template.patches.truecaller.misc.blocking

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val BLOCK_PATTERNS = "Lapp/template/extension/truecaller/BlockPatterns;"
internal const val BLOCK_PATTERNS_HELPER = "morpheBlockPatterns"

private const val STRING = "Ljava/lang/String;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val PHONE_NUMBER_UTIL = "Lcom/google/i18n/phonenumbers/PhoneNumberUtil;"
private const val FILTER_MATCH = "$BLOCKING_MODEL/FilterMatch;"

/** FilterMatch(id, action, source, type, label, sync state, count, wildcard type, category, timestamp, two flags). */
private val FILTER_MATCH_PARAMETERS = listOf(
    "J", "$BLOCKING_MODEL/FilterAction;", "$BLOCKING_MODEL/ActionSource;", "$BLOCKING_MODEL/FilterType;", STRING,
    "$BLOCKING_MODEL/SyncState;", "I", "$BLOCKING_MODEL/WildCardType;", "Ljava/lang/Integer;", "Ljava/lang/Long;", "Z", "Z",
)

/** The user's patterns (#259). They live in Patch settings only: Truecaller syncs its own block list to its server. */
internal val BLOCK_NUMBER_PATTERNS = HevalListFeature(
    id = "truecaller.block_patterns",
    name = "Block number patterns",
    description = "Blocks calls from numbers that match your patterns of 3 or more digits, like +1800555#### or 0140*, but never contacts.",
    category = TruecallerControlsCategory.CALL_SCREEN,
    keywords = "block blocklist wildcard prefix series spam",
    kind = HevalFeatureKind.WORDS,
)

// The engine's number series step gets a second look: when none of Truecaller's own series rules matched, the
// extension compares the caller with the user's patterns, and a match is answered as the same kind of FilterMatch the
// step builds for its own rules. The step runs after the exact rules (block list and allow list) and the contacts
// check, each of which ends the decision, so contacts and allowed numbers are never blocked. The match carries no rule
// id (-1) and no label, so the pattern itself reaches neither the call screen nor analytics. Truecaller's newer engine
// (featureBlockingModuleRevamp, off by default) does not use this step: with it on, the patterns do nothing. Messages
// only follow exact rules in Truecaller, so patterns block calls, not SMS.
@Suppress("unused")
val blockNumberPatternsPatch = truecallerControls.featurePatch(BLOCK_NUMBER_PATTERNS, default = true) {
    val series = NumberSeriesFingerprint.method
    val engine = mutableClassDefBy(series.definingClass)
    val label = "${series.definingClass}->${series.name}"

    // 1. The step is an instance method with one return, and the engine holds the app's one PhoneNumberUtil.
    if (AccessFlags.STATIC.isSet(series.accessFlags)) throw PatchException("$label is static, expected an instance method")
    val returns = series.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    val (returnIndex, returnMatches) = returns.singleOrNull() ?: throw PatchException("$label has ${returns.size} returns, expected one")
    val matches = (returnMatches as OneRegisterInstruction).registerA
    val phoneUtil = engine.fields.filter { it.type == PHONE_NUMBER_UTIL && !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()
        ?: throw PatchException("${engine.type} does not hold one PhoneNumberUtil")

    // 2. Everything the helper names exists: libphonenumber's two getters (called by name in the extension), the
    // FilterMatch constructor and the enum constants.
    val getters = classDefBy(PHONE_NUMBER_UTIL).methods
    for ((name, parameters) in listOf("getCountryCodeForRegion" to listOf(STRING), "getNddPrefixForRegion" to listOf(STRING, "Z"))) {
        if (getters.none { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
            throw PatchException("PhoneNumberUtil has no public $name(${parameters.joinToString("")})")
        }
    }
    if (classDefBy(FILTER_MATCH).methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == FILTER_MATCH_PARAMETERS }) {
        throw PatchException("FilterMatch has no constructor (${FILTER_MATCH_PARAMETERS.joinToString("")})")
    }
    fun constant(type: String, name: String): String {
        val owner = "$BLOCKING_MODEL/$type;"
        if (classDefBy(owner).fields.none { it.name == name && it.type == owner }) throw PatchException("$owner has no $name")
        return "$owner->$name:$owner"
    }

    // 3. The helper (engine, limit, number, other number, matches): matches. A match of Truecaller's own rules wins.
    if (engine.methods.any { it.name == BLOCK_PATTERNS_HELPER }) throw PatchException("${engine.type} already has $BLOCK_PATTERNS_HELPER")
    val helper = ImmutableMethod(
        engine.type,
        BLOCK_PATTERNS_HELPER,
        listOf(engine.type, "I", STRING, STRING, ARRAY_LIST).map { ImmutableMethodParameter(it, null, null) },
        ARRAY_LIST,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(19), // v0..v13, then p0..p4
    ).toMutable().apply {
        addInstructionsWithLabelsChecked(
            0,
            """
                invoke-virtual/range { p4 .. p4 }, $ARRAY_LIST->isEmpty()Z
                move-result v0
                if-eqz v0, :stock
                iget-object v0, p0, ${engine.type}->${phoneUtil.name}:$PHONE_NUMBER_UTIL
                move-object/from16 v1, p2
                move-object/from16 v2, p3
                invoke-static { v0, v1, v2 }, $BLOCK_PATTERNS->blocks(Ljava/lang/Object;$STRING$STRING)Z
                move-result v0
                if-eqz v0, :stock
                new-instance v0, $FILTER_MATCH
                const-wide/16 v1, -0x1
                sget-object v3, ${constant("FilterAction", "FILTER_BLACKLISTED")}
                sget-object v4, ${constant("ActionSource", "BLACKLISTED_WILDCARD")}
                sget-object v5, ${constant("FilterType", "PRIVATE")}
                const/4 v6, 0x0
                sget-object v7, ${constant("SyncState", "NONE_NEEDED")}
                const/4 v8, 0x0
                sget-object v9, ${constant("WildCardType", "CONTAIN")}
                const/4 v10, 0x0
                const/4 v11, 0x0
                const/4 v12, 0x0
                const/4 v13, 0x0
                invoke-direct/range { v0 .. v13 }, $FILTER_MATCH-><init>(${FILTER_MATCH_PARAMETERS.joinToString("")})V
                move-object/from16 v1, p4
                invoke-virtual { v1, v0 }, $ARRAY_LIST->add(Ljava/lang/Object;)Z
                :stock
                return-object p4
            """,
        )
    }

    engine.methods.add(helper)

    // 4. At the return, which the rule loop also jumps to: p4 held the rules, which are not read any more, so it
    // carries the matches and the call takes all five parameters as one range.
    series.addInstructionsAtControlFlowLabelChecked(
        returnIndex,
        """
            move-object/from16 p4, v$matches
            invoke-static/range { p0 .. p4 }, ${engine.type}->$BLOCK_PATTERNS_HELPER(${engine.type}I$STRING$STRING$ARRAY_LIST)$ARRAY_LIST
            move-result-object v$matches
        """,
    )
}
