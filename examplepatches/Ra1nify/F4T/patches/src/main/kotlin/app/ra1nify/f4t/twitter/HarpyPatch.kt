package app.ra1nify.f4t.twitter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.util.inputStreamFromBundledResource
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.TWITTER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HARPY_ENTRY = "Lapp/ra1nify/f4t/extension/twitter/HarpyEntry;"
private const val HARPY_ACTIVITY = "app.ra1nify.f4t.extension.twitter.HarpyActivity"
private const val MEDIA_VIEWER_ACTIVITY = "app.ra1nify.f4t.extension.twitter.MediaViewerActivity"
private const val MANIFEST = "AndroidManifest.xml"
private const val SHORTCUTS_XML = "res/xml/shortcuts.xml"
private const val HOST_SPEC_ASSET = "assets/harpy_host_spec.txt"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val CONTINUATION_IMPL = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"

private fun isContinuationType(desc: CharSequence): Boolean {
    val value = desc.toString()
    return value == CONTINUATION || value == CONTINUATION_IMPL
}

private const val STYLES_XML = "res/values/styles.xml"
private const val MAIN_ACTIVITY_NAME = "com.x.android.main.MainActivity"
private const val APPICON_ALIAS_PREFIX = "com.x.appicon."
private const val HARPY_LAUNCH_THEME_NAME = "Theme.Harpy.Launch"
private const val HARPY_LAUNCH_THEME_REF = "@style/Theme.Harpy.Launch"
private const val ICON_RESOURCE = "@mipmap/harpy_icon"
private const val SPLASH_BG_COLOR = "#ff00030f"
private const val APP_LABEL = "Harpy"
private val ICON_DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

/** Harpy patch: installs the frontend, host specs, and app identity. */
@Suppress("unused")
val harpyPatch = patch(
    name = "Harpy",
    description = "Replaces the stock X UI with a standalone Harpy frontend backed by Stock X's " +
        "headless per-user authenticated OkHttp JSON transport and deterministic XChat E2EE graph, " +
        "and gives the patched app the Harpy identity: bundled adaptive icon layers, launcher " +
        "label \"Harpy\", and the Harpy splash theme.",
    default = false,
) {
    compatibleWith(TWITTER)

    dependsOn(twitterAntiResalePatch)

    extendWith("extensions/twitter.mpe")

    execute {
        installFonts()
        installLogoAsset()
        installI18nAssets()
        installMinSdk31()
        installAccountHooks()
        val apolloTypes = findApolloOperationTypes()
        val graphqlSpec = installGraphqlApiCapture(apolloTypes.adapterTypes)
        val xchatSpec = installXChatHooks()
        val (createPostClassName, graphqlRepoClassName) =
            resolveComposeClassNames(apolloTypes.operationInterfaces)
        installHostSpecAsset(createPostClassName, graphqlRepoClassName, graphqlSpec, xchatSpec)
        installIconResources()
        val stockSplashThemeName = installManifestIdentity()
        installShortcuts()
        installSplashTheme(stockSplashThemeName)
    }
}

/** Captures host AppAccountManager and UserComponentProvider instances. */
private fun installAccountHooks() {
    val managerClasses = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/account/")) return@classDefForEach
        val matches = classDef.methods.any { method ->
            method.hasStrings("AppAccountManager", "Initializing AppAccountManager")
        }
        if (matches) managerClasses += classDef.type
    }
    if (managerClasses.size != 1) {
        throw PatchException(
            "found ${managerClasses.size} AppAccountManager class(es), expected exactly 1"
        )
    }
    val managerClass = mutableClassDefByOrNull(managerClasses.single())
        ?: throw PatchException("AppAccountManager class ${managerClasses.single()} vanished")
    val managerCtors = managerClass.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == "<init>" &&
            method.instructions.any { it.opcode == Opcode.RETURN_VOID } &&
            method.parameterTypes.none { it.endsWith("DefaultConstructorMarker;") }
    }
    if (managerCtors.size != 1) {
        throw PatchException(
            "found ${managerCtors.size} constructor(s) in ${managerClass.type}, expected exactly 1"
        )
    }
    val managerCtor = managerCtors.single()
    val managerSuperIdx = findSuperOrThisInitIndex(
        managerClass.type,
        managerClass.superclass,
        managerCtor,
    )
    managerCtor.addInstructions(
        managerSuperIdx + 1,
        "invoke-static {p0}, $HARPY_ENTRY->captureAccountManager(Ljava/lang/Object;)V",
    )
    println("[twitter] AppAccountManager capture wired in ${managerClass.type}")

    val providerClasses = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/android/di/")) return@classDefForEach
        val matches = classDef.methods.any { method ->
            method.hasStrings("UserComponentProvider", "User component initiated for ")
        }
        if (matches) providerClasses += classDef.type
    }
    if (providerClasses.size != 1) {
        throw PatchException(
            "found ${providerClasses.size} UserComponentProvider class(es), expected exactly 1"
        )
    }
    val providerClass = mutableClassDefByOrNull(providerClasses.single())
        ?: throw PatchException(
            "UserComponentProvider class ${providerClasses.single()} vanished"
        )
    val providerCtors = providerClass.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == "<init>" &&
            method.instructions.any { it.opcode == Opcode.RETURN_VOID } &&
            method.parameterTypes.none { it.endsWith("DefaultConstructorMarker;") }
    }
    if (providerCtors.size != 1) {
        throw PatchException(
            "found ${providerCtors.size} constructor(s) in ${providerClass.type}, expected exactly 1"
        )
    }
    val providerCtor = providerCtors.single()
    val providerSuperIdx = findSuperOrThisInitIndex(
        providerClass.type,
        providerClass.superclass,
        providerCtor,
    )
    providerCtor.addInstructions(
        providerSuperIdx + 1,
        "invoke-static {p0}, $HARPY_ENTRY->captureUserComponentProvider(Ljava/lang/Object;)V",
    )
    println("[twitter] UserComponentProvider capture wired in ${providerClass.type}")
}

/** Resolves host Apollo query, mutation, and enum factory classes. */
private data class ApolloOperationTypes(
    val adapterTypes: Set<String>,
    val operationInterfaces: Set<String>,
)

/** Derives Apollo adapter types and operation interfaces from sentinel operations. */
private fun findApolloOperationTypes(): ApolloOperationTypes {
    val adapterTypes = mutableSetOf<String>()
    val operationInterfaces = mutableSetOf<String>()
    for (sentinel in listOf("ConversationTimeline", "FavoriteMutation")) {
        val candidates = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasName = classDef.methods.any { method ->
                method.name == "name" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "Ljava/lang/String;" &&
                    method.hasExactString(sentinel)
            }
            if (!hasName) return@classDefForEach
            val apiFieldTypes = classDef.fields.map { it.type }
                .filter { it.startsWith("Lcom/apollographql/apollo/api/") }
            if (apiFieldTypes.isEmpty()) return@classDefForEach
            candidates += classDef.type
            adapterTypes.addAll(apiFieldTypes)
            operationInterfaces.addAll(
                classDef.interfaces.filter { it.startsWith("Lcom/apollographql/apollo/api/") }
            )
        }
        if (candidates.size != 1) {
            throw PatchException(
                "found ${candidates.size} sentinel Apollo operation class(es) for \"$sentinel\", expected exactly 1"
            )
        }
    }
    if (adapterTypes.isEmpty() || operationInterfaces.isEmpty()) {
        throw PatchException("no Apollo adapter/interface types discovered from sentinel operations")
    }
    println("[twitter] Apollo operation types discovered: interfaces=$operationInterfaces")
    return ApolloOperationTypes(adapterTypes, operationInterfaces)
}

