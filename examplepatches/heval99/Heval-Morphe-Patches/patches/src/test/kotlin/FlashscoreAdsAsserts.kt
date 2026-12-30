import app.template.patches.flashscore.premium.subscriptionKeyField
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val SDK = "Lcom/google/android/libraries/ads/mobile/sdk/"
private val INTERSTITIAL_PREF_KEYS = listOf("ads_interstitial_display_date", "ads_interstitial_display_count")
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val TABS_HELPER = "morpheWithoutOddsTab"
private const val SET = "Ljava/util/Set;"
private const val AGE_VERIFIED_HELPER = "morpheHevalAgeVerified"
private const val HEVAL_SETTINGS = "Lapp/template/extension/hevalcontrols/HevalSettings;"

/** Disable ads: no ad SDK is left to load, and the app's own slots, interstitials and video ads get nothing. */
internal fun FlashscoreRun.assertAdSlotsEmpty() {
    // Disable ads. Since 26.11.4 the next-gen Ads SDK is R8-repackaged (ads_mobile_sdk.*), so
    // nothing is hooked by SDK name: ADS_ENABLED / ADS_AMAZON_ENABLED are checked with the
    // remote-config helpers below. The SDK's public classes must stay gone, or the old
    // SDK-level hooks would be needed again.
    assertTrue(
        byType[SDK + "MobileAds;"] == null && byType[SDK + "interstitial/InterstitialAd;"] == null,
        "the next-gen Ads SDK keeps its public class names again; restore the SDK-level hooks\n$diagnostics"
    )

    // The interstitial manager (ctor opens the display-counter prefs) has no ad unit id: its
    // only ()String getter returns "" at once.
    val interstitialManager = classes.singleOrNull { cls ->
        cls.methods.any {
            it.name == "<init>" && it.strings().containsAll(INTERSTITIAL_PREF_KEYS)
        }
    } ?: error("no single class opening $INTERSTITIAL_PREF_KEYS in its constructor\n$diagnostics")
    val unitId = interstitialManager.methods.single {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val unitIdInsns = unitId.instructions()
    val emptyId = (unitIdInsns.firstOrNull() as? ReferenceInstruction)?.reference as? StringReference
    assertTrue(
        unitIdInsns.firstOrNull()?.opcode == Opcode.CONST_STRING && emptyId?.string == "" &&
            unitIdInsns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (unitIdInsns[1] as OneRegisterInstruction).registerA == (unitIdInsns[0] as OneRegisterInstruction).registerA,
        "${interstitialManager.type}.${unitId.name}() does not return \"\" first\n$diagnostics"
    )

    // AdvertZone's load entry point hides the slot, runs the (I)V collapse helper and returns.
    val advertZone = classes.single { cls ->
        cls.methods.any {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasStringStartingWith("Unsupported ad provider: ")
        }
    }
    val zoneLoad = advertZone.methods.single {
        it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasStringStartingWith("Unsupported ad provider: ")
    }
    val collapse = advertZone.methods.single {
        it.returnType == "V" && it.params() == listOf("I") &&
            it.calls("Landroidx/constraintlayout/widget/ConstraintLayout;", "setMinHeight")
    }
    val zoneInsns = zoneLoad.instructions()
    val gone = zoneInsns.getOrNull(1)
    assertTrue(
        gone is NarrowLiteralInstruction && gone.narrowLiteral == 8,
        "AdvertZone.${zoneLoad.name}() does not load GONE (8); second instruction is ${gone?.opcode}\n$diagnostics"
    )
    val setVisibility = (zoneInsns.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        setVisibility?.name == "setVisibility",
        "AdvertZone.${zoneLoad.name}() does not call setVisibility first; got $setVisibility\n$diagnostics"
    )
    val collapseCall = (zoneInsns.getOrNull(3) as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        collapseCall?.definingClass == advertZone.type && collapseCall.name == collapse.name,
        "AdvertZone.${zoneLoad.name}() does not call ${collapse.name}(I); got $collapseCall\n$diagnostics"
    )
    assertTrue(
        zoneInsns.getOrNull(4)?.opcode == Opcode.RETURN_VOID,
        "AdvertZone.${zoneLoad.name}() does not return after collapsing; got ${zoneInsns.getOrNull(4)?.opcode}\n$diagnostics"
    )

    // Video ads: the media item's constructor nulls the VMAP response (p3) first.
    val videoMedia = classes.singleOrNull { cls ->
        cls.methods.any { it.name == "toString" && it.hasStringContaining(", vmapResponse=") }
    } ?: error("no single class with ', vmapResponse=' in toString\n$diagnostics")
    val videoInit = videoMedia.method(
        "<init>",
        listOf("Ljava/util/ArrayList;", "Lcom/zentity/ottplayer/MediaProvider\$DrmData;", "Ljava/lang/String;"),
    )
    val nullVmap = videoInit.instructions().firstOrNull()
    assertTrue(
        nullVmap is NarrowLiteralInstruction && nullVmap.opcode == Opcode.CONST_4 &&
            nullVmap.narrowLiteral == 0 &&
            (nullVmap as OneRegisterInstruction).registerA == videoInit.implementation!!.registerCount - 1,
        "${videoMedia.type}.<init> does not null vmapResponse (p3) first; first instruction is ${nullVmap?.opcode}\n$diagnostics"
    )
}

internal fun FlashscoreRun.assertAudienceNetworkNeverStarts() {
    // Disable ads, step 5: Meta Audience Network's provider onCreate()Z answers true at index 0 and
    // the stock body (getContext, the dynamic loader start, ...) follows unchanged.
    val metaProvider = klass("Lcom/facebook/ads/AudienceNetworkContentProvider;")
    val metaOnCreate = metaProvider.methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
    val metaInsns = metaOnCreate.instructions()
    val metaLocal = (metaInsns[0] as OneRegisterInstruction).registerA
    assertTrue(
        metaInsns[0].opcode == Opcode.CONST_4 && (metaInsns[0] as NarrowLiteralInstruction).narrowLiteral == 1 &&
            metaInsns[1].opcode == Opcode.RETURN && (metaInsns[1] as OneRegisterInstruction).registerA == metaLocal &&
            metaLocal < metaOnCreate.implementation!!.registerCount - metaOnCreate.parameterTypes.size - 1,
        "${metaProvider.type}.onCreate does not return true first (const/4 ${metaInsns[0].opcode}, v$metaLocal)\n$diagnostics"
    )
    val metaStock = original.getValue(metaProvider.type).methods.single {
        it.name == "onCreate" && it.parameterTypes.isEmpty()
    }.instructions()
    assertEquals(metaStock.map { it.shape() }, metaInsns.drop(2).map { it.shape() }, "Meta provider stock body changed")
    assertTrue(
        metaStock.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "initialize" },
        "the Meta provider's stock onCreate no longer starts the SDK; recheck the hook"
    )
}

