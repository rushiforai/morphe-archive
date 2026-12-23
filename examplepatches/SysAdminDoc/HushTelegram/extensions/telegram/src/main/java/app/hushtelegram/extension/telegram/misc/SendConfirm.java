/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.ui.CustomDialog;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.ref.WeakReference;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

/**
 * Questions Telegram doesn't ask: send this sticker, this GIF, this voice message, this round video
 * message, this typed message, this tapped command, start this call, join this voice chat. Each is its own switch and
 * each stands in front of the one method that does the work, so with the switch off the method
 * runs as it always did.
 *
 * <p>A question's hook returns true to let Telegram go on and false when it asked instead. Send
 * runs the same method again with the same arguments, once: the hook is told to let that one call
 * through, and the flag clears as soon as it has. Cancel drops the send, and backing out of the
 * question counts as Cancel.
 *
 * <p>A recording is paused before its question shows, the way Telegram pauses it before its own
 * paid-message question, so nothing said or filmed while the question is open ends up in the clip.
 * Send sends the paused clip, as Telegram's send from its preview does, and Cancel leaves it in
 * that preview, where Telegram's own buttons play it, delete it or send it.
 *
 * <p>Only what a person starts by hand is asked about: a sticker or GIF picked in Telegram's
 * panels or its suggestion strip, a recording sent from the record button or from its preview, a typed message sent from
 * the chat bar, a /command tapped in a message, the call buttons in a chat's header and on a profile, and joining a group's
 * voice chat or a channel's live stream. A scheduled send, a send without sound, a send that already carries its own paid-message confirmation, an
 * edit, a forward with nothing typed and a call started from anywhere else go through untouched.
 */
public final class SendConfirm {
    private SendConfirm() {}

    private static final int STICKER = 1;
    private static final int GIF = 2;
    private static final int VOICE = 3;
    private static final int VIDEO = 4;
    private static final int CALL = 5;
    private static final int STRIP = 6;
    private static final int TEXT = 7;
    private static final int JOIN = 8;
    private static final int COMMAND = 9;

    /** The state Telegram's chat bar sends a paused round video in, the one its paid-message question sends with. */
    static final int VIDEO_PREVIEW = 4;

    /** Telegram's shortest round video: its send drops a shorter clip, says so and closes the camera. */
    static final long SHORTEST_VIDEO_MS = 800L;

    /** How many times, {@link #PREVIEW_STEP_MS} apart, Send looks for the preview of a paused clip: five seconds. */
    static final int PREVIEW_TRIES = 50;
    static final long PREVIEW_STEP_MS = 100L;

    /** How long after Join, answered while the microphone was still off, the same chat joins without asking again. */
    static final long MICROPHONE_WAIT_MS = 60_000L;

    /** The chat a Join was answered for while the microphone was off, and until when it joins without asking. */
    private static long microphoneChat;
    private static long microphoneUntil;

    /** The kind of send the next call through its hook is the answered one of, or 0. */
    private static volatile int passing;

    /** The last question shown, so a second send while it's up asks nothing more. */
    private static WeakReference<Dialog> asked = new WeakReference<>(null);

    /** The tapped command the question on screen is about, or null. On the main thread. */
    private static HeldCommand held;

    /** Counts the round video sends that wait for their clip's preview; only the latest one asks. */
    private static int clipWait;

    /**
     * In front of the chat bar's sticker send.
     *
     * @param view the chat bar, which gives the question its window
     */
    public static boolean sticker(Object view, Object document, Object query, Object parent, Object animation,
                                  boolean clears, boolean notify, int scheduleDate, int repeat) {
        if (passed(STICKER)) return true;
        if (scheduleDate != 0 || !on(Settings.ASK_BEFORE_STICKER)) return true;
        Activity window = activity(view);
        if (window == null) return true;
        return ask(STICKER, window, L10n.t(window, "Send sticker"), L10n.t(window, "Send this sticker to this chat?"), L10n.t(window, "Send"),
                () -> resumeSticker(view, document, query, parent, animation, clears, notify, scheduleDate, repeat), null);
    }

    /**
     * In front of the send of a sticker picked from the strip Telegram suggests above the keyboard
     * for a typed emoji, in a chat or a story's reply bar.
     *
     * @param send Telegram's callback that sends it, run again on Send
     * @param stars the stars Telegram's own paid-message question settled on, a Long
     */
    public static boolean stripSticker(Object send, Object stars) {
        if (passed(STRIP)) return true;
        if (paid(stars) || !on(Settings.ASK_BEFORE_STICKER)) return true;
        Activity window = current();
        if (window == null) return true;
        return ask(STRIP, window, L10n.t(window, "Send sticker"), L10n.t(window, "Send this sticker to this chat?"), L10n.t(window, "Send"),
                () -> resumeStripSticker(send, stars), null);
    }