private fun installGraphqlApiCapture(adapterTypes: Set<String>): String {
    val conversationDesc = findUniqueQueryClass("ConversationTimeline", adapterTypes)
    val bookmarksDesc = findUniqueQueryClass("BookmarksTimelineQuery", adapterTypes)
    val searchDesc = findUniqueQueryClass("SearchTimelineQuery", adapterTypes)
    val userByScreenNameDesc = findUniqueQueryClass("GetUserByScreenNameQuery", adapterTypes)
    val userTweetsDesc = findUniqueQueryClass("UserProfileOriginalsTimelineQuery", adapterTypes)
    val userMediaDesc = findUniqueQueryClass("UserProfileMediaTimelineQuery", adapterTypes)
    val userFavoritesDesc = findUniqueQueryClass("UserProfileFavoritesTimelineQuery", adapterTypes)
    val followUserDesc = findUniqueQueryClass("FollowUser", adapterTypes)
    val unfollowUserDesc = findUniqueQueryClass("UnfollowUser", adapterTypes)
    val profileConnectionsDesc = findUniqueQueryClass("GetProfileConnectionPageByScreenName", adapterTypes)
    val subscribedListsDesc = findUniqueQueryClass("AllSubscribedListsTimelineQuery", adapterTypes)
    val listTimelineDesc = findUniqueQueryClass("ListsTimelineQuery", adapterTypes)
    val listMembersDesc = findUniqueQueryClass("ListMembersTimelineQuery", adapterTypes)
    val exploreDesc = findUniqueQueryClass("Explore", adapterTypes)
    val timelineByIdDesc = findUniqueQueryClass("TimelineByIdQuery", adapterTypes)
    val favoriteDesc = findUniqueQueryClass("FavoriteMutation", adapterTypes)
    val unfavoriteDesc = findUniqueQueryClass("UnfavoriteMutation", adapterTypes)
    val createRepostDesc = findUniqueQueryClass("CreateRepostMutation", adapterTypes)
    val deleteRepostDesc = findUniqueQueryClass("DeleteRepostMutation", adapterTypes)
    val bookmarkAddDesc = findUniqueQueryClass("BookmarkAddMutation", adapterTypes)
    val bookmarkRemoveDesc = findUniqueQueryClass("BookmarkRemoveMutation", adapterTypes)
    val translatePostDesc = findUniqueQueryClass("TranslatePostQuery", adapterTypes)
    val repostersDesc = findUniqueQueryClass("RepostersTimelineQuery", adapterTypes)
    val deletePostDesc = findUniqueQueryClass("DeletePostMutation", adapterTypes)
    val muteUserDesc = findUniqueQueryClass("MuteUser", adapterTypes)
    val unmuteUserDesc = findUniqueQueryClass("UnmuteUser", adapterTypes)
    val blockUserDesc = findUniqueQueryClass("BlockUser", adapterTypes)
    val unblockUserDesc = findUniqueQueryClass("UnblockUser", adapterTypes)
    val homeTimelineDesc = findUniqueQueryClass("HomeTimeline", adapterTypes)
    val homeTimelineLatestDesc = findUniqueQueryClass("HomeTimelineLatest", adapterTypes)
    val notificationTimelineDesc = findUniqueQueryClass("NotificationTimelineQuery", adapterTypes)
    val likersDesc = findUniqueQueryClass("FavouritersTimelineQuery", adapterTypes)
    val userProfilesByIdsDesc = findUniqueQueryClass("GetUserProfilesByIds", adapterTypes)
    val userSuperFollowersDesc = findUniqueQueryClass("UserProfileSuperFollowersTimelineQuery", adapterTypes)
    val listByIdDesc = findUniqueQueryClass("GetXListById", adapterTypes)
    val userRepliesDesc = findUniqueQueryClass("UserProfileRepliesTimelineQuery", adapterTypes)
    val userRepostsDesc = findUniqueQueryClass("UserProfileRepostsTimelineQuery", adapterTypes)
    val userHighlightsDesc = findUniqueQueryClass("UserProfileHighlightsTimelineQuery", adapterTypes)
    val userArticlesDesc = findUniqueQueryClass("UserProfileArticlesTimelineQuery", adapterTypes)
    val blockedUsersDesc = findUniqueQueryClass("ViewerBlockingTimeline", adapterTypes)
    val mutedUsersDesc = findUniqueQueryClass("ViewerMutingTimeline", adapterTypes)
    val bookmarksSearchDesc = findUniqueQueryClass("BookmarksSearchTimelineQuery", adapterTypes)
    val aboutProfileDesc = findUniqueQueryClass("AboutProfileByScreenNameQuery", adapterTypes)
    val searchTypeaheadDesc = findUniqueQueryClass("SearchTypeahead", adapterTypes)
    val incomingFollowRequestsDesc = findUniqueQueryClass("UserIncomingFriendshipsQuery", adapterTypes)
    val acceptFollowRequestDesc = findUniqueQueryClass("AcceptFollowRequestMutation", adapterTypes)
    val denyFollowRequestDesc = findUniqueQueryClass("DenyFollowRequestMutation", adapterTypes)
    val cancelFollowRequestDesc = findUniqueQueryClass("CancelFollowRequest", adapterTypes)
    val listCreateDesc = findUniqueQueryClass("ListCreate", adapterTypes)
    val listUpdateDesc = findUniqueQueryClass("ListUpdate", adapterTypes)
    val listDeleteDesc = findUniqueQueryClass("ListDelete", adapterTypes)
    val listMemberAddDesc = findUniqueQueryClass("ListMemberAdd", adapterTypes)
    val listMemberRemoveDesc = findUniqueQueryClass("ListMemberRemove", adapterTypes)
    val listMuteDesc = findUniqueQueryClass("UserListMute", adapterTypes)
    val listUnmuteDesc = findUniqueQueryClass("UserListUnmute", adapterTypes)
    val listSubscribeDesc = findUniqueQueryClass("UserListSubscribe", adapterTypes)
    val listUnsubscribeDesc = findUniqueQueryClass("UserListUnsubscribe", adapterTypes)
    val listManagementDesc = findUniqueQueryClass("ListManagementTimelineQuery", adapterTypes)
    val suggestedListsDesc = findUniqueQueryClass("SuggestedListsTimelineQuery", adapterTypes)
    val listMembershipDesc = findUniqueQueryClass("ListMembershipQuery", adapterTypes)
    val listSubscribersDesc = findUniqueQueryClass("ListSubscribersTimelineQuery", adapterTypes)
    val feedDraftsDesc = findUniqueQueryClass("GetDraftPosts", adapterTypes)
    val createDraftDesc = findUniqueQueryClass("CreateDraftPost", adapterTypes)
    val editDraftDesc = findUniqueQueryClass("EditDraftPost", adapterTypes)
    val deleteDraftsDesc = findUniqueQueryClass("DeleteDraftPosts", adapterTypes)
    val scheduledListDesc = findUniqueQueryClass("ScheduledPostList", adapterTypes)
    val createScheduledDesc = findUniqueQueryClass("CreateScheduledPost", adapterTypes)
    val editScheduledDesc = findUniqueQueryClass("EditScheduledPost", adapterTypes)
    val deleteScheduledDesc = findUniqueQueryClass("DeleteScheduledPost", adapterTypes)
    val communitiesTimelineDesc = findUniqueQueryClass("CommunitiesTimelineQuery", adapterTypes)
    val rankedCommunitiesTimelineDesc = findUniqueQueryClass("RankedCommunitiesTimelineQuery", adapterTypes)
    val exploreCommunitiesTimelineDesc = findUniqueQueryClass("ExploreCommunitiesTimelineQuery", adapterTypes)
    val joinedCommunitiesDesc = findUniqueQueryClass("GetJoinedCommunities", adapterTypes)
    val communityByIdDesc = findUniqueQueryClass("GetCommunity", adapterTypes)
    val communityDetailTimelineDesc = findUniqueQueryClass("CommunityDetailTimelineQuery", adapterTypes)
    val communityMediaTimelineDesc = findUniqueQueryClass("CommunityMediaTimelineQuery", adapterTypes)
    val communityHashtagSearchDesc = findUniqueQueryClass("CommunityHashtagSearchQuery", adapterTypes)
    val communitiesSearchDesc = findUniqueQueryClass("CommunitiesSearchQuery", adapterTypes)
    val communityTopicsDesc = findUniqueQueryClass("FetchUserCommunityTopicsQuery", adapterTypes)
    val popularCommunitiesByTopicDesc = findUniqueQueryClass("FetchPopularCommunitiesByTopicQuery", adapterTypes)
    val joinCommunityDesc = findUniqueQueryClass("JoinCommunity", adapterTypes)
    val leaveCommunityDesc = findUniqueQueryClass("LeaveCommunityMutation", adapterTypes)
    val createNotePostDesc = findUniqueQueryClass("CreateNotePost", adapterTypes)
    val editHistoryDesc = findUniqueQueryClass("EditHistoryTimeline", adapterTypes)
    val gifTrendingDesc = findUniqueQueryClass("GifEnumerateCategoryQuery", adapterTypes)
    val gifSearchDesc = findUniqueQueryClass("GifSearchQuery", adapterTypes)
    val searchPlaceNameDesc = findUniqueQueryClass("SearchPlaceName", adapterTypes)
    val getMessageReadTimestampsDesc = findUniqueQueryClass("GetMessageReadTimestampsQuery", adapterTypes)
    val muteConversationDesc = findUniqueQueryClass("MuteConversationMutation", adapterTypes)
    val unmuteConversationDesc = findUniqueQueryClass("UnmuteConversationMutation", adapterTypes)
    val getChatThemesDesc = findUniqueQueryClass("GetChatThemesQuery", adapterTypes)
    val setChatThemeDesc = findUniqueQueryClass("SetChatThemeMutation", adapterTypes)
    val updateConversationTtlDesc = findUniqueQueryClass("UpdateConversationTTLMutation", adapterTypes)
    val removeConversationTtlDesc = findUniqueQueryClass("RemoveConversationTTLMutation", adapterTypes)
    val createXChatInviteLinkDesc = findUniqueQueryClass("CreateXChatInviteLinkMutation", adapterTypes)
    val disableGroupInviteDesc = findUniqueQueryClass("DisableGroupInviteMutation", adapterTypes)
    val getXChatNumberDesc = findUniqueQueryClass("GetXChatNumberQuery", adapterTypes)
    val updateXChatNumberDesc = findUniqueQueryClass("UpdateXChatNumberPermissionsMutation", adapterTypes)
    val rotateXChatNumberDesc = findUniqueQueryClass("RotateXChatNumberMutation", adapterTypes)
    val emailNotifSettingsDesc = findUniqueQueryClass("EmailNotificationSettingsQuery", adapterTypes)
    val updateEmailNotifSettingsDesc = findUniqueQueryClass("UpdateEmailNotificationSettingsMutation", adapterTypes)
    val updateForYouRecsDesc = findUniqueQueryClass("UpdateUserPreferencesForYouRecommendations", adapterTypes)
    val deleteMessageDesc = findUniqueQueryClass("DeleteMessageMutation", adapterTypes)
    val deleteConversationDesc = findUniqueQueryClass("ConversationDeleteMutation", adapterTypes)
    val removeFromGroupDesc = findUniqueQueryClass("RemoveFromGroupMutation", adapterTypes)
    val resetPasscodeDesc = findUniqueQueryClass("ResetPasscodeMutation", adapterTypes)
    val archiveConversationDesc = findUniqueQueryClass("ArchiveConversationMutation", adapterTypes)
    val unarchiveConversationDesc = findUniqueQueryClass("UnarchiveConversationMutation", adapterTypes)
    val pinPostDesc = findUniqueQueryClass("PinPostMutation", adapterTypes)
    val unpinPostDesc = findUniqueQueryClass("UnpinPostMutation", adapterTypes)
    val postHighlightsAddDesc = findUniqueQueryClass("PostHighlightsAddMutation", adapterTypes)
    val postHighlightsDeleteDesc = findUniqueQueryClass("PostHighlightsDeleteMutation", adapterTypes)
    val isPostHighlightedDesc = findUniqueQueryClass("IsPostHighlighted", adapterTypes)
    val bookmarkAllDeleteDesc = findUniqueQueryClass("BookmarkAllDeleteMutation", adapterTypes)
    val listPutBannerMediaDesc = findUniqueQueryClass("ListPutBannerMedia", adapterTypes)
    val listDeleteBannerMediaDesc = findUniqueQueryClass("ListDeleteBannerMedia", adapterTypes)
    val followRetweetsDesc = findUniqueQueryClass("FollowRetweets", adapterTypes)
    val unfollowRetweetsDesc = findUniqueQueryClass("UnfollowRetweets", adapterTypes)
    val userProfilePhotosDesc = findUniqueQueryClass("UserProfilePhotosTimelineQuery", adapterTypes)
    val userProfileVideosDesc = findUniqueQueryClass("UserProfileVideosTimelineQuery", adapterTypes)
    val aiTrendByIdDesc = findUniqueQueryClass("GetAiTrendById", adapterTypes)
    val topicPageDesc = findUniqueQueryClass("GetTopicPage", adapterTypes)
    val profileAnalyticsDesc = findUniqueQueryClass("ProfileAnalyticsQuery", adapterTypes)
    val bookmarkCollectionsDesc = findUniqueQueryClass("GetBookmarkCollectionsQuery", adapterTypes)
    val createBookmarkCollectionDesc = findUniqueQueryClass("CreateBookmarkCollection", adapterTypes)
    val updateBookmarkCollectionDesc = findUniqueQueryClass("UpdateBookmarkCollectionMutation", adapterTypes)
    val deleteBookmarkCollectionDesc = findUniqueQueryClass("DeleteBookmarkCollectionMutation", adapterTypes)
    val addToBookmarkCollectionDesc = findUniqueQueryClass("TweetAddToBookmarkCollectionMutation", adapterTypes)
    val bookmarkCollectionTimelineDesc = findUniqueQueryClass("BookmarkCollectionTimelineQuery", adapterTypes)
    val sportsHubBySportDesc = findUniqueQueryClass("SportsHubBySportQuery", adapterTypes)
    val dislikePostDesc = findUniqueQueryClass("DislikePost", adapterTypes)
    val undoDislikePostDesc = findUniqueQueryClass("UndoDislikePost", adapterTypes)
    val userProfileLiveDesc = findUniqueQueryClass("UserProfileLiveTimelineQuery", adapterTypes)
    val unsyncedDraftsDesc = findUniqueQueryClass("GetUnsyncedDraftPosts", adapterTypes)
    val notificationDetailDesc = findUniqueQueryClass("NotificationDetailTimelineQuery", adapterTypes)
    val pinnableTimelinesDesc = findUniqueQueryClass("PinnableTimelinesQuery", adapterTypes)
    val pinnedTimelinesDesc = findUniqueQueryClass("PinnedTimelinesQuery", adapterTypes)
    val updatePinnedTimelinesDesc = findUniqueQueryClass("UpdatePinnedTimelines", adapterTypes)
    val bookmarkCollectionTweetDeleteDesc = findUniqueQueryClass("BookmarkCollectionTweetDelete", adapterTypes)
    val sendUrtFeedbackDesc = findUniqueQueryClass("SendUrtFeedback", adapterTypes)
    val dangerousLinkDomainsDesc = findUniqueQueryClass("GetDangerousLinkDomainsQuery", adapterTypes)
    val groupInviteDetailsDesc = findUniqueQueryClass("GroupInviteDetailsQuery", adapterTypes)
    val requestToJoinGroupDesc = findUniqueQueryClass("RequestToJoinGroupMutation", adapterTypes)
    val redeemXChatInviteLinkDesc = findUniqueQueryClass("RedeemXChatInviteLinkMutation", adapterTypes)
    val articleEntitiesSliceDesc = findUniqueQueryClass("ArticleEntitiesSlice", adapterTypes)
    val articleCreateDraftDesc = findUniqueQueryClass("ArticleEntityCreateDraft", adapterTypes)
    val articleByIdDesc = findUniqueQueryClass("ArticleEntityResultByRestId", adapterTypes)
    val articleUpdateTitleDesc = findUniqueQueryClass("ArticleEntityUpdateTitle", adapterTypes)
    val articleUpdateContentDesc = findUniqueQueryClass("ArticleEntityUpdateContentState", adapterTypes)
    val articleUpdateCoverDesc = findUniqueQueryClass("ArticleEntityUpdateCoverMedia", adapterTypes)
    val articlePublishDesc = findUniqueQueryClass("ArticleEntityPublish", adapterTypes)
    val articleUnpublishDesc = findUniqueQueryClass("ArticleEntityUnpublish", adapterTypes)
    val articleDeleteDesc = findUniqueQueryClass("ArticleEntityDelete", adapterTypes)
    val twoFactorAuthSettingsDesc = findUniqueQueryClass("TwoFactorAuthSettingsQuery", adapterTypes)
    val getPasskeysDesc = findUniqueQueryClass("GetPasskeysQuery", adapterTypes)

    val packedSpec = listOf(
        "conversation=${descriptorToClassName(conversationDesc)}",
        "bookmarks=${descriptorToClassName(bookmarksDesc)}",
        "search=${descriptorToClassName(searchDesc)}",
        "userByScreenName=${descriptorToClassName(userByScreenNameDesc)}",
        "userTweets=${descriptorToClassName(userTweetsDesc)}",
        "userMedia=${descriptorToClassName(userMediaDesc)}",
        "userFavorites=${descriptorToClassName(userFavoritesDesc)}",
        "followUser=${descriptorToClassName(followUserDesc)}",
        "unfollowUser=${descriptorToClassName(unfollowUserDesc)}",
        "profileConnections=${descriptorToClassName(profileConnectionsDesc)}",
        "subscribedLists=${descriptorToClassName(subscribedListsDesc)}",
        "listTimeline=${descriptorToClassName(listTimelineDesc)}",
        "listMembers=${descriptorToClassName(listMembersDesc)}",
        "explore=${descriptorToClassName(exploreDesc)}",
        "timelineById=${descriptorToClassName(timelineByIdDesc)}",
        "favorite=${descriptorToClassName(favoriteDesc)}",
        "unfavorite=${descriptorToClassName(unfavoriteDesc)}",
        "createRepost=${descriptorToClassName(createRepostDesc)}",
        "deleteRepost=${descriptorToClassName(deleteRepostDesc)}",
        "bookmarkAdd=${descriptorToClassName(bookmarkAddDesc)}",
        "bookmarkRemove=${descriptorToClassName(bookmarkRemoveDesc)}",
        "translatePost=${descriptorToClassName(translatePostDesc)}",
        "reposters=${descriptorToClassName(repostersDesc)}",
        "deletePost=${descriptorToClassName(deletePostDesc)}",
        "muteUser=${descriptorToClassName(muteUserDesc)}",
        "unmuteUser=${descriptorToClassName(unmuteUserDesc)}",
        "blockUser=${descriptorToClassName(blockUserDesc)}",
        "unblockUser=${descriptorToClassName(unblockUserDesc)}",
        "homeTimeline=${descriptorToClassName(homeTimelineDesc)}",
        "homeTimelineLatest=${descriptorToClassName(homeTimelineLatestDesc)}",
        "likers=${descriptorToClassName(likersDesc)}",
        "userProfilesByIds=${descriptorToClassName(userProfilesByIdsDesc)}",
        "userSuperFollowers=${descriptorToClassName(userSuperFollowersDesc)}",
        "listById=${descriptorToClassName(listByIdDesc)}",
        "userReplies=${descriptorToClassName(userRepliesDesc)}",
        "userReposts=${descriptorToClassName(userRepostsDesc)}",
        "userHighlights=${descriptorToClassName(userHighlightsDesc)}",
        "userArticles=${descriptorToClassName(userArticlesDesc)}",
        "blockedUsers=${descriptorToClassName(blockedUsersDesc)}",
        "mutedUsers=${descriptorToClassName(mutedUsersDesc)}",
        "bookmarksSearch=${descriptorToClassName(bookmarksSearchDesc)}",
        "notificationTimeline=${descriptorToClassName(notificationTimelineDesc)}",
        "aboutProfile=${descriptorToClassName(aboutProfileDesc)}",
        "searchTypeahead=${descriptorToClassName(searchTypeaheadDesc)}",
        "incomingFollowRequests=${descriptorToClassName(incomingFollowRequestsDesc)}",
        "acceptFollowRequest=${descriptorToClassName(acceptFollowRequestDesc)}",
        "denyFollowRequest=${descriptorToClassName(denyFollowRequestDesc)}",
        "cancelFollowRequest=${descriptorToClassName(cancelFollowRequestDesc)}",
        "listCreate=${descriptorToClassName(listCreateDesc)}",
        "listUpdate=${descriptorToClassName(listUpdateDesc)}",
        "listDelete=${descriptorToClassName(listDeleteDesc)}",
        "listMemberAdd=${descriptorToClassName(listMemberAddDesc)}",
        "listMemberRemove=${descriptorToClassName(listMemberRemoveDesc)}",
        "listMute=${descriptorToClassName(listMuteDesc)}",
        "listUnmute=${descriptorToClassName(listUnmuteDesc)}",
        "listSubscribe=${descriptorToClassName(listSubscribeDesc)}",
        "listUnsubscribe=${descriptorToClassName(listUnsubscribeDesc)}",
        "listManagement=${descriptorToClassName(listManagementDesc)}",
        "suggestedLists=${descriptorToClassName(suggestedListsDesc)}",
        "listMembership=${descriptorToClassName(listMembershipDesc)}",
        "listSubscribers=${descriptorToClassName(listSubscribersDesc)}",
        "draftList=${descriptorToClassName(feedDraftsDesc)}",
        "draftCreate=${descriptorToClassName(createDraftDesc)}",
        "draftEdit=${descriptorToClassName(editDraftDesc)}",
        "draftDelete=${descriptorToClassName(deleteDraftsDesc)}",
        "scheduledList=${descriptorToClassName(scheduledListDesc)}",
        "scheduledCreate=${descriptorToClassName(createScheduledDesc)}",
        "scheduledEdit=${descriptorToClassName(editScheduledDesc)}",
        "scheduledDelete=${descriptorToClassName(deleteScheduledDesc)}",
        "communitiesTimeline=${descriptorToClassName(communitiesTimelineDesc)}",
        "rankedCommunitiesTimeline=${descriptorToClassName(rankedCommunitiesTimelineDesc)}",
        "exploreCommunitiesTimeline=${descriptorToClassName(exploreCommunitiesTimelineDesc)}",
        "joinedCommunities=${descriptorToClassName(joinedCommunitiesDesc)}",
        "communityById=${descriptorToClassName(communityByIdDesc)}",
        "communityDetailTimeline=${descriptorToClassName(communityDetailTimelineDesc)}",
        "communityMediaTimeline=${descriptorToClassName(communityMediaTimelineDesc)}",
        "communityHashtagSearch=${descriptorToClassName(communityHashtagSearchDesc)}",
        "communitiesSearch=${descriptorToClassName(communitiesSearchDesc)}",
        "communityTopics=${descriptorToClassName(communityTopicsDesc)}",
        "popularCommunitiesByTopic=${descriptorToClassName(popularCommunitiesByTopicDesc)}",
        "joinCommunity=${descriptorToClassName(joinCommunityDesc)}",
        "leaveCommunity=${descriptorToClassName(leaveCommunityDesc)}",
        "createNotePost=${descriptorToClassName(createNotePostDesc)}",
        "editHistory=${descriptorToClassName(editHistoryDesc)}",
        "gifTrending=${descriptorToClassName(gifTrendingDesc)}",
        "gifSearch=${descriptorToClassName(gifSearchDesc)}",
        "searchPlaceName=${descriptorToClassName(searchPlaceNameDesc)}",
        "getMessageReadTimestamps=${descriptorToClassName(getMessageReadTimestampsDesc)}",
        "muteConversation=${descriptorToClassName(muteConversationDesc)}",
        "unmuteConversation=${descriptorToClassName(unmuteConversationDesc)}",
        "getChatThemes=${descriptorToClassName(getChatThemesDesc)}",
        "setChatTheme=${descriptorToClassName(setChatThemeDesc)}",
        "updateConversationTtl=${descriptorToClassName(updateConversationTtlDesc)}",
        "removeConversationTtl=${descriptorToClassName(removeConversationTtlDesc)}",
        "createXChatInviteLink=${descriptorToClassName(createXChatInviteLinkDesc)}",
        "disableGroupInvite=${descriptorToClassName(disableGroupInviteDesc)}",
        "getXChatNumber=${descriptorToClassName(getXChatNumberDesc)}",
        "updateXChatNumber=${descriptorToClassName(updateXChatNumberDesc)}",
        "rotateXChatNumber=${descriptorToClassName(rotateXChatNumberDesc)}",
        "emailNotifSettings=${descriptorToClassName(emailNotifSettingsDesc)}",
        "updateEmailNotifSettings=${descriptorToClassName(updateEmailNotifSettingsDesc)}",
        "updateForYouRecs=${descriptorToClassName(updateForYouRecsDesc)}",
        "deleteMessage=${descriptorToClassName(deleteMessageDesc)}",
        "deleteConversation=${descriptorToClassName(deleteConversationDesc)}",
        "removeFromGroup=${descriptorToClassName(removeFromGroupDesc)}",
        "resetPasscode=${descriptorToClassName(resetPasscodeDesc)}",
        "articleEntitiesSlice=${descriptorToClassName(articleEntitiesSliceDesc)}",
        "articleCreateDraft=${descriptorToClassName(articleCreateDraftDesc)}",
        "articleById=${descriptorToClassName(articleByIdDesc)}",
        "articleUpdateTitle=${descriptorToClassName(articleUpdateTitleDesc)}",
        "articleUpdateContent=${descriptorToClassName(articleUpdateContentDesc)}",
        "articleUpdateCover=${descriptorToClassName(articleUpdateCoverDesc)}",
        "articlePublish=${descriptorToClassName(articlePublishDesc)}",
        "articleUnpublish=${descriptorToClassName(articleUnpublishDesc)}",
        "articleDelete=${descriptorToClassName(articleDeleteDesc)}",
        "archiveConversation=${descriptorToClassName(archiveConversationDesc)}",
        "unarchiveConversation=${descriptorToClassName(unarchiveConversationDesc)}",
        "pinPost=${descriptorToClassName(pinPostDesc)}",
        "unpinPost=${descriptorToClassName(unpinPostDesc)}",
        "postHighlightsAdd=${descriptorToClassName(postHighlightsAddDesc)}",
        "postHighlightsDelete=${descriptorToClassName(postHighlightsDeleteDesc)}",
        "isPostHighlighted=${descriptorToClassName(isPostHighlightedDesc)}",
        "bookmarkAllDelete=${descriptorToClassName(bookmarkAllDeleteDesc)}",
        "listPutBannerMedia=${descriptorToClassName(listPutBannerMediaDesc)}",
        "listDeleteBannerMedia=${descriptorToClassName(listDeleteBannerMediaDesc)}",
        "followRetweets=${descriptorToClassName(followRetweetsDesc)}",
        "unfollowRetweets=${descriptorToClassName(unfollowRetweetsDesc)}",
        "userProfilePhotos=${descriptorToClassName(userProfilePhotosDesc)}",
        "userProfileVideos=${descriptorToClassName(userProfileVideosDesc)}",
        "aiTrendById=${descriptorToClassName(aiTrendByIdDesc)}",
        "topicPage=${descriptorToClassName(topicPageDesc)}",
        "profileAnalytics=${descriptorToClassName(profileAnalyticsDesc)}",
        "bookmarkCollections=${descriptorToClassName(bookmarkCollectionsDesc)}",
        "createBookmarkCollection=${descriptorToClassName(createBookmarkCollectionDesc)}",
        "updateBookmarkCollection=${descriptorToClassName(updateBookmarkCollectionDesc)}",
        "deleteBookmarkCollection=${descriptorToClassName(deleteBookmarkCollectionDesc)}",
        "addToBookmarkCollection=${descriptorToClassName(addToBookmarkCollectionDesc)}",
        "bookmarkCollectionTimeline=${descriptorToClassName(bookmarkCollectionTimelineDesc)}",
        "sportsHubBySport=${descriptorToClassName(sportsHubBySportDesc)}",
        "dislikePost=${descriptorToClassName(dislikePostDesc)}",
        "undoDislikePost=${descriptorToClassName(undoDislikePostDesc)}",
        "userProfileLive=${descriptorToClassName(userProfileLiveDesc)}",
        "unsyncedDrafts=${descriptorToClassName(unsyncedDraftsDesc)}",
        "notificationDetail=${descriptorToClassName(notificationDetailDesc)}",
        "pinnableTimelines=${descriptorToClassName(pinnableTimelinesDesc)}",
        "pinnedTimelines=${descriptorToClassName(pinnedTimelinesDesc)}",
        "updatePinnedTimelines=${descriptorToClassName(updatePinnedTimelinesDesc)}",
        "bookmarkCollectionTweetDelete=${descriptorToClassName(bookmarkCollectionTweetDeleteDesc)}",
        "sendUrtFeedback=${descriptorToClassName(sendUrtFeedbackDesc)}",
        "dangerousLinkDomains=${descriptorToClassName(dangerousLinkDomainsDesc)}",
        "groupInviteDetails=${descriptorToClassName(groupInviteDetailsDesc)}",
        "requestToJoinGroup=${descriptorToClassName(requestToJoinGroupDesc)}",
        "redeemXChatInviteLink=${descriptorToClassName(redeemXChatInviteLinkDesc)}",
        "twoFactorAuthSettings=${descriptorToClassName(twoFactorAuthSettingsDesc)}",
        "getPasskeys=${descriptorToClassName(getPasskeysDesc)}",
    ).joinToString("|")

    val specKeys = packedSpec.split('|').map { it.substringBefore('=') }
    val expectedKeys = listOf(
        "conversation", "bookmarks", "search", "userByScreenName", "userTweets",
        "userMedia", "userFavorites", "followUser", "unfollowUser",
        "profileConnections", "subscribedLists", "listTimeline", "listMembers",
        "explore", "timelineById", "favorite", "unfavorite", "createRepost",
        "deleteRepost", "bookmarkAdd", "bookmarkRemove", "translatePost",
        "reposters", "deletePost", "muteUser", "unmuteUser", "blockUser",
        "unblockUser", "homeTimeline", "homeTimelineLatest", "likers",
        "userProfilesByIds", "userSuperFollowers", "listById",
        "userReplies", "userReposts",
        "userHighlights", "userArticles", "blockedUsers", "mutedUsers",
        "bookmarksSearch",
        "notificationTimeline",
        "aboutProfile", "searchTypeahead", "incomingFollowRequests",
        "acceptFollowRequest", "denyFollowRequest", "cancelFollowRequest",
        "listCreate", "listUpdate", "listDelete", "listMemberAdd", "listMemberRemove",
        "listMute", "listUnmute", "listSubscribe", "listUnsubscribe",
        "listManagement", "suggestedLists", "listMembership",
        "listSubscribers",
        "communitiesTimeline", "rankedCommunitiesTimeline",
        "exploreCommunitiesTimeline", "joinedCommunities", "communityById",
        "communityDetailTimeline", "communityMediaTimeline",
        "communityHashtagSearch", "communitiesSearch", "communityTopics",
        "popularCommunitiesByTopic", "joinCommunity", "leaveCommunity",
        "draftList", "draftCreate", "draftEdit", "draftDelete",
        "scheduledList", "scheduledCreate", "scheduledEdit", "scheduledDelete",
        "createNotePost", "editHistory", "gifTrending", "gifSearch", "searchPlaceName",
        "getMessageReadTimestamps", "muteConversation", "unmuteConversation",
        "getChatThemes", "setChatTheme", "updateConversationTtl", "removeConversationTtl",
        "createXChatInviteLink", "disableGroupInvite",
        "getXChatNumber", "updateXChatNumber", "rotateXChatNumber",
        "emailNotifSettings", "updateEmailNotifSettings", "updateForYouRecs",
        "deleteMessage", "deleteConversation", "removeFromGroup", "resetPasscode",
        "articleEntitiesSlice", "articleCreateDraft", "articleById",
        "articleUpdateTitle", "articleUpdateContent", "articleUpdateCover",
        "articlePublish", "articleUnpublish", "articleDelete",
        "archiveConversation", "unarchiveConversation", "pinPost", "unpinPost",
        "postHighlightsAdd", "postHighlightsDelete", "isPostHighlighted",
        "bookmarkAllDelete", "listPutBannerMedia", "listDeleteBannerMedia",
        "followRetweets", "unfollowRetweets", "userProfilePhotos", "userProfileVideos",
        "aiTrendById", "topicPage", "profileAnalytics",
        "bookmarkCollections", "createBookmarkCollection", "updateBookmarkCollection",
        "deleteBookmarkCollection", "addToBookmarkCollection", "bookmarkCollectionTimeline",
        "sportsHubBySport",
        "dislikePost", "undoDislikePost", "userProfileLive", "unsyncedDrafts",
        "notificationDetail", "pinnableTimelines", "pinnedTimelines", "updatePinnedTimelines",
        "bookmarkCollectionTweetDelete", "sendUrtFeedback", "dangerousLinkDomains",
        "groupInviteDetails", "requestToJoinGroup", "redeemXChatInviteLink",
        "twoFactorAuthSettings", "getPasskeys",
    )
    if (specKeys.size != specKeys.toSet().size || specKeys.toSet() != expectedKeys.toSet()) {
        throw PatchException(
            "GraphQL packed spec mismatch: keys=$specKeys expected=$expectedKeys"
        )
    }
    println("[twitter] GraphQL operations resolved (${specKeys.size} entries)")
    return packedSpec
}