internal fun FlashscoreRun.assertUpgradeRowHidden() {
    // Disable ads, step 6: the Settings screen's upgrade row. Its state goes through
    // morpheUpgradeOfferState right after the cast (same register), which turns SUBSCRIBE into
    // HIDDEN and passes everything else, so a real subscriber's MANAGE row stays.
    val offerState = classes.single { cls ->
        cls.methods.any { m -> m.name == "<clinit>" && m.strings().containsAll(listOf("HIDDEN", "SUBSCRIBE", "MANAGE")) }
    }
    val offerInit = offerState.methods.single { it.name == "<clinit>" }.instructions()
    val offerHidden = subscriptionKeyField(offerState.type, offerInit, "HIDDEN") ?: error("no HIDDEN field\n$diagnostics")
    val offerSubscribe = subscriptionKeyField(offerState.type, offerInit, "SUBSCRIBE") ?: error("no SUBSCRIBE field\n$diagnostics")
    assertTrue(offerHidden != offerSubscribe, "HIDDEN and SUBSCRIBE resolve to the same field")
    val offerRow = classes.single { cls -> cls.methods.any { it.name == "morpheUpgradeOfferState" } }
    val offerHelper = offerRow.methods.single { it.name == "morpheUpgradeOfferState" }
    val offerHelperInsns = offerHelper.instructions()
    assertEquals(
        listOf(Opcode.SGET_OBJECT, Opcode.IF_NE, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT),
        offerHelperInsns.map { it.opcode }, "upgrade row helper body",
    )
    assertEquals(offerSubscribe, (offerHelperInsns[0] as ReferenceInstruction).reference, "helper compares with SUBSCRIBE")
    assertEquals(offerHidden, (offerHelperInsns[2] as ReferenceInstruction).reference, "helper answers HIDDEN")
    assertTrue(offerHelperInsns.branchTarget(1) === offerHelperInsns[3], "other states must pass unchanged")
    assertEquals(
        listOf(1, 1, 1),
        listOf(
            (offerHelperInsns[1] as TwoRegisterInstruction).registerA,
            (offerHelperInsns[2] as OneRegisterInstruction).registerA,
            (offerHelperInsns[3] as OneRegisterInstruction).registerA,
        ),
        "the helper must work on its argument",
    )
    val offerEmit = offerRow.methods.single { m ->
        m.instructions().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "morpheUpgradeOfferState" }
    }
    val offerInsns = offerEmit.instructions()
    val offerCall = offerInsns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "morpheUpgradeOfferState"
    }
    val offerCast = offerInsns[offerCall - 1]
    val offerRegister = (offerCast as OneRegisterInstruction).registerA
    assertTrue(
        offerCast.opcode == Opcode.CHECK_CAST &&
            ((offerCast as ReferenceInstruction).reference as TypeReference).type == offerState.type &&
            offerInsns[offerCall].argumentRegisters() == listOf(offerRegister) &&
            offerInsns[offerCall + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            (offerInsns[offerCall + 1] as OneRegisterInstruction).registerA == offerRegister,
        "the upgrade row's state does not pass through the helper right after its cast\n$diagnostics",
    )
    val offerStock = original.getValue(offerRow.type).methods.single {
        it.name == offerEmit.name && it.params() == offerEmit.params() && it.returnType == offerEmit.returnType
    }.instructions()
    assertEquals(
        offerStock.map { it.opcode to (it as? OneRegisterInstruction)?.registerA },
        (offerInsns.take(offerCall) + offerInsns.drop(offerCall + 2)).map { it.opcode to (it as? OneRegisterInstruction)?.registerA },
        "the upgrade row renderer's stock body changed",
    )
}

