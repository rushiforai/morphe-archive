/*
 * Messenger anchors adapted from RookieEnough/De-Vanced at 0d01e3dd5ec82b6796b28b82c33fc6af4944b2e6
 * (including ReVanced contributions) and rushiranpise/morphe-patches at
 * 55ca6a05ea3559e95a0876316dcb7caad1f3c9cf. GPL-3.0. See NOTICE.
 */
package app.hushmessenger.patches.controls

import app.hushmessenger.patches.MessengerTarget
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference as DexMethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val SETTINGS = "Lapp/hushmessenger/extension/Settings;"
internal const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"
private const val PEOPLE_JEWEL_KEY = "pymk_jewel_section_hidden"
/** The preload field on Messenger 590's Muse inbox FAB component (LX/NnR), which identifies its render method. */
private const val MUSE_INBOX_FAB_PRELOAD = "Lcom/facebook/messaging/hatchkit/MuseInboxFabPreload;"
/**
 * The People tab's load-more error handler keeps the obfuscated suggestion handler it reports for, the last thing its
 * constructor takes (589 and 590; 590 moved the fetch coroutine out of the handler's own class).
 */
internal const val PEOPLE_TAB_LOAD_MORE = "Lcom/facebook/messaging/peopletab/segments/friendrequests/usecase/" +
    "PeopleTabPYMKHandler\$loadMoreSuggestions\$\$inlined\$CoroutineExceptionHandler\$1;"
/** The search screen's empty-state suggestions source logs under this name. */
internal const val PEOPLE_SEARCH_SOURCE = "PeopleYouMayKnowSectionDataSource"
/** The story viewer requests its page of suggested people under this query name. */
internal const val STORY_SUGGESTIONS_QUERY = "MsgrPeopleYouMayKnowQuery"
internal const val DRAWER_FOLDER_SELECTED = "HomeDrawerFragmentBase.handleOnFolderSelected"
internal const val DRAWER_REFRESH = "HomeDrawerFragmentBase.refreshDrawerItems"
internal const val AVATAR_TAB_EVENT = "Lcom/facebook/xapp/messaging/composer/avatar/composertab/event/ActivateAvatarSticker;"
internal const val COMPOSER_FACTORY = "Lcom/facebook/messaging/msys/thread/composer/configuration/xapp/BaseXappComposerConfigurationFactory;"
internal const val SEARCH_CLEAR_TAG = "messenger_search_clear_button_tag"
internal const val MONTAGE_CARD = "Lcom/facebook/messaging/montage/model/MontageCard;"
internal const val MONTAGE_BUCKET_PREVIEW = "Lcom/facebook/messaging/montage/model/MontageBucketPreview;"
/** Every story preview comes out of this one constructor, the chat list's ring included. All tested builds share it. */
internal const val STORY_PREVIEW_INIT = "$MONTAGE_BUCKET_PREVIEW-><init>(Lcom/facebook/messaging/montage/model/MontageBucketKey;" +
    "Lcom/facebook/messaging/montage/model/MontageBucketLooperLoggingItem;${MONTAGE_CARD}Lcom/facebook/user/model/UserKey;" +
    "${IMMUTABLE_LIST}Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIZZZZZ)V"
internal const val STORY_RING_HELPER = "hushmessengerStoryRing"
internal const val STORY_MARK_READ_TAG = "MontageMsysMarkReadHandler"
/** The story viewer's More options button logs this as it builds its menu. */
internal const val STORY_MENU_TAG = "toolbar_click_menu_button"
/** The menu's click handler logs this before it saves the story on screen. */
internal const val STORY_SAVE_TAG = "menu_item_download"
internal const val STORY_SAVE_HELPER = "hushmessengerAddStorySave"
/** Every notes tip sheet, Make my notes public and Add lyrics included, opens under this fragment tag. */
internal const val NOTES_TIP_SHEET = "NotesMigNuxBottomSheet"
internal const val NOTES_TIP_TYPE_ARG = "arg_nux_type"
/** The chat header's Turn on active status line counts its dismissals under this preference key. */
internal const val ACTIVE_STATUS_UPSELL_KEY = "an_upsell_thread_header_dismiss_count"
/** The story viewer caps its Share your own story card per day under this preference key. */
internal const val STORY_CARD_DATE_KEY = "last_date_creation_card_shown"
internal const val ANDROIDX_FRAGMENT = "Landroidx/fragment/app/Fragment;"
internal const val ANIMATION = "Landroid/view/animation/Animation;"
/** androidx asks every fragment for its animation here before it loads one, and the base answer is none. */
internal const val FRAGMENT_ANIMATION = "$ANDROIDX_FRAGMENT->onCreateAnimation(IZI)$ANIMATION"
internal const val CHAT_ANIMATION = "Lapp/hushmessenger/extension/ChatAnimation;"
internal const val CHAT_ANIMATION_CREATE = "$CHAT_ANIMATION->create(Ljava/lang/Object;IZI)$ANIMATION"
private const val IMMUTABLE_LIST_OF = "$IMMUTABLE_LIST->of(Ljava/lang/Object;)$IMMUTABLE_LIST"
internal const val TYPING_MAILBOX_CALL = "setTypingIndicatorForThreadWithThreadIdentifier"
internal const val SCREEN_CAPTURE_CALLBACK = "Landroid/app/Activity\$ScreenCaptureCallback;"
/** Encrypted chats hand every photo to this transcoder; its two image entry points keep their names in every build. */
internal const val MEDIA_TRANSCODER = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"
internal const val TRANSCODE_IMAGE = "$MEDIA_TRANSCODER->transcodeImage(Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;)[B"
internal const val TRANSCODE_IMAGE_ASYNC = "$MEDIA_TRANSCODER->transcodeImageAsync(" +
    "Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;Lcom/facebook/msys/mci/TranscodeImageCompletionCallback;)V"
/** The config map that picks msys's native photo transcoder, and the Java one's decode; native code calls both by name. */
internal const val TRANSCODE_CONFIG = "$MEDIA_TRANSCODER->getTranscodeConfig()Ljava/util/Map;"
internal const val DECODE_BITMAP = "$MEDIA_TRANSCODER->decodeBitmap(Ljava/lang/String;DD)Landroid/graphics/Bitmap;"
internal val ORIGINAL_PHOTO_HOOKS = setOf(TRANSCODE_IMAGE, TRANSCODE_IMAGE_ASYNC, TRANSCODE_CONFIG, DECODE_BITMAP, IMAGE_TRANSCODE_QUALITY)
private const val DECODE_FILE = "Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
/** Bitmap.createScaledBitmap's own shape, and 587's helper that always filters and so drops the flag. */
private val SCALE_BITMAP_PARAMS = setOf(listOf(BITMAP, "I", "I", "Z"), listOf(BITMAP, "I", "I"))
private const val ORIGINAL_PHOTO = "Lapp/hushmessenger/extension/OriginalPhoto;"
private const val FLAG_SECURE = 0x2000

internal const val FACEBOOK_PROFILE = "facebook_profile"
internal const val FACEBOOK_PROFILE_BUTTON =
    "Lcom/facebook/messaging/profile/plugins/core/threadsettingsactionbutton/facebookprofile/ThreadSettingsFacebookProfileActionButton;"

private val facebookPlugins = setOf(
    "Lcom/facebook/messaging/inbox/tab/plugins/core/tabtoolbarbutton/facebookbutton/facebooktoolbarbutton/FacebookButtonTabButtonImplementation;",
    "Lcom/facebook/messaging/marketplace/plugins/folder/navbarmenuitem/NavBarMenuItemImplementation;",
    FACEBOOK_PROFILE_BUTTON,
    "Lcom/facebook/messaging/navigation/plugins/drawerfoldersections/fbshortcutsfoldersection/FacebookShortcutsFolderSection;",
    "Lcom/facebook/messaging/navigation/plugins/drawerfoldersections/subscriptionsfoldersection/SubscriptionsFolderSection;",
    "Lcom/facebook/messaging/communitymessaging/plugins/channelinvite/sharetofacebookbutton/ShareToFacebookButtonImplementation;",
    "Lcom/facebook/messaging/publicchats/plugins/externalsharehscrollbuttons/sharetofacebook/ShareToFacebookHScrollButtonImplementation;",
)

internal var messageTextGetterName: String = ""
internal var messageIdGetterName: String = ""
internal var messageIsUnsentGetterName: String = ""
internal var messageOtidGetterName: String = ""
internal var messageTimestampGetterName: String = ""
internal var messageSenderGetterName: String = ""
internal var messageContentTypeGetterName: String = ""
internal var messageContentSubtypeGetterName: String = ""
internal var messageRowInterface: String = ""

internal fun Method.hookId() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * The finders' per-method checks that one shared walk answers, so a method's code is decoded once for all of them
 * instead of once per finder. A finder called outside [findControls] walks on its own and finds the same methods.
 */
internal fun sharedChecks(): List<WalkCheck> = listOf(
    chatPreviewBuilders, chatPreviewReaders, chatBarMenuReaders, storyFinishedLoggers, blockedListBuilders, phoneIdRequesters, phoneIdSenders,
    nearbyScanSites, wifiIdentitySites, markReadBars, markIconSetters, voiceDownloads, menuTaps, saveVideoRows, moreSheets,
    audioCasters, trayInsertBuilders, trayPluginClasses, landscapeFlagReaders, mediaOrientationClasses, fontSites,
    searchBarBuilders, searchScreenHintShapes, carBundleWriters, carExtensionSteps, ringDeciders, menuItemsBuilders,
    callButtonShapes, summaryPillHandlers, homeHeaders, composerResults, cameraLaunches, chatCameraFactories,
    captureLaunchers, launcherStarts, cameraUriChecks, internalFileOpens, galleryItemsShapes, galleryHandlerShapes,
    inboundCopies, tempFolderChecks, configHolders, playoutSwitches, playoutWriters, recordHandovers, recentMediaDetectors,
    attributionUploads, instantCaptures, instantSenderShapes, pinLimitLoaders, sharedFlagReaders, aiMentionShapes, imagineYourselfReaders, headerRenders, logBars,
    ringMountClasses, roundingPrinterClasses, legacyRoundings, tileShapeFlags, messageTextColumns,
    profileMenuBuilders, profileCallRows, recoveryCodeRows, noteLimitMethods, statusLimitMethods, contactMenuRows, contactDeleteCallbacks, unsendFailures, unsendChecks,
    searchResultSources, searchSectionTypes, aiChatLaunchers,
    storyTrayBuilders,
    messageSoundPickers,
    rawSoundPlayers,
    callAgainTaps,
    voiceEndSenders,
    voicePauses,
    hotLikeMarks,
    readWatermarkPrinters,
    pluginGateTags,
    qrSearchButtons,
    bubbleCornerTracers,
    themeDeltaHandlers,
    forwardOpeners,
    pushRegistrations,
    textSendBinders,
    sendDispatchers,
    encryptedTranslatorClasses,
    lookupFetcherClasses,
    mediaCaptionSends,
    preparedSoundRunners,
    deliveredSoundReceivers,
    tabRenderInfos,
    floatingPillLogs,
    oldIconsReaders,
    inboxTypingReaders,
    bubbleKeyboardClasses,
    photoDetailsSaves,
    chatTagSnippetMakers,
)

/** Match semantics first, then require the exact set the build's profile records. */
internal fun findControls(classes: Iterable<ClassDef>, community: CommunityInboxContract? = findCommunityInbox(classes)): Map<String, List<Method>> {
    // The walk runs every shared check as it starts, so this build's string tables are in place first: a check that read
    // them would otherwise see the last run's. The message getters stay inside, since naming them asks a shared check.
    activeStringTables = redexStringTables(classes)
    // The scan of every method rides the walk too, so what it reads is found before the walk, by passes over the classes
    // that decode at most their class initializers. The message getters it waits for are named after the walk.
    val scan = ControlScan(findPeopleJewelKeys(classes), findPeopleTabHandlers(classes), findStoryCardKeys(classes), activeStringTables)
    val scanned = scan.check()
    return withSharedWalk(classes, sharedChecks() + scanned) { findControlsIn(classes, community, scan, scanned) }
}

