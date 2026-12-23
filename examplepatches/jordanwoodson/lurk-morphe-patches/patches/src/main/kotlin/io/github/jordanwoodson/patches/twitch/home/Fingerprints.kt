package io.github.jordanwoodson.patches.twitch.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// Native Home reads its "ShowStoriesShelf" argument while injecting the Home presenter.
internal object HomeStoriesArgumentFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/discovery/feed/tab/Hilt_DiscoveryFeedHomeFragment;",
    strings = listOf("ShowStoriesShelf"),
)

// The Following page renders its sections (live, recommended, continue watching, offline...) in order.
internal object FollowingSectionsFingerprint : Fingerprint(
    strings = listOf("Unsupported section in Following page "),
)

// Native Home's presenter binding its pager and tabs, in the lambda that handles all of its view events.
internal object HomeTabRowFingerprint : Fingerprint(
    name = "invoke", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("discoveryFeedHomePagerAdapter"),
)

internal object ResumeWatchingSectionFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("ResumeWatching(vods="),
)

// The timer of every native list: whether it was never filled or longer ago than the list allows.
internal object ListTimerFingerprint : Fingerprint(
    returnType = "Z", parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/Object;"),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J"),
        methodCall(definingClass = "Ljava/lang/Long;", name = "longValue"),
    ),
)

// Native Home asking its store for a page's session: the one it has or, when that is too old, a new and empty one.
internal object FeedSessionFingerprint : Fingerprint(
    returnType = "L", parameters = listOf("Ltv/twitch/android/models/feed/FeedLocation;", "Z", "Z", "Z"),
    filters = listOf(methodCall(definingClass = "Ljava/util/UUID;", name = "randomUUID")),
)

// Browse's two lists coming to the front. The second is a category's Live Channels too.
internal object BrowseCategoriesStartFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/explore/categorylist/ExploreCategoryListFragment;",
    name = "onStart", returnType = "V", parameters = emptyList(),
)

internal object BrowseStreamsStartFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/explore/streamlist/ExploreStreamsListFragment;",
    name = "onStart", returnType = "V", parameters = emptyList(),
)

// A category's Clips page starting to listen to its filter and its list.
internal object CategoryClipsOpenedFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/explore/category/CategoryClipThumbnailsFragment;",
    name = "onViewCreated",
)

internal const val CATEGORY_VIDEOS = "Ltv/twitch/android/feature/explore/videolist/ExploreSectionedVideoListFragment;"
internal const val CATEGORY_VIDEO_KIND = "Ltv/twitch/android/feature/explore/videolist/ExploreVideoListFragment;"
