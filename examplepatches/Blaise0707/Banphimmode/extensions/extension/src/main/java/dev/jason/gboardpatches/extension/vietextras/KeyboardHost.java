package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntConsumer;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowFloatingPanelRuntime;

/** Tracks the visible key area and provides popup helpers. Main thread only. */
final class KeyboardHost {
    static final String TAG = "GboardVietExtras";
    static final int STRIP_DP = 44;
    static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<View> anchorRef = new WeakReference<>(null);
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static final int SAMPLE_MS = 350;
    private static final int SAMPLE_TRIES = 8;
    private static final String KEY_LETTERS = "letters_";
    private static final String KEY_TARGET = "target_";
    private static final String FLOATING = "floating";
    /** Sizes below which something is no key area. A floating or sideways one can be small. */
    private static final int LEAST_HEIGHT_DP = 90;
    private static final int LEAST_WIDTH_DP = 160;

    private static Frame letters;
    /** From an earlier run, so good enough until the letters have been seen again. */
    private static boolean lettersFromDisk;
    /** Size and place of the keys that {@link #letters} was measured with. */
    private static int seenHeight;
    private static int seenY;
    /** The mode that {@link #letters} belongs to. */
    private static String lettersMode = "";
    /** Height that Gboard calculated for the letter keys, for each {@link #family}. */
    private static final Map<String, Integer> LETTER_TARGETS = new HashMap<>();
    /** How the keyboard was arranged in the last frame; see {@link #modeOf}. */
    private static String mode = "";
    private static WeakReference<View> floatingAsked = new WeakReference<>(null);
    private static int floatingAt;
    private static boolean floating;
    private static int sampleTries;
    private static Watcher watcher;
    /** Until when a feature counts as missing; MAX_VALUE for one that is there. */
    private static final Map<String, Long> FEATURES = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Boolean> KEYBOARD_CLASSES = new HashMap<>();
    /** Nothing here can work before the first unlock after a restart: no settings, no stickers. */
    private static boolean unlocked;
    private static final List<View> FOUND = new ArrayList<>();
    private static final Set<View> SHOWN_BEFORE =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static WeakReference<View> picked = new WeakReference<>(null);
    /** When to look at a view again; MAX_VALUE once it was found to have letters. */
    private static final Map<View, Long> LETTERS = new WeakHashMap<>();
    private static final Runnable SAMPLE = KeyboardHost::sampleTheme;
    private static final Map<String, String> toSave = new HashMap<>();
    private static final Runnable SAVE = () -> attempt("save", KeyboardHost::save);
    private static EditorInfo shownFor;
    private static boolean updateQueued;
    private static PopupWindow chips;
    private static final Runnable HIDE_CHIPS = KeyboardHost::hideChips;

    /** Where the keyboard is in its window: toolbar from top to keysTop, keys down to bottom. */
    static final class Frame {
        final int x;
        final int width;
        final int top;
        final int keysTop;
        final int bottom;
        /** Height of the window all of this was measured in. */
        final int window;

        Frame(int x, int width, int top, int keysTop, int bottom, int window) {
            this.x = x;
            this.width = width;
            this.top = top;
            this.keysTop = keysTop;
            this.bottom = bottom;
            this.window = window;
        }

        /** The keyboard stays at the bottom, also when its window grows or shrinks. */
        Frame inWindowOf(View view) {
            int now = view.getRootView().getHeight();
            int by = now - window;
            return now <= 0 || by == 0 ? this
                    : new Frame(x, width, top + by, keysTop + by, bottom + by, now);
        }

        /** A floating keyboard moves, so only its sizes are worth remembering. */
        Frame around(View keys) {
            int[] origin = new int[2];
            keys.getLocationInWindow(origin);
            return new Frame(origin[0], shownWidth(keys), origin[1] - (keysTop - top), origin[1],
                    origin[1] + shownHeight(keys), keys.getRootView().getHeight());
        }

        int height() {
            return bottom - top;
        }

        boolean sameSize(Frame other) {
            return width == other.width && height() == other.height()
                    && keysTop - top == other.keysTop - other.top;
        }

        boolean samePlace(Frame other) {
            return x == other.x && top == other.top;
        }
    }

    // Modes

    static boolean isSideways(View view) {
        return view.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
    }