private fun findControlsIn(classes: Iterable<ClassDef>, community: CommunityInboxContract?, walked: ControlScan,
    scanned: VisitCheck): Map<String, List<Method>> {
    // Every build lists the base profile's controls (ControlProfileTest), so these keys are the active build's too. Only
    // the hook ids differ by build, and validateControls compares what's found here with the active build's. A hook a
    // control patch declares before any profile records it is searched too, so CompatTool can record its first ids.
    val found = (BASE_PROFILE.hooks.keys + controlHooks.values.flatten()).associateWith { mutableListOf<Method>() }
    community?.let { found.getValue(COMMUNITY_INBOX).add(it.render) }
    found.getValue("ai_sticker_cell").addAll(findAiStickerCells(classes))
    found.getValue("ai_sticker_grid").addAll(findAiStickerGrids(classes, aiStickerCells))
    resolveMessageGetterNames(classes)
    val stringTables = activeStringTables
    // A scan the walk couldn't finish starts over on its own walk, which finds the same in the same order.
    val scan = if (scanned.ran(classes)) walked else walked.again().also { it.walk(classes) }
    scan.finish(found)
    scan.quicksnapHelper?.let { id ->
        try {
            found.getValue("screenshot_viewers").add(resolveQuicksnapSecureHelper(classes, id))
        } catch (refusal: PatchException) {
            scan.changedViewer = true
            screenshotViewerRefusal = refusal.message
        }
    }
    val searchFieldRender = scan.searchFieldRender
    val changedViewer = scan.changedViewer
    val gridBinderType = found["menu_settings"].orEmpty()
        .firstOrNull { it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes[1] == "I" }
        ?.definingClass
    if (gridBinderType != null) {
        var last: ClassDef? = null
        for ((cls, _) in codeReferrers(classes, types = listOf(gridBinderType))) {
            if (cls === last) continue
            last = cls
            val instantiates = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == gridBinderType
                } == true
            }
            if (!instantiates) continue
            cls.methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes == listOf("Ljava/util/List;") &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            }?.let { found.getValue("menu_settings").add(it) }
            break
        }
    }
    // The search field creates the Ask Meta AI chip before any other component, and only for a typed query.
    searchFieldRender?.let { field ->
        val chip = field.implementation!!.instructions.asSequence()
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .mapNotNull { type -> classes.firstOrNull { it.type == type } }
            .firstOrNull { cls -> cls.methods.any { it.name == "render" } }
        chip?.methods?.singleOrNull { it.name == "render" && it.returnType == field.returnType }
            ?.let { found.getValue("ai_search_chip").add(it) }
    }
    if (changedViewer) found.getValue("screenshot_viewers").clear() else screenshotViewerRefusal = null
    found.getValue(EMOJI_DRAWER).addAll(connectEmojiDrawer(scan.drawerReaders, scan.drawerAnchors, scan.drawerInterfaces))
    found.getValue(INBOX_SEARCH_BAR).addAll(connectSearchBar(scan.searchIconReaders, scan.searchIconAnchors))
    found.getValue(LONGER_NOTES).addAll(findLongerNotes(classes))
    found.getValue(LONGER_STATUS).addAll(findLongerStatus(classes))
    found.getValue(EMOJI_SEARCH).addAll(findEmojiSearch(classes))
    found.getValue(TAB_BADGES).addAll(findTabBadges(classes))
    found.getValue(FACEBOOK_BADGE).addAll(findFacebookBadge(classes))
    found.getValue(FACEBOOK_PROFILE_HEADER).addAll(findProfileHeader(classes))
    found.getValue(TAB_CONFIG).addAll(findTabConfig(classes))
    found.getValue(TAB_MENU_FLAG).addAll(findMenuTabFlag(classes))
    found.getValue(TAB_LABELS).addAll(findTabLabels(classes))
    found.getValue(TAB_ICONS).addAll(findTabIcons(classes))
    found.getValue(AI_MENTIONS).addAll(findAiMentions(classes))
    found.getValue(AI_COMMANDS).addAll(findAiCommands(classes))
    val searchBars = findAiSearchHint(classes)
    found.getValue(AI_SEARCH_HINT).addAll(searchBars)
    found.getValue(AI_SEARCH_SCREEN_HINT).addAll(findAiSearchScreenHint(classes, searchBars))
    found.getValue(AI_MENTION_ROWS).addAll(findAiMentionRows(classes))
    found.getValue(AI_SUMMARY).addAll(findAiSummary(classes))
    found.getValue(XHE_AUDIO).addAll(findXheAudio(classes))
    found.getValue(DISAPPEARING_SWIPE).addAll(findDisappearingSwipe(classes))
    found.getValue("allow_screenshot").addAll(findScreenRecordingSites(classes))
    found.getValue(RECENT_MEDIA).addAll(findRecentMedia(classes))
    found.getValue(INSTANTS_BUTTON).addAll(findInstantsButton(classes))
    found.getValue(SAVE_VOICE).addAll(findSaveVoice(classes))
    found.getValue(SAVE_VOICE_MENU).addAll(findSaveVoiceMenu(classes))
    found.getValue(VOICE_AUTOPLAY).addAll(findVoiceAutoplay(classes))
    found.getValue(VOICE_KEEP_PLAYING).addAll(findVoiceKeepPlaying(classes))
    found.getValue(MESSAGE_ACTIONS).addAll(findMessageActions(classes))
    found.getValue(MESSAGE_ACTIONS_MORE).addAll(findMessageActionsMore(classes))
    found.getValue(ANALYTICS_UPLOADS).addAll(findAnalyticsUploads(classes) + findBoundUploadTasks(classes) +
        findXAnalyticsUploadTimers(classes) + findInProcessUploadStarts(classes, stringTables))
    found.getValue(ATTRIBUTION_UPLOADS).addAll(findAttributionUploads(classes))
    found.getValue(AD_EVENTS).addAll(findAdEvents(classes))
    found.getValue(DWELL_TRACKING).addAll(findDwellTracking(classes))
    found.getValue(MQTT_TELEMETRY).addAll(findMqttTelemetry(classes))
    found.getValue(LINK_PLAYER).addAll(findLinkPlayer(classes))
    findPinnedChats(classes).forEach { (hook, methods) -> found.getValue(hook).addAll(methods) }
    val hiddenChats = findHiddenChats(classes)
    hiddenChats.forEach { (hook, methods) -> found.getValue(hook).addAll(methods) }
    found.getValue(CHAT_MENU_ITEMS).addAll(chatMenuRows(hiddenChats))
    val profileMenus = findProfileMenuItems(classes)
    found.getValue(PROFILE_MENU_ITEMS).addAll(profileMenus)
    found.getValue(REMOVE_CONTACT).addAll(findRemoveContact(classes))
    found.getValue(PROFILE_MENU_CALL).addAll(findProfileMenuCalls(classes, profileMenus, stringTables))
    found.getValue(CALL_AGAIN_BUTTON).addAll(findCallAgainButtons(classes, stringTables))
    found.getValue(REACTION_READ).addAll(findReactionRead(classes, stringTables))
    found.getValue(REACTION_BAR_READ).addAll(findReactionBarRead(classes))
    found.getValue(INSTANT_SEEN).addAll(findInstantSeen(classes))
    found.getValue(STRIP_PHOTO_DETAILS).addAll(findStripPhotoDetails(classes))
    found.getValue(SEARCH_SECTIONS).addAll(findSearchSections(classes))
    found.getValue(SEARCH_ITEMS).addAll(findSearchItems(classes))
    found.getValue(AI_CHAT_OPEN).addAll(findAiChatOpen(classes))
    found.getValue(STORY_CREATE_TILE).addAll(findStoryCreateTile(classes))
    pinnedBarRecipe = resolvePinnedBar(classes, found.getValue(PINNED_BAR).singleOrNull())
    found.getValue(OPEN_CHAT_SOUND).addAll(findOpenChatSound(classes))
    found.getValue(OWN_CHAT_SOUNDS).addAll(findOwnChatSounds(classes))
    found.getValue(OWN_CHAT_SOUNDS_PREPARED).addAll(findPreparedChatSounds(classes))
    found.getValue(OWN_CHAT_SOUNDS_DELIVERED).addAll(findDeliveredChatSound(classes))
    found.getValue(NEARBY_SCANS).addAll(patchStage("Find nearby scans") { findNearbyScans(classes) })
    found.getValue(WIFI_IDENTITY).addAll(patchStage("Find Wi-Fi identity reads") { findWifiIdentityReads(classes) })
    found.getValue(PHONE_ID_SYNC).addAll(findPhoneIdSync(classes))
    found.getValue(PASSKEY_LOGIN).addAll(findPasskeyLogin(classes))
    found.getValue(RECOVERY_CODE_ROW).addAll(findRecoveryCodeRow(classes))
    found.getValue(STORY_HOLD).addAll(findStoryHold(classes))
    found.getValue(STORY_REACTION_PICK).addAll(findStoryReactionPick(classes))
    found.getValue(CHAT_PREVIEW).addAll(findChatPreview(classes))
    found.getValue(CHAT_PREVIEW_SIZE).addAll(findChatPreviewSize(classes))
    found.getValue(CHAT_BAR_PLUS_MENU).addAll(findChatBarPlusMenu(classes))
    found.getValue(INBOX_TYPING).addAll(findInboxTyping(classes))
    found.getValue(MEDIA_CAPTION).addAll(findMediaCaption(classes))
    found.getValue(MEDIA_CAPTION_EDITOR).addAll(findMediaCaptionEditor(classes, found.getValue(MEDIA_CAPTION)))
    found.getValue(MEDIA_CAPTION_CHAT).addAll(findMediaCaptionChat(classes, found.getValue(MEDIA_CAPTION_EDITOR)))
    found.getValue(MEDIA_CAPTION_DIRECT).addAll(findMediaCaptionDirect(classes))
    found.getValue(MEDIA_CAPTION_RESULT).addAll(findMediaCaptionResult(classes, found.getValue(MEDIA_CAPTION_EDITOR)))
    found.getValue(MEDIA_CAPTION_CHIP).addAll(findMediaCaptionChip(classes))
    found.getValue(MEDIA_CAPTION_CHIP_SEND).addAll(findMediaCaptionChipSend(classes, found.getValue(MEDIA_CAPTION_CHIP)))
    found.getValue(MEDIA_CAPTION_GALLERY).addAll(findMediaCaptionGallery(classes))
    found.getValue(LANDSCAPE_LOCK).addAll(findPortraitLock(classes))
    found.getValue(LANDSCAPE_MEDIA).addAll(findMediaOrientation(classes))
    found.getValue(BLOCKED_LIST_PICTURES).addAll(findBlockedListPictures(classes))
    found.getValue(RESTRICTED_NOTIFY).addAll(findRestrictedNotify(classes))
    found.getValue(SHARE_STORY).addAll(findShareStory(classes))
    found.getValue(SHARE_STORY_TARGET).addAll(findShareStoryTarget(classes))
    found.getValue(FLOATING_TAB_BAR).addAll(findFloatingTabBar(classes))
    found.getValue(TAB_BAR_OVERLAY).addAll(findTabBarOverlay(classes))
    found.getValue(TAB_BAR_SCROLL_AWAY).addAll(findTabBarScrollAway(classes))
    found.getValue(TAB_SWIPE).addAll(findTabSwipe(classes))
    found.getValue(FLOATING_PILL).addAll(findFloatingPill(classes))
    found.getValue(AVATAR_SHAPE).addAll(findAvatarShape(classes))
    found.getValue(STORY_RING).addAll(findStoryRing(classes))
    found.getValue(QUIET_CALL_RING).addAll(findQuietCallRing(classes))
    found.getValue(QUIET_CALL_NOTIFICATION).addAll(findQuietCallNotification(classes))
    found.getValue(QUIET_MODE).addAll(findQuietModeNotify(classes))
    found.getValue(CAR_MESSAGES).addAll(findCarMessages(classes))
    found.getValue(QUIET_CHAT_HEAD_NOTICE).addAll(findQuietChatHeadNotice(classes))
    found.getValue(CAR_EXTENSION_GATE).addAll(findCarExtensionGate(classes))
    found.getValue(LOCAL_CHAT_SEARCH).addAll(findLocalChatSearch(classes))
    found.getValue(CALL_RECORDING).addAll(findCallRecording(classes))
    found.getValue(CALL_RECORDING_CALLS).addAll(findCallRecordingCalls(classes))
    found.getValue(HOME_HEADER).addAll(findHomeHeader(classes))
    found.getValue(TEXT_STYLE).addAll(findTextStyleField(classes))
    // Auto reply hooks the same constructor the message log does.
    val newMessage = findMessageLogHook(classes)
    found.getValue(MESSAGE_LOG).addAll(newMessage)
    found.getValue(AUTO_REPLY).addAll(newMessage)
    found.getValue(UNSENT_RECALL).addAll(findUnsentRecall(classes))
    found.getValue(UNSENT_CLEAR).addAll(findUnsentClear(classes))
    found.getValue(MESSAGE_LOG_MEDIA).addAll(findMessageLogMedia(classes))
    found.getValue(MESSAGE_LOG_LOOKUP).addAll(findMessageLogLookup(classes))
    found.getValue(MESSAGE_LOG_PREFETCH).addAll(findMessageLogPrefetch(classes))
    found.getValue(MESSAGE_LOG_VOICE).addAll(findMessageLogVoice(classes))
    found.getValue(QUIET_LOG_CHECK).addAll(findQuietLogCheck(classes))
    found.getValue(QUIET_LOG_DROP).addAll(findQuietLogDrop(classes))
    found.getValue(QUIET_LOG_PUSH).addAll(findQuietLogPush(classes))
    found.getValue(MESSAGE_EFFECT).addAll(findMessageEffect(classes))
    found.getValue(MESSAGE_LOG_SENT).addAll(findMessageLogSent(classes))
    found.getValue(FACEBOOK_LINKS_APP).addAll(findFacebookLinksApp(classes))
    found.getValue(CHAT_CHANNEL_KEEP).addAll(findChatChannelKeep(classes))
    found.getValue(CHAT_CHANNEL_RAISE).addAll(findChatChannelRaise(classes))
    found.getValue(CHAT_HEAD_VIDEO).addAll(findChatHeadVideo(classes))
    found.getValue(GROOT_TEXTURE).addAll(findGrootTexture(classes))
    val callButtonBuilders = findCallButtonBuilt(classes, stringTables)
    found.getValue(CALL_BUTTON_BUILT).addAll(callButtonBuilders)
    found.getValue(HIDE_CALL_LISTS).addAll(findCallButtonLists(classes, callButtonBuilders))
    autoReplyPictureRecipe = resolveAutoReplyPictureRecipe(classes)
    scheduledSendRecipe = resolveScheduledSendRecipe(classes)
    messageLogContract = resolveMessageLogContract(classes)
    quietChatContract = resolveQuietChatContract(classes, messageLogContract)
    found.getValue(UNSEND_MORE).addAll(findUnsendMore(classes, messageLogContract))
    found.getValue(UNSEND_MORE_PICKING).addAll(findUnsendPicking(classes))
    readReceiptThreadFields = resolveReadReceiptThreadFields(classes)
    val (markReadBar, markReadClick) = findMarkReadButton(classes)
    found.getValue(MARK_READ_BAR).addAll(markReadBar)
    found.getValue(HIDE_CALL_BAR).addAll(markReadBar)
    found.getValue(MARK_READ_CLICK).addAll(markReadClick)
    found.getValue(LOCAL_READ).addAll(findLocalRead(classes))
    found.getValue(UNREAD_COUNT_LINE).addAll(findUnreadCountLine(classes))
    val (logBar, logClick) = findMessageLogButton(classes)
    found.getValue(MESSAGE_LOG_BUTTON).addAll(logBar)
    found.getValue(MESSAGE_LOG_CLICK).addAll(logClick)
    found.getValue(SYSTEM_CAMERA).addAll(findSystemCamera(classes))
    found.getValue(EXTERNAL_GALLERY).addAll(findExternalGallery(classes))
    found.getValue(INSTANT_GALLERY).addAll(findInstantGallery(classes))
    found.getValue(VIEW_ONCE_ANYWHERE).addAll(findViewOnceAnywhere(classes))
    found.getValue(SPECIAL_CONTACTS).addAll(findSpecialContacts(classes))
    found.getValue(MENU_BLUR).addAll(findMenuBlur(classes))
    found.getValue(GALLERY_TEMP_FILE).addAll(findGalleryTempFile(classes))
    found.getValue(GALLERY_TO_CHAT).addAll(findGalleryToChat(classes))
    found.getValue(PASTE_PHOTO).addAll(findPastePhoto(classes))
    found.getValue(PASTE_PHOTO_KEYBOARD).addAll(findPastePhotoKeyboard(classes))
    for ((hook, methods) in findCustomFont(classes)) found.getValue(hook).addAll(methods)
    found.getValue(REFRESH_RATE).addAll(findRefreshRate(classes))
    found.getValue(STORY_ROW_SIZE).addAll(findStoryRowSize(classes))
    found.getValue(STORY_ROW_MOUNT).addAll(findStoryRowMount(classes))
    found.getValue(MARK_READ_LOCALLY).addAll(findMarkReadLocally(classes))
    found.getValue(UNREAD_BADGE).addAll(findUnreadBadge(classes))
    found.getValue(CONFIRM_STRANGERS).addAll(findConfirmStrangers(classes))
    found.getValue(HIDE_CALL_GAMES).addAll(findCallGames(classes))
    found.getValue(HIDE_CALL_INVITE).addAll(findHideCallInvite(classes))
    found.getValue(BUBBLE_KEYBOARD).addAll(findBubbleKeyboard(classes))
    val (selectState, selectBar, selectClick) = findSelectAllChats(classes)
    found.getValue(SELECT_ALL_STATE).addAll(selectState)
    found.getValue(SELECT_ALL_BAR).addAll(selectBar)
    found.getValue(SELECT_ALL_CLICK).addAll(selectClick)
    found.getValue(QUICK_REACTION).addAll(findQuickReaction(classes))
    found.getValue(QUICK_REACTION_RING).addAll(findQuickReactionRing(classes))
    found.getValue(CHAT_READ_STATE).addAll(findChatReadState(classes))
    found.getValue(PLUGIN_GATE).addAll(findPluginGate(classes))
    found.getValue(SEARCH_QR).addAll(findSearchQr(classes))
    found.getValue(BUBBLE_CORNERS).addAll(findBubbleCorners(classes))
    found.getValue(EXACT_TIME).addAll(findExactTime(classes))
    found.getValue(THEME_HISTORY).addAll(findThemeHistory(classes))
    found.getValue(THEME_HISTORY_PICKER).addAll(findThemeHistoryPicker(classes))
    found.getValue(FORWARD_SEVERAL).addAll(findForwardSeveral(classes))
    found.getValue(OLD_ICONS).addAll(findOldIcons(classes))
    val folderChipShown = findFolderChipShown(classes)
    found.getValue(FOLDER_CHIP_SHOWN).addAll(folderChipShown)
    found.getValue(FOLDER_CHIP_TAP).addAll(findFolderChipTap(classes, folderChipShown))
    found.getValue(FOLDER_CHIPS).addAll(findFolderChips(classes))
    found.getValue(CHAT_TAGS).addAll(findChatTags(classes))
    // The launcher shortcut writers aren't a control, but they're found while the walk can say who may write one.
    keepShortcutWriters(classes)
    return found
}

/**
 * Static fields stored by any class initializer that mentions the Notifications tab's "hide suggestions" preference
 * key. validatePeopleSection checks the exact key before anything is edited.
 */
private fun findPeopleJewelKeys(classes: Iterable<ClassDef>): Set<String> = classes.flatMap { cls ->
        val code = cls.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList().orEmpty()
        if (code.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PEOPLE_JEWEL_KEY }) emptyList()
        else code.filter { it.opcode == Opcode.SPUT_OBJECT }.map { (it as ReferenceInstruction).reference.toString() }
}.toSet()

/** The suggestion handlers the People tab's load-more error handler reports for, by type. */
private fun findPeopleTabHandlers(classes: Iterable<ClassDef>): Set<String> = classes.filter { it.type == PEOPLE_TAB_LOAD_MORE }
    .flatMap { it.methods }.filter { it.name == "<init>" }.mapNotNull { it.parameterTypes.lastOrNull()?.toString() }.toSet()

/** The static field each class initializer stores the story card's last-shown date key in. */
private fun findStoryCardKeys(classes: Iterable<ClassDef>): Set<String> = classes.flatMap { cls ->
        val code = cls.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList().orEmpty()
        code.indices.filter { ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == STORY_CARD_DATE_KEY }
            .mapNotNull { at -> code.drop(at + 1).firstOrNull { it.opcode == Opcode.SPUT_OBJECT } }
            .map { (it as ReferenceInstruction).reference.toString() }
}.toSet()

/** A CQL result-set column a message row getter reads, with the reader it calls and the type it returns. */
private class MessageColumn(val column: Int, val reader: String, val returns: String)

/*
 * The columns behind the message row getters the unsent and message log hooks call. Through 589 the row's debug string
 * (text=, message_id=, is_unsent= and the rest) named them; 590 dropped it. 589 and 590 number these columns the same,
 * and only the message row reads longs from 68 and 74 and ints from 82 and 83 (the other CQL row family, which also reads
 * a string from 70 and a boolean from 14, reads strings and nullable ints there).
 */
private val TEXT_COLUMN = MessageColumn(70, "getString", "Ljava/lang/String;")
private val MESSAGE_COLUMNS = listOf(
    TEXT_COLUMN,
    MessageColumn(19, "getString", "Ljava/lang/String;"), // message id
    MessageColumn(14, "getBoolean", "Z"), // unsent
    MessageColumn(34, "getString", "Ljava/lang/String;"), // offline threading id
    MessageColumn(74, "getLong", "J"), // time
    MessageColumn(68, "getLong", "J"), // sender
    MessageColumn(82, "getInteger", "I"), // content type
    MessageColumn(83, "getInteger", "I"), // content subtype
)

/** An instance getter that returns one column of a CQL row: the result set, the column number, the reader, the return. */
private fun Method.readsColumn(column: MessageColumn): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != column.returns ||
        parameterTypes.map { it.toString() } != listOf("I")) return false
    val code = implementation?.instructions?.toList() ?: return false
    // Nine covers the id getter's null check and throw.
    return code.size <= 9 && code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == column.column } &&
        code.any { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE &&
                ((insn as ReferenceInstruction).reference as? DexMethodReference)
                    ?.let { it.definingClass == CQL_RESULT_SET && it.name == column.reader } == true
        }
}

/** The CQL row getters that read a message's text column, the way into the message row classes. */
internal val messageTextColumns = MethodCheck {
    val test: MethodTest = { _, m -> m.readsColumn(TEXT_COLUMN) }
    test
}

/**
 * The getters the unsent and message log hooks call on a message row, named by the CQL columns the row classes read.
 * The names are the row interface's, so the list wrapper that serves the same interface answers to them too. Every
 * message row class has to agree on the interface and the names, or none are named and discovery stops.
 */
private fun resolveMessageGetterNames(classes: Iterable<ClassDef>) {
    messageTextGetterName = ""
    messageIdGetterName = ""
    messageIsUnsentGetterName = ""
    messageOtidGetterName = ""
    messageTimestampGetterName = ""
    messageSenderGetterName = ""
    messageContentTypeGetterName = ""
    messageContentSubtypeGetterName = ""
    messageRowInterface = ""
    val rows = messageTextColumns.sites(classes).map { it.first }.distinct().mapNotNull { cls ->
        if (cls.interfaces.size != 1) return@mapNotNull null
        val names = MESSAGE_COLUMNS.map { column ->
            cls.methods.filter { it.readsColumn(column) }.map { it.name }.singleOrNull() ?: return@mapNotNull null
        }
        cls.interfaces.single().toString() to names
    }.distinct()
    val (rowInterface, names) = rows.singleOrNull() ?: return
    messageTextGetterName = names[0]
    messageIdGetterName = names[1]
    messageIsUnsentGetterName = names[2]
    messageOtidGetterName = names[3]
    messageTimestampGetterName = names[4]
    messageSenderGetterName = names[5]
    messageContentTypeGetterName = names[6]
    messageContentSubtypeGetterName = names[7]
    messageRowInterface = rowInterface
}

/**
 * One method findControls looks at, with what its checks read taken out once. The checks read [method], which in the
 * shared walk is its stand-in, and what they find is [own], Messenger's method.
 */
private class ScannedMethod(
    val found: Map<String, MutableList<Method>>,
    val cls: ClassDef,
    val original: String?,
    val method: Method,
    val own: Method,
    val instructions: List<Instruction>,
) {
    val refs = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
    /** Decoded only for a method whose shape passes a cheaper check first (#148, #150). */
    val strings by lazy(LazyThreadSafetyMode.NONE) { refs.filterIsInstance<StringReference>().map { it.string }.toSet() }
    // Read once: a dex-backed method decodes its return and parameter types again on every ask.
    val ret: String = method.returnType
    val params: List<CharSequence> = method.parameterTypes.toList()
    val gate = ret == "Z" && params.isEmpty()

    fun add(key: String) { found.getValue(key).add(own) }
}

/**
 * The checks findControls runs on every method in the app, split over a few functions. Held in findControls itself they
 * made it over 8000 bytes of bytecode, which the JVM never compiles (ART skips methods that size too), so the whole
 * scan ran in the interpreter and took many minutes on a phone (#148, #150).
 *
 * It runs in findControls' shared walk ([check]), which decodes each method once for every check, and keeps what it
 * finds to itself until [finish] adds it to the found hooks where the scan always did. A scan the walk didn't finish
 * starts [again] and [walk]s the classes on its own.
 */
