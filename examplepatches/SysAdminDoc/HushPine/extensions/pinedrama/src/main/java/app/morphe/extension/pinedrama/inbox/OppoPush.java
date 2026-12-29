/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.inbox;

import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * OPPO's push service on OPPO, OnePlus and realme phones (Hushfeed #496). PineDrama carries the
 * same push SDK as TikTok, with OPPO's HeyTap push next to Google's, and on a phone with HeyTap it
 * registers both and tells its server it can take OPPO's. OPPO's service checks the app against
 * the signature PineDrama registered with OPPO, which a patched PineDrama can't have, so whatever
 * the server sends that way never arrives.
 *
 * <p>PineDrama's OPPO adapter asks here first, both when PineDrama lists the push services this
 * phone has and before it registers with OPPO. Answering yes makes the adapter say OPPO's service
 * isn't there and register nothing, so the phone lists the services any other Android phone does
 * and PineDrama's notifications come through Google's push, which a patched PineDrama gets. Phones
 * without HeyTap already get no from PineDrama's own check, so nothing changes on them. Pause
 * leaves the adapter to PineDrama.
 */
public final class OppoPush {
    static final String FAMILY = "OPPO push";

    private OppoPush() {
    }

    /** Whether PineDrama's OPPO push adapter answers as if this phone had no OPPO push service. */
    public static boolean skipOppoPush() {
        boolean skip = !Setting.isPaused();
        HookStatus.bound(FAMILY, skip ? "reported missing, Google push used" : "left to PineDrama");
        return skip;
    }
}