    /**
     * Whether the keyboard floats above the app. Apps are not told of a floating keyboard, which
     * confirms what its name says; so a docked one is never taken for floating.
     */
    static boolean isFloating(View keys) {
        View base = KeyboardParts.base(keys);
        if (base != null ? KeyboardParts.isDocked(base)
                : keys.getWidth() > screenWidth(keys) * 0.9f) {
            return false;
        }
        int[] origin = new int[2];
        keys.getLocationInWindow(origin);
        int at = origin[1] * 31 + keys.getHeight();
        if (floatingAsked.get() != keys || floatingAt != at) {
            floating = keyboardTop(keys) < 0;
            floatingAsked = new WeakReference<>(keys);
            floatingAt = at;
        }
        return floating;
    }

    /** Known also while Gboard is still measuring, when places are not. */
    private static String family(View view) {
        View base = KeyboardParts.base(view);
        return (isSideways(view) ? "side" : "up")
                + (base == null || KeyboardParts.isDocked(base) ? "" : "_" + FLOATING);
    }

    /**
     * Upright or sideways, floating, or how wide: one-handed keys are narrower. Everything that
     * was measured or changed in one mode is wrong in another.
     */
    static String modeOf(View keys) {
        return isFloating(keys) ? (isSideways(keys) ? "side_" : "up_") + FLOATING
                : (isSideways(keys) ? "side_" : "up_") + keys.getWidth();
    }

    private static void modeChanged() {
        hidden();
        EmojiBar.removeAll();
        TelexSwipe.modeChanged();
        GboardTopRowFloatingPanelRuntime.dismiss();
        LETTERS.clear();
        if (watcher != null) watcher.window.invalidate();
    }

    static String describeMode() {
        View anchor = anchor();
        View base = anchor == null ? null : KeyboardParts.base(anchor);
        return mode + (anchor == null ? "" : " base " + (base == null ? "not found"
                : KeyboardParts.tag(base) + " " + base.getWidth() + "x" + base.getHeight())
                + " part " + KeyboardParts.part(anchor) + " above " + KeyboardParts.above(anchor));
    }

    static String describeTargets() {
        return LETTER_TARGETS.toString();
    }

    private static int screenWidth(View view) {
        return view.getResources().getDisplayMetrics().widthPixels;
    }

    static int shownWidth(View keys) {
        return Math.round(keys.getWidth() * KeyboardParts.scaleX(keys));
    }

    static int shownHeight(View keys) {
        return Math.round(keys.getHeight() * KeyboardParts.scaleY(keys));
    }

    private KeyboardHost() {
    }

    static View anchor() {
        return anchorRef.get();
    }

    /**
     * Where the keyboard is: the letter keyboard as last seen, also while a menu or another panel
     * covers it. A floating one is always looked at anew.
     */
    static Frame frame() {
        View anchor = anchor();
        if (anchor != null && isKeyArea(anchor)) {
            // Right after turning the phone the keys still have their old sizes.
            if (isLetters(anchor) && modeOf(anchor).equals(mode)) seeLetters(anchor);
            Frame known = isFloating(anchor) ? null : letterFrame(anchor);
            return known == null ? measure(anchor) : known;
        }
        View window = watcher == null ? null : watcher.window;
        if (window == null) return null;
        boolean known = letters != null && lettersMode.equals(mode)
                && letters.x + letters.width <= window.getWidth();
        if (known && !mode.endsWith(FLOATING)) return letters.inWindowOf(window);
        int[] bounds = KeyboardParts.bounds(window);
        if (bounds == null || bounds[3] < dp(window, LEAST_HEIGHT_DP)) return null;
        int toolbar = known ? letters.keysTop - letters.top : dp(window, STRIP_DP);
        return new Frame(bounds[0], bounds[2], bounds[1],
                bounds[1] + Math.min(toolbar, bounds[3] / 2), bounds[1] + bounds[3],
                window.getHeight());
    }

    /** The letter keyboard in the mode of this view, or null if it has never been seen in it. */
    static Frame letterFrame(View view) {
        String wanted = modeOf(view);
        if (letters == null || !lettersMode.equals(wanted)) {
            Frame saved = loadLetters(view, wanted);
            if (saved == null) return null;
            letters = saved;
            lettersMode = wanted;
            lettersFromDisk = true;
        }
        return isFloating(view) ? letters.around(view) : letters.inWindowOf(view);
    }

