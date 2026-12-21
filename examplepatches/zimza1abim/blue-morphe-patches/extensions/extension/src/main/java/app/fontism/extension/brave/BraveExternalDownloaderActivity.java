package app.fontism.extension.brave;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Picks the external downloader or the minimum file size. */
public final class BraveExternalDownloaderActivity extends Activity {
    static final String EXTRA_MODE = "mode";
    static final String MODE_APP = "app";
    static final String MODE_SIZE = "size";

    private static final long[] SIZES = {
            0L,
            1024L * 1024L,
            5L * 1024L * 1024L,
            10L * 1024L * 1024L,
            50L * 1024L * 1024L,
            100L * 1024L * 1024L,
    };

    static void openSize(Context context) {
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), BraveExternalDownloaderActivity.class.getName());
        intent.putExtra(EXTRA_MODE, MODE_SIZE);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle state) {
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        String mode = getIntent() == null ? MODE_APP : getIntent().getStringExtra(EXTRA_MODE);
        if (MODE_SIZE.equals(mode)) showSizes(dark);
        else showApps(dark);
    }

    private void showApps(boolean dark) {
        LinearLayout list = column(dark);
        list.addView(title(BraveStrings.get(this, "brave_external_downloader_app", "Downloader app"), dark));
        list.addView(row(
                BraveStrings.get(this, "brave_external_downloader_ask", "Always ask"),
                dark,
                () -> savePackage("")));
        List<BraveExternalDownloader.AppChoice> apps = BraveExternalDownloader.downloaders(this);
        if (apps.isEmpty()) {
            list.addView(note(BraveStrings.get(this, "brave_external_downloader_none", "No downloader app found"), dark));
        }
        for (BraveExternalDownloader.AppChoice app : apps) {
            list.addView(row(app.label, dark, () -> savePackage(app.packageName)));
        }
        setContentView(scroll(list, dark));
    }

    private void showSizes(boolean dark) {
        LinearLayout list = column(dark);
        list.addView(title(BraveStrings.get(this, "brave_external_downloader_size", "Minimum size"), dark));
        list.addView(row(BraveStrings.get(this, "brave_external_downloader_size_all", "All files"), dark, () -> saveSize(0L)));
        for (long size : SIZES) {
            if (size == 0L) continue;
            final long value = size;
            list.addView(row((size / (1024L * 1024L)) + " MiB", dark, () -> saveSize(value)));
        }
        EditText custom = new EditText(this);
        custom.setInputType(InputType.TYPE_CLASS_NUMBER);
        custom.setHint(BraveStrings.get(this, "brave_external_downloader_size_custom", "Custom MiB"));
        custom.setTextColor(dark ? Color.WHITE : Color.BLACK);
        custom.setHintTextColor(dark ? 0xffaaaaaa : 0xff666666);
        list.addView(custom, matchWrap());
        list.addView(row(BraveStrings.get(this, "brave_external_downloader_size_save", "Save"), dark, () -> {
            String text = custom.getText() == null ? "" : custom.getText().toString().trim();
            if (text.isEmpty()) return;
            try {
                long mib = Long.parseLong(text);
                if (mib < 0 || mib > 102400) return;
                saveSize(mib * 1024L * 1024L);
            } catch (NumberFormatException ignored) {
            }
        }));
        setContentView(scroll(list, dark));
    }

    private void savePackage(String packageName) {
        BraveExternalDownloader.prefs(this).edit()
                .putString(BraveExternalDownloader.KEY_PACKAGE, packageName)
                .apply();
        finish();
    }

    private void saveSize(long bytes) {
        BraveExternalDownloader.prefs(this).edit()
                .putLong(BraveExternalDownloader.KEY_MIN_SIZE, bytes)
                .apply();
        finish();
    }

    private LinearLayout column(boolean dark) {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        list.setPadding(pad, pad, pad, pad);
        list.setBackgroundColor(dark ? 0xff121212 : Color.WHITE);
        return list;
    }

    private ScrollView scroll(LinearLayout list, boolean dark) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(dark ? 0xff121212 : Color.WHITE);
        scroll.addView(list, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private TextView title(String text, boolean dark) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        view.setTextColor(dark ? Color.WHITE : Color.BLACK);
        view.setPadding(0, 0, 0, dp(12));
        return view;
    }

    private TextView note(String text, boolean dark) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(dark ? 0xffbbbbbb : 0xff555555);
        view.setPadding(0, dp(8), 0, dp(8));
        return view;
    }

    private TextView row(String text, boolean dark, Runnable action) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        view.setTextColor(dark ? Color.WHITE : Color.BLACK);
        view.setPadding(0, dp(14), 0, dp(14));
        view.setOnClickListener((View v) -> action.run());
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
