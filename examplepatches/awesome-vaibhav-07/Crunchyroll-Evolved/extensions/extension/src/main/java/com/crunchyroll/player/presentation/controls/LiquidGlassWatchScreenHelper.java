package com.crunchyroll.player.presentation.controls;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Liquid Glass styling for the portrait Video Player details screen (WatchScreenActivity):
 * - Luminous dark glass cards with subtle warm-orange top/bottom edge glow for:
 *   1) Episode header & actions card (E1 - Asta and Yuno, rating, like/dislike, download, overflow)
 *   2) Content Advisory card
 *   3) Next Episode card (rounded thumbnail, cleared inner black box)
 * - Centered glowing "All Episodes >" pill button with Crunchyroll orange accent text.
 * - Clean synopsis text & series title in Crunchyroll orange directly on deep black background.
 * Activates ONLY when LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx) is true.
 */
public class LiquidGlassWatchScreenHelper {
    private static final String TAG = "LiquidGlassWatch";
    private static final int TAG_STYLED = 0x7f0b7761;
    private static final int TAG_WIRED = 0x7f0b7762;
    private static final int TAG_HEADER_CLEAR = 0x7f0b7763;
    private static final int TAG_NEXT_EP_LANG_LABEL = 0x7f0b7764;
    private static final int TAG_NEXT_EP_LANG_KEY = 0x7f0b7765;
    private static final int TAG_NEXT_EP_LANG_POS = 0x7f0b7766;
    private static final int TAG_NEXT_EP_LAYOUT_WIRED = 0x7f0b7767;
    private static final String TAG_LANG_VIEW_MARKER = "LG_NEXT_EP_LANG_LABEL";
    private static final int BRAND_ORANGE = LiquidGlassNavBarHelper.BRAND_ORANGE;

    private static final Pattern DURATION_ONLY_PATTERN = Pattern.compile(
            "^(\\d{1,3}\\s*[mhMH](\\s*\\d{1,2}\\s*[msMS])?|\\d{1,2}:\\d{2}(:\\d{2})?)$");

    public static void attachToWatchScreenActivity(final Activity activity) {
        if (activity == null) return;
        if (!LiquidGlassFeatures.isWatchEpisodeCard()
                && !LiquidGlassFeatures.isWatchContentAdvisoryCard()
                && !LiquidGlassFeatures.isWatchNextEpisodeDubSub()
                && !LiquidGlassFeatures.isWatchAllEpisodesPill()) return;
        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;

        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            final ViewGroup contentGroup = (ViewGroup) content;

            if (activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(0xFF030305));
            }

