package dev.utaa.linimal.extension.settings;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.util.function.Consumer;

import dev.utaa.linimal.extension.features.font.CustomFontFiles;
import dev.utaa.linimal.extension.features.font.CustomFontFiles.ImportResult;

/** 画面の再生成をまたいで取り込み結果を一度だけ渡します。通知先の操作はメインスレッドに限定します。 */
final class FontImportTask {
    private Consumer<ImportResult> listener;
    private ImportResult result;

    FontImportTask(Context application, Uri uri) {
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            ImportResult imported = read(application, uri);
            main.post(() -> {
                result = imported;
                deliver();
            });
        }, "linimal-custom-font-import").start();
    }

    private static ImportResult read(Context application, Uri uri) {
        try {
            return CustomFontFiles.importFont(application, uri);
        } catch (RuntimeException exception) {
            return ImportResult.READ_FAILED;
        }
    }

    void attach(Consumer<ImportResult> listener) {
        this.listener = listener;
        deliver();
    }

    void detach() {
        listener = null;
    }

    private void deliver() {
        if (result != null && listener != null) {
            Consumer<ImportResult> target = listener;
            listener = null;
            ImportResult finished = result;
            result = null;
            target.accept(finished);
        }
    }
}