private fun findUniqueQueryClass(operationName: String, adapterTypes: Set<String>): String {
    val matches = mutableListOf<String>()
    classDefForEach { classDef ->
        // Operation classes with generated adapter fields; wrappers delegate to them.
        val hasAdapterField = classDef.fields.any { it.type in adapterTypes }
        if (!hasAdapterField) return@classDefForEach
        val hit = classDef.methods.any { method ->
            method.name == "name" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Ljava/lang/String;" &&
                method.hasExactString(operationName)
        }
        if (hit) matches += classDef.type
    }
    if (matches.size != 1) {
        throw PatchException(
            "found ${matches.size} Apollo Query class(es) for \"$operationName\", expected exactly 1"
        )
    }
    return matches.single()
}

private fun findUniqueTypeClass(
    label: String,
    predicate: (com.android.tools.smali.dexlib2.iface.ClassDef) -> Boolean,
): String {
    val matches = mutableListOf<String>()
    classDefForEach { classDef ->
        if (predicate(classDef)) matches += classDef.type
    }
    if (matches.size != 1) {
        throw PatchException(
            "found ${matches.size} GraphQL type class(es) for \"$label\", expected exactly 1"
        )
    }
    return matches.single()
}

private fun descriptorToClassName(descriptor: String): String {
    return descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
}

