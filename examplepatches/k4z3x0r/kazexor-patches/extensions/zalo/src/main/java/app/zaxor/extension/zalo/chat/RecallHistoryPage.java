package app.zaxor.extension.zalo.chat;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.zalo.ui.ZaloUi;

/** Full-screen local viewer for incoming recalled messages stored in {@link RecallHistory}. */
public final class RecallHistoryPage {
    private RecallHistoryPage() { }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        String title = vietnamese ? "Lịch sử tin đã thu hồi" : "Recalled message history";
        Dialog page = ZaloUi.page(context, title, darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        LinearLayout searchWrap = new LinearLayout(context);
        searchWrap.setOrientation(LinearLayout.VERTICAL);
        searchWrap.setBackgroundColor(ZaloUi.surface(context, darkMode));
        searchWrap.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 12),
            ZaloUi.px(context, 16), ZaloUi.px(context, 12));

        EditText search = new EditText(context);
        search.setHint(vietnamese ? "Tìm theo tên người gửi hoặc nội dung…" : "Search sender or message…");
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextColor(ZaloUi.primaryText(context, darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(darkMode ? 0xFF23262C : 0xFFF2F4F7);
        inputBg.setCornerRadius(ZaloUi.px(context, 10));
        search.setBackground(inputBg);
        searchWrap.addView(search, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list.addView(searchWrap, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout itemsContainer = new LinearLayout(context);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);
        itemsContainer.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8),
            ZaloUi.px(context, 12), ZaloUi.px(context, 12));
        list.addView(itemsContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View clearRow = ZaloUi.row(context,
            vietnamese ? "Xóa toàn bộ lịch sử thu hồi" : "Clear recall history",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        list.addView(clearRow);

        List<RecallHistory.Entry>[] allEntries = new List[] { RecallHistory.loadAll(context) };
        Runnable render = () -> {
            itemsContainer.removeAllViews();
            List<RecallHistory.Entry> filtered = RecallHistory.filterEntries(
                allEntries[0], search.getText() == null ? "" : search.getText().toString());
            clearRow.setVisibility(allEntries[0].isEmpty() ? View.GONE : View.VISIBLE);
            if (filtered.isEmpty()) {
                TextView empty = ZaloUi.text(context, allEntries[0].isEmpty()
                    ? (vietnamese
                        ? "Chưa có tin nhắn nào bị thu hồi.\nKhi người khác thu hồi tin nhắn, nội dung sẽ tự động được lưu cục bộ tại đây."
                        : "No recalled messages saved yet.\nIncoming recalled messages will automatically be saved locally here.")
                    : (vietnamese ? "Không tìm thấy tin nhắn phù hợp." : "No matching recalled messages."),
                    darkMode);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 40),
                    ZaloUi.px(context, 20), ZaloUi.px(context, 40));
                itemsContainer.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return;
            }
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (RecallHistory.Entry entry : filtered) {
                itemsContainer.addView(buildCard(context, entry, fmt, darkMode, vietnamese));
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { render.run(); }
        });

        clearRow.setOnClickListener(v -> ZaloUi.confirm(context, darkMode,
            vietnamese ? "Xóa lịch sử thu hồi?" : "Clear recall history?",
            vietnamese
                ? "Toàn bộ tin nhắn đã thu hồi được lưu cục bộ trên máy sẽ bị xóa. Tin nhắn trong khung chat không bị ảnh hưởng."
                : "All locally saved recalled messages will be cleared. Messages in your chats remain untouched.",
            vietnamese ? "Hủy" : "Cancel",
            vietnamese ? "Xóa tất cả" : "Clear all",
            null,
            () -> {
                RecallHistory.clearAll(context);
                allEntries[0] = RecallHistory.loadAll(context);
                render.run();
                if (onChanged != null) onChanged.run();
                Toast.makeText(context,
                    vietnamese ? "Đã xóa lịch sử tin đã thu hồi" : "Recall history cleared",
                    Toast.LENGTH_SHORT).show();
            }));

        render.run();
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static View buildCard(Context context, RecallHistory.Entry entry, SimpleDateFormat fmt,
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

        TextView sender = ZaloUi.text(context, entry.displayTitle(vietnamese), darkMode);
        sender.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sender.setTypeface(Typeface.DEFAULT_BOLD);
        sender.setSingleLine(true);
        sender.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(sender, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = ZaloUi.text(context, vietnamese ? "Đã thu hồi" : "Recalled", darkMode);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(darkMode ? 0xFFFF6B81 : 0xFFC8102E);
        badge.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 2),
            ZaloUi.px(context, 8), ZaloUi.px(context, 2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(ZaloUi.px(context, 10));
        badgeBg.setColor(darkMode ? 0x4DFF3355 : 0x2CE52B44);
        badgeBg.setStroke(Math.max(1, ZaloUi.px(context, 0.75f)), darkMode ? 0xD9FF4D6A : 0xC2E52B44);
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

        card.setClickable(true);
        card.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("ZaxorRecall", bodyText);
                    if (android.os.Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Toast.makeText(context,
                        vietnamese ? "Đã sao chép nội dung tin nhắn" : "Message copied to clipboard",
                        Toast.LENGTH_SHORT).show();
                }
            } catch (RuntimeException ignored) { }
        });

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = ZaloUi.px(context, 8);
        card.setLayoutParams(cardLp);
        return card;
    }
}
