package app.template.extension.zalo.call;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.lock.ChatLock;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;

/**
 * Play button on the chat message of a call that has a recording, below the message's own button ("Call back"
 * or "Join") and in its style. Zalo's rows draw themselves on a canvas, so the button is drawn as well and its
 * taps are taken from the row's touch handler. Main thread, except {@link #recordingsChanged}.
 *
 * <p>shortcut: TalkBack sees the row as one element, so the button cannot be reached with it; the same
 * recordings are in the chat's info. Give the row an accessibility action if that is not enough.
 */
public final class CallBubble {
    private CallBubble() { }

    private static final String TAG = "CallBubble";
    /** The strip under "Call back", which is as high. */
    private static final float STRIP_DP = 38;
    /** From the text to the strip when the message has no "Call back". */
    private static final float STRIP_GAP_DP = 10;
    /** Between "Join" and the button of a group call. */
    private static final float GROUP_GAP_DP = 8;
    /** How far a recording may stick out of its call: the message has the server's clock and whole seconds. */
    private static final long CLOCK_SLACK_MS = 5000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService FILES = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "NezumiCallBubble");
        thread.setDaemon(true);
        return thread;
    });
    /** Call rows and what they show; rows are reused for other messages. */
    private static final WeakHashMap<View, Bubble> BUBBLES = new WeakHashMap<>();
    private static final RecordingPlayer.PlayIcon VIDEO_ICON = new RecordingPlayer.PlayIcon();
    /** Sound wave, the icon of a voice recording: half the height of each bar, in 1/24 of the icon. */
    private static final float[] WAVE = {2.5f, 6, 10, 5, 2.5f};
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint TEXT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final class Bubble {
        final WeakReference<Object> message;
        String uid;
        /** The button shows when there is one. */
        List<CallRecording> recordings = Collections.emptyList();
        final RectF button = new RectF();
        String label;
        boolean video;
        /** Of the strip in a 1-1 call's message. */
        int stripTop;
        boolean pressed;

        Bubble(Object message) {
            this.message = new WeakReference<>(message);
        }
    }

    // ---- hooks ----

    /** In {@code ChatRowCallTime.w1}: the height of the bubble, with the strip when there is a recording. */
    public static int callHeight(View row, int height) {
        try {
            return hasButton(row) ? height + gap(row) + ZaloUi.px(row.getContext(), STRIP_DP) : height;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "no room made for the play button", failure);
            return height;
        }
    }

    /** In {@code ChatRowCallTime.f1}: the same for the layout, where the bubble ends at {@code bottom} so far. */
    public static int callBottom(View row, int bottom) {
        try {
            if (!hasButton(row)) return bottom;
            int top = bottom + gap(row);
            bubble(row).stripTop = top;
            return top + ZaloUi.px(row.getContext(), STRIP_DP);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "play button not placed", failure);
            return bottom;
        }
    }

    /** In {@code ChatRowCallTime.T(Canvas)}, once the bubble is drawn. */
    public static void drawCall(View row, Canvas canvas) {
        try {
            if (!hasButton(row)) return;
            Bubble bubble = bubble(row);
            // Not laid out with the button yet.
            if (bubble.stripTop == 0) return;
            int left = (Integer) field(row, "Q");
            int right = (Integer) field(row, "R");
            int top = bubble.stripTop;
            canvas.drawLine(left, top, right, top, (Paint) field(row, "M6"));
            bubble.button.set(left, top, right, top + ZaloUi.px(row.getContext(), STRIP_DP));
            TEXT.set((Paint) field(row, "R7"));
            drawLabel(row, canvas, bubble, bubble.label.toUpperCase(Locale.ROOT));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "play button not drawn", failure);
        }
    }

    /** In {@code ChatRowGroupCall.z1}: the height of the content, with the button when there is a recording. */
    public static int groupHeight(View row, int height) {
        try {
            return hasButton(row) ? height + (Integer) field(row, "E7") + ZaloUi.px(row.getContext(), GROUP_GAP_DP) : height;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "no room made for the play button", failure);
            return height;
        }
    }

    /** Start of {@code ChatRowGroupCall.W(Canvas)}: a button like "Join", below it. */
    public static void drawGroup(View row, Canvas canvas) {
        try {
            if (!hasButton(row)) return;
            Context context = row.getContext();
            Bubble bubble = bubble(row);
            int left = (Integer) field(row, "F7");
            int height = (Integer) field(row, "E7");
            int top = (Integer) field(row, "G7") + height + ZaloUi.px(context, GROUP_GAP_DP);
            RectF button = bubble.button;
            button.set(left, top, left + (Integer) field(row, "D7"), top + height);
            boolean dark = ZaloUi.isDarkMode(context);
            int accent = ZaloUi.accentColor(dark);
            FILL.setColor(accent & 0x00FFFFFF | (dark ? 0x59000000 : 0x26000000));
            float corner = Math.min(ZaloUi.px(context, 20), button.height() / 2);
            canvas.drawRoundRect(button, corner, corner, FILL);
            TEXT.set((Paint) field(row, "x7"));
            // The accent is hard to read on the dark bubble.
            TEXT.setColor(dark ? 0xFFFFFFFF : accent);
            drawLabel(row, canvas, bubble, bubble.label);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "play button not drawn", failure);
        }
    }

    private static boolean hasButton(View row) {
        Bubble bubble = bubble(row);
        return bubble != null && !bubble.recordings.isEmpty();
    }

    /** 0 below "Call back": its strip (shown when F7 is set) ends where the bubble does. */
    private static int gap(View row) throws ReflectiveOperationException {
        return (Boolean) field(row, "F7") ? 0 : ZaloUi.px(row.getContext(), STRIP_GAP_DP);
    }

    /** Icon and label in the middle of the button, in {@link #TEXT}'s style. */
    private static void drawLabel(View row, Canvas canvas, Bubble bubble, String label) {
        RectF button = bubble.button;
        int icon = ZaloUi.px(row.getContext(), bubble.video ? 10 : 16);
        int space = ZaloUi.px(row.getContext(), 5);
        if (bubble.pressed) TEXT.setAlpha(128);
        TEXT.setTextAlign(Paint.Align.LEFT);
        float room = button.width() - icon - space - 2 * ZaloUi.px(row.getContext(), 4);
        float width = TEXT.measureText(label);
        if (width > room) {
            TEXT.setTextSize(TEXT.getTextSize() * room / width);
            width = room;
        }
        int x = Math.round(button.centerX() - (icon + space + width) / 2);
        int y = Math.round(button.centerY() - icon / 2f);
        if (bubble.video) {
            VIDEO_ICON.paint.setColor(TEXT.getColor());
            VIDEO_ICON.setBounds(x, y, x + icon, y + icon);
            VIDEO_ICON.draw(canvas);
        } else {
            float unit = icon / 24f;
            FILL.setColor(TEXT.getColor());
            for (int bar = 0; bar < WAVE.length; bar++) {
                float middle = x + (2 + 5 * bar) * unit;
                canvas.drawRoundRect(middle - 1.25f * unit, button.centerY() - WAVE[bar] * unit,
                    middle + 1.25f * unit, button.centerY() + WAVE[bar] * unit, 1.25f * unit, 1.25f * unit, FILL);
            }
        }
        canvas.drawText(label, x + icon + space, button.centerY() - (TEXT.ascent() + TEXT.descent()) / 2, TEXT);
    }

    /** Start of {@code ChatRow.Q1}, for every kind of row. True when the touch is the play button's. */
    public static boolean onTouch(View row, float x, float y, int action, MotionEvent event) {
        Bubble bubble = BUBBLES.get(row);
        if (bubble == null) return false;
        try {
            if (action == MotionEvent.ACTION_DOWN) {
                bubble.pressed = bubble == bubble(row) && !bubble.recordings.isEmpty() && bubble.button.contains(x, y);
                return bubble.pressed;
            }
            if (!bubble.pressed) return false;
            if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) return true;
            bubble.pressed = false;
            // A long press has already opened the message's menu.
            if (action == MotionEvent.ACTION_UP && bubble.button.contains(x, y)
                && event.getEventTime() - event.getDownTime() < ViewConfiguration.getLongPressTimeout()) open(bubble);
            return true;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "play button tap failed", failure);
            return false;
        }
    }

    private static void open(Bubble bubble) {
        Activity activity = UpdateChecker.resumedActivity();
        if (activity == null) return;
        List<CallRecording> call = bubble.recordings;
        ChatLock.requireAuth(activity, bubble.uid, () -> RecordingsPage.show(activity, bubble.uid, call), null);
    }

    // ---- which recordings ----

    /** A recording was saved or deleted (any thread): rows on screen look again. */
    static void recordingsChanged() {
        MAIN.post(() -> {
            List<View> rows = new ArrayList<>(BUBBLES.keySet());
            BUBBLES.clear();
            for (View row : rows) measureAgain(row);
        });
    }

    private static void measureAgain(View row) {
        try {
            row.getClass().getField("K").setBoolean(row, false); // "measured"
        } catch (ReflectiveOperationException failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call message not measured again", failure);
        }
        row.requestLayout();
        row.invalidate();
    }

    /** What {@code row} shows now; null without a message. */
    private static Bubble bubble(View row) {
        try {
            Object message = row.getClass().getField("i").get(row);
            if (message == null) return null;
            Bubble bubble = BUBBLES.get(row);
            if (bubble != null && bubble.message.get() == message) return bubble;
            bubble = new Bubble(message);
            BUBBLES.put(row, bubble);
            read(row, message, bubble);
            return bubble;
        } catch (ReflectiveOperationException failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call message fields unavailable", failure);
            return null;
        }
    }

    private static void read(View row, Object message, Bubble bubble) throws ReflectiveOperationException {
        Object content = field(message, "F1");
        Object call = content == null ? null : field(content, "l");
        Object id = field(message, "b");
        String account = ZaloEnv.currentAccount(Patch.CALL_RECORDING);
        if (call == null || id == null || account == null) return;
        bubble.uid = (String) field(id, "c");
        Context context = row.getContext();
        List<CallRecording> all = RecordingIndex.listed(context, account, bubble.uid);
        long startedAt = (Long) field(message, "k");
        if (all.isEmpty()) return;
        List<CallRecording> listed = ofCall(all, account.equals(field(message, "c")), startedAt, (Long) field(call, "d"),
            (Integer) field(call, "f"));
        if (listed.isEmpty()) return;
        show(bubble, listed, ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context));
        // Files are almost always there, so the button shows at once and goes when they are not.
        FILES.execute(() -> {
            List<CallRecording> found = new ArrayList<>(listed);
            found.removeIf(recording -> !RecordingIndex.exists(context, recording));
            if (found.size() == listed.size()) return;
            MAIN.post(() -> {
                show(bubble, found, ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context));
                measureAgain(row);
            });
        });
    }

    private static void show(Bubble bubble, List<CallRecording> recordings, boolean vi) {
        bubble.recordings = recordings;
        bubble.video = hasVideo(recordings);
        bubble.label = label(recordings, vi);
    }

    private static boolean hasVideo(List<CallRecording> recordings) {
        for (CallRecording one : recordings) if (one.video) return true;
        return false;
    }

    static String label(List<CallRecording> recordings, boolean vi) {
        boolean video = hasVideo(recordings);
        String label = vi ? (video ? "Xem bản ghi" : "Nghe bản ghi") : video ? "Watch recording" : "Play recording";
        return recordings.size() < 2 ? label : label + " (" + recordings.size() + ")";
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    /**
     * The recordings that are surely of one call: those with its id. A 1-1 recording without an id must have
     * the call's direction and lie between its start, which is the message's time, and its end.
     */
    static List<CallRecording> ofCall(List<CallRecording> chat, boolean outgoing, long startedAt, long seconds, int callId) {
        List<CallRecording> found = new ArrayList<>();
        for (CallRecording one : chat) {
            boolean same = one.callId != 0 ? one.callId == callId
                : !one.uid.startsWith("group_") && seconds > 0 && one.outgoing == outgoing
                    && one.startedAt >= startedAt - CLOCK_SLACK_MS
                    && one.endedAt <= startedAt + seconds * 1000 + CLOCK_SLACK_MS;
            if (same) found.add(one);
        }
        return found;
    }
}