private fun installXChatHooks(): String {
    // Resolves XChat graph and hooks dm_entry writes.
    val dmEntryQueriesDesc = findUniqueTypeClass("dmEntryQueries") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/") &&
            classDef.methods.any { method ->
                method.hasDmEntryInsertString()
            }
    }
    val dmEntryClass = mutableClassDefByOrNull(dmEntryQueriesDesc)
        ?: throw PatchException("DM entry queries class $dmEntryQueriesDesc vanished during scan")
    val insertMethods = dmEntryClass.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.hasDmEntryInsertString()
    }
    if (insertMethods.size != 1) {
        throw PatchException(
            "found ${insertMethods.size} dm_entry insert method(s) in $dmEntryQueriesDesc, expected 1"
        )
    }
    val insertMethod = insertMethods.single()
    val insns = insertMethod.instructions
    // Hook boxed Long post-commit returns.
    val commitReturnIndices = insns.indices.filter { index ->
        if (insns[index].opcode != Opcode.RETURN_OBJECT) return@filter false
        val lookbackStart = maxOf(0, index - 6)
        (lookbackStart until index).any { prevIdx ->
            val ref = (insns[prevIdx] as? ReferenceInstruction)?.reference
            ref != null && ref.toString().let { s ->
                s.startsWith("Ljava/lang/Long;-><init>(") ||
                    s.startsWith("Ljava/lang/Long;->valueOf(")
            }
        }
    }.sortedDescending()
    if (commitReturnIndices.isEmpty()) {
        throw PatchException(
            "dm_entry insert method in $dmEntryQueriesDesc has no post-commit Long return instruction"
        )
    }
    for (retIdx in commitReturnIndices) {
        insertMethod.addInstructions(
            retIdx,
            "invoke-static {}, $HARPY_ENTRY->onDmEntryWritten()V",
        )
    }
    println(
        "[twitter] XChat dm_entry write hook wired in $dmEntryQueriesDesc->${insertMethod.name} " +
            "(${commitReturnIndices.size} post-commit return(s))"
    )

    val sendHandlerDesc = findUniqueTypeClass("xchatSendHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.methods.any {
                it.hasStrings("MessageSendHandler.compressAndCopy shouldProcess=")
            }
    }
    val syncControllerDesc = findUniqueTypeClass("xchatSyncController") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.methods.any {
                it.hasStrings("user clicked on Closed connection state, let's try again now")
            }
    }
    val lastSeenHandlerDesc = findUniqueTypeClass("xchatLastSeenHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.methods.any { it.hasStrings("XWS-LastSeenHndlr", "sending lastSeen ") }
    }
    val mediaResolverDesc = findUniqueTypeClass("xchatMediaResolver") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/repository/") &&
            classDef.methods.any { it.hasStrings("resolveMediaImmediately ") }
    }
    val sendTextParamsDesc = findUniqueTypeClass("xchatSendTextParams") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any { it.name == "toString" && it.hasStrings("Text(convId=", ", sentFrom=") }
    }
    val sendAttachmentParamsDesc = findUniqueTypeClass("xchatSendAttachmentParams") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("AttachmentOnly(convId=", ", sentFrom=")
            }
    }
    val sentFromEnumDesc = findUniqueTypeClass("xchatSentFromEnum") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.fields.any { it.name == "ConversationScreenComposer" }
    }
    val convIdCompanionDesc = findUniqueTypeClass("xchatConvIdCompanion") { classDef ->
        classDef.type.startsWith("Lcom/x/models/dm/") &&
            classDef.methods.any { it.hasStrings("Invalid convId ") }
    }
    val pendingMediaDesc = findUniqueTypeClass("xchatPendingMedia") { classDef ->
        classDef.type.startsWith("Lcom/x/models/dm/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("Pending(attachmentId=", ", localUri=")
            }
    }
    val mediaTypeEnumDesc = findUniqueTypeClass("xchatMediaTypeEnum") { classDef ->
        classDef.type.startsWith("Lcom/x/models/dm/") &&
            classDef.fields.any { it.name == "GifAsVideo" } &&
            classDef.fields.any { it.name == "Image" }
    }
    val decryptSpecDesc = findUniqueTypeClass("xchatDecryptSpec") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("AttachmentKeyDecryptSpec(sender=")
            }
    }
    val needsResolvingDesc = findUniqueTypeClass("xchatNeedsResolving") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("AttachmentNeedsResolving(url=")
            }
    }
    val trustStateEnumDesc = findUniqueTypeClass("xchatTrustStateEnum") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.fields.any { it.name == "Trusted" } &&
            classDef.fields.any { it.name == "RequestReceived" }
    }
    val keypairManagerDesc = findUniqueTypeClass("xchatKeypairManager") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.methods.any { it.hasStrings("NoJuiceboxTokens on latest v") }
    }
    // Shared safety-number handler anchor.
    val syncKindEnumDesc = findUniqueTypeClass("xchatSyncKindEnum") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/job/") &&
            classDef.fields.any { it.name == "VerifiedUsers" } &&
            classDef.fields.any { it.name == "Pins" } &&
            classDef.fields.any { it.name == "Nicknames" } &&
            classDef.fields.any { it.name == "Full" }
    }
    val safetyNumberHandlerDesc = findUniqueTypeClass("xchatSafetyNumberHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    insn is ReferenceInstruction &&
                        (insn.reference as? FieldReference)?.let { ref ->
                            ref.definingClass == syncKindEnumDesc && ref.name == "VerifiedUsers"
                        } == true
                } == true
            }
    }
    val callingNavigatorDesc = findUniqueTypeClass("xchatCallingNavigator") { classDef ->
        classDef.type.startsWith("Lcom/x/calling/navigator/") &&
            classDef.methods.any { it.hasStrings("startCall: 1:1 call, useXCall=") }
    }
    val needsProcessingAttachmentDesc = findUniqueTypeClass("xchatNeedsProcessingAttachment") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("NeedsProcessing(unprocessed=")
            }
    }
    val needsProcessingClass = mutableClassDefByOrNull(needsProcessingAttachmentDesc)
        ?: throw PatchException("NeedsProcessing class $needsProcessingAttachmentDesc vanished during scan")
    val needsProcessingCtor = needsProcessingClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size == 1
    } ?: throw PatchException(
        "expected exactly one 1-arg <init> on $needsProcessingAttachmentDesc"
    )
    val unprocessedMediaDesc = needsProcessingCtor.parameterTypes[0].toString()
    val unprocessedMediaClass = mutableClassDefByOrNull(unprocessedMediaDesc)
        ?: throw PatchException("Unprocessed media class $unprocessedMediaDesc vanished during scan")
    val unprocessedCtor = unprocessedMediaClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size == 2
    } ?: throw PatchException(
        "expected exactly one 2-arg <init> on $unprocessedMediaDesc"
    )
    val attachmentIdDesc = unprocessedCtor.parameterTypes[1].toString()
    val mediaImageDesc = findUniqueTypeClass("xchatMediaImage") { classDef ->
        classDef.type.startsWith("Lcom/x/models/media/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("photoEdit=", "allowGrokModifications=")
            }
    }
    val mediaGifDesc = findUniqueTypeClass("xchatMediaGif") { classDef ->
        classDef.type.startsWith("Lcom/x/models/media/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("MediaAttachmentGif(id=")
            }
    }
    val mediaVideoDesc = findUniqueTypeClass("xchatMediaVideo") { classDef ->
        classDef.type.startsWith("Lcom/x/models/media/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("editSessionId=", "clipsSource=")
            }
    }
    val mediaDimensionDesc = findUniqueTypeClass("xchatMediaDimension") { classDef ->
        classDef.type.startsWith("Lcom/x/models/media/") &&
            classDef.methods.any {
                it.name == "toString" && it.hasStrings("Dimension(width=", ", height=")
            }
    }
    val mediaImageClass = mutableClassDefByOrNull(mediaImageDesc)
        ?: throw PatchException("Media image class $mediaImageDesc vanished during scan")
    val mediaImageCtor = mediaImageClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size == 13
    } ?: throw PatchException(
        "expected exactly one 13-arg <init> on $mediaImageDesc"
    )
    val mediaFileSizeDesc = mediaImageCtor.parameterTypes[6].toString()
    val mediaSourceEnumDesc = mediaImageCtor.parameterTypes[8].toString()
    val mediaVideoClass = mutableClassDefByOrNull(mediaVideoDesc)
        ?: throw PatchException("Media video class $mediaVideoDesc vanished during scan")
    val mediaVideoCtor = mediaVideoClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size == 29
    } ?: throw PatchException(
        "expected exactly one 29-arg <init> on $mediaVideoDesc"
    )
    val videoTrimSpecDesc = mediaVideoCtor.parameterTypes[19].toString()

    // XChat mutation handler anchors.
    val messageRequestsRepoDesc = findUniqueTypeClass("xchatMessageRequestsRepo") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/repository/") &&
            classDef.methods.any { it.hasStrings("markSeenPriorityRequests failed") }
    }
    val pinMessageHandlerDesc = findUniqueTypeClass("xchatPinMessageHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.methods.any { it.hasStrings("Pin of ") } &&
            classDef.methods.any { method ->
                method.parameterTypes.size == 5 &&
                    method.parameterTypes[2] == "I" &&
                    method.parameterTypes[3] == "Z" &&
                    isContinuationType(method.parameterTypes[4])
            }
    }
    val unpinMessageHandlerDesc = findUniqueTypeClass("xchatUnpinMessageHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.methods.any { it.hasStrings("Server rejected the unpin of ") }
    }
    val reactionRemoveLambdaDesc = findUniqueTypeClass("xchatReactionRemoveLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.methods.any { it.hasStrings("remove_reaction_failed") }
    }
    val reactionRemoveClass = mutableClassDefByOrNull(reactionRemoveLambdaDesc)
        ?: throw PatchException("Reaction remove lambda $reactionRemoveLambdaDesc vanished during scan")
    val reactionRemoveCtor = reactionRemoveClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size == 6
    } ?: throw PatchException(
        "expected exactly one 6-arg <init> on $reactionRemoveLambdaDesc"
    )
    val reactionHandlerDesc = reactionRemoveCtor.parameterTypes[1].toString()
    val messageRequestsRepoClass = mutableClassDefByOrNull(messageRequestsRepoDesc)
        ?: throw PatchException("Message requests repo $messageRequestsRepoDesc vanished during scan")
    val messageRequestsIfaceDesc = messageRequestsRepoClass.interfaces.singleOrNull { itf ->
        itf.startsWith("Lcom/x/dm/api/")
    } ?: throw PatchException(
        "expected single com.x.dm.api interface on $messageRequestsRepoDesc"
    )
    val unpinClass = mutableClassDefByOrNull(unpinMessageHandlerDesc)
        ?: throw PatchException("Unpin handler $unpinMessageHandlerDesc vanished during scan")
    val unpinExecutorNames = unpinClass.methods.filter { it.hasStrings("unpin ") }
        .map { it.name }.toSet()
    if (unpinExecutorNames.isEmpty()) {
        throw PatchException(
            "no unpin executor method in $unpinMessageHandlerDesc carries the \"unpin \" log anchor"
        )
    }
    val unpinMethod = unpinClass.methods.singleOrNull { method ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[1].startsWith("Lcom/x/models/dm/") &&
            method.parameterTypes[2] == "I" &&
            isContinuationType(method.parameterTypes[3]) &&
            method.implementation?.instructions?.any { insn ->
                insn is ReferenceInstruction &&
                    (insn.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == unpinClass.type && ref.name in unpinExecutorNames
                    } == true
            } == true
    } ?: throw PatchException(
        "expected single 4-arg (convId, seqId, int, Continuation) unpin method on $unpinMessageHandlerDesc"
    )
    val seqIdDesc = unpinMethod.parameterTypes[1].toString()

    val sendTextClass = mutableClassDefByOrNull(sendTextParamsDesc)
        ?: throw PatchException("SendTextParams $sendTextParamsDesc vanished during scan")
    val sendTextCtor = sendTextClass.methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.size >= 6 &&
            method.parameterTypes[2] == "Ljava/lang/String;" &&
            method.parameterTypes[3] == "Ljava/util/List;"
    } ?: throw PatchException(
        "expected SendTextParams ctor on $sendTextParamsDesc"
    )
    val replyMessageItemDesc = sendTextCtor.parameterTypes[4].toString()
    val passcodeCustomTypeDesc = findUniqueTypeClass("xchatPasscodeCustom") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/model/") &&
            classDef.methods.any { it.hasStrings("Custom(pin=") }
    }
    val userMetadataSyncJobDesc = findUniqueTypeClass("xchatUserMetadataSyncJob") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/job/") &&
            classDef.methods.any { it.hasStrings("xchat_partial_user_metadata_writes_enabled") }
    }
    val nicknameHandlerDesc = findUniqueTypeClass("xchatNicknameHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.fields.any { it.type == userMetadataSyncJobDesc } &&
            classDef.methods.any { m ->
                m.parameterTypes.size == 4 &&
                    m.parameterTypes[1] == "Ljava/lang/String;" &&
                    m.parameterTypes[2] == "Ljava/lang/String;" &&
                    isContinuationType(m.parameterTypes[3])
            }
    }
    val pinConvHandlerDesc = findUniqueTypeClass("xchatPinConvHandler") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.type != safetyNumberHandlerDesc &&
            classDef.type != nicknameHandlerDesc &&
            classDef.fields.any { it.type == userMetadataSyncJobDesc } &&
            classDef.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) } == 3
    }
    val editMessageLambdaDesc = findUniqueTypeClass("xchatEditMessageLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/handler/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    insn is ReferenceInstruction &&
                        (insn.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Lcom/x/dmv2/thriftjava/MessageEdit;" &&
                                ref.name == "<init>"
                        } == true
                } == true
            }
    }
    val editMessageLambdaClass = mutableClassDefByOrNull(editMessageLambdaDesc)
        ?: throw PatchException("EditMessageLambda $editMessageLambdaDesc vanished during scan")
    val editMessageCtor = editMessageLambdaClass.methods.singleOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 5 &&
            method.parameterTypes[0] == "Ljava/lang/String;" &&
            method.parameterTypes[1].startsWith("Lcom/x/dms/handler/") &&
            method.parameterTypes[2] == seqIdDesc &&
            method.parameterTypes[3].startsWith("Lcom/x/models/dm/") &&
            isContinuationType(method.parameterTypes[4])
    } ?: throw PatchException("expected 5-arg ctor on $editMessageLambdaDesc")
    val messageEditHandlerDesc = editMessageCtor.parameterTypes[1].toString()

    val createGroupLambdaDesc = findUniqueTypeClass("xchatCreateGroupLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.methods.any { it.hasStrings("create_group_mutation") }
    }
    val createGroupLambdaClass = mutableClassDefByOrNull(createGroupLambdaDesc)
        ?: throw PatchException("CreateGroupLambda $createGroupLambdaDesc vanished during scan")
    val createGroupCtor = createGroupLambdaClass.methods.singleOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 11 &&
            method.parameterTypes[2] == "Ljava/lang/String;" &&
            method.parameterTypes[3].startsWith("Lcom/x/dm/api/") &&
            method.parameterTypes[4].startsWith("Lcom/x/dms/") &&
            isContinuationType(method.parameterTypes[10])
    } ?: throw PatchException("expected 11-arg ctor on $createGroupLambdaDesc")
    val groupTypeEnumDesc = createGroupCtor.parameterTypes[3].toString()
    val groupManagerDesc = createGroupCtor.parameterTypes[4].toString()

    val addMembersLambdaDesc = findUniqueTypeClass("xchatAddMembersLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.methods.any { it.hasStrings("add_group_members_called") }
    }
    val addMembersLambdaClass = mutableClassDefByOrNull(addMembersLambdaDesc)
        ?: throw PatchException("AddMembersLambda $addMembersLambdaDesc vanished during scan")
    val addMembersCtor = addMembersLambdaClass.methods.singleOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 5 &&
            method.parameterTypes[0] == groupManagerDesc &&
            method.parameterTypes[1].startsWith("Lcom/x/dm/api/") &&
            method.parameterTypes[2].startsWith("Lcom/x/models/dm/") &&
            method.parameterTypes[3] == "Ljava/util/Set;" &&
            isContinuationType(method.parameterTypes[4])
    } ?: throw PatchException("expected 5-arg ctor on $addMembersLambdaDesc")
    val addMembersReasonEnumDesc = addMembersCtor.parameterTypes[1].toString()

    val removeMembersLambdaDesc = findUniqueTypeClass("xchatRemoveMembersLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.methods.any { it.hasStrings("remove_from_group_failed") }
    }
    val groupTitleChangeDesc = findUniqueTypeClass("xchatGroupTitleChange") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any { it.hasStrings("NewTitle(title=") }
    }
    val groupDescChangeDesc = findUniqueTypeClass("xchatGroupDescChange") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any { it.hasStrings("NewDescription(description=") }
    }
    val groupTitleIfaceDesc = mutableClassDefByOrNull(groupTitleChangeDesc)?.interfaces?.singleOrNull()
        ?: throw PatchException("expected single interface on $groupTitleChangeDesc")
    val groupDescIfaceDesc = mutableClassDefByOrNull(groupDescChangeDesc)?.interfaces?.singleOrNull()
        ?: throw PatchException("expected single interface on $groupDescChangeDesc")
    val groupTitleRemovedDesc = findUniqueTypeClass("xchatGroupTitleRemoved") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            groupTitleIfaceDesc in classDef.interfaces &&
            classDef.methods.any { it.hasStrings("Removed") }
    }
    val groupDescRemovedDesc = findUniqueTypeClass("xchatGroupDescRemoved") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            groupDescIfaceDesc in classDef.interfaces &&
            classDef.methods.any { it.hasStrings("Removed") }
    }
    val convIdDesc = addMembersCtor.parameterTypes[2].toString()
    val contentUriSourceDesc = findUniqueTypeClass("xchatContentUriSource") { classDef ->
        classDef.type.startsWith("Lcom/x/network/") &&
            classDef.methods.any { it.hasStrings("XWS-AndroidKmpSourceWrapper") }
    }
    val groupAvatarChangeDesc = findUniqueTypeClass("xchatGroupAvatarChange") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            classDef.methods.any { it.name == "toString" && it.hasStrings("NewAvatar(source=") }
    }
    val groupAvatarIfaceDesc = mutableClassDefByOrNull(groupAvatarChangeDesc)?.interfaces?.singleOrNull()
        ?: throw PatchException("expected single interface on $groupAvatarChangeDesc")
    val groupAvatarRemovedDesc = findUniqueTypeClass("xchatGroupAvatarRemoved") { classDef ->
        classDef.type.startsWith("Lcom/x/dm/api/") &&
            groupAvatarIfaceDesc in classDef.interfaces &&
            classDef.methods.any { it.name == "toString" && it.hasStrings("Removed") }
    }
    val groupAdminSettingsLambdaDesc = findUniqueTypeClass("xchatGroupAdminSettingsLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.interfaces.contains("Lkotlin/jvm/functions/Function2;") &&
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes.size == 9 &&
                    method.parameterTypes[0] == groupManagerDesc &&
                    method.parameterTypes[1] == convIdDesc &&
                    method.parameterTypes[2] == "Z" &&
                    method.parameterTypes[3] == "Z" &&
                    method.parameterTypes[4] == "Z" &&
                    method.parameterTypes[5] == "Z" &&
                    method.parameterTypes[6] == "Z" &&
                    method.parameterTypes[7] == "Z" &&
                    isContinuationType(method.parameterTypes[8])
            }
    }
    val groupAdminRoleLambdaDesc = findUniqueTypeClass("xchatGroupAdminRoleLambda") { classDef ->
        classDef.type.startsWith("Lcom/x/dms/") &&
            classDef.superclass == "Lkotlin/coroutines/jvm/internal/SuspendLambda;" &&
            classDef.methods.any { it.hasStrings("add_as_admin_failed") }
    }

    val spec = listOf(
        "sendHandler=${descriptorToClassName(sendHandlerDesc)}",
        "syncController=${descriptorToClassName(syncControllerDesc)}",
        "lastSeenHandler=${descriptorToClassName(lastSeenHandlerDesc)}",
        "mediaResolver=${descriptorToClassName(mediaResolverDesc)}",
        "sendTextParams=${descriptorToClassName(sendTextParamsDesc)}",
        "sendAttachmentParams=${descriptorToClassName(sendAttachmentParamsDesc)}",
        "sentFromEnum=${descriptorToClassName(sentFromEnumDesc)}",
        "convIdCompanion=${descriptorToClassName(convIdCompanionDesc)}",
        "pendingMedia=${descriptorToClassName(pendingMediaDesc)}",
        "mediaTypeEnum=${descriptorToClassName(mediaTypeEnumDesc)}",
        "decryptSpec=${descriptorToClassName(decryptSpecDesc)}",
        "needsResolving=${descriptorToClassName(needsResolvingDesc)}",
        "trustStateEnum=${descriptorToClassName(trustStateEnumDesc)}",
        "keypairManager=${descriptorToClassName(keypairManagerDesc)}",
        "safetyNumberHandler=${descriptorToClassName(safetyNumberHandlerDesc)}",
        "callingNavigator=${descriptorToClassName(callingNavigatorDesc)}",
        "needsProcessingAttachment=${descriptorToClassName(needsProcessingAttachmentDesc)}",
        "unprocessedMedia=${descriptorToClassName(unprocessedMediaDesc)}",
        "attachmentId=${descriptorToClassName(attachmentIdDesc)}",
        "mediaImage=${descriptorToClassName(mediaImageDesc)}",
        "mediaGif=${descriptorToClassName(mediaGifDesc)}",
        "mediaVideo=${descriptorToClassName(mediaVideoDesc)}",
        "mediaDimension=${descriptorToClassName(mediaDimensionDesc)}",
        "mediaFileSize=${descriptorToClassName(mediaFileSizeDesc)}",
        "mediaSourceEnum=${descriptorToClassName(mediaSourceEnumDesc)}",
        "videoTrimSpec=${descriptorToClassName(videoTrimSpecDesc)}",
        "messageRequestsRepo=${descriptorToClassName(messageRequestsRepoDesc)}",
        "messageRequestsInterface=${descriptorToClassName(messageRequestsIfaceDesc)}",
        "pinMessageHandler=${descriptorToClassName(pinMessageHandlerDesc)}",
        "unpinMessageHandler=${descriptorToClassName(unpinMessageHandlerDesc)}",
        "reactionRemoveLambda=${descriptorToClassName(reactionRemoveLambdaDesc)}",
        "reactionHandler=${descriptorToClassName(reactionHandlerDesc)}",
        "seqIdClass=${descriptorToClassName(seqIdDesc)}",
        "replyMessageItem=${descriptorToClassName(replyMessageItemDesc)}",
        "passcodeCustomType=${descriptorToClassName(passcodeCustomTypeDesc)}",
        "userMetadataSyncJob=${descriptorToClassName(userMetadataSyncJobDesc)}",
        "userMetadataSyncType=${descriptorToClassName(syncKindEnumDesc)}",
        "nicknameHandler=${descriptorToClassName(nicknameHandlerDesc)}",
        "pinConvHandler=${descriptorToClassName(pinConvHandlerDesc)}",
        "editMessageLambda=${descriptorToClassName(editMessageLambdaDesc)}",
        "messageEditHandler=${descriptorToClassName(messageEditHandlerDesc)}",
        "createGroupLambda=${descriptorToClassName(createGroupLambdaDesc)}",
        "groupManager=${descriptorToClassName(groupManagerDesc)}",
        "groupTypeEnum=${descriptorToClassName(groupTypeEnumDesc)}",
        "addMembersLambda=${descriptorToClassName(addMembersLambdaDesc)}",
        "addMembersReasonEnum=${descriptorToClassName(addMembersReasonEnumDesc)}",
        "removeMembersLambda=${descriptorToClassName(removeMembersLambdaDesc)}",
        "groupTitleChange=${descriptorToClassName(groupTitleChangeDesc)}",
        "groupDescChange=${descriptorToClassName(groupDescChangeDesc)}",
        "groupTitleRemoved=${descriptorToClassName(groupTitleRemovedDesc)}",
        "groupDescRemoved=${descriptorToClassName(groupDescRemovedDesc)}",
        "contentUriSource=${descriptorToClassName(contentUriSourceDesc)}",
        "groupAvatarChange=${descriptorToClassName(groupAvatarChangeDesc)}",
        "groupAvatarRemoved=${descriptorToClassName(groupAvatarRemovedDesc)}",
        "groupAdminSettingsLambda=${descriptorToClassName(groupAdminSettingsLambdaDesc)}",
        "groupAdminRoleLambda=${descriptorToClassName(groupAdminRoleLambdaDesc)}",
    ).joinToString("|")
    println("[twitter] XChat types resolved (${spec.split('|').size} entries)")
    return spec
}

