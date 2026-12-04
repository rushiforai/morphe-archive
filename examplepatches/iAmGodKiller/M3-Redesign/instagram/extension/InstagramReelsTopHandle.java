package app.morphe.extension.instagram.patches.savedtab;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Moves Instagram Reels creator {@code @handle} + same-row Follow / Subscribe controls
 * from the bottom of each Reel page all the way to the top using a zero-mutation proxy view
 * with full native touch forwarding.
 */
final class InstagramReelsTopHandle {

    private static final String REELS_TOP_HANDLE_TAG = "morphe_ig_reels_top_handle_proxy";

    private static final String ID_CLIPS_PAGER = "clips_viewer_view_pager";
    private static final String ID_CLIPS_ACTION_BAR = "clips_viewer_action_bar";
    private static final String ID_CLIPS_AUTHOR_ROW = "clips_author_info_component";
    private static final String ID_CLIPS_UFI_COLUMN = "clips_ufi_component";
    private static final String ID_CLIPS_MEDIA = "clips_media_component";

    private static final Map<Activity, ReelsTopHandleAttachment> REELS_ATTACHMENTS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private InstagramReelsTopHandle() {
    }

    static void ensureReelsHandleAttached(@NonNull Activity activity) {
        ReelsTopHandleAttachment attachment;
        synchronized (REELS_ATTACHMENTS) {
            attachment = REELS_ATTACHMENTS.get(activity);
            if (attachment == null) {
                attachment = new ReelsTopHandleAttachment(activity);
                REELS_ATTACHMENTS.put(activity, attachment);
                attachment.register();
            }
        }
        attachment.syncFrame();
    }

    static void syncReelsHandleForActivity(@NonNull Activity activity) {
        ReelsTopHandleAttachment attachment;
        synchronized (REELS_ATTACHMENTS) {
            attachment = REELS_ATTACHMENTS.get(activity);
        }
        if (attachment != null) {
            attachment.syncFrame();
        } else if (InstagramSavedTabFilter.isReelsHandleOnTopEnabled(activity)) {
            ensureReelsHandleAttached(activity);
        }
    }

    static void cleanupForActivity(@NonNull Activity activity) {
        ReelsTopHandleAttachment reels = REELS_ATTACHMENTS.remove(activity);
        if (reels != null) {
            reels.cleanup();
        }
    }

    private static final class ReelsTopHandleAttachment {
        final WeakReference<Activity> activityRef;
        final Map<ViewGroup, ReelsTopHeaderProxyView> pageProxies = new WeakHashMap<>();
        final Map<View, Boolean> hiddenOriginals = new WeakHashMap<>();
        final List<WeakReference<ViewGroup>> cachedPagers = new ArrayList<>();
        final int[] tmpLocA = new int[2];
        final int[] tmpLocB = new int[2];
        final int[] tmpLocC = new int[2];

        long lastPagerScanMs;

        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncFrame();
            return true;
        };

