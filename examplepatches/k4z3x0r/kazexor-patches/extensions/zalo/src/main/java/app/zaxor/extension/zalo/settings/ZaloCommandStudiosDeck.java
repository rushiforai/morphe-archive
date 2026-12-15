/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.appearance.AccentColorPage;
import app.zaxor.extension.zalo.appearance.AppIconPage;
import app.zaxor.extension.zalo.appearance.ChatTextColorPage;
import app.zaxor.extension.zalo.appearance.ChatWallpaperPage;
import app.zaxor.extension.zalo.call.CallRecorder;
import app.zaxor.extension.zalo.chat.ContactNotes;
import app.zaxor.extension.zalo.chat.GhostMode;
import app.zaxor.extension.zalo.chat.MessageBookmarks;
import app.zaxor.extension.zalo.chat.ZaloBillSplitterStudio;
import app.zaxor.extension.zalo.chat.ZaloCalendarMeetingExtractor;
import app.zaxor.extension.zalo.chat.ZaloEliteChatGuards;
import app.zaxor.extension.zalo.chat.ZaloLinkInspectorStudio;
import app.zaxor.extension.zalo.chat.ZaloQuickTallyAndDigestStudio;
import app.zaxor.extension.zalo.chat.ZaloRecalledMessageKeeper;
import app.zaxor.extension.zalo.chat.ZaloRecalledVaultStore;
import app.zaxor.extension.zalo.chat.ZaloRecalledVaultStudio;
import app.zaxor.extension.zalo.chat.ZaloVietQrStudio;
import app.zaxor.extension.zalo.media.ZaloMediaEliteTools;
import app.zaxor.extension.zalo.media.ZaloPdfDocumentStudio;
import app.zaxor.extension.zalo.media.ZaloPrivacyMosaicStudio;
import app.zaxor.extension.zalo.media.ZaloSmartCacheSweeper;
import app.zaxor.extension.zalo.messages.NotificationHistoryPage;
import app.zaxor.extension.zalo.messages.NotificationRules;
import app.zaxor.extension.zalo.messages.NotificationRulesPage;
import app.zaxor.extension.zalo.messages.SmartAutoReply;
import app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule;
import app.zaxor.extension.zalo.navigation.LiquidGlassDialog;
import app.zaxor.extension.zalo.navigation.NavigationTabsPage;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.privacy.ZaloStealthAndSafetySuite;
import app.zaxor.extension.zalo.ui.ZaloUi;
import app.zaxor.extension.zalo.vault.ZaloLocalKxvVault;
import app.zaxor.extension.zalo.work.ZaloWorkProductivitySuite;

/**
 * Futuristic Aurora X0R v5.0 Tabbed Command Studios Deck for Zalo X0R.
 *
 * <p>Strictly bitmask-gated (Zero Dead Hub Controls): every tile only appears when its backing
 * flagship suite is applied in the patched APK. Features 32dp glowing vector medallions,
 * equal-height 2-column Bento rows, 22ms staggered tab transitions, and 12-language native copy.</p>
 */
final class ZaloCommandStudiosDeck {

    private static String activeTab = "FEATURED";

    private ZaloCommandStudiosDeck() { }

    private static final class StudioTile {
        final String id;
        final String title;
        final String subtitle;
        final String accentTag;
        final String tab;
        final boolean featured;
        final AuroraGraphics.Icon icon;
        final Runnable onClick;

