package app.terryblossom.shiftboard.extension;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Runtime part of the ShiftBoard CSV export patch.
 *
 * Adds a "シフト履歴をCSVエクスポート" row to the Settings screen and writes
 * all locally stored shifts (transactions.db / TS_SHIFT_DATA) to
 * Downloads/ShiftBoard/shiftboard_shifts_yyyyMMdd_HHmmss.csv.
 */
public final class ShiftboardCsvExportPatch {

    private static final String TAG = "shiftboard_csv_export_row";
    private static final String SHIFT_URI = "content://jp.co.recruit.shiftboard.ds.transaction/TS_SHIFT_DATA";
    private static final String EXPORT_DIR_NAME = "ShiftBoard";
    private static final String ROW_LABEL = "シフト履歴をCSVエクスポート";

    private static final String[] COLUMNS = {
        "_id",
        "START_TIME",
        "END_TIME",
        "START_TIME_AFTER_CHANGE",
        "END_TIME_AFTER_CHANGE",
        "SFT_NAME",
        "GROUP_NAME",
        "SHOP_NAME",
        "MEMO",
        "STATUS",
        "SFT_BREAK_TIME",
        "SFT_NIGHT_BREAK_TIME",
        "DAILY_SALARY",
        "NIGHTSALARY",
        "TRANSP",
        "ALLOWANCE",
        "SB_DEL_FLG"
    };

    private ShiftboardCsvExportPatch() {
    }

    /** Called from the patched PrivateSettingActivity.onCreate, right after setContentView(). */
    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            int licenseId = activity.getResources().getIdentifier(
                    "activity_private_setting_license_layout", "id", activity.getPackageName());
            if (licenseId == 0) {
                return;
            }
            View licenseRow = activity.findViewById(licenseId);
            if (licenseRow == null) {
                return;
            }
            ViewParent parent = licenseRow.getParent();
            if (!(parent instanceof ViewGroup)) {
                return;
            }
            ViewGroup container = (ViewGroup) parent;
            if (container.findViewWithTag(TAG) != null) {
                return;
            }

            int insertAt = container.indexOfChild(licenseRow) + 1;

