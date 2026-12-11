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
import android.widget.Toast;

import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Offline VietQR Quick-Card Generator & 45+ Vietnamese Bank Guard.
 *
 * <p>100% pure-Java EMVCo Merchant-Presented QR (NAPAS247 IBFT) builder, TLV parser, and
 * CRC-16/CCITT-FALSE verifier (poly {@code 0x1021}, init {@code 0xFFFF}). Zero network calls.</p>
 */
public final class ZaloVietQrStudio {

    private static final Map<String, String> BIN_TO_BANK = buildBankBins();
    private static final Map<String, String> ALIAS_TO_BIN = buildAliasMap();

    private ZaloVietQrStudio() { }

    public static final class VietQrAuditResult {
        public final boolean validEmv;
        public final boolean crcValid;
        public final String bankBin;
        public final String bankName;
        public final String accountNumber;
        public final String amountVnd;
        public final String memo;
        public final String warning;

        public VietQrAuditResult(boolean validEmv, boolean crcValid, String bankBin, String bankName,
                String accountNumber, String amountVnd, String memo, String warning) {
            this.validEmv = validEmv;
            this.crcValid = crcValid;
            this.bankBin = bankBin != null ? bankBin : "";
            this.bankName = bankName != null ? bankName : "";
            this.accountNumber = accountNumber != null ? accountNumber : "";
            this.amountVnd = amountVnd != null ? amountVnd : "";
            this.memo = memo != null ? memo : "";
            this.warning = warning != null ? warning : "";
        }
    }

    private static Map<String, String> buildBankBins() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("970436", "Vietcombank");
        m.put("970407", "Techcombank");
        m.put("970422", "MBBank");
        m.put("970418", "BIDV");
        m.put("970415", "VietinBank");
        m.put("970405", "Agribank");
        m.put("970416", "ACB");
        m.put("970432", "VPBank");
        m.put("970423", "TPBank");
        m.put("970403", "Sacombank");
        m.put("970437", "HDBank");
        m.put("970441", "VIB");
        m.put("970443", "SHB");
        m.put("970448", "OCB");
        m.put("970426", "MSB");
        m.put("970440", "SeABank");
        m.put("970431", "Eximbank");
        m.put("970449", "LPBank");
        m.put("970428", "Nam A Bank");
        m.put("970412", "PVcomBank");
        m.put("970409", "Bac A Bank");
        m.put("970424", "Shinhan Bank");
        m.put("970457", "Woori Bank");
        m.put("970454", "BVBank (Timo)");
        m.put("546034", "CAKE by VPBank");
        m.put("546035", "Ubank by VPBank");
        m.put("970425", "ABBANK");
        m.put("970427", "VietABank");
        m.put("970433", "VietBank");
        m.put("970438", "BaoViet Bank");
        m.put("970446", "COOPBANK");
        m.put("970406", "DongA Bank");
        m.put("970408", "GPBank");
        m.put("970434", "Indovina Bank");
        m.put("970452", "KienlongBank");
        m.put("970419", "NCB");
        m.put("970414", "OceanBank");
        m.put("970430", "PGBank");
        m.put("970439", "PublicBank");
        m.put("970400", "SaigonBank");
        m.put("970429", "SCB");
        m.put("970410", "Standard Chartered");
        m.put("970458", "UOB Vietnam");
        m.put("970442", "HongLeong Bank");
        m.put("970455", "IBK");
        m.put("971005", "Viettel Money");
        m.put("971011", "VNPT Money");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> buildAliasMap() {
        Map<String, String> a = new LinkedHashMap<>();
        a.put("vietcombank", "970436"); a.put("vcb", "970436");
        a.put("techcombank", "970407"); a.put("tcb", "970407");
        a.put("mbbank", "970422"); a.put("mb", "970422");
        a.put("bidv", "970418");
        a.put("vietinbank", "970415"); a.put("ctg", "970415");
        a.put("agribank", "970405");
        a.put("acb", "970416");
        a.put("vpbank", "970432"); a.put("vpb", "970432");
        a.put("tpbank", "970423"); a.put("tpb", "970423");
        a.put("sacombank", "970403"); a.put("stb", "970403");
        a.put("hdbank", "970437");
        a.put("vib", "970441");
        a.put("shb", "970443");
        a.put("ocb", "970448");
        a.put("msb", "970426");
        a.put("seabank", "970440");
        a.put("eximbank", "970431");
        a.put("lpbank", "970449");
        a.put("nam a", "970428"); a.put("namabank", "970428");
        a.put("pvcombank", "970412");
        a.put("bac a", "970409"); a.put("bacabank", "970409");
        a.put("shinhan", "970424");
        a.put("woori", "970457");
        a.put("timo", "970454"); a.put("bvbank", "970454");
        a.put("cake", "546034");
        a.put("viettel money", "971005");
        return Collections.unmodifiableMap(a);
    }

