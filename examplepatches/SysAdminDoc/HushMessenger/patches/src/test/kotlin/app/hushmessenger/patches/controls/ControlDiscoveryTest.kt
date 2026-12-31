package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Media viewers' window lock: FLAG_SECURE through Window.addFlags. */
private val SECURE_WINDOW_BODY = """
    const/16 v0, 0x2000
    invoke-virtual {p1, v0}, Landroid/view/Window;->addFlags(I)V
    return-void
""".trimIndent()

private const val LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"

class ControlDiscoveryTest {
    private val originals = mapOf(
        "LX/2UL;" to "InboxSubtabsItemSupplierImplementation\$onSubscribe\$1",
        "LX/Ahp;" to "ConversationTypingContext\$sendActiveStateRunnable\$1",
        "LX/N2h;" to "SecureWindowUtils\$1",
        "LX/1hl;" to "MsysThreadViewFragment",
        "LX/1fs;" to "M4TabNavigationFragment",
        "LX/1hd;" to "ThreadViewFragment",
    )

    private fun completeFixture(): List<MutableClass> {
        val methods = syntheticHooks.filter { it.key !in setOf("unsent_indicator", "delta_unsent", "ai_sticker_cell", "ai_sticker_grid", "screenshot_viewers", COMMUNITY_INBOX, EMOJI_DRAWER, INBOX_SEARCH_BAR, LONGER_NOTES, LONGER_STATUS, EMOJI_SEARCH, TAB_BADGES, FACEBOOK_BADGE, FACEBOOK_PROFILE_HEADER, TAB_CONFIG, TAB_MENU_FLAG, TAB_LABELS, TAB_ICONS, AI_MENTIONS, AI_COMMANDS, AI_SEARCH_HINT, AI_SEARCH_SCREEN_HINT, AI_MENTION_ROWS, AI_SUMMARY, XHE_AUDIO, XHE_TRANSCODE, DISAPPEARING_SWIPE, RECENT_MEDIA, INSTANTS_BUTTON, SAVE_VOICE, SAVE_VOICE_MENU, MESSAGE_ACTIONS, MESSAGE_ACTIONS_MORE, GALLERY_TEMP_FILE, ANALYTICS_UPLOADS, ATTRIBUTION_UPLOADS, AD_EVENTS, DWELL_TRACKING, MQTT_TELEMETRY, LINK_PLAYER, PINNED_CHATS, PIN_ROWS, PIN_ASK, PIN_DROP, PIN_FULL, PIN_LIST, PIN_TIME, HIDDEN_CHAT_LIST, HIDDEN_CHAT_ROW, HIDDEN_CHAT_TAP, CHAT_MENU_ITEMS, PROFILE_MENU_ITEMS, PROFILE_MENU_CALL, NEARBY_SCANS, WIFI_IDENTITY, PHONE_ID_SYNC, PASSKEY_LOGIN, RECOVERY_CODE_ROW, SEARCH_SECTIONS, SEARCH_ITEMS, AI_CHAT_OPEN, STORY_CREATE_TILE, PINNED_BAR, OPEN_CHAT_SOUND, OWN_CHAT_SOUNDS, OWN_CHAT_SOUNDS_PREPARED, OWN_CHAT_SOUNDS_DELIVERED, REACTION_READ, STORY_HOLD, CHAT_PREVIEW, CHAT_PREVIEW_SIZE, INBOX_TYPING, MEDIA_CAPTION, MEDIA_CAPTION_EDITOR, MEDIA_CAPTION_CHAT, MEDIA_CAPTION_DIRECT, MEDIA_CAPTION_RESULT, MEDIA_CAPTION_CHIP, MEDIA_CAPTION_CHIP_SEND, MEDIA_CAPTION_GALLERY, LANDSCAPE_LOCK, LANDSCAPE_MEDIA, BLOCKED_LIST_PICTURES, RESTRICTED_NOTIFY, SHARE_STORY, SHARE_STORY_TARGET, FLOATING_TAB_BAR, TAB_BAR_OVERLAY, TAB_BAR_SCROLL_AWAY, TAB_SWIPE, FLOATING_PILL, AVATAR_SHAPE, STORY_RING, QUIET_CALL_RING, QUIET_CALL_NOTIFICATION, QUIET_MODE, MARK_READ_BAR, HIDE_CALL_BAR, MARK_READ_CLICK, TEXT_STYLE, MESSAGE_LOG, MESSAGE_LOG_BUTTON, MESSAGE_LOG_CLICK, UNSENT_CLEAR, QUIET_LOG_CHECK, QUIET_LOG_DROP, QUIET_LOG_PUSH, MESSAGE_EFFECT, MESSAGE_LOG_SENT, FACEBOOK_LINKS_APP, MESSAGE_LOG_MEDIA, AUTO_REPLY, SYSTEM_CAMERA, EXTERNAL_GALLERY, INSTANT_GALLERY, SPECIAL_CONTACTS, MENU_BLUR, GALLERY_TO_CHAT, PASTE_PHOTO, PASTE_PHOTO_KEYBOARD, SECURE_CHAT, INVISIBLE_BUTTONS, IOS_BARS, REFRESH_RATE, STORY_ROW_SIZE, STORY_ROW_MOUNT, HIDE_READ_RECEIPTS, REPLY_READ, DELIVERY_RECEIPT, CAR_MESSAGES, QUIET_CHAT_HEAD_NOTICE, CAR_EXTENSION_GATE, LOCAL_CHAT_SEARCH, LOCAL_READ, CALL_RECORDING, HOME_HEADER, CHAT_HEAD_VIDEO, GROOT_TEXTURE, CALL_BUTTON_BUILT, HIDE_CALL_LISTS, VIEW_ONCE_ANYWHERE, APPEAR_OFFLINE, AVAILABILITY_SETTING, CHAT_BAR_PLUS, CHAT_BAR_PLUS_MENU, MARK_READ_LOCALLY, UNREAD_BADGE, CONFIRM_STRANGERS, REMOVE_CONTACT, UNSEND_MORE, SELECT_ALL_STATE, SELECT_ALL_BAR, SELECT_ALL_CLICK, HIDE_CALL_GAMES, BUBBLE_KEYBOARD, MESSAGE_LOG_LOOKUP, MESSAGE_LOG_PREFETCH, UNREAD_COUNT_LINE, HIDE_CALL_INVITE, CALL_AGAIN_BUTTON, VOICE_AUTOPLAY, VOICE_KEEP_PLAYING, QUICK_REACTION, QUICK_REACTION_RING, CHAT_READ_STATE, PLUGIN_GATE, SEARCH_QR, UNSEND_MORE_PICKING, STORY_REACTION_PICK, BUBBLE_CORNERS, EXACT_TIME, MESSAGE_LOG_VOICE, REACTION_BAR_READ, INSTANT_SEEN, STRIP_PHOTO_DETAILS, PHOTO_DETAILS_CONFIG, THEME_HISTORY, THEME_HISTORY_PICKER, FORWARD_SEVERAL, OLD_ICONS, FOLDER_CHIPS, FOLDER_CHIP_TAP, FOLDER_CHIP_SHOWN, CHAT_TAGS) + CUSTOM_FONT_HOOKS }.flatMap { (key, ids) ->
            // The recording sites come with their own classes, screenRecordingFixture's.
            ids.filter { it !in SYNTHETIC_RECORDING_SITES }.map { id ->
                if (key == "people_jewel") return@map peopleJewelMethod()
                if (key == "people_tab") return@map peopleTabMethod()
                if (key == "people_search") return@map peopleSearchMethod()
                if (key == "people_story") return@map peopleStoryMethod()
                if (key == INBOX_REFRESH_HOOK) return@map inboxItemsMethod()
                if (key == CHAT_CHANNEL_KEEP) return@map chatRecreateMethod()
                if (key == CHAT_CHANNEL_RAISE) return@map chatRaiseMethod()
                if (key == "bubbles") return@map bubbleEligibilityMethod()
                if (key == "bubble_mode") return@map nativeBubbleModeMethod()
                if (id == STORY_PREVIEW_INIT) return@map fixtureMethod(id, STORY_PREVIEW_INIT_BODY, registers = 23)
                if (key == "hide_customize") {
                    return@map fixtureMethod(id, widePluginBody(pluginGates.getValue(key).anchors.single()), registers = WIDE_GATE_REGISTERS)
                }
                val body = when (key) {
                    in pluginGates -> pluginBody(pluginGates.getValue(key).anchors.first())
                    "stories" -> """
                        const-string v0, "com.facebook.messaging.friendsinboxunit.plugins.inboxunit.FriendsInboxUnitKillSwitch"
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent()
                    "facebook" -> """
                        new-instance v0, Lcom/facebook/messaging/inbox/tab/plugins/core/tabtoolbarbutton/facebookbutton/facebooktoolbarbutton/FacebookButtonTabButtonImplementation;
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent()
                    FACEBOOK_PROFILE -> "new-instance v0, $FACEBOOK_PROFILE_BUTTON\nconst/4 v0, 0x1\nreturn v0"
                    "ai_menu" -> """
                        const-string v0, "com.facebook.messaging.navigation.plugins.aihomefolder.folderitem.AiHomeFolderItem"
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent()
                    "ai_fab" -> "const-string v0, \"AiFabComponent\"\nconst/4 v0, 0x0\nreturn-object v0"
                    "muse_fab" -> "const/4 v0, 0x0\nreturn-object v0"
                    "subtabs", "typing", CALL_RECORDING_CALLS -> "return-void"
                    "allow_screenshot" -> if (id.contains("(Landroid/view/Window;)")) SECURE_WINDOW_BODY else "return-void"
                    "keep_unsent" -> "const-string v0, \"com.facebook.stella.ipc.messenger.ACTION_REVOKE_MESSAGE\"\nreturn-void"
                    UNSENT_RECALL -> "const-string v0, \"NotificationRecaller\"\nconst/4 v0, 0x0\nreturn v0"
                    "ai_search" -> "const-string v0, \"com.facebook.messaging.search.aiagent.plugins.implementations.SearchAiagentImplementationsKillSwitch\"\nconst/4 v0, 0x1\nreturn v0"
                    "original_photo" -> when {
                        // Remove photo details reads the same config, so it carries the passthrough size too.
                        id == TRANSCODE_CONFIG -> PASSTHROUGH_CONFIG_BODY
                        id == DECODE_BITMAP -> DECODE_BITMAP_BODY
                        id == IMAGE_TRANSCODE_QUALITY -> IMAGE_QUALITY_BODY
                        id.endsWith(")[B") -> "const/4 v0, 0x0\nreturn-object v0"
                        else -> "return-void"
                    }
                    ORIGINAL_VIDEO -> VIDEO_TRANSCODE_BODY.replaceFirst("\n", "\n$TRANSCODE_SOURCE_PARSE\n")
                    "emoji_typeface" -> "const-string v0, \"FacebookEmojiTypefaceProviderImpl\"\nconst/4 v0, 0x0\nreturn-object v0"
                    "avatar_tabs" -> """
                        sget-object v0, $AVATAR_TAB_EVENT->A03:$AVATAR_TAB_EVENT
                        new-instance v1, Ljava/util/ArrayList;
                        invoke-static {}, $IMMUTABLE_LIST->builder()$LIST_BUILDER
                        move-result-object v2
                        invoke-virtual {v2, v1}, $LIST_BUILDER->addAll(Ljava/lang/Iterable;)$LIST_BUILDER
                        invoke-static {v2}, LX/32c;->A00($LIST_BUILDER)$IMMUTABLE_LIST
                        move-result-object v3
                        return-object v3
                    """.trimIndent()
                    "ai_search_chip" -> "const/4 v0, 0x0\nreturn-object v0"
                    "typing_mailbox" -> "const-string v0, \"$TYPING_MAILBOX_CALL\"\nconst/4 v0, 0x0\nreturn-object v0"
                    "anonymous_stories" -> STORY_MARK_READ_BODY
                    "save_stories" -> "const-string v0, \"$STORY_MENU_TAG\"\nreturn-void"
                    "chat_animation" -> FRAGMENT_ANIMATION_BODY
                    "chat_fragment", "chat_inbox", CHAT_JUMP -> "return-void"
                    "chat_legacy" -> LEGACY_CHAT_ANIMATION_BODY
                    "growth_notes" -> "const-string v0, \"$NOTES_TIP_SHEET\"\nconst-string v0, \"$NOTES_TIP_TYPE_ARG\"\nconst/4 v0, 0x0\nreturn-object v0"
                    "growth_story_card" -> "sget-object v0, LX/JVI;->A0E:LX/1BL;\nconst/4 v0, 0x1\nreturn v0"
                    "growth_active_status" -> "const-string v0, \"$ACTIVE_STATUS_UPSELL_KEY\"\nconst/4 v0, 0x1\nreturn v0"
                    "menu_settings" -> when {
                        id.contains("ArrayList") ->
                            "const-string v0, \"messaging.navigation.settingsfolder.folderitem.SettingsFolderItem\"\nconst/4 v0, 0x0\nreturn-object v0"
                        id.contains("Ljava/util/List;") -> "return-void"
                        id.contains("onClick") -> "const-string v0, \"$DRAWER_FOLDER_SELECTED\"\nreturn-void"
                        id.endsWith("->A1i()V") -> "const-string v0, \"$DRAWER_REFRESH\"\nreturn-void"
                        else -> "const-string v0, \"Unknown ViewHolder\"\nreturn-void"
                    }
                    "browser" -> "const/4 v0, 0x0\nreturn v0"
                    EMOTICON_TABLE -> """
                        invoke-virtual {p1}, Ljava/lang/String;->hashCode()I
                        move-result v0
                        invoke-static {p1, v0}, $EMOTICON_INDEX_ID
                        move-result v0
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent()
                    FACEBOOK_APP -> """
                        invoke-virtual {p3, p4}, LX/hQk;->A03(LX/RVV;)Z
                        move-result v0
                        if-eqz v0, :browser
                        new-instance v1, LX/hBe;
                        const-string v1, "FacebookLinksHelper#launchFb4a:1"
                        const/4 v0, 0x1
                        return v0
                        :browser
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent()
                    BROWSER_REASON -> """
                        const-string v0, "$BROWSER_NO_CAPABILITY"
                        new-instance v1, LX/RGl;
                        invoke-virtual {v1, p2}, LX/RGl;->A00($BUBBLE_SESSION)Z
                        move-result v0
                        if-eqz v0, :none
                        const-string v0, "$USER_PREFERS_EXTERNAL"
                        return-object v0
                        :none
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent()
                    else -> error("Missing synthetic resolver fixture for $key")
                }
                // The parameterless gates, Meta AI search's among them, are instance gates.
                val staticGate = (key in pluginGates || key == "growth_story_card" || key == "growth_active_status") &&
                    !id.substringAfter('(').startsWith(')')
                fixtureMethod(id, body, registers = when (key) { "original_photo" -> if (id == IMAGE_TRANSCODE_QUALITY) IMAGE_QUALITY_REGISTERS else 22; ORIGINAL_VIDEO -> 24;"chat_animation", "chat_legacy" -> 5; else -> 8 }, flags = AccessFlags.PUBLIC.value or
                    if (staticGate) AccessFlags.STATIC.value else 0)
            }
        }
        return (methods.groupBy { it.definingClass }.map { (type, grouped) ->
            val extra = when (type) {
                "LX/Txc;" -> listOf(fixtureMethod("LX/Txc;->CH7(Landroid/view/ViewGroup;I)LX/4jw;",
                    "new-instance v0, LX/TxV;\nconst/4 v0, 0x0\nreturn-object v0"))
                // The chat fragment also takes the result a pasted photo goes in as.
                "LX/1hl;" -> listOf(pasteResultMethod())
                "LX/2kG;" -> listOf(emoticonIndex())
                else -> emptyList()
            }
            fixtureClass(type, grouped + extra, originals[type],
                if (type == "LX/8xp;") listOf(SCREEN_CAPTURE_CALLBACK) else emptyList(),
                extraFields = if (type == "LX/NnR;") listOf(ImmutableField(type, "A02",
                    "Lcom/facebook/messaging/hatchkit/MuseInboxFabPreload;", AccessFlags.PUBLIC.value, null, null, null)) else emptyList())
        } + listOf(fixtureClass(IMMUTABLE_LIST, listOf(
            fixtureMethod("$IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST",
                "const/4 v0, 0x0\nreturn-object v0", flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        )), fixtureClass(PEOPLE_TAB_LOAD_MORE, listOf(peopleTabLoadMoreInit())), peopleJewelKeyHolder(), storyCardKeyHolder(), rowNamesFixture(), messageWrapperFixture(type = "LX/K1Y;"), searchFieldFixture()) +
            aiStickerCellFixture(grid = true) + galleryTempFileFixture() + communityInboxFixture().filter { it.type != IMMUTABLE_LIST } + emojiDrawerFixture() + searchIconFixture() + emojiSearchFixture() + tabBadgesFixture() + tabConfigFixture() + menuTabFlagFixture() + tabLabelsFixture() + tabIconsFixture() + aiMentionsFixture() + searchBarFixture() + searchScreenFixture() + profileHeaderFixture() + aiMentionRowsFixture() + aiSummaryFixture() + shareCopyFixture() + disappearingSwipeFixture() + recentMediaFixture() + instantsButtonFixture() + saveVoiceMenuFixture(voiceBubbleModel()).filter { it.type != MESSAGE } + voiceBubbleBase() + messageActionsFixture() + analyticsUploadFixture() + attributionUploadFixture() + adEventsFixture() + dwellTrackingFixture() + mqttClientFixture() + linkPlayerFixture(browserCheck = false) + pinnedChatLimitFixture() + pinnedChatsFixture() + hiddenChatsMenuFixture() + nearbyScansFixture() + phoneIdFixture() + passkeyLoginFixture() + storyHoldFixture() + chatPreviewFixture() + chatPreviewSizeFixture() + inboxTypingFixture() + mediaCaptionFixture() + mediaCaptionDirectFixture() + mediaCaptionChipFixture() + mediaCaptionGalleryFixture(event = null) + landscapeFixture() + blockedListPicturesFixture() + restrictedNotifyFixture() + shareStoryFixture() + shareTargetFixture() + tabBarFixture() + tabSwipeFixture() + floatingPillFixture() + avatarShapeFixture() + quietCallsFixture() + quietModeFixture() + carMessagesFixture() + localChatSearchFixture() + localReadFixture() + callRecordingFixture() + homeHeaderFixture() + markReadFixture(immutableList = false) + textFieldFixture() + messageLogFixture() + encryptedTranslatorFixture() + lookupFetcherFixture() + mediaPrefetcherFixture() + quietSenderFixture() + messageLogButtonFixture() + readReceiptsFixture() + systemCameraFixture() + galleryToChatFixture() + pastePhotoFixture() + instantGalleryFixture() + specialContactsFixture() + appearOfflineFixture() + menuBlurFixture() + chatHeadVideoFixture() + screenRecordingFixture() + grootTextureFixture() + callButtonBuiltFixture() + quietPushFixture() + messageEffectFixture() + messageLogSentFixture() + facebookLinksAppFixture() + callButtonListsFixture(immutableList = false) + viewOnceAnywhereFixture() + profileMenuItemsFixture() + recoveryCodeRowFixture() + longerNotesFixture() + longerStatusFixture() + refreshRateFixture() + reactionFixture() + reactionBarFixture() + instantSeenFixture() + stripPhotoDetailsFixture() + searchSectionsFixture(source = false) + storyTrayFixture() + openChatSoundFixture() + ownChatSoundsFixture() + markReadLocallyFixture() + unreadBadgeFixture() + confirmStrangersFixture() + removeContactFixture() + selectAllFixture() + unsendMoreFixture() + chatBarMenuFixture() + callGamesFixture() + bubbleKeyboardFixture() + quietChatHeadNoticeFixture() + storyRowMountFixture() + hideCallInviteFixture() + callAgainButtonsFixture() + voiceAutoplayFixture() + voiceKeepPlayingFixture() + quickReactionFixture() + chatReadStateFixture() + pluginGateFixture() + searchQrFixture() + unsendPickingFixture() + storyReactionPickFixture() + bubbleCornersFixture() + exactTimeFixture() + chatTagsFixture() + themeHistoryFixture() + forwardSeveralFixture() + oldIconsFixture() + folderChipsFixture() + customFontFixture() +
            syntheticHooks.getValue("screenshot_viewers").map { screenshotViewerFixture(it) }
                .groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) })
        .let { classes ->
            // Both privacy and community fixtures contribute contracts to the same native ThreadKey class.
            val keys = classes.filter { it.type == THREAD_KEY_TYPE }
            classes.filter { it.type != THREAD_KEY_TYPE } + fixtureClass(THREAD_KEY_TYPE,
                keys.flatMap { it.methods }, extraFields = keys.flatMap { it.fields },
                flags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)
        }
        .let { classes ->
            // The status report and the special contacts typing handler are both methods of the one presence manager.
            val managers = classes.filter { it.type == PRESENCE_MANAGER }
            classes.filter { it.type != PRESENCE_MANAGER } +
                fixtureClass(PRESENCE_MANAGER, managers.flatMap { it.methods }, extraFields = managers.flatMap { it.fields })
        }
        .let { classes ->
            // The message log's writer and the link player's openers are all methods of the one browser launcher.
            val launchers = classes.filter { it.type == MESSENGER_BROWSER_LAUNCHER }
            classes.filter { it.type != MESSENGER_BROWSER_LAUNCHER } +
                fixtureClass(MESSENGER_BROWSER_LAUNCHER, launchers.flatMap { it.methods },
                    extraFields = launchers.flatMap { it.fields })
        }
    }

    // The search field builds a render-less click helper first, then the Ask Meta AI chip component.
    private fun searchFieldFixture() = fixtureClass("LX/OIp;", listOf(fixtureMethod("LX/OIp;->render(LX/2MZ;)LX/1GG;", """
        new-instance v1, LX/Dzn;
        new-instance v2, LX/D8E;
        const-string v3, "$SEARCH_CLEAR_TAG"
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())))

    @Test fun metaAiSearchGatesAreFoundOnlyAsPrivateInstanceGates() {
        val body = "const-string v0, \"com.facebook.messaging.search.aiagent.plugins.implementations.SearchAiagentImplementationsKillSwitch\"\nconst/4 v0, 0x1\nreturn v0"
        fun gates(id: String, flags: Int) = findControls(listOf(fixtureClass("LX/5X8;", listOf(fixtureMethod(id, body, 8, flags)))))
            .getValue("ai_search").map { it.hookId() }
        // 586's gates are private instance gates with no parameter. The static holder gates 585 had no longer count.
        assertEquals(listOf("LX/5X8;->A0A()Z"), gates("LX/5X8;->A0A()Z", AccessFlags.PRIVATE.value))
        assertTrue(gates("LX/5X8;->A0A(LX/5X8;)Z", AccessFlags.STATIC.value).isEmpty())
        assertTrue(gates("LX/5X8;->A0A(I)Z", AccessFlags.PRIVATE.value).isEmpty())
        assertTrue(gates("LX/5X8;->A0A()Z", AccessFlags.STATIC.value).isEmpty())
    }

    @Test fun searchChipIsTheFirstRenderableComponentOfTheSearchField() {
        val fixture = completeFixture()
        validateControls(findControls(fixture), setOf("ai_search_chip"))
        val withoutField = findControls(fixture.filter { it.type != "LX/OIp;" })
        assertTrue(withoutField.getValue("ai_search_chip").isEmpty())
    }

    // The scan of every method rides findControls' shared walk, so it reads no method's code itself: it reads what the walk
    // decoded for every check. Every hook found is still Messenger's own method, never the walk's stand-in for it.
    @Test fun theScanReadsOnlyWhatTheWalkDecoded() {
        val probe = CountedClass(dexBacked(fixtureClass("LX/Probe;", listOf(fixtureMethod("LX/Probe;->A00(I)Ljava/lang/String;",
            "const-string v0, \"probe\"\nreturn-object v0", 2, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))))
        val classes = completeFixture() + probe
        val own = classes.flatMap { it.methods }.toCollection(java.util.Collections.newSetFromMap(java.util.IdentityHashMap()))
        probe.reset()
        val found = findControls(classes)
        val strangers = found.values.flatten().filter { it !in own }
        assertTrue(strangers.isEmpty(), "Not Messenger's own methods: ${strangers.map { "${it.javaClass.simpleName} $it" }}")
        assertTrue(probe.codeReads > 0, "findControls never read the probe")
        val scanReads = probe.codeReaders.filter { "ControlScan" in it && "SharedCode" !in it }
        assertTrue(scanReads.isEmpty(), "The scan read code itself ${scanReads.size} times: ${scanReads.firstOrNull()?.take(8)}")
    }

    @Test fun discoversTheCompleteHookUnionThroughRealClassDefinitions() {
        val found = findControls(completeFixture())
        validateControls(found)
        assertEquals(ExpectedTotals.DISCOVERY_FIXTURE_HOOKS, found.values.sumOf { it.size })
        for (key in syntheticHooks.keys) validateControls(found, setOf(key))
    }

    /**
     * Names the row getters the way 590's CQL rows do, one column each (590 dropped the debug writer 589 named them by).
     * It's built on a cursor rather than a result set, so it takes no hooks itself and the profile keeps its one wrapper.
     */
    private fun rowNamesFixture() = cqlRowFixture(type = "Lfixture/RowNames;", init = "Landroid/database/Cursor;")

    /** #172: encrypted chats' CQL row classes take both unsent hooks next to the list wrapper's. */
    @Test fun encryptedChatRowsGetTheUnsentHooksNextToTheListWrapper() {
        val wrapper = messageWrapperFixture(type = "LX/K1Y;", otidGetter = "CA3", stampGetters = true)
        fun unsent(vararg rows: MutableClass) = findControls(listOf(wrapper) + rows)
            .filterKeys { it == "unsent_indicator" || it == "delta_unsent" }.mapValues { (_, found) -> found.map { it.hookId() }.sorted() }
        val both = mapOf(
            "delta_unsent" to listOf("LX/K1Y;->Btd(I)Z", "Lfixture/CqlRow;->Btd(I)Z"),
            "unsent_indicator" to listOf("LX/K1Y;->BWo(I)Ljava/lang/String;", "Lfixture/CqlRow;->BWo(I)Ljava/lang/String;"),
        )
        assertEquals(both, unsent(cqlRowFixture()))
        // 589's Redex inlined four row classes' constructors where the rows are made, so they have none of their own.
        assertEquals(both, unsent(cqlRowFixture(init = null)))
        // 590's LX/jp6;, LX/jp7; and LX/jp8; ask their CQL base for the flag, so they don't name it but still take the hooks.
        assertEquals(both, unsent(rowNamesFixture(), cqlRowFixture(unsentHelper = "Lfixture/CqlBase;->A1Q(Lfixture/CqlBase;I)Z")))
        val wrapperOnly = mapOf(
            "delta_unsent" to listOf("LX/K1Y;->Btd(I)Z"),
            "unsent_indicator" to listOf("LX/K1Y;->BWo(I)Ljava/lang/String;"),
        )
        for ((name, rows) in listOf(
            "no threading id getter" to unsent(rowNamesFixture(), cqlRowFixture(otidGetter = null)),
            "not built on a result set" to unsent(rowNamesFixture(), cqlRowFixture(init = "Landroid/database/Cursor;")),
            // The text hook's helper also reads the row's time, sender and content type (#172 on 587).
            "no time, sender or type getters" to unsent(rowNamesFixture(), cqlRowFixture(stampGetters = false)),
        )) assertEquals(wrapperOnly, rows, name)
        // The rows have to agree on the interface and the names, or none are named and neither hook is found.
        val none = mapOf("delta_unsent" to emptyList<String>(), "unsent_indicator" to emptyList())
        for ((name, rows) in listOf(
            "no row reads every column" to unsent(cqlRowFixture(otidGetter = null)),
            "another row interface" to unsent(rowNamesFixture(), cqlRowFixture(interfaceType = "Lfixture/OtherRow;")),
            "another name for the text" to unsent(rowNamesFixture(), cqlRowFixture(textGetter = "BWp")),
        )) assertEquals(none, rows, name)
    }

    @Test fun theStoryRingHookIsOnlyThePreviewConstructorThatTakesTheCard() {
        val fixture = completeFixture()
        validateControls(findControls(fixture), setOf("anonymous_stories"))
        val withoutPreview = findControls(fixture.filter { it.type != MONTAGE_BUCKET_PREVIEW })
        assertEquals(listOf(STORY_MARK_READ_HOOK), withoutPreview.getValue("anonymous_stories").map { it.hookId() })
        assertFailsWith<PatchException> { validateControls(withoutPreview, setOf("anonymous_stories")) }
        // A preview constructor without the card, or the same constructor shape on another class, doesn't count.
        val noCard = fixtureMethod("$MONTAGE_BUCKET_PREVIEW-><init>(Landroid/os/Parcel;)V", "return-void", 2)
        val elsewhere = fixtureMethod(STORY_PREVIEW_INIT.replace("$MONTAGE_BUCKET_PREVIEW->", "LX/Zz9;->"), "return-void", 23)
        val moved = fixture.filter { it.type != MONTAGE_BUCKET_PREVIEW } +
            fixtureClass(MONTAGE_BUCKET_PREVIEW, listOf(noCard)) + fixtureClass("LX/Zz9;", listOf(elsewhere))
        assertFailsWith<PatchException> { validateControls(findControls(moved), setOf("anonymous_stories")) }
        // A second constructor that takes a card makes the set differ from the build's, so the control stops.
        val extra = fixtureMethod("$MONTAGE_BUCKET_PREVIEW-><init>($MONTAGE_CARD)V", "return-void", 2)
        val doubled = fixture.map { if (it.type == MONTAGE_BUCKET_PREVIEW) fixtureClass(it.type, it.methods.toList() + extra) else it }
        assertFailsWith<PatchException> { validateControls(findControls(doubled), setOf("anonymous_stories")) }
    }

    @Test fun aChangedViewerLeavesOnlyScreenshotDiscoveryUnavailable() {
        val classes = completeFixture()
        val method = classes.single { it.type == EPHEMERAL_VIEWER }.methods.single { it.name == "onResume" }
        method.replaceInstruction(method.screenshotViewerSites().first(), "nop")
        val before = lifecycleDex(classes)
        val found = findControls(classes)
        validateControls(found, syntheticHooks.keys - "screenshot_viewers")
        assertFailsWith<PatchException> { validateControls(found, setOf("screenshot_viewers")) }
        kotlin.test.assertContentEquals(before, lifecycleDex(classes))
    }

    @Test fun aSuppliedUnavailableCommunityContractDoesNotRunDiscoveryAgain() {
        val found = findControls(completeFixture(), null)
        assertTrue(found.getValue(COMMUNITY_INBOX).isEmpty())
        validateControls(found, syntheticHooks.keys - COMMUNITY_INBOX)
    }

    @Test fun anExtraInvalidViewerDisablesTheWholeControlInEitherMethodOrder() {
        for (first in listOf(false, true)) {
            val classes = completeFixture()
            val viewer = classes.single { it.type == EPHEMERAL_VIEWER }
            val extra = fixtureMethod("$EPHEMERAL_VIEWER->onResume(I)V", "return-void", 2)
            val methods = viewer.methods.toList()
            val changed = fixtureClass(viewer.type, if (first) listOf(extra) + methods else methods + extra)
            val found = findControls(classes.filter { it !== viewer } + changed)
            validateControls(found, syntheticHooks.keys - "screenshot_viewers")
            assertTrue(found.getValue("screenshot_viewers").isEmpty())
            assertFailsWith<PatchException> { validateControls(found, setOf("screenshot_viewers")) }
        }
    }

    @Test fun peopleTabHandlerIsFoundOnlyThroughItsLoadMoreErrorHandler() {
        val fixture = completeFixture()
        validateControls(findControls(fixture), setOf("people_tab"))
        val withoutErrorHandler = fixture.filter { it.type != PEOPLE_TAB_LOAD_MORE }
        assertTrue(findControls(withoutErrorHandler).getValue("people_tab").isEmpty())
    }

    @Test fun screenshotHooksNeedTheCaptureInterfaceAndTheSecureFlag() {
        val fixture = completeFixture()
        validateControls(findControls(fixture), setOf("allow_screenshot"))
        // The same callback name in a class that isn't Android's capture callback doesn't count.
        val callback = fixture.single { it.type == "LX/8xp;" }
        val notCallback = fixture.filter { it !== callback } + fixtureClass(callback.type, callback.methods.toList())
        assertFailsWith<PatchException> { validateControls(findControls(notCallback), setOf("allow_screenshot")) }
        // A window helper that adds some other flag isn't the screenshot lock.
        val helper = fixture.single { it.type == "LX/4nW;" }
        val otherFlag = fixtureMethod("LX/4nW;->A00(Landroid/view/Window;)V", SECURE_WINDOW_BODY.replace("0x2000", "0x80"))
        val notSecure = fixture.filter { it !== helper } + fixtureClass(helper.type, listOf(otherFlag))
        assertFailsWith<PatchException> { validateControls(findControls(notSecure), setOf("allow_screenshot")) }
    }

    @Test fun photoHooksAreOnlyTheTranscodersOwnEntryPoints() {
        val fixture = completeFixture()
        assertEquals(ORIGINAL_PHOTO_HOOKS, findControls(fixture).getValue("original_photo").map { it.hookId() }.toSet())
        // The same methods on some other class aren't the encrypted-chat photo path.
        val lookalike = fixtureClass("LX/Fixture;", ORIGINAL_PHOTO_HOOKS.map {
            fixtureMethod(it.replace(MEDIA_TRANSCODER, "LX/Fixture;"), "return-void", registers = 22)
        })
        validateControls(findControls(fixture + lookalike), setOf("original_photo"))
        assertTrue(findControls(fixture.filter { it.type != MEDIA_TRANSCODER } + lookalike).getValue("original_photo").isEmpty())
    }

    @Test fun notificationsSuggestionsReaderNeedsTheStockKeyAndGetter() {
        val withoutKey = findControls(completeFixture().filter { it.type != "LX/JTx;" })
        assertTrue(withoutKey.getValue("people_jewel").isEmpty())
        validateControls(withoutKey, setOf("people", "people_list_end"))
        for (changed in listOf(
            peopleJewelMethod(flags = AccessFlags.PUBLIC.value),
            peopleJewelMethod(key = "LX/JTx;->A00:LX/1BL;"),
        )) {
            val fixture = completeFixture().filter { it.type != "LX/HAR;" } + fixtureClass("LX/HAR;", listOf(changed))
            assertTrue(findControls(fixture).getValue("people_jewel").isEmpty())
        }
    }

    @Test fun duplicateAndMissingAnchorsFailAfterActualDiscovery() {
        val fixture = completeFixture()
        val peopleClass = fixture.single { it.type == "LX/1pm;" }
        val duplicate = fixtureMethod("Lfixture/Duplicate;->gate()Z",
            pluginBody(pluginGates.getValue("people").anchors.single()))
        val ambiguous = findControls(fixture + fixtureClass(duplicate.definingClass, listOf(duplicate)))
        assertFailsWith<PatchException> { validateControls(ambiguous, setOf("people")) }
        val missing = findControls(fixture.filter { it !== peopleClass })
        assertFailsWith<PatchException> { validateControls(missing, setOf("people")) }
        validateControls(missing, setOf("moments"))
    }

    @Test fun misleadingPluginSignaturesAndChangedRunnableNamesDoNotMatch() {
        val fixture = completeFixture()
        val people = fixture.single { it.type == "LX/1pm;" }.methods.single { it.name == "A0C" }
        people.setReturnType("Ljava/lang/Object;")
        val subtabs = fixture.single { it.type == "LX/2UL;" }
        val changed = fixture.filter { it !== subtabs } + fixtureClass(subtabs.type, subtabs.methods.toList(), "ChangedRunnable")
        val found = findControls(changed)
        assertFailsWith<PatchException> { validateControls(found, setOf("people")) }
        assertFailsWith<PatchException> { validateControls(found, setOf("subtabs")) }
        validateControls(found, setOf("typing"))
    }

    @Test fun nonStaticOwnerParameterDoesNotMatchAStaticPluginGate() {
        val id = "LX/PKW;->A01(LX/PKW;)Z"
        val method = fixtureMethod(id, pluginBody(pluginGates.getValue("avatar_stickers").anchors.single()))
        val classes: List<ClassDef> = listOf(fixtureClass(method.definingClass, listOf(method)))
        assertTrue(findControls(classes).getValue("avatar_stickers").isEmpty())
        (classes.single() as MutableClass).methods.single().setAccessFlags(AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        validateControls(findControls(classes), setOf("avatar_stickers"))
    }

    // The tab's kill switch also gates its own toolbar buttons; only the gate that builds the tab content is the tab.
    @Test fun theMetaAiTabIsTheTabContentGateNotItsToolbarButtons() {
        val killSwitch = "com.facebook.messaging.aibot.plugins.tab.AibotTabKillSwitch"
        // Same shape as the tab gate and the same kill switch, so only the anchor can tell the two apart.
        val toolbar = fixtureMethod("LX/GRu;->A02(LX/GRu;)Z", pluginBody(killSwitch).replaceFirst(
            "const-string", "const-string v1, \"com.facebook.messaging.aibot.plugins.tab.tabcontent.history.MetaAiHistoryTabToolbarButtonImplementation\"\n    const-string"),
            flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val withToolbar = completeFixture() + fixtureClass(toolbar.definingClass, listOf(toolbar))
        val found = findControls(withToolbar)
        assertEquals(listOf("LX/1iN;->A02(LX/1iN;)Z"), found.getValue("ai_tab").map { it.hookId() })
        validateControls(found, setOf("ai_tab"))
        assertTrue(findControls(withToolbar.filter { it.type != "LX/1iN;" }).getValue("ai_tab").isEmpty())
    }

    // The bottom bar builds every tab in one class; each tab switch takes only the gate that builds its own tab content.
    @Test fun thePeopleAndNotificationsTabsAreEachTheirOwnBottomBarGate() {
        val found = findControls(completeFixture())
        assertEquals(listOf("LX/1iN;->A0D(LX/1iN;)Z"), found.getValue(TAB_PEOPLE).map { it.hookId() })
        assertEquals(listOf("LX/1iN;->A08(LX/1iN;)Z"), found.getValue(TAB_NOTIFICATIONS).map { it.hookId() })
        validateControls(found, setOf(TAB_PEOPLE, TAB_NOTIFICATIONS, "ai_tab"))
    }

    // Some accounts get MUSE, an AI agent tab, where the Meta AI tab goes. The bar builds it behind a gate of its own,
    // so Hide Meta AI takes that gate too, with the same held answer as the Meta AI tab.
    @Test fun hideMetaAiTakesTheMuseTabsGateAsWellAsTheMetaAiTabs() {
        val found = findControls(completeFixture())
        assertEquals(listOf("LX/1iN;->A01(LX/1iN;)Z"), found.getValue(AI_MUSE_TAB).map { it.hookId() })
        assertEquals(listOf("LX/1iN;->A02(LX/1iN;)Z"), found.getValue("ai_tab").map { it.hookId() })
        validateControls(found, setOf("ai_tab", AI_MUSE_TAB))
        assertTrue(listOf("ai_tab", AI_MUSE_TAB, TAB_CONFIG).all { it in controlHooks.getValue("meta_ai") })
        val gate = fixtureMethod("LX/1iN;->A01(LX/1iN;)Z", pluginBody(pluginGates.getValue(AI_MUSE_TAB).anchors.single()),
            flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        injectControl("meta_ai", mapOf(AI_MUSE_TAB to listOf(gate)))
        val first = gate.implementation!!.instructions.first() as ReferenceInstruction
        assertEquals("$SETTINGS->hideMetaAiTab()Z", first.reference.toString())
    }

    // Messenger 590 adds a separate Muse inbox FAB (LX/NnR), identified by its MuseInboxFabPreload field. Hide Meta AI
    // returns null from its render, the way it does for the older Meta AI FAB.
    @Test fun hideMetaAiTakesTheMuseInboxFabToo() {
        val fixture = completeFixture()
        val found = findControls(fixture)
        assertEquals(listOf("LX/NnR;->render(LX/2SX;)LX/1HR;"), found.getValue("muse_fab").map { it.hookId() })
        validateControls(found, setOf("muse_fab"))
        assertTrue("muse_fab" in controlHooks.getValue("meta_ai"))
        val method = fixtureMethod("LX/NnR;->render(LX/2SX;)LX/1HR;", "const/4 v0, 0x0\nreturn-object v0")
        injectControl("meta_ai", mapOf("muse_fab" to listOf(method)))
        val instructions = method.implementation!!.instructions.toList()
        assertEquals("$SETTINGS->hideMetaAi()Z", (instructions[0] as ReferenceInstruction).reference.toString())
        assertTrue(instructions.any { it.opcode == Opcode.RETURN_OBJECT })
        // The preload field is what sets the Muse component apart from any other render method of the same shape.
        val withoutField = fixture.map { if (it.type == "LX/NnR;") fixtureClass("LX/NnR;", it.methods.toList()) else it }
        assertTrue(findControls(withoutField).getValue("muse_fab").isEmpty())
        // The kept field is the only anchor, so a build that renames the component and its types still finds it.
        val renamed = fixture.filter { it.type != "LX/NnR;" } + fixtureClass("LX/Qq7;",
            listOf(fixtureMethod("LX/Qq7;->render(LX/3Tb;)LX/1Kc;", "const/4 v0, 0x0\nreturn-object v0")),
            extraFields = listOf(ImmutableField("LX/Qq7;", "A01", "Lcom/facebook/messaging/hatchkit/MuseInboxFabPreload;",
                AccessFlags.PUBLIC.value, null, null, null)))
        assertEquals(listOf("LX/Qq7;->render(LX/3Tb;)LX/1Kc;"), findControls(renamed).getValue("muse_fab").map { it.hookId() })
    }

    // Messenger's Menu tab gives Meta's subscriptions (Facebook Plus, Meta Verified, Meta One) a section of their own next to
    // Also from Meta. Both are Facebook shortcuts. The tab's own sections, built by the same class, aren't.
    @Test fun theMenuTabsMetaSectionsAreFacebookShortcutGates() {
        val section = { name: String, plugin: String ->
            fixtureMethod("LX/WRg;->$name()Z", """
                new-instance v0, Lcom/facebook/messaging/navigation/plugins/drawerfoldersections/$plugin;
                const/4 v0, 0x1
                return v0
            """.trimIndent())
        }
        val drawer = fixtureClass("LX/WRg;", listOf(
            section("A02", "fbshortcutsfoldersection/FacebookShortcutsFolderSection"),
            section("A05", "subscriptionsfoldersection/SubscriptionsFolderSection"),
            section("A04", "settingsfoldersection/SettingsDrawerFolderSectionImplementation"),
        ))
        val found = findControls(listOf(drawer))
        assertEquals(setOf("LX/WRg;->A02()Z", "LX/WRg;->A05()Z"), found.getValue("facebook").map { it.hookId() }.toSet())
    }

    // Keep the Profile button (#51) spares only the gates that build nothing but the chat details Profile button.
    // A gate that also builds another Facebook shortcut stays with Hide Facebook shortcuts.
    @Test fun theProfileButtonGateIsItsOwnHookAndAMixedGateIsNot() {
        val gate = { name: String, body: String -> fixtureMethod("LX/Pf1;->$name()Z", "$body\nconst/4 v0, 0x1\nreturn v0") }
        val share = "Lcom/facebook/messaging/communitymessaging/plugins/channelinvite/sharetofacebookbutton/ShareToFacebookButtonImplementation;"
        val details = fixtureClass("LX/Pf1;", listOf(
            gate("A01", "new-instance v0, $FACEBOOK_PROFILE_BUTTON"),
            gate("A02", "new-instance v0, $FACEBOOK_PROFILE_BUTTON\nnew-instance v0, $FACEBOOK_PROFILE_BUTTON"),
            gate("A03", "new-instance v0, $FACEBOOK_PROFILE_BUTTON\nnew-instance v0, $share"),
            gate("A04", "new-instance v0, Lcom/facebook/messaging/profile/plugins/core/threadsettingsactionbutton/mute/ThreadSettingsMuteActionButton;"),
        ))
        val found = findControls(listOf(details))
        assertEquals(setOf("LX/Pf1;->A01()Z", "LX/Pf1;->A02()Z"), found.getValue(FACEBOOK_PROFILE).map { it.hookId() }.toSet())
        assertEquals(listOf("LX/Pf1;->A03()Z"), found.getValue("facebook").map { it.hookId() })
    }

    // Both chat menu builders gate Mark as read by its plugin name. Mark as unread has the same shape and its own name.
    @Test fun markAsReadIsBothChatMenuGatesAndNotMarkAsUnread() {
        val unread = fixtureMethod("LX/MKS;->A0G()Z",
            pluginBody("com.facebook.messaging.threadlist.threaditemmenu.plugins.core.markunreadmenuitem.MarkUnreadMenuItemImplementation"))
        val classes = completeFixture().map { cls ->
            if (cls.type != unread.definingClass) cls
            else fixtureClass(cls.type, cls.methods.toList() + unread)
        }
        val found = findControls(classes)
        assertEquals(setOf("LX/KHu;->A0W()Z", "LX/MKS;->A0F()Z"), found.getValue("mark_read_action").map { it.hookId() }.toSet())
        validateControls(found, setOf("mark_read_action"))
        assertFailsWith<PatchException> {
            validateControls(findControls(classes.filter { it.type != "LX/KHu;" }), setOf("mark_read_action"))
        }
    }

    // #207: every kind of chat details page has its own composite, and each gates Customize in a 22-register method.
    @Test fun customizeIsTheWideGateOfEveryDetailsPage() {
        val found = findControls(completeFixture())
        assertEquals(setOf("LX/KE0;->A02()Z", "LX/KE1;->A01()Z"), found.getValue("hide_customize").map { it.hookId() }.toSet())
        validateControls(found, setOf("hide_customize"))
        assertFailsWith<PatchException> {
            validateControls(findControls(completeFixture().filter { it.type != "LX/KE1;" }), setOf("hide_customize"))
        }
    }
}
