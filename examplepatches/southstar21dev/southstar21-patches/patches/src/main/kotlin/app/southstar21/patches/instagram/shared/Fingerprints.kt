package app.southstar21.patches.instagram.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Lifecycle methods of InstagramMainActivity are mostly obfuscated wrappers,
 * but onWindowFocusChanged is a real override. It runs once the main layout has been
 * inflated and again after the activity is recreated, so patches that need the main
 * activity's views can hook it.
 */
internal object MainActivityWindowFocusFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/mainactivity/InstagramMainActivity;",
    name = "onWindowFocusChanged",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
)

/**
 * InstagramMainActivity's constructor. onCreate and the other early lifecycle methods aren't
 * overridden under their real names, but the constructor always is. It runs before the
 * activity is created, early enough for patches to set themselves up before the first frame
 * (onWindowFocusChanged only comes once that frame is already on screen).
 */
internal object MainActivityConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/mainactivity/InstagramMainActivity;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(),
)

private const val SETTINGS_SCREEN_VIEW_MODEL = "Lcom/instagram/settings2/core/viewmodel/SettingsScreenViewModel;"

/**
 * onCreateView of Instagram's settings screen fragment, the one that shows Settings and activity
 * and the screens opened from it. Its class is obfuscated, but it is the only fragment with a
 * static getter for its own SettingsScreenViewModel, a class Instagram keeps the name of.
 */
internal object SettingsScreenCreateViewFingerprint : Fingerprint(
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == SETTINGS_SCREEN_VIEW_MODEL &&
                method.parameterTypes.map(Any::toString) == listOf(classDef.type)
        }
    },
)

/**
 * Whether a class is extension code (ours, or another patch set's), never Instagram's own. Scans
 * of the whole dex skip these: the extension holds the same literals and references on purpose.
 */
internal fun isOwnCode(type: String): Boolean = type.startsWith("Lapp/")

/**
 * FeedItem's getter for its type (MEDIA, AD, CLIPS_NETEGO, ...), which names the missing
 * field when it throws. FeedItem is the class with a ClipsNetego field ("Suggested reels").
 */
internal object FeedItemTypeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    strings = listOf("feedItemType"),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/instagram/api/schemas/ClipsNetego;" }
    },
)

/** FeedItem's no-argument getters' return types that are Instagram's own classes. */
private fun feedItemModelTypes(): Set<String> = FeedItemTypeFingerprint.originalClassDef.methods
    .filter { method ->
        method.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value) &&
            method.parameterTypes.isEmpty() &&
            method.returnType.startsWith("L") && !method.returnType.startsWith("Ljava/")
    }
    .map { it.returnType }
    .toSet()

/**
 * Media's ProductType (FEED, CAROUSEL_CONTAINER, CLIPS, ...), a static reader taking the post.
 *
 * 459 obfuscated the post's class (com.instagram.feed.media.Media before), so this is also how
 * it's found: the one class a FeedItem getter returns that a ProductType reader takes. The reader
 * is final on 459 but not on 460, so only static is asked for.
 */
internal object MediaProductTypeFingerprint : Fingerprint(
    returnType = "Lcom/instagram/model/mediatype/ProductType;",
    parameters = listOf("L"),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.first().toString() in feedItemModelTypes()
    },
)

/** The class of a feed post, as a type descriptor. */
internal fun mediaClass(): String = MediaProductTypeFingerprint.originalMethod.parameterTypes.first().toString()

/**
 * FeedItem's getter for its media, the one that unwraps the content holder: its only
 * `public final ()Media` method.
 *
 * Builds of the same version differ inside it: 386014705 unwraps the content through a static
 * call, 386014775 has that call inlined to an interface call. So only the signature is relied
 * on, and the body only breaks a tie, by calling something else that returns Media.
 */
internal fun feedItemMediaGetter(): Method {
    val media = mediaClass()
    val methods = FeedItemTypeFingerprint.originalClassDef.methods
    val getters = methods.filter { method ->
        method.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value) &&
            method.returnType == media &&
            method.parameterTypes.isEmpty()
    }
    getters.singleOrNull()?.let { return it }

    val unwrapping = getters.filter { method ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.returnType == media
        } == true
    }
    return unwrapping.singleOrNull() ?: throw PatchException(
        "Expected one media getter in FeedItem, found ${getters.size}: " +
            getters.joinToString { it.name } +
            ". Methods returning Media: " +
            methods.filter { it.returnType == media }.joinToString { "${it.name}${it.parameterTypes}" },
    )
}

/** Parses one FeedItem from JSON. Every feed, and the feed cache, goes through it. */
internal object ParseFeedItemFingerprint : Fingerprint(
    classFingerprint = FeedItemTypeFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(name = "parseFromJsonParser"),
    ),
)

internal object ClipsViewerFragmentOnViewCreatedFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("ClipsViewerFragment.onCreate:clipsViewerViewPager"),
    ),
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)
