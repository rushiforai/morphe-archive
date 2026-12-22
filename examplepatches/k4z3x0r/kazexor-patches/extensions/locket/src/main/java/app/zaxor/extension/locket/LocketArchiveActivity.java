/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.*;
import java.util.HashSet;
import java.util.Set;

public final class LocketArchiveActivity extends Activity implements LocketArchive.Target {
    private final Set<String> existing = new HashSet<>();
    private Uri archive, parent;
    private volatile Thread worker;
    private TextView status, counts;
    private Button action;
    private boolean vi;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LocketSettings.init(this);
        if (!enabled()) { finish(); return; }
        vi = LocketSettings.isVietnamese();
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(android.view.Gravity.CENTER);
        body.setPadding(48, 80, 48, 80);
        status = new TextView(this);
        status.setTextSize(18);
        status.setText(vi ? "Chọn tệp ZIP có ảnh và video, rồi chọn thư mục đích. Chạy lại trong cùng thư mục sẽ bỏ qua các bản đã lưu bằng công cụ này. Giữ màn hình này mở."
                : "Choose a ZIP containing photos and videos, then a folder. Reuse that folder to skip files saved by this tool. Keep this screen open.");
        counts = new TextView(this);
        action = new Button(this);
        body.addView(status);
        body.addView(counts);
        body.addView(action);
        setContentView(body);
        ready();
    }

    private boolean enabled() { return LocketSettings.isActive(LocketPatchFeature.CLEAN_SAVE); }

    private void ready() {
        action.setText(vi ? "Chọn ZIP" : "Choose ZIP");
        action.setOnClickListener(v -> {
            if (!enabled()) { finish(); return; }
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip"), 1);
        });
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (!enabled() || worker != null || result != RESULT_OK || data == null || data.getData() == null
                || !"content".equals(data.getData().getScheme())) return;
        if (code == 1) {
            archive = data.getData();
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 2);
        } else if (code == 2 && archive != null) {
            Uri tree = data.getData();
            if (!DocumentsContract.isTreeUri(tree)) return;
            parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
            status.setText(vi ? "Đang lưu…" : "Saving…");
            counts.setText("");
            action.setText(vi ? "Dừng" : "Stop");
            action.setOnClickListener(v -> stopWorker());
            worker = new Thread(this::runExport, "LocketArchive");
            worker.start();
        }
    }

    private void stopWorker() {
        Thread running = worker;
        if (running != null) running.interrupt();
    }

    @Override protected void onDestroy() {
        stopWorker();
        super.onDestroy();
    }

    private void runExport() {
        String message;
        try {
            existing.clear();
            Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(parent, DocumentsContract.getDocumentId(parent));
            try (Cursor c = getContentResolver().query(children,
                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
                if (c == null) throw new IOException();
                while (c.moveToNext()) {
                    check();
                    String name = c.getString(0);
                    if (name != null && name.startsWith("Locket-")) existing.add(name);
                }
            }
            try (InputStream in = getContentResolver().openInputStream(archive)) {
                if (in == null) throw new IOException();
                LocketArchive.extract(in, getCacheDir(), this);
            }
            message = vi ? "Đã đọc xong ZIP" : "Finished reading ZIP";
        } catch (IOException | RuntimeException e) {
            message = e instanceof InterruptedIOException || Thread.currentThread().isInterrupted()
                    ? (vi ? "Đã dừng" : "Stopped")
                    : (vi ? "Chưa hoàn tất. Kiểm tra ZIP, dung lượng và quyền ghi hoặc đổi thư mục."
                            : "Incomplete. Check ZIP, free space and write access or change folders.");
        }
        final String label = message;
        runOnUiThread(() -> {
            worker = null;
            if (isDestroyed()) return;
            status.setText(label);
            ready();
        });
    }

    @Override public void check() throws IOException {
        if (Thread.currentThread().isInterrupted() || !enabled()) throw new InterruptedIOException();
    }

    @Override public void progress(int written, int duplicates, int skipped) {
        runOnUiThread(() -> counts.setText((vi ? "Đã lưu " : "Saved ") + written
                + (vi ? " · Trùng " : " · Duplicate ") + duplicates + (vi ? " · Bỏ qua " : " · Skipped ") + skipped));
    }

    @Override public boolean save(File staged, String name, String mime) throws IOException {
        if (existing.contains(name)) return false;
        Uri temp = DocumentsContract.createDocument(getContentResolver(), parent, mime, ".partial-" + name);
        if (temp == null) throw new IOException();
        boolean done = false;
        try {
            try (InputStream in = new FileInputStream(staged);
                 OutputStream out = getContentResolver().openOutputStream(temp)) {
                if (out == null) throw new IOException();
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) {
                    check();
                    out.write(buffer, 0, n);
                }
            }
            check();
            if (DocumentsContract.renameDocument(getContentResolver(), temp, name) == null) throw new IOException();
            done = true;
            existing.add(name);
            return true;
        } finally {
            if (!done) DocumentsContract.deleteDocument(getContentResolver(), temp);
        }
    }
}
