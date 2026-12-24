package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.vault.crypto.StreamingAead;

/**
 * One file of the vault: fetched, decrypted into the app's cache and shown. The decrypted copy is removed when the page
 * closes. A file that is still on this phone is shown from there.
 */
final class VaultPreview {
    private static final String TAG = "VaultPreview";
    private static final String FOLDER = "nezumi_vault_preview";
    /** Larger ones ask first on mobile data. */
    private static final long ASK_ABOVE = 10L << 20;
    private static final int HEAD = 64 * 1024;

    private final Context context;
    private final VaultEntry entry;
    private final boolean dark;
    private final boolean vi;
    final Dialog page;
    final FrameLayout stage;
    private final LinearLayout actions;
    private volatile boolean closed;
    /** The decrypted copy, to remove; null when Zalo's own file is shown. */
    private volatile File copy;
    private VaultPlayer player;

    static void show(Context context, VaultEntry entry, boolean dark, boolean vi, Runnable onClosed) {
        boolean here = entry.path != null && new File(entry.path).isFile();
        Runnable open = () -> {
            VaultPreview preview = new VaultPreview(context, entry, dark, vi, onClosed);
            VaultViews.showPage(preview.page);
            preview.load(here);
        };
        if (here || entry.size <= ASK_ABOVE || VaultServices.onWifi(context)) {
            open.run();
            return;
        }
        String size = ZVaultSettings.formatSize(entry.size);
        ZaloUi.confirm(context, dark, vi ? "Tải " + size + "?" : "Download " + size + "?",
            vi ? "Bạn đang dùng dữ liệu di động." : "You are on mobile data.", vi ? "Huỷ" : "Cancel", vi ? "Tải" : "Download",
            () -> { }, open);
    }

