/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * The fix follows an idea in Reseam's patches (Reseam/patches on GitHub, AGPL-3.0).
 * None of its code is used.
 */
package app.morphe.extension.hushthreads.misc;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * Stands in for the one PendingIntent.getBroadcast call in Threads' old push sign-up.
 *
 * <p>Threads still carries Firebase's legacy sign-up path. It asks Google Play services for a push
 * token over a broadcast and passes, to identify itself, a broadcast PendingIntent around an Intent
 * aimed at Google's placeholder package, made with no flags. Android 12 and later refuse a
 * PendingIntent with neither FLAG_IMMUTABLE nor FLAG_MUTABLE from an app that targets them, and the
 * IllegalArgumentException escapes the sign-up's IOException handler. Threads only takes this path
 * when Play services is very old or answers that its newer sign-up isn't supported. The stand-in
 * adds FLAG_IMMUTABLE, as Google's newer sign-up does for the same PendingIntent, and passes the
 * context, request code and Intent through untouched. A call that already names its mutability
 * keeps it.
 */
public final class PushRegistration {
    /** PendingIntent.FLAG_IMMUTABLE, added in Android 6. */
    static final int FLAG_IMMUTABLE_BIT = 1 << 26;
    /** PendingIntent.FLAG_MUTABLE, added in Android 12, so it's spelled out for older SDK levels. */
    static final int FLAG_MUTABLE_BIT = 1 << 25;
    static final String MADE_IMMUTABLE = "made the sign-up broadcast immutable";
    static final String ALREADY_SET = "kept a broadcast that names its mutability";

    private PushRegistration() { }

    /** {@code flags} with FLAG_IMMUTABLE added, unless they already say mutable or immutable. */
    static int withMutability(int flags) {
        if ((flags & (FLAG_IMMUTABLE_BIT | FLAG_MUTABLE_BIT)) != 0) return flags;
        return flags | FLAG_IMMUTABLE_BIT;
    }

    /** Called in place of PendingIntent.getBroadcast with the same arguments, and answers the same way. */
    public static PendingIntent immutableBroadcast(Context context, int requestCode, Intent intent, int flags) {
        int fixed = withMutability(flags);
        try {
            HookStatus.invoked(FamilyNames.PUSH_REGISTRATION);
            HookStatus.counted(FamilyNames.PUSH_REGISTRATION, fixed == flags ? ALREADY_SET : MADE_IMMUTABLE);
            Logger.printDebug(() -> "Notification setup: " + (fixed == flags ? ALREADY_SET : MADE_IMMUTABLE));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.PUSH_REGISTRATION, "notification sign-up broadcast", failure);
        }
        return PendingIntent.getBroadcast(context, requestCode, intent, fixed);
    }
}
