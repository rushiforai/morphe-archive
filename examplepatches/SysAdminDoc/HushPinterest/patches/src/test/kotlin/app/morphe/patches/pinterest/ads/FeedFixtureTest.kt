/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.HOOK_TARGETS
import app.morphe.patches.pinterest.misc.extension.PatchLogCapture
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import app.morphe.patches.pinterest.misc.extension.isAppClass
import app.morphe.patches.pinterest.ui.PIN_CLOSEUP_BASE_MODULE
import app.morphe.patches.pinterest.ui.PIN_CLOSEUP_VIDEO_MODULE
import app.morphe.patches.pinterest.ui.UI_HOOKS
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.parameters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** The field set search's requests name, as the enum spells it, and More to explore's item filter. */
private const val ELSEWHERE_SEARCH_SET = "SEARCH_PIN_FEED"
private const val ELSEWHERE_RELATED_FILTER = "Lcom/pinterest/feature/pin/closeup/datasource/RelatedModulesModelFilter;"

/** #48: the pin's JSON name for its AI label, and the hook its getter hands the label to. */
private const val AI_LABEL_JSON = "digital_media_source_type_label"
private const val AI_LABEL_HOOK = "Lapp/hushpinterest/extension/pinterest/ads/AiPins;->label(Ljava/lang/String;)Ljava/lang/String;"

/**
 * Hide ads and Hide AI-labeled pins against the Pinterest builds the bundle declares: each list
 * holder text names exactly one class, all four holders and all four ad-only views are hooked,
 * and nothing is warned about. Reads the real dex, so a renamed class or a moved literal in a new
 * build fails here before it reaches a phone.
 */
@Category(FixtureTests::class)
class FeedFixtureTest {
    private val literals = listOf(", _items count:", "PagedResponse(bookmark=", "ModelListWithBookmark(models=", "PagedResponse(items=")
    private val interstitialStrings = setOf(INTERSTITIAL_KILLSWITCH, HOUSE_INTERSTITIAL, GMA_INTERSTITIAL)
    private val elsewhereSets = setOf(ELSEWHERE_SEARCH_SET, "RELATED_PIN_FIELDS")

