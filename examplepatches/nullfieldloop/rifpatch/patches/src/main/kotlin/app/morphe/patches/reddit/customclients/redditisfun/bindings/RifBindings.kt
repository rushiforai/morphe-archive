/*
 * Copyright 2026 wchill.
 *
 * See the included NOTICE file for GPLv3 section 7 terms.
 */

package app.morphe.patches.reddit.customclients.redditisfun.bindings

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val AD_HELPER = "Lcom/andrewshu/android/reddit/ads/AdViewHelper;"
private const val AD_CONTRACT = "Lcom/andrewshu/android/reddit/ads/IAdViewHelper;"
private const val AD_ROW = "Lcom/andrewshu/android/reddit/things/objects/NativeAdThreadThing;"
private const val HOLDER = "Landroidx/recyclerview/widget/RecyclerView\$d0;"

// Obfuscated feed and parser classes of the stock RIF is fun 5.6.22 (free) APK.
private const val FEED = "Le5/e0;"
private const val PARSER = "Lb5/y0;"

private const val ERROR = "Unsupported RIF build. Use an unmodified RIF is fun 5.6.22 (free) APK."

private fun Method.hasPrototype(name: String, parameters: List<String>, returns: String) =
    this.name == name && parameterTypes.map(CharSequence::toString) == parameters && returnType == returns

/**
 * Fails unless [definitions] come from the stock RIF is fun 5.6.22 (free) APK, whose obfuscated
 * class names the RIF patches target. The checks stay valid after other patches rewrite method bodies.
 */
internal fun requireRifFree(definitions: List<ClassDef>) {
    val classes = definitions.associateBy { it.type }
    require(FEED in classes && PARSER in classes) { ERROR }
    val helper = classes[AD_HELPER]
    val contract = classes[AD_CONTRACT]
    require(helper != null && contract != null && AD_CONTRACT in helper.interfaces &&
            AccessFlags.INTERFACE.isSet(contract.accessFlags)) { ERROR }
    val bind = helper.methods.singleOrNull {
        it.hasPrototype("onBindNativeAdViewHolder", listOf(HOLDER, AD_ROW, "Z"), "V")
    }
    val create = helper.methods.singleOrNull {
        it.hasPrototype("onCreateNativeAdViewHolder", listOf("Landroid/view/ViewGroup;", "I", "Z"), HOLDER)
    }
    require(listOf(bind, create).all {
        it != null && it.accessFlags == AccessFlags.PUBLIC.value && it.implementation != null
    }) { ERROR }
}

internal fun rifHttpLibraryResourceNamespace(definitions: List<ClassDef>): String {
    requireRifFree(definitions)
    return "redditisfun/free"
}
