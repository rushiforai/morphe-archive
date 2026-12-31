/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.folders

import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

internal const val FOLDER_TABS = "$EXTENSION_PACKAGE/misc/FolderTabs;"
internal const val MAIN_UNREAD = "Lorg/telegram/messenger/MessagesStorage;->getMainUnreadCount()I"
/** The field 13.2's R8 reads in place of the getMainUnreadCount() it inlined. */
internal const val MAIN_UNREAD_FIELD = "Lorg/telegram/messenger/MessagesStorage;->mainUnreadCount:I"
internal fun isMainUnread(ref: String?) = ref == MAIN_UNREAD || ref == MAIN_UNREAD_FIELD
internal const val FILTER_UNREAD = "Lorg/telegram/messenger/MessagesController\$DialogFilter;->unreadCount:I"
private const val FILTERS = "Lorg/telegram/messenger/MessagesController;->getDialogFilters()Ljava/util/ArrayList;"

@Suppress("unused")
val hideFolderCountersPatch = bytecodePatch(
    name = "Hide folder tab counters",
    description = "Hides the unread count on each folder tab above the chat list, for a calmer look. A second switch, " +
        "Open a folder at launch, opens the chat list on a folder you pick instead of All Chats. Both start off. Turn " +
        "them on in HushTelegram settings > Chat list.",
    default = true,
) {
    category("Chats")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val counter = resolveHideFolderCounters()
        requireLaunchFolderRuntime()
        requireTabIconsRuntime()
        requireBottomTabsRuntime()
        // The folder at launch switch rides along while the catalog is held. A build without its shape
        // keeps the counters and leaves the switch out.
        val launch = resolveLaunchFolder()
        // Assembled on a copy first, so a refusal leaves the app untouched.
        insertCounterAnswer(MutableMethod(ImmutableMethod.of(counter)))
        // The runtime's stubs before anything of Telegram's changes. Nothing calls them until the pick
        // is in and its flag is on, so one that doesn't build leaves the switch out, not the patch.
        val missing = launch.missing ?: try {
            writeLaunchFolderStubs(launch.refs!!)
            null
        } catch (failed: Exception) {
            "the folder pick's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
        }
        // Hide All Chats builds on the folder pick, and a build without its shape leaves only that switch out.
        requireAllChatsRuntime()
        val allChats = if (missing == null) resolveAllChats(launch) else null
        val shown = allChats?.let {
            it.missing ?: try {
                writeAllChatsStubs(launch.refs!!, it.refs!!)
                null
            } catch (failed: Exception) {
                "the tabs without All Chats' stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        } ?: missing
        // Hidden chats ride along the same way, each switch left out on its own.
        requireHiddenChatsRuntime()
        val hidden = resolveHiddenChats()
        val unhidden = hidden.missing ?: try {
            writeHiddenChatsStubs(hidden.sort!!.toString())
            null
        } catch (failed: Exception) {
            "the hidden chats' stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
        }
        // The long press item rides on the hiding, and a menu without its shape leaves only the item out.
        val menu = if (unhidden == null) resolveHideMenu() else null
        val noMenu = menu?.let {
            it.missing ?: try {
                writeHideMenuStubs(it.refs!!)
                null
            } catch (failed: Exception) {
                "the long press item's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        // So do the unread counts, which leave the hidden chats out or count them all as before.
        val counts = if (unhidden == null) resolveUnreadCounts() else null
        val uncounted = counts?.let {
            it.missing ?: try {
                writeRecountStub()
                null
            } catch (failed: Exception) {
                "the unread counts' stub doesn't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        // The date order rides on the same sort hook, and a build that can't give it its stubs leaves only it out.
        val noSort = if (unhidden == null) try {
            requireChatSortRuntime()
            writeChatSortStubs()
            null
        } catch (failed: Exception) {
            "the date order's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
        } else null
        // So does the passcode that hidden chats can ask for, which reads Telegram's own passcode state.
        val noPasscode = if (unhidden == null) try {
            requireAppPasscodeRuntime()
            writeAppPasscodeStubs()
            null
        } catch (failed: Exception) {
            "the app passcode's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
        } else null
        // And the Administrators row, which asks Telegram whether a chat is one you manage.
        val noAdmins = if (unhidden == null) try {
            requireAdminChatsRuntime()
            writeAdminChatsStubs()
            null
        } catch (failed: Exception) {
            "the Administrators filter's stub doesn't build (${failed.javaClass.simpleName}: ${failed.message})"
        } else null
        // And the account hider, which turns each account list's signed-in questions over to the extension.
        val accounts = if (unhidden == null) resolveHiddenAccounts() else null
        val noAccounts = accounts?.let {
            it.missing ?: try {
                writeHiddenAccountsStubs()
                null
            } catch (failed: Exception) {
                "the account hider's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        // And the chat lock, which asks for Telegram's passcode before a locked chat opens. Chats are
        // locked from the long press menu and the question is Telegram's passcode, so it needs both.
        val lock = if (menu != null && noMenu == null && noPasscode == null) resolveChatLock() else null
        val noLock = lock?.let {
            it.missing ?: try {
                writeChatLockStubs(it.refs!!)
                null
            } catch (failed: Exception) {
                "the chat lock's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        // And the locked chat's other screens: its profile, its shared media and a locked forum's topics.
        val screens = if (lock != null && noLock == null) resolveChatLockScreens(lock.refs!!.base) else null
        val noTopics = screens?.topics?.let {
            it.missing ?: try {
                writeTopicsStubs(it)
                null
            } catch (failed: Exception) {
                "the topic list's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        // And search, which leaves a locked chat's messages out of what it finds in every chat.
        val search = if (lock != null && noLock == null) resolveChatSearchLists() else null
        val noSearch = search?.takeIf { it.sites.isNotEmpty() }?.let {
            try {
                writeChatSearchStubs()
                null
            } catch (failed: Exception) {
                "the search's stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
        }
        insertCounterAnswer(counter)
        enableStatus("hideFolderCounters")
        if (missing == null) {
            // Ahead of the folder pick, whose instruction would move the later indices.
            if (shown == null) {
                allChats!!.apply()
                enableCapability("hideAllChats")
            } else {
                patchLog.warning("Hide folder tab counters: $shown. The patch goes on without hiding All Chats.")
            }
            launch.apply()
            enableCapability("launchFolder")
            if (launch.refs!!.range != null) enableCapability("fitTabs")
            // The tab icons ride on the same strip, where it makes a tab and where a tab takes a new title.
            val icons = resolveTabIcons(launch.refs!!.tabs.substringBefore("->"))
            val noIcons = icons.missing ?: try {
                writeTabIconsStubs(icons)
                null
            } catch (failed: Exception) {
                "the folder tab icons' stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
            if (noIcons == null) {
                icons.apply()
                enableCapability("tabIcons")
            } else {
                patchLog.warning("Hide folder tab counters: $noIcons. The patch goes on without folder tab icons.")
            }
            // Moving the strip above the bottom bar rides on it too, and a chat list without the shape keeps it on top.
            val bottom = resolveBottomTabs(launch.refs!!)
            val notMoved = bottom.missing ?: try {
                writeBottomTabsStubs(bottom.refs!!)
                null
            } catch (failed: Exception) {
                "the moved folder tabs' stubs don't build (${failed.javaClass.simpleName}: ${failed.message})"
            }
            if (notMoved == null) {
                bottom.apply()
                enableCapability("bottomTabs")
            } else {
                patchLog.warning("Hide folder tab counters: $notMoved. The patch goes on without moving the folder tabs.")
            }
            if (launch.refs!!.scrollTo == null) {
                patchLog.warning("Hide folder tab counters: the folder tabs can't be scrolled. A picked folder past the screen's edge opens out of view.")
            }
        } else {
            patchLog.warning("Hide folder tab counters: $missing. The patch goes on without opening a folder at launch.")
        }
        if (unhidden == null) {
            hidden.apply()
            enableCapability("hiddenChats")
            hidden.pinGaps.forEach { patchLog.warning("Hide folder tab counters: $it. Hidden chats go on, with that pin gap left open.") }
            val pickers = resolveHiddenPickers()
            pickers.apply()
            pickers.gaps.forEach { patchLog.warning("Hide folder tab counters: $it. Hidden chats go on, listed in that picker.") }
            if (noPasscode == null) {
                enableCapability("hiddenPasscode")
            } else {
                patchLog.warning("Hide folder tab counters: $noPasscode. Hidden chats go on without the passcode switch.")
            }
            if (noAdmins == null) {
                enableCapability("adminChats")
            } else {
                patchLog.warning("Hide folder tab counters: $noAdmins. Hidden chats go on without the Administrators row.")
            }
            if (noAccounts == null) {
                accounts?.plan?.let { applyHiddenAccounts(it) }
                if (accounts != null) enableCapability("hiddenAccounts")
            } else {
                patchLog.warning("Hide folder tab counters: $noAccounts. Hidden chats go on without Hide accounts.")
            }
            if (noSort == null) {
                enableCapability("sortByDate")
            } else {
                patchLog.warning("Hide folder tab counters: $noSort. Hidden chats go on without Sort chats by date.")
            }
            if (noMenu == null) {
                menu!!.apply()
                enableCapability("chatListMenu")
                // Without the passcode switch there's nothing to ask, and its warning says so already.
                if (lock != null && noLock == null) {
                    lock.apply()
                    enableCapability("chatLock")
                    for (gate in listOf(screens!!.profile, screens.media)) {
                        if (gate.missing == null) {
                            gate.apply()
                        } else {
                            patchLog.warning("Hide folder tab counters: ${gate.missing}. Lock picked chats goes on without asking before ${gate.what} opens.")
                        }
                    }
                    if (noTopics == null) {
                        screens.topics.apply()
                    } else {
                        patchLog.warning("Hide folder tab counters: $noTopics. Lock picked chats goes on without asking before a locked forum's topics open.")
                    }
                    if (noSearch == null) {
                        search!!.apply()
                        for (gap in search.gaps) {
                            patchLog.warning("Hide folder tab counters: ${gap.why}. Lock picked chats goes on, and ${gap.part} can still show a locked chat's messages.")
                        }
                    } else {
                        patchLog.warning("Hide folder tab counters: $noSearch. Lock picked chats goes on, and search can still show a locked chat's messages.")
                    }
                } else if (noLock != null) {
                    patchLog.warning("Hide folder tab counters: $noLock. Hidden chats go on without Lock picked chats.")
                }
            } else {
                patchLog.warning("Hide folder tab counters: $noMenu. Hidden chats go on without Hide from chat list in the long press menu.")
            }
            if (uncounted == null) {
                counts!!.apply()
                enableCapability("hiddenUnread")
            } else {
                patchLog.warning("Hide folder tab counters: $uncounted. Hidden chats go on with their unread counts.")
            }
        } else {
            patchLog.warning("Hide folder tab counters: $unhidden. The patch goes on without hiding chats.")
        }
        // The avatar size touches only the chat row's layout, so it stands alone: found, assembled on a
        // copy, its stubs built, and only then Telegram's layout changed.
        val unsized = try {
            val avatar = resolveChatListAvatar()
            avatar.apply(MutableMethod(ImmutableMethod.of(avatar.method)))
            writeChatListAvatarStubs(avatar)
            avatar.apply()
            null
        } catch (failed: Exception) {
            "the chat list's avatar size doesn't fit (${failed.javaClass.simpleName}: ${failed.message})"
        }
        if (unsized == null) {
            enableCapability("chatListAvatar")
        } else {
            patchLog.warning("Hide folder tab counters: $unsized. The patch goes on without Change avatar size.")
        }
        // Saved Messages on its media (#103) asks the extension at the chat list's two reads of View as Chats.
        val (savedMedia, noSavedMedia) = resolveSavedMediaFirst()
        if (savedMedia != null) {
            savedMedia.apply()
            enableCapability("savedMediaFirst")
        } else {
            patchLog.warning("Hide folder tab counters: $noSavedMedia. The patch goes on without Open Saved Messages on its media.")
        }
    }
}

/** The extension answers first, and a yes counts zero, which the tab draws as no badge. */
internal fun insertCounterAnswer(target: MutableMethod) {
    target.addInstructionsWithLabels(0, """
        invoke-static {}, $FOLDER_TABS->countersHidden()Z
        move-result v0
        if-eqz v0, :hush_stock
        const/4 v0, 0x0
        return v0
    """, ExternalLabel("hush_stock", target.getInstruction(0)))
}

/**
 * The chat list answers the tab strip's question "how many unread in tab N": All Chats from the
 * storage's main count, every other folder from its own unread count.
 */
internal fun BytecodePatchContext.resolveHideFolderCounters(): MutableMethod {
    requireStatusMethod("hideFolderCounters")
    controlHook(FOLDER_TABS, "countersHidden", listOf(), "Z")
    val found = mutableListOf<Pair<String, String>>()
    val mainUnread = Mention.reference(MAIN_UNREAD) or Mention.reference(MAIN_UNREAD_FIELD)
    forEachClassMentioning(Mention.allReferences(listOf(FILTERS, FILTER_UNREAD)) and mainUnread) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "I" && m.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                m.controlBody().map { it.controlRef() }.let { refs -> refs.any(::isMainUnread) && FILTERS in refs && FILTER_UNREAD in refs }
        }.forEach { found += cls.type to ref(it) }
    }
    val (type, wanted) = found.controlSingle("folder tab counter")
    val counter = tgMutableClassDefBy(type).methods.single { ref(it) == wanted }
    controlShape(counter.implementation!!.registerCount >= 3, "the folder tab counter has no register to answer in")
    controlShape(ControlFlow.of(counter).normal.none { 0 in it }, "something jumps back to the start of the folder tab counter")
    return counter
}

private fun ref(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"