    @Test
    fun `every list holder and ad-only view in each declared build is hooked without a warning`() {
        val builds = Fixtures.declaredBuilds()
        assertTrue("no declared build to read", builds.isNotEmpty())
        for (build in builds) {
            val (classes, holders) = read(build)
            for (literal in literals) {
                assertEquals("${build.name}: classes whose toString writes \"$literal\"", 1, holders[literal]?.size ?: 0)
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val warnings = PatchLogCapture.warnings {
                feedListHookPatch.execute(context)
                hideAdsPatch.execute(context)
                hideAiPinsPatch.execute(context)
                hideShoppingPatch.execute(context)
                filterFeedPatch.execute(context)
            }
            assertEquals("${build.name} warnings", emptyList<String>(), warnings)
            assertEquals(build.name, 4, feedListHoldersHooked)
            for (flag in listOf("hideAds", "feedAds", "adViews", "googleAds", "metaAds", "interstitialAds", "hideAiPins", "feedAiPins", "hideShopping", "feedShopping", "closeupShopping", "dealBoardTab",
                    "filterFeed", "feedVideoPins", "feedMutedWords", "feedSavedPins", "feedSavedSearch", "feedSavedRelated", "feedSeenPins", "feedHomeSuggestions",
                    "feedbackFlyout", "feedBlockedPeople", "boardsOpenOnSaves", "aiLabel", "aiLabelFirst", "blurAiPins", "blurFilteredPins")) assertFlag(context, flag)
            assertStorySource(build, context)
            // #6: Shop the look under a pin is a closeup module of its own, and Hide shopping folds it.
            val shopTheLook = classes.filter { it.isShopTheLookModule() }
            assertEquals("${build.name}: $SHOP_THE_LOOK_COMPONENT modules", 1, shopTheLook.size)
            val module = context.mutableClassDefBy(shopTheLook.single().type)
            for ((parameters, hook) in listOf(listOf("I") to "closeupShoppingVisibility", listOf("I", "I") to "closeupShoppingMeasureSpec")) {
                val name = if (parameters.size == 1) "setVisibility" else "onMeasure"
                val code = module.methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters }
                    .implementation!!.instructions.toList()
                val calls = code.take(parameters.size * 2).mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                assertEquals("${build.name}: ${module.type}->$name starts with the hook", List(parameters.size) { "$UI_HOOKS->$hook(I)I" }, calls)
            }
            // The pin's "See more like this?" getter hands every answer through the hook on its way out,
            // once per return. 14.46.0's getter answers FALSE early when the field is unset, so it has two.
            val flyout = context.asCurrent { feedbackFlyoutOrNull() }!!
            context.asCurrent { installFeedbackFlyout(flyout) }
            val stockAsks = flyout.getter.implementation!!.instructions.toList()
            val stockReturns = stockAsks.filter { it.opcode == Opcode.RETURN_OBJECT }.map { (it as OneRegisterInstruction).registerA }
            assertEquals("${build.name}: flyout getter returns", 2, stockReturns.size)
            val asks = context.mutable(flyout.getter).implementation!!.instructions.toList()
            val flyoutHooks = asks.indices.filter { (asks[it] as? ReferenceInstruction)?.reference?.toString() == FEEDBACK_FLYOUT_HOOK }
            assertEquals("${build.name}: one flyout hook per return", stockReturns.size, flyoutHooks.size)
            assertEquals("${build.name}: no return added", stockReturns.size, asks.count { it.opcode == Opcode.RETURN_OBJECT })
            for ((hook, returned) in flyoutHooks.zip(stockReturns)) {
                assertEquals(build.name, listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                    asks.subList(hook, hook + 3).map { it.opcode })
                assertEquals(build.name, returned, (asks[hook] as RegisterRangeInstruction).startRegister)
                assertEquals(build.name, returned, (asks[hook + 1] as OneRegisterInstruction).registerA)
                assertEquals(build.name, returned, (asks[hook + 2] as OneRegisterInstruction).registerA)
            }
            val pastHooks = flyoutHooks.flatMap { listOf(it + 1, it + 2) }
            for (branch in asks.filterIsInstance<BuilderOffsetInstruction>()) {
                assertTrue("${build.name}: a branch in the flyout getter skips a hook",
                    asks.indexOf(branch.target.location.instruction) !in pastHooks)
            }
            context.asCurrent { installFeedbackFlyout(flyout) }
            assertEquals("${build.name}: the flyout hooks go in once", flyoutHooks.size,
                context.mutable(flyout.getter).calls().count { "$it" == FEEDBACK_FLYOUT_HOOK })
            // #48: the pin's AI label getter hands Pinterest's text through the hook on its way out, once.
            val labelField = classes.flatMap { it.fields }.single { it.type == "Ljava/lang/String;" && it.isJson(AI_LABEL_JSON) }
            val labelGetter = classes.single { it.type == labelField.definingClass }.methods.single { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
                    method.returnType == "Ljava/lang/String;" && method.implementation?.instructions?.any {
                        val read = (it as? ReferenceInstruction)?.reference as? FieldReference
                        it.opcode == Opcode.IGET_OBJECT && read?.name == labelField.name && read.definingClass == labelField.definingClass
                    } == true
            }
            val stockLabel = labelGetter.implementation!!.instructions.toList()
            val label = context.mutable(labelGetter).implementation!!.instructions.toList()
            val labelHooks = label.indices.filter { (label[it] as? ReferenceInstruction)?.reference?.toString() == AI_LABEL_HOOK }
            assertEquals("${build.name}: AI label hooks", 1, labelHooks.size)
            assertEquals(build.name, listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                label.subList(labelHooks.single(), label.size).map { it.opcode })
            assertEquals("${build.name}: the getter reads its field as before", stockLabel.dropLast(1).map { it.opcode },
                label.take(labelHooks.single()).map { it.opcode })
            val returned = (stockLabel.last() as OneRegisterInstruction).registerA
            assertEquals(build.name, returned, (label.last() as OneRegisterInstruction).registerA)
            assertEquals(build.name, returned, (label[labelHooks.single() + 1] as OneRegisterInstruction).registerA)
            // Home's request and page each carry one hook, and Download pins asking for the first adds no second.
            val homeFields = context.asCurrent { homeFieldsOrNull() }!!
            context.asCurrent { installHomeFields(homeFields) }
            assertEquals(build.name, 1, context.mutable(homeFields.request).calls().count { it.name == "homeFields" })
            val homePage = context.asCurrent { homePageOrNull() }!!
            assertEquals(build.name, 1, context.mutable(homePage.callback).calls().count { it.name == "homePage" })
            // The callback is handed the page (h5m.invoke on 14.46.0), not a merged lambda reading one from a field.
            assertEquals("${build.name}: the page is the callback's own argument",
                homePage.callback.implementation!!.registerCount - 1, homePage.register)
            // #52: each pin cell's impression start hands the cell over first thing, once even when asked
            // again, and the stub reads the pin through that cell's own getter.
            val cells = context.asCurrent { seenCellsOrNull("Filter feed") }!!
            context.asCurrent { installSeenCells(cells) }
            assertTrue(build.name, cells.starts.isNotEmpty())
            assertEquals(build.name, cells.starts.map { it.definingClass }, cells.pins.map { it.definingClass })
            for (start in cells.starts) {
                val body = context.mutable(start).implementation!!.instructions.toList()
                assertEquals("${build.name}: ${start.definingClass} impression start", SEEN_PINS_HOOK,
                    (body[0] as ReferenceInstruction).reference.toString())
                assertEquals(build.name, 1, context.mutable(start).calls().count { it.name == "shown" })
            }
            val pinOf = context.mutableClassDefBy("$EXTENSION_PACKAGE/ads/SeenPins;").methods.single { it.name == "pinOf" }
            val reads = pinOf.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
            assertEquals(build.name, cells.pins.flatMap { listOf(it.definingClass, it.definingClass, it.toString()) }, reads)
            // Blur AI pins: the one whole pin cell (d2y on 14.46.0) hands its draw, touch and click to the
            // hooks first thing, and the stubs read its pin and draw it through its own methods.
            val blur = context.asCurrent { blurCells() }
            assertEquals("${build.name}: blurred pin cells", 1, blur.size)
            for ((method, hook) in blur.flatMap { listOf(it.draw to BLURRED_DRAW_HOOK, it.touch to BLURRED_TOUCH_HOOK, it.click to BLURRED_CLICK_HOOK) }) {
                val body = context.mutable(method).implementation!!.instructions.toList()
                assertEquals("${build.name}: ${method.definingClass}->${method.name}", hook, (body[0] as ReferenceInstruction).reference.toString())
                assertEquals(build.name, 1, context.mutable(method).calls().count { "$it" == hook })
            }
            context.asCurrent { installBlurCells(blur) }
            for (method in blur.flatMap { listOf(it.draw, it.touch, it.click) }) {
                assertEquals("${build.name}: the blur hooks go in once", 1, context.mutable(method).calls().count { it.definingClass == BLURRED_PINS })
            }
            val blurred = context.mutableClassDefBy(BLURRED_PINS).methods
            val pinReads = blurred.single { it.name == "pinOf" }.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
            assertEquals(build.name, blur.flatMap { listOf(it.pin.definingClass, it.pin.definingClass, it.pin.toString()) }, pinReads)
            val draws = blurred.single { it.name == "drawPin" }.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
            assertEquals(build.name, blur.flatMap { listOf(it.draw.definingClass, it.draw.definingClass, it.draw.toString()) }, draws)
            assertBlockedPeopleHooked(build, context)
            // #34: every read of search's and More to explore's field lists hands the list through the
            // hook right where it's kept, each search page goes through it first, and so does each item
            // More to explore's filter judges. Asking again adds no second hook.
            context.asCurrent { installSavedElsewhere(savedElsewhere(), "Filter feed") }
            val elsewhere = context.asCurrent { savedElsewhere() }
            assertTrue(build.name, elsewhere.search && elsewhere.related)
            for (read in elsewhere.searchFields + elsewhere.relatedFields) {
                val body = context.mutable(read.method).implementation!!.instructions.toList()
                assertEquals("${build.name}: ${read.method.definingClass}->${read.method.name} field list",
                    "$EXTENSION_PACKAGE/ads/SavedPins;->elsewhereFields(Ljava/lang/String;)Ljava/lang/String;",
                    (body[read.after] as ReferenceInstruction).reference.toString())
                assertEquals(build.name, read.register, (body[read.after + 1] as OneRegisterInstruction).registerA)
            }
            assertEquals(build.name, 3, elsewhere.searchFields.size)
            // 14.45.0 adds a third request, the related modules for an upsell.
            assertEquals(build.name, 3, elsewhere.relatedFields.size)
            assertEquals(build.name, 2, elsewhere.searchPages.size)
            for (page in elsewhere.searchPages) {
                val body = context.mutable(page).implementation!!.instructions.toList()
                assertEquals("${build.name}: search page ${page.name}", "$EXTENSION_PACKAGE/ads/SavedPins;->searchPage(Ljava/util/List;)Ljava/util/List;",
                    (body[0] as ReferenceInstruction).reference.toString())
                assertEquals(build.name, 1, context.mutable(page).calls().count { it.name == "searchPage" })
            }
            val judged = context.mutable(elsewhere.relatedFilter!!).implementation!!.instructions.toList()
            assertEquals("${build.name}: More to explore's filter", "$EXTENSION_PACKAGE/ads/SavedPins;->dropRelated(Ljava/lang/Object;)Z",
                (judged[0] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN), judged.subList(1, 4).map { it.opcode })
            assertEquals(build.name, 1, context.mutable(elsewhere.relatedFilter!!).calls().count { it.name == "dropRelated" })
            // Full coverage by target, not only by flag: both feed constructors, each holder and both methods of every view.
            assertEquals(build.name, "feedList=2/2;pagedResponse=1/1;modelList=1/1;sectionPage=1/1", recorded(context, "feedLists"))
            assertEquals(build.name, "TextAdView=2/2;LegacyPromotedCloseupActionButtonModule=2/2;" +
                "PromotedPinCloseupFloatingActionBarModule=2/2;BoardSponsoredCuratorView=2/2", recorded(context, "adViews"))
            val start = classes.flatMap { it.methods }.single { method -> !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == GOOGLE_MOBILE_ADS } == true }
            val guarded = context.mutableClassDefBy(start.definingClass).methods.single { it.name == start.name && it.parameterTypes.isEmpty() }
                .implementation!!.instructions.toList()
            assertEquals("${build.name}: Google ad SDK start", "$EXTENSION_PACKAGE/ads/Ads;->skipGoogleAds()Z",
                (guarded[0] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), guarded.subList(1, 4).map { it.opcode })
            // Meta's ad SDK waits on one consent check, asked with a vendor enum; it answers no for Meta first.
            val vendors = classes.filter { owner -> owner.fields.any { it.name == META_AUDIENCE_NETWORK && it.type == owner.type } }.map { it.type }.toSet()
            val consent = classes.flatMap { it.methods }.single { method -> !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                method.parameterTypes.size == 1 && method.parameterTypes.single().toString() in vendors }
            val asked = context.mutableClassDefBy(consent.definingClass).methods.single { it.name == consent.name && it.parameterTypes == consent.parameterTypes }
                .implementation!!.instructions.toList()
            assertEquals("${build.name}: Meta ad SDK consent", "$EXTENSION_PACKAGE/ads/Ads;->skipMetaConsent(Ljava/lang/Object;)Z",
                (asked[0] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN), asked.subList(1, 5).map { it.opcode })
            // The pin-open interstitial asks two questions in one class: the killswitch read answers
            // true and the house-or-Google experiment check answers false, each before Pinterest's code.
            // 14.46.0's check (w6o.b, rjo.d on 14.47.0) names only the house experiment and says yes to Google's kinds.
            fun strings(method: Method) = method.implementation?.instructions
                ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }?.toSet() ?: emptySet()
            val killswitch = classes.flatMap { it.methods }.single { method -> !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" && method.parameterTypes.isEmpty() && INTERSTITIAL_KILLSWITCH in strings(method) }
            val experiment = classes.flatMap { it.methods }.single { method -> !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" && method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "Z" &&
                HOUSE_INTERSTITIAL in strings(method) }
            assertEquals("${build.name}: interstitial checks share a class", killswitch.definingClass, experiment.definingClass)
            for ((method, hook, answer) in listOf(Triple(killswitch, "killInterstitials", 1), Triple(experiment, "skipInterstitials", 0))) {
                val answered = context.mutableClassDefBy(method.definingClass).methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes }
                    .implementation!!.instructions.toList()
                assertEquals("${build.name}: $hook", "$EXTENSION_PACKAGE/ads/Ads;->$hook()Z", (answered[0] as ReferenceInstruction).reference.toString())
                assertEquals("${build.name}: $hook", listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN),
                    answered.subList(1, 5).map { it.opcode })
                assertEquals("${build.name}: $hook answer", answer, (answered[3] as NarrowLiteralInstruction).narrowLiteral)
            }
            assertInterstitialGate(build, killswitch, experiment)

            // The newer lists' page holds each screen's own objects, so its list goes through the filter that unwraps them.
            for ((text, holder) in holders.flatMap { (text, types) -> types.map { text to it } }) {
                val name = if (text == "PagedResponse(items=") "filterPage" else "filter"
                val filter = "$EXTENSION_PACKAGE/ads/FeedFilter;->$name(Ljava/util/List;)Ljava/util/List;"
                val constructors = context.mutableClassDefBy(holder).methods.filter { method ->
                    method.name == "<init>" && method.parameterTypes.count { it.toString() == "Ljava/util/List;" } == 1
                }
                assertTrue("${build.name}: $holder has no list constructor", constructors.isNotEmpty())
                for (constructor in constructors) {
                    val first = constructor.implementation!!.instructions.first()
                    assertEquals("${build.name}: $holder ${constructor.parameterTypes}", filter,
                        (first as? ReferenceInstruction)?.reference?.toString())
                }
            }
            for (view in AD_ONLY_VIEWS) {
                val methods = context.mutableClassDefBy(view).methods
                for ((name, helper) in listOf("setVisibility" to "adViewVisibility", "onMeasure" to "adViewMeasureSpec")) {
                    val method = methods.singleOrNull { it.name == name && it.returnType == "V" }
                    assertTrue("${build.name}: $view has no $name of its own", method != null)
                    assertTrue("${build.name}: $view.$name doesn't call $helper", method!!.implementation!!.instructions.any {
                        (it as? ReferenceInstruction)?.reference?.toString() == "$EXTENSION_PACKAGE/ads/Ads;->$helper(I)I"
                    })
                }
            }
        }
    }

    // #65: without the Blocked accounts list the switch can't learn who you've blocked, so it stays out
    // with a warning and none of its hooks go in, the block result's included.
    @Test
    fun `a build without the Blocked accounts list leaves the blocked people switch out and hooks nothing for it`() {
        for (build in Fixtures.declaredBuilds()) {
            val (classes, _) = read(build)
            val lists = classes.filter { it.isBlockedList() }
            assertEquals("${build.name}: interfaces naming $BLOCKED_LIST_PATH", 1, lists.size)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != lists.single().type })
            val warnings = PatchLogCapture.warnings {
                feedListHookPatch.execute(context)
                filterFeedPatch.execute(context)
            }
            assertEquals(build.name, listOf("Filter feed: the Blocked accounts list's request wasn't found, so pins from people you've blocked stay"),
                warnings.filter { "blocked" in it })
            assertFlag(context, "feedBlockedPeople", 0)
            assertFlag(context, "feedMutedWords")
            for (owner in classes.filter { it.type != lists.single().type }) {
                for (method in context.mutableClassDefBy(owner.type).methods) {
                    assertTrue("${build.name}: $method calls the extension's BlockedPeople",
                        method.calls().none { it.definingClass == "$EXTENSION_PACKAGE/ads/BlockedPeople;" })
                }
            }
        }
    }

    // Without the board's tab select nothing can keep a board on All saves, so that switch stays out
    // with a warning and the rest of Filter feed goes in.
    @Test
    fun `a build without the board's tab select leaves Open boards on All saves out and the rest in`() {
        for (build in Fixtures.declaredBuilds()) {
            val (classes, _) = read(build)
            val select = PatchContexts.of(classes).asCurrent { savesFirstOrNull() }!!.select
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != select.definingClass })
            val warnings = PatchLogCapture.warnings {
                feedListHookPatch.execute(context)
                filterFeedPatch.execute(context)
            }
            val left = warnings.filter { "All saves" in it }
            assertEquals("${build.name}: $warnings", 1, left.size)
            assertTrue(left.single(), "the board's tab select" in left.single())
            assertFlag(context, "boardsOpenOnSaves", 0)
            assertFlag(context, "feedMutedWords")
            assertFlag(context, "filterFeed")
        }
    }

    /**
     * #48: the AI label comes with the pin. The pin field list every pin list shares asks for the
     * label's text right where it answers, on the switch's yes, so a pin opened from any list
     * already has it. The image module makes its view right in front of its label read, when it has
     * none yet and the module shows for the pin, so the label goes in on the pin's first bind
     * instead of waiting for the next one. The video module, which hands the pin on before it reads
     * the label, stays as it was.
     */
    @Test
    fun `the AI label comes with the pin and binds on its first bind in each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val (classes, _) = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val getter = context.asCurrent { aiLabelGetter() }
            val fields = context.asCurrent { aiLabelFields() }
            val module = context.asCurrent { aiLabelModule(getter) }
            val ancestors = generateSequence(context.classDefBy(module.method.definingClass).superclass) {
                context.classDefByOrNull(it)?.superclass
            }.take(16).toList()
            assertTrue("${build.name}: the image module builds on $PIN_CLOSEUP_BASE_MODULE ($ancestors)",
                PIN_CLOSEUP_BASE_MODULE in ancestors)
            assertTrue("${build.name}: the view field is the module's own", module.view.startsWith("${module.method.definingClass}->"))
            val stockList = fields.method.implementation!!.instructions.toList()
            val stockModule = module.method.implementation!!.instructions.toList()
            fun signature(code: List<Instruction>) = code.map { "${it.opcode} ${(it as? ReferenceInstruction)?.reference}" }
            fun videoBind() = context.mutableClassDefBy(PIN_CLOSEUP_VIDEO_MODULE).methods
                .single { it.name == "updatePin" && it.parameters() == listOf(getter.definingClass) }.implementation!!.instructions.toList()
            val stockVideo = signature(videoBind())
            assertTrue("${build.name}: the video module reads the label after handing the pin on",
                stockVideo.indexOfFirst { it.endsWith("$getter") } > stockVideo.indexOfFirst { it.startsWith("${Opcode.INVOKE_SUPER} ") })

            context.asCurrent { installAiLabelFirst(getter) }

            // The list: the hook in front of its one return, the label's field added to the list it was
            // handed on yes, and every way that went to the return going through the hook.
            val list = context.mutable(fields.method).implementation!!.instructions.toList()
            val at = fields.returnAt
            assertEquals(build.name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_STRING,
                Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), list.subList(at, at + 6).map { it.opcode })
            assertEquals(build.name, AI_LABEL_FIRST_HOOK, "${(list[at] as ReferenceInstruction).reference}")
            assertEquals(build.name, AI_LABEL_FIELD, ((list[at + 3] as ReferenceInstruction).reference as StringReference).string)
            assertEquals(build.name, fields.add, "${(list[at + 4] as ReferenceInstruction).reference}")
            val scratch = (list[at + 1] as OneRegisterInstruction).registerA
            val add = list[at + 4] as FiveRegisterInstruction
            assertEquals(build.name, listOf(fields.list, scratch), listOf(add.registerC, add.registerD))
            assertEquals(build.name, scratch, (list[at + 3] as OneRegisterInstruction).registerA)
            assertTrue(build.name, list[at + 5] === (list[at + 2] as BuilderOffsetInstruction).target.location.instruction)
            assertEquals("${build.name}: the list is built as before", signature(stockList.take(at)), signature(list.take(at)))
            val listBranches = list.filterIsInstance<BuilderOffsetInstruction>().filter { it !== list[at + 2] }
            assertTrue("${build.name}: a way to the list's return skips the hook", listBranches.none { it.target.location.instruction === list[at + 5] })
            assertTrue("${build.name}: the early return goes through the hook", listBranches.any { it.target.location.instruction === list[at] })

            // The image module: on yes with no view yet, it keeps the pin, asks whether it shows for the
            // pin and makes its view, all on the base module, then reads the label as before.
            val bound = context.mutable(module.method).implementation!!.instructions.toList()
            val label = module.labelAt
            val self = module.method.implementation!!.registerCount - 2
            assertEquals(build.name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_NEZ,
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL),
                bound.subList(label, label + 11).map { it.opcode })
            assertEquals(build.name, listOf(AI_LABEL_FIRST_HOOK, module.view, "$PIN_CLOSEUP_BASE_MODULE->setPin(${getter.definingClass})V",
                "$PIN_CLOSEUP_BASE_MODULE->shouldShowForPin()Z", "$PIN_CLOSEUP_BASE_MODULE->createViewIfNecessary()V", "$getter"),
                listOf(0, 3, 5, 6, 9, 10).map { "${(bound[label + it] as ReferenceInstruction).reference}" })
            assertEquals(build.name, listOf(listOf(self, self + 1), listOf(self), listOf(self)),
                listOf(5, 6, 9).map { (bound[label + it] as FiveRegisterInstruction).let { call -> listOf(call.registerC, call.registerD).take(call.registerCount) } })
            assertEquals(build.name, module.scratch, (bound[label + 1] as OneRegisterInstruction).registerA)
            assertTrue(build.name, module.scratch != self && module.scratch != self + 1)
            for (branch in listOf(2, 4, 8)) {
                assertTrue("${build.name}: a no at ${label + branch} skips the label read",
                    bound[label + 10] === (bound[label + branch] as BuilderOffsetInstruction).target.location.instruction)
            }
            assertEquals("${build.name}: the module reads the label as before", signature(stockModule), signature(bound.take(label) + bound.drop(label + 10)))
            val moduleBranches = bound.filterIsInstance<BuilderOffsetInstruction>().filter { it !in listOf(bound[label + 2], bound[label + 4], bound[label + 8]) }
            assertTrue("${build.name}: a way to the label read skips the hook", moduleBranches.none { it.target.location.instruction === bound[label + 10] })
            assertTrue("${build.name}: the content description's ways out go through the hook", moduleBranches.any { it.target.location.instruction === bound[label] })
            assertEquals("${build.name}: the video module", stockVideo, signature(videoBind()))
        }
    }

    // #30: the board-tab Home's "More ideas for your board" row is a story of one of these types, which
    // the app's own story binder compares. Hide Home suggestions names them, so a build that renames
    // them would show the row again.
    @Test
    fun `each declared build still compares the board ideas upsell story types`() {
        val types = listOf("boards_more_ideas_feed_upsell_list_items", "boards_more_ideas_feed_upsell_list_cards")
        fun strings(method: Method) = method.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
        for (build in Fixtures.declaredBuilds()) {
            val comparing = FixtureDex.methodsWhere(build, { true }) { method -> strings(method).any { it in types } }
            for (type in types) {
                assertTrue("${build.name}: some method compares $type", comparing.any { type in strings(it) })
            }
        }
    }

    // #48: Hide ads takes a module of nothing but ads by its story type alone, so every such type a
    // declared build names (Search's rows, the ones under a pin and the closeup's) has to be one the
    // extension lists. Pinterest names them <placement>_..._ads_module, _ads_only_module or _ad_only_module.
    @Test
    fun `every ad-only module story type in each declared build is one Hide ads takes`() {
        val adModule = Regex("^(search|related_pins|closeup)_[a-z0-9_]*_ads?(_only)?_module(_[a-z0-9]+)?$")
        val taken = ExtensionDex.classDef("$EXTENSION_PACKAGE/ads/Ads;").methods.single { it.name == "<clinit>" }
            .implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
            .orEmpty().toSet()
        for (build in Fixtures.declaredBuilds()) {
            val named = sortedSetOf<String>()
            FixtureDex.forEach(build) { dex -> dex.stringSection.filterTo(named) { adModule.matches(it) } }
            // 14.46.0's Search adapter compares this one, so its absence means a broken read, not a clean build.
            assertTrue("${build.name}: names Search's ad rows", "search_3p_ad_only_module" in named)
            assertEquals("${build.name}: ad-only module types Hide ads misses", emptyList<String>(), named.filter { it !in taken })
        }
    }

    // The hooks above can all land while a retyped pin field quietly stops every filter that reads it.
    @Test
    fun `the pin model in each declared build keeps the JSON names and types the feed filters read`() {
        for (build in Fixtures.declaredBuilds()) {
            val models = mutableMapOf<String, Map<String, String>>()
            FixtureDex.forEach(build) { dex ->
                for (classDef in dex.classes) {
                    // Every class with JSON names: 14.46.0 moved the models out of com/pinterest/api/model.
                    serializedFields(classDef).takeIf { it.isNotEmpty() }?.let { models[classDef.type] = it }
                }
            }
            assertEquals("${build.name}: pin model", emptyList<String>(), pinSchemaProblems(models))
        }
    }

    /**
     * What makes a yes from the killswitch safe: the gate that opens a tapped pin (the one reader
     * handed the pin's open call as a `Function0`) reads it before it asks the experiments, a yes
     * branches past that question, and a KILL_SWITCH result opens the pin with no ad. Up to 14.46.0
     * the gate is static (`nem.M0` there) and holds the KILL_SWITCH path itself. 14.47.0 moves its
     * body into the killswitch's own class (`rjo.h`, behind the static `xbl.x0`) and builds the
     * result in a sibling (`rjo.a`, which the side-swipe preparer `pno` calls too) that answers a
     * yes with the KILL_SWITCH result before it asks anything. The killswitch's other readers are
     * the launch prefetch and the prefetch stop in its own class, plus, from 14.46.0, a delayed
     * start-up step in a merged coroutine (`vp.invokeSuspend` on 14.47.0) that starts the class's
     * own prefetch coroutine (`mjo`) for the PROD kind without asking the experiments; a yes has to
     * skip that start. A reader beyond those is a trigger nobody has traced, and a gate missing its
     * open call would leave a tapped pin doing nothing.
     */
    private fun assertInterstitialGate(build: File, killswitch: Method, experiment: Method) {
        fun call(instruction: Instruction) = ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
        fun signature(method: Method) = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        val read = "${killswitch.definingClass}->${killswitch.name}()Z"
        val ask = signature(experiment)
        // By its parts rather than its text, since this reads every call in the APK.
        val readers = FixtureDex.methodsWhere(build, { true }) { method ->
            method.implementation?.instructions?.any {
                val called = (it as? ReferenceInstruction)?.reference as? MethodReference
                called != null && called.name == killswitch.name && called.definingClass == killswitch.definingClass &&
                    called.returnType == "Z" && called.parameterTypes.isEmpty()
            } == true
        }
        val gates = readers.filter { method -> method.parameterTypes.any { it.toString() == "Lkotlin/jvm/functions/Function0;" } }
        assertEquals("${build.name}: one gate handed the pin's open call reads the killswitch", 1, gates.size)
        val gate = gates.single()
        val body = gate.implementation!!.instructions.toList()
        val own = readers.filter { it.definingClass == killswitch.definingClass }
        val builders = own.filter { builder -> builder !== gate && body.any { call(it) == signature(builder) } }
        val prefetches = own.filter { reader -> reader !== gate && builders.none { it === reader } }
        assertEquals("${build.name}: the killswitch's readers in its class", setOf("()V", "(Ljava/util/List;Ljava/lang/Boolean;)V"),
            prefetches.map { "(${it.parameterTypes.joinToString("")})${it.returnType}" }.toSet())
        assertEquals("${build.name}: the killswitch's readers in its class", 2, prefetches.size)
        for (prefetch in readers.filter { it.definingClass != killswitch.definingClass && it !== gate }) {
            assertYesSkipsPrefetch(build, prefetch, read, killswitch.definingClass)
        }
        val firstRead = body.indexOfFirst { call(it) == read }
        val firstAsk = body.indexOfFirst { call(it) == ask }
        assertTrue("${build.name}: the gate reads the killswitch ($firstRead) before it asks ($firstAsk)", firstRead in 0 until firstAsk)
        val answer = (body[firstRead + 1] as OneRegisterInstruction).registerA
        val yes = body.subList(firstRead + 2, firstRead + 6).single {
            it.opcode == Opcode.IF_NEZ && (it as OneRegisterInstruction).registerA == answer
        } as OffsetInstruction
        val addresses = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
        val target = addresses.indexOf(addresses[body.indexOf(yes)] + yes.codeOffset)
        assertTrue("${build.name}: a yes from the killswitch skips the experiment check", target > firstAsk)
        for (builder in builders) {
            assertTrue("${build.name}: a yes from the killswitch still builds the result (${builder.name})",
                body.indices.any { it >= target && call(body[it]) == signature(builder) })
            assertYesBuildsKillSwitch(build, builder, read, ask)
        }
        assertTrue("${build.name}: the gate has its KILL_SWITCH path", builders.isNotEmpty() || body.any {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "KILL_SWITCH" && it.opcode == Opcode.SGET_OBJECT
        })
        assertTrue("${build.name}: the gate opens the pin itself", body.any { call(it) == "Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;" })
    }

    /**
     * A result builder the gate calls (14.47.0's `rjo.a`): it reads the killswitch before any
     * experiment question, and a yes falls straight through to a KILL_SWITCH result it returns
     * without asking anything, so no ad gets prepared or shown.
     */
    private fun assertYesBuildsKillSwitch(build: File, builder: Method, read: String, ask: String) {
        val where = "${build.name}: ${builder.definingClass}->${builder.name}"
        val body = builder.implementation!!.instructions.toList()
        fun call(index: Int) = ((body[index] as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
        val firstRead = body.indices.first { call(it) == read }
        val firstAsk = body.indices.firstOrNull { call(it) == ask }
        assertTrue("$where reads the killswitch ($firstRead) before it asks ($firstAsk)", firstAsk == null || firstRead < firstAsk)
        val answer = (body[firstRead + 1] as OneRegisterInstruction).registerA
        val no = body.subList(firstRead + 2, firstRead + 6).single {
            it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == answer
        }
        val returns = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
        val from = body.indexOf(no) + 1
        val returned = (from until body.size).first { body[it].opcode in returns }
        val yes = body.subList(from, returned)
        assertEquals("$where: a yes returns the result", Opcode.RETURN_OBJECT, body[returned].opcode)
        assertTrue("$where: a yes branches nowhere before it returns", yes.none { it is OffsetInstruction })
        assertTrue("$where: a yes returns the KILL_SWITCH result", yes.any {
            it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as? FieldReference)?.name == "KILL_SWITCH"
        })
    }

    /**
     * A killswitch reader outside the gate and the killswitch's own class: after each read, a yes
     * branches past the next start of one of [owner]'s own coroutines (a constructor taking [owner]
     * first), so the hooked killswitch stops that prefetch as well.
     */
    private fun assertYesSkipsPrefetch(build: File, reader: Method, read: String, owner: String) {
        val where = "${build.name}: ${reader.definingClass}->${reader.name}"
        val body = reader.implementation!!.instructions.toList()
        fun called(index: Int) = (body[index] as? ReferenceInstruction)?.reference as? MethodReference
        val starts = body.indices.filter { index ->
            called(index)?.let { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == owner } == true
        }
        val reads = body.indices.filter { called(it)?.toString() == read }
        assertTrue("$where reads the killswitch", reads.isNotEmpty())
        val addresses = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
        for (at in reads) {
            val start = starts.firstOrNull { it > at }
            assertTrue("$where starts a prefetch of $owner after its killswitch read", start != null)
            val answer = (body[at + 1] as OneRegisterInstruction).registerA
            val yes = body.subList(at + 2, at + 6).single {
                it.opcode == Opcode.IF_NEZ && (it as OneRegisterInstruction).registerA == answer
            } as OffsetInstruction
            val target = addresses.indexOf(addresses[body.indexOf(yes)] + yes.codeOffset)
            assertTrue("$where: a yes from the killswitch skips the prefetch start ($start, lands at $target)", target > start!!)
        }
    }

    /** The holder classes by literal, and those classes with the ad-only views and every app class above them. */
    private fun read(build: File): Pair<List<ClassDef>, Map<String, List<String>>> {
        val wanted = mutableMapOf<String, ClassDef>()
        val holders = mutableMapOf<String, MutableList<String>>()
        // Pinterest's consent vendor enums, and the classes with a one-argument boolean check by parameter type.
        val vendors = mutableSetOf<String>()
        val askers = mutableMapOf<String, MutableSet<String>>()
        // The pin model, as the outer class of whatever reads its "See more like this?" JSON name.
        val models = mutableSetOf<String>()
        // Home's request classes, and every class handing a page to some class, by the classes it hands to.
        val homeRequests = mutableSetOf<String>()
        val pageHanders = mutableMapOf<ClassDef, Set<String>>()
        val blockRequests = mutableSetOf<String>()
        val blockedLists = mutableSetOf<String>()
        val stories = mutableSetOf<String>()
        FixtureDex.forEach(build) { dex ->
            for (classDef in dex.classes) {
                if (classDef.fields.any { it.name == META_AUDIENCE_NETWORK && it.type == classDef.type && AccessFlags.STATIC.isSet(it.accessFlags) }) {
                    vendors += classDef.type
                    wanted[classDef.type] = ImmutableClassDef.of(classDef)
                }
                for (method in classDef.methods) {
                    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z" || method.parameterTypes.size != 1) continue
                    askers.getOrPut(method.parameterTypes.single().toString()) { mutableSetOf() } += classDef.type
                }
                val written = classDef.methods.filter { it.name == "toString" }.flatMap { method ->
                    (method.implementation?.instructions?.toList() ?: emptyList()).mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }
                }
                val matched = literals.filter { it in written }
                if (classDef.methods.any { method -> method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FEEDBACK_FLYOUT } == true }) {
                    wanted[classDef.type] = ImmutableClassDef.of(classDef)
                    models += classDef.type.substringBefore('$').removeSuffix(";") + ";"
                }
                matched.forEach { holders.getOrPut(it) { mutableListOf() } += classDef.type }
                val googleAds = classDef.methods.any { method -> method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == GOOGLE_MOBILE_ADS } == true }
                // Home's request is the method naming both its GET-to-POST test and compressed fields (in
                // com/pinterest/feature/home/model up to 14.45.0, the root package on 14.46.0). 14.43.0 moved
                // Home's page callback into a shared lambda class, found by the page it hands to the request's class.
                val homeRequest = classDef.methods.any { method ->
                    val named = method.implementation?.instructions?.mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }.orEmpty()
                    "android_hf_api_request_get_to_post" in named && "compressed_fields" in named
                }
                if (homeRequest) homeRequests += classDef.type
                val handedTo = classDef.methods.flatMap { method -> method.implementation?.instructions?.mapNotNull {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass?.takeIf { call.parameterTypes.any { type -> type.toString() == "Lcom/pinterest/legacy/feeds/DynamicFeed;" } }
                }.orEmpty() }.toSet()
                if (handedTo.isNotEmpty()) pageHanders[ImmutableClassDef.of(classDef)] = handedTo
                val home = homeRequest || classDef.type == "Lcom/pinterest/legacy/feeds/DynamicFeed;"
                // Every class naming an interstitial experiment, so a second holder would show up as one.
                val interstitial = classDef.methods.any { method -> method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string in interstitialStrings } == true }
                // #34: the request field sets, every class asking for search's or More to explore's
                // fields, and More to explore's item filter.
                val fieldSets = classDef.fields.any { it.name == ELSEWHERE_SEARCH_SET && it.type == classDef.type && AccessFlags.STATIC.isSet(it.accessFlags) }
                val asksElsewhere = classDef.methods.any { method -> method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name in elsewhereSets } == true }
                val elsewhere = fieldSets || asksElsewhere || classDef.type == ELSEWHERE_RELATED_FILTER
                // #52: the pin grid cells, each with a pin getter and an impression start.
                val pinCell = classDef.methods.any { it.name == "getPin" && isAppClass(it.returnType) } &&
                    classDef.methods.any { it.name == "markImpressionStart" }
                // #65: the block result and the report menu's block request by what their toString()
                // says, and the Blocked accounts list's interface by its path.
                if (BLOCK_REQUEST_STRING in written) blockRequests += classDef.type
                if (classDef.isBlockedList()) blockedLists += classDef.type
                val blocking = BLOCK_RESULT_STRINGS.all { it in written } || classDef.type in blockRequests || classDef.type in blockedLists
                // #48: every class naming the AI kind's request field, and every closeup module binding a pin.
                val labelFirst = classDef.methods.any { method -> method.name == "updatePin" || method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == AI_TYPE_FIELD } == true }
                // #67: whatever names the seasonal promos, and the classes they read their source from.
                val seasonal = classDef.methods.any { method -> method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == SEASONAL_PROMO } == true }
                if (seasonal) {
                    classDef.methods.filter { it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
                        .flatMap { it.implementation?.instructions?.toList() ?: emptyList() }
                        .mapNotNullTo(stories) { (((it as? ReferenceInstruction)?.reference as? FieldReference)?.type)?.takeIf(::isAppClass) }
                }
                if (matched.isNotEmpty() || HOME_TABS_ANSWER in written || classDef.type in AD_ONLY_VIEWS || googleAds || home || interstitial || elsewhere ||
                    pinCell || blocking || labelFirst || seasonal || classDef.isShopTheLookModule()) {
                    wanted[classDef.type] = ImmutableClassDef.of(classDef)
                }
            }
        }
        pageHanders.filterValues { handedTo -> handedTo.any { it in homeRequests } }.keys.forEach { wanted.putIfAbsent(it.type, it) }
        // #65: whatever reads the block request's flags once its block went through, and whatever asks for the Blocked accounts list.
        FixtureDex.classesWhere(build, { true }) { method ->
            method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                instruction.opcode == Opcode.IGET_BOOLEAN && (reference as? FieldReference)?.definingClass in blockRequests ||
                    (reference as? MethodReference)?.definingClass in blockedLists
            } == true
        }.forEach { wanted.putIfAbsent(it.type, it) }
        wanted += FixtureDex.classes(build, (vendors.flatMap { askers[it].orEmpty() } + models + stories).toSet() - wanted.keys)
        // The board tab enum and the board's tab select, for Open boards on All saves.
        boardTabClasses(build).forEach { wanted.putIfAbsent(it.type, it) }
        var above = wanted.values.mapNotNull { it.superclass }.toSet() - wanted.keys
        while (above.isNotEmpty()) {
            val found = FixtureDex.classes(build, above)
            wanted += found
            above = found.values.mapNotNull { it.superclass }.toSet() - wanted.keys
        }
        return wanted.values.toList() to holders
    }

    /**
     * #67 on a patched [context]: the stub reads a Search story's `referring_source`, the field the
     * story's own JSON reader fills under that name, or the link of the action it opens.
     */
    private fun assertStorySource(build: File, context: TestPatchContext) {
        val story = context.asCurrent { storySource() }!!
        val filled = FixtureDex.classesWhere(build, { true }) { method ->
            val code = method.implementation?.instructions?.toList() ?: emptyList()
            code.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "referring_source" } &&
                code.any { it.opcode == Opcode.IPUT_OBJECT && (it as ReferenceInstruction).reference.toString() == story.source.toString() }
        }
        assertEquals("${build.name}: readers filling ${story.source} from referring_source", 1, filled.size)
        val stub = context.mutableClassDefBy("$EXTENSION_PACKAGE/ads/Ads;").methods.single { it.name == STORY_SOURCE }
            .implementation!!.instructions.toList()
        assertEquals(build.name, listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IF_NEZ, Opcode.IGET_OBJECT,
            Opcode.RETURN_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
            Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT), stub.map { it.opcode })
        val type = story.source.definingClass
        assertEquals(build.name, listOf(type, type, story.source.toString(), story.action.toString(), story.link.toString()),
            stub.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() })
    }

    private fun recorded(context: TestPatchContext, name: String): String {
        val first = context.mutableClassDefBy(HOOK_TARGETS).methods.single { it.name == name }.implementation!!.instructions.first()
        return ((first as ReferenceInstruction).reference as StringReference).string
    }

    private fun assertFlag(context: TestPatchContext, name: String, value: Int = 1) {
        val instructions = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }
            .implementation!!.instructions.toList()
        assertEquals(Opcode.CONST_4, instructions[0].opcode)
        assertEquals("$name coverage", value, (instructions[0] as NarrowLiteralInstruction).narrowLiteral)
    }

    private fun ClassDef.isBlockedList() = AccessFlags.INTERFACE.isSet(accessFlags) && methods.any { method ->
        method.annotations.any { annotation -> annotation.elements.any { (it.value as? StringEncodedValue)?.value == BLOCKED_LIST_PATH } }
    }

    /**
     * #65 on a patched [context]: the block result's constructor (14.46.0: `xke0`) hands its user, id
     * and state to the extension first thing, as `p1 .. p3`; each read of the report menu's block
     * request's toast flag (`ej4.e`, read in `q740.invokeSuspend` and `ce0.z`) hands the request over
     * right before it; and the Blocked accounts list's page (`ll4.K`) goes over right after its cast
     * to the network response. No branch lands past a hook, the stub reads the request's creator id,
     * and asking again adds nothing.
     */
    private fun assertBlockedPeopleHooked(build: File, context: TestPatchContext) {
        val blocked = context.asCurrent { blockedPeopleOrNull("Filter feed") }!!
        context.asCurrent { installBlockedPeople(blocked) }
        val built = context.mutable(blocked.result).implementation!!
        val first = built.instructions.first()
        assertEquals("${build.name}: ${blocked.result}", BLOCK_CHANGED_HOOK, (first as ReferenceInstruction).reference.toString())
        assertEquals("${build.name}: the block result hands over p1 to p3", built.registerCount - 3, (first as RegisterRangeInstruction).startRegister)
        assertEquals(build.name, 3, first.registerCount)
        assertEquals(build.name, 1, context.mutable(blocked.result).calls().count { "$it" == BLOCK_CHANGED_HOOK })
        assertEquals("${build.name}: reads of the block request's toast flag", 2, blocked.reported.size)
        assertEquals("${build.name}: the creator id", "Ljava/lang/String;", blocked.creator.type)
        for (site in blocked.reported + blocked.listed) {
            val listed = site === blocked.listed
            val hook = if (listed) BLOCKED_LIST_HOOK else BLOCK_REPORTED_HOOK
            val body = context.mutable(site.method).implementation!!.instructions.toList()
            val hooks = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == hook }
            val where = "${build.name}: ${site.method.definingClass}->${site.method.name}"
            assertEquals("$where hooks", 1, hooks.size)
            val at = hooks.single()
            assertEquals(where, site.register, (body[at] as RegisterRangeInstruction).startRegister)
            assertEquals(where, 1, (body[at] as RegisterRangeInstruction).registerCount)
            if (listed) {
                assertEquals(where, Opcode.CHECK_CAST, body[at - 1].opcode)
                assertEquals(where, NETWORK_RESPONSE, (body[at - 1] as ReferenceInstruction).reference.toString())
                assertEquals(where, site.register, (body[at - 1] as OneRegisterInstruction).registerA)
            } else {
                val read = body[at + 1]
                assertEquals(where, Opcode.IGET_BOOLEAN, read.opcode)
                assertEquals(where, blocked.request.type, ((read as ReferenceInstruction).reference as FieldReference).definingClass)
                assertEquals(where, site.register, (read as TwoRegisterInstruction).registerB)
            }
            for (branch in body.filterIsInstance<BuilderOffsetInstruction>()) {
                assertTrue("$where: a branch skips the hook", branch.target.location.index != at + 1)
            }
        }
        val creatorOf = context.mutableClassDefBy("$EXTENSION_PACKAGE/ads/BlockedPeople;").methods.single { it.name == "creatorOf" }
        val stub = creatorOf.implementation!!.instructions.toList()
        assertEquals(build.name, listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT,
            Opcode.CONST_4, Opcode.RETURN_OBJECT), stub.map { it.opcode })
        assertEquals(build.name, listOf(blocked.request.type, blocked.request.type, blocked.creator.toString()),
            stub.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() })
    }
}
