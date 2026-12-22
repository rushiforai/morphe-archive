package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.AccountTxItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.LocalizedHtmlNotice;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentBatchItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentReceiptItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionDetailItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionSummaryData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.UnbilledCourseItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Pure-Android Material 3 Expressive Tuition & Account Ledger renderer.
 * Mirrors the classic Flutter HocPhiScreenRoute structure across 3 tabs:
 * Tuition (summary hero, 6-row accounting breakdown, billed/unbilled courses, LuuY notice),
 * Payments (receipt history with tx-code copy, HuongDanThanhToan guide, payment batches),
 * and Account Ledger.
 */
public final class M3eTuitionRenderer {

    private static final double EPS = 0.5d;

    public interface Callbacks {
        void onTabChanged(int tab);
        void onPickTerm();
        void onRetry();
        void onCopyText(String text, String label);
        void onOpenPortalUrl(String url);
    }

    public static final class TuitionViewState {
        public final int tuitionTab;
        public final boolean loadingTuition;
        public final String tuitionError;
        public final String ledgerError;
        public final TermData selectedTerm;
        public final TuitionSummaryData summary;
        public final List<TuitionDetailItem> details;
        public final List<UnbilledCourseItem> unbilled;
        public final List<PaymentReceiptItem> receipts;
        public final String paymentGuideHtml;
        public final List<PaymentBatchItem> batches;
        public final List<AccountTxItem> ledger;

        public TuitionViewState(
                int tuitionTab,
                boolean loadingTuition,
                String tuitionError,
                String ledgerError,
                TermData selectedTerm,
                TuitionSummaryData summary,
                List<TuitionDetailItem> details,
                List<UnbilledCourseItem> unbilled,
                List<PaymentReceiptItem> receipts,
                String paymentGuideHtml,
                List<PaymentBatchItem> batches,
                List<AccountTxItem> ledger
        ) {
            this.tuitionTab = tuitionTab;
            this.loadingTuition = loadingTuition;
            this.tuitionError = tuitionError != null ? tuitionError : "";
            this.ledgerError = ledgerError != null ? ledgerError : "";
            this.selectedTerm = selectedTerm;
            this.summary = summary;
            this.details = details;
            this.unbilled = unbilled;
            this.receipts = receipts;
            this.paymentGuideHtml = paymentGuideHtml != null ? paymentGuideHtml : "";
            this.batches = batches;
            this.ledger = ledger;
        }
    }

