package e.e.a;

import android.app.Activity;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.os.Build;
import android.util.Log;
import android.graphics.Canvas;
import android.view.ViewTreeObserver;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.WindowManager;
import android.webkit.WebView;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.widget.TextView;

/** A real pending destination, confined to the existing visible content viewport.
 *  Logical selection/history and existing media surfaces are not changed here. */
public final class InfoPending312 extends TextView
        implements View.OnLayoutChangeListener, View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener, Runnable {
    private final LoadingMotion314 indicator;
    private final Activity owner;
    private final ViewGroup frame;
    private final View root;
    private final boolean local;
    private final View anchor, tabs, toolbar;
    private final View[] obscured;
    private final int[] previousA11y;
    private final int[] location = new int[2];
    private boolean closed, presented;
    // Separate ownership of the decorative handoff after pending release.
    private ViewGroup fadeTarget;
    private ViewTreeObserver fadeObserver;
    private boolean fadeAdded;

    private InfoPending312(Activity owner, ViewGroup frame, View root, View anchor, View tabs, boolean local, String title, String id) {
        super(owner);
        this.owner=owner;
        this.frame = frame;
        this.root = root;
        this.local = local;
        this.anchor = anchor;
        this.tabs = tabs;
        toolbar = owner.findViewById(0x7f08002f); // verified stock ActionBarContainer
        int count = local ? frame.getChildCount() : 1;
        obscured = new View[count];
        previousA11y = new int[count];
        for (int i = 0; i < count; ++i) {
            View child = local ? frame.getChildAt(i) : anchor;
            obscured[i] = child;
            previousA11y[i] = child.getImportantForAccessibility();
        }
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
        indicator=LoadingMotion314.centered(this);
    }

    public static View show(Activity owner, View anchor, View tabs, String title, String id) {
        if (owner == null || owner.isFinishing() || owner.isDestroyed()) return null;
        if (anchor == null || !anchor.isShown() || !anchor.isAttachedToWindow()) {
            Log.w("nicoid-tabs", "Information pending: no live content");
            return null;
        }
        View root = owner.findViewById(android.R.id.content);
        if (root == null || !root.isAttachedToWindow() || !belongsTo(anchor, root)) {
            Log.w("nicoid-tabs", "Information pending: content ownership changed");
            return null;
        }
        // Native video_list.xml is a RelativeLayout. The verified inline slot is a
        // FrameLayout. A local fill child follows the existing layout's true size
        // even when a bar rebuild/rotation has not completed measurement yet.
        boolean frame = anchor instanceof FrameLayout &&
                !anchor.getClass().getName().endsWith("FragmentContainerView");
        if (frame || anchor instanceof RelativeLayout) {
            InfoPending312 panel = null;
            try {
                ViewGroup parent = (ViewGroup)anchor;
                panel = new InfoPending312(owner, parent, root, anchor, tabs, true, title, id);
                ViewGroup.LayoutParams params = frame
                        ? new FrameLayout.LayoutParams(-1, -1, Gravity.FILL)
                        : new RelativeLayout.LayoutParams(-1, -1);
                if (Build.VERSION.SDK_INT >= 21) {
                    float front = 0f;
                    for (int i=0,n=parent.getChildCount(); i<n; ++i)
                        front = Math.max(front, parent.getChildAt(i).getZ());
                    panel.setZ(front);
                }
                // Only previous children: making their parent NO_HIDE_DESCENDANTS
                // would also hide the pending UI itself from accessibility.
                panel.suppress();
                parent.addView(panel, parent.getChildCount(), params);
                anchor.addOnAttachStateChangeListener(panel);
                return panel;
            } catch (RuntimeException e) {
                if (panel != null) panel.release();
                Log.w("nicoid-tabs", "Information pending: local container rejected");
            }
        }
        // Fallback for uncommon custom fragment roots. Preserve the same-window
        // geometric clipping path, never guess or cover a different page.
        if (!(root instanceof FrameLayout)) return null;
        InfoPending312 panel = null;
        try {
            View source = anchor;
            while (source.getParent() != root) source = (View)source.getParent();
            int aboveSource = ((FrameLayout)root).indexOfChild(source) + 1;
            panel = new InfoPending312(owner, (FrameLayout) root, root, anchor, tabs, false, title, id);
            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT);
            if (!panel.fit(layout, false)) {
                Log.w("nicoid-tabs", "Information pending: viewport unavailable");
                return null;
            }
            panel.suppress();
            ((FrameLayout)root).addView(panel, aboveSource, layout);
            anchor.addOnLayoutChangeListener(panel);
            root.addOnLayoutChangeListener(panel);
            if (tabs != null) tabs.addOnLayoutChangeListener(panel);
            if (panel.toolbar != null) panel.toolbar.addOnLayoutChangeListener(panel);
            anchor.addOnAttachStateChangeListener(panel);
            return panel;
        } catch (RuntimeException e) {
            if (panel != null) panel.release();
            Log.w("nicoid-tabs", "Information pending: viewport rejected");
            return null;
        }
    }

    private void suppress() {
        for (View child : obscured)
            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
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
                && getParent() == frame && belongsTo(anchor, root);
    }

    public void release() {
        if (closed) return;
        closed = true;
        LoadingMotion314.freeze(this);
        anchor.removeOnLayoutChangeListener(this);
        if (!local) {
            frame.removeOnLayoutChangeListener(this);
            if (tabs != null) tabs.removeOnLayoutChangeListener(this);
            if (toolbar != null) toolbar.removeOnLayoutChangeListener(this);
        }
        anchor.removeOnAttachStateChangeListener(this);
        for (int i=0; i<obscured.length; ++i) {
            View child = obscured[i];
            if (child.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS)
                child.setImportantForAccessibility(previousA11y[i]);
        }
        if (getParent() == frame) {
            try { frame.removeView(this); }
            catch (RuntimeException ignored) { setVisibility(View.GONE); }
        }
    }

    public void onLayoutChange(View v, int l, int t, int r, int b,
                               int oldL, int oldT, int oldR, int oldB) {
        if (v == fadeTarget) {
            if (fadeAdded && (r-l != getWidth() || b-t != getHeight())) endFade313();
            return;
        }
        if (closed || local || !(getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        if (!fit((FrameLayout.LayoutParams)getLayoutParams(), true)) release();
    }

    public void onViewAttachedToWindow(View v) {}
    public void onViewDetachedFromWindow(View v) {
        if (v == fadeTarget) endFade313(); else release();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!closed && isShown()) presented = true;
        if(indicator!=null) indicator.drawCentered(canvas); else super.onDraw(canvas);
    }

    /** A local visual-only handoff after the real page is mounted. It neither owns
     *  any request nor delays tab selection, first content, or click handling. */
    public boolean handoff313(Activity owner, View target) {
        if (owner!=this.owner || !closed || !presented || getParent()!=null || fadeTarget!=null
                || !(target instanceof ViewGroup) || !belongsTo(target, root)
                || !target.isAttachedToWindow() || !target.isShown()
                || target.getWindowToken()!=root.getWindowToken()) return false;
        try {
            if (!motionAllowed(target)) return false;
            float duration = Settings.Global.getFloat(owner.getContentResolver(),"animator_duration_scale",1f);
            float transition = Settings.Global.getFloat(owner.getContentResolver(),"transition_animation_scale",1f);
            if (!(duration > 0f && duration <= 10f && transition > 0f && transition <= 10f)) return false;
            ViewTreeObserver observer=target.getViewTreeObserver();
            if (!observer.isAlive()) return false;
            fadeTarget=(ViewGroup)target;
            fadeObserver=observer;
            observer.addOnPreDrawListener(this);
            target.addOnAttachStateChangeListener(this);
            target.addOnLayoutChangeListener(this);
            // Only a fail-safe for cleanup if a queued frame/Animator callback
            // never runs. It is not a presentation or input delay.
            if (!target.postDelayed(this, (long)(120f*duration)+300L)) {
                endFade313();
                return false;
            }
            return true;
        } catch (RuntimeException | LinkageError e) {
            endFade313();
            return false;
        }
    }

    public boolean fading313(View target) { return fadeTarget == target && target != null; }

    private boolean motionAllowed(View target) {
        return !owner.isDestroyed() && !owner.isFinishing() && owner.hasWindowFocus()
                && target.getWindowToken()==root.getWindowToken()
                && (owner.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE)==0
                && ExpressiveMotion264.startEnabled(target)
                && PreferenceManager.getDefaultSharedPreferences(owner).getBoolean("tab_swipe_animation",true)
                && Settings.Global.getFloat(owner.getContentResolver(),"transition_animation_scale",1f)>0f;
    }

    private void unwatchFade() {
        ViewTreeObserver o=fadeObserver;
        fadeObserver=null;
        try {
            if (o!=null && o.isAlive()) o.removeOnPreDrawListener(this);
            else if (fadeTarget!=null) {
                o=fadeTarget.getViewTreeObserver();
                if (o.isAlive()) o.removeOnPreDrawListener(this);
            }
        } catch (RuntimeException | LinkageError ignored) {}
    }

    private static boolean staticContent(View v,int depth,int[] budget) {
        if (--budget[0]<0 || depth>16 || v instanceof SurfaceView
                || v instanceof TextureView || v instanceof WebView) return false;
        if (v instanceof ViewGroup) {
            ViewGroup g=(ViewGroup)v;
            for (int i=0,n=g.getChildCount(); i<n; ++i)
                if (!staticContent(g.getChildAt(i),depth+1,budget)) return false;
        }
        return true;
    }

    public boolean onPreDraw() {
        ViewGroup target=fadeTarget;
        unwatchFade();
        if (target==null) return true;
        try {
            int w=target.getWidth(),h=target.getHeight();
            if (w<=0 || h<=0 || !belongsTo(target,root)
                    || !motionAllowed(target)
                    || !VideoTabInlineController248.isInfoFadeCurrent313(owner,target)
                    || !staticContent(target,0,new int[]{512})) {
                endFade313();
                return true;
            }
            // ViewGroupOverlay is visual-only: it does not dispatch touch/focus
            // or take the real page out of accessibility navigation.
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_NONE);
            setAlpha(0.85f);
            measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
            layout(0,0,w,h);
            fadeAdded=true; // cleanup even after a partially successful add
            target.getOverlay().add(this);
            animate().alpha(0f).setDuration(120L)
                    .setInterpolator(ExpressiveMotion264.effects()).withEndAction(this).start();
        } catch (RuntimeException | LinkageError e) {
            endFade313();
        }
        return true;
    }

    public void run() { endFade313(); }

    public void endFade313() {
        ViewGroup target=fadeTarget;
        if (target==null) return;
        unwatchFade();
        fadeTarget=null;
        boolean added=fadeAdded;
        fadeAdded=false;
        try { target.removeOnAttachStateChangeListener(this); }
        catch (RuntimeException | LinkageError ignored) {}
        try { target.removeOnLayoutChangeListener(this); }
        catch (RuntimeException | LinkageError ignored) {}
        try { target.removeCallbacks(this); }
        catch (RuntimeException | LinkageError ignored) {}
        try { animate().withEndAction(null).cancel(); }
        catch (RuntimeException | LinkageError ignored) {}
        if (added) {
            try { target.getOverlay().remove(this); }
            catch (RuntimeException | LinkageError ignored) { setAlpha(0f); }
            // One resolved-source refresh when the opaque decoration is gone.
            // Never request per-animation-frame bitmap capture.
            try { VideoTabInlineController248.refreshInfoFade313(owner,target); }
            catch (RuntimeException | LinkageError ignored) {}
        }
    }

    // The visible pending destination is non-interactive; Tab bar and Back remain outside it.
    @Override public boolean onTouchEvent(MotionEvent event) { return true; }
}
