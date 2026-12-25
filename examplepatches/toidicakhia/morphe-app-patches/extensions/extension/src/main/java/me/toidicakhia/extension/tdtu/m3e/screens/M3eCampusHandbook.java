package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.os.Build;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.HandbookSection;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.RegulationItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Student Handbook reader with table of contents, and the Regulations sub-screen. */
final class M3eCampusHandbook {
    private final M3eCampusScreen self;

    M3eCampusHandbook(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 6: Student Handbook (continuous M3E HTML V2 reader + TOC)
    // -------------------------------------------------------------------------

    private static String allocateHandbookAnchor(String rawAnchor, String fallbackId, Set<String> used) {
        String base = sanitizeDomId(rawAnchor);
        if (base.isEmpty()) {
            String cleanId = sanitizeDomId(fallbackId);
            base = !cleanId.isEmpty() ? ("hb-" + cleanId) : ("hb-" + (used.size() + 1));
        }
        String candidate = base;
        int suffix = 2;
        while (used.contains(candidate)) {
            candidate = base + "-" + suffix++;
        }
        used.add(candidate);
        return candidate;
    }

    private static String sanitizeDomId(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String formatHandbookHeading(String label, String title) {
        String lbl = label != null ? label.trim() : "";
        String t = title != null ? title.trim() : "";
        if (lbl.isEmpty()) {
            return t;
        }
        if (t.isEmpty()) {
            return lbl;
        }
        return lbl.endsWith(".") ? (lbl + " " + t) : (lbl + ". " + t);
    }

    static void appendHandbookTocEntries(
            List<HandbookSection> sections,
             int depth,
            Set<String> used,
            List<M3eCampusScreen.HandbookTocEntry> out
    ) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String anchor = allocateHandbookAnchor(s.anchor, s.id, used);
            String heading = formatHandbookHeading(s.label, s.title);
            int entryLevel = depth <= 1 ? 1 : Math.max(depth, s.level);
             out.add(new M3eCampusScreen.HandbookTocEntry(anchor, heading, entryLevel));
             if (!s.children.isEmpty()) {
                 appendHandbookTocEntries(s.children, depth + 1, used, out);
            }
        }
    }

