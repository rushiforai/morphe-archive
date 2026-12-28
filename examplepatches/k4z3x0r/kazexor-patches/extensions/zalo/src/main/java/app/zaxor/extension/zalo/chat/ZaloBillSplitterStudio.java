/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import app.zaxor.aurora.AuroraI18n;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Group Bill Splitter + VietQR Combo Studio for Zalo.
 *
 * <p>Splits dinner, coffee, utility, or trip expenses evenly (or by weighted shares),
 * generates a ready-to-paste Zalo group message, and automatically builds a verified
 * EMVCo NAPAS247 VietQR payload for the per-person share 100% offline.</p>
 */
public final class ZaloBillSplitterStudio {
    private ZaloBillSplitterStudio() { }

    public static final class SplitShare {
        public final String member;
        public final long amountVnd;
        public final String vietQrPayload;

        public SplitShare(String member, long amountVnd, String vietQrPayload) {
            this.member = member;
            this.amountVnd = amountVnd;
            this.vietQrPayload = vietQrPayload;
        }
    }

    public static final class SplitSummary {
        public final String title;
        public final long totalVnd;
        public final String bankName;
        public final String accountNumber;
        public final List<SplitShare> shares;
        public final String groupText;

        public SplitSummary(String title, long totalVnd, String bankName, String accountNumber,
                List<SplitShare> shares, String groupText) {
            this.title = title;
            this.totalVnd = totalVnd;
            this.bankName = bankName;
            this.accountNumber = accountNumber;
            this.shares = shares;
            this.groupText = groupText;
        }
    }

    /**
     * Splits {@code totalVnd} cleanly across {@code memberNames} (or {@code headCount} anonymous slots),
     * distributing any rounding remainder deterministically across the first shares so the sum matches
     * {@code totalVnd} to the exact dong, and pairs each share with an offline EMVCo VietQR payload.
     */
    public static SplitSummary buildEvenSplit(String title, long totalVnd, int headCount,
            List<String> memberNames, String bankLabel, String accountNumber, boolean vi) {
        if (totalVnd <= 0L) {
            return new SplitSummary("", 0L, "", "", Collections.emptyList(), "");
        }
        List<String> names = new ArrayList<>();
        if (memberNames != null && !memberNames.isEmpty()) {
            for (String m : memberNames) {
                if (m != null && !m.trim().isEmpty()) names.add(m.trim());
            }
        }
        int count = !names.isEmpty() ? names.size() : Math.max(2, Math.min(headCount, 50));
        if (names.isEmpty()) {
            for (int i = 1; i <= count; i++) {
                names.add((vi ? "Thành viên #" : "Member #") + i);
            }
        }

        long base = totalVnd / count;
        long rem = totalVnd - (base * count);
        String bin = ZaloVietQrStudio.resolveBinFromBankLabel(bankLabel);
        String bankName = !bin.isEmpty() ? ZaloVietQrStudio.lookupBankName(bin) : (bankLabel != null ? bankLabel.trim() : "");
        String cleanAcct = accountNumber != null ? accountNumber.replaceAll("[^0-9A-Za-z]", "") : "";
        String cleanTitle = title != null && !title.trim().isEmpty()
            ? title.trim() : (vi ? "Chia tiền nhóm" : "Group Bill Split");

        List<SplitShare> shares = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            long shareAmt = base + (i < rem ? 1L : 0L);
            String memo = cleanTitle + " - " + names.get(i);
            String qr = (!bin.isEmpty() && cleanAcct.length() >= 6)
                ? ZaloVietQrStudio.buildVietQrPayload(bin, cleanAcct, shareAmt, memo)
                : "";
            shares.add(new SplitShare(names.get(i), shareAmt, qr));
        }

