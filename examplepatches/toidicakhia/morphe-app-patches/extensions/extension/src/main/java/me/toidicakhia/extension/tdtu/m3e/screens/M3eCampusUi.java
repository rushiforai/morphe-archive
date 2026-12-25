package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.Locale;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Shared view builders and helpers for the campus screens. */
final class M3eCampusUi {
    private final M3eCampusScreen self;

    M3eCampusUi(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Shared UI builders & helpers
    // -------------------------------------------------------------------------

    LinearLayout createSubScrollContent(String title, View trailingAction) {
        if (self.subContainer != null && self.subContainer.getChildCount() > 0) {
            View first = self.subContainer.getChildAt(0);
            if (first instanceof ScrollView && self.lastSubScrollMode == self.mode) {
                self.savedSubScrollY = first.getScrollY();
            } else {
                self.savedSubScrollY = 0;
            }
        } else if (self.lastSubScrollMode != self.mode) {
            self.savedSubScrollY = 0;
        }
        final int restoreY = (self.lastSubScrollMode == self.mode) ? self.savedSubScrollY : 0;
        self.lastSubScrollMode = self.mode;
        if (self.subContainer != null) {
            self.subContainer.removeAllViews();
        }

        final ScrollView sv = new ScrollView(self.activity);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);

        final boolean fullScreen = self.isFullScreenSubScreen();
        final boolean land = M3eComponents.isCompactLandscape(self.activity);
        self.lastCompactLandscape = land;
        LinearLayout content = new LinearLayout(self.activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int maxW = M3eComponents.dp(self.activity, 680) + getPaddingLeft() + getPaddingRight();
                int size = MeasureSpec.getSize(widthMeasureSpec);
                int wMode = MeasureSpec.getMode(widthMeasureSpec);
                if (!fullScreen && size > maxW && wMode != MeasureSpec.UNSPECIFIED) {
                    widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        content.setOrientation(LinearLayout.VERTICAL);
        int hPad = M3eComponents.dp(self.activity, 16);
        int effectiveBottom = fullScreen
                ? self.rawBottomInsetPx + M3eComponents.dp(self.activity, 24)
                : self.bottomClearancePx + M3eComponents.dp(self.activity, land ? 14 : 20);
        content.setPadding(
                hPad,
                self.topInsetPx + M3eComponents.dp(self.activity, land ? 4 : 8),
                hPad,
                effectiveBottom
        );

        LinearLayout topBar = M3eComponents.hRow(self.activity);
        topBar.addView(createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        self.backFromToolbar();
                    }
                }));
        TextView tv = M3eTypography.text(
                self.activity, title,
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_MEDIUM,
                self.scheme.onBackground);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(tv, M3eComponents.marginLp(
                0, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(self.activity, 6), 0, M3eComponents.dp(self.activity, 6), 0));
        ((LinearLayout.LayoutParams) tv.getLayoutParams()).weight = 1f;
        if (trailingAction != null) {
            topBar.addView(trailingAction);
        }
        content.addView(topBar, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                -M3eComponents.dp(self.activity, 6), 0, -M3eComponents.dp(self.activity, 6), M3eComponents.dp(self.activity, land ? 6 : 12)));

        sv.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        self.subContainer.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (restoreY > 0) {
            sv.post(new Runnable() {
                @Override
                public void run() {
                    sv.scrollTo(0, restoreY);
                }
            });
        }
        return content;
    }

    ImageView createHeaderIconBtn(M3eIcons.Icon icon, String contentDesc, View.OnClickListener click) {
        ImageView btn = new ImageView(self.activity);
        int size = M3eComponents.dp(self.activity, 48);
        int pad = M3eComponents.dp(self.activity, 13);
        btn.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        btn.setPadding(pad, pad, pad, pad);
        btn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        btn.setImageDrawable(M3eIcons.get(self.activity, icon, 22f, self.scheme.onSurface));
        btn.setContentDescription(contentDesc);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 28)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(btn, 0.90f);
        btn.setOnClickListener(click);
        return btn;
    }

    TextView createPillBtn(String text, int bg, int fg, View.OnClickListener click) {
        return M3eScreenKit.createPillButton(self.activity, text, bg, fg, click);
    }

    View sectionHeading(String title) {
        TextView tv = M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_MEDIUM, self.scheme.onBackground);
        LinearLayout.LayoutParams lp = M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, 10));
        tv.setLayoutParams(lp);
        return tv;
    }

    View buildLoadingState() {
        return M3eScreenKit.buildLoadingCard(self.activity, self.scheme);
    }

    View buildEmptyState(String msg) {
        return M3eScreenKit.buildEmptyCard(self.activity, self.scheme, msg);
    }

    View buildErrorState(String msg, View.OnClickListener retryClick) {
        return M3eScreenKit.buildErrorCard(self.activity, self.scheme, msg, retryClick);
    }

    void copyText(String value) {
        copyText("MSSV", value);
    }

    void copyText(String label, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) self.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label != null ? label : "Text", value));
                if (self.hostActions != null) {
                    self.hostActions.showToast(TdtuM3eStrings.get("copied"));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    void openExternalBrowser(String url) {
        if (!M3eScreenKit.openHttpUrl(self.activity, url) && self.hostActions != null) {
            self.hostActions.showToast(TdtuM3eStrings.get("error_generic"));
        }
    }

    static Spanned fromHtmlSafe(String html) {
        String safe = html != null
                ? M3eScreenKit.sanitizeArticleHtml(M3eScreenKit.resolveArticleRelativeUrls(html))
                : "";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(safe, Html.FROM_HTML_MODE_COMPACT);
        }
        return Html.fromHtml(safe);
    }

    static String localizeTermLabel(String raw, boolean vi) {
        return M3eScreenKit.localizeTermLabel(raw, vi);
    }

    String resolveDisplayName(boolean vi) {
        if (self.profile != null && !self.profile.fullName.isEmpty()) {
            return self.profile.fullName;
        }
        String cached = TdtuM3eSession.getFullName();
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        String u = TdtuM3eSession.getUsername();
        return (u != null && !u.isEmpty()) ? u : (vi ? "Sinh viên TDTU" : "TDTU Student");
    }

    String resolveMssv() {
        if (self.profile != null && !self.profile.mssv.isEmpty()) {
            return self.profile.mssv;
        }
        String u = TdtuM3eSession.getUsername();
        return u != null ? u : "";
    }

    String resolveInitials() {
        if (self.profile != null && !self.profile.initials.isEmpty()) {
            return self.profile.initials;
        }
        return TdtuM3eModels.computeInitials(resolveDisplayName(true), resolveMssv());
    }

    static String formatVnd(double amount) {
        long rounded = Math.round(amount);
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("vi", "VN"));
        return nf.format(rounded) + " đ";
    }

    static String joinMeta(String... parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(trimmed);
        }
        return sb.toString();
    }

    static String formatScore(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.01) {
            return String.valueOf(Math.round(score));
        }
        return String.format(Locale.US, "%.1f", score);
    }
}
