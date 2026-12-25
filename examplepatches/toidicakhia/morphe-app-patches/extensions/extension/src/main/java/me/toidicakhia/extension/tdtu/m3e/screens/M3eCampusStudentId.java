package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.QrPayload;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Digital student ID wallet pass sub-screen. */
final class M3eCampusStudentId {
    private final M3eCampusScreen self;

    M3eCampusStudentId(M3eCampusScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 1: Digital Student ID Wallet Pass (#FFFFFF protected card)
    // -------------------------------------------------------------------------

    void renderIdPass() {
        if (self.subContainer == null) {
            return;
        }
        self.qrCountdownView = null;
        self.subContainer.setBackgroundColor(self.scheme.background);

        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout content = self.uiBuilders.createSubScrollContent(
                TdtuM3eStrings.get("id_pass_title"),
                self.uiBuilders.createHeaderIconBtn(
                        M3eIcons.Icon.BRIGHTNESS,
                        TdtuM3eStrings.get("id_pass_brightness_hint"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                toggleBrightnessBoost();
                            }
                        }
                )
        );

        // Connected toggle: Barcode | Dynamic QR
        M3eComponents.ConnectedButtonGroup toggle = new M3eComponents.ConnectedButtonGroup(self.activity, self.scheme);
        toggle.setItems(
                Arrays.asList(
                        TdtuM3eStrings.get("id_pass_barcode_tab"),
                        vi ? "QR động" : "Dynamic QR"
                ),
                Arrays.asList(M3eIcons.Icon.BARCODE, M3eIcons.Icon.QR)
        );
        toggle.setSelectedIndex(self.idPassCodeMode, false);
        toggle.setOnSelectedListener(new M3eComponents.ConnectedButtonGroup.OnItemSelected() {
            @Override
            public void onSelected(int index, String label) {
                self.idPassCodeMode = index;
                if (index == 1) {
                    syncOrRefreshDynamicQr();
                } else {
                    stopQrTimer();
                }
                renderIdPass();
            }
        });
        content.addView(toggle, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(self.activity, 16)));

        M3eClassicStudentIdCard.CardFields fields = M3eClassicStudentIdCard.resolveCardFields(
                self.profile,
                self.uiBuilders.resolveDisplayName(vi),
                self.uiBuilders.resolveMssv(),
                self.uiBuilders.resolveInitials()
        );

        View optionalQrSlot = null;
        if (self.idPassCodeMode == 1) {
            LinearLayout qrSlot = M3eComponents.col(self.activity);

            FrameLayout qrWrap = new FrameLayout(self.activity);
            qrWrap.setBackgroundColor(M3eCampusScreen.PASS_BG);
            int qrSize = M3eComponents.dp(self.activity, 196);
            if (self.qrLoading) {
                M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(self.activity);
                loader.setColors(0xFFDBEAFE, M3eCampusScreen.PASS_ACCENT);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        M3eComponents.dp(self.activity, 56), M3eComponents.dp(self.activity, 56));
                lp.gravity = Gravity.CENTER;
                qrWrap.addView(loader, lp);
            } else if (self.qrPayload != null && !self.qrPayload.rawPayload.isEmpty()) {
                M3eComponents.ExpressiveQrView qrView = new M3eComponents.ExpressiveQrView(self.activity);
                qrView.setQuietZoneModules(3);
                qrView.setValue(self.qrPayload.rawPayload, true);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(qrSize, qrSize);
                lp.gravity = Gravity.CENTER;
                qrWrap.addView(qrView, lp);
            } else {
                TextView errTv = M3eTypography.text(
                        self.activity,
                        !self.qrError.isEmpty() ? self.qrError : TdtuM3eStrings.get("id_pass_qr_error"),
                        M3eTypography.Role.BODY_MEDIUM,
                        M3eCampusScreen.PASS_MUTED
                );
                errTv.setMinimumHeight(M3eComponents.dp(self.activity, 48));
                errTv.setPadding(M3eComponents.dp(self.activity, 12), M3eComponents.dp(self.activity, 8),
                        M3eComponents.dp(self.activity, 12), M3eComponents.dp(self.activity, 8));
                errTv.setGravity(Gravity.CENTER);
                errTv.setClickable(true);
                errTv.setFocusable(true);
                errTv.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(M3eCampusScreen.PASS_ACCENT, 28)),
                        null,
                        M3eShapes.roundedRect(self.activity, Color.WHITE, 16f)
                ));
                errTv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadDynamicQr();
                    }
                });
                qrWrap.addView(errTv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            }
            qrSlot.addView(qrWrap, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, qrSize,
                    0, 0, 0, M3eComponents.dp(self.activity, 12)));

            // Countdown + refresh row
            LinearLayout qrMeta = M3eComponents.hRow(self.activity);
            qrMeta.setGravity(Gravity.CENTER);
            TextView cdTv = M3eTypography.tabularText(
                    self.activity, formatQrCountdownLabel(vi), M3eTypography.Role.LABEL_MEDIUM, M3eCampusScreen.PASS_MUTED);
            self.qrCountdownView = cdTv;
            qrMeta.addView(cdTv, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, M3eComponents.dp(self.activity, 12), 0));
            TextView refreshBtn = M3eTypography.text(
                    self.activity, TdtuM3eStrings.get("id_pass_qr_refresh"), M3eTypography.Role.LABEL_LARGE, M3eCampusScreen.PASS_ACCENT);
            refreshBtn.setMinimumHeight(M3eComponents.dp(self.activity, 48));
            refreshBtn.setGravity(Gravity.CENTER);
            refreshBtn.setPadding(M3eComponents.dp(self.activity, 14), 0, M3eComponents.dp(self.activity, 14), 0);
            refreshBtn.setClickable(true);
            refreshBtn.setFocusable(true);
            refreshBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(M3eCampusScreen.PASS_ACCENT, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
            refreshBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadDynamicQr();
                }
            });
            qrMeta.addView(refreshBtn, M3eComponents.wrapWrap());
            qrSlot.addView(qrMeta, M3eComponents.matchWrap());

            optionalQrSlot = qrSlot;
        }

        android.util.DisplayMetrics dm = self.activity.getResources().getDisplayMetrics();
        int railPx = (M3eComponents.shouldUseNavigationRail(self.activity) && !self.isFullScreenSubScreen())
                ? M3eComponents.dp(self.activity, M3eNavigationRail.RAIL_WIDTH_DP)
                : 0;
        int containerW = (self.subContainer != null && self.subContainer.getWidth() > 0)
                ? self.subContainer.getWidth()
                : (dm.widthPixels - railPx);
        boolean isLandscape = dm.widthPixels > dm.heightPixels;
        int availableWidth = Math.max(0, containerW - M3eComponents.dp(self.activity, 32));
        int targetCardWidthPx = isLandscape
                ? Math.min(availableWidth, M3eComponents.dp(self.activity, 440))
                : availableWidth;

        // Classic pure #FFFFFF physical Student ID card (NEVER masked by Me-tab privacy toggle)
        LinearLayout passCard = M3eClassicStudentIdCard.buildClassicCard(
                self.activity, fields, self.avatarBitmap, optionalQrSlot, targetCardWidthPx);

        int cardWidth = isLandscape
                ? targetCardWidthPx
                : ViewGroup.LayoutParams.MATCH_PARENT;
        LinearLayout.LayoutParams cardLp = M3eComponents.marginLp(
                cardWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(self.activity, self.idPassCodeMode == 0 ? 10 : 16)
        );
        if (isLandscape) {
            cardLp.gravity = Gravity.CENTER_HORIZONTAL;
        }
        content.addView(passCard, cardLp);

        if (self.idPassCodeMode == 0) {
            TextView hint = M3eTypography.text(
                    self.activity,
                    TdtuM3eStrings.get("id_pass_offline_hint"),
                    M3eTypography.Role.LABEL_SMALL,
                    self.scheme.onSurfaceVariant
            );
            hint.setGravity(Gravity.CENTER);
            content.addView(hint, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(self.activity, 16)));
        }

        // Action row: Brightness boost + Copy MSSV
        LinearLayout utilRow = M3eComponents.hRow(self.activity);
        TextView brightBtn = self.uiBuilders.createPillBtn(
                self.brightnessBoosted
                        ? (vi ? "Độ sáng: Tối đa" : "Brightness: Max")
                        : (vi ? "Tăng độ sáng" : "Boost brightness"),
                self.brightnessBoosted ? self.scheme.tertiaryContainer : self.scheme.surfaceContainerHigh,
                self.brightnessBoosted ? self.scheme.onTertiaryContainer : self.scheme.onSurface,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleBrightnessBoost();
                    }
                }
        );
        utilRow.addView(brightBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        utilRow.addView(M3eComponents.hSpacer(self.activity, 10));
        TextView copyBtn = self.uiBuilders.createPillBtn(
                TdtuM3eStrings.get("id_pass_copy_mssv"),
                self.scheme.surfaceContainerHigh,
                self.scheme.onSurface,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        self.uiBuilders.copyText(self.uiBuilders.resolveMssv());
                    }
                }
        );
        utilRow.addView(copyBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(utilRow, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(self.activity, 12)));

        // Primary pill button: Quét QR điểm danh (Camera) -> Classic Flutter
        TextView scanBtn = self.uiBuilders.createPillBtn(
                vi ? "Quét QR điểm danh (Camera)" : "Scan Attendance QR (Camera)",
                self.scheme.primary,
                self.scheme.onPrimary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        restoreWindowBrightness();
                        if (self.hostActions != null) {
                            self.hostActions.openQrScanner();
                        }
                    }
                }
        );
        scanBtn.setMinimumHeight(M3eComponents.dp(self.activity, 54));
        content.addView(scanBtn, M3eComponents.matchWrap());
    }

    private String formatQrCountdownLabel(boolean vi) {
        if (self.qrPayload != null && self.qrCountdownSec > 0) {
            return vi ? ("Hết hạn sau " + self.qrCountdownSec + "s") : ("Refreshes in " + self.qrCountdownSec + "s");
        }
        return TdtuM3eStrings.get("id_pass_qr_refresh");
    }

    void loadDynamicQr() {
        if (self.qrLoading) {
            return;
        }
        final int gen = self.dataGeneration;
        final int qGen = ++self.qrGen;
        self.qrLoading = true;
        self.qrError = "";
        if (self.mode == M3eCampusScreen.MODE_ID_PASS) {
            renderIdPass();
        }
        TdtuM3eApiClient.getInstance(self.activity).getMyQr(new TdtuM3eApiClient.Callback<ApiResult<QrPayload>>() {
            @Override
            public void onResult(ApiResult<QrPayload> result) {
                if (gen != self.dataGeneration || qGen != self.qrGen) {
                    return;
                }
                self.qrLoading = false;
                if (result != null && result.ok && result.data != null && !result.data.rawPayload.isEmpty()) {
                    self.qrPayload = result.data;
                    self.qrGeneratedAtMs = System.currentTimeMillis();
                    self.qrCountdownSec = M3eCampusScreen.QR_TTL_SECONDS;
                    startQrTimer();
                } else if (result != null && result.unauthorized401) {
                    self.handleUnauthorized();
                    self.qrError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    self.qrError = (result != null && !result.errorMessage.isEmpty())
                            ? result.errorMessage : TdtuM3eStrings.get("id_pass_qr_error");
                }
                if (self.mode == M3eCampusScreen.MODE_ID_PASS) {
                    renderIdPass();
                }
            }
        });
    }

    private int computeRemainingQrSeconds() {
        if (self.qrPayload == null || self.qrGeneratedAtMs <= 0L) {
            return 0;
        }
        long elapsedSec = Math.max(0L, (System.currentTimeMillis() - self.qrGeneratedAtMs) / 1000L);
        long rem = M3eCampusScreen.QR_TTL_SECONDS - elapsedSec;
        return rem > 0L ? (int) rem : 0;
    }

    void syncOrRefreshDynamicQr() {
        if (self.qrLoading) {
            return;
        }
        int rem = computeRemainingQrSeconds();
        if (self.qrPayload == null || rem <= 0) {
            loadDynamicQr();
        } else {
            self.qrCountdownSec = rem;
            if (self.qrCountdownView != null) {
                self.qrCountdownView.setText(formatQrCountdownLabel(TdtuM3eStrings.isVietnamese()));
            }
            startQrTimer();
        }
    }

    private void startQrTimer() {
        stopQrTimer();
        self.qrTickRunnable = new Runnable() {
            @Override
            public void run() {
                if (self.mode != M3eCampusScreen.MODE_ID_PASS || self.idPassCodeMode != 1) {
                    return;
                }
                int rem = computeRemainingQrSeconds();
                self.qrCountdownSec = rem;
                if (rem > 0) {
                    if (self.qrCountdownView != null) {
                        self.qrCountdownView.setText(formatQrCountdownLabel(TdtuM3eStrings.isVietnamese()));
                    }
                    self.mainHandler.postDelayed(this, 1000L);
                } else {
                    loadDynamicQr();
                }
            }
        };
        self.mainHandler.postDelayed(self.qrTickRunnable, 1000L);
    }

    void stopQrTimer() {
        if (self.qrTickRunnable != null) {
            self.mainHandler.removeCallbacks(self.qrTickRunnable);
            self.qrTickRunnable = null;
        }
    }

    private void toggleBrightnessBoost() {
        if (self.brightnessBoosted) {
            restoreWindowBrightness();
        } else {
            self.brightnessBoosted = true;
            applyWindowBrightness(1.0f);
            if (self.hostActions != null) {
                self.hostActions.showToast(TdtuM3eStrings.get("id_pass_brightness_hint"));
            }
        }
        if (self.mode == M3eCampusScreen.MODE_ID_PASS) {
            renderIdPass();
        }
    }

    void applyWindowBrightness(float value) {
        try {
            Window w = self.activity.getWindow();
            if (w == null) {
                return;
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (self.savedBrightness == null) {
                self.savedBrightness = lp.screenBrightness;
            }
            lp.screenBrightness = value;
            w.setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    void restoreWindowBrightness() {
        if (self.savedBrightness != null) {
            try {
                Window w = self.activity.getWindow();
                if (w != null) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    lp.screenBrightness = self.savedBrightness;
                    w.setAttributes(lp);
                }
            } catch (Throwable ignored) {
            }
            self.savedBrightness = null;
        }
        self.brightnessBoosted = false;
    }
}
