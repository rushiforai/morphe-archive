/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.notinterested;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.blockauthor.CurrentVideoAuthor;
import app.morphe.extension.pinedrama.blockauthor.Reflect;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import app.morphe.extension.pinedrama.settings.L10n;

/**
 * The Not interested button. It sends what PineDrama's share sheet sends for its own Not
 * interested row, through the same call:
 *
 * <pre>
 * ServiceManager.get().getService(IProfileService.class)
 *         .disLikeAweme(aweme, channel, commitType, 0, 0);
 * </pre>
 *
 * The share row's item dislike model makes that call on a worker (through ShareDependService and
 * its IProfileService wrapper on 48.3.3), and the service's implementation builds the request
 * (ad ids, commit type, channel, common params) and sends it to {@code /aweme/v1/commit/dislike/item/}.
 * Every name used here is a real one, kept through obfuscation, and the patch checks each of them
 * on the build it patches.
 */
public final class NotInterested {
    private static final String SERVICE_MANAGER = "com.ss.android.ugc.aweme.framework.services.ServiceManager";
    private static final String PROFILE_SERVICE = "com.ss.android.ugc.aweme.profile.IProfileService";
    private static final String AWEME = "com.ss.android.ugc.aweme.feed.model.Aweme";

    /**
     * The channel the share row sends from the feed. It maps the page's enter_from to a number
     * (LX/0GTb.LIZ on 48.3.3), and the feed's {@code homepage_hot} is 0.
     */
    static final int FEED_CHANNEL = 0;

    /** The share row sends "1" only when the sheet shows secondary actions, which the feed's doesn't. */
    static final String COMMIT_TYPE = "";

    private static final AtomicBoolean IN_FLIGHT = new AtomicBoolean();
    private static volatile String lastSubmittedId;

    /** Stands in for PineDrama's service in tests, which have no host running. */
    interface Sender {
        Object send(Object video, int channel, String commitType, int third, int fourth) throws Exception;
    }

    static volatile Sender senderForTests;

    private NotInterested() {}

    /** The button's tap, for the video playing now. */
    public static void submit() {
        submit(CurrentVideoAuthor.getAweme());
    }

    static void submit(Object video) {
        String id = Reflect.string(video, "getAid", "aid");
        if (id == null) {
            Utils.showToastShort(L10n.t("No video selected. Open a video first."));
            return;
        }
        if (!IN_FLIGHT.compareAndSet(false, true)) return;
        // The previous worker publishes success before releasing IN_FLIGHT. Check
        // after acquiring it so a tap racing that completion cannot send twice.
        if (id.equals(lastSubmittedId)) {
            IN_FLIGHT.set(false);
            Utils.showToastShort(L10n.t("Already marked as not interested"));
            return;
        }
        Utils.showToastShort(L10n.t("Sending feedback"));
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            boolean success = false;
            try {
                // PineDrama's own row counts a call that returns as sent, and a failed one throws.
                send(video);
                success = true;
                lastSubmittedId = id;
            } catch (Throwable e) {
                Logger.printException(() -> "Not interested request failed", e);
            } finally {
                IN_FLIGHT.set(false);
            }
            final boolean sent = success;
            Utils.runOnMainThread(() -> Utils.showToastShort(L10n.t(sent
                    ? "Marked as not interested"
                    : "PineDrama didn't accept the feedback. Try again later.")));
        });

        // The worker is what releases IN_FLIGHT, and a refused task has no worker. Without this
        // the flag stayed set for the life of the process: the reader saw one "Sending feedback"
        // that never resolved, and every later tap returned at the compareAndSet above with
        // nothing on screen at all.
        if (!accepted) {
            IN_FLIGHT.set(false);
            Utils.showToastShort(L10n.t("Couldn't send the feedback. Try again in a moment."));
        }
    }

    static Object send(Object video) throws Exception {
        Sender stand = senderForTests;
        if (stand != null) return stand.send(video, FEED_CHANNEL, COMMIT_TYPE, 0, 0);
        Class<?> managerClass = Class.forName(SERVICE_MANAGER);
        Object manager = managerClass.getMethod("get").invoke(null);
        Class<?> serviceClass = Class.forName(PROFILE_SERVICE);
        Object service = managerClass.getMethod("getService", Class.class).invoke(manager, serviceClass);
        if (service == null) throw new IllegalStateException("PineDrama's profile service is unavailable");
        Method dislike = serviceClass.getMethod("disLikeAweme",
                Class.forName(AWEME), int.class, String.class, int.class, int.class);
        return dislike.invoke(service, video, FEED_CHANNEL, COMMIT_TYPE, 0, 0);
    }

    static void resetForTests() {
        IN_FLIGHT.set(false);
        lastSubmittedId = null;
        senderForTests = null;
    }
}