private class ControlScan(
    val peopleJewelKeys: Set<String>,
    val peopleTabHandlers: Set<String>,
    val storyCardKeys: Set<String>,
    val stringTables: Map<String, Map<Int, String>>,
) {
    val found = BASE_PROFILE.hooks.keys.associateWith { mutableListOf<Method>() }
    var searchFieldRender: Method? = null
    var changedViewer = false
    var quicksnapHelper: String? = null
    var viewerRefusal: String? = null
    /** The message row getters' candidates, which wait for the getter names; their checks read no code. */
    val rowGetters = mutableListOf<Pair<ClassDef, Method>>()
    val drawerReaders = mutableListOf<Method>()
    val drawerAnchors = mutableListOf<Method>()
    val drawerInterfaces = mutableMapOf<String, List<String>>()
    val searchIconReaders = mutableListOf<Method>()
    val searchIconAnchors = mutableListOf<Method>()
    // The checks every method meets ask for one string each, so they go by table index instead of decoding the method's
    // strings, which only the shapes that pass a cheaper check get to (#148, #150).
    val drawerAnchor = StringMatch(EMOJI_DRAWER_ANCHOR)
    val searchAnchor = StringMatch(SEARCH_ICON_ANCHOR)
    val aiFab = StringMatch("AiFabComponent")
    val peopleSearch = StringMatch(PEOPLE_SEARCH_SOURCE)
    val drawerRefresh = StringMatch(DRAWER_REFRESH)
    val notesTip = StringMatch(NOTES_TIP_SHEET)
    val reportUserStatus = StringMatch(REPORT_USER_STATUS)
    val updateAppState = StringMatch(UPDATE_APP_STATE)
    val foregroundAvailability = StringMatch(FOREGROUND_AVAILABILITY)

    /** The scan as the shared walk runs it: shown every method in walk order, it keeps Messenger's own and answers no. */
    fun check(): VisitCheck = VisitCheck {
        var last: ClassDef? = null
        var original: String? = null
        val test: MethodTest = { cls, method ->
            if (cls !== last) {
                last = cls
                original = cls.redexOriginal()
            }
            visit(cls, original, method, method.ownMethod())
            false
        }
        test
    }

    /** The scan on its own walk, for when the shared one couldn't take it to the end. */
    fun walk(classes: Iterable<ClassDef>) {
        for (cls in classes) {
            val original = cls.redexOriginal()
            for (method in cls.methods) visit(cls, original, method, method)
        }
    }

    /** A scan with the same inputs that has found nothing yet. */
    fun again() = ControlScan(peopleJewelKeys, peopleTabHandlers, storyCardKeys, stringTables)

    /**
     * Adds what the scan found to [into], where the scan used to add it as it went: nothing else adds these keys before it.
     * The message row getters are checked now that they're named, in walk order, and the viewer's refusal is told.
     */
    fun finish(into: Map<String, MutableList<Method>>) {
        for ((key, methods) in found) into.getValue(key).addAll(methods)
        for ((cls, method) in rowGetters) {
            if (messageTextGetterName.isNotEmpty() && method.name == messageTextGetterName && method.returnType == "Ljava/lang/String;" &&
                cls.isMessageRow()) into.getValue("unsent_indicator").add(method)
            if (messageIsUnsentGetterName.isNotEmpty() && method.name == messageIsUnsentGetterName && method.returnType == "Z" &&
                cls.isMessageRow()) into.getValue("delta_unsent").add(method)
        }
        if (changedViewer) screenshotViewerRefusal = viewerRefusal
    }

    fun visit(cls: ClassDef, original: String?, method: Method, own: Method) {
        if ((cls.type == EPHEMERAL_VIEWER && (method.isEphemeralDialog() || method.name == "onResume")) ||
            (cls.type == QUICKSNAP_VIEWER && method.name == "onCreateView")) {
            try {
                // 588's Quicksnap viewer hands its window to a helper, which is checked once every class is in.
                val helper = if (cls.type == QUICKSNAP_VIEWER) method.quicksnapSecureHelper() else null
                if (helper != null) quicksnapHelper = helper
                else {
                    method.screenshotViewerSites()
                    found.getValue("screenshot_viewers").add(own)
                }
            } catch (refusal: PatchException) {
                // The reason would be lost behind the generic "hooks differ", so validateControls repeats it.
                changedViewer = true
                viewerRefusal = refusal.message
            }
        }
        val code = method.implementation?.instructions ?: return
        // The walk's stand-in decoded its code into a list the other checks read too, so it isn't copied again.
        val scanned = ScannedMethod(found, cls, original, method, own, code as? List<Instruction> ?: code.toList())
        flagsAndGates(scanned)
        privacyAndMenus(scanned)
        storiesAndChats(scanned)
    }

    private fun flagsAndGates(scanned: ScannedMethod): Unit = with(scanned) {
        if (instructions.any { it.isEmojiDrawerFlag() }) {
            drawerReaders.add(own)
            drawerInterfaces[cls.type] = cls.interfaces.toList()
        }
        if (refs.any { drawerAnchor.matches(it) }) drawerAnchors.add(own)
        if (instructions.any { it.isSearchIconFlag() }) searchIconReaders.add(own)
        if (refs.any { searchAnchor.matches(it) }) searchIconAnchors.add(own)
        if (ret == "Z" && (params.isEmpty() ||
            (AccessFlags.STATIC.isSet(method.accessFlags) && params == listOf(cls.type)))) {
            val anchors = strings + method.tableStrings(stringTables)
            for ((key, spec) in pluginGates) if (anchors.any { it in spec.anchors }) add(key)
        }
        if (gate && "com.facebook.messaging.friendsinboxunit.plugins.inboxunit.FriendsInboxUnitKillSwitch" in strings) add("stories")
        if (gate) {
            val shortcuts = instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                .filter { it in facebookPlugins }.toSet()
            // A gate that builds only the chat details Profile button gets its own key, so Keep the Profile button can spare it.
            if (shortcuts == setOf(FACEBOOK_PROFILE_BUTTON)) add(FACEBOOK_PROFILE)
            else if (shortcuts.isNotEmpty()) add("facebook")
        }
        if (gate && strings.any {
            it == "com.facebook.messaging.navigation.plugins.aicreationfolder.folderitem.AiCreationFolderItem" ||
                it == "com.facebook.messaging.navigation.plugins.aihomefolder.folderitem.AiHomeFolderItem"
        }) add("ai_menu")
        if (refs.any { aiFab.matches(it) } && instructions.any { it.opcode == Opcode.RETURN_OBJECT }) add("ai_fab")
        // 590's Muse inbox FAB is a separate Litho component from the Meta AI FAB above (#371; found by csagataj2 in
        // PR #402). Its render returns the whole FAB tree, and the component holds the preload state in a field of its
        // own kept class. That field is the anchor, so the obfuscated component and context types can move.
        if (method.name == "render" && params.size == 1 && ret.startsWith("L") &&
            instructions.any { it.opcode == Opcode.RETURN_OBJECT } &&
            cls.fields.any { it.type == MUSE_INBOX_FAB_PRELOAD }) add("muse_fab")
        if (method.name == "run" && ret == "V" && params.isEmpty()) {
            if (original == "InboxSubtabsItemSupplierImplementation\$onSubscribe\$1") add("subtabs")
            if (original == "ConversationTypingContext\$sendActiveStateRunnable\$1") add("typing")
            if (original == "SecureWindowUtils\$1") add("allow_screenshot")
        }
        // 591's device check for bubbles answers with the reason it said no, from its own instance.
        if (ret == "Ljava/lang/String;" && AccessFlags.STATIC.isSet(method.accessFlags) && params.singleOrNull()?.toString() == cls.type &&
            refs.any { it.toString() == "Landroid/os/Build\$VERSION;->SDK_INT:I" } &&
            refs.any { it.toString() == "Landroid/app/ActivityManager;->isLowRamDevice()Z" }) add("bubbles")
        if (!AccessFlags.STATIC.isSet(method.accessFlags) && ret == "Z" &&
            params == listOf(BUBBLE_SESSION) && instructions.any {
                it.opcode == Opcode.CONST_WIDE && (it as? WideLiteralInstruction)?.wideLiteral == BUBBLE_ROLLOUT
            }) add("bubble_mode")
    }

    private fun privacyAndMenus(scanned: ScannedMethod): Unit = with(scanned) {
        // The external-browser check is the launcher's own (Uri, session) instance check; it logs no skip reason.
        if (ret == "Z" && cls.type == MESSENGER_BROWSER_LAUNCHER && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            params == listOf("Landroid/net/Uri;", BUBBLE_SESSION)) add("browser")
        // #358: the reason check the launcher's coroutine route asks instead, the one that loads both of its reasons.
        if (ret == "Ljava/lang/String;" && cls.type == MESSENGER_BROWSER_LAUNCHER && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            params.size == 3 && params[0] == "Landroid/net/Uri;" && params[1] == BUBBLE_SESSION &&
            strings.containsAll(setOf(BROWSER_NO_CAPABILITY, USER_PREFERS_EXTERNAL))) add(BROWSER_REASON)
        // #415: the link openers that hand a link to the Facebook app by name, each route named, when every route proves.
        // Every 591 site takes the Context first and the link's Uri, so that cheap check runs before the strings.
        if (params.firstOrNull()?.toString() == "Landroid/content/Context;" &&
            params.any { it.toString() == "Landroid/net/Uri;" } &&
            strings.any { it in FACEBOOK_APP_TAGS } && method.facebookAppAnswersOrNull() != null) add(FACEBOOK_APP)
        // #306: the typed-face table, the one String to String lookup asking its own class's (String, int) face numbers.
        if (ret == "Ljava/lang/String;" && params.size == 1 && params[0].toString() == "Ljava/lang/String;" &&
            method.isEmoticonTable(cls)) add(EMOTICON_TABLE)
        if (ret == "Z" && AccessFlags.STATIC.isSet(method.accessFlags) && method.isPeopleSectionShape() &&
            refs.any { it.toString() in peopleJewelKeys } && refs.any { it.toString() == activeProfile.preferenceGetter }) add("people_jewel")
        if (AccessFlags.STATIC.isSet(method.accessFlags) && ret == "V" && params == listOf(cls.type) && cls.type in peopleTabHandlers &&
            refs.any { (it as? FieldReference)?.let { f -> f.definingClass == cls.type && f.type == IMMUTABLE_LIST } == true }) add("people_tab")
        if (!AccessFlags.STATIC.isSet(method.accessFlags) && refs.any { peopleSearch.matches(it) } &&
            strings.containsAll(setOf(PEOPLE_SEARCH_SOURCE, "Failed to load people you may know"))) add("people_search")
        if (AccessFlags.STATIC.isSet(method.accessFlags) && ret == "V" && params == listOf(cls.type) &&
            STORY_SUGGESTIONS_QUERY in strings + method.tableStrings(stringTables)) add("people_story")
        // The chat list supplier's items read, which first traces under its own name.
        if (cls.type == INBOX_SUPPLIER && !AccessFlags.STATIC.isSet(method.accessFlags) && ret == IMMUTABLE_LIST &&
            params.isEmpty() && INBOX_ITEMS_TRACE in strings) { add(INBOX_REFRESH_HOOK); add(PIN_LIST); add(HIDDEN_CHAT_LIST) }
        if (cls.type == "Lcom/facebook/screenshot/ScreenshotContentObserver;" && method.name == "onChange" &&
            ret == "V") add("allow_screenshot")
        // Android 14 and newer report a screenshot here, and Messenger turns it into the in-chat notice.
        if (method.name == "onScreenCaptured" && ret == "V" && params.isEmpty() &&
            SCREEN_CAPTURE_CALLBACK in cls.interfaces) add("allow_screenshot")
        // Photo and media viewers in protected chats lock their window through this one helper.
        if (ret == "V" && params == listOf("Landroid/view/Window;") &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == FLAG_SECURE } &&
            refs.any { it.toString() == "Landroid/view/Window;->addFlags(I)V" }) add("allow_screenshot")
        // Our own active status: the msys self-report, the msys app-state report, the gateway stream's write request
        // (#243) and each MQTT client-settings publisher.
        if (cls.type == PRESENCE_MANAGER && ret == "V" && params == listOf("Z") &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && refs.any { reportUserStatus.matches(it) }) add(APPEAR_OFFLINE)
        if (ret == "V" && params == listOf("Z") && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            refs.any { updateAppState.matches(it) } && MSYS_PRESENCE_UPDATE in strings) add(APPEAR_OFFLINE)
        if (cls.type == PRESENCE_WRITE_REQUEST && method.name == "<init>" && params == PRESENCE_WRITE_PARAMETERS) add(APPEAR_OFFLINE)
        if (ret == "V" && params.size == 2 && params[0] == FB_SHARED_PREFERENCES &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && refs.any { foregroundAvailability.matches(it) } &&
            CLIENT_SETTINGS_TOPIC in strings) add(AVAILABILITY_SETTING)
        if (cls.type == MEDIA_TRANSCODER && method.hookId() in ORIGINAL_PHOTO_HOOKS) add("original_photo")
        if (cls.type == MEDIA_TRANSCODER && method.hookId() == TRANSCODE_CONFIG) add(PHOTO_DETAILS_CONFIG)
        if (cls.type == MEDIA_TRANSCODER && method.isVideoTranscode(strings)) {
            add(ORIGINAL_VIDEO)
            if (method.parsesTranscodeSource()) add(XHE_TRANSCODE)
        }
        // 590 looks the revoke action up in a string table.
        if (ret == "V" && method.isKeepUnsentShape() &&
            (strings.any { "ACTION_REVOKE_MESSAGE" in it } || method.tableStrings(activeStringTables).any { "ACTION_REVOKE_MESSAGE" in it })) add("keep_unsent")
        // The unsent hooks are a message row's text and unsent getters, named once the walk is done, so finish checks these.
        // Both row shapes serve one interface.
        if (params == listOf("I") && (ret == "Ljava/lang/String;" || ret == "Z") && cls.interfaces.size == 1) rowGetters.add(cls to own)
        // The gates are private instance methods with no parameter.
        if (ret == "Z" && params.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            strings.any { "SearchAiagentImplementationsKillSwitch" in it }) add("ai_search")
        if (ret == "Landroid/graphics/Typeface;" && params.isEmpty() &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            "FacebookEmojiTypefaceProviderImpl" in strings) add("emoji_typeface")
        if (ret == "Ljava/util/ArrayList;" && params.size == 1 &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            strings.any { "settingsfolder.folderitem.SettingsFolderItem" in it }) add("menu_settings")
        if (ret == "V" && params.size == 2 &&
            params[1] == "I" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            strings.contains("Unknown ViewHolder")) add("menu_settings")
        if (method.name == "onClick" && ret == "V" &&
            params == listOf("Landroid/view/View;") &&
            DRAWER_FOLDER_SELECTED in strings) add("menu_settings")
        if (ret == "V" && params.isEmpty() &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && refs.any { drawerRefresh.matches(it) }) add("menu_settings")
    }

    private fun storiesAndChats(scanned: ScannedMethod): Unit = with(scanned) {
        // The sticker keyboard's tab list is filled inline in a composer factory method that reads the avatar
        // tab's activate event and builds the list (returned through 589; 590 inlines it into a void method).
        if ((ret == IMMUTABLE_LIST || ret == "V") && cls.type == COMPOSER_FACTORY &&
            refs.any { it.toString().startsWith("$AVATAR_TAB_EVENT->") } &&
            refs.any { it.toString().startsWith("$IMMUTABLE_LIST->builder()") }) add("avatar_tabs")
        if (method.name == "render" && SEARCH_CLEAR_TAG in strings) searchFieldRender = own
        // Encrypted chats send typing through this msys mailbox call (thread id, typing).
        if (params == listOf("Ljava/lang/String;", "Z") && TYPING_MAILBOX_CALL in strings) add("typing_mailbox")
        // An open chat marks itself read, which also sends Seen, only through the job its seen handler schedules here.
        if (method.isChatSeenBroadcast()) add(HIDE_READ_RECEIPTS)
        if (method.isReplyReadDispatch()) add(REPLY_READ)
        // Delivered goes out as a batch from one manager, which publishes its own op name over its own topic.
        if (method.isDeliveryReceiptSend()) add(DELIVERY_RECEIPT)
        // Opening a story card sends its seen state through the handler Messenger tags with this name.
        if (ret == "V" && params == listOf(MONTAGE_CARD, "Z") &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && STORY_MARK_READ_TAG in strings) add("anonymous_stories")
        // Every story preview is built here, so a card opened anonymously can start out seen in the chat list.
        if (cls.type == MONTAGE_BUCKET_PREVIEW && method.name == "<init>" &&
            params.any { it.toString() == MONTAGE_CARD }) add("anonymous_stories")
        // The story viewer's More options button builds its menu here, your own story's Save item included. 589 moves
        // the button's body out of onClick into a static (owner, View, int) method of the same class, (View, owner, int)
        // on 347826144.
        if (ret == "V" && method.isStoryMenuBuilderShape() && STORY_MENU_TAG in strings) add("save_stories")
        // Notes open every tip sheet through this one suspend call, which returns whether it showed one.
        if (!AccessFlags.STATIC.isSet(method.accessFlags) && ret == "Ljava/lang/Object;" && refs.any { notesTip.matches(it) } &&
            strings.containsAll(setOf(NOTES_TIP_SHEET, NOTES_TIP_TYPE_ARG))) add("growth_notes")
        // The story viewer adds its Share your own story card only while this daily cap check passes.
        if (AccessFlags.STATIC.isSet(method.accessFlags) && ret == "Z" && params == listOf(cls.type) &&
            refs.any { it.toString() in storyCardKeys }) add("growth_story_card")
        // The chat header shows its Turn on active status line only while this upsell check passes.
        if (AccessFlags.STATIC.isSet(method.accessFlags) && ret == "Z" && params.size == 2 &&
            params[0].toString() == FB_USER_SESSION && ACTIVE_STATUS_UPSELL_KEY in strings) add("growth_active_status")
        if (cls.type == ANDROIDX_FRAGMENT && method.hookId() == FRAGMENT_ANIMATION) add("chat_animation")
        // The chat and the inbox under it inherit that answer. androidx needs each fragment's no-argument
        // constructor, so it names the class the animation hook tells apart.
        if (method.name == "<init>" && params.isEmpty()) {
            if (original == CHAT_FRAGMENT_NAME) add("chat_fragment")
            if (original == "M4TabNavigationFragment") add("chat_inbox")
        }
        // Six controls open at the chat's own view handover: the jump menu, the screenshot block, the dimmer, the
        // translucent bars, the chat bar's + menu and the pinned message bar.
        if (original == CHAT_FRAGMENT_NAME && method.isChatJumpView()) {
            add(CHAT_JUMP)
            add(SECURE_CHAT)
            add(INVISIBLE_BUTTONS)
            add(IOS_BARS)
            add(CHAT_BAR_PLUS)
            add(PINNED_BAR)
        }
        // Chats on Messenger's older route open in this fragment, which loads its own animation.
        if (original == "ThreadViewFragment" && method.name == "onCreateAnimation" &&
            method.hookId() == "${cls.type}->onCreateAnimation(IZI)$ANIMATION") add("chat_legacy")
    }
}

internal fun validateControls(
    found: Map<String, List<Method>>,
    selected: Set<String> = activeProfile.hooks.keys,
    versions: Map<String, List<Int>> = MessengerTarget.VERSIONS,
) {
    for (feature in selected) {
        val expected = activeProfile.hooks.getValue(feature)
        val actual = found[feature].orEmpty().map { it.hookId() }
        if (actual.size != expected.size || actual.toSet() != expected) {
            val why = screenshotViewerRefusal?.takeIf { feature == "screenshot_viewers" }?.let { " $it." } ?: ""
            throw PatchException("Messenger controls: $feature hooks differ from the tested build.$why " +
                "Use an unmodified Messenger ${MessengerTarget.supportedApks(versions)}.")
        }
    }
}

/** Why the screenshot viewer hooks were dropped during discovery, so the refusal can say more than "differ". */
internal var screenshotViewerRefusal: String? = null

