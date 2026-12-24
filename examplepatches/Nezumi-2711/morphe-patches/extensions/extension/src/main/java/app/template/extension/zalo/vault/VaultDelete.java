package app.template.extension.zalo.vault;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collection;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** Deleting files from the server: the question, the progress and the outcome. */
final class VaultDelete {
    private VaultDelete() { }

    static TextView button(Context context, boolean dark, boolean vi) {
        TextView delete = ZaloUi.button(context, vi ? "Xoá" : "Delete", true, dark);
        delete.setBackgroundTintList(ColorStateList.valueOf(0xFFC92F30));
        delete.setTextColor(0xFFFFFFFF);
        return delete;
    }

    /** Asks, deletes from the server with a progress box, reports. {@code onDone} runs unless the user said no. */
    static void confirm(Context context, boolean dark, boolean vi, Collection<VaultEntry> files, Runnable onDone) {
        ZaloUi.confirm(context, dark, question(files, vi), warning(files, vi), vi ? "Huỷ" : "Cancel", vi ? "Xoá" : "Delete", () -> { },
            () -> delete(context, dark, vi, files, onDone));
    }

    static String question(Collection<VaultEntry> files, boolean vi) {
        return (vi ? "Xoá " : "Delete ") + VaultLabels.count(files.size(), vi) + " (" + ZVaultSettings.formatSize(bytes(files))
            + (vi ? ") khỏi S3?" : ") from S3?");
    }

    static String warning(Collection<VaultEntry> files, boolean vi) {
        int unknown = 0;
        for (VaultEntry entry : files) if (entry.type == VaultContent.UNKNOWN) unknown++;
        return (vi ? "Không thể hoàn tác. Máy khác dùng chung kho này cũng mất bản sao lưu. Tin nhắn và tệp trên máy vẫn giữ nguyên."
            : "This cannot be undone. Other phones using this vault lose the backup too. Messages and files on this phone stay.")
            + (unknown == 0 ? "" : vi ? "\n\n" + VaultLabels.count(unknown, true) + " chưa rõ nguồn sẽ được kiểm tra trước; tệp nào không chắc chắn sẽ được giữ lại."
                : "\n\n" + VaultLabels.count(unknown, false) + " of unknown origin will be checked first; whatever is not certain is kept.");
    }

    static String done(int files, long bytes, boolean vi) {
        return (vi ? "Đã xoá " : "Deleted ") + VaultLabels.count(files, vi) + " · " + ZVaultSettings.formatSize(bytes);
    }

    private static void delete(Context context, boolean dark, boolean vi, Collection<VaultEntry> files, Runnable onDone) {
        Dialog box = new Dialog(context);
        box.requestWindowFeature(Window.FEATURE_NO_TITLE);
        box.setCancelable(false);
        LinearLayout content = ZaloForm.box(context, dark);
        TextView text = VaultViews.text(context, dark, vi ? "Đang xoá…" : "Deleting…", 15);
        content.addView(text);
        ZaloForm.showDialog(box, content, context);
        VaultServices.CATALOG.execute(() -> {
            VaultObjects.Deletion result;
            try {
                result = VaultObjects.delete(context.getApplicationContext(), files, done -> VaultServices.MAIN.post(() ->
                    text.setText((vi ? "Đang xoá " : "Deleting ") + done + "/" + files.size())));
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, "VaultDelete", "deleting failed", failure);
                result = new VaultObjects.Deletion();
                result.failed = files.size();
                result.error = failure.getClass().getSimpleName();
            }
            VaultObjects.Deletion report = result;
            VaultServices.MAIN.post(() -> {
                Activity activity = ZaloEnv.activityOf(context);
                if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return;
                box.dismiss();
                onDone.run();
                report(context, dark, vi, report);
            });
        });
    }

    private static void report(Context context, boolean dark, boolean vi, VaultObjects.Deletion result) {
        String done = done(result.deleted, result.bytes, vi);
        if (result.kept == 0 && result.failed == 0) {
            Toast.makeText(context, done, Toast.LENGTH_SHORT).show();
            return;
        }
        String message = done;
        if (result.kept > 0) message += "\n\n" + (vi ? "Giữ lại " + VaultLabels.count(result.kept, true) + " vì không chắc đó là ảnh, video hay tệp; có thể là bản sao lưu tin nhắn."
            : "Kept " + VaultLabels.count(result.kept, false) + ": not certainly media, possibly a message backup.");
        if (result.failed > 0) message += "\n\n" + (vi ? "Chưa xoá được " + VaultLabels.count(result.failed, true) + ", vẫn còn trong danh sách: "
            : "Could not delete " + VaultLabels.count(result.failed, false) + ", still in the list: ") + result.error;
        ZaloUi.confirm(context, dark, vi ? "Chưa xoá hết" : "Not everything was deleted", message, vi ? "Đóng" : "Close", "OK", () -> { }, () -> { });
    }

    static long bytes(Collection<VaultEntry> files) {
        long bytes = 0;
        for (VaultEntry entry : files) bytes += entry.size;
        return bytes;
    }
}
