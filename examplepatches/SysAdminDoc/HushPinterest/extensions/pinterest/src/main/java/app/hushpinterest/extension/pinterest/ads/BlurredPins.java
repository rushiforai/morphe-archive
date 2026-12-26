/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Blur instead of removing: a pin that Hide AI-labeled pins or Hide pins that say they're AI would
 * take out of a list keeps its place instead, drawn blurred with the reason on top, while Blur AI
 * pins instead is on. Blur muted pins instead and Blur blocked people's pins instead do the same for
 * what the muted words and Hide pins from people you've blocked take out, through the same cell
 * hooks, which Filter feed puts in too. One tap shows it, without opening it, until Pinterest restarts.
 *
 * <p>{@link FeedFilter} keeps such a pin and marks it here by its ID. Each pin grid cell asks here
 * every time it draws, is touched or is clicked, reading the pin it shows right then, so a cell
 * Pinterest reuses for another pin never keeps the last one's blur or reveal. A pin inside a module,
 * such as a row of ideas, still goes, since its row has no grid cell of its own to blur. So does a
 * video pin: Pinterest puts its player on top of the grid cell, where it would play over the blur.
 *
 * <p>On Android 12 and later the cell's own drawing goes through a blur; before that, and wherever
 * the cell is drawn without hardware drawing, a solid cover stands in for it.
 */
public final class BlurredPins {
    private BlurredPins() {}

    /** How many marked pins and shown pins are each remembered, oldest going first. */
    static final int LIMIT = 4_000;
    /** What a pin shown with a tap is counted as. */
    static final String SHOWN = "blurred pin shown";

    /** Pin ID to the filter that would have taken it out, newest last. */
    private static final LinkedHashMap<String, String> MARKS = capped();
    /** The pins shown with a tap since Pinterest started. */
    private static final LinkedHashMap<String, String> SHOWN_PINS = capped();
    /** How many pins a person's own page shows clear are remembered, oldest going first. */
    static final int CLEAR_LIMIT = 1_000;
    /**
     * The pins a blocked or muted person's own page shows clear, by the very object, since the same pin
     * on Home is another object and stays blurred. Guarded by {@link #MARKS}.
     */
    private static final ArrayDeque<WeakReference<Object>> CLEAR = new ArrayDeque<>();
    /** Whether any pin was ever marked or shown clear, so a cell's draw costs nothing more until one is. */
    private static volatile boolean marked;

    /** The cell a press on a blurred pin started on, and that pin, so only a tap ending there shows it. */
    @Nullable private static WeakReference<View> pressed;
    @Nullable private static String pressedPin;
    /** True while a blurred cell draws its own pin into the blur, so that draw goes through. */
    private static boolean recording;
    private static final Map<View, RenderNode> NODES = new WeakHashMap<>();
    private static final RectF BOUNDS = new RectF();
    private static final Paint COVER = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final TextPaint REASON = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private static final TextPaint HINT = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    /** Over the blur: dark enough for white text on a light pin. */
    static final int SCRIM = 0x73000000;
    /** In place of the blur: nothing of the pin shows through. */
    static final int SOLID = 0xFF3A3A3C;

    /** Stands in for the pin a cell shows and its own drawing, which only the patched app has. */
    interface Host {
        @Nullable Object pinOf(Object cell);
        void drawCell(Object cell, Canvas canvas);
    }

    @Nullable static volatile Host hostForTests;

