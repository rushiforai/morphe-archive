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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
        try {
            WorkplaceCsv workplaces = buildWorkplaceCsv(context);
            writeBytes(context, workplaceFileName, workplaces.csv.getBytes(StandardCharsets.UTF_8));
            workplaceCount = workplaces.rows;
            workplaceSource = workplaces.source;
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

    /** 勤務先 CSV の本文・行数・取得経路（shop.db / GroupDto / TS_SHIFT_DATA / empty）。 */
    private static final class WorkplaceCsv {
        final String csv;
        final int rows;
        final String source;

        WorkplaceCsv(String csv, int rows, String source) {
            this.csv = csv;
            this.rows = rows;
            this.source = source;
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
    private static List<WorkplaceInfo> loadWorkplaceInfos(Context context) {
        List<WorkplaceInfo> infos = new ArrayList<>();
        for (Object dto : snapshotGroupDtoList(context)) {
            try {
                WorkplaceInfo ws = new WorkplaceInfo();
                ws.shopId = trimToEmpty(readStringMember(dto, "groupId", "getGroupId"));
                ws.shopName = trimToEmpty(readStringMember(dto, "shopNm", "getShopNm"));
                ws.groupName = trimToEmpty(readStringMember(dto, "groupNm", "getGroupNm"));

                // 基本時給: 給与区分が時給（isSalaryHour）のときだけ salary を時給として採用する。
                // 日給・月給の金額を時給として書き込まないよう、それ以外は空欄にする。
                if (isHourlySalary(dto)) {
                    Integer salary = parseWholeNumber(readStringMember(dto, "salary", "getSalary"));
                    if (salary != null && salary >= 0) {
                        ws.baseHourlyRate = String.valueOf(salary);
                    }
                }
                // 深夜割増率（%）: 0〜100 の整数のときだけ採用する。
                Integer night = parseWholeNumber(readStringMember(dto, "nightSalary", "getNightSalaryInt"));
                if (night != null && night >= 0 && night <= 100) {
                    ws.nightPremiumPercent = String.valueOf(night);
                }
                Integer transp = parseWholeNumber(readStringMember(dto, "transp", "getTransp"));
                if (transp != null && transp >= 0) {
                    ws.transportAllowance = String.valueOf(transp);
                }
                // 締め日: 1〜31 の整数のときだけ採用する（それ以外の表現は空欄）。
                Integer closeDay = parseWholeNumber(readStringMember(dto, "cutOffDate", "getCutOffDate"));
                if (closeDay != null && closeDay >= 1 && closeDay <= 31) {
                    ws.payPeriodCloseDay = String.valueOf(closeDay);
                }

                if (!ws.shopId.isEmpty() || !ws.shopName.isEmpty()) {
                    infos.add(ws);
                }
            } catch (Throwable ignored) {
                // 1 件の GroupDto が読めなくても、他の勤務先の出力は継続する。
            }
        }
        return infos;
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /** GroupDto が時給区分（salCtgry が "01" または未設定）か。getter が無い場合はフィールドで判定する。 */
    private static boolean isHourlySalary(Object dto) {
        try {
            Method method = dto.getClass().getMethod("isSalaryHour");
            Object value = method.invoke(dto);
            if (value instanceof Boolean) {
                return (Boolean) value;
            }
        } catch (Throwable ignored) {
        }
        String category = readStringMember(dto, "salCtgry", "getSalaryCategory");
        if (category == null) {
            return true;
        }
        String trimmed = category.trim();
        return trimmed.isEmpty() || "01".equals(trimmed);
    }

    /**
     * ShiftboardApplication の静的フィールドから GroupDto だけを要素に持つ List を見つけ、
     * 反復可能なスナップショットを返す。該当が無い・空・取得失敗時は空リスト（null は返さない）。
     */
    private static List<Object> snapshotGroupDtoList(Context context) {
        List<Object> empty = new ArrayList<>();
        try {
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
                    if (copy == null || copy.isEmpty()) {
                        continue;
                    }
                    boolean hasGroupDto = false;
                    for (Object item : copy) {
                        if (item != null && GROUP_DTO_CLASS.equals(item.getClass().getName())) {
                            hasGroupDto = true;
                            break;
                        }
                    }
                    if (hasGroupDto) {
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

    /** 整数文字列だけを受け付ける（小数・記号・空欄は null）。 */
    private static Integer parseWholeNumber(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(trimmed);
        } catch (NumberFormatException ignored) {
            return null;
        }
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
     *
     * 取得は 3 段フォールバック:
     *  1. ShopContentProvider（content://jp.co.recruit.shiftboard.ds.shop/WorkPlace）。
     *     実バイトコードで確認した WorkPlace 実カラム（work_place_id / name ほか）を
     *     projection=null・sortOrder=null で全列安全に読む。
     *  2. 1 が失敗・null・0 件なら ShiftboardApplication の GroupDto スナップショットから
     *     shop_id=groupId / shop_name=shopNm と給与設定で勤務先行を作る。
     *  3. それでも 0 件なら TS_SHIFT_DATA の SHOP_NAME / GROUP_NAME から重複を除いて
     *     最低限の勤務先（shop_id 空・group_name は GROUP_NAME）を作る。
     *
     * 列:
     * - shop_id   : work_place_id（GroupDto.groupId と同一）
     * - shop_name : name（GroupDto.shopNm と同一）
     * - base_hourly_rate / night_premium_percent / transport_allowance / pay_period_close_day / group_name
     *   : GroupDto の salary（時給区分のときのみ）/ nightSalary / transp / cutOffDate / groupNm
     * - color_argb: 空欄（WorkPlace.color_id は ARGB ではなくシフトボード独自のカラー区分コードのため）
     *
     * 全経路が 0 件で、かつ shop.db の取得自体が成功していた場合は見出し行だけの CSV を返す。
     * shop.db の取得に失敗し、フォールバックでも 1 件も作れなかった場合だけ IOException を投げる。
     */
    private static WorkplaceCsv buildWorkplaceCsv(Context context) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(WORKPLACE_HEADER).append("\r\n");

        List<WorkplaceInfo> infos = loadWorkplaceInfos(context);
        Map<String, WorkplaceInfo> byId = new HashMap<>();
        Map<String, WorkplaceInfo> byName = new HashMap<>();
        for (WorkplaceInfo info : infos) {
            if (!info.shopId.isEmpty() && !byId.containsKey(info.shopId)) {
                byId.put(info.shopId, info);
            }
            if (!info.shopName.isEmpty() && !byName.containsKey(info.shopName)) {
                byName.put(info.shopName, info);
            }
        }

        // --- 第1優先: ShopContentProvider（projection=null, sortOrder=null の安全な読み方）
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

        if (!providerRows.isEmpty()) {
            for (String[] row : providerRows) {
                WorkplaceInfo ws = byId.get(row[0]);
                if (ws == null) {
                    ws = byName.get(row[1]);
                }
                appendWorkplaceRow(sb, row[0], row[1], ws);
            }
            return new WorkplaceCsv(sb.toString(), providerRows.size(), SOURCE_PROVIDER);
        }

        // --- 第2優先: ShiftboardApplication の GroupDto スナップショット
        LinkedHashMap<String, WorkplaceInfo> groupRows = new LinkedHashMap<>();
        for (WorkplaceInfo info : infos) {
            String key = !info.shopId.isEmpty() ? "id:" + info.shopId : "name:" + info.shopName;
            if (!groupRows.containsKey(key)) {
                groupRows.put(key, info);
            }
        }
        if (!groupRows.isEmpty()) {
            for (WorkplaceInfo info : groupRows.values()) {
                appendWorkplaceRow(sb, info.shopId, info.shopName, info);
            }
            return new WorkplaceCsv(sb.toString(), groupRows.size(), SOURCE_GROUP_DTO);
        }

        // --- 第3優先: TS_SHIFT_DATA の SHOP_NAME / GROUP_NAME から最低限の勤務先を作る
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
            for (String[] row : shiftRows) {
                WorkplaceInfo ws = byName.get(row[0]);
                String shopId = "";
                String groupName = row[1];
                if (ws != null) {
                    shopId = ws.shopId;
                    if (!ws.groupName.isEmpty()) {
                        groupName = ws.groupName;
                    }
                }
                WorkplaceInfo rowInfo;
                if (ws != null) {
                    rowInfo = new WorkplaceInfo();
                    rowInfo.shopId = ws.shopId;
                    rowInfo.shopName = row[0];
                    rowInfo.baseHourlyRate = ws.baseHourlyRate;
                    rowInfo.nightPremiumPercent = ws.nightPremiumPercent;
                    rowInfo.transportAllowance = ws.transportAllowance;
                    rowInfo.payPeriodCloseDay = ws.payPeriodCloseDay;
                    rowInfo.groupName = groupName;
                } else {
                    rowInfo = new WorkplaceInfo();
                    rowInfo.shopName = row[0];
                    rowInfo.groupName = groupName;
                }
                appendWorkplaceRow(sb, shopId, row[0], rowInfo);
            }
            return new WorkplaceCsv(sb.toString(), shiftRows.size(), SOURCE_SHIFT_HISTORY);
        }

        if (providerError == null) {
            return new WorkplaceCsv(sb.toString(), 0, SOURCE_EMPTY);
        }
        StringBuilder failure = new StringBuilder("shop.db の取得に失敗し、フォールバックでも勤務先を作れませんでした: ")
                .append(providerError);
        if (shiftError != null) {
            failure.append(" / シフト履歴からの抽出にも失敗: ").append(shiftError);
        }
        throw new IOException(failure.toString());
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
