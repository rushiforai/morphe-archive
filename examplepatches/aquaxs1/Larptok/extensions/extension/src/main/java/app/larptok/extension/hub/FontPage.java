package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.custom.LarptokFont;

/** The font for TikTok's text: TikTok's own, Android's families, or an imported .ttf/.otf. */
final class FontPage extends HubPage {
    static final String TITLE = "Schriftart";
    private static final int REQUEST_FONT = 0x4c46;
    private static final String SAMPLE = "Larptok – Aa Bb Cc 0123";

    private LinearLayout options;
    private final List<RadioButton> buttons = new ArrayList<RadioButton>();

    FontPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(ui.paragraph("Gilt für TikToks Texte. Wirkt nach einem Neustart von TikTok, "
                + "dafür unten „Neu starten“."));
        options = new LinearLayout(activity);
        options.setOrientation(LinearLayout.VERTICAL);
        list.addView(options);
        fill();
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    private void fill() {
        options.removeAllViews();
        buttons.clear();
        String chosen = LarptokFont.chosen();
        options.addView(ui.sectionHeader("Schriften"));
        option(LarptokFont.TIKTOK, "TikTok (Original)", null, chosen, false);
        for (int i = 0; i < LarptokFont.SYSTEM.length; i++) {
            String key = LarptokFont.system(LarptokFont.SYSTEM[i]);
            option(key, LarptokFont.SYSTEM_LABELS[i], LarptokFont.load(key), chosen, false);
        }
        List<String> files = LarptokFont.imported();
        options.addView(ui.sectionHeader("Eigene Schriften"));
        if (files.isEmpty()) {
            options.addView(ui.paragraph("Noch keine. Mit „Datei hinzufügen“ eine .ttf- oder .otf-Datei wählen."));
        }
        for (String name : files) {
            String key = LarptokFont.file(name);
            option(key, name, LarptokFont.load(key), chosen, true);
        }
    }

    private void option(final String key, String label, Typeface face, String chosen, final boolean removable) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ui.dp(8), ui.dp(4), ui.dp(12), ui.dp(4));
        final RadioButton radio = new RadioButton(activity);
        radio.setChecked(key.equals(chosen));
        buttons.add(radio);
        row.addView(radio);
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = ui.text(label, 16, ui.primary);
        if (face != null) name.setTypeface(face);
        texts.addView(name);
        TextView sample = ui.text(SAMPLE, 13, ui.secondary);
        if (face != null) sample.setTypeface(face);
        texts.addView(sample);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View.OnClickListener choose = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (RadioButton other : buttons) other.setChecked(other == radio);
                LarptokSettings.setString(LarptokFont.KEY, key);
            }
        };
        radio.setOnClickListener(choose);
        row.setOnClickListener(choose);
        if (removable) {
            TextView remove = ui.button("Entfernen", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    new File(LarptokFont.dir(), key.substring(key.indexOf(':') + 1)).delete();
                    if (key.equals(LarptokFont.chosen())) LarptokSettings.setString(LarptokFont.KEY, LarptokFont.TIKTOK);
                    fill();
                }
            });
            row.addView(remove);
        }
        options.addView(row);
    }

    @Override
    View actions() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(12));
        bar.addView(ui.button("Datei hinzufügen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("*/*")
                        .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"font/ttf", "font/otf", "font/sfnt",
                                "application/x-font-ttf", "application/x-font-otf", "application/font-sfnt",
                                "application/vnd.ms-opentype", "application/octet-stream"});
                try {
                    activity.startActivityForResult(pick, REQUEST_FONT);
                } catch (Throwable t) {
                    toast("Dateiauswahl nicht verfügbar");
                }
            }
        }), weight());
        bar.addView(ui.button("Neu starten", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LarptokApp.restart(activity);
            }
        }), weight());
        return bar;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(ui.dp(4), 0, ui.dp(4), 0);
        return params;
    }

    @Override
    void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_FONT || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = displayName(uri);
        if (name == null || !(name.toLowerCase().endsWith(".ttf") || name.toLowerCase().endsWith(".otf"))) {
            toast("Bitte eine .ttf- oder .otf-Datei wählen");
            return;
        }
        name = name.replaceAll("[^A-Za-z0-9._ -]", "_");
        File target = new File(LarptokFont.dir(), name);
        try {
            InputStream in = activity.getContentResolver().openInputStream(uri);
            OutputStream out = new FileOutputStream(target);
            try {
                byte[] buffer = new byte[16384];
                int n;
                long total = 0;
                while ((n = in.read(buffer)) > 0) {
                    total += n;
                    if (total > 30L * 1024 * 1024) throw new IllegalStateException("font file larger than 30 MB");
                    out.write(buffer, 0, n);
                }
            } finally {
                out.close();
                in.close();
            }
            if (LarptokFont.load(LarptokFont.file(name)) == null) {
                target.delete();
                toast("Diese Datei ist keine lesbare Schrift");
                return;
            }
            LarptokSettings.setString(LarptokFont.KEY, LarptokFont.file(name));
            LarptokLog.i("Font imported: " + name);
            toast("Schrift hinzugefügt und gewählt");
            fill();
        } catch (Throwable t) {
            target.delete();
            LarptokLog.e("Could not import font", t);
            toast("Import fehlgeschlagen");
        }
    }

    private String displayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = activity.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return uri.getLastPathSegment();
    }

    private void toast(String message) {
        Toast.makeText(activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }
}
