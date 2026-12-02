package app.template.extension.zalo.navigation;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

public final class ContactsGlass {
    private ContactsGlass() {}

    private static final java.util.Map<android.content.Context, java.lang.ref.WeakReference<ViewGroup>> CONTACT_LISTS =
        new java.util.WeakHashMap<>();
    private static final java.util.Map<View, android.graphics.RenderNode> STICKY_NODES = new java.util.WeakHashMap<>();

    private static boolean enabled(View view) {
        return view != null && NezumiPrefs.glassEnabled(view.getContext(), NezumiPrefs.LIQUID_GLASS_NAV);
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    public static void attach(View root) {
        if (!enabled(root)) return;
        View scroll = find(root, "chip_tabs_scroll");
        if (scroll == null || !(scroll.getParent() instanceof ViewGroup)
                || scroll.getParent() instanceof FilterLens) return;
        View[] chips = {find(scroll, "chip_tab_all"), find(scroll, "chip_tab_friend"), find(scroll, "chip_tab_oa")};
        for (View chip : chips) if (chip == null) return;
        ViewGroup parent = (ViewGroup) scroll.getParent();
        FilterLens glass = new FilterLens(scroll, chips);
        ViewGroup.LayoutParams placement = scroll.getLayoutParams();
        int index = parent.indexOfChild(scroll);
        parent.removeViewAt(index);
        try {
            glass.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
            parent.addView(glass, index, placement);
        } catch (RuntimeException failure) {
            glass.removeView(scroll);
            parent.addView(scroll, index, placement);
            return;
        }
        placement.height = dp(root, 36);
        if (placement instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) placement;
            margins.setMarginStart(dp(root, 8));
            margins.setMarginEnd(dp(root, 8));
        }
        glass.setLayoutParams(placement);
        parent.setBackground(null);
        for (View chip : chips) {
            ViewGroup.LayoutParams chipPlacement = chip.getLayoutParams();
            chipPlacement.height = dp(root, 28);
            chip.setLayoutParams(chipPlacement);
            chip.setBackground(null);
        }
        ((android.widget.LinearLayout) chips[0]).setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        View allLabel = find(chips[0], "title_chip_tab_all");
        if (allLabel instanceof android.widget.TextView) {
            ((android.widget.TextView) allLabel).setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        }
        View backdrop = find(root, "recycler_contacts");
        if (backdrop instanceof ViewGroup) {
            CONTACT_LISTS.put(root.getContext(), new java.lang.ref.WeakReference<>((ViewGroup) backdrop));
            backdrop.setOverScrollMode(View.OVER_SCROLL_NEVER);
            glass.setBackdropSource(backdrop);
            glass.setSampleBelowSource(true);
            glass.setDynamicBackground(true);
        }
        LiquidGlassNav.registerHeader(glass);
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    public static void clearAlphabetFill(View title) {
        if (enabled(title)) title.setBackground(null);
    }

    public static void styleAlphabet(View header) {
        if (!enabled(header)) return;
        View title = find(header, "tv_title");
        if (!(title instanceof android.widget.TextView)) return;
        clearAlphabetFill(title);
        boolean dark = ZaloUi.isDarkMode(header.getContext());
        ((android.widget.TextView) title).setTextColor(dark ? 0xFFDDE7F4 : 0xFF35465C);
        android.graphics.drawable.GradientDrawable glass = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            dark ? new int[] {0x385B7695, 0x2429374C} : new int[] {0xB8FFFFFF, 0x527BA2CF});
        glass.setCornerRadius(dp(header, 14));
        glass.setStroke(dp(header, 1), dark ? 0x557D9BBB : 0x4D25374D);
        int left = header.getPaddingLeft(), top = header.getPaddingTop();
        int right = header.getPaddingRight(), bottom = header.getPaddingBottom();
        header.setBackground(new android.graphics.drawable.InsetDrawable(glass,
            dp(header, 8), dp(header, 2), dp(header, 8), dp(header, 2)));
        header.setPadding(left, top, right, bottom);
    }
    public static void drawStickyAlphabet(View header, Canvas canvas, float y) {
        if (enabled(header) && android.os.Build.VERSION.SDK_INT >= 31 && canvas.isHardwareAccelerated()) {
            java.lang.ref.WeakReference<ViewGroup> reference = CONTACT_LISTS.get(header.getContext());
            ViewGroup list = reference == null ? null : reference.get();
            if (list != null && list.isShown()) drawStickyBackdrop(header, canvas, list, y);
        }
        header.draw(canvas);
    }

