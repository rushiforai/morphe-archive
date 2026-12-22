package dev.utaa.linimal.extension.features.font;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.utaa.linimal.extension.config.LinimalConfig;
import dev.utaa.linimal.extension.config.LinimalConfigHealth;
import dev.utaa.linimal.extension.config.LinimalFeature;
import dev.utaa.linimal.extension.i18n.LinimalText;
import dev.utaa.linimal.extension.settings.LinimalSettingsActivity;
import dev.utaa.linimal.extension.settings.ui.ChevronDrawable;
import dev.utaa.linimal.extension.settings.ui.LinimalPalette;
import dev.utaa.linimal.extension.status.PatchStatus;
import dev.utaa.linimal.extension.status.PatchStatusReadResult;

/** 公式フォント画面の ComposeView はそのままに、下端に Linimal の入口を確保します。 */
public final class FontSettingsEntryHooks {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private FontSettingsEntryHooks() {
    }

    public static View wrap(View original) {
        try {
            if (original == null || original.getParent() != null || original.getLayoutParams() != null) {
                return original;
            }
            LinimalConfig config = LinimalConfig.get();
            PatchStatusReadResult status = config.getPatchStatusResult();
            if (status == null || !status.isAvailable() || !canShow(config.getRuntimeHealth(),
                    config.isFontSettingsEntryEnabled(),
                    status.getReport().getFeatureStatus(LinimalFeature.CUSTOM_FONT.getFeatureId()))) {
                return original;
            }
            Context context = original.getContext();
            LinimalPalette palette = LinimalPalette.of(context);
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(palette.background);
            View divider = new View(context);
            divider.setBackgroundColor(palette.divider);
            root.addView(divider, new LinearLayout.LayoutParams(MATCH, 1));
            root.addView(createEntry(context, palette), new LinearLayout.LayoutParams(MATCH, WRAP));
            // 公式 View は最後に追加します。入口の構築に失敗しても元の親子関係は変わりません。
            root.addView(original, 0, new LinearLayout.LayoutParams(MATCH, 0, 1f));
            return root;
        } catch (Throwable ignored) {
            return original;
        }
    }

    static boolean canShow(LinimalConfigHealth health, boolean enabled, PatchStatus customFont) {
        // 取り込み前・適用 OFF でも入口から設定できるよう、適用スイッチの値は参照しません。
        return health == LinimalConfigHealth.OK && enabled && customFont == PatchStatus.OK;
    }

    private static View createEntry(Context context, LinimalPalette palette) {
        float density = context.getResources().getDisplayMetrics().density;
        int left = Math.round(20 * density);
        int right = Math.round(12 * density);
        int vertical = Math.round(14 * density);
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Math.round(56 * density));
        row.setPadding(left, vertical, right, vertical);
        row.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(left + bars.left, vertical, right + bars.right, vertical + bars.bottom);
            return insets;
        });
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(palette.ripple),
                new ColorDrawable(palette.background), null));
        TextView title = new TextView(context);
        title.setText(LinimalText.t("カスタムフォント"));
        title.setTextSize(16);
        title.setTextColor(palette.primaryText);
        row.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView source = new TextView(context);
        source.setText("Linimal");
        source.setTextSize(13);
        source.setTextColor(palette.accentText);
        source.setPadding(right, 0, 0, 0);
        row.addView(source, new LinearLayout.LayoutParams(WRAP, WRAP));
        ImageView arrow = new ImageView(context);
        arrow.setImageDrawable(new ChevronDrawable(palette.secondaryText, density));
        arrow.setScaleType(ImageView.ScaleType.CENTER);
        int size = Math.round(32 * density);
        row.addView(arrow, new LinearLayout.LayoutParams(size, size));
        row.setFocusable(true);
        row.setOnClickListener(view -> {
            try {
                context.startActivity(LinimalSettingsActivity.fontSettingsIntent(context));
            } catch (Throwable ignored) {
                // 起動できなくても公式の設定画面は閉じません。
            }
        });
        return row;
    }
}
