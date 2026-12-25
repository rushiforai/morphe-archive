/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.provider.DocumentsContract;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.zaxor.aurora.AuroraI18n;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class LocketMonthlyZipActivity extends Activity {
    private static final int INPUT = 1, DESTINATION = 2;
    private YearMonth month;
    private Uri source;
    private List<LocketMonthlyZip.Media> selected = Collections.emptyList();
    private Button monthButton, folderButton, exportButton, cancelButton;
    private TextView status;
    private Thread worker;
    private CancellationSignal signal;

    private static boolean enabled() { return LocketSettings.isActive(LocketPatchFeature.MONTHLY_ZIP); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LocketSettings.init(this);
        if (!enabled()) { finish(); return; }
        month = state == null ? YearMonth.now() : YearMonth.of(state.getInt("year"), state.getInt("month"));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(20 * getResources().getDisplayMetrics().density);
        body.setPadding(inset, inset, inset, inset);
        status = new TextView(this);
        monthButton = button(body, "", this::chooseMonth);
        folderButton = button(body, text("Choose media folder", "Chọn thư mục ảnh và video"), () -> pickTree(INPUT));
        exportButton = button(body, text("Save monthly ZIP", "Lưu ZIP theo tháng"), () -> pickTree(DESTINATION));
        cancelButton = button(body, text("Cancel operation", "Hủy thao tác"), this::stop);
        body.addView(status);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(body);
        setTitle(LocketPatchFeature.MONTHLY_ZIP.getTitle());
        setContentView(scroll);
        status.setText(text("Choose a month and folder. The date in the filename is used first, then the file's last modified date.",
                "Chọn tháng và thư mục. Công cụ ưu tiên ngày trong tên tệp, sau đó dùng ngày sửa tệp."));
        refresh();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("year", month == null ? YearMonth.now().getYear() : month.getYear());
        state.putInt("month", month == null ? YearMonth.now().getMonthValue() : month.getMonthValue());
    }

    private static String text(String en, String vi) { return AuroraI18n.localize(en, vi); }

    private Button button(LinearLayout body, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setOnClickListener(view -> { if (enabled()) action.run(); });
        body.addView(button);
        return button;
    }

    private void refresh() {
        monthButton.setText(text("Choose month", "Chọn tháng") + " · " + month);
        monthButton.setEnabled(worker == null);
        folderButton.setEnabled(worker == null);
        exportButton.setEnabled(worker == null && source != null && !selected.isEmpty());
        cancelButton.setEnabled(worker != null);
    }

    private void chooseMonth() {
        new DatePickerDialog(this, (picker, year, selectedMonth, day) -> {
            month = YearMonth.of(year, selectedMonth + 1);
            if (source == null) refresh(); else scan(source);
        }, month.getYear(), month.getMonthValue() - 1, 1).show();
    }

    private void pickTree(int request) {
        try {
            int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if (request == DESTINATION) flags |= Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(flags)
                    .putExtra(Intent.EXTRA_LOCAL_ONLY, true), request);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            status.setText(text("Folder picker unavailable", "Không mở được bộ chọn thư mục"));
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || worker != null || !enabled()) return;
        Uri tree = data.getData();
        if (tree == null || !"content".equals(tree.getScheme()) || !DocumentsContract.isTreeUri(tree)) return;
        if (request == INPUT) scan(tree);
        if (request == DESTINATION && source != null && !selected.isEmpty()) export(tree);
    }

    private void scan(Uri tree) {
        source = tree;
        selected = Collections.emptyList();
        YearMonth chosen = month;
        status.setText(text("Checking dates…", "Đang kiểm tra ngày…"));
        CancellationSignal cancel = new CancellationSignal();
        signal = cancel;
        worker = new Thread(() -> {
            List<LocketMonthlyZip.Media> found = null;
            try {
                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
                try (Cursor rows = getContentResolver().query(children, LocketMonthlyZip.COLUMNS, null, null, null, cancel)) {
                    if (rows == null) throw new IOException("No folder contents");
                    found = LocketMonthlyZip.select(rows, chosen, ZoneId.systemDefault(), cancel);
                }
            } catch (IOException | RuntimeException ignored) { }
            List<LocketMonthlyZip.Media> ready = found;
            runOnUiThread(() -> {
                worker = null;
                if (isDestroyed() || isFinishing()) return;
                signal = null;
                if (!cancel.isCanceled() && enabled() && ready != null) selected = ready;
                status.setText(cancel.isCanceled() ? text("Cancelled", "Đã hủy") : ready == null
                        ? text("Could not scan. Choose a folder with at most 120 matching files.", "Không quét được. Chọn thư mục có tối đa 120 tệp khớp.")
                        : text("Matching files", "Số tệp khớp") + " · " + selected.size());
                refresh();
            });
        }, "LocketMonthlyScan");
        worker.start();
        refresh();
    }

    private void export(Uri target) {
        Uri input = source;
        List<LocketMonthlyZip.Media> media = selected;
        String name = "Locket-" + month + "-" + UUID.randomUUID() + ".zip";
        status.setText(text("Writing ZIP…", "Đang ghi ZIP…"));
        worker = new Thread(() -> {
            Uri temp = null;
            boolean success = false;
            try {
                check();
                Uri folder = DocumentsContract.buildDocumentUriUsingTree(target, DocumentsContract.getTreeDocumentId(target));
                temp = DocumentsContract.createDocument(getContentResolver(), folder, "application/zip", ".partial-" + name);
                if (temp == null) throw new IOException("Could not create temporary document");
                LocketMonthlyZip.write(getContentResolver().openOutputStream(temp, "wt"), media,
                        item -> getContentResolver().openInputStream(DocumentsContract.buildDocumentUriUsingTree(input, item.id)),
                        LocketMonthlyZipActivity::check);
                check();
                if (DocumentsContract.renameDocument(getContentResolver(), temp, name) == null) throw new IOException("Could not finalize ZIP");
                success = true;
            } catch (IOException | RuntimeException ignored) {
            } finally {
                if (!success && temp != null) {
                    try { DocumentsContract.deleteDocument(getContentResolver(), temp); }
                    catch (IOException | RuntimeException ignored) { }
                }
            }
            boolean written = success, cancelled = Thread.currentThread().isInterrupted();
            runOnUiThread(() -> {
                worker = null;
                if (isDestroyed() || isFinishing()) return;
                status.setText(written ? text("ZIP saved", "Đã lưu ZIP") : cancelled
                        ? text("Cancelled", "Đã hủy") : text("Could not save ZIP. Check file access, size and free space.",
                        "Không lưu được ZIP. Kiểm tra quyền, kích thước và dung lượng trống."));
                refresh();
            });
        }, "LocketMonthlyZip");
        worker.start();
        refresh();
    }

    private static void check() throws IOException {
        if (!enabled() || Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
    }

    private void stop() {
        if (signal != null) signal.cancel();
        if (worker != null) worker.interrupt();
    }

    @Override protected void onDestroy() {
        stop();
        super.onDestroy();
    }
}