            if (insertAt < container.getChildCount()) {
                View dividerTemplate = container.getChildAt(insertAt);
                ViewGroup.LayoutParams templateLp = dividerTemplate.getLayoutParams();
                if (templateLp != null && templateLp.height > 0) {
                    View divider = new View(activity);
                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, templateLp.height));
                    Drawable background = dividerTemplate.getBackground();
                    if (background != null && background.getConstantState() != null) {
                        divider.setBackground(background.getConstantState().newDrawable());
                    }
                    container.addView(divider, insertAt);
                    insertAt++;
                }
            }

            container.addView(createRow(activity, licenseRow), insertAt);
        } catch (Throwable ignored) {
            // Never crash the Settings screen if the layout differs in another app version.
        }
    }

    private static View createRow(final Activity activity, View licenseRow) {
        LinearLayout row = new LinearLayout(activity);
        row.setTag(TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padding = dp(activity, 12);
        row.setPadding(padding, 0, padding, 0);
        row.setMinimumHeight(dp(activity, 55));
        row.setClickable(true);
        row.setFocusable(true);

        TypedValue typedValue = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)) {
            row.setBackgroundResource(typedValue.resourceId);
        }

        TextView label = new TextView(activity);
        label.setText(ROW_LABEL);
        TextView template = findFirstTextView(licenseRow);
        if (template != null) {
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, template.getTextSize());
            label.setTextColor(template.getTextColors());
            label.setTypeface(template.getTypeface());
            label.setIncludeFontPadding(template.getIncludeFontPadding());
        }
        label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label);

        row.setContentDescription(ROW_LABEL);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                exportAsync(activity);
            }
        });
        return row;
    }

    private static TextView findFirstTextView(View root) {
        if (root instanceof TextView) {
            return (TextView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findFirstTextView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void exportAsync(final Activity activity) {
        final Context appContext = activity.getApplicationContext();
        Toast.makeText(appContext, "シフト履歴をCSVに書き出しています…", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final String message = writeCsv(appContext);
                    toastOnUi(activity, appContext, message);
                } catch (final Throwable t) {
                    String detail = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                    toastOnUi(activity, appContext, "CSVエクスポートに失敗しました: " + detail);
                }
            }
        }, "shiftboard-csv-export").start();
    }

    private static void toastOnUi(final Activity activity, final Context appContext, final String message) {
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(appContext, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private static String writeCsv(Context context) throws IOException {
        String csv = buildCsv(context);
        String fileName = "shiftboard_shifts_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".csv";
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + EXPORT_DIR_NAME);
            ContentResolver resolver = context.getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                throw new IOException("保存先を作成できませんでした");
            }
            OutputStream out = null;
            try {
                out = resolver.openOutputStream(uri);
                if (out == null) {
                    throw new IOException("ファイルを開けませんでした");
                }
                out.write(bytes);
                out.flush();
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException ignored) {
                    }
                }
            }
            return "CSVを保存しました: Downloads/" + EXPORT_DIR_NAME + "/" + fileName;
        }

        // Android 9 (API 28): no MediaStore.Downloads yet.
        File dir;
        if (context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    EXPORT_DIR_NAME);
        } else {
            dir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), EXPORT_DIR_NAME);
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("フォルダを作成できませんでした: " + dir.getAbsolutePath());
        }
        File file = new File(dir, fileName);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            fos.write(bytes);
            fos.flush();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException ignored) {
                }
            }
        }
        return "CSVを保存しました: " + file.getAbsolutePath();
    }

    private static String buildCsv(Context context) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("日付,開始,終了,休憩(分),深夜休憩(分),職場,グループ,シフト名,ステータス,日給,深夜手当,交通費,手当,メモ\r\n");

        Cursor cursor = context.getContentResolver().query(
                Uri.parse(SHIFT_URI), COLUMNS, null, null, "START_TIME ASC, _id ASC");
        if (cursor == null) {
            throw new IOException("シフトデータを読み込めませんでした");
        }
        try {
            int iStart = cursor.getColumnIndexOrThrow("START_TIME");
            int iEnd = cursor.getColumnIndexOrThrow("END_TIME");
            int iStartAfter = cursor.getColumnIndexOrThrow("START_TIME_AFTER_CHANGE");
            int iEndAfter = cursor.getColumnIndexOrThrow("END_TIME_AFTER_CHANGE");
            int iSftName = cursor.getColumnIndexOrThrow("SFT_NAME");
            int iGroupName = cursor.getColumnIndexOrThrow("GROUP_NAME");
            int iShopName = cursor.getColumnIndexOrThrow("SHOP_NAME");
            int iMemo = cursor.getColumnIndexOrThrow("MEMO");
            int iStatus = cursor.getColumnIndexOrThrow("STATUS");
            int iBreak = cursor.getColumnIndexOrThrow("SFT_BREAK_TIME");
            int iNightBreak = cursor.getColumnIndexOrThrow("SFT_NIGHT_BREAK_TIME");
            int iDailySalary = cursor.getColumnIndexOrThrow("DAILY_SALARY");
            int iNightSalary = cursor.getColumnIndexOrThrow("NIGHTSALARY");
            int iTransp = cursor.getColumnIndexOrThrow("TRANSP");
            int iAllowance = cursor.getColumnIndexOrThrow("ALLOWANCE");
            int iDeleted = cursor.getColumnIndexOrThrow("SB_DEL_FLG");

            while (cursor.moveToNext()) {
                if ("1".equals(cursor.getString(iDeleted))) {
                    continue;
                }
                String status = cursor.getString(iStatus);
                if (!isExportableStatus(status)) {
                    continue;
                }
                String start = preferNonEmpty(cursor.getString(iStartAfter), cursor.getString(iStart));
                String end = preferNonEmpty(cursor.getString(iEndAfter), cursor.getString(iEnd));

                sb.append(csv(datePart(start))).append(',');
                sb.append(csv(timePart(start))).append(',');
                sb.append(csv(timePart(end))).append(',');
                sb.append(csv(cursor.getString(iBreak))).append(',');
                sb.append(csv(cursor.getString(iNightBreak))).append(',');
                sb.append(csv(cursor.getString(iShopName))).append(',');
                sb.append(csv(cursor.getString(iGroupName))).append(',');
                sb.append(csv(cursor.getString(iSftName))).append(',');
                sb.append(csv(statusLabel(status))).append(',');
                sb.append(csv(cursor.getString(iDailySalary))).append(',');
                sb.append(csv(cursor.getString(iNightSalary))).append(',');
                sb.append(csv(cursor.getString(iTransp))).append(',');
                sb.append(csv(cursor.getString(iAllowance))).append(',');
                sb.append(csv(cursor.getString(iMemo)));
                sb.append("\r\n");
            }
        } finally {
            cursor.close();
        }
        return sb.toString();
    }

    private static String preferNonEmpty(String preferred, String fallback) {
        if (preferred != null && !preferred.trim().isEmpty()) {
            return preferred;
        }
        return fallback;
    }

    private static String datePart(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 10 && trimmed.charAt(4) == '-') {
            return trimmed.substring(0, 10);
        }
        return "";
    }

    private static String timePart(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 16 && trimmed.charAt(4) == '-') {
            return trimmed.substring(11, 16);
        }
        if (trimmed.length() == 5 && trimmed.charAt(2) == ':') {
            return trimmed;
        }
        return trimmed;
    }

    private static boolean isExportableStatus(String status) {
        if (status == null || status.isEmpty()) {
            return false;
        }
        // 00 NOTSET and 04..09 HOPE_* are unsubmitted requests, not shifts.
        switch (status) {
            case "00":
            case "04":
            case "05":
            case "06":
            case "07":
            case "08":
            case "09":
                return false;
            default:
                return true;
        }
    }

    private static String statusLabel(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case "01":
                return "通常";
            case "02":
                return "単発";
            case "03":
                return "カレンダー";
            case "10":
                return "確定";
            case "11":
                return "時間変更の申請中";
            case "12":
                return "交代の申請中";
            case "13":
                return "欠勤の申請中";
            case "14":
                return "時間変更依頼";
            case "15":
                return "出勤依頼";
            case "16":
                return "連携解除";
            case "17":
                return "確定休日";
            default:
                return status;
        }
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuote = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuote) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