    /** Whether Telegram already asked about this send, because it costs stars. */
    static boolean paid(Object stars) {
        return stars instanceof Long && (Long) stars > 0L;
    }

    /**
     * In front of the GIF panel's send.
     *
     * @param delegate the panel's listener, which Telegram calls when a GIF is picked
     * @param view the GIF that was tapped, or null
     */
    public static boolean gif(Object delegate, Object view, Object gif, Object query, Object parent, boolean notify,
                              int scheduleDate, int repeat, Object entry, boolean invert) {
        if (passed(GIF)) return true;
        if (scheduleDate != 0 || !on(Settings.ASK_BEFORE_GIF)) return true;
        Activity window = view instanceof View ? activity(view) : current();
        if (window == null) return true;
        return ask(GIF, window, L10n.t(window, "Send GIF"), L10n.t(window, "Send this GIF to this chat?"), L10n.t(window, "Send"),
                () -> resumeGif(delegate, view, gif, query, parent, notify, scheduleDate, repeat, entry, invert), null);
    }

    /**
     * In front of Telegram's end of a voice recording. Only sending is asked about, and everything
     * else, cancelling, previewing and the send that waits for a date, goes through. Send sends the
     * paused clip from the chat bar's preview, which leaving the chat while the question is up keeps.
     */
    public static boolean voice(Object media, int send, boolean notify, int scheduleDate, boolean once, long stars) {
        if (passed(VOICE)) return true;
        if (!voiceSend(send, notify, scheduleDate, stars) || !on(Settings.ASK_BEFORE_VOICE_VIDEO)) return true;
        if (asking()) return false;
        Activity window = current();
        if (window == null || !mainThread() || !holdVoice(media, once)) return true;
        return askHeld(VOICE, window, L10n.t(window, "Send voice message"), L10n.t(window, "Send this voice message to this chat?"),
                () -> sendHeldVoice(media, window, send, notify, scheduleDate, once, stars));
    }

    /**
     * In front of the chat's handling of the round video recorder, in the order one build gives its
     * arguments, and in front of the record button's two calls of it that send, its locked send
     * button and its release. There false makes the button keep the recording, as Telegram's own
     * paid-message question does, so Cancel leaves the paused clip in the chat bar's preview. The
     * question waits for the paused clip to show there, see {@link #askOnClip}.
     */
    public static boolean video(Object chat, int state, boolean notify, int scheduleDate, int ttl, long effect, long stars) {
        if (passed(VIDEO)) return true;
        if (!videoSend(state, notify, scheduleDate, stars) || !on(Settings.ASK_BEFORE_ROUND_VIDEO)) return true;
        if (asking()) return false;
        Activity window = current();
        if (window == null || !mainThread() || !holdVideo(chat, state)) return true;
        askOnClip(() -> previewBar(usable(window, false) ? window : current(), VIDEO), SendConfirm::videoLengthIn,
                () -> fromPreview(VIDEO, window, () -> resumeVideo(chat, VIDEO_PREVIEW, notify, scheduleDate, ttl, effect, stars), PREVIEW_TRIES));
        return false;
    }

    /** {@link #video} for the build that gives the date, the timer and the effect before the sound flag. */
    public static boolean videoReordered(Object chat, int state, int scheduleDate, int ttl, long effect, long stars, boolean notify) {
        if (passed(VIDEO)) return true;
        if (!videoSend(state, notify, scheduleDate, stars) || !on(Settings.ASK_BEFORE_ROUND_VIDEO)) return true;
        if (asking()) return false;
        Activity window = current();
        if (window == null || !mainThread() || !holdVideo(chat, state)) return true;
        askOnClip(() -> previewBar(usable(window, false) ? window : current(), VIDEO), SendConfirm::videoLengthIn,
                () -> fromPreview(VIDEO, window, () -> resumeVideoReordered(chat, VIDEO_PREVIEW, scheduleDate, ttl, effect, stars, notify), PREVIEW_TRIES));
        return false;
    }

