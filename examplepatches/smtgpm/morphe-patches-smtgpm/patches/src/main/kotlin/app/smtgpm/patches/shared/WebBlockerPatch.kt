/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val WEB_BLOCKER = "Lapp/smtgpm/extension/shared/WebBlocker;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"

/** WebViewClient and its AndroidX wrapper: the app's clients extend one of them. */
private val WEB_VIEW_CLIENTS = setOf(
    "Landroid/webkit/WebViewClient;",
    "Landroidx/webkit/WebViewClientCompat;",
)

private const val INTERCEPT = "shouldInterceptRequest"
private val INTERCEPT_PARAMETERS = listOf(WEB_VIEW, WEB_REQUEST)
private const val ORIGINAL = "shouldInterceptRequest\$morphe"

/**
 * Makes every WebViewClient of the app ask WebBlocker.interceptWebRequest first in
 * shouldInterceptRequest(WebView, WebResourceRequest). A client that does not override it gets
 * one that calls the hook, then the parent's method; a client that does gets one that calls the
 * hook, then its own code.
 * The hook blocks nothing until a patch turns a list on with [enableWebBlocking].
 */
internal val webBlockerPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val clients = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.superclass in WEB_VIEW_CLIENTS && !classDef.type.startsWith("Lapp/smtgpm/")) {
                clients += classDef.type
            }
        }
        if (clients.isEmpty()) throw PatchException("No WebViewClient found")

        clients.forEach { type ->
            val client = mutableClassDefBy(type)
            val existing = client.methods.firstOrNull {
                it.name == INTERCEPT && it.parameterTypes.map(CharSequence::toString) == INTERCEPT_PARAMETERS
            }

            // A client that overrides the method keeps its code under another name, called by
            // the new method when the hook lets the request through.
            val fallback = if (existing == null) {
                "invoke-super { p0, p1, p2 }, ${client.superclass}->$INTERCEPT($WEB_VIEW$WEB_REQUEST)$WEB_RESPONSE"
            } else {
                client.methods.remove(existing)
                client.methods.add(
                    ImmutableMethod(
                        type,
                        ORIGINAL,
                        existing.parameters,
                        WEB_RESPONSE,
                        AccessFlags.PRIVATE.value,
                        existing.annotations,
                        existing.hiddenApiRestrictions,
                        existing.implementation,
                    ).toMutable(),
                )
                "invoke-direct { p0, p1, p2 }, $type->$ORIGINAL($WEB_VIEW$WEB_REQUEST)$WEB_RESPONSE"
            }

            client.methods.add(
                ImmutableMethod(
                    type,
                    INTERCEPT,
                    listOf(
                        ImmutableMethodParameter(WEB_VIEW, emptySet(), "view"),
                        ImmutableMethodParameter(WEB_REQUEST, emptySet(), "request"),
                    ),
                    WEB_RESPONSE,
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    null,
                    MutableMethodImplementation(4),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { p2 }, $WEB_BLOCKER->interceptWebRequest($WEB_REQUEST)$WEB_RESPONSE
                            move-result-object v0
                            if-eqz v0, :pass
                            return-object v0
                            :pass
                            $fallback
                            move-result-object v0
                            return-object v0
                        """,
                    )
                },
            )
        }
    }
}

/** Makes the WebBlocker switch [name] (blockAds or blockTracking) return true. */
internal fun BytecodePatchContext.enableWebBlocking(name: String) {
    mutableClassDefBy(WEB_BLOCKER).methods.firstOrNull { it.name == name }
        ?.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        ?: throw PatchException("WebBlocker.$name not found")
}