/** New plugin gates use the same switch/pause contract without one Java getter per feature. */
internal fun MutableMethod.injectFeatureSwitch(key: String) {
    validateScratch()
    if (returnType != "Z") throw PatchException("Messenger controls: expected a boolean plugin gate")
    addInstructionsWithLabels(0, """
        const-string v0, "$key"
        invoke-static {v0}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        const/4 v0, 0x0
        return v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/**
 * A plugin composite asks each gate when it counts and lists its plugins, again when it registers their listeners and
 * again when it removes them, so Messenger caches the first answer in the composite. An enabled switch stores Messenger's
 * own disabled marker there before answering false. An answer already cached, ours or Messenger's, stands until the
 * next composite reads the switch again, so a switch, Pause or safe-mode change can't split one composite's calls.
 */
internal fun MutableMethod.injectPluginGate(key: String) {
    validatePluginGate()
    val code = implementation!!.instructions
    val self = implementation!!.registerCount - 1
    val cache = (code.elementAt(pluginGateHead()) as ReferenceInstruction).reference
    val disabled = (code[code.size - 4] as ReferenceInstruction).reference
    // Past v15 iget-object and iput-object can't name this, so a wide gate reads it through v0 and v1 the way its own head does.
    val (read, write) = if (self < 16) "iget-object v0, v$self, $cache" to "iput-object v0, v$self, $cache"
    else "move-object/from16 v0, v$self\niget-object v0, v0, $cache" to "move-object/from16 v1, v$self\niput-object v0, v1, $cache"
    addInstructionsWithLabels(0, """
        $read
        if-nez v0, :stock_behavior
        const-string v0, "$key"
        invoke-static {v0}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        sget-object v0, $disabled
        $write
        const/4 v0, 0x0
        return v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/**
 * Where a plugin gate's cache read is: first, or second after a gate with more than 16 registers copies this into v0
 * with `move-object/from16` (588's thread settings composites, whose Customize gates take 22).
 */
private fun MutableMethod.pluginGateHead(): Int =
    if (implementation!!.instructions.firstOrNull()?.opcode == Opcode.MOVE_OBJECT_FROM16) 1 else 0

/** The notes tip launcher: an instance suspend call whose result is whether it showed a sheet. */
internal fun MutableMethod.validateNotesTips() {
    validateScratch()
    val strings = implementation!!.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "Ljava/lang/Object;" ||
        NOTES_TIP_SHEET !in strings || NOTES_TIP_TYPE_ARG !in strings) {
        throw PatchException("Messenger controls: the notes tip launcher no longer matches the tested build")
    }
}

/** While the switch is on the launcher answers "showed nothing", the same result callers get once every tip is seen. */
internal fun MutableMethod.injectNotesTips() {
    validateNotesTips()
    addInstructionsWithLabels(0, """
        const-string v0, "growth"
        invoke-static {v0}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/** Require the observed plugin cache contract, including the polarity of its disabled return. */
internal fun MutableMethod.validatePluginGate() {
    validateScratch()
    val code = implementation!!.instructions
    val self = implementation!!.registerCount - 1
    val head = pluginGateHead()
    // A wide gate's copy of this: v0 from this, and nothing but the tail's sentinel load or a rethrow handler writes v0.
    val copy = code.firstOrNull() as? TwoRegisterInstruction
    val rethrown = rethrowOnlyWrites(code, implementation!!.tryBlocks)
    val handlers = rethrown.flatMap { start -> start..(start + 1 until code.size).first { code[it].opcode == Opcode.THROW } }.toSet()
    val first = code.getOrNull(head) as? TwoRegisterInstruction
    val enabled = code.getOrNull(head + 1)
    val disabled = code.getOrNull(head + 2)
    val enabledRegister = (enabled as? OneRegisterInstruction)?.registerA
    val disabledRegister = (disabled as? OneRegisterInstruction)?.registerA
    val tail = code.takeLast(5)
    val cache = tail.getOrNull(0) as? TwoRegisterInstruction
    val compare = tail.getOrNull(2) as? TwoRegisterInstruction
    if ((head == 1 && (copy?.registerA != 0 || copy.registerB != self || first?.registerB != 0 || first.registerA != 1 ||
            (1 until code.size - 5).any { it !in handlers && code[it].writesEither(0, null) })) ||
        (head == 0 && (first?.registerA != 0 || first.registerB != self)) ||
        code.elementAtOrNull(head)?.opcode != Opcode.IGET_OBJECT || first == null ||
        enabled?.opcode != Opcode.CONST_4 || (enabled as? WideLiteralInstruction)?.wideLiteral != 1L ||
        disabled?.opcode != Opcode.CONST_4 || (disabled as? WideLiteralInstruction)?.wideLiteral != 0L ||
        enabledRegister !in 2 until self ||
        disabledRegister !in 2 until self || enabledRegister == disabledRegister ||
        code.withIndex().drop(head + 3).any { (index, instruction) -> index !in rethrown && instruction.writesEither(enabledRegister, disabledRegister) } ||
        tail.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.RETURN, Opcode.RETURN) ||
        cache?.registerA != 1 || cache.registerB != first.registerB ||
        (tail[0] as? ReferenceInstruction)?.reference != (code[head] as? ReferenceInstruction)?.reference ||
        (tail[1] as? ReferenceInstruction)?.reference.toString() != activeProfile.pluginSentinel ||
        (tail[1] as? OneRegisterInstruction)?.registerA != 0 || compare?.registerA != 1 || compare.registerB != 0 ||
        (tail[2] as? OffsetInstruction)?.codeOffset != 3 ||
        (tail[3] as? OneRegisterInstruction)?.registerA != (enabled as? OneRegisterInstruction)?.registerA ||
        (tail[4] as? OneRegisterInstruction)?.registerA != (disabled as? OneRegisterInstruction)?.registerA) {
        throw PatchException("Messenger controls: plugin enable/disable behavior changed in ${hookId()}. Use an unmodified supported APK.")
    }
}

/** Whether [this] writes register [first] or [second], counting the high half of a wide write. */
private fun Instruction.writesEither(first: Int?, second: Int?): Boolean {
    val destination = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && (destination == first || destination == second ||
        (opcode.setsWideRegister() && (destination + 1 == first || destination + 1 == second)))
}

private val RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)

/**
 * Indexes of the move-exception writes that can only be rethrown. From the move-exception to the first throw nothing
 * returns, branches or switches out, writes the caught register again or sits inside a try block, and that throw
 * rethrows the caught register. 584.1's plugin gates reuse their 0 register in such a systrace handler, which never
 * reaches the gate's returns.
 */
internal fun rethrowOnlyWrites(code: List<Instruction>, tryBlocks: List<com.android.tools.smali.dexlib2.iface.TryBlock<*>>): Set<Int> {
    val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    return code.indices.filter { start ->
        val caught = (code[start] as? OneRegisterInstruction)?.registerA
        val end = (start + 1 until code.size).firstOrNull { code[it].opcode == Opcode.THROW }
        code[start].opcode == Opcode.MOVE_EXCEPTION && caught != null && end != null &&
            (code[end] as OneRegisterInstruction).registerA == caught &&
            tryBlocks.none { block ->
                block.startCodeAddress < addresses[end + 1] && addresses[start] < block.startCodeAddress + block.codeUnitCount
            } &&
            (start + 1 until end).all { i ->
                val instruction = code[i]
                val target = (instruction as? OffsetInstruction)?.let { addresses[i] + it.codeOffset }
                instruction.opcode !in RETURNS && !instruction.writesEither(caught, null) &&
                    (target == null || target in addresses[start + 1]..addresses[end])
            }
    }.toSet()
}

/** v0 must be a local register, never a parameter overwritten on the stock branch. */
internal fun MutableMethod.validateScratch() {
    val parameterWords = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if ((implementation?.registerCount ?: 0) <= parameterWords) {
        throw PatchException("Messenger controls: no local register in ${hookId()}")
    }
}

/**
 * [getter] is the whole reference, like "$SETTINGS->hideStories()Z", written out where it's passed so the patcher DEX
 * holds it as one string the catalog check can find in the packaged extension.
 */
internal fun MutableMethod.injectSwitch(getter: String, result: String) {
    // Checked by parts: a "Settings;->" literal of its own would read as a half-built reference to the catalog check.
    if (getter.substringBefore("->", "") != SETTINGS || !getter.endsWith("()Z")) throw PatchException("Messenger controls: $getter isn't a Settings switch")
    validateSwitch()
    val returnCode = when (returnType) {
        "V" -> "return-void"
        "Z" -> "const/4 v0, $result\nreturn v0"
        else -> {
            "const/4 v0, 0x0\nreturn-object v0"
        }
    }
    addInstructionsWithLabels(0, """
        invoke-static {}, $getter
        move-result v0
        if-eqz v0, :stock_behavior
        $returnCode
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

internal fun MutableMethod.validateSwitch() {
    validateScratch()
    if (returnType != "V" && returnType != "Z" && !returnType.startsWith("L")) {
        throw PatchException("Unexpected hook return type: $returnType")
    }
}

internal fun MutableMethod.validateOriginalPhoto() {
    validateScratch()
    if (AccessFlags.STATIC.isSet(accessFlags) || hookId() !in ORIGINAL_PHOTO_HOOKS) {
        throw PatchException("Messenger controls: unexpected photo transcoder ${hookId()}")
    }
    when (hookId()) {
        TRANSCODE_CONFIG -> transcodeConfigReturn()
        DECODE_BITMAP -> decodeFileCall()
        IMAGE_TRANSCODE_QUALITY -> validateImageQuality()
    }
}

/** getTranscodeConfig's one return, of the map it filled with the native transcoder's switch among the rest. */
private fun Method.transcodeConfigReturn(): Int {
    val code = implementation!!.instructions.toList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.size != 1 || code.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "ENABLE_UIT_TRANSCODING" }) {
        throw PatchException("Messenger controls: the photo transcoder's config changed in ${hookId()}")
    }
    return returns.single()
}

/** decodeBitmap's one whole-file decode, ahead of the shrink to its limits, which its new prologue has to reach first. */
private fun Method.decodeFileCall(): Int {
    val code = implementation!!.instructions.toList()
    val calls = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference?.toString() == DECODE_FILE }
    val call = calls.singleOrNull()?.let(code::get)
    // 584.1 routes the shrink through Messenger's own static helper rather than Bitmap.createScaledBitmap.
    val scale = code.indexOfFirst { instruction ->
        instruction.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
            ((instruction as? ReferenceInstruction)?.reference as? DexMethodReference)?.let { reference ->
                reference.returnType == BITMAP && reference.parameterTypes.map(CharSequence::toString) in SCALE_BITMAP_PARAMS
            } == true
    }
    if (call == null || call.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) || call.registerList().size != 1 ||
        scale < calls.single() || 0 in jumpTargets()) {
        throw PatchException("Messenger controls: the photo transcoder's decode changed in ${hookId()}")
    }
    return calls.single()
}