/** Resolves CreatePost and GraphQL repository classes structurally. */
private fun resolveComposeClassNames(operationInterfaces: Set<String>): Pair<String, String> {
    var createPostType: String? = null
    var createPostCount = 0
    classDefForEach { classDef ->
        if (classDef.interfaces.none { it in operationInterfaces }) return@classDefForEach
        val isCreatePost = classDef.methods.any { method ->
            method.name == "name" && method.hasStrings("CreatePost")
        }
        if (isCreatePost) {
            createPostCount += 1
            createPostType = classDef.type
        }
    }
    if (createPostCount != 1) {
        throw PatchException(
            "found $createPostCount CreatePost operation class(es) implementing " +
                "$operationInterfaces, expected exactly 1"
        )
    }
    val createPostClassType = createPostType!!
    val apolloClientDesc = findUniqueTypeClass("apolloClient") { classDef ->
        classDef.type.startsWith("Lcom/apollo/") &&
            classDef.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) } >= 5 &&
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes.firstOrNull()
                        ?.startsWith("Lcom/apollographql/apollo/network/") == true
            } &&
            classDef.methods.any { method ->
                method.parameterTypes.isEmpty() &&
                    method.returnType.startsWith("Lcom/apollographql/apollo/")
            }
    }
    println("[twitter] Apollo client resolved structurally: $apolloClientDesc")
    val repoClassTypes = mutableListOf<String>()
    classDefForEach { classDef ->
        val hasGraphqlConstructor = classDef.methods.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.firstOrNull() == apolloClientDesc
        }
        val hasExecuteBridge = classDef.methods.any { method ->
            val params = method.parameterTypes
            params.size == 4 &&
                params[0] in operationInterfaces &&
                isContinuationType(params[3])
        }
        if (hasGraphqlConstructor && hasExecuteBridge) repoClassTypes += classDef.type
    }
    if (repoClassTypes.size != 1) {
        throw PatchException(
            "found ${repoClassTypes.size} GraphQL repository class(es) taking $apolloClientDesc " +
                "with an operation execute method, expected exactly 1"
        )
    }
    val repoClassDesc = repoClassTypes.single()
    println("[twitter] CreatePost + GraphQL repository resolved: $createPostClassType, $repoClassDesc")
    return descriptorToClassName(createPostClassType) to descriptorToClassName(repoClassDesc)
}

