package dev.jason.gboardpatches.extension.clipboard.header;

import android.content.Context;
import android.content.Intent;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import java.lang.ref.WeakReference;
import java.util.*;

/** Clipboard-only UI and gesture ownership; no Gboard private names or resource IDs. */
public final class GboardClipboardHeaderActions {
    public interface Access {
        boolean isCurrent(Object keyboard, View header) throws ReflectiveOperationException;
        Settings settings(Context context);
        void report(Throwable failure);
    }

    public static final class Settings {
        private final String selectLabel, emptyMessage, searchLabel; private final boolean excludePinned, selectAllEnabled;
        public Settings(String selectLabel, String emptyMessage, boolean excludePinned) { this(selectLabel, emptyMessage, excludePinned, true, null); }
        public Settings(String selectLabel, String emptyMessage, boolean excludePinned, boolean selectAllEnabled, String searchLabel) {
            this.selectLabel = selectLabel; this.emptyMessage = emptyMessage; this.excludePinned = excludePinned;
            this.selectAllEnabled = selectAllEnabled; this.searchLabel = searchLabel;
        }
        public String selectLabel() { return selectLabel; } public String emptyMessage() { return emptyMessage; } public boolean excludePinned() { return excludePinned; }
        public boolean selectAllEnabled() { return selectAllEnabled; } public String searchLabel() { return searchLabel; }
        @Override public boolean equals(Object o) { return o instanceof Settings v && excludePinned == v.excludePinned && selectAllEnabled == v.selectAllEnabled
                && Objects.equals(selectLabel, v.selectLabel) && Objects.equals(emptyMessage, v.emptyMessage) && Objects.equals(searchLabel, v.searchLabel); }
        @Override public int hashCode() { return Objects.hash(selectLabel, emptyMessage, excludePinned, selectAllEnabled, searchLabel); }
    }

    public interface Selection {
        default boolean usable() { return true; }
        boolean hasSelectableItems(Object keyboard, boolean excludePinned) throws ReflectiveOperationException;
        void selectAll(Object keyboard, boolean excludePinned) throws ReflectiveOperationException;
    }

    private static final Map<Object, WeakReference<Session>> KEYBOARDS = new WeakHashMap<>();
    private static final Map<View, WeakReference<Session>> HEADERS = new WeakHashMap<>();
    private static final Map<Object, Boolean> EDITING = new WeakHashMap<>();
    private GboardClipboardHeaderActions() { }

    public static void attach(Object keyboard, View header, LinearLayout icons, View anchor, TextView label, View recycler, Access access, Selection selection) {
        removeSession(keyboard);
        if (icons.indexOfChild(anchor) < 0) return;
        Session s = new Session(keyboard, header, icons, anchor, label, recycler, access, selection);
        synchronized (KEYBOARDS) { KEYBOARDS.put(keyboard, new WeakReference<>(s)); }
        try {
            header.addOnAttachStateChangeListener(s); recycler.addOnAttachStateChangeListener(s);
            if (header.isAttachedToWindow()) s.onViewAttachedToWindow(header); else s.update();
        } catch (Throwable failure) { s.reportSafely(failure); removeSession(keyboard); }
    }

    public static void stateChanged(Object keyboard, boolean editing) {
        synchronized (EDITING) { if (editing) EDITING.put(keyboard, true); else EDITING.remove(keyboard); }
        update(keyboard);
    }

    public static void update(Object keyboard) { Session s; synchronized (KEYBOARDS) { s = dereference(KEYBOARDS.get(keyboard)); } if (s != null) s.update(); }
    public static void close(Object keyboard) { removeSession(keyboard); synchronized (EDITING) { EDITING.remove(keyboard); } }
    private static void removeSession(Object keyboard) { Session old; synchronized (KEYBOARDS) { old = dereference(KEYBOARDS.remove(keyboard)); } if (old != null) old.dispose(); }

    public static void settingsPublished() {
        ArrayList<WeakReference<Session>> list; synchronized (KEYBOARDS) { list = new ArrayList<>(KEYBOARDS.values()); }
        for (WeakReference<Session> ref : list) { Session s = ref.get(); if (s != null) s.header.post(s::update); }
    }

    public static boolean onHeaderTouch(View header, MotionEvent event) {
        Session s; synchronized (HEADERS) { s = dereference(HEADERS.get(header)); } return s != null && event != null && s.touch(event);
    }

    private static Session dereference(WeakReference<Session> ref) { return ref == null ? null : ref.get(); }

