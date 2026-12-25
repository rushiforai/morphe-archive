package me.toidicakhia.extension.tdtu.m3e.screens;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.AccountTxItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentBatchItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionDetailItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionPaymentsData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionSummaryData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.UnbilledCourseItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Tuition and account ledger sub-screen. */
final class M3eCampusTuition {
    private final M3eCampusScreen self;

    M3eCampusTuition(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 2: Tuition & Account Ledger
    // -------------------------------------------------------------------------

    void renderTuition() {
        if (self.subContainer == null) {
            return;
        }
        self.subContainer.setBackgroundColor(self.scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = self.uiBuilders.createSubScrollContent(
                TdtuM3eStrings.get("tuition_title"),
                self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadTuitionData(true);
                            }
                        })
        );

        boolean showingFullError;
        if (self.tuitionTab == 0) {
            showingFullError = self.tuitionSummary == null && !self.tuitionError.isEmpty();
        } else if (self.tuitionTab == 1) {
            showingFullError = self.tuitionReceipts.isEmpty()
                    && self.tuitionPaymentBatches.isEmpty()
                    && self.tuitionPaymentGuideHtml.isEmpty()
                    && !self.tuitionError.isEmpty();
        } else {
            showingFullError = self.accountLedger.isEmpty() && !self.ledgerError.isEmpty();
        }
        String activeStaleError = (self.tuitionTab == 2) ? self.ledgerStaleError : self.tuitionStaleError;
        if (!activeStaleError.isEmpty() && !showingFullError) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    self.activity, self.scheme, activeStaleError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadTuitionData(true);
                        }
                    });
            if (banner != null) {
                content.addView(banner, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, 0, 0, M3eComponents.dp(self.activity, 12)));
            }
        }

        M3eTuitionRenderer.TuitionViewState state = new M3eTuitionRenderer.TuitionViewState(
                self.tuitionTab,
                self.loadingTuition,
                self.tuitionError,
                self.ledgerError,
                self.selectedTuitionTerm,
                self.tuitionSummary,
                self.tuitionDetails,
                self.tuitionUnbilled,
                self.tuitionReceipts,
                self.tuitionPaymentGuideHtml,
                self.tuitionPaymentBatches,
                self.accountLedger
        );
        self.tuitionRenderer.render(self.activity, self.scheme, content, vi, state, new M3eTuitionRenderer.Callbacks() {
            @Override
            public void onTabChanged(int tab) {
                self.tuitionTab = tab;
                self.savedSubScrollY = 0;
                renderTuition();
            }

            @Override
            public void onPickTerm() {
                openTuitionTermPicker();
            }

            @Override
            public void onRetry() {
                loadTuitionData(true);
            }

            @Override
            public void onCopyText(String text, String label) {
                self.uiBuilders.copyText(label, text);
            }

            @Override
            public void onOpenPortalUrl(String url) {
                self.openPortalWebView(TdtuM3eStrings.get("tuition_title"), url);
            }
        });
    }

    void loadTuitionData(final boolean force) {
        if (self.loadingTuition && !force) {
            return;
        }
        final int acctGen = self.dataGeneration;
        final int tGen = ++self.tuitionGen;
        self.loadingTuition = true;
        self.tuitionError = "";
        self.ledgerError = "";
        self.tuitionStaleError = "";
        self.ledgerStaleError = "";
        final boolean[] toastShown = new boolean[]{false};
        if (self.mode == M3eCampusScreen.MODE_TUITION && self.tuitionSummary == null && self.accountLedger.isEmpty()) {
            renderTuition();
        }
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(self.activity);
        client.getAccountLedger(force, new TdtuM3eApiClient.Callback<ApiResult<List<AccountTxItem>>>() {
            @Override
            public void onResult(ApiResult<List<AccountTxItem>> result) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (result != null && result.ok && result.data != null) {
                    self.accountLedger = new ArrayList<>(result.data);
                    self.ledgerError = "";
                    recordTuitionStale(result, force, toastShown, true);
                } else if (result != null && result.unauthorized401) {
                    self.ledgerError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    self.ledgerError = (result != null && !result.errorMessage.isEmpty())
                            ? result.errorMessage : TdtuM3eStrings.get("error_generic");
                }
                if (self.mode == M3eCampusScreen.MODE_TUITION) {
                    self.scheduleTuitionRender();
                }
            }
        });
        client.getTuitionTerms(force, new TdtuM3eApiClient.Callback<ApiResult<List<TermData>>>() {
            @Override
            public void onResult(ApiResult<List<TermData>> result) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (result == null || !result.ok || result.data == null || result.data.isEmpty()) {
                    self.loadingTuition = false;
                    boolean hasCached = self.tuitionSummary != null
                            || !self.tuitionDetails.isEmpty()
                            || !self.tuitionReceipts.isEmpty()
                            || !self.tuitionUnbilled.isEmpty()
                            || !self.tuitionPaymentBatches.isEmpty()
                            || !self.tuitionPaymentGuideHtml.isEmpty()
                            || !self.accountLedger.isEmpty();
                    if (result != null && result.unauthorized401) {
                        self.handleUnauthorized();
                        self.tuitionError = TdtuM3eStrings.get("error_unauthorized");
                    } else if (result != null && !result.ok) {
                        self.tuitionError = !result.errorMessage.isEmpty()
                                ? result.errorMessage : TdtuM3eStrings.get("error_generic");
                        if (force && hasCached && self.mode == M3eCampusScreen.MODE_TUITION && !toastShown[0] && self.hostActions != null) {
                            toastShown[0] = true;
                            self.hostActions.showToast(self.tuitionError);
                        }
                    } else {
                        self.tuitionError = TdtuM3eStrings.get("tuition_empty_summary");
                    }
                    if (self.mode == M3eCampusScreen.MODE_TUITION) {
                        self.scheduleTuitionRender();
                    }
                    return;
                }
                recordTuitionStale(result, force, toastShown);
                self.tuitionTerms = new ArrayList<>(result.data);
                if (self.selectedTuitionTerm == null) {
                    self.selectedTuitionTerm = M3eScreenKit.pickActiveTerm(self.tuitionTerms);
                }
                loadSelectedTuitionTerm(force, acctGen, tGen, toastShown);
            }
        });
    }

    private void recordTuitionCallError(
            ApiResult<?> r,
            boolean[] hadError,
            boolean[] unauthorizedSeen,
            String[] firstError
    ) {
        hadError[0] = true;
        if (r != null && r.unauthorized401) {
            if (!unauthorizedSeen[0]) {
                unauthorizedSeen[0] = true;
                self.handleUnauthorized();
            }
            if (firstError[0].isEmpty()) {
                firstError[0] = TdtuM3eStrings.get("error_unauthorized");
            }
        } else if (firstError[0].isEmpty()) {
            firstError[0] = (r != null && !r.errorMessage.isEmpty())
                    ? r.errorMessage : TdtuM3eStrings.get("error_generic");
        }
    }

    private void recordTuitionStale(ApiResult<?> r, boolean force, boolean[] toastShown) {
        recordTuitionStale(r, force, toastShown, false);
    }

    private void recordTuitionStale(ApiResult<?> r, boolean force, boolean[] toastShown, boolean isLedger) {
        if (r != null && r.isStaleFallback()) {
            if (isLedger) {
                self.ledgerStaleError = r.staleError;
            } else {
                self.tuitionStaleError = r.staleError;
            }
            if (force && !toastShown[0] && self.mode == M3eCampusScreen.MODE_TUITION && self.hostActions != null) {
                toastShown[0] = true;
                self.hostActions.showToast(r.staleError);
            }
        }
    }

    private void loadSelectedTuitionTerm(
            final boolean force, final int acctGen, final int tGen, final boolean[] toastShown
    ) {
        if (self.selectedTuitionTerm == null) {
            self.loadingTuition = false;
            return;
        }
        final String termId = self.selectedTuitionTerm.termId;
        final TdtuM3eModels.TermPeriodInfo period = TdtuM3eModels.parseTermPeriod(self.selectedTuitionTerm);
        final String hocKy = period.part > 0 ? String.valueOf(period.part) : "";
        final String year = self.selectedTuitionTerm.year;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(self.activity);
        final int[] remaining = new int[]{5};
        final boolean[] slotDone = new boolean[5];
        final boolean[] hadError = new boolean[]{false};
        final boolean[] unauthorizedSeen = new boolean[]{false};
        final String[] firstError = new String[]{""};
        final Runnable finishCheck = new Runnable() {
            @Override
            public void run() {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (remaining[0] <= 0) {
                    self.loadingTuition = false;
                    if (hadError[0]) {
                        boolean hasAnyData = self.tuitionSummary != null
                                || !self.tuitionDetails.isEmpty()
                                || !self.tuitionUnbilled.isEmpty()
                                || !self.tuitionReceipts.isEmpty()
                                || !self.tuitionPaymentBatches.isEmpty();
                        if (!hasAnyData) {
                            self.tuitionError = firstError[0];
                        } else if (force && !unauthorizedSeen[0] && !toastShown[0]
                                && self.mode == M3eCampusScreen.MODE_TUITION && self.hostActions != null) {
                            toastShown[0] = true;
                            self.hostActions.showToast(firstError[0]);
                        }
                    }
                }
                if (self.mode == M3eCampusScreen.MODE_TUITION) {
                    self.scheduleTuitionRender();
                }
            }
        };
        client.getTuitionSummary(termId, force, new TdtuM3eApiClient.Callback<ApiResult<TuitionSummaryData>>() {
            @Override
            public void onResult(ApiResult<TuitionSummaryData> r) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (r != null && r.ok) {
                    self.tuitionSummary = r.data;
                    recordTuitionStale(r, force, toastShown);
                } else {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(0, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionDetails(termId, force, new TdtuM3eApiClient.Callback<ApiResult<List<TuitionDetailItem>>>() {
            @Override
            public void onResult(ApiResult<List<TuitionDetailItem>> r) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.tuitionDetails = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(1, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionPaymentsBundle(termId, force, new TdtuM3eApiClient.Callback<ApiResult<TuitionPaymentsData>>() {
            @Override
            public void onResult(ApiResult<TuitionPaymentsData> r) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.tuitionReceipts = new ArrayList<>(r.data.receipts);
                    self.tuitionPaymentGuideHtml = r.data.paymentGuideHtml;
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(2, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionUnbilled(termId, hocKy, year, force, new TdtuM3eApiClient.Callback<ApiResult<List<UnbilledCourseItem>>>() {
            @Override
            public void onResult(ApiResult<List<UnbilledCourseItem>> r) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.tuitionUnbilled = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(3, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionPaymentBatches(termId, year, force, new TdtuM3eApiClient.Callback<ApiResult<List<PaymentBatchItem>>>() {
            @Override
            public void onResult(ApiResult<List<PaymentBatchItem>> r) {
                if (acctGen != self.dataGeneration || tGen != self.tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.tuitionPaymentBatches = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(4, slotDone, remaining, r, finishCheck);
            }
        });
    }

    private static void markTuitionSlotDone(
            int slot,
            boolean[] slotDone,
            int[] remaining,
            ApiResult<?> r,
            Runnable finishCheck
    ) {
        if (!slotDone[slot]) {
            slotDone[slot] = true;
            remaining[0]--;
        }
        finishCheck.run();
    }

    private void openTuitionTermPicker() {
        if (self.tuitionTerms.isEmpty()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        for (TermData t : self.tuitionTerms) {
            opts.add(new M3eComponents.SheetOption(t.termId, M3eCampusUi.localizeTermLabel(t.displayName, vi), t.year));
        }
        String current = self.selectedTuitionTerm != null ? self.selectedTuitionTerm.termId : "";
        M3eComponents.showM3eOptionSheet(
                self.activity, self.scheme, TdtuM3eStrings.get("tuition_term_picker"), opts, current,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        for (TermData t : self.tuitionTerms) {
                            if (t.termId.equals(option.value)) {
                                self.selectedTuitionTerm = t;
                                self.tuitionSummary = null;
                                self.tuitionDetails.clear();
                                self.tuitionUnbilled.clear();
                                self.tuitionReceipts.clear();
                                self.tuitionPaymentGuideHtml = "";
                                self.tuitionPaymentBatches.clear();
                                self.tuitionError = "";
                                self.tuitionStaleError = "";
                                final int acctGen = self.dataGeneration;
                                final int tGen = ++self.tuitionGen;
                                self.loadingTuition = true;
                                renderTuition();
                                loadSelectedTuitionTerm(true, acctGen, tGen, new boolean[]{false});
                                break;
                            }
                        }
                    }
                }
        );
    }
}