internal fun FlashscoreRun.assertPremiumFlagForced() {
    // Enable Premium: the only (Z, Continuation)Object method that loads the HAS_ACTIVE_SUBSCRIPTION
    // key constant starts with `const/4 p1, 1`; its stock body is unchanged and the stock code already
    // keeps the flag in the continuation (iput-boolean p1) and reads it back on resume.
    val subscriptionEnum = classes.single { cls ->
        cls.methods.any { it.name == "<clinit>" && "HAS_ACTIVE_SUBSCRIPTION" in it.strings() }
    }
    val subscriptionKey = subscriptionKeyField(
        subscriptionEnum.type, subscriptionEnum.methods.single { it.name == "<clinit>" }.instructions(),
    ) ?: error("no static field for HAS_ACTIVE_SUBSCRIPTION\n$diagnostics")
    fun List<ClassDef>.subscriptionWriters() = flatMap { cls ->
        cls.methods.filter { m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 2 && m.parameterTypes[0].toString() == "Z" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference == subscriptionKey }
        }
    }
    val writer = classes.subscriptionWriters().single()
    val writerInsns = writer.instructions()
    // this, the Z flag and the continuation are the last three registers.
    val flagRegister = writer.implementation!!.registerCount - 2
    assertTrue(
        writerInsns[0].opcode == Opcode.CONST_4 && (writerInsns[0] as NarrowLiteralInstruction).narrowLiteral == 1 &&
            (writerInsns[0] as OneRegisterInstruction).registerA == flagRegister,
        "${writer.definingClass}.${writer.name} does not start with const/4 p1(v$flagRegister), 1: ${writerInsns[0].opcode}\n$diagnostics"
    )
    val writerStock = original.getValue(writer.definingClass).methods.single {
        it.name == writer.name && it.parameterTypes == writer.parameterTypes && it.returnType == writer.returnType
    }.instructions()
    assertEquals(writerStock.map { it.shape() }, writerInsns.drop(1).map { it.shape() }, "subscription writer stock body changed")
    assertTrue(
        writerStock.any { it.opcode == Opcode.IPUT_BOOLEAN && (it as OneRegisterInstruction).registerA == flagRegister } &&
            writerStock.any { it.opcode == Opcode.IGET_BOOLEAN },
        "the stock writer no longer saves and restores the flag through its continuation; recheck the hook"
    )
    assertEquals(1, original.values.toList().subscriptionWriters().size, "the stock APK has more than one subscription writer")
}

