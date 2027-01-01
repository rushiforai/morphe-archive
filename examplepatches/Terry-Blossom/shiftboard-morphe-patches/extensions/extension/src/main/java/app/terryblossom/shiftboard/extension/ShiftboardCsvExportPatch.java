package app.terryblossom.shiftboard.extension;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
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
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Runtime part of the ShiftBoard CSV export patch.
 *
 * Adds a "シフト履歴をCSVエクスポート" row to the Settings screen and writes,
 * with the same yyyyMMdd_HHmmss timestamp, to Downloads/ShiftBoard/:
 * - shiftboard_shifts_yyyyMMdd_HHmmss.csv     (locally stored shifts: transactions.db / TS_SHIFT_DATA)
 * - shiftboard_workplaces_yyyyMMdd_HHmmss.csv (workplaces: shop.db / WorkPlace, plus salary settings
 *   read from the in-memory GroupDto list of ShiftboardApplication)
 */
public final class ShiftboardCsvExportPatch {

    private static final String TAG = "shiftboard_csv_export_row";
    private static final String SHIFT_URI = "content://jp.co.recruit.shiftboard.ds.transaction/TS_SHIFT_DATA";
    private static final String EXPORT_DIR_NAME = "ShiftBoard";
    private static final String ROW_LABEL = "シフト履歴をCSVエクスポート";

    // 勤務先マスタ: 6.4.1 の shop.db (version 3) / WorkPlace テーブル。
    // AndroidManifest: <provider android:name="...ds.shop.provider.ShopContentProvider"
    //   android:authorities="jp.co.recruit.shiftboard.ds.shop" android:exported="false" />（同一アプリなので参照可）。
    // ShopContentProvider.a(UriMatcher) は WorkPlace.TABLE_NAME("WorkPlace") を登録し、
    // BaseContentProvider.query() は UriMatcher に一致したパスをそのままテーブル名として
    // SQLiteDatabase.query(distinct=true, table, projection, selection, selectionArgs, null, null,
    // sortOrder, null) に渡す。実カラムは _id（t7.b.createTableSyntax の
    // "_id INTEGER PRIMARY KEY AUTOINCREMENT"）＋ work_place_id / color_id / status / name / quit_flg。
    // 6.4.1 では projection / sortOrder 付きでも通るが、別バージョンで列が欠けても
    // 例外にならないよう projection=null・sortOrder=null で全列を安全に読む。
    private static final String WORKPLACE_URI = "content://jp.co.recruit.shiftboard.ds.shop/WorkPlace";
    private static final String WORKPLACE_HEADER =
            "shop_id,shop_name,base_hourly_rate,night_premium_percent,transport_allowance,pay_period_close_day,color_argb,group_name";
    private static final String GROUP_DTO_CLASS = "jp.co.recruit.shiftboard.dto.ws.group.GroupDto";
    private static final String SOURCE_PROVIDER = "shop.db";
    private static final String SOURCE_GROUP_DTO = "GroupDto";
    private static final String SOURCE_SHIFT_HISTORY = "TS_SHIFT_DATA";
    private static final String SOURCE_EMPTY = "empty";

    // 勤務先の給与設定スナップショット（ShiftboardApplication.h の GroupDto を保存する）。
    // アプリ本体の SharedPreferences とは別の専用ファイルにし、本体の設定・ログインには触れない。
    private static final String PREFS_NAME = "shiftboard_csv_export_prefs";
    private static final String SNAPSHOT_KEY = "workplace_settings";
    /** 最後にスナップショット処理が走ったときの診断情報（トースト表示用の短い文字列）。 */
    private static final String SNAPSHOT_STATUS_KEY = "last_snapshot_status";
    private static final String ORIGIN_MEMORY = "memory";
    private static final String ORIGIN_SNAPSHOT = "snapshot";

    private static final String[] SNAPSHOT_FIELDS = {
        "groupId", "shopNm", "groupNm", "salary", "salCtgry", "nightSalary", "transp", "cutOffDate"
    };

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

    /**
     * Called from the patched SalaryCalculatorActivity$c.onSuccess, right after the GroupDto list
     * was copied into ShiftboardApplication.h (addAll). Saves the salary settings held by those
     * GroupDto objects into the app-private SharedPreferences as JSON, so a later CSV export can
     * still emit base_hourly_rate / night_premium_percent / transport_allowance /
     * pay_period_close_day / group_name after a restart when h is empty again.
     *
     * Never throws: the salary calculator must keep working even if snapshotting fails.
     */
    public static void snapshotWorkplaceSettings(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = null;
        int dtoCount = 0;
        int savedCount = 0;
        try {
            appContext = context.getApplicationContext();
            if (appContext == null) {
                appContext = context;
            }
            JSONArray fresh = new JSONArray();
            for (Object dto : snapshotGroupDtoList(context)) {
                dtoCount++;
                try {
                    if (dto == null) {
                        continue;
                    }
                    String groupId = readStringMember(dto, "groupId", "getGroupId");
                    String shopNm = readStringMember(dto, "shopNm", "getShopNm");
                    if (trimToEmpty(groupId).isEmpty() && trimToEmpty(shopNm).isEmpty()) {
                        continue;
                    }
                    // v1.0.5: 給与設定は現在適用中の期間（groupSalaryTermList）の値を優先する。
                    // アプリ本体の getDisplaySalary / getDisplaySalaryCategory と同じ解決順。
                    String[] effective = resolveEffectiveSalaryFields(dto);
                    JSONObject entry = new JSONObject();
                    entry.put("groupId", valueOrEmpty(groupId));
                    entry.put("shopNm", valueOrEmpty(shopNm));
                    entry.put("groupNm", valueOrEmpty(readStringMember(dto, "groupNm", "getGroupNm")));
                    entry.put("salary", valueOrEmpty(effective[0]));
                    entry.put("salCtgry", valueOrEmpty(effective[1]));
                    entry.put("nightSalary", valueOrEmpty(effective[2]));
                    entry.put("transp", valueOrEmpty(effective[3]));
                    entry.put("cutOffDate", valueOrEmpty(effective[4]));
                    fresh.put(entry);
                    savedCount++;
                } catch (Throwable ignored) {
                    // 1 件の GroupDto が読めなくても、他の勤務先の保存は続ける。
                }
            }
            if (fresh.length() == 0) {
                // 空リストでは既存スナップショットを上書きしない（診断情報だけ残す）。
                writeSnapshotStatus(appContext, dtoCount, 0, null);
                return;
            }
            SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            JSONArray merged = mergeSnapshot(fresh, prefs.getString(SNAPSHOT_KEY, null));
            prefs.edit().putString(SNAPSHOT_KEY, merged.toString()).apply();
            writeSnapshotStatus(appContext, dtoCount, savedCount, null);
        } catch (Throwable t) {
            // スナップショットはあくまで補助。給与計算画面をクラッシュさせない。
            if (appContext != null) {
                writeSnapshotStatus(appContext, dtoCount, 0, describeShort(t));
            }
        }
    }

