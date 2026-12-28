package dev.coloros17.gboard.extension.settings;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import dev.coloros17.gboard.extension.settings.ClipArchive.Item;

final class ClipboardBackup {
    private static final int SAVE = 4101, RESTORE = 4102;
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    static void pick(Activity a, boolean save) {
        if (save) {
            new AlertDialog.Builder(a).setTitle("Sao lưu văn bản")
                    .setMessage("Gồm lịch sử, cả mục đã ghim và bị ẩn. Bỏ qua ảnh và mục được đánh dấu nhạy cảm. Tệp không mã hóa. Ai có tệp đều đọc được nội dung.")
                    .setPositiveButton("Chọn nơi lưu", (d,w) -> openPicker(a, true))
                    .setNegativeButton("Hủy", null).show();
        } else openPicker(a, false);
    }

    private static void openPicker(Activity a, boolean save) {
        Intent intent = new Intent(save ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(save ? "application/octet-stream" : "*/*");
        if (save) intent.putExtra(Intent.EXTRA_TITLE, "Aqua-Clipboard.aqc");
        try {
            a.startActivityForResult(intent, save ? SAVE : RESTORE);
        } catch (ActivityNotFoundException e) {
            toast(a, "Không có trình chọn tệp");
        }
    }

    static void result(Activity a, int request, int result, Intent data) {
        if ((request != SAVE && request != RESTORE) || result != Activity.RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null || !"content".equals(uri.getScheme())) return;
        Context app = a.getApplicationContext();
        if (request == SAVE) {
            process(app, uri, true, null);
            return;
        }
        WORKER.execute(() -> {
            try (DataInputStream in = new DataInputStream(app.getContentResolver().openInputStream(uri))) {
                int magic = in.readInt();
                if (magic != AutoArchive.PORTABLE && magic != AutoArchive.MAGIC && magic != ClipArchive.MAGIC)
                    throw new IOException();
                a.runOnUiThread(() -> confirmRestore(a, uri, magic != AutoArchive.PORTABLE));
            } catch (Exception e) {
                toast(app, "Không đọc được tệp sao lưu Aqua.");
            }
        });
    }

    private static void confirmRestore(Activity a, Uri uri, boolean legacy) {
        if (a.isFinishing() || a.isDestroyed()) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(a).setTitle("Khôi phục")
                .setMessage("Chỉ mở tệp đáng tin cậy. Aqua sẽ thêm văn bản và nhãn dán chưa có, giữ ngày gốc và trạng thái ghim của văn bản."
                        + (legacy ? "\n\nTệp cũ đã mã hóa. Nhập mật khẩu lúc sao lưu." : ""))
                .setNegativeButton("Hủy", null);
        EditText input = legacy ? new EditText(a) : null;
        if (legacy) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setHint("Mật khẩu của bản cũ");
            input.setSaveEnabled(false);
            builder.setView(input);
        }
        AlertDialog dialog = builder.setPositiveButton("Khôi phục", (d,w) -> {
            char[] secret = null;
            if (legacy) {
                secret = new char[input.length()];
                input.getText().getChars(0, secret.length, secret, 0);
                input.setText("");
            }
            process(a.getApplicationContext(), uri, false, secret);
        }).create();
        if (legacy) dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
    }

    private static void process(Context app, Uri uri, boolean save, char[] secret) {
        toast(app, "Đang xử lý…");
        WORKER.execute(() -> {
            try {
                int count = save ? exportText(app, uri) : restoreText(app, uri, secret);
                toast(app, (save ? "Đã sao lưu " : "Đã khôi phục ") + count + " mục");
            } catch (Exception failed) {
                toast(app, save ? "Không thể sao lưu. Kiểm tra tệp và dung lượng."
                        : secret == null ? "Không thể khôi phục. Kiểm tra tệp sao lưu."
                        : "Không thể khôi phục. Kiểm tra tệp và mật khẩu cũ.");
            } finally {
                if (secret != null) Arrays.fill(secret, (char)0);
            }
        });
    }

    static void toast(Context c, String message) {
        new android.os.Handler(c.getMainLooper()).post(() -> Toast.makeText(c, message, Toast.LENGTH_LONG).show());
    }

    private static Uri clips(Context c) {
        return Uri.parse("content://" + c.getPackageName() + ".clipboard_content/clips");
    }

    private static int exportText(Context c, Uri file) throws Exception {
        List<Item> items = collect(c);
        if (items.isEmpty()) return 0;
        try (OutputStream out = c.getContentResolver().openOutputStream(file, "wt")) {
            AutoArchive.write(out, items, new File[0]);
        }
        return items.size();
    }

    static List<Item> collect(Context c) throws Exception {
        List<Item> items = new ArrayList<>();
        int chars = 0;
        try (Cursor rows = c.getContentResolver().query(clips(c),
                new String[]{"text", "item_type", "timestamp"},
                "item_type IN (0,1) AND coalesce(sensitive,0)=0 AND coalesce(uri,'')='' AND length(text)>0",
                null, "timestamp DESC")) {
            if (rows == null) throw new IOException();
            while (rows.moveToNext()) {
                String text = rows.getString(0);
                if ((chars += text.length()) > 12000000 || items.size() >= 2000) throw new IOException();
                items.add(new Item(text, rows.getInt(1) == 1, rows.getLong(2)));
            }
        }
        return items;
    }

    private static int restoreText(Context c, Uri file, char[] password) throws Exception {
        List<Item> items;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(c.getContentResolver().openInputStream(file)))) {
            in.mark(4);
            int magic = in.readInt();
            in.reset();
            if (magic == AutoArchive.MAGIC || magic == AutoArchive.PORTABLE) return AutoArchive.restore(c, in, password);
            if (password == null) throw new IOException();
            items = ClipArchive.read(in, password);
        }
        return merge(c, items);
    }

    static int merge(Context c, List<Item> items) throws Exception {
        if (items.isEmpty()) return 0;
        // Let Gboard initialize its database first. Never create or migrate a database here.
        try (Cursor init = c.getContentResolver().query(clips(c), new String[]{"_id"}, "0", null, null)) {
            if (init == null) throw new IOException();
            init.getCount();
        }
        int added = 0;
        String path = c.getDatabasePath("gboard_clipboard.db").getPath();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE,
                corrupt -> { throw new android.database.sqlite.SQLiteException("Invalid clipboard database"); })) {
            if (db.getVersion() != 5) throw new IOException();
            db.beginTransaction();
            try {
                for (Item item : items) {
                    try (Cursor existing = db.rawQuery("SELECT 1 FROM clips WHERE text=? LIMIT 1",
                            new String[]{item.text})) {
                        if (existing.moveToFirst()) continue;
                    }
                    ContentValues values = new ContentValues();
                    values.put("text", item.text);
                    values.put("html_text", "");
                    values.put("item_type", item.pinned ? 1 : 0);
                    values.put("entity_type", 0);
                    values.put("timestamp", item.time);
                    values.put("sensitive", 0);
                    values.put("uri", "");
                    db.insertOrThrow("clips", null, values);
                    added++;
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }
        if (added > 0) c.getContentResolver().notifyChange(clips(c), null);
        if (added > 0) AutoBackup.changed(c, 1);
        return added;
    }
}