internal fun FlashscoreRun.assertBettingStripsEmpty() {
    // The sponsored and bonus strips are built with fresh empty lists.
    val sponsoredStrip = classes.singleOrNull { cls ->
        cls.methods.any { it.name == "toString" && it.hasStringStartingWith("SponsoredStripWidgetDTO(sponsoredItems=") }
    } ?: error("no single SponsoredStripWidgetDTO class\n$diagnostics")
    val sponsoredInits = sponsoredStrip.methods.filter {
        it.name == "<init>" && it.parameterTypes.isNotEmpty() && it.params().all { type -> type == ARRAY_LIST }
    }
    assertTrue(sponsoredInits.isNotEmpty(), "${sponsoredStrip.type} has no ArrayList-only constructor\n$diagnostics")
    assertStripHelper(sponsoredStrip)
    for (init in sponsoredInits) {
        val registers = init.implementation!!.registerCount
        assertTrue(
            init.startsWithStripHelper((registers - init.parameterTypes.size until registers).toList()),
            "${sponsoredStrip.type}.<init>(${init.params().joinToString()}) does not replace sponsoredItems first\n$diagnostics"
        )
    }
    // 26.9.2 has (bonuses), 26.10.2 (summaryBonuses, oddsBonuses): every list is replaced.
    val bonusStrip = classes.singleOrNull { cls ->
        cls.methods.any { m -> m.name == "toString" && m.strings().any { it.startsWith("BonusStripWidgetDTO(") } }
    } ?: error("no single BonusStripWidgetDTO class\n$diagnostics")
    val bonusInits = bonusStrip.methods.filter {
        it.name == "<init>" && it.parameterTypes.isNotEmpty() && it.params().all { type -> type == ARRAY_LIST }
    }
    assertTrue(bonusInits.isNotEmpty(), "${bonusStrip.type} has no ArrayList-only constructor\n$diagnostics")
    assertStripHelper(bonusStrip)
    for (init in bonusInits) {
        val registers = init.implementation!!.registerCount
        val params = init.parameterTypes.size
        assertTrue(
            init.startsWithStripHelper((registers - params until registers).toList()),
            "${bonusStrip.type}.<init>(${init.params().joinToString()}) does not replace every bonus list first\n$diagnostics"
        )
    }
}

