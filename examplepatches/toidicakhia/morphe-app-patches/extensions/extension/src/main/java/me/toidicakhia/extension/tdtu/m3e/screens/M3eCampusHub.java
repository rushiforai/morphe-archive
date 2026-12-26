package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.concurrent.CountDownLatch;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Campus hub view. */
final class M3eCampusHub {
    final M3eCampusScreen self;

    M3eCampusHub(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // HUB VIEW (Asymmetric MD3E layout)
    // -------------------------------------------------------------------------

    void renderHub() {
        if (self.hubContent == null || self.hubScroll == null) {
            return;
        }
        self.hubScroll.setBackgroundColor(self.scheme.background);
        self.hubContent.removeAllViews();
        self.applyHubPadding();

        boolean vi = TdtuM3eStrings.isVietnamese();
        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean land = M3eComponents.isCompactLandscape(self.activity);
        self.lastCompactLandscape = land;

        // Header row
        LinearLayout header = M3eComponents.hRow(self.activity);
        TextView title = M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("nav_me"),
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_LARGE,
                self.scheme.onBackground
        );
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(self.uiBuilders.createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (loggedIn) {
                            self.preloadHubData(true);
                        }
                        if (self.hostActions != null) {
                            self.hostActions.showToast(TdtuM3eStrings.get("refreshing"));
                        }
                    }
                }));
        self.hubContent.addView(header, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, land ? 8 : 14)));

        // Oversized Hero Student ID Wallet Pass card (HERO 32dp, primaryContainer)
        View heroCard = buildHubIdHeroCard(vi, loggedIn);

        // Asymmetric 50/50 colorful expressive bento pair: Tuition + DRL
        LinearLayout bentoRow = M3eComponents.hRow(self.activity);
        bentoRow.setBaselineAligned(false);
        bentoRow.setGravity(Gravity.TOP);
        View tuitionCard = buildHubTuitionCard(vi, loggedIn);
        View drlCard = buildHubDrlCard(vi, loggedIn);
        bentoRow.addView(tuitionCard,
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bentoRow.addView(M3eComponents.hSpacer(self.activity, land ? 10 : 12));
        bentoRow.addView(drlCard,
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Section heading: Tiện ích sinh viên / Campus Hub
        TextView toolsHeader = M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("campus_title"),
                M3eTypography.Role.TITLE_MEDIUM,
                self.scheme.onBackground
        );

        // Segmented Academic Tools list (24dp/6dp, 2dp gap)
        M3eComponents.SegmentedListContainer tools =
                new M3eComponents.SegmentedListContainer(self.activity, self.scheme);

        tools.addRow(buildToolRow(
                M3eIcons.Icon.PERSON,
                TdtuM3eStrings.get("campus_tile_profile"),
                TdtuM3eStrings.get("campus_tile_profile_sub"),
                self.scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openFullProfile();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("campus_tile_moodle"),
                TdtuM3eStrings.get("campus_tile_moodle_sub"),
                self.scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openSkills();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.DOCUMENT,
                TdtuM3eStrings.get("campus_tile_handbook"),
                TdtuM3eStrings.get("campus_tile_handbook_sub"),
                self.scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openHandbook();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.SHIELD,
                TdtuM3eStrings.get("campus_tile_regulations"),
                TdtuM3eStrings.get("campus_tile_regulations_sub"),
                self.scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.handbookView.openRegulations();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.SPARKLE,
                vi ? "Đề cương môn học" : "Course Syllabus",
                "decuongmonhoc.tdtu.edu.vn",
                self.scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openPortalWebView(vi ? "Đề cương môn học" : "Course Syllabus", M3eCampusScreen.URL_SYLLABUS);
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.EXPLORE,
                vi ? "Tham quan 360°" : "360° Campus Tour",
                "360.tdtu.edu.vn",
                self.scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openPortalWebView(vi ? "Tham quan 360°" : "360° Campus Tour", M3eCampusScreen.URL_TOUR_360);
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.STAR,
                "TDTU Discovery",
                "discovery.tdtu.edu.vn",
                self.scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openPortalWebView("TDTU Discovery", M3eCampusScreen.URL_DISCOVERY);
            }
        });

        // Section heading: Cài đặt & Ứng dụng / Settings & App
        TextView settingsHeader = M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("me_section_settings"),
                M3eTypography.Role.TITLE_MEDIUM,
                self.scheme.onBackground
        );

        M3eComponents.SegmentedListContainer settings =
                new M3eComponents.SegmentedListContainer(self.activity, self.scheme);

        settings.addRow(buildToolRow(
                M3eIcons.Icon.TUNE,
                "TDTU Patches",
                TdtuM3eStrings.get("me_patches_sub"),
                self.scheme.onSurface,
                self.scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (self.hostActions != null) {
                    self.hostActions.openPatchesSheet();
                }
            }
        });

        settings.addRow(buildToolRow(
                M3eIcons.Icon.CLASSIC_APP,
                TdtuM3eStrings.get("me_switch_classic"),
                TdtuM3eStrings.get("me_switch_classic_sub"),
                self.scheme.onSurface,
                self.scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (self.hostActions != null) {
                    self.hostActions.openClassicFlutter();
                }
            }
        });

        settings.addRow(buildToolRow(
                M3eIcons.Icon.REFRESH,
                TdtuM3eStrings.get("me_refresh_all"),
                TdtuM3eStrings.get("me_clear_cache_sub"),
                self.scheme.onSurface,
                self.scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (self.hostActions != null) {
                    self.hostActions.refreshAll();
                    self.hostActions.showToast(TdtuM3eStrings.get("refreshing"));
                }
            }
        });

        if (loggedIn) {
            settings.addRow(buildToolRow(
                    M3eIcons.Icon.LOGOUT,
                    TdtuM3eStrings.get("logout_action"),
                    TdtuM3eStrings.get("me_logout_sub"),
                    self.scheme.error,
                    self.scheme.error
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSignOutConfirmation();
                }
            });
        } else {
            settings.addRow(buildToolRow(
                    M3eIcons.Icon.PERSON,
                    TdtuM3eStrings.get("today_guest_sign_in"),
                    TdtuM3eStrings.get("login_required_sub"),
                    self.scheme.primary,
                    self.scheme.primary
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (self.hostActions != null) {
                        self.hostActions.openLogin();
                    }
                }
            });
        }

        if (land) {
            // 2-column landscape Me hub: 0.95f Profile/ID left, 1.05f Utilities/Services right (12dp gap)
            int gap = M3eComponents.dp(self.activity, 12);
            LinearLayout twoCol = M3eComponents.hRow(self.activity);
            twoCol.setBaselineAligned(false);
            twoCol.setGravity(Gravity.TOP);

            LinearLayout leftCol = M3eComponents.col(self.activity);
            leftCol.addView(heroCard, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 12)));
            leftCol.addView(bentoRow, M3eComponents.matchWrap());
            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.95f);
            leftLp.rightMargin = gap / 2;
            twoCol.addView(leftCol, leftLp);

            LinearLayout rightCol = M3eComponents.col(self.activity);
            rightCol.addView(toolsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, 8)));
            rightCol.addView(tools, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 16)));
            rightCol.addView(settingsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, 8)));
            rightCol.addView(settings, M3eComponents.matchWrap());
            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.05f);
            rightLp.leftMargin = gap - gap / 2;
            twoCol.addView(rightCol, rightLp);

            self.hubContent.addView(twoCol, M3eComponents.matchWrap());
        } else {
            self.hubContent.addView(heroCard, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 12)));
            self.hubContent.addView(bentoRow, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 20)));
            self.hubContent.addView(toolsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, 10)));
            self.hubContent.addView(tools, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 20)));
            self.hubContent.addView(settingsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(self.activity, 4), 0, 0, M3eComponents.dp(self.activity, 10)));
            self.hubContent.addView(settings, M3eComponents.matchWrap());
        }

        // Subtle version footer
        TextView footer = M3eTypography.text(
                self.activity,
                "TDTU Student v" + M3eScreenKit.readAppVersion(self.activity),
                M3eTypography.Role.BODY_SMALL,
                self.scheme.onSurfaceVariant
        );
        footer.setGravity(Gravity.CENTER);
        self.hubContent.addView(footer, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(self.activity, land ? 14 : 20), 0, 0));
    }

    private View buildHubIdHeroCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(self.activity);
        LinearLayout card = M3eComponents.col(self.activity);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 30)),
                M3eShapes.segmentedDrawable(self.activity, M3eShapes.SegPos.HERO, self.scheme.primaryContainer, Color.TRANSPARENT, 0f),
                M3eShapes.segmentedDrawable(self.activity, M3eShapes.SegPos.HERO, Color.WHITE, Color.TRANSPARENT, 0f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        int pad = M3eComponents.dp(self.activity, land ? 14 : 20);
        card.setPadding(pad, pad, pad, pad);
        M3eMotion.attachSpringPress(card, 0.97f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openStudentIdPass();
            }
        });

        LinearLayout top = M3eComponents.hRow(self.activity);
        boolean hasPhoto = M3eClassicStudentIdCard.shouldShowHubAvatar(
                loggedIn,
                self.avatarBitmap != null && !self.avatarBitmap.isRecycled(),
                TdtuRuntimeConfig.m3eMaskMeAvatar
        );
        M3eShapes.ExpressiveShapeView portrait = new M3eShapes.ExpressiveShapeView(
                self.activity,
                hasPhoto ? M3eShapes.ShapeType.SQUIRCLE : M3eShapes.ShapeType.COOKIE_9,
                self.scheme.primary
        );
        if (hasPhoto) {
            portrait.setBitmap(self.avatarBitmap);
            portrait.setStroke(M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 64), 1f);
        } else if (loggedIn) {
            portrait.setLabel(self.uiBuilders.resolveInitials(), self.scheme.onPrimary, 20f);
        } else {
            portrait.setIcon(M3eIcons.get(self.activity, M3eIcons.Icon.BARCODE, 28f, self.scheme.onPrimary), 0.50f);
        }
        int portraitSz = M3eComponents.dp(self.activity, land ? 52 : 64);
        top.addView(portrait, M3eComponents.marginLp(
                portraitSz, portraitSz,
                0, 0, M3eComponents.dp(self.activity, land ? 12 : 14), 0));

        LinearLayout info = M3eComponents.col(self.activity);
        TextView titleTv = M3eTypography.text(
                self.activity,
                loggedIn ? self.uiBuilders.resolveDisplayName(vi) : TdtuM3eStrings.get("campus_tile_student_id"),
                M3eTypography.Role.TITLE_LARGE,
                self.scheme.onPrimaryContainer
        );
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(titleTv);

        String subLine = loggedIn
                ? (self.uiBuilders.resolveMssv().isEmpty()
                ? TdtuM3eStrings.get("campus_tile_student_id_sub")
                : self.uiBuilders.resolveMssv() + (self.profile != null && !self.profile.className.isEmpty()
                ? " · " + self.profile.className : ""))
                : TdtuM3eStrings.get("login_required_sub");
        TextView subTv = M3eTypography.tabularText(
                self.activity, subLine, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(self.scheme.onPrimaryContainer, 210));
        subTv.setMaxLines(2);
        info.addView(subTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(self.activity, 3), 0, 0));
        top.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(top, M3eComponents.matchWrap());

        // Bottom strip: mini crisp barcode preview on physical #FFFFFF + "Mở thẻ SV" pill
        LinearLayout bottom = M3eComponents.hRow(self.activity);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout barcodeStrip = new FrameLayout(self.activity);
        barcodeStrip.setBackground(M3eShapes.roundedRect(self.activity, M3eCampusScreen.PASS_BG, 14f));
        barcodeStrip.setPadding(
                M3eComponents.dp(self.activity, 8), M3eComponents.dp(self.activity, 6),
                M3eComponents.dp(self.activity, 8), M3eComponents.dp(self.activity, 6));
        M3eComponents.ExpressiveBarcodeView miniBarcode = new M3eComponents.ExpressiveBarcodeView(self.activity);
        miniBarcode.setShowLabel(false);
        String previewCode = (loggedIn && !self.uiBuilders.resolveMssv().isEmpty()) ? self.uiBuilders.resolveMssv() : "TDTU2025";
        miniBarcode.setValue(previewCode);
        barcodeStrip.addView(miniBarcode, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(self.activity, 34)));
        bottom.addView(barcodeStrip, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        bottom.addView(M3eComponents.hSpacer(self.activity, 12));

        TextView openPill = M3eTypography.text(
                self.activity,
                vi ? (loggedIn ? "Mở thẻ SV" : "Đăng nhập")
                        : (loggedIn ? "Open ID" : "Sign in"),
                M3eTypography.Role.LABEL_LARGE,
                self.scheme.onPrimary
        );
        openPill.setGravity(Gravity.CENTER);
        openPill.setMinimumHeight(M3eComponents.dp(self.activity, 48));
        openPill.setPadding(
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 10),
                M3eComponents.dp(self.activity, 18), M3eComponents.dp(self.activity, 10));
        openPill.setBackground(M3eShapes.pill(self.scheme.primary));
        bottom.addView(openPill, M3eComponents.wrapWrap());

        card.addView(bottom, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(self.activity, land ? 12 : 16), 0, 0));
        return card;
    }

    private View buildHubTuitionCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(self.activity);
        LinearLayout card = M3eComponents.col(self.activity);
        card.setMinimumHeight(M3eComponents.dp(self.activity, land ? 128 : 148));
        int pad = M3eComponents.dp(self.activity, land ? 12 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 30)),
                M3eShapes.roundedRect(self.activity, self.scheme.tertiaryContainer, 28f),
                M3eShapes.roundedRect(self.activity, Color.WHITE, 28f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openTuition();
            }
        });

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.activity, M3eShapes.ShapeType.ARCH, self.scheme.tertiary);
        badge.setIcon(M3eIcons.get(self.activity, M3eIcons.Icon.WALLET, 22f, self.scheme.onTertiary), 0.48f);
        card.addView(badge, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 48), M3eComponents.dp(self.activity, 48),
                0, 0, 0, M3eComponents.dp(self.activity, 14)));

        card.addView(M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("campus_tile_tuition"),
                M3eTypography.Role.TITLE_MEDIUM,
                self.scheme.onTertiaryContainer
        ));

        String value;
        if (!loggedIn) {
            value = TdtuM3eStrings.get("campus_tile_tuition_sub");
        } else if (self.tuitionSummary != null && self.tuitionSummary.hasRecord) {
            if (self.tuitionSummary.remainingAmount < -0.5) {
                value = TdtuM3eStrings.format("tuition_hub_credit_fmt", M3eCampusUi.formatVnd(Math.abs(self.tuitionSummary.remainingAmount)));
            } else if (Math.abs(self.tuitionSummary.remainingAmount) <= 0.5) {
                value = TdtuM3eStrings.get("tuition_status_paid");
            } else {
                value = M3eCampusUi.formatVnd(self.tuitionSummary.remainingAmount);
            }
        } else {
            value = TdtuM3eStrings.get("campus_tile_tuition_sub");
        }
        TextView valTv = M3eTypography.tabularText(
                self.activity, value, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(self.scheme.onTertiaryContainer, 215));
        valTv.setMaxLines(2);
        valTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(valTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(self.activity, 4), 0, 0));
        return card;
    }

    private View buildHubDrlCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(self.activity);
        LinearLayout card = M3eComponents.col(self.activity);
        card.setMinimumHeight(M3eComponents.dp(self.activity, land ? 128 : 148));
        int pad = M3eComponents.dp(self.activity, land ? 12 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 30)),
                M3eShapes.roundedRect(self.activity, self.scheme.secondaryContainer, 28f),
                M3eShapes.roundedRect(self.activity, Color.WHITE, 28f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                self.openDrl();
            }
        });

        LinearLayout top = M3eComponents.hRow(self.activity);
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.activity, M3eShapes.ShapeType.SUNNY, self.scheme.secondary);
        if (loggedIn && self.drlBundle != null) {
            badge.setLabel(M3eCampusUi.formatScore(self.drlBundle.totalScore), self.scheme.onSecondary, 16f);
        } else {
            badge.setIcon(M3eIcons.get(self.activity, M3eIcons.Icon.TROPHY, 22f, self.scheme.onSecondary), 0.48f);
        }
        top.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(self.activity, 52), M3eComponents.dp(self.activity, 52)));
        card.addView(top, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(self.activity, 10)));

        card.addView(M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("campus_tile_drl"),
                M3eTypography.Role.TITLE_MEDIUM,
                self.scheme.onSecondaryContainer
        ));

        String sub;
        if (loggedIn && self.drlBundle != null) {
            String rating = M3eDrlRenderer.resolveDrlRating(self.drlBundle, vi);
            sub = !rating.isEmpty()
                    ? rating
                    : M3eCampusUi.formatScore(self.drlBundle.totalScore) + " / 100";
        } else {
            sub = TdtuM3eStrings.get("campus_tile_drl_sub");
        }
        TextView subTv = M3eTypography.tabularText(
                self.activity, sub, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 215));
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(subTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(self.activity, 4), 0, 0));
        return card;
    }

    View buildToolRow(M3eIcons.Icon icon, String title, String subtitle, int iconTint) {
        return buildToolRow(icon, title, subtitle, self.scheme.onSurface, iconTint);
    }

    View buildToolRow(M3eIcons.Icon icon, String title, String subtitle, int titleColor, int iconTint) {
        LinearLayout row = M3eComponents.hRow(self.activity);
        row.setMinimumHeight(M3eComponents.dp(self.activity, 64));
        row.setPadding(
                M3eComponents.dp(self.activity, 16), M3eComponents.dp(self.activity, 12),
                M3eComponents.dp(self.activity, 14), M3eComponents.dp(self.activity, 12));

        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 22f, iconTint));
        row.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 22), M3eComponents.dp(self.activity, 22),
                0, 0, M3eComponents.dp(self.activity, 14), 0));

        LinearLayout textCol = M3eComponents.col(self.activity);
        textCol.addView(M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_SMALL, titleColor));
        textCol.addView(M3eTypography.text(self.activity, subtitle, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant),
                M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(self.activity, 2), 0, 0));
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chevron = new ImageView(self.activity);
        chevron.setImageDrawable(M3eIcons.get(self.activity, M3eIcons.Icon.CHEVRON_RIGHT, 20f, self.scheme.onSurfaceVariant));
        row.addView(chevron, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 20), M3eComponents.dp(self.activity, 20),
                M3eComponents.dp(self.activity, 8), 0, 0, 0));
        return row;
    }

    private void showSignOutConfirmation() {
        M3eComponents.showM3eConfirmSheet(
                self.activity,
                self.scheme,
                TdtuM3eStrings.get("logout_confirm_title"),
                TdtuM3eStrings.get("logout_confirm_msg"),
                TdtuM3eStrings.get("logout_action"),
                TdtuM3eStrings.get("cancel"),
                true,
                new Runnable() {
                    @Override
                    public void run() {
                        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance(self.activity);
                        CountDownLatch logoutSent = new CountDownLatch(1);
                        api.logout(result -> logoutSent.countDown());
                        try {
                            CookieManager cm = CookieManager.getInstance();
                            cm.removeAllCookies(null);
                            cm.flush();
                        } catch (Throwable ignored) {
                        }
                        if (self.portalWebView != null) {
                            try {
                                self.portalWebView.clearCache(true);
                                self.portalWebView.clearHistory();
                            } catch (Throwable ignored) {
                            }
                        }
                        try {
                            WebStorage.getInstance().deleteAllData();
                        } catch (Throwable ignored) {
                        }
                        self.resetForAccountChange();
                        if (self.accountCallback != null) {
                            self.accountCallback.onSignedOut(logoutSent);
                        }
                    }
                }
        );
    }
}