    /**
     * Asks about a paused round video once [clip] finds the chat bar showing it in its preview,
     * at once when it's there already and otherwise a moment after the pause, when the clip is
     * written. Telegram drops a clip shorter than it keeps, and says so itself. The older recorder
     * drops it at the pause, so it never shows and nothing is asked. The newer one shows it and
     * drops it at the send, so a clip [length] reads as too short goes straight to [send], whose
     * send Telegram turns down, closing the camera as it does without the question. A later send's
     * wait replaces this one, so a new recording's release always reaches its own question. Send
     * runs [send]. On the main thread.
     */
    static void askOnClip(Supplier<Object> clip, ToLongFunction<Object> length, Runnable send) {
        waitForClip(++clipWait, clip, length, send, PREVIEW_TRIES);
    }

    private static void waitForClip(int wait, Supplier<Object> clip, ToLongFunction<Object> length, Runnable send, int tries) {
        if (wait != clipWait || asking()) return;
        Object bar = clip.get();
        Activity window = bar == null ? null : activity(bar);
        if (window != null && tooShort(length.applyAsLong(bar))) {
            send.run();
        } else if (window != null) {
            askHeld(VIDEO, window, L10n.t(window, "Send video message"), L10n.t(window, "Send this video message to this chat?"), send);
        } else if (tries > 0) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> waitForClip(wait, clip, length, send, tries - 1), PREVIEW_STEP_MS);
        }
    }

    /** Whether Telegram drops a round video [lengthMs] long at its send; a length below 0 is unknown and isn't. */
    static boolean tooShort(long lengthMs) {
        return lengthMs >= 0 && lengthMs < SHORTEST_VIDEO_MS;
    }

    /** How long the round video in [bar]'s preview is, in milliseconds, or -1 when there's none or it can't be read. */
    static long videoLengthIn(Object bar) {
        try {
            Object clip = videoClip(bar);
            return clip == null ? -1L : videoLength(clip);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "video length", failure);
            return -1L;
        }
    }

    /**
     * In front of the chat bar's send of the round video waiting in its preview, the one its send
     * button runs, before that send clears the preview, so Cancel leaves the clip there. Send runs
     * the bar's send again, and the answered call goes on to {@link #video}, which takes the flag,
     * so the clip isn't asked about twice.
     *
     * @param notify 0 for a send without sound
     * @param repeat how often a scheduled send repeats, 0 for an ordinary send
     * @param confirm whether Telegram's paid-message question may still ask, which a send with stars says anyway
     */
    public static boolean previewVideo(Object bar, int scheduleDate, int notify, int repeat, int confirm, long stars) {
        if (passing == VIDEO) return true;
        return preview(VIDEO, bar, videoLengthIn(bar), scheduleDate, notify, repeat, stars, () -> sendFromBar(bar));
    }

    /** {@link #previewVideo} for the voice clip, whose send never reaches {@link #voice}, so this one takes the flag. */
    public static boolean previewVoice(Object bar, int scheduleDate, int notify, int repeat, int confirm, long stars) {
        if (passed(VOICE)) return true;
        return preview(VOICE, bar, -1L, scheduleDate, notify, repeat, stars, () -> sendFromBar(bar));
    }

    /** {@link #previewVideo} for the build whose send takes the sound flag first and the stars before the question. */
    public static boolean previewVideoReordered(Object bar, int notify, int scheduleDate, int repeat, long stars, int confirm) {
        return previewVideo(bar, scheduleDate, notify, repeat, confirm, stars);
    }

    /** {@link #previewVoice} in that build's order. */
    public static boolean previewVoiceReordered(Object bar, int notify, int scheduleDate, int repeat, long stars, int confirm) {
        return previewVoice(bar, scheduleDate, notify, repeat, confirm, stars);
    }

    /**
     * In front of the chat bar's send of the text typed in it, the one its send button and the
     * keyboard's send key run, once Telegram has checked the text and before the bar lets go of
     * any of it, so Cancel leaves the text, its reply and its link preview as they were. Send runs
     * the bar's send again, and the answered call goes through.
     */
    public static boolean text(Object bar, int scheduleDate, int notify, int repeat, int confirm, long stars) {
        if (passed(TEXT)) return true;
        if (!previewSend(scheduleDate, notify, repeat, stars) || !on(Settings.ASK_BEFORE_MESSAGE)) return true;
        Activity window = activity(bar);
        if (window == null) return true;
        if (asking()) return false;
        return ask(TEXT, window, L10n.t(window, "Send message"), L10n.t(window, "Send this message to this chat?"), L10n.t(window, "Send"),
                () -> sendFromBar(bar), null);
    }

    /** {@link #text} for the build whose send takes the sound flag first and the stars before the question. */
    public static boolean textReordered(Object bar, int notify, int scheduleDate, int repeat, long stars, int confirm) {
        return text(bar, scheduleDate, notify, repeat, confirm, stars);
    }

    /**
     * In front of the chat bar's send of a /command tapped in a message, in a bot's description or in
     * its bio, once Telegram has settled that it goes out now: a long press, which only writes the
     * command in the message box, a hidden chat bar and a slow mode still counting down don't get
     * here. Send runs the bar's own send again, so the reply, the topic and the account are the ones
     * the tap had. Leaving the chat or Telegram drops the question, as Cancel does.
     *
     * @param message the message it was tapped in, or null
     * @param longPress 1 for a long press
     * @param username 1 when Telegram adds the bot's username in a group
     */
    public static boolean command(Object bar, Object message, Object command, int longPress, int username) {
        if (passed(COMMAND)) return true;
        if (longPress != 0 || !on(Settings.ASK_BEFORE_COMMAND)) return true;
        return askAboutCommand(bar, String.valueOf(command), () -> resumeCommand(bar, message, command, username != 0), () -> closeReply(bar));
    }

    /** {@link #command}'s question. Send runs [send], and [closeReply] after it where the chat waits to close the reply. */
    static boolean askAboutCommand(Object bar, String command, Runnable send, Runnable closeReply) {
        Activity window = activity(bar);
        if (window == null) return true;
        if (asking()) return false;
        HeldCommand now = new HeldCommand((View) bar, window);
        boolean goesOn = ask(COMMAND, window, L10n.t(window, "Send command"), L10n.f(window, "Send %1$s to this chat?", L10n.isolate(command)),
                L10n.t(window, "Send"), () -> {
                    now.over();
                    send.run();
                    if (now.closesReply) closeReply.run();
                }, now::over);
        if (goesOn) return true;
        now.watch(asked.get());
        held = now;
        return false;
    }

    /**
     * The text the chat finds in its message box right after it handed the chat bar a tapped command.
     * An empty box, null, has Telegram close the reply above it, which the send just took along. While
     * the question is up nothing was sent, so the box reads as filled and the reply stays for Send.
     */
    public static CharSequence fieldAfterCommand(CharSequence text) {
        HeldCommand now = held;
        if (now == null) return text;
        now.closesReply = true;
        return text == null ? "" : text;
    }

    /** A tapped command whose question is up, dropped once its chat leaves the screen or Telegram goes to the background. */
    private static final class HeldCommand implements View.OnAttachStateChangeListener, Application.ActivityLifecycleCallbacks {
        private final View bar;
        private final Activity window;
        private Dialog question;
        boolean closesReply;

        HeldCommand(View bar, Activity window) {
            this.bar = bar;
            this.window = window;
        }

        void watch(Dialog question) {
            this.question = question;
            bar.addOnAttachStateChangeListener(this);
            window.getApplication().registerActivityLifecycleCallbacks(this);
        }

        void over() {
            if (held == this) held = null;
            bar.removeOnAttachStateChangeListener(this);
            window.getApplication().unregisterActivityLifecycleCallbacks(this);
        }

        private void left() {
            if (question != null) question.dismiss();
        }

        @Override public void onViewAttachedToWindow(View view) {}
        @Override public void onViewDetachedFromWindow(View view) { left(); }

        @Override public void onActivityPaused(Activity activity) { if (activity == window) left(); }
        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    /**
     * Asks about the clip waiting in [bar]'s preview; Send runs [send], the bar's send again. A tap
     * while a question is up keeps the preview and asks nothing more. A round video [length]
     * milliseconds long that Telegram drops at its send as too short goes on to that send unasked.
     */
    static boolean preview(int kind, Object bar, long length, int scheduleDate, int notify, int repeat, long stars, Runnable send) {
        BooleanSetting setting = kind == VIDEO ? Settings.ASK_BEFORE_ROUND_VIDEO : Settings.ASK_BEFORE_VOICE_VIDEO;
        if (!previewSend(scheduleDate, notify, repeat, stars) || !on(setting) || kind == VIDEO && tooShort(length)) return true;
        Activity window = activity(bar);
        if (window == null) return true;
        if (asking()) return false;
        String title = kind == VIDEO ? L10n.t(window, "Send video message") : L10n.t(window, "Send voice message");
        String message = kind == VIDEO ? L10n.t(window, "Send this video message to this chat?") : L10n.t(window, "Send this voice message to this chat?");
        return ask(kind, window, title, message, L10n.t(window, "Send"), send, null);
    }

    /**
     * Whether a question is up. A second send that reaches a hook meanwhile asks nothing more and
     * sends nothing: the older voice recorder pauses a moment after it's asked to, and a second
     * pause before then would start it recording again.
     */
    static boolean asking() {
        Dialog open = asked.get();
        return open != null && open.isShowing();
    }

    /** Whether a send from the preview goes out now, with sound, once and with nothing to pay. */
    static boolean previewSend(int scheduleDate, int notify, int repeat, long stars) {
        return scheduleDate == 0 && notify != 0 && repeat == 0 && stars == 0L;
    }

    /**
     * {@link #ask} for a recording already paused for its question. When the question can't show,
     * the clip goes out the way Send sends it, since Telegram's own send no longer finds it recording.
     */
    static boolean askHeld(int kind, Activity window, String title, String message, Runnable sendAction) {
        if (ask(kind, window, title, message, L10n.t(window, "Send"), sendAction, null)) answered(kind, sendAction);
        return false;
    }

    /**
     * Pauses the voice recording unless it's paused already, so the question stands in front of a
     * finished clip. False when it couldn't pause, and then Telegram sends at once rather than
     * recording on behind the question.
     */
    static boolean holdVoice(Object media, boolean once) {
        try {
            if (!voicePaused(media)) pauseVoice(media, once);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "voice pause", failure);
            return false;
        }
    }

    /**
     * Pauses the round video recorder unless it's paused already, and Send then sends from its
     * preview, since the older of Telegram's two round video recorders sends a paused clip only
     * from there. See {@link #holdRecorder}.
     */
    static boolean holdVideo(Object chat, int state) {
        return holdRecorder(state, () -> videoPaused(chat), () -> pauseVideo(chat));
    }

    /**
     * Holds a round video send in [state] by [pause] unless [paused] says it's paused already.
     * False when there's nothing to hold (see {@link #holdable}), when the recorder still isn't
     * paused after [pause], or when it couldn't pause, and then Telegram goes on with the send at
     * once. Telegram's newer recorder reads as not paused from the moment its camera opens and
     * ignores a pause until the camera records, so a quick release before then finds nothing to
     * hold; Telegram drops that one as too short and closes the camera, which holding it back
     * would leave open with no bar.
     */
    static boolean holdRecorder(int state, BooleanSupplier paused, Runnable pause) {
        try {
            boolean already = paused.getAsBoolean();
            if (!holdable(state, already)) return false;
            if (already) return true;
            pause.run();
            return paused.getAsBoolean();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "video pause", failure);
            return false;
        }
    }

    /**
     * Whether a round video send in [state] may find a recording to hold. The older of Telegram's
     * two recorders counts a recording only from the camera's first frame and reads as paused
     * until then, so a quick release (1) that finds it paused has nothing recorded yet. The
     * preview's send (4) finds the clip paused on purpose.
     */
    static boolean holdable(int state, boolean paused) {
        return state != 1 || !paused;
    }

    /**
     * Sends a paused recording with the chat bar's own send, the one its send button runs, which
     * sends the clip in its preview and closes the preview behind it. Ending the recording instead
     * sends the clip too, but a chat bar that saw it paused never hears about that, and its preview
     * stays up. The preview shows once the paused clip is written, a moment after the pause, so Send
     * waits for it; with none by then, [stop] ends the recording, which sends the clip too, on the older
     * voice recorder with the help of {@link #endOlderVoice}. A window closed meanwhile gives way to the
     * main window in front.
     */
    static void fromPreview(int kind, Activity window, Runnable stop, int tries) {
        if (!mainThread()) {
            new Handler(Looper.getMainLooper()).post(() -> fromPreview(kind, window, stop, tries));
            return;
        }
        Object bar = previewBar(usable(window, false) ? window : current(), kind);
        if (bar != null) answered(kind, () -> sendFromBar(bar));
        else if (tries > 0) new Handler(Looper.getMainLooper()).postDelayed(() -> fromPreview(kind, window, stop, tries - 1), PREVIEW_STEP_MS);
        else answered(kind, stop);
    }

    /** Sends a paused voice clip from its preview, or by ending the recording when no preview shows in time. */
    static void sendHeldVoice(Object media, Activity window, int send, boolean notify, int scheduleDate, boolean once, long stars) {
        Runnable stop = () -> recorder.stop(media, send, notify, scheduleDate, once, stars);
        fromPreview(VOICE, window, () -> endOlderVoice(media, window, stop), PREVIEW_TRIES);
    }

    /**
     * Ends a recording whose paused clip never reached a preview, so that the clip goes out on the
     * older of Telegram's two voice recorders too. That one closes its microphone to pause, and its end
     * of a recording forgets a clip it finds no open microphone for, unless the clip is marked as
     * stopped and held for sending, as Telegram marks one of its own. So the clip gets that mark on the
     * recorder's own queue, right in front of the end, which then sends it once and opens nothing.
     *
     * <p>A pause may still be waiting on that queue, and it takes two steps there. Both go first, and
     * the preview gets one more look after them. The newer recorder sends a paused clip by itself.
     */
    private static void endOlderVoice(Object media, Activity window, Runnable stop) {
        Runnable end = () -> fromPreview(VOICE, window, () -> {
            onQueue(media, () -> recorder.hold(media));
            stop.run();
        }, 0);
        if (!afterQueued(media, 2, end)) stop.run();
    }

    /** Runs [then] on the main thread once what waits on the recorder's queue is over, [steps] times in a row. */
    private static boolean afterQueued(Object media, int steps, Runnable then) {
        return onQueue(media, () -> new Handler(Looper.getMainLooper()).post(() -> {
            if (steps <= 1 || !afterQueued(media, steps - 1, then)) then.run();
        }));
    }

    /** Puts [work] on the recorder's queue. False when it can't be, and then nothing runs. */
    private static boolean onQueue(Object media, Runnable work) {
        try {
            return recorder.queue(media, () -> {
                try {
                    work.run();
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "voice hold", failure);
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "voice queue", failure);
            return false;
        }
    }

    /** What the last resort needs of Telegram's voice recorder. */
    interface VoiceRecorder {
        /** Puts work on the older recorder's queue, or answers false. */
        boolean queue(Object media, Runnable work);
        /** Marks the older recorder's paused clip as held for sending, and answers whether there was one. */
        boolean hold(Object media);
        /** Telegram's own end of a recording. */
        void stop(Object media, int send, boolean notify, int scheduleDate, boolean once, long stars);
    }

    static final VoiceRecorder TELEGRAM = new VoiceRecorder() {
        @Override public boolean queue(Object media, Runnable work) { return onVoiceQueue(media, work); }
        @Override public boolean hold(Object media) { return holdPausedVoice(media); }
        @Override public void stop(Object media, int send, boolean notify, int scheduleDate, boolean once, long stars) {
            resumeVoice(media, send, notify, scheduleDate, once, stars);
        }
    };

    /** The recorder, which a test stands in for. */
    static volatile VoiceRecorder recorder = TELEGRAM;

    /** The chat bar on screen in [window] that holds a paused clip of this kind, or null. */
    static Object previewBar(Activity window, int kind) {
        try {
            if (window == null || window.isDestroyed() || window.getWindow() == null) return null;
            return find(window.getWindow().getDecorView(),
                    view -> view.isShown() && chatBar(view) && (kind == VIDEO ? videoClip(view) : voiceClip(view)) != null);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "preview", failure);
            return null;
        }
    }

    /** The first view in [root]'s tree, [root] included, that [wanted] takes. */
    static View find(View root, Predicate<View> wanted) {
        if (wanted.test(root)) return root;
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = find(group.getChildAt(i), wanted);
            if (found != null) return found;
        }
        return null;
    }

    /**
     * In place of Telegram's start of a call from the chat header's and the profile's call
     * buttons, with the same arguments.
     */
    public static void call(Object user, boolean video, boolean canVideo, Object activity, Object userFull, Object account) {
        try {
            if (activity instanceof Activity && on(Settings.ASK_BEFORE_CALL)) {
                Activity window = usable((Activity) activity, false) ? (Activity) activity : null;
                if (window != null) {
                    String question = video ? L10n.t(window, "Start a video call?") : L10n.t(window, "Start a voice call?");
                    boolean proceed = ask(CALL, window, L10n.t(window, "Start a call"), question, L10n.t(window, "Call"),
                            () -> startCall(user, video, canVideo, activity, userFull, account), null);
                    if (!proceed) return;
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "call", failure);
        }
        startCall(user, video, canVideo, activity, userFull, account);
    }

    /**
     * In front of Telegram's join of a group's voice chat or a channel's live stream, with its
     * arguments. Starting a new one, a join while a call is already going, which Telegram either
     * opens or asks about itself, and the join Telegram makes again once the microphone is allowed
     * go through.
     *
     * @param create 1 when this starts a new voice chat rather than joining one
     */
    public static boolean join(Object chat, Object hash, int create, Object checkJoiner, Object activity, Object fragment, Object account) {
        try {
            if (passed(JOIN)) return true;
            if (create != 0 || !(activity instanceof Activity) || !on(Settings.ASK_BEFORE_JOIN)) return true;
            Activity window = usable((Activity) activity, false) ? (Activity) activity : null;
            if (window == null || !mainThread() || ongoingCall()) return true;
            long id = chatId(chat);
            if (afterMicrophone(id, window)) return true;
            if (asking()) return false;
            boolean stream = channel(chat);
            String title = stream ? L10n.t(window, "Join live stream") : L10n.t(window, "Join voice chat");
            String question = stream ? L10n.t(window, "Join this live stream?") : L10n.t(window, "Join this voice chat?");
            return ask(JOIN, window, title, question, L10n.t(window, "Join"), () -> {
                waitForMicrophone(id, window);
                resumeJoin(chat, hash, create != 0, checkJoiner, activity, fragment, account);
            }, null);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "join", failure);
            return true;
        }
    }

    /**
     * Whether this join is the one Telegram makes again for [chat] once the microphone it asked
     * for is allowed, shortly after Join. Any join ends the wait.
     */
    static boolean afterMicrophone(long chat, Context context) {
        boolean again = microphoneUntil != 0L && microphoneChat == chat && SystemClock.elapsedRealtime() < microphoneUntil
                && microphone(context);
        microphoneUntil = 0L;
        return again;
    }

    /** After Join with the microphone still off, lets [chat]'s next join, for a minute, go through. */
    static void waitForMicrophone(long chat, Context context) {
        if (microphone(context)) return;
        microphoneChat = chat;
        microphoneUntil = SystemClock.elapsedRealtime() + MICROPHONE_WAIT_MS;
    }

    static boolean microphone(Context context) {
        return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    /** Whether an end of a recording is the one that sends: Telegram's 1, with sound, now and with nothing to pay. */
    static boolean voiceSend(int send, boolean notify, int scheduleDate, long stars) {
        return send == 1 && notify && scheduleDate == 0 && stars == 0L;
    }

    /** Whether a round video call is the one that sends: Telegram's states 1 and 4, now, with sound and nothing to pay. */
    static boolean videoSend(int state, boolean notify, int scheduleDate, long stars) {
        return (state == 1 || state == 4) && notify && scheduleDate == 0 && stars == 0L;
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on(BooleanSetting setting) {
        HookStatus.invoked(FamilyNames.ASK_BEFORE_STICKER);
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "switch", failure);
            return false;
        }
    }

    /** Whether this call is the answered one for [kind]; takes the flag if so. */
    static boolean passed(int kind) {
        if (passing != kind) return false;
        passing = 0;
        return true;
    }

    /**
     * Shows the question, already in the user's language. Returns true when Telegram should go on at once, because there is
     * nowhere to ask or asking failed, and false once the dialog is up and the answer will decide.
     */
    static boolean ask(int kind, Activity window, String title, String message, String send, Runnable sendAction, Runnable cancelAction) {
        if (window == null || !mainThread()) return true;
        try {
            boolean[] decided = {false};
            Runnable yes = () -> {
                if (decided[0]) return;
                decided[0] = true;
                answered(kind, sendAction);
            };
            Runnable no = () -> {
                if (decided[0]) return;
                decided[0] = true;
                if (cancelAction != null) answered(kind, cancelAction);
            };
            Pair<Dialog, LinearLayout> dialog = CustomDialog.create(window, title, message, null, send, yes, no, null, null, false);
            dialog.first.setOnDismissListener(shown -> no.run());
            dialog.first.show();
            asked = new WeakReference<>(dialog.first);
            HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, "asked");
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "question", failure);
            return true;
        }
    }

    /** Whether this runs on the app's main thread, the only one a question shows from. */
    static boolean mainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /** Runs [action], the one call Telegram's own method is let through for. */
    static void answered(int kind, Runnable action) {
        passing = kind == CALL ? 0 : kind;
        try {
            action.run();
        } finally {
            passing = 0;
        }
    }

    /** The window a view belongs to, or null when it has none left. */
    static Activity activity(Object source) {
        try {
            Context context = source instanceof View ? ((View) source).getContext() : source instanceof Context ? (Context) source : null;
            while (context instanceof ContextWrapper && !(context instanceof Activity)) context = ((ContextWrapper) context).getBaseContext();
            Activity found = context instanceof Activity ? (Activity) context : null;
            return usable(found, false) ? found : null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "window", failure);
            return null;
        }
    }

    /** Telegram's main window, when it's the one in front. */
    static Activity current() {
        try {
            Activity main = launchActivity();
            return usable(main, true) ? main : null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "window", failure);
            return null;
        }
    }

    static boolean usable(Activity window, boolean focused) {
        return window != null && !window.isFinishing() && !window.isDestroyed() && (!focused || window.hasWindowFocus());
    }

    /** Telegram's main window, or null. Replaced when patching. */
    public static Activity launchActivity() { return null; }

    /** Telegram's own sticker send, again, with the same arguments. Replaced when patching. */
    public static void resumeSticker(Object view, Object document, Object query, Object parent, Object animation,
                                     boolean clears, boolean notify, int scheduleDate, int repeat) {}

    /** Telegram's callback for the strip's sticker, run again with the same argument. Replaced when patching. */
    public static void resumeStripSticker(Object send, Object stars) {}

    /** Telegram's own GIF send, again. Replaced when patching. */
    public static void resumeGif(Object delegate, Object view, Object gif, Object query, Object parent, boolean notify,
                                 int scheduleDate, int repeat, Object entry, boolean invert) {}

    /** Telegram's own end of a recording, again. Replaced when patching. */
    public static void resumeVoice(Object media, int send, boolean notify, int scheduleDate, boolean once, long stars) {}

    /** Puts work on the older voice recorder's queue, behind what waits there. Replaced when patching, except where that recorder changed. */
    public static boolean onVoiceQueue(Object media, Runnable work) { return false; }

    /**
     * Marks the older voice recorder's paused clip as stopped and held for sending, so ending the
     * recording sends it. Only on that recorder's queue. False, with nothing changed, for a clip of
     * the newer recorder, a recording still going on and no clip at all. Replaced when patching.
     */
    public static boolean holdPausedVoice(Object media) { return false; }

    /** Whether Telegram's voice recording is paused. Replaced when patching. */
    public static boolean voicePaused(Object media) { return false; }

    /** Telegram's pause of a voice recording, with its view-once flag. Replaced when patching. */
    public static void pauseVoice(Object media, boolean once) {}

    /** Whether the chat's round video recorder is paused. Replaced when patching. */
    public static boolean videoPaused(Object chat) { return false; }

    /** The chat's pause of the round video recorder. Replaced when patching. */
    public static void pauseVideo(Object chat) {}

    /** Telegram's own handling of the round video recorder, again. Replaced when patching. */
    public static void resumeVideo(Object chat, int state, boolean notify, int scheduleDate, int ttl, long effect, long stars) {}

    /** {@link #resumeVideo} for the other order of arguments. Replaced when patching. */
    public static void resumeVideoReordered(Object chat, int state, int scheduleDate, int ttl, long effect, long stars, boolean notify) {}

    /** Whether a view is Telegram's chat bar. Replaced when patching. */
    public static boolean chatBar(Object view) { return false; }

    /** The paused voice clip in the chat bar's preview, or null. Replaced when patching. */
    public static Object voiceClip(Object bar) { return null; }

    /** The paused round video in the chat bar's preview, or null. Replaced when patching. */
    public static Object videoClip(Object bar) { return null; }

    /** How long a paused round video clip is, in milliseconds, as Telegram reckons it at its send. Replaced when patching. */
    public static long videoLength(Object clip) { return -1L; }

    /** The chat bar's send, as its send button runs it: now, with sound. Replaced when patching. */
    public static void sendFromBar(Object bar) {}

    /** The chat bar's own send of a tapped command, again, with the same arguments. Replaced when patching. */
    public static void resumeCommand(Object bar, Object message, Object command, boolean username) {}

    /** Telegram's close of the reply above the message box, where that box is empty. Replaced when patching. */
    public static void closeReply(Object bar) {}

    /** Telegram's own start of a call. Replaced when patching. */
    public static void startCall(Object user, boolean video, boolean canVideo, Object activity, Object userFull, Object account) {}

    /** Telegram's own join of a voice chat, again, with the same arguments. Replaced when patching. */
    public static void resumeJoin(Object chat, Object hash, boolean create, Object checkJoiner, Object activity, Object fragment, Object account) {}

    /** Whether a call or a voice chat is going on now. Replaced when patching. */
    public static boolean ongoingCall() { return false; }

    /** A chat's id. Replaced when patching. */
    public static long chatId(Object chat) { return 0L; }

    /** Whether a chat is a channel, whose voice chat Telegram calls a live stream. Replaced when patching. */
    public static boolean channel(Object chat) { return false; }
}
