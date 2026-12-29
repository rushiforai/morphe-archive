package me.toidicakhia.extension.locket.reactions;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * ONLY this selector is called from an already-explicit stock reaction action. There is no network
 * client, coroutine, timer, notification observer, or automatic sender in this package. Selection
 * returns a string to LocketReactionBridge/LocketQuickActionPill's existing stock service action.
 */
public final class ScopedReactionBridge {
    private static volatile ScopedReactionStore store;
    private static volatile ScopedReactionTarget currentMoment;

    private ScopedReactionBridge() {}

    private static ScopedReactionStore storeForContext(Context context) {
        Context application = context.getApplicationContext();
        if (application == null) application = context;
        SharedPreferences preferences = application.getSharedPreferences(
                "morphe", Context.MODE_PRIVATE);
        return new ScopedReactionStore(new ScopedReactionStore.Storage() {
            @Override
            public String read(String key, String fallback) {
                return preferences.getString(key, fallback);
            }

            @Override
            public void write(String key, String value) {
                if (!preferences.edit().putString(key, value).commit()) {
                    throw new IllegalStateException("Could not persist reaction rules");
                }
            }
        });
    }

    private static ScopedReactionStore getStore(Activity activity) {
        initialize(activity);
        return store;
    }

    /** Called by this feature's LocketApplication hook, before any reaction callback. */
    public static void initialize(android.content.Context context) {
        if (context == null) return;
        if (store == null) {
            synchronized (ScopedReactionBridge.class) {
                if (store == null) store = storeForContext(context);
            }
        }
    }

    /** Parent integration: called only with LocketHistoryBridge's exact captured active model. */
    public static void observeMoment(String uid, String authorUid, String senderName, boolean isOwn) {
        if (uid == null || authorUid == null) {
            currentMoment = null;
            return;
        }
        try {
            currentMoment = new ScopedReactionTarget(uid, authorUid, senderName, isOwn);
        } catch (IllegalArgumentException ignored) {
            // Never turn labels or incomplete reflection results into a usable moment identity.
            currentMoment = null;
        }
    }

    public static void clearMoment() { currentMoment = null; }
    public static ScopedReactionTarget getCurrentMoment() { return currentMoment; }

    /** The existing History->QuickAction/Bridge tap route may call this with the exact callback IDs. */
    public static String reactViaService(String uid, String authorUid, boolean isOwn,
                                         String stockReaction) {
        if (uid == null || authorUid == null) {
            return stockReaction;
        }
        try {
            return reactViaService(new ScopedReactionTarget(uid, authorUid, "", isOwn), stockReaction);
        } catch (IllegalArgumentException ignored) {
            return stockReaction;
        }
    }

    /** Pure output substitution: stock UI, optimistic state and send count remain in the stock path. */
    public static String reactViaService(ScopedReactionTarget explicitTarget, String stockReaction) {
        return decide(explicitTarget, stockReaction).reaction;
    }

    /**
     * Existing Bridge.injectReactButton integration has author identity but may not carry uid.
     * Bind only when the exact current captured author agrees; otherwise moment and global are off.
     * This is a stable recommendation per action, not a one-shot consumed pending reaction.
     */
    public static ScopedReactionDecision decideForCurrentAuthor(String authorUid,
                                                                String stockReaction) {
        ScopedReactionTarget target = currentMoment;
        if (target == null || authorUid == null || authorUid.trim().isEmpty()
                || !target.authorUid.equals(authorUid.trim())) {
            target = null;
        }
        return decide(target, stockReaction);
    }

    public static ScopedReactionDecision decideForCurrentMoment(String stockReaction) {
        return decide(currentMoment, stockReaction);
    }

    private static ScopedReactionDecision decide(ScopedReactionTarget target, String stockReaction) {
        ScopedReactionStore active = store;
        if (active == null) {
            return ScopedReactionDecision.of(new ScopedReactionSelection(), target, stockReaction);
        }
        return ScopedReactionDecision.of(active.get(), target, stockReaction);
    }

    public static ScopedReactionStore rules(Activity activity) { return getStore(activity); }

    /** Reset preference data only; never claims that a reaction was sent. */
    public static void reset(Activity activity) {
        getStore(activity).reset();
    }

    /* Narrow hook for parent-owned tests/installation lifecycle; no Observable send state. */
    public static void setStoreForTest(ScopedReactionStore value) { store = value; }
    public static void setCurrentMomentForTest(ScopedReactionTarget value) { currentMoment = value; }
}
