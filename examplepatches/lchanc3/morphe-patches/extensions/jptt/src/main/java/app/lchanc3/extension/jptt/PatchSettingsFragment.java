package app.lchanc3.extension.jptt;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The settings page these patches add, built in code rather than from an XML
 * resource so that the bundle stays a bytecode-only patch.
 *
 * <p>It lives as one more tab in JPTT's own settings, so everything on it is
 * stored in the same {@code SharedPreferences} as the rest of the app's
 * settings, and is therefore part of what export writes out.
 *
 * <p>A plain {@link Fragment} of platform views, drawn to look like the
 * preference rows on the app's other tabs. Not a {@code PreferenceFragmentCompat}:
 * from 3.9.8 on JPTT obfuscates its libraries, so androidx.preference is there
 * only under names that change with every build. {@code Fragment} keeps its
 * name and the handful of methods used here, because the app's own fragments
 * override them.
 */
@SuppressWarnings("unused")
public final class PatchSettingsFragment extends Fragment {

    private static final int REQUEST_EXPORT = 0x6C63;
    private static final int REQUEST_IMPORT = 0x6C64;

    /** Each number's summary, so an import can refresh what they show. */
    private final Map<String, TextView> shown = new LinkedHashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context context = inflater.getContext();
        shown.clear();

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(context, 8));

        List<PatchSettings.Setting> options = PatchSettings.registered();
        if (!options.isEmpty()) {
            list.addView(category(context, "選項"));
            for (PatchSettings.Setting setting : options) {
                list.addView(number(context, setting));
            }
        }

        list.addView(category(context, "備份"));
        list.addView(row(context, "匯出設定",
                "將所有設定匯出為 JSON 檔，不包含帳號密碼",
                view -> startExport()).view);
        list.addView(row(context, "匯入設定",
                "從匯出的檔案還原設定，重新啟動應用程式生效",
                view -> startImport()).view);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(list, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void startExport() {
        String name = "jptt-settings-"
                + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date())
                + ".json";
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, name);
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                // Some file pickers will not show a .json saved by another app
                // when the filter is that narrow, so ask for anything readable.
                .setType("*/*");
        startActivityForResult(intent, REQUEST_IMPORT);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        Context context = getContext();
        if (context == null) {
            return;
        }

        try {
            if (requestCode == REQUEST_EXPORT) {
                SettingsBackup.write(
                        context.getContentResolver().openOutputStream(uri),
                        SettingsBackup.export(context));
                toast("設定已匯出");
            } else if (requestCode == REQUEST_IMPORT) {
                int written = SettingsBackup.importFrom(
                        context,
                        SettingsBackup.read(context.getContentResolver().openInputStream(uri)));
                refreshShownValues();
                toast("已匯入 " + written + " 項設定，重新啟動應用程式生效");
            }
        } catch (Throwable ex) {
            Log.e(JpttContext.LOG_TAG, "Settings backup failed", ex);
            String message = ex.getMessage();
            toast((requestCode == REQUEST_EXPORT ? "匯出失敗" : "匯入失敗")
                    + (message == null ? "" : "：" + message));
        }
    }

    /** An import writes values behind the page's back, so redraw what it shows. */
    private void refreshShownValues() {
        for (Map.Entry<String, TextView> entry : shown.entrySet()) {
            PatchSettings.Setting setting = PatchSettings.setting(entry.getKey());
            if (setting != null) {
                entry.getValue().setText(summaryOf(setting));
            }
        }
    }

    private void toast(String message) {
        Context context = getContext();
        if (context != null) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }

    /** One numeric setting: a row that opens a dialog to type the value into. */
    private View number(Context context, PatchSettings.Setting setting) {
        Row row = row(context, setting.title, summaryOf(setting), null);
        row.view.setOnClickListener(view -> askForNumber(setting, row.summary));
        shown.put(setting.key, row.summary);
        return row.view;
    }

    private static String summaryOf(PatchSettings.Setting setting) {
        return PatchSettings.value(setting.key)
                + "（預設 " + setting.defaultValue
                + "，範圍 " + setting.min + "–" + setting.max + "）\n"
                + setting.summary;
    }

    private void askForNumber(PatchSettings.Setting setting, TextView summary) {
        Context context = getContext();
        if (context == null) {
            return;
        }

        EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(PatchSettings.value(setting.key)));
        input.setSelection(input.getText().length());

        int padding = dp(context, 24);
        FrameLayout frame = new FrameLayout(context);
        frame.setPadding(padding, padding / 2, padding, 0);
        frame.addView(input);

        new AlertDialog.Builder(context)
                .setTitle(setting.title)
                .setMessage(setting.summary)
                .setView(frame)
                .setPositiveButton("確定", (dialog, which) -> {
                    PatchSettings.store(context, setting.key, input.getText().toString());
                    summary.setText(summaryOf(setting));
                })
                .setNeutralButton("恢復預設", (dialog, which) -> {
                    PatchSettings.store(context, setting.key, "");
                    summary.setText(summaryOf(setting));
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // Drawing. The measurements are androidx.preference's own (preference_material
    // and preference_category_material, with no icon space reserved), taken from
    // the theme where the library takes them from the theme, so the rows line up
    // with the ones on the app's other tabs.

    /** A row and its summary line, which a number's dialog rewrites. */
    private static final class Row {
        final View view;
        final TextView summary;

        Row(View view, TextView summary) {
            this.view = view;
            this.summary = summary;
        }
    }

    private static Row row(Context context, String title, CharSequence summary,
                           View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(
                dimension(context, android.R.attr.listPreferredItemPaddingLeft, 16),
                dp(context, 16),
                dimension(context, android.R.attr.listPreferredItemPaddingRight, 16),
                dp(context, 16));
        row.setMinimumHeight(dimension(context, android.R.attr.listPreferredItemHeightSmall, 48));
        row.setBackgroundResource(resource(context, android.R.attr.selectableItemBackground));
        row.setClickable(true);
        row.setFocusable(true);
        if (onClick != null) {
            row.setOnClickListener(onClick);
        }

        TextView titleView = new TextView(context);
        titleView.setTextAppearance(context, resource(context, android.R.attr.textAppearanceListItem));
        titleView.setText(title);
        row.addView(titleView);

        TextView summaryView = new TextView(context);
        summaryView.setTextAppearance(context,
                resource(context, android.R.attr.textAppearanceListItemSecondary));
        ColorStateList secondary = color(context, android.R.attr.textColorSecondary);
        if (secondary != null) {
            summaryView.setTextColor(secondary);
        }
        summaryView.setText(summary);
        row.addView(summaryView);

        return new Row(row, summaryView);
    }

    private static View category(Context context, String title) {
        TextView view = new TextView(context);
        view.setTextAppearance(context, android.R.style.TextAppearance_Material_Body2);
        ColorStateList accent = color(context, android.R.attr.colorAccent);
        if (accent != null) {
            view.setTextColor(accent);
        }
        view.setPadding(
                dimension(context, android.R.attr.listPreferredItemPaddingLeft, 16),
                dp(context, 16),
                dimension(context, android.R.attr.listPreferredItemPaddingRight, 16),
                dp(context, 8));
        view.setText(title);
        if (Build.VERSION.SDK_INT >= 28) {
            view.setAccessibilityHeading(true);
        }
        return view;
    }

    private static int dp(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** A dimension from the theme, or {@code fallbackDp} when it has none. */
    private static int dimension(Context context, int attribute, int fallbackDp) {
        TypedArray array = context.obtainStyledAttributes(new int[] {attribute});
        try {
            return array.getDimensionPixelSize(0, dp(context, fallbackDp));
        } finally {
            array.recycle();
        }
    }

    /** A style or drawable the theme points at, or 0. */
    private static int resource(Context context, int attribute) {
        TypedValue value = new TypedValue();
        return context.getTheme().resolveAttribute(attribute, value, true) ? value.resourceId : 0;
    }

    private static ColorStateList color(Context context, int attribute) {
        TypedArray array = context.obtainStyledAttributes(new int[] {attribute});
        try {
            return array.getColorStateList(0);
        } finally {
            array.recycle();
        }
    }
}
