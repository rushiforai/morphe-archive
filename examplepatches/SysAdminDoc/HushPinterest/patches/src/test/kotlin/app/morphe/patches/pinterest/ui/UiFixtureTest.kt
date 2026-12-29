/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.actions.PIN_SHEET_LOCATION
import app.morphe.patches.pinterest.misc.extension.PatchLogCapture
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.VariableRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val ARRAY_LIST = "Ljava/util/ArrayList;"

@Category(FixtureTests::class)
class UiFixtureTest {
    private val patches = listOf(
        hideScreenshotSharePatch, hideAssistantPatch, hideSearchHistoryPatch, hideNavigationButtonsPatch, hideHeaderButtonsPatch,
        hidePinMenuItemsPatch, hideCommentsPatch, quietEmailReminderPatch, disableUpdateNagPatch, amoledBlackPatch,
        hideInboxUpdatesPatch,
    )
    private val flags = listOf(
        "hideScreenshotShare" to "screenshotShare", "hideAssistant" to "assistantEntries", "hideSearchHistory" to "searchHistory",
        "hideNavigationButtons" to "navigationButtons", "hideHeaderButtons" to "headerButtons",
        "hidePinMenuItems" to "pinMenuItems", "hideComments" to "comments",
        "quietEmailReminder" to "emailReminder", "disableUpdateNag" to "updateNag",
        "amoledBlack" to "blackBottomBar", "hideInboxUpdates" to "inboxUpdates",
        // Capabilities past here have no patch of their own at the same index.
        "amoledBlack" to "blackComments", "amoledBlack" to "blackPinMenu", "amoledBlack" to "blackSaveSheet",
        "amoledBlack" to "blackSheets", "amoledBlack" to "blackBoards", "amoledBlack" to "blackToasts",
        "amoledBlack" to "blackButtons", "amoledBlack" to "blackSearchGuides",
        "amoledBlack" to "blackSettingsCard", "amoledBlack" to "blackSearchBubbles",
        "amoledBlack" to "transparentGestureBar", "amoledBlack" to "transparentStatusBar",
        "amoledBlack" to "pinUnderStatusBar", "amoledBlack" to "pagesUnderStatusBar",
        "hideSearchHistory" to "recentSearchRows", "hideSearchHistory" to "recentSearchHeading",
        "hideComments" to "suggestedReplies", "hideComments" to "commentPreviews",
        "hideNavigationButtons" to "homeTabs", "hideSearchHistory" to "searchLanding",
        "hideNavigationButtons" to "searchKeyboard", "hidePinMenuItems" to "pinMenuRows",
        "hideSearchHistory" to "searchSuggestions", "hideHeaderButtons" to "creatorHub",
        "hideNavigationButtons" to "navBadge", "hideNavigationButtons" to "landingTab",
        "hideNavigationButtons" to "messagesTab", "hideAssistant" to "aiTips",
        "hideNavigationButtons" to "searchBarTop", "hideNavigationButtons" to "barNames",
    )

