package app.template.extension.zalo.call;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Attaches an inline ▶ Play button with a shifted 64×58dp touch hitbox onto recorded call bubbles
 * directly inside Zalo's chat screen ({@code chatlinelist}), keeping a safe ~11dp dead-zone above
 * the "GỌI LẠI" button so tapping Play never triggers an accidental redial.
 */
public final class CallBubblePlayer {
    private static final String TAG = "CallBubblePlayer";
    private static final WeakHashMap<View, Controller> CONTROLLERS = new WeakHashMap<>();
    private static final Map<Class<?>, Field[]> TEXT_FIELDS = new ConcurrentHashMap<>();

    private static final Pattern DURATION_VI = Pattern.compile("(?:(\\d+)\\s*phút\\s*)?(\\d+)\\s*giây");
    private static final Pattern DURATION_EN = Pattern.compile("(?:(\\d+)\\s*min(?:ute)?s?\\s*)?(\\d+)\\s*sec");
    private static final Pattern CLOCK_HHMM = Pattern.compile("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b");

    private CallBubblePlayer() {}

    public static void attach(View chatRoot) {
        if (Build.VERSION.SDK_INT < 29 || !(chatRoot instanceof ViewGroup root)) return;
        if (!app.template.extension.zalo.settings.ZenPrefs.bool(
                chatRoot.getContext(), app.template.extension.zalo.settings.ZenPrefs.CALL_BUBBLE_PLAY_BUTTON, true)) return;
        if (CONTROLLERS.containsKey(root)) return;
        Controller controller = new Controller(root);
        CONTROLLERS.put(root, controller);
        controller.install();
    }

    private static final class CallInfo {
        final View bubbleView;
        final String direction;
        final long durationSec;
        final String clock;

        CallInfo(View bubbleView, String direction, long durationSec, String clock) {
            this.bubbleView = bubbleView;
            this.direction = direction;
            this.durationSec = durationSec;
            this.clock = clock;
        }
    }

    private static final class Controller implements ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup root;
        private final Context context;
        private final float density;
        private final Handler main = new Handler(Looper.getMainLooper());
        private final int[] rootLoc = new int[2];
        private final int[] viewLoc = new int[2];
        private final List<PlayHitboxView> pool = new ArrayList<>();
        private final Map<View, CallInfo> rowCache = new WeakHashMap<>();

        private FrameLayout overlay;
        private View messageList;
        private View headerView;
        private List<RecordingLibrary.Recording> recordings = Collections.emptyList();
        private long lastLoadMs;

        private final ZenCallPlayback.Listener playbackListener = new ZenCallPlayback.Listener() {
            @Override public void onPlaybackChanged() {
                syncButtons();
            }
        };
        private Uri activeUri;
        private boolean playing;
        private int activeDurationMs;

        private final Runnable progressTick = new Runnable() {
            @Override public void run() {
                if (activeUri == null) return;
                ZenCallPlayback bus = ZenCallPlayback.get();
                if (!bus.isCurrent(activeUri)) {
                    playing = false;
                    activeDurationMs = 0;
                    activeUri = null;
                    refreshAllButtons();
                    return;
                }
                playing = bus.isPlaying(activeUri);
                activeDurationMs = bus.durationMs();
                for (PlayHitboxView btn : pool) {
                    if (btn.getVisibility() == View.VISIBLE && btn.boundUri != null && btn.boundUri.equals(activeUri)) {
                        btn.invalidate();
                    }
                }
                main.postDelayed(this, 60L);
            }
        };

        Controller(ViewGroup root) {
            this.root = root;
            this.context = root.getContext();
            this.density = context.getResources().getDisplayMetrics().density;
        }

