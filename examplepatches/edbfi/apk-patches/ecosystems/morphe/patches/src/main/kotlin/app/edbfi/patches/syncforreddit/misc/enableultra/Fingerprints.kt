// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.syncforreddit.misc.enableultra

import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.syncforreddit.declaredIn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * `UltraHelper.isUltra()`, the check every Ultra feature calls, holds only a call to the purchase check, which nothing
 * else calls: a public static `()Z` of the same class.
 */
internal object IsUltraFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = declaredIn("UltraHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) && purchaseCheckCalledBy(it) != null },
)

/** `UltraHelper`'s purchase check, [hasPurchase]. */
internal class PurchaseCheckFingerprint(hasPurchase: MethodReference) :
    Fingerprint(
        custom = declaredIn("UltraHelper.java") { isCallTo(hasPurchase, it) },
    )

/** The static `()Z` of the same class [method] calls when that is all it does (call, move-result, return), or null. */
internal fun purchaseCheckCalledBy(method: Method): MethodReference? {
    val code = method.implementation?.instructions?.toList() ?: return null
    if (code.map { it.opcode } != listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN)) return null
    val callee = code[0].getReference<MethodReference>() ?: return null
    return callee.takeIf {
        it.definingClass == method.definingClass && it.name != method.name && it.prototype == "()Z"
    }
}

/** The `()Z` getter of a Firebase Remote Config flag, which reads the flag's [key] from the app's copy. */
internal class RemoteFlagFingerprint(key: String) :
    Fingerprint(
        returnType = "Z",
        parameters = listOf(),
        strings = listOf(key),
        custom = declaredIn("RemoteConfigHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
    )

/**
 * `SearchPreferencesFragment`'s check of a row's key before Settings Search lists it: with Ultra, every key but the
 * `ultra_disabled` promotions.
 */
internal object SearchableKeyFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("ultra_", "ultra_disabled"),
    custom = declaredIn("SearchPreferencesFragment.java") { it.hasFlags(AccessFlags.PRIVATE) },
)

/** Settings Search's reader of one settings screen, which checks each row of the screen and of its categories with [searchable]. */
internal class SearchIndexFingerprint(searchable: MethodReference) :
    Fingerprint(
        returnType = "V",
        parameters = listOf("I", "Ljava/util/ArrayList;"),
        custom = declaredIn("SearchPreferencesFragment.java") { method ->
            method.implementation?.instructions?.any { isCallTo(it.getReference<MethodReference>(), searchable) } == true
        },
    )

/** The two TranslationHelper methods that end a comment's or a post's translation with Sync's "Translated by Google" badge. */
internal object TranslationAttributionFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf(TranslationCredit.LINK),
    custom = declaredIn("TranslationHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/**
 * `CustomBottomSheetDialogFragment.isLive()`, renamed by R8 (`e4`): whether the sheet's dialog shows and it has an
 * activity. Every Sync sheet extends that class; nothing else of it asks whether a dialog shows.
 */
internal object SheetIsLiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = declaredIn("CustomBottomSheetDialogFragment.java") { method ->
        method.hasFlags(AccessFlags.PUBLIC) && !method.hasFlags(AccessFlags.STATIC) &&
            method.implementation?.instructions?.any {
                val reference = it.getReference<MethodReference>()
                reference?.definingClass == "Landroid/app/Dialog;" && reference.name == "isShowing"
            } == true
    },
)

/** Extract text's sheet recognizing the text of the image Glide loaded: a private method taking the bitmap. */
internal object RecognizeBitmapFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/graphics/Bitmap;"),
    custom = declaredIn(EXTRACT_TEXT_SOURCE) { it.hasFlags(AccessFlags.PRIVATE) && !it.hasFlags(AccessFlags.STATIC) },
)

/** Glide's `BaseTarget.onLoadFailed(Drawable)`, renamed by R8 (`f`), which does nothing unless a target overrides it. */
internal object GlideLoadFailedFingerprint : Fingerprint(
    name = "f",
    returnType = "V",
    parameters = listOf("Landroid/graphics/drawable/Drawable;"),
    custom = declaredIn("BaseTarget.java") { it.hasFlags(AccessFlags.PUBLIC) && !it.hasFlags(AccessFlags.STATIC) },
)

/** `Fragment.getView()`, renamed by R8 (`q1`): the only public getter that returns the fragment's view field. */
internal object FragmentViewFingerprint : Fingerprint(
    definingClass = "Landroidx/fragment/app/Fragment;",
    returnType = "Landroid/view/View;",
    parameters = listOf(),
    custom = { method, _ ->
        method.hasFlags(AccessFlags.PUBLIC) && !method.hasFlags(AccessFlags.STATIC) &&
            method.implementation?.instructions?.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT)
    },
)
