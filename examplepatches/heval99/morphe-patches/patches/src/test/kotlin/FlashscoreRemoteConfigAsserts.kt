import app.template.patches.shared.isGoto
import app.template.patches.shared.isReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val BETTING_HELPER = "morpheBettingGet"
private const val ADS_HELPER = "morpheAdsGet"
private const val TELEMETRY_HELPER = "morpheTelemetryGet"
private const val POLLS_HELPER = "morpheMatchPollsGet"
private const val NEWS_HELPER = "morpheNewsGet"
private const val TV_LISTINGS_HELPER = "morpheTvListingsGet"
private const val LOGOS_HELPER = "morpheTeamLogosGet"
private const val IN_APP_STRIP_HELPER = "morpheInAppStripGet"
// Enum constants R8 left without a static field of their own in 26.11.6: the resolver must say
// null for them, not hand back the next constant's field.
private val FIELDLESS_KEYS = listOf(
    "SELF_UPDATE_APP",
    "DETAIL_ODDS_COMPARISON_IMAGES_DISABLED",
    "DATA_URL_PLATFORM",
    "DATA_URL_PROJECT",
    "DATA_URL_SHARED",
    "DATA_URL_DATA_SERVICE",
    "DATA_URL_IMAGE",
    "AUDIO_COMMENT_HEADER_BUTTON_ENABLED",
)
// Hide betting content: the remote-config keys and the value the helper must answer with.
private val BETTING_KEYS = mapOf(
    "ODDS_ENABLE" to "FALSE",
    "DETAIL_ODDS_ENABLE" to "FALSE",
    "DETAIL_ODDS_COMPARISON_ENABLE" to "FALSE",
    "DETAIL_ODDS_AFFILIATE_ENABLE" to "FALSE",
    "DETAIL_ODDS_BETSLIP_ENABLE" to "FALSE",
    "DETAIL_ODDS_PREMATCH_BUTTON_ENABLE" to "FALSE",
    "DETAIL_ODDS_POSTMATCH_BUTTON_ENABLE" to "FALSE",
    "DETAIL_ODDS_LIVE_ENABLE" to "FALSE",
    "DETAIL_ODDS_LIVE_BET_BUTTON_ENABLE" to "FALSE",
    "DETAIL_ODDS_SUMMARY_REDIRECT_TO_ODDS" to "FALSE",
    "DETAIL_SUMMARY_GAMBLING_TEXT_ENABLED" to "FALSE",
    "DETAIL_BROADCASTING_BOOKMAKERS_DISABLE" to "TRUE",
    "DETAIL_ODDS_SUMMARY_IMAGES_DISABLED" to "TRUE",
    "BONUS_PROMO_GIFT_ICON_URL" to "EMPTY_STRING",
    "LEAGUE_DETAIL_HEADER_STRIP_SPORTS_ENABLED" to "EMPTY_LIST",
    "GAMBLE_RESPONSIBLY" to "EMPTY_STRING",
    "GAMBLE_RESPONSIBLY_BODY" to "EMPTY_STRING",
    "GAMBLE_RESPONSIBLY_TYPE" to "EMPTY_STRING",
    "GAMBLE_RESPONSIBLY_SUMMARY_PLACEMENT_TYPE" to "EMPTY_STRING",
    "GAMBLE_RESPONSIBLY_URL" to "EMPTY_STRING",
    "GAMBLE_RESPONSIBLY_TITLES" to "EMPTY_LIST",
)
// Disable ads: the app's own ads kill switches.
private val ADS_KEYS = mapOf(
    "ADS_ENABLED" to "FALSE",
    "ADS_AMAZON_ENABLED" to "FALSE",
)
// Disable telemetry: Clarity's remote-config switches (build-time, no gate).
private val TELEMETRY_KEYS = mapOf(
    "CLARITY_ENABLED" to "FALSE",
    "CLARITY_PROJECT_ID" to "EMPTY_STRING",
)
private val POLLS_KEYS = mapOf("MATCH_POLL_ENABLED" to "FALSE")
private val NEWS_KEYS = mapOf(
    "MATCH_LIST_FS_NEWS" to "FALSE",
    "FLASHSCORE_NEWS_ENABLED" to "FALSE",
    "NEWS_ENABLED" to "FALSE",
    // 2026-12-15: match reports, match previews and breaking news ("1"/"0" booleans in 26.12.1).
    "MATCH_REPORTS_ENABLED" to "FALSE",
    "MATCH_PREVIEWS_ENABLED" to "FALSE",
    "BREAKING_NEWS" to "FALSE",
)
// Hide TV listings (2026-12-15): the match-detail broadcasting switch.
private val TV_LISTINGS_KEYS = mapOf("DETAIL_BROADCASTING_ENABLE" to "FALSE")
// Hide team logos (2026-12-18): the participant-logo switch (resource default "1").
private val LOGOS_KEYS = mapOf("PARTICIPANT_LOGO_ENABLED" to "FALSE")
// Block marketing popups step 4 (2026-12-18): the in-app promo strip switch (build-time, no gate).
private val IN_APP_STRIP_KEYS = mapOf("INAPP_STRIP_ENABLED" to "FALSE")

