package e.e.a;

import android.app.Activity;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/** A real pending destination, confined to the existing visible content viewport.
 *  Logical selection/history and existing media surfaces are not changed here. */
public final class InfoPending312 extends TextView
        implements View.OnLayoutChangeListener, View.OnAttachStateChangeListener {
    private final FrameLayout frame;
    private final View anchor, tabs, toolbar;
    private final int previousA11y;
    private final int[] location = new int[2];
    private boolean closed;

    private InfoPending312(Activity owner, FrameLayout frame, View anchor, View tabs, String title, String id) {
        super(owner);
        this.frame = frame;
        this.anchor = anchor;
        this.tabs = tabs;
        toolbar = owner.findViewById(0x7f08002f); // verified stock ActionBarContainer
        previousA11y = anchor.getImportantForAccessibility();
        String label = PanelUi.tr(owner, "動画情報を読み込み中…", "Loading video information…", "正在載入影片資訊…");
        String known = title == null || title.trim().isEmpty() ? id : title;
        if (known != null && known.length() > 160) known = known.substring(0, 160) + "…";
        setText(known == null ? label : label + "\n\n" + known);
        setTextSize(14);
        setTextColor(DynamicTheme.textColor(this));
        setGravity(Gravity.CENTER);
        setMaxLines(6);
        setEllipsize(TextUtils.TruncateAt.END);
        int pad = PanelUi.dp(owner, 20);
        setPadding(pad, pad, pad, pad);
        setBackgroundColor(ThemeChoice.backgroundColor(owner) | 0xff000000);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        setFocusable(false);
    }

    public static View show(Activity owner, View anchor, View tabs, String title, String id) {
        if (owner == null || anchor == null || owner.isFinishing() || owner.isDestroyed()
                || !anchor.isShown() || !anchor.isAttachedToWindow()) return null;
        View root = owner.findViewById(android.R.id.content);
        if (!(root instanceof FrameLayout) || !root.isAttachedToWindow()
                || !belongsTo(anchor, root)) return null;
        InfoPending312 panel = null;
        try {
            View source = anchor;
            while (source.getParent() != root) source = (View)source.getParent();
            int aboveSource = ((FrameLayout)root).indexOfChild(source) + 1;
            panel = new InfoPending312(owner, (FrameLayout) root, anchor, tabs, title, id);
            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT);
            if (!panel.fit(layout, false)) return null;
            // Accessibility ownership only; no detach, no visibility/layout changes to the source.
            anchor.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            // Insert above source, below later siblings such as floating mini-player controls.
            ((FrameLayout)root).addView(panel, aboveSource, layout);
            anchor.addOnLayoutChangeListener(panel);
            root.addOnLayoutChangeListener(panel);
            if (tabs != null) tabs.addOnLayoutChangeListener(panel);
            if (panel.toolbar != null) panel.toolbar.addOnLayoutChangeListener(panel);
            anchor.addOnAttachStateChangeListener(panel);
            return panel;
        } catch (RuntimeException e) {
            if (panel != null) panel.release();
            return null;
        }
    }

    private static boolean belongsTo(View child, View root) {
        View current = child;
        while (current != root) {
            if (!(current.getParent() instanceof View)) return false;
            current = (View) current.getParent();
        }
        return child != root;
    }

    private boolean fit(FrameLayout.LayoutParams p, boolean update) {
        if (closed || !anchor.isShown() || !belongsTo(anchor, frame)
                || frame.getWidth() <= 0 || frame.getHeight() <= 0) return false;
        // Both views share the same window. Clamp to a real positive viewport.
        anchor.getLocationInWindow(location);
        int x = location[0], y = location[1];
        frame.getLocationInWindow(location);
        x -= location[0]; y -= location[1];
        int rootX = location[0], rootY = location[1];
        int left = Math.max(0, x), top = Math.max(0, y);
        int right = Math.min(frame.getWidth(), x + anchor.getWidth());
        int bottom = Math.min(frame.getHeight(), y + anchor.getHeight());
        // Glass bars may intentionally overlap the body; reserve their actual and resting
        // rectangles so the new content never consumes toolbar/tab touches during motion.
        for (int k=0; k<2; ++k) {
            View chrome = k == 0 ? tabs : toolbar;
            if (chrome == null || !chrome.isShown() || !chrome.isAttachedToWindow()
                    || chrome.getWindowToken() != frame.getWindowToken()) continue;
            chrome.getLocationInWindow(location);
            int cx = location[0] - rootX, cy = location[1] - rootY;
            int restY = cy - Math.round(chrome.getTranslationY());
            int ct = Math.min(cy, restY), cb = Math.max(cy, restY) + chrome.getHeight();
            if (cx >= right || cx + chrome.getWidth() <= left || ct >= bottom || cb <= top) continue;
            if ((long)ct + cb <= (long)top + bottom) top = Math.max(top, cb);
            else bottom = Math.min(bottom, ct);
        }
        int width = right - left, height = bottom - top;
        if (width <= 0 || height <= 0) return false;
        if (p.width != width || p.height != height || p.leftMargin != left || p.topMargin != top) {
            p.width = width; p.height = height; p.leftMargin = left; p.topMargin = top;
            if (update) setLayoutParams(p);
        }
        return true;
    }

    public boolean visible312() {
        return !closed && isAttachedToWindow() && isShown()
                && getParent() == frame && belongsTo(anchor, frame);
    }

    public void release() {
        if (closed) return;
        closed = true;
        anchor.removeOnLayoutChangeListener(this);
        frame.removeOnLayoutChangeListener(this);
        if (tabs != null) tabs.removeOnLayoutChangeListener(this);
        if (toolbar != null) toolbar.removeOnLayoutChangeListener(this);
        anchor.removeOnAttachStateChangeListener(this);
        if (anchor.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS)
            anchor.setImportantForAccessibility(previousA11y);
        if (getParent() == frame) {
            try { frame.removeView(this); }
            catch (RuntimeException ignored) { setVisibility(View.GONE); }
        }
    }

    public void onLayoutChange(View v, int l, int t, int r, int b,
                               int oldL, int oldT, int oldR, int oldB) {
        if (closed || !(getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        if (!fit((FrameLayout.LayoutParams)getLayoutParams(), true)) release();
    }

    public void onViewAttachedToWindow(View v) {}
    public void onViewDetachedFromWindow(View v) { release(); }

    // The visible pending destination is non-interactive; Tab bar and Back remain outside it.
    @Override public boolean onTouchEvent(MotionEvent event) { return true; }
}
