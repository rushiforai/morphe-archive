package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Applies real iOS 26 Liquid Glass to Instagram's DM thread top header:
 * <ul>
 *     <li>Real {@link HeaderGlass} + {@link GlassButtonDrawable} refracting glass circles behind
 *     the back button ({@code header_left_button}) and each right action button
 *     ({@code header_right_buttons}: Blend, Call, Video) with clean separation and press-swell
 *     spring physics.</li>
 *     <li>Real progressive {@link EdgeBlurView} blur behind the header, pulling the message list
 *     up underneath the header (with matching top padding and {@code clipToPadding=false}) so
 *     messages scroll smoothly behind the frosted header with zero hard cutoff line.</li>
 *     <li>Leaves the bottom message composer bar completely stock, matching iOS 26.</li>
 * </ul>
 */
final class DirectThreadGlass {
    private static final long SCAN_INTERVAL_MS = 400L;
    private static final float TARGET_CIRCLE_DP = 42f;
    private static final float MIN_CIRCLE_GAP_DP = 8f;
    private static final float EDGE_MARGIN_DP = 10f;

    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

    private DirectThreadGlass() {
    }

    /** Starts watching an activity's window for DM thread headers. Safe to call repeatedly. */
    static void watch(Activity activity) {
        if (activity == null || watched.containsKey(activity)) return;
        watched.put(activity, Boolean.TRUE);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new Watcher(activity, decor));
    }

    private static final class Ids {
        final int header;
        final int leftButton;
        final int rightButtons;
        final int contentBelowBar;
        final int messageList;
        final int divider;

        Ids(Activity activity) {
            Resources res = activity.getResources();
            String pkg = activity.getPackageName();
            header = id(res, pkg, "direct_thread_header");
            leftButton = id(res, pkg, "header_left_button");
            rightButtons = id(res, pkg, "header_right_buttons");
            contentBelowBar = id(res, pkg, "direct_thread_content_below_action_bar");
            messageList = id(res, pkg, "message_list");
            divider = id(res, pkg, "action_bar_divider");
        }

        private static int id(Resources res, String pkg, String name) {
            int resId = res.getIdentifier(name, "id", pkg);
            return resId != 0 ? resId : res.getIdentifier(name, "id", "com.instagram.android");
        }
    }

    /** Saved original state of a view we touched, for clean restoration when disabled. */
    private static final class SavedView {
        final Drawable background;
        final boolean clipChildren;
        final boolean clipToPadding;
        final float translationX;
        final float z;
        final int padLeft, padTop, padRight, padBottom;
        final int topMargin;
        final boolean hasMarginLp;
        final int belowRule;
        final int alignTopRule;
        final boolean hasRelativeLp;

        SavedView(View v) {
            this.background = v.getBackground();
            this.translationX = v.getTranslationX();
            this.z = v.getZ();
            this.padLeft = v.getPaddingLeft();
            this.padTop = v.getPaddingTop();
            this.padRight = v.getPaddingRight();
            this.padBottom = v.getPaddingBottom();
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                this.clipChildren = vg.getClipChildren();
                this.clipToPadding = vg.getClipToPadding();
            } else {
                this.clipChildren = true;
                this.clipToPadding = true;
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                this.hasMarginLp = true;
                this.topMargin = ((ViewGroup.MarginLayoutParams) lp).topMargin;
            } else {
                this.hasMarginLp = false;
                this.topMargin = 0;
            }
            if (lp instanceof RelativeLayout.LayoutParams) {
                this.hasRelativeLp = true;
                int[] rules = ((RelativeLayout.LayoutParams) lp).getRules();
                this.belowRule = rules[RelativeLayout.BELOW];
                this.alignTopRule = rules[RelativeLayout.ALIGN_PARENT_TOP];
            } else {
                this.hasRelativeLp = false;
                this.belowRule = 0;
                this.alignTopRule = 0;
            }
        }
    }

    /** Active Liquid Glass session bound to one DM thread header instance. */
    static final class Session {
        final View header;
        final View headerBranch;
        final ViewGroup page;
        final View contentTarget;
        final View messageList;
        final EdgeBlurView blur;
        final SurfaceSnapshots snapshots;
        final RectF snapshotRegion = new RectF();
        final ArrayList<View> buttons = new ArrayList<>();
        final ArrayList<GlassButtonDrawable> glass = new ArrayList<>();
        final HeaderGlass group;
        final float density;
        final IdentityHashMap<View, SavedView> saved = new IdentityHashMap<>();
        int baseColor = Color.BLACK;
        long stepAt;
        long buttonsFoundAt;
        int appliedShift;
        boolean shiftApplied;
        int forcedFrames = 6;
        boolean lastDark;
        boolean darkInitialized;

        Session(View header, View headerBranch, ViewGroup page, View contentTarget,
                View messageList, EdgeBlurView blur, float density) {
            this.header = header;
            this.headerBranch = headerBranch;
            this.page = page;
            this.contentTarget = contentTarget;
            this.messageList = messageList;
            this.blur = blur;
            this.density = density;
            this.snapshots = new SurfaceSnapshots(headerBranch);
            if (blur != null) blur.setSnapshots(snapshots);
            this.group = new HeaderGlass(density, this::drawBackdrop, glass);
        }

        /** Records what sits behind the DM header (scrolling chat messages) in page coordinates. */
        void drawBackdrop(Canvas rc) {
            for (int i = 0; i < page.getChildCount(); i++) {
                View child = page.getChildAt(i);
                if (child == headerBranch || child == blur || child instanceof EdgeBlurView) continue;
                if (child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f) continue;
                int save = rc.save();
                rc.translate(child.getLeft() + child.getTranslationX(), child.getTop() + child.getTranslationY());
                child.draw(rc);
                rc.restoreToCount(save);
            }
            snapshots.draw(rc);
            snapshots.drawBase(rc, baseColor);
        }

        void saveOnce(View v) {
            if (v != null && !saved.containsKey(v)) {
                saved.put(v, new SavedView(v));
            }
        }

        void restoreAll() {
            if (blur != null && blur.getParent() == page) {
                page.removeView(blur);
            }
            for (int i = 0; i < buttons.size(); i++) {
                View b = buttons.get(i);
                b.setScaleX(1f);
                b.setScaleY(1f);
            }
            for (Map.Entry<View, SavedView> entry : saved.entrySet()) {
                View v = entry.getKey();
                SavedView s = entry.getValue();
                if (v == null) continue;
                setBackgroundKeepingPadding(v, s.background);
                v.setTranslationX(s.translationX);
                v.setZ(s.z);
                v.setPadding(s.padLeft, s.padTop, s.padRight, s.padBottom);
                if (v instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) v;
                    vg.setClipChildren(s.clipChildren);
                    vg.setClipToPadding(s.clipToPadding);
                }
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                boolean lpChanged = false;
                if (s.hasMarginLp && lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.topMargin != s.topMargin) {
                        mlp.topMargin = s.topMargin;
                        lpChanged = true;
                    }
                }
                if (s.hasRelativeLp && lp instanceof RelativeLayout.LayoutParams) {
                    RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) lp;
                    if (s.belowRule != 0) rlp.addRule(RelativeLayout.BELOW, s.belowRule);
                    if (s.alignTopRule == 0) rlp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);
                    lpChanged = true;
                }
                if (lpChanged) v.setLayoutParams(lp);
            }
            saved.clear();
            buttons.clear();
            glass.clear();
        }
    }

    /** Computes compact, non-overlapping circle diameter matching iOS 26 DM header proportions. */
    static float computeCircleDiameter(float density, int headerHeight, float[] buttonCenterXs) {
        float d = TARGET_CIRCLE_DP * density;
        if (headerHeight > 0) {
            d = Math.min(d, headerHeight - 6f * density);
        }
        float minGap = MIN_CIRCLE_GAP_DP * density;
        if (buttonCenterXs != null) {
            for (int i = 0; i + 1 < buttonCenterXs.length; i++) {
                for (int j = i + 1; j < buttonCenterXs.length; j++) {
                    float dist = Math.abs(buttonCenterXs[j] - buttonCenterXs[i]);
                    if (dist > 0f) {
                        d = Math.min(d, dist - minGap);
                    }
                }
            }
        }
        return Math.max(0f, d);
    }

    private static final class Watcher implements ViewTreeObserver.OnPreDrawListener {
        private final Activity activity;
        private final View decor;
        private final float density;
        private final int[] location = new int[2];
        private Ids ids;
        private long lastScanAt;
        private Session session;

        Watcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
            this.density = activity.getResources().getDisplayMetrics().density;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    endSession();
                    return true;
                }
                if (!LiquidGlassNavBar.dmGlass()) {
                    endSession();
                    return true;
                }
                boolean dark = isDark();
                long now = SystemClock.uptimeMillis();

                if (session != null) {
                    if (!session.header.isAttachedToWindow()
                            || !session.page.isAttachedToWindow()
                            || session.headerBranch.getParent() != session.page
                            || !session.header.isShown()) {
                        endSession();
                    }
                }
                if (session == null && now - lastScanAt >= SCAN_INTERVAL_MS) {
                    lastScanAt = now;
                    tryStartSession();
                }
                if (session != null) {
                    enforce(session, dark, now);
                }
            } catch (Throwable t) {
                decor.getViewTreeObserver().removeOnPreDrawListener(this);
                Log.e(LiquidGlassNavBar.TAG, "DM glass failed", t);
                endSession();
            }
            return true;
        }

        private void endSession() {
            if (session != null) {
                session.restoreAll();
                session = null;
            }
        }

        private void tryStartSession() {
            if (ids == null) ids = new Ids(activity);
            if (ids.header == 0) return;
            View header = decor.findViewById(ids.header);
            if (header == null || !header.isShown() || header.getHeight() <= 0) return;

            View messageList = ids.messageList != 0 ? decor.findViewById(ids.messageList) : null;
            View contentBelow = ids.contentBelowBar != 0 ? decor.findViewById(ids.contentBelowBar) : null;
            View contentAnchor = contentBelow != null ? contentBelow : messageList;

            ViewGroup page = findCommonContainer(header, contentAnchor);
            if (page == null) {
                // Fallback: walk up from header to first tall container.
                ViewParent p = header.getParent();
                while (p instanceof ViewGroup) {
                    ViewGroup g = (ViewGroup) p;
                    if (g.getHeight() >= header.getHeight() * 3) {
                        page = g;
                        break;
                    }
                    p = g.getParent();
                }
            }
            if (page == null) return;

            View headerBranch = directChildOf(header, page);
            if (headerBranch == null) return;
            View contentBranch = contentAnchor != null ? directChildOf(contentAnchor, page) : null;
            if (contentBranch == headerBranch) contentBranch = null;
            View contentTarget = contentBelow != null && contentBelow.getParent() == page
                    ? contentBelow : contentBranch;

            EdgeBlurView blur = null;
            if (isStackingContainer(page)) {
                // Ensure headerBranch renders on top of contentBranch so messages slide under it.
                if (contentBranch != null && page.indexOfChild(headerBranch) < page.indexOfChild(contentBranch)) {
                    headerBranch.bringToFront();
                }
                for (int i = page.getChildCount() - 1; i >= 0; i--) {
                    View child = page.getChildAt(i);
                    if (child instanceof EdgeBlurView && ((EdgeBlurView) child).isAtTop()) {
                        page.removeView(child);
                    }
                }
                blur = new EdgeBlurView(header.getContext(), density, true);
                int idx = Math.max(0, page.indexOfChild(headerBranch));
                page.addView(blur, idx, createTopBlurParams(page, 1));
            }

            session = new Session(header, headerBranch, page, contentTarget, messageList, blur, density);
        }

        private void enforce(Session s, boolean dark, long now) {
            boolean themeChanged = !s.darkInitialized || s.lastDark != dark;
            s.darkInitialized = true;
            s.lastDark = dark;
            boolean live = themeChanged || s.forcedFrames > 0 || s.page.isDirty()
                    || (s.messageList != null && s.messageList.isDirty())
                    || (s.contentTarget != null && s.contentTarget.isDirty());
            if (s.forcedFrames > 0) s.forcedFrames--;

            // Keep header & wrapper backgrounds transparent so progressive blur shows smoothly.
            clearOpaqueBackground(s, s.header);
            if (s.headerBranch != s.header) {
                clearOpaqueBackground(s, s.headerBranch);
            }
            for (ViewParent p = s.header.getParent(); p instanceof ViewGroup && p != s.page; p = p.getParent()) {
                clearOpaqueBackground(s, (View) p);
            }
            if (ids.divider != 0) {
                View div = s.headerBranch.findViewById(ids.divider);
                if (div != null && div.getAlpha() != 0f) div.setAlpha(0f);
            }

            // Ensure headerBranch renders above contentBranch even inside LinearLayouts.
            if (s.contentTarget != null && s.page instanceof LinearLayout) {
                s.saveOnce(s.headerBranch);
                float wantZ = Math.max(s.headerBranch.getZ(), s.contentTarget.getZ() + 4f * density);
                if (s.headerBranch.getZ() < wantZ) s.headerBranch.setZ(wantZ);
            } else if (s.blur != null && s.blur.getParent() == s.page) {
                int blurIdx = s.page.indexOfChild(s.blur);
                int headerIdx = s.page.indexOfChild(s.headerBranch);
                if (blurIdx > headerIdx) {
                    s.page.removeView(s.blur);
                    s.page.addView(s.blur, Math.max(0, s.page.indexOfChild(s.headerBranch)));
                }
            }

            // Pull message list behind the header so messages flow softly through the blur/glass.
            int inset = statusBarInset(s.page);
            enforceContentUnderHeader(s, inset);

            // Size and update the progressive top EdgeBlurView.
            int headerBottom = bottomInParent(s.header, s.page);
            if (s.blur != null && s.blur.getParent() == s.page && headerBottom > 0) {
                s.blur.syncLook();
                int blurHeight = inset + headerBottom + s.blur.extraTop;
                ViewGroup.LayoutParams lp = s.blur.getLayoutParams();
                boolean changed = false;
                if (lp.height != blurHeight) {
                    lp.height = blurHeight;
                    changed = true;
                }
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.topMargin != -inset) {
                        mlp.topMargin = -inset;
                        changed = true;
                    }
                }
                if (changed) {
                    s.blur.setLayoutParams(lp);
                    s.forcedFrames = Math.max(s.forcedFrames, 4);
                    live = true;
                }
                s.blur.setExtent(-1);
                if (s.blur.getAlpha() != 1f) s.blur.setAlpha(1f);
                if (s.blur.getVisibility() != View.VISIBLE) s.blur.setVisibility(View.VISIBLE);
                s.blur.setDark(dark);
                int behind = colorBehind(s.page, dark);
                s.blur.setBackgroundColorBehind(behind);
                s.snapshotRegion.set(0, -inset, s.page.getWidth(), -inset + blurHeight);
                if (live || s.snapshots.copying(s.snapshotRegion)) {
                    s.snapshots.update(s.snapshotRegion);
                    s.blur.invalidate();
                }
            }

            // Enforce real HeaderGlass + GlassButtonDrawable on the DM header buttons.
            enforceButtons(s, dark, now, headerBottom, live);
        }

        private void enforceContentUnderHeader(Session s, int inset) {
            if (s.contentTarget == null || s.messageList == null) return;
            if (!s.shiftApplied) {
                int headerTop = topInParent(s.headerBranch, s.page);
                int contentTop = topInParent(s.contentTarget, s.page);
                int gap = Math.max(0, contentTop - headerTop);
                int totalShift = gap + inset;
                if (totalShift <= 0) return;

                s.saveOnce(s.contentTarget);
                s.saveOnce(s.messageList);
                ViewGroup.LayoutParams lp = s.contentTarget.getLayoutParams();
                boolean lpChanged = false;
                if (lp instanceof RelativeLayout.LayoutParams) {
                    RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) lp;
                    if (rlp.getRules()[RelativeLayout.BELOW] != 0) {
                        rlp.removeRule(RelativeLayout.BELOW);
                        rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                        lpChanged = true;
                    }
                    if (rlp.topMargin != -inset) {
                        rlp.topMargin = -inset;
                        lpChanged = true;
                    }
                } else if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    int targetMargin = mlp.topMargin - totalShift;
                    if (mlp.topMargin != targetMargin) {
                        mlp.topMargin = targetMargin;
                        lpChanged = true;
                    }
                }
                if (lpChanged) {
                    s.contentTarget.setLayoutParams(lp);
                }
                if (s.messageList instanceof ViewGroup) {
                    ViewGroup listGroup = (ViewGroup) s.messageList;
                    if (listGroup.getClipToPadding()) listGroup.setClipToPadding(false);
                    if (listGroup.getClipChildren()) listGroup.setClipChildren(false);
                }
                s.messageList.setPadding(
                        s.messageList.getPaddingLeft(),
                        s.messageList.getPaddingTop() + totalShift,
                        s.messageList.getPaddingRight(),
                        s.messageList.getPaddingBottom()
                );
                unclipUpTo(s, s.messageList, s.page);
                if (inset > 0) unclipAbovePage(s, s.page);
                s.appliedShift = totalShift;
                s.shiftApplied = true;
            } else {
                // Keep clipToPadding off if Instagram resets it on message updates.
                if (s.messageList instanceof ViewGroup && ((ViewGroup) s.messageList).getClipToPadding()) {
                    ((ViewGroup) s.messageList).setClipToPadding(false);
                }
            }
        }

        private void enforceButtons(Session s, boolean dark, long now, int headerBottom, boolean live) {
            if (s.buttonsFoundAt == 0 || now - s.buttonsFoundAt >= SCAN_INTERVAL_MS) {
                s.buttonsFoundAt = now;
                findButtons(s);
            }
            if (s.buttons.isEmpty()) return;

            float[] centers = new float[s.buttons.size()];
            for (int i = 0; i < s.buttons.size(); i++) {
                centers[i] = restingCenterX(s.buttons.get(i));
            }
            float diameter = computeCircleDiameter(density, s.header.getHeight(), centers);
            if (diameter <= 0f) return;

            // Nudge outer edge buttons slightly inward so circles clear screen edges like iOS 26.
            float margin = EDGE_MARGIN_DP * density;
            int width = decor.getWidth();
            float leftEdge = Float.MAX_VALUE, rightEdge = -Float.MAX_VALUE;
            for (int i = 0; i < s.buttons.size(); i++) {
                float c = centers[i];
                if (c < width / 2f) leftEdge = Math.min(leftEdge, c - diameter / 2f);
                else rightEdge = Math.max(rightEdge, c + diameter / 2f);
            }
            float leftShift = leftEdge == Float.MAX_VALUE ? 0f : Math.max(0f, margin - leftEdge);
            float rightShift = rightEdge == -Float.MAX_VALUE ? 0f : Math.min(0f, width - margin - rightEdge);
            for (int i = 0; i < s.buttons.size(); i++) {
                View button = s.buttons.get(i);
                s.saveOnce(button);
                float shift = centers[i] < width / 2f ? leftShift : rightShift;
                if (Math.abs(button.getTranslationX() - shift) >= 1f) {
                    button.setTranslationX(shift);
                }
            }

            // Prepare shared real-glass backdrop recording for HeaderGlass.
            int bg = colorBehind(s.page, dark);
            s.baseColor = Color.alpha(bg) == 0xFF ? bg : (dark ? Color.BLACK : Color.WHITE);
            int recordH = Math.min(s.page.getHeight(),
                    Math.max(headerBottom, s.headerBranch.getBottom()) + Math.round(24 * density));
            s.group.beginFrame(s.page.getWidth(), recordH);

            long nanos = System.nanoTime();
            float dt = s.stepAt == 0 ? 0f : Math.min(1f / 30f, (nanos - s.stepAt) / 1e9f);
            boolean moving = false;

            for (int i = 0; i < s.buttons.size(); i++) {
                View button = s.buttons.get(i);
                GlassButtonDrawable drawable = s.glass.get(i);
                drawable.setDark(dark);
                drawable.setReveal(1f);
                drawable.setDiameter(diameter);
                if (button.getBackground() != drawable) {
                    setBackgroundKeepingPadding(button, drawable);
                }

                // Circle center in page coordinates for live backdrop refraction.
                float px = button.getWidth() / 2f;
                float py = button.getHeight() / 2f;
                for (View v = button; v != s.page; ) {
                    px += v.getLeft() + v.getTranslationX();
                    py += v.getTop() + v.getTranslationY();
                    ViewParent parent = v.getParent();
                    if (!(parent instanceof View)) break;
                    v = (View) parent;
                }
                drawable.setPlacement(px, py);

                moving |= drawable.step(dt);
                float scale = drawable.scaleValue();
                if (scale != drawable.appliedScale) {
                    drawable.appliedScale = scale;
                    button.setScaleX(scale);
                    button.setScaleY(scale);
                }
                unclipUpTo(s, button, s.headerBranch);
                if (live || moving) button.invalidate();
            }
            s.stepAt = moving ? nanos : 0L;
            if (moving) {
                for (int i = 0; i < s.buttons.size(); i++) {
                    s.buttons.get(i).postInvalidateOnAnimation();
                }
            }
        }

        private void findButtons(Session s) {
            ArrayList<View> now = new ArrayList<>();
            if (ids.leftButton != 0) {
                View left = s.header.findViewById(ids.leftButton);
                if (left != null && left.getVisibility() == View.VISIBLE && left.getWidth() > 0) {
                    now.add(left);
                }
            }
            if (ids.rightButtons != 0) {
                View right = s.header.findViewById(ids.rightButtons);
                if (right instanceof ViewGroup) {
                    ViewGroup rg = (ViewGroup) right;
                    for (int i = 0; i < rg.getChildCount(); i++) {
                        View child = rg.getChildAt(i);
                        if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) {
                            now.add(child);
                        }
                    }
                }
            }
            View jump = s.header.findViewWithTag("vetra_chat_jump");
            if (jump != null && jump.getVisibility() == View.VISIBLE && jump.getWidth() > 0 && !now.contains(jump)) {
                now.add(jump);
            }
            if (now.equals(s.buttons)) return;
            ArrayList<GlassButtonDrawable> nextGlass = new ArrayList<>(now.size());
            for (int i = 0; i < now.size(); i++) {
                View b = now.get(i);
                int oldIdx = s.buttons.indexOf(b);
                nextGlass.add(oldIdx >= 0 ? s.glass.get(oldIdx) : new GlassButtonDrawable(density, s.group));
            }
            s.buttons.clear();
            s.buttons.addAll(now);
            s.glass.clear();
            s.glass.addAll(nextGlass);
        }

        private float restingCenterX(View v) {
            v.getLocationInWindow(location);
            return location[0] + v.getWidth() / 2f - v.getTranslationX();
        }

        private void clearOpaqueBackground(Session s, View v) {
            Drawable bg = v.getBackground();
            if (bg == null) return;
            if (bg instanceof ColorDrawable && Color.alpha(((ColorDrawable) bg).getColor()) == 0) return;
            s.saveOnce(v);
            setBackgroundKeepingPadding(v, null);
        }

        private void unclipUpTo(Session s, View v, View stopAt) {
            for (ViewParent p = v.getParent(); p instanceof ViewGroup; p = p.getParent()) {
                ViewGroup g = (ViewGroup) p;
                s.saveOnce(g);
                if (g.getClipChildren()) g.setClipChildren(false);
                if (g.getClipToPadding()) g.setClipToPadding(false);
                if (g == stopAt) break;
            }
        }

        private void unclipAbovePage(Session s, ViewGroup page) {
            for (ViewParent p = page; p instanceof ViewGroup; p = p.getParent()) {
                ViewGroup g = (ViewGroup) p;
                s.saveOnce(g);
                if (g.getClipChildren()) g.setClipChildren(false);
                if (g.getClipToPadding()) g.setClipToPadding(false);
                g.getLocationInWindow(location);
                if (location[1] - g.getTranslationY() <= 0) break;
            }
        }

        private int statusBarInset(View page) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            int top;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                top = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
            } else {
                top = insets.getSystemWindowInsetTop();
            }
            if (top <= 0) return 0;
            page.getLocationInWindow(location);
            int y = Math.round(location[1] - page.getTranslationY());
            return y > 0 && y <= top + Math.round(4 * density) ? y : 0;
        }

        private boolean isDark() {
            int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }
    }

    private static boolean isStackingContainer(ViewGroup g) {
        return !(g instanceof LinearLayout);
    }

    private static ViewGroup.LayoutParams createTopBlurParams(ViewGroup parent, int height) {
        if (parent instanceof FrameLayout) {
            return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height, Gravity.TOP);
        }
        if (parent instanceof RelativeLayout) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, height);
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            return lp;
        }
        return new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
    }

    private static ViewGroup findCommonContainer(View a, View b) {
        if (a == null || b == null) return null;
        ArrayList<ViewGroup> ancestors = new ArrayList<>();
        for (ViewParent p = a.getParent(); p instanceof ViewGroup; p = p.getParent()) {
            ancestors.add((ViewGroup) p);
        }
        for (ViewParent p = b.getParent(); p instanceof ViewGroup; p = p.getParent()) {
            ViewGroup g = (ViewGroup) p;
            if (ancestors.contains(g)) return g;
        }
        return null;
    }

    private static View directChildOf(View v, ViewGroup ancestor) {
        View cur = v;
        while (cur != null && cur.getParent() != ancestor) {
            ViewParent p = cur.getParent();
            if (!(p instanceof View)) return null;
            cur = (View) p;
        }
        return cur;
    }

    private static int topInParent(View v, ViewGroup ancestor) {
        int y = 0;
        for (View cur = v; cur != null && cur != ancestor; ) {
            y += cur.getTop();
            ViewParent p = cur.getParent();
            if (!(p instanceof View)) break;
            cur = (View) p;
        }
        return y;
    }

    private static int bottomInParent(View v, ViewGroup ancestor) {
        return topInParent(v, ancestor) + v.getHeight();
    }

    private static int colorBehind(View page, boolean dark) {
        for (View v = page; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            Drawable bg = v.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (Color.alpha(color) == 0xFF) return color;
            }
        }
        return dark ? Color.BLACK : Color.WHITE;
    }

    private static void setBackgroundKeepingPadding(View v, Drawable background) {
        int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
        v.setBackground(background);
        v.setPadding(l, t, r, b);
    }
}
