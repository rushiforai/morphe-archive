/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * 100% offline chat entity extractor that scans Zalo's local message store ({@code Lxng})
 * for Vietnamese bank accounts (STK), phone numbers, links (cross-checked with
 * {@link PhishingLinkGuard}), and courier tracking codes (SPX, GHN, GHTK, VTP, J&T, EMS, NJV).
 */
public final class ChatEntityExtractor {
    private static final String TAG = "ChatEntityExtractor";
    public static final int MENU_ITEM_ID = 0x5A584545; // "ZXEE"
    public static final int CHAT_INFO_ROW_ID = 0x4e82;
    public static final int DEFAULT_SCAN_LIMIT = 1500;

    public static final int TYPE_ALL = 0;
    public static final int TYPE_BANK = 1;
    public static final int TYPE_PHONE = 2;
    public static final int TYPE_LINK = 3;
    public static final int TYPE_TRACKING = 4;

    private static final ExecutorService SCAN_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-entity-extract");
        t.setDaemon(true);
        return t;
    });

    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://[^\\s<>\"'\\u0000-\\u001F]+",
        Pattern.CASE_INSENSITIVE
    );

    // Vietnamese mobile (+84 / 84 / 0 followed by 3|5|7|8|9 + 8 digits) or 1800/1900 hotlines.
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile(
        "(?<![0-9A-Za-z])(?:(?:\\+?84|0)[\\s.-]?[35789](?:[\\s.-]?\\d){8}|1[89]00(?:[\\s.-]?\\d){4,6})(?![0-9])"
    );

    // Candidate bank account number: 8..19 digits allowing single spaces or dashes between groups.
    private static final Pattern ACCOUNT_NUM_PATTERN = Pattern.compile(
        "(?<![0-9A-Za-z])(?:\\d[\\s-]?){7,18}\\d(?![0-9A-Za-z])"
    );

    // High-confidence Vietnamese courier tracking codes.
    private static final Pattern TRACKING_EXPLICIT_PATTERN = Pattern.compile(
        "(?<![0-9A-Za-z])(?:"
            + "SPXVN[0-9A-Z]{8,16}"
            + "|S\\d{6,10}\\.[A-Z0-9]{2,6}\\.[A-Z0-9]{2,6}"
            + "|GHN[0-9A-Z]{6,14}"
            + "|GHTK[0-9A-Z]{6,14}"
            + "|VTP[0-9]{8,15}"
            + "|JT[0-9]{10,14}"
            + "|NJV[A-Z0-9]{8,16}"
            + "|BEST[0-9A-Z]{8,14}"
            + "|E[A-Z][0-9]{9}VN"
            + "|[RCV][A-Z][0-9]{9}VN"
            + ")(?![0-9A-Za-z])",
        Pattern.CASE_INSENSITIVE
    );

    // Contextual GHN 8-char alphanumeric codes (e.g. GYN8A4BC) only when tracking keywords appear nearby.
    private static final Pattern TRACKING_CONTEXTUAL_GHN = Pattern.compile(
        "(?<![0-9A-Za-z])G[A-Z0-9]{7}(?![0-9A-Za-z])"
    );

    private static final String[][] BANK_ALIASES = {
        { "vietcombank", "Vietcombank" }, { "vcb", "Vietcombank" },
        { "techcombank", "Techcombank" }, { "tcb", "Techcombank" },
        { "vietinbank", "VietinBank" }, { "ctg", "VietinBank" },
        { "bidv", "BIDV" },
        { "agribank", "Agribank" },
        { "mbbank", "MBBank" }, { "mb bank", "MBBank" }, { "quan doi", "MBBank" },
        { "acb", "ACB" },
        { "vpbank", "VPBank" }, { "vpb", "VPBank" },
        { "tpbank", "TPBank" }, { "tpb", "TPBank" }, { "tien phong", "TPBank" },
        { "sacombank", "Sacombank" }, { "stb", "Sacombank" },
        { "hdbank", "HDBank" },
        { "vib", "VIB" },
        { "shb", "SHB" },
        { "ocb", "OCB" },
        { "msb", "MSB" }, { "maritime", "MSB" },
        { "seabank", "SeABank" },
        { "eximbank", "Eximbank" },
        { "lpbank", "LPBank" }, { "lienviet", "LPBank" },
        { "namabank", "Nam A Bank" }, { "nam a", "Nam A Bank" },
        { "pvcombank", "PVcomBank" },
        { "bacabank", "Bac A Bank" }, { "bac a", "Bac A Bank" },
        { "shinhan", "Shinhan Bank" },
        { "woori", "Woori Bank" },
        { "timo", "Timo" },
        { "cake", "CAKE" },
        { "momo", "MoMo" },
        { "zalopay", "ZaloPay" },
        { "viettel money", "Viettel Money" }, { "viettelpay", "Viettel Money" }
    };

    private static final String[] BANK_CONTEXT_KEYWORDS = {
        "stk", "so tai khoan", "tai khoan", "chuyen khoan", "ck ", " ck", "ngan hang", "bank", "ibanking", "qr"
    };

    private static final String[] TRACKING_CONTEXT_KEYWORDS = {
        "van don", "ma don", "ship", "giao hang", "buu cuc", "ghn", "ghtk", "spx", "viettel post", "j&t", "tracking"
    };

    private ChatEntityExtractor() { }

    public static String bakedStoreGetterClass() { return "png"; }
    public static String bakedStoreGetterMethod() { return "a"; }
    public static String bakedListMessagesMethod() { return "s"; }
    public static String bakedMessageTextField() { return "f"; }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_ENTITY_EXTRACTOR, false);
    }

    public static final class MessageSnippet {
        public final String sender;
        public final long timestamp;
        public final String text;

        public MessageSnippet(String sender, long timestamp, String text) {
            this.sender = sender == null ? "" : sender;
            this.timestamp = timestamp;
            this.text = text == null ? "" : text;
        }
    }

    public static final class Entity {
        public final int type;
        public final String value;
        public final String label;
        public final String sender;
        public final long timestamp;
        public final String preview;
        public final boolean suspiciousLink;

        public Entity(int type, String value, String label, String sender,
                long timestamp, String preview, boolean suspiciousLink) {
            this.type = type;
            this.value = value == null ? "" : value;
            this.label = label == null ? "" : label;
            this.sender = sender == null ? "" : sender;
            this.timestamp = timestamp;
            this.preview = preview == null ? "" : preview;
            this.suspiciousLink = suspiciousLink;
        }
    }

    /** Convenience helper to extract entities from a single block of text (used by ImageOcrTool & tests). */
    public static List<Entity> extractFromSingleText(String text) {
        if (text == null || text.trim().isEmpty()) return Collections.emptyList();
        return extractEntities(Collections.singletonList(new MessageSnippet("", 0L, text)));
    }

    /**
     * Pure deterministic chat entity extractor (unit-tested directly without Android framework).
     * Scans messages newest-first so deduplicated entries keep the most recent occurrence.
     */
    public static List<Entity> extractEntities(List<MessageSnippet> messages) {
        if (messages == null || messages.isEmpty()) return Collections.emptyList();

        List<MessageSnippet> ordered = new ArrayList<>(messages);
        Collections.sort(ordered, (a, b) -> Long.compare(b.timestamp, a.timestamp));

        Map<String, Entity> dedup = new LinkedHashMap<>();

        for (MessageSnippet msg : ordered) {
            if (msg == null || msg.text == null || msg.text.trim().isEmpty()) continue;
            String text = msg.text;
            String preview = compactPreview(text, 90);
            String folded = foldVietnamese(text);

            // 1. Links (track matched spans so URLs with numeric IDs aren't misread as bank/phone numbers)
            List<int[]> urlSpans = new ArrayList<>();
            Matcher urlM = URL_PATTERN.matcher(text);
            while (urlM.find()) {
                String cleanUrl = trimTrailingPunctuation(urlM.group());
                if (cleanUrl.length() < 10) continue;
                urlSpans.add(new int[] { urlM.start(), urlM.start() + cleanUrl.length() });
                PhishingLinkGuard.Analysis analysis = PhishingLinkGuard.analyzeUrl(cleanUrl);
                String key = TYPE_LINK + ":" + cleanUrl.toLowerCase(Locale.ROOT);
                if (!dedup.containsKey(key)) {
                    String hostLabel = analysis.displayHost.isEmpty() ? analysis.host : analysis.displayHost;
                    dedup.put(key, new Entity(TYPE_LINK, cleanUrl, hostLabel, msg.sender,
                        msg.timestamp, preview, analysis.isSuspicious()));
                }
            }

            // 2. Courier tracking codes
            List<int[]> trackingSpans = new ArrayList<>();
            Matcher trkM = TRACKING_EXPLICIT_PATTERN.matcher(text);
            while (trkM.find()) {
                if (overlapsAny(trkM.start(), trkM.end(), urlSpans)) continue;
                String code = trkM.group().toUpperCase(Locale.ROOT);
                trackingSpans.add(new int[] { trkM.start(), trkM.end() });
                String key = TYPE_TRACKING + ":" + code;
                if (!dedup.containsKey(key)) {
                    dedup.put(key, new Entity(TYPE_TRACKING, code, classifyCourier(code),
                        msg.sender, msg.timestamp, preview, false));
                }
            }
            if (containsAnyKeyword(folded, TRACKING_CONTEXT_KEYWORDS)) {
                Matcher ghnM = TRACKING_CONTEXTUAL_GHN.matcher(text);
                while (ghnM.find()) {
                    if (overlapsAny(ghnM.start(), ghnM.end(), urlSpans)
                            || overlapsAny(ghnM.start(), ghnM.end(), trackingSpans)) continue;
                    String code = ghnM.group();
                    if (hasLetterAndDigit(code)) {
                        String key = TYPE_TRACKING + ":" + code;
                        if (!dedup.containsKey(key)) {
                            dedup.put(key, new Entity(TYPE_TRACKING, code, "GHN",
                                msg.sender, msg.timestamp, preview, false));
                        }
                    }
                }
            }

            // 3. Bank accounts (STK) — requires bank alias or STK/transfer keyword in message
            String detectedBank = detectBankName(folded);
            boolean hasBankContext = !detectedBank.isEmpty() || containsAnyKeyword(folded, BANK_CONTEXT_KEYWORDS);
            List<String> extractedBankDigits = new ArrayList<>();
            if (hasBankContext) {
                Matcher accM = ACCOUNT_NUM_PATTERN.matcher(text);
                while (accM.find()) {
                    if (overlapsAny(accM.start(), accM.end(), urlSpans)
                            || overlapsAny(accM.start(), accM.end(), trackingSpans)) continue;
                    String digits = accM.group().replaceAll("[^0-9]", "");
                    if (digits.length() < 8 || digits.length() > 19) continue;
                    if (looksLikeDateStamp(digits)) continue;
                    if (isVnHotlineDigits(digits)) continue;
                    boolean isWalletPhone = "MoMo".equals(detectedBank) || "ZaloPay".equals(detectedBank)
                        || "Viettel Money".equals(detectedBank);
                    // Exclude plain 10-digit VN mobile numbers unless explicitly an e-wallet or STK-prefixed
                    if (isVnMobileDigits(digits) && !isWalletPhone && !isPrecededByStkKeyword(text, accM.start())) {
                        continue;
                    }
                    extractedBankDigits.add(digits);
                    String key = TYPE_BANK + ":" + digits;
                    if (!dedup.containsKey(key)) {
                        String bankTag = detectedBank.isEmpty() ? "STK" : detectedBank;
                        dedup.put(key, new Entity(TYPE_BANK, digits, bankTag,
                            msg.sender, msg.timestamp, preview, false));
                    }
                }
            }

            // 4. Vietnamese phone numbers
            Matcher phoneM = VN_PHONE_PATTERN.matcher(text);
            while (phoneM.find()) {
                if (overlapsAny(phoneM.start(), phoneM.end(), urlSpans)
                        || overlapsAny(phoneM.start(), phoneM.end(), trackingSpans)) continue;
                String normalized = normalizeVnPhone(phoneM.group());
                if (normalized == null) continue;
                // Avoid double-reporting an exact bank STK as a phone number unless user has a wallet
                if (extractedBankDigits.contains(normalized) && !"MoMo".equals(detectedBank)) continue;
                String key = TYPE_PHONE + ":" + normalized;
                if (!dedup.containsKey(key)) {
                    String carrier = normalized.startsWith("1800") || normalized.startsWith("1900")
                        ? "Hotline" : "SĐT";
                    dedup.put(key, new Entity(TYPE_PHONE, normalized, carrier,
                        msg.sender, msg.timestamp, preview, false));
                }
            }
        }

        return new ArrayList<>(dedup.values());
    }

    /** Pure filter helper for chips & search query. */
    public static List<Entity> filterEntities(List<Entity> all, int typeFilter, String query) {
        if (all == null || all.isEmpty()) return Collections.emptyList();
        String q = query == null ? "" : foldVietnamese(query.trim());
        List<Entity> out = new ArrayList<>();
        for (Entity e : all) {
            if (typeFilter != TYPE_ALL && e.type != typeFilter) continue;
            if (!q.isEmpty()) {
                boolean match = foldVietnamese(e.value).contains(q)
                    || foldVietnamese(e.label).contains(q)
                    || foldVietnamese(e.sender).contains(q)
                    || foldVietnamese(e.preview).contains(q);
                if (!match) continue;
            }
            out.add(e);
        }
        return out;
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, context);
                    Drawable icon = ZaloUi.zdsIcon(context, "search", ZaloUi.isDarkMode(context, null));
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon,
                        vi ? "Trích xuất STK / SĐT / Link" : "Extract Bank / Phone / Links"));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CHAT_ENTITY_EXTRACTOR, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                openForConversation(context, convId, title);
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CHAT_ENTITY_EXTRACTOR; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CHAT_ENTITY_EXTRACTOR);
                if (!isEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, context);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_search_line_24", "zds_ic_my_documents_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Trích xuất STK · SĐT · Link · Vận đơn (Aurora)" : "Extract Bank · Phone · Links · Tracking (Aurora)",
                    vi ? "Quét cục bộ tin nhắn để gom nhanh số tài khoản, SĐT, link và mã vận đơn"
                        : "Offline scan of local messages for bank accounts, phones, links & tracking codes", null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                openForConversation(null, chat.uid, chat.name());
                return false;
            }
        });
    }

    public static void openForConversation(Context context, String convId, String chatName) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || convId == null || convId.isEmpty()) return;
        ChatReadScope scope = ChatReadScope.capture(Patch.CHAT_ENTITY_EXTRACTOR, convId);
        if (scope == null) return;
        if (BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để trích xuất thông tin hội thoại đã khóa" : "Authenticate to inspect locked chat",
                () -> scanAndShow(activity, convId, chatName, scope, true));
            return;
        }
        scanAndShow(activity, convId, chatName, scope, false);
    }

    private static void scanAndShow(Activity activity, String convId, String chatName,
            ChatReadScope scope, boolean authorized) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !scope.canRead(activity, authorized)) return;
        Context appCtx = activity.getApplicationContext();
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
        String label = (chatName != null && !chatName.trim().isEmpty()) ? chatName.trim() : convId;

        Toast.makeText(activity,
            vi ? "Đang quét STK, SĐT, Link & Mã vận đơn..." : "Scanning messages for Bank, Phone, Links & Tracking...",
            Toast.LENGTH_SHORT).show();

        Handler main = new Handler(Looper.getMainLooper());
        SCAN_EXECUTOR.execute(() -> {
            try {
                if (!scope.canRead(appCtx, authorized)) return;
                List<MessageSnippet> msgs = loadLocalMessages(convId, DEFAULT_SCAN_LIMIT, vi);
                if (!scope.canRead(appCtx, authorized)) return;
                List<Entity> entities = extractEntities(msgs);
                Hits.chatEntityExtractor();
                main.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed() || ZaloEnv.resumedActivity(appCtx) != activity
                            || !scope.canRead(activity, authorized)) return;
                    showResultsPage(activity, label, entities, msgs.size(), vi);
                });
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CHAT_ENTITY_EXTRACTOR, TAG, "entity scan failed", failure);
                main.post(() -> Toast.makeText(appCtx,
                    vi ? "Không thể trích xuất dữ liệu hội thoại" : "Failed to extract chat entities",
                    Toast.LENGTH_LONG).show());
            }
        });
    }

    /** Public modal viewer reusable by both ChatEntityExtractor and ImageOcrTool. */
    public static void showResultsPage(Activity activity, String titleLabel, List<Entity> allEntities,
            int scannedMsgCount, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());

        String pageTitle = (vi ? "Trích xuất thông tin" : "Extracted Entities")
            + (titleLabel != null && !titleLabel.isEmpty() ? " · " + titleLabel : "");
        Dialog page = ZaloUi.page(activity, pageTitle, darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        // Summary line
        TextView summary = ZaloUi.text(activity,
            vi
                ? "Tìm thấy " + allEntities.size() + " mục từ " + scannedMsgCount + " tin nhắn cục bộ (chạm để sao chép)"
                : "Found " + allEntities.size() + " items across " + scannedMsgCount + " local messages (tap to copy)",
            darkMode);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        summary.setTextColor(ZaloUi.secondaryText(darkMode));
        summary.setPadding(ZaloUi.px(activity, 16), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 8));
        list.addView(summary);

        // Search input
        EditText search = new EditText(activity);
        search.setHint(vi ? "Tìm STK, tên ngân hàng, SĐT, mã vận đơn..." : "Search bank, phone, link, tracking...");
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextColor(ZaloUi.primaryText(activity, darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(darkMode ? 0xFF1D222B : 0xFFF1F4F9);
        searchBg.setCornerRadius(ZaloUi.px(activity, 12));
        search.setBackground(searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(activity, 16), 0, ZaloUi.px(activity, 16), ZaloUi.px(activity, 10));
        list.addView(search, searchLp);

        // Count per category
        int cBank = 0, cPhone = 0, cLink = 0, cTrack = 0;
        for (Entity e : allEntities) {
            if (e.type == TYPE_BANK) cBank++;
            else if (e.type == TYPE_PHONE) cPhone++;
            else if (e.type == TYPE_LINK) cLink++;
            else if (e.type == TYPE_TRACKING) cTrack++;
        }

        // Filter chips bar
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipBar = new LinearLayout(activity);
        chipBar.setOrientation(LinearLayout.HORIZONTAL);
        chipBar.setPadding(ZaloUi.px(activity, 16), 0, ZaloUi.px(activity, 16), ZaloUi.px(activity, 10));
        chipScroll.addView(chipBar);
        list.addView(chipScroll);

        LinearLayout resultsBox = new LinearLayout(activity);
        resultsBox.setOrientation(LinearLayout.VERTICAL);
        resultsBox.setPadding(ZaloUi.px(activity, 16), 0, ZaloUi.px(activity, 16), ZaloUi.px(activity, 16));
        list.addView(resultsBox);

        final int[] activeFilter = { TYPE_ALL };
        final TextView[] chipViews = new TextView[5];
        final int[] chipTypes = { TYPE_ALL, TYPE_BANK, TYPE_PHONE, TYPE_LINK, TYPE_TRACKING };
        final String[] chipLabels = {
            (vi ? "Tất cả" : "All") + " (" + allEntities.size() + ")",
            (vi ? "Ngân hàng / STK" : "Bank") + " (" + cBank + ")",
            (vi ? "SĐT" : "Phone") + " (" + cPhone + ")",
            "Link (" + cLink + ")",
            (vi ? "Vận đơn" : "Tracking") + " (" + cTrack + ")"
        };

        final Runnable[] renderHolder = new Runnable[1];
        Runnable updateChips = () -> {
            int accent = ZaloUi.accentColor(darkMode);
            for (int i = 0; i < chipViews.length; i++) {
                boolean sel = chipTypes[i] == activeFilter[0];
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(sel ? accent : (darkMode ? 0xFF232833 : 0xFFE9EDF4));
                bg.setCornerRadius(ZaloUi.px(activity, 999));
                chipViews[i].setBackground(bg);
                chipViews[i].setTextColor(sel ? 0xFFFFFFFF : ZaloUi.primaryText(activity, darkMode));
            }
        };

        for (int i = 0; i < chipTypes.length; i++) {
            final int type = chipTypes[i];
            TextView chip = new TextView(activity);
            chip.setText(chipLabels[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 7),
                ZaloUi.px(activity, 12), ZaloUi.px(activity, 7));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd(ZaloUi.px(activity, 8));
            chip.setOnClickListener(v -> {
                activeFilter[0] = type;
                updateChips.run();
                if (renderHolder[0] != null) renderHolder[0].run();
            });
            chipViews[i] = chip;
            chipBar.addView(chip, clp);
        }

        SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM HH:mm", Locale.US);
        renderHolder[0] = () -> {
            resultsBox.removeAllViews();
            String q = search.getText() == null ? "" : search.getText().toString();
            List<Entity> filtered = filterEntities(allEntities, activeFilter[0], q);
            if (filtered.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Không có mục nào khớp bộ lọc hiện tại." : "No entities match the current filter.",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(0, ZaloUi.px(activity, 24), 0, ZaloUi.px(activity, 24));
                empty.setGravity(Gravity.CENTER);
                resultsBox.addView(empty);
                return;
            }

            // Copy all filtered button
            TextView copyAll = new TextView(activity);
            copyAll.setText(vi
                ? "Sao chép tất cả (" + filtered.size() + " mục)"
                : "Copy all (" + filtered.size() + " items)");
            copyAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            copyAll.setTypeface(Typeface.DEFAULT_BOLD);
            copyAll.setTextColor(0xFFFFFFFF);
            copyAll.setGravity(Gravity.CENTER);
            copyAll.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
                ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
            GradientDrawable caBg = new GradientDrawable();
            caBg.setColor(ZaloUi.accentColor(darkMode));
            caBg.setCornerRadius(ZaloUi.px(activity, 10));
            copyAll.setBackground(caBg);
            LinearLayout.LayoutParams caLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            caLp.bottomMargin = ZaloUi.px(activity, 12);
            copyAll.setOnClickListener(v -> {
                StringBuilder sb = new StringBuilder();
                boolean hasBank = false;
                for (Entity e : filtered) {
                    if (e.type == TYPE_BANK) hasBank = true;
                    if (sb.length() > 0) sb.append('\n');
                    if (!e.label.isEmpty() && e.type == TYPE_BANK) {
                        sb.append(e.label).append(": ");
                    }
                    sb.append(e.value);
                }
                copyEntity(activity, sb.toString(), hasBank);
                Toast.makeText(activity,
                    vi ? "Đã sao chép " + filtered.size() + " mục" : "Copied " + filtered.size() + " items",
                    Toast.LENGTH_SHORT).show();
            });
            resultsBox.addView(copyAll, caLp);

            for (Entity entity : filtered) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 11),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 11));
                GradientDrawable cBg = new GradientDrawable();
                cBg.setColor(darkMode ? 0xFF1C212A : 0xFFF5F7FB);
                cBg.setCornerRadius(ZaloUi.px(activity, 12));
                if (entity.suspiciousLink) {
                    cBg.setStroke(ZaloUi.px(activity, 1), 0xFFE53935);
                }
                card.setBackground(cBg);

                LinearLayout topRow = new LinearLayout(activity);
                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView tag = new TextView(activity);
                tag.setText(entityTagText(entity, vi));
                tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                tag.setTypeface(Typeface.DEFAULT_BOLD);
                tag.setTextColor(0xFFFFFFFF);
                tag.setPadding(ZaloUi.px(activity, 8), ZaloUi.px(activity, 3),
                    ZaloUi.px(activity, 8), ZaloUi.px(activity, 3));
                GradientDrawable tagBg = new GradientDrawable();
                tagBg.setColor(entityTagColor(entity));
                tagBg.setCornerRadius(ZaloUi.px(activity, 999));
                tag.setBackground(tagBg);
                topRow.addView(tag);

                if (!entity.sender.isEmpty() || entity.timestamp > 0L) {
                    TextView meta = ZaloUi.text(activity,
                        (entity.sender.isEmpty() ? "" : entity.sender)
                            + (entity.timestamp > 0L ? " · " + dateFmt.format(new Date(entity.timestamp)) : ""),
                        darkMode);
                    meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    meta.setTextColor(ZaloUi.secondaryText(darkMode));
                    meta.setPadding(ZaloUi.px(activity, 8), 0, 0, 0);
                    topRow.addView(meta);
                }
                if (entity.type == TYPE_BANK) {
                    TextView qrPill = new TextView(activity);
                    qrPill.setText("VietQR");
                    qrPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                    qrPill.setTypeface(Typeface.DEFAULT_BOLD);
                    qrPill.setTextColor(0xFFFFFFFF);
                    qrPill.setPadding(ZaloUi.px(activity, 9), ZaloUi.px(activity, 3),
                        ZaloUi.px(activity, 9), ZaloUi.px(activity, 3));
                    GradientDrawable qrBg = new GradientDrawable();
                    qrBg.setColor(0xFF0EA5E9);
                    qrBg.setCornerRadius(ZaloUi.px(activity, 999));
                    qrPill.setBackground(qrBg);
                    LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    qrLp.setMarginStart(ZaloUi.px(activity, 8));
                    qrPill.setOnClickListener(v -> ZaloVietQrStudio.openStudioPrefilled(
                        activity, darkMode, entity.label, entity.value));
                    topRow.addView(qrPill, qrLp);
                }
                card.addView(topRow);

                TextView valView = ZaloUi.text(activity, entity.value, darkMode);
                valView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
                valView.setTypeface(Typeface.DEFAULT_BOLD);
                valView.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 3));
                card.addView(valView);

                if (!entity.preview.isEmpty() && !entity.preview.equals(entity.value)) {
                    TextView snippet = ZaloUi.text(activity, entity.preview, darkMode);
                    snippet.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    snippet.setTextColor(ZaloUi.secondaryText(darkMode));
                    snippet.setMaxLines(2);
                    card.addView(snippet);
                }

                card.setOnClickListener(v -> {
                    copyEntity(activity, entity.value, entity.type == TYPE_BANK);
                    Toast.makeText(activity,
                        (vi ? "Đã sao chép: " : "Copied: ") + entity.value,
                        Toast.LENGTH_SHORT).show();
                });

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = ZaloUi.px(activity, 8);
                resultsBox.addView(card, cardLp);
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (renderHolder[0] != null) renderHolder[0].run();
            }
        });

        updateChips.run();
        renderHolder[0].run();
        page.show();
    }

    private static String entityTagText(Entity e, boolean vi) {
        if (e.type == TYPE_BANK) return "🏦 " + (e.label.isEmpty() ? "STK" : e.label);
        if (e.type == TYPE_PHONE) return "📞 " + (e.label.isEmpty() ? (vi ? "SĐT" : "Phone") : e.label);
        if (e.type == TYPE_LINK) {
            return e.suspiciousLink
                ? (vi ? "⚠ LINK NGHI LỪA ĐẢO" : "⚠ SUSPICIOUS LINK")
                : "🔗 " + (e.label.isEmpty() ? "Link" : e.label);
        }
        return "📦 " + (e.label.isEmpty() ? (vi ? "Vận đơn" : "Tracking") : e.label);
    }

    private static int entityTagColor(Entity e) {
        if (e.type == TYPE_BANK) return 0xFF1565C0;
        if (e.type == TYPE_PHONE) return 0xFF2E7D32;
        if (e.type == TYPE_LINK) return e.suspiciousLink ? 0xFFD32F2F : 0xFF00838F;
        return 0xFF6A1B9A;
    }

    private static void copyEntity(Context context, String value, boolean sensitive) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("Zalo Entity", value);
                if (sensitive && Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) { }
    }

    @SuppressWarnings("unchecked")
    private static List<MessageSnippet> loadLocalMessages(String convId, int limit, boolean vi) throws Exception {
        Class<?> getterCls = Class.forName(bakedStoreGetterClass());
        Method getter = getterCls.getDeclaredMethod(bakedStoreGetterMethod());
        getter.setAccessible(true);
        Object store = getter.invoke(null);
        if (store == null) return Collections.emptyList();

        Method listMethod = findMethodSafe(store.getClass(), bakedListMessagesMethod(), int.class, String.class);
        if (listMethod == null) return Collections.emptyList();
        Object rawList = listMethod.invoke(store, limit, convId);
        if (!(rawList instanceof List)) return Collections.emptyList();

        String ownUid = ZaloEnv.currentAccount(Patch.CHAT_ENTITY_EXTRACTOR);
        List<?> msgs = (List<?>) rawList;
        List<MessageSnippet> out = new ArrayList<>(msgs.size());
        Field textF = null, senderUidF = null, senderNameF = null, tsF = null;
        for (Object m : msgs) {
            if (m == null) continue;
            if (textF == null) {
                textF = findFieldSafe(m.getClass(), bakedMessageTextField());
                senderUidF = findFieldSafe(m.getClass(), "c");
                senderNameF = findFieldSafe(m.getClass(), "o");
                tsF = findFieldSafe(m.getClass(), "k");
            }
            String text = readString(textF, m);
            if (text == null || text.trim().isEmpty()) continue;
            String uid = readString(senderUidF, m);
            String name = readString(senderNameF, m);
            long ts = readLong(tsF, m);
            boolean outgoing = ownUid != null && !ownUid.isEmpty() && ownUid.equals(uid);
            String sender = outgoing ? (vi ? "Tôi" : "Me") : (!name.isEmpty() ? name : uid);
            out.add(new MessageSnippet(sender, ts, text));
        }
        return out;
    }

    private static String detectBankName(String foldedText) {
        for (String[] pair : BANK_ALIASES) {
            String token = pair[0];
            if (token.length() <= 3) {
                if (containsWholeWord(foldedText, token)) return pair[1];
            } else if (foldedText.contains(token)) {
                return pair[1];
            }
        }
        return "";
    }

    private static boolean containsWholeWord(String text, String word) {
        int idx = text.indexOf(word);
        while (idx >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(text.charAt(idx - 1));
            int end = idx + word.length();
            boolean rightOk = end >= text.length() || !Character.isLetterOrDigit(text.charAt(end));
            if (leftOk && rightOk) return true;
            idx = text.indexOf(word, idx + 1);
        }
        return false;
    }

    private static boolean containsAnyKeyword(String folded, String[] keywords) {
        for (String kw : keywords) {
            if (folded.contains(kw)) return true;
        }
        return false;
    }

    private static boolean isPrecededByStkKeyword(String rawText, int matchStart) {
        int from = Math.max(0, matchStart - 28);
        int to = Math.min(rawText.length(), matchStart);
        String prefix = foldVietnamese(rawText.substring(from, to));
        return prefix.contains("stk") || prefix.contains("tai khoan") || prefix.contains("ck");
    }

    private static boolean isVnHotlineDigits(String digits) {
        return (digits.startsWith("1800") || digits.startsWith("1900"))
            && digits.length() >= 8 && digits.length() <= 10;
    }

    private static boolean isVnMobileDigits(String digits) {
        if (digits.length() == 10 && digits.charAt(0) == '0') {
            char second = digits.charAt(1);
            return second == '3' || second == '5' || second == '7' || second == '8' || second == '9';
        }
        return false;
    }

    private static boolean looksLikeDateStamp(String digits) {
        if (digits.length() != 8) return false;
        int yyyy = Integer.parseInt(digits.substring(0, 4));
        int mm = Integer.parseInt(digits.substring(4, 6));
        int dd = Integer.parseInt(digits.substring(6, 8));
        if (yyyy >= 1950 && yyyy <= 2099 && mm >= 1 && mm <= 12 && dd >= 1 && dd <= 31) return true;
        int dd2 = Integer.parseInt(digits.substring(0, 2));
        int mm2 = Integer.parseInt(digits.substring(2, 4));
        int yyyy2 = Integer.parseInt(digits.substring(4, 8));
        return yyyy2 >= 1950 && yyyy2 <= 2099 && mm2 >= 1 && mm2 <= 12 && dd2 >= 1 && dd2 <= 31;
    }

    private static String normalizeVnPhone(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.startsWith("84") && digits.length() == 11) {
            digits = "0" + digits.substring(2);
        }
        if (isVnMobileDigits(digits)) return digits;
        if ((digits.startsWith("1800") || digits.startsWith("1900"))
                && digits.length() >= 8 && digits.length() <= 10) {
            return digits;
        }
        return null;
    }

    private static String classifyCourier(String upperCode) {
        if (upperCode.startsWith("SPX")) return "SPX Express";
        if (upperCode.startsWith("S") && upperCode.contains(".")) return "GHTK";
        if (upperCode.startsWith("GHTK")) return "GHTK";
        if (upperCode.startsWith("GHN")) return "GHN";
        if (upperCode.startsWith("VTP")) return "Viettel Post";
        if (upperCode.startsWith("JT")) return "J&T Express";
        if (upperCode.startsWith("NJV")) return "Ninja Van";
        if (upperCode.startsWith("BEST")) return "BEST Express";
        if (upperCode.endsWith("VN")) return "VNPost / EMS";
        return "Tracking";
    }

    private static boolean hasLetterAndDigit(String s) {
        boolean letter = false, digit = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z') letter = true;
            else if (c >= '0' && c <= '9') digit = true;
        }
        return letter && digit;
    }

    private static boolean overlapsAny(int start, int end, List<int[]> spans) {
        for (int[] sp : spans) {
            if (start < sp[1] && end > sp[0]) return true;
        }
        return false;
    }

    private static String trimTrailingPunctuation(String url) {
        int end = url.length();
        while (end > 0) {
            char c = url.charAt(end - 1);
            if (c == '.' || c == ',' || c == ';' || c == ':' || c == '!' || c == '?'
                    || c == ')' || c == ']' || c == '}' || c == '\'' || c == '"') {
                end--;
            } else {
                break;
            }
        }
        return url.substring(0, end);
    }

    private static String foldVietnamese(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = raw.replace('đ', 'd').replace('Đ', 'D');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return s.toLowerCase(Locale.ROOT);
    }

    private static String compactPreview(String raw, int maxLen) {
        String single = raw.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
        return single.length() <= maxLen ? single : single.substring(0, maxLen - 1) + "…";
    }

    private static Method findMethodSafe(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static Field findFieldSafe(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static String readString(Field f, Object target) {
        if (f == null || target == null) return "";
        try {
            Object v = f.get(target);
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static long readLong(Field f, Object target) {
        if (f == null || target == null) return 0L;
        try {
            Object v = f.get(target);
            return v instanceof Long ? (Long) v : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }
}