    public static String lookupBankName(String bin) {
        if (bin == null) return "";
        String found = BIN_TO_BANK.get(bin.trim());
        return found != null ? found : "";
    }

    public static String resolveBinFromBankLabel(String bankLabel) {
        if (bankLabel == null || bankLabel.trim().isEmpty()) return "";
        String norm = foldAscii(bankLabel).toLowerCase(Locale.ROOT).trim();
        if (BIN_TO_BANK.containsKey(norm)) return norm;
        for (Map.Entry<String, String> e : ALIAS_TO_BIN.entrySet()) {
            if (norm.contains(e.getKey())) return e.getValue();
        }
        return "";
    }

    public static int bankRegistrySize() {
        return BIN_TO_BANK.size();
    }

    /** Computes standard EMVCo CRC-16/CCITT-FALSE (poly 0x1021, init 0xFFFF). */
    public static int computeCrc16CcittFalse(byte[] bytes, int offset, int length) {
        int crc = 0xFFFF;
        for (int i = offset; i < offset + length; i++) {
            crc ^= ((bytes[i] & 0xFF) << 8);
            for (int bit = 0; bit < 8; bit++) {
                if ((crc & 0x8000) != 0) {
                    crc = ((crc << 1) ^ 0x1021) & 0xFFFF;
                } else {
                    crc = (crc << 1) & 0xFFFF;
                }
            }
        }
        return crc & 0xFFFF;
    }

    private static String tlv(String tag, String value) {
        if (value == null || value.isEmpty()) return "";
        return tag + String.format(Locale.US, "%02d", value.length()) + value;
    }

    /**
     * Builds a standards-compliant EMVCo VietQR (NAPAS247 QRIBFTTA) payload string with CRC-16.
     *
     * @return EMVCo payload string, or empty string if {@code bankBin} or {@code accountNumber} is invalid.
     */
    public static String buildVietQrPayload(String bankBin, String accountNumber, long amountVnd, String memo) {
        String bin = bankBin == null ? "" : bankBin.replaceAll("[^0-9]", "");
        String acct = accountNumber == null ? "" : accountNumber.replaceAll("[^0-9A-Za-z]", "");
        if (bin.length() != 6 || acct.length() < 6 || acct.length() > 24) return "";

        String beneficiary = tlv("00", bin) + tlv("01", acct);
        String merchantAcct = tlv("00", "A000000727") + tlv("01", beneficiary) + tlv("02", "QRIBFTTA");
        StringBuilder sb = new StringBuilder(160);
        sb.append(tlv("00", "01"));
        sb.append(tlv("01", amountVnd > 0 ? "12" : "11"));
        sb.append(tlv("38", merchantAcct));
        sb.append(tlv("53", "704")); // VND ISO 4217
        if (amountVnd > 0) {
            sb.append(tlv("54", Long.toString(amountVnd)));
        }
        sb.append(tlv("58", "VN"));
        String cleanMemo = sanitizeAsciiMemo(memo);
        if (!cleanMemo.isEmpty()) {
            sb.append(tlv("62", tlv("08", cleanMemo)));
        }
        sb.append("6304");
        byte[] raw = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int crc = computeCrc16CcittFalse(raw, 0, raw.length);
        sb.append(String.format(Locale.US, "%04X", crc));
        return sb.toString();
    }