    /** Height Gboard gives the letter keys in the mode of this view, or 0 if not known yet. */
    static int lettersTarget(View view) {
        String family = family(view);
        Integer known = LETTER_TARGETS.get(family);
        if (known == null) {
            try {
                known = Integer.parseInt(ExtrasSettings.prefs(view.getContext())
                        .getString(KEY_TARGET + family, "0"));
            } catch (RuntimeException e) {
                known = 0;
            }
            LETTER_TARGETS.put(family, known);
        }
        return known;
    }

    /** Cheap if nothing moved. True if there was something new. */
    private static boolean seeLetters(View keys) {
        String now = modeOf(keys);
        int[] origin = new int[2];
        keys.getLocationInWindow(origin);
        int y = isFloating(keys) ? 0 : keys.getRootView().getHeight() - origin[1];
        if (letters != null && !lettersFromDisk && lettersMode.equals(now)
                && letters.width == shownWidth(keys)
                && seenHeight == keys.getHeight() && seenY == y) {
            return false;
        }
        letters = measure(keys);
        lettersMode = now;
        lettersFromDisk = false;
        seenHeight = keys.getHeight();
        seenY = y;
        Integer calculated = PanelHeight.target(keys);
        int target = calculated == null ? keys.getHeight() : calculated;
        LETTER_TARGETS.put(family(keys), target);
        toSave.put(KEY_LETTERS + now, letters.x + "," + letters.width + ","
                + (letters.window - letters.top) + "," + (letters.window - letters.keysTop) + ","
                + (letters.window - letters.bottom));
        toSave.put(KEY_TARGET + family(keys), String.valueOf(target));
        // Not for every step while the size is being changed.
        MAIN.removeCallbacks(SAVE);
        MAIN.postDelayed(SAVE, SAMPLE_MS);
        return true;
    }

    private static void save() {
        InputMethodService service = lastService();
        if (service == null || toSave.isEmpty()) return;
        SharedPreferences.Editor editor = ExtrasSettings.prefs(service).edit();
        for (Map.Entry<String, String> entry : toSave.entrySet()) {
            editor.putString(entry.getKey(), entry.getValue());
        }
        toSave.clear();
        editor.apply();
    }

