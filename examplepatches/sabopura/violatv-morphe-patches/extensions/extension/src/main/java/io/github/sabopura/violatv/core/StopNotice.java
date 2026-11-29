package io.github.sabopura.violatv.core;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.Locale;

/**
 * Tells the viewer, once, that self-repair stopped a feature after an error, and where to report it: without
 * this, a feature that quietly stops reads as one that never worked. The settings show it too, until the app
 * restarts (the masthead and the feature's row).
 */
final class StopNotice {
    private StopNotice() {
    }

    static void show(int feature) {
        Context context = App.context();
        if (context == null) return;
        boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        String text = japanese
                ? "ViolaTV：「" + Features.TITLE_JA[feature] + "」がエラーで止まりました。設定の「このパッチについて」から報告できます。"
                : "ViolaTV: \u201c" + Features.TITLE_EN[feature] + "\u201d stopped after an error. You can report it from About this patch in ViolaTV's settings.";
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
