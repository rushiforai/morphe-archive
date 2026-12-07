package e.e.a;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.os.SystemClock;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import java.util.WeakHashMap;

import com.sauzask.nicoid.NicoidPopupViewService;

/** A bounded coast for confirmed single-finger moves, shared by the four floating players. */
public final class FloatingInertia {
    private static final String KEY = "floating_player_inertia";
    private static final long SAMPLE_WINDOW_MS = 90;
    private static final float DURATION_MS = 300f;
    private static final WeakHashMap<View, Gesture> gestures = new WeakHashMap<>();
    private static final WeakHashMap<View, Flight> flights = new WeakHashMap<>();

    private FloatingInertia() {}

    @SuppressWarnings("deprecation")
    public static void install(PreferenceActivity activity) {
        Preference existing = activity.findPreference(KEY);
        if (existing != null && !(existing instanceof CheckBoxPreference)) return;
        CheckBoxPreference option = (CheckBoxPreference) existing;
        if (option == null) {
            Preference player = activity.findPreference("nicoid_group_205_10");
            PreferenceGroup group = player instanceof PreferenceGroup
                    ? (PreferenceGroup) player : activity.getPreferenceScreen();
            if (group == null) return;
            option = new CheckBoxPreference(activity);
            option.setKey(KEY);
            option.setDefaultValue(Boolean.TRUE);
            option.setOrder(10);
            group.addPreference(option);
        }
        option.setTitle(PanelUi.tr(activity, "小窓の慣性移動", "Floating player inertia", "浮動播放器慣性移動"));
        option.setSummary(PanelUi.tr(activity,
                "ポップアップやミニプレーヤーを速く払うと、指を離したあとに少し滑ります",
                "A quick flick lets the popup or mini player glide briefly after release",
                "快速滑動後，彈出播放器和迷你播放器會在放手後短暫滑行"));
    }

    private static boolean enabled(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getBoolean(KEY, true);
    }

