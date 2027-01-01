/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.profile


import app.mix.patches.reddit.sync.cosmetics.removalIndicatorPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.shared.PostsRequestConstructorFingerprint
import app.mix.patches.reddit.sync.shared.postsUrlResultIndex
import app.mix.patches.reddit.sync.shared.stringFieldOfParameter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/mix/extension/syncforreddit/profile/ProfileFeedMerger;"
private const val ARCHIVE_INTERCEPTOR = "Lapp/mix/extension/syncforreddit/profile/ProfileArchiveInterceptor;"
private const val HIDDEN_FEED = "Lapp/mix/extension/syncforreddit/profile/HiddenFeed;"
private const val RATE_LIMIT_CLASS = "Lapp/mix/extension/reddit/ArcticShiftRateLimit;"
private const val OAUTH_SETTINGS = "Lapp/mix/extension/syncforreddit/oauth/OAuthClientSettings;"


private val MethodReference.smaliReference
    get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

@Suppress("unused")
val unhideProfileFeedPatch = patch(
    name = "Unhide profile feed",
    description = "Shows a profile's hidden and removed posts and comments from Arctic Shift.",
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(removalIndicatorPatch)

    execute {
        val applicationContextMethod = ApplicationContextFingerprint.method.smaliReference
        installProfileArchiveClient()
        prefetchProfileFeed(applicationContextMethod)
        mergeProfileResponse(applicationContextMethod)
        sanitizeProfileHeaders()
        observeProfileError()
        addHiddenSection()
    }
}

private fun installProfileArchiveClient() {
    installOkHttpInterceptor(ARCHIVE_INTERCEPTOR)
}

private fun prefetchProfileFeed(applicationContextMethod: String) {
    PostsRequestConstructorFingerprint.method.apply {
        val cursorField = stringFieldOfParameter(5)
        val urlResultIndex = postsUrlResultIndex()
        addInstructions(
            urlResultIndex + 1,
            """
            move-object/from16 t0, p3
            move-object/from16 t1, p6
            iget-object t1, t1, $cursorField
            move-object/from16 t2, p5
            move-object/from16 t3, p4
            invoke-static {v3, t0, t1, t2, t3}, $EXTENSION_CLASS->rewriteUrl(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v3
            invoke-static {}, $applicationContextMethod
            move-result-object t0
            invoke-static {}, $OAUTH_SETTINGS->basicAuthorization()Ljava/lang/String;
            move-result-object t1
            invoke-static {}, $OAUTH_SETTINGS->userAgent()Ljava/lang/String;
            move-result-object t2
            invoke-static {t0, v3, t1, t2}, $EXTENSION_CLASS->prefetch(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            """,
        )
    }
}

private fun mergeProfileResponse(applicationContextMethod: String) {
    PostsResponseParserFingerprint.method.apply {
        val bodyIndex = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/lang/String;" && it.name == "<init>"
                        && it.parameterTypes == listOf("[B")
            } == true
        }
        addInstructions(
            bodyIndex + 1,
            """
            move-object/from16 t3, p0
            invoke-virtual {t3}, Lcom/android/volley/Request;->getUrl()Ljava/lang/String;
            move-result-object t2
            move-object/from16 t3, p1
            invoke-static {t2, t3}, $RATE_LIMIT_CLASS->observe(Ljava/lang/String;Lcom/android/volley/NetworkResponse;)V
            invoke-static {}, $applicationContextMethod
            move-result-object t0
            invoke-static {}, $OAUTH_SETTINGS->basicAuthorization()Ljava/lang/String;
            move-result-object t4
            invoke-static {}, $OAUTH_SETTINGS->userAgent()Ljava/lang/String;
            move-result-object t1
            invoke-static {t0, t2, v0, t4, t1}, $EXTENSION_CLASS->merge(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            """,
        )
    }
}

/** Lists the section in the profile menu after those every profile has. */
private fun addHiddenSection() {
    val menu = mutableClassDefBy { it.sourceFile == "ProfileSectionSelectionDialogBottomSheet.java" }
    val option = menu.methods.single { it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType != "V" }
    menu.methods.single { method ->
        method.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == "Submitted"
        } == true
    }.apply {
        val submitted = indexOfFirstInstructionOrThrow {
            getReference<StringReference>()?.string == "Submitted"
        }
        val added = indexOfFirstInstructionOrThrow(submitted) { opcode == Opcode.INVOKE_VIRTUAL }
        val add = getInstruction(added).getReference<MethodReference>()!!
        addInstructions(
            added + 1,
            """
            invoke-static {}, $HIDDEN_FEED->section()Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :none
            invoke-direct {p0, t0}, $option
            move-result-object t0
            invoke-virtual {p0, t0}, $add
            :none
            nop
            """,
        )
    }
    mutableClassDefBy { it.sourceFile == "ProfileChipGroup.java" }
        .methods.single { it.returnType == "V" && it.parameterTypes == List(3) { "Ljava/lang/String;" } }
        .addInstructions(0, "invoke-static { p0, p1 }, $HIDDEN_FEED->showChips(Landroid/view/View;Ljava/lang/String;)V")
}

private fun sanitizeProfileHeaders() {
    PostsHeadersFingerprint.method.apply {
        val headersIndex = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.let {
                it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/Map;"
            } == true
        }
        addInstructions(
            headersIndex + 2,
            """
            invoke-virtual {p0}, Lcom/android/volley/Request;->getUrl()Ljava/lang/String;
            move-result-object t0
            invoke-static {t0, v0}, $EXTENSION_CLASS->sanitizeHeaders(Ljava/lang/String;Ljava/util/Map;)Ljava/util/Map;
            move-result-object v0
            """,
        )
    }
}

private fun observeProfileError() {
    VolleyErrorDeliveryFingerprint.method.addInstructions(
        0,
        """
        invoke-virtual {p0}, Lcom/android/volley/Request;->getUrl()Ljava/lang/String;
        move-result-object t0
        iget-object t1, p1, Lcom/android/volley/VolleyError;->networkResponse:Lcom/android/volley/NetworkResponse;
        invoke-static {t0, t1}, $RATE_LIMIT_CLASS->observe(Ljava/lang/String;Lcom/android/volley/NetworkResponse;)V
        """,
    )
}
