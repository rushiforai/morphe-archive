package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsDocument;

/** Reusable Material 3 Expressive view builders for the skills screens. */
final class M3eSkillsUi {
    private final M3eSkillsRenderer self;

    M3eSkillsUi(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Reusable MD3EX UI Builders
    // -------------------------------------------------------------------------

    LinearLayout buildMeasuredContentColumn(final boolean capWidth) {
        LinearLayout col = new LinearLayout(self.activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                if (capWidth) {
                    int maxW = M3eComponents.dp(self.activity, M3eSkillsRenderer.MAX_CONTENT_WIDTH_DP)
                            + getPaddingLeft() + getPaddingRight();
                    int size = MeasureSpec.getSize(widthMeasureSpec);
                    int wMode = MeasureSpec.getMode(widthMeasureSpec);
                    if (size > maxW && wMode != MeasureSpec.UNSPECIFIED) {
                        widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                    }
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        col.setOrientation(LinearLayout.VERTICAL);
        return col;
    }

    LinearLayout buildSectionHeader(M3eIcons.Icon icon, String title, String badgeText) {
        LinearLayout row = M3eComponents.hRow(self.activity);
        if (icon != null) {
            ImageView iv = new ImageView(self.activity);
            iv.setImageDrawable(M3eIcons.get(self.activity, icon, 18f, self.scheme.primary));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                    0, 0, M3eComponents.dp(self.activity, 8), 0));
        }
        TextView tv = M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        tv.setTypeface(M3eTypography.typeface(800));
        row.addView(tv, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));
        if (!isBlank(badgeText)) {
            row.addView(M3eScreenKit.buildSmallPill(
                    self.activity, null, badgeText,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false));
        }
        return row;
    }