private fun Instruction.registerList(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

/**
 * Hands an HD photo back as its own file; OriginalPhoto returns null or false to let the stock transcode run. On 583's
 * route it picks the Java transcoder and lets decodeBitmap keep an HD photo's size, decoding no larger than it needs.
 */
internal fun MutableMethod.injectOriginalPhoto() {
    validateOriginalPhoto()
    when (hookId()) {
        TRANSCODE_CONFIG -> {
            val at = transcodeConfigReturn()
            val config = (getInstruction(at) as OneRegisterInstruction).registerA
            // The return's own slot becomes the call, so anything that jumps to the return runs it too.
            replaceInstruction(at, "invoke-static/range {v$config .. v$config}, $ORIGINAL_PHOTO->transcodeConfig(Ljava/util/Map;)V")
            addInstructions(at + 1, "return-object v$config")
            return
        }
        DECODE_BITMAP -> {
            val at = decodeFileCall()
            val path = getInstruction(at).registerList().single()
            replaceInstruction(at, "invoke-static/range {v$path .. v$path}, $ORIGINAL_PHOTO->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;")
            // The URL is p1 and the width and height limits p2-p3 and p4-p5, which Messenger reads only after this.
            addInstructions(0, """
                invoke-static/range {p1 .. p5}, $ORIGINAL_PHOTO->decodeWidth(Ljava/lang/String;DD)D
                move-result-wide p2
                invoke-static/range {p1 .. p5}, $ORIGINAL_PHOTO->decodeHeight(Ljava/lang/String;DD)D
                move-result-wide p4
            """.trimIndent())
            return
        }
        IMAGE_TRANSCODE_QUALITY -> {
            injectImageQuality()
            return
        }
    }
    // The URL, target width and height, options, extras and (async) callback sit in one run of parameter registers.
    val call = if (returnType == "[B") """
        invoke-static/range {p1 .. p7}, $ORIGINAL_PHOTO->sync(Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;)[B
        move-result-object v0
        if-eqz v0, :stock_behavior
        return-object v0
    """ else """
        invoke-static/range {p1 .. p8}, $ORIGINAL_PHOTO->async(Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        return-void
    """
    addInstructionsWithLabels(0, call.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

private const val SUBTABS_SUPPLIER_CLASS =
    "Lcom/facebook/messaging/inboxsubtabs/plugins/subtabs/itemsupplier/InboxSubtabsItemSupplierImplementation;"

/**
 * 584 reads the visibility flag through a holder object: the supplier into v0 from this, its A07 holder into v0, the
 * holder's AtomicBoolean into v1, 1 into v0, then v1.set(v0).
 */
internal fun MutableMethod.validateSubtabs() {
    val instructions = implementation!!.instructions
    val literal = instructions.getOrNull(3)
    val supplier = instructions.getOrNull(0) as? TwoRegisterInstruction
    val holder = instructions.getOrNull(1) as? TwoRegisterInstruction
    val flag = instructions.getOrNull(2) as? TwoRegisterInstruction
    val setter = instructions.getOrNull(4) as? FiveRegisterInstruction
    val holderRef = (instructions.getOrNull(1) as? ReferenceInstruction)?.reference as? FieldReference
    val flagRef = (instructions.getOrNull(2) as? ReferenceInstruction)?.reference as? FieldReference
    if (implementation!!.registerCount != 3 || instructions.map { it.opcode } !=
        listOf(Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.CONST_4, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) ||
        supplier?.registerA != 0 || supplier.registerB != 2 || holder?.registerA != 0 || holder.registerB != 0 ||
        flag?.registerA != 1 || flag.registerB != 0 ||
        setter?.registerCount != 2 || setter.registerC != 1 || setter.registerD != 0 ||
        (literal as? OneRegisterInstruction)?.registerA != 0 ||
        (literal as? WideLiteralInstruction)?.wideLiteral != 1L ||
        (instructions[0] as? ReferenceInstruction)?.reference.toString() != activeProfile.subtabsSupplier ||
        holderRef == null || holderRef.definingClass != SUBTABS_SUPPLIER_CLASS || holderRef.name != "A07" ||
        flagRef == null || flagRef.definingClass != holderRef.type || flagRef.name != "A00" ||
        flagRef.type != "Ljava/util/concurrent/atomic/AtomicBoolean;" ||
        (instructions[4] as? ReferenceInstruction)?.reference.toString() != "Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V") {
        throw PatchException("Messenger controls: inbox tabs no longer use the checked visibility flag")
    }
}

internal fun MutableMethod.injectSubtabs() {
    validateSubtabs()
    addInstructions(4, "invoke-static {v0}, $SETTINGS->showSubtabs(Z)Z\nmove-result v0")
}

/**
 * How 584 reads the external-browser preference: a check that keeps the false default in v2 and returns when the
 * answer is on. 584.0 gives it eight registers, 584.1 nine.
 */
private val BROWSER_PREFERENCE_REGISTERS = setOf(8, 9)
private const val BROWSER_PREFERENCE_DEFAULT = 2

internal fun MutableMethod.validateBrowserPreference(): Int {
    val instructions = implementation!!.instructions
    val key = activeProfile.browserPreferenceIndex
    val getter = instructions.getOrNull(key + 1) as? FiveRegisterInstruction
    if (AccessFlags.STATIC.isSet(accessFlags) || implementation!!.registerCount !in BROWSER_PREFERENCE_REGISTERS ||
        parameterTypes != listOf("Landroid/net/Uri;", "Lcom/facebook/auth/usersession/FbUserSession;") ||
        returnType != "Z" || instructions.getOrNull(key)?.opcode != Opcode.SGET_OBJECT ||
        (instructions[key] as? OneRegisterInstruction)?.registerA != 0 ||
        instructions.getOrNull(key + 1)?.opcode != Opcode.INVOKE_INTERFACE ||
        getter?.registerCount != 3 || getter.registerC != 1 || getter.registerD != 0 || getter.registerE != BROWSER_PREFERENCE_DEFAULT ||
        (instructions.getOrNull(key) as? ReferenceInstruction)?.reference.toString() != activeProfile.browserPreferenceKey ||
        (instructions.getOrNull(key + 1) as? ReferenceInstruction)?.reference.toString() != activeProfile.preferenceGetter ||
        instructions.getOrNull(key + 2)?.opcode != Opcode.MOVE_RESULT ||
        (instructions[key + 2] as? OneRegisterInstruction)?.registerA != 0 ||
        instructions.getOrNull(key + 3)?.opcode != Opcode.IF_NEZ ||
        (instructions[key + 3] as? OneRegisterInstruction)?.registerA != 0) {
        throw PatchException("Messenger controls: external-browser preference no longer matches the tested build")
    }
    return key + 3
}

internal fun MutableMethod.injectBrowserPreference() {
    val branch = validateBrowserPreference()
    // p1 is the Uri. The check returns on v0 being true as "open it outside", so the stock branch takes the answer.
    addInstructions(branch, "invoke-static {v0, p1}, $SETTINGS->preferExternalBrowser(ZLandroid/net/Uri;)Z\nmove-result v0")
}

internal const val BROWSER_REASON = "browser_reason"

/** What the launcher's reason check answers when Messenger's own "open links externally" preference says yes. */
internal const val USER_PREFERS_EXTERNAL = "user_prefers_external"

/** What it answers first, when Messenger's own browser can't take the link. Only this method loads both. */
internal const val BROWSER_NO_CAPABILITY = "no_capability"

/**
 * #358: the launcher's coroutine route, which its own entries and a shared link's card take, asks this method and never
 * the "browser" check whether a link leaves Messenger. It's the launcher's one instance method taking the link, the
 * session and the screen and answering a String: a boolean preference read, its move-result, an if-eqz on that result
 * past the answer, then "user_prefers_external" and its return. Returns the move-result's index, where the answer goes
 * through the same helper the "browser" check asks.
 */
internal fun Method.browserReasonAnswer(): Int {
    fun changed(): Nothing = throw PatchException("Messenger controls: the browser launcher's external-link reason no longer matches the tested build")
    val code = implementation?.instructions?.toList() ?: changed()
    val params = parameterTypes.map { it.toString() }
    if (definingClass != MESSENGER_BROWSER_LAUNCHER || returnType != "Ljava/lang/String;" || params.size != 3 ||
        params[0] != "Landroid/net/Uri;" || params[1] != BUBBLE_SESSION || AccessFlags.STATIC.isSet(accessFlags)) changed()
    val answer = code.indices.singleOrNull { i ->
        ((code[i] as? ReferenceInstruction)?.reference as? StringReference)?.string == USER_PREFERS_EXTERNAL
    } ?: changed()
    val read = answer - 3
    val call = code.getOrNull(read)
    val result = code.getOrNull(read + 1) as? OneRegisterInstruction
    val branch = code.getOrNull(read + 2) as? OneRegisterInstruction
    val uri = parameterRegister(1)
    if (call?.opcode != Opcode.INVOKE_VIRTUAL || ((call as ReferenceInstruction).reference as? DexMethodReference)?.returnType != "Z" ||
        result == null || code[read + 1].opcode != Opcode.MOVE_RESULT || branch == null || code[read + 2].opcode != Opcode.IF_EQZ ||
        branch.registerA != result.registerA || code[answer].opcode != Opcode.CONST_STRING ||
        code.getOrNull(answer + 1)?.opcode != Opcode.RETURN_OBJECT || (read + 2) in jumpTargets() || uri > 15 ||
        result.registerA > 15 || code.any { (it as? OneRegisterInstruction)?.registerA == uri && it.opcode.setsRegister() }) changed()
    return read + 1
}

/** The preference's answer goes through the same helper the "browser" check asks, so a web link reads as "prefers external". */
internal fun MutableMethod.injectBrowserReason() {
    val at = browserReasonAnswer()
    val answer = (getInstruction(at) as OneRegisterInstruction).registerA
    addInstructions(at + 1, "invoke-static {v$answer, p1}, $SETTINGS->preferExternalBrowser(ZLandroid/net/Uri;)Z\nmove-result v$answer")
}

internal const val FACEBOOK_APP = "facebook_app"

/** The names Messenger's link openers give a hand-off to the Facebook app, one per route (#415). */
internal val FACEBOOK_APP_TAGS = setOf(
    "LinkHandlingHelper#launchFacebookApp:1", "FacebookVideosLinkHandler#createPlatformParams:1", "FacebookLinksHelper#launchFb4a:1",
)

/** How far before its name a route asks the Facebook app's launcher. 591's video route logs a failure in between. */
private const val FACEBOOK_APP_REACH = 40

/** The launcher's "does the Facebook app take this destination" call: one object argument, a boolean answer. */
private fun Instruction.asksFacebookApp(): Boolean {
    val method = (this as? ReferenceInstruction)?.reference as? DexMethodReference ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && method.returnType == "Z" && method.parameterTypes.size == 1 &&
        method.parameterTypes[0].toString().startsWith("L")
}

/**
 * #415: a tapped Facebook link asks the Facebook app's launcher whether the app takes the link and, on a yes, opens the
 * Facebook app by name. Neither `Open web links externally` nor the app Android picks for facebook.com links is asked.
 * Each route names its launch with one of [FACEBOOK_APP_TAGS]. The yes it acts on is the nearest launcher call before
 * the name, its move-result into a four-bit register, then an if-eqz or if-nez on that register (nothing jumps onto
 * it) whose yes side runs straight into the name. Every route of a method asks the same launcher call. Returns the
 * move-results' indexes, last first, so inserting after one keeps the others where they are; null when it doesn't hold.
 */
internal fun Method.facebookAppAnswersOrNull(): List<Int>? {
    val code = implementation?.instructions?.toList() ?: return null
    val tags = code.indices.filter { i -> ((code[i] as? ReferenceInstruction)?.reference as? StringReference)?.string in FACEBOOK_APP_TAGS }
    if (tags.isEmpty()) return null
    val landings = jumpTargets()
    val asked = mutableSetOf<String>()
    val answers = tags.map { tag ->
        val call = (tag - 1 downTo maxOf(0, tag - FACEBOOK_APP_REACH)).firstOrNull { code[it].asksFacebookApp() } ?: return null
        val result = code.getOrNull(call + 1) as? OneRegisterInstruction ?: return null
        val branch = code.getOrNull(call + 2) as? OneRegisterInstruction ?: return null
        if (code[call + 1].opcode != Opcode.MOVE_RESULT || result.registerA > 15 || branch.registerA != result.registerA ||
            (call + 2) in landings) return null
        val yes = when (code[call + 2].opcode) {
            Opcode.IF_EQZ -> call + 3
            Opcode.IF_NEZ -> code.branchTarget(call + 2)
            else -> return null
        }
        if (yes < call + 3 || yes > tag || (yes until tag).any { code[it] is OffsetInstruction || !code[it].opcode.canContinue() }) return null
        asked += ((code[call] as ReferenceInstruction).reference as DexMethodReference).toString()
        call + 1
    }
    if (asked.size != 1) return null
    return answers.distinct().sortedDescending()
}

internal fun Method.facebookAppAnswers(): List<Int> = facebookAppAnswersOrNull()
    ?: throw PatchException("Messenger controls: the Facebook app hand-off no longer matches the tested build")

/** Each yes goes through the extension, which keeps it only when the person's own choices send the link to Facebook. */
internal fun MutableMethod.injectFacebookApp() {
    for (at in facebookAppAnswers()) {
        val answer = (getInstruction(at) as OneRegisterInstruction).registerA
        addInstructions(at + 1, "invoke-static {v$answer}, $SETTINGS->facebookAppTakes(Z)Z\nmove-result v$answer")
    }
}

/** Instruction index a branch lands on, or -1 when it doesn't start an instruction. */
internal fun List<Instruction>.branchTarget(index: Int): Int {
    val offset = (getOrNull(index) as? OffsetInstruction)?.codeOffset ?: return -1
    val target = take(index).sumOf { it.codeUnits } + offset
    var address = 0
    forEachIndexed { i, instruction -> if (address == target) return i; address += instruction.codeUnits }
    return -1
}


/** The register that holds parameter p[n], counting `this` as p0 on an instance method. */
internal fun Method.parameterRegister(n: Int): Int {
    val words = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation!!.registerCount - words + n
}

/** An abstract row wrapper: one interface, one List field and a getCount(), the shape both unsent hooks live in. */
internal fun ClassDef.isRowWrapper(): Boolean =
    AccessFlags.ABSTRACT.isSet(accessFlags) && interfaces.size == 1 &&
        fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.let { it.size == 1 && it[0].type == "Ljava/util/List;" } &&
        methods.any { it.name == "getCount" && it.returnType == "I" && it.parameterTypes.isEmpty() }

internal const val CQL_RESULT_SET = "Lcom/facebook/msys/mci/CQLResultSet;"

/** The getters an encrypted chat's text hook reads besides the message id, by name and return type. */
private fun cqlRowGetters() = listOf(messageOtidGetterName to "Ljava/lang/String;", messageTimestampGetterName to "J",
    messageSenderGetterName to "J", messageContentTypeGetterName to "I", messageContentSubtypeGetterName to "I")

/**
 * A row class built on a CQL result set that serves the message row interface itself, the way encrypted chats get their
 * rows. Its text hook also asks for the row's offline threading id, time, sender, content type and subtype, so a class
 * without those getters is left alone. 589's Redex inlined the constructor of four of its five row classes where
 * they're made (on 347826075 LX/5L4;, and LX/ipP;, LX/ipQ; and LX/ipR;, which the new message list's queries make:
 * new-instance, then the CQL base's own (CQLResultSet) constructor, then the adapter field), so a class with no
 * constructor of its own counts too. 588 had two row classes, both with the constructor.
 */
internal fun ClassDef.isCqlRowWrapper(): Boolean =
    messageRowInterface.isNotEmpty() && cqlRowGetters().all { (name, _) -> name.isNotEmpty() } &&
        !AccessFlags.ABSTRACT.isSet(accessFlags) && !AccessFlags.INTERFACE.isSet(accessFlags) &&
        interfaces.map { it.toString() } == listOf(messageRowInterface) &&
        methods.filter { it.name == "<init>" }.let { inits ->
            inits.isEmpty() || inits.any { it.parameterTypes.map { p -> p.toString() } == listOf(CQL_RESULT_SET) }
        } &&
        cqlRowGetters().all { (name, ret) ->
            methods.any { it.name == name && it.returnType == ret && it.parameterTypes.map { p -> p.toString() } == listOf("I") }
        }

/** The unsent hooks are assembled with the message id getter's name, so an empty or missing one stops discovery. */
internal fun ClassDef.hasMessageIdGetter(): Boolean = messageIdGetterName.isNotEmpty() &&
    methods.any { it.name == messageIdGetterName && it.returnType == "Ljava/lang/String;" && it.parameterTypes == listOf("I") }

/**
 * A class the unsent hooks go in. Both call the wrapper's own message id getter, so the wrapper that holds them has to
 * have one. Encrypted chats read their rows straight from a CQL result set, so those row classes get the same hooks.
 */
private fun ClassDef.isMessageRow(): Boolean = (isRowWrapper() || isCqlRowWrapper()) && hasMessageIdGetter()

/** The class's name before Redex renamed it, which Redex keeps in a field. */
private fun ClassDef.redexOriginal(): String? = fields.firstOrNull { it.name == "__redex_internal_original_name" }
    ?.initialValue.let { (it as? StringEncodedValue)?.value }

/** The Notifications tab's server flag ID as 591 numbers it (590 read 72344098421423677). Meta may renumber it with a release. */
private const val PEOPLE_SERVER_FLAG = 72344081241554544L

/**
 * Where the Notifications tab loads its server flag: the method's only constant with that value, at 17, after the
 * preference branch at 12.
 */
private fun List<Instruction>.peopleFlagIndex(): Int =
    indices.filter { i -> this[i].opcode == Opcode.CONST_WIDE && (this[i] as? WideLiteralInstruction)?.wideLiteral == PEOPLE_SERVER_FLAG }
        .singleOrNull()?.takeIf { it == 17 } ?: -1

/** Whether [this] writes [register], or a wide pair that covers it. */
private fun Instruction.setsPeopleDefault(register: Int): Boolean {
    val target = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && (target == register || (opcode.setsWideRegister() && target + 1 == register))
}

/** The section check takes the suggestions logger, then its owner. */
private fun Method.isPeopleSectionShape() = parameterTypes.map(CharSequence::toString).let { it.size == 2 && it[1] == definingClass }

/**
 * The Notifications tab reads its stock "section hidden" preference into v0 and branches on it. A hidden
 * section is still shown when a server flag (v0, three instructions after its constant) is on; both branches
 * land on the final false return. The false value is a local: v3 of the eight-register body 586 compiles, or v5 of
 * the ten-register one older builds had. Up to 589 the key loads at 8 and the false value at 9; 590 loads the false
 * value at 6 and the key at 9, after the preferences, so each is the last write of its register ahead of the getter at
 * 10, on a straight run with no branch. The body logs a skipped impression under a monitor after the server branch.
 */
internal fun MutableMethod.validatePeopleSection() {
    val code = implementation!!.instructions.toList()
    val getter = code.getOrNull(10) as? FiveRegisterInstruction
    // A local past v0 and v1, which carry the key, the getter and the flag, and below the two parameters.
    val no = getter?.takeIf { it.registerCount == 3 }?.registerE?.takeIf { it in 2 until implementation!!.registerCount - 2 } ?: -1
    val key = (minOf(9, code.lastIndex) downTo 0).firstOrNull { code[it].setsPeopleDefault(0) }?.let(code::get)
    val default = (minOf(9, code.lastIndex) downTo 0).firstOrNull { no >= 0 && code[it].setsPeopleDefault(no) }?.let(code::get)
    val at = code.peopleFlagIndex()
    val flag = code.getOrNull(at)
    val last = code.lastIndex
    // Both branches return it, so nothing between the getter and the server branch may overwrite it.
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || !isPeopleSectionShape() || no < 0 ||
        code.take(12).any { it is OffsetInstruction } ||
        (10..minOf(at + 3, last)).any { code[it].setsPeopleDefault(no) } ||
        flag?.opcode != Opcode.CONST_WIDE || (flag as? OneRegisterInstruction)?.registerA != 0 ||
        code.getOrNull(at + 1)?.opcode != Opcode.INVOKE_STATIC ||
        (code[at + 1] as? ReferenceInstruction)?.reference.toString() != activeProfile.peopleFlagCheck ||
        code.getOrNull(at + 2)?.opcode != Opcode.MOVE_RESULT || (code[at + 2] as? OneRegisterInstruction)?.registerA != 0 ||
        code.getOrNull(at + 3)?.opcode != Opcode.IF_NEZ || (code[at + 3] as? OneRegisterInstruction)?.registerA != 0 ||
        code.branchTarget(12) != last || code.branchTarget(at + 3) != last ||
        code[last].opcode != Opcode.RETURN || (code[last] as? OneRegisterInstruction)?.registerA != no ||
        code[last - 1].opcode != Opcode.RETURN || (code[last - 1] as? OneRegisterInstruction)?.registerA != 0 ||
        code[last - 2].opcode != Opcode.CONST_4 || (code[last - 2] as? WideLiteralInstruction)?.wideLiteral != 1L ||
        key?.opcode != Opcode.SGET_OBJECT || (key as? OneRegisterInstruction)?.registerA != 0 ||
        (key as? ReferenceInstruction)?.reference.toString() != activeProfile.peopleKey ||
        default?.opcode != Opcode.CONST_4 || (default as? OneRegisterInstruction)?.registerA != no ||
        (default as? WideLiteralInstruction)?.wideLiteral != 0L ||
        code.getOrNull(10)?.opcode != Opcode.INVOKE_INTERFACE ||
        (code[10] as? ReferenceInstruction)?.reference.toString() != activeProfile.preferenceGetter ||
        getter == null || getter.registerC != 1 || getter.registerD != 0 ||
        code.getOrNull(11)?.opcode != Opcode.MOVE_RESULT || (code[11] as? OneRegisterInstruction)?.registerA != 0 ||
        code.getOrNull(12)?.opcode != Opcode.IF_EQZ || (code[12] as? OneRegisterInstruction)?.registerA != 0) {
        throw PatchException("Messenger controls: the Notifications tab suggestions setting no longer matches the tested build")
    }
}

internal fun MutableMethod.injectPeopleSection() {
    validatePeopleSection()
    // An enabled control ignores the server override, then counts as Messenger's own hide choice.
    // The later site goes first so index 12 still names the preference branch.
    val serverBranch = implementation!!.instructions.toList().peopleFlagIndex() + 3
    addInstructions(serverBranch, "invoke-static {v0}, $SETTINGS->keepPeopleSection(Z)Z\nmove-result v0")
    addInstructions(12, "invoke-static {v0}, $SETTINGS->hidePeopleSection(Z)Z\nmove-result v0")
}

/** The People tab handler's one publish: the state its first field holds, that state's flow, the pairing and the set. */
internal data class PeopleTabPublish(val state: String, val flow: String, val pair: String, val set: String)

/**
 * Every People tab suggestion update (fetch result, removal, refresh, load more) ends here: the handler pairs its list
 * with its per-filter map and sets the pair on the tab state's flow, which it reaches through one of its own fields
 * (590; 589 handed the two to a listener instead). Straight-line code, so nothing skips the publish.
 */
internal fun MutableMethod.validatePeopleTab(): PeopleTabPublish {
    val code = implementation!!.instructions.toList()
    val handler = implementation!!.registerCount - 1
    val n = code.size
    fun field(i: Int?) = ((i?.let { code[it] } as? ReferenceInstruction)?.reference as? FieldReference)
    fun lastWrite(reg: Int, before: Int) = (before - 1 downTo 0).firstOrNull { code[it].writesRegister(reg) }
    fun loadsFromHandler(i: Int?) = i != null && code[i].opcode == Opcode.IGET_OBJECT && (code[i] as TwoRegisterInstruction).registerB == handler &&
        field(i)?.definingClass == definingClass
    val set = code.getOrNull(n - 2) as? FiveRegisterInstruction
    val made = code.getOrNull(n - 3)
    val pair = code.getOrNull(n - 4) as? FiveRegisterInstruction
    val setCall = (set as? ReferenceInstruction)?.reference as? DexMethodReference
    val pairCall = (pair as? ReferenceInstruction)?.reference as? DexMethodReference
    val twoObjects = listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
    val shapes = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && parameterTypes.map { it.toString() } == listOf(definingClass) &&
        implementation!!.registerCount in 4..16 && code.lastOrNull()?.opcode == Opcode.RETURN_VOID && code.none { it is OffsetInstruction } &&
        set?.opcode == Opcode.INVOKE_STATIC && set.registerCount == 2 && setCall?.returnType == "V" && setCall.parameterTypes.map { it.toString() } == twoObjects &&
        made?.opcode == Opcode.MOVE_RESULT_OBJECT && (made as OneRegisterInstruction).registerA == set.registerD &&
        pair?.opcode == Opcode.INVOKE_STATIC && pair.registerCount == 2 && pairCall != null && pairCall.returnType == pairCall.definingClass &&
        pairCall.parameterTypes.map { it.toString() } == twoObjects
    val flowAt = if (shapes) lastWrite(set!!.registerC, n - 4) else null
    val stateAt = flowAt?.takeIf { code[it].opcode == Opcode.IGET_OBJECT }?.let { lastWrite((code[it] as TwoRegisterInstruction).registerB, it) }
    val flow = field(flowAt)
    val state = field(stateAt)
    val list = pair?.let { lastWrite(it.registerC, n - 4) }
    val matches = shapes && loadsFromHandler(stateAt) && flow != null && flow.definingClass == state?.type &&
        loadsFromHandler(list) && field(list)?.type == IMMUTABLE_LIST &&
        code.indices.any { loadsFromHandler(it) && field(it)?.type in setOf("Ljava/util/Map;", "Ljava/util/concurrent/ConcurrentHashMap;") }
    if (!matches) {
        throw PatchException("Messenger controls: the People tab suggestions no longer match the tested build")
    }
    return PeopleTabPublish(state.toString(), flow.toString(), pairCall.toString(), setCall.toString())
}

internal fun MutableMethod.injectPeopleTab() {
    val publish = validatePeopleTab()
    val handler = implementation!!.registerCount - 1
    // An empty list and map are what the tab gets when Meta has no suggestions, so the section is left out.
    addInstructionsWithLabels(0, """
        const-string v0, "people"
        invoke-static {v0}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        iget-object v1, v$handler, ${publish.state}
        iget-object v1, v1, ${publish.flow}
        invoke-static {}, $IMMUTABLE_LIST->of()$IMMUTABLE_LIST
        move-result-object v2
        invoke-static {}, Ljava/util/Collections;->emptyMap()Ljava/util/Map;
        move-result-object v0
        invoke-static {v2, v0}, ${publish.pair}
        move-result-object v0
        invoke-static {v1, v0}, ${publish.set}
        return-void
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/**
 * The search screen's suggestions source ends by wrapping its one titled section with a status into its
 * result. Returns the index of the status load, the section list register and the status register.
 */
internal fun MutableMethod.validatePeopleSearch(): Triple<Int, Int, Int> {
    val code = implementation!!.instructions.toList()
    val end = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val status = code.getOrNull(end - 3)
    val wrap = code.getOrNull(end - 2)
    val result = code.getOrNull(end - 1)
    val field = (status as? ReferenceInstruction)?.reference as? FieldReference
    val call = (wrap as? ReferenceInstruction)?.reference as? DexMethodReference
    val targets = jumpTargets()
    val matches = !AccessFlags.STATIC.isSet(accessFlags) && end >= 3 &&
        status?.opcode == Opcode.SGET_OBJECT && field?.type == "Ljava/lang/Integer;" &&
        wrap?.opcode == Opcode.INVOKE_STATIC && call != null && call.returnType == returnType &&
        call.parameterTypes.map { it.toString() } == listOf(IMMUTABLE_LIST, "Ljava/lang/Integer;") &&
        (wrap as FiveRegisterInstruction).registerCount == 2 && wrap.registerD == (status as OneRegisterInstruction).registerA &&
        wrap.registerC != wrap.registerD && wrap.registerD < 16 &&
        result?.opcode == Opcode.MOVE_RESULT_OBJECT &&
        (code[end] as OneRegisterInstruction).registerA == (result as OneRegisterInstruction).registerA &&
        (end - 3..end).none { it in targets }
    if (!matches) throw PatchException("Messenger controls: the search suggestions no longer match the tested build")
    return Triple(end - 3, (wrap as FiveRegisterInstruction).registerC, wrap.registerD)
}

internal fun MutableMethod.injectPeopleSearch() {
    val (at, sections, scratch) = validatePeopleSearch()
    // The status register is loaded right after this block, so it is free for the switch check.
    addInstructionsWithLabels(at, """
        const-string v$scratch, "people"
        invoke-static {v$scratch}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v$scratch
        if-eqz v$scratch, :stock_behavior
        invoke-static {}, $IMMUTABLE_LIST->of()$IMMUTABLE_LIST
        move-result-object v$sections
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(at)))
}

/**
 * The story viewer requests its suggestions page once, after a flag it sets just before the query; a read of that
 * flag from the fragment parameter skips the request. Returns the index of that read.
 */
internal fun MutableMethod.validatePeopleStory(): Int {
    val code = implementation!!.instructions.toList()
    val query = code.indexOfAnchor(STORY_SUGGESTIONS_QUERY)
    val set = (query downTo 0).firstOrNull { code[it].opcode == Opcode.IPUT_BOOLEAN }
    val flag = set?.let { (code[it] as ReferenceInstruction).reference.toString() }
    val guard = code.indices.singleOrNull {
        code[it].opcode == Opcode.IGET_BOOLEAN && (code[it] as ReferenceInstruction).reference.toString() == flag
    } ?: -1
    val read = code.getOrNull(guard) as? TwoRegisterInstruction
    val skip = code.getOrNull(guard + 1)
    val matches = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && parameterTypes == listOf(definingClass) &&
        flag != null && flag.startsWith("$definingClass->") && flag.endsWith(":Z") &&
        read != null && read.registerA < 16 && read.registerB == implementation!!.registerCount - 1 &&
        skip?.opcode == Opcode.IF_NEZ && (skip as OneRegisterInstruction).registerA == read.registerA &&
        code.branchTarget(guard + 1) > guard + 1 && guard + 2 < query && guard + 2 !in jumpTargets()
    if (!matches) throw PatchException("Messenger controls: the story viewer suggestions no longer match the tested build")
    return guard
}

internal fun MutableMethod.injectPeopleStory() {
    val guard = validatePeopleStory()
    val flag = (getInstruction(guard) as TwoRegisterInstruction).registerA
    val skipped = getInstruction(implementation!!.instructions.toList().branchTarget(guard + 1))
    // Reads as "already requested" while the switch is on; either way the flag register ends as the stock branch leaves it.
    addInstructionsWithLabels(guard + 2, """
        const-string v$flag, "people"
        invoke-static {v$flag}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v$flag
        if-nez v$flag, :skip_suggestions
    """.trimIndent(), ExternalLabel("skip_suggestions", skipped))
}

internal fun Method.validateMenuSettingsAdd() {
    val impl = implementation ?: throw PatchException("Messenger controls: menu settings item builder has no code")
    val code = impl.instructions.toList()
    val returns = code.count { it.opcode == Opcode.RETURN_OBJECT }
    if (returns != 1) throw PatchException("Messenger controls: menu settings item builder has $returns exits, expected 1")
    if (returnType != "Ljava/util/ArrayList;") throw PatchException("Messenger controls: menu settings item builder returns $returnType")
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.size != 1 || impl.registerCount < 2 ||
        (code.single { it.opcode == Opcode.RETURN_OBJECT } as OneRegisterInstruction).registerA >= impl.registerCount) {
        throw PatchException("Messenger controls: invalid menu settings item builder registers or parameters")
    }
}

internal fun MutableMethod.injectMenuSettingsAdd() {
    validateMenuSettingsAdd()
    val code = implementation!!.instructions.toList()
    val ret = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val retReg = (code[ret] as OneRegisterInstruction).registerA
    replaceInstruction(ret, "invoke-static/range {v$retReg .. v$retReg}, $SETTINGS->addMenuSettingsEntry(Ljava/util/ArrayList;)V")
    addInstructions(ret + 1, "return-object v$retReg")
}