internal fun FlashscoreRun.assertOddsTabDropped() {
    // League pages: the header model's constructor passes its tab set through the helper first.
    val headerModel = classes.singleOrNull { cls ->
        cls.methods.any {
            it.name == "toString" && it.hasStringStartingWith("LeagueDetailHeaderModel(tournamentId=") &&
                it.hasStringContaining(", detailTabs=")
        }
    } ?: error("no single LeagueDetailHeaderModel class\n$diagnostics")
    val headerInits = headerModel.methods.filter {
        it.name == "<init>" && it.implementation != null && it.params().count { type -> type == SET } == 1
    }
    assertTrue(headerInits.isNotEmpty(), "${headerModel.type} has no constructor with a tab Set\n$diagnostics")
    for (init in headerInits) {
        val insns = init.instructions()
        val sizes = init.params().map { if (it == "J" || it == "D") 2 else 1 }
        val setRegister = init.implementation!!.registerCount - sizes.sum() + sizes.take(init.params().indexOf(SET)).sum()
        val call = insns.firstOrNull() as? RegisterRangeInstruction
        val callRef = (call as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.startRegister == setRegister && call.registerCount == 1 &&
                callRef?.definingClass == headerModel.type && callRef.name == TABS_HELPER,
            "${headerModel.type}.<init> does not pass the tab set (v$setRegister) to $TABS_HELPER first; got $callRef\n$diagnostics"
        )
        val moveResult = insns.getOrNull(1)
        assertTrue(
            moveResult?.opcode == Opcode.MOVE_RESULT_OBJECT && (moveResult as OneRegisterInstruction).registerA == setRegister,
            "${headerModel.type}.<init> does not store the filtered tab set back in v$setRegister\n$diagnostics"
        )
    }
    // The helper drops the enum constant named ODDS (Enum.name() compared with "ODDS").
    val tabsHelper = headerModel.methods.single { it.name == TABS_HELPER }
    assertTrue(
        tabsHelper.params() == listOf(SET) && tabsHelper.returnType == SET && "ODDS" in tabsHelper.strings() &&
            tabsHelper.calls("Ljava/lang/Enum;", "name") && tabsHelper.calls("Ljava/lang/String;", "equals") &&
            tabsHelper.calls("Ljava/util/Set;", "add"),
        "$TABS_HELPER does not copy the tab set without ODDS\n$diagnostics"
    )
    // The ODDS tab gate: with hide_betting off the helper returns the stock set (const-string id,
    // isEnabled, move-result, if-nez -> the copy below, return-object p0).
    val tabsHelperInsns = tabsHelper.instructions()
    val tabsParam = tabsHelper.implementation!!.registerCount - 1
    val tabsGateCall = (tabsHelperInsns[1] as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        tabsHelperInsns[0].opcode == Opcode.CONST_STRING &&
            (tabsHelperInsns[0] as ReferenceInstruction).reference.let { (it as StringReference).string } == "flashscore.hide_betting" &&
            tabsHelperInsns[1].opcode == Opcode.INVOKE_STATIC_RANGE && tabsGateCall?.definingClass == HEVAL_SETTINGS &&
            tabsGateCall.name == "isEnabled" && tabsHelperInsns[2].opcode == Opcode.MOVE_RESULT &&
            tabsHelperInsns[3].opcode == Opcode.IF_NEZ &&
            tabsHelperInsns[4].opcode == Opcode.RETURN_OBJECT &&
            (tabsHelperInsns[4] as OneRegisterInstruction).registerA == tabsParam &&
            tabsHelperInsns.indexOfInstruction(tabsHelperInsns.branchTarget(3)) == 5,
        "$TABS_HELPER does not return the stock set while hide_betting is off\n$diagnostics"
    )
    // A null set is handed back unchanged: if-nez p0 -> return-object p0.
    assertTrue(
        tabsHelperInsns.getOrNull(5)?.opcode == Opcode.IF_NEZ &&
            (tabsHelperInsns[5] as OneRegisterInstruction).registerA == tabsParam &&
            tabsHelperInsns.getOrNull(6)?.opcode == Opcode.RETURN_OBJECT &&
            (tabsHelperInsns[6] as OneRegisterInstruction).registerA == tabsParam,
        "$TABS_HELPER does not return a null set unchanged\n$diagnostics"
    )
    // The league tab-id enum still has an ODDS constant for the helper to drop.
    val leagueTabEnum = classes.filter { cls ->
        cls.superclass == "Ljava/lang/Enum;" && cls.methods.any {
            it.name == "<clinit>" && it.strings().containsAll(listOf("SUMMARY", "ODDS", "STANDING", "FIXTURES", "RESULTS", "ODDS_PREVIEW"))
        }
    }
    assertTrue(
        leagueTabEnum.size == 1 && leagueTabEnum.single().enumConstantField("ODDS") != null,
        "no single league tab-id enum with an ODDS constant: ${leagueTabEnum.map { it.type }}\n$diagnostics"
    )
}