    private static Frame loadLetters(View view, String mode) {
        try {
            String[] saved = ExtrasSettings.prefs(view.getContext())
                    .getString(KEY_LETTERS + mode, "").split(",");
            if (saved.length != 5) return null;
            int window = view.getRootView().getHeight();
            return new Frame(Integer.parseInt(saved[0]), Integer.parseInt(saved[1]),
                    window - Integer.parseInt(saved[2]), window - Integer.parseInt(saved[3]),
                    window - Integer.parseInt(saved[4]), window);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Emoji and sticker panels are key areas too, but have other sizes and colors. */
    static boolean isLetters(View view) {
        long now = SystemClock.uptimeMillis();
        Long checked = LETTERS.get(view);
        if (checked != null && (checked == Long.MAX_VALUE || now < checked)) {
            return checked == Long.MAX_VALUE;
        }
        boolean list = KeyLayoutReader.hasList(view);
        boolean result = !list && (KeyLayoutReader.countLetters(view) >= 8
                || KeyLayoutReader.hasTypingKeys(view));
        // The keys get their letters a moment after the view shows up, so ask again soon. A panel
        // with a list stays one, and going through all its emoji would cost frames.
        LETTERS.put(view, result ? Long.MAX_VALUE : now + (list ? 5000 : 50));
        return result;
    }

    /** Top of the whole keyboard in its window, the number apps get too; -1 if unknown. */
    static int keyboardTop(View keys) {
        InputMethodService service = service(keys);
        if (service == null) service = lastService();
        if (service == null) return -1;
        InputMethodService.Insets insets = new InputMethodService.Insets();
        try {
            service.onComputeInsets(insets);
        } catch (RuntimeException e) {
            Log.w(TAG, "Keyboard height unknown", e);
            return -1;
        }
        int[] origin = new int[2];
        keys.getLocationInWindow(origin);
        int toolbar = origin[1] - insets.contentTopInsets;
        return toolbar >= 0 && toolbar <= dp(keys, 200) ? insets.contentTopInsets : -1;
    }

    static Frame measure(View keys) {
        int[] origin = new int[2];
        keys.getLocationInWindow(origin);
        int x = origin[0];
        int y = origin[1];
        int width = shownWidth(keys);
        int top = keyboardTop(keys);
        int above = KeyboardParts.above(keys);
        int toolbar = top < 0 ? above : y - top;
        if (toolbar < dp(keys, 24)) toolbar = above >= 0 ? above : dp(keys, STRIP_DP);
        // Search results can make the toolbar higher for a while.
        if (letters != null && !lettersFromDisk && letters.width == width
                && seenHeight == keys.getHeight() && lettersMode.equals(modeOf(keys))) {
            toolbar = Math.min(toolbar, letters.keysTop - letters.top);
        }
        View holder = KeyboardParts.holder(keys);
        if (holder != null && width < shownWidth(holder) * 0.7f) {
            // One half of the keys.
            holder.getLocationInWindow(origin);
            x = origin[0];
            width = shownWidth(holder);
        }
        return new Frame(x, width, y - toolbar, y, y + shownHeight(keys),
                keys.getRootView().getHeight());
    }

    /** Top of the toolbar above these keys, in their window. */
    static int toolbarTop(View keys) {
        int top = keyboardTop(keys);
        if (top >= 0) return top;
        int above = KeyboardParts.above(keys);
        int[] origin = new int[2];
        keys.getLocationInWindow(origin);
        return origin[1] - (above >= 0 ? above : dp(keys, 56));
    }

    private static void sampleTheme() {
        try {
            View anchor = anchor();
            InputMethodService service = lastService();
            if (anchor == null || service == null || !isKeyArea(anchor)) return;
            // Faded keys, as while the space bar moves the cursor, have other colors.
            if (isLetters(anchor) && anchor.getAlpha() == 1f) {
                KeyboardTheme.sample(anchor, service, frame());
            } else if (++sampleTries < SAMPLE_TRIES) {
                MAIN.postDelayed(SAMPLE, SAMPLE_MS);
            }
        } catch (Throwable t) {
            Diagnostics.error("sampleTheme", t);
        }
    }

    static boolean isUnlocked() {
        return unlocked;
    }

    static InputMethodService lastService() {
        return serviceRef.get();
    }

    /** Any view of the keyboard leads to its service, and from there to everything on screen. */
    static void watch(View view) {
        InputMethodService service = service(view);
        if (service != null) watch(service);
    }

    static void watch(InputMethodService service) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> watch(service));
            return;
        }
        if (!unlocked && !GboardPatchesSettings.isUserUnlocked(service)) return;
        unlocked = true;
        if (service.getWindow() == null || service.getWindow().getWindow() == null) return;
        View window = service.getWindow().getWindow().getDecorView();
        if (watcher != null && watcher.window == window) return;
        if (watcher != null) watcher.stop();
        serviceRef = new WeakReference<>(service);
        watcher = new Watcher(window);
    }

    /**
     * Looks at the whole keyboard window before each frame. Waiting for single views to report
     * misses some: the letter keyboard does not always come through onFinishInflate.
     */
    private static final class Watcher
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        final View window;
        private ViewTreeObserver observer;
        private int emptyFrames;

        Watcher(View window) {
            this.window = window;
            window.addOnAttachStateChangeListener(this);
            if (window.isAttachedToWindow()) onViewAttachedToWindow(window);
        }

        void stop() {
            window.removeOnAttachStateChangeListener(this);
            stopObserving();
            hidden();
            EmojiBar.forget();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            stopObserving();
            observer = v.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            stopObserving();
            hidden();
        }

        private void stopObserving() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        @Override
        public boolean onPreDraw() {
            try {
                View anchor = anchorRef.get();
                View view = keyArea(window);
                if (view == null) {
                    if (++emptyFrames == 20) Diagnostics.window(window, "no keys found");
                } else {
                    emptyFrames = 0;
                    String now = modeOf(view);
                    if (!now.equals(mode)) {
                        boolean first = mode.isEmpty();
                        mode = now;
                        if (!first) {
                            // Sizes from before must not be drawn even once.
                            boolean restored = PanelHeight.restoreAll(true);
                            MAIN.post(() -> attempt("mode", KeyboardHost::modeChanged));
                            if (restored) return false;
                        }
                    }
                }
                boolean typing = view != null && isLetters(view);
                // The letters share their containers with the panels.
                if (typing && PanelHeight.restoreAll(false)) return false;
                if (view != null && !typing
                        && has(view.getContext(), ExtrasSettings.FEATURE_STICKERS)
                        && PanelHeight.onPreDraw(view)) {
                    return false;
                }
                if (typing && seeLetters(view) && anchor == view) {
                    if (has(view.getContext(), ExtrasSettings.FEATURE_SWIPE)) {
                        TelexSwipe.onLettersShown(view);
                    }
                    sampleTries = 0;
                    MAIN.removeCallbacks(SAMPLE);
                    MAIN.postDelayed(SAMPLE, SAMPLE_MS);
                }
                EmojiBar.onFrame(view != null && !typing
                        && has(view.getContext(), ExtrasSettings.FEATURE_STICKERS) ? view : null);
                if (view != null) StickerPanel.follow(view);
                boolean stale = anchor != view || view != null && shownFor != editorInfo(view);
                if (stale && !updateQueued) {
                    // Windows must not be added or removed in the middle of a traversal.
                    updateQueued = true;
                    MAIN.post(() -> {
                        updateQueued = false;
                        attempt("update", () -> {
                            View now = picked.get();
                            update(now != null && isKeyArea(now) ? now : null);
                        });
                    });
                }
            } catch (Throwable t) {
                Diagnostics.error("onPreDraw", t);
            }
            return true;
        }
    }

    /**
     * The visible key area: letters, emoji or another panel. While Gboard changes from one to the
     * other both can be there, then the one that came last wins.
     */
    private static View keyArea(View window) {
        FOUND.clear();
        collectKeyAreas(window, 0);
        View before = picked.get();
        if (FOUND.size() == 1 && FOUND.get(0) == before && SHOWN_BEFORE.size() == 1) {
            FOUND.clear();
            return before;
        }
        View result = null;
        for (View view : FOUND) {
            if (result == null || view == before) result = view;
        }
        for (View view : FOUND) {
            if (!SHOWN_BEFORE.contains(view)) result = view;
        }
        SHOWN_BEFORE.clear();
        SHOWN_BEFORE.addAll(FOUND);
        FOUND.clear();
        if (result != before) picked = new WeakReference<>(result);
        return result;
    }

    private static void collectKeyAreas(View view, int depth) {
        if (view.getVisibility() != View.VISIBLE || depth > 25) return;
        if (isSoftKeyboardView(view)) {
            if (isKeyArea(view) && view.getAlpha() > 0.01f) FOUND.add(view);
            return;
        }
        if (view.getHeight() < dp(view, LEAST_HEIGHT_DP) || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            collectKeyAreas(group.getChildAt(i), depth + 1);
        }
    }

    private static boolean isSoftKeyboardView(View view) {
        Class<?> type = view.getClass();
        Boolean known = KEYBOARD_CLASSES.get(type);
        if (known == null) {
            known = false;
            for (Class<?> c = type; c != null && c != View.class; c = c.getSuperclass()) {
                if (c.getName().endsWith(".SoftKeyboardView")) known = true;
            }
            KEYBOARD_CLASSES.put(type, known);
        }
        return known;
    }

    /** Null when no keys are on screen. */
    private static void update(View view) {
        View anchor = anchorRef.get();
        if (view == null) {
            if (anchor != null) hidden();
            return;
        }
        EditorInfo info = editorInfo(view);
        if (anchor == view && sameField(shownFor, info)) {
            // Chat apps restart the field after every message and sticker.
            shownFor = info;
            return;
        }
        hidden();
        anchorRef = new WeakReference<>(view);
        shownFor = info;
        InputMethodService service = service(view);
        if (service != null) serviceRef = new WeakReference<>(service);
        // One of these failing must not take the others with it.
        attempt("frame", () -> {
            frame();
            Diagnostics.shown(view);
        });
        // Once the keys have been drawn and Gboard's own animation is over.
        sampleTries = 0;
        MAIN.removeCallbacks(SAMPLE);
        MAIN.postDelayed(SAMPLE, SAMPLE_MS);
        Context context = view.getContext();
        attempt("swipe", () -> {
            if (!has(context, ExtrasSettings.FEATURE_SWIPE)) return;
            if (ExtrasSettings.swipeMode(context) == ExtrasSettings.SWIPE_OFF) return;
            TelexSwipe.preload();
            if (isLetters(view)) TelexSwipe.onLettersShown(view);
        });
        attempt("stickers", () -> {
            if (!has(context, ExtrasSettings.FEATURE_STICKERS)) return;
            StickerAccessPoint.takeOverStickerButton(context);
            EmojiBar.show(view);
        });
        attempt("shake", () -> {
            if (has(context, ExtrasSettings.FEATURE_SHAKE)) ShakeToUndo.onKeyboardShown(view);
        });
    }

    /** A mistake in here must never take the keyboard down. */
    static void attempt(String what, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            Diagnostics.error(what, t);
        }
    }

    static boolean sameField(EditorInfo a, EditorInfo b) {
        return a != null && b != null && a.fieldId == b.fieldId && a.inputType == b.inputType
                && a.packageName != null && a.packageName.equals(b.packageName)
                && Arrays.equals(a.contentMimeTypes, b.contentMimeTypes);
    }

    /** The keyboard comes up for a field, rather than the app restarting the same one. */
    static void inputStarted(InputMethodService service, boolean restarting) {
        watch(service);
        attempt("memory", () -> {
            if (Looper.myLooper() == Looper.getMainLooper() && has(service,
                    ExtrasSettings.FEATURE_SHORTCUTS)) {
                TypingMemory.started(service, restarting);
            }
        });
        if (restarting || Looper.myLooper() != Looper.getMainLooper()
                || sameField(shownFor, service.getCurrentInputEditorInfo())) {
            return;
        }
        hidden();
        TelexSwipe.forget();
    }

    /** Gboard's window is gone: no panel, and no sensor that drains the battery. */
    static void windowHidden() {
        hidden();
        TypingMemory.stop();
        MAIN.removeCallbacks(SAMPLE);
        TelexSwipe.forget();
    }

    static void hidden() {
        SpaceBar.stop();
        StickerPanel.onKeyboardHidden();
        ShakeToUndo.onKeyboardHidden();
        hideChips();
        TypingHints.stop();
        shownFor = null;
        anchorRef = new WeakReference<>(null);
    }

    /** Asked for every frame and touch, while finding out is slow. */
    static boolean has(Context context, String feature) {
        Long known = FEATURES.get(feature);
        if (known != null && known == Long.MAX_VALUE) return true;
        long now = SystemClock.uptimeMillis();
        if (known != null && now < known) return false;
        boolean result = GboardPatchesFeatureAvailability.hasFeature(context, feature);
        // "No" is also the answer when the system was too busy, so do not believe it forever.
        FEATURES.put(feature, result ? Long.MAX_VALUE : now + 10_000);
        return result;
    }

    /** The toolbar and key popups are SoftKeyboardViews too. */
    static boolean isKeyArea(View view) {
        if (!view.isAttachedToWindow() || !view.isShown()
                || view.getWindowVisibility() != View.VISIBLE) {
            return false;
        }
        int part = KeyboardParts.part(view);
        if (part == KeyboardParts.HEADER) return false;
        if (part == KeyboardParts.BODY) {
            return view.getHeight() >= dp(view, LEAST_HEIGHT_DP)
                    && view.getWidth() >= dp(view, LEAST_WIDTH_DP);
        }
        // Without a name only the size is left. Nothing else is this big.
        return view.getHeight() >= dp(view, 130) && view.getWidth() >= screenWidth(view) * 0.6f;
    }

    static InputMethodService service(View view) {
        for (View current = view; current != null; ) {
            Context context = current.getContext();
            while (context instanceof ContextWrapper) {
                if (context instanceof InputMethodService) return (InputMethodService) context;
                context = ((ContextWrapper) context).getBaseContext();
            }
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /**
     * Gboard's own search box, as for emoji and translations, gets the typing now. Words of ours
     * would end up in the app behind it.
     */
    static boolean typesIntoGboard(View keys) {
        Frame normal = letterFrame(keys);
        View field = textField(keys.getRootView(), new int[]{400});
        if (field == null) return false;
        if (field.isFocused()) return true;
        int[] place = new int[2];
        field.getLocationInWindow(place);
        return normal != null && place[1] < normal.top - dp(keys, 8);
    }

    private static View textField(View view, int[] left) {
        if (view.getVisibility() != View.VISIBLE || left[0]-- <= 0) return null;
        if (view instanceof EditText) {
            // Sideways, Android can show the text of the app itself above the keys.
            if (view.getId() == android.R.id.inputExtractEditText) return null;
            // One that is there but cannot be seen must not switch swiping off.
            return view.getWidth() > dp(view, 60) && view.getHeight() > dp(view, 16)
                    && view.getAlpha() > 0.1f && view.getGlobalVisibleRect(new Rect()) ? view : null;
        }
        if (!(view instanceof ViewGroup) || isSoftKeyboardView(view) && isKeyArea(view)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = textField(group.getChildAt(i), left);
            if (found != null) return found;
        }
        return null;
    }

    static EditorInfo editorInfo(View view) {
        InputMethodService service = service(view);
        if (service == null) service = lastService();
        return service == null ? null : service.getCurrentInputEditorInfo();
    }

    /** Ordinary text, so not a password, a number or a terminal. */
    static boolean isPlainText(EditorInfo info) {
        if (info == null) return false;
        if ((info.inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) return false;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        return variation != InputType.TYPE_TEXT_VARIATION_PASSWORD
                && variation != InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                && variation != InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    }

    // Chips above the keys

    static void showChips(View anchor, List<String> labels, List<String> icons, long durationMs,
            IntConsumer onPick) {
        hideChips();
        TypingHints.hide();
        Frame frame = frame();
        if (frame == null) return;
        Context context = anchor.getContext();
        KeyboardTheme theme = KeyboardTheme.current(context);
        int height = frame.keysTop - frame.top;
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(theme.background);
        row.setPadding(dp(anchor, 8), 0, dp(anchor, 8), 0);
        int inner = Math.min(height - dp(anchor, 6), dp(anchor, 40));
        for (int i = 0; i < labels.size(); i++) {
            int position = i;
            View.OnClickListener listener = v -> {
                hideChips();
                attempt("chip", () -> onPick.accept(position));
            };
            String icon = icons == null ? null : icons.get(i);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, inner, 1);
            params.setMargins(dp(anchor, 4), 0, dp(anchor, 4), 0);
            if (labels.get(i).isEmpty()) {
                params = new LinearLayout.LayoutParams(inner, inner);
                row.addView(PanelIcons.button(context,
                        PanelIcons.glyph(icon, theme.text, dp(anchor, 22)), theme.key,
                        KeyboardTheme.withAlpha(theme.text, 40), "Đóng", listener), params);
                continue;
            }
            TextView chip = new TextView(context);
            chip.setText(labels.get(i));
            chip.setTextSize(16);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setTextColor(theme.text);
            chip.setBackground(rounded(theme.key, inner / 2f));
            chip.setForeground(PanelIcons.ripple(
                    KeyboardTheme.withAlpha(theme.text, 40), inner / 2f));
            chip.setOnClickListener(listener);
            if (icon != null) {
                chip.setCompoundDrawablePadding(dp(anchor, 8));
                chip.setCompoundDrawablesWithIntrinsicBounds(
                        PanelIcons.glyph(icon, theme.text, dp(anchor, 20)), null, null, null);
                chip.setPadding(dp(anchor, 20), 0, dp(anchor, 20), 0);
            }
            row.addView(chip, params);
        }
        PopupWindow popup = popup(row, frame.width, height);
        popup.showAtLocation(anchor, Gravity.TOP | Gravity.LEFT, frame.x, frame.top);
        chips = popup;
        MAIN.postDelayed(HIDE_CHIPS, durationMs);
    }

    static boolean hasChips() {
        return chips != null;
    }

    static void hideChips() {
        MAIN.removeCallbacks(HIDE_CHIPS);
        dismiss(chips);
        chips = null;
    }

    // Helpers

    static PopupWindow popup(View content, int width, int height) {
        PopupWindow popup = new PopupWindow(content, width, height, false);
        popup.setClippingEnabled(false);
        popup.setTouchable(true);
        popup.setOutsideTouchable(false);
        return popup;
    }

    static void dismiss(PopupWindow popup) {
        try {
            if (popup != null) popup.dismiss();
        } catch (RuntimeException e) {
            Log.w(TAG, "dismiss failed", e);
        }
    }

    static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static GradientDrawable rounded(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    static void toast(Context context, String message) {
        Toast.makeText(context.getApplicationContext(), message,
                message.length() > 40 ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
    }

    static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }
}
