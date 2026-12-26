package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.stockControls
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

/**
 * Every control's contracts and edits, run on the real builds the way its patch runs them. Discovery finding a method
 * doesn't mean its patch-time check takes it: 583's sticker keyboard tab list was found and then refused.
 */
class HookInjectionReplayTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Tag("native") @Test fun everySupportedBuildTakesEveryControlsInjection() {
        val apks = stockApksByProfile()
        // Declaring the control patches fills the registry. An empty one would pass without checking anything.
        assertEquals(ExpectedTotals.REPLAYED_CONTROLS, controlHooks.size)
        val refused = mutableListOf<String>()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val discovered = stockControls(classes)
            // Two controls sharing a method edit the same copy, as they do in the patcher.
            val mutable = HashMap<String, MutableMethod>()
            // The community inbox goes in through its own contract, which CommunityInboxTest replays on these builds.
            for ((key, hooks) in controlHooks) if (key != COMMUNITY_INBOX) {
                try {
                    validateControls(discovered, hooks)
                    val methods = hooks.associateWith { hook ->
                        discovered.getValue(hook).map { mutable.getOrPut(it.hookId()) { MutableMethod(it) } }
                    }
                    // Chat bubbles also flips the extension's capability method, which isn't in a stock APK.
                    if (key == "bubbles") {
                        val keyboard = methods.getValue(BUBBLE_KEYBOARD).single().also { it.validateBubbleKeyboard() }
                        injectNativeBubbles(methods.getValue("bubbles").single(), methods.getValue("bubble_mode").single(),
                            nativeBubbleRoutesMethod(), true)
                        keyboard.injectBubbleKeyboard()
                    } else {
                        injectControl(key, methods)
                    }
                    // The Mark as read button also builds the extension's two builders from this build's recipe.
                    if (key == MARK_READ_BUTTON) {
                        markReadSocketBuilder(markReadStub(), markReadRecipe!!)
                        markReadBuilder(markReadButtonStub(), markReadRecipe!!)
                    }
                    // The message log's Chats button also builds the extension's two stubs from this build's recipe.
                    if (key == MESSAGE_LOG) {
                        val recipe = messageLogButtonRecipe ?: error("no button recipe")
                        messageLogButtonBuilder(logButtonStub(), recipe)
                        messageLogButtonIdReader(logButtonIdStub(), recipe)
                    }
                    // The voice message Save row also builds the extension's stubs from this build's recipe.
                    if (key == SAVE_VOICE_MENU) for (id in SAVE_VOICE_MENU_STUBS) saveVoiceMenuBuilder(saveVoiceMenuStub(id), saveVoiceMenuRecipe!!)
                    // Show Remove contact also builds the extension's removal start from this build's recipe.
                    if (key == REMOVE_CONTACT) removeContactBuilder(removeContactStub(), removeContactRecipe ?: error("no removal recipe"))
                    // Show pinned messages also builds the extension's four stubs from this build's pinned list.
                    if (key == PINNED_BAR) pinnedBarBuilders(pinnedBarRecipe ?: error("no pinned list recipe")) { id -> pinnedBarStub(id) }
                    // Unsend several messages also builds the extension's four stubs from this build's unsend.
                    if (key == UNSEND_MORE) unsendMoreBuilders(unsendMoreRecipe ?: error("no unsend recipe")) { id -> unsendMoreStub(id) }
                    // And Delete messages' Select all builds its two from this build's circle tap.
                    if (key == UNSEND_MORE) unsendPickingBuilders(unsendPickingRecipe ?: error("no picking recipe")) { id -> pinnedBarStub(id) }
                    // Forward several messages also builds the extension's six stubs from this build's forward.
                    if (key == FORWARD_SEVERAL) forwardSeveralBuilders(forwardSeveralRecipe ?: error("no forward recipe")) { id -> forwardSeveralStub(id) }
                    // Auto reply also builds the extension's picture send from this build's media factory.
                    if (key == AUTO_REPLY) {
                        val recipe = autoReplyPictureRecipe ?: error("no picture recipe")
                        autoReplyMessagesBuilder(autoReplyMessagesStub(), recipe)
                        autoReplySendBuilder(autoReplySendStub(), recipe)
                        autoReplyPicturesFlag(autoReplyPicturesStub())
                    }
                    // Scheduled messages also builds the extension's send from this build's notification reply.
                    if (key == SCHEDULED_MESSAGES) {
                        scheduledSendBuilder(scheduledSendStub(), scheduledSendRecipe ?: error("no scheduled send recipe"))
                        scheduledSendsFlag(scheduledSendsStub())
                    }
                    // Keep the search bar also fills the extension's flag check with this build's own.
                    if (key == INBOX_SEARCH_BAR) {
                        searchIconReader(searchIconStub(), searchIconCheck(discovered.getValue(INBOX_SEARCH_BAR)) { type -> classes.firstOrNull { it.type == type } })
                    }
                } catch (error: Exception) {
                    refused += "$code $key: ${error.javaClass.simpleName} ${error.message}"
                }
            }
        }
        assertEquals(emptyList(), refused)
    }
}
