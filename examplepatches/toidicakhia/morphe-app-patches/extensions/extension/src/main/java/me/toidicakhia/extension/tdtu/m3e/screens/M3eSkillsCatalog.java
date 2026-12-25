package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubject;

/** Searchable skills subject catalog view. */
final class M3eSkillsCatalog {
    private final M3eSkillsRenderer self;

    M3eSkillsCatalog(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // VIEW_CATALOG — Searchable Skills Subject Catalog
    // -------------------------------------------------------------------------

    void buildCatalogContent(LinearLayout root, boolean stagger) {
        View searchBar = buildStableCatalogSearchBar(TdtuM3eStrings.get("skills_search_hint"));
        root.addView(searchBar, M3eComponents.matchWrap());

        if (self.subjectsFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        }

        self.catalogListHost = M3eComponents.col(self.activity);
        root.addView(self.catalogListHost, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));
        populateCatalogList(stagger);
    }

    private View buildStableCatalogSearchBar(String hint) {
        LinearLayout bar = M3eComponents.hRow(self.activity);
        bar.setMinimumHeight(M3eComponents.dp(self.activity, 52));
        bar.setPadding(
                M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 4),
                M3eComponents.dp(self.activity, 4), M3eComponents.dp(self.activity, 4));
        bar.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, self.scheme.surfaceContainerHigh, 28f, self.scheme.outlineVariant, 0.75f));

        ImageView searchIcon = new ImageView(self.activity);
        searchIcon.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.SEARCH, 20f, self.scheme.onSurfaceVariant));
        searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        bar.addView(searchIcon, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 20), M3eComponents.dp(self.activity, 20),
                0, 0, M3eComponents.dp(self.activity, 10), 0));

        final EditText input = new EditText(self.activity);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setHint(hint != null ? hint : "");
        M3eTypography.apply(input, M3eTypography.Role.BODY_LARGE, self.scheme.onSurface);
        input.setHintTextColor(self.scheme.onSurfaceVariant);
        input.setPadding(0, M3eComponents.dp(self.activity, 8), 0, M3eComponents.dp(self.activity, 8));
        if (!self.catalogQuery.isEmpty()) {
            input.setText(self.catalogQuery);
            input.setSelection(input.getText().length());
        }
        bar.addView(input, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

        // Keep INVISIBLE (never GONE) and non-focusable so typing never changes EditText width or steals focus.
        final ImageView clearBtn = new ImageView(self.activity);
        int cbSize = M3eComponents.dp(self.activity, 48);
        int cbPad = M3eComponents.dp(self.activity, 15);
        clearBtn.setPadding(cbPad, cbPad, cbPad, cbPad);
        clearBtn.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CLOSE, 18f, self.scheme.onSurfaceVariant));
        clearBtn.setContentDescription(TdtuM3eStrings.get("cd_clear_search"));
        M3eSkillsText.applyButtonAccessibility(clearBtn);
        clearBtn.setFocusable(false);
        clearBtn.setFocusableInTouchMode(false);
        clearBtn.setClickable(!self.catalogQuery.isEmpty());
        clearBtn.setVisibility(self.catalogQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        clearBtn.setOnClickListener(v -> {
            input.setText("");
            input.requestFocus();
        });
        bar.addView(clearBtn, new LinearLayout.LayoutParams(cbSize, cbSize));

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s != null ? s.toString() : "";
                boolean hasText = !q.isEmpty();
                clearBtn.setVisibility(hasText ? View.VISIBLE : View.INVISIBLE);
                clearBtn.setClickable(hasText);
                self.catalogQuery = q;
                scheduleCatalogFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return bar;
    }

    private void scheduleCatalogFilter() {
        final LinearLayout host = self.catalogListHost;
        if (host == null) {
            return;
        }
        if (self.pendingCatalogFilterRunnable != null) {
            host.removeCallbacks(self.pendingCatalogFilterRunnable);
        }
        final int expectedGen = self.dataGen;
        final int expectedSeq = self.renderSeq;
        self.pendingCatalogFilterRunnable = () -> {
            self.pendingCatalogFilterRunnable = null;
            if (self.canUpdateUi(expectedGen, M3eSkillsRenderer.VIEW_CATALOG, expectedSeq) && self.catalogListHost == host) {
                populateCatalogList(false);
            }
        };
        host.post(self.pendingCatalogFilterRunnable);
    }

    void populateCatalogList(boolean stagger) {
        if (self.catalogListHost == null) {
            return;
        }
        self.catalogListHost.removeAllViews();

        if (self.subjectsLoading && !self.subjectsLoaded) {
            self.catalogListHost.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(self.subjectsError) && self.subjects.isEmpty()) {
            self.catalogListHost.addView(
                    M3eScreenKit.buildErrorCard(self.activity, self.scheme, self.subjectsError, v -> self.loaders.loadCatalog(true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (self.subjects.isEmpty()) {
            self.catalogListHost.addView(
                    M3eScreenKit.buildEmptyCard(self.activity, self.scheme, TdtuM3eStrings.get("skills_catalog_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        String q = self.catalogQuery.trim().toLowerCase(Locale.ROOT);
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<SkillsSubject> filtered = new ArrayList<>();
        for (int i = 0; i < self.subjects.size(); i++) {
            SkillsSubject s = self.subjects.get(i);
            if (q.isEmpty()
                    || M3eSkillsText.safeLower(s.subjectId).contains(q)
                    || M3eSkillsText.safeLower(s.subjectName).contains(q)
                    || M3eSkillsText.safeLower(s.subjectNameEn).contains(q)) {
                filtered.add(s);
            }
        }

        if (filtered.isEmpty()) {
            self.catalogListHost.addView(
                    M3eScreenKit.buildEmptyCard(self.activity, self.scheme, TdtuM3eStrings.get("search_no_results")),
                    M3eComponents.matchWrap());
            return;
        }

        List<View> cards = new ArrayList<>();
        for (int i = 0; i < filtered.size(); i++) {
            final SkillsSubject subject = filtered.get(i);
            LinearLayout card = M3eComponents.hRow(self.activity);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int pad = M3eComponents.dp(self.activity, 12);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 26)),
                    M3eShapes.roundedRectWithStroke(
                            self.activity, self.scheme.surfaceContainer, 24f,
                            M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90), 0.75f),
                    M3eShapes.roundedRect(self.activity, Color.WHITE, 24f)
            ));
            M3eSkillsText.applyButtonAccessibility(card);

            View thumb = self.uiBuilders.buildThumbnailView(
                    subject.imageUrl, 68, 16f, M3eShapes.ShapeType.COOKIE_4,
                    self.scheme.primaryContainer, self.scheme.onPrimaryContainer, M3eIcons.Icon.BOOK);
            card.addView(thumb, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 68), M3eComponents.dp(self.activity, 68),
                    0, 0, M3eComponents.dp(self.activity, 12), 0));

            LinearLayout col = M3eComponents.col(self.activity);
            TextView title = M3eTypography.text(
                    self.activity, M3eSkillsText.safeStr(subject.displayName(vi)),
                    M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(title, M3eComponents.matchWrap());

            LinearLayout pills = M3eComponents.hRow(self.activity);
            if (!isBlank(subject.subjectId)) {
                pills.addView(M3eScreenKit.buildSmallPill(
                        self.activity, null, subject.subjectId,
                        self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
            }
            if (subject.periodCount > 0) {
                if (pills.getChildCount() > 0) {
                    pills.addView(M3eComponents.hSpacer(self.activity, 6));
                }
                pills.addView(M3eScreenKit.buildSmallPill(
                        self.activity, M3eIcons.Icon.CLOCK,
                        self.textHelpers.formatWithFallback("skills_periods_fmt", subject.periodCount + " periods", subject.periodCount),
                        self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, true));
            }
            if (pills.getChildCount() > 0) {
                col.addView(pills, M3eComponents.marginLp(
                        M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
            }
            if (subject.enrolled) {
                col.addView(M3eScreenKit.buildSmallPill(
                        self.activity, M3eIcons.Icon.CHECK, TdtuM3eStrings.get("skills_enrolled"),
                        self.scheme.primaryContainer, self.scheme.onPrimaryContainer, false
                ), M3eComponents.marginLp(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
            }
            card.addView(col, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));

            ImageView chev = new ImageView(self.activity);
            chev.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, self.scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 18),
                    M3eComponents.dp(self.activity, 8), 0, 0, 0));

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> {
                self.hideSoftKeyboard();
                showSubjectDetailSheet(subject);
            });
            self.catalogListHost.addView(card, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, 0, 0, M3eComponents.dp(self.activity, 10)));
            cards.add(card);
        }

        if (stagger) {
            M3eMotion.staggerEntrance(cards, 0L, 32L);
        }
    }

    private void showSubjectDetailSheet(final SkillsSubject subject) {
        if (subject == null || self.activity == null || self.activity.isFinishing() || self.activity.isDestroyed()) {
            return;
        }
        self.dismissActiveSheet();

        final Dialog dialog = new Dialog(self.activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout sheetRoot = M3eComponents.col(self.activity);
        sheetRoot.setBackground(M3eBlur.createAsymmetricGlassBackground(
                self.activity, self.scheme, self.scheme.surfaceContainerLow, 32f, 32f, 0f, 0f));
        int hPad = M3eComponents.dp(self.activity, 20);
        sheetRoot.setPadding(hPad, M3eComponents.dp(self.activity, 10), hPad, M3eComponents.dp(self.activity, 20));
        sheetRoot.addView(M3eComponents.createDragHandle(self.activity, self.scheme));

        M3eComponents.MaxHeightScrollView sv = new M3eComponents.MaxHeightScrollView(self.activity, 0.72f);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout body = M3eComponents.col(self.activity);
        body.setPadding(0, M3eComponents.dp(self.activity, 12), 0, M3eComponents.dp(self.activity, 8));

        LinearLayout topRow = M3eComponents.hRow(self.activity);
        View thumb = self.uiBuilders.buildThumbnailView(
                subject.imageUrl, 64, 16f, M3eShapes.ShapeType.COOKIE_4,
                self.scheme.primaryContainer, self.scheme.onPrimaryContainer, M3eIcons.Icon.BOOK);
        topRow.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 64), M3eComponents.dp(self.activity, 64),
                0, 0, M3eComponents.dp(self.activity, 12), 0));

        LinearLayout meta = M3eComponents.col(self.activity);
        TextView title = M3eTypography.text(
                self.activity, M3eSkillsText.safeStr(subject.displayName(TdtuM3eStrings.isVietnamese())),
                M3eTypography.Role.TITLE_LARGE, self.scheme.onSurface);
        meta.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(self.activity);
        if (!isBlank(subject.subjectId)) {
            pills.addView(M3eScreenKit.buildSmallPill(
                    self.activity, null, subject.subjectId,
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
        }
        if (subject.periodCount > 0) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(self.activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    self.activity, M3eIcons.Icon.CLOCK,
                    self.textHelpers.formatWithFallback("skills_periods_fmt", subject.periodCount + " periods", subject.periodCount),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, true));
        }
        if (pills.getChildCount() > 0) {
            meta.addView(pills, M3eComponents.marginLp(
                    M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
        }
        topRow.addView(meta, new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f));
        body.addView(topRow, M3eComponents.matchWrap());

        if (!isBlank(subject.targetHtml)) {
            LinearLayout targetBox = M3eComponents.col(self.activity);
            int pad = M3eComponents.dp(self.activity, 14);
            targetBox.setPadding(pad, pad, pad, pad);
            targetBox.setBackground(M3eShapes.roundedRect(self.activity, self.scheme.surfaceContainer, 20f));
            targetBox.addView(M3eTypography.text(
                    self.activity, TdtuM3eStrings.get("skills_intro_title"),
                    M3eTypography.Role.LABEL_LARGE, self.scheme.primary));
            targetBox.addView(self.uiBuilders.buildSafeHtmlTextView(subject.targetHtml, M3eTypography.Role.BODY_MEDIUM),
                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
            body.addView(targetBox, M3eComponents.marginLp(
                    M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));
        }

        final LinearLayout rulesSlot = M3eComponents.col(self.activity);
        body.addView(rulesSlot, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));

        final TextView rulesBtn = M3eScreenKit.createPillButton(
                self.activity,
                TdtuM3eStrings.get("skills_rules_title"),
                self.scheme.primaryContainer,
                self.scheme.onPrimaryContainer,
                null
        );
        final int gen = self.dataGen;
        rulesBtn.setOnClickListener(v -> {
            if (isBlank(subject.subjectId)) {
                return;
            }
            rulesBtn.setEnabled(false);
            rulesSlot.removeAllViews();
            rulesSlot.addView(M3eScreenKit.buildLoadingCard(self.activity, self.scheme), M3eComponents.matchWrap());
            TdtuSkillsApiClient.getInstance(self.activity).getOpenCourseIdBySubject(
                    subject.subjectId,
                    new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                        @Override
                        public void onResult(ApiResult<String> result) {
                            if (gen != self.dataGen || !dialog.isShowing()) {
                                return;
                            }
                            if (result != null && result.unauthorized401) {
                                self.dismissActiveSheet();
                                self.handleUnauthorizedIfNeeded(result);
                                return;
                            }
                            if (result == null || !result.ok || isBlank(result.data)) {
                                rulesBtn.setEnabled(true);
                                rulesSlot.removeAllViews();
                                String msg = result != null && !isBlank(result.errorMessage)
                                        ? result.errorMessage
                                        : TdtuM3eStrings.get("error_generic");
                                rulesSlot.addView(M3eScreenKit.buildEmptyCard(self.activity, self.scheme, msg),
                                        M3eComponents.matchWrap());
                                return;
                            }
                            TdtuSkillsApiClient.getInstance(self.activity).getCourseRules(
                                    result.data,
                                    false,
                                    new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                                        @Override
                                        public void onResult(ApiResult<String> rulesRes) {
                                            if (gen != self.dataGen || !dialog.isShowing()) {
                                                return;
                                            }
                                            rulesBtn.setEnabled(true);
                                            if (rulesRes != null && rulesRes.unauthorized401) {
                                                self.dismissActiveSheet();
                                                self.handleUnauthorizedIfNeeded(rulesRes);
                                                return;
                                            }
                                            rulesSlot.removeAllViews();
                                            if (rulesRes == null || !rulesRes.ok || isBlank(rulesRes.data)) {
                                                rulesSlot.addView(M3eScreenKit.buildEmptyCard(
                                                        self.activity, self.scheme, TdtuM3eStrings.get("error_generic")),
                                                        M3eComponents.matchWrap());
                                                return;
                                            }
                                            LinearLayout box = M3eComponents.col(self.activity);
                                            int pad = M3eComponents.dp(self.activity, 14);
                                            box.setPadding(pad, pad, pad, pad);
                                            box.setBackground(M3eShapes.roundedRect(
                                                    self.activity, self.scheme.surfaceContainerHigh, 20f));
                                            box.addView(M3eTypography.text(
                                                    self.activity, TdtuM3eStrings.get("skills_rules_title"),
                                                    M3eTypography.Role.LABEL_LARGE, self.scheme.tertiary));
                                            box.addView(self.uiBuilders.buildSafeHtmlTextView(
                                                    rulesRes.data, M3eTypography.Role.BODY_MEDIUM,
                                                    self.scheme.primary, self.scheme.surfaceContainerHigh),
                                                    M3eComponents.marginLp(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 6), 0, 0));
                                            rulesSlot.addView(box, M3eComponents.matchWrap());
                                        }
                                    }
                            );
                        }
                    }
            );
        });
        body.addView(rulesBtn, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 14), 0, 0));

        LinearLayout actionRow = new LinearLayout(self.activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView webBtn = M3eScreenKit.createPillButton(
                self.activity,
                TdtuM3eStrings.get("skills_open_web"),
                self.scheme.primary,
                self.scheme.onPrimary,
                v -> {
                    self.dismissActiveSheet();
                    self.textHelpers.openPortal(subject.displayName(TdtuM3eStrings.isVietnamese()),
                            TdtuSkillsModels.SKILLS_BASE_URL + "/");
                }
        );
        TextView closeBtn = M3eScreenKit.createPillButton(
                self.activity,
                TdtuM3eStrings.get("close"),
                self.scheme.surfaceContainerHigh,
                self.scheme.onSurface,
                v -> self.dismissActiveSheet()
        );
        LinearLayout.LayoutParams lpW = new LinearLayout.LayoutParams(0, M3eSkillsRenderer.WRAP, 1f);
        LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(M3eSkillsRenderer.WRAP, M3eSkillsRenderer.WRAP);
        lpC.leftMargin = M3eComponents.dp(self.activity, 8);
        actionRow.addView(webBtn, lpW);
        actionRow.addView(closeBtn, lpC);
        body.addView(actionRow, M3eComponents.marginLp(
                M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));

        sv.addView(body, new FrameLayout.LayoutParams(M3eSkillsRenderer.MATCH, M3eSkillsRenderer.WRAP));
        sheetRoot.addView(sv, M3eComponents.matchWrap());

        dialog.setContentView(sheetRoot);
        M3eComponents.configureSheetWindow(
                dialog, self.activity, sheetRoot, M3eComponents.dp(self.activity, 18), self.scheme.scrim, !self.scheme.isDark);
        TdtuM3eHost.trackDialog(self.activity, dialog);
        dialog.setOnDismissListener(d -> {
            if (self.activeSheetDialog == dialog) {
                self.activeSheetDialog = null;
            }
        });
        try {
            self.activeSheetDialog = dialog;
            dialog.show();
        } catch (WindowManager.BadTokenException ignored) {
            self.activeSheetDialog = null;
        }
    }
}