    /**
     * GroupDto 1 件分の給与設定を「いま画面に表示される実効値」として解決する。
     * アプリ本体（GroupDto.getDisplaySalary 等）と同じく、groupSalaryTermList のうち
     * 期間開始日が現在より前の最初の term を優先し、空なら GroupDto 本体の値を使う。
     * 戻り値: { salary, salCtgry, nightSalary, transp, cutOffDate }
     */
    private static String[] resolveEffectiveSalaryFields(Object dto) {
        String salary = readStringMember(dto, "salary", "getSalary");
        String category = readStringMember(dto, "salCtgry", "getSalaryCategory");
        String nightSalary = readStringMember(dto, "nightSalary", "getNightSalaryInt");
        String transp = readStringMember(dto, "transp", "getTransp");
        String cutOffDate = readStringMember(dto, "cutOffDate", "getCutOffDate");
        try {
            Object term = findCurrentTerm(dto);
            if (term != null) {
                salary = preferNonEmpty(readStringMember(term, "termSalary", null), salary);
                category = preferNonEmpty(readStringMember(term, "termSalCtgry", null), category);
                nightSalary = preferNonEmpty(readStringMember(term, "termNightSalary", null), nightSalary);
                transp = preferNonEmpty(readStringMember(term, "termTransp", null), transp);
            }
        } catch (Throwable ignored) {
            // term が読めなくても本体の値だけで続行する。
        }
        return new String[]{salary, category, nightSalary, transp, cutOffDate};
    }