        ReelsTopHandleAttachment(@NonNull Activity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        void register() {
            Activity act = activityRef.get();
            if (act == null || act.getWindow() == null) return;
            View decor = act.getWindow().getDecorView();
            if (decor == null) return;
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        void syncFrame() {
            try {
                Activity act = activityRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    cleanup();
                    return;
                }
                if (!InstagramSavedTabFilter.isReelsHandleOnTopEnabled(act)) {
                    restoreAll();
                    return;
                }
                if (act.getWindow() == null) return;
                View decor = act.getWindow().getDecorView();
                if (decor == null || !decor.isShown()) return;

                pruneDetachedEntries();

                List<ViewGroup> pagers = collectVisibleReelsPagers(act, decor);
                if (pagers.isEmpty()) {
                    return;
                }

                int authorId = InstagramSavedTabFilter.resolveId(act, ID_CLIPS_AUTHOR_ROW);
                if (authorId == 0) return;

                int ufiId = InstagramSavedTabFilter.resolveId(act, ID_CLIPS_UFI_COLUMN);
                int mediaId = InstagramSavedTabFilter.resolveId(act, ID_CLIPS_MEDIA);
                int actionBarId = InstagramSavedTabFilter.resolveId(act, ID_CLIPS_ACTION_BAR);

                int safeTop = InstagramSavedTabFilter.getTopSafeInset(decor);
                float density = act.getResources().getDisplayMetrics().density;

                for (ViewGroup pager : pagers) {
                    if (!pager.isShown() || pager.getWidth() <= 0 || pager.getHeight() <= 0) {
                        continue;
                    }
                    pager.getLocationInWindow(tmpLocA);
                    int pagerLeftInWin = tmpLocA[0];
                    int pagerTopInWin = tmpLocA[1];
                    View actionBar = resolveActionBarForPager(pager, decor, actionBarId);

                    // CRITICAL: clips_viewer_view_pager is a ViewPager2 whose single direct child
                    // is an internal RecyclerView holding the actual Reel pages! Unwrap it via pagesOf().
                    ViewGroup pages = pagesOf(pager);
                    int count = Math.min(pages.getChildCount(), 12);
                    for (int i = 0; i < count; i++) {
                        View child = pages.getChildAt(i);
                        if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE
                                || child.getWidth() <= 0 || child.getHeight() <= 0) {
                            continue;
                        }
                        syncReelPage(
                                act,
                                (ViewGroup) child,
                                pagerLeftInWin,
                                pagerTopInWin,
                                authorId,
                                ufiId,
                                mediaId,
                                actionBar,
                                safeTop,
                                density
                        );
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void pruneDetachedEntries() {
            if (!pageProxies.isEmpty()) {
                for (Map.Entry<ViewGroup, ReelsTopHeaderProxyView> e : new ArrayList<>(pageProxies.entrySet())) {
                    ViewGroup host = e.getKey();
                    ReelsTopHeaderProxyView proxy = e.getValue();
                    if (host == null || !host.isAttachedToWindow()) {
                        if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                            ((ViewGroup) proxy.getParent()).removeView(proxy);
                        }
                        pageProxies.remove(host);
                    }
                }
            }
            if (!hiddenOriginals.isEmpty()) {
                for (View orig : new ArrayList<>(hiddenOriginals.keySet())) {
                    if (orig == null || !orig.isAttachedToWindow()) {
                        hiddenOriginals.remove(orig);
                    }
                }
            }
        }

        @NonNull
        private static ViewGroup pagesOf(@NonNull ViewGroup pager) {
            if (pager.getChildCount() == 1) {
                View only = pager.getChildAt(0);
                if (only instanceof ViewGroup) {
                    return (ViewGroup) only;
                }
            }
            return pager;
        }

        @NonNull
        private List<ViewGroup> collectVisibleReelsPagers(@NonNull Activity act, @NonNull View decor) {
            List<ViewGroup> active = new ArrayList<>(2);
            for (int i = cachedPagers.size() - 1; i >= 0; i--) {
                ViewGroup p = cachedPagers.get(i).get();
                if (p == null || !p.isAttachedToWindow()) {
                    cachedPagers.remove(i);
                } else if (p.isShown() && p.getWidth() > 0 && p.getHeight() > 0) {
                    active.add(p);
                }
            }

            long now = SystemClock.uptimeMillis();
            if (active.isEmpty() || now - lastPagerScanMs >= 350L) {
                if (active.isEmpty() && now - lastPagerScanMs < 180L) {
                    return active;
                }
                lastPagerScanMs = now;
                int pagerId = InstagramSavedTabFilter.resolveId(act, ID_CLIPS_PAGER);
                if (pagerId == 0) return active;

                List<ViewGroup> found = new ArrayList<>(4);
                collectVisibleGroupsById(decor, pagerId, found, 4, 0);
                cachedPagers.clear();
                for (ViewGroup p : found) {
                    cachedPagers.add(new WeakReference<>(p));
                }
                return found;
            }
            return active;
        }

        private static void collectVisibleGroupsById(
                @NonNull View v,
                int targetId,
                @NonNull List<ViewGroup> out,
                int limit,
                int depth
        ) {
            if (depth > 30 || out.size() >= limit) return;
            if (v.getVisibility() != View.VISIBLE) return;
            Object tag = v.getTag();
            if (InstagramSavedTabFilter.SAVED_TAB_TAG.equals(tag) || REELS_TOP_HANDLE_TAG.equals(tag)) return;

            if (v.getId() == targetId && v instanceof ViewGroup) {
                if (v.getWidth() > 0 && v.getHeight() > 0) {
                    out.add((ViewGroup) v);
                }
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    collectVisibleGroupsById(vg.getChildAt(i), targetId, out, limit, depth + 1);
                    if (out.size() >= limit) return;
                }
            }
        }

        @Nullable
        private static View resolveActionBarForPager(
                @NonNull ViewGroup pager,
                @NonNull View decor,
                int actionBarId
        ) {
            if (actionBarId == 0) return null;
            ViewParent p = pager.getParent();
            int steps = 0;
            while (p instanceof ViewGroup && steps++ < 6) {
                View found = ((ViewGroup) p).findViewById(actionBarId);
                if (found != null && found.isShown()) {
                    return found;
                }
                p = p.getParent();
            }
            View fallback = decor.findViewById(actionBarId);
            return fallback != null && fallback.isShown() ? fallback : null;
        }

        @Nullable
        private static ViewGroup resolveProxyHost(@NonNull ViewGroup page, @NonNull View author) {
            if (page instanceof FrameLayout) {
                return page;
            }
            // Walk up from author toward page for the highest full-page FrameLayout (matching
            // HushGram's ReelButtonRow, which only adds top-left stand-ins to a FrameLayout).
            ViewGroup best = null;
            ViewParent p = author.getParent();
            int minW = Math.round(page.getWidth() * 0.7f);
            int minH = Math.round(page.getHeight() * 0.7f);
            int guard = 0;
            while (p instanceof ViewGroup && p != page && guard++ < 20) {
                ViewGroup vg = (ViewGroup) p;
                if (vg instanceof FrameLayout && vg.getWidth() >= minW && vg.getHeight() >= minH) {
                    best = vg;
                }
                p = vg.getParent();
            }
            if (best != null) return best;
            if (page instanceof RelativeLayout) {
                return page;
            }
            return null;
        }

        private static boolean placeIn(@NonNull View view, @NonNull ViewGroup container, @NonNull int[] out) {
            float x = 0f;
            float y = 0f;
            View cur = view;
            int guard = 0;
            while (cur != null && cur != container && guard++ < 32) {
                x += cur.getX();
                y += cur.getY();
                ViewParent p = cur.getParent();
                if (p instanceof View) {
                    x -= ((View) p).getScrollX();
                    y -= ((View) p).getScrollY();
                    cur = (View) p;
                } else {
                    return false;
                }
            }
            if (cur != container) return false;
            out[0] = Math.round(x);
            out[1] = Math.round(y);
            return true;
        }

        private static boolean hasDirtyDescendant(@NonNull View v, int depth) {
            if (depth > 6) return false;
            if (v.isDirty()) return true;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    if (hasDirtyDescendant(vg.getChildAt(i), depth + 1)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void syncReelPage(
                @NonNull Activity act,
                @NonNull ViewGroup page,
                int pagerLeftInWin,
                int pagerTopInWin,
                int authorId,
                int ufiId,
                int mediaId,
                @Nullable View actionBar,
                int safeTop,
                float density
        ) {
            View author = page.findViewById(authorId);
            if (author == null || author.getWidth() <= 0 || author.getHeight() <= 0) return;
            if (author.getVisibility() == View.GONE) return;

            ViewGroup host = resolveProxyHost(page, author);
            if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0) return;

            if (!placeIn(author, host, tmpLocB)) return;
            int authorRelTop = tmpLocB[1];
            // Only move bottom-anchored Reels author rows (ignore already-top elements).
            if (authorRelTop < host.getHeight() * 0.25f) {
                return;
            }

            // Collect author row + same-line Follow / Subscribe buttons next to it in host coordinates.
            List<View> headerViews = collectAuthorAndFollowViews(author, host, ufiId, mediaId, density);
            if (headerViews.isEmpty()) return;

            // Compute union bounding box in host-local coordinates (100% immune to pager scrolling!).
            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int maxY = Integer.MIN_VALUE;
            int[] viewLefts = new int[headerViews.size()];
            int[] viewTops = new int[headerViews.size()];
            for (int i = 0; i < headerViews.size(); i++) {
                View v = headerViews.get(i);
                if (!placeIn(v, host, tmpLocC)) return;
                int vx = tmpLocC[0];
                int vy = tmpLocC[1];
                viewLefts[i] = vx;
                viewTops[i] = vy;
                if (vx < minX) minX = vx;
                if (vy < minY) minY = vy;
                if (vx + v.getWidth() > maxX) maxX = vx + v.getWidth();
                if (vy + v.getHeight() > maxY) maxY = vy + v.getHeight();
            }

            int totalW = maxX - minX;
            int totalH = maxY - minY;
            if (totalW <= 0 || totalH <= 0) return;

            // Respect Clear Mode & Burn-in Guard opacity along ancestors.
            float effectiveAlpha = computeEffectiveAlpha(author, host);

            // Hide all original bottom views cleanly via INVISIBLE (preserves Litho layout & blocks bottom taps).
            for (View v : headerViews) {
                hiddenOriginals.put(v, Boolean.TRUE);
                if (v.getVisibility() == View.VISIBLE) {
                    v.setVisibility(View.INVISIBLE);
                }
            }

            // Convert host-local positions into proxy-local offsets.
            int[] offsetXs = new int[headerViews.size()];
            int[] offsetYs = new int[headerViews.size()];
            boolean anyDirty = false;
            for (int i = 0; i < headerViews.size(); i++) {
                offsetXs[i] = viewLefts[i] - minX;
                offsetYs[i] = viewTops[i] - minY;
                if (!anyDirty && hasDirtyDescendant(headerViews.get(i), 0)) {
                    anyDirty = true;
                }
            }

            boolean needsInvalidate = anyDirty;
            ReelsTopHeaderProxyView proxy = pageProxies.get(host);
            if (proxy == null || proxy.getParent() != host) {
                if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                    ((ViewGroup) proxy.getParent()).removeView(proxy);
                }
                proxy = new ReelsTopHeaderProxyView(act);
                proxy.setTag(REELS_TOP_HANDLE_TAG);
                // Match HushGram ReelButtonRow: explicit TOP|START FrameLayout.LayoutParams,
                // zero forced elevation/translationZ, and NEVER bringToFront() in onPreDraw()
                // so we never trigger page/parent requestLayout() loops against GlassTabBar!
                ViewGroup.LayoutParams addLp = host instanceof FrameLayout
                        ? new FrameLayout.LayoutParams(totalW, totalH, Gravity.TOP | Gravity.START)
                        : new ViewGroup.LayoutParams(totalW, totalH);
                host.addView(proxy, addLp);
                pageProxies.put(host, proxy);
                needsInvalidate = true;
            }

            boolean targetsChanged = proxy.bindTargets(headerViews, offsetXs, offsetYs, page.getTop());
            if (targetsChanged) {
                needsInvalidate = true;
                // Catch async avatar image loads and Follow state binds on freshly bound/recycled Reel pages.
                final WeakReference<ReelsTopHeaderProxyView> proxyRef = new WeakReference<>(proxy);
                long[] catchUpDelays = new long[]{150L, 450L, 1000L};
                for (long delay : catchUpDelays) {
                    proxy.postDelayed(() -> {
                        ReelsTopHeaderProxyView p = proxyRef.get();
                        if (p != null && p.isAttachedToWindow()) p.invalidate();
                    }, delay);
                }
            }

            ViewGroup.LayoutParams lp = proxy.getLayoutParams();
            if (lp != null && (Math.abs(lp.width - totalW) > 2 || Math.abs(lp.height - totalH) > 2)) {
                lp.width = totalW;
                lp.height = totalH;
                proxy.setLayoutParams(lp);
                needsInvalidate = true;
            }

            int hostOffsetInPageX = 0;
            int hostOffsetInPageY = 0;
            if (host != page && placeIn(host, page, tmpLocC)) {
                hostOffsetInPageX = tmpLocC[0];
                hostOffsetInPageY = tmpLocC[1];
            }

            // Place ALL THE WAY AT THE TOP OF THE PAGE using the stationary pager's resting top
            // coordinate (never the mid-swipe scrolling page Y, so handles glide smoothly with each Reel!).
            float minSide = Math.round(12f * density);
            float leftX = Math.max(minSide, minX);
            float topInWindow = safeTop + Math.round(6f * density);

            // Only adjust around actual visible non-scrim leaf controls in clips_viewer_action_bar
            // within the top 58dp (e.g. a left back arrow -> nudge X right; a top-left "Reels"
            // title overlapping us -> place tightly below it, strictly capped at <= safeTop + 44dp).
            if (actionBar != null && actionBar.getVisibility() == View.VISIBLE && actionBar.getAlpha() > 0.05f) {
                float[] adjusted = adjustTopForActionBarLeaves(
                        actionBar,
                        host,
                        pagerLeftInWin + hostOffsetInPageX,
                        safeTop,
                        leftX,
                        topInWindow,
                        totalW,
                        totalH,
                        density
                );
                leftX = adjusted[0];
                topInWindow = adjusted[1];
            }

            float maxLeft = Math.max(minSide, host.getWidth() - totalW - minSide);
            leftX = Math.max(minSide, Math.min(maxLeft, leftX));
            float topY = Math.max(
                    Math.round(4f * density),
                    topInWindow - pagerTopInWin - hostOffsetInPageY
            );

            float moveX = leftX - proxy.getLeft();
            float moveY = topY - proxy.getTop();
            if (Math.abs(proxy.getTranslationX() - moveX) > 0.5f) proxy.setTranslationX(moveX);
            if (Math.abs(proxy.getTranslationY() - moveY) > 0.5f) proxy.setTranslationY(moveY);
            if (proxy.getAlpha() != effectiveAlpha) proxy.setAlpha(effectiveAlpha);
            boolean visible = effectiveAlpha > 0.02f;
            int wantedVis = visible ? View.VISIBLE : View.INVISIBLE;
            if (proxy.getVisibility() != wantedVis) {
                proxy.setVisibility(wantedVis);
                needsInvalidate = true;
            }
            proxy.setClickable(effectiveAlpha > 0.25f);
            if (needsInvalidate) {
                proxy.invalidate();
            }
        }

        private List<View> collectAuthorAndFollowViews(
                @NonNull View author,
                @NonNull ViewGroup host,
                int ufiId,
                int mediaId,
                float density
        ) {
            List<View> result = new ArrayList<>(4);
            result.add(author);

            if (!placeIn(author, host, tmpLocC)) return result;
            int authorLeft = tmpLocC[0];
            int authorTop = tmpLocC[1];
            int authorRight = authorLeft + author.getWidth();
            int authorBottom = authorTop + author.getHeight();
            int maxRowH = Math.min(
                    Math.max(author.getHeight() + Math.round(20f * density), Math.round(64f * density)),
                    Math.max(Math.round(48f * density), Math.round(author.getHeight() * 1.6f))
            );
            int maxGapX = Math.round(96f * density);
            int maxSibW = Math.round(host.getWidth() * 0.65f);
            boolean rtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int infoId = InstagramSavedTabFilter.resolveId(host.getContext(), "clips_media_info_component");
            int scrubberId = InstagramSavedTabFilter.resolveId(host.getContext(), "scrubber");

            // Walk up to 2 ancestor levels (author.getParent() and its parent if tightly wrapping)
            // to pick up Follow / Subscribe buttons sitting right beside clips_author_info_component.
            View anchor = author;
            for (int level = 0; level < 2; level++) {
                ViewParent vp = anchor.getParent();
                if (!(vp instanceof ViewGroup) || vp == host) break;
                ViewGroup container = (ViewGroup) vp;
                if (ufiId != 0 && container.getId() == ufiId) break;
                if (mediaId != 0 && container.getId() == mediaId) break;
                if (infoId != 0 && container.getId() == infoId) break;

                boolean foundSiblingOnRow = false;
                for (int i = 0; i < container.getChildCount(); i++) {
                    View sib = container.getChildAt(i);
                    if (sib == anchor || sib == author) continue;
                    if (REELS_TOP_HANDLE_TAG.equals(sib.getTag())) continue;
                    if (ufiId != 0 && (sib.getId() == ufiId || sib.findViewById(ufiId) != null)) continue;
                    if (mediaId != 0 && (sib.getId() == mediaId || sib.findViewById(mediaId) != null)) continue;
                    if (infoId != 0 && (sib.getId() == infoId || sib.findViewById(infoId) != null)) continue;
                    if (scrubberId != 0 && (sib.getId() == scrubberId || sib.findViewById(scrubberId) != null)) continue;
                    // Never grab HushGram's ReelButtonRow stand-in buttons or video layouts.
                    String sibCls = sib.getClass().getName();
                    if (sibCls.contains("ReelButtonRow") || sibCls.contains("SimpleVideoLayout")) continue;

                    // Accept visible siblings OR siblings we already hid on an earlier frame!
                    if (sib.getVisibility() != View.VISIBLE && !hiddenOriginals.containsKey(sib)) {
                        continue;
                    }
                    int sw = sib.getWidth();
                    int sh = sib.getHeight();
                    if (sw <= 0 || sh <= 0 || sh > maxRowH || sw > maxSibW) continue;

                    if (!placeIn(sib, host, tmpLocC)) continue;
                    int sx = tmpLocC[0];
                    int sy = tmpLocC[1];
                    int sRight = sx + sw;
                    int sBottom = sy + sh;

                    // Must vertically overlap the author row and sit beside author
                    // (within a reasonable horizontal gap so we never grab right-edge UFI icons).
                    boolean verticalOverlap = sy < authorBottom && sBottom > authorTop;
                    boolean besideAuthor = rtl
                            ? (sRight <= authorLeft + Math.round(6f * density)
                                && sRight >= authorLeft - maxGapX)
                            : (sx >= authorRight - Math.round(6f * density)
                                && sx <= authorRight + maxGapX);
                    if (verticalOverlap && besideAuthor && !containsViewOrAncestor(result, sib)) {
                        result.add(sib);
                        if (rtl) {
                            authorLeft = Math.min(authorLeft, sx);
                        } else {
                            authorRight = Math.max(authorRight, sRight);
                        }
                        foundSiblingOnRow = true;
                    }
                }
                if (foundSiblingOnRow) {
                    break;
                }
                // Only ascend to level 2 if container itself is compact vertically (a tight row wrapper).
                if (container.getHeight() > maxRowH) {
                    break;
                }
                anchor = container;
            }
            return result;
        }

        private boolean containsViewOrAncestor(@NonNull List<View> list, @NonNull View candidate) {
            for (View existing : list) {
                if (existing == candidate) return true;
                ViewParent p = candidate.getParent();
                while (p instanceof View) {
                    if (p == existing) return true;
                    p = p.getParent();
                }
            }
            return false;
        }

        private float[] adjustTopForActionBarLeaves(
                @NonNull View actionBar,
                @NonNull ViewGroup host,
                int hostLeftInWin,
                int safeTop,
                float initialLeftX,
                float initialTopInWin,
                int headerW,
                int headerH,
                float density
        ) {
            float leftX = initialLeftX;
            float topInWin = initialTopInWin;
            float maxTopInWin = safeTop + Math.round(44f * density);
            float topBandLimit = safeTop + Math.round(58f * density);
            float maxLeafW = host.getWidth() * 0.65f;
            float maxLeafH = Math.round(56f * density);
            float backArrowMaxRight = Math.round(62f * density);

            List<View> leaves = new ArrayList<>();
            collectVisibleActionBarLeaves(actionBar, leaves, maxLeafW, maxLeafH, 0);

            int[] loc = new int[2];
            for (View leaf : leaves) {
                leaf.getLocationInWindow(loc);
                int lx = loc[0] - hostLeftInWin;
                int ly = loc[1];
                int lRight = lx + leaf.getWidth();
                int lBottom = ly + leaf.getHeight();
                if (ly > topBandLimit || lBottom <= safeTop) continue;

                // Small left-edge button (e.g. Back arrow): stay ALL THE WAY AT THE TOP and sit right beside it!
                if (lRight <= backArrowMaxRight && leaf.getWidth() <= Math.round(56f * density)) {
                    leftX = Math.max(leftX, lRight + Math.round(6f * density));
                }
            }

            // Re-check if any visible top-left title text ("Reels" / "Friends") still overlaps our box.
            for (View leaf : leaves) {
                leaf.getLocationInWindow(loc);
                int lx = loc[0] - hostLeftInWin;
                int ly = loc[1];
                int lRight = lx + leaf.getWidth();
                int lBottom = ly + leaf.getHeight();
                if (ly > topBandLimit || lBottom <= safeTop) continue;
                if (lRight <= backArrowMaxRight && leaf.getWidth() <= Math.round(56f * density)) continue;

                boolean horizOverlap = lx < leftX + headerW && lRight > leftX;
                boolean vertOverlap = ly < topInWin + headerH && lBottom > topInWin;
                if (horizOverlap && vertOverlap) {
                    float candidateTop = lBottom + Math.round(4f * density);
                    topInWin = Math.min(maxTopInWin, Math.max(topInWin, candidateTop));
                }
            }

            return new float[]{leftX, topInWin};
        }

        private void collectVisibleActionBarLeaves(
                @NonNull View v,
                @NonNull List<View> out,
                float maxLeafW,
                float maxLeafH,
                int depth
        ) {
            if (depth > 7 || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.1f) return;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                int count = vg.getChildCount();
                if (count > 0) {
                    for (int i = 0; i < count; i++) {
                        collectVisibleActionBarLeaves(vg.getChildAt(i), out, maxLeafW, maxLeafH, depth + 1);
                    }
                    return;
                }
            }
            int w = v.getWidth();
            int h = v.getHeight();
            if (w > 0 && h > 0 && w <= maxLeafW && h <= maxLeafH) {
                out.add(v);
            }
        }

        private float computeEffectiveAlpha(@NonNull View view, @NonNull View stopAt) {
            float alpha = 1f;
            View cur = view;
            int guard = 0;
            while (cur != null && cur != stopAt && guard++ < 20) {
                if (cur != view && cur.getVisibility() != View.VISIBLE) {
                    return 0f;
                }
                alpha *= cur.getAlpha();
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return Math.max(0f, Math.min(1f, alpha));
        }

        void restoreAll() {
            for (View orig : new ArrayList<>(hiddenOriginals.keySet())) {
                if (orig != null && orig.getVisibility() == View.INVISIBLE) {
                    orig.setVisibility(View.VISIBLE);
                }
            }
            hiddenOriginals.clear();
            for (ReelsTopHeaderProxyView proxy : new ArrayList<>(pageProxies.values())) {
                if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                    ((ViewGroup) proxy.getParent()).removeView(proxy);
                }
            }
            pageProxies.clear();
            cachedPagers.clear();
        }

        void cleanup() {
            Activity act = activityRef.get();
            if (act != null && act.getWindow() != null) {
                View decor = act.getWindow().getDecorView();
                if (decor != null) {
                    try {
                        if (decor.getViewTreeObserver().isAlive()) {
                            decor.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            restoreAll();
        }
    }

    /**
     * Multi-view stand-in proxy that renders Instagram's native {@code clips_author_info_component}
     * TOGETHER with its same-row Follow / Subscribe button all the way at the top of each Reel,
     * and forwards every touch (avatar tap, @handle tap, Follow button tap) directly to the exact
     * native view hit without toggling visibility or blocking vertical Reel swipes.
     */
    private static final class ReelsTopHeaderProxyView extends View {
        private final List<WeakReference<View>> targetRefs = new ArrayList<>();
        private int[] offsetXs = new int[0];
        private int[] offsetYs = new int[0];
        private int activeTouchTargetIndex = -1;
        private int lastPageTop = Integer.MIN_VALUE;
        @Nullable
        private CharSequence lastContentDesc;

        ReelsTopHeaderProxyView(@NonNull Context context) {
            super(context);
        }

        boolean bindTargets(
                @NonNull List<View> views,
                @NonNull int[] newOffsetXs,
                @NonNull int[] newOffsetYs,
                int pageTop
        ) {
            CharSequence newDesc = views.isEmpty() ? null : views.get(0).getContentDescription();
            boolean descChanged = (newDesc == null ? lastContentDesc != null : !newDesc.equals(lastContentDesc));
            boolean pageMoved = pageTop != lastPageTop;
            boolean changed = descChanged || pageMoved
                    || views.size() != targetRefs.size()
                    || offsetXs.length != newOffsetXs.length
                    || offsetYs.length != newOffsetYs.length;
            if (!changed) {
                for (int i = 0; i < views.size(); i++) {
                    if (targetRefs.get(i).get() != views.get(i)
                            || offsetXs[i] != newOffsetXs[i]
                            || offsetYs[i] != newOffsetYs[i]) {
                        changed = true;
                        break;
                    }
                }
            }
            if (!changed) return false;

            targetRefs.clear();
            for (View v : views) {
                targetRefs.add(new WeakReference<>(v));
            }
            offsetXs = newOffsetXs;
            offsetYs = newOffsetYs;
            activeTouchTargetIndex = -1;
            lastPageTop = pageTop;
            lastContentDesc = newDesc;
            setContentDescription(newDesc);
            return true;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int n = Math.min(targetRefs.size(), Math.min(offsetXs.length, offsetYs.length));
            for (int i = 0; i < n; i++) {
                View target = targetRefs.get(i).get();
                if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) continue;
                int save = canvas.save();
                try {
                    canvas.translate(offsetXs[i], offsetYs[i]);
                    target.draw(canvas);
                } catch (Throwable ignored) {
                } finally {
                    canvas.restoreToCount(save);
                }
            }
        }

        private int hitTestTargetIndex(float x, float y) {
            int n = Math.min(targetRefs.size(), Math.min(offsetXs.length, offsetYs.length));
            // Check in reverse so later/overlapping controls (e.g. Follow pill) win ties.
            for (int i = n - 1; i >= 0; i--) {
                View target = targetRefs.get(i).get();
                if (target == null || !target.isAttachedToWindow()) continue;
                float l = offsetXs[i];
                float t = offsetYs[i];
                if (x >= l && x <= l + target.getWidth() && y >= t && y <= t + target.getHeight()) {
                    return i;
                }
            }
            return -1;
        }

        private static void releaseAncestorInterceptBlock(@NonNull View from, @Nullable ViewParent stop) {
            ViewParent p = from.getParent();
            int guard = 0;
            while (p != null && p != stop && guard++ < 20) {
                p.requestDisallowInterceptTouchEvent(false);
                p = p.getParent();
            }
        }

        @Override
        public boolean performClick() {
            super.performClick();
            if (!targetRefs.isEmpty()) {
                View primary = targetRefs.get(0).get();
                if (primary != null && primary.isAttachedToWindow()) {
                    return primary.performClick();
                }
            }
            return false;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (getAlpha() <= 0.25f || getVisibility() != VISIBLE) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeTouchTargetIndex = hitTestTargetIndex(event.getX(), event.getY());
            }
            int idx = activeTouchTargetIndex;
            if (idx < 0 || idx >= targetRefs.size() || idx >= offsetXs.length || idx >= offsetYs.length) {
                return false;
            }
            View target = targetRefs.get(idx).get();
            if (target == null || !target.isAttachedToWindow()) {
                activeTouchTargetIndex = -1;
                return false;
            }

            if (action == MotionEvent.ACTION_DOWN) {
                releaseAncestorInterceptBlock(target, getParent());
            }

            MotionEvent copy = MotionEvent.obtain(event);
            copy.offsetLocation(-offsetXs[idx], -offsetYs[idx]);
            try {
                boolean handled = target.dispatchTouchEvent(copy);
                invalidate();
                if (action == MotionEvent.ACTION_UP) {
                    postDelayed(this::invalidate, 120L);
                    postDelayed(this::invalidate, 350L);
                }
                return handled;
            } catch (Throwable ignored) {
                return false;
            } finally {
                copy.recycle();
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activeTouchTargetIndex = -1;
                }
            }
        }
    }
}
