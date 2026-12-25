package me.toidicakhia.extension.tdtu.m3e.screens;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DecisionData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlTermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.FamilyData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** DRL training score and full student profile sub-screens. */
final class M3eCampusProfile {
    private final M3eCampusScreen self;

    M3eCampusProfile(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 3: DRL Training Score
    // -------------------------------------------------------------------------

    void renderDrl() {
        if (self.subContainer == null) {
            return;
        }
        self.drlRenderer.cancelHeroAnimator();
        self.subContainer.setBackgroundColor(self.scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = self.uiBuilders.createSubScrollContent(
                TdtuM3eStrings.get("drl_title"),
                self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadDrlData(true);
                            }
                        })
        );
        final ScrollView drlScroll = (self.subContainer.getChildCount() > 0
                && self.subContainer.getChildAt(0) instanceof ScrollView)
                ? (ScrollView) self.subContainer.getChildAt(0) : null;

        if (!self.drlStaleError.isEmpty() && self.drlBundle != null) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    self.activity, self.scheme, self.drlStaleError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadDrlData(true);
                        }
                    });
            if (banner != null) {
                content.addView(banner, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, 0, 0, M3eComponents.dp(self.activity, 12)));
            }
        }

        self.drlRenderer.render(
                self.activity,
                self.scheme,
                content,
                drlScroll,
                self.drlBundle,
                vi,
                self.loadingDrl,
                self.drlError,
                self.selectedDrlTerm,
                new Runnable() {
                    @Override
                    public void run() {
                        openDrlTermPicker();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        loadDrlData(true);
                    }
                }
        );
    }

    void loadDrlData(final boolean force) {
        if (self.loadingDrl && !force) {
            return;
        }
        final int acctGen = self.dataGeneration;
        final int dGen = ++self.drlGen;
        self.loadingDrl = true;
        self.drlError = "";
        self.drlStaleError = "";
        if (self.mode == M3eCampusScreen.MODE_DRL && self.drlBundle == null) {
            renderDrl();
        }
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(self.activity);
        client.getDrlBundle(self.selectedDrlTerm, force, new TdtuM3eApiClient.Callback<ApiResult<DrlBundle>>() {
            @Override
            public void onResult(ApiResult<DrlBundle> br) {
                if (acctGen != self.dataGeneration || dGen != self.drlGen) {
                    return;
                }
                self.loadingDrl = false;
                if (br != null && br.ok && br.data != null) {
                    self.drlTerms = new ArrayList<>(br.data.terms);
                    if (br.data.activeTerm != null) {
                        self.selectedDrlTerm = br.data.activeTerm;
                    }
                    self.drlBundle = br.data;
                    self.drlStaleError = br.isStaleFallback() ? br.staleError : "";
                    if (force && br.isStaleFallback() && self.mode == M3eCampusScreen.MODE_DRL && self.hostActions != null) {
                        self.hostActions.showToast(br.staleError);
                    }
                } else if (br != null && br.unauthorized401) {
                    self.handleUnauthorized();
                    self.drlError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    self.drlError = (br != null && !br.errorMessage.isEmpty())
                            ? br.errorMessage : TdtuM3eStrings.get("drl_empty");
                    if (force && self.drlBundle != null && self.mode == M3eCampusScreen.MODE_DRL && self.hostActions != null) {
                        self.hostActions.showToast(self.drlError);
                    }
                }
                if (self.mode == M3eCampusScreen.MODE_DRL) {
                    renderDrl();
                }
            }
        });
    }

    private void openDrlTermPicker() {
        if (self.drlTerms.isEmpty()) {
            return;
        }
        final boolean vi = TdtuM3eStrings.isVietnamese();
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        for (DrlTermData t : self.drlTerms) {
            opts.add(new M3eComponents.SheetOption(t.nhhk, t.displayLabel(vi), ""));
        }
        String current = self.selectedDrlTerm != null ? self.selectedDrlTerm.nhhk : "";
        M3eComponents.showM3eOptionSheet(
                self.activity, self.scheme, TdtuM3eStrings.get("drl_term_picker"), opts, current,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        for (DrlTermData t : self.drlTerms) {
                            if (t.nhhk.equals(option.value)) {
                                self.selectedDrlTerm = t;
                                self.drlBundle = null;
                                self.drlStaleError = "";
                                self.drlRenderer.resetAnimatedTerm();
                                self.drlRenderer.cancelHeroAnimator();
                                loadDrlData(true);
                                break;
                            }
                        }
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 4: Full Student Profile
    // -------------------------------------------------------------------------

    void renderFullProfile() {
        if (self.subContainer == null) {
            return;
        }
        self.subContainer.setBackgroundColor(self.scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = self.uiBuilders.createSubScrollContent(
                TdtuM3eStrings.get("profile_title"),
                self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadFullProfileData(true);
                            }
                        })
        );

        M3eComponents.ConnectedButtonGroup tabs = new M3eComponents.ConnectedButtonGroup(self.activity, self.scheme);
        tabs.setItems(new String[]{
                vi ? "Học vụ" : "Academic",
                vi ? "Cá nhân" : "Personal",
                vi ? "Gia đình" : "Family",
                vi ? "Quyết định" : "Decisions"
        });
        tabs.setSelectedIndex(self.profileTab, false);
        tabs.setOnSelectedListener(new M3eComponents.ConnectedButtonGroup.OnItemSelected() {
            @Override
            public void onSelected(int index, String label) {
                self.profileTab = index;
                renderFullProfile();
            }
        });
        content.addView(tabs, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(self.activity, 16)));

        if (self.profile == null && self.loadingProfile) {
            content.addView(self.uiBuilders.buildLoadingState());
            return;
        }
        if (self.profile == null) {
            if (!self.profileError.isEmpty()) {
                content.addView(self.uiBuilders.buildErrorState(self.profileError, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadFullProfileData(true);
                    }
                }));
            } else {
                content.addView(self.uiBuilders.buildEmptyState(TdtuM3eStrings.get("empty_data")));
            }
            return;
        }

        if (self.profileTab == 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
            addKvRow(list, TdtuM3eStrings.get("profile_mssv"), self.profile.mssv, true);
            addKvRow(list, TdtuM3eStrings.get("profile_class"), self.profile.className, true);
            addKvRow(list, TdtuM3eStrings.get("profile_faculty"), self.profile.faculty, false);
            addKvRow(list, TdtuM3eStrings.get("profile_major"), self.profile.major, false);
            addKvRow(list, TdtuM3eStrings.get("profile_specialization"), self.profile.specialization, false);
            addKvRow(list, TdtuM3eStrings.get("profile_system"), self.profile.educationSystem, false);
            addKvRow(list, TdtuM3eStrings.get("profile_cohort"), self.profile.cohortYear, true);
            content.addView(list, M3eComponents.matchWrap());

            if (self.profile.hasDualMajor()) {
                content.addView(self.uiBuilders.sectionHeading(TdtuM3eStrings.get("profile_section_dual_major")));
                M3eComponents.SegmentedListContainer dual = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
                addKvRow(dual, TdtuM3eStrings.get("profile_class"), self.profile.major2Class, true);
                addKvRow(dual, TdtuM3eStrings.get("profile_faculty"), self.profile.major2Faculty, false);
                addKvRow(dual, TdtuM3eStrings.get("profile_major"), self.profile.major2Name, false);
                content.addView(dual, M3eComponents.matchWrap());
            }
        } else if (self.profileTab == 1) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
            addKvRow(list, TdtuM3eStrings.get("profile_full_name"), self.profile.fullName, false);
            addKvRow(list, TdtuM3eStrings.get("profile_full_name_en"), self.profile.fullNameEn, false);
            addKvRow(list, TdtuM3eStrings.get("profile_dob"), self.profile.dob, true);
            addKvRow(list, TdtuM3eStrings.get("profile_gender"), self.profile.gender, false);
            addKvRow(list, TdtuM3eStrings.get("profile_cccd"), self.profile.cccd, true);
            addKvRow(list, TdtuM3eStrings.get("profile_email"), self.profile.email, false);
            addKvRow(list, TdtuM3eStrings.get("profile_personal_email"), self.profile.personalEmail, false);
            addKvRow(list, TdtuM3eStrings.get("profile_phone"), self.profile.phone, true);
            addKvRow(list, TdtuM3eStrings.get("profile_address"), self.profile.address, false);
            addKvRow(list, TdtuM3eStrings.get("profile_dorm"), self.profile.dormRoom, true);
            content.addView(list, M3eComponents.matchWrap());
        } else if (self.profileTab == 2) {
            List<FamilyData> fams = !self.familyList.isEmpty() ? self.familyList : self.profile.family;
            if (fams.isEmpty()) {
                content.addView(self.uiBuilders.buildEmptyState(TdtuM3eStrings.get("profile_empty_family")));
            } else {
                M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
                for (FamilyData f : fams) {
                    LinearLayout row = M3eComponents.col(self.activity);
                    row.setPadding(M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13),
                            M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13));
                    row.addView(M3eTypography.text(
                            self.activity, f.name + (!f.relation.isEmpty() ? " (" + f.relation + ")" : ""),
                            M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface));
                    StringBuilder sb = new StringBuilder();
                    if (!f.birthYear.isEmpty()) {
                        sb.append(TdtuM3eStrings.format("profile_family_birth_year", f.birthYear));
                    }
                    if (!f.job.isEmpty()) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(f.job);
                    }
                    if (!f.phone.isEmpty()) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(f.phone);
                    }
                    if (sb.length() > 0) {
                        row.addView(M3eTypography.tabularText(
                                self.activity, sb.toString(), M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant));
                    }
                    list.addRow(row, null);
                }
                content.addView(list, M3eComponents.matchWrap());
            }
        } else {
            List<DecisionData> decs = !self.decisionList.isEmpty() ? self.decisionList : self.profile.decisions;
            if (decs.isEmpty()) {
                content.addView(self.uiBuilders.buildEmptyState(TdtuM3eStrings.get("profile_empty_decisions")));
            } else {
                M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.activity, self.scheme);
                for (DecisionData d : decs) {
                    LinearLayout row = M3eComponents.col(self.activity);
                    row.setPadding(M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13),
                            M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13));
                    row.addView(M3eTypography.text(
                            self.activity, !d.title.isEmpty() ? d.title : d.code,
                            M3eTypography.Role.TITLE_SMALL, self.scheme.onSurface));
                    String meta = M3eCampusUi.joinMeta(d.code, d.date, d.term);
                    if (!meta.isEmpty()) {
                        row.addView(M3eTypography.tabularText(
                                self.activity, meta, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant));
                    }
                    if (!d.reason.isEmpty()) {
                        row.addView(M3eTypography.text(
                                self.activity, TdtuM3eStrings.format("profile_decision_reason", d.reason),
                                M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant));
                    }
                    list.addRow(row, null);
                }
                content.addView(list, M3eComponents.matchWrap());
            }
        }
    }

    void loadFullProfileData(boolean force) {
        self.loadProfile(force);
        final int gen = self.dataGeneration;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(self.activity);
        client.getFamily(force, new TdtuM3eApiClient.Callback<ApiResult<List<FamilyData>>>() {
            @Override
            public void onResult(ApiResult<List<FamilyData>> r) {
                if (gen != self.dataGeneration) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.familyList = new ArrayList<>(r.data);
                    if (self.mode == M3eCampusScreen.MODE_PROFILE) {
                        renderFullProfile();
                    }
                }
            }
        });
        client.getDecisions(force, new TdtuM3eApiClient.Callback<ApiResult<List<DecisionData>>>() {
            @Override
            public void onResult(ApiResult<List<DecisionData>> r) {
                if (gen != self.dataGeneration) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    self.decisionList = new ArrayList<>(r.data);
                    if (self.mode == M3eCampusScreen.MODE_PROFILE) {
                        renderFullProfile();
                    }
                }
            }
        });
    }

    private void addKvRow(M3eComponents.SegmentedListContainer list, String key, String val, boolean tabular) {
        if (val == null || val.trim().isEmpty()) {
            return;
        }
        String trimmed = val.trim();
        if (trimmed.length() > 24) {
            LinearLayout stack = M3eComponents.col(self.activity);
            stack.setPadding(M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 12),
                    M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 12));
            stack.addView(M3eTypography.text(self.activity, key, M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSurfaceVariant));
            TextView v = tabular
                    ? M3eTypography.tabularText(self.activity, trimmed, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface)
                    : M3eTypography.text(self.activity, trimmed, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface);
            v.setTypeface(M3eTypography.typeface(600));
            stack.addView(v, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(self.activity, 3), 0, 0));
            list.addRow(stack, null);
            return;
        }
        LinearLayout row = M3eComponents.hRow(self.activity);
        row.setPadding(M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13),
                M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 13));
        TextView k = M3eTypography.text(self.activity, key, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
        row.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.50f));
        TextView v = tabular
                ? M3eTypography.tabularText(self.activity, trimmed, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface)
                : M3eTypography.text(self.activity, trimmed, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurface);
        v.setTypeface(M3eTypography.typeface(600));
        v.setGravity(Gravity.END);
        row.addView(v, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.50f));
        list.addRow(row, null);
    }
}
