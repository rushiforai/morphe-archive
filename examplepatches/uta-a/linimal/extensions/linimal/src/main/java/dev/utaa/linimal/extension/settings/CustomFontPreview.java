package dev.utaa.linimal.extension.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import dev.utaa.linimal.extension.features.font.CustomFontFiles;
import dev.utaa.linimal.extension.i18n.LinimalText;
import dev.utaa.linimal.extension.settings.ui.LinimalPalette;

/** 見本だけに取り込み済みの書体を使い、案内文やほかの設定項目は変えません。 */
final class CustomFontPreview extends LinearLayout {
    private static final Executor READER = Executors.newSingleThreadExecutor(
            runnable -> new Thread(runnable, "linimal-font-preview"));
    private final TextView sample;
    private final TextView note;
    private long requested = -1;

    CustomFontPreview(Context context, LinimalPalette palette) {
        super(context);
        setOrientation(VERTICAL);
        float density = getResources().getDisplayMetrics().density;
        int side = Math.round(20 * density);
        int gap = Math.round(8 * density);
        setPadding(side, gap, side, gap);
        addView(label(LinimalText.t("フォントのプレビュー"), 13, palette.secondaryText));
        sample = label(LinimalText.t("こんにちは、LINE! Aa 123"), 22, palette.primaryText);
        sample.setPadding(0, gap, 0, gap);
        addView(sample);
        note = label("", 13, palette.secondaryText);
        addView(note);
        setVisibility(GONE);
    }

    private TextView label(String text, int size, int color) {
        TextView label = new TextView(getContext());
        label.setTextColor(color);
        label.setTextSize(size);
        label.setText(text);
        return label;
    }

    void clear() {
        requested = -1;
        setVisibility(GONE);
        sample.setTypeface(null);
    }

    void showImportedFont() {
        long revision = CustomFontFiles.importRevision();
        if (requested == revision) {
            return;
        }
        clear();
        requested = revision;
        File file = CustomFontFiles.fontFile(getContext());
        WeakReference<CustomFontPreview> target = new WeakReference<>(this);
        READER.execute(() -> load(target, file, revision));
    }

    private static void load(WeakReference<CustomFontPreview> target, File file, long revision) {
        if (target.get() == null || revision != CustomFontFiles.importRevision()) {
            return;
        }
        Typeface typeface;
        try {
            typeface = new Typeface.Builder(file).build();
        } catch (RuntimeException | OutOfMemoryError error) {
            typeface = null;
        }
        Typeface result = typeface;
        new Handler(Looper.getMainLooper()).post(() -> {
            CustomFontPreview preview = target.get();
            if (preview == null || preview.requested != revision || revision != CustomFontFiles.importRevision()) {
                return;
            }
            preview.sample.setTypeface(result);
            preview.sample.setVisibility(result == null ? GONE : VISIBLE);
            preview.note.setText(result == null ? LinimalText.t("プレビューを表示できませんでした。")
                    : LinimalText.t("このフォントにない文字は標準の書体で表示されます。"));
            preview.setVisibility(VISIBLE);
        });
    }
}