        void install() {
            overlay = new FrameLayout(context) {
                @Override
                protected void dispatchDraw(Canvas canvas) {
                    if (messageList != null && messageList.isShown()) {
                        getLocationInWindow(rootLoc);
                        messageList.getLocationInWindow(viewLoc);
                        int top = Math.max(0, (viewLoc[1] - rootLoc[1]) + messageList.getPaddingTop());
                        int bottom = Math.min(getHeight(), (viewLoc[1] - rootLoc[1]) + messageList.getHeight() - messageList.getPaddingBottom());
                        int save = canvas.save();
                        canvas.clipRect(0, top, getWidth(), Math.max(top, bottom));
                        super.dispatchDraw(canvas);
                        canvas.restoreToCount(save);
                    } else {
                        super.dispatchDraw(canvas);
                    }
                }
            };
            overlay.setClipChildren(false);
            overlay.setClipToPadding(false);
            overlay.setElevation(24f * density);
            // Attached only while a call bubble is actually displayed: a match-parent overlay parked on the chat
            // root re-lays out the column and swallowed taps meant for embedded panes, so the group information
            // rows ("Ảnh, file, link") closed the pane instead of opening the gallery.

            refreshRecordings(true);
            ZenCallPlayback.get().addListener(playbackListener);
            if (root.isAttachedToWindow()) {
                root.getViewTreeObserver().addOnPreDrawListener(this);
            }
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    refreshRecordings(false);
                    v.getViewTreeObserver().addOnPreDrawListener(Controller.this);
                }