    public static void observe(View view, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            interrupt(view);
            if (enabled(view.getContext())) {
                Gesture gesture = new Gesture();
                gesture.add(event);
                gestures.put(view, gesture);
            }
            return;
        }
        if (action == MotionEvent.ACTION_CANCEL || event.getPointerCount() != 1) {
            gestures.remove(view);
            return;
        }
        Gesture gesture = gestures.get(view);
        if (gesture != null && action == MotionEvent.ACTION_MOVE) gesture.add(event);
    }

    private static void interrupt(View view) {
        gestures.remove(view);
        Flight flight = flights.remove(view);
        if (flight != null) {
            view.removeCallbacks(flight);
            if (flight.sameSurface()) flight.commit();
        }
    }

    public static void videoPopup(Object owner, View view, MotionEvent event) {
        if (event.getActionMasked() != MotionEvent.ACTION_UP || !(owner instanceof NicoidPopupViewService)) return;
        NicoidPopupViewService popup = (NicoidPopupViewService) owner;
        if (!PopupTouch125.dragging(owner) || popup.f0 != 0 || !NicoidPopupViewService.o0
                || popup.a != view || popup.U == null) return;
        Gesture gesture = take(view, event);
        if (gesture == null) return;
        Flight flight = new Flight(view, popup.b, popup.U, popup, null, null);
        flight.start(gesture, event.getRawX() - popup.n, event.getRawY() - popup.l - popup.m,
                popup.o - view.getWidth(), videoPopupHeight(owner) - view.getHeight());
    }

    public static int videoPopupHeight(Object owner) {
        NicoidPopupViewService popup = (NicoidPopupViewService) owner;
        View view = popup.a;
        if (view != null && view.isAttachedToWindow()) {
            Rect frame = new Rect();
            view.getWindowVisibleDisplayFrame(frame);
            if (frame.height() > 0) return frame.height();
        }
        return Math.max(0, popup.p - Math.max(0, popup.l));
    }

    public static void livePopup(NicolivePlayerFrame frame, MotionEvent event) {
        NicoliveService popup = frame.owner;
        if (!frame.dragging || frame.pinched || frame.resizing || popup == null
                || popup.popup != frame || popup.popupParams == null) return;
        Gesture gesture = take(frame, event);
        if (gesture == null) return;
        Flight flight = new Flight(frame, popup.manager, popup.popupParams, null, null, null);
        android.util.DisplayMetrics display = popup.getResources().getDisplayMetrics();
        flight.start(gesture, frame.originX + event.getRawX() - frame.downX,
                frame.originY + event.getRawY() - frame.downY,
                display.widthPixels - popup.popupParams.width, display.heightPixels - popup.popupParams.height);
    }

    public static void videoMiniInput(VideoMiniPlayer.Gestures mini, MotionEvent event) {
        observe(mini.panel, event);
    }

    public static boolean videoMiniRelease(VideoMiniPlayer.Gestures mini, MotionEvent event) {
        View panel = mini.panel;
        Gesture gesture = take(panel, event);
        if (gesture == null || !(panel.getParent() instanceof View)) return false;
        View parent = (View) panel.getParent();
        Flight flight = new Flight(panel, null, null, null, mini, null);
        flight.start(gesture, mini.initialLeft + event.getRawX() - mini.downX,
                mini.initialTop + event.getRawY() - mini.downY,
                parent.getWidth() - mini.width, parent.getHeight() - panel.getHeight());
        return true;
    }

    public static void liveMini(NicoliveFloatingMini206 mini, MotionEvent event) {
        if (!mini.dragged || mini.scaled || mini.edgeResize || !(mini.getParent() instanceof View)) return;
        Gesture gesture = take(mini, event);
        if (gesture == null) return;
        View parent = (View) mini.getParent();
        Flight flight = new Flight(mini, null, null, null, null, mini);
        flight.start(gesture, mini.initialX + event.getRawX() - mini.downX,
                mini.initialY + event.getRawY() - mini.downY,
                parent.getWidth() - mini.getWidth(), parent.getHeight() - mini.getHeight());
    }

    private static Gesture take(View view, MotionEvent event) {
        if (event.getActionMasked() != MotionEvent.ACTION_UP) return null;
        Gesture gesture = gestures.remove(view);
        if (gesture == null || !view.isAttachedToWindow() || !view.isShown()
                || !enabled(view.getContext())) return null;
        gesture.add(event);
        return gesture;
    }

    static float clamp(float position, float max) {
        return Math.max(0, Math.min(position, Math.max(0, max)));
    }

    static float distanceFactor(float vx, float vy, float density) {
        float speed = (float) Math.hypot(vx, vy);
        if (speed < 450 * density) return 0f;
        return Math.min(DURATION_MS / 3000f, 112 * density / speed);
    }

    static float progress(float fraction) {
        float remaining = 1f - Math.max(0f, Math.min(fraction, 1f));
        return 1f - remaining * remaining * remaining;
    }

    private static final class Gesture {
        private final long[] times = new long[32];
        private final float[] xs = new float[32];
        private final float[] ys = new float[32];
        private int samples;

        void add(MotionEvent event) {
            int index = samples++ % times.length;
            times[index] = event.getEventTime();
            xs[index] = event.getRawX();
            ys[index] = event.getRawY();
        }

        int anchor() {
            int last = (samples - 1) % times.length;
            int anchor = last;
            for (int offset = 1; offset < Math.min(samples, times.length); offset++) {
                int index = (samples - 1 - offset) % times.length;
                if (times[last] - times[index] > SAMPLE_WINDOW_MS) break;
                anchor = index;
            }
            return anchor;
        }
    }

    private static final class Flight implements Runnable {
        private final View view;
        private final WindowManager manager;
        private final WindowManager.LayoutParams window;
        private final NicoidPopupViewService videoPopup;
        private final VideoMiniPlayer.Gestures videoMini;
        private final NicoliveFloatingMini206 liveMini;
        private final Object parent;
        private final int width, height, parentWidth, parentHeight, orientation;
        private float startX, startY, maxX, maxY, distanceX, distanceY;
        private float x, y;
        private long startTime;
        private boolean positioned;

        Flight(View view, WindowManager manager, WindowManager.LayoutParams window,
               NicoidPopupViewService videoPopup, VideoMiniPlayer.Gestures videoMini,
               NicoliveFloatingMini206 liveMini) {
            this.view = view;
            this.manager = manager;
            this.window = window;
            this.videoPopup = videoPopup;
            this.videoMini = videoMini;
            this.liveMini = liveMini;
            parent = view.getParent();
            orientation = view.getResources().getConfiguration().orientation;
            width = view.getWidth();
            height = view.getHeight();
            parentWidth = parent instanceof View ? ((View) parent).getWidth() : 0;
            parentHeight = parent instanceof View ? ((View) parent).getHeight() : 0;
        }

        void start(Gesture gesture, float requestedX, float requestedY, float limitX, float limitY) {
            maxX = limitX;
            maxY = limitY;
            startX = clamp(requestedX, maxX);
            startY = clamp(requestedY, maxY);
            if (!position(startX, startY)) return;
            int last = (gesture.samples - 1) % gesture.times.length;
            int anchor = gesture.anchor();
            long elapsed = gesture.times[last] - gesture.times[anchor];
            if (elapsed >= 16 && ValueAnimator.areAnimatorsEnabled()) {
                float vx = (gesture.xs[last] - gesture.xs[anchor]) * 1000 / elapsed;
                float vy = (gesture.ys[last] - gesture.ys[anchor]) * 1000 / elapsed;
                float density = view.getResources().getDisplayMetrics().density;
                float factor = distanceFactor(vx, vy, density);
                distanceX = vx * factor;
                distanceY = vy * factor;
            }
            if (clamp(startX + distanceX, maxX) == startX && clamp(startY + distanceY, maxY) == startY) {
                commit();
                return;
            }
            startTime = SystemClock.uptimeMillis();
            flights.put(view, this);
            view.postOnAnimation(this);
        }

        boolean sameSurface() {
            return view.isAttachedToWindow() && view.getParent() == parent
                    && view.getResources().getConfiguration().orientation == orientation
                    && view.getWidth() == width && view.getHeight() == height
                    && (videoPopup == null || videoPopup.a == view && videoPopup.U == window)
                    && (!(parent instanceof View) || (((View) parent).getWidth() == parentWidth
                            && ((View) parent).getHeight() == parentHeight));
        }

        @Override public void run() {
            if (flights.get(view) != this) return;
            if (!sameSurface() || !view.isShown()) {
                flights.remove(view);
                if (videoPopup != null && videoPopup.a == view && videoPopup.U == window) commit();
                return;
            }
            float fraction = (SystemClock.uptimeMillis() - startTime) / DURATION_MS;
            float travel = progress(fraction);
            if (!position(clamp(startX + distanceX * travel, maxX),
                          clamp(startY + distanceY * travel, maxY))) {
                flights.remove(view);
                return;
            }
            if (fraction >= 1 || (x == clamp(startX + distanceX, maxX)
                    && y == clamp(startY + distanceY, maxY))) {
                flights.remove(view);
                commit();
            } else {
                view.postOnAnimation(this);
            }
        }

        private boolean position(float nextX, float nextY) {
            if (window != null) {
                if (manager == null) return false;
                int newX = Math.round(nextX);
                int newY = Math.round(nextY);
                if (window.x != newX || window.y != newY) {
                    window.x = newX;
                    window.y = newY;
                    try {
                        manager.updateViewLayout(view, window);
                    } catch (IllegalArgumentException detached) {
                        return false;
                    }
                }
                if (videoPopup != null) {
                    NicoidPopupViewService.u0 = newX;
                    NicoidPopupViewService.v0 = newY;
                }
            } else if (liveMini != null) {
                if (Math.round(x) != Math.round(nextX) || Math.round(y) != Math.round(nextY)
                        || !positioned) {
                    liveMini.layoutAt(width, nextX, nextY);
                }
            } else {
                view.setX(nextX);
                view.setY(nextY);
            }
            x = nextX;
            y = nextY;
            positioned = true;
            return true;
        }

        void commit() {
            if (videoPopup != null) {
                videoPopup.Q.edit().putInt("pop_pox", window.x).putInt("pop_poy", window.y).apply();
            } else if (videoMini != null) {
                videoMini.commitTranslation();
            }
        }
    }
}