    /** Parses flat EMVCo TLV tags (2-digit tag + 2-digit length + value). */
    public static Map<String, String> parseEmvTlv(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null) return out;
        int pos = 0;
        int len = raw.length();
        while (pos + 4 <= len) {
            String tag = raw.substring(pos, pos + 2);
            String lenStr = raw.substring(pos + 2, pos + 4);
            if (!isTwoDigits(tag) || !isTwoDigits(lenStr)) break;
            int valLen = Integer.parseInt(lenStr);
            pos += 4;
            if (pos + valLen > len) break;
            out.put(tag, raw.substring(pos, pos + valLen));
            pos += valLen;
        }
        return out;
    }

    /** Verifies an EMVCo VietQR string completely offline (CRC-16, NAPAS AID, Bank BIN, Account). */
    public static VietQrAuditResult parseAndVerifyVietQr(String rawPayload) {
        if (rawPayload == null || rawPayload.trim().length() < 20) {
            return new VietQrAuditResult(false, false, "", "", "", "", "", "Payload too short");
        }
        String s = rawPayload.trim();
        Map<String, String> root = parseEmvTlv(s);
        if (!"01".equals(root.get("00")) || !root.containsKey("63")) {
            return new VietQrAuditResult(false, false, "", "", "", "", "", "Not an EMVCo QR payload");
        }
        String declaredCrc = root.get("63");
        int crcPos = s.lastIndexOf("6304");
        boolean crcOk = false;
        if (crcPos > 0 && crcPos + 8 == s.length() && declaredCrc != null && declaredCrc.length() == 4) {
            byte[] prefix = s.substring(0, crcPos + 4).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String computed = String.format(Locale.US, "%04X", computeCrc16CcittFalse(prefix, 0, prefix.length));
            crcOk = computed.equalsIgnoreCase(declaredCrc);
        }
        String t38 = root.get("38");
        Map<String, String> m38 = parseEmvTlv(t38);
        String aid = m38.get("00");
        Map<String, String> sub01 = parseEmvTlv(m38.get("01"));
        String bin = sub01.get("00");
        String acct = sub01.get("01");
        String bank = lookupBankName(bin);
        String amount = root.get("54");
        Map<String, String> m62 = parseEmvTlv(root.get("62"));
        String memo = m62.get("08");

        String warn = "";
        if (!crcOk) {
            warn = "CRC-16 checksum MISMATCH — payload may be corrupted or tampered!";
        } else if (aid != null && !aid.equalsIgnoreCase("A000000727")) {
            warn = "Non-NAPAS AID (" + aid + ") — verify recipient carefully.";
        } else if (bin != null && !bin.isEmpty() && bank.isEmpty()) {
            warn = "Unknown Bank BIN (" + bin + ") — double-check bank name.";
        }
        return new VietQrAuditResult(true, crcOk, bin, bank, acct, amount, memo, warn);
    }

    private static boolean isTwoDigits(String s) {
        return s != null && s.length() == 2
            && s.charAt(0) >= '0' && s.charAt(0) <= '9'
            && s.charAt(1) >= '0' && s.charAt(1) <= '9';
    }

    private static String sanitizeAsciiMemo(String raw) {
        if (raw == null) return "";
        String folded = foldAscii(raw).replaceAll("[^A-Za-z0-9 ._-]", " ").replaceAll("\\s+", " ").trim();
        return folded.length() > 50 ? folded.substring(0, 50) : folded;
    }

    private static String foldAscii(String raw) {
        if (raw == null) return "";
        String s = raw.replace('\u0111', 'd').replace('\u0110', 'D');
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    /** Opens the Aurora X0R v5.0 Glass VietQR Quick-Card & Bank Audit Studio. */
    public static void openStudio(Activity activity, boolean darkMode) {
        openStudioPrefilled(activity, darkMode, "", "");
    }

    public static void openStudioPrefilled(Activity activity, boolean darkMode, String bankHint, String accountHint) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        if (accountHint != null && !accountHint.trim().isEmpty()) {
            String bin = resolveBinFromBankLabel(bankHint);
            if (!bin.isEmpty()) {
                showGeneratedCard(activity, vi, bin, accountHint.trim(), 0L, "");
                return;
            }
        }
        String[] actions = {
            vi ? "Tạo nhanh chuỗi VietQR chuẩn NAPAS (45+ Ngân hàng)\nNhập Ngân hàng + STK + Số tiền -> sinh mã EMVCo có CRC-16"
                : "Generate EMVCo VietQR Payload (45+ VN Banks)\nEnter Bank + Account + Amount -> verified NAPAS247 CRC-16",
            vi ? "Kiểm tra & Giải mã chuỗi VietQR ngoại tuyến\nDán chuỗi QR 00020101... để soi ngân hàng, STK & cảnh báo giả mạo CRC"
                : "Audit & Verify Raw VietQR Offline\nPaste EMVCo 00020101... payload to verify bank, account & CRC-16"
        };
        ZaloUi.showGlassSingleChoice(activity,
            vi ? "VietQR & Bảo vệ Tài khoản VN" : "VietQR & VN Bank Guard",
            vi ? ("Hoạt động 100% ngoại tuyến • " + bankRegistrySize() + " ngân hàng NAPAS")
                : ("100% offline • " + bankRegistrySize() + " NAPAS banks indexed"),
            actions, -1, which -> {
                if (which == 0) {
                    promptGenerateVietQr(activity, vi, bankHint, accountHint);
                } else {
                    promptAuditVietQr(activity, vi);
                }
            });
    }

    /** Opens a live scannable VietQR card directly for {@code amountVnd} using saved default Bank/STK when present. */
    public static void openQuickAmount(Activity activity, long amountVnd, String defaultMemo) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
        String savedBank = ZaloVietQrCardRenderer.savedDefaultBank(activity);
        String savedAcct = ZaloVietQrCardRenderer.savedDefaultAccount(activity);
        String bin = resolveBinFromBankLabel(savedBank);
        if (!bin.isEmpty() && savedAcct.length() >= 6) {
            showGeneratedCard(activity, vi, bin, savedAcct, Math.max(0L, amountVnd), defaultMemo != null ? defaultMemo : "");
            return;
        }
        String amtPrefill = amountVnd > 0L ? Long.toString(amountVnd) : "";
        promptGenerateVietQr(activity, vi, savedBank, savedAcct, amtPrefill, defaultMemo);
    }

    private static void promptGenerateVietQr(Activity activity, boolean vi, String bankHint, String acctHint) {
        promptGenerateVietQr(activity, vi, bankHint, acctHint, "", "");
    }

    private static void promptGenerateVietQr(Activity activity, boolean vi, String bankHint, String acctHint,
            String amountHint, String memoHint) {
        String bankUse = (bankHint != null && !bankHint.trim().isEmpty())
            ? bankHint.trim() : ZaloVietQrCardRenderer.savedDefaultBank(activity);
        String acctUse = (acctHint != null && !acctHint.trim().isEmpty())
            ? acctHint.trim() : ZaloVietQrCardRenderer.savedDefaultAccount(activity);
        StringBuilder pf = new StringBuilder();
        if (!bankUse.isEmpty() && !acctUse.isEmpty()) {
            pf.append(bankUse).append(' ').append(acctUse);
        } else if (!acctUse.isEmpty()) {
            pf.append("VCB ").append(acctUse);
        }
        if (amountHint != null && !amountHint.trim().isEmpty()) {
            if (pf.length() > 0) pf.append(' ');
            pf.append(amountHint.trim());
        }
        if (memoHint != null && !memoHint.trim().isEmpty()) {
            if (pf.length() > 0) pf.append(' ');
            pf.append(memoHint.trim());
        }
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "T\u1ea1o th\u1ebb \u1ea3nh VietQR (Ng\u00e2n h\u00e0ng \u2022 STK \u2022 Ti\u1ec1n)" : "Generate VietQR Card (Bank \u2022 Account \u2022 VND)",
            vi ? "C\u00fa ph\u00e1p: <Ng\u00e2n h\u00e0ng> <STK> [S\u1ed1 ti\u1ec1n] [N\u1ed9i dung]\nV\u00ed d\u1ee5: VCB 1012345678 150k Tien cafe"
                : "Format: <Bank> <Account> [Amount] [Memo]\nExample: VCB 1012345678 150k Coffee",
            "VCB 1012345678 150k Tien cafe", pf.toString(),
            android.text.InputType.TYPE_CLASS_TEXT, 160,
            vi ? "T\u1ea1o th\u1ebb QR" : "Build QR Card",
            raw -> {
                if (raw == null || raw.trim().isEmpty()) return;
                String[] parts = raw.trim().split("\\s+");
                if (parts.length < 2) {
                    Toast.makeText(activity,
                        vi ? "Nh\u1eadp \u00edt nh\u1ea5t <T\u00ean ng\u00e2n h\u00e0ng> <S\u1ed1 t\u00e0i kho\u1ea3n>" : "Enter at least <Bank> <Account>",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                String bin = resolveBinFromBankLabel(parts[0]);
                String acct = parts[1].replaceAll("[^0-9A-Za-z]", "");
                long amount = 0L;
                StringBuilder memo = new StringBuilder();
                int idx = 2;
                if (idx < parts.length) {
                    long parsedAmt = ZaloBillSplitterStudio.parseVndAmount(parts[idx]);
                    if (parsedAmt > 0L) {
                        amount = parsedAmt;
                        idx++;
                    }
                }
                for (int i = idx; i < parts.length; i++) {
                    if (memo.length() > 0) memo.append(' ');
                    memo.append(parts[i]);
                }
                if (bin.isEmpty()) {
                    Toast.makeText(activity,
                        vi ? ("Ch\u01b0a nh\u1eadn di\u1ec7n \u0111\u01b0\u1ee3c ng\u00e2n h\u00e0ng '" + parts[0] + "' (h\u1ed7 tr\u1ee3 VCB, TCB, MB, BIDV, ACB, TPB, VPB...)")
                            : ("Unknown bank '" + parts[0] + "' (try VCB, TCB, MB, BIDV, ACB, TPB...)"),
                        Toast.LENGTH_LONG).show();
                    return;
                }
                showGeneratedCard(activity, vi, bin, acct, amount, memo.toString());
            });
    }

    private static void showGeneratedCard(Activity activity, boolean vi, String bin, String acct, long amount, String memo) {
        String payload = buildVietQrPayload(bin, acct, amount, memo);
        if (payload.isEmpty()) {
            Toast.makeText(activity, vi ? "S\u1ed1 t\u00e0i kho\u1ea3n kh\u00f4ng h\u1ee3p l\u1ec7 (6\u201324 k\u00fd t\u1ef1)" : "Invalid account number", Toast.LENGTH_LONG).show();
            return;
        }
        String bank = lookupBankName(bin);
        ZaloVietQrCardRenderer.CardSpec spec = new ZaloVietQrCardRenderer.CardSpec(
            payload, bin, bank, acct, amount, sanitizeAsciiMemo(memo), "", null);
        ZaloVietQrCardRenderer.showLiveQrCardSheet(activity, spec, vi);
    }

    private static void promptAuditVietQr(Activity activity, boolean vi) {
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "Soi & Kiểm tra chuỗi VietQR" : "Audit Raw VietQR Payload",
            vi ? "Dán chuỗi QR (bắt đầu bằng 000201...) để kiểm tra ngân hàng & CRC-16 chống sửa đổi"
                : "Paste raw EMVCo QR string (starts with 000201...) to verify bank & CRC-16 integrity",
            "00020101021138570010A000000727...", "",
            android.text.InputType.TYPE_CLASS_TEXT, 512,
            vi ? "Kiểm tra" : "Verify",
            raw -> {
                VietQrAuditResult r = parseAndVerifyVietQr(raw);
                int score = !r.validEmv ? 0 : (r.crcValid && r.warning.isEmpty() ? 100 : (r.crcValid ? 75 : 20));
                String body = score + "/100\n"
                    + "\u2022 " + (vi ? "Chuẩn EMVCo: " : "EMVCo Format: ") + (r.validEmv ? "✓" : "⚠ Invalid") + "\n"
                    + "\u2022 CRC-16: " + (r.crcValid ? (vi ? "✓ Nguyên vẹn" : "✓ Verified") : (vi ? "⚠ SAI MÃ KIỂM TRA!" : "⚠ MISMATCH!")) + "\n"
                    + (!r.bankName.isEmpty() ? ("\u2022 " + (vi ? "Ngân hàng: " : "Bank: ") + r.bankName + " (" + r.bankBin + ")\n") : "")
                    + (!r.accountNumber.isEmpty() ? ("\u2022 " + (vi ? "Số tài khoản: " : "Account: ") + r.accountNumber + "\n") : "")
                    + (!r.amountVnd.isEmpty() ? ("\u2022 " + (vi ? "Số tiền: " : "Amount: ") + r.amountVnd + " VND\n") : "")
                    + (!r.memo.isEmpty() ? ("\u2022 " + (vi ? "Nội dung: " : "Memo: ") + r.memo + "\n") : "")
                    + (!r.warning.isEmpty() ? ("\u2022 " + (vi ? "Cảnh báo: ⚠ " : "Warning: ⚠ ") + r.warning) : "");
                AuroraComponents.showGlassMessageModal(activity, ZaloUi.brandSpec(activity),
                    vi ? "Kết quả Soi VietQR Ngoại tuyến" : "Offline VietQR Audit Result",
                    r.crcValid ? (vi ? "Kiểm tra hoàn tất không kết nối mạng" : "Offline integrity verification complete")
                        : (vi ? "Cảnh báo chuỗi QR có dấu hiệu bất thường" : "Warning: anomalous QR checksum"),
                    body, false,
                    !r.accountNumber.isEmpty() ? (vi ? "Chép STK" : "Copy Account") : null,
                    !r.accountNumber.isEmpty() ? () -> {
                        copySensitive(activity, "STK", r.accountNumber);
                        Toast.makeText(activity, vi ? "Đã chép STK" : "Account copied", Toast.LENGTH_SHORT).show();
                    } : null,
                    vi ? "Đóng" : "Close", null, null, null);
            });
    }

    private static void copySensitive(Context ctx, String label, String text) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
        }
    }
}