internal fun Method.validateMenuSettingsBind() {
    val impl = implementation ?: throw PatchException("Messenger controls: menu settings binder has no code")
    val code = impl.instructions.toList()
    if (code.none { it.opcode == Opcode.RETURN_VOID }) throw PatchException("Messenger controls: menu settings binder has no normal exit")
    if (returnType != "V") throw PatchException("Messenger controls: menu settings binder returns $returnType")
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.size != 2 || parameterTypes[1] != "I" ||
        !parameterTypes[0].startsWith("L") || impl.registerCount < 3) {
        throw PatchException("Messenger controls: invalid menu settings binder registers or parameters")
    }
    val holder = impl.registerCount - 2
    if (code.any { instruction ->
        instruction.opcode != Opcode.CHECK_CAST && instruction.opcode.setsRegister() &&
            instruction is OneRegisterInstruction && (instruction.registerA == holder ||
                instruction.opcode.setsWideRegister() && instruction.registerA + 1 == holder)
    }) throw PatchException("Messenger controls: menu settings binder overwrites its holder")
}

internal fun MutableMethod.injectMenuSettingsBind() {
    validateMenuSettingsBind()
    val paramWords = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + 1
    val viewHolderReg = implementation!!.registerCount - paramWords + 1
    val code = implementation!!.instructions.toList()
    for (normalExit in code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }.reversed()) {
        replaceInstruction(normalExit, "invoke-static/range {v$viewHolderReg .. v$viewHolderReg}, $SETTINGS->handleMenuItemBound(Ljava/lang/Object;)V")
        addInstructions(normalExit + 1, "return-void")
    }
}

internal fun Method.validateMenuDrawerAdd() {
    if (returnType != "V") throw PatchException("Messenger controls: menu drawer items setter returns $returnType")
    if (parameterTypes != listOf("Ljava/util/List;")) throw PatchException("Messenger controls: menu drawer items setter takes ${parameterTypes.joinToString()}")
    val impl = implementation ?: throw PatchException("Messenger controls: menu drawer items setter has no code")
    if (AccessFlags.STATIC.isSet(accessFlags) || impl.registerCount !in 2..256 || impl.instructions.none()) {
        throw PatchException("Messenger controls: invalid menu drawer items setter registers")
    }
}

internal fun MutableMethod.injectMenuDrawerAdd() {
    validateMenuDrawerAdd()
    addInstructions(0, """
        invoke-static/range {p1 .. p1}, $SETTINGS->addMenuDrawerEntry(Ljava/util/List;)Ljava/util/List;
        move-result-object p1
    """.trimIndent())
}

private const val IMMUTABLE_LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"
private const val KEYBOARD_TABS_ADD_ALL = "$IMMUTABLE_LIST_BUILDER->addAll(Ljava/lang/Iterable;)$IMMUTABLE_LIST_BUILDER"

/**
 * The composer fills the keyboard's tab list inline and returns it: a local ArrayList of tab items goes into a fresh
 * ImmutableList.Builder through one static call that adds it all and builds, as 583 and 587 did, or (584 to 586, and
 * 588 with a virtual build) through the builder's own addAll:
 *
 *     invoke-static {}, ImmutableList;->builder()
 *     move-result-object vB
 *     invoke-static {vB, vList}, <static (Builder, Iterable) -> ImmutableList>
 *     (or invoke-virtual {vB, vList}, ImmutableList$Builder;->addAll(Iterable)ImmutableList$Builder)
 *
 * 590 inlines the fill into a void composer setup (`A8O(LX/Vsc;)V` on 348023523), which keeps the built list and goes on.
 * Returns the copy's index and list register.
 */
internal fun MutableMethod.validateKeyboardTabsInline(): Pair<Int, Int> {
    fun changed(): Nothing = throw PatchException("Messenger controls: the sticker keyboard tab list differs from the tested build")
    val code = implementation!!.instructions.toList()
    val copy = code.indices.filter { index ->
        val call = (code[index] as? ReferenceInstruction)?.reference as? DexMethodReference
        call != null && ((code[index].opcode == Opcode.INVOKE_STATIC && call.returnType == IMMUTABLE_LIST &&
            call.parameterTypes.map { it.toString() } == listOf(IMMUTABLE_LIST_BUILDER, "Ljava/lang/Iterable;")) ||
            (code[index].opcode == Opcode.INVOKE_VIRTUAL && call.toString() == KEYBOARD_TABS_ADD_ALL))
    }.singleOrNull()
    // Code inserted before a jump target would be skipped by whatever jumps there.
    if (returnType !in setOf(IMMUTABLE_LIST, "V") || copy == null || copy < 2 || copy in jumpTargets()) changed()
    val add = code[copy] as FiveRegisterInstruction
    val builder = (code[copy - 1] as? OneRegisterInstruction)?.takeIf { code[copy - 1].opcode == Opcode.MOVE_RESULT_OBJECT }?.registerA
    val made = (code[copy - 2] as? ReferenceInstruction)?.reference as? DexMethodReference
    if (builder == null || made?.toString() != "$IMMUTABLE_LIST->builder()$IMMUTABLE_LIST_BUILDER" ||
        code[copy - 2].opcode != Opcode.INVOKE_STATIC || add.registerCount != 2 || add.registerC != builder ||
        add.registerD == builder) changed()
    return copy to add.registerD
}

/** Drops the avatar tab from the list just before Messenger adds it to the builder; the list is a local. */
internal fun MutableMethod.injectKeyboardTabsInline() {
    val (copy, tabs) = validateKeyboardTabsInline()
    addInstructions(copy, "invoke-static/range {v$tabs .. v$tabs}, $SETTINGS->removeAvatarTabs(Ljava/lang/Iterable;)V")
}

internal fun MutableMethod.validateOutgoingTyping(): Int {
    if (parameterTypes != listOf("Ljava/lang/String;", "Z") || AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("Messenger controls: the encrypted typing call takes ${parameterTypes.joinToString()}, expected String and boolean")
    }
    // The boolean is the last parameter register; invoke-static {vN} needs it below v16.
    val typing = implementation!!.registerCount - 1
    if (typing > 15) throw PatchException("Messenger controls: the encrypted typing flag sits in v$typing, out of invoke range")
    return typing
}

/** Clears the typing flag while Hide typing indicator is on, so Messenger sends "not typing". */
internal fun MutableMethod.injectOutgoingTyping() {
    val typing = validateOutgoingTyping()
    addInstructions(0, """
        invoke-static {v$typing}, $SETTINGS->outgoingTyping(Z)Z
        move-result v$typing
    """.trimIndent())
}

/**
 * The Menu tab's folder row class, which the Settings row is built from. The builder may also make other folder rows
 * of that class (the QR code row) and their folder keys, but nothing else. 584 creates no row icons in the builder.
 */
internal fun Method.menuFolderItemType(): String {
    val code = implementation!!.instructions.toList()
    val types = code.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }.toSet()
    val rowCall = settingsRowCall()
    val row = ((code[rowCall] as ReferenceInstruction).reference as DexMethodReference).definingClass
    // 584.1 builds the row icon in place before passing it to the constructor; that allocation is the only
    // non-folder-key type besides the row itself.
    val extras = types.filter { it != row && !(it.startsWith(DRAWER_MODEL) && it.endsWith("FolderKey;")) }
    val iconAt = if (extras.size == 1) code[rowCall].drawerArgs().getOrNull(3)?.let { drawerOrigin(rowCall, it) } ?: -1 else -1
    val icon = code.getOrNull(iconAt)?.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.let { instruction ->
        val type = ((instruction as ReferenceInstruction).reference as TypeReference).type
        val inserted = code.getOrNull(iconAt + 1) as? ReferenceInstruction
        val ctor = inserted?.reference as? DexMethodReference
        val allocation = instruction as OneRegisterInstruction
        if (type == extras.single() && inserted is FiveRegisterInstruction && inserted.opcode == Opcode.INVOKE_DIRECT &&
            ctor?.definingClass == type && ctor.name == "<init>" && inserted.registerC == allocation.registerA) type else null
    }
    if (row !in types || types.any { it != row && it != icon && !(it.startsWith(DRAWER_MODEL) && it.endsWith("FolderKey;")) })
        throw PatchException("Messenger controls: menu settings item builder creates ${types.size} types, expected its rows, icons and folder keys")
    return row
}

private val ROW_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * The register holding a folder row at [marker], following the field read or check-cast and any plain object
 * moves after it. 584.1 already types the row field, so its click handler has no cast before the marker.
 */
private fun Method.rowRegisterAt(marker: Int, folderItemType: String): Int? {
    val code = implementation!!.instructions.toList()
    val readAt = (marker - 1 downTo 0).firstOrNull { index ->
        when (code[index].opcode) {
            Opcode.CHECK_CAST -> ((code[index] as ReferenceInstruction).reference as? TypeReference)?.type == folderItemType
            Opcode.IGET_OBJECT -> ((code[index] as ReferenceInstruction).reference as? FieldReference)?.type == folderItemType
            else -> false
        }
    } ?: return null
    val read = code[readAt]
    val seed = when (read.opcode) {
        Opcode.CHECK_CAST -> (read as OneRegisterInstruction).registerA
        else -> (read as TwoRegisterInstruction).registerA
    }
    val aliases = mutableSetOf(seed)
    for (index in readAt + 1 until marker) {
        val instruction = code[index]
        if (instruction is TwoRegisterInstruction && instruction.opcode in ROW_MOVES) {
            if (instruction.registerB in aliases) aliases.add(instruction.registerA)
            else aliases.remove(instruction.registerA)
        } else {
            // A wide write takes the register after its own too.
            aliases.removeAll(instruction.writtenRegisters().toSet())
        }
    }
    return aliases.singleOrNull()?.takeIf { it < implementation!!.registerCount }
}

/** Messenger casts the tapped folder row just before its folder-selected trace section starts. */
internal fun Method.menuFolderCastIndex(folderItemType: String): Int {
    if (returnType != "V") throw PatchException("Messenger controls: drawer folder click returns $returnType")
    val impl = implementation ?: throw PatchException("Messenger controls: drawer folder click has no code")
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes != listOf("Landroid/view/View;") || impl.registerCount < 2) {
        throw PatchException("Messenger controls: invalid drawer folder click parameters or registers")
    }
    val code = impl.instructions.toList()
    val markers = code.indices.filter {
        ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == DRAWER_FOLDER_SELECTED
    }
    val marker = markers.singleOrNull()
        ?: throw PatchException("Messenger controls: drawer folder click has ${markers.size} folder-selected markers, expected 1")
    val allCasts = code.indices.filter { index ->
        code[index].opcode == Opcode.CHECK_CAST &&
            ((code[index] as ReferenceInstruction).reference as TypeReference).type == folderItemType
    }
    if (allCasts.isEmpty()) {
        if (rowRegisterAt(marker, folderItemType) == null) {
            throw PatchException("Messenger controls: drawer folder click has no row read before its marker")
        }
        if ((0 until marker).any { it in jumpTargets() } || marker in jumpTargets()) {
            throw PatchException("Messenger controls: drawer folder click can bypass its row read")
        }
        return marker
    }
    val casts = allCasts.filter { index -> index < marker && marker - index <= 12 }
    val cast = casts.singleOrNull()
        ?: throw PatchException("Messenger controls: drawer folder click has ${casts.size} row casts before its marker, expected 1")
    if ((code[cast] as OneRegisterInstruction).registerA >= impl.registerCount) {
        throw PatchException("Messenger controls: drawer folder click row register is outside the method")
    }
    if ((cast + 1..marker).any { it in jumpTargets() }) {
        throw PatchException("Messenger controls: drawer folder click can bypass its row cast")
    }
    // Other cases in this merged click handler may branch beyond the marker. Only native row handling
    // must be dominated by the selected cast, where the consuming settings hook will be inserted.
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = code.indices.associateBy { addresses[it] }
    val pending = ArrayDeque<Int>()
    val seen = mutableSetOf<Int>()
    pending.add(0)
    while (pending.isNotEmpty()) {
        val index = pending.removeFirst()
        if (index == cast || !seen.add(index)) continue
        val instruction = code[index]
        val reference = (instruction as? ReferenceInstruction)?.reference
        val rowOwner = (reference as? FieldReference)?.definingClass
            ?: (reference as? DexMethodReference)?.definingClass
        if (index > cast && rowOwner == folderItemType) {
            throw PatchException("Messenger controls: drawer folder handling can bypass its settings hook")
        }
        if (instruction is OffsetInstruction && instruction.opcode != Opcode.FILL_ARRAY_DATA) {
            val landing = indexAt[addresses[index] + instruction.codeOffset]
                ?: throw PatchException("Messenger controls: drawer folder click branch is invalid")
            if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
                val payload = code[landing] as? SwitchPayload
                    ?: throw PatchException("Messenger controls: drawer folder click switch is invalid")
                payload.switchElements.forEach { element ->
                    pending.add(indexAt[addresses[index] + element.offset]
                        ?: throw PatchException("Messenger controls: drawer folder click case is invalid"))
                }
            } else pending.add(landing)
        }
        if (instruction.opcode.canThrow()) impl.tryBlocks.filter {
            addresses[index] >= it.startCodeAddress && addresses[index] < it.startCodeAddress + it.codeUnitCount
        }.forEach { block -> block.exceptionHandlers.forEach { handler ->
            pending.add(indexAt[handler.handlerCodeAddress]
                ?: throw PatchException("Messenger controls: drawer folder click handler is invalid"))
        } }
        if (instruction.opcode.canContinue() && index + 1 < code.size) pending.add(index + 1)
    }
    return cast
}

internal fun MutableMethod.injectMenuFolderClick(folderItemType: String) {
    val at = menuFolderCastIndex(folderItemType)
    val instruction = getInstruction(at)
    val row = if (instruction.opcode == Opcode.CHECK_CAST) (instruction as OneRegisterInstruction).registerA
        else rowRegisterAt(at, folderItemType) ?: throw PatchException("Messenger controls: drawer folder click has no row read before its marker")
    // Null means the HushMessenger row opened settings; any other row continues with Messenger's handling.
    addInstructionsWithLabels(at + 1, """
        invoke-static/range {v$row .. v$row}, $SETTINGS->drawerFolderClicked(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$row
        if-nez v$row, :hush_folder_row
        return-void
        :hush_folder_row
        check-cast v$row, $folderItemType
    """.trimIndent())
}

private val KEEP_UNSENT_PARAMETERS = listOf("Landroid/content/Intent;", BUBBLE_SESSION, "Ljava/lang/String;", "Ljava/util/Map;")

/** The revoke handler is an instance (Intent, session, String, Map) method. */
private fun Method.isKeepUnsentShape() =
    !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.map(CharSequence::toString) == KEEP_UNSENT_PARAMETERS

/**
 * Returns the Intent's parameter number, p1 of the instance handler (p0 is its receiver). The hook reads it with a
 * plain invoke, so it has to be in reach.
 */
internal fun MutableMethod.validateKeepUnsent(): Int {
    validateScratch()
    if (returnType != "V") throw PatchException("Messenger controls: keep_unsent hook must return void")
    if (!isKeepUnsentShape())
        throw PatchException("Messenger controls: keep_unsent hook must be the instance (Intent, session, String, Map) handler")
    val intent = 1
    if (parameterRegister(intent) > 15)
        throw PatchException("Messenger controls: keep_unsent hook must have its Intent at v15 or below")
    return intent
}

internal fun MutableMethod.injectKeepUnsent() {
    val intent = validateKeepUnsent()
    addInstructionsWithLabels(0, """
        invoke-static {}, $SETTINGS->keepUnsent()Z
        move-result v0
        if-eqz v0, :stock_behavior
        const-string v0, "messenger_message_id"
        invoke-virtual {p$intent, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        invoke-static {v0}, $SETTINGS->recordUnsent(Ljava/lang/String;)V
        return-void
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/**
 * Whether the getter reads one column straight from its row's CQL result set into v0 and returns it, the way encrypted
 * chats' row classes do: `iget-object v1, p0, resultSet; const/16 v0, column; invoke-interface {v1, p1, v0}, get(II);
 * move-result v0; return v0`, in a four-register instance method, so v1 is free once the column is read.
 */
private fun MutableMethod.readsOneCqlColumn(getter: String, moveResult: Opcode, ret: Opcode): Boolean {
    val code = implementation!!.instructions.toList()
    if (code.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.CONST_16, Opcode.INVOKE_INTERFACE, moveResult, ret)) return false
    val read = (code[2] as ReferenceInstruction).reference as? DexMethodReference ?: return false
    // Only v0 and v1 are written, so p0 and p1 still hold the row and its index for the hook's own calls.
    val writes = listOf(1, 0, -1, 0, 0)
    return read.definingClass == CQL_RESULT_SET && "${read.name}(${read.parameterTypes.joinToString("")})${read.returnType}" == getter &&
        code.indices.all { writes[it] < 0 || (code[it] as OneRegisterInstruction).registerA == writes[it] } &&
        implementation!!.registerCount == 4 && !AccessFlags.STATIC.isSet(accessFlags)
}

/**
 * Which route the text hook already carries, for a getter two controls selected: true for an encrypted chat's row,
 * which calls the class's own helper, false for the list wrapper's row, which calls the extension straight. Null while
 * the getter is still stock. Both controls share one block, so the second one through leaves it alone.
 */
internal fun MutableMethod.unsentIndicatorRouted(): Boolean? {
    val calls = implementation?.instructions?.toList().orEmpty()
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? DexMethodReference) }
    if (calls.any { it.name == UNSENT_ROW_HELPER }) return true
    if (calls.any { it.definingClass == SETTINGS && it.name == "labelKeptUnsent" }) return false
    return null
}

/** Whether the text hook sits in an encrypted chat's CQL row class (true) or the list wrapper other chats use (false). */
internal fun MutableMethod.validateUnsentIndicator(): Boolean {
    if (returnType != "Ljava/lang/String;") throw PatchException("Messenger controls: unsent_indicator hook must return String")
    if (parameterTypes != listOf("I")) throw PatchException("Messenger controls: unsent_indicator hook must take one int param")
    // Already routed by the other control that selected this getter: the stock-body checks below no longer apply.
    unsentIndicatorRouted()?.let { return it }
    if (readsOneCqlColumn("getString(II)Ljava/lang/String;", Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT)) {
        if (messageOtidGetterName.isEmpty()) throw PatchException("Messenger controls: unsent_indicator hook needs the row's threading id getter")
        if (messageTimestampGetterName.isEmpty() || messageSenderGetterName.isEmpty() || messageContentTypeGetterName.isEmpty() ||
            messageContentSubtypeGetterName.isEmpty())
            throw PatchException("Messenger controls: unsent_indicator hook needs the row's time, sender, content type and subtype getters")
        return true
    }
    val code = implementation!!.instructions.toList()
    // 584 takes the row from the wrapper's list, casts it and asks it for its text, ending in v0. 589 has its own static
    // (wrapper, int) helper fetch the row from {p0, p1}, which leaves both alone for the hook's own calls.
    val listShape = listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST,
        Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT)
    val helperShape = listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT)
    val shape = if (code.size == helperShape.size) helperShape else listShape
    if (code.size != shape.size)
        throw PatchException("Messenger controls: unsent_indicator hook has ${code.size} instructions, expected ${listShape.size} or ${helperShape.size}")
    if (code.map { it.opcode } != shape || (code.last() as OneRegisterInstruction).registerA != 0 || implementation!!.registerCount != 3 ||
        AccessFlags.STATIC.isSet(accessFlags) || (shape == helperShape && !code[0].fetchesOwnRow(definingClass)))
        throw PatchException("Messenger controls: unsent_indicator hook no longer reads the row's text from its list")
    return false
}

/** 589's row fetch: a static helper of the wrapper's own class taking (wrapper, int), called with {p0, p1} of a 3-register getter. */
private fun Instruction.fetchesOwnRow(wrapper: String): Boolean {
    val call = (this as? ReferenceInstruction)?.reference as? DexMethodReference ?: return false
    val args = this as? FiveRegisterInstruction ?: return false
    return call.definingClass == wrapper && call.parameterTypes.map { it.toString() } == listOf(wrapper, "I") &&
        call.returnType.startsWith("L") && args.registerCount == 2 && args.registerC == 1 && args.registerD == 2
}

internal fun MutableMethod.injectUnsentIndicator() {
    // The block is in already, put there by the other control sharing this getter, and it serves both.
    if (unsentIndicatorRouted() != null) return
    val cql = validateUnsentIndicator()
    val code = implementation!!.instructions.toList()
    val returnIndex = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (cql) {
        // The row's ids, time, sender and type don't fit in the getter's four registers, so the class's helper
        // (unsentRowHelper) reads them. Nothing is read when Keep unsent messages is off.
        addInstructionsWithLabels(returnIndex, """
            invoke-static {}, $SETTINGS->watchesUnsentRows()Z
            move-result v1
            if-eqz v1, :keep_text
            invoke-static {p0, v0, p1}, $definingClass->$UNSENT_ROW_HELPER(${definingClass}Ljava/lang/String;I)Ljava/lang/String;
            move-result-object v0
        """.trimIndent(), ExternalLabel("keep_text", getInstruction(returnIndex)))
        return
    }
    addInstructions(returnIndex, """
        invoke-virtual {p0, p1}, $definingClass->$messageIdGetterName(I)Ljava/lang/String;
        move-result-object p1
        invoke-static {v0, p1}, $SETTINGS->labelKeptUnsent(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
    """.trimIndent())
}

internal const val UNSENT_ROW_HELPER = "hushUnsentRowText"

/**
 * The static helper an encrypted chat's text hook calls with the row, its text and its index. It reads the row's ids,
 * time, sender, content type and subtype and asks the extension what to show. An unsent message's row comes back with
 * no text, or, on 587, is hidden behind a "deleted a message" row with the same time and sender, so those come along to
 * find the words it had.
 */
internal fun unsentRowHelper(row: String): MutableMethod {
    val parameters = listOf(row, "Ljava/lang/String;", "I").map { ImmutableMethodParameter(it, null, null) }
    // v0 to v8 hold the extension's arguments in order. p0 is the row, p1 its text, p2 its index.
    return MutableMethod(ImmutableMethod(row, UNSENT_ROW_HELPER, parameters, "Ljava/lang/String;",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(12, emptyList(), null, null)))
        .apply {
            addInstructions(0, """
                move-object v0, p1
                invoke-virtual {p0, p2}, $row->$messageIdGetterName(I)Ljava/lang/String;
                move-result-object v1
                invoke-virtual {p0, p2}, $row->$messageOtidGetterName(I)Ljava/lang/String;
                move-result-object v2
                invoke-virtual {p0, p2}, $row->$messageTimestampGetterName(I)J
                move-result-wide v3
                invoke-virtual {p0, p2}, $row->$messageSenderGetterName(I)J
                move-result-wide v5
                invoke-virtual {p0, p2}, $row->$messageContentTypeGetterName(I)I
                move-result v7
                invoke-virtual {p0, p2}, $row->$messageContentSubtypeGetterName(I)I
                move-result v8
                invoke-static/range {v0 .. v8}, $SETTINGS->labelKeptUnsentRow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJII)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent())
        }
}