/** Writes host class specs to assets/harpy_host_spec.txt. */
private fun installHostSpecAsset(
    createPostClassName: String,
    graphqlRepoClassName: String,
    graphqlSpec: String,
    xchatSpec: String,
) {
    val entries = listOf(
        "createPost" to createPostClassName,
        "graphqlRepo" to graphqlRepoClassName,
        "graphql" to graphqlSpec,
        "xchat" to xchatSpec,
    )
    for ((key, value) in entries) {
        if (value.isBlank() || value.contains('\n') || value.contains('\r')) {
            throw PatchException("invalid host spec entry \"$key\": empty or multiline")
        }
    }
    val content = entries.joinToString("\n") { (key, value) -> "$key=$value" } + "\n"
    val bytes = content.toByteArray(Charsets.UTF_8)
    val destination = resourceFile(HOST_SPEC_ASSET, false)
    destination.parentFile?.mkdirs()
    destination.writeBytes(bytes)
    if (!destination.isFile || destination.length() != bytes.size.toLong()) {
        throw PatchException(
            "failed to stage host spec asset \"$HOST_SPEC_ASSET\" " +
                "(staged ${destination.length()} of ${bytes.size} bytes)"
        )
    }
    println("[twitter] Harpy host spec asset staged into $HOST_SPEC_ASSET (${bytes.size} bytes)")
}