    @Test fun `every interface family matches each supported vendor build without a warning`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val commentsModules = classes.filter { it.isCommentsModule() }
            assertEquals("${build.name}: dedicated comments module count", 2, commentsModules.size)
            val unifiedComments = commentsModules.single { it.fields.any { field -> field.type == COMMENT_PREVIEW } }
            val rejectedComments = PatchContexts.of(ExtensionDex.classes() + classes)
            rejectedComments.mutableClassDefBy(unifiedComments.type).fields.removeAll { it.type == COMMENT_PREVIEW }
            val wrongScope = assertThrows(PatchException::class.java) { hideCommentsPatch.execute(rejectedComments) }
            assertTrue(wrongScope.message, wrongScope.message.orEmpty().contains("dedicated layout"))
            assertFlag(rejectedComments, "hideComments", false)
            assertFlag(rejectedComments, "comments", false)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val inbox = context.asCurrent { inboxUpdates() }
            val saveSheet = PatchContexts.of(ExtensionDex.classes() + classes).asCurrent { boardPickerViewCreated("test") }
            val unpatched = PatchContexts.of(ExtensionDex.classes() + classes)
            val sheetSetup = unpatched.asCurrent { gestaltSheetSetup() }
            val warnings = PatchLogCapture.warnings { patches.forEach { it.execute(context) } }
            assertEquals("${build.name} warnings", emptyList<String>(), warnings)
            for ((family, capability) in flags) {
                assertFlag(context, family, true)
                assertFlag(context, capability, true)
            }
            // The Save to sheet hands its whole view over first, before Pinterest's own onViewCreated
            // runs: the view is the method's first parameter after the fragment.
            val created = context.mutable(saveSheet).implementation!!
            val handOver = created.instructions.first()
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, handOver.opcode)
            assertEquals(build.name, SAVE_SHEET_HOOK, (handOver as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the sheet's view", created.registerCount - 2, (handOver as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, handOver.registerCount)
            assertEquals(build.name, saveSheet.instructions().map { it.opcode }, created.instructions.drop(1).map { it.opcode })
            // #48: the list Save to sheet and the sheet for picking a board's section hand their whole
            // view over as their onCreateView answers it, before each return, every branch onto a
            // return landing on the hand-over.
            for (listSheet in listOf(unpatched.asCurrent { legacyBoardSheetView("test") }, unpatched.asCurrent { sectionPickerView("test") })) {
                val what = "${build.name}: ${listSheet.definingClass}"
                val body = context.mutable(listSheet).implementation!!.instructions.toList()
                val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
                assertEquals(what, listSheet.instructions().count { it.opcode == Opcode.RETURN_OBJECT }, returns.size)
                for (at in returns) {
                    val view = (body[at] as OneRegisterInstruction).registerA
                    val call = body[at - 1]
                    assertEquals("$what @$at", Opcode.INVOKE_STATIC_RANGE, call.opcode)
                    assertEquals("$what @$at", LIST_SAVE_SHEET_HOOK, (call as ReferenceInstruction).reference.toString())
                    assertEquals("$what @$at: the view answered", view, (call as RegisterRangeInstruction).startRegister)
                    assertEquals("$what @$at", 1, call.registerCount)
                }
                for (branch in body.filterIsInstance<BuilderOffsetInstruction>()) {
                    assertTrue("$what: a branch skips the hand-over", body[branch.target.location.index].opcode != Opcode.RETURN_OBJECT)
                }
                fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode
                assertEquals(what, listSheet.instructions().map { kind(it.opcode) },
                    body.filterIndexed { index, _ -> index + 1 !in returns }.map { kind(it.opcode) })
            }
            // Every Gestalt sheet is handed over whole before Pinterest sets it up: the view is the
            // setup's only parameter.
            val setUp = context.mutable(sheetSetup).implementation!!
            val sheetHandOver = setUp.instructions.first()
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, sheetHandOver.opcode)
            assertEquals(build.name, SHEET_HOOK, (sheetHandOver as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the sheet's view", setUp.registerCount - 1, (sheetHandOver as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, sheetHandOver.registerCount)
            // A NOP that only aligns an array payload comes and goes as the hand-over moves the payload.
            assertEquals(build.name, sheetSetup.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                setUp.instructions.drop(1).map { it.opcode }.filter { it != Opcode.NOP })
            // The lego menus and the board and profile views are handed over from their constructors,
            // right after the one of the class each is built on, which for the menus is its
            // grandparent's. A constructor that hands over to its own class's gets nothing.
            val built = listOf(unpatched.asCurrent { legoMenu() } to MENU_HOOK, listOf(BOARD_TOOL_BAR) to BOARD_TOOL_BAR_HOOK,
                listOf(PROFILE_PILL, PROFILE_FILTER_BAR) to PROFILE_FILTERS_HOOK, listOf(BOARD_HEADER_IMAGE) to BOARD_HEADER_HOOK)
            for ((types, hook) in built) for (type in types) {
                var handed = 0
                for (constructor in unpatched.classDefBy(type).methods.filter { it.name == "<init>" && it.implementation != null }) {
                    val call = unpatched.asCurrent { builtOnCall(constructor) }
                    val patched = context.mutable(constructor)
                    val body = patched.instructions()
                    val sites = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == hook }
                    if (call == null) {
                        assertEquals("${build.name}: $type constructor that hands over to its own", emptyList<Int>(), sites)
                        continue
                    }
                    assertEquals("${build.name}: $type hook right after the constructor it's built on", listOf(call + 1), sites)
                    val self = patched.implementation!!.registerCount - 1 -
                        constructor.parameterTypes.map { if (it.toString() in setOf("J", "D")) 2 else 1 }.sum()
                    assertEquals("${build.name}: $type hands over this", self, (body[call + 1] as RegisterRangeInstruction).startRegister)
                    assertEquals(build.name, constructor.instructions().size + 1, body.size)
                    handed++
                }
                assertTrue("${build.name}: $type is handed over", handed > 0)
            }
            // The Inbox asks the hook right before it adds Updates, and a yes jumps past that one call.
            val sections = context.mutable(inbox.presenter).instructions()
            val inboxAsked = sections.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == INBOX_UPDATES_HOOK }
            assertEquals("${build.name}: the Inbox hook", inbox.addAt, inboxAsked)
            assertEquals(build.name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.INVOKE_VIRTUAL),
                sections.subList(inboxAsked, inboxAsked + 4).map { it.opcode })
            assertEquals("${build.name}: the Inbox hook skips more than the Updates call", inboxAsked + 4,
                sections.indexOf((sections[inboxAsked + 2] as BuilderOffsetInstruction).target.location.instruction))
            assertEquals(build.name, sections.size, inbox.presenter.instructions().size + 3)
            for (type in SEARCH_HISTORY_VIEWS + COMMENT_PREVIEW + commentsModules.map { it.type }) {
                val view = context.mutableClassDefBy(type)
                for (name in listOf("setVisibility", "onMeasure")) {
                    val own = view.methods.single { it.name == name && it.returnType == "V" }
                    assertTrue("${build.name}: $type->$name has no extension hook",
                        own.calls().any { it.definingClass == UI_HOOKS })
                }
            }
            // The suggested replies by the comment box fold through their own hooks, so Hide comments
            // and Hide suggested replies never turn each other on.
            for (type in listOf(COMMENT_PREVIEW) + commentsModules.map { it.type }) {
                assertTrue("${build.name}: $type answers to the suggested replies switch", context.mutableClassDefBy(type).methods
                    .none { method -> method.calls().any { it.definingClass == UI_HOOKS && it.name.startsWith("suggestedReplies") } })
            }
            // The previews, the comment photos and the module that shows only a quoted comment fold
            // through the preview hooks, which either switch turns on, and the unified module itself
            // answers only to Hide comments.
            val insightModule = commentsModules.single { it.type != unifiedComments.type }
            for (type in listOf(COMMENT_PREVIEW, COMMENTS_IMAGES, insightModule.type)) {
                val view = context.mutableClassDefBy(type)
                for ((name, hook) in listOf("setVisibility" to "commentPreviewsVisibility", "onMeasure" to "commentPreviewsMeasureSpec")) {
                    assertEquals("${build.name}: $type->$name", listOf(hook), view.methods.single { it.name == name && it.returnType == "V" }
                        .calls().filter { it.definingClass == UI_HOOKS }.map { it.name }.distinct())
                }
            }
            for ((name, hook) in listOf("setVisibility" to "commentsVisibility", "onMeasure" to "commentsMeasureSpec")) {
                assertEquals("${build.name}: ${unifiedComments.type}->$name", listOf(hook), context.mutableClassDefBy(unifiedComments.type)
                    .methods.single { it.name == name && it.returnType == "V" }.calls().filter { it.definingClass == UI_HOOKS }.map { it.name }.distinct())
            }
            assertTrue("${build.name}: the unified module answers to the comment previews switch", context.mutableClassDefBy(unifiedComments.type)
                .methods.none { method -> method.calls().any { it.definingClass == UI_HOOKS && it.name.startsWith("commentPreviews") } })
            val wasReplies = classes.single { it.type == COMMENTS_QUICK_REPLIES }
            val replies = context.mutableClassDefBy(COMMENTS_QUICK_REPLIES)
            assertEquals("${build.name}: the suggested replies row gained two overrides, nothing else",
                wasReplies.methods.count() + 2, replies.methods.size)
            for ((name, hooks) in listOf("setVisibility" to listOf("suggestedRepliesVisibility"),
                    "onMeasure" to listOf("suggestedRepliesMeasureSpec", "suggestedRepliesMeasureSpec"))) {
                val body = replies.methods.single { it.name == name }.instructions()
                assertEquals("${build.name}: the suggested replies row's $name runs the hooks, then its superclass's",
                    hooks.flatMap { listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT) } + listOf(Opcode.INVOKE_SUPER_RANGE, Opcode.RETURN_VOID),
                    body.map { it.opcode })
                assertEquals(build.name, hooks.map { "$UI_HOOKS->$it(I)I" },
                    body.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.map { (it as ReferenceInstruction).reference.toString() })
                assertEquals("${build.name}: the suggested replies row still runs its superclass's $name", wasReplies.superclass,
                    ((body[body.size - 2] as ReferenceInstruction).reference as MethodReference).definingClass)
            }
            for (method in replies.methods.filter { it.name != "setVisibility" && it.name != "onMeasure" }) {
                assertTrue("${build.name}: the suggested replies row's ${method.name} changed",
                    method.calls().none { it.definingClass == UI_HOOKS })
            }
            val closeups = classes.filter { owner ->
                owner.methods.any { "unifiedCommentsModulePresenterFactory" in it.strings() } ||
                    owner.type == "Lcom/pinterest/activity/pin/view/modules/PinCloseupVideoModule;"
            }
            assertTrue("${build.name}: missing closeup controls", closeups.size >= 2)
            for (original in closeups) {
                val closeup = context.mutableClassDefBy(original.type)
                assertEquals("${build.name}: ${original.type} method count changed", original.methods.count(), closeup.methods.size)
                assertTrue("${build.name}: ${original.type} must keep pin media and non-comment modules visible",
                    closeup.methods.none { it.calls().any { call -> call.definingClass == UI_HOOKS } })
            }
            // The typing screen's row draws recent searches and typed suggestions alike. Its bind hands
            // the hook the flag that gives only a recent search its clear button.
            val wasRow = classes.single { it.type == TYPEAHEAD_ROW }
            val row = context.mutableClassDefBy(TYPEAHEAD_ROW)
            val bind = row.methods.single { method -> method.calls().any { it.definingClass == UI_HOOKS } && method.name != "onMeasure" }
            assertEquals("${build.name}: the hooked bind takes the text and the flag", RECENT_ROW_BIND, bind.parameters())
            val wasBind = wasRow.methods.single { it.name == bind.name && it.parameters() == RECENT_ROW_BIND }
            val rowBind = bind.instructions()
            assertEquals("${build.name}: the row hook runs first", RECENT_ROW_HOOK, (rowBind[0] as ReferenceInstruction).reference.toString())
            val self = wasBind.implementation!!.registerCount - 3
            assertEquals("${build.name}: the row hook takes the row and the flag", listOf(self, self + 2),
                (rowBind[0] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD).take(it.registerCount) })
            assertEquals("${build.name}: the bind gained its hook, nothing else", wasBind.instructions().map { it.opcode },
                rowBind.drop(1).map { it.opcode })
            val measured = row.methods.single { it.name == "onMeasure" }.instructions()
            assertEquals("${build.name}: the row measures through the hook, then as before", listOf(Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.INVOKE_SUPER_RANGE, Opcode.RETURN_VOID),
                measured.map { it.opcode })
            for ((at, spec) in listOf(0 to 1, 2 to 2)) {
                assertEquals(build.name, RECENT_ROW_MEASURE_HOOK, (measured[at] as ReferenceInstruction).reference.toString())
                assertEquals("${build.name}: the row and its spec", listOf(0, spec),
                    (measured[at] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
                assertEquals("${build.name}: the answer replaces the spec", spec, (measured[at + 1] as OneRegisterInstruction).registerA)
            }
            assertEquals("${build.name}: the row still measures through its own superclass", wasRow.superclass,
                ((measured[4] as ReferenceInstruction).reference as MethodReference).definingClass)
            // The search page's Recent searches block holds the heading over the cells, so it folds with them
            // through the cells' own hooks, or the heading stays on the page with nothing under it.
            val blockType = recentSearchBlockType(classes)
            val wasBlock = classes.single { it.type == blockType }
            assertTrue("${build.name}: the block holds the heading", wasBlock.fields.any { it.type == GESTALT_TEXT })
            val block = context.mutableClassDefBy(wasBlock.type)
            assertEquals("${build.name}: the block gained two overrides, nothing else", wasBlock.methods.count() + 2, block.methods.size)
            for ((name, hooks) in listOf("setVisibility" to listOf("searchHistoryVisibility"),
                    "onMeasure" to listOf("searchHistoryMeasureSpec", "searchHistoryMeasureSpec"))) {
                val body = block.methods.single { it.name == name }.instructions()
                assertEquals("${build.name}: the block's $name runs the hooks, then its superclass's",
                    hooks.flatMap { listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT) } + listOf(Opcode.INVOKE_SUPER_RANGE, Opcode.RETURN_VOID),
                    body.map { it.opcode })
                assertEquals(build.name, hooks.map { "$UI_HOOKS->$it(I)I" },
                    body.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.map { (it as ReferenceInstruction).reference.toString() })
                assertEquals("${build.name}: the block still runs its superclass's $name", wasBlock.superclass,
                    ((body[body.size - 2] as ReferenceInstruction).reference as MethodReference).definingClass)
            }
            val header = context.mutableClassDefBy(HEADER_BAR).methods.single { it.name == "onMeasure" }
            assertTrue(header.calls().any { it.definingClass == INTERFACE_CONTROLS && it.name == "headerButtons" })
            val menuType = context.classDefBy(PIN_MENU).fields.single { it.name == "modalView" }.type
            val menu = context.mutableClassDefBy(menuType).methods.single { it.name == "<init>" }
            assertTrue("${build.name} pin-menu entry hooks",
                menu.calls().count { it.definingClass == INTERFACE_CONTROLS && it.name == "pinMenuItem" } >= 4)
            assertTrue(menu.strings().containsAll(FILTERABLE_PIN_MENU_TITLES))
            assertDistinctArguments("${build.name} pin-menu", menu.instructions(), "pinMenuItem")
            val navType = classes.single { owner ->
                owner.methods.any { "BottomNavBar tab insertion out of range" in it.strings() }
            }.type
            val nav = context.mutableClassDefBy(navType)
            val bound = nav.methods.filter { method ->
                method.calls().any { it.definingClass == INTERFACE_CONTROLS && it.name == "bindNavigation" }
            }
            assertEquals("${build.name}: the tab binding and the tab replacement each bind once", 2, bound.sumOf { method ->
                method.calls().count { it.definingClass == INTERFACE_CONTROLS && it.name == "bindNavigation" }
            })
            val swap = bound.single { method -> method.calls().any { it.name == "removeViewAt" } }
            val body = swap.instructions()
            val hook = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "bindNavigation" }
            assertEquals("${build.name}: the replacement binds right after the new view's ID", "setId",
                ((body[hook - 3] as ReferenceInstruction).reference as MethodReference).name)
            assertEquals(Opcode.INVOKE_INTERFACE, body[hook - 2].opcode)
            // 0.0.4's first replacement hook took v3 as scratch while v3 still held the new view, and
            // ART then refused the whole bar class, so the bar never appeared.
            bound.forEach { assertDistinctArguments("${build.name} ${it.name}", it.instructions(), "bindNavigation") }
            assertTrue(nav.methods.single { it.name == "onMeasure" }.calls().any {
                it.definingClass == INTERFACE_CONTROLS && it.name == "refreshNavigation"
            })
            // Its own dispatchDraw, so it can't share the onMeasure prefix Hide navigation buttons adds.
            val drawn = context.mutableClassDefBy(BOTTOM_BAR).methods.single {
                it.name == "dispatchDraw" && it.parameters() == listOf("Landroid/graphics/Canvas;")
            }.instructions()
            val paint = (drawn[0] as ReferenceInstruction).reference as MethodReference
            assertEquals("${build.name}: the bar paints before it draws its tab row", AMOLED_BLACK to "bottomBar",
                paint.definingClass to paint.name)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_SUPER_RANGE, Opcode.RETURN_VOID), drawn.map { it.opcode })
            assertEquals("${build.name}: the bar still draws through its own superclass",
                classes.single { it.type == BOTTOM_BAR }.superclass,
                ((drawn[1] as ReferenceInstruction).reference as MethodReference).definingClass)
            // Glass tabs have no fill to recolor, so the glass asks for its wash color right where it used it.
            val isCall = { instruction: Instruction, owner: String, name: String ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                    ?.let { it.definingClass == owner && it.name == name } == true
            }
            // Home's greeting header hands its button row over once the bell frame, its last button, is in.
            // On 14.47.0 that's Home's onViewCreated, where AMOLED black takes the page first (#56).
            val wasGreeting = classes.flatMap { it.methods }.single { method ->
                method.fields().any { it.name == GREETING_ROW } && method.fields().any { it.name == GREETING_NEWSHUB }
            }
            val greeting = context.mutable(wasGreeting).instructions()
            val greeted = greeting.indices.single { isCall(greeting[it], INTERFACE_CONTROLS, "greetingHeader") }
            assertTrue("${build.name}: the page goes to AMOLED black first", isCall(greeting[0], AMOLED_BLACK, "listPage"))
            assertEquals("${build.name}: the greeting header gained the two calls", wasGreeting.instructions().size + 2, greeting.size)
            assertTrue("${build.name}: it follows the row's last addView", isCall(greeting[greeted - 1], "Landroid/view/ViewGroup;", "addView"))
            val handed = greeting[greeted] as RegisterRangeInstruction
            assertEquals("${build.name}: it hands over the row the views went into",
                (greeting[greeted - 1] as FiveRegisterInstruction).registerC to 1, handed.startRegister to handed.registerCount)
            assertTrue("${build.name}: no branch lands on the hook", (greeting[greeted] as BuilderInstruction).location.labels.isEmpty())
            assertFalse("${build.name}: the branch for a missing row lands past it",
                (greeting[greeted + 1] as BuilderInstruction).location.labels.isEmpty())
            val wasGlass = classes.single { it.type == BLUR_VIEW }.methods.single { it.name == "draw" }
            val glass = context.mutableClassDefBy(BLUR_VIEW).methods.single { it.name == "draw" }.instructions()
            val asked = glass.indexOfFirst { isCall(it, AMOLED_BLACK, "blurFill") }
            assertEquals("${build.name}: the glass asks for its color where it washed",
                wasGlass.instructions().indexOfFirst { isCall(it, "Landroid/graphics/Canvas;", "drawColor") }, asked)
            assertEquals("${build.name}: the glass gained the question and its answer, nothing else",
                wasGlass.instructions().size + 2, glass.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.INVOKE_VIRTUAL), glass.subList(asked, asked + 3).map { it.opcode })
            assertTrue("${build.name}: the wash comes right after the answer", isCall(glass[asked + 2], "Landroid/graphics/Canvas;", "drawColor"))
            val question = glass[asked] as FiveRegisterInstruction
            val color = (glass[asked + 2] as FiveRegisterInstruction).registerD
            assertEquals("${build.name}: the glass hands over itself", wasGlass.implementation!!.registerCount - 2, question.registerC)
            assertEquals("${build.name}: the glass hands over the color it was about to use", color, question.registerD)
            assertEquals("${build.name}: the answer lands where the wash reads its color", color,
                (glass[asked + 1] as OneRegisterInstruction).registerA)
            // The comments screen, the pin menu's sheet and its See more and See less cards are each
            // handed over by the method that builds them.
            val builders = listOf(
                "comments" to classes.flatMap { it.methods }.single { method ->
                    method.name == "onCreateView" && method.fields().any { it.name == COMMENTS_SCREEN_ID }
                },
                "pinMenu" to classes.single { it.type == PIN_MENU }.methods.single { it.name == "createModalView" },
                "pinMenuCard" to classes.flatMap { it.methods }.single { method -> method.fields().any { it.name == PIN_MENU_CARD } },
            )
            for ((hook, was) in builders) {
                val answer = was.instructions().indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
                val view = (was.instructions()[answer] as OneRegisterInstruction).registerA
                val built = context.mutable(was).instructions()
                assertEquals("${build.name}: $hook goes in where the view was answered", answer,
                    built.indexOfFirst { isCall(it, AMOLED_BLACK, hook) })
                assertEquals("${build.name}: the $hook builder gained its hook, nothing else", was.instructions().size + 1, built.size)
                assertEquals("${build.name}: the $hook builder still answers once", 1, built.count { it.opcode == Opcode.RETURN_OBJECT })
                val handed = built[answer] as RegisterRangeInstruction
                assertEquals("${build.name}: $hook takes the answered view and nothing else", view to 1,
                    handed.startRegister to handed.registerCount)
                assertEquals("${build.name}: the $hook builder answers the same view right after", Opcode.RETURN_OBJECT to view,
                    built[answer + 1].opcode to (built[answer + 1] as OneRegisterInstruction).registerA)
            }
            // A pin's details drawer is handed over as soon as its builder has the inflated layout.
            val drawer = classes.flatMap { it.methods }.single { method ->
                method.name == "onCreateView" && method.fields().any { it.name == PIN_DETAILS_SHEET }
            }
            val inflated = drawer.inflatedViewAt()
            val drawerBody = context.mutable(drawer).instructions()
            assertEquals("${build.name}: the drawer is handed over right after it's inflated", inflated + 1,
                drawerBody.indexOfFirst { isCall(it, AMOLED_BLACK, "pinDetails") })
            assertEquals("${build.name}: the drawer's builder gained its hook, nothing else", drawer.instructions().size + 1, drawerBody.size)
            val drawerHandOver = drawerBody[inflated + 1] as RegisterRangeInstruction
            assertEquals("${build.name}: pinDetails takes the inflated view and nothing else",
                (drawer.instructions()[inflated] as OneRegisterInstruction).registerA to 1,
                drawerHandOver.startRegister to drawerHandOver.registerCount)
            val original = classes.flatMap { it.methods }.single { "inAppUpdateManager" in it.strings() }
            val modified = context.mutable(original)
            assertEquals("the shared coroutine's other task must keep its dispatcher", original.instructions()[0].opcode,
                modified.instructions()[0].opcode)
            assertEquals(1, modified.calls().count { it.definingClass == UI_HOOKS && it.name == "disableUpdateNag" })
            val called = modified.instructions().map { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
            val guard = called.indexOfFirst { it?.definingClass == UI_HOOKS && it.name == "disableUpdateNag" }
            val playCore = playCoreUpdateClasses(classes)
            assertTrue("${build.name}: Play Core's update manager and service ($playCore)", playCore.size == 2)
            val prompt = called.indexOfFirst { it?.definingClass in playCore }
            assertTrue("${build.name}: the update hook runs before Play Core's update call ($guard, $prompt)",
                guard >= 0 && prompt > guard)
        }
    }

    @Test fun `every TabLayout asks for its height before it measures, and nothing else in it changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.single { it.type == TAB_LAYOUT }.methods.single { it.name == "onMeasure" }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideNavigationButtonsPatch.execute(context)
            assertFlag(context, "homeTabs", true)
            val measure = context.mutable(stock).implementation!!
            val hook = measure.instructions.first()
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(build.name, HOME_TABS_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the view and both specs", measure.registerCount - 3, (hook as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 3, hook.registerCount)
            val answer = measure.instructions[1]
            assertEquals(build.name, Opcode.MOVE_RESULT, answer.opcode)
            assertEquals("${build.name}: the answer becomes the height spec", measure.registerCount - 1, (answer as OneRegisterInstruction).registerA)
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                measure.instructions.drop(2).map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `a build without TabLayout keeps the navigation switches and says Home's tabs stay`() {
        val build = Fixtures.declaredBuilds().last()
        val context = PatchContexts.of(ExtensionDex.classes() + read(build).filter { it.type != TAB_LAYOUT })
        val warnings = PatchLogCapture.warnings { hideNavigationButtonsPatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("Hide Home tabs left out"))
        assertFlag(context, "homeTabs", false)
        assertFlag(context, "navigationButtons", true)
        assertFlag(context, "hideNavigationButtons", true)
    }

    @Test fun `every look Pinterest puts on a search guide hands the guide to Black buttons as the look ends`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val guide = classes.single { it.type == SEARCH_GUIDE }
            // A guide's look is what its getter returns, and the method putting one on takes the old and the new.
            val look = guide.methods.single { method ->
                method.parameterTypes.isEmpty() && method.returnType.startsWith("Lcom/pinterest/gestalt/searchGuide/")
            }.returnType
            val stock = guide.methods.single { method ->
                method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(look, look)
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            amoledBlackPatch.execute(context)
            assertFlag(context, "blackSearchGuides", true)
            val apply = context.mutable(stock).implementation!!
            val body = apply.instructions.toList()
            val ends = stock.instructions().count { it.opcode == Opcode.RETURN_VOID }
            assertTrue("${build.name}: the look returns", ends > 0)
            val hooks = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == SEARCH_GUIDE_HOOK }
            assertEquals("${build.name}: a hook at each end", ends, hooks.size)
            for (at in hooks) {
                assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, body[at].opcode)
                assertEquals("${build.name}: the guide itself", apply.registerCount - 3, (body[at] as RegisterRangeInstruction).startRegister)
                assertEquals(build.name, 1, (body[at] as RegisterRangeInstruction).registerCount)
                assertEquals("${build.name}: right before an end", Opcode.RETURN_VOID, body[at + 1].opcode)
            }
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                body.filterIndexed { index, _ -> index !in hooks }.map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `a build without the search guide keeps Black buttons and says the search chips stay`() {
        val build = Fixtures.declaredBuilds().last()
        val context = PatchContexts.of(ExtensionDex.classes() + read(build).filter { it.type != SEARCH_GUIDE })
        val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("search guides"))
        assertFlag(context, "blackSearchGuides", false)
        assertFlag(context, "blackButtons", true)
        assertFlag(context, "amoledBlack", true)
    }

    /** The method that keeps the settings account card in its field, and where: right after it's cast from its lookup. */
    private fun List<ClassDef>.settingsCardStores() = flatMap { owner ->
        owner.methods.flatMap { method ->
            val body = method.instructions()
            body.indices.filter { at ->
                val field = (body[at] as? ReferenceInstruction)?.reference as? FieldReference
                at > 0 && body[at].opcode == Opcode.IPUT_OBJECT && field?.definingClass == SETTINGS_PROFILE_PREVIEW &&
                    field.type == CARD_VIEW && body[at - 1].opcode == Opcode.CHECK_CAST
            }.map { method to it }
        }
    }

    /** The method that loads a Refine your search row's shape. */
    private fun List<ClassDef>.searchBubbleBuilders() = flatMap { owner ->
        owner.methods.filter { method -> method.fields().any { it.name == SEARCH_BUBBLE_FILL } }
    }

    @Test fun `the settings account card goes to Black buttons the moment Pinterest keeps it`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val (stock, store) = classes.settingsCardStores().single()
            val card = (stock.instructions()[store] as TwoRegisterInstruction).registerA
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            amoledBlackPatch.execute(context)
            assertFlag(context, "blackSettingsCard", true)
            val body = context.mutable(stock).implementation!!.instructions.toList()
            val hooks = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == SETTINGS_CARD_HOOK }
            assertEquals("${build.name}: one hook", listOf(store + 1), hooks)
            val hook = body[store + 1] as RegisterRangeInstruction
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, body[store + 1].opcode)
            assertEquals("${build.name}: the card just stored", card, hook.startRegister)
            assertEquals(build.name, 1, hook.registerCount)
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                body.filterIndexed { index, _ -> index !in hooks }.map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `each Refine your search row goes to Black buttons right after it gets its shape`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.searchBubbleBuilders().single()
            val before = stock.instructions()
            val loaded = before.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == SEARCH_BUBBLE_FILL }
            val fill = (loaded until before.size).first { at ->
                before[at].opcode == Opcode.INVOKE_VIRTUAL && (before[at] as ReferenceInstruction).reference.toString() ==
                    "Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V"
            }
            val row = (before[fill] as FiveRegisterInstruction).registerC
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            amoledBlackPatch.execute(context)
            assertFlag(context, "blackSearchBubbles", true)
            val body = context.mutable(stock).implementation!!.instructions.toList()
            val hooks = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == SEARCH_BUBBLE_HOOK }
            assertEquals("${build.name}: one hook", listOf(fill + 1), hooks)
            val hook = body[fill + 1] as RegisterRangeInstruction
            assertEquals("${build.name}: the row that got the shape", row, hook.startRegister)
            assertEquals(build.name, 1, hook.registerCount)
            assertEquals(build.name, before.map { it.opcode }.filter { it != Opcode.NOP },
                body.filterIndexed { index, _ -> index !in hooks }.map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `a build without the account card or the Refine rows keeps Black buttons and says those stay`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val cardOwner = classes.settingsCardStores().single().first.definingClass
        val rowOwner = classes.searchBubbleBuilders().single().definingClass
        for ((owner, surface, capability) in listOf(
            Triple(cardOwner, "settings card", "blackSettingsCard"),
            Triple(rowOwner, "search bubbles", "blackSearchBubbles"),
        )) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != owner })
            val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
            assertEquals(warnings.toString(), 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().contains(surface))
            assertFlag(context, capability, false)
            assertFlag(context, "blackButtons", true)
            assertFlag(context, "amoledBlack", true)
        }
    }

    @Test fun `the gesture bar puts the one experiment ask in, shared with the experiment patches`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val lookup = classes.flatMap { it.methods }.single { EXPERIMENT_ACTIVATED in it.strings() }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            amoledBlackPatch.execute(context)
            assertFlag(context, "transparentGestureBar", true)
            val asked = PinPageKit.patched(context, lookup)
            assertEquals(build.name, EXPERIMENT_HOOK, PinPageKit.target(asked[0]))
            assertEquals("${build.name}: Pinterest's lookup follows", PinPageKit.kinds(lookup.instructions()), PinPageKit.kinds(asked.drop(4)))
            // The shared hook runs too when an experiment patch is picked, before or after AMOLED black.
            experimentHookPatch.execute(context)
            val first = PatchContexts.of(ExtensionDex.classes() + classes)
            experimentHookPatch.execute(first)
            amoledBlackPatch.execute(first)
            assertFlag(first, "transparentGestureBar", true)
            for ((order, patched) in listOf("AMOLED black first" to context, "the shared hook first" to first)) {
                assertEquals("${build.name}, $order: one ask, however many patches use it", 1,
                    PinPageKit.patched(patched, lookup).count { PinPageKit.target(it) == EXPERIMENT_HOOK })
                assertEquals("${build.name}, $order", PinPageKit.kinds(lookup.instructions()),
                    PinPageKit.kinds(PinPageKit.patched(patched, lookup).drop(4)))
            }
        }
    }

    @Test fun `a build that no longer checks the see-through navigation keeps AMOLED black and says the gesture bar stays`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val readers = classes.filter { owner -> owner.methods.any { TRANSPARENT_NAV_EXPERIMENT in it.strings() } }
        val lookup = classes.filter { owner -> owner.methods.any { EXPERIMENT_ACTIVATED in it.strings() } }
        assertTrue("Pinterest reads the experiment in ${build.name}", readers.isNotEmpty())
        assertEquals("the lookup's own class", 1, lookup.size)
        // Without a reader the switch would do nothing; without the lookup there's nowhere to answer.
        for ((reason, left) in listOf("no reader" to readers, "no lookup" to lookup)) {
            val context = PatchContexts.of(ExtensionDex.classes() + (classes - left.toSet()))
            val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
            assertEquals("$reason: $warnings", 1, warnings.size)
            assertTrue("$reason: ${warnings.single()}", warnings.single().contains("gesture bar"))
            assertFlag(context, "transparentGestureBar", false)
            // The status bar needs only the window watch, not Pinterest's experiment (#56).
            assertFlag(context, "transparentStatusBar", true)
            assertFlag(context, "blackBottomBar", true)
            assertFlag(context, "amoledBlack", true)
        }
    }

    private fun List<ClassDef>.pinPageViewCreated(page: String) = single { it.type == page }.methods.single {
        it.name == "onViewCreated" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
    }

    @Test fun `each pin page hands its whole view to Transparent status bar first thing in its onViewCreated`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
            assertEquals("${build.name}: $warnings", emptyList<String>(), warnings)
            assertFlag(context, "transparentStatusBar", true)
            assertFlag(context, "pinUnderStatusBar", true)
            for (page in PIN_PAGES) {
                val what = "${build.name}: $page"
                val stock = classes.pinPageViewCreated(page)
                val created = context.mutable(stock).implementation!!
                val hook = created.instructions.first()
                assertEquals(what, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                assertEquals(what, PIN_PAGE_HOOK, (hook as ReferenceInstruction).reference.toString())
                assertEquals("$what: the page's view", created.registerCount - 2, (hook as RegisterRangeInstruction).startRegister)
                assertEquals(what, 1, hook.registerCount)
                assertEquals(what, PinPageKit.kinds(stock.instructions()), PinPageKit.kinds(created.instructions.drop(1)))
                assertEquals("$what: one hand-over", 1, created.instructions.count { PinPageKit.target(it) == PIN_PAGE_HOOK })
            }
        }
    }

    @Test fun `a build missing either pin page changes neither, keeps Transparent status bar and says the pin page stays`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        for (gone in PIN_PAGES) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != gone })
            val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
            assertEquals("$gone: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().contains("pin page"))
            assertFlag(context, "transparentStatusBar", true)
            // The settings row reads this one to leave out that an open pin scrolls under the bar.
            assertFlag(context, "pinUnderStatusBar", false)
            assertFlag(context, "amoledBlack", true)
            val kept = PIN_PAGES.single { it != gone }
            val stock = classes.pinPageViewCreated(kept)
            assertEquals("$gone gone: $kept stays as it is", PinPageKit.kinds(stock.instructions()),
                PinPageKit.kinds(PinPageKit.patched(context, stock)))
        }
    }

    /** Home, the Search page and both kinds of search results, by the anchors Transparent status bar finds them with. */
    private fun List<ClassDef>.listPages(): List<Method> = listOf(
        single { owner -> owner.viewCreated()?.fields().orEmpty().any { it.name == HOME_TABS_ID } }, searchPage(),
    ).plus(SEARCH_RESULTS.map { page -> single { it.type == page } }).map { it.viewCreated()!! }

    @Test fun `Home, the Search page and search results hand their views to Transparent status bar first thing`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val pages = classes.listPages()
            assertEquals("${build.name}: four pages", 4, pages.map { it.definingClass }.toSet().size)
            // Blank Search page puts its own call on the Search page's first instruction, and the two go in either order.
            for (both in listOf(listOf(amoledBlackPatch, hideSearchHistoryPatch), listOf(hideSearchHistoryPatch, amoledBlackPatch))) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val warnings = PatchLogCapture.warnings { both.forEach { it.execute(context) } }
                assertEquals("${build.name}: $warnings", emptyList<String>(), warnings)
                assertFlag(context, "pagesUnderStatusBar", true)
                assertFlag(context, "searchLanding", true)
                for (stock in pages) {
                    val what = "${build.name}: ${stock.definingClass}"
                    val created = context.mutable(stock).implementation!!
                    val shared = created.instructions.takeWhile { PinPageKit.target(it) in setOf(LIST_PAGE_HOOK, SEARCH_LANDING_HOOK) }
                    assertEquals(what, if (stock.definingClass == classes.searchPage().type) 2 else 1, shared.size)
                    val hook = shared.single { PinPageKit.target(it) == LIST_PAGE_HOOK }
                    assertEquals(what, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                    assertEquals("$what: the page's view", created.registerCount - 2, (hook as RegisterRangeInstruction).startRegister)
                    assertEquals(what, 1, hook.registerCount)
                    assertEquals(what, PinPageKit.kinds(stock.instructions()), PinPageKit.kinds(created.instructions.drop(shared.size)))
                }
            }
        }
    }

    @Test fun `a build missing Home, the Search page or a kind of results changes none of them and says the pages stay`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val pages = classes.listPages()
        for (gone in pages) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != gone.definingClass })
            val warnings = PatchLogCapture.warnings { amoledBlackPatch.execute(context) }
            assertEquals("${gone.definingClass}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().contains("Home and Search list"))
            assertFlag(context, "transparentStatusBar", true)
            assertFlag(context, "pinUnderStatusBar", true)
            // The settings row reads this one to leave out that Home and Search scroll under the bar.
            assertFlag(context, "pagesUnderStatusBar", false)
            for (kept in pages - gone) {
                assertEquals("${gone.definingClass} gone: ${kept.definingClass} stays as it is", PinPageKit.kinds(kept.instructions()),
                    PinPageKit.kinds(PinPageKit.patched(context, kept)))
            }
        }
    }

    private fun List<ClassDef>.searchPage() = single { owner ->
        owner.methods.any { method -> method.fields().any { it.name == SEARCH_LANDING_ID } }
    }

    @Test fun `the Search page hands over its root view before anything else in onViewCreated`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.searchPage().methods.single { it.name == "onViewCreated" }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideSearchHistoryPatch.execute(context)
            assertFlag(context, "searchLanding", true)
            val created = context.mutable(stock).implementation!!
            val hook = created.instructions.first()
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(build.name, SEARCH_LANDING_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the root view", created.registerCount - 2, (hook as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, hook.registerCount)
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                created.instructions.drop(1).map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `a build without the Search page keeps Hide search history and says the page stays`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val page = classes.searchPage()
        val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != page.type })
        val warnings = PatchLogCapture.warnings { hideSearchHistoryPatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("Blank Search page left out"))
        assertFlag(context, "searchLanding", false)
        assertFlag(context, "searchHistory", true)
        assertFlag(context, "hideSearchHistory", true)
    }

    private fun Method.setsUpSearchHeader() = returnType == "V" && parameters() == listOf(HEADER_BAR)

    private fun Instruction.putsSearchBarInHeader() =
        (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
            ((this as ReferenceInstruction).reference as MethodReference).parameterTypes.take(2)
                .map { it.toString() } == listOf(HEADER_BAR, "Landroid/content/Context;")

    @Test fun `the Search page asks the extension where its search bar goes right after Pinterest answers, and nothing else changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.searchPage().methods.single { it.setsUpSearchHeader() }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideSearchHistoryPatch.execute(context)
            assertFlag(context, "searchLanding", true)
            val body = context.mutable(stock).implementation!!.instructions.toList()
            val at = body.indices.single { ((body[it] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == SEARCH_BAR_BELOW_HOOK }
            val question = (body[at - 2] as ReferenceInstruction).reference as MethodReference
            assertEquals("${build.name}: Pinterest's question", "Z", question.returnType)
            assertTrue("${build.name}: Pinterest's question takes nothing", question.parameterTypes.isEmpty())
            assertEquals(build.name, Opcode.MOVE_RESULT, body[at - 1].opcode)
            val answer = (body[at - 1] as OneRegisterInstruction).registerA
            val hook = body[at]
            val argument = when (hook) {
                is RegisterRangeInstruction -> hook.startRegister
                is FiveRegisterInstruction -> hook.registerC
                else -> error("${build.name}: ${hook.opcode} is no call")
            }
            assertEquals("${build.name}: the hook reads Pinterest's answer", answer, argument)
            assertEquals(build.name, 1, (hook as VariableRegisterInstruction).registerCount)
            assertEquals(build.name, Opcode.MOVE_RESULT, body[at + 1].opcode)
            assertEquals("${build.name}: the hook's answer replaces Pinterest's", answer, (body[at + 1] as OneRegisterInstruction).registerA)
            // The answer goes on, untouched, to the test that skips the header's own search bar when it's yes.
            val test = (at + 2 until body.size).first { body[it].opcode == Opcode.IF_NEZ }
            assertEquals("${build.name}: the test reads the hook's answer", answer, (body[test] as OneRegisterInstruction).registerA)
            assertTrue("${build.name}: nothing writes the answer before its test", (at + 2 until test).none { writesRegister(body[it], answer) })
            val bar = body.indexOfFirst { it.putsSearchBarInHeader() }
            assertTrue("${build.name}: the header's search bar comes after the test", bar > test)
            assertTrue("${build.name}: a yes skips the header's search bar",
                (body[test] as BuilderOffsetInstruction).target.location.index > bar)
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                (body.take(at) + body.drop(at + 2)).map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    @Test fun `a Search page that places its search bar some other way leaves Blank out before any change`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val page = classes.searchPage()
        val found = searchBarAnswer(page)
        val stock = found.method.instructions().toList()
        val test = (found.index until stock.size).first { stock[it].opcode == Opcode.IF_NEZ }
        val bar = stock.indexOfFirst { it.putsSearchBarInHeader() }
        fun nops(count: Int) = List(count) { ImmutableInstruction10x(Opcode.NOP) }
        fun changed(change: (List<Instruction>) -> List<Instruction>) = replace(page, { it.setsUpSearchHeader() }, change = change)
        fun swap(at: Int, with: List<Instruction>): (List<Instruction>) -> List<Instruction> = { body -> body.take(at) + with + body.drop(at + 1) }
        val cases = linkedMapOf(
            "no header setup" to (ImmutableClassDef(page.type, page.accessFlags, page.superclass, page.interfaces, page.sourceFile,
                page.annotations, page.fields, page.methods.filter { !it.setsUpSearchHeader() }) to
                "The Search page's header setup: expected one exact target, found 0"),
            "a fixed answer" to (changed(swap(found.index - 1, listOf(ImmutableInstruction11n(Opcode.CONST_4, found.register, 0)))) to
                "decides on its search bar some other way"),
            "no test on the answer" to (changed(swap(test, nops(stock[test].codeUnits))) to "the Search page's header always gets its search bar"),
            "no search bar in the header" to (changed(swap(bar, nops(stock[bar].codeUnits))) to "no longer puts a search bar in the header"),
        )
        for ((reason, case) in cases) {
            val (swapped, message) = case
            val context = PatchContexts.of(ExtensionDex.classes() + classes.map { if (it.type == page.type) swapped else it })
            val warnings = PatchLogCapture.warnings { hideSearchHistoryPatch.execute(context) }
            assertEquals("$reason: $warnings", 1, warnings.size)
            assertTrue("$reason: ${warnings.single()}", warnings.single().contains("Blank Search page left out"))
            assertTrue("$reason left out for another reason: ${warnings.single()}", warnings.single().contains(message))
            assertTrue("$reason left a hook on the page", context.mutableClassDefBy(page.type).methods.none { method ->
                method.calls().any { it.definingClass == INTERFACE_CONTROLS }
            })
            assertFlag(context, "searchLanding", false)
            assertFlag(context, "searchHistory", true)
        }
    }

    @Test fun `the bottom bar offers every press to the extension and returns only when it was taken`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.single { it.type == BOTTOM_BAR }.methods.single { it.name == "onClick" }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideNavigationButtonsPatch.execute(context)
            assertFlag(context, "searchKeyboard", true)
            val click = context.mutable(stock).implementation!!
            val hook = click.instructions[0]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(build.name, SEARCH_TAB_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the bar and the tab", click.registerCount - 2, (hook as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 2, hook.registerCount)
            assertEquals(build.name, listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID),
                click.instructions.subList(1, 4).map { it.opcode })
            val branch = click.instructions[2] as BuilderOffsetInstruction
            assertTrue("${build.name}: a press left alone runs Pinterest's handler from its start",
                branch.target.location.index == 4)
            assertEquals(build.name, stock.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                click.instructions.drop(4).map { it.opcode }.filter { it != Opcode.NOP })
            val stub = context.mutableClassDefBy(INTERFACE_CONTROLS).methods.single { it.name == "currentLocation" }
            assertEquals("${build.name}: the stub reads the screen the way the handler does",
                listOf(BOTTOM_BAR, "Lcom/pinterest/navigation/Navigation;"), stub.calls().map { it.definingClass })
        }
    }

    @Test fun `a bottom bar with no click handler keeps the navigation switches and the plain Search press`() {
        val build = Fixtures.declaredBuilds().last()
        val context = PatchContexts.of(ExtensionDex.classes() + read(build))
        context.mutableClassDefBy(BOTTOM_BAR).methods.removeAll { it.name == "onClick" }
        val warnings = PatchLogCapture.warnings { hideNavigationButtonsPatch.execute(context) }
        // The Messages tab opens its screen with the call that handler makes, so it stays out too.
        assertEquals(warnings.toString(), 2, warnings.size)
        assertTrue(warnings[0], warnings[0].contains("Second Search tap left out"))
        assertTrue(warnings[1], warnings[1].contains("Messages tab left out"))
        assertFlag(context, "searchKeyboard", false)
        assertFlag(context, "messagesTab", false)
        assertFlag(context, "navigationButtons", true)
    }

    /** The overflow sheet's location and the fragment it names, which the shared slice leaves out. */
    private fun pinSheetClasses(build: File): List<ClassDef> {
        val location = FixtureDex.classes(build, setOf(PIN_SHEET_LOCATION)).values.single()
        val fragment = location.methods.filter { it.name == "<init>" }.flatMap { it.instructions() }
            .filter { it.opcode == Opcode.CONST_CLASS }.map { (it as ReferenceInstruction).reference.toString() }
            .distinct().single()
        return listOf(location, FixtureDex.classes(build, setOf(fragment)).values.single())
    }

    @Test fun `the pin menu folds picked rows as it measures and the overflow sheet hands over its view first`() {
        for (build in Fixtures.declaredBuilds()) {
            val sheet = pinSheetClasses(build)
            val classes = (read(build) + sheet).associateBy { it.type }.values.toList()
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val warnings = PatchLogCapture.warnings { hidePinMenuItemsPatch.execute(context) }
            assertEquals(warnings.toString(), 0, warnings.size)
            assertFlag(context, "pinMenuRows", true)
            val menuType = context.classDefBy(PIN_MENU).fields.single { it.name == "modalView" }.type
            val measure = context.mutableClassDefBy(menuType).methods.single { it.name == "onMeasure" }.implementation!!
            val refresh = measure.instructions.first()
            assertEquals(build.name, "$INTERFACE_CONTROLS->pinMenuRows(Landroid/view/View;)V",
                (refresh as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the menu itself", measure.registerCount - 3,
                (refresh as RegisterRangeInstruction).startRegister)
            val built = context.mutableClassDefBy(sheet.last().type).methods
                .single { it.name == "onViewCreated" && it.parameterTypes.size == 2 }.implementation!!
            val handOver = built.instructions.first()
            assertEquals(build.name, PIN_MENU_SHEET_HOOK, (handOver as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the sheet's view", built.registerCount - 2,
                (handOver as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, handOver.registerCount)
        }
    }

    @Test fun `an overflow sheet it cannot read leaves the row picker out and keeps the other pin menu switches`() {
        val build = Fixtures.declaredBuilds().last()
        val sheet = pinSheetClasses(build)
        val context = PatchContexts.of(ExtensionDex.classes() + (read(build) + sheet).associateBy { it.type }.values.toList())
        context.mutableClassDefBy(sheet.last().type).methods.removeAll { it.name == "onViewCreated" }
        val warnings = PatchLogCapture.warnings { hidePinMenuItemsPatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("Hide pin menu rows left out"))
        assertFlag(context, "pinMenuRows", false)
        assertFlag(context, "pinMenuItems", true)
        val menuType = context.classDefBy(PIN_MENU).fields.single { it.name == "modalView" }.type
        assertFalse("no half-installed hook", context.mutableClassDefBy(menuType).methods.any { it.name == "onMeasure" })
    }

    private fun asksForAssistant(method: Method) = method.returnType == "Z" && method.parameterTypes.isEmpty() &&
        !AccessFlags.STATIC.isSet(method.accessFlags) && "ai_fwd_android_assistant_ask_mode" in method.strings()

    @Test fun `a comments module without its photo strip keeps the preview switch and says the photos stay`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val module = classes.filter { it.isCommentsModule() }.single { it.fields.any { field -> field.type == COMMENT_PREVIEW } }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            context.mutableClassDefBy(module.type).fields.removeAll { it.type == COMMENTS_IMAGES }
            val warnings = PatchLogCapture.warnings { hideCommentsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue("${build.name}: $warnings", warnings.single().contains("Hide comment previews leaves comment photos"))
            assertFlag(context, "comments", true)
            assertFlag(context, "commentPreviews", true)
            assertTrue("${build.name}: the photo strip got a hook anyway", context.mutableClassDefBy(COMMENTS_IMAGES).methods
                .none { method -> method.calls().any { it.definingClass == UI_HOOKS } })
        }
    }

    @Test fun `the Assistant's availability answers no only when the switch says so and keeps its own body`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = classes.flatMap { it.methods }.single { asksForAssistant(it) }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideAssistantPatch.execute(context)
            assertFlag(context, "hideAssistant", true)
            assertFlag(context, "assistantEntries", true)
            val body = context.mutableClassDefBy(stock.definingClass).methods.single { asksForAssistant(it) }.instructions()
            assertEquals("${build.name}: the guard's shape",
                listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN), body.take(5).map { it.opcode })
            val hook = (body[0] as ReferenceInstruction).reference as MethodReference
            assertEquals("${build.name}: the hook", UI_HOOKS to "hideAssistant", hook.definingClass to hook.name)
            assertEquals("${build.name}: the enabled branch answers no", 0, (body[3] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals("${build.name}: the rest is Pinterest's own check", stock.instructions().map { it.opcode }, body.drop(5).map { it.opcode })
        }
    }

    @Test fun `AI tips stay with Pinterest once nothing but the experiment list names theirs`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build).map { owner ->
                if (owner.methods.none { AI_TIPS_EXPERIMENT in it.strings() }) owner
                else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                    owner.fields, owner.methods.filterNot { it.name != "<clinit>" && AI_TIPS_EXPERIMENT in it.strings() })
            }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            hideAssistantPatch.execute(context)
            assertFlag(context, "aiTips", false)
            assertFlag(context, "assistantEntries", true)
            assertFlag(context, "hideAssistant", true)
        }
    }

    @Test fun `the search bar goes back up only while Pinterest checks the tests that move it down`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            for (experiment in BOTTOM_SEARCH_EXPERIMENTS) {
                assertTrue("${build.name}: nothing checks $experiment", classes.any { owner ->
                    owner.methods.any { it.name != "<clinit>" && experiment in it.strings() } })
            }
            val finished = classes.map { owner ->
                fun moves(method: Method) = method.name != "<clinit>" && BOTTOM_SEARCH_EXPERIMENTS.any { it in method.strings() }
                if (owner.methods.none(::moves)) owner
                else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                    owner.fields, owner.methods.filterNot(::moves))
            }
            val context = PatchContexts.of(ExtensionDex.classes() + finished)
            hideNavigationButtonsPatch.execute(context)
            assertFlag(context, "searchBarTop", false)
            assertFlag(context, "navigationButtons", true)
            assertFlag(context, "hideNavigationButtons", true)
        }
    }

    @Test fun `a second Assistant availability check refuses before any change`() {
        val classes = read(Fixtures.declaredBuilds().first())
        val owner = classes.single { candidate -> candidate.methods.any { asksForAssistant(it) } }
        val stock = owner.methods.single { asksForAssistant(it) }
        val twin = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
            owner.fields, owner.methods.toList() + ImmutableMethod(owner.type, stock.name + "Twin", listOf(), "Z", stock.accessFlags, null, null,
                ImmutableMethodImplementation.of(stock.implementation)))
        val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != owner.type } + twin)
        val refused = assertThrows(PatchException::class.java) { hideAssistantPatch.execute(context) }
        assertTrue(refused.message, refused.message.orEmpty().contains("Assistant availability"))
        assertFlag(context, "hideAssistant", false)
        assertFlag(context, "assistantEntries", false)
    }

    /** The observers that read the newest image's path and age to spot a screenshot file. */
    private fun photosWatchers(classes: List<ClassDef>) = classes.filter { it.superclass == CONTENT_OBSERVER }
        .flatMap { owner -> owner.methods.filter { it.name == "onChange" && "date_added" in it.strings() && "_data" in it.strings() } }

    /** Android 14's callbacks, then every bus handler for the event the photos watchers post. */
    private fun screenshotListeners(classes: List<ClassDef>): List<Method> {
        val events = photosWatchers(classes).flatMap { it.instructions() }.filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { (it as ReferenceInstruction).reference.toString() }.toSet()
        return classes.filter { SCREEN_CAPTURE_CALLBACK in it.interfaces }.flatMap { owner -> owner.methods.filter { it.name == "onScreenCaptured" } } +
            classes.flatMap { owner -> owner.methods.filter { it.name == "onEventMainThread" && it.parameterTypes.size == 1 &&
                it.parameterTypes.single().toString() in events } }
    }

    @Test fun `a pin closeup's screenshot callback and every screenshot event handler return at once only when the switch says so`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val stock = screenshotListeners(classes)
            // 14.44.0: the one callback lambda, then Home, both pin closeups, boards and two Pear screens (dex probe 2026-11-14).
            assertEquals("${build.name}: one screen capture callback and six screenshot event handlers", 7, stock.size)
            val watchers = photosWatchers(classes)
            assertEquals("${build.name}: Pinterest's watcher and the merged observer's screenshot case", 2, watchers.size)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val warnings = PatchLogCapture.warnings { hideScreenshotSharePatch.execute(context) }
            assertEquals("${build.name} warnings", emptyList<String>(), warnings)
            for (listener in stock) {
                val body = context.mutable(listener).instructions()
                val where = "${build.name}: ${listener.definingClass}->${listener.name}"
                assertEquals("$where, the guard's shape", listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID),
                    body.take(4).map { it.opcode })
                assertEquals("$where, the hook", SCREENSHOT_HOOK, (body[0] as ReferenceInstruction).reference.toString())
                // A switch payload has to start on an even code unit, so the guard can add a NOP pad in front of it.
                assertEquals("$where, the rest is Pinterest's own", listener.instructions().map { it.opcode }.filter { it != Opcode.NOP },
                    body.drop(4).map { it.opcode }.filter { it != Opcode.NOP })
            }
            // The merged observer's other cases serve unrelated observers, so no watcher is touched.
            for (watcher in watchers) assertEquals("${build.name}: ${watcher.definingClass} stays Pinterest's own",
                watcher.instructions().map { it.opcode }, context.mutable(watcher).instructions().map { it.opcode })
        }
    }

    @Test fun `a build without the screen capture callback keeps the other screenshot listeners and names the one it lacks`() {
        val classes = read(Fixtures.declaredBuilds().first()).filter { SCREEN_CAPTURE_CALLBACK !in it.interfaces }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        val warnings = PatchLogCapture.warnings { hideScreenshotSharePatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("screen capture callback"))
        assertFlag(context, "hideScreenshotShare", true)
        assertFlag(context, "screenshotShare", true)
        val handlers = screenshotListeners(classes)
        assertEquals(6, handlers.size)
        for (handler in handlers) assertEquals("${handler.definingClass}", SCREENSHOT_HOOK,
            (context.mutable(handler).instructions()[0] as ReferenceInstruction).reference.toString())
    }

    @Test fun `a build whose screenshot event has no handler keeps the callback and names what it lacks`() {
        val full = read(Fixtures.declaredBuilds().first())
        val handlers = screenshotListeners(full).filter { it.name == "onEventMainThread" }.map { it.definingClass }.toSet()
        val classes = full.filter { it.type !in handlers }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        val warnings = PatchLogCapture.warnings { hideScreenshotSharePatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("screenshot event's receivers"))
        assertFlag(context, "hideScreenshotShare", true)
        val callback = screenshotListeners(classes).single()
        assertEquals(SCREENSHOT_HOOK, (context.mutable(callback).instructions()[0] as ReferenceInstruction).reference.toString())
    }

    @Test fun `a screenshot handler with no free register stays as it is and is named, and the rest are still guarded`() {
        val full = read(Fixtures.declaredBuilds().first())
        val event = photosWatchers(full).flatMap { it.instructions() }.filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { (it as ReferenceInstruction).reference.toString() }.toSet().single()
        // An R8 forwarder can be this tight: p0 and the event, with nothing left over for the hook's answer.
        val tight = "Lhush/test/TightScreenshotForwarder;"
        val forwarder = ImmutableClassDef(tight, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", listOf(), null, setOf(), listOf(),
            listOf(ImmutableMethod(tight, "onEventMainThread", listOf(ImmutableMethodParameter(event, null, null)), "V",
                AccessFlags.PUBLIC.value, null, null, ImmutableMethodImplementation(2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null))))
        val classes = full + forwarder
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        val warnings = PatchLogCapture.warnings { hideScreenshotSharePatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.single(), warnings.single().contains("$tight->onEventMainThread"))
        assertFlag(context, "hideScreenshotShare", true)
        assertFlag(context, "screenshotShare", true)
        assertEquals(listOf(Opcode.RETURN_VOID), context.mutable(forwarder.methods.single()).instructions().map { it.opcode })
        val guarded = screenshotListeners(full)
        assertEquals(7, guarded.size)
        for (listener in guarded) assertEquals("${listener.definingClass}", SCREENSHOT_HOOK,
            (context.mutable(listener).instructions()[0] as ReferenceInstruction).reference.toString())
    }

    @Test fun `a missing family status refuses before changing any vendor method`() {
        for ((index, patch) in patches.withIndex()) {
            val context = PatchContexts.of(ExtensionDex.classes())
            val family = flags[index].first
            context.mutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.name == family }
            val failure = assertThrows(PatchException::class.java) { patch.execute(context) }
            assertTrue(failure.message, failure.message.orEmpty().contains(family))
            assertFlag(context, flags[index].second, false)
        }
    }

    @Test fun `an update anchor that no longer comes before Play Core's call refuses with the coroutine untouched`() {
        val classes = read(Fixtures.declaredBuilds().last())
        val owner = classes.single { type -> type.methods.any { "inAppUpdateManager" in it.strings() } }
        val coroutine: (Method) -> Boolean = { "inAppUpdateManager" in it.strings() }
        val playCore = playCoreUpdateClasses(classes)
        val isPrompt: (Instruction) -> Boolean = {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass in playCore
        }
        val manager = owner.methods.single(coroutine).implementation!!.instructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass?.takeIf { it in playCore }
        }
        // Retargeting a call keeps its size, so every branch offset still holds.
        fun retarget(instruction: Instruction, owner: String): Instruction {
            val call = ((instruction as ReferenceInstruction).reference as MethodReference)
            val moved = ImmutableMethodReference(owner, call.name, call.parameterTypes, call.returnType)
            return when (instruction) {
                is FiveRegisterInstruction -> ImmutableInstruction35c(instruction.opcode, instruction.registerCount,
                    instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF,
                    instruction.registerG, moved)
                is RegisterRangeInstruction -> ImmutableInstruction3rc(instruction.opcode, instruction.startRegister,
                    instruction.registerCount, moved)
                else -> throw AssertionError("unexpected call format ${instruction.opcode}")
            }
        }
        // A build that reaches Play Core before it reads the update manager. Branches are relative, so
        // they survive the shift; the try ranges don't, and the patch must refuse before reading them.
        val earlyPrompt = replace(owner, coroutine, keepTries = false) { body ->
            listOf(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                ImmutableMethodReference(manager, "prompt", emptyList(), "V"))) + body
        }
        val noPrompt = replace(owner, coroutine) { body ->
            body.map { if (isPrompt(it)) retarget(it, "Lhush/test/NotPlayCore;") else it }
        }
        for ((reason, changed) in listOf("Play Core called before the anchor" to earlyPrompt, "no Play Core call" to noPrompt)) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes.filter { it.type != owner.type } + changed)
            val failure = assertThrows(reason, PatchException::class.java) { disableUpdateNagPatch.execute(context) }
            assertTrue("$reason: ${failure.message}", failure.message.orEmpty().contains("no longer comes before"))
            assertEquals(reason, 0, context.mutableClassDefBy(owner.type).methods.single(coroutine).calls()
                .count { it.definingClass == UI_HOOKS })
            assertFlag(context, "disableUpdateNag", false)
        }
    }

    @Test fun `a recent-search view the patch can't pin down refuses before any change`() {
        val classes = read(Fixtures.declaredBuilds().last())
        val row = classes.single { it.type == TYPEAHEAD_ROW }
        val pill = classes.single { it.type == RECENT_SEARCH_PILL }
        val face = classes.single { it.type in row.interfaces && it.methods.any { method -> method.parameters() == RECENT_ROW_BIND } }
        val builder = classes.single { owner -> owner.methods.any { it.buildsRecentSearchCell() } }
        val blockType = recentSearchBlockType(classes)
        val block = classes.single { it.type == blockType }
        fun copy(owner: ClassDef, interfaces: List<String> = owner.interfaces, methods: List<Method> = owner.methods.toList()) =
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, interfaces, owner.sourceFile, owner.annotations,
                owner.fields, methods)
        fun measuring(owner: ClassDef) = copy(owner, methods = owner.methods + ImmutableMethod(owner.type, "onMeasure",
            listOf(ImmutableMethodParameter("I", null, null), ImmutableMethodParameter("I", null, null)), "V", AccessFlags.PUBLIC.value,
            null, null, ImmutableMethodImplementation(3, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null)))
        val parameters = RECENT_ROW_BIND.map { ImmutableMethodParameter(it, null, null) }
        val twoBinds = copy(face, methods = face.methods + ImmutableMethod(face.type, "bindAgain", parameters, "V",
            AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value, null, null, null))
        val unshared = copy(pill, interfaces = pill.interfaces - face.type)
        val secondBuilder = "Lhush/test/SecondCellBuilder;"
        val twoBuilders = ImmutableClassDef(secondBuilder, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", listOf(), null, setOf(),
            listOf(), listOf(ImmutableMethod(secondBuilder, "build", listOf(), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null, null, ImmutableMethodImplementation(1, listOf(
                    ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(RECENT_SEARCH_CELL)),
                    ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null))))
        val headless = ImmutableClassDef(block.type, block.accessFlags, block.superclass, block.interfaces, block.sourceFile,
            block.annotations, block.fields.filter { it.type != GESTALT_TEXT }, block.methods)
        fun with(swap: ClassDef) = classes.map { if (it.type == swap.type) swap else it }
        // Each case and the refusal it has to give, so none passes on another check's account.
        val cases = linkedMapOf(
            "no typing-screen row" to (classes - row to "no typing-screen row"),
            "two binds on the row's interface" to (with(twoBinds) to "recent search bind on the row's interface: expected one exact target, found 2"),
            "the pill no longer shares the row's interface" to (with(unshared) to "recent search bind on the row's interface: expected one exact target, found 0"),
            "the row measures itself" to (with(measuring(row)) to "typing-screen row ${row.type} measures itself"),
            "nothing builds recent-search cells" to (classes - builder to "the method that builds recent-search cells: expected one exact target, found 0"),
            "two methods build recent-search cells" to (classes + twoBuilders to "the method that builds recent-search cells: expected one exact target, found 2"),
            "the block measures itself" to (with(measuring(block)) to "recent searches block ${block.type} measures itself"),
            "the block holds no heading" to (with(headless) to "recent searches block ${block.type} holds no heading text"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(ExtensionDex.classes() + input)
            val refusal = assertThrows(reason, PatchException::class.java) { hideSearchHistoryPatch.execute(context) }
            assertTrue("$reason refused for another reason: ${refusal.message}", refusal.message.orEmpty().contains(message))
            for (type in SEARCH_HISTORY_VIEWS + TYPEAHEAD_ROW + block.type) {
                if (input.none { it.type == type }) continue
                assertTrue("$reason left a hook in $type", context.mutableClassDefBy(type).methods.none { method ->
                    method.calls().any { it.definingClass == UI_HOOKS }
                })
            }
            assertFlag(context, "hideSearchHistory", false)
            assertFlag(context, "searchHistory", false)
            assertFlag(context, "recentSearchRows", false)
            assertFlag(context, "recentSearchHeading", false)
        }
    }

    @Test fun `a list on a class that isn't a view doesn't count as the recent searches block`() {
        val classes = read(Fixtures.declaredBuilds().last())
        val blockType = recentSearchBlockType(classes)
        val builder = classes.single { owner -> owner.methods.any { it.buildsRecentSearchCell() } }
        val plain = "Lhush/test/PlainListHolder;"
        val holder = ImmutableClassDef(plain, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", listOf(), null, setOf(),
            listOf(ImmutableField(plain, "list", ARRAY_LIST, AccessFlags.PUBLIC.value, null, setOf(), null)), listOf())
        val reading = replace(builder, { it.buildsRecentSearchCell() }, keepTries = false) { body ->
            listOf(ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, ImmutableFieldReference(plain, "list", ARRAY_LIST))) + body
        }
        val context = PatchContexts.of(ExtensionDex.classes() + classes.map { if (it.type == builder.type) reading else it } + holder)
        hideSearchHistoryPatch.execute(context)
        assertFlag(context, "recentSearchHeading", true)
        assertTrue("the real block folds", context.mutableClassDefBy(blockType).methods.any { method ->
            method.name == "onMeasure" && method.calls().any { it.definingClass == UI_HOOKS }
        })
        assertTrue("the plain list holder is left alone", context.mutableClassDefBy(plain).methods.isEmpty())
    }

    @Test fun `a suggested replies row the patch can't pin down leaves Hide comments in and its own switch out`() {
        val classes = read(Fixtures.declaredBuilds().last())
        val replies = classes.single { it.type == COMMENTS_QUICK_REPLIES }
        fun copy(owner: ClassDef, superclass: String? = owner.superclass, methods: List<Method> = owner.methods.toList()) =
            ImmutableClassDef(owner.type, owner.accessFlags, superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                owner.fields, methods)
        val buildsChips: (Method) -> Boolean = { method ->
            method.instructions().any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == SMALL_PRIMARY_BUTTON
            }
        }
        assertEquals("the row builds its chips in one method", 1, replies.methods.count(buildsChips))
        val secondBuilder = ImmutableMethod(replies.type, "buildAgain", listOf(), "V", AccessFlags.PUBLIC.value, null, null,
            ImmutableMethodImplementation(2, listOf(
                ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(SMALL_PRIMARY_BUTTON)),
                ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null))
        // Each template read, pointed at a field of another name. Same size, so the branches and try ranges hold.
        val untemplated = replace(replies, { true }) { body ->
            body.map { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (field == null || !field.name.startsWith("comment_templates_")) instruction
                else ImmutableInstruction21c(instruction.opcode, (instruction as OneRegisterInstruction).registerA,
                    ImmutableFieldReference(field.definingClass, "unrelated_" + field.name.removePrefix("comment_templates_"), field.type))
            }
        }
        fun with(swap: ClassDef) = classes.map { if (it.type == swap.type) swap else it }
        // Each case and the warning it has to give, so none passes on another check's account.
        val cases = linkedMapOf(
            "no suggested replies row" to (classes - replies to "no suggested replies row"),
            "the row isn't a LinearLayout" to (with(copy(replies, superclass = "Landroid/widget/FrameLayout;")) to
                "builds on Landroid/widget/FrameLayout;"),
            "nothing builds the chips" to (with(copy(replies, methods = replies.methods.filterNot(buildsChips))) to
                "the suggested replies chip builder: expected one exact target, found 0"),
            "two methods build chips" to (with(copy(replies, methods = replies.methods + secondBuilder)) to
                "the suggested replies chip builder: expected one exact target, found 2"),
            "no comment template strings" to (with(untemplated) to "reads no comment_templates_ strings"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(ExtensionDex.classes() + input)
            val warnings = PatchLogCapture.warnings { hideCommentsPatch.execute(context) }
            assertEquals("$reason: $warnings", 1, warnings.size)
            assertTrue("$reason warned for another reason: $warnings", warnings.single().contains(message))
            assertTrue("$reason: $warnings", warnings.single().endsWith("Hide suggested replies isn't in this build."))
            if (input.any { it.type == COMMENTS_QUICK_REPLIES }) {
                assertTrue("$reason left a hook in the suggested replies row", context.mutableClassDefBy(COMMENTS_QUICK_REPLIES).methods
                    .none { method -> method.calls().any { it.definingClass == UI_HOOKS } })
            }
            val stays = input.filter { it.isCommentsModule() }.map { module ->
                module.type to if (module.fields.any { it.type == COMMENT_PREVIEW }) "commentsMeasureSpec" else "commentPreviewsMeasureSpec"
            } + listOf(COMMENT_PREVIEW to "commentPreviewsMeasureSpec", COMMENTS_IMAGES to "commentPreviewsMeasureSpec")
            for ((type, hook) in stays) {
                assertTrue("$reason took $hook out of $type with it", context.mutableClassDefBy(type).methods.any { method ->
                    method.name == "onMeasure" && method.calls().any { it.definingClass == UI_HOOKS && it.name == hook }
                })
            }
            assertFlag(context, "hideComments", true)
            assertFlag(context, "comments", true)
            assertFlag(context, "commentPreviews", true)
            assertFlag(context, "suggestedReplies", false)
        }
    }

    /** The view whose ArrayList the one method building the search page's recent-search cells reads. */
    private fun recentSearchBlockType(classes: List<ClassDef>) = classes.flatMap { it.methods }.single { it.buildsRecentSearchCell() }
        .fields().filter { it.type == ARRAY_LIST }.map { it.definingClass }.distinct().single()

    private fun Method.buildsRecentSearchCell() = definingClass != RECENT_SEARCH_CELL && instructions().any {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == RECENT_SEARCH_CELL
    }

    private fun replace(owner: ClassDef, which: (Method) -> Boolean, keepTries: Boolean = true,
                        change: (List<Instruction>) -> List<Instruction>) =
        ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
            owner.annotations, owner.fields, owner.methods.map { method ->
                val implementation = method.implementation
                if (!which(method) || implementation == null) method else ImmutableMethod(method.definingClass, method.name,
                    method.parameters, method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions,
                    ImmutableMethodImplementation(implementation.registerCount, change(implementation.instructions.toList()),
                        if (keepTries) implementation.tryBlocks else null, null))
            })

    /** The classes naming Play Core's update check line, as the patch finds them. */
    private fun playCoreUpdateClasses(classes: List<ClassDef>): Set<String> =
        classes.filter { owner -> owner.methods.any { PLAY_CORE_UPDATE_CHECK in it.strings() } }.mapTo(mutableSetOf()) { it.type }

    private fun read(build: File): List<ClassDef> {
        val anchors = setOf("sg_android_new_screenshot_api_14", "ai_fwd_android_assistant_ask_mode", "BottomNavTabModel(type=",
            "BottomNavBar tab insertion out of range", "confirmEmailButton", "inAppUpdateManager", PLAY_CORE_UPDATE_CHECK,
            "unifiedCommentsModulePresenterFactory", "CommentsZone(isVisible=", INBOX_UPDATES_FEED, ONE_BAR_MODULES,
            TRANSPARENT_NAV_EXPERIMENT, EXPERIMENT_ACTIVATED, AI_TIPS_EXPERIMENT, SECTION_PICKER_STATE, PENDING_TAB_KEPT) +
            BOTTOM_SEARCH_EXPERIMENTS
        val required = (SEARCH_HISTORY_VIEWS + TYPEAHEAD_ROW + COMMENT_PREVIEW + COMMENTS_IMAGES + COMMENTS_QUICK_REPLIES + HEADER_BAR + BOTTOM_BAR +
            BLUR_VIEW + PIN_MENU + "Lcom/pinterest/activity/pin/view/modules/PinCloseupVideoModule;" +
            BOARD_TOOL_BAR + PROFILE_PILL + PROFILE_FILTER_BAR + BOARD_HEADER_IMAGE + TOAST_CONTAINER + TAB_LAYOUT +
            GESTALT_BUTTON + SEARCH_GUIDE + GESTALT_INDICATOR + PIN_PAGES + SEARCH_RESULTS).toSet()
        val found = mutableMapOf<String, ClassDef>()
        // Every class with a section adder, kept below only when it holds the Updates feed.
        val adders = mutableListOf<ClassDef>()
        FixtureDex.forEach(build) { dex ->
            for (owner in dex.classes) {
                if (owner.methods.any { it.name == INBOX_ADD_SECTIONS }) adders += ImmutableClassDef.of(owner)
                val match = owner.type in required || owner.isCommentsModule() || owner.methods.any { it.buildsRecentSearchCell() } ||
                    SCREEN_CAPTURE_CALLBACK in owner.interfaces || owner.superclass == CONTENT_OBSERVER ||
                    owner.methods.any { it.name == "onEventMainThread" } ||
                    (owner.superclass == "Ljava/lang/Enum;" && owner.fields.map { it.name }
                        .containsAll(listOf("HOME", "PROFILE", "CREATE", "NOTIFICATIONS"))) ||
                    owner.methods.any { method -> method.strings().any { it in anchors } ||
                        method.fields().any { it.name in FILTERABLE_PIN_MENU_TITLES ||
                            it.name == "email_verification_reminder_title" || it.name == COMMENTS_SCREEN_ID ||
                            it.name == PIN_MENU_CARD || it.name == PIN_DETAILS_SHEET || it.name == GREETING_ROW ||
                            it.name == SEARCH_LANDING_ID || it.name == HOME_TABS_ID || it.name == SEARCH_BUBBLE_FILL ||
                            it.definingClass == SETTINGS_PROFILE_PREVIEW && it.type == CARD_VIEW ||
                            it.name == GESTALT_SHEET_COORDINATOR || it.name == LEGO_CLOSE_STICKY ||
                            it.name == CREATOR_HUB_TEXT || it.name == BAR_NAMES_FEATURE ||
                            method.name == "<init>" && it.name == BOARD_SUGGESTIONS_LAYOUT } }
                if (match) found[owner.type] = ImmutableClassDef.of(owner)
            }
        }
        // The Inbox presenter is the section adder holding the Updates feed, found above by its endpoint.
        val feeds = found.values.filter { owner -> owner.methods.any { it.name == "<init>" && INBOX_UPDATES_FEED in it.strings() } }
            .map { it.type }.toSet()
        adders.filter { owner -> owner.fields.any { it.type in feeds } }.forEach { found[it.type] = it }
        // The event the photos watchers post, which No screenshot share menu checks is Pinterest's own class.
        found += FixtureDex.classes(build, photosWatchers(found.values.toList()).flatMap { it.instructions() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }.map { (it as ReferenceInstruction).reference.toString() }
            .toSet() - found.keys)
        // The greeting header's ids class, which Hide navigation buttons checks for Create's id.
        found += FixtureDex.classes(build, found.values.flatMap { it.methods }.flatMap { it.fields() }
            .filter { it.name == GREETING_NEWSHUB }.map { it.definingClass }.toSet() - found.keys)
        // The bottom bar's interface, which Opening tab asks where a tab sits.
        found += FixtureDex.classes(build, found[BOTTOM_BAR]?.interfaces.orEmpty().toSet() - found.keys)
        // What the Messages tab reads off the bottom bar, its Inbox tab and the screens it can open.
        for (owner in bottomBarClasses(build)) found.putIfAbsent(owner.type, owner)
        // The interfaces the typing-screen row shares with the recent-search pill name its recent search bind.
        found += FixtureDex.classes(build, listOfNotNull(found[TYPEAHEAD_ROW], found[RECENT_SEARCH_PILL])
            .flatMap { it.interfaces }.toSet() - found.keys)
        // The parser every reader of the row under the search bar calls, which Hide suggested searches hooks.
        found += FixtureDex.classes(build, found.values.flatMap { it.methods }.filter { ONE_BAR_MODULES in it.strings() }
            .flatMap { it.instructions() }.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter { it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.size == 1 }.map { it.definingClass }
            .toSet() - found.keys)
        // The search page's Recent searches block is the view whose cell list the cell builder reads.
        found += FixtureDex.classes(build, found.values.flatMap { it.methods }.filter { it.buildsRecentSearchCell() }
            .flatMap { it.fields() }.filter { it.type == ARRAY_LIST }.map { it.definingClass }.toSet() - found.keys)
        // The Save to sheet, which Black Save to sheet hands over.
        boardPickerClasses(build).forEach { (type, owner) -> found.putIfAbsent(type, owner) }
        // Include every application superclass so final inherited methods are checked before an override is added.
        // The sheet a pin's menu is built into comes along too, so the patch can tell it's a view.
        val sheets = found[PIN_MENU]?.methods?.filter { it.name == "createModalView" }?.map { it.returnType }.orEmpty()
        var parents = (found.values.mapNotNull { it.superclass } + sheets).toSet() - found.keys
        while (parents.isNotEmpty()) {
            val loaded = FixtureDex.classes(build, parents)
            found += loaded
            parents = loaded.values.mapNotNull { it.superclass }.toSet() - found.keys
        }
        assertFalse("${build.name}: no vendor targets", found.isEmpty())
        return found.values.toList()
    }

    /** Each hook gets the original view and a separate value; one register twice means a scratch replaced the view. */
    private fun assertDistinctArguments(what: String, body: List<Instruction>, hook: String) {
        val sites = body.filter { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.let { it.definingClass == INTERFACE_CONTROLS && it.name == hook } == true
        }
        assertTrue("$what: no $hook call", sites.isNotEmpty())
        for (site in sites) {
            val call = site as FiveRegisterInstruction
            assertTrue("$what: $hook passes v${call.registerC} twice", call.registerC != call.registerD)
        }
    }

    private fun assertFlag(context: TestPatchContext, name: String, enabled: Boolean) {
        val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.instructions().first()
        assertEquals(name, Opcode.CONST_4, first.opcode)
        assertEquals(name, if (enabled) 1 else 0, (first as NarrowLiteralInstruction).narrowLiteral)
    }
}