    private static void drawStickyBackdrop(View header, Canvas canvas, ViewGroup list, float y) {
        int inset = dp(header, 8), top = dp(header, 2);
        int width = header.getWidth() - 2 * inset, height = header.getHeight() - 2 * top;
        if (width <= 0 || height <= 0) return;
        android.graphics.RenderNode node = STICKY_NODES.get(header);
        if (node == null) {
            node = new android.graphics.RenderNode("Zen alphabet backdrop");
            float blur = dp(header, 8);
            node.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(blur, blur,
                android.graphics.Shader.TileMode.CLAMP));
            STICKY_NODES.put(header, node);
        }
        node.setPosition(inset, top, inset + width, top + height);
        Canvas recording = node.beginRecording(width, height);
        try {
            recording.translate(-inset, -y - top);
            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (row.getVisibility() != View.VISIBLE || row.getY() + row.getHeight() <= y
                        || row.getY() >= y + header.getHeight()) continue;
                int state = recording.save();
                recording.translate(row.getX(), row.getY());
                row.draw(recording);
                recording.restoreToCount(state);
            }
        } finally {
            node.endRecording();
        }
        android.graphics.Path clip = new android.graphics.Path();
        float radius = dp(header, 14);
        clip.addRoundRect(inset, top, inset + width, top + height, radius, radius,
            android.graphics.Path.Direction.CW);
        int state = canvas.save();
        canvas.clipPath(clip);
        canvas.drawRenderNode(node);
        canvas.restoreToCount(state);
    }

    private static final class FilterLens extends LiquidGlassView {
        private final View scroll;
        private final View[] chips;
        private final boolean dark;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF from = new RectF(), current = new RectF(), target = new RectF();
        private final int[] origin = new int[2], location = new int[2];
        private View selected;
        private long startedAt;
        private final android.view.ViewTreeObserver.OnPreDrawListener sync = this::syncSelection;

        FilterLens(View scroll, View[] chips) {
            super(scroll.getContext());
            this.scroll = scroll;
            this.chips = chips;
            dark = ZaloUi.isDarkMode(getContext());
            setCornerRadius(18 * getResources().getDisplayMetrics().density);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(sync);
        }

        @Override protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(sync);
            super.onDetachedFromWindow();
        }

        private boolean syncSelection() {
            View chip = chips[0];
            for (View candidate : chips) if (candidate.isSelected()) { chip = candidate; break; }
            if (chip.getWidth() == 0) return true;
            if (selected != chip) {
                selected = chip;
                from.set(current);
                startedAt = android.os.SystemClock.uptimeMillis();
            }
            getLocationInWindow(origin);
            chip.getLocationInWindow(location);
            float left = location[0] - origin[0], top = location[1] - origin[1];
            if (target.left != left || target.top != top || target.width() != chip.getWidth()
                    || target.height() != chip.getHeight()) {
                target.set(left, top, left + chip.getWidth(), top + chip.getHeight());
                invalidate();
            }
            return true;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (target.isEmpty()) return;
            float t = from.isEmpty() || !android.animation.ValueAnimator.areAnimatorsEnabled() ? 1f
                : Math.min(1f, (android.os.SystemClock.uptimeMillis() - startedAt) / 280f);
            float eased = 1f - (1f - t) * (1f - t) * (1f - t);
            current.set(from.left + (target.left - from.left) * eased, target.top,
                from.right + (target.right - from.right) * eased, target.bottom);
            int saved = canvas.save();
            canvas.clipRect(scroll.getLeft(), scroll.getTop(), scroll.getRight(), scroll.getBottom());
            float radius = current.height() / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xB00755BE : 0x990068FF);
            canvas.drawRoundRect(current, radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(getResources().getDisplayMetrics().density);
            paint.setColor(dark ? 0x99A9D7FF : 0xBB99D0FF);
            canvas.drawRoundRect(current, radius, radius, paint);
            canvas.restoreToCount(saved);
            if (t < 1f) postInvalidateOnAnimation();
        }
    }
}
