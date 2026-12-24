package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.ui.Ui;

/**
 * Tools & Archives -> Message history. Filters permitted local records by conversation, type,
 * edit or deletion. Clearing this local log never removes a saved copy or edits in Snapchat.
 */
public final class MessageVaultDialog extends Dialog {
    private static final int LIMIT = 300;
    private static final int F_ALL = 0, F_DELETED = 1, F_EDITED = 2, F_CHAT = 3, F_SNAP = 4;

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout listBox;
    private TextView status;
    private final TextView[] chips = new TextView[5];
    private int mode = F_ALL;
    private String query = "";

    public MessageVaultDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.6f;
            window.setAttributes(lp);
        }
        buildUi();
        reload();
    }

    private void buildUi() {
        Context c = getContext();
        int topInset = Ui.statusBarHeight(c);
        int navInset = Ui.navBarHeight(c);

        FrameLayout root = new FrameLayout(c);
        root.setPadding(Ui.dp(c, 8f), topInset + Ui.dp(c, 8f), Ui.dp(c, 8f), navInset + Ui.dp(c, 8f));

        LinearLayout panel = Ui.vertical(c);
        panel.setBackground(Ui.panelBackground(c));
        panel.setElevation(Ui.dpf(c, 18f));
        panel.setPadding(Ui.dp(c, 14f), Ui.dp(c, 12f), Ui.dp(c, 14f), Ui.dp(c, 12f));

        LinearLayout header = Ui.horizontal(c);
        LinearLayout titles = Ui.vertical(c);
        titles.addView(Ui.title(c, "Message history", 22f, Ui.textPrimary(c)));
        TextView sub = Ui.text(c, "Local permitted records \u00b7 redacted previews only", 11.5f, Ui.textSecondary(c), 0);
        sub.setPadding(0, Ui.dp(c, 3f), 0, 0);
        titles.addView(sub);
        header.addView(titles, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = Ui.button(c, "Clear log", false);
        clear.setOnClickListener(v -> confirmClear());
        header.addView(clear, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 36f)), 0, 0, Ui.dp(c, 6f), 0));
        TextView close = Ui.button(c, "Close", false);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 36f)));
        panel.addView(header);

        EditText search = new EditText(c);
        search.setHint(Loc.t("Filter by conversation, type, edit or deletion"));
        search.setSingleLine(true);
        search.setHintTextColor(Ui.textSecondary(c));
        search.setTextColor(Ui.textPrimary(c));
        search.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        search.setBackground(Ui.rounded(Ui.themeMode() == 0 ? 0xFFEDEDED : 0xFF242424, Ui.dpf(c, 12f)));
        search.setPadding(Ui.dp(c, 12f), Ui.dp(c, 9f), Ui.dp(c, 12f), Ui.dp(c, 9f));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                reload();
            }
        });
        panel.addView(search, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 42f)), 0, Ui.dp(c, 8f), 0, Ui.dp(c, 8f)));

        String[] labels = {"All", "Deleted", "Edited", "Chat", "Snaps"};
        android.widget.HorizontalScrollView chipScroll = new android.widget.HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout filterRow = Ui.horizontal(c);
        for (int i = 0; i < labels.length; i++) {
            final int m = i;
            chips[i] = Ui.button(c, labels[i], false);
            chips[i].setOnClickListener(v -> {
                mode = m;
                reload();
            });
            filterRow.addView(chips[i], Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 34f)), 0, 0, Ui.dp(c, 6f), 0));
        }
        chipScroll.addView(filterRow);
        panel.addView(chipScroll);

        status = Ui.text(c, "", 12f, Ui.textSecondary(c), 0);
        status.setPadding(Ui.dp(c, 2f), Ui.dp(c, 6f), Ui.dp(c, 2f), Ui.dp(c, 6f));
        panel.addView(status);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        listBox = Ui.vertical(c);
        scroll.addView(listBox, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private boolean matches(MessageVault.Row r, DeletedItems.Record rec) {
        if (mode == F_DELETED && !r.deleted && (rec == null || !rec.deleted)) return false;
        if (mode == F_EDITED && (rec == null || rec.history.isEmpty())) return false;
        boolean snap = r.contentType != null && (r.contentType.contains("SNAP") || "EXTERNAL_MEDIA".equals(r.contentType));
        if (mode == F_CHAT && snap) return false;
        if (mode == F_SNAP && !snap) return false;
        if (query.isEmpty()) return true;
        String hay = ((r.convTitle == null ? "" : r.convTitle) + " " + r.conv + " " + r.contentType + " "
                + (r.deleted ? "deleted " : "kept ") + (rec != null && !rec.history.isEmpty() ? "edited " : "")
                + (rec != null ? rec.kind : "") + " " + (r.text == null ? "" : r.text)).toLowerCase(Locale.US);
        return hay.contains(query);
    }

    private void reload() {
        Context c = getContext();
        int accent = Ui.accent(c);
        for (int i = 0; i < chips.length; i++) styleChip(chips[i], i == mode, accent);
        listBox.removeAllViews();
        List<MessageVault.Row> all = MessageVault.list(false, LIMIT);
        List<MessageVault.Row> rows = new ArrayList<>();
        for (MessageVault.Row r : all) {
            DeletedItems.Record rec = DeletedItems.find(r.conv, r.orderKey, 0L);
            if (matches(r, rec)) rows.add(r);
        }
        int[] counts = MessageVault.counts();
        status.setText(counts[0] + (counts[0] == 1 ? " record kept \u00b7 " : " records kept \u00b7 ")
                + counts[1] + Loc.t(" deleted \u00b7 ") + rows.size() + Loc.t(" shown")
                + (all.size() >= LIMIT ? " \u00b7 newest " + LIMIT : ""));
        if (rows.isEmpty()) {
            TextView empty = Ui.text(c, "No permitted records match this filter.\n\nWhen Snapchat builds a message for the active account, a local entry appears here. Deleted rows can be dismissed and earlier versions removed without touching independently saved copies.", 13f, Ui.textSecondary(c), 0);
            empty.setLineSpacing(Ui.dpf(c, 3f), 1.1f);
            empty.setPadding(Ui.dp(c, 6f), Ui.dp(c, 18f), Ui.dp(c, 6f), Ui.dp(c, 18f));
            listBox.addView(empty, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
        for (final MessageVault.Row r : rows) {
            final DeletedItems.Record rec = DeletedItems.find(r.conv, r.orderKey, 0L);
            boolean deleted = r.deleted || (rec != null && rec.deleted);
            boolean edited = rec != null && !rec.history.isEmpty();
            LinearLayout card = Ui.vertical(c);
            int fill = deleted ? Ui.alpha(accent, 0.22f) : (Ui.themeMode() == 0 ? 0x14000000 : 0x14FFFFFF);
            card.setBackground(Ui.rounded(fill, Ui.dpf(c, 14f), deleted ? Ui.alpha(accent, 0.75f) : Ui.stroke(c), Ui.dpf(c, 1f)));
            card.setPadding(Ui.dp(c, 12f), Ui.dp(c, 9f), Ui.dp(c, 12f), Ui.dp(c, 10f));

            LinearLayout top = Ui.horizontal(c);
            String title = (r.convTitle != null && !r.convTitle.isEmpty()) ? r.convTitle : "Chat " + MessageVault.shortId(r.conv);
            TextView titleView = Ui.title(c, title, 14.5f, Ui.textPrimary(c));
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            top.addView(titleView, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (deleted) {
                TextView badge = Ui.title(c, "DELETED", 10.5f, Ui.onAccent(accent));
                badge.setGravity(Gravity.CENTER);
                badge.setPadding(Ui.dp(c, 8f), Ui.dp(c, 3f), Ui.dp(c, 8f), Ui.dp(c, 3f));
                badge.setBackground(Ui.rounded(accent, Ui.dpf(c, 10f)));
                top.addView(badge);
            }
            if (edited) {
                TextView badge = Ui.title(c, "EDITED", 10.5f, Ui.textPrimary(c));
                badge.setGravity(Gravity.CENTER);
                badge.setPadding(Ui.dp(c, 8f), Ui.dp(c, 3f), Ui.dp(c, 8f), Ui.dp(c, 3f));
                badge.setBackground(Ui.rounded(Ui.themeMode() == 0 ? 0xFFDADADA : 0xFF3A3A3A, Ui.dpf(c, 10f)));
                top.addView(badge, Ui.margins(Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), Ui.dp(c, 5f), 0, 0, 0));
            }
            card.addView(top);

            String kind = rec != null ? rec.kind : (r.contentType == null ? "unknown" : r.contentType);
            String meta = fmt.format(new Date(r.createdAt > 0 ? r.createdAt : System.currentTimeMillis()))
                    + " \u00b7 " + kind
                    + (rec != null && rec.dismissed ? " \u00b7 dismissed locally" : "")
                    + (rec != null && r.deleted && !rec.dismissed ? " \u00b7 inline row" : "")
                    + (edited ? " \u00b7 " + rec.history.size() + " earlier" : "");
            TextView metaView = Ui.text(c, meta, 11.5f, Ui.textSecondary(c), 0);
            metaView.setPadding(0, Ui.dp(c, 3f), 0, Ui.dp(c, 4f));
            card.addView(metaView);

            String body;
            if (deleted) {
                String footer = ("photo".equals(kind) || "video".equals(kind)) ? DeletedItems.FOOTER_SNAP : DeletedItems.FOOTER_CHAT;
                body = rec != null && rec.hasBody() ? rec.body + "\n" + footer : footer;
            } else {
                body = (r.text == null || r.text.isEmpty()) ? "(no plain text \u00b7 " + r.contentType + ")" : r.text;
            }
            TextView bodyView = Ui.text(c, body, 13.5f, Ui.textPrimary(c), 0);
            bodyView.setLineSpacing(Ui.dpf(c, 2f), 1.08f);
            bodyView.setMaxLines(6);
            bodyView.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(bodyView);

            if (deleted || edited) {
                LinearLayout actions = Ui.horizontal(c);
                actions.setPadding(0, Ui.dp(c, 7f), 0, 0);
                if (deleted) {
                    TextView dismiss = Ui.text(c, rec != null && rec.dismissed ? "Restore local row" : "Dismiss locally", 12f, Ui.accent(c), 1);
                    dismiss.setPadding(0, Ui.dp(c, 4f), Ui.dp(c, 14f), Ui.dp(c, 4f));
                    dismiss.setOnClickListener(v -> {
                        if (rec == null) return;
                        if (rec.dismissed) DeletedItems.restorePresentation(r.conv, r.orderKey, 0L);
                        else DeletedItems.dismiss(r.conv, r.orderKey, 0L);
                        reload();
                    });
                    actions.addView(dismiss);
                    if (rec != null && ("photo".equals(kind) || "video".equals(kind) || "unknown".equals(kind))) {
                        final boolean hasSaved = rec.savedPath != null && !rec.savedPath.trim().isEmpty();
                        TextView saved = Ui.text(c, hasSaved ? "Change copy" : "Saved copy", 12f, Ui.accent(c), 1);
                        saved.setPadding(0, Ui.dp(c, 4f), Ui.dp(c, 14f), Ui.dp(c, 4f));
                        saved.setOnClickListener(v -> SavedCopyPicker.show(activity, rec, this::reload));
                        actions.addView(saved);
                    }
                }
                if (edited) {
                    TextView remove = Ui.text(c, "Remove edit history", 12f, Ui.accent(c), 1);
                    remove.setPadding(0, Ui.dp(c, 4f), Ui.dp(c, 14f), Ui.dp(c, 4f));
                    remove.setOnClickListener(v -> {
                        DeletedItems.removeEditHistory(r.conv, r.orderKey, 0L);
                        reload();
                    });
                    actions.addView(remove);
                }
                TextView where = Ui.text(c, "Original position", 12f, Ui.textSecondary(c), 0);
                where.setPadding(0, Ui.dp(c, 4f), 0, Ui.dp(c, 4f));
                where.setOnClickListener(v -> explainPosition(r, rec));
                actions.addView(where);
                card.addView(actions);
            }

            card.setOnClickListener(v -> explainPosition(r, rec));
            listBox.addView(card, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, Ui.dp(c, 8f)));
        }
    }

    private void explainPosition(MessageVault.Row r, DeletedItems.Record rec) {
        String title = (r.convTitle != null && !r.convTitle.isEmpty()) ? r.convTitle : "this conversation";
        String message;
        if (rec == null) {
            message = "This record has no live inline presentation record. Open " + title + " and scroll to the message; the message may have expired or been removed from the visible history. No unrelated row will be opened.";
        } else if (rec.dismissed) {
            message = "The local deletion presentation for this record was dismissed. Open " + title + " to see the native conversation state. Automatic jumping is not available, so nothing unrelated is opened.";
        } else {
            message = "This row belongs to " + title + " (" + MessageVault.shortId(r.conv) + "). Open that conversation to view it in place. If the original position is no longer in Snapchat's visible history, the inline row cannot be shown; no unrelated item is opened.";
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Original position"))
                .setMessage(Loc.t(message))
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    private void styleChip(TextView tv, boolean selected, int accent) {
        if (tv == null) return;
        if (selected) {
            tv.setBackground(Ui.accentDrawable(getContext(), 16f));
            tv.setTextColor(Ui.onAccent(accent));
        } else {
            tv.setBackground(Ui.softButtonDrawable(getContext(), 16f));
            tv.setTextColor(Ui.textPrimary(getContext()));
        }
    }

    private void confirmClear() {
        try {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Clear local message log?"))
                    .setMessage(Loc.t("Deletes the local message log and in-memory cache. Independently saved media and edit history records stay; Snapchat messages are untouched."))
                    .setPositiveButton(Loc.t("Clear log"), (d, w) -> {
                        MessageVault.clearAll(activity);
                        Toast.makeText(activity, Loc.t("Local message log cleared"), Toast.LENGTH_SHORT).show();
                        reload();
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void dismiss() {
        main.removeCallbacksAndMessages(null);
        super.dismiss();
    }
}
