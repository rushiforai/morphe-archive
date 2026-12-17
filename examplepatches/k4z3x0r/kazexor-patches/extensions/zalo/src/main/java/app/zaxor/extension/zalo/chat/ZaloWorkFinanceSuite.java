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
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Clean-room Work, Finance &amp; CRM engine bundling 5 high-value offline workflows inside
 * existing Zalo Flagship Suites (keeps portfolio at exactly 50 patches):
 * <ol>
 *   <li>Offline Bank Slip OCR Ledger + UTF-8 BOM CSV Export ({@code BANK_SLIP_LEDGER})</li>
 *   <li>Scheduled Send Reminder Queue ({@code SCHEDULED_SEND_QUEUE})</li>
 *   <li>Smart Template Variables ({@code {ten}}, {@code {ngay}}, {@code {gio}}, {@code {stk}})</li>
 *   <li>Smart OCR Entity Split (VN Phone, Email, Bank Account, Address, URL)</li>
 *   <li>Local Contact Milestones / Anniversary Countdown ({@code CONTACT_MILESTONES})</li>
 * </ol>
 */
public final class ZaloWorkFinanceSuite {
    private static final String PREF_BANK_LEDGER = "zaxor_bank_slip_ledger_json";
    private static final String PREF_SCHEDULED_QUEUE = "zaxor_scheduled_send_queue_json";
    private static final String PREF_MILESTONES = "zaxor_contact_milestones_json";

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
        "(?i)(?:[+-]?\\s*)?(\\d{1,3}(?:[.,]\\d{3})+)(?:\\s*(?:vnd|vn\u0111|\u0111|d))?"
    );
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile(
        "(?<!\\d)(?:\\+?84|0)(?:3|5|7|8|9)\\d{8}(?!\\d)"
    );
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
    );
    private static final Pattern ACCOUNT_PATTERN = Pattern.compile(
        "(?i)(?:stk|s\u1ed1 tk|t\u00e0i kho\u1ea3n|account)\\s*[:#-]?\\s*(\\d{8,16})"
    );
    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://[^\\s<>\"']+"
    );

    private static final String[] VN_BANKS = {
        "Vietcombank", "VCB", "Techcombank", "TCB", "MBBank", "MB", "BIDV",
        "VietinBank", "Agribank", "ACB", "VPBank", "TPBank", "Sacombank", "MoMo", "ZaloPay"
    };

    private ZaloWorkFinanceSuite() { }

    // ==================== #3 Offline Bank Slip OCR Ledger ====================

    public static final class BankSlipEntry {
        public final String bank;
        public final long amountVnd;
        public final String note;
        public final long timestampMs;

        public BankSlipEntry(String bank, long amountVnd, String note, long timestampMs) {
            this.bank = bank;
            this.amountVnd = amountVnd;
            this.note = note;
            this.timestampMs = timestampMs;
        }
    }

    /** Extracts bank name and VND amount from OCR text of a VN bank transfer receipt. */
    public static BankSlipEntry parseBankSlipOcr(String ocrText, long nowMs) {
        if (ocrText == null || ocrText.trim().isEmpty()) return null;
        String detectedBank = "Bank";
        String lower = ocrText.toLowerCase(Locale.ROOT);
        for (String b : VN_BANKS) {
            if (lower.contains(b.toLowerCase(Locale.ROOT))) {
                detectedBank = b;
                break;
            }
        }
        long bestAmount = 0L;
        Matcher m = AMOUNT_PATTERN.matcher(ocrText);
        while (m.find()) {
            String digits = m.group(1).replace(".", "").replace(",", "");
            try {
                long val = Long.parseLong(digits);
                if (val >= 1_000L && val <= 10_000_000_000L && val > bestAmount) {
                    bestAmount = val;
                }
            } catch (NumberFormatException ignored) { }
        }
        if (bestAmount <= 0L) return null;
        String compactNote = ocrText.replace('\n', ' ').replace('\r', ' ').trim();
        if (compactNote.length() > 96) compactNote = compactNote.substring(0, 96);
        return new BankSlipEntry(detectedBank, bestAmount, compactNote, nowMs);
    }

    public static void recordBankSlip(Context context, BankSlipEntry entry) {
        if (context == null || entry == null) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        try {
            JSONArray arr = new JSONArray(sp.getString(PREF_BANK_LEDGER, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("bank", entry.bank);
            obj.put("amount", entry.amountVnd);
            obj.put("note", entry.note);
            obj.put("ts", entry.timestampMs);
            arr.put(obj);
            while (arr.length() > 500) arr.remove(0);
            sp.edit().putString(PREF_BANK_LEDGER, arr.toString()).apply();
        } catch (Throwable ignored) { }
    }

    public static List<BankSlipEntry> loadBankLedger(Context context) {
        List<BankSlipEntry> out = new ArrayList<>();
        if (context == null) return out;
        try {
            JSONArray arr = new JSONArray(ZaxorPrefs.of(context).getString(PREF_BANK_LEDGER, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new BankSlipEntry(
                    o.optString("bank", "Bank"),
                    o.optLong("amount", 0L),
                    o.optString("note", ""),
                    o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) { }
        return out;
    }

    /** Exports ledger to UTF-8 BOM CSV so Vietnamese Excel opens without mojibake. */
    public static String exportBankLedgerCsv(List<BankSlipEntry> entries) {
        StringBuilder sb = new StringBuilder("\uFEFFTimestamp,Bank,Amount_VND,Note\n");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        if (entries != null) {
            for (BankSlipEntry e : entries) {
                String safeNote = (e.note == null ? "" : e.note).replace("\"", "\"\"");
                sb.append('"').append(fmt.format(new Date(e.timestampMs))).append("\",");
                sb.append('"').append(e.bank).append("\",");
                sb.append(e.amountVnd).append(',');
                sb.append('"').append(safeNote).append("\"\n");
            }
        }
        return sb.toString();
    }

    // ==================== #4 Scheduled Send Reminder Queue ====================

    public static final class ScheduledDraft {
        public final String id;
        public final String recipientName;
        public final String messageText;
        public final long dueAtMs;

        public ScheduledDraft(String id, String recipientName, String messageText, long dueAtMs) {
            this.id = id;
            this.recipientName = recipientName;
            this.messageText = messageText;
            this.dueAtMs = dueAtMs;
        }
    }

    public static void addScheduledDraft(Context context, ScheduledDraft draft) {
        if (context == null || draft == null || draft.messageText == null || draft.messageText.trim().isEmpty()) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        try {
            JSONArray arr = new JSONArray(sp.getString(PREF_SCHEDULED_QUEUE, "[]"));
            JSONObject o = new JSONObject();
            o.put("id", draft.id);
            o.put("to", draft.recipientName == null ? "" : draft.recipientName);
            o.put("msg", draft.messageText);
            o.put("due", draft.dueAtMs);
            arr.put(o);
            sp.edit().putString(PREF_SCHEDULED_QUEUE, arr.toString()).apply();
        } catch (Throwable ignored) { }
    }

    public static List<ScheduledDraft> listDueScheduledDrafts(Context context, long nowMs) {
        List<ScheduledDraft> due = new ArrayList<>();
        if (context == null) return due;
        try {
            JSONArray arr = new JSONArray(ZaxorPrefs.of(context).getString(PREF_SCHEDULED_QUEUE, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                long dueAt = o.optLong("due", Long.MAX_VALUE);
                if (dueAt <= nowMs) {
                    due.add(new ScheduledDraft(
                        o.optString("id", ""),
                        o.optString("to", ""),
                        o.optString("msg", ""),
                        dueAt));
                }
            }
        } catch (Throwable ignored) { }
        return due;
    }

    // ==================== #13 Smart Template Variables ====================

    /** Expands dynamic work-template placeholders: {ten}, {ngay}, {gio}, {stk}. */
    public static String expandTemplateVariables(String template, String contactName, String defaultStk, long nowMs) {
        if (template == null || template.isEmpty()) return "";
        Date now = new Date(nowMs);
        String dateStr = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(now);
        String timeStr = new SimpleDateFormat("HH:mm", Locale.US).format(now);
        String safeName = (contactName != null && !contactName.trim().isEmpty()) ? contactName.trim() : "b\u1ea1n";
        String safeStk = (defaultStk != null && !defaultStk.trim().isEmpty()) ? defaultStk.trim() : "";
        return template
            .replace("{ten}", safeName)
            .replace("{name}", safeName)
            .replace("{ngay}", dateStr)
            .replace("{date}", dateStr)
            .replace("{gio}", timeStr)
            .replace("{time}", timeStr)
            .replace("{stk}", safeStk);
    }

    // ==================== #18 Smart OCR Entity Split ====================

    public static final class ExtractedEntities {
        public final List<String> phones = new ArrayList<>();
        public final List<String> emails = new ArrayList<>();
        public final List<String> bankAccounts = new ArrayList<>();
        public final List<String> urls = new ArrayList<>();
    }

    /** Splits raw OCR text from a business card or screenshot into actionable VN entities. */
    public static ExtractedEntities extractOcrEntities(String rawText) {
        ExtractedEntities res = new ExtractedEntities();
        if (rawText == null || rawText.trim().isEmpty()) return res;
        Matcher mp = VN_PHONE_PATTERN.matcher(rawText);
        while (mp.find()) {
            String v = mp.group().trim();
            if (!res.phones.contains(v)) res.phones.add(v);
        }
        Matcher me = EMAIL_PATTERN.matcher(rawText);
        while (me.find()) {
            String v = me.group().trim();
            if (!res.emails.contains(v)) res.emails.add(v);
        }
        Matcher ma = ACCOUNT_PATTERN.matcher(rawText);
        while (ma.find()) {
            String v = ma.group(1).trim();
            if (!res.bankAccounts.contains(v)) res.bankAccounts.add(v);
        }
        Matcher mu = URL_PATTERN.matcher(rawText);
        while (mu.find()) {
            String v = mu.group().trim();
            if (!res.urls.contains(v)) res.urls.add(v);
        }
        return res;
    }

    // ==================== #19 Local Contact Milestones ====================

    public static final class ContactMilestone {
        public final String contactName;
        public final String label;
        public final int month; // 1..12
        public final int day;   // 1..31

        public ContactMilestone(String contactName, String label, int month, int day) {
            this.contactName = contactName;
            this.label = label;
            this.month = month;
            this.day = day;
        }
    }

    /** Computes days remaining until the next occurrence of (month, day) from {@code nowMs}. */
    public static int daysUntilMilestone(int month, int day, long nowMs) {
        if (month < 1 || month > 12 || day < 1 || day > 31) return -1;
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(nowMs);
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar target = (Calendar) today.clone();
        target.set(Calendar.MONTH, month - 1);
        target.set(Calendar.DAY_OF_MONTH, Math.min(day, target.getActualMaximum(Calendar.DAY_OF_MONTH)));
        if (target.before(today)) {
            target.add(Calendar.YEAR, 1);
            target.set(Calendar.DAY_OF_MONTH, Math.min(day, target.getActualMaximum(Calendar.DAY_OF_MONTH)));
        }
        long diffMs = target.getTimeInMillis() - today.getTimeInMillis();
        return (int) Math.round(diffMs / 86_400_000.0);
    }

    public static void saveMilestone(Context context, ContactMilestone m) {
        if (context == null || m == null) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        try {
            JSONArray arr = new JSONArray(sp.getString(PREF_MILESTONES, "[]"));
            JSONObject o = new JSONObject();
            o.put("who", m.contactName);
            o.put("label", m.label);
            o.put("m", m.month);
            o.put("d", m.day);
            arr.put(o);
            sp.edit().putString(PREF_MILESTONES, arr.toString()).apply();
        } catch (Throwable ignored) { }
    }

    // ==================== Interactive Studio Sheet ====================

    public static void openStudio(Activity activity, boolean darkMode, boolean vi, Runnable onRefresh) {
        if (activity == null || activity.isFinishing()) return;
        List<BankSlipEntry> ledger = loadBankLedger(activity);
        long totalVnd = 0L;
        for (BankSlipEntry e : ledger) totalVnd += e.amountVnd;
        String[] items = {
            vi ? "S\u1ed5 chi ti\u00eau OCR chuy\u1ec3n kho\u1ea3n (" + ledger.size() + " bill \u2022 " + totalVnd + " \u0111) \u2014 Ch\u00e9p CSV"
               : "Bank Slip OCR Ledger (" + ledger.size() + " entries) \u2014 Copy CSV",
            (ZaxorPrefs.bool(activity, ZaxorPrefs.SCHEDULED_SEND_QUEUE, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "H\u00e0ng \u0111\u1ee3i h\u1eb9n gi\u1edd nh\u1eafc g\u1eedi tin nh\u1eafn" : "Scheduled Send Reminder Queue"),
            (ZaxorPrefs.bool(activity, ZaxorPrefs.SMART_TEMPLATE_VARS, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Bi\u1ebfn m\u1eabu th\u00f4ng minh {ten} {ngay} {gio} {stk}" : "Smart Template Variables {ten} {ngay} {stk}"),
            (ZaxorPrefs.bool(activity, ZaxorPrefs.SMART_OCR_ENTITIES, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "T\u00e1ch nhanh S\u0110T / STK / Email t\u1eeb \u1ea3nh OCR" : "Smart OCR Entity Split (Phone/Bank/Email)"),
            (ZaxorPrefs.bool(activity, ZaxorPrefs.CONTACT_MILESTONES, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Nh\u1eafc ng\u00e0y k\u1ef7 ni\u1ec7m / h\u1ea1n h\u1ee3p \u0111\u1ed3ng c\u1ee5c b\u1ed9" : "Local Contact Milestones & Birthdays")
        };
        new AlertDialog.Builder(activity, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(activity, darkMode).dark))
            .setTitle(vi ? "C\u00f4ng Vi\u1ec7c, S\u1ed5 Bill OCR & CRM" : "Work, Bank Ledger & CRM Suite")
            .setItems(items, (dlg, which) -> {
                SharedPreferences sp = ZaxorPrefs.of(activity);
                if (which == 0) {
                    String csv = exportBankLedgerCsv(ledger);
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Zalo Bank Ledger CSV", csv));
                    Toast.makeText(activity, vi ? "\u0110\u00e3 sao ch\u00e9p CSV s\u1ed5 chi ti\u00eau (UTF-8 Excel)!" : "Copied Bank Ledger CSV!", Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    sp.edit().putBoolean(ZaxorPrefs.SCHEDULED_SEND_QUEUE, !sp.getBoolean(ZaxorPrefs.SCHEDULED_SEND_QUEUE, false)).apply();
                } else if (which == 2) {
                    sp.edit().putBoolean(ZaxorPrefs.SMART_TEMPLATE_VARS, !sp.getBoolean(ZaxorPrefs.SMART_TEMPLATE_VARS, false)).apply();
                } else if (which == 3) {
                    sp.edit().putBoolean(ZaxorPrefs.SMART_OCR_ENTITIES, !sp.getBoolean(ZaxorPrefs.SMART_OCR_ENTITIES, false)).apply();
                } else if (which == 4) {
                    sp.edit().putBoolean(ZaxorPrefs.CONTACT_MILESTONES, !sp.getBoolean(ZaxorPrefs.CONTACT_MILESTONES, false)).apply();
                }
                if (onRefresh != null) onRefresh.run();
            })
            .setNegativeButton(vi ? "\u0110\u00f3ng" : "Close", null)
            .show();
    }
}
