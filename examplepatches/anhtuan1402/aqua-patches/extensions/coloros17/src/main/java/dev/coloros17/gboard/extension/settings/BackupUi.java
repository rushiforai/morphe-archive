package dev.coloros17.gboard.extension.settings;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.view.WindowManager;
import android.widget.*;
import java.text.DateFormat;
import java.util.Date;

final class BackupUi {
    private static final int TREE = 4103;

    static void show(Activity a) {
        Context c = a.getApplicationContext();
        SharedPreferences p = AutoBackup.prefs(c);
        int scope = p.getInt("scope", 0);
        long last = p.getLong("last", 0);
        String status = scope == 0 ? "Đang tắt" :
                new String[]{"", "Bảng nhớ tạm", "Nhãn dán", "Bảng nhớ tạm và nhãn dán"}[scope]
                + "\nThư mục: " + Uri.parse(p.getString("folder", "")).getLastPathSegment()
                + "\nLần cuối: " + (last == 0 ? "Chưa sao lưu" : DateFormat.getDateTimeInstance().format(new Date(last)))
                + "\n" + p.getString("error", p.contains("dirty") ? "Đang chờ sao lưu" : "");
        AlertDialog.Builder menu = new AlertDialog.Builder(a).setTitle("Tự động sao lưu")
                .setMessage(status + "\n\nSau khi dữ liệu thay đổi khoảng 30 giây, Aqua sẽ lưu bản không mã hóa vào thư mục bạn chọn. Chỉ giữ bản sao lưu tự động mới nhất. Android có thể trì hoãn khi chạy nền.")
                .setPositiveButton(scope == 0 ? "Chọn thư mục" : "Đổi cài đặt", (d, w) -> {
                    try {
                        a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION), TREE);
                    } catch (RuntimeException e) { ClipboardBackup.toast(c, "Không mở được trình chọn thư mục"); }
                });
        if (scope != 0) menu.setNeutralButton("Tắt", (d,w) -> AutoBackup.disable(c))
                .setNegativeButton("Sao lưu ngay", (d,w) ->
                        ClipboardBackup.WORKER.execute(() -> AutoBackup.runBackup(c, true)));
        menu.show();
    }

    static void result(Activity a, int request, int result, Intent data) {
        if (request != TREE || result != Activity.RESULT_OK || data == null) return;
        Uri folder = data.getData();
        if (folder == null || !"content".equals(folder.getScheme())) return;
        LinearLayout form = new LinearLayout(a);
        form.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(20 * a.getResources().getDisplayMetrics().density);
        form.setPadding(inset, 0, inset, 0);
        CheckBox text = new CheckBox(a), images = new CheckBox(a);
        text.setText("Văn bản trong bảng nhớ tạm");
        images.setText("Nhãn dán Aqua");
        int scope = AutoBackup.prefs(a).getInt("scope", 3);
        text.setChecked((scope & 1) != 0);
        images.setChecked((scope & 2) != 0);
        form.addView(text);
        form.addView(images);
        ScrollView scroll = new ScrollView(a);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(a).setTitle("Chọn dữ liệu sao lưu")
                .setMessage("Văn bản gồm cả mục đã ẩn và đã ghim. Bỏ qua ảnh và mục được đánh dấu nhạy cảm trong bảng nhớ tạm. Tệp không mã hóa. Bất kỳ ai đọc được tệp đều có thể xem dữ liệu. Hãy chọn thư mục riêng.")
                .setView(scroll).setNegativeButton("Hủy", null).setPositiveButton("Bật sao lưu", null).create();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int selected = (text.isChecked() ? 1 : 0) | (images.isChecked() ? 2 : 0);
            if (selected == 0) { ClipboardBackup.toast(a, "Chọn ít nhất một loại dữ liệu"); return; }
            dialog.dismiss();
            AutoBackup.configure(a.getApplicationContext(), folder, selected);
        });
    }
}
