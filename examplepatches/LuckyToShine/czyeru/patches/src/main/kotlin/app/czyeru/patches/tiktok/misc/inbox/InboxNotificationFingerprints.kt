/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.inbox

// Only the notification cell's bind fingerprint, for Group likes per comment. Hushfeed's inbox
// query hooks belong to Hide inbox items.

import app.morphe.patcher.Fingerprint

internal const val TEMPLATE_NOTIFICATION_CELL =
    "Lcom/ss/android/ugc/aweme/notification/v2/cell/TemplateNotificationCell;"


/**
 * The cell's two PowerCell binds, the item alone and the item with payloads. The item is
 * PowerList's renamed model class (47.4.3 `LX/05u8;`, 47.5.3 `LX/05w2;`), so only "an object"
 * is asked of it; the cell declares no other onBindItemView.
 */
internal object InboxNotificationNormalBind : Fingerprint(
    definingClass = TEMPLATE_NOTIFICATION_CELL,
    name = "onBindItemView",
    returnType = "V",
    parameters = listOf("L"),
)