    View buildHtmlSectionCard(
            M3eIcons.Icon icon, String title, String html, int bgColor, int accentColor
    ) {
        LinearLayout card = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, bgColor, 24f,
                M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f));

        LinearLayout header = M3eComponents.hRow(self.activity);
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 18f, accentColor));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                0, 0, M3eComponents.dp(self.activity, 8), 0));
        TextView tv = M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_SMALL, accentColor);
        tv.setTypeface(M3eTypography.typeface(800));
        header.addView(tv, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        card.addView(buildSafeHtmlTextView(html, M3eTypography.Role.BODY_MEDIUM, self.scheme.primary, bgColor),
                M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        return card;
    }

    View buildDocumentList(List<SkillsDocument> docs) {
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        for (int i = 0; i < docs.size(); i++) {
            final SkillsDocument doc = docs.get(i);
            final String resolvedUrl = M3eSkillsText.resolveSkillsUrl(doc.fileUrl);
            final boolean hasUrl = M3eScreenKit.isSafeHttpUrl(resolvedUrl);

            LinearLayout row = M3eComponents.hRow(self.activity);
            int padH = M3eComponents.dp(self.activity, 14);
            int padV = M3eComponents.dp(self.activity, 12);
            row.setPadding(padH, padV, padH, padV);

            M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                    self.activity, M3eShapes.ShapeType.ARCH, self.scheme.secondaryContainer);
            badge.setIcon(M3eIcons.get(self.activity, M3eIcons.Icon.DOCUMENT, 17f, self.scheme.onSecondaryContainer), 0.50f);
            row.addView(badge, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 38), M3eComponents.dp(self.activity, 38),
                    0, 0, M3eComponents.dp(self.activity, 12), 0));

            LinearLayout col = M3eComponents.col(self.activity);
            String titleStr = !isBlank(doc.name) ? doc.name : M3eSkillsText.safeStr(doc.fileName);
            TextView tv = M3eTypography.text(
                    self.activity, titleStr, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            tv.setMaxLines(2);
            col.addView(tv, M3eComponents.matchWrap());
            if (!isBlank(doc.fileName) && !doc.fileName.equals(titleStr)) {
                TextView sub = M3eTypography.text(
                        self.activity, doc.fileName, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
                sub.setMaxLines(1);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(sub, M3eComponents.marginLp(
                        M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 2), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            if (hasUrl) {
                ImageView ext = new ImageView(self.activity);
                ext.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.EXTERNAL, 18f, self.scheme.primary));
                ext.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(ext, M3eComponents.marginLp(
                        M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                        M3eComponents.dp(self.activity, 8), 0, 0, 0));
            }
            list.addRow(row, hasUrl ? v -> self.textHelpers.openDocumentUrl(resolvedUrl) : null);
        }
        return list;
    }

    View buildThumbnailView(
            String rawUrl,
            int sizeDp,
            float radiusDp,
            M3eShapes.ShapeType fallbackShape,
            int fallbackBg,
            int fallbackFg,
            M3eIcons.Icon fallbackIcon
    ) {
        int px = M3eComponents.dp(self.activity, sizeDp);
        FrameLayout frame = new FrameLayout(self.activity);
        frame.setLayoutParams(new ViewGroup.LayoutParams(px, px));
        M3eShapes.clipToRoundedRect(frame, radiusDp);

        M3eShapes.ExpressiveShapeView fallback = new M3eShapes.ExpressiveShapeView(
                self.activity, fallbackShape, fallbackBg);
        fallback.setIcon(M3eIcons.get(self.activity, fallbackIcon, sizeDp * 0.36f, fallbackFg), 0.48f);
        frame.addView(fallback, new FrameLayout.LayoutParams(px, px));

        String url = M3eSkillsText.resolveSkillsUrl(rawUrl);
        if (M3eImageLoader.isSafeImageUrl(url)) {
            ImageView iv = new ImageView(self.activity);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            M3eImageLoader.getInstance(self.activity).loadInto(iv, url, px * 2, px * 2, Color.TRANSPARENT);
            frame.addView(iv, new FrameLayout.LayoutParams(px, px));
        }
        return frame;
    }

    FrameLayout buildTransparentIconButton(
            M3eIcons.Icon icon, String contentDesc, int tint, View.OnClickListener onClick
    ) {
        FrameLayout fl = new FrameLayout(self.activity);
        fl.setClickable(true);
        fl.setFocusable(true);
        if (!isBlank(contentDesc)) {
            fl.setContentDescription(contentDesc);
        }
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        M3eSkillsText.applyButtonAccessibility(fl);
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 21f, tint));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 21), M3eComponents.dp(self.activity, 21), Gravity.CENTER);
        fl.addView(iv, lp);
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    FrameLayout buildTonalIconButton(
            M3eIcons.Icon icon, String contentDesc, int bg, int tint, View.OnClickListener onClick
    ) {
        FrameLayout fl = new FrameLayout(self.activity);
        fl.setClickable(true);
        fl.setFocusable(true);
        if (!isBlank(contentDesc)) {
            fl.setContentDescription(contentDesc);
        }
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(tint, 34)),
                M3eShapes.pill(bg),
                M3eShapes.pill(Color.WHITE)
        ));
        M3eSkillsText.applyButtonAccessibility(fl);
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 20f, tint));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 20), M3eComponents.dp(self.activity, 20), Gravity.CENTER);
        fl.addView(iv, lp);
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    View buildStatusPill(String rawStatus) {
        int tone = self.textHelpers.classifyStatusTone(rawStatus);
        int bg;
        int fg;
        M3eIcons.Icon icon = null;
        if (tone > 0) {
            bg = self.textHelpers.positiveBg();
            fg = self.textHelpers.positiveFg();
            icon = M3eIcons.Icon.CHECK;
        } else if (tone < 0) {
            bg = self.scheme.errorContainer;
            fg = self.scheme.onErrorContainer;
            icon = M3eIcons.Icon.ERROR;
        } else {
            bg = self.scheme.secondaryContainer;
            fg = self.scheme.onSecondaryContainer;
        }
        return M3eScreenKit.buildSmallPill(self.activity, icon, M3eSkillsText.safeStr(rawStatus), bg, fg, false);
    }

    View buildWrappingPill(
            M3eIcons.Icon icon,
            String text,
            int fill,
            int fg,
            boolean tabular
    ) {
        LinearLayout p = M3eComponents.hRow(self.activity);
        p.setPadding(
                M3eComponents.dp(self.activity, 9), M3eComponents.dp(self.activity, 4),
                M3eComponents.dp(self.activity, 10), M3eComponents.dp(self.activity, 4)
        );
        p.setBackground(M3eShapes.roundedRect(self.activity, fill, 12f));
        if (icon != null) {
            ImageView iv = new ImageView(self.activity);
            iv.setImageDrawable(M3eIcons.get(self.activity, icon, 13f, fg));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            p.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 13), M3eComponents.dp(self.activity, 13),
                    0, 0, M3eComponents.dp(self.activity, 4), 0));
        }
        TextView tv = tabular
                ? M3eTypography.tabularText(self.activity, text, M3eTypography.Role.LABEL_SMALL, fg)
                : M3eTypography.text(self.activity, text, M3eTypography.Role.LABEL_SMALL, fg);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        p.addView(tv, M3eComponents.wrapWrap());
        return p;
    }

    TextView buildSafeHtmlTextView(String rawHtml, M3eTypography.Role role) {
        return buildSafeHtmlTextView(rawHtml, role, self.scheme.primary, self.scheme.surfaceContainer);
    }

    TextView buildSafeHtmlTextView(String rawHtml, M3eTypography.Role role, final int linkColor) {
        return buildSafeHtmlTextView(rawHtml, role, linkColor, self.scheme.surfaceContainer);
    }

    TextView buildSafeHtmlTextView(
            String rawHtml,
            M3eTypography.Role role,
            final int linkColor,
            final int surfaceBg
    ) {
        String safe = M3eSkillsText.sanitizeSkillsHtml(rawHtml);
        Spanned spanned = M3eSkillsText.parseHtmlCompat(safe);
        SpannableStringBuilder ssb = new SpannableStringBuilder(spanned);

        // Strip inline highlight backgrounds that break readability on dark/tinted cards.
        BackgroundColorSpan[] bgSpans = ssb.getSpans(0, ssb.length(), BackgroundColorSpan.class);
        for (BackgroundColorSpan bgSpan : bgSpans) {
            ssb.removeSpan(bgSpan);
        }

        // Convert links first and track their ranges so link contrast always wins.
        List<int[]> linkRanges = new ArrayList<>();
        URLSpan[] spans = ssb.getSpans(0, ssb.length(), URLSpan.class);
        for (URLSpan span : spans) {
            final String url = M3eSkillsText.resolveSkillsUrl(span.getURL());
            int start = ssb.getSpanStart(span);
            int end = ssb.getSpanEnd(span);
            int flags = ssb.getSpanFlags(span);
            ssb.removeSpan(span);
            ForegroundColorSpan[] fgs = ssb.getSpans(start, end, ForegroundColorSpan.class);
            for (ForegroundColorSpan fgSpan : fgs) {
                ssb.removeSpan(fgSpan);
            }
            if (M3eScreenKit.isSafeHttpUrl(url)) {
                linkRanges.add(new int[]{start, end});
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        self.textHelpers.openPortal(TdtuM3eStrings.get("skills_title"), url);
                    }

                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(linkColor);
                        ds.setUnderlineText(true);
                    }
                }, start, end, flags);
            }
        }

        // Remap unreadable inline HTML foreground colors (black on dark, white on light, harsh red/blue).
        ForegroundColorSpan[] remainingFgs = ssb.getSpans(0, ssb.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan fgSpan : remainingFgs) {
            int start = ssb.getSpanStart(fgSpan);
            int end = ssb.getSpanEnd(fgSpan);
            int flags = ssb.getSpanFlags(fgSpan);
            boolean insideLink = false;
            for (int i = 0; i < linkRanges.size(); i++) {
                int[] r = linkRanges.get(i);
                if (start < r[1] && end > r[0]) {
                    insideLink = true;
                    break;
                }
            }
            if (insideLink) {
                ssb.removeSpan(fgSpan);
                continue;
            }
            int mapped = TdtuSkillsModels.remapHtmlColorForSurface(
                    fgSpan.getForegroundColor(), surfaceBg, self.scheme.isDark,
                    self.scheme.primary, self.textHelpers.positiveFg(), self.textHelpers.warningInk());
            ssb.removeSpan(fgSpan);
            if (mapped != 0) {
                ssb.setSpan(new ForegroundColorSpan(mapped), start, end, flags);
            }
        }

        // Trim trailing blank newlines produced by Html.fromHtml block elements
        while (ssb.length() > 0 && Character.isWhitespace(ssb.charAt(ssb.length() - 1))) {
            ssb.delete(ssb.length() - 1, ssb.length());
        }
        TextView tv = M3eTypography.text(self.activity, "", role, self.scheme.onSurface);
        tv.setText(ssb);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setLinkTextColor(linkColor);
        return tv;
    }
}