internal fun FlashscoreRun.assertSummaryOddsWidgetsOff() {
    // League summary: the params' constructor loads false right before every
    // isGamblingContentEnabled store (isAgeVerified up to 26.11.6), so the outright (Winner
    // Odds) widget is never created.
    val summaryParams = classes.singleOrNull { cls ->
        cls.methods.any {
            it.name == "toString" &&
                it.hasStringStartingWith("LeagueDetailSummaryScreenParams(tournamentId=") &&
                ", isGamblingContentEnabled=" in it.strings()
        }
    } ?: error("no single LeagueDetailSummaryScreenParams class\n$diagnostics")
    val summaryToString = summaryParams.methods.single { it.name == "toString" }.instructions()
    val ageLabel = summaryToString.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ", isGamblingContentEnabled="
    }
    val ageVerified = summaryToString.drop(ageLabel + 1).first { it.opcode == Opcode.IGET_BOOLEAN }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    val summaryInits = summaryParams.methods.filter { init ->
        init.name == "<init>" && init.instructions().any {
            it.opcode == Opcode.IPUT_BOOLEAN && (it as ReferenceInstruction).reference == ageVerified
        }
    }
    assertTrue(summaryInits.isNotEmpty(), "no ${summaryParams.type} constructor stores ${ageVerified.name}\n$diagnostics")
    for (init in summaryInits) {
        val insns = init.instructions()
        for ((index, store) in insns.withIndex()) {
            if (store.opcode != Opcode.IPUT_BOOLEAN || (store as ReferenceInstruction).reference != ageVerified) continue
            val register = (store as OneRegisterInstruction).registerA
            // invoke-static/range {vR}, helper; move-result vR; iput-boolean vR.
            val call = insns.getOrNull(index - 2)
            val callRef = (call as? ReferenceInstruction)?.reference as? MethodReference
            val result = insns.getOrNull(index - 1)
            assertTrue(
                call?.opcode == Opcode.INVOKE_STATIC_RANGE && (call as RegisterRangeInstruction).startRegister == register &&
                    call.registerCount == 1 && callRef?.definingClass == summaryParams.type &&
                    callRef.name == AGE_VERIFIED_HELPER &&
                    result?.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == register,
                "${summaryParams.type}.<init> does not pass v$register through $AGE_VERIFIED_HELPER right before storing " +
                    "isGamblingContentEnabled; the previous instructions are ${call?.opcode}, ${result?.opcode}\n$diagnostics"
            )
        }
    }
    // The helper answers its argument while hide_betting is off and false while it is on.
    val ageHelper = summaryParams.methods.single { it.name == AGE_VERIFIED_HELPER }
    val ageInsns = ageHelper.instructions()
    val ageGate = (ageInsns[0] as? ReferenceInstruction)?.reference as? StringReference
    assertTrue(
        ageHelper.params() == listOf("Z") && ageHelper.returnType == "Z" &&
            ageInsns[0].opcode == Opcode.CONST_STRING && ageGate?.string == "flashscore.hide_betting" &&
            ageInsns[3].opcode == Opcode.IF_EQZ &&
            ageInsns[4].opcode == Opcode.CONST_4 && (ageInsns[4] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            ageInsns[5].opcode == Opcode.RETURN && ageInsns[6].opcode == Opcode.RETURN &&
            (ageInsns[6] as OneRegisterInstruction).registerA == ageHelper.implementation!!.registerCount - 1,
        "$AGE_VERIFIED_HELPER is not the hide_betting (Z)Z value helper: ${ageInsns.map { it.opcode }}\n$diagnostics"
    )
}