/** Whether an encrypted chat's row class can take [unsentRowHelper]: it serves every getter the helper calls. */
internal fun ClassDef.checkUnsentRowHelper() {
    if (methods.any { it.name == UNSENT_ROW_HELPER }) throw PatchException("Messenger controls: $type already has $UNSENT_ROW_HELPER")
    val wanted = listOf(messageIdGetterName to "Ljava/lang/String;", messageOtidGetterName to "Ljava/lang/String;",
        messageTimestampGetterName to "J", messageSenderGetterName to "J", messageContentTypeGetterName to "I",
        messageContentSubtypeGetterName to "I")
    for ((name, ret) in wanted) {
        if (methods.none { it.name == name && it.returnType == ret && it.parameterTypes == listOf("I") && !AccessFlags.STATIC.isSet(it.accessFlags) })
            throw PatchException("Messenger controls: $type has no $name(I)$ret for the unsent text helper")
    }
}

/** Adds [unsentRowHelper] to an encrypted chat's row class once [checkUnsentRowHelper] passed. */
internal fun MutableClass.addUnsentRowHelper(helper: MutableMethod) {
    checkUnsentRowHelper()
    methods.add(helper)
    directMethods.add(helper)
}

internal fun MutableMethod.validateDeltaUnsent() {
    if (returnType != "Z") throw PatchException("Messenger controls: delta_unsent hook must return boolean")
    if (parameterTypes != listOf("I")) throw PatchException("Messenger controls: delta_unsent hook must take one int param")
    // An encrypted chat's row reads the flag from its result set into v0, with p0 and p1 in v2 and v3.
    if (readsOneCqlColumn("getBoolean(II)Z", Opcode.MOVE_RESULT, Opcode.RETURN)) return
    if (answersThroughStaticRowHelper()) return
    val code = implementation!!.instructions.toList()
    if (code.size != 5) throw PatchException("Messenger controls: delta_unsent hook has ${code.size} instructions, expected 5")
    if (code[4].opcode != Opcode.RETURN) throw PatchException("Messenger controls: delta_unsent hook must end with return")
    if (code[0].opcode != Opcode.INVOKE_STATIC) throw PatchException("Messenger controls: delta_unsent hook must start with invoke-static")
    // The hook passes v0 on as the answer and calls the id getter on p0 with p1, so the answer has to end in v0 of an
    // instance method whose p0 and p1 are v1 and v2.
    val answer = code[3]
    if (answer.opcode != Opcode.MOVE_RESULT || (answer as OneRegisterInstruction).registerA != 0 ||
        (code[4] as OneRegisterInstruction).registerA != 0 || implementation!!.registerCount != 3 || AccessFlags.STATIC.isSet(accessFlags))
        throw PatchException("Messenger controls: delta_unsent hook no longer answers from v0 of a three-register instance method")
}

/**
 * 590's newer encrypted chat rows (LX/jp6;, LX/jp7; and LX/jp8; on every 590 build) hand {p0, p1} to a static helper of
 * their CQL base that reads the flag column, `invoke-static {p0, p1}, LX/jis;->A1Q(LX/E0Z;I)Z; move-result v0;
 * return v0`, in a three-register instance method. v0 holds the answer at the return and nothing writes p0 or p1.
 */
private fun MutableMethod.answersThroughStaticRowHelper(): Boolean {
    val code = implementation!!.instructions.toList()
    if (code.map { it.opcode } != listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN)) return false
    val call = (code[0] as ReferenceInstruction).reference as? DexMethodReference ?: return false
    val args = code[0] as FiveRegisterInstruction
    val params = call.parameterTypes.map { it.toString() }
    return call.returnType == "Z" && params.size == 2 && params[0].startsWith("L") && params[1] == "I" &&
        args.registerCount == 2 && args.registerC == 1 && args.registerD == 2 &&
        (code[1] as OneRegisterInstruction).registerA == 0 && (code[2] as OneRegisterInstruction).registerA == 0 &&
        implementation!!.registerCount == 3 && !AccessFlags.STATIC.isSet(accessFlags)
}

internal fun MutableMethod.injectDeltaUnsent() {
    validateDeltaUnsent()
    val code = implementation!!.instructions.toList()
    val returnIndex = code.indexOfLast { it.opcode == Opcode.RETURN }
    addInstructions(returnIndex, """
        invoke-virtual {p0, p1}, $definingClass->$messageIdGetterName(I)Ljava/lang/String;
        move-result-object p1
        invoke-static {v0, p1}, $SETTINGS->suppressUnsent(ZLjava/lang/String;)Z
        move-result v0
    """.trimIndent())
}

/**
 * Where the story mark-read handler's gate goes. Every build starts by zeroing a register its local seen update reads
 * ([zero], v0 on arm64). 588's armv7 build then copies p0 and the card into low registers before the send, and its local
 * update reads those copies, so the gate goes in after the last of them ([gate]). The jump from there to [cache] finds
 * every register the update reads holding what the send would have left in it, and nothing before the gate calls out
 * or branches, so the send is all the gate skips. [cards] are the registers that hold the card at [cache].
 */
internal class StorySeenShape(val gate: Int, val cache: Int, val zero: Int, val cards: Set<Int>)

private val OBJECT_COPIES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

internal fun MutableMethod.validateStorySeen(): StorySeenShape {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes != listOf(MONTAGE_CARD, "Z")) {
        throw PatchException("Messenger controls: the story mark-read handler is ${hookId()}, expected (MontageCard, boolean) void")
    }
    val code = implementation!!.instructions.toList()
    val zero = code.firstOrNull()
    if (zero?.opcode != Opcode.CONST_4 || (zero as NarrowLiteralInstruction).narrowLiteral != 0) {
        throw PatchException("Messenger controls: the story mark-read handler no longer starts by zeroing a register")
    }
    val zeroed = (zero as OneRegisterInstruction).registerA
    val card = parameterRegister(1)
    fun copiesCard(i: Int) = i >= 0 && code[i].opcode in OBJECT_COPIES && (code[i] as TwoRegisterInstruction).registerB == card
    val copies = code.indices.filter(::copiesCard).map { (code[it] as TwoRegisterInstruction).registerA }.toSet()
    val cache = code.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && (insn as ReferenceInstruction).reference.toString() == IMMUTABLE_LIST_OF &&
            (insn as FiveRegisterInstruction).registerCount == 1 && insn.registerC in copies + card
    }
    val targets = jumpTargets()
    if (cache <= 1 || cache !in targets) {
        throw PatchException("Messenger controls: the story mark-read handler's local seen update isn't where the send ends")
    }
    // Every register the local update reads has one definition reaching it, a parameter's own or one the gate follows.
    val flow = ReadFlow(this)
    val reaching = (0 until implementation!!.registerCount).filter { !flow.deadAt(cache, it) }.associateWith { flow.definitionsAt(cache, it) }
    if (reaching.values.any { it.size != 1 }) {
        throw PatchException("Messenger controls: the story mark-read handler's local seen update reads what the send sets")
    }
    val gate = (reaching.values.map { it.single() } + 0).max() + 1
    val cards = reaching.filter { (register, defs) -> if (register == card) defs == setOf(-1) else copiesCard(defs.single()) }.keys +
        listOf(card).filter { flow.definitionsAt(cache, it) == setOf(-1) }
    if ((code[cache] as FiveRegisterInstruction).registerC !in cards) {
        throw PatchException("Messenger controls: the story mark-read handler's local seen update isn't handed the card")
    }
    // A jump back into the copies would send the seen state past the gate.
    if ((1..gate).any { it in targets }) throw PatchException("Messenger controls: the story mark-read handler jumps back to its start")
    val passed = (parameterRegister(0)..parameterRegister(2)).toSet() + zeroed
    if (code.subList(1, gate).any { insn -> insn is OffsetInstruction || (insn as? ReferenceInstruction)?.reference is DexMethodReference ||
            passed.any { insn.readWrites(it) } }) {
        throw PatchException("Messenger controls: the story mark-read handler calls out before its send")
    }
    val send = code.subList(gate, cache)
    val exits = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)
    if (send.any { it.opcode in exits } ||
        send.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == STORY_MARK_READ_TAG }) {
        throw PatchException("Messenger controls: the story mark-read handler's send no longer matches the tested build")
    }
    return StorySeenShape(gate, cache, zeroed, cards)
}

/**
 * The gate hands the handler, the card and its flag to the extension, which keeps them for the Mark as seen button
 * (#169) and says whether to skip the send. A tap replays this same handler, which the gate then lets through. The
 * answer goes in the zeroed register, which a no leaves at the 0 the rest of the handler expects, and a yes puts back.
 */