    private static final class Session implements View.OnAttachStateChangeListener {
        final WeakReference<Object> keyboard; final View header, anchor, recycler; final LinearLayout icons; final TextView label;
        final ColorStateList fallbackTint; final Access access; final Selection selection; final Rect bounds = new Rect(), searchBounds = new Rect(), gestureBounds = new Rect(); final int touchSlop;
        ImageButton button, searchButton, gestureButton; Settings settings; PopupWindow explanation; boolean active = true, gesture, cancelled, explainEmpty; float downX, downY;
        final Runnable hideExplanation = () -> runCleanup(this::dismissExplanation);

        Session(Object kb, View h, LinearLayout ic, View an, TextView lbl, View rec, Access ac, Selection sel) {
            keyboard = new WeakReference<>(kb); header = h; icons = ic; anchor = an; label = lbl;
            fallbackTint = lbl == null ? themeTextColors(h.getContext()) : null; recycler = rec; access = ac; selection = sel;
            touchSlop = ViewConfiguration.get(h.getContext()).getScaledTouchSlop();
        }

        private static ColorStateList themeTextColors(Context ctx) {
            TypedArray a = ctx.obtainStyledAttributes(new int[] { android.R.attr.textColorPrimary });
            try { ColorStateList t = a.getColorStateList(0); return t != null ? t : ColorStateList.valueOf(Color.GRAY); } finally { a.recycle(); }
        }

        private static GradientDrawable ovalDrawable(int color) { GradientDrawable d = new GradientDrawable(); d.setShape(GradientDrawable.OVAL); d.setColor(color); return d; }
        private ColorStateList textColors() { return label != null ? label.getTextColors() : fallbackTint; }

        Settings currentSettings(Object owner) throws ReflectiveOperationException {
            if (!active || owner == null) return null;
            Settings cur = access.settings(header.getContext());
            return cur != null && access.isCurrent(owner, header) ? cur : null;
        }

        void update() {
            if (!active) return;
            try {
                Object owner = keyboard.get(); Settings cur = currentSettings(owner);
                if (cur == null) { hideButtons(); return; }
                boolean searchable = cur.searchLabel() != null && !cur.searchLabel().isEmpty();
                if (searchable && searchButton == null) createSearchButton();
                if (searchButton != null) {
                    searchButton.setContentDescription(cur.searchLabel());
                    searchButton.setTooltipText(cur.searchLabel());
                    searchButton.setImageTintList(textColors());
                    searchButton.setVisibility(searchable ? View.VISIBLE : View.GONE);
                }
                boolean editing; synchronized (EDITING) { editing = EDITING.containsKey(owner); }
                boolean visible = editing && cur.selectAllEnabled() && selection.usable();
                boolean enabled = visible && selection.hasSelectableItems(owner, cur.excludePinned());
                if (visible && button == null) createButton();
                if (button != null) {
                    if (visible) {
                        if (!cur.equals(settings)) { dismissExplanation(); cancelButtonTouch(); }
                        settings = cur; button.setAlpha(enabled ? 1f : 0.38f);
                        button.setContentDescription(enabled ? settings.selectLabel() : settings.selectLabel() + "\n" + settings.emptyMessage());
                        button.setTooltipText(enabled ? settings.selectLabel() : settings.emptyMessage());
                        button.setImageTintList(textColors());
                    }
                    button.setVisibility(visible ? View.VISIBLE : View.GONE); button.setEnabled(enabled);
                    if (!visible || enabled) dismissExplanation();
                    if (!visible) cancelButtonTouch();
                }
            } catch (Throwable failure) { failSafely(failure); }
        }

        private void hideButtons() {
            if (button != null) button.setVisibility(View.GONE);
            if (searchButton != null) searchButton.setVisibility(View.GONE);
            dismissExplanation(); cancelTouch(null);
        }

        private void failSafely(Throwable failure) {
            reportSafely(failure);
            if (button != null) runCleanup(() -> button.setVisibility(View.GONE));
            if (searchButton != null) runCleanup(() -> searchButton.setVisibility(View.GONE));
            runCleanup(this::dismissExplanation); runCleanup(() -> cancelTouch(null));
        }

        private void runCleanup(Runnable step) { try { step.run(); } catch (Throwable f) { reportSafely(f); } }
        private void reportSafely(Throwable failure) { try { access.report(failure); } catch (Throwable ignored) { } }