    static void appendHandbookSectionsHtml(
            List<HandbookSection> sections,
            int depth,
            Set<String> used,
            String openLinkLabel,
            StringBuilder sb
    ) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String anchor = allocateHandbookAnchor(s.anchor, s.id, used);
            boolean rootSection = depth <= 1;
            sb.append("<section id=\"").append(escapeHtmlAttr(anchor))
                    .append("\" class=\"").append(rootSection ? "hb-chapter" : "hb-sub").append("\">");
            if (rootSection) {
                sb.append("<div class=\"hb-head\">");
                if (!s.label.isEmpty()) {
                    sb.append("<span class=\"hb-badge\">").append(escapeHtmlAttr(s.label)).append("</span>");
                }
                sb.append("<h2 class=\"hb-title\">").append(escapeHtmlAttr(s.title)).append("</h2></div>");
            } else {
                sb.append("<h3 class=\"hb-sub-title\">");
                if (!s.label.isEmpty()) {
                    sb.append("<span class=\"hb-badge\">").append(escapeHtmlAttr(s.label)).append("</span>");
                }
                sb.append("<span>").append(escapeHtmlAttr(s.title)).append("</span></h3>");
            }
            if (!s.htmlContent.trim().isEmpty()) {
                String safeBody = M3eScreenKit.sanitizeArticleHtml(
                        M3eScreenKit.resolveArticleRelativeUrls(s.htmlContent));
                sb.append("<div class=\"hb-body\">").append(safeBody).append("</div>");
            }
            if (!s.linkUrl.isEmpty()) {
                if (M3eCampusScreen.isHandbookImageUrl(s.linkUrl)) {
                    sb.append("<figure class=\"hb-fig\"><img src=\"").append(escapeHtmlAttr(s.linkUrl))
                            .append("\" loading=\"lazy\" alt=\"").append(escapeHtmlAttr(s.title))
                            .append("\"/></figure>");
                } else if (M3eScreenKit.isSafeHttpUrl(s.linkUrl)) {
                    sb.append("<p><a class=\"hb-link-pill\" href=\"").append(escapeHtmlAttr(s.linkUrl))
                            .append("\">").append(escapeHtmlAttr(openLinkLabel)).append("</a></p>");
                }
            }
            if (!s.children.isEmpty()) {
                appendHandbookSectionsHtml(s.children, depth + 1, used, openLinkLabel, sb);
            }
            sb.append("</section>");
        }
    }

    static String toCssHex(int argb) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & argb));
    }

    private static String escapeHtmlAttr(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String computeHandbookSignature(List<HandbookSection> sections, M3eColorScheme cs) {
        StringBuilder sb = new StringBuilder();
        sb.append(cs != null ? (cs.background + "|" + cs.primary + "|" + cs.onSurface + "|" + cs.surfaceContainerLow) : "default");
        sb.append("|").append(TdtuM3eStrings.getLanguage()).append("|");
        appendHandbookSig(sections, sb);
        return sb.toString();
    }

    private static void appendHandbookSig(List<HandbookSection> sections, StringBuilder sb) {
        if (sections == null) {
            return;
        }
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            sb.append(s.id).append(':').append(s.anchor).append(':').append(s.label).append(':')
                    .append(s.title.hashCode()).append(':').append(s.htmlContent.hashCode()).append(':')
                    .append(s.linkUrl.hashCode()).append(';');
            appendHandbookSig(s.children, sb);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    void renderHandbook() {
        if (self.subContainer == null) {
            return;
        }
        String sig = computeHandbookSignature(self.handbookSections, self.scheme);
        if (!self.handbookSections.isEmpty() && self.handbookWebView != null
                && self.handbookWebView.getParent() != null && sig.equals(self.handbookRenderedSignature)) {
            return;
        }
        destroyHandbookWebView();
        self.subContainer.removeAllViews();
        self.subContainer.setBackgroundColor(self.scheme.background);

        final LinearLayout shell = M3eComponents.col(self.activity);
        shell.setPadding(0, self.topInsetPx, 0, self.rawBottomInsetPx);

        LinearLayout topBar = M3eComponents.hRow(self.activity);
        topBar.setBackgroundColor(self.scheme.surfaceContainerLow);
        int barPad = M3eComponents.dp(self.activity, 6);
        topBar.setPadding(barPad, barPad, barPad, barPad);
        topBar.addView(self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        self.backFromToolbar();
                    }
                }));

        TextView titleTv = M3eTypography.text(
                self.activity, TdtuM3eStrings.get("handbook_title"), M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!self.handbookSections.isEmpty()) {
            topBar.addView(self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.LIST, TdtuM3eStrings.get("handbook_toc"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openHandbookTocSheet();
                        }
                    }));
        }
        topBar.addView(self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadHandbook(true);
                    }
                }));
        shell.addView(topBar, M3eComponents.matchWrap());

        if (self.loadingHandbook && self.handbookSections.isEmpty()) {
            LinearLayout box = M3eComponents.col(self.activity);
            int p = M3eComponents.dp(self.activity, 16);
            box.setPadding(p, p, p, p);
            box.addView(self.uiBuilders.buildLoadingState());
            shell.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            self.subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }
        if (self.handbookSections.isEmpty()) {
            LinearLayout box = M3eComponents.col(self.activity);
            int p = M3eComponents.dp(self.activity, 16);
            box.setPadding(p, p, p, p);
            box.addView(!self.handbookError.isEmpty()
                    ? self.uiBuilders.buildErrorState(self.handbookError, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadHandbook(true);
                }
            })
                    : self.uiBuilders.buildEmptyState(TdtuM3eStrings.get("handbook_empty")));
            shell.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            self.subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        String html = M3eCampusScreen.buildHandbookDocumentHtml(self.handbookSections, self.scheme, 28);
        try {
            final WebView wv = new WebView(self.activity);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
             settings.setUseWideViewPort(true);
             settings.setLoadWithOverviewMode(false);
             settings.setBuiltInZoomControls(true);
             settings.setDisplayZoomControls(false);
             wv.setBackgroundColor(self.scheme.background);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    if (target != null && !target.trim().isEmpty()) {
                        self.uiBuilders.openExternalBrowser(target);
                    }
                    return true;
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    if (url != null && !url.trim().isEmpty()) {
                        self.uiBuilders.openExternalBrowser(url);
                    }
                    return true;
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    boolean isCurrent = view != null && self.handbookWebView == view && self.mode == M3eCampusScreen.MODE_HANDBOOK;
                    if (view != null) {
                        try {
                            ViewGroup parent = view.getParent() instanceof ViewGroup
                                    ? (ViewGroup) view.getParent() : null;
                            if (parent != null) {
                                parent.removeView(view);
                            }
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (self.handbookWebView == view) {
                            self.handbookWebView = null;
                            self.handbookRenderedSignature = "";
                        }
                    }
                    if (isCurrent) {
                        LinearLayout errBox = M3eComponents.col(self.activity);
                        int p = M3eComponents.dp(self.activity, 16);
                        errBox.setPadding(p, p, p, p);
                        errBox.addView(self.uiBuilders.buildErrorState(TdtuM3eStrings.get("error_generic"),
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        renderHandbook();
                                    }
                                }));
                        shell.addView(errBox, new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                    }
                    return true;
                }
            });
            wv.loadDataWithBaseURL("https://mobile-api.tdtu.edu.vn/", html, "text/html", "UTF-8", null);
            self.handbookWebView = wv;
            self.handbookRenderedSignature = sig;
            shell.addView(wv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } catch (Throwable ignored) {
            shell.addView(buildHandbookFallbackScroll(),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        self.subContainer.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private ScrollView buildHandbookFallbackScroll() {
        ScrollView sv = new ScrollView(self.activity);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = M3eComponents.col(self.activity);
        int p = M3eComponents.dp(self.activity, 16);
        body.setPadding(p, p, p, p + M3eComponents.dp(self.activity, 20));
        appendHandbookFallbackRows(body, self.handbookSections, 0);
        sv.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private void appendHandbookFallbackRows(LinearLayout container, List<HandbookSection> sections, int depth) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String heading = formatHandbookHeading(s.label, s.title);
            TextView tv = M3eTypography.text(
                    self.activity, heading,
                    depth == 0 ? M3eTypography.Role.TITLE_SMALL : M3eTypography.Role.LABEL_LARGE,
                    self.scheme.onSurface);
            container.addView(tv, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(self.activity, depth * 12), M3eComponents.dp(self.activity, depth == 0 ? 14 : 10), 0, 0));
            if (!s.htmlContent.trim().isEmpty()) {
                TextView contentTv = M3eTypography.text(
                        self.activity, "", M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
                contentTv.setText(M3eCampusUi.fromHtmlSafe(s.htmlContent));
                contentTv.setMovementMethod(LinkMovementMethod.getInstance());
                contentTv.setLinkTextColor(self.scheme.primary);
                container.addView(contentTv, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        M3eComponents.dp(self.activity, depth * 12), M3eComponents.dp(self.activity, 4), 0, 0));
            }
            if (!s.children.isEmpty()) {
                appendHandbookFallbackRows(container, s.children, depth + 1);
            }
        }
    }

    private void openHandbookTocSheet() {
        List<M3eCampusScreen.HandbookTocEntry> entries = M3eCampusScreen.buildHandbookToc(self.handbookSections);
        if (entries.isEmpty()) {
            return;
        }
        List<M3eComponents.SheetOption> opts = new ArrayList<>(entries.size());
        for (M3eCampusScreen.HandbookTocEntry entry : entries) {
             opts.add(new M3eComponents.SheetOption(entry.anchorId, entry.title, entry.level));
        }
        M3eComponents.showM3eOptionSheet(
                self.activity, self.scheme, TdtuM3eStrings.get("handbook_toc"), opts, self.activeHandbookAnchor,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        if (option == null) {
                            return;
                        }
                        self.activeHandbookAnchor = option.value;
                        scrollHandbookToAnchor(option.value);
                    }
                });
    }

    private void scrollHandbookToAnchor(String anchorId) {
        if (self.handbookWebView == null || anchorId == null || anchorId.isEmpty()) {
            return;
        }
        try {
             String behavior = M3eMotion.areAnimationsEnabled() ? "smooth" : "auto";
             String js = "(function(){var el=document.getElementById(" + JSONObject.quote(anchorId)
                     + ");if(el){el.scrollIntoView({behavior:'" + behavior + "',block:'start'});}})();";
            self.handbookWebView.evaluateJavascript(js, null);
        } catch (Throwable ignored) {
        }
    }

    void destroyHandbookWebView() {
        if (self.handbookWebView != null) {
            try {
                ViewGroup parent = self.handbookWebView.getParent() instanceof ViewGroup
                        ? (ViewGroup) self.handbookWebView.getParent() : null;
                if (parent != null) {
                    parent.removeView(self.handbookWebView);
                }
                self.handbookWebView.stopLoading();
                self.handbookWebView.loadUrl("about:blank");
                self.handbookWebView.removeAllViews();
                self.handbookWebView.destroy();
            } catch (Throwable ignored) {
            }
            self.handbookWebView = null;
        }
        self.handbookRenderedSignature = "";
    }

    void loadHandbook(boolean force) {
        if (self.loadingHandbook && !force) {
            return;
        }
        final int acctGen = self.dataGeneration;
        final int hGen = ++self.handbookGen;
        self.loadingHandbook = true;
        self.handbookError = "";
        TdtuM3eApiClient.getInstance(self.activity).getHandbook(force,
                new TdtuM3eApiClient.Callback<ApiResult<List<HandbookSection>>>() {
                    @Override
                    public void onResult(ApiResult<List<HandbookSection>> r) {
                        if (acctGen != self.dataGeneration || hGen != self.handbookGen) {
                            return;
                        }
                        self.loadingHandbook = false;
                        if (r != null && r.ok && r.data != null) {
                            self.handbookSections = new ArrayList<>(r.data);
                        } else if (r != null && r.unauthorized401) {
                            self.handleUnauthorized();
                            self.handbookError = TdtuM3eStrings.get("error_unauthorized");
                        } else {
                            self.handbookError = (r != null && !r.errorMessage.isEmpty())
                                    ? r.errorMessage : TdtuM3eStrings.get("handbook_empty");
                            if (force && !self.handbookSections.isEmpty() && self.mode == M3eCampusScreen.MODE_HANDBOOK && self.hostActions != null) {
                                self.hostActions.showToast(self.handbookError);
                            }
                        }
                        if (self.mode == M3eCampusScreen.MODE_HANDBOOK) {
                            renderHandbook();
                        }
                    }
                });
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 7: Regulations
    // -------------------------------------------------------------------------

    void openRegulations() {
        if (!TdtuM3eSession.isLoggedIn()) {
            if (self.hostActions != null) {
                self.hostActions.openLogin();
            }
            return;
        }
        self.ensureBuilt();
        self.previousMode = M3eCampusScreen.MODE_HUB;
        self.mode = M3eCampusScreen.MODE_REGULATIONS;
        self.switchToSubContainer();
        renderRegulations();
        loadRegulations(false);
    }

    void renderRegulations() {
        if (self.subContainer == null) {
            return;
        }
        self.subContainer.setBackgroundColor(self.scheme.background);
        LinearLayout content = self.uiBuilders.createSubScrollContent(
                TdtuM3eStrings.get("regulations_title"),
                self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadRegulations(true);
                            }
                        })
        );
        if (self.loadingRegulations && self.regulations.isEmpty()) {
            content.addView(self.uiBuilders.buildLoadingState());
            return;
        }
        if (self.regulations.isEmpty()) {
            content.addView(!self.regulationsError.isEmpty()
                    ? self.uiBuilders.buildErrorState(self.regulationsError, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadRegulations(true);
                }
            })
                    : self.uiBuilders.buildEmptyState(TdtuM3eStrings.get("regulations_empty")));
            return;
        }
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
        for (final RegulationItem reg : self.regulations) {
            list.addRow(self.hubView.buildToolRow(
                    M3eIcons.Icon.SHIELD, reg.title,
                    !reg.dateStr.isEmpty() ? reg.dateStr : TdtuM3eStrings.get("regulations_download"),
                    self.scheme.primary
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!reg.fileUrl.isEmpty()) {
                        self.openPortalWebView(reg.title, reg.fileUrl);
                    }
                }
            });
        }
        content.addView(list, M3eComponents.matchWrap());
    }

    void loadRegulations(boolean force) {
        if (self.loadingRegulations && !force) {
            return;
        }
        final int acctGen = self.dataGeneration;
        final int rGen = ++self.regulationsGen;
        self.loadingRegulations = true;
        self.regulationsError = "";
        TdtuM3eApiClient.getInstance(self.activity).getRegulations(force,
                new TdtuM3eApiClient.Callback<ApiResult<List<RegulationItem>>>() {
                    @Override
                    public void onResult(ApiResult<List<RegulationItem>> r) {
                        if (acctGen != self.dataGeneration || rGen != self.regulationsGen) {
                            return;
                        }
                        self.loadingRegulations = false;
                        if (r != null && r.ok && r.data != null) {
                            self.regulations = new ArrayList<>(r.data);
                        } else {
                            self.regulationsError = (r != null && !r.errorMessage.isEmpty())
                                    ? r.errorMessage : TdtuM3eStrings.get("regulations_empty");
                            if (force && !self.regulations.isEmpty() && self.mode == M3eCampusScreen.MODE_REGULATIONS && self.hostActions != null) {
                                self.hostActions.showToast(self.regulationsError);
                            }
                        }
                        if (self.mode == M3eCampusScreen.MODE_REGULATIONS) {
                            renderRegulations();
                        }
                    }
                });
    }
}
