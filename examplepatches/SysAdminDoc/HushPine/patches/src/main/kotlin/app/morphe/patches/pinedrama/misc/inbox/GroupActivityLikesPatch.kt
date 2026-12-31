/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.inbox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags

internal const val NOTICE_LISTS_RESPONSE =
    "Lcom/ss/android/ugc/aweme/notice/repo/list/bean/NoticeListsResponse;"
private const val LIKE_BUNDLER = "Lapp/morphe/extension/pinedrama/inbox/ActivityLikeBundler;"

/**
 * The view model's page handler (48.3.4 `UQ0`): it takes the parsed notice response and the load
 * reason, an enum whose LOAD_MORE appends a page and whose other values (FIRST_REFRESH, REFRESH,
 * PRELOAD and the rest) rebuild the list. It is the class's only void method of (response,
 * object), and its first instructions copy the response's notice items before any of them are
 * wrapped into list items and published, so a hook at its top sees every page. The all-tab view
 * model calls the same method; its group is not the Likes list, so the bundler leaves it alone.
 */
internal object NotificationPageHandlerFingerprint : Fingerprint(
    definingClass = INBOX_REGULAR_VM,
    returnType = "V",
    parameters = listOf(NOTICE_LISTS_RESPONSE, "L"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val groupActivityLikesPatch = bytecodePatch(
    name = "Group likes per comment",
    description = "Shows one row in the Inbox's Likes list for each comment or video people " +
        "liked, with everyone counted, instead of a new row every few likes. Starts off. Turn it " +
        "on in HushPine settings > Inbox.",
) {
    category("Inbox")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableBundleActivityLikes()V",
        )
        NotificationPageHandlerFingerprint.method.bundleLikesBeforePage()
        // A later page can add likes to a row already on screen; the bundler needs that row's
        // list view to redraw it, which the cell's bind hands over with its item.
        InboxNotificationNormalBind.method.apply {
            check(parameterTypes.size == 1 && returnType == "V") {
                "Group likes per comment: the notification cell's bind changed shape"
            }
            addInstructions(
                0,
                "invoke-static/range { p0 .. p1 }, $LIKE_BUNDLER->" +
                    "onRowBound(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
    }
}

/** Hands (view model, response, reason) to the bundler before the native handler reads the page. */
internal fun MutableMethod.bundleLikesBeforePage() {
    check(definingClass == INBOX_REGULAR_VM && returnType == "V" &&
        parameterTypes.map(CharSequence::toString).let { it.size == 2 && it[0] == NOTICE_LISTS_RESPONSE }
    ) { "Group likes per comment: the page handler changed shape" }
    // p0..p2 are consecutive, so the range form reaches them at any register count.
    addInstructions(
        0,
        "invoke-static/range { p0 .. p2 }, $LIKE_BUNDLER->" +
            "onPage(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}
