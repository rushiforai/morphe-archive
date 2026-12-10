/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputFilter;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.zalo.ui.ZaloUi;

/** Full-screen local viewer for Zalo notifications recorded in {@link NotificationHistory}. */
public final class NotificationHistoryPage {
    private NotificationHistoryPage() { }

    private static final int PAGE_SIZE = 80;
    private static final long SEARCH_DEBOUNCE_MS = 150L;
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        String title = vietnamese ? "Lịch sử thông báo Zalo" : "Zalo notification history";
        Dialog page = ZaloUi.page(context, title, darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        LinearLayout headerWrap = new LinearLayout(context);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setBackgroundColor(ZaloUi.surface(context, darkMode));
        headerWrap.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 12),
            ZaloUi.px(context, 16), ZaloUi.px(context, 10));

        EditText search = new EditText(context);
        search.setHint(vietnamese ? "Tìm tiêu đề hoặc nội dung thông báo…" : "Search notification title or text…");
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextColor(ZaloUi.primaryText(context, darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        search.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(darkMode ? 0xFF23262C : 0xFFF2F4F7);
        inputBg.setCornerRadius(ZaloUi.px(context, 10));
        search.setBackground(inputBg);
        headerWrap.addView(search, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] cats = {
            NotificationHistory.CAT_ALL,
            NotificationHistory.CAT_MESSAGE,
            NotificationHistory.CAT_CALL,
            NotificationHistory.CAT_OTHER
        };
        String[] catLabels = vietnamese
            ? new String[] { "Tất cả", "Tin nhắn", "Cuộc gọi", "Khác" }
            : new String[] { "All", "Messages", "Calls", "Other" };
        String[] activeCategory = { NotificationHistory.CAT_ALL };
        TextView[] chips = new TextView[cats.length];

        HorizontalScrollView chipScroll = new HorizontalScrollView(context);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(context);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 2));
        for (int i = 0; i < cats.length; i++) {
            TextView chip = ZaloUi.text(context, catLabels[i], darkMode);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(ZaloUi.px(context, 13), ZaloUi.px(context, 6),
                ZaloUi.px(context, 13), ZaloUi.px(context, 6));
            chip.setClickable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(ZaloUi.px(context, 8));
            chipRow.addView(chip, lp);
            chips[i] = chip;
        }
        chipScroll.addView(chipRow);
        headerWrap.addView(chipScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list.addView(headerWrap, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout itemsContainer = new LinearLayout(context);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);
        itemsContainer.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8),
            ZaloUi.px(context, 12), ZaloUi.px(context, 12));
        list.addView(itemsContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View exportRow = ZaloUi.row(context,
            vietnamese ? "Xuất lịch sử thông báo ra JSON" : "Export notification history to JSON",
            ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
        list.addView(exportRow);

        View clearRow = ZaloUi.row(context,
            vietnamese ? "Xóa toàn bộ lịch sử thông báo" : "Clear notification history",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        list.addView(clearRow);

        @SuppressWarnings("unchecked")
        List<NotificationHistory.Entry>[] allEntries = new List[] { NotificationHistory.loadAll(context) };
        int[] visibleLimit = { PAGE_SIZE };
        Handler debounceHandler = new Handler(Looper.getMainLooper());
        Runnable styleChips = () -> {
            int accent = ZaloUi.accentColor(darkMode);
            int onAccent = ZaloUi.onAccentColor(darkMode);
            int inactiveBg = darkMode ? 0xFF23262C : 0xFFF0F2F5;
            int inactiveBorder = darkMode ? 0xFF353A44 : 0xFFE1E5EB;
            int inactiveText = darkMode ? 0xFFD4D8E0 : 0xFF3D4552;
            int radius = ZaloUi.px(context, 16);
            int stroke = Math.max(1, ZaloUi.px(context, 0.75f));
            for (int i = 0; i < cats.length; i++) {
                boolean active = cats[i].equals(activeCategory[0]);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(radius);
                if (active) {
                    bg.setColor(accent);
                    chips[i].setTextColor(onAccent);
                    chips[i].setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    bg.setColor(inactiveBg);
                    bg.setStroke(stroke, inactiveBorder);
                    chips[i].setTextColor(inactiveText);
                    chips[i].setTypeface(Typeface.DEFAULT);
                }
                chips[i].setBackground(bg);
            }
        };

        Runnable[] renderRef = { null };
        Runnable render = () -> {
            styleChips.run();
            itemsContainer.removeAllViews();
            String query = search.getText() == null ? "" : search.getText().toString();
            List<NotificationHistory.Entry> filtered = NotificationHistory.filterEntries(
                allEntries[0], activeCategory[0], query);
            boolean hasAny = !allEntries[0].isEmpty();
            exportRow.setVisibility(hasAny ? View.VISIBLE : View.GONE);
            clearRow.setVisibility(hasAny ? View.VISIBLE : View.GONE);
            if (filtered.isEmpty()) {
                String emptyMsg = allEntries[0].isEmpty()
                    ? (vietnamese
                        ? "Chưa có thông báo nào được lưu.\nKhi bật tính năng này, các thông báo Zalo sẽ tự động được lưu cục bộ trên máy."
                        : "No notifications saved yet.\nWhen enabled, Zalo notifications will automatically be saved locally here.")
                    : (vietnamese ? "Không tìm thấy thông báo phù hợp." : "No matching notifications.");
                TextView empty = ZaloUi.text(context, emptyMsg, darkMode);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 40),
                    ZaloUi.px(context, 20), ZaloUi.px(context, 40));
                itemsContainer.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                ZaloUi.trimGroupDividers(list);
                return;
            }
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
            int shown = Math.min(filtered.size(), visibleLimit[0]);
            for (int i = 0; i < shown; i++) {
                itemsContainer.addView(buildCard(context, filtered.get(i), fmt, darkMode, vietnamese));
            }
            int remaining = filtered.size() - shown;
            if (remaining > 0) {
                TextView more = ZaloUi.text(context,
                    vietnamese
                        ? "Hiển thị thêm (" + remaining + " thông báo nữa)"
                        : "Show more (" + remaining + " remaining)",
                    darkMode);
                more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setTextColor(ZaloUi.accentColor(darkMode));
                more.setGravity(Gravity.CENTER);
                more.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 12),
                    ZaloUi.px(context, 12), ZaloUi.px(context, 12));
                more.setClickable(true);
                more.setOnClickListener(v -> {
                    visibleLimit[0] += PAGE_SIZE;
                    if (renderRef[0] != null) renderRef[0].run();
                });
                itemsContainer.addView(more, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            ZaloUi.trimGroupDividers(list);
        };
        renderRef[0] = render;

        for (int i = 0; i < cats.length; i++) {
            String cat = cats[i];
            chips[i].setOnClickListener(v -> {
                activeCategory[0] = cat;
                visibleLimit[0] = PAGE_SIZE;
                debounceHandler.removeCallbacks(render);
                render.run();
            });
        }

        Runnable debouncedSearch = () -> {
            visibleLimit[0] = PAGE_SIZE;
            render.run();
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                debounceHandler.removeCallbacks(debouncedSearch);
                debounceHandler.postDelayed(debouncedSearch, SEARCH_DEBOUNCE_MS);
            }
        });
        page.setOnDismissListener(d -> debounceHandler.removeCallbacks(debouncedSearch));

        exportRow.setOnClickListener(v -> {
            exportRow.setEnabled(false);
            NotificationHistory.exportToDownloads(context, (path, exportedCount) -> {
                exportRow.setEnabled(true);
                String msg = path != null
                    ? (vietnamese
                        ? "Đã xuất " + exportedCount + " thông báo tới: " + path
                        : "Exported " + exportedCount + " notifications to: " + path)
                    : (vietnamese ? "Không thể xuất lịch sử thông báo" : "Unable to export notification history");
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
            });
        });

        clearRow.setOnClickListener(v -> ZaloUi.confirm(context, darkMode,
            vietnamese ? "Xóa lịch sử thông báo?" : "Clear notification history?",
            vietnamese
                ? "Toàn bộ thông báo Zalo đã lưu cục bộ trên máy sẽ bị xóa."
                : "All locally recorded Zalo notifications will be cleared.",
            vietnamese ? "Hủy" : "Cancel",
            vietnamese ? "Xóa tất cả" : "Clear all",
            null,
            () -> {
                NotificationHistory.clearAll(context);
                allEntries[0] = NotificationHistory.loadAll(context);
                render.run();
                if (onChanged != null) onChanged.run();
                Toast.makeText(context,
                    vietnamese ? "Đã xóa lịch sử thông báo" : "Notification history cleared",
                    Toast.LENGTH_SHORT).show();
            }));

        render.run();
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static View buildCard(Context context, NotificationHistory.Entry entry, SimpleDateFormat fmt,
            boolean darkMode, boolean vietnamese) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 12),
            ZaloUi.px(context, 14), ZaloUi.px(context, 12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.surface(context, darkMode));
        bg.setCornerRadius(ZaloUi.px(context, 12));
        bg.setStroke(Math.max(1, ZaloUi.px(context, 0.75f)), ZaloUi.divider(context, darkMode));
        card.setBackground(bg);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = ZaloUi.text(context, entry.displayTitle(vietnamese), darkMode);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = ZaloUi.text(context, badgeLabel(entry.category, vietnamese), darkMode);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        int accent = badgeColor(entry.category, darkMode);
        badge.setTextColor(accent);
        badge.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 2),
            ZaloUi.px(context, 8), ZaloUi.px(context, 2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(ZaloUi.px(context, 10));
        badgeBg.setColor((accent & 0x00FFFFFF) | 0x26000000);
        badgeBg.setStroke(Math.max(1, ZaloUi.px(context, 0.75f)), (accent & 0x00FFFFFF) | 0x80000000);
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.setMarginStart(ZaloUi.px(context, 8));
        header.addView(badge, badgeLp);
        card.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String bodyText = entry.displayBody(vietnamese);
        TextView body = ZaloUi.text(context, bodyText, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = ZaloUi.px(context, 6);
        card.addView(body, bodyLp);

        String timeStr = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
        String hint = vietnamese ? "Chạm để sao chép" : "Tap to copy";
        TextView footer = ZaloUi.text(context, timeStr.isEmpty() ? hint : timeStr + "  ·  " + hint, darkMode);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = ZaloUi.px(context, 6);
        card.addView(footer, footerLp);

        String copyPayload = entry.displayTitle(vietnamese) + ": " + bodyText;
        card.setClickable(true);
        card.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("ZaxorNotif", copyPayload);
                    if (Build.VERSION.SDK_INT >= 33) {
                        PersistableBundle extras = new PersistableBundle();
                        extras.putBoolean(EXTRA_IS_SENSITIVE, true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                }
                Toast.makeText(context,
                    vietnamese ? "Đã sao chép thông báo" : "Notification copied",
                    Toast.LENGTH_SHORT).show();
            } catch (RuntimeException ignored) { }
        });

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = ZaloUi.px(context, 8);
        card.setLayoutParams(cardLp);
        return card;
    }

    private static String badgeLabel(String category, boolean vietnamese) {
        if (NotificationHistory.CAT_CALL.equals(category)) {
            return vietnamese ? "Cuộc gọi" : "Call";
        }
        if (NotificationHistory.CAT_MESSAGE.equals(category)) {
            return vietnamese ? "Tin nhắn" : "Message";
        }
        return vietnamese ? "Khác" : "Other";
    }

    private static int badgeColor(String category, boolean darkMode) {
        if (NotificationHistory.CAT_CALL.equals(category)) {
            return darkMode ? 0xFFFF8A65 : 0xFFD84315;
        }
        if (NotificationHistory.CAT_MESSAGE.equals(category)) {
            return ZaloUi.accentColor(darkMode);
        }
        return ZaloUi.secondaryText(darkMode);
    }
}
