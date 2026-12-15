/*
 * Ported from brosssh's Instagram patches.
 * https://github.com/brosssh/morphe-patches
 */
package app.ahmedyarub.patches.instagram.distractionFree

import app.ahmedyarub.patches.shared.loadedStrings
import app.ahmedyarub.patches.shared.replaceKeyWithBogus
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private val FEED_ITEM_KEYS_TO_BE_HIDDEN = arrayOf(
    "clips_netego",
    "stories_netego",
    "in_feed_survey",
    "bloks_netego",
    "suggested_igd_channels",
    "suggested_top_accounts",
    "suggested_users",
    "suggested_businesses",
    "suggested_hashtags",
    "suggested_producers_v2",
    "suggested_producers",
    "suggested_close_friends",
    "suggested_shops"
)

/**
 * The parser's own methods that compare field names: unsafeParseFromJson and, from 459, the static
 * per-key helpers R8 split it into, (value, parser, fieldName). The serializer takes no field name.
 */
private fun ClassDef.keyParsers(): List<Method> = methods.filter { method ->
    method.name == "unsafeParseFromJson" ||
        (AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.lastOrNull()?.toString() == "Ljava/lang/String;")
}

/**
 * The feed item parser, which compares each JSON field name against these keys. Renaming a key
 * here means the parser never recognises that field, so the item is left without the content it
 * would show.
 *
 * The key set alone is not enough: on 448 it also matches the item's JSON serializer (A00, which
 * writes the same keys back out) and the feed-item-type enum's initialiser. The serializer comes
 * first in the dex, so an unnamed fingerprint rewrote it and the patch changed nothing a user sees.
 *
 * On 449 some keys are pooled (in_feed_survey, suggested_businesses and suggested_hashtags),
 * so they are looked for among the strings the method loads, not its const-strings. The
 * calling patch must depend on stringPoolsPatch. On 459 some keys moved into per-key helpers.
 */
private object FeedItemParseFromJsonFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    returnType = "Ljava/lang/Object;",
    custom = { _, classDef ->
        classDef.keyParsers().flatMap { it.loadedStrings }.containsAll(FEED_ITEM_KEYS_TO_BE_HIDDEN.asList())
    },
)

context(context: BytecodePatchContext)
fun hideSuggestedReelsPatch() {
    val parser = context.mutableClassDefBy(FeedItemParseFromJsonFingerprint.classDef)
    val methods = parser.methods.filter { it in parser.keyParsers() }
    FEED_ITEM_KEYS_TO_BE_HIDDEN.forEach { key ->
        methods.filter { key in it.loadedStrings }
            .ifEmpty { throw PatchException("The feed item parser does not compare $key") }
            .forEach { it.replaceKeyWithBogus(key) }
    }
}