    /**
     * GroupDto.getCurrentTermDto() と同じ判定: groupSalaryTermList を先頭から見て、
     * termSalaryStartDate（yyyyMMdd）が入っていて開始日時が現在より前の最初の要素を返す。
     */
    private static Object findCurrentTerm(Object dto) {
        try {
            Field listField = findField(dto.getClass(), "groupSalaryTermList");
            if (listField == null) {
                return null;
            }
            listField.setAccessible(true);
            Object raw = listField.get(dto);
            if (!(raw instanceof List)) {
                return null;
            }
            Calendar now = Calendar.getInstance();
            SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd", Locale.US);
            format.setLenient(false);
            for (Object item : (List<?>) raw) {
                if (item == null) {
                    continue;
                }
                String start = readStringMember(item, "termSalaryStartDate", null);
                if (start == null) {
                    continue;
                }
                String digits = start.trim();
                if (digits.length() < 8) {
                    continue;
                }
                try {
                    Date startDate = format.parse(digits.substring(0, 8));
                    if (startDate != null && now.getTime().after(startDate)) {
                        return item;
                    }
                } catch (ParseException ignored) {
                    // 日付として読めない term は飛ばす。
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 診断用: 最後のスナップショット処理の結果を 1 行で残す（失敗しても無視）。 */
    private static void writeSnapshotStatus(Context appContext, int dtoCount, int savedCount, String error) {
        try {
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            String value = "dto=" + dtoCount + ";saved=" + savedCount + ";at=" + time
                    + ";err=" + (error == null ? "" : error);
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putString(SNAPSHOT_STATUS_KEY, value).apply();
        } catch (Throwable ignored) {
        }
    }

    private static String describeShort(Throwable t) {
        if (t == null) {
            return "unknown";
        }
        String name = t.getClass().getSimpleName();
        if (name == null || name.isEmpty()) {
            name = t.getClass().getName();
        }
        String detail = t.getMessage();
        String value = detail == null || detail.trim().isEmpty() ? name : name + ": " + detail;
        value = value.replace(';', ',').replace('\n', ' ').trim();
        return value.length() > 100 ? value.substring(0, 100) : value;
    }

    private static String snapshotStatusValue(String status, String key) {
        if (status == null) {
            return "";
        }
        String prefix = key + "=";
        for (String part : status.split(";", -1)) {
            if (part.startsWith(prefix)) {
                return part.substring(prefix.length());
            }
        }
        return "";
    }

    /** トースト用の短い診断文: 最後のスナップショット処理で GroupDto を何件読み何件保存したか。 */
    private static String snapshotDiagnostic(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String status = prefs.getString(SNAPSHOT_STATUS_KEY, null);
            if (status == null || status.trim().isEmpty()) {
                return "GroupDtoスナップショット未実行";
            }
            String dto = snapshotStatusValue(status, "dto");
            String saved = snapshotStatusValue(status, "saved");
            String err = snapshotStatusValue(status, "err");
            StringBuilder out = new StringBuilder("GroupDto読込");
            out.append(dto.isEmpty() ? "?" : dto).append("件/保存");
            out.append(saved.isEmpty() ? "?" : saved).append("件");
            if (!err.isEmpty()) {
                out.append(" エラー:").append(err);
            }
            return out.toString();
        } catch (Throwable ignored) {
            return "GroupDtoスナップショット不明";
        }
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    /** 既存スナップショットへ新しい GroupDto スナップショットを重ねる（同じ勤務先は新しい値で置換）。 */
    private static JSONArray mergeSnapshot(JSONArray fresh, String existingJson) {
        LinkedHashMap<String, JSONObject> merged = new LinkedHashMap<>();
        try {
            if (existingJson != null && !existingJson.trim().isEmpty()) {
                JSONArray old = new JSONArray(existingJson);
                for (int i = 0; i < old.length(); i++) {
                    JSONObject entry = old.optJSONObject(i);
                    if (entry == null) {
                        continue;
                    }
                    String key = snapshotKey(entry);
                    if (!key.isEmpty()) {
                        merged.put(key, entry);
                    }
                }
            }
        } catch (Throwable ignored) {
            // 破損した旧スナップショットは捨てて、今回の内容から作り直す。
        }
        for (int i = 0; i < fresh.length(); i++) {
            JSONObject entry = fresh.optJSONObject(i);
            if (entry == null) {
                continue;
            }
            String key = snapshotKey(entry);
            if (!key.isEmpty()) {
                merged.put(key, entry);
            }
        }
        JSONArray result = new JSONArray();
        for (JSONObject entry : merged.values()) {
            result.put(entry);
        }
        return result;
    }

    private static String snapshotKey(JSONObject entry) {
        if (entry == null) {
            return "";
        }
        String groupId = trimToEmpty(entry.optString("groupId", ""));
        if (!groupId.isEmpty()) {
            return "id:" + groupId;
        }
        String shopNm = trimToEmpty(entry.optString("shopNm", ""));
        return shopNm.isEmpty() ? "" : "name:" + shopNm;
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
        Toast.makeText(appContext, "シフト履歴と勤務先をCSVに書き出しています…", Toast.LENGTH_SHORT).show();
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

    /**
     * 同じタイムスタンプ yyyyMMdd_HHmmss で、シフト CSV と勤務先 CSV を Downloads/ShiftBoard/ に書き出す。
     *
     * シフト CSV の失敗は IOException として投げる（呼び出し側が失敗トーストを出す）。
     * 勤務先 CSV はテーブルが空でも 0 件として成功扱い、取得・書き出しに失敗してもシフト CSV は
     * そのまま保存し、トーストに勤務先側のエラー要旨を含める（クラッシュさせない）。
     */
    private static String writeCsv(Context context) throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String shiftFileName = "shiftboard_shifts_" + timestamp + ".csv";
        String workplaceFileName = "shiftboard_workplaces_" + timestamp + ".csv";

        String shiftError = null;
        int shiftCount = 0;
        try {
            CsvData shifts = buildCsv(context);
            writeBytes(context, shiftFileName, shifts.csv.getBytes(StandardCharsets.UTF_8));
            shiftCount = shifts.rows;
        } catch (Throwable t) {
            shiftError = describe(t);
        }

        String workplaceError = null;
        int workplaceCount = 0;
        String workplaceSource = null;
        int settingsMatched = 0;
        int settingsMatchedFromMemory = 0;
        int settingsMatchedFromSnapshot = 0;
        String snapshotDiag = snapshotDiagnostic(context);
        try {
            WorkplaceCsv workplaces = buildWorkplaceCsv(context);
            writeBytes(context, workplaceFileName, workplaces.csv.getBytes(StandardCharsets.UTF_8));
            workplaceCount = workplaces.rows;
            workplaceSource = workplaces.source;
            settingsMatched = workplaces.settingsMatched;
            settingsMatchedFromMemory = workplaces.settingsMatchedFromMemory;
            settingsMatchedFromSnapshot = workplaces.settingsMatchedFromSnapshot;
        } catch (Throwable t) {
            workplaceError = describe(t);
        }

        if (shiftError != null) {
            StringBuilder failure = new StringBuilder("シフトCSVの出力に失敗しました: ").append(shiftError);
            if (workplaceError != null) {
                failure.append(" / 勤務先CSVも出力できませんでした: ").append(workplaceError);
            } else {
                failure.append("（勤務先CSVは").append(workplaceCount).append("件で保存済み）");
            }
            throw new IOException(failure.toString());
        }

        StringBuilder message = new StringBuilder("CSVを保存しました: シフト").append(shiftCount).append("件 / ");
        if (workplaceError != null) {
            message.append("勤務先CSVは取得できませんでした（").append(workplaceError).append("）");
        } else {
            message.append("勤務先").append(workplaceCount).append("件");
            if (SOURCE_GROUP_DTO.equals(workplaceSource)) {
                message.append("（GroupDtoから復元）");
            } else if (SOURCE_SHIFT_HISTORY.equals(workplaceSource)) {
                message.append("（シフト履歴の職場名から復元）");
            }
            message.append("（給与設定").append(settingsMatched).append("件一致: メモリ")
                    .append(settingsMatchedFromMemory).append("件/保存済み")
                    .append(settingsMatchedFromSnapshot).append("件・")
                    .append(snapshotDiag).append("）");
            message.append(" (Downloads/").append(EXPORT_DIR_NAME).append("/)");
        }
        return message.toString();
    }

    /** 例外クラス名とメッセージ全文を短く 1 行にまとめる（メッセージが無ければクラス名のみ）。 */
    private static String describe(Throwable t) {
        if (t == null) {
            return "unknown";
        }
        String name = t.getClass().getSimpleName();
        if (name == null || name.isEmpty()) {
            name = t.getClass().getName();
        }
        String detail = t.getMessage();
        if (detail == null || detail.trim().isEmpty()) {
            return name;
        }
        return name + ": " + detail;
    }

    /** 生成した CSV 本文と、データ行数（ヘッダー・空行を除く）。 */
    private static final class CsvData {
        final String csv;
        final int rows;

        CsvData(String csv, int rows) {
            this.csv = csv;
            this.rows = rows;
        }
    }

    /** 勤務先 CSV の本文・行数・取得経路（shop.db / GroupDto / TS_SHIFT_DATA / empty）と給与設定の一致数。 */
    private static final class WorkplaceCsv {
        final String csv;
        final int rows;
        final String source;
        final int settingsMatched;
        final int settingsMatchedFromMemory;
        final int settingsMatchedFromSnapshot;

        WorkplaceCsv(String csv, int rows, String source, int settingsMatched,
                     int settingsMatchedFromMemory, int settingsMatchedFromSnapshot) {
            this.csv = csv;
            this.rows = rows;
            this.source = source;
            this.settingsMatched = settingsMatched;
            this.settingsMatchedFromMemory = settingsMatchedFromMemory;
            this.settingsMatchedFromSnapshot = settingsMatchedFromSnapshot;
        }
    }

    /** 勤務先 1 件分の情報。取得できない列は空文字（OpenShiftBoard 側は空欄を「既存値維持／既定値」と扱う）。 */
    private static final class WorkplaceInfo {
        String shopId = "";
        String shopName = "";
        String baseHourlyRate = "";
        String nightPremiumPercent = "";
        String transportAllowance = "";
        String payPeriodCloseDay = "";
        String groupName = "";
        /** 給与設定の出所: ORIGIN_MEMORY（ShiftboardApplication.h）または ORIGIN_SNAPSHOT（保存済み）。 */
        String origin = "";

        boolean hasSalarySettings() {
            return !baseHourlyRate.isEmpty()
                    || !nightPremiumPercent.isEmpty()
                    || !transportAllowance.isEmpty()
                    || !payPeriodCloseDay.isEmpty()
                    || !groupName.isEmpty();
        }
    }

    /** 出力する勤務先 1 行分。settings は照合できた給与設定（無ければ null）。 */
    private static final class WorkplaceRow {
        final String shopId;
        final String shopName;
        final WorkplaceInfo settings;

        WorkplaceRow(String shopId, String shopName, WorkplaceInfo settings) {
            this.shopId = shopId;
            this.shopName = shopName;
            this.settings = settings;
        }
    }

    /**
     * 勤務先の給与設定（時給・深夜割増率・交通費・締め日・グループ名）は WorkPlace テーブルではなく、
     * アプリが API から取得して ShiftboardApplication の静的フィールド（6.4.1 は public static final
     * ArrayList h）に保持している GroupDto にある。
     *
     * 6.4.1 の GroupDto は groupId / shopNm / groupNm / nightSalary / salary / transp / cutOffDate を
     * public フィールドとして持つが、getGroupId / getShopNm / getGroupNm / getNightSalary のような
     * public getter は無い（前版は getter だけを読んだため、グループID・店舗名・グループ名・深夜割増率が
     * 常に空になっていた）。ここでは public フィールドを優先し、無ければ getter にフォールバックする。
     *
     * ライブの ArrayList はメインスレッドの同期処理が更新しているため、スナップショットを取ってから
     * 反復する。取得できない・空・構造が異なる場合は空リストを返し、例外は投げない。
     */
    private static List<WorkplaceInfo> loadMemoryWorkplaceInfos(Context context) {
        List<WorkplaceInfo> infos = new ArrayList<>();
        for (Object dto : snapshotGroupDtoList(context)) {
            try {
                WorkplaceInfo ws = buildWorkplaceInfo(
                        readStringMember(dto, "groupId", "getGroupId"),
                        readStringMember(dto, "shopNm", "getShopNm"),
                        readStringMember(dto, "groupNm", "getGroupNm"),
                        readStringMember(dto, "salary", "getSalary"),
                        readStringMember(dto, "salCtgry", "getSalaryCategory"),
                        readStringMember(dto, "nightSalary", "getNightSalaryInt"),
                        readStringMember(dto, "transp", "getTransp"),
                        readStringMember(dto, "cutOffDate", "getCutOffDate"));
                if (ws != null) {
                    ws.origin = ORIGIN_MEMORY;
                    infos.add(ws);
                }
            } catch (Throwable ignored) {
                // 1 件の GroupDto が読めなくても、他の勤務先の出力は継続する。
            }
        }
        return infos;
    }

    /**
     * 保存済みスナップショット（SharedPreferences: shiftboard_csv_export_prefs / workplace_settings）から
     * 給与設定を読み出す。壊れた JSON・型違い・空欄は空リストとして扱い、例外は投げない。
     */
    private static List<WorkplaceInfo> loadSnapshotWorkplaceInfos(Context context) {
        List<WorkplaceInfo> infos = new ArrayList<>();
        try {
            if (context == null) {
                return infos;
            }
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(SNAPSHOT_KEY, null);
            if (json == null || json.trim().isEmpty()) {
                return infos;
            }
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null) {
                    continue;
                }
                WorkplaceInfo ws = buildWorkplaceInfo(
                        entry.optString("groupId", ""),
                        entry.optString("shopNm", ""),
                        entry.optString("groupNm", ""),
                        entry.optString("salary", ""),
                        entry.optString("salCtgry", ""),
                        entry.optString("nightSalary", ""),
                        entry.optString("transp", ""),
                        entry.optString("cutOffDate", ""));
                if (ws != null) {
                    ws.origin = ORIGIN_SNAPSHOT;
                    infos.add(ws);
                }
            }
        } catch (Throwable ignored) {
            // 保存済みスナップショットが読めない場合は「無し」としてメモリ／DB にフォールバックする。
        }
        return infos;
    }

    /**
     * 生の文字列（GroupDto の public フィールド、または保存済み JSON の値）から 1 件分の
     * WorkplaceInfo を作る。CSV への変換規則は dto 経路・スナップショット経路で共通:
     * - salary は時給区分（salCtgry が空または "01"）のときだけ base_hourly_rate に採用
     * - nightSalary は「深夜の賃金額（円）」なので、salary との比から深夜割増率（%）を求める
     * - transp は 0 以上の整数のときだけ採用
     * - cutOffDate は 1〜31 の整数のときだけ採用（"99" は月末扱いとして 31 に寄せる）
     * shop_id も shop_name も空の要素は null を返す（出力しない）。
     */
    private static WorkplaceInfo buildWorkplaceInfo(String groupId, String shopNm, String groupNm,
            String salary, String salCtgry, String nightSalary, String transp, String cutOffDate) {
        WorkplaceInfo ws = new WorkplaceInfo();
        ws.shopId = trimToEmpty(groupId);
        ws.shopName = trimToEmpty(shopNm);
        ws.groupName = trimToEmpty(groupNm);

        // 金額系は "1200" のほか "1200.0" / "1,200" / 全角数字も整数に正規化して読む。
        Integer salaryValue = parseWholeNumber(salary);
        // 基本時給: 給与区分が時給（GroupDto.isSalaryHour と同じ salCtgry 判定）のときだけ採用する。
        // 日給の金額を時給として書き込まないよう、それ以外は空欄にする。
        if (isHourlyCategory(salCtgry) && salaryValue != null && salaryValue >= 0) {
            ws.baseHourlyRate = String.valueOf(salaryValue);
        }
        // 深夜割増率: GroupDto.nightSalary は「深夜時給／深夜日給の金額（円）」であり、
        // 率そのものではない（6.4.1 の表示文字列は 時給 %s円 / 日給 %s円）。
        // 給与額と同じ通貨単位の金額が入っているので、(nightSalary - salary) / salary から率を求める。
        ws.nightPremiumPercent = deriveNightPremiumPercent(salaryValue, nightSalary);
        Integer transpValue = parseWholeNumber(transp);
        if (transpValue != null && transpValue >= 0) {
            ws.transportAllowance = String.valueOf(transpValue);
        }
        // 締め日: 1〜31 の整数のときだけ採用する。"99" は Shiftboard の月末（締め日なし既定）表現なので 31 とする。
        Integer closeDay = parseWholeNumber(cutOffDate);
        if (closeDay != null && closeDay == 99) {
            closeDay = 31;
        }
        if (closeDay != null && closeDay >= 1 && closeDay <= 31) {
            ws.payPeriodCloseDay = String.valueOf(closeDay);
        }
        if (ws.shopId.isEmpty() && ws.shopName.isEmpty()) {
            return null;
        }
        return ws;
    }

    /**
     * nightSalary（円）と salary（円）から深夜割増率（%）を求める。
     * 例: 時給 1200 円・深夜時給 1500 円 → 25%。差が 0 以下・比が範囲外・金額が読めない場合は空欄。
     * salary が無い場合のみ、nightSalary 自体が 0〜100 の率として入っている旧形式も許容する。
     */
    private static String deriveNightPremiumPercent(Integer salaryAmount, String nightSalaryText) {
        Integer nightAmount = parseWholeNumber(nightSalaryText);
        if (nightAmount == null || nightAmount < 0) {
            return "";
        }
        if (salaryAmount == null) {
            if (nightAmount <= 100) {
                return String.valueOf(nightAmount);
            }
            return "";
        }
        if (salaryAmount > 0 && nightAmount > salaryAmount) {
            long percent = Math.round((nightAmount - salaryAmount) * 100.0 / salaryAmount);
            if (percent >= 0 && percent <= 100) {
                return String.valueOf(percent);
            }
        }
        return "";
    }

    /** GroupDto.isSalaryHour() と同じ判定: salCtgry が空（未設定）または "01"（時給）なら時給区分。 */
    private static boolean isHourlyCategory(String category) {
        if (category == null) {
            return true;
        }
        String trimmed = category.trim();
        return trimmed.isEmpty() || "01".equals(trimmed);
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * ShiftboardApplication の静的フィールドから GroupDto だけを要素に持つ List を見つけ、
     * 反復可能なスナップショットを返す。該当が無い・空・取得失敗時は空リスト（null は返さない）。
     */
    private static List<Object> snapshotGroupDtoList(Context context) {
        List<Object> empty = new ArrayList<>();
        try {
            // v1.0.5: 給与計算画面（Activity）から呼ばれたときは、その Activity が今まさに API から
            // 受け取った GroupDto リスト（フィールド a0）を最優先で読む。SalaryCalculatorActivity$c.onSuccess
            // は targetFigureList の応答で、グループ一覧の応答（y6.j.onSuccess）より先に走ることがあり、
            // その場合 ShiftboardApplication.h はまだ空のままなので、h だけを見ると取りこぼす。
            if (context != null && !(context instanceof android.app.Application)) {
                try {
                    Field activityListField = findField(context.getClass(), "a0");
                    if (activityListField != null
                            && !Modifier.isStatic(activityListField.getModifiers())
                            && List.class.isAssignableFrom(activityListField.getType())) {
                        activityListField.setAccessible(true);
                        Object value = activityListField.get(context);
                        if (value instanceof List) {
                            List<Object> copy = copyListSafely((List<?>) value);
                            if (containsGroupDto(copy)) {
                                return copy;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // a0 が無い／読めない Activity では静的フィールドへフォールバックする。
                }
            }
            Context appContext = context != null ? context.getApplicationContext() : null;
            Class<?> appClass = appContext != null
                    ? appContext.getClass()
                    : Class.forName("jp.co.recruit.shiftboard.ShiftboardApplication");
            for (Field field : appClass.getDeclaredFields()) {
                try {
                    if (!Modifier.isStatic(field.getModifiers()) || !List.class.isAssignableFrom(field.getType())) {
                        continue;
                    }
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (!(value instanceof List)) {
                        continue;
                    }
                    List<Object> copy = copyListSafely((List<?>) value);
                    if (containsGroupDto(copy)) {
                        return copy;
                    }
                } catch (Throwable ignored) {
                    // このフィールドは読めないものとして次へ。
                }
            }
        } catch (Throwable ignored) {
        }
        return empty;
    }

    private static boolean containsGroupDto(List<Object> copy) {
        if (copy == null || copy.isEmpty()) {
            return false;
        }
        for (Object item : copy) {
            if (item != null && GROUP_DTO_CLASS.equals(item.getClass().getName())) {
                return true;
            }
        }
        return false;
    }

    /** ライブの List をコピーする。並行更新でコピーに失敗した場合は数回まで再試行する。 */
    private static List<Object> copyListSafely(List<?> live) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                ArrayList<Object> copy = new ArrayList<Object>(live.size());
                Object[] items = live.toArray();
                for (Object item : items) {
                    copy.add(item);
                }
                return copy;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * 6.4.1 の GroupDto のように値が public フィールドにある場合はフィールドから、
     * フィールドが存在しない別バージョンでは public getter から文字列値を読む。
     * フィールドが存在して値が null/空のときは getter の既定値（"1000" 等）を使わず null を返す。
     */
    private static String readStringMember(Object target, String fieldName, String getterName) {
        if (target == null) {
            return null;
        }
        try {
            Field field = findField(target.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                Object value = field.get(target);
                return value == null ? null : String.valueOf(value);
            }
        } catch (Throwable ignored) {
        }
        return getterName != null ? invokeString(target, getterName) : null;
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static String invokeString(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            Object value = method.invoke(target);
            return value == null ? null : String.valueOf(value);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 整数を表す文字列を整数に読む。"1200" のほか、API/JSON 由来の "1200.0"（小数部が 0）、
     * "1,200"、"1 200"、全角数字、"¥1,200"・"1200円"・"25%" のような単位付き表記も受け付ける。
     * 整数にならない値（"1200.5"、文字列、空欄）は null。
     */
    private static Integer parseWholeNumber(String text) {
        if (text == null) {
            return null;
        }
        try {
            String value = normalizeNumberText(text);
            if (value.isEmpty()) {
                return null;
            }
            BigDecimal number = new BigDecimal(value).stripTrailingZeros();
            if (number.scale() > 0) {
                return null;
            }
            return number.intValueExact();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String normalizeNumberText(String text) {
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '０' && c <= '９') {
                c = (char) (c - '０' + '0');
            } else if (c == '．') {
                c = '.';
            } else if (c == '，') {
                c = ',';
            } else if (c == '％') {
                c = '%';
            } else if (c == '－' || c == 'ー' || c == '−') {
                c = '-';
            }
            builder.append(c);
        }
        String value = builder.toString().trim();
        // 桁区切り・空白・通貨記号・単位を落とす。
        value = value.replace(",", "").replace(" ", "").replace("\u3000", "");
        if (value.startsWith("¥")) {
            value = value.substring(1);
        } else if (value.startsWith("￥")) {
            value = value.substring(1);
        }
        while (value.endsWith("円") || value.endsWith("日") || value.endsWith("%")
                || value.endsWith("％")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        return value;
    }

    private static String writeBytes(Context context, String fileName, byte[] bytes) throws IOException {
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
                    try { out.close(); } catch (IOException ignored) {}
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
                try { fos.close(); } catch (IOException ignored) {}
            }
        }
        return "CSVを保存しました: " + file.getAbsolutePath();
    }

    /**
     * 勤務先 CSV（shiftboard_workplaces_*.csv）。UTF-8 BOM あり・CRLF・RFC 4180 エスケープ。
     * ヘッダーは OpenShiftBoard 互換の 8 列固定。
     *
     * 給与設定・勤務先の読み出し優先順:
     *  1. ShiftboardApplication.h の GroupDto（現在のメモリ）
     *  2. 保存済みスナップショット（SharedPreferences: shiftboard_csv_export_prefs / workplace_settings）
     *     … 1 を優先しつつ、1 に無い勤務先だけ 2 で補完する（マージ）。
     *  3. ShopContentProvider（content://jp.co.recruit.shiftboard.ds.shop/WorkPlace）。
     *     projection=null・sortOrder=null で work_place_id / name だけを安全に読む。
     *     1・2 に無い勤務先も id/name のみで出力し、1・2 と id → name の順で照合して給与設定を付ける。
     *  4. TS_SHIFT_DATA の SHOP_NAME / GROUP_NAME から重複を除いた最低限の勤務先（shop_id 空）。
     *
     * 行の並びは shop.db が取れれば shop.db の順を優先し、その後に 1・2 にしか無い勤務先を続ける。
     * 全経路 0 件で provider の取得自体は成功していた場合は見出し行だけの CSV を返し、
     * provider 失敗＋フォールバック 0 件のときだけ IOException を投げる。
     *
     * トースト用に、給与設定が何件一致したか（メモリ由来 / 保存済み由来の内訳）も返す。
     */
    private static WorkplaceCsv buildWorkplaceCsv(Context context) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(WORKPLACE_HEADER).append("\r\n");

        // --- 第1優先: ShiftboardApplication.h の GroupDto（現在のメモリ）
        List<WorkplaceInfo> memoryInfos = loadMemoryWorkplaceInfos(context);
        // --- 第2優先: 保存済みスナップショット。メモリに無い勤務先だけ補完する。
        List<WorkplaceInfo> snapshotInfos = loadSnapshotWorkplaceInfos(context);

        List<WorkplaceInfo> merged = new ArrayList<>();
        Map<String, WorkplaceInfo> byId = new HashMap<>();
        Map<String, WorkplaceInfo> byName = new HashMap<>();
        for (WorkplaceInfo info : memoryInfos) {
            addMergedInfo(merged, byId, byName, info, false);
        }
        for (WorkplaceInfo info : snapshotInfos) {
            addMergedInfo(merged, byId, byName, info, true);
        }

        // --- 第3優先: ShopContentProvider（projection=null, sortOrder=null の安全な読み方）
        List<String[]> providerRows = new ArrayList<>();
        String providerError = null;
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(Uri.parse(WORKPLACE_URI), null, null, null, null);
            if (cursor == null) {
                providerError = "ContentResolver.query が null を返しました";
            } else {
                int iWorkPlaceId = cursor.getColumnIndex("work_place_id");
                int iName = cursor.getColumnIndex("name");
                if (iWorkPlaceId < 0 && iName < 0) {
                    providerError = "列 work_place_id / name が見つかりません（columns=" + columnNames(cursor) + "）";
                } else {
                    while (cursor.moveToNext()) {
                        String shopId = columnString(cursor, iWorkPlaceId).trim();
                        String shopName = columnString(cursor, iName).trim();
                        if (shopId.isEmpty() && shopName.isEmpty()) {
                            continue;
                        }
                        providerRows.add(new String[]{shopId, shopName});
                    }
                }
            }
        } catch (Throwable t) {
            providerError = describe(t);
        } finally {
            if (cursor != null) {
                try { cursor.close(); } catch (Throwable ignored) {}
            }
        }

        List<WorkplaceRow> rows = new ArrayList<>();
        Set<WorkplaceInfo> usedSettings = new HashSet<>();
        if (!providerRows.isEmpty()) {
            // shop.db の行を先頭に。給与設定は メモリ → 保存済み の順で照合する。
            for (String[] row : providerRows) {
                WorkplaceInfo ws = !row[0].isEmpty() ? byId.get(row[0]) : null;
                if (ws == null && !row[1].isEmpty()) {
                    ws = byName.get(row[1]);
                }
                if (ws != null) {
                    usedSettings.add(ws);
                }
                rows.add(new WorkplaceRow(row[0], row[1], ws));
            }
            // メモリ・保存済みにしか無い勤務先も取りこぼさない。
            for (WorkplaceInfo info : merged) {
                if (!usedSettings.contains(info)) {
                    rows.add(new WorkplaceRow(info.shopId, info.shopName, info));
                }
            }
        } else {
            // shop.db が空・失敗のときは メモリ → 保存済み の勤務先で出力する。
            for (WorkplaceInfo info : merged) {
                rows.add(new WorkplaceRow(info.shopId, info.shopName, info));
            }
        }

        if (!rows.isEmpty()) {
            int matched = 0;
            int matchedFromMemory = 0;
            int matchedFromSnapshot = 0;
            for (WorkplaceRow row : rows) {
                appendWorkplaceRow(sb, row.shopId, row.shopName, row.settings);
                if (row.settings != null && row.settings.hasSalarySettings()) {
                    matched++;
                    if (ORIGIN_MEMORY.equals(row.settings.origin)) {
                        matchedFromMemory++;
                    } else if (ORIGIN_SNAPSHOT.equals(row.settings.origin)) {
                        matchedFromSnapshot++;
                    }
                }
            }
            String source = providerRows.isEmpty() ? SOURCE_GROUP_DTO : SOURCE_PROVIDER;
            return new WorkplaceCsv(sb.toString(), rows.size(), source, matched, matchedFromMemory, matchedFromSnapshot);
        }

        // --- 第4優先: TS_SHIFT_DATA の SHOP_NAME / GROUP_NAME から最低限の勤務先を作る
        List<String[]> shiftRows = new ArrayList<>();
        String shiftError = null;
        Cursor shiftCursor = null;
        try {
            shiftCursor = context.getContentResolver().query(
                    Uri.parse(SHIFT_URI), COLUMNS, null, null, "START_TIME ASC, _id ASC");
            if (shiftCursor == null) {
                shiftError = "ContentResolver.query が null を返しました";
            } else {
                int iShopName = shiftCursor.getColumnIndex("SHOP_NAME");
                int iGroupName = shiftCursor.getColumnIndex("GROUP_NAME");
                int iStatus = shiftCursor.getColumnIndex("STATUS");
                int iDeleted = shiftCursor.getColumnIndex("SB_DEL_FLG");
                if (iShopName < 0 && iGroupName < 0) {
                    shiftError = "列 SHOP_NAME / GROUP_NAME が見つかりません（columns=" + columnNames(shiftCursor) + "）";
                } else {
                    LinkedHashMap<String, String[]> unique = new LinkedHashMap<>();
                    while (shiftCursor.moveToNext()) {
                        if (iDeleted >= 0 && "1".equals(columnString(shiftCursor, iDeleted).trim())) {
                            continue;
                        }
                        if (iStatus >= 0 && !isExportableStatus(columnString(shiftCursor, iStatus))) {
                            continue;
                        }
                        String shopName = columnString(shiftCursor, iShopName).trim();
                        String groupName = columnString(shiftCursor, iGroupName).trim();
                        if (shopName.isEmpty() && groupName.isEmpty()) {
                            continue;
                        }
                        String effectiveShop = shopName.isEmpty() ? groupName : shopName;
                        String key = effectiveShop + "\u0000" + groupName;
                        if (!unique.containsKey(key)) {
                            unique.put(key, new String[]{effectiveShop, groupName});
                        }
                    }
                    shiftRows.addAll(unique.values());
                }
            }
        } catch (Throwable t) {
            shiftError = describe(t);
        } finally {
            if (shiftCursor != null) {
                try { shiftCursor.close(); } catch (Throwable ignored) {}
            }
        }

        if (!shiftRows.isEmpty()) {
            int matched = 0;
            int matchedFromMemory = 0;
            int matchedFromSnapshot = 0;
            for (String[] row : shiftRows) {
                WorkplaceInfo ws = byName.get(row[0]);
                String shopId = "";
                String groupName = row[1];
                WorkplaceInfo rowInfo;
                if (ws != null) {
                    shopId = ws.shopId;
                    if (!ws.groupName.isEmpty()) {
                        groupName = ws.groupName;
                    }
                    rowInfo = new WorkplaceInfo();
                    rowInfo.shopId = ws.shopId;
                    rowInfo.shopName = row[0];
                    rowInfo.baseHourlyRate = ws.baseHourlyRate;
                    rowInfo.nightPremiumPercent = ws.nightPremiumPercent;
                    rowInfo.transportAllowance = ws.transportAllowance;
                    rowInfo.payPeriodCloseDay = ws.payPeriodCloseDay;
                    rowInfo.groupName = groupName;
                    rowInfo.origin = ws.origin;
                    if (ws.hasSalarySettings()) {
                        matched++;
                        if (ORIGIN_MEMORY.equals(ws.origin)) {
                            matchedFromMemory++;
                        } else if (ORIGIN_SNAPSHOT.equals(ws.origin)) {
                            matchedFromSnapshot++;
                        }
                    }
                } else {
                    rowInfo = new WorkplaceInfo();
                    rowInfo.shopName = row[0];
                    rowInfo.groupName = groupName;
                }
                appendWorkplaceRow(sb, shopId, row[0], rowInfo);
            }
            return new WorkplaceCsv(sb.toString(), shiftRows.size(), SOURCE_SHIFT_HISTORY,
                    matched, matchedFromMemory, matchedFromSnapshot);
        }

        if (providerError == null) {
            return new WorkplaceCsv(sb.toString(), 0, SOURCE_EMPTY, 0, 0, 0);
        }
        StringBuilder failure = new StringBuilder("shop.db の取得に失敗し、フォールバックでも勤務先を作れませんでした: ")
                .append(providerError);
        if (shiftError != null) {
            failure.append(" / シフト履歴からの抽出にも失敗: ").append(shiftError);
        }
        throw new IOException(failure.toString());
    }

    /**
     * メモリ（GroupDto）→ 保存済みスナップショットの順で勤務先をマージする。
     *
     * - shop_id が非空の要素は shop_id を同一性の基準にする。同じ店舗名でも shop_id が違う
     *   勤務先（チェーン店の別店舗など）は別行として残す（メモリ側のみ。v1.0.3 と同じ挙動）。
     * - スナップショット側（isSnapshot=true）はメモリに無い勤務先の補完専用なので、
     *   同じ shop_id または同じ shop_name が既にあればスキップする。
     */
    private static void addMergedInfo(List<WorkplaceInfo> merged, Map<String, WorkplaceInfo> byId,
            Map<String, WorkplaceInfo> byName, WorkplaceInfo info, boolean isSnapshot) {
        if (info == null || (info.shopId.isEmpty() && info.shopName.isEmpty())) {
            return;
        }
        if (!info.shopId.isEmpty() && byId.containsKey(info.shopId)) {
            return;
        }
        if (isSnapshot && !info.shopName.isEmpty() && byName.containsKey(info.shopName)) {
            return;
        }
        if (info.shopId.isEmpty() && !info.shopName.isEmpty() && byName.containsKey(info.shopName)) {
            return;
        }
        merged.add(info);
        if (!info.shopId.isEmpty()) {
            byId.put(info.shopId, info);
        }
        if (!info.shopName.isEmpty() && !byName.containsKey(info.shopName)) {
            byName.put(info.shopName, info);
        }
    }

    private static void appendWorkplaceRow(StringBuilder sb, String shopId, String shopName, WorkplaceInfo ws) {
        sb.append(csv(shopId)).append(',');
        sb.append(csv(shopName)).append(',');
        sb.append(csv(ws != null ? ws.baseHourlyRate : "")).append(',');
        sb.append(csv(ws != null ? ws.nightPremiumPercent : "")).append(',');
        sb.append(csv(ws != null ? ws.transportAllowance : "")).append(',');
        sb.append(csv(ws != null ? ws.payPeriodCloseDay : "")).append(',');
        sb.append(','); // color_argb は空欄
        sb.append(csv(ws != null ? ws.groupName : ""));
        sb.append("\r\n");
    }

    private static String columnNames(Cursor cursor) {
        try {
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < cursor.getColumnCount(); i++) {
                if (i > 0) {
                    names.append('|');
                }
                names.append(cursor.getColumnName(i));
            }
            return names.toString();
        } catch (Throwable ignored) {
            return "?";
        }
    }

    private static String columnString(Cursor cursor, int index) {
        if (index < 0 || cursor.isNull(index)) {
            return "";
        }
        String value = cursor.getString(index);
        return value == null ? "" : value;
    }

    private static CsvData buildCsv(Context context) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("日付,開始,終了,休憩(分),深夜休憩(分),職場,グループ,シフト名,ステータス,日給,深夜手当,交通費,手当,メモ\r\n");

        Cursor cursor = context.getContentResolver().query(
                Uri.parse(SHIFT_URI), COLUMNS, null, null, "START_TIME ASC, _id ASC");
        if (cursor == null) {
            throw new IOException("シフトデータを読み込めませんでした");
        }
        int rows = 0;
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
                rows++;
            }
        } finally {
            cursor.close();
        }
        return new CsvData(sb.toString(), rows);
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