/** The chain of override helpers behind the remote-config value's get(): one per patch, the last one asks the holder. */
private class ConfigHelpers(val configValue: ClassDef, val keyType: String, val helpers: List<Method>)

/** The override helper of [configValue] this instruction calls. */
private fun Instruction.helperCall(configValue: ClassDef): MethodReference? =
    methodRef()?.takeIf {
        opcode == Opcode.INVOKE_STATIC && it.definingClass == configValue.type && it.name.startsWith("morphe")
    }

/** Disable ads, Hide betting content and the other switches of the remote configuration: every forced key gets its value, everywhere. */
internal fun FlashscoreRun.assertRemoteConfig() {
    val chain = assertHelperChain()
    val forcedFields = assertForcedKeysResolve(chain.keyType)
    val (holderRead, holderGet) = assertHelperAnswers(chain)
    assertNoReadPastHelpers(chain, forcedFields, holderRead, holderGet)
}

private fun FlashscoreRun.assertHelperChain(): ConfigHelpers {
    // Disable ads + Hide betting content: the remote-config value's get() returns the result of
    // a chain of override helpers, one per patch (in patch order, which is not pinned): each
    // falls through to the next, the last one to the holder.
    val configValue = classes.singleOrNull { cls ->
        cls.methods.any { it.name == "<init>" && it.hasStringStartingWith("USER_PREFS_CONFIG_KEY-") }
    } ?: error("no single class with 'USER_PREFS_CONFIG_KEY-' in a constructor\n$diagnostics")
    val keyType = configValue.methods.single {
        it.name == "<init>" && it.hasStringStartingWith("USER_PREFS_CONFIG_KEY-")
    }.params()[1]
    val configGet = configValue.methods.single {
        it.returnType == "Ljava/lang/Object;" && it.parameterTypes.isEmpty() && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val helpers = mutableListOf<Method>()
    var nextHelper = configGet.instructions().firstOrNull()?.helperCall(configValue)
    while (nextHelper != null) {
        val name = nextHelper.name
        assertTrue(helpers.none { it.name == name }, "the config helper chain loops at $name\n$diagnostics")
        val helper = configValue.methods.single { it.name == name }
        helpers += helper
        nextHelper = helper.instructions().firstNotNullOfOrNull { it.helperCall(configValue) }
    }
    val expectedHelpers = setOf(
        ADS_HELPER, BETTING_HELPER, TELEMETRY_HELPER, POLLS_HELPER, NEWS_HELPER, TV_LISTINGS_HELPER, LOGOS_HELPER,
        IN_APP_STRIP_HELPER,
    )
    assertTrue(
        helpers.map { it.name }.toSet() == expectedHelpers,
        "${configValue.type}.${configGet.name}() helper chain is ${helpers.map { it.name }}, expected $expectedHelpers\n$diagnostics"
    )
    assertReturnsMethodCall(configGet, configValue.type, helpers.first().name, label = "${configValue.type}.${configGet.name}()", diagnostics)
    return ConfigHelpers(configValue, keyType, helpers)
}

/** The static field of every forced key. */
private fun FlashscoreRun.assertForcedKeysResolve(keyType: String): Map<String, FieldReference> {
    // The key resolver is exact: an enum constant R8 left without a static field of its own is
    // null, never the next constant's field (AUDIO_COMMENT_HEADER_BUTTON_ENABLED used to give
    // APPSFLYER_ENABLED).
    val keyEnum = klass(keyType)
    for (name in FIELDLESS_KEYS) {
        assertEquals(null, keyEnum.enumConstantField(name), "$name has no static field of its own, but resolves to one")
    }
    // Every forced key resolves to its own field: the one whose sput-object follows the
    // constructor call of exactly that name, and no two keys share a field.
    val forcedNames = BETTING_KEYS.keys + ADS_KEYS.keys + TELEMETRY_KEYS.keys + POLLS_KEYS.keys + NEWS_KEYS.keys +
        TV_LISTINGS_KEYS.keys + LOGOS_KEYS.keys + IN_APP_STRIP_KEYS.keys
    val forcedFields = forcedNames.associateWith { keyEnum.enumConstantField(it) ?: error("$keyType has no field for $it\n$diagnostics") }
    assertEquals(forcedNames.size, forcedFields.values.toSet().size, "two forced keys resolve to the same field")
    // The 2026-12-15 keys resolve to the fields dexindex shows in the 26.12.1 <clinit> (ml3).
    assertEquals(
        mapOf("MATCH_REPORTS_ENABLED" to "M", "MATCH_PREVIEWS_ENABLED" to "N", "BREAKING_NEWS" to "v0", "DETAIL_BROADCASTING_ENABLE" to "l"),
        listOf("MATCH_REPORTS_ENABLED", "MATCH_PREVIEWS_ENABLED", "BREAKING_NEWS", "DETAIL_BROADCASTING_ENABLE")
            .associateWith { forcedFields.getValue(it).name },
        "the 2026-12-15 remote-config keys resolve to other fields than in 26.12.1\n$diagnostics",
    )
    // The 2026-12-18 keys likewise (dexindex: ml3.t is read only in the factory ol3, ml3.l1 only in qu8).
    assertEquals(
        mapOf("PARTICIPANT_LOGO_ENABLED" to "t", "INAPP_STRIP_ENABLED" to "l1"),
        listOf("PARTICIPANT_LOGO_ENABLED", "INAPP_STRIP_ENABLED").associateWith { forcedFields.getValue(it).name },
        "the 2026-12-18 remote-config keys resolve to other fields than in 26.12.1\n$diagnostics",
    )
    return forcedFields
}

/** Returns how the last helper asks the holder: the field it reads and the method it calls. */
private fun FlashscoreRun.assertHelperAnswers(chain: ConfigHelpers): Pair<Reference, Reference> {
    val configValue = chain.configValue
    val helpers = chain.helpers
    val keyType = chain.keyType
    val keyEnum = klass(keyType)
    fun Instruction.helperCall() = helperCall(configValue)
    // Each helper compares the key against the resolved enum constants and answers with the
    // forced value (behind the Patch settings gate where the patch registers a feature).
    val gates = mapOf(
        BETTING_HELPER to ("flashscore.hide_betting" to BETTING_KEYS),
        POLLS_HELPER to ("flashscore.hide_match_polls" to POLLS_KEYS),
        NEWS_HELPER to ("flashscore.hide_news" to NEWS_KEYS),
        TV_LISTINGS_HELPER to ("flashscore.hide_tv_listings" to TV_LISTINGS_KEYS),
        LOGOS_HELPER to ("flashscore.hide_team_logos" to LOGOS_KEYS),
    )
    for ((helperName, keys) in listOf(
        BETTING_HELPER to BETTING_KEYS, ADS_HELPER to ADS_KEYS, TELEMETRY_HELPER to TELEMETRY_KEYS,
        POLLS_HELPER to POLLS_KEYS, NEWS_HELPER to NEWS_KEYS, TV_LISTINGS_HELPER to TV_LISTINGS_KEYS,
        LOGOS_HELPER to LOGOS_KEYS, IN_APP_STRIP_HELPER to IN_APP_STRIP_KEYS,
    )) {
        val helperInsns = helpers.single { it.name == helperName }.instructions()
        // The checks are sget-object/if-eq pairs after the key read; the stock path starts after them.
        var stockStart = 1
        while (helperInsns[stockStart].opcode == Opcode.SGET_OBJECT && helperInsns[stockStart + 1].opcode == Opcode.IF_EQ) stockStart += 2
        val wantedGate = gates[helperName]?.first
        for ((name, expected) in keys) {
            val field = keyEnum.enumConstantField(name)
                ?: error("$keyType has no $name constant\n$diagnostics")
            val load = helperInsns.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference == field
            }
            assertTrue(load >= 0, "$helperName never loads $name ($field)\n$diagnostics")
            assertTrue(
                helperInsns.getOrNull(load + 1)?.opcode == Opcode.IF_EQ,
                "$helperName does not compare the key with $name\n$diagnostics"
            )
            val answerIndex = helperInsns.indexOfInstruction(helperInsns.branchTarget(load + 1))
                ?: error("$helperName: the branch for $name goes nowhere\n$diagnostics")
            val (forced, gate) = helperInsns.forcedAnswer(answerIndex, stockStart)
            assertTrue(forced == expected, "$helperName answers $name with $forced, expected $expected\n$diagnostics")
            assertEquals(wantedGate, gate, "$helperName gates $name with $gate, expected $wantedGate\n$diagnostics")
        }
    }
    // Every helper but the last hands any other key to the next helper and returns its result.
    for ((helper, next) in helpers.zipWithNext()) {
        val insns = helper.instructions()
        val call = insns.indexOfFirst { it.helperCall()?.name == next.name }
        assertTrue(
            call > 0 && insns.getOrNull(call + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                insns.getOrNull(call + 2)?.opcode == Opcode.RETURN_OBJECT,
            "${helper.name} does not fall through to ${next.name}\n$diagnostics"
        )
    }
    // The last one reads the holder exactly like the original get() did.
    val originalGet = original.getValue(configValue.type).methods.single {
        it.returnType == "Ljava/lang/Object;" && it.parameterTypes.isEmpty() && it.implementation != null
    }.instructions()
    val holderRead = (originalGet.first() as ReferenceInstruction).reference
    val holderGet = (originalGet[1] as ReferenceInstruction).reference
    val lastInsns = helpers.last().instructions()
    val fallThrough = lastInsns.indexOfFirst { (it as? ReferenceInstruction)?.reference == holderRead }
    assertTrue(
        fallThrough > 0 && (lastInsns.getOrNull(fallThrough + 1) as? ReferenceInstruction)?.reference == holderGet &&
            lastInsns.getOrNull(fallThrough + 3)?.opcode == Opcode.RETURN_OBJECT,
        "${helpers.last().name} does not fall through to $holderRead + $holderGet\n$diagnostics"
    )
    return holderRead to holderGet
}

private fun FlashscoreRun.assertNoReadPastHelpers(chain: ConfigHelpers, forcedFields: Map<String, FieldReference>, holderRead: Reference, holderGet: Reference) {
    val configValue = chain.configValue
    val keyType = chain.keyType
    // No forced key is read past the helper. R8 inlines get() at some call sites as
    // "iget holder; invoke holder.get()" (26.10.2: config factory lambdas and change listeners),
    // which never reaches the helper. Every instance built for a forced key (a call returning
    // the value class with that key constant as its key argument, or the value class's own
    // constructor) is followed through its straight-line code: it must not be read through the
    // holder there, nor handed to a class that does such inlined reads (e.g. a listener).
    val forcedKeyFields = forcedFields.values.toSet()
    fun Instruction.isHolderRead() =
        opcode == Opcode.IGET_OBJECT && (this as ReferenceInstruction).reference == holderRead
    val inlinedReaders = classes.filter { it.type != configValue.type }.flatMap { cls ->
        cls.methods.filter { method ->
            val insns = method.instructions()
            insns.indices.any { i ->
                insns[i].isHolderRead() && (insns.getOrNull(i + 1) as? ReferenceInstruction)?.reference == holderGet
            }
        }
    }
    // Whole-method matching would be unsound here: one factory lambda (a packed switch) builds
    // many keys, forced ones included, and inlines reads for others. So each forced-key
    // instance is followed from where it is built instead.
    val inlinedReaderClasses = inlinedReaders.map { it.definingClass }.toSet()
    var forcedCreations = 0
    for (method in classes.filter { it.type != configValue.type }.flatMap { it.methods }) {
        val insns = method.instructions()
        for ((i, insn) in insns.withIndex()) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            val isConstructor = ref.definingClass == configValue.type && ref.name == "<init>"
            if (ref.returnType != configValue.type && !isConstructor) continue
            val keyIndex = ref.parameterTypes.indexOfFirst { it.toString() == keyType }
            if (keyIndex < 0) continue
            val keyRegister = insn.parameterRegisters(ref)[keyIndex]
            val keyLoad = insns.getOrNull(insns.lastWriteBefore(i, keyRegister))
            if (keyLoad?.opcode != Opcode.SGET_OBJECT || (keyLoad as ReferenceInstruction).reference !in forcedKeyFields) continue
            val (instance, start) = if (isConstructor) {
                insn.argumentRegisters().first() to i + 1
            } else {
                val result = insns.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: continue
                (result as OneRegisterInstruction).registerA to i + 2
            }
            forcedCreations++
            val key = ((keyLoad as ReferenceInstruction).reference as FieldReference).name
            val where = "${method.definingClass}.${method.name} (key field $key)"
            for (use in insns.drop(start)) {
                assertTrue(
                    !(use.isHolderRead() && (use as TwoRegisterInstruction).registerB == instance),
                    "$where reads a forced key's value holder directly\n$diagnostics"
                )
                val callee = (use as? ReferenceInstruction)?.reference as? MethodReference
                if (callee != null && instance in use.argumentRegisters()) {
                    assertTrue(
                        callee.definingClass == configValue.type || callee.definingClass !in inlinedReaderClasses,
                        "$where hands a forced key's value to ${callee.definingClass}, which reads value holders directly\n$diagnostics"
                    )
                }
                if ((use.opcode == Opcode.IPUT_OBJECT || use.opcode == Opcode.SPUT_OBJECT) &&
                    (use as OneRegisterInstruction).registerA == instance
                ) {
                    val field = (use as ReferenceInstruction).reference as FieldReference
                    assertTrue(
                        field.definingClass !in inlinedReaderClasses,
                        "$where stores a forced key's value in ${field.definingClass}, which reads value holders directly\n$diagnostics"
                    )
                }
                if (use.opcode.isReturn || use.opcode == Opcode.THROW || use.opcode.isGoto ||
                    (use.opcode.setsRegister() && (use as? OneRegisterInstruction)?.registerA == instance)
                ) break
            }
        }
    }
    // Guards against a vacuous check: the forced keys' instances must actually be found.
    assertTrue(forcedCreations > 0, "no value-class instance built for a forced key was found\n$diagnostics")
}