    VaultPreview(Context context, VaultEntry entry, boolean dark, boolean vi, Runnable onClosed) {
        this.context = context;
        this.entry = entry;
        this.dark = dark;
        this.vi = vi;
        page = ZaloUi.page(context, entry.fileName(null), dark);
        LinearLayout body = VaultViews.replaceBody(page);
        stage = new FrameLayout(context);
        body.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout note = new LinearLayout(context);
        note.setPadding(px(16), px(10), px(16), 0);
        note.addView(VaultViews.iconText(context, dark, "user_circle", VaultLabels.chatName(entry, vi), 13),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        note.addView(VaultViews.iconText(context, dark, "calendar", VaultLabels.date(context, entry), 13));
        TextView size = VaultViews.iconText(context, dark, "storage", ZVaultSettings.formatSize(entry.size), 13);
        size.setPadding(px(12), 0, 0, 0);
        note.addView(size);
        body.addView(note);
        actions = new LinearLayout(context);
        actions.setGravity(Gravity.END);
        actions.setPadding(px(12), px(10), px(12), px(14));
        body.addView(actions);
        page.setOnDismissListener(dialog -> {
            closed = true;
            if (player != null) player.stop();
            File file = copy;
            if (file != null) file.delete();
            onClosed.run();
        });
    }

    private void load(boolean here) {
        TextView progress = message(vi ? "Đang tải…" : "Loading…");
        VaultServices.RESTORES.execute(() -> {
            File file = null;
            byte[] head = null;
            Bitmap picture = null;
            String error = null;
            try {
                if (here) {
                    file = new File(entry.path);
                } else {
                    file = target();
                    copy = file;
                    long[] shown = { 0 };
                    VaultObjects.fetch(context, entry, file, bytes -> {
                        if (closed) throw new IOException("closed");
                        long now = System.currentTimeMillis();
                        if (now - shown[0] < 200) return;
                        shown[0] = now;
                        int percent = (int) Math.min(100, bytes * 100 / Math.max(1, entry.size));
                        VaultServices.MAIN.post(() -> progress.setText((vi ? "Đang tải " : "Loading ") + percent + "%"));
                    });
                }
                head = head(file);
                if (entry.type == VaultContent.UNKNOWN) {
                    entry.type = VaultContent.typeOf(head);
                    VaultServices.store().updateObject(entry);
                }
                if (entry.kind() == VaultEntry.Kind.PHOTO) {
                    picture = VaultViews.decode(file.getPath(), context.getResources().getDisplayMetrics().widthPixels);
                }
            } catch (IOException | GeneralSecurityException failure) {
                error = VaultWorker.describe(failure);
                NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "preview failed: " + error);
            } catch (RuntimeException | OutOfMemoryError failure) {
                error = failure.getClass().getSimpleName();
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "preview failed", failure);
            }
            if (closed) {
                if (!here && file != null) file.delete();
                return;
            }
            File ready = file;
            byte[] start = head;
            Bitmap image = picture;
            String failed = error;
            VaultServices.MAIN.post(() -> {
                if (closed) return;
                if (failed != null) message((vi ? "Không mở được: " : "Could not open: ") + failed);
                else present(ready, start, image);
            });
        });
    }

    /** A new file in the preview folder, emptied first: a killed app leaves its copy behind. */
    private File target() throws IOException {
        File folder = new File(context.getCacheDir(), FOLDER);
        File[] old = folder.listFiles();
        if (old != null) for (File file : old) file.delete();
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no cache folder");
        return new File(folder, Long.toHexString(System.nanoTime()));
    }

    private static byte[] head(File file) throws IOException {
        byte[] head = new byte[(int) Math.min(HEAD, file.length())];
        try (InputStream in = new FileInputStream(file)) {
            StreamingAead.readFully(in, head, head.length);
        }
        return head;
    }

    private void present(File file, byte[] head, Bitmap picture) {
        VaultEntry.Kind kind = entry.kind();
        if (kind == VaultEntry.Kind.MESSAGES) {
            message(vi ? "Đây là một phần của bản sao lưu tin nhắn, nên không xem và không xoá được ở đây."
                : "This is part of a message backup, so it cannot be viewed or deleted here.");
            return;
        }
        if (picture != null) {
            stage.removeAllViews();
            ImageView image = new ImageView(context);
            image.setImageBitmap(picture);
            image.setContentDescription(VaultLabels.kindNames(vi)[kind.ordinal()]);
            stage.addView(image, VaultViews.fill());
        } else if (kind == VaultEntry.Kind.VIDEO || kind == VaultEntry.Kind.VOICE) {
            stage.removeAllViews();
            player = new VaultPlayer(context, dark, vi, file, () -> message(vi ? "Không phát được trên máy này. Hãy lưu về máy để mở."
                : "This phone cannot play it here. Save it to open it."));
            stage.addView(player, VaultViews.fill());
        } else {
            message(vi ? "Loại tệp này không xem trước được. Hãy lưu về máy để mở." : "No preview for this kind of file. Save it to open it.");
        }
        TextView save = addActions();
        save.setOnClickListener(view -> save(save, file, head));
    }

    /** Delete and save; returns the save button. */
    TextView addActions() {
        TextView delete = VaultDelete.button(context, dark, vi);
        delete.setOnClickListener(view -> VaultDelete.confirm(context, dark, vi, Collections.singletonList(entry), page::dismiss));
        actions.addView(delete);
        TextView save = ZaloUi.button(context, vi ? "Lưu về máy" : "Save to phone", true, dark);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = px(8);
        actions.addView(save, params);
        return save;
    }

    private TextView message(String text) {
        stage.removeAllViews();
        TextView view = ZVaultSettings.small(context, dark, text, 15);
        view.setGravity(Gravity.CENTER);
        view.setPadding(px(32), 0, px(32), 0);
        stage.addView(view, VaultViews.fill());
        return view;
    }

    // ==================== saving ====================

    private void save(TextView button, File file, byte[] head) {
        button.setEnabled(false);
        VaultServices.RESTORES.execute(() -> {
            String saved = null;
            try {
                saved = VaultDownload.save(context, file, entry.fileName(VaultContent.extension(head)));
            } catch (IOException | RuntimeException failure) {
                NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "saving failed", failure);
            }
            String name = saved;
            VaultServices.MAIN.post(() -> {
                button.setEnabled(true);
                Toast.makeText(context, name != null ? (vi ? "Đã lưu vào Tải xuống: " : "Saved to Downloads: ") + name
                    : (vi ? "Không lưu được" : "Could not save"), Toast.LENGTH_LONG).show();
            });
        });
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