            contentGroup.post(new Runnable() {
                @Override
                public void run() {
                    if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
                    applyWatchScreenTheme(activity, contentGroup);
                    wireWatchScreenObservers(activity, contentGroup);
                }
            });
        } catch (Throwable t) {
            android.util.Log.w(TAG, "attachToWatchScreenActivity failed", t);
        }
    }

    private static void wireWatchScreenObservers(final Activity activity, final ViewGroup root) {
        if (Integer.valueOf(1).equals(root.getTag(TAG_WIRED))) return;
        root.setTag(TAG_WIRED, 1);

        final int[] passCount = new int[] { 0 };
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return;
                // Re-apply cleanly as metadata binds or episodes switch (cap avoids runaway work)
                if (passCount[0] < 80) {
                    passCount[0]++;
                    applyWatchScreenTheme(activity, root);
                }
            }
        });
        // Also re-check on scroll so newly bound Content Advisory / Next Episode views always style
        root.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return;
                applyWatchScreenTheme(activity, root);
            }
        });
    }

    private static void applyWatchScreenTheme(Activity activity, ViewGroup root) {
        try {
            View watchLayout = findViewByClassToken(root, "WatchScreenLayout");
            if (watchLayout instanceof ViewGroup) {
                watchLayout.setBackgroundColor(0xFF030305);
            }

            // 1. Style WatchScreenSummaryLayout (Series title, Episode header card, Synopsis)
            if (LiquidGlassFeatures.isWatchEpisodeCard()) {
                View summaryObj = findViewByClassToken(root, "WatchScreenSummaryLayout");
                if (summaryObj instanceof ViewGroup) {
                    styleSummaryLayout(activity, (ViewGroup) summaryObj);
                }
            }

            // 2. Style Content Advisory card (BaseContentRatingLayout or section containing "Content Advisory")
            if (LiquidGlassFeatures.isWatchContentAdvisoryCard()) {
                styleContentAdvisoryCards(activity, root);
            }

            // 3. Style WatchScreenAssetsLayout (Next Episode RecyclerView + AllAssetsButton)
            if (LiquidGlassFeatures.isWatchAllEpisodesPill() || LiquidGlassFeatures.isWatchNextEpisodeDubSub()) {
                View assetsObj = findViewByClassToken(root, "WatchScreenAssetsLayout");
                if (assetsObj instanceof ViewGroup) {
                    styleAssetsLayout(activity, (ViewGroup) assetsObj);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void styleSummaryLayout(Context ctx, ViewGroup summary) {
        summary.setBackgroundColor(Color.TRANSPARENT);
        // Remove redundant outer horizontal padding so card margins align flush with Next Episode card below
        int pTop = Math.min(summary.getPaddingTop(), LiquidGlassNavBarHelper.dp(ctx, 8f));
        int pBot = Math.min(summary.getPaddingBottom(), LiquidGlassNavBarHelper.dp(ctx, 4f));
        summary.setPadding(0, pTop, 0, pBot);

        // Locate the inner LinearLayout inflated by WatchScreenSummaryLayout
        ViewGroup inner = summary;
        if (summary.getChildCount() > 0 && summary.getChildAt(0) instanceof ViewGroup) {
            inner = (ViewGroup) summary.getChildAt(0);
        }
        inner.setBackgroundColor(Color.TRANSPARENT);
        inner.setPadding(0, LiquidGlassNavBarHelper.dp(ctx, 4f), 0, LiquidGlassNavBarHelper.dp(ctx, 4f));

        int hTextPad = LiquidGlassNavBarHelper.dp(ctx, 14f);

        // Clear opaque black background on inner sections and tighten vertical spacing
        for (int i = 0; i < inner.getChildCount(); i++) {
            View child = inner.getChildAt(i);
            String cls = child.getClass().getName();
            if (cls.contains("CollapsibleTextView")) {
                child.setBackgroundColor(Color.TRANSPARENT);
                child.setPadding(hTextPad, LiquidGlassNavBarHelper.dp(ctx, 4f), hTextPad, LiquidGlassNavBarHelper.dp(ctx, 2f));
                setMarginsIfChanged(child, 0, 0, LiquidGlassNavBarHelper.dp(ctx, 4f), LiquidGlassNavBarHelper.dp(ctx, 4f));
                if (child instanceof TextView) {
                    ((TextView) child).setTextColor(0xFFE6E9EF);
                } else if (child instanceof ViewGroup) {
                    tintTextsInGroup((ViewGroup) child, 0xFFE6E9EF);
                }
                continue;
            }
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                tv.setPadding(hTextPad, 0, hTextPad, 0);
                setMarginsIfChanged(tv, 0, 0, LiquidGlassNavBarHelper.dp(ctx, 2f), LiquidGlassNavBarHelper.dp(ctx, 4f));
                CharSequence txt = tv.getText();
                if (txt != null && txt.length() > 0) {
                    float sp = tv.getTextSize() / Math.max(0.5f, ctx.getResources().getDisplayMetrics().scaledDensity);
                    if (sp <= 15.5f && i == 0) {
                        tv.setTextColor(BRAND_ORANGE);
                    }
                }
            }
        }

        // Style the episode header + ratings/actions group flush at 12dp margins (matching Next Episode card)
        View headerCard = null;
        for (int i = 0; i < inner.getChildCount(); i++) {
            View child = inner.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            String cls = child.getClass().getName();
            if (cls.contains("ConstraintLayout") && child instanceof ViewGroup) {
                headerCard = child;
                break;
            }
        }
        if (headerCard != null) {
            applyGlowCard(ctx, headerCard, 18f, 12f, 4f, 14f, 10f);
            clearInnerDarkBackgrounds(headerCard, true);
        }
    }

    private static void setMarginsIfChanged(View v, int l, int r, int t, int b) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            if (lp.leftMargin != l || lp.rightMargin != r || lp.topMargin != t || lp.bottomMargin != b) {
                lp.leftMargin = l;
                lp.rightMargin = r;
                lp.topMargin = t;
                lp.bottomMargin = b;
                v.setLayoutParams(lp);
            }
        }
    }

    private static void styleContentAdvisoryCards(Context ctx, ViewGroup root) {
        TextView advTitle = findAdvisoryTitleTextView(root);
        if (advTitle == null) return;

        // Climb from the "Content Advisory" TextView to the compact card ViewGroup holding both title & details
        ViewGroup best = null;
        View cur = advTitle;
        while (cur.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) cur.getParent();
            String cls = parent.getClass().getName();
            if (cls.contains("WatchScreenSummaryLayout")
                    || cls.contains("WatchScreenAssetsLayout")
                    || cls.contains("WatchScreenLayout")
                    || cls.contains("NestedScrollView")
                    || cls.contains("ScrollView")
                    || cls.contains("RecyclerView")
                    || cls.contains("PlayerViewLayout")) {
                break;
            }
            if (parent.getId() == android.R.id.content) break;

            int textCount = countVisibleTextViews(parent);
            if (textCount >= 2 && textCount <= 6) {
                best = parent;
                // Stop at the first compact wrapper that already holds title + rating/description
                String parentText = collectTextLower(parent);
                if (parentText.contains("content advisory") && parentText.length() > "content advisory".length() + 4) {
                    break;
                }
            }
            cur = parent;
        }

        if (best != null) {
            applyGlowCard(ctx, best, 18f, 12f, 6f, 14f, 10f);
            clearInnerDarkBackgrounds(best, true);
            advTitle.setTextColor(0xFFFFFFFF);
            // If parent had extra horizontal padding, zero it so advisory card aligns flush at 12dp
            if (best.getParent() instanceof ViewGroup) {
                ViewGroup bp = (ViewGroup) best.getParent();
                if (!bp.getClass().getName().contains("WatchScreenLayout")
                        && bp.getPaddingLeft() > LiquidGlassNavBarHelper.dp(ctx, 4f)) {
                    bp.setPadding(0, bp.getPaddingTop(), 0, bp.getPaddingBottom());
                }
            }
        }
    }

    private static TextView findAdvisoryTitleTextView(View root) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        String cls = root.getClass().getName();
        if (cls.contains("PlayerViewLayout") || cls.contains("InternalPlayerViewLayout")
                || cls.contains("PlayerWarningOverlay") || cls.contains("PlayerMaturityLabel")) {
            return null;
        }
        if (root instanceof TextView) {
            CharSequence cs = ((TextView) root).getText();
            if (cs != null) {
                String t = cs.toString().trim().toLowerCase();
                if (t.equals("content advisory") || t.startsWith("content advisory")) {
                    return (TextView) root;
                }
            }
            return null;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findAdvisoryTitleTextView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int countVisibleTextViews(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return 0;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return (cs != null && cs.toString().trim().length() > 0) ? 1 : 0;
        }
        int total = 0;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                total += countVisibleTextViews(vg.getChildAt(i));
            }
        }
        return total;
    }

    private static String collectTextLower(View v) {
        StringBuilder sb = new StringBuilder();
        collectTextLowerRec(v, sb);
        return sb.toString();
    }

    private static void collectTextLowerRec(View v, StringBuilder sb) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) sb.append(cs.toString().toLowerCase()).append(' ');
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextLowerRec(vg.getChildAt(i), sb);
            }
        }
    }

    private static void styleAssetsLayout(final Context ctx, ViewGroup assets) {
        if (LiquidGlassFeatures.isWatchAllEpisodesPill()) {
            assets.setBackgroundColor(Color.TRANSPARENT);
            clearInnerDarkBackgrounds(assets, true);

            // Style "All Episodes >" pill button (AllAssetsButton)
            View allBtn = findViewByClassToken(assets, "AllAssetsButton");
            if (allBtn instanceof TextView) {
                TextView tv = (TextView) allBtn;
                tv.setTextColor(BRAND_ORANGE);
                tv.setSingleLine(true);
                tv.setGravity(Gravity.CENTER);
                tv.setMinHeight(0);
                tv.setMinimumHeight(0);
                tv.setPadding(
                        LiquidGlassNavBarHelper.dp(ctx, 22f),
                        LiquidGlassNavBarHelper.dp(ctx, 10f),
                        LiquidGlassNavBarHelper.dp(ctx, 18f),
                        LiquidGlassNavBarHelper.dp(ctx, 10f)
                );
                applyGlowPill(ctx, tv, 24f);

                ViewGroup.LayoutParams raw = tv.getLayoutParams();
                if (raw instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                    boolean changed = false;
                    if (lp.width != ViewGroup.LayoutParams.WRAP_CONTENT) {
                        lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                        changed = true;
                    }
                    if (lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        changed = true;
                    }
                    int vM = LiquidGlassNavBarHelper.dp(ctx, 14f);
                    if (lp.topMargin != vM || lp.bottomMargin != vM) {
                        lp.topMargin = vM;
                        lp.bottomMargin = vM;
                        changed = true;
                    }
                    if (lp instanceof LinearLayout.LayoutParams) {
                        LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
                        if (llp.gravity != Gravity.CENTER_HORIZONTAL) {
                            llp.gravity = Gravity.CENTER_HORIZONTAL;
                            changed = true;
                        }
                    } else if (lp instanceof FrameLayout.LayoutParams) {
                        FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                        if (flp.gravity != Gravity.CENTER_HORIZONTAL) {
                            flp.gravity = Gravity.CENTER_HORIZONTAL;
                            changed = true;
                        }
                    } else if (lp instanceof RelativeLayout.LayoutParams) {
                        ((RelativeLayout.LayoutParams) lp).addRule(RelativeLayout.CENTER_HORIZONTAL);
                        changed = true;
                    }
                    if (changed) {
                        tv.setLayoutParams(lp);
                    }
                }
            }
        }

        // Style Next Episode RecyclerView items
        View rvObj = findViewByClassToken(assets, "RecyclerView");
        if (rvObj instanceof ViewGroup) {
            final ViewGroup rv = (ViewGroup) rvObj;
            rv.setBackgroundColor(Color.TRANSPARENT);
            rv.setClipToPadding(false);

            if (!Integer.valueOf(1).equals(rv.getTag(TAG_WIRED))) {
                rv.setTag(TAG_WIRED, 1);
                rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override
                    public void onChildViewAdded(View parent, View child) {
                        if (LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) {
                            styleNextEpisodeItem(ctx, rv, child);
                        }
                    }

                    @Override
                    public void onChildViewRemoved(View parent, View child) {}
                });
                rv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return true;
                        reconcileNextEpisodeItems(ctx, rv);
                        return true;
                    }
                });
            }

            reconcileNextEpisodeItems(ctx, rv);
        }
    }

    private static void reconcileNextEpisodeItems(Context ctx, ViewGroup rv) {
        for (int i = 0; i < rv.getChildCount(); i++) {
            View child = rv.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (!Integer.valueOf(1).equals(child.getTag(TAG_STYLED))
                    && !Integer.valueOf(1).equals(child.getTag(TAG_HEADER_CLEAR))) {
                styleNextEpisodeItem(ctx, rv, child);
            } else if (hasLargeThumbnail(ctx, child)) {
                updateNextEpisodeLangLabel(ctx, rv, child);
            } else {
                hideNextEpisodeLangLabel(child);
            }
        }
    }

    private static void styleNextEpisodeItem(Context ctx, ViewGroup rv, View item) {
        if (item == null || item.getVisibility() != View.VISIBLE) return;

        // Only wrap REAL episode cards (items containing a thumbnail image >= 48dp).
        // Section headers like "Next Episode" must stay clean text directly on the dark background!
        if (!hasLargeThumbnail(ctx, item)) {
            item.setTag(TAG_HEADER_CLEAR, 1);
            item.setTag(TAG_STYLED, null);
            hideNextEpisodeLangLabel(item);
            if (!LiquidGlassFeatures.isWatchAllEpisodesPill()) return;
            item.setBackgroundColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 21) {
                item.setClipToOutline(false);
            }
            clearInnerDarkBackgrounds(item, true);
            setMarginsIfChanged(item, 0, 0, 0, 0);
            item.setPadding(
                    LiquidGlassNavBarHelper.dp(ctx, 14f),
                    LiquidGlassNavBarHelper.dp(ctx, 10f),
                    LiquidGlassNavBarHelper.dp(ctx, 14f),
                    LiquidGlassNavBarHelper.dp(ctx, 4f)
            );
            item.setMinimumHeight(0);
            styleSectionHeaderTexts(ctx, item);
            return;
        }
        if (LiquidGlassFeatures.isWatchAllEpisodesPill()) {
            applyGlowCard(ctx, item, 18f, 12f, 6f, 10f, 10f);
            clearInnerDarkBackgrounds(item, true);
            roundThumbnailsAndTintProgress(ctx, item);
        } else {
            item.setTag(TAG_STYLED, 1);
        }
        updateNextEpisodeLangLabel(ctx, rv, item);
    }

    private static void styleSectionHeaderTexts(Context ctx, View v) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setBackgroundColor(Color.TRANSPARENT);
            tv.setTextColor(0xFFFFFFFF);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleSectionHeaderTexts(ctx, vg.getChildAt(i));
            }
        }
    }

    private static void applyGlowCard(Context ctx, View v, float radiusDp, float hMarginDp, float vMarginDp, float padHDp, float padVDp) {
        if (v == null) return;
        if (!Integer.valueOf(1).equals(v.getTag(TAG_STYLED)) || v.getBackground() == null) {
            v.setTag(TAG_STYLED, 1);
            float r = LiquidGlassNavBarHelper.dpf(ctx, radiusDp);
            Drawable bg = wrapRipple(new WarmGlassGlowDrawable(ctx, r, false), r);
            v.setBackground(bg);
            if (Build.VERSION.SDK_INT >= 21) {
                final float radius = r;
                v.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        if (view.getWidth() > 0 && view.getHeight() > 0) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                        }
                    }
                });
                v.setClipToOutline(true);
            }
        }

        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            int hm = LiquidGlassNavBarHelper.dp(ctx, hMarginDp);
            int vm = LiquidGlassNavBarHelper.dp(ctx, vMarginDp);
            if (lp.leftMargin != hm || lp.rightMargin != hm || lp.topMargin != vm || lp.bottomMargin != vm) {
                lp.leftMargin = hm;
                lp.rightMargin = hm;
                lp.topMargin = vm;
                lp.bottomMargin = vm;
                v.setLayoutParams(lp);
            }
        }

        int ph = LiquidGlassNavBarHelper.dp(ctx, padHDp);
        int pv = LiquidGlassNavBarHelper.dp(ctx, padVDp);
        if (v.getPaddingLeft() != ph || v.getPaddingTop() != pv || v.getPaddingRight() != ph || v.getPaddingBottom() != pv) {
            v.setPadding(ph, pv, ph, pv);
        }
    }

    private static void applyGlowPill(Context ctx, View v, float radiusDp) {
        if (v == null) return;
        if (Integer.valueOf(1).equals(v.getTag(TAG_STYLED)) && v.getBackground() != null) return;
        v.setTag(TAG_STYLED, 1);
        float r = LiquidGlassNavBarHelper.dpf(ctx, radiusDp);
        v.setBackground(wrapRipple(new WarmGlassGlowDrawable(ctx, r, true), r));
        if (Build.VERSION.SDK_INT >= 21) {
            final float radius = r;
            v.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                    }
                }
            });
            v.setClipToOutline(true);
        }
    }

    private static Drawable wrapRipple(Drawable content, float radiusPx) {
        if (Build.VERSION.SDK_INT >= 21) {
            android.graphics.drawable.GradientDrawable mask = new android.graphics.drawable.GradientDrawable();
            mask.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            mask.setCornerRadius(radiusPx);
            mask.setColor(0xFFFFFFFF);
            return new RippleDrawable(ColorStateList.valueOf(0x2AFFFFFF), content, mask);
        }
        return content;
    }

    /**
     * Dark translucent rounded glass card with subtle warm-orange top/bottom glow rim
     * matching the user's portrait video player reference design.
     */
    private static class WarmGlassGlowDrawable extends Drawable {
        private final float radius;
        private final float strokeW;
        private final float glowW;
        private final boolean isPill;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bottomGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF rimRect = new RectF();

        WarmGlassGlowDrawable(Context ctx, float radiusPx, boolean isPill) {
            this.radius = radiusPx;
            this.isPill = isPill;
            this.strokeW = LiquidGlassNavBarHelper.dpf(ctx, 0.95f);
            this.glowW = LiquidGlassNavBarHelper.dpf(ctx, isPill ? 2.4f : 3.2f);

            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(strokeW);

            topGlowPaint.setStyle(Paint.Style.STROKE);
            topGlowPaint.setStrokeWidth(glowW);

            bottomGlowPaint.setStyle(Paint.Style.STROKE);
            bottomGlowPaint.setStrokeWidth(glowW);
        }

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            float w = b.width();
            float h = b.height();
            if (w <= 0 || h <= 0) return;

            rect.set(b.left, b.top, b.right, b.bottom);
            float half = strokeW * 0.5f;
            rimRect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);

            fillPaint.setShader(new LinearGradient(
                    0f, b.top, 0f, b.bottom,
                    new int[] { isPill ? 0xD60C0E14 : 0xD40A0B0F, isPill ? 0xE207080C : 0xE006070A },
                    new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Refined luminous rim: subtle warm-orange top/bottom fading smoothly into hairline frosted white sides
            rimPaint.setShader(new LinearGradient(
                    0f, b.top, 0f, b.bottom,
                    new int[] { 0x9EF47521, 0x30FFFFFF, 0x24FFFFFF, 0x86F47521 },
                    new float[] { 0f, 0.22f, 0.78f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Delicate warm bloom along top edge
            topGlowPaint.setShader(new LinearGradient(
                    b.left, b.top, b.left, b.top + h * 0.30f,
                    new int[] { 0x3EFF6E24, 0x00FF6E24 },
                    new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Delicate warm bloom along bottom edge
            bottomGlowPaint.setShader(new LinearGradient(
                    b.left, b.bottom, b.left, b.bottom - h * 0.30f,
                    new int[] { 0x32FF6E24, 0x00FF6E24 },
                    new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        public void draw(Canvas canvas) {
            if (rect.width() <= 0 || rect.height() <= 0) return;
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            canvas.drawRoundRect(rimRect, Math.max(0f, radius - strokeW * 0.5f), Math.max(0f, radius - strokeW * 0.5f), topGlowPaint);
            canvas.drawRoundRect(rimRect, Math.max(0f, radius - strokeW * 0.5f), Math.max(0f, radius - strokeW * 0.5f), bottomGlowPaint);
            canvas.drawRoundRect(rimRect, Math.max(0f, radius - strokeW * 0.5f), Math.max(0f, radius - strokeW * 0.5f), rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            rimPaint.setAlpha(alpha);
            topGlowPaint.setAlpha(alpha);
            bottomGlowPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            rimPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void clearInnerDarkBackgrounds(View root, boolean skipRoot) {
        if (root == null) return;
        if (!skipRoot && !Integer.valueOf(1).equals(root.getTag(TAG_STYLED))) {
            if (!(root instanceof ImageView) && !(root instanceof ProgressBar) && !(root instanceof android.widget.Button)) {
                Drawable bg = root.getBackground();
                if (isDarkOpaque(bg)) {
                    root.setBackgroundColor(Color.TRANSPARENT);
                } else if (root instanceof ViewGroup && bg != null && !(root instanceof TextView)) {
                    if (bg instanceof RippleDrawable && ((RippleDrawable) bg).getNumberOfLayers() > 0
                            && isDarkOpaque(((RippleDrawable) bg).getDrawable(0))) {
                        root.setBackgroundColor(Color.TRANSPARENT);
                    } else if (bg instanceof LayerDrawable && ((LayerDrawable) bg).getNumberOfLayers() > 0
                            && isDarkOpaque(((LayerDrawable) bg).getDrawable(0))) {
                        root.setBackgroundColor(Color.TRANSPARENT);
                    }
                }
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearInnerDarkBackgrounds(vg.getChildAt(i), false);
            }
        }
    }

    private static boolean isDarkOpaque(Drawable d) {
        if (d instanceof ColorDrawable) {
            int col = ((ColorDrawable) d).getColor();
            int a = (col >>> 24) & 0xFF;
            int r = (col >>> 16) & 0xFF;
            int g = (col >>> 8) & 0xFF;
            int b = col & 0xFF;
            return a > 0 && r < 0x38 && g < 0x38 && b < 0x3C;
        }
        return false;
    }

    private static void roundThumbnailsAndTintProgress(final Context ctx, View root) {
        if (root instanceof ProgressBar) {
            ProgressBar pb = (ProgressBar) root;
            if (Build.VERSION.SDK_INT >= 21) {
                pb.setProgressTintList(ColorStateList.valueOf(BRAND_ORANGE));
                pb.setProgressBackgroundTintList(ColorStateList.valueOf(0x38FFFFFF));
            }
            return;
        }
        if (root instanceof ImageView) {
            ImageView iv = (ImageView) root;
            int w = Math.max(iv.getWidth(), iv.getLayoutParams() != null ? iv.getLayoutParams().width : 0);
            int h = Math.max(iv.getHeight(), iv.getLayoutParams() != null ? iv.getLayoutParams().height : 0);
            if (w >= LiquidGlassNavBarHelper.dp(ctx, 52f) || h >= LiquidGlassNavBarHelper.dp(ctx, 42f)) {
                if (Build.VERSION.SDK_INT >= 21) {
                    iv.setOutlineProvider(new ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, Outline outline) {
                            if (view.getWidth() > 0 && view.getHeight() > 0) {
                                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                        LiquidGlassNavBarHelper.dpf(ctx, 12f));
                            }
                        }
                    });
                    iv.setClipToOutline(true);
                }
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                roundThumbnailsAndTintProgress(ctx, vg.getChildAt(i));
            }
        }
    }

    private static void tintTextsInGroup(ViewGroup vg, int color) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                ((TextView) c).setTextColor(color);
            } else if (c instanceof ViewGroup) {
                tintTextsInGroup((ViewGroup) c, color);
            }
        }
    }

    private static boolean hasLargeThumbnail(Context ctx, View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof ImageView) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            int w = Math.max(v.getWidth(), lp != null && lp.width > 0 ? lp.width : 0);
            int h = Math.max(v.getHeight(), lp != null && lp.height > 0 ? lp.height : 0);
            return w >= LiquidGlassNavBarHelper.dp(ctx, 48f) || h >= LiquidGlassNavBarHelper.dp(ctx, 40f);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasLargeThumbnail(ctx, vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean containsTextIgnoreCase(View v, String needle) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null && cs.toString().toLowerCase().contains(needle);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsTextIgnoreCase(vg.getChildAt(i), needle)) return true;
            }
        }
        return false;
    }

    private static View findViewByClassToken(View root, String token) {
        if (root == null) return null;
        if (root.getClass().getName().contains(token)) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findViewByClassToken(vg.getChildAt(i), token);
                if (found != null) return found;
            }
        }
        return null;
    }

    // =========================================================================
    // Next Episode Card Dub / Sub Availability Label ("◆ Dub | Sub")
    // Drawn via card.getOverlay() at exact coordinates directly below the
    // upcoming episode title — immune to R8-obfuscated ConstraintLayout rules.
    // Reuses LiquidGlassShowPageHelper dynamic metadata resolver (no hardcoding).
    // =========================================================================

    private static void updateNextEpisodeLangLabel(final Context ctx, final ViewGroup rv, final View card) {
        if (!LiquidGlassFeatures.isWatchNextEpisodeDubSub()) {
            hideNextEpisodeLangLabel(card);
            return;
        }
        if (ctx == null || rv == null || card == null) return;
        try {
            int pos = LiquidGlassShowPageHelper.resolveAdapterPosition(rv, card);
            if (pos < 0) {
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(-1));
                hideNextEpisodeLangLabel(card);
                return;
            }

            Object model = LiquidGlassShowPageHelper.resolveAdapterItem(rv, pos);
            if (model == null) {
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(-1));
                hideNextEpisodeLangLabel(card);
                return;
            }

            String clsName = model.getClass().getName();
            if (clsName.contains("HeaderAsset") || clsName.contains("SeasonHeader")
                    || clsName.contains("SeasonNavigator") || clsName.contains("AssetsToolsHeader")) {
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(pos));
                hideNextEpisodeLangLabel(card);
                return;
            }

            String episodeId = LiquidGlassShowPageHelper.extractEpisodeId(model);
            int flags = LiquidGlassShowPageHelper.resolveAvailabilityCached(model);
            String key = pos + "|" + (episodeId != null ? episodeId : "") + "|" + flags;

            if (flags <= LiquidGlassShowPageHelper.AVAIL_NEITHER) {
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(pos));
                card.setTag(TAG_NEXT_EP_LANG_KEY, key);
                hideNextEpisodeLangLabel(card);
                return;
            }

            String displayText = formatAvailabilityBody(flags);
            if (displayText == null) {
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(pos));
                card.setTag(TAG_NEXT_EP_LANG_KEY, key);
                hideNextEpisodeLangLabel(card);
                return;
            }

            TextView titleTv = findNextEpisodeTitleView(ctx, card);
            ImageView thumb = findLargestThumb(ctx, card);
            if (titleTv == null || card.getWidth() <= 0 || card.getHeight() <= 0
                    || titleTv.getWidth() <= 0 || titleTv.getHeight() <= 0) {
                // Not laid out yet — leave pending so next pre-draw/layout places it accurately
                card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(-1));
                card.setTag(TAG_NEXT_EP_LANG_KEY, null);
                wireCardLayoutListener(ctx, rv, card);
                return;
            }

            // Compute exact bounds directly below titleTv in card's own coordinate space
            int[] cardLoc = new int[2];
            int[] titleLoc = new int[2];
            card.getLocationInWindow(cardLoc);
            titleTv.getLocationInWindow(titleLoc);

            int titleLeftInCard = (titleLoc[0] - cardLoc[0]) + titleTv.getTotalPaddingLeft();
            int titleTopInCard = titleLoc[1] - cardLoc[1];
            int titleTextBottomInCard;
            if (titleTv.getLayout() != null && titleTv.getLineCount() > 0) {
                int lastLine = titleTv.getLineCount() - 1;
                titleTextBottomInCard = titleTopInCard
                        + titleTv.getTotalPaddingTop()
                        + titleTv.getLayout().getLineBottom(lastLine);
            } else {
                titleTextBottomInCard = titleTopInCard + titleTv.getHeight() - titleTv.getTotalPaddingBottom();
            }

            // Safety guard: only defer if title truly overlaps the thumbnail interior;
            // never hide when Crunchyroll uses a normal 4-8dp gap between thumbnail and title!
            int labelLeft = titleLeftInCard;
            if (thumb != null && thumb.getWidth() > 0) {
                int[] thumbLoc = new int[2];
                thumb.getLocationInWindow(thumbLoc);
                int thumbRightInCard = (thumbLoc[0] - cardLoc[0]) + thumb.getWidth();
                if (titleLeftInCard < thumbRightInCard - LiquidGlassNavBarHelper.dp(ctx, 16f)) {
                    // Title hasn't finished positioning right of thumbnail yet — defer to next layout pass
                    card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(-1));
                    card.setTag(TAG_NEXT_EP_LANG_KEY, null);
                    hideNextEpisodeLangLabel(card);
                    wireCardLayoutListener(ctx, rv, card);
                    return;
                }
                int minClearLeft = thumbRightInCard + LiquidGlassNavBarHelper.dp(ctx, 2f);
                if (labelLeft < minClearLeft && minClearLeft + LiquidGlassNavBarHelper.dp(ctx, 48f) < card.getWidth()) {
                    labelLeft = minClearLeft;
                }
            }

            // Remove any legacy child TextView left behind by older layouts
            if (card instanceof ViewGroup) {
                View legacy = card.findViewWithTag(TAG_LANG_VIEW_MARKER);
                if (legacy != null && legacy.getParent() instanceof ViewGroup) {
                    ((ViewGroup) legacy.getParent()).removeView(legacy);
                }
            }

            // Reuse existing overlay drawable if attached
            Object prevObj = card.getTag(TAG_NEXT_EP_LANG_LABEL);
            NextEpLangDrawable drawable = (prevObj instanceof NextEpLangDrawable)
                    ? (NextEpLangDrawable) prevObj
                    : null;
            if (drawable == null) {
                drawable = new NextEpLangDrawable(ctx, displayText, titleTv.getTypeface());
                card.setTag(TAG_NEXT_EP_LANG_LABEL, drawable);
                card.getOverlay().add(drawable);
            } else {
                drawable.update(displayText, titleTv.getTypeface());
            }

            // Position cleanly underneath the episode title, leaving open space before the Download button
            int labelH = drawable.getIntrinsicHeight();
            int gapBelowTitle = LiquidGlassNavBarHelper.dp(ctx, 10f);
            int labelTop = titleTextBottomInCard + gapBelowTitle;
            int maxTop = card.getHeight() - labelH - LiquidGlassNavBarHelper.dp(ctx, 8f);
            if (labelTop > maxTop) {
                labelTop = Math.max(titleTextBottomInCard + LiquidGlassNavBarHelper.dp(ctx, 2f), maxTop);
            }

            int rightLimit = findRightLimitBeforeDownload(ctx, card, cardLoc, labelLeft, labelTop);
            int availableW = Math.max(0, rightLimit - labelLeft);
            int intrinsicW = drawable.getIntrinsicWidth();
            // Never collapse label to tiny sliver due to an inner decorative view
            int labelW = (availableW >= intrinsicW || availableW >= LiquidGlassNavBarHelper.dp(ctx, 40f))
                    ? Math.min(intrinsicW, Math.max(availableW, 0))
                    : Math.min(intrinsicW, Math.max(0, card.getWidth() - labelLeft - LiquidGlassNavBarHelper.dp(ctx, 12f)));

            String posSig = key + "@" + labelLeft + "," + labelTop + "," + labelW + "," + labelH;
            Object prevKey = card.getTag(TAG_NEXT_EP_LANG_KEY);
            if (!posSig.equals(prevKey)) {
                drawable.setBounds(labelLeft, labelTop, labelLeft + labelW, labelTop + labelH);
                card.invalidate();
                card.setTag(TAG_NEXT_EP_LANG_KEY, posSig);
            }
            card.setTag(TAG_NEXT_EP_LANG_POS, Integer.valueOf(pos));
            wireCardLayoutListener(ctx, rv, card);
        } catch (Throwable ignored) {
            hideNextEpisodeLangLabel(card);
        }
    }

    private static void wireCardLayoutListener(final Context ctx, final ViewGroup rv, final View card) {
        if (Integer.valueOf(1).equals(card.getTag(TAG_NEXT_EP_LAYOUT_WIRED))) return;
        card.setTag(TAG_NEXT_EP_LAYOUT_WIRED, Integer.valueOf(1));
        card.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return;
                if (hasLargeThumbnail(ctx, v)) {
                    updateNextEpisodeLangLabel(ctx, rv, v);
                } else {
                    hideNextEpisodeLangLabel(v);
                }
            }
        });
    }

    private static int findRightLimitBeforeDownload(Context ctx, View card, int[] cardLoc, int labelLeft, int labelTop) {
        int fallback = card.getWidth() - LiquidGlassNavBarHelper.dp(ctx, 12f);
        if (!(card instanceof ViewGroup)) return fallback;
        int minDownloadLeft = fallback;
        minDownloadLeft = scanDownloadRightLimit(ctx, (ViewGroup) card, cardLoc, labelLeft, labelTop, minDownloadLeft);
        return minDownloadLeft;
    }

    private static int scanDownloadRightLimit(Context ctx, ViewGroup vg, int[] cardLoc, int labelLeft, int labelTop, int best) {
        int maxIconSize = LiquidGlassNavBarHelper.dp(ctx, 56f);
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            if (c instanceof ImageView && c.getWidth() > 0 && c.getWidth() <= maxIconSize && c.getHeight() <= maxIconSize) {
                int[] loc = new int[2];
                c.getLocationInWindow(loc);
                int left = loc[0] - cardLoc[0];
                int bottom = (loc[1] - cardLoc[1]) + c.getHeight();
                // Only treat icons positioned further right (download/overflow buttons) as right boundary
                if (left > labelLeft + LiquidGlassNavBarHelper.dp(ctx, 64f)
                        && bottom >= labelTop - LiquidGlassNavBarHelper.dp(ctx, 6f)) {
                    int candidate = left - LiquidGlassNavBarHelper.dp(ctx, 8f);
                    if (candidate < best) best = candidate;
                }
            } else if (c instanceof ViewGroup) {
                best = scanDownloadRightLimit(ctx, (ViewGroup) c, cardLoc, labelLeft, labelTop, best);
            }
        }
        return best;
    }

    private static void hideNextEpisodeLangLabel(View card) {
        if (card == null) return;
        card.setTag(TAG_NEXT_EP_LANG_KEY, null);
        Object existing = card.getTag(TAG_NEXT_EP_LANG_LABEL);
        if (existing instanceof NextEpLangDrawable) {
            try {
                card.getOverlay().remove((NextEpLangDrawable) existing);
            } catch (Throwable ignored) {}
            card.setTag(TAG_NEXT_EP_LANG_LABEL, null);
            card.invalidate();
        }
        if (card instanceof ViewGroup) {
            View tagged = card.findViewWithTag(TAG_LANG_VIEW_MARKER);
            if (tagged != null && tagged.getParent() instanceof ViewGroup) {
                ((ViewGroup) tagged.getParent()).removeView(tagged);
            }
        }
    }

    private static String formatAvailabilityBody(int flags) {
        boolean dub = (flags & LiquidGlassShowPageHelper.AVAIL_DUB) != 0;
        boolean sub = (flags & LiquidGlassShowPageHelper.AVAIL_SUB) != 0;
        if (dub && sub) {
            return "Dub | Sub";
        } else if (dub) {
            return "Dub";
        } else if (sub) {
            return "Sub";
        }
        return null;
    }

    /**
     * Crisp vector diamond + language availability label drawn directly onto
     * the Next Episode card's ViewOverlay beneath the episode title.
     */
    private static final class NextEpLangDrawable extends Drawable {
        private final float d;
        private final Paint diamondPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Path diamondPath = new Path();
        private final float diamondHalf;
        private final float gap;
        private String text = "";

        NextEpLangDrawable(Context ctx, String text, Typeface baseTypeface) {
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.diamondHalf = 2.6f * d;
            this.gap = 5.5f * d;

            diamondPaint.setStyle(Paint.Style.FILL);
            diamondPaint.setColor(0xE0FFFFFF);

            textPaint.setColor(0xEBFFFFFF);
            float px = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 12.5f, ctx.getResources().getDisplayMetrics());
            textPaint.setTextSize(px);
            textPaint.setLetterSpacing(0.01f);
            update(text, baseTypeface);
        }

        void update(String newText, Typeface baseTypeface) {
            this.text = newText != null ? newText : "";
            if (baseTypeface != null) {
                textPaint.setTypeface(Typeface.create(baseTypeface, Typeface.NORMAL));
            }
            invalidateSelf();
        }

        @Override
        public int getIntrinsicWidth() {
            float tw = textPaint.measureText(text);
            return Math.max(0, Math.round(diamondHalf * 2f + gap + tw + 1f));
        }

        @Override
        public int getIntrinsicHeight() {
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            return Math.max(1, Math.round(fm.descent - fm.ascent + 2f * d));
        }

        @Override
        public void draw(Canvas canvas) {
            if (text.isEmpty()) return;
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            canvas.save();
            canvas.clipRect(b);

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float cy = b.top + (b.height() * 0.5f);
            float baseline = cy - (fm.ascent + fm.descent) * 0.5f;

            // Crisp monochrome rotated diamond centered with text cap-height
            float dx = b.left + diamondHalf;
            float dy = cy + 0.1f * d;
            diamondPath.reset();
            diamondPath.moveTo(dx, dy - diamondHalf);
            diamondPath.lineTo(dx + diamondHalf, dy);
            diamondPath.lineTo(dx, dy + diamondHalf);
            diamondPath.lineTo(dx - diamondHalf, dy);
            diamondPath.close();
            canvas.drawPath(diamondPath, diamondPaint);

            float tx = b.left + diamondHalf * 2f + gap;
            canvas.drawText(text, tx, baseline, textPaint);

            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            diamondPaint.setAlpha(alpha);
            textPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            diamondPaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static TextView findNextEpisodeTitleView(Context ctx, View card) {
        List<TextView> candidates = new ArrayList<TextView>();
        collectCandidateTitleViews(card, candidates);
        if (candidates.isEmpty()) return null;

        ImageView thumb = findLargestThumb(ctx, card);
        int thumbRightX = 0;
        boolean hasThumbPos = false;
        if (thumb != null && thumb.getWidth() > 0) {
            int[] loc = new int[2];
            thumb.getLocationInWindow(loc);
            thumbRightX = loc[0] + thumb.getWidth();
            hasThumbPos = true;
        }

        TextView best = null;
        float bestScore = -1f;
        float scaledDensity = Math.max(0.5f, ctx.getResources().getDisplayMetrics().scaledDensity);
        for (int i = 0; i < candidates.size(); i++) {
            TextView tv = candidates.get(i);
            CharSequence cs = tv.getText();
            if (cs == null) continue;
            String text = cs.toString().trim();
            if (text.isEmpty()) continue;

            // Skip duration pills ("24m", "23:45"), status badges ("Watched", "New"), or language tags
            if (DURATION_ONLY_PATTERN.matcher(text).matches()) continue;
            String lower = text.toLowerCase(Locale.US);
            if (lower.equals("watched") || lower.equals("new") || lower.equals("next episode")
                    || lower.equals("up next") || lower.equals("sub") || lower.equals("dub")
                    || lower.equals("sub | dub") || lower.equals("dub | sub")
                    || lower.equals("subtitled") || lower.equals("dubbed")
                    || lower.equals("sub | dubbed") || lower.equals("dubbed | sub")) {
                continue;
            }

            float sp = tv.getTextSize() / scaledDensity;
            if (sp <= 10.5f && text.length() <= 10) continue;

            float score = sp * 2f + Math.min(24f, text.length() * 0.4f);
            if (hasThumbPos && tv.getWidth() > 0) {
                int[] tLoc = new int[2];
                tv.getLocationInWindow(tLoc);
                if (tLoc[0] >= thumbRightX - LiquidGlassNavBarHelper.dp(ctx, 8f)) {
                    score += 100f;
                } else {
                    // Text sitting over the thumbnail (e.g. duration or badge) — strongly deprioritize
                    score -= 100f;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = tv;
            }
        }
        return best;
    }

    private static void collectCandidateTitleViews(View v, List<TextView> out) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (TAG_LANG_VIEW_MARKER.equals(v.getTag())) return;
        if (v instanceof TextView) {
            out.add((TextView) v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectCandidateTitleViews(vg.getChildAt(i), out);
            }
        }
    }

    private static ImageView findLargestThumb(Context ctx, View v) {
        ImageView[] best = new ImageView[1];
        int[] bestArea = new int[] { 0 };
        int minW = LiquidGlassNavBarHelper.dp(ctx, 48f);
        int minH = LiquidGlassNavBarHelper.dp(ctx, 40f);
        findLargestThumbRec(v, minW, minH, best, bestArea);
        return best[0];
    }

    private static void findLargestThumbRec(View v, int minW, int minH, ImageView[] best, int[] bestArea) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            ViewGroup.LayoutParams lp = iv.getLayoutParams();
            int w = Math.max(iv.getWidth(), lp != null && lp.width > 0 ? lp.width : 0);
            int h = Math.max(iv.getHeight(), lp != null && lp.height > 0 ? lp.height : 0);
            if (w >= minW || h >= minH) {
                int area = Math.max(1, w) * Math.max(1, h);
                if (area > bestArea[0]) {
                    bestArea[0] = area;
                    best[0] = iv;
                }
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                findLargestThumbRec(vg.getChildAt(i), minW, minH, best, bestArea);
            }
        }
    }
}
