/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Offline Group Focus Digest &amp; Vietnamese Money Tally Studio for Zalo.
 *
 * <p>Solves the everyday Vietnamese group-chat overload (work orders, team lunches, HOA fees,
 * project deadlines): parses pasted chat transcripts 100% offline to auto-sum Vietnamese
 * shorthand currency ({@code 150k}, {@code 1tr5}, {@code 2.5tr}, {@code 500.000đ}), extract
 * clean URLs, phone numbers, and highlight urgent action items/mentions.</p>
 */
public final class ZaloQuickTallyAndDigestStudio {
    private ZaloQuickTallyAndDigestStudio() { }

    // Matches: 1tr5, 2tr25, 1.5tr, 2,5 triệu, 150k, 500.000đ, 250,000 vnd
    private static final Pattern VN_MONEY_SHORTHAND = Pattern.compile(
        "(?i)(?<![0-9A-Za-z])([0-9]{1,3}(?:[.,][0-9]{3})+(?:\\s*(?:đ|d|vnd|vnđ))?|"
            + "[0-9]+\\s*tr(?:iệu|ieu)?\\s*[0-9]{1,3}|"
            + "[0-9]+(?:[.,][0-9]+)?\\s*(?:tr(?:iệu|ieu)?|củ|cu|k|nghìn|nghin|ngàn|ngan))(?![0-9A-Za-z])"
    );
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"'\\)]+");
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("(?<!\\d)(?:0|\\+84)(?:3|5|7|8|9)\\d{8}(?!\\d)");
    private static final Pattern ACTION_PATTERN = Pattern.compile(
        "(?i)(@[\\p{L}0-9_]+|deadline|gấp|chốt|chuyển khoản|\\bck\\b|họp|meeting|giao hàng|hạn chót)"
    );

    public static final class DigestReport {
        public final long totalAmountVnd;
        public final int amountCount;
        public final List<String> amountLines;
        public final List<String> cleanUrls;
        public final List<String> phones;
        public final List<String> actionItems;

        public DigestReport(long totalAmountVnd, int amountCount, List<String> amountLines,
                List<String> cleanUrls, List<String> phones, List<String> actionItems) {
            this.totalAmountVnd = totalAmountVnd;
            this.amountCount = amountCount;
            this.amountLines = amountLines;
            this.cleanUrls = cleanUrls;
            this.phones = phones;
            this.actionItems = actionItems;
        }
    }

    /** Parses Vietnamese shorthand money token into exact VND (returns 0 if unparseable). */
    public static long parseVietnameseMoneyToVnd(String rawToken) {
        if (rawToken == null || rawToken.trim().isEmpty()) return 0L;
        String s = rawToken.trim().toLowerCase(Locale.US);

        // Form 1: "1tr5" or "2tr25" (compact million + fractional hundred-thousands)
        Matcher compactTr = Pattern.compile("^([0-9]+)\\s*tr(?:iệu|ieu)?\\s*([0-9]{1,3})$").matcher(s);
        if (compactTr.matches()) {
            long millions = Long.parseLong(compactTr.group(1));
            String fracStr = compactTr.group(2);
            long frac = Long.parseLong(fracStr);
            if (fracStr.length() == 1) frac *= 100_000L;
            else if (fracStr.length() == 2) frac *= 10_000L;
            else frac *= 1_000L;
            return millions * 1_000_000L + frac;
        }

        // Form 2: "1.5tr", "2,5 triệu", "3 củ"
        Matcher decTr = Pattern.compile("^([0-9]+(?:[.,][0-9]+)?)\\s*(?:tr(?:iệu|ieu)?|củ|cu)$").matcher(s);
        if (decTr.matches()) {
            double val = Double.parseDouble(decTr.group(1).replace(',', '.'));
            return Math.round(val * 1_000_000.0);
        }

        // Form 3: "150k", "25.5k", "50 nghìn"
        Matcher kMatch = Pattern.compile("^([0-9]+(?:[.,][0-9]+)?)\\s*(?:k|nghìn|nghin|ngàn|ngan)$").matcher(s);
        if (kMatch.matches()) {
            double val = Double.parseDouble(kMatch.group(1).replace(',', '.'));
            return Math.round(val * 1_000.0);
        }

        // Form 4: "500.000đ", "1,250,000 vnd"
        String stripped = s.replaceAll("(?:đ|d|vnd|vnđ|\\s)+$", "");
        if (stripped.matches("^[0-9]{1,3}(?:[.,][0-9]{3})+$")) {
            String digits = stripped.replace(".", "").replace(",", "");
            try { return Long.parseLong(digits); } catch (NumberFormatException ignored) { return 0L; }
        }
        return 0L;
    }

    /** Analyzes a raw multi-line chat dump offline into structured money totals, links, phones &amp; actions. */
    public static DigestReport analyzeTranscript(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return new DigestReport(0L, 0, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        }
        long total = 0L;
        int count = 0;
        List<String> moneyLines = new ArrayList<>();
        Set<String> urls = new LinkedHashSet<>();
        Set<String> phones = new LinkedHashSet<>();
        List<String> actions = new ArrayList<>();

        for (String rawLine : rawText.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            Matcher mUrl = URL_PATTERN.matcher(line);
            while (mUrl.find()) {
                urls.add(ZaloLinkInspectorStudio.stripTrackingParams(mUrl.group()));
            }
            Matcher mPhone = VN_PHONE_PATTERN.matcher(line);
            while (mPhone.find()) {
                phones.add(mPhone.group());
            }
            if (ACTION_PATTERN.matcher(line).find() && actions.size() < 20) {
                actions.add(line.length() > 110 ? (line.substring(0, 110) + "...") : line);
            }

            // Strip URLs before scanning money tokens so digits inside links are never miscounted
            String noUrls = URL_PATTERN.matcher(line).replaceAll(" ");
            Matcher mMoney = VN_MONEY_SHORTHAND.matcher(noUrls);
            long lineSum = 0L;
            while (mMoney.find()) {
                long vnd = parseVietnameseMoneyToVnd(mMoney.group(1));
                if (vnd >= 1_000L && vnd <= 50_000_000_000L) {
                    total += vnd;
                    lineSum += vnd;
                    count++;
                }
            }
            if (lineSum > 0L && moneyLines.size() < 25) {
                String compact = line.length() > 70 ? (line.substring(0, 70) + "...") : line;
                moneyLines.add(formatVnd(lineSum) + "  (" + compact + ")");
            }
        }

        return new DigestReport(total, count, moneyLines,
            new ArrayList<>(urls), new ArrayList<>(phones), actions);
    }

    public static String formatDigestText(DigestReport rep, boolean vi) {
        StringBuilder sb = new StringBuilder();
        if (rep.amountCount > 0) {
            sb.append(vi ? "\u2022 TỔNG CỘNG TIỀN (" + rep.amountCount + " khoản): "
                    : "\u2022 TOTAL AMOUNT (" + rep.amountCount + " entries): ")
                .append(formatVnd(rep.totalAmountVnd)).append('\n');
            for (String ml : rep.amountLines) {
                sb.append("   - ").append(ml).append('\n');
            }
            sb.append('\n');
        }
        if (!rep.actionItems.isEmpty()) {
            sb.append(vi ? "\u2022 Việc cần chốt / @Tag (" + rep.actionItems.size() + "):\n"
                    : "\u2022 Action Items & Mentions (" + rep.actionItems.size() + "):\n");
            for (String a : rep.actionItems) sb.append("   - ").append(a).append('\n');
            sb.append('\n');
        }
        if (!rep.phones.isEmpty()) {
            sb.append(vi ? "\u2022 Số điện thoại: " : "\u2022 Phone Numbers: ")
                .append(joinCsv(rep.phones)).append("\n\n");
        }
        if (!rep.cleanUrls.isEmpty()) {
            sb.append(vi ? "\u2022 Liên kết sạch (" + rep.cleanUrls.size() + "):\n"
                    : "\u2022 Clean Links (" + rep.cleanUrls.size() + "):\n");
            for (String u : rep.cleanUrls) sb.append("   - ").append(u).append('\n');
        }
        if (sb.length() == 0) {
            return vi ? "Không tìm thấy khoản tiền, SĐT, link hay từ khóa quan trọng nào."
                : "No amounts, phone numbers, links, or action items detected.";
        }
        return sb.toString().trim();
    }

    /** Opens the Offline Group Focus Digest &amp; Money Tally modal from Zalo Command Deck. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CORE, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);

        AuroraComponents.showGlassInputModal(activity, brand,
            vi ? "Tóm Tắt Nhóm & Cộng Tiền Nhanh" : "Group Focus Digest & Money Tally",
            vi ? "Dán tin nhắn chốt đơn / quỹ nhóm / nội dung họp (hỗ trợ 150k, 1tr5, 500.000đ) — 100% offline"
                : "Paste group chat messages to auto-sum VN amounts (150k, 1tr5, 500.000đ), links & action items offline",
            vi ? "Ví dụ:\nAn 150k\nBình 1tr5 ck gấp\nHọp https://meet.google.com/abc"
                : "Example:\nAlice 150k\nBob 1tr5 urgent",
            "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 16_384,
            vi ? "Phân Tích & Cộng Tổng" : "Analyze & Tally",
            raw -> {
                DigestReport rep = analyzeTranscript(raw);
                String formatted = formatDigestText(rep, vi);
                AuroraComponents.showGlassMessageModal(activity, brand,
                    vi ? "Bảng Tóm Tắt & Tổng Tiền" : "Focus Digest & Tally",
                    rep.amountCount > 0
                        ? ((vi ? "Tổng: " : "Total: ") + formatVnd(rep.totalAmountVnd))
                        : (vi ? "Phân tích cục bộ 100% offline" : "100% offline local digest"),
                    formatted, false,
                    vi ? "Chép Tóm Tắt" : "Copy Digest", () -> {
                        try {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("Zalo Focus Digest", formatted));
                                Toast.makeText(activity, vi ? "Đã chép bảng tóm tắt!" : "Copied digest!",
                                    Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) { }
                    },
                    null, null,
                    vi ? "Đóng" : "Close", null);
            });
    }

    private static String formatVnd(long amount) {
        return NumberFormat.getInstance(Locale.US).format(amount) + " VND";
    }

    private static String joinCsv(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }
}