        StringBuilder msg = new StringBuilder();
        msg.append(vi ? "🧾 BẢNG CHIA TIỀN: " : "🧾 BILL SPLIT: ").append(cleanTitle).append('\n');
        msg.append(vi ? "• Tổng cộng: " : "• Total: ").append(formatVnd(totalVnd)).append('\n');
        msg.append(vi ? "• Số người: " : "• Split across: ").append(count).append('\n');
        msg.append(vi ? "• Mỗi người: " : "• Per person: ").append(formatVnd(shares.get(0).amountVnd));
        if (rem > 0) msg.append(vi ? " (lẻ tự cân bằng)" : " (exact remainder balanced)");
        msg.append('\n');
        for (SplitShare s : shares) {
            msg.append("  - ").append(s.member).append(": ").append(formatVnd(s.amountVnd)).append('\n');
        }
        if (!bankName.isEmpty() && !cleanAcct.isEmpty()) {
            msg.append(vi ? "🏦 Chuyển khoản: " : "🏦 Transfer to: ")
                .append(bankName).append(" • ").append(cleanAcct).append('\n');
        }
        if (!shares.get(0).vietQrPayload.isEmpty()) {
            msg.append(vi ? "⚡ Mã VietQR EMVCo chuẩn NAPAS247:\n" : "⚡ EMVCo VietQR (NAPAS247):\n")
                .append(shares.get(0).vietQrPayload);
        }
        return new SplitSummary(cleanTitle, totalVnd, bankName, cleanAcct, shares, msg.toString().trim());
    }

    /** Formats Vietnamese Dong amounts cleanly (e.g. {@code 450,000 VND}). */
    public static String formatVnd(long amount) {
        return String.format(Locale.US, "%,d VND", amount);
    }

    /** Parses shorthand money inputs like {@code 450k}, {@code 1.2m}, {@code 500000}. */
    public static long parseVndAmount(String raw) {
        if (raw == null) return 0L;
        String s = raw.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("vnd", "").replace("đ", "").trim();
        if (s.isEmpty()) return 0L;
        try {
            if (s.endsWith("k")) {
                return Math.round(Double.parseDouble(s.substring(0, s.length() - 1)) * 1_000.0);
            }
            if (s.endsWith("m") || s.endsWith("tr")) {
                int cut = s.endsWith("tr") ? 2 : 1;
                return Math.round(Double.parseDouble(s.substring(0, s.length() - cut)) * 1_000_000.0);
            }
            return Long.parseLong(s.replace(".", ""));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    /** Opens the Aurora Bill Splitter + VietQR Studio. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            AuroraI18n.localize("Group Bill Splitter + VietQR", "Chia Tiền Nhóm + VietQR Tự Động"),
            AuroraI18n.localize("Format: <TotalVND> <People> [Bank] [Account] [Title]\nExample: 600k 4 VCB 1012345678 Lunch", "Cú pháp: <Tổng tiền> <Số người> [Ngân hàng] [STK] [Tên bữa]\nVí dụ: 600k 4 VCB 1012345678 An trua"),
            "600k 4 VCB 1012345678 An trua", "",
            InputType.TYPE_CLASS_TEXT, 180,
            AuroraI18n.localize("Split & Build QR", "Tính & Tạo VietQR"),
            raw -> {
                if (raw == null || raw.trim().isEmpty()) return;
                String[] parts = raw.trim().split("\\s+");
                if (parts.length < 2) {
                    Toast.makeText(activity,
                        AuroraI18n.localize("Enter at least <Total> <People>", "Nhập ít nhất <Tổng tiền> <Số người> (vd: 600k 4)"),
                        Toast.LENGTH_LONG).show();
                    return;
                }
                long total = parseVndAmount(parts[0]);
                int people;
                try { people = Integer.parseInt(parts[1]); } catch (NumberFormatException e) { people = 2; }
                String bank = "";
                String acct = "";
                int titleStart = 2;
                if (parts.length >= 4 && !ZaloVietQrStudio.resolveBinFromBankLabel(parts[2]).isEmpty()) {
                    bank = parts[2];
                    acct = parts[3];
                    titleStart = 4;
                } else {
                    bank = ZaloVietQrCardRenderer.savedDefaultBank(activity);
                    acct = ZaloVietQrCardRenderer.savedDefaultAccount(activity);
                }
                StringBuilder title = new StringBuilder();
                for (int i = titleStart; i < parts.length; i++) {
                    if (title.length() > 0) title.append(' ');
                    title.append(parts[i]);
                }
                if (total <= 0L || people < 2) {
                    Toast.makeText(activity,
                        AuroraI18n.localize("Amount must be > 0 and >= 2 people", "S\u1ed1 ti\u1ec1n > 0 v\u00e0 \u00edt nh\u1ea5t 2 ng\u01b0\u1eddi nh\u00e9!"),
                        Toast.LENGTH_LONG).show();
                    return;
                }
                SplitSummary res = buildEvenSplit(title.toString(), total, people, null, bank, acct, vi);
                final boolean hasQr = !res.shares.isEmpty() && !res.shares.get(0).vietQrPayload.isEmpty();
                final int finalPeople = people;
                final long finalTotal = total;
                AuroraComponents.showGlassMessageModal(activity, ZaloUi.brandSpec(activity),
                    vi ? ("Chia " + formatVnd(total) + " / " + people + " ng\u01b0\u1eddi")
                        : ("Split " + formatVnd(total) + " / " + people),
                    res.bankName.isEmpty()
                        ? (AuroraI18n.localize("Exact split \u2022 100% offline", "T\u00ednh ch\u00ednh x\u00e1c t\u1eebng \u0111\u1ed3ng \u2022 100% ngo\u1ea1i tuy\u1ebfn"))
                        : (vi ? ("K\u00e8m th\u1ebb \u1ea3nh VietQR chu\u1ea9n " + res.bankName) : ("Includes scannable " + res.bankName + " VietQR Card")),
                    res.groupText, false,
                    hasQr ? (AuroraI18n.localize("\uD83D\uDCF7 Open VietQR Card", "\uD83D\uDCF7 M\u1edf th\u1ebb \u1ea3nh VietQR"))
                          : (AuroraI18n.localize("Copy for Zalo Group", "Ch\u00e9p d\u00e1n v\u00e0o nh\u00f3m Zalo")),
                    () -> {
                        if (hasQr) {
                            SplitShare first = res.shares.get(0);
                            List<String> lines = new ArrayList<>();
                            lines.add((AuroraI18n.localize("\u2022 Total bill: ", "\u2022 T\u1ed5ng h\u00f3a \u0111\u01a1n: "))
                                + ZaloInlineCalculator.formatVndDots(finalTotal) + " \u0111 \u00f7 " + finalPeople
                                + (AuroraI18n.localize(" people", " ng\u01b0\u1eddi")));
                            lines.add((AuroraI18n.localize("\u2022 Per person: ", "\u2022 M\u1ed7i ng\u01b0\u1eddi g\u00f3p: "))
                                + ZaloInlineCalculator.formatVndDots(first.amountVnd) + " \u0111");
                            String binCode = ZaloVietQrStudio.resolveBinFromBankLabel(res.bankName);
                            ZaloVietQrCardRenderer.CardSpec spec = new ZaloVietQrCardRenderer.CardSpec(
                                first.vietQrPayload, binCode, res.bankName, res.accountNumber,
                                first.amountVnd, res.title,
                                (AuroraI18n.localize("BILL SPLIT \u2022 ", "CHIA BILL \u2022 ")) + res.title, lines);
                            ZaloVietQrCardRenderer.showLiveQrCardSheet(activity, spec, vi);
                        } else {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Zalo Bill Split", res.groupText));
                            Toast.makeText(activity,
                                AuroraI18n.localize("Copied group split!", "\u0110\u00e3 ch\u00e9p b\u1ea3ng chia ti\u1ec1n! D\u00e1n th\u1eb3ng v\u00e0o nh\u00f3m Zalo th\u00f4i!"), Toast.LENGTH_SHORT).show();
                        }
                    },
                    hasQr ? (AuroraI18n.localize("Copy Text", "Ch\u00e9p ch\u1eef d\u00e1n nh\u00f3m")) : (AuroraI18n.localize("Close", "\u0110\u00f3ng")),
                    hasQr ? () -> {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Zalo Bill Split", res.groupText));
                        Toast.makeText(activity,
                            AuroraI18n.localize("Copied group split + VietQR!", "\u0110\u00e3 ch\u00e9p b\u1ea3ng chia ti\u1ec1n + VietQR!"),
                            Toast.LENGTH_SHORT).show();
                    } : null,
                    hasQr ? (AuroraI18n.localize("Close", "\u0110\u00f3ng")) : null, null);
            });
    }
}