        void createButton() {
            Context ctx = header.getContext(); ImageButton created = new ImageButton(ctx);
            float d = ctx.getResources().getDisplayMetrics().density;
            created.setImageDrawable(GboardPatchesIcons.create(GboardPatchesIcons.CLIPBOARD_SELECT_UNPINNED, Color.WHITE, d));
            created.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int size = Math.round(48 * d), diam = anchor.getHeight() > 0 ? Math.min(size, anchor.getHeight()) : size;
            int face = Math.min(diam, Math.round(36 * d)), glyph = Math.min(diam, Math.round(24 * d));
            created.setPadding((size - glyph) / 2, (diam - glyph) / 2, (size - glyph) / 2, (diam - glyph) / 2);
            created.setMinimumHeight(size);
            int tint = (label != null ? label.getCurrentTextColor() : fallbackTint.getDefaultColor()) & 0x00ffffff;
            created.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(tint | 0x33000000), ovalDrawable(tint | 0x18000000), ovalDrawable(Color.WHITE)),
                    (size - face) / 2, (diam - face) / 2, (size - face) / 2, (diam - face) / 2));
            created.setOnClickListener(view -> performAction());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, diam); params.gravity = Gravity.CENTER_VERTICAL;
            button = created; icons.addView(created, 0, params);
        }

        void createSearchButton() {
            Context ctx = header.getContext(); ImageButton created = new ImageButton(ctx);
            float d = ctx.getResources().getDisplayMetrics().density;
            created.setImageDrawable(GboardPatchesIcons.create(GboardPatchesIcons.SEARCH, Color.WHITE, d));
            created.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int size = Math.round(48 * d), diam = anchor.getHeight() > 0 ? Math.min(size, anchor.getHeight()) : size;
            int face = Math.min(diam, Math.round(36 * d)), glyph = Math.min(diam, Math.round(24 * d));
            created.setPadding((size - glyph) / 2, (diam - glyph) / 2, (size - glyph) / 2, (diam - glyph) / 2);
            created.setMinimumHeight(size);
            int tint = (label != null ? label.getCurrentTextColor() : fallbackTint.getDefaultColor()) & 0x00ffffff;
            created.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(tint | 0x33000000), ovalDrawable(tint | 0x18000000), ovalDrawable(Color.WHITE)),
                    (size - face) / 2, (diam - face) / 2, (size - face) / 2, (diam - face) / 2));
            created.setOnClickListener(view -> launchSearch());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, diam); params.gravity = Gravity.CENTER_VERTICAL;
            searchButton = created; icons.addView(created, 0, params);
        }

        void launchSearch() {
            try {
                Context ctx = header.getContext();
                Intent intent = new Intent().setClassName(ctx.getPackageName(), GboardPatchesSettingsActivity.class.getName());
                intent.putExtra(GboardPatchesSettingsActivity.EXTRA_CLIPBOARD_SEARCH, true);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                ctx.startActivity(intent);
            } catch (Throwable failure) { failSafely(failure); }
        }

        void performAction() {
            try {
                Object owner = keyboard.get(); if (!header.isAttachedToWindow()) return;
                Settings cur = currentSettings(owner);
                if (cur != null && cur.selectAllEnabled() && selection.hasSelectableItems(owner, cur.excludePinned())) { selection.selectAll(owner, cur.excludePinned()); update(); }
            } catch (Throwable failure) { failSafely(failure); }
        }

        void showEmptyExplanation() {
            dismissExplanation();
            Context ctx = header.getContext(); float d = ctx.getResources().getDisplayMetrics().density;
            TextView msg = new TextView(ctx); msg.setText(settings.emptyMessage()); msg.setTextColor(textColors());
            int pad = Math.round(12 * d); msg.setPadding(pad, pad / 2, pad, pad / 2);
            msg.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            GradientDrawable bg = new GradientDrawable();
            TypedArray colors = ctx.obtainStyledAttributes(new int[] { android.R.attr.colorBackground });
            try { bg.setColor(colors.getColor(0, Color.DKGRAY)); } finally { colors.recycle(); }
            bg.setCornerRadius(4 * d);
            explanation = new PopupWindow(msg, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, false);
            explanation.setBackgroundDrawable(bg); explanation.setElevation(6 * d);
            explanation.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED); explanation.setTouchable(false);
            explanation.showAsDropDown(button, 0, 0, Gravity.END);
            header.postDelayed(hideExplanation, 2_500L);
        }

        void dismissExplanation() {
            header.removeCallbacks(hideExplanation); PopupWindow p = explanation; explanation = null; if (p != null) p.dismiss();
        }

        boolean touch(MotionEvent event) {
            int action = event.getActionMasked();
            try { return dispatchTouch(event, action); }
            catch (Throwable failure) { boolean owned = gesture; failSafely(failure); return owned; }
            finally { if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) { gesture = false; cancelled = false; } }
        }

        private boolean dispatchTouch(MotionEvent event, int action) {
            if (action == MotionEvent.ACTION_DOWN) {
                if (gesture) runCleanup(() -> cancelTouch(event));
                gesture = false; cancelled = false; gestureButton = null;
                int x = (int) event.getX(), y = (int) event.getY();
                if (searchButton != null && searchButton.isShown()) {
                    searchBounds.set(0, 0, searchButton.getWidth(), searchButton.getHeight());
                    ((ViewGroup) header).offsetDescendantRectToMyCoords(searchButton, searchBounds);
                    if (searchBounds.contains(x, y)) {
                        gesture = true; gestureButton = searchButton; gestureBounds.set(searchBounds);
                        explainEmpty = false; downX = event.getX(); downY = event.getY();
                        forwardTouch(event);
                    }
                }
                if (!gesture && button != null && button.isShown()) {
                    bounds.set(0, 0, button.getWidth(), button.getHeight());
                    ((ViewGroup) header).offsetDescendantRectToMyCoords(button, bounds);
                    if (bounds.contains(x, y)) {
                        update();
                        if (button != null && button.isShown()) {
                            gesture = true; gestureButton = button; gestureBounds.set(bounds);
                            explainEmpty = !button.isEnabled(); downX = event.getX(); downY = event.getY();
                            forwardTouch(event);
                        }
                    }
                }
                return gesture;
            }
            if (!gesture || gestureButton == null) return false;
            if (action == MotionEvent.ACTION_UP && !cancelled) update();
            if (explainEmpty && action == MotionEvent.ACTION_MOVE && (Math.abs(event.getX() - downX) > touchSlop || Math.abs(event.getY() - downY) > touchSlop)) cancelTouch(event);
            if (!active || gestureButton == null || !gestureButton.isShown() || event.getPointerCount() > 1 || action == MotionEvent.ACTION_POINTER_DOWN) cancelTouch(event);
            else if (!cancelled) {
                forwardTouch(event);
            }
            if (action == MotionEvent.ACTION_UP && explainEmpty && !cancelled && gestureButton != null && gestureButton.isShown() && !gestureButton.isEnabled()) {
                try { showEmptyExplanation(); } catch (WindowManager.BadTokenException closed) { dismissExplanation(); }
            }
            return true;
        }

        void cancelTouch(MotionEvent source) {
            if (!gesture || cancelled || gestureButton == null) return;
            cancelled = true;
            MotionEvent cancel = source != null ? MotionEvent.obtain(source) : MotionEvent.obtain(0, 0, MotionEvent.ACTION_CANCEL, 0, 0, 0);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            try { gestureButton.dispatchTouchEvent(cancel); } finally { cancel.recycle(); }
        }

        private void forwardTouch(MotionEvent event) {
            MotionEvent local = MotionEvent.obtain(event); local.offsetLocation(-gestureBounds.left, -gestureBounds.top);
            try { gestureButton.dispatchTouchEvent(local); } finally { local.recycle(); }
        }

        private void cancelButtonTouch() { if (gestureButton == button) cancelTouch(null); }

        public void onViewAttachedToWindow(View v) {
            if (!active) return;
            try { if (v == header) synchronized (HEADERS) { HEADERS.put(header, new WeakReference<>(this)); } update(); }
            catch (Throwable failure) { failSafely(failure); }
        }

        public void onViewDetachedFromWindow(View v) {
            runCleanup(() -> { if (v == header) synchronized (HEADERS) { HEADERS.remove(header); } });
            runCleanup(this::dismissExplanation); runCleanup(() -> cancelTouch(null));
            if (v == header) gesture = false;
        }

        void dispose() {
            active = false; onViewDetachedFromWindow(header);
            runCleanup(() -> header.removeOnAttachStateChangeListener(this)); runCleanup(() -> recycler.removeOnAttachStateChangeListener(this));
            if (button != null) { runCleanup(() -> button.setOnClickListener(null)); runCleanup(() -> icons.removeView(button)); }
            if (searchButton != null) { runCleanup(() -> searchButton.setOnClickListener(null)); runCleanup(() -> icons.removeView(searchButton)); }
        }
    }
}
