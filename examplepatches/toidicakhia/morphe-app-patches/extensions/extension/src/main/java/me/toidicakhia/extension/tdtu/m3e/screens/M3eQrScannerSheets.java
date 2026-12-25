package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter;

/** Manual code entry and decoded-result bottom sheet. */
final class M3eQrScannerSheets {
    private final M3eQrScannerScreen self;

    M3eQrScannerSheets(M3eQrScannerScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Manual Code Entry & Decoded Result Bottom Sheet
    // -------------------------------------------------------------------------

    void showManualCodeInputSheet() {
        if (self.destroyed || self.uiHelpers.isActivityDead()) {
            return;
        }
        dismissActiveDialogQuietly();
        self.decodingPaused = true;
        self.overlayView.stopSweep();

        final AtomicBoolean handedOff = new AtomicBoolean(false);
        Dialog dialog = M3eComponents.showM3eTextInputSheet(
                self.activity,
                self.scheme,
                TdtuM3eStrings.get("qr_code_input_title"),
                TdtuM3eStrings.get("qr_code_input_hint"),
                "",
                TdtuM3eStrings.get("confirm"),
                TdtuM3eStrings.get("cancel"),
                value -> {
                    String trimmed = value != null ? value.trim() : "";
                    if (!trimmed.isEmpty()) {
                        handedOff.set(true);
                        self.mainHandler.post(() -> {
                            if (!self.destroyed && self.open && !self.uiHelpers.isActivityDead()) {
                                handleDecodedRawValue(trimmed);
                            }
                        });
                    }
                }
        );
        if (dialog == null) {
            resumeDecodingIfActive();
            return;
        }
        self.activeDialog = dialog;
        if (self.bridge != null) {
            self.bridge.onTrackDialog(dialog);
        }
        dialog.setOnDismissListener(d -> {
            if (self.activeDialog == d) {
                self.activeDialog = null;
            }
            if (!handedOff.get()) {
                resumeDecodingIfActive();
            }
        });
    }

    void handleDecodedRawValue(String rawValue) {
        if (self.destroyed || self.uiHelpers.isActivityDead()) {
            return;
        }
        self.resultActionGen++;
        M3eQrActionRouter.ParsedQr parsed = M3eQrActionRouter.classify(rawValue);
        showResultSheet(parsed);
    }

    private void showResultSheet(final M3eQrActionRouter.ParsedQr parsed) {
        if (self.destroyed || self.uiHelpers.isActivityDead() || parsed == null) {
            resumeDecodingIfActive();
            return;
        }
        dismissActiveDialogQuietly();
        self.decodingPaused = true;
        self.overlayView.stopSweep();

        final M3eColorScheme cs = self.scheme;
        final Dialog dialog = new Dialog(self.activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = M3eComponents.col(self.activity);
        root.setBackground(M3eShapes.asymmetricRect(self.activity, cs.surfaceContainerLow, 28f, 28f, 0f, 0f));
        int hPad = M3eComponents.dp(self.activity, 20);
        root.setPadding(hPad, M3eComponents.dp(self.activity, 10), hPad, M3eComponents.dp(self.activity, 18));
        root.addView(M3eComponents.createDragHandle(self.activity, cs));

        // Kind badge pill
        LinearLayout headerRow = M3eComponents.hRow(self.activity);
        View kindPill = buildKindPill(cs, parsed.kind);
        headerRow.addView(kindPill, M3eComponents.wrapWrap());
        root.addView(headerRow, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));

        // Headline
        TextView tvTitle = M3eTypography.text(
                self.activity,
                TdtuM3eStrings.get("qr_result_title"),
                M3eTypography.Role.HEADLINE_MEDIUM,
                cs.onSurface
        );
        root.addView(tvTitle, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, M3eComponents.dp(self.activity, 12)));

        // Scrollable payload + status + action stack
        M3eComponents.MaxHeightScrollView scroll = new M3eComponents.MaxHeightScrollView(self.activity, 0.68f);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout bodyCol = M3eComponents.col(self.activity);

        // Payload card
        LinearLayout payloadCard = buildPayloadCard(cs, parsed);
        bodyCol.addView(payloadCard, M3eComponents.matchWrap());

        // External link safety notice
        if (parsed.kind == M3eQrActionRouter.Kind.EXTERNAL_HTTP_URL) {
            TextView warn = M3eTypography.text(
                    self.activity,
                    TdtuM3eStrings.get("qr_result_external_warning"),
                    M3eTypography.Role.BODY_SMALL,
                    cs.onSurfaceVariant
            );
            warn.setPadding(
                    M3eComponents.dp(self.activity, 4),
                    M3eComponents.dp(self.activity, 10),
                    M3eComponents.dp(self.activity, 4),
                    0
            );
            bodyCol.addView(warn, M3eComponents.matchWrap());
        }

        // Inline async status banner (for Web Login / Check-in)
        final TextView statusBanner = M3eTypography.text(
                self.activity, "", M3eTypography.Role.BODY_MEDIUM, cs.onPrimaryContainer);
        statusBanner.setGravity(Gravity.CENTER);
        statusBanner.setPadding(
                M3eComponents.dp(self.activity, 14),
                M3eComponents.dp(self.activity, 11),
                M3eComponents.dp(self.activity, 14),
                M3eComponents.dp(self.activity, 11)
        );
        statusBanner.setVisibility(View.GONE);
        statusBanner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bodyCol.addView(statusBanner, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 12), 0, 0));

        // Tailored actions
        LinearLayout actionsCol = M3eComponents.col(self.activity);
        buildResultActions(actionsCol, dialog, cs, parsed, statusBanner);
        bodyCol.addView(actionsCol, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 16), 0, 0));

        scroll.addView(bodyCol, M3eComponents.matchWrap());
        root.addView(scroll, M3eComponents.matchWrap());

        dialog.setContentView(root);
        M3eComponents.configureSheetWindow(dialog, self.activity, root, M3eComponents.dp(self.activity, 18), cs.scrim);
        if (self.uiHelpers.isActivityDead()) {
            resumeDecodingIfActive();
            return;
        }
        self.activeDialog = dialog;
        if (self.bridge != null) {
            self.bridge.onTrackDialog(dialog);
        }
        dialog.setOnDismissListener(d -> {
            self.resultActionGen++;
            if (self.activeDialog == d) {
                self.activeDialog = null;
            }
            resumeDecodingIfActive();
        });
        dialog.show();
    }

    private View buildKindPill(M3eColorScheme cs, M3eQrActionRouter.Kind kind) {
        M3eIcons.Icon icon;
        String label;
        int bg;
        int fg;
        switch (kind) {
            case TDTU_PORTAL_URL:
                icon = M3eIcons.Icon.ARROW_UP_RIGHT;
                label = TdtuM3eStrings.get("qr_result_kind_portal");
                bg = cs.primaryContainer;
                fg = cs.onPrimaryContainer;
                break;
            case TDTU_WEB_LOGIN:
                icon = M3eIcons.Icon.SHIELD;
                label = TdtuM3eStrings.get("qr_result_kind_login");
                bg = cs.tertiaryContainer;
                fg = cs.onTertiaryContainer;
                break;
            case ATTENDANCE_CODE:
                icon = M3eIcons.Icon.CHECK;
                label = TdtuM3eStrings.get("qr_result_kind_attendance");
                bg = cs.secondaryContainer;
                fg = cs.onSecondaryContainer;
                break;
            case EXTERNAL_HTTP_URL:
                icon = M3eIcons.Icon.EXTERNAL;
                label = TdtuM3eStrings.get("qr_result_kind_external");
                bg = cs.surfaceContainerHighest;
                fg = cs.onSurface;
                break;
            case PLAIN_TEXT:
            default:
                icon = M3eIcons.Icon.DOCUMENT;
                label = TdtuM3eStrings.get("qr_result_kind_text");
                bg = cs.surfaceContainerHighest;
                fg = cs.onSurface;
                break;
        }
        return M3eScreenKit.buildSmallPill(self.activity, icon, label, bg, fg, false);
    }

    private LinearLayout buildPayloadCard(M3eColorScheme cs, M3eQrActionRouter.ParsedQr parsed) {
        LinearLayout card = M3eComponents.col(self.activity);
        int pad = M3eComponents.dp(self.activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, cs.surfaceContainerHigh, 20f, cs.outlineVariant, 0.75f));

        if (parsed.kind == M3eQrActionRouter.Kind.TDTU_WEB_LOGIN) {
            boolean hasAnyMeta = false;
            if (!parsed.device.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.INFO, TdtuM3eStrings.get("qr_result_device"), parsed.device, false, false);
                hasAnyMeta = true;
            }
            if (!parsed.location.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.ROOM, TdtuM3eStrings.get("qr_result_location"), parsed.location, false, hasAnyMeta);
                hasAnyMeta = true;
            }
            if (!parsed.time.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.CLOCK, TdtuM3eStrings.get("qr_result_time"), parsed.time, true, hasAnyMeta);
                hasAnyMeta = true;
            }
            if (!hasAnyMeta) {
                TextView raw = M3eTypography.text(self.activity, parsed.primaryText, M3eTypography.Role.BODY_MEDIUM, cs.onSurface);
                raw.setTextIsSelectable(true);
                card.addView(raw, M3eComponents.matchWrap());
            }
            return card;
        }

        if (parsed.kind == M3eQrActionRouter.Kind.ATTENDANCE_CODE) {
            TextView codeTv = M3eTypography.tabularText(
                    self.activity, parsed.codeOrToken, M3eTypography.Role.HEADLINE_MEDIUM, cs.onSurface);
            codeTv.setGravity(Gravity.CENTER);
            codeTv.setLetterSpacing(0.06f);
            codeTv.setTextIsSelectable(true);
            card.addView(codeTv, M3eComponents.matchWrap());
            return card;
        }

        TextView bodyTv = M3eTypography.text(
                self.activity, parsed.rawValue, M3eTypography.Role.BODY_MEDIUM, cs.onSurface);
        bodyTv.setAutoLinkMask(0);
        bodyTv.setLinksClickable(false);
        bodyTv.setTextIsSelectable(true);
        card.addView(bodyTv, M3eComponents.matchWrap());

        if (parsed.kind == M3eQrActionRouter.Kind.TDTU_PORTAL_URL && !parsed.codeOrToken.isEmpty()) {
            View codeRow = M3eScreenKit.buildSmallPill(
                    self.activity,
                    M3eIcons.Icon.QR,
                    TdtuM3eStrings.get("qr_result_code") + ": " + parsed.codeOrToken,
                    cs.secondaryContainer,
                    cs.onSecondaryContainer,
                    true
            );
            card.addView(codeRow, M3eComponents.marginLp(
                    M3eQrScannerScreen.WRAP, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
        }
        return card;
    }

    private void addMetadataRow(
            LinearLayout parent,
            M3eColorScheme cs,
            M3eIcons.Icon icon,
            String label,
            String value,
            boolean tabular,
            boolean topGap
    ) {
        LinearLayout row = M3eComponents.hRow(self.activity);
        row.setGravity(Gravity.TOP);
        ImageView iv = new ImageView(self.activity);
        iv.setImageDrawable(M3eIcons.get(self.activity, icon, 18f, cs.primary));
        row.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(self.activity, 18),
                M3eComponents.dp(self.activity, 18),
                0, M3eComponents.dp(self.activity, 2), M3eComponents.dp(self.activity, 12), 0));

        LinearLayout col = M3eComponents.col(self.activity);
        TextView lbl = M3eTypography.text(self.activity, label, M3eTypography.Role.LABEL_SMALL, cs.onSurfaceVariant);
        TextView val = tabular
                ? M3eTypography.tabularText(self.activity, value, M3eTypography.Role.TITLE_SMALL, cs.onSurface)
                : M3eTypography.text(self.activity, value, M3eTypography.Role.TITLE_SMALL, cs.onSurface);
        col.addView(lbl, M3eComponents.matchWrap());
        col.addView(val, M3eComponents.marginLp(M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 2), 0, 0));
        row.addView(col, new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));

        parent.addView(row, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, topGap ? M3eComponents.dp(self.activity, 12) : 0, 0, 0));
    }

    private void buildResultActions(
            LinearLayout actionsCol,
            final Dialog dialog,
            final M3eColorScheme cs,
            final M3eQrActionRouter.ParsedQr parsed,
            final TextView statusBanner
    ) {
        switch (parsed.kind) {
            case TDTU_PORTAL_URL: {
                TextView openBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_open_portal"),
                        cs.primary,
                        cs.onPrimary,
                        v -> {
                            dialog.dismiss();
                            self.close();
                            if (self.bridge != null) {
                                self.bridge.onOpenPortalUrl(
                                        TdtuM3eStrings.get("qr_result_kind_portal"),
                                        parsed.rawValue
                                );
                            }
                        }
                );
                actionsCol.addView(openBtn, M3eComponents.matchWrap());

                if (!parsed.codeOrToken.isEmpty()) {
                    final TextView checkBtn = createActionPill(
                            TdtuM3eStrings.get("qr_result_check_in"),
                            cs.secondaryContainer,
                            cs.onSecondaryContainer,
                            null
                    );
                    checkBtn.setOnClickListener(v -> runAttendanceCheckIn(
                            parsed.codeOrToken, cs, statusBanner, checkBtn));
                    actionsCol.addView(checkBtn, M3eComponents.marginLp(
                            M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                }

                LinearLayout row = M3eComponents.hRow(self.activity);
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.rawValue)
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                row.addView(M3eComponents.hSpacer(self.activity, 10));
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                actionsCol.addView(row, M3eComponents.marginLp(
                        M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                break;
            }
            case TDTU_WEB_LOGIN: {
                final TextView confirmBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_confirm_login"),
                        cs.primary,
                        cs.onPrimary,
                        null
                );
                final TextView rejectBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_reject_login"),
                        cs.errorContainer,
                        cs.onErrorContainer,
                        null
                );
                confirmBtn.setOnClickListener(v -> runWebLoginAction(
                        parsed.rawValue, true, cs, statusBanner, confirmBtn, rejectBtn));
                rejectBtn.setOnClickListener(v -> runWebLoginAction(
                        parsed.rawValue, false, cs, statusBanner, confirmBtn, rejectBtn));

                actionsCol.addView(confirmBtn, M3eComponents.matchWrap());

                LinearLayout row1 = M3eComponents.hRow(self.activity);
                row1.addView(rejectBtn, new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                row1.addView(M3eComponents.hSpacer(self.activity, 10));
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_open_classic"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> {
                            dialog.dismiss();
                            self.close();
                            if (self.bridge != null) {
                                self.bridge.onOpenClassicQr();
                            }
                        }
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                actionsCol.addView(row1, M3eComponents.marginLp(
                        M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                break;
            }
            case ATTENDANCE_CODE: {
                final TextView checkBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_check_in"),
                        cs.primary,
                        cs.onPrimary,
                        null
                );
                checkBtn.setOnClickListener(v -> runAttendanceCheckIn(
                        parsed.codeOrToken, cs, statusBanner, checkBtn));
                actionsCol.addView(checkBtn, M3eComponents.matchWrap());

                LinearLayout row1 = M3eComponents.hRow(self.activity);
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.codeOrToken)
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                row1.addView(M3eComponents.hSpacer(self.activity, 10));
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_open_classic"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> {
                            dialog.dismiss();
                            self.close();
                            if (self.bridge != null) {
                                self.bridge.onOpenClassicQr();
                            }
                        }
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                actionsCol.addView(row1, M3eComponents.marginLp(
                        M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                break;
            }
            case EXTERNAL_HTTP_URL: {
                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("open_browser"),
                        cs.primary,
                        cs.onPrimary,
                        v -> {
                            if (!M3eScreenKit.openHttpUrl(self.activity, parsed.rawValue)) {
                                self.uiHelpers.showToast(TdtuM3eStrings.get("error_generic"));
                            }
                        }
                ), M3eComponents.matchWrap());

                LinearLayout row = M3eComponents.hRow(self.activity);
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.rawValue)
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                row.addView(M3eComponents.hSpacer(self.activity, 10));
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), new LinearLayout.LayoutParams(0, M3eQrScannerScreen.WRAP, 1f));
                actionsCol.addView(row, M3eComponents.marginLp(
                        M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                break;
            }
            case PLAIN_TEXT:
            default: {
                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.primary,
                        cs.onPrimary,
                        v -> copyToClipboard(parsed.rawValue)
                ), M3eComponents.matchWrap());

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 10), 0, 0));
                break;
            }
        }
    }

    private void runWebLoginAction(
            String rawPayload,
            final boolean accept,
            final M3eColorScheme cs,
            final TextView statusBanner,
            final View confirmBtn,
            final View rejectBtn
    ) {
        final int actionGen = ++self.resultActionGen;
        setEnabledDim(confirmBtn, false);
        setEnabledDim(rejectBtn, false);
        showStatusBanner(statusBanner, TdtuM3eStrings.get("qr_scanner_processing"), cs.secondaryContainer, cs.onSecondaryContainer);
        TdtuM3eApiClient.getInstance(self.activity).processQrAction(rawPayload, accept, (ApiResult<String> res) -> {
            if (self.destroyed || self.uiHelpers.isActivityDead() || actionGen != self.resultActionGen) {
                return;
            }
            setEnabledDim(confirmBtn, true);
            setEnabledDim(rejectBtn, true);
            if (res != null && res.ok) {
                String msg = !TextUtils.isEmpty(res.data)
                        ? res.data
                        : TdtuM3eStrings.get(accept ? "qr_result_login_confirmed" : "qr_result_login_rejected");
                showStatusBanner(statusBanner, msg, cs.primaryContainer, cs.onPrimaryContainer);
                self.uiHelpers.showToast(msg);
            } else {
                String err = (res != null && res.unauthorized401)
                        ? TdtuM3eStrings.get("error_unauthorized")
                        : ((res != null && !TextUtils.isEmpty(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic"));
                showStatusBanner(statusBanner, err, cs.errorContainer, cs.onErrorContainer);
                if (res != null && res.unauthorized401) {
                    self.uiHelpers.showToast(err);
                }
            }
        });
    }

    private void runAttendanceCheckIn(
            String code,
            final M3eColorScheme cs,
            final TextView statusBanner,
            final View checkBtn
    ) {
        final int actionGen = ++self.resultActionGen;
        setEnabledDim(checkBtn, false);
        showStatusBanner(statusBanner, TdtuM3eStrings.get("qr_scanner_processing"), cs.secondaryContainer, cs.onSecondaryContainer);
        TdtuM3eApiClient.getInstance(self.activity).checkAttendanceCode(code, (ApiResult<String> res) -> {
            if (self.destroyed || self.uiHelpers.isActivityDead() || actionGen != self.resultActionGen) {
                return;
            }
            setEnabledDim(checkBtn, true);
            if (res != null && res.ok) {
                String msg = !TextUtils.isEmpty(res.data)
                        ? res.data
                        : TdtuM3eStrings.get("qr_result_checkin_success");
                showStatusBanner(statusBanner, msg, cs.primaryContainer, cs.onPrimaryContainer);
                self.uiHelpers.showToast(msg);
            } else {
                String err = (res != null && res.unauthorized401)
                        ? TdtuM3eStrings.get("error_unauthorized")
                        : ((res != null && !TextUtils.isEmpty(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic"));
                showStatusBanner(statusBanner, err, cs.errorContainer, cs.onErrorContainer);
                if (res != null && res.unauthorized401) {
                    self.uiHelpers.showToast(err);
                }
            }
        });
    }

    private void showStatusBanner(TextView banner, String text, int bg, int fg) {
        banner.setText(text);
        banner.setTextColor(fg);
        banner.setBackground(M3eShapes.roundedRect(self.activity, bg, 16f));
        banner.setVisibility(View.VISIBLE);
    }

    private static void setEnabledDim(View v, boolean enabled) {
        if (v == null) {
            return;
        }
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.55f);
    }

    private TextView createActionPill(String label, int bg, int fg, View.OnClickListener onClick) {
        TextView tv = M3eScreenKit.createPillButton(self.activity, label, bg, fg, onClick);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        return tv;
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) self.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && text != null) {
                cm.setPrimaryClip(ClipData.newPlainText("tdtu_qr", text));
                self.uiHelpers.showToast(TdtuM3eStrings.get("copied"));
            }
        } catch (Throwable ignored) {
        }
    }

    private void resumeDecodingIfActive() {
        if (self.destroyed || !self.open || self.hostPaused) {
            return;
        }
        self.decodingPaused = false;
        if (!self.permissionCardShown && !self.cameraErrorShown && M3eMotion.areAnimationsEnabled()) {
            self.overlayView.startSweep();
        }
    }

    void dismissActiveDialogQuietly() {
        self.resultActionGen++;
        Dialog d = self.activeDialog;
        self.activeDialog = null;
        if (d != null) {
            try {
                d.setOnDismissListener(null);
                if (d.isShowing()) {
                    d.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
