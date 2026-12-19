package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.content.Intent;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.videolarp.Counts;
import app.larptok.extension.videolarp.Larp;
import app.larptok.extension.videolarp.LarpStore;
import app.larptok.extension.videolarp.LiveRefresh;

/** Edits one video's larp: its four counts and its caption. Opened from the share sheet or the list. */
final class VideoLarpEditPage extends HubPage {
    private static final String[] LABELS = {"Likes", "Kommentare", "Speicherungen", "Shares"};

    private final String aid;
    private final String realCaption;
    private final String author;
    private final long[] real;
    private final EditText[] counts = new EditText[Larp.KINDS];
    private EditText caption;

    VideoLarpEditPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
        Intent intent = activity.getIntent();
        aid = intent.getStringExtra(LarptokHub.EXTRA_AID);
        realCaption = intent.getStringExtra(LarptokHub.EXTRA_CAPTION);
        author = intent.getStringExtra(LarptokHub.EXTRA_AUTHOR);
        long[] values = intent.getLongArrayExtra(LarptokHub.EXTRA_REAL);
        real = values != null && values.length == Larp.KINDS ? values : new long[]{-1, -1, -1, -1};
    }

    @Override
    String title() {
        return "Video larpen";
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        if (aid == null) {
            list.addView(ui.paragraph("Kein Video gefunden."));
            return list;
        }

        Larp saved = LarpStore.saved(aid);
        TextView who = ui.text(author != null ? Tr.t("Video von ") + author : Tr.t("Video ") + aid, 15, ui.primary);
        who.setPadding(ui.dp(16), ui.dp(16), ui.dp(16), ui.dp(4));
        list.addView(who);
        list.addView(ui.paragraph("Leer lassen, um TikToks echten Wert zu behalten. Eingaben wie 1.2M, "
                + "48,3K oder 15000 gehen. Nur auf diesem Gerät sichtbar."));

        list.addView(ui.sectionHeader("Zahlen"));
        for (int i = 0; i < Larp.KINDS; i++) {
            String value = saved != null && saved.value[i] >= 0 ? Long.toString(saved.value[i]) : "";
            String hint = real[i] >= 0 ? Tr.t("echt: ") + Counts.format(real[i]) : Tr.t("echt: unbekannt");
            EditText input = ui.input(value, hint, false);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setGravity(Gravity.END);
            counts[i] = input;
            list.addView(labelled(LABELS[i], input));
        }

        list.addView(ui.sectionHeader("Caption"));
        String text = saved != null && saved.caption != null ? saved.caption : (realCaption != null ? realCaption : "");
        caption = ui.input(text, "Caption", true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(ui.dp(12), 0, ui.dp(12), ui.dp(16));
        list.addView(caption, params);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    private View labelled(String label, EditText input) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ui.dp(16), ui.dp(4), ui.dp(12), ui.dp(4));
        row.addView(ui.text(label, 16, ui.primary), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(input, new LinearLayout.LayoutParams(ui.dp(170), ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    @Override
    View actions() {
        if (aid == null) return null;
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(12));
        bar.addView(ui.button("Zurücksetzen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                reset();
            }
        }), weight());
        bar.addView(ui.button("Speichern", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                save();
            }
        }), weight());
        return bar;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(ui.dp(4), 0, ui.dp(4), 0);
        return params;
    }

    private void save() {
        Larp larp = new Larp(aid);
        for (int i = 0; i < Larp.KINDS; i++) {
            try {
                larp.value[i] = Counts.parse(counts[i].getText().toString());
            } catch (NumberFormatException e) {
                counts[i].setError("Keine gültige Zahl");
                counts[i].requestFocus();
                return;
            }
            larp.base[i] = real[i];
        }
        String text = caption.getText().toString();
        boolean unchanged = realCaption != null ? text.equals(realCaption) : text.isEmpty();
        larp.caption = unchanged ? null : text;
        larp.author = author;
        larp.title = realCaption;
        larp.updated = System.currentTimeMillis();
        Larp before = LarpStore.saved(aid);
        LarpStore.put(larp);
        LiveRefresh.afterChange(before, larp.isEmpty() ? null : larp, real);
        LarptokLog.i("Video Larp saved for " + aid + (larp.isEmpty() ? " (nothing larped, removed)" : ""));
        toast(larp.isEmpty() ? "Nichts geändert – Larp entfernt" : "Gespeichert");
        activity.finish();
    }

    private void reset() {
        Larp before = LarpStore.saved(aid);
        LarpStore.remove(aid);
        LiveRefresh.afterChange(before, null, real);
        LarptokLog.i("Video Larp reset for " + aid);
        toast("Zurückgesetzt");
        activity.finish();
    }

    private void toast(String message) {
        Toast.makeText(activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }
}