    public void render(
            Activity activity,
            M3eColorScheme scheme,
            LinearLayout content,
            boolean vi,
            TuitionViewState state,
            final Callbacks callbacks
    ) {
        String termLabel = state.selectedTerm != null
                ? M3eScreenKit.localizeTermLabel(state.selectedTerm.displayName, vi)
                : TdtuM3eStrings.get("tuition_term_picker");
        M3eComponents.SplitButton termBtn = new M3eComponents.SplitButton(
                activity, scheme, M3eComponents.SplitButton.Variant.TONAL, termLabel, M3eIcons.Icon.CALENDAR);
        View.OnClickListener termPick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callbacks.onPickTerm();
            }
        };
        termBtn.setOnPrimaryClick(termPick);
        termBtn.setOnMenuClick(termPick);
        content.addView(termBtn, M3eComponents.marginLp(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 12)));

        M3eComponents.ConnectedButtonGroup switchTab = new M3eComponents.ConnectedButtonGroup(activity, scheme);
        switchTab.setItems(new String[]{
                TdtuM3eStrings.get("tuition_tab_tuition"),
                TdtuM3eStrings.get("tuition_tab_payments"),
                TdtuM3eStrings.get("tuition_tab_ledger")
        });
        switchTab.setSelectedIndex(Math.max(0, Math.min(2, state.tuitionTab)), false);
        switchTab.setOnSelectedListener(new M3eComponents.ConnectedButtonGroup.OnItemSelected() {
            @Override
            public void onSelected(int index, String label) {
                callbacks.onTabChanged(index);
            }
        });
        content.addView(switchTab, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 16)));

        boolean noDataAtAll = state.summary == null
                && isEmpty(state.details)
                && isEmpty(state.unbilled)
                && isEmpty(state.receipts)
                && state.paymentGuideHtml.isEmpty()
                && isEmpty(state.batches)
                && isEmpty(state.ledger);
        if (state.loadingTuition && noDataAtAll) {
            content.addView(M3eScreenKit.buildLoadingCard(activity, scheme));
            return;
        }
        if (!state.tuitionError.isEmpty() && noDataAtAll) {
            content.addView(M3eScreenKit.buildErrorCard(activity, scheme, state.tuitionError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callbacks.onRetry();
                        }
                    }));
            return;
        }

        if (state.tuitionTab == 0) {
            renderTuitionTab(activity, scheme, content, vi, state, callbacks);
        } else if (state.tuitionTab == 1) {
            renderPaymentsTab(activity, scheme, content, vi, state, callbacks);
        } else {
            renderAccountLedgerTab(activity, scheme, content, state, callbacks);
        }
    }

    private void renderTuitionTab(
            Activity activity,
            M3eColorScheme scheme,
            LinearLayout content,
            boolean vi,
            TuitionViewState state,
            final Callbacks callbacks
    ) {
        TuitionSummaryData s = state.summary;
        if (s != null && s.hasRecord) {
            content.addView(buildHeroCard(activity, scheme, vi, s), M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 18)));
            content.addView(sectionHeader(activity, scheme, TdtuM3eStrings.get("tuition_main_info"), null));
            content.addView(buildAccountingBreakdown(activity, scheme, s), M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 18)));
        } else if (s != null) {
            content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("tuition_empty_summary")),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 18)));
        } else if (!state.tuitionError.isEmpty()) {
            content.addView(M3eScreenKit.buildErrorCard(activity, scheme, state.tuitionError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callbacks.onRetry();
                        }
                    }),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 18)));
        }

        // Billed courses
        int billedCount = state.details != null ? state.details.size() : 0;
        content.addView(sectionHeader(
                activity, scheme,
                TdtuM3eStrings.get("tuition_billed_courses_title"),
                billedCount > 0 ? TdtuM3eStrings.format("tuition_course_count_fmt", billedCount) : null));
        if (billedCount > 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            double sum = 0d;
            for (TuitionDetailItem item : state.details) {
                sum += item.amount;
                LinearLayout row = M3eComponents.hRow(activity);
                row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                        M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
                LinearLayout left = M3eComponents.col(activity);
                left.addView(M3eTypography.text(activity, item.courseName, M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                String meta = joinMeta(
                        item.courseCode,
                        item.credits > 0 ? formatScore(item.credits) + " " + TdtuM3eStrings.get("credits_short") : "",
                        item.group
                );
                if (!meta.isEmpty()) {
                    left.addView(M3eTypography.tabularText(activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                }
                if (!item.status.isEmpty()) {
                    left.addView(statusPill(activity, item.status, scheme.surfaceContainerHighest, scheme.onSurfaceVariant),
                            M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                    0, M3eComponents.dp(activity, 5), 0, 0));
                }
                row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(M3eTypography.tabularText(
                        activity, formatVnd(item.amount), M3eTypography.Role.TITLE_SMALL, scheme.primary),
                        M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                M3eComponents.dp(activity, 8), 0, 0, 0));
                list.addRow(row, null);
            }
            LinearLayout footer = M3eComponents.hRow(activity);
            footer.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12));
            footer.addView(M3eTypography.text(activity, TdtuM3eStrings.get("tuition_semester_subtotal"),
                    M3eTypography.Role.LABEL_LARGE, scheme.onSurfaceVariant),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            footer.addView(M3eTypography.tabularText(activity, formatVnd(sum),
                    M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
            list.addRow(footer, null);
            content.addView(list, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 18)));
        } else {
            content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("tuition_empty_courses")),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 18)));
        }

        // Unbilled courses
        int unbilledCount = state.unbilled != null ? state.unbilled.size() : 0;
        content.addView(sectionHeader(
                activity, scheme,
                TdtuM3eStrings.get("tuition_unbilled_courses_title"),
                unbilledCount > 0 ? TdtuM3eStrings.format("tuition_course_count_fmt", unbilledCount) : null));
        if (unbilledCount > 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            for (UnbilledCourseItem item : state.unbilled) {
                LinearLayout row = M3eComponents.col(activity);
                row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                        M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
                row.addView(M3eTypography.text(activity, item.courseName, M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                String meta = joinMeta(
                        item.courseCode,
                        item.group,
                        !item.registrationDate.isEmpty()
                                ? TdtuM3eStrings.format("tuition_reg_date_fmt", item.registrationDate) : ""
                );
                if (!meta.isEmpty()) {
                    row.addView(M3eTypography.tabularText(activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                }
                if (!item.status.isEmpty()) {
                    row.addView(statusPill(activity, item.status, scheme.secondaryContainer, scheme.onSecondaryContainer),
                            M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                    0, M3eComponents.dp(activity, 6), 0, 0));
                }
                list.addRow(row, null);
            }
            content.addView(list, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 18)));
        } else {
            content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("tuition_empty_unbilled")),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 18)));
        }

        // LuuY notice card
        if (s != null && !s.noticeHtml.isEmpty()) {
            LocalizedHtmlNotice notice = TdtuM3eModels.extractLocalizedHtmlNotice(s.noticeHtml, vi);
            if (!notice.text.isEmpty() || !notice.portalUrl.isEmpty()) {
                content.addView(buildHtmlNoticeCard(
                        activity, scheme, TdtuM3eStrings.get("tuition_notice_title"), notice, callbacks));
            }
        }
    }

    private View buildHeroCard(Activity activity, M3eColorScheme scheme, boolean vi, TuitionSummaryData s) {
        double total = Math.max(0d, s.totalFee);
        double paid = Math.max(0d, s.paidAmount);
        double rem = s.remainingAmount; // Preserve negative overpaid credit balance.
        boolean overpaid = rem < -EPS;
        boolean paidInFull = Math.abs(rem) <= EPS;
        boolean noneDue = total <= EPS && paidInFull;
        boolean overdue = !overpaid && !paidInFull && s.isOverdue;
        float ratio = total > 0d ? (float) Math.min(1d, paid / total) : ((paidInFull || overpaid) ? 1f : 0f);

        int heroBg = overdue ? scheme.errorContainer
                : ((paidInFull || overpaid) ? scheme.secondaryContainer : scheme.tertiaryContainer);
        int heroFg = overdue ? scheme.onErrorContainer
                : ((paidInFull || overpaid) ? scheme.onSecondaryContainer : scheme.onTertiaryContainer);
        int heroAccent = overdue ? scheme.error
                : ((paidInFull || overpaid) ? scheme.secondary : scheme.tertiary);

        LinearLayout hero = M3eComponents.col(activity);
        hero.setBackground(M3eShapes.segmentedDrawable(
                activity, M3eShapes.SegPos.HERO, heroBg, Color.TRANSPARENT, 0f));
        int pad = M3eComponents.dp(activity, 20);
        hero.setPadding(pad, pad, pad, pad);

        LinearLayout topLine = M3eComponents.hRow(activity);
        String labelText;
        if (overpaid) {
            labelText = TdtuM3eStrings.get("tuition_overpaid_status");
        } else if (noneDue) {
            labelText = TdtuM3eStrings.get("tuition_none_due");
        } else if (paidInFull) {
            labelText = TdtuM3eStrings.get("tuition_status_paid");
        } else {
            labelText = TdtuM3eStrings.get("tuition_remaining_payable");
        }
        topLine.addView(M3eTypography.text(activity, labelText, M3eTypography.Role.LABEL_LARGE, heroFg),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (overdue) {
            topLine.addView(statusPill(activity, TdtuM3eStrings.get("tuition_overdue_badge"),
                    scheme.error, scheme.onError));
        }
        hero.addView(topLine, M3eComponents.matchWrap());

        hero.addView(M3eTypography.tabularText(activity, formatVnd(rem), M3eTypography.Role.DISPLAY_MEDIUM, heroFg),
                M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(activity, 2), 0, M3eComponents.dp(activity, overpaid ? 4 : 14)));

        if (overpaid) {
            hero.addView(M3eTypography.text(activity, TdtuM3eStrings.get("tuition_overpaid_sub"),
                    M3eTypography.Role.BODY_SMALL, M3eColorScheme.withAlpha(heroFg, 215)),
                    M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 12)));
        }

        M3eComponents.WavyProgressView wave =
                new M3eComponents.WavyProgressView(activity, M3eComponents.WavyProgressView.Mode.LINEAR);
        wave.setIndeterminate(false);
        wave.setTrackColor(M3eColorScheme.withAlpha(heroFg, 48));
        wave.setIndicatorColor(heroAccent);
        wave.setThicknessDp(5f);
        wave.setAmplitudeDp(total > 0d ? 3f : 0f);
        wave.setProgress(ratio);
        hero.addView(wave, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 18),
                0, 0, 0, M3eComponents.dp(activity, 14)));

        LinearLayout pair = M3eComponents.hRow(activity);
        pair.addView(statCol(activity, TdtuM3eStrings.get("tuition_paid"), formatVnd(paid), heroFg),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pair.addView(statCol(activity, TdtuM3eStrings.get("tuition_total_payable"), formatVnd(total), heroFg),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hero.addView(pair, M3eComponents.matchWrap());

        String updated = vi ? (!s.updatedAtVi.isEmpty() ? s.updatedAtVi : s.updatedAtEn)
                : (!s.updatedAtEn.isEmpty() ? s.updatedAtEn : s.updatedAtVi);
        boolean hasDeadline = !s.startDate.isEmpty() || !s.endDate.isEmpty();
        if (!updated.isEmpty() || hasDeadline || s.credits > 0) {
            LinearLayout metaCol = M3eComponents.col(activity);
            if (!updated.isEmpty()) {
                metaCol.addView(M3eTypography.tabularText(
                        activity,
                        TdtuM3eStrings.format("tuition_updated_fmt", updated),
                        M3eTypography.Role.LABEL_SMALL,
                        M3eColorScheme.withAlpha(heroFg, 195)));
            }
            if (hasDeadline || s.credits > 0) {
                LinearLayout chips = M3eComponents.hRow(activity);
                if (hasDeadline) {
                    String windowText = TdtuM3eStrings.format(
                            "tuition_deadline_fmt",
                            !s.startDate.isEmpty() ? s.startDate : "—",
                            !s.endDate.isEmpty() ? s.endDate : "—");
                    chips.addView(statusPill(activity, windowText, M3eColorScheme.withAlpha(heroFg, 24), heroFg));
                }
                if (s.credits > 0) {
                    if (hasDeadline) {
                        chips.addView(M3eComponents.hSpacer(activity, 6));
                    }
                    chips.addView(statusPill(
                            activity,
                            TdtuM3eStrings.format("tuition_credits_fmt", formatScore(s.credits)),
                            M3eColorScheme.withAlpha(heroFg, 24),
                            heroFg));
                }
                metaCol.addView(chips, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(activity, !updated.isEmpty() ? 6 : 0), 0, 0));
            }
            hero.addView(metaCol, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(activity, 12), 0, 0));
        }
        return hero;
    }

    private View buildAccountingBreakdown(Activity activity, M3eColorScheme scheme, TuitionSummaryData s) {
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        double semesterFee = s.subTotal;
        String discountText = Math.abs(s.discount) > EPS ? ("-" + formatVnd(Math.abs(s.discount))) : formatVnd(0d);
        int remColor = s.remainingAmount < -EPS ? scheme.secondary
                : (s.remainingAmount > EPS ? (s.isOverdue ? scheme.error : scheme.tertiary) : scheme.secondary);

        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_prev_debt"), formatVnd(s.oldDebt), scheme.onSurface, false);
        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_semester_fee"), formatVnd(semesterFee), scheme.onSurface, false);
        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_discount"), discountText,
                s.discount > EPS ? scheme.secondary : scheme.onSurfaceVariant, false);
        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_total_payable"), formatVnd(s.totalFee), scheme.primary, true);
        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_total_paid"), formatVnd(s.paidAmount), scheme.secondary, false);
        addMoneyRow(activity, scheme, list, TdtuM3eStrings.get("tuition_remaining_payable"), formatVnd(s.remainingAmount), remColor, true);

        String noteCombined = joinMeta(s.note, s.noteBilling);
        if (!noteCombined.isEmpty()) {
            LinearLayout noteRow = M3eComponents.col(activity);
            noteRow.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12));
            noteRow.addView(M3eTypography.text(activity, TdtuM3eStrings.get("tuition_note"),
                    M3eTypography.Role.LABEL_MEDIUM, scheme.onSurfaceVariant));
            noteRow.addView(M3eTypography.text(activity, noteCombined,
                    M3eTypography.Role.BODY_MEDIUM, scheme.onSurface),
                    M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, M3eComponents.dp(activity, 2), 0, 0));
            list.addRow(noteRow, null);
        }
        return list;
    }

    private void renderPaymentsTab(
            Activity activity,
            M3eColorScheme scheme,
            LinearLayout content,
            boolean vi,
            TuitionViewState state,
            final Callbacks callbacks
    ) {
        if (!state.tuitionError.isEmpty()
                && isEmpty(state.receipts)
                && isEmpty(state.batches)
                && state.paymentGuideHtml.isEmpty()) {
            content.addView(M3eScreenKit.buildErrorCard(activity, scheme, state.tuitionError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callbacks.onRetry();
                        }
                    }));
            return;
        }
        int receiptCount = state.receipts != null ? state.receipts.size() : 0;
        content.addView(sectionHeader(
                activity, scheme,
                TdtuM3eStrings.get("tuition_payment_history_title"),
                receiptCount > 0 ? String.valueOf(receiptCount) : null));
        if (receiptCount > 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            for (final PaymentReceiptItem item : state.receipts) {
                LinearLayout row = M3eComponents.col(activity);
                row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                        M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));

                LinearLayout top = M3eComponents.hRow(activity);
                String methodLabel = TdtuM3eModels.formatPaymentMethod(item.method, item.methodCode, vi);
                if (methodLabel.isEmpty()) {
                    methodLabel = TdtuM3eStrings.get("tuition_paid");
                }
                LinearLayout left = M3eComponents.col(activity);
                left.addView(M3eTypography.text(activity, methodLabel, M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                String sub = joinMeta(item.dateStr, item.status);
                if (!sub.isEmpty()) {
                    left.addView(M3eTypography.tabularText(activity, sub, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                }
                top.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                top.addView(M3eTypography.tabularText(activity, formatVnd(item.amount),
                        M3eTypography.Role.TITLE_SMALL, scheme.secondary),
                        M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                M3eComponents.dp(activity, 8), 0, 0, 0));
                row.addView(top, M3eComponents.matchWrap());

                if (!item.transactionId.isEmpty()) {
                    final String txLabel = TdtuM3eStrings.format("tuition_tx_code_fmt", item.transactionId);
                    LinearLayout txRow = M3eComponents.hRow(activity);
                    txRow.setMinimumHeight(M3eComponents.dp(activity, 48));
                    txRow.setPadding(M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 6),
                            M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 6));
                    txRow.setBackground(new RippleDrawable(
                            ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 24)),
                            M3eShapes.roundedRect(activity, scheme.surfaceContainerHigh, 12f),
                            M3eShapes.roundedRect(activity, Color.WHITE, 12f)));
                    TextView txTv = M3eTypography.tabularText(activity, txLabel,
                            M3eTypography.Role.LABEL_MEDIUM, scheme.onSurfaceVariant);
                    txTv.setSingleLine(true);
                    txTv.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                    txRow.addView(txTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    txRow.addView(M3eTypography.text(activity, TdtuM3eStrings.get("credits_copy_badge"),
                            M3eTypography.Role.LABEL_SMALL, scheme.primary),
                            M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                    M3eComponents.dp(activity, 8), 0, 0, 0));
                    txRow.setClickable(true);
                    txRow.setFocusable(true);
                    M3eMotion.attachSpringPress(txRow, 0.97f);
                    txRow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callbacks.onCopyText(item.transactionId, txLabel);
                        }
                    });
                    row.addView(txRow, M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, M3eComponents.dp(activity, 8), 0, 0));
                }
                list.addRow(row, null);
            }
            content.addView(list, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 16)));
        } else {
            content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("tuition_empty_payments")),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, 0, 0, M3eComponents.dp(activity, 16)));
        }

        if (!state.paymentGuideHtml.isEmpty()) {
            LocalizedHtmlNotice guide = TdtuM3eModels.extractLocalizedHtmlNotice(state.paymentGuideHtml, vi);
            if (!guide.text.isEmpty()) {
                content.addView(buildHtmlNoticeCard(
                        activity, scheme, TdtuM3eStrings.get("tuition_payment_guide_title"), guide, callbacks),
                        M3eComponents.marginLp(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                0, 0, 0, M3eComponents.dp(activity, 18)));
            }
        }

        int batchCount = state.batches != null ? state.batches.size() : 0;
        content.addView(sectionHeader(
                activity, scheme,
                TdtuM3eStrings.get("tuition_payment_batches_title"),
                batchCount > 0 ? String.valueOf(batchCount) : null));
        if (batchCount > 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            for (PaymentBatchItem batch : state.batches) {
                LinearLayout row = M3eComponents.hRow(activity);
                row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                        M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
                LinearLayout left = M3eComponents.col(activity);
                String title = !batch.comment.isEmpty() ? batch.comment : batch.invoiceType;
                left.addView(M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                String dates = (!batch.startDate.isEmpty() || !batch.endDate.isEmpty())
                        ? ((!batch.startDate.isEmpty() ? batch.startDate : "—") + " – "
                                + (!batch.endDate.isEmpty() ? batch.endDate : "—"))
                        : "";
                String meta = joinMeta(
                        !batch.comment.isEmpty() ? batch.invoiceType : "",
                        dates,
                        batch.status);
                if (!meta.isEmpty()) {
                    left.addView(M3eTypography.tabularText(activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                }
                row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(M3eTypography.tabularText(activity, formatVnd(batch.amount),
                        M3eTypography.Role.TITLE_SMALL, scheme.primary),
                        M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                M3eComponents.dp(activity, 8), 0, 0, 0));
                list.addRow(row, null);
            }
            content.addView(list, M3eComponents.matchWrap());
        } else {
            content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("tuition_empty_batches")));
        }
    }

    private void renderAccountLedgerTab(
            Activity activity,
            M3eColorScheme scheme,
            LinearLayout content,
            TuitionViewState state,
            final Callbacks callbacks
    ) {
        if (isEmpty(state.ledger)) {
            if (!state.ledgerError.isEmpty()) {
                content.addView(M3eScreenKit.buildErrorCard(activity, scheme, state.ledgerError,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                callbacks.onRetry();
                            }
                        }));
            } else {
                content.addView(M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("ledger_empty")));
            }
            return;
        }
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        for (AccountTxItem tx : state.ledger) {
            LinearLayout row = M3eComponents.hRow(activity);
            row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
            LinearLayout left = M3eComponents.col(activity);
            left.addView(M3eTypography.text(
                    activity, !tx.content.isEmpty() ? tx.content : tx.type,
                    M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
            left.addView(M3eTypography.tabularText(
                    activity, tx.timeStr, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout right = M3eComponents.col(activity);
            right.setGravity(Gravity.END);
            int amtColor = tx.amount < 0 ? scheme.error : scheme.secondary;
            String sign = tx.amount > 0 ? "+" : "";
            TextView amtTv = M3eTypography.tabularText(
                    activity, sign + formatVnd(tx.amount), M3eTypography.Role.TITLE_SMALL, amtColor);
            amtTv.setGravity(Gravity.END);
            right.addView(amtTv);
            TextView balTv = M3eTypography.tabularText(
                    activity, TdtuM3eStrings.get("ledger_balance") + ": " + formatVnd(tx.balance),
                    M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            balTv.setGravity(Gravity.END);
            right.addView(balTv);
            row.addView(right, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, 10), 0, 0, 0));
            list.addRow(row, null);
        }
        content.addView(list, M3eComponents.matchWrap());
    }

    private View buildHtmlNoticeCard(
            Activity activity,
            M3eColorScheme scheme,
            String title,
            final LocalizedHtmlNotice notice,
            final Callbacks callbacks
    ) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainerHigh, 20f));

        LinearLayout hdr = M3eComponents.hRow(activity);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.INFO, 18f, scheme.primary));
        hdr.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                0, 0, M3eComponents.dp(activity, 8), 0));
        hdr.addView(M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
        card.addView(hdr, M3eComponents.matchWrap());

        if (!notice.text.isEmpty()) {
            card.addView(M3eTypography.text(activity, notice.text,
                    M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant),
                    M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, M3eComponents.dp(activity, 8), 0, 0));
        }
        if (!notice.portalUrl.isEmpty()) {
            TextView btn = M3eScreenKit.createPillButton(
                    activity,
                    TdtuM3eStrings.get("tuition_open_portal"),
                    scheme.secondaryContainer,
                    scheme.onSecondaryContainer,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callbacks.onOpenPortalUrl(notice.portalUrl);
                        }
                    });
            card.addView(btn, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(activity, 12), 0, 0));
        }
        return card;
    }

    private void addMoneyRow(
            Activity activity,
            M3eColorScheme scheme,
            M3eComponents.SegmentedListContainer list,
            String label,
            String value,
            int valueColor,
            boolean emphasize
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
        row.addView(M3eTypography.text(
                activity, label,
                emphasize ? M3eTypography.Role.TITLE_SMALL : M3eTypography.Role.BODY_MEDIUM,
                emphasize ? scheme.onSurface : scheme.onSurfaceVariant),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(M3eTypography.tabularText(
                activity, value,
                emphasize ? M3eTypography.Role.TITLE_MEDIUM : M3eTypography.Role.TITLE_SMALL,
                valueColor),
                M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        M3eComponents.dp(activity, 10), 0, 0, 0));
        list.addRow(row, null);
    }

    private View sectionHeader(Activity activity, M3eColorScheme scheme, String title, String badge) {
        LinearLayout row = M3eComponents.hRow(activity);
        TextView tv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_MEDIUM, scheme.onBackground);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (badge != null && !badge.isEmpty()) {
            row.addView(statusPill(activity, badge, scheme.surfaceContainerHighest, scheme.onSurfaceVariant),
                    M3eComponents.marginLp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            M3eComponents.dp(activity, 8), 0, 0, 0));
        }
        row.setLayoutParams(M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 10)));
        return row;
    }

    private View statCol(Activity activity, String label, String value, int fg) {
        LinearLayout col = M3eComponents.col(activity);
        col.addView(M3eTypography.text(activity, label, M3eTypography.Role.LABEL_SMALL,
                M3eColorScheme.withAlpha(fg, 195)));
        col.addView(M3eTypography.tabularText(activity, value, M3eTypography.Role.TITLE_MEDIUM, fg));
        return col;
    }

    private View statusPill(Activity activity, String text, int bg, int fg) {
        TextView tv = M3eTypography.text(activity, text, M3eTypography.Role.LABEL_SMALL, fg);
        tv.setPadding(M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4));
        tv.setBackground(M3eShapes.pill(bg));
        return tv;
    }

    private static boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    private static String formatVnd(double amount) {
        long rounded = Math.round(amount);
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("vi", "VN"));
        return nf.format(rounded) + " đ";
    }

    private static String formatScore(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.01) {
            return String.valueOf(Math.round(score));
        }
        return String.format(Locale.US, "%.1f", score);
    }

    private static String joinMeta(String... parts) {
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
}