        StudioTile(String id, String title, String subtitle, String accentTag, String tab,
                boolean featured, AuroraGraphics.Icon icon, Runnable onClick) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.accentTag = accentTag;
            this.tab = tab;
            this.featured = featured;
            this.icon = icon;
            this.onClick = onClick;
        }
    }

    static View build(Activity activity, AuroraTokens.AuroraPalette aurora, boolean darkMode, boolean vi,
            long f1, long f2, long f3, Runnable onRefresh) {
        LinearLayout holder = new LinearLayout(activity);
        holder.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(activity, 10);
        hlp.bottomMargin = dp(activity, 6);
        holder.setLayoutParams(hlp);
        renderInto(holder, activity, aurora, darkMode, vi, f1, f2, f3, onRefresh, false);
        return holder;
    }

    private static void renderInto(LinearLayout holder, Activity activity, AuroraTokens.AuroraPalette aurora,
            boolean darkMode, boolean vi, long f1, long f2, long f3, Runnable onRefresh, boolean animate) {
        holder.removeAllViews();
        List<StudioTile> catalog = buildCatalog(activity, darkMode, vi, f1, f2, f3, onRefresh);
        if (catalog.isEmpty()) return;

        // Section heading
        LinearLayout hdrRow = new LinearLayout(activity);
        hdrRow.setOrientation(LinearLayout.HORIZONTAL);
        hdrRow.setGravity(Gravity.CENTER_VERTICAL);
        hdrRow.setPadding(dp(activity, 2), dp(activity, 4), dp(activity, 2), dp(activity, 8));

        TextView hdr = new TextView(activity);
        hdr.setText(ZaloI18n.hub(activity, "command_studios"));
        hdr.setTextColor(aurora.textPrimary);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        hdrRow.addView(hdr, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String countBadge = "\u2066\u200E" + catalog.size() + "\u200E\u2069";
        TextView pillCount = AuroraComponents.makeMicroPill(activity, aurora, countBadge, aurora.accent, false);
        hdrRow.addView(pillCount);
        holder.addView(hdrRow);

        // 5-Tab Horizontal Pill Strip
        String[][] tabs = {
            { "FEATURED", ZaloI18n.hub(activity, "tab_featured") },
            { "SECURITY", ZaloI18n.hub(activity, "tab_security") },
            { "WORK", ZaloI18n.hub(activity, "tab_work") },
            { "VISUAL", ZaloI18n.hub(activity, "tab_visual") },
            { "MEDIA", ZaloI18n.hub(activity, "tab_media") }
        };
        HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(activity);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(0, 0, 0, dp(activity, 10));

        for (String[] tab : tabs) {
            final String tabKey = tab[0];
            boolean sel = tabKey.equals(activeTab);
            TextView pill = new TextView(activity);
            pill.setText(tab[1]);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(activity, 13), dp(activity, 7), dp(activity, 13), dp(activity, 7));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(activity, 18));
            if (sel) {
                int sigBlue = aurora.dark ? 0xFF0A84FF : 0xFF007AFF;
                bg.setColor(sigBlue);
                pill.setTextColor(0xFFFFFFFF);
            } else {
                bg.setColor(aurora.dark ? 0xFF1C1C1E : 0xFFE5E5EA);
                pill.setTextColor(aurora.textSecondary);
            }
            pill.setBackground(bg);
            pill.setClickable(true);
            pill.setOnClickListener(v -> {
                if (tabKey.equals(activeTab)) return;
                activeTab = tabKey;
                AuroraMotion.hapticTick(v, aurora);
                renderInto(holder, activity, aurora, darkMode, vi, f1, f2, f3, onRefresh, true);
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMarginEnd(dp(activity, 6));
            tabRow.addView(pill, tlp);
        }
        tabScroll.addView(tabRow);
        holder.addView(tabScroll);

        List<StudioTile> visible = new ArrayList<>();
        for (StudioTile t : catalog) {
            if ("FEATURED".equals(activeTab)) {
                if (t.featured) visible.add(t);
            } else if (activeTab.equals(t.tab)) {
                visible.add(t);
            }
        }
        if (visible.isEmpty()) visible.addAll(catalog.subList(0, Math.min(6, catalog.size())));

        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < visible.size(); r += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            row.setMeasureWithLargestChildEnabled(true);
            row.setWeightSum(2f);
            for (int c = 0; c < 2 && (r + c) < visible.size(); c++) {
                StudioTile item = visible.get(r + c);
                int dotColor = accentFor(aurora, item.accentTag);

                LinearLayout tile = new LinearLayout(activity);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_VERTICAL);
                tile.setMinimumHeight(dp(activity, 88));
                GradientDrawable tileBg = new GradientDrawable();
                tileBg.setColor(aurora.dark ? 0xFF1C1C1E : 0xFFFFFFFF);
                tileBg.setCornerRadius(dp(activity, 16));
                tile.setBackground(tileBg);
                tile.setPaddingRelative(dp(activity, 13), dp(activity, 12), dp(activity, 13), dp(activity, 12));
                tile.setClickable(true);
                tile.setFocusable(true);
                AuroraComponents.setButtonRole(tile);
                AuroraMotion.attachSpringPress(tile, aurora);

                LinearLayout iconHdr = new LinearLayout(activity);
                iconHdr.setOrientation(LinearLayout.HORIZONTAL);
                iconHdr.setGravity(Gravity.CENTER_VERTICAL);
                AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(activity, item.icon, dotColor, aurora);
                int medSz = dp(activity, 34);
                iconHdr.addView(med, new LinearLayout.LayoutParams(medSz, medSz));
                iconHdr.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
                TextView arrow = new TextView(activity);
                arrow.setText("\u203A");
                arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
                arrow.setTextColor(aurora.textMuted);
                arrow.setAlpha(0.55f);
                arrow.setIncludeFontPadding(false);
                iconHdr.addView(arrow);
                LinearLayout.LayoutParams ihLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ihLp.bottomMargin = dp(activity, 9);
                tile.addView(iconHdr, ihLp);

                TextView t = new TextView(activity);
                t.setText(item.title);
                t.setTextColor(aurora.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setIncludeFontPadding(false);
                t.setMaxLines(1);
                t.setEllipsize(TextUtils.TruncateAt.END);
                t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                tile.addView(t);

                TextView s = new TextView(activity);
                s.setText(item.subtitle);
                s.setTextColor(aurora.textSecondary);
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
                s.setIncludeFontPadding(false);
                s.setMaxLines(1);
                s.setEllipsize(TextUtils.TruncateAt.END);
                s.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                s.setPadding(0, dp(activity, 4), 0, 0);
                tile.addView(s);

                tile.setOnClickListener(v -> {
                    AuroraMotion.hapticTick(v, aurora);
                    item.onClick.run();
                });

                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                tlp.setMargins(c == 0 ? 0 : dp(activity, 4), 0, c == 0 ? dp(activity, 4) : 0, dp(activity, 8));
                row.addView(tile, tlp);
            }
            grid.addView(row);
        }
        holder.addView(grid);
        if (animate) {
            grid.post(() -> AuroraMotion.animateStaggeredChildren(grid, aurora, 6));
        }
    }

    private static List<StudioTile> buildCatalog(Activity activity, boolean darkMode, boolean vi,
            long f1, long f2, long f3, Runnable onRefresh) {
        List<StudioTile> out = new ArrayList<>();
        String uiLang = ZaloI18n.effectiveLang(activity);

        // 1. 1-Tap Ghost Mode (Featured + Security)
        if ((f2 & ZaxorSettingsPage.FEATURE2_ONE_TAP_GHOST_MODE) != 0) {
            boolean active = GhostMode.isActive(activity);
            out.add(new StudioTile("ghost",
                ZaloI18n.hub(activity, "st_ghost"),
                (active ? AuroraI18n.labelStateOn(uiLang) : AuroraI18n.labelStateOff(uiLang))
                    + " \u2022 \u2066\u200E6\u200E\u2069 " + (vi ? "khi\u00ean" : "shields"),
                active ? "emerald" : "violet", "SECURITY", true, AuroraGraphics.Icon.SHIELD, () -> {
                    boolean next = !GhostMode.isActive(activity);
                    GhostMode.setEnabled(activity, next);
                    Toast.makeText(activity, next
                        ? (vi ? "\u0110\u00e3 b\u1eadt \u1ea8n danh 1 ch\u1ea1m (6 khi\u00ean)" : "Ghost Mode ON (6 shields)")
                        : (vi ? "\u0110\u00e3 t\u1eaft \u1ea8n danh 1 ch\u1ea1m" : "Ghost Mode OFF"), Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                }));
        }

        // 1b. Local Recalled Message Vault Studio (Featured + Security)
        if ((f3 & ZaxorSettingsPage.FEATURE3_RECALLED_MESSAGE_VAULT) != 0) {
            boolean recallOn = ZaloRecalledMessageKeeper.isEnabled(activity);
            int cnt = ZaloRecalledVaultStore.count(activity);
            out.add(new StudioTile("recalled_vault",
                ZaloI18n.hub(activity, "st_recalled"),
                (recallOn ? AuroraI18n.labelStateOn(uiLang) : AuroraI18n.labelStateOff(uiLang))
                    + " \u2022 \u2066\u200E" + cnt + "\u200E\u2069 " + (vi ? "tin" : "msgs"),
                recallOn ? "emerald" : "amber", "SECURITY", true, AuroraGraphics.Icon.CLOCK,
                () -> BiometricLock.guardSensitiveAction(activity,
                    ZaloI18n.hub(activity, "st_recalled"),
                    () -> ZaloRecalledVaultStudio.show(activity, darkMode, vi, onRefresh))));
        }

        // 2. Offline VietQR & 45+ VN Bank Guard (Featured + Work) — EXCLUSIVE
        if ((f3 & (ZaxorSettingsPage.FEATURE3_CHAT_ENTITY_EXTRACTOR | ZaxorSettingsPage.FEATURE3_IMAGE_OCR)) != 0) {
            out.add(new StudioTile("vietqr",
                ZaloI18n.hub(activity, "st_vietqr"),
                ZaloI18n.hub(activity, "sub_vietqr"),
                "cyan", "WORK", true, AuroraGraphics.Icon.SPARKLE,
                () -> ZaloVietQrStudio.openStudio(activity, darkMode)));
            out.add(new StudioTile("bill_split",
                vi ? "Chia tiền nhóm + VietQR" : "Group Bill Splitter + QR",
                vi ? "Chia đều & sinh mã VietQR" : "Exact split + EMVCo QR",
                "emerald", "WORK", true, AuroraGraphics.Icon.BOLT,
                () -> ZaloBillSplitterStudio.openStudio(activity, darkMode)));
            out.add(new StudioTile("cal_extract",
                vi ? "Bắt lịch họp 1 chạm" : "Calendar Meeting Extractor",
                vi ? "Bóc giờ/Meet/Zoom vào Lịch" : "Zero-perm Calendar insert",
                "blue", "WORK", false, AuroraGraphics.Icon.CLOCK,
                () -> ZaloCalendarMeetingExtractor.openStudio(activity, darkMode)));
            out.add(new StudioTile("pdf_binder",
                vi ? "Gộp Ảnh Thành PDF A4" : "Watermarked A4 PDF Binder",
                vi ? "Hóa đơn/CCCD • Dấu chìm" : "Receipts/ID • Scan + Stamp",
                "violet", "WORK", true, AuroraGraphics.Icon.EXPORT,
                () -> ZaloPdfDocumentStudio.openStudio(activity, darkMode)));
        }

        // Anti-Scam Link Redirect Sandbox & Tracking Stripper
        if ((f3 & ZaxorSettingsPage.FEATURE3_PHISHING_LINK_GUARD) != 0) {
            out.add(new StudioTile("link_sandbox",
                vi ? "Soi Link Chống Lừa Đảo" : "Link Redirect Sandbox",
                vi ? "HEAD-only • Gỡ tracking" : "SSRF-safe • Strip trackers",
                "emerald", "SECURITY", true, AuroraGraphics.Icon.LINK,
                () -> ZaloLinkInspectorStudio.openStudio(activity, darkMode)));
        }

        // Schedule-Linked Context-Aware Auto-Reply Profiles
        if ((f2 & ZaxorSettingsPage.FEATURE2_SMART_AUTO_REPLY) != 0) {
            out.add(new StudioTile("auto_reply_prof",
                vi ? "Kịch bản Auto-Reply" : "Smart Auto-Reply Profiles",
                vi ? "Lái xe • Họp • Né VIP" : "Driving • Meeting • VIP skip",
                "violet", "WORK", false, AuroraGraphics.Icon.CHAT,
                () -> SmartAutoReply.openProfileStudio(activity, darkMode)));
        }

        // Safe Category-Scoped Media & Temp Cache Sweeper
        if ((f1 & ZaxorSettingsPage.FEATURE_BUG_LOG) != 0) {
            out.add(new StudioTile("cache_sweeper",
                vi ? "Dọn rác Cache an toàn" : "Smart Cache Sweeper",
                vi ? "Ảnh đệm • Sticker • 0 đụng DB" : "Thumbs • Stickers • DB-safe",
                "amber", "MEDIA", true, AuroraGraphics.Icon.RESET,
                () -> ZaloSmartCacheSweeper.openStudio(activity, darkMode)));
        }

        // 3. Privacy Mosaic & CCCD Stamp Studio (Featured + Security) — EXCLUSIVE
        if ((f2 & ZaxorSettingsPage.FEATURE2_STRIP_PHOTO_EXIF) != 0) {
            out.add(new StudioTile("mosaic",
                ZaloI18n.hub(activity, "st_mosaic"),
                ZaloI18n.hub(activity, "sub_mosaic"),
                "violet", "SECURITY", true, AuroraGraphics.Icon.EYE,
                () -> ZaloPrivacyMosaicStudio.openStudio(activity, darkMode)));
        }

        // 4. Local Offline AES-256 (.kxv) Vault + Decoy PIN (Featured + Security) — EXCLUSIVE
        if ((f2 & ZaxorSettingsPage.FEATURE2_BIOMETRIC_APP_LOCK) != 0) {
            int cnt = ZaloLocalKxvVault.primaryEntryCount(activity);
            out.add(new StudioTile("kxv",
                ZaloI18n.hub(activity, "st_kxv"),
                "\u2066\u200E" + cnt + "\u200E\u2069 " + (vi ? "m\u1ee5c \u2022 PIN chim m\u1ed3i" : "items \u2022 Decoy PIN"),
                "amber", "SECURITY", true, AuroraGraphics.Icon.LOCK,
                () -> ZaloLocalKxvVault.openStudio(activity, darkMode)));
        }

        // 5. Work-Hours Quiet Schedule & VIP Bypass (Featured + Work) — EXCLUSIVE
        if ((f2 & ZaxorSettingsPage.FEATURE2_NOTIFICATION_RULES) != 0) {
            out.add(new StudioTile("quiet",
                ZaloI18n.hub(activity, "st_quiet"),
                ZaloWorkQuietSchedule.shortStatusBadge(activity, vi),
                "emerald", "WORK", true, AuroraGraphics.Icon.BOLT,
                () -> ZaloWorkQuietSchedule.openStudio(activity, darkMode)));
        }

        // 6. PrismGlass AGSL Studio (Featured + Visual)
        if ((f1 & ZaxorSettingsPage.FEATURE_LIQUID_GLASS_NAV) != 0) {
            out.add(new StudioTile("glass",
                ZaloI18n.hub(activity, "st_glass"),
                ZaloI18n.hub(activity, "sub_glass"),
                "blue", "VISUAL", true, AuroraGraphics.Icon.LAYERS,
                () -> LiquidGlassDialog.show(activity, darkMode, vi, null)));
        }

        // Additional Work & CRM Studios
        if ((f2 & ZaxorSettingsPage.FEATURE2_CONTACT_NOTES) != 0) {
            out.add(new StudioTile("group_digest",
                vi ? "Tóm Tắt Nhóm & Cộng Tiền" : "Group Digest & Money Tally",
                vi ? "150k/1tr5 • Link • Việc gấp" : "VN currency sum • Actions",
                "emerald", "WORK", true, AuroraGraphics.Icon.BOLT,
                () -> ZaloQuickTallyAndDigestStudio.openStudio(activity, darkMode)));
            int n = ContactNotes.loadAll(activity).size();
            out.add(new StudioTile("notes",
                vi ? "S\u1ed5 ghi ch\u00fa li\u00ean h\u1ec7" : "Contact Notes Vault",
                "\u2066\u200E" + n + "\u200E\u2069 " + (vi ? "ghi ch\u00fa ri\u00eang" : "private notes"),
                "blue", "WORK", false, AuroraGraphics.Icon.INFO,
                () -> BiometricLock.guardSensitiveAction(activity, vi ? "S\u1ed5 ghi ch\u00fa" : "Notes Vault",
                    () -> ContactNotes.showNotesVaultPage(activity, darkMode, vi, null))));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_MESSAGE_BOOKMARKS) != 0) {
            int b = MessageBookmarks.loadAll(activity).size();
            out.add(new StudioTile("bookmarks",
                vi ? "Kho \u0111\u00e1nh d\u1ea5u tin" : "Message Bookmarks",
                "\u2066\u200E" + b + "\u200E\u2069 " + (vi ? "tin \u0111\u00e3 l\u01b0u" : "saved messages"),
                "amber", "WORK", false, AuroraGraphics.Icon.EXPORT,
                () -> BiometricLock.guardSensitiveAction(activity, vi ? "Kho \u0111\u00e1nh d\u1ea5u" : "Bookmarks",
                    () -> MessageBookmarks.showVaultPage(activity, darkMode, vi, null, null, null))));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_NOTIFICATION_RULES) != 0) {
            int rc = NotificationRules.load(activity).totalCount();
            out.add(new StudioTile("notif_rules",
                vi ? "Quy t\u1eafc l\u1ecdc th\u00f4ng b\u00e1o" : "Notification Rules",
                "\u2066\u200E" + rc + "\u200E\u2069 " + (vi ? "quy t\u1eafc" : "active rules"),
                "cyan", "WORK", false, AuroraGraphics.Icon.SLIDERS,
                () -> NotificationRulesPage.show(activity, darkMode, vi, null)));
        }
        if ((f1 & ZaxorSettingsPage.FEATURE_NOTIFICATION_HISTORY) != 0) {
            out.add(new StudioTile("notif_hist",
                vi ? "L\u1ecbch s\u1eed th\u00f4ng b\u00e1o" : "Notification History",
                vi ? "T\u1ed1i \u0111a 500 m\u1ee5c \u2022 JSON" : "Up to 500 logs \u2022 JSON",
                "violet", "WORK", false, AuroraGraphics.Icon.SEARCH,
                () -> BiometricLock.guardSensitiveAction(activity, vi ? "L\u1ecbch s\u1eed th\u00f4ng b\u00e1o" : "History",
                    () -> NotificationHistoryPage.show(activity, darkMode, vi, null))));
        }

        // Additional Visual & Theme Studios
        if ((f1 & ZaxorSettingsPage.FEATURE_ACCENT_COLOR) != 0) {
            out.add(new StudioTile("accent",
                vi ? "M\u00e0u nh\u1ea5n & Gradient" : "Dynamic Accent Color",
                vi ? "N\u00fat, tab & ti\u00eau \u0111\u1ec1" : "Buttons, tabs & header",
                "violet", "VISUAL", false, AuroraGraphics.Icon.PALETTE,
                () -> AccentColorPage.show(activity, darkMode, vi, null)));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_CUSTOM_CHAT_TEXT_COLOR) != 0) {
            out.add(new StudioTile("chat_text",
                vi ? "M\u00e0u ch\u1eef & Bong b\u00f3ng" : "Chat Text & Bubbles",
                vi ? "5 v\u00f9ng m\u00e0u t\u1ee9c th\u00ec" : "5 live color targets",
                "cyan", "VISUAL", false, AuroraGraphics.Icon.PALETTE,
                () -> ChatTextColorPage.show(activity, darkMode, vi, null)));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_CUSTOM_CHAT_WALLPAPER) != 0) {
            out.add(new StudioTile("wallpaper",
                vi ? "X\u01b0\u1edfng H\u00ecnh n\u1ec1n Chat" : "Chat Wallpaper Studio",
                vi ? "\u1ea2nh, h\u1ecda ti\u1ebft & l\u00e0m t\u1ed1i" : "Photos, doodles & dim",
                "emerald", "VISUAL", false, AuroraGraphics.Icon.SPARKLE,
                () -> ChatWallpaperPage.show(activity, darkMode, vi, null)));
        }
        if ((f1 & ZaxorSettingsPage.FEATURE_APP_ICON) != 0) {
            out.add(new StudioTile("icons",
                vi ? "\u0110\u1ed5i bi\u1ec3u t\u01b0\u1ee3ng Zalo" : "Launcher Icon Studio",
                vi ? "9 g\u00f3i bi\u1ec3u t\u01b0\u1ee3ng" : "9 icon presets",
                "amber", "VISUAL", false, AuroraGraphics.Icon.PALETTE,
                () -> AppIconPage.show(activity, darkMode, vi, null)));
        }
        if ((f1 & ZaxorSettingsPage.FEATURE_NAVIGATION_TABS) != 0) {
            out.add(new StudioTile("nav_tabs",
                vi ? "\u1ea8n & X\u1ebfp thanh Tab" : "Bottom Nav Tabs",
                vi ? "T\u00f9y bi\u1ebfn 5 tab ch\u00ednh" : "Reorder & hide tabs",
                "blue", "VISUAL", false, AuroraGraphics.Icon.SLIDERS,
                () -> NavigationTabsPage.show(activity, darkMode, vi, changed -> {})));
        }

        // Media & Calls Studios
        if ((f1 & ZaxorSettingsPage.FEATURE_CALL_RECORDING) != 0) {
            out.add(new StudioTile("call_rec",
                vi ? "Th\u01b0 m\u1ee5c Ghi \u00e2m cu\u1ed9c g\u1ecdi" : "Call Recordings Folder",
                vi ? "Thu\u1ea7n Java \u2022 AAC/Opus/MP4" : "Pure-Java \u2022 AAC/Opus/MP4",
                "emerald", "MEDIA", false, AuroraGraphics.Icon.VIDEO,
                () -> CallRecorder.openFolder(activity)));
        }

        // Elite Wave Studios (strictly bitmask-gated — Zero Dead Hub Controls)
        if ((f3 & ZaxorSettingsPage.FEATURE3_PHISHING_LINK_GUARD) != 0) {
            out.add(new StudioTile("elite_guards",
                vi ? "Khiên Chống Lừa Đảo & Anti-Edit" : "Scam Shield, Anti-Edit & Brain",
                vi ? "Gửi nhầm • Diff sửa • .md" : "Wrong-group • Edit diff • .md",
                "emerald", "SECURITY", true, AuroraGraphics.Icon.SHIELD,
                () -> ZaloEliteChatGuards.openGuardStudio(activity, darkMode)));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_NOTIFICATION_RULES) != 0) {
            boolean offDuty = ZaloWorkProductivitySuite.isOffDutyWorkStealthActive(activity);
            out.add(new StudioTile("work_elite",
                vi ? "Nghỉ Ngơi, Hẹn Giờ & Kho .kxz" : "Off-Duty, Scheduler & .kxz",
                (offDuty ? (vi ? "Đang ẩn việc" : "Off-Duty ON") : (vi ? "Hẹn giờ • Unreplied" : "Queue • Unreplied")),
                offDuty ? "emerald" : "cyan", "WORK", true, AuroraGraphics.Icon.CLOCK,
                () -> ZaloWorkProductivitySuite.openWorkSuiteStudio(activity, darkMode, onRefresh)));
        }
        if ((f1 & ZaxorSettingsPage.FEATURE_BUG_LOG) != 0) {
            out.add(new StudioTile("media_elite",
                vi ? "Giữ File VIP, Skip-Silence & Radar" : "VIP Keep, Skip-Silence & Radar",
                vi ? "Chống hết hạn • Hóa đơn" : "Anti-expiry • Receipt rename",
                "amber", "MEDIA", true, AuroraGraphics.Icon.SPARKLE,
                () -> ZaloMediaEliteTools.openMediaEliteStudio(activity, darkMode)));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_BIOMETRIC_APP_LOCK) != 0) {
            boolean senior = ZaloStealthAndSafetySuite.isSeniorSafeModeActive(activity);
            out.add(new StudioTile("stealth_safety",
                vi ? "Quay Màn Hình, Úp Khóa & Bố Mẹ" : "Streamer, Flip-Lock & Senior",
                senior ? (vi ? "Chế độ Bố Mẹ: BẬT" : "Senior Mode: ON") : (vi ? "Ẩn danh • Hẹn ngắt gọi" : "Redact • Call timer"),
                senior ? "emerald" : "violet", "SECURITY", true, AuroraGraphics.Icon.LOCK,
                () -> ZaloStealthAndSafetySuite.openStealthSafetyStudio(activity, darkMode, onRefresh)));
        }
        if ((f3 & ZaxorSettingsPage.FEATURE3_PHISHING_LINK_GUARD) != 0) {
            boolean apkGuard = app.zaxor.extension.zalo.privacy.ZaloPrivacyDefenseSuite.isAntiScamApkGuardEnabled(activity);
            out.add(new StudioTile("privacy_defense_v2",
                vi ? "Khiên .APK VNeID, Lắc Mờ & Khóa Chat" : "APK Guard, Shake-Blur & Chat Lock",
                apkGuard ? (vi ? "Chặn .APK: BẬT • 5 khiên" : "APK Guard ON • 5 shields") : (vi ? "Ẩn tin cuối • Bố Mẹ 135%" : "Preview hide • Senior"),
                apkGuard ? "emerald" : "violet", "SECURITY", true, AuroraGraphics.Icon.SHIELD,
                () -> app.zaxor.extension.zalo.privacy.ZaloPrivacyDefenseSuite.openStudio(activity, darkMode, vi, onRefresh)));
        }
        if ((f3 & (ZaxorSettingsPage.FEATURE3_CHAT_ENTITY_EXTRACTOR | ZaxorSettingsPage.FEATURE3_IMAGE_OCR)) != 0) {
            out.add(new StudioTile("work_finance_v2",
                vi ? "Sổ Bill OCR, Hẹn Gửi & Biến {ten}" : "Bank Ledger, Queue & Templates",
                vi ? "CSV Excel • OCR Danh thiếp" : "CSV • OCR Split • Milestones",
                "cyan", "WORK", true, AuroraGraphics.Icon.SPARKLE,
                () -> app.zaxor.extension.zalo.chat.ZaloWorkFinanceSuite.openStudio(activity, darkMode, vi, onRefresh)));
        }
        if ((f1 & ZaxorSettingsPage.FEATURE_BUG_LOG) != 0) {
            out.add(new StudioTile("media_doc_v2",
                vi ? "Scan B&W, Watermark, Loa Tai & ZIP" : "Doc Scan, Watermark, Earpiece & ZIP",
                vi ? "Thoại→Dịch • Đóng gói .ZIP" : "Voice→Translate • ZIP Archive",
                "amber", "MEDIA", true, AuroraGraphics.Icon.EXPORT,
                () -> app.zaxor.extension.zalo.media.ZaloMediaDocSuite.openStudio(activity, darkMode, vi, onRefresh)));
        }
        if ((f2 & ZaxorSettingsPage.FEATURE2_NOTIFICATION_RULES) != 0) {
            out.add(new StudioTile("productivity_flow_v2",
                vi ? "Lọc Nhóm, 4G Saver, Ghi Chú Gọi & OTP" : "Group Digest, 4G Saver & Call Memo",
                vi ? "Dấu đọc dở • Ẩn OTP cũ" : "Reading pin • Hide stale OTP",
                "emerald", "WORK", true, AuroraGraphics.Icon.BOLT,
                () -> app.zaxor.extension.zalo.messages.ZaloProductivityFlowSuite.openStudio(activity, darkMode, vi, onRefresh)));
        }
        return out;
    }

    private static int accentFor(AuroraTokens.AuroraPalette aurora, String tag) {
        if ("violet".equals(tag)) return aurora.dark ? 0xFFA78BFA : 0xFF6D28D9;
        if ("emerald".equals(tag)) return aurora.dark ? 0xFF34D399 : 0xFF047857;
        if ("cyan".equals(tag)) return aurora.dark ? 0xFF38BDF8 : 0xFF0369A1;
        if ("amber".equals(tag)) return aurora.dark ? 0xFFFBBF24 : 0xFFB45309;
        return aurora.accentInk;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
            ctx.getResources().getDisplayMetrics()));
    }
}
