package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;

public final class RecordingMigration {
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final Uri AUDIO = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
    private static final String FILTER = "relative_path = ? AND owner_package_name = ? AND is_pending = 0";

    private RecordingMigration() {}

    public static void confirm(Activity activity) {
        if (activity.isFinishing() || android.os.Build.VERSION.SDK_INT < 29) return;
        new AlertDialog.Builder(activity).setTitle("Chuyển bản ghi vào bộ nhớ riêng")
            .setMessage("Zen chuyển bản ghi cũ từ Music vào bộ nhớ riêng của Zalo. Gỡ Zalo hoặc xóa dữ liệu ứng dụng sẽ xóa các bản ghi riêng.")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Chuyển", (dialog, which) -> {
                if (RUNNING.compareAndSet(false, true)) new Thread(() -> migrate(activity), "ZenRecordingMigration").start();
            }).show();
    }

    private static void migrate(Activity activity) {
        ContentResolver resolver = activity.getContentResolver();
        String[] args = {RecordingSaver.RELATIVE_PATH + "/", activity.getPackageName()};
        int moved = 0;
        int failed = 0;
        try (Cursor rows = resolver.query(AUDIO, new String[] {"_id", "_display_name", "date_added"},
                FILTER, args, null)) {
            if (rows == null) throw new IOException("Cannot read old recordings");
            while (rows.moveToNext()) {
                long id = rows.getLong(0);
                Uri source = ContentUris.withAppendedId(AUDIO, id);
                String name = rows.getString(1);
                if (name == null || !name.matches("[^/\\\\]+\\.(m4a|wav)")) continue;
                int dot = name.lastIndexOf('.');
                String targetName = name.substring(0, dot) + "-legacy-" + id + name.substring(dot);
                File temp = null;
                try {
                    File target = new File(RecordingSaver.privateDirectory(activity), targetName);
                    if (!target.exists()) {
                        temp = RecordingSaver.temporaryFile(activity);
                        try (InputStream input = resolver.openInputStream(source)) {
                            if (input == null) throw new IOException("Cannot open old recording");
                            Files.copy(input, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                        verify(resolver, source, temp);
                        long time = rows.getLong(2) * 1000;
                        RecordingSaver.publish(temp, target.getParentFile(), targetName,
                            time > 0 ? time : System.currentTimeMillis());
                    } else {
                        verify(resolver, source, target);
                    }
                    if (resolver.delete(source, FILTER, args) != 1) throw new IOException("Cannot remove old copy");
                    moved++;
                } catch (Exception failure) {
                    failed++;
                } finally {
                    if (temp != null) temp.delete();
                }
            }
        } catch (Exception failure) {
            failed++;
        } finally {
            RUNNING.set(false);
        }
        String result = "Đã chuyển " + moved + " bản ghi" + (failed == 0 ? "" : " · Còn lỗi: " + failed);
        activity.runOnUiThread(() -> Toast.makeText(activity, result, Toast.LENGTH_LONG).show());
    }

    private static void verify(ContentResolver resolver, Uri source, File copy) throws Exception {
        if (copy.length() <= 0) throw new IOException("Empty recording");
        try (InputStream input = resolver.openInputStream(source);
             InputStream saved = Files.newInputStream(copy.toPath())) {
            if (input == null || !MessageDigest.isEqual(digest(input), digest(saved))) {
                throw new IOException("Recording verification failed");
            }
        }
    }

    private static byte[] digest(InputStream input) throws Exception {
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[65536];
        for (int count; (count = input.read(buffer)) != -1;) hash.update(buffer, 0, count);
        return hash.digest();
    }
}
