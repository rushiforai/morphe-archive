package io.github.jordanwoodson.patches.rumble.streams

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_INTERFACE
import io.github.jordanwoodson.patches.rumble.shared.fieldGetter
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.videolists.videoListsPatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_DESCRIPTION
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_NAME
import io.github.jordanwoodson.patches.shared.apps.streamFilterSettings
import io.github.jordanwoodson.patches.shared.compose.dtoGetterFingerprint

private const val DTO = "Lcom/rumble/network/dto"
private const val LIST = "Ljava/util/List;"
private const val VIDEO_API = "Lcom/rumble/network/api/VideoApi"
private const val FEED_VIDEOS = "$RUMBLE_INTERFACE->feedVideos($LIST)$LIST"

// My Feed's page of videos and reposts.
private val FollowingFeedFingerprint = dtoGetterFingerprint("$DTO/video/FollowingFeedData;", "items", LIST)

// Rumble's lists of videos don't say which category a video is in, so a hidden category leaves out the category itself:
// from Home's rows, Browse and the categories a category's page recommends.
private val CATEGORY_LISTS = listOf(
    "Home section categories" to dtoGetterFingerprint("$DTO/home/HomeSectionDto;", "categories", LIST),
    "Browse categories" to dtoGetterFingerprint("$DTO/discover/CategoryListData;", "items", LIST),
    "recommended categories" to dtoGetterFingerprint("$DTO/discover/CategoryData;", "items", LIST),
)

// The plain page of videos most of Rumble's older endpoints answer with.
private val VideoPageFingerprint = dtoGetterFingerprint("$DTO/video/VideoData;", "items", LIST)

/** The endpoints behind My Feed and Browse, by the names of VideoApi's methods (a Retrofit interface keeps them). */
private val FEED_CALLS = listOf("fetchLiveVideos", "fetchLiveVideoList", "fetchSubscriptionVideoList", "fetchBattlesVideos")

/**
 * Hide streams. Home, search, categories and related videos already pass through RumbleInterface.videos
 * (videoListsPatch). This adds My Feed, the lists of live streams and battles in Browse and the lists of categories.
 */
@Suppress("unused")
val hideStreamsPatch = bytecodePatch(
    name = STREAM_FILTER_NAME,
    description = STREAM_FILTER_DESCRIPTION,
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, videoListsPatch)

    execute {
        (CATEGORY_LISTS + ("My Feed videos" to FollowingFeedFingerprint)).forEach { (what, fingerprint) ->
            fingerprint.single("$what getter").method.apply {
                val list = fieldGetter("$what getter").value
                addInstructions(1, filter(list))
            }
        }
        filterVideoPages()

        rumbleSettings.add(
            *streamFilterSettings(
                "Covers Home, My Feed, Browse, search and related videos. Rumble doesn't say which category a video in a " +
                    "list is from, so hiding a category only hides its tile.",
            ),
        )
    }
}

private fun filter(list: Int) = """
    invoke-static/range { v$list .. v$list }, $FEED_VIDEOS
    move-result-object v$list
"""

/**
 * The page of videos is also what a channel's own page and your purchases load, so the filter goes where My Feed
 * and Browse read it: in the classes (or their coroutines) that ask one of [FEED_CALLS] for it. The one that also
 * loads single videos is the player for a channel's Shorts, which takes a page with fewer videos than it asked for as
 * the last one.
 */
private fun BytecodePatchContext.filterVideoPages() {
    val getter = VideoPageFingerprint.single("video page getter").originalMethod
    val feeds = mutableMapOf<String, MutableSet<String>>()
    val readers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lcom/rumble/network/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val calls = method.calledMethods()
            FEED_CALLS.filter { feed -> calls.any { it.isApiCall(feed) } }
                .forEach { feeds.getOrPut(it) { mutableSetOf() } += classDef.type.outerClass() }
            if (calls.any { it.reads(getter) }) readers += classDef to method
        }
    }
    val missing = FEED_CALLS.filter { feed ->
        readers.none { (classDef, _) -> classDef.type.outerClass() in feeds[feed].orEmpty() }
    }
    if (missing.isNotEmpty()) throw RUMBLE.error("nothing reads the videos of $missing")
    val owners = feeds.values.flatten().toSet()

    readers.filter { (classDef, _) -> classDef.type.outerClass() in owners && !classDef.loadsSingleVideos() }
        .sortedBy { (classDef, method) -> classDef.type + method.name }
        .forEachIndexed { number, (classDef, method) ->
            Locators.record("rumble.stream_filter.feed_${number + 1}", method)
            mutableClassDefBy(classDef).methods.single {
                it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
            }.filterReads(getter)
        }
}

private fun MutableMethod.filterReads(getter: Method) {
    val code = implementation!!.instructions.toList()
    code.indices.reversed().forEach { index ->
        val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (call == null || !call.reads(getter)) return@forEach
        val result = code[index + 1]
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw RUMBLE.error("a feed drops the videos it reads")
        requireNoBranchTo(index + 2, "the videos of a feed")
        addInstructions(index + 2, filter((result as OneRegisterInstruction).registerA))
    }
}

private fun ClassDef.loadsSingleVideos() =
    methods.any { method -> method.calledMethods().any { it.isApiCall("fetchVideoDetails") } }

private fun Method.calledMethods(): List<MethodReference> = implementation?.instructions?.toList().orEmpty()
    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

/** A call of VideoApi's [name], with or without Kotlin's default arguments. */
private fun MethodReference.isApiCall(name: String) =
    definingClass.startsWith(VIDEO_API) && (this.name == name || this.name == "$name\$default")

private fun MethodReference.reads(getter: Method) =
    definingClass == getter.definingClass && name == getter.name && parameterTypes.isEmpty() && returnType == LIST

/** The class around a coroutine or lambda ("La/b$c;" is in "La/b"). */
private fun String.outerClass() = removeSuffix(";").substringBefore('$')