internal fun MutableMethod.injectStorySeen() {
    val shape = validateStorySeen()
    addInstructionsWithLabels(shape.gate, """
        invoke-static/range {p0 .. p2}, $SETTINGS->holdStorySeen(Ljava/lang/Object;Ljava/lang/Object;I)Z
        move-result v${shape.zero}
        if-eqz v${shape.zero}, :stock_behavior
        const/4 v${shape.zero}, 0x0
        goto/16 :local_seen
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(shape.gate)), ExternalLabel("local_seen", getInstruction(shape.cache)))
}

internal const val STORY_EYE = "Lapp/hushmessenger/extension/StoryEye;"
internal const val STORY_VIEWER_CREATED = "$MONTAGE_VIEWER->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V"

/** The story viewer's own onViewCreated, where the Mark as seen button joins the viewer's window. */
internal fun ClassDef.storyViewerCreated(): Method {
    val created = methods.filter { it.hookId() == STORY_VIEWER_CREATED }
    val method = created.singleOrNull()
    if (method == null || AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) {
        throw PatchException("Messenger controls: the story viewer has no onViewCreated of its own to add the Mark as seen button in")
    }
    return method
}

internal fun MutableMethod.injectStoryViewerCreated() {
    if (hookId() != STORY_VIEWER_CREATED || AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("Messenger controls: ${hookId()} isn't the story viewer's onViewCreated")
    }
    addInstructions(0, "invoke-static/range {p0 .. p1}, $STORY_EYE->viewerCreated(Ljava/lang/Object;Landroid/view/View;)V")
}

internal const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val SET_ADD = "Ljava/util/Set;->add(Ljava/lang/Object;)Z"

/**
 * Messenger's set of story cards read on this phone. Its story lists count a card in the set as seen whatever the
 * server says, and each account's session starts it empty.
 */
internal class StoryReadSet(val type: String, val set: String, val session: String, val cardId: String, val add: String)

private fun Method.locals() = implementation!!.registerCount -
    parameterTypes.sumOf { type -> if (type.toString() == "J" || type.toString() == "D") 2 else 1 } -
    if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

/** The handler's local update ends by handing the card itself to the read set; nothing else there takes the card. */
internal fun MutableMethod.storyReadSetAdd(): DexMethodReference {
    val shape = validateStorySeen()
    val code = implementation!!.instructions.toList()
    val calls = (shape.cache until code.size).filter { i ->
        val call = (code[i] as? ReferenceInstruction)?.reference as? DexMethodReference
        code[i].opcode == Opcode.INVOKE_VIRTUAL && call != null && call.returnType == "V" &&
            call.parameterTypes.firstOrNull()?.toString() == MONTAGE_CARD
    }
    val at = calls.singleOrNull()
    val add = at?.let { code[it] } as? FiveRegisterInstruction
    // The card's register still holds the card when the read set gets it.
    if (at == null || add == null || add.registerCount < 2 || add.registerD !in shape.cards ||
        code.subList(shape.cache, at).any { it.readWrites(add.registerD) }) {
        throw PatchException("Messenger controls: the story mark-read handler no longer hands the card to one read set")
    }
    return (add as ReferenceInstruction).reference as DexMethodReference
}

internal fun ClassDef.validateStoryReadSet(add: DexMethodReference): StoryReadSet {
    fun fail(what: String): Nothing = throw PatchException("Messenger controls: the story read set $type $what")
    val instanceFields = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val set = instanceFields.singleOrNull { it.type == "Ljava/util/Set;" } ?: fail("no longer holds exactly one set")
    val session = instanceFields.singleOrNull { it.type == FB_USER_SESSION } ?: fail("no longer holds exactly one session")
    val setField = "$type->${set.name}:Ljava/util/Set;"
    val sessionField = "$type->${session.name}:$FB_USER_SESSION"
    fun List<Instruction>.writes(field: String) =
        any { it.opcode == Opcode.IPUT_OBJECT && (it as ReferenceInstruction).reference.toString() == field }

    // The seed goes just before the constructor's return, so nothing may branch past it.
    val constructor = methods.filter { it.name == "<init>" }.singleOrNull() ?: fail("no longer has one constructor")
    val built = constructor.implementation?.instructions?.toList() ?: fail("constructor has no code")
    if (built.lastOrNull()?.opcode != Opcode.RETURN_VOID || built.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
        built.any { it is OffsetInstruction } || constructor.implementation!!.tryBlocks.isNotEmpty() ||
        !built.writes(setField) || !built.writes(sessionField) || constructor.locals() !in 2..15) {
        fail("constructor no longer matches the tested build")
    }

    val addId = "${add.definingClass}->${add.name}(${add.parameterTypes.joinToString("")})${add.returnType}"
    val adder = methods.singleOrNull { it.hookId() == addId } ?: fail("no longer has ${add.name}")
    val code = adder.implementation?.instructions?.toList() ?: fail("${add.name} has no code")
    // The hook reads p0 and p1 into v0 and v1 at the method's entry, where no local holds a value yet.
    if (AccessFlags.STATIC.isSet(adder.accessFlags) || adder.locals() !in 2..14) fail("${add.name} no longer matches the tested build")
    val adds = code.indices.filter { code[it].opcode == Opcode.INVOKE_INTERFACE && (code[it] as ReferenceInstruction).reference.toString() == SET_ADD }
    val at = adds.singleOrNull()?.takeIf { it >= 2 } ?: fail("${add.name} no longer adds one card ID")
    val call = code[at] as FiveRegisterInstruction
    val readSet = code[at - 2]
    val readId = code[at - 1]
    val idField = (readId as? ReferenceInstruction)?.reference as? FieldReference
    if (readSet.opcode != Opcode.IGET_OBJECT || (readSet as ReferenceInstruction).reference.toString() != setField ||
        (readSet as TwoRegisterInstruction).registerA != call.registerC || readId.opcode != Opcode.IGET_OBJECT ||
        idField?.definingClass != MONTAGE_CARD || idField.type != "Ljava/lang/String;" ||
        (readId as TwoRegisterInstruction).registerA != call.registerD) {
        fail("${add.name} no longer adds the card's ID to its set")
    }
    return StoryReadSet(type, setField, sessionField, idField.toString(), addId)
}

/** Every card Messenger marks read on this phone passes through here; the extension keeps it while the switch is on. */
internal fun MutableMethod.injectStoryReadSetAdd(readSet: StoryReadSet) {
    addInstructions(0, """
        iget-object v0, p0, ${readSet.session}
        iget-object v1, p1, ${readSet.cardId}
        invoke-static {v0, v1}, $SETTINGS->markStorySeen(Ljava/lang/Object;Ljava/lang/String;)V
    """.trimIndent())
}

/** A new session's read set starts empty; the extension puts back the cards its account kept. */
internal fun MutableMethod.injectStoryReadSetSeed(readSet: StoryReadSet) {
    val exit = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    addInstructions(exit, """
        iget-object v0, p0, ${readSet.set}
        iget-object v1, p0, ${readSet.session}
        invoke-static {v0, v1}, $SETTINGS->seedSeenStories(Ljava/util/Set;Ljava/lang/Object;)V
    """.trimIndent())
}

/**
 * A story preview: the card it stands for and the two values its ring reads. The chat list and a chat's header draw
 * the new-story ring straight from [unread], and the preview's own ring state also counts [unreadCount]. Messenger
 * fills both from the server's seen state when it loads stories and never checks the cards read on this phone, so a
 * card opened anonymously kept its ring, through restarts too (#35).
 */
internal class StoryRing(val constructor: String, val card: String, val unread: String, val unreadCount: String)

internal fun ClassDef.validateStoryRing(): StoryRing {
    fun fail(what: String): Nothing = throw PatchException("Messenger controls: the story preview $what")
    if (type != MONTAGE_BUCKET_PREVIEW) fail("is $type, expected $MONTAGE_BUCKET_PREVIEW")
    val instanceFields = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val card = instanceFields.singleOrNull { it.type == MONTAGE_CARD } ?: fail("no longer holds exactly one card")
    val cardField = "$type->${card.name}:$MONTAGE_CARD"

    // Messenger's own ring state for a preview: a new story while the flag is set or the count is above zero.
    val ringState = methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf(FB_USER_SESSION, "Z") &&
            it.returnType.startsWith("L")
    } ?: fail("no longer has one ring state")
    val code = ringState.implementation?.instructions?.toList() ?: fail("ring state has no code")
    val self = ringState.locals()
    fun Instruction.readsOwn(opcode: Opcode, fieldType: String): Boolean {
        if (this.opcode != opcode || (this as TwoRegisterInstruction).registerB != self) return false
        val field = (this as ReferenceInstruction).reference as FieldReference
        return field.definingClass == type && field.type == fieldType && instanceFields.any { it.name == field.name && it.type == fieldType }
    }
    fun Instruction.tests(read: Instruction, opcode: Opcode) =
        this.opcode == opcode && (this as OneRegisterInstruction).registerA == (read as TwoRegisterInstruction).registerA
    val reads = code.indices.filter { i ->
        i + 3 < code.size && code[i].readsOwn(Opcode.IGET_BOOLEAN, "Z") && code[i + 1].tests(code[i], Opcode.IF_NEZ) &&
            code[i + 2].readsOwn(Opcode.IGET, "I") && code[i + 3].tests(code[i + 2], Opcode.IF_LEZ)
    }
    val at = reads.singleOrNull() ?: fail("ring state no longer reads one new-story flag and count")
    val unread = (code[at] as ReferenceInstruction).reference.toString()
    val unreadCount = (code[at + 2] as ReferenceInstruction).reference.toString()

    // The helper call takes the place of the constructor's only return, at its end. p0 must suit a plain invoke.
    val constructor = methods.filter { it.name == "<init>" }.singleOrNull() ?: fail("no longer has one constructor")
    val built = constructor.implementation?.instructions?.toList() ?: fail("constructor has no code")
    if (constructor.parameterTypes.none { it.toString() == MONTAGE_CARD } || built.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
        built.count { it.opcode == Opcode.RETURN_VOID } != 1 || constructor.locals() > 15) {
        fail("constructor no longer matches the tested build")
    }
    val writes = setOf(Opcode.IPUT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_OBJECT)
    fun setOnce(field: String) = built.count { insn ->
        insn.opcode in writes && (insn as TwoRegisterInstruction).registerB == constructor.locals() &&
            (insn as ReferenceInstruction).reference.toString() == field
    } == 1
    if (!setOnce(cardField) || !setOnce(unread) || !setOnce(unreadCount)) fail("constructor no longer sets the card and its ring once each")
    if (methods.any { it.name == STORY_RING_HELPER }) fail("already has $STORY_RING_HELPER")
    return StoryRing(constructor.hookId(), cardField, unread, unreadCount)
}

/**
 * Asks the extension about the preview's card and clears its ring when the card was opened with the switch on. Each
 * new preview runs it once, and the extension runs it again on a preview it saw earlier once that card is opened.
 */
internal fun storyRingHelper(ring: StoryRing, cardId: String): MutableMethod =
    MutableMethod(ImmutableMethod(MONTAGE_BUCKET_PREVIEW, STORY_RING_HELPER, listOf(ImmutableMethodParameter(MONTAGE_BUCKET_PREVIEW, null, null)),
        "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(2, emptyList(), null, null)))
        .apply {
            addInstructionsWithLabels(0, """
                iget-object v0, p0, ${ring.card}
                if-eqz v0, :done
                iget-object v0, v0, $cardId
                invoke-static {p0, v0}, $SETTINGS->storyRingSeen(Ljava/lang/Object;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :done
                const/4 v0, 0x0
                iput-boolean v0, p0, ${ring.unread}
                iput v0, p0, ${ring.unreadCount}
                :done
                return-void
            """.trimIndent())
        }

/**
 * Hands every new preview to the helper on its way out of the constructor. The two ring fields drop final, since the
 * helper also clears them on a preview Messenger already holds.
 */
internal fun MutableClass.injectStoryRing(ring: StoryRing, cardId: String) {
    for (field in fields) {
        if ("$type->${field.name}:${field.type}" in setOf(ring.unread, ring.unreadCount)) {
            field.setAccessFlags(field.accessFlags and AccessFlags.FINAL.value.inv())
        }
    }
    val direct = directMethods
    val helper = storyRingHelper(ring, cardId)
    methods.add(helper)
    direct.add(helper)
    val constructor = methods.single { it.hookId() == ring.constructor }
    val exit = constructor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    constructor.replaceInstruction(exit, "invoke-static {p0}, $type->$STORY_RING_HELPER($type)V")
    constructor.addInstructions(exit + 1, "return-void")
}

private val RESOURCE_CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

/**
 * Your own story's Save item, and where the story menu starts on anyone else's. The menu asks once whether the story
 * is yours. That path adds Save, Delete and Story settings, so only the Save item is copied, into a helper the other
 * path calls.
 */
internal class StorySave(
    /** First instruction of the path for other people's stories; nothing jumps there. */
    val others: Int,
    val fragment: Int,
    val menu: Int,
    val fragmentType: String,
    val menuType: String,
    val controller: String,
    /** Card controllers the item is offered for, as 586 listed them. Empty when [canSave] asks instead. */
    val saveable: List<String>,
    /**
     * 587's question to the card's controller, a no-argument boolean the controller base answers false and the
     * savable card types override. Null when [saveable] lists the types.
     */
    val canSave: String?,
    val id: Long,
    val label: Long,
    val labelOf: String,
    val icon: String,
    val addItem: String,
    val handler: String,
)

/**
 * The More options button's own onClick(View), or the static (owner, View, int) method 589's onClick hands the tap to
 * with the case it picked (347826144's takes (View, owner, int)). Either way the menu code reads the same.
 */
internal fun Method.isStoryMenuBuilderShape(): Boolean {
    val types = parameterTypes.map { it.toString() }
    return returnType == "V" && if (AccessFlags.STATIC.isSet(accessFlags)) {
        types == listOf(definingClass, "Landroid/view/View;", "I") || types == listOf("Landroid/view/View;", definingClass, "I")
    } else {
        name == "onClick" && types == listOf("Landroid/view/View;")
    }
}

internal fun MutableMethod.validateStorySave(): StorySave {
    fun fail(what: String): Nothing = throw PatchException("Messenger controls: the story menu $what")
    if (!isStoryMenuBuilderShape()) fail("builder ${hookId()} is no longer onClick(View) or the static method it hands the tap to")
    val code = implementation!!.instructions.toList()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = code.indices.associateBy { addresses[it] }
    fun op(i: Int) = code.getOrNull(i)?.opcode
    fun reg(i: Int) = (code.getOrNull(i) as? OneRegisterInstruction)?.registerA ?: -1
    fun call(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)?.reference as? DexMethodReference
    fun params(i: Int) = call(i)?.parameterTypes?.map { it.toString() }
    fun args(i: Int) = (code.getOrNull(i) as? FiveRegisterInstruction)?.let {
        listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
    }.orEmpty()
    fun branch(i: Int) = (code.getOrNull(i) as? OffsetInstruction)?.let { indexAt[addresses[i] + it.codeOffset] } ?: -1
    fun literal(i: Int) = if (op(i) in RESOURCE_CONSTS) (code[i] as WideLiteralInstruction).wideLiteral else null
    // The builder loads a few constants between the answer and its branches.
    fun answer(check: Int) = (check - 1 downTo 0).firstOrNull { op(it) !in RESOURCE_CONSTS && op(it) != Opcode.CONST_STRING } ?: -1

    // "Is this your story?" and a second flag both branch to your own story's items; what follows them is for anyone else's.
    // Only the question asked right after the menu is built counts, since a build may ask its fragment manager the same way
    // later in this onClick.
    val own = code.indices.filter { i ->
        if (op(i) != Opcode.IF_NEZ || op(i + 1) != Opcode.IGET_BOOLEAN || op(i + 2) != Opcode.IF_NEZ || reg(i + 2) != reg(i + 1) ||
            branch(i) < 0 || branch(i) != branch(i + 2)) return@filter false
        val result = answer(i)
        op(result) == Opcode.MOVE_RESULT && reg(result) == reg(i) && op(result - 1) == Opcode.INVOKE_VIRTUAL &&
            call(result - 1)?.returnType == "Z" && params(result - 1)?.isEmpty() == true &&
            args(result - 1) == listOf((code[i + 1] as TwoRegisterInstruction).registerB) &&
            op(result - 2) == Opcode.MOVE_RESULT_OBJECT && op(result - 3) == Opcode.INVOKE_STATIC
    }.singleOrNull() ?: fail("no longer builds its menu and then asks once whether the story is yours")
    val result = answer(own)
    val flag = reg(own)
    val fragment = args(result - 1).single()
    val fragmentType = call(result - 1)!!.definingClass
    val menu = reg(result - 2)
    val menuType = call(result - 3)?.returnType ?: fail("no longer builds its menu with a method call")
    // The helper reads the fragment and the menu where the other path starts, so nothing on the way may change or skip to it.
    val others = own + 3
    val targets = jumpTargets()
    val written = (result + 1 until own).map(::reg) + reg(own + 1)
    if (fragment in written || menu in written || fragment > 15 || menu > 15 || others >= code.size ||
        (result - 2..others).any { it in targets }) {
        fail("path for other people's stories no longer matches the tested build")
    }

    // Your own story's items open with one call, a second look at the answer, and the Save item's own test.
    val entry = branch(own)
    val skip = branch(entry + 1)
    val controller = call(entry + 2)
    if (op(entry) != Opcode.INVOKE_STATIC || op(entry + 1) != Opcode.IF_EQZ || reg(entry + 1) != flag ||
        op(entry + 2) != Opcode.INVOKE_STATIC || controller == null || params(entry + 2) != listOf(fragmentType) ||
        args(entry + 2) != listOf(fragment) || op(entry + 3) != Opcode.MOVE_RESULT_OBJECT) {
        fail("items for your own story no longer start with Save")
    }
    val card = reg(entry + 3)
    val saveable = mutableListOf<String>()
    var canSave: String? = null
    var add = entry + 4
    val ask = call(add)
    if (op(add) == Opcode.INVOKE_VIRTUAL && ask != null && ask.definingClass == controller.returnType && ask.returnType == "Z" &&
        ask.parameterTypes.isEmpty() && args(add) == listOf(card) && op(add + 1) == Opcode.MOVE_RESULT &&
        op(add + 2) == Opcode.IF_EQZ && reg(add + 2) == reg(add + 1) && branch(add + 2) == skip) {
        // 587 asks the controller itself whether its card can be saved, and a no skips the item.
        canSave = ask.toString()
        add += 3
    } else {
        if (op(add) != Opcode.INSTANCE_OF) fail("Save item's card test no longer matches the tested build")
        // 586 listed the card types: a match jumps to the item, the last miss skips it.
        while (op(add) == Opcode.INSTANCE_OF) {
            val test = code[add] as TwoRegisterInstruction
            if (test.registerB != card || reg(add + 1) != test.registerA) fail("Save item's card test no longer matches the tested build")
            saveable += ((code[add] as ReferenceInstruction).reference as TypeReference).type
            add += 2
            if (op(add - 1) == Opcode.IF_EQZ && branch(add - 1) == skip) break
            if (op(add - 1) != Opcode.IF_NEZ) fail("Save item's card test no longer matches the tested build")
        }
        if (op(add - 1) != Opcode.IF_EQZ || (entry + 5 until add - 1 step 2).any { branch(it) != add }) {
            fail("Save item's card test no longer matches the tested build")
        }
    }
    val id = literal(add)
    val label = literal(add + 1)
    val labelOf = call(add + 2)
    val icon = (code.getOrNull(add + 4) as? ReferenceInstruction)?.reference as? FieldReference
    val addItem = call(add + 5)
    if (id == null || label == null || labelOf == null || icon == null || addItem == null ||
        op(add + 2) != Opcode.INVOKE_STATIC || labelOf.returnType != "Ljava/lang/String;" || args(add + 2) != listOf(fragment, reg(add + 1)) ||
        op(add + 3) != Opcode.MOVE_RESULT_OBJECT || op(add + 4) != Opcode.SGET_OBJECT || op(add + 5) != Opcode.INVOKE_STATIC ||
        params(add + 5) != listOf(icon.type, fragmentType, menuType, "Ljava/lang/String;", "I") ||
        args(add + 5) != listOf(reg(add + 4), fragment, menu, reg(add + 3), reg(add)) || skip != add + 6) {
        fail("Save item no longer matches the tested build")
    }

    // The menu sends every click to one handler built from the fragment; its Save branch does the saving.
    val handlers = code.indices.filter { i ->
        val type = ((code[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type
        op(i) == Opcode.NEW_INSTANCE && op(i + 1) == Opcode.INVOKE_DIRECT && call(i + 1)?.name == "<init>" &&
            call(i + 1)?.definingClass == type && params(i + 1) == listOf(fragmentType) && args(i + 1) == listOf(reg(i), fragment) &&
            op(i + 2) == Opcode.INVOKE_VIRTUAL && args(i + 2) == listOf(menu, reg(i))
    }
    val handler = handlers.singleOrNull() ?: fail("no longer sends its clicks to one handler")
    return StorySave(
        others, fragment, menu, fragmentType, menuType, controller.toString(), saveable, canSave, id, label,
        labelOf.toString(), icon.toString(), addItem.toString(), ((code[handler] as ReferenceInstruction).reference as TypeReference).type,
    )
}

/** The handler must save when it gets the ID the copied item carries, or the new item would do something else. */
internal fun ClassDef.validateStoryMenuHandler(save: StorySave) {
    fun fail(what: String): Nothing = throw PatchException("Messenger controls: the story menu handler $type $what")
    fun Instruction.logsSave() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == STORY_SAVE_TAG
    val method = methods.singleOrNull { m -> m.implementation?.instructions?.any { it.logsSave() } == true }
        ?: fail("no longer logs $STORY_SAVE_TAG")
    val code = method.implementation!!.instructions.toList()
    val branch = (code.indexOfFirst { it.logsSave() } downTo 0).firstOrNull { code[it].opcode == Opcode.IF_NE }
        ?: fail("no longer picks the Save item by its ID")
    // One side of the comparison is the ID, loaded by the last write to that register before the branch.
    val compared = (code[branch] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }.mapNotNull { register ->
        code.subList(0, branch).lastOrNull { (it as? OneRegisterInstruction)?.registerA == register }
            ?.takeIf { it.opcode in RESOURCE_CONSTS } as? WideLiteralInstruction
    }
    if (compared.none { it.wideLiteral == save.id }) fail("no longer saves the item the story menu adds")
}

/** Offers Save on someone else's story the way the menu offers it on yours, while the switch is on. */
internal fun storySaveHelper(definingClass: String, save: StorySave): MutableMethod {
    val test = save.canSave?.let { "invoke-virtual {v0}, $it\nmove-result v1\nif-eqz v1, :done" }
        ?: save.saveable.mapIndexed { i, type ->
            "instance-of v1, v0, $type\n" + if (i == save.saveable.lastIndex) "if-eqz v1, :done" else "if-nez v1, :add"
        }.joinToString("\n")
    val parameters = listOf(save.fragmentType, save.menuType).map { ImmutableMethodParameter(it, null, null) }
    return MutableMethod(ImmutableMethod(definingClass, STORY_SAVE_HELPER, parameters, "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(6, emptyList(), null, null)))
        .apply {
            addInstructionsWithLabels(0, """
                invoke-static {}, $SETTINGS->saveAnyStory()Z
                move-result v0
                if-eqz v0, :done
                invoke-static {p0}, ${save.controller}
                move-result-object v0
                if-eqz v0, :done
            """.trimIndent() + "\n" + test + "\n" + """
                :add
                const v3, 0x${save.id.toString(16)}
                const v1, 0x${save.label.toString(16)}
                invoke-static {p0, v1}, ${save.labelOf}
                move-result-object v2
                sget-object v1, ${save.icon}
                invoke-static {v1, p0, p1, v2, v3}, ${save.addItem}
                :done
                return-void
            """.trimIndent())
        }
}

/** Nothing jumps to where the other path starts, and the call only reads the fragment and the menu. */
internal fun MutableMethod.injectStorySave(save: StorySave) {
    addInstructions(save.others, "invoke-static {v${save.fragment}, v${save.menu}}, " +
        "$definingClass->$STORY_SAVE_HELPER(${save.fragmentType}${save.menuType})V")
}

/** ChatAnimation's roles. */
private const val CHAT_ROLE = 1
private const val INBOX_ROLE = 2

/** One local and the four words of (this, transit, enter, nextAnim): v1 is the fragment, v3 enter and v4 nextAnim. */
private fun Method.requireAnimationFrame(what: String) {
    if (AccessFlags.STATIC.isSet(accessFlags) || implementation?.registerCount != 5 ||
        hookId() != "$definingClass->onCreateAnimation(IZI)$ANIMATION") {
        throw PatchException("Messenger controls: $what no longer has the tested animation signature")
    }
}

/** androidx's own answer: no animation, so the one in the transaction loads. */
internal fun Method.validateFragmentAnimation() {
    requireAnimationFrame("androidx's fragment animation")
    val code = implementation!!.instructions.toList()
    if (hookId() != FRAGMENT_ANIMATION || code.map { it.opcode } != listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT) ||
        (code[0] as WideLiteralInstruction).wideLiteral != 0L || code.any { (it as OneRegisterInstruction).registerA != 0 }) {
        throw PatchException("Messenger controls: androidx's fragment animation no longer answers none")
    }
}

/** The older chat loads the transaction's animation itself, or answers none. It never reads v0 before setting it. */
internal fun Method.validateLegacyChatAnimation() {
    requireAnimationFrame("the older chat")
    val code = implementation!!.instructions.toList()
    if (code.map { it.opcode } != listOf(Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
            Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT) ||
        (code[0] as OneRegisterInstruction).registerA != 4 ||
        (code[3] as ReferenceInstruction).reference.toString() !=
            "Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)$ANIMATION") {
        throw PatchException("Messenger controls: the older chat's animation no longer matches the tested build")
    }
}

/**
 * The chat and the inbox must take androidx's answer, or the edit there would never see them.
 * [classOf] looks a type up in the APK.
 */
internal fun validateInheritsFragmentAnimation(type: String, classOf: (String) -> ClassDef?) {
    var current = classOf(type)
    while (current != null && current.type != ANDROIDX_FRAGMENT) {
        if (current.methods.any { it.name == "onCreateAnimation" }) {
            throw PatchException("Messenger controls: ${current.type} answers its own fragment animation")
        }
        current = classOf(current.superclass ?: break)
    }
    if (current?.type != ANDROIDX_FRAGMENT) throw PatchException("Messenger controls: $type is no longer an androidx fragment")
}

/** Asks ChatAnimation for the chat and the inbox under it. Every other fragment keeps androidx's answer. */
internal fun MutableMethod.injectFragmentAnimation(chat: String, inbox: String) {
    validateFragmentAnimation()
    addInstructionsWithLabels(0, """
        instance-of v0, v1, $chat
        if-nez v0, :chat
        instance-of v0, v1, $inbox
        if-eqz v0, :stock_behavior
        const/4 v0, $INBOX_ROLE
        goto :ask
        :chat
        const/4 v0, $CHAT_ROLE
        :ask
        invoke-static {v1, v0, v3, v4}, $CHAT_ANIMATION_CREATE
        move-result-object v0
        return-object v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/** The older chat asks first and loads its own animation when ChatAnimation has none. */
internal fun MutableMethod.injectLegacyChatAnimation() {
    validateLegacyChatAnimation()
    addInstructionsWithLabels(0, """
        const/4 v0, $CHAT_ROLE
        invoke-static {v1, v0, v3, v4}, $CHAT_ANIMATION_CREATE
        move-result-object v0
        if-eqz v0, :stock_behavior
        return-object v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

/** Search and notifications open a chat in this activity instead of over the inbox; the extension matches its name. */
internal const val CHAT_ACTIVITY = "Lcom/facebook/messaging/msys/thread/fragment/MsysThreadViewActivity;"

/** Page and business chats open in Messenger's older chat activity; the extension matches its name too. */
internal const val BUSINESS_CHAT_ACTIVITY = "Lcom/facebook/orca/threadview/ThreadViewActivity;"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private fun chatSlide(from: String, to: String, duration: Int) = """
    <?xml version="1.0" encoding="utf-8"?>
    <translate xmlns:android="$ANDROID_NAMESPACE" android:fromXDelta="$from" android:toXDelta="$to"
        android:duration="$duration" android:interpolator="@anim/hush_chat_ease" />
""".trimIndent() + "\n"

/**
 * The chat activity's slide, under the names and lengths the extension's ChatAnimation uses. It eases like the chat
 * fragment's slide, and the hold keeps the screen underneath drawn while a chat slides over it or away.
 */
internal val CHAT_ANIMATION_FILES = mapOf(
    "res/anim/hush_chat_ease.xml" to """
        <?xml version="1.0" encoding="utf-8"?>
        <pathInterpolator xmlns:android="$ANDROID_NAMESPACE" android:controlX1="0.2" android:controlY1="0"
            android:controlX2="0" android:controlY2="1" />
    """.trimIndent() + "\n",
    "res/anim/hush_chat_in.xml" to chatSlide("100%", "0", 300),
    "res/anim/hush_chat_in_rtl.xml" to chatSlide("-100%", "0", 300),
    "res/anim/hush_chat_out.xml" to chatSlide("0", "100%", 250),
    "res/anim/hush_chat_out_rtl.xml" to chatSlide("0", "-100%", 250),
    "res/anim/hush_chat_hold.xml" to """
        <?xml version="1.0" encoding="utf-8"?>
        <alpha xmlns:android="$ANDROID_NAMESPACE" android:fromAlpha="1" android:toAlpha="1" android:duration="300" />
    """.trimIndent() + "\n",
)