/** Raises host minSdk to 31. */
private fun installMinSdk31() {
    resourceXml(MANIFEST).use { manifest ->
        val root = manifest.root
        if (root.tag != "manifest") {
            throw PatchException("$MANIFEST has root element \"${root.tag}\", expected \"manifest\"")
        }
        val usesSdks = manifest.elements("uses-sdk").toList()
        if (usesSdks.size != 1) {
            throw PatchException("found ${usesSdks.size} <uses-sdk> elements, expected exactly 1")
        }
        usesSdks.single().setAttribute("android:minSdkVersion", "31")
        println("[twitter] manifest: minSdkVersion raised to 31 (targetSdk unchanged)")
    }
}

private val FONT_FILES = listOf(
    "Comfortaa-Bold.ttf",
    "Comfortaa-Light.ttf",
    "Comfortaa-Regular.ttf",
    "NotoSans-Bold.ttf",
    "NotoSans-Regular.ttf",
    "OpenSans-Bold.ttf",
    "OpenSans-Light.ttf",
    "OpenSans-Regular.ttf",
)

private val I18N_FILES = listOf(
    "en-US.json",
    "zh-CN.json",
    "zh-TW.json",
    "zh-HK.json",
    "ja.json",
    "ko.json",
    "es.json",
    "pt-BR.json",
    "ru.json",
    "de.json",
    "fr.json",
    "id.json",
    "tr.json",
    "vi.json",
    "th.json",
    "pl.json",
    "it.json",
    "uk.json",
)

private const val LOGO_SOURCE_NAME = "harpy_icon_foreground_xxxhdpi.png"
private const val AVATAR_SOURCE_NAME = "hsi_avatar.png"

/** Stages bundled localization JSON files into host assets/harpy_i18n/. */
private fun installI18nAssets() {
    for (fileName in I18N_FILES) {
        val bytes = inputStreamFromBundledResource("harpy_i18n", fileName)?.use { it.readBytes() }
            ?: throw PatchException(
                "bundled i18n resource \"harpy_i18n/$fileName\" is missing from the patch bundle"
            )
        val destination = resourceFile("assets/harpy_i18n/$fileName", false)
        destination.parentFile?.mkdirs()
        destination.writeBytes(bytes)
        if (!destination.isFile || destination.length() != bytes.size.toLong()) {
            throw PatchException(
                "failed to stage i18n asset \"$fileName\" " +
                    "(staged ${destination.length()} of ${bytes.size} bytes)"
            )
        }
    }
    println("[twitter] Harpy i18n assets staged into assets/harpy_i18n/")
}

/** Stages the bundled Harpy logo into host assets for Setup and About pages. */
private fun installLogoAsset() {
    val bytes = inputStreamFromBundledResource("harpy_icon", LOGO_SOURCE_NAME)
        ?.use { it.readBytes() }
        ?: throw PatchException(
            "bundled icon resource \"harpy_icon/$LOGO_SOURCE_NAME\" is missing from the patch bundle"
        )
    val destination = resourceFile("assets/harpy_icon.png", false)
    destination.parentFile?.mkdirs()
    destination.writeBytes(bytes)
    if (!destination.isFile || destination.length() != bytes.size.toLong()) {
        throw PatchException(
            "failed to stage logo asset \"$LOGO_SOURCE_NAME\" " +
                "(staged ${destination.length()} of ${bytes.size} bytes)"
        )
    }
    println("[twitter] Harpy logo asset staged into assets/harpy_icon.png")

    val avatarBytes = inputStreamFromBundledResource("harpy_icon", AVATAR_SOURCE_NAME)
        ?.use { it.readBytes() }
        ?: throw PatchException(
            "bundled avatar resource \"harpy_icon/$AVATAR_SOURCE_NAME\" is missing from the patch bundle"
        )
    val avatarDestination = resourceFile("assets/hsi_avatar.png", false)
    avatarDestination.parentFile?.mkdirs()
    avatarDestination.writeBytes(avatarBytes)
    if (!avatarDestination.isFile || avatarDestination.length() != avatarBytes.size.toLong()) {
        throw PatchException(
            "failed to stage avatar asset \"$AVATAR_SOURCE_NAME\" " +
                "(staged ${avatarDestination.length()} of ${avatarBytes.size} bytes)"
        )
    }
    println("[twitter] preview avatar asset staged into assets/hsi_avatar.png")
}

/** Stages bundled fonts into host assets. */
private fun installFonts() {
    for (fileName in FONT_FILES) {
        val bytes = inputStreamFromBundledResource("harpy_fonts", fileName)?.use { it.readBytes() }
            ?: throw PatchException(
                "bundled font resource \"harpy_fonts/$fileName\" is missing from the patch bundle"
            )
        val destination = resourceFile("assets/harpy_fonts/$fileName", false)
        destination.parentFile?.mkdirs()
        destination.writeBytes(bytes)
        if (!destination.isFile || destination.length() != bytes.size.toLong()) {
            throw PatchException(
                "failed to stage font asset \"$fileName\" " +
                    "(staged ${destination.length()} of ${bytes.size} bytes)"
            )
        }
    }
    println("[twitter] Harpy fonts staged into assets/harpy_fonts/")
}

private fun findSuperOrThisInitIndex(
    classType: String,
    superType: String?,
    constructor: MutableMethod,
): Int {
    return constructor.instructions.indices.firstOrNull { index ->
        val instr = constructor.instructions[index]
        if (instr.opcode != Opcode.INVOKE_DIRECT) return@firstOrNull false
        val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@firstOrNull false
        ref.name == "<init>" && (ref.definingClass == superType || ref.definingClass == classType)
    } ?: throw PatchException(
        "$classType constructor has no super/this <init> call to capture after"
    )
}

private fun Method.hasStrings(vararg values: String): Boolean {
    val strings = implementation?.instructions?.mapNotNull { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: return false
    return values.all { value -> strings.any { it.contains(value) } }
}

private fun Method.hasExactString(value: String): Boolean {
    return implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true
}

/** Matches the dm_entry insert statement across host builds. */
private fun Method.hasDmEntryInsertString(): Boolean {
    return implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
            ?.startsWith("INSERT INTO dm_entry (") == true
    } == true
}

/** Stages the bundled Harpy launcher icon layers and adaptive-icon descriptor. */
private fun installIconResources() {
    for (density in ICON_DENSITIES) {
        for (role in listOf("foreground", "monochrome", "background")) {
            val sourceName = "harpy_icon_${role}_${density}.png"
            val bytes = inputStreamFromBundledResource("harpy_icon", sourceName)
                ?.use { it.readBytes() }
                ?: throw PatchException(
                    "bundled icon resource \"harpy_icon/$sourceName\" is missing from the patch bundle"
                )
            val destination = resourceFile("res/mipmap-$density/harpy_icon_$role.png", false)
            destination.parentFile?.mkdirs()
            destination.writeBytes(bytes)
            if (!destination.isFile || destination.length() != bytes.size.toLong()) {
                throw PatchException(
                    "failed to stage icon layer \"$sourceName\" " +
                        "(staged ${destination.length()} of ${bytes.size} bytes)"
                )
            }
        }
    }

    val iconFile = resourceFile("res/mipmap-anydpi-v26/harpy_icon.xml", false)
    iconFile.parentFile?.mkdirs()
    iconFile.writeText(
        """
        <?xml version="1.0" encoding="utf-8"?>
        <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
            <background android:drawable="@mipmap/harpy_icon_background" />
            <foreground android:drawable="@mipmap/harpy_icon_foreground" />
            <monochrome android:drawable="@mipmap/harpy_icon_monochrome" />
        </adaptive-icon>
        """.trimIndent() + "\n"
    )
    println("[twitter] Harpy icon resources staged (${ICON_DENSITIES.size} densities + adaptive xml)")
}

