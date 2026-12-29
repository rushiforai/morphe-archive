package app.template.extension.pdb;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Native local Soul history screen: every Soul profile recorded by the
 * extension (newest first). Tap opens the profile deep link; long-press copies
 * the profile id. Local only; nothing is uploaded.
 */
public final class SoulHistoryActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            PdbMmkv.init(this);
            setContentView(buildScreen());
        } catch (Throwable t) {
            finish();
        }
    }

    private View buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int pad = PdbUi.dp(this, 16);
        page.setPadding(pad, PdbUi.dp(this, 12), pad, 0);
        page.setBackgroundColor(PdbUi.pageBg(this));

        TextView title = new TextView(this);
        title.setText("Soul history");
        title.setTextSize(22);
        title.setTextColor(PdbUi.mainText(this));
        title.setPadding(0, 0, 0, PdbUi.dp(this, 4));
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Local record \u00b7 newest first \u00b7 tap = open profile \u00b7 long-press = copy id");
        sub.setTextSize(12);
        sub.setTextColor(PdbUi.subText(this));
        sub.setPadding(0, 0, 0, PdbUi.dp(this, 8));
        page.addView(sub);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        List<PdbUi.SoulRow> rows = PdbUi.soulHistory();
        if (rows.isEmpty()) {
            LinearLayout empty = PdbUi.themedCard(this);
            int ep = PdbUi.dp(this, 16);
            empty.setPadding(ep, ep, ep, ep);
            TextView message = new TextView(this);
            message.setText("No Soul history yet \u2014 browse the Soul feed and come back.");
            message.setTextSize(14);
            message.setTextColor(PdbUi.subText(this));
            empty.addView(message);
            list.addView(empty, cardParams());
        }
        int shown = 0;
        for (final PdbUi.SoulRow row : rows) {
            if (shown++ >= 200) break;
            list.addView(historyRow(row), cardParams());
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return page;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = PdbUi.dp(this, 12);
        lp.setMargins(0, margin, 0, 0);
        return lp;
    }

    private View historyRow(final PdbUi.SoulRow row) {
        LinearLayout card = PdbUi.themedCard(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int h = PdbUi.dp(this, 14);
        int v = PdbUi.dp(this, 10);
        card.setPadding(h, v, h, v);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView name = new TextView(this);
        name.setText((row.action.equals("like") ? "\uD83E\uDDE1 " : "") + row.name);
        name.setTextSize(15);
        name.setTextColor(PdbUi.mainText(this));
        if (row.action.equals("like")) name.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(name);

        TextView meta = new TextView(this);
        meta.setText("#" + row.id + "  \u00b7  "
            + android.text.format.DateUtils.getRelativeTimeSpanString(row.ts));
        meta.setTextSize(12);
        meta.setTextColor(PdbUi.subText(this));
        meta.setPadding(0, PdbUi.dp(this, 2), 0, 0);
        texts.addView(meta);

        card.addView(texts, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.setOnClickListener(v1 -> openProfile(row.id));
        card.setOnLongClickListener(v1 -> {
            copy(row.id);
            return true;
        });
        return card;
    }

    private void openProfile(String id) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("pdb://pdb.app/u/" + id));
            intent.setPackage(getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private void copy(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("pdb-extras", text));
        } catch (Throwable ignored) {
        }
    }
}