    private static <V> LinkedHashMap<String, V> capped() {
        return new LinkedHashMap<String, V>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
                return size() > LIMIT;
            }
        };
    }

    /**
     * Whether a pin [family] takes out is blurred instead: that filter and its Blur switch are both
     * on, the blur hooks went in, the settings can be read and HushPinterest isn't paused. Read again
     * on every draw, so turning either switch off shows the pin as Pinterest would. Never throws.
     */
    static boolean blurs(@Nullable String family) {
        if (family == null) return false;
        try {
            boolean muted = MutedWords.MUTED.equals(family);
            if (muted || BlockedPeople.BLOCKED.equals(family)) {
                // Filter feed's own cell hooks and switches. Muted words has no switch: a list with
                // nothing in it, or a paused one, mutes nothing.
                boolean filtering = muted ? PatchFamily.Capability.FEED_MUTED_WORDS.installed()
                        && (!MutedWords.phrases().isEmpty() || MutedWords.accounts() != null) : BlockedPeople.active();
                return filtering && PatchFamily.Capability.BLUR_FILTERED_PINS.installed()
                        && (muted ? Settings.BLUR_MUTED_PINS : Settings.BLUR_BLOCKED_PINS).get();
            }
            boolean filtering = FamilyNames.HIDE_AI_PINS.equals(family) ? AiPins.active()
                    : AiPins.SELF_DESCRIBED.equals(family) && AiPins.wordsActive();
            return filtering && PatchFamily.Capability.BLUR_AI_PINS.installed() && Settings.BLUR_AI_PINS.get();
        } catch (Throwable t) {
            HookStatus.threw(FeedFilter.owner(family), "blur switch read", t);
            return false;
        }
    }

    /**
     * Keeps [item], which [family] takes out, as a blurred pin when that filter blurs: true when it
     * stays. Only a pin with an ID can be told apart later, so anything else still goes. Never throws.
     */
    static boolean keep(Object item, String family) {
        try {
            if (!blurs(family)) return false;
            String id = id(item);
            // A video pin's player sits on top of its cell and would play over the blur, so it still goes.
            if (id == null || VideoPins.isVideo(item)) return false;
            synchronized (MARKS) {
                CLEAR.removeIf(clear -> clear.get() == item);
                MARKS.remove(id);
                MARKS.put(id, family);
            }
            marked = true;
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FeedFilter.owner(family), "blur mark", t);
            return false;
        }
    }

    /** Forgets the mark on [item], a pin no filter takes out any more. Never throws. */
    static void unmark(Object item) {
        if (!marked) return;
        try {
            String id = id(item);
            if (id == null) return;
            synchronized (MARKS) {
                CLEAR.removeIf(clear -> clear.get() == item);
                MARKS.remove(id);
            }
        } catch (Throwable t) {
            HookStatus.threw(reporter(), "blur unmark", t);
        }
    }

    /** Shows [item], a pin on its person's own page that nothing else takes out, clear there. Never throws. */
    static void showClear(Object item) {
        try {
            if (id(item) == null) return;
            synchronized (MARKS) {
                CLEAR.removeIf(clear -> clear.get() == item);
                CLEAR.addLast(new WeakReference<>(item));
                if (CLEAR.size() > CLEAR_LIMIT) CLEAR.removeFirst();
            }
            marked = true;
        } catch (Throwable t) {
            HookStatus.threw(reporter(), "blur unmark", t);
        }
    }

    /** What a pin blurred by [family] is counted as. English, for the report. */
    static String counted(String family) {
        return FeedFilter.removal(family).replace(" removed", " blurred");
    }

    /** A pin's ID, or null for anything that isn't a pin or has none. */
    @Nullable
    static String id(@Nullable Object model) {
        if (model == null) return null;
        Map<String, Field> fields = ModelFields.of(model.getClass());
        if (!PinWords.isPin(fields)) return null;
        Object id = ModelFields.read(fields, model, "id");
        return id instanceof String && !((String) id).isEmpty() ? (String) id : null;
    }

    /** The ID of the pin [cell] shows and the filter it's blurred for right now, or null to draw it as it is. */
    @Nullable
    private static String[] blurred(@Nullable Object cell) {
        if (!marked || !(cell instanceof View)) return null;
        Object pin = pin(cell);
        String id = id(pin);
        if (id == null) return null;
        String family;
        synchronized (MARKS) {
            if (SHOWN_PINS.containsKey(id)) return null;
            family = MARKS.get(id);
            if (family == null) return null;
            for (WeakReference<Object> clear : CLEAR) {
                if (clear.get() == pin) return null;
            }
        }
        return blurs(family) ? new String[]{id, family} : null;
    }

    /** What the cover says a pin blurred by [family] is. */
    static String reason(String family) {
        return FamilyNames.HIDE_AI_PINS.equals(family) ? L10n.t("AI-labeled pin")
                : MutedWords.MUTED.equals(family) ? L10n.t("Muted")
                : BlockedPeople.BLOCKED.equals(family) ? L10n.t("Blocked account") : L10n.t("Says it's AI");
    }

    /**
     * The family a failure with no pin to go by is reported under: Hide AI-labeled pins where its
     * blur went in, else Filter feed, the only other one with these hooks.
     */
    private static String reporter() {
        return PatchFamily.Capability.BLUR_AI_PINS.installed() ? FamilyNames.HIDE_AI_PINS : FamilyNames.FILTER_FEED;
    }

    /**
     * Injected first thing in each pin grid cell's onDraw, with the cell and its canvas. True when the
     * draw is done here: the cell's pin is blurred, so its own drawing went into the blur, with the
     * reason and "Tap to show" on top. False draws the cell as Pinterest does. Never throws.
     */
    public static boolean draw(Object cell, Canvas canvas) {
        if (recording || !marked) return false;
        try {
            String[] blurred = blurred(cell);
            if (blurred == null || canvas == null) return false;
            View view = (View) cell;
            int width = view.getWidth();
            int height = view.getHeight();
            if (width <= 0 || height <= 0) return false;
            HookStatus.invoked(FeedFilter.owner(blurred[1]));
            describe(view);
            boolean blur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()
                    && drawBlurred(view, canvas, width, height);
            cover(view, canvas, blurred[1], width, height, blur);
            return true;
        } catch (Throwable t) {
            HookStatus.threw(reporter(), "blurred pin draw", t);
            return false;
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static boolean drawBlurred(View view, Canvas canvas, int width, int height) {
        RenderNode node = NODES.get(view);
        if (node == null) {
            node = new RenderNode("HushPinterestBlur");
            float radius = dp(view, 24);
            node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.DECAL));
            NODES.put(view, node);
        }
        node.setPosition(0, 0, width, height);
        Canvas inside = node.beginRecording(width, height);
        recording = true;
        try {
            drawCell(view, inside);
        } finally {
            recording = false;
            node.endRecording();
        }
        canvas.drawRenderNode(node);
        return true;
    }

    private static void cover(View view, Canvas canvas, String family, int width, int height, boolean blur) {
        float corner = dp(view, 16);
        BOUNDS.set(0, 0, width, height);
        COVER.setColor(blur ? SCRIM : SOLID);
        canvas.drawRoundRect(BOUNDS, corner, corner, COVER);
        float room = width - 2 * dp(view, 12);
        if (room <= 0) return;
        REASON.setColor(0xFFFFFFFF);
        REASON.setTextAlign(Paint.Align.CENTER);
        REASON.setFakeBoldText(true);
        REASON.setTextSize(sp(view, 15));
        HINT.setColor(0xD9FFFFFF);
        HINT.setTextAlign(Paint.Align.CENTER);
        HINT.setTextSize(sp(view, 13));
        CharSequence first = TextUtils.ellipsize(reason(family), REASON, room, TextUtils.TruncateAt.END);
        CharSequence second = TextUtils.ellipsize(L10n.t("Tap to show"), HINT, room, TextUtils.TruncateAt.END);
        Paint.FontMetrics top = REASON.getFontMetrics();
        Paint.FontMetrics bottom = HINT.getFontMetrics();
        float firstHeight = top.descent - top.ascent;
        float secondHeight = bottom.descent - bottom.ascent;
        float gap = dp(view, 4);
        float y = (height - firstHeight - gap - secondHeight) / 2f;
        canvas.drawText(first, 0, first.length(), width / 2f, y - top.ascent, REASON);
        canvas.drawText(second, 0, second.length(), width / 2f, y + firstHeight + gap - bottom.ascent, HINT);
    }

    /**
     * Injected first thing in each pin grid cell's dispatchTouchEvent. True keeps the touch from
     * Pinterest: a blurred cell neither opens its pin nor long-presses, and a press that started on it
     * and ends on it shows its pin. Scrolling still works, since the grid takes the gesture over with
     * a cancel. False hands the touch on as Pinterest would. Never throws.
     */
    public static boolean touch(Object cell, MotionEvent event) {
        if (!marked) return false;
        try {
            String[] blurred = event == null ? null : blurred(cell);
            if (blurred == null) return false;
            View view = (View) cell;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed = new WeakReference<>(view);
                    pressedPin = blurred[0];
                    break;
                case MotionEvent.ACTION_UP:
                    WeakReference<View> started = pressed;
                    boolean inside = event.getX() >= 0 && event.getY() >= 0
                            && event.getX() <= view.getWidth() && event.getY() <= view.getHeight();
                    if (started != null && started.get() == view && blurred[0].equals(pressedPin) && inside) {
                        show(view, blurred);
                    }
                    pressed = null;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    pressed = null;
                    break;
                default:
                    break;
            }
            return true;
        } catch (Throwable t) {
            HookStatus.threw(reporter(), "blurred pin touch", t);
            return false;
        }
    }

    /**
     * Injected first thing in each pin grid cell's performClick, which TalkBack's double tap and
     * Switch Access reach. True shows a blurred cell's pin instead of opening it. Never throws.
     */
    public static boolean click(Object cell) {
        if (!marked) return false;
        try {
            String[] blurred = blurred(cell);
            if (blurred == null) return false;
            show((View) cell, blurred);
            return true;
        } catch (Throwable t) {
            HookStatus.threw(reporter(), "blurred pin click", t);
            return false;
        }
    }

    private static void show(View cell, String[] blurred) {
        synchronized (MARKS) {
            SHOWN_PINS.put(blurred[0], blurred[1]);
        }
        HookStatus.counted(FeedFilter.owner(blurred[1]), SHOWN);
        cell.invalidate();
        cell.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    }

    /**
     * Puts the TalkBack description in front of whatever Pinterest gave the cell: a blurred cell reads
     * as blurred with its reason, its click shows the pin, and it has no long press. Read each time
     * TalkBack asks, so a reused cell reads its own pin.
     */
    private static void describe(View view) {
        View.AccessibilityDelegate current = view.getAccessibilityDelegate();
        if (current instanceof Describer) return;
        view.setAccessibilityDelegate(new Describer(current));
    }

    static final class Describer extends View.AccessibilityDelegate {
        @Nullable private final View.AccessibilityDelegate pinterest;

        Describer(@Nullable View.AccessibilityDelegate pinterest) {
            this.pinterest = pinterest;
        }

        @Nullable
        private static String[] state(View host) {
            try {
                return blurred(host);
            } catch (Throwable t) {
                HookStatus.threw(reporter(), "blurred pin description", t);
                return null;
            }
        }

        @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            if (pinterest != null) pinterest.onInitializeAccessibilityNodeInfo(host, info);
            else super.onInitializeAccessibilityNodeInfo(host, info);
            String[] blurred = state(host);
            if (blurred == null) return;
            info.setContentDescription(L10n.f("Blurred pin, %1$s", reason(blurred[1])));
            info.setText(null);
            info.setLongClickable(false);
            info.removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK);
            info.removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, L10n.t("Show pin")));
            info.setClickable(true);
        }

        @Override public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
            if (pinterest != null) pinterest.onInitializeAccessibilityEvent(host, event);
            else super.onInitializeAccessibilityEvent(host, event);
            String[] blurred = state(host);
            if (blurred != null) event.setContentDescription(L10n.f("Blurred pin, %1$s", reason(blurred[1])));
        }

        @Override public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK && state(host) != null) return false;
            return pinterest != null ? pinterest.performAccessibilityAction(host, action, arguments)
                    : super.performAccessibilityAction(host, action, arguments);
        }

        @Override public void sendAccessibilityEvent(View host, int eventType) {
            if (pinterest != null) pinterest.sendAccessibilityEvent(host, eventType);
            else super.sendAccessibilityEvent(host, eventType);
        }

        @Override public void sendAccessibilityEventUnchecked(View host, AccessibilityEvent event) {
            if (pinterest != null) pinterest.sendAccessibilityEventUnchecked(host, event);
            else super.sendAccessibilityEventUnchecked(host, event);
        }

        @Override public boolean dispatchPopulateAccessibilityEvent(View host, AccessibilityEvent event) {
            return pinterest != null ? pinterest.dispatchPopulateAccessibilityEvent(host, event)
                    : super.dispatchPopulateAccessibilityEvent(host, event);
        }

        @Override public void onPopulateAccessibilityEvent(View host, AccessibilityEvent event) {
            if (pinterest != null) pinterest.onPopulateAccessibilityEvent(host, event);
            else super.onPopulateAccessibilityEvent(host, event);
        }

        @Override public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
            return pinterest != null ? pinterest.onRequestSendAccessibilityEvent(host, child, event)
                    : super.onRequestSendAccessibilityEvent(host, child, event);
        }

        @Nullable
        @Override public AccessibilityNodeProvider getAccessibilityNodeProvider(View host) {
            return pinterest != null ? pinterest.getAccessibilityNodeProvider(host) : super.getAccessibilityNodeProvider(host);
        }

        @Override public void addExtraDataToAccessibilityNodeInfo(View host, AccessibilityNodeInfo info, String extraDataKey,
                                                                  @Nullable Bundle arguments) {
            if (pinterest != null) pinterest.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments);
            else super.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments);
        }
    }

    private static float dp(View view, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, view.getResources().getDisplayMetrics());
    }

    private static float sp(View view, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, view.getResources().getDisplayMetrics());
    }

    @Nullable
    private static Object pin(Object cell) {
        Host host = hostForTests;
        return host != null ? host.pinOf(cell) : pinOf(cell);
    }

    private static void drawCell(Object cell, Canvas canvas) {
        Host host = hostForTests;
        if (host != null) host.drawCell(cell, canvas);
        else drawPin(cell, canvas);
    }

    /** Rewritten to read the pin a grid cell shows, by the cell's class. Null until then. */
    @Nullable
    private static Object pinOf(Object cell) { return null; }

    /** Rewritten to run the cell's own onDraw, by the cell's class: Pinterest's drawing of the pin. */
    private static void drawPin(Object cell, Canvas canvas) {}

    /** Forgets every mark and every pin shown, as a restart does. */
    static void clearForTests() {
        synchronized (MARKS) {
            MARKS.clear();
            SHOWN_PINS.clear();
            CLEAR.clear();
        }
        marked = false;
        pressed = null;
        pressedPin = null;
        recording = false;
        hostForTests = null;
    }
}