/** Migrates launcher, shortcuts, URL filters, and branding to HarpyActivity. */
private fun installManifestIdentity(): String {
    var splashThemeName: String? = null
    resourceXml(MANIFEST).use { manifest ->
        val root = manifest.root
        if (root.tag != "manifest") {
            throw PatchException(
                "$MANIFEST has root element \"${root.tag}\", expected \"manifest\""
            )
        }
        val application = manifest.elements("application").firstOrNull()
            ?: throw PatchException("$MANIFEST declares no <application> element")
        application.setAttribute("android:icon", ICON_RESOURCE)
        application.setAttribute("android:roundIcon", ICON_RESOURCE)
        application.setAttribute("android:label", APP_LABEL)
        println("[twitter] manifest: application icon/roundIcon=$ICON_RESOURCE label=$APP_LABEL")

        val mainActivities = application.elements("activity").filter {
            it.attribute("android:name") == MAIN_ACTIVITY_NAME
        }.toList()
        if (mainActivities.size != 1) {
            throw PatchException(
                "found ${mainActivities.size} $MAIN_ACTIVITY_NAME declaration(s) in " +
                    "$MANIFEST, expected exactly 1"
            )
        }
        val mainActivity = mainActivities.single()
        val themeAttr = mainActivity.attribute("android:theme")
            ?: throw PatchException("$MAIN_ACTIVITY_NAME declares no android:theme attribute")
        if (!themeAttr.startsWith("@style/")) {
            throw PatchException(
                "$MAIN_ACTIVITY_NAME android:theme=\"$themeAttr\" is not a @style/ reference"
            )
        }
        splashThemeName = themeAttr.removePrefix("@style/")

        val filtersSnapshot = mainActivity.elements("intent-filter").toList()
        var removedLauncherCount = 0
        var removedViewCount = 0
        for (filter in filtersSnapshot) {
            val actions = filter.elements("action").mapNotNull { it.attribute("android:name") }
            val categories = filter.elements("category").mapNotNull { it.attribute("android:name") }
            val isLauncher = "android.intent.action.MAIN" in actions &&
                "android.intent.category.LAUNCHER" in categories
            if (isLauncher) {
                filter.remove()
                removedLauncherCount++
                continue
            }
            if ("android.intent.action.VIEW" in actions) {
                val hosts = filter.elements("data").mapNotNull { it.attribute("android:host") }
                val schemes = filter.elements("data").mapNotNull { it.attribute("android:scheme") }
                val isWebTwitterFilter = hosts.any { h ->
                    h == "twitter.com" || h == "www.twitter.com" || h == "mobile.twitter.com" ||
                        h == "m.twitter.com" || h == "x.com" || h == "www.x.com" ||
                        h == "mobile.x.com" || h == "m.x.com" || h == "t.co"
                }
                val isCustomSchemeFilter = schemes.any { s -> s == "x" || s == "twitter" }
                if (isWebTwitterFilter || isCustomSchemeFilter) {
                    filter.remove()
                    removedViewCount++
                }
            }
        }
        if (removedLauncherCount != 1) {
            throw PatchException(
                "removed $removedLauncherCount LAUNCHER filter(s) from $MAIN_ACTIVITY_NAME, expected exactly 1"
            )
        }
        if (removedViewCount < 2) {
            throw PatchException(
                "removed $removedViewCount VIEW filter(s) from $MAIN_ACTIVITY_NAME, expected at least 2"
            )
        }
        println(
            "[twitter] manifest: stripped $removedLauncherCount LAUNCHER and $removedViewCount " +
                "VIEW filter(s) from $MAIN_ACTIVITY_NAME"
        )

        val shortcutMetas = mainActivity.elements("meta-data").filter {
            it.attribute("android:name") == "android.app.shortcuts"
        }.toList()
        if (shortcutMetas.size != 1) {
            throw PatchException(
                "found ${shortcutMetas.size} android.app.shortcuts meta-data on " +
                    "$MAIN_ACTIVITY_NAME, expected exactly 1"
            )
        }
        val shortcutsResource = shortcutMetas.single().attribute("android:resource")
            ?: throw PatchException("android.app.shortcuts meta-data missing android:resource")
        shortcutMetas.single().remove()

        val iconAliases = application.elements("activity-alias").filter { alias ->
            alias.attribute("android:targetActivity") == MAIN_ACTIVITY_NAME &&
                alias.attribute("android:name")?.startsWith(APPICON_ALIAS_PREFIX) == true
        }.toList()
        for (alias in iconAliases) {
            alias.remove()
        }
        println("[twitter] manifest: removed ${iconAliases.size} $APPICON_ALIAS_PREFIX* alias(es)")

        // Reorder share aliases after HarpyActivity.
        data class ShareFilterSnap(
            val label: String?,
            val actions: List<String>,
            val categories: List<String>,
            val dataAttrs: List<Map<String, String>>,
        )
        data class ShareMetaSnap(
            val name: String?,
            val value: String?,
            val resource: String?,
        )
        data class ShareAliasSnap(
            val attrs: Map<String, String>,
            val filters: List<ShareFilterSnap>,
            val metas: List<ShareMetaSnap>,
        )
        val shareAliasNodes = application.elements("activity-alias").filter { alias ->
            alias.attribute("android:targetActivity") == MAIN_ACTIVITY_NAME &&
                alias.elements("intent-filter").any { filter ->
                    filter.elements("action").any { act ->
                        val name = act.attribute("android:name")
                        name == "android.intent.action.SEND" ||
                            name == "android.intent.action.SEND_MULTIPLE"
                    }
                }
        }.toList()
        if (shareAliasNodes.isEmpty()) {
            throw PatchException(
                "found 0 SEND/SEND_MULTIPLE activity-alias targeting $MAIN_ACTIVITY_NAME in $MANIFEST"
            )
        }
        val shareAliasSnaps = shareAliasNodes.map { alias ->
            val attrs = linkedMapOf<String, String>()
            for (attrName in listOf(
                "android:name",
                "android:label",
                "android:enabled",
                "android:exported",
                "android:icon",
                "android:roundIcon",
            )) {
                val value = alias.attribute(attrName)
                if (value != null) attrs[attrName] = value
            }
            val filters = alias.elements("intent-filter").map { filter ->
                val dataAttrs = filter.elements("data").map { dataNode ->
                    val dm = linkedMapOf<String, String>()
                    for (da in listOf(
                        "android:mimeType",
                        "android:scheme",
                        "android:host",
                        "android:path",
                        "android:pathPattern",
                    )) {
                        val v = dataNode.attribute(da)
                        if (v != null) dm[da] = v
                    }
                    dm
                }.toList()
                ShareFilterSnap(
                    label = filter.attribute("android:label"),
                    actions = filter.elements("action").mapNotNull { it.attribute("android:name") }.toList(),
                    categories = filter.elements("category").mapNotNull { it.attribute("android:name") }.toList(),
                    dataAttrs = dataAttrs,
                )
            }.toList()
            val metas = alias.elements("meta-data").map { meta ->
                ShareMetaSnap(
                    name = meta.attribute("android:name"),
                    value = meta.attribute("android:value"),
                    resource = meta.attribute("android:resource"),
                )
            }.toList()
            ShareAliasSnap(attrs = attrs, filters = filters, metas = metas)
        }
        for (alias in shareAliasNodes) {
            alias.remove()
        }

        if (application.elements("activity").any { it.attribute("android:name") == HARPY_ACTIVITY }) {
            throw PatchException("$MANIFEST already declares $HARPY_ACTIVITY")
        }
        application.appendChild("activity") {
            setAttribute("android:name", HARPY_ACTIVITY)
            setAttribute("android:exported", "true")
            setAttribute("android:theme", HARPY_LAUNCH_THEME_REF)
            setAttribute("android:launchMode", "singleTask")
            setAttribute("android:windowSoftInputMode", "adjustResize")
            // Disable predictive back; the shell handles back.
            setAttribute("android:enableOnBackInvokedCallback", "false")
            setAttribute(
                "android:configChanges",
                "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|keyboard|uiMode",
            )
            appendChild("intent-filter") {
                appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
            }
            appendChild("meta-data") {
                setAttribute("android:name", "android.app.shortcuts")
                setAttribute("android:resource", shortcutsResource)
            }
            appendChild("intent-filter") {
                setAttribute("android:autoVerify", "true")
                appendChild("action") { setAttribute("android:name", "android.intent.action.VIEW") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.BROWSABLE") }
                appendChild("data") { setAttribute("android:scheme", "http") }
                appendChild("data") { setAttribute("android:scheme", "https") }
                for (host in listOf(
                    "twitter.com",
                    "www.twitter.com",
                    "mobile.twitter.com",
                    "m.twitter.com",
                    "x.com",
                    "www.x.com",
                    "mobile.x.com",
                    "m.x.com",
                    "t.co",
                )) {
                    appendChild("data") { setAttribute("android:host", host) }
                }
            }
            appendChild("intent-filter") {
                appendChild("action") { setAttribute("android:name", "android.intent.action.VIEW") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.BROWSABLE") }
                appendChild("data") { setAttribute("android:scheme", "x") }
                appendChild("data") { setAttribute("android:scheme", "twitter") }
            }
        }
        println("[twitter] manifest: added first-class launcher activity $HARPY_ACTIVITY")

        for (snap in shareAliasSnaps) {
            application.appendChild("activity-alias") {
                for ((k, v) in snap.attrs) {
                    setAttribute(k, v)
                }
                setAttribute("android:targetActivity", HARPY_ACTIVITY)
                for (filter in snap.filters) {
                    appendChild("intent-filter") {
                        if (filter.label != null) setAttribute("android:label", filter.label)
                        for (act in filter.actions) {
                            appendChild("action") { setAttribute("android:name", act) }
                        }
                        for (cat in filter.categories) {
                            appendChild("category") { setAttribute("android:name", cat) }
                        }
                        for (dm in filter.dataAttrs) {
                            appendChild("data") {
                                for ((dk, dv) in dm) {
                                    setAttribute(dk, dv)
                                }
                            }
                        }
                    }
                }
                for (meta in snap.metas) {
                    appendChild("meta-data") {
                        if (meta.name != null) setAttribute("android:name", meta.name)
                        if (meta.value != null) setAttribute("android:value", meta.value)
                        if (meta.resource != null) setAttribute("android:resource", meta.resource)
                    }
                }
            }
        }
        println("[twitter] manifest: repointed ${shareAliasSnaps.size} share activity-alias(es) to $HARPY_ACTIVITY")

        if (application.elements("activity").none {
                it.attribute("android:name") == MEDIA_VIEWER_ACTIVITY
            }
        ) {
            application.appendChild("activity") {
                setAttribute("android:name", MEDIA_VIEWER_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                setAttribute("android:supportsPictureInPicture", "true")
                setAttribute("android:resizeableActivity", "true")
                setAttribute(
                    "android:configChanges",
                    "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|keyboard|uiMode",
                )
            }
            println("[twitter] manifest: added activity $MEDIA_VIEWER_ACTIVITY")
        }
    }
    return splashThemeName!!
}

/** Repoints non-Grok shortcuts to HarpyActivity. */
private fun installShortcuts() {
    var repointedCount = 0
    resourceXml(SHORTCUTS_XML).use { doc ->
        val root = doc.root
        if (root.tag != "shortcuts") {
            throw PatchException(
                "$SHORTCUTS_XML has root element \"${root.tag}\", expected \"shortcuts\""
            )
        }
        for (shortcut in doc.elements("shortcut")) {
            if (shortcut.attribute("android:shortcutId") == "grok") continue
            for (intent in shortcut.elements("intent")) {
                if (intent.attribute("android:targetClass") == MAIN_ACTIVITY_NAME) {
                    intent.setAttribute("android:targetClass", HARPY_ACTIVITY)
                    repointedCount++
                }
            }
        }
    }
    if (repointedCount < 1) {
        throw PatchException("no shortcuts repointed to $HARPY_ACTIVITY in $SHORTCUTS_XML")
    }
    println("[twitter] shortcuts: repointed $repointedCount shortcut(s) to $HARPY_ACTIVITY")
}

/** Updates the stock splash theme and adds Theme.Harpy.Launch. */
private fun installSplashTheme(styleName: String) {
    resourceXml(STYLES_XML).use { styles ->
        val matchingStyles = styles.elements("style").filter {
            it.attribute("name") == styleName
        }.toList()
        if (matchingStyles.size != 1) {
            throw PatchException(
                "found ${matchingStyles.size} <style name=\"$styleName\"> in $STYLES_XML, " +
                    "expected exactly 1"
            )
        }
        val style = matchingStyles.single()
        val updates = mapOf(
            "windowSplashScreenBackground" to SPLASH_BG_COLOR,
            "windowSplashScreenAnimatedIcon" to ICON_RESOURCE,
            "android:windowBackground" to SPLASH_BG_COLOR,
        )
        for ((itemName, itemValue) in updates) {
            val existing = style.elements("item").firstOrNull {
                it.attribute("name") == itemName
            }
            if (existing != null) {
                existing.text = itemValue
            } else {
                style.appendChild("item") {
                    setAttribute("name", itemName)
                    text = itemValue
                }
            }
        }
        if (styles.elements("style").any { it.attribute("name") == HARPY_LAUNCH_THEME_NAME }) {
            throw PatchException("$STYLES_XML already declares <style name=\"$HARPY_LAUNCH_THEME_NAME\">")
        }
        styles.root.appendChild("style") {
            setAttribute("name", HARPY_LAUNCH_THEME_NAME)
            setAttribute("parent", "@android:style/Theme.Material.NoActionBar")
            appendChild("item") {
                setAttribute("name", "android:windowBackground")
                text = SPLASH_BG_COLOR
            }
            appendChild("item") {
                setAttribute("name", "android:windowSplashScreenBackground")
                text = SPLASH_BG_COLOR
            }
            appendChild("item") {
                setAttribute("name", "android:windowSplashScreenAnimatedIcon")
                text = ICON_RESOURCE
            }
        }
        println(
            "[twitter] styles: updated $styleName and added $HARPY_LAUNCH_THEME_NAME " +
                "(bg=$SPLASH_BG_COLOR icon=$ICON_RESOURCE)"
        )
    }
}