                @Override public void onViewDetachedFromWindow(View v) {
                    ZenCallPlayback.get().removeListener(playbackListener);
                    stopPlayback();
                    ViewTreeObserver vto = v.getViewTreeObserver();
                    if (vto.isAlive()) vto.removeOnPreDrawListener(Controller.this);
                }
            });
        }

        /** Attaches or detaches the bubble overlay, so an idle overlay never sits on top of the chat column. */
        private void setOverlayAttached(boolean attached) {
            if (overlay == null || root == null) return;
            boolean isAttached = overlay.getParent() == root;
            if (attached && !isAttached) {
                root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else if (!attached && isAttached) {
                root.removeView(overlay);
            }
        }

        private void refreshRecordings(boolean force) {
            long now = SystemClock.uptimeMillis();
            if (!force && (now - lastLoadMs) < 5000L) return;
            lastLoadMs = now;
            RecordingLibrary.loadAsync(context, list -> {
                if (list != null) {
                    recordings = list;
                    rowCache.clear();
                    if (overlay != null) overlay.invalidate();
                }
            });
        }

        @Override
        public boolean onPreDraw() {
            if (!root.isAttachedToWindow()) return true;
            if (FoldMessages.hasFullScreenPhotoEditor(root)) {
                setOverlayAttached(false);
                hidePoolFrom(0);
                return true;
            }
            if (messageList == null || !messageList.isAttachedToWindow()) {
                messageList = findByName(root, "chatlinelist");
            }
            if (headerView == null || !headerView.isAttachedToWindow()) {
                headerView = findByName(root, "zds_action_bar");
            }
            if (!(messageList instanceof ViewGroup list) || !list.isShown() || recordings.isEmpty()) {
                setOverlayAttached(false);
                hidePoolFrom(0);
                return true;
            }
            setOverlayAttached(true);

            overlay.getLocationInWindow(rootLoc);
            list.getLocationInWindow(viewLoc);
            int minVisY = (viewLoc[1] - rootLoc[1]) + list.getPaddingTop();
            int maxVisY = (viewLoc[1] - rootLoc[1]) + list.getHeight() - list.getPaddingBottom();

            String peerName = extractPeerName(headerView);
            boolean dark = ZaloUi.isDarkMode(context);
            int used = 0;

            int hitW = Math.round(64f * density);
            int hitH = Math.round(58f * density);
            int callbackBarH = Math.round(40f * density);
            int rightShift = Math.round(12f * density);
            int upShift = Math.round(3f * density);

            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (row == null || !row.isShown() || row.getHeight() < Math.round(70f * density)) continue;

                CallInfo info = rowCache.get(row);
                if (info == null) {
                    info = inspectCallRow(row);
                    if (info == null) continue;
                    rowCache.put(row, info);
                }

                RecordingLibrary.Recording rec = matchRecording(info, peerName);
                if (rec == null) continue;

                View bubble = info.bubbleView;
                if (!bubble.isShown() || bubble.getWidth() <= 0 || bubble.getHeight() <= 0) continue;
                bubble.getLocationInWindow(viewLoc);
                int bLeft = viewLoc[0] - rootLoc[0];
                int bTop = viewLoc[1] - rootLoc[1];
                int bRight = bLeft + bubble.getWidth();
                int bH = bubble.getHeight();

                int upperH = Math.max(Math.round(36f * density), bH - callbackBarH);
                int centerY = bTop + upperH / 2 - upShift;
                int x = bRight - hitW + rightShift;
                int y = centerY - hitH / 2;

                if (y + hitH < minVisY || y > maxVisY) continue;

                PlayHitboxView btn = acquireButton(used++);
                btn.bind(rec, dark);
                btn.setX(x);
                btn.setY(y);
                if (btn.getVisibility() != View.VISIBLE) btn.setVisibility(View.VISIBLE);
            }

            hidePoolFrom(used);
            return true;
        }

        private PlayHitboxView acquireButton(int index) {
            while (pool.size() <= index) {
                PlayHitboxView btn = new PlayHitboxView(context, this);
                int w = Math.round(64f * density);
                int h = Math.round(58f * density);
                overlay.addView(btn, new FrameLayout.LayoutParams(w, h));
                pool.add(btn);
            }
            return pool.get(index);
        }

        private void hidePoolFrom(int start) {
            for (int i = start; i < pool.size(); i++) {
                View v = pool.get(i);
                if (v.getVisibility() != View.GONE) v.setVisibility(View.GONE);
            }
        }

        private RecordingLibrary.Recording matchRecording(CallInfo info, String peerName) {
            RecordingLibrary.Recording best = null;
            int bestScore = Integer.MIN_VALUE;
            String normPeer = normalize(peerName);

            for (RecordingLibrary.Recording rec : recordings) {
                if (rec.isVideo() || rec.uri == null) continue;
                if (info.durationSec > 0 && rec.duration > 0) {
                    long recSec = rec.duration / 1000L;
                    if (Math.abs(recSec - info.durationSec) > 4L) continue;
                }
                int score = 0;
                if (!info.direction.isEmpty() && !rec.direction.isEmpty()) {
                    if (info.direction.equals(rec.direction)) score += 4;
                    else continue;
                }
                if (!info.clock.isEmpty() && rec.added > 0) {
                    String recClock = DateFormat.format("HH:mm", rec.added * 1000L).toString();
                    if (info.clock.equals(recClock)) score += 6;
                }
                if (!normPeer.isEmpty() && !rec.caller.isEmpty()) {
                    String normCaller = normalize(rec.caller);
                    if (normCaller.contains(normPeer) || normPeer.contains(normCaller)) score += 3;
                }
                if (score > bestScore || (score == bestScore && best != null && rec.added > best.added)) {
                    bestScore = score;
                    best = rec;
                }
            }
            return best;
        }

        void togglePlayback(RecordingLibrary.Recording rec, View anchor) {
            if (rec == null || rec.uri == null) return;
            anchor.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            ZenCallPlayback bus = ZenCallPlayback.get();

            if (bus.isCurrent(rec.uri)) {
                bus.toggle(context, rec.uri);
                playing = bus.isPlaying(rec.uri);
                activeDurationMs = bus.durationMs();
                refreshAllButtons();
                main.removeCallbacks(progressTick);
                if (bus.isCurrent(rec.uri)) main.post(progressTick);
                return;
            }

            bus.play(context, rec.uri, -1f);
            activeUri = rec.uri;
            playing = true;
            activeDurationMs = 0;
            refreshAllButtons();
            main.removeCallbacks(progressTick);
            main.post(progressTick);
        }

        private void syncButtons() {
            if (overlay == null) return;
            ZenCallPlayback bus = ZenCallPlayback.get();
            playing = activeUri != null && bus.isPlaying(activeUri);
            refreshAllButtons();
        }

        private void stopPlayback() {
            if (activeUri != null) {
                ZenCallPlayback bus = ZenCallPlayback.get();
                if (bus.isCurrent(activeUri)) bus.stop();
            }
            playing = false;
            activeUri = null;
            activeDurationMs = 0;
            main.removeCallbacks(progressTick);
        }

        private void refreshAllButtons() {
            for (PlayHitboxView btn : pool) {
                if (btn.getVisibility() == View.VISIBLE) btn.invalidate();
            }
        }

        float playbackProgress(Uri uri) {
            return ZenCallPlayback.get().progress(uri);
        }

        boolean isPlaying(Uri uri) {
            return ZenCallPlayback.get().isPlaying(uri);
        }
    }

    private static final class PlayHitboxView extends View {
        private final Controller controller;
        private final float density;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path playPath = new Path();
        private final RectF ringRect = new RectF();

        RecordingLibrary.Recording boundRec;
        Uri boundUri;
        boolean dark;

        PlayHitboxView(Context context, Controller controller) {
            super(context);
            this.controller = controller;
            this.density = context.getResources().getDisplayMetrics().density;
            setClickable(true);
            setFocusable(false);
            setContentDescription("Nghe ghi âm cuộc gọi");
            bgPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.2f * density);
            glyphPaint.setStyle(Paint.Style.FILL);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeCap(Paint.Cap.ROUND);
            ringPaint.setStrokeWidth(2.2f * density);
            setOnClickListener(v -> controller.togglePlayback(boundRec, v));
        }

        void bind(RecordingLibrary.Recording rec, boolean dark) {
            this.boundRec = rec;
            this.boundUri = rec != null ? rec.uri : null;
            this.dark = dark;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float d = density;
            // Visual 28dp circle sits slightly lower-left inside the 64x58dp hitbox so the extra
            // touch target extends upward & rightward away from the "GỌI LẠI" divider.
            float r = 14f * d;
            float cx = getWidth() * 0.5f - 4f * d;
            float cy = getHeight() * 0.5f + 4f * d;

            boolean active = controller.isPlaying(boundUri);
            int accent = dark ? 0xFF2D8CFF : 0xFF0068FF;

            bgPaint.setColor(active ? accent : (dark ? 0x292D8CFF : 0x240068FF));
            canvas.drawCircle(cx, cy, r, bgPaint);

            borderPaint.setColor(active ? accent : (dark ? 0x732D8CFF : 0x660068FF));
            canvas.drawCircle(cx, cy, r, borderPaint);

            float prog = controller.playbackProgress(boundUri);
            if (prog > 0f) {
                ringPaint.setColor(0xFFFFFFFF);
                ringRect.set(cx - r + 1.2f * d, cy - r + 1.2f * d, cx + r - 1.2f * d, cy + r - 1.2f * d);
                canvas.drawArc(ringRect, -90f, prog * 360f, false, ringPaint);
            }

            glyphPaint.setColor(active ? 0xFFFFFFFF : accent);
            if (active) {
                float bw = 2.4f * d;
                float bh = 4.6f * d;
                float gap = 1.6f * d;
                canvas.drawRoundRect(cx - gap - bw, cy - bh, cx - gap, cy + bh, 1f * d, 1f * d, glyphPaint);
                canvas.drawRoundRect(cx + gap, cy - bh, cx + gap + bw, cy + bh, 1f * d, 1f * d, glyphPaint);
            } else {
                playPath.reset();
                playPath.moveTo(cx - 3.2f * d, cy - 4.8f * d);
                playPath.lineTo(cx + 5.0f * d, cy);
                playPath.lineTo(cx - 3.2f * d, cy + 4.8f * d);
                playPath.close();
                canvas.drawPath(playPath, glyphPaint);
            }
        }
    }

    private static CallInfo inspectCallRow(View row) {
        List<String> texts = new ArrayList<>(6);
        collectTexts(row, texts, 0);
        if (texts.isEmpty()) return null;

        boolean hasCallLabel = false;
        boolean hasCallback = false;
        String direction = "";
        long durationSec = 0;
        String clock = "";

        for (String raw : texts) {
            if (raw == null || raw.isEmpty()) continue;
            String lower = raw.toLowerCase(Locale.ROOT);
            if (lower.contains("cuộc gọi") || lower.contains("voice call") || lower.contains("video call")) {
                hasCallLabel = true;
                if (lower.contains("đi") || lower.contains("outgoing")) direction = "OUT";
                else if (lower.contains("đến") || lower.contains("incoming")) direction = "IN";
            }
            if (lower.equals("gọi lại") || lower.equals("call back")) {
                hasCallback = true;
            }
            if (durationSec == 0) {
                Matcher mv = DURATION_VI.matcher(lower);
                if (mv.find()) {
                    long m = mv.group(1) != null ? Long.parseLong(mv.group(1)) : 0;
                    long s = Long.parseLong(mv.group(2));
                    durationSec = m * 60L + s;
                } else {
                    Matcher me = DURATION_EN.matcher(lower);
                    if (me.find()) {
                        long m = me.group(1) != null ? Long.parseLong(me.group(1)) : 0;
                        long s = Long.parseLong(me.group(2));
                        durationSec = m * 60L + s;
                    }
                }
            }
            if (clock.isEmpty()) {
                Matcher mc = CLOCK_HHMM.matcher(raw);
                if (mc.find()) {
                    clock = String.format(Locale.ROOT, "%02d:%02d",
                        Integer.parseInt(mc.group(1)), Integer.parseInt(mc.group(2)));
                }
            }
        }

        if (!hasCallLabel || !hasCallback || durationSec <= 0) return null;
        View bubble = findBubbleView(row);
        return new CallInfo(bubble != null ? bubble : row, direction, durationSec, clock);
    }

    private static View findBubbleView(View row) {
        if (!(row instanceof ViewGroup vg)) return row;
        float d = row.getResources().getDisplayMetrics().density;
        int minW = Math.round(140f * d);
        int minH = Math.round(68f * d);
        View best = null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View ch = vg.getChildAt(i);
            if (ch == null || !ch.isShown()) continue;
            if (ch.getWidth() >= minW && ch.getHeight() >= minH && ch.getWidth() < row.getWidth() * 0.90f) {
                if (best == null || ch.getHeight() > best.getHeight()) best = ch;
            }
        }
        return best != null ? best : row;
    }

    private static void collectTexts(Object target, List<String> out, int depth) {
        if (target == null || depth > 3) return;
        if (target instanceof TextView tv) {
            CharSequence cs = tv.getText();
            if (cs != null && cs.length() > 0) out.add(cs.toString());
            return;
        }
        if (target instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTexts(vg.getChildAt(i), out, depth + 1);
            }
        }
        for (Field f : textFieldsOf(target.getClass())) {
            try {
                Object val = f.get(target);
                if (val instanceof CharSequence cs) {
                    if (cs.length() > 0) out.add(cs.toString());
                } else if (val != null && depth < 2) {
                    String name = val.getClass().getName();
                    if (!name.startsWith("android.") && !name.startsWith("java.")) {
                        collectTexts(val, out, depth + 1);
                    }
                }
            } catch (Throwable ignored) { }
        }
    }

    private static Field[] textFieldsOf(Class<?> cls) {
        return TEXT_FIELDS.computeIfAbsent(cls, type -> {
            List<Field> found = new ArrayList<>();
            for (Class<?> c = type; c != null && c != Object.class && c != View.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    Class<?> ft = f.getType();
                    if (CharSequence.class.isAssignableFrom(ft) || !ft.isPrimitive()) {
                        String n = ft.getName();
                        if (CharSequence.class.isAssignableFrom(ft)
                                || (!n.startsWith("android.") && !n.startsWith("java."))) {
                            f.setAccessible(true);
                            found.add(f);
                        }
                    }
                }
            }
            return found.toArray(new Field[0]);
        });
    }

    private static String extractPeerName(View header) {
        if (header == null) return "";
        List<String> texts = new ArrayList<>(4);
        collectTexts(header, texts, 0);
        for (String s : texts) {
            if (s != null && s.trim().length() >= 2 && !s.contains("truy cập")) return s.trim();
        }
        return "";
    }

    private static View findByName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id != 0 ? root.findViewById(id) : null;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd')
            .trim();
    }
}
