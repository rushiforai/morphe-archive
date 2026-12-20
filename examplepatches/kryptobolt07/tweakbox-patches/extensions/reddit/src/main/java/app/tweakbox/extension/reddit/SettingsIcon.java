package app.tweakbox.extension.reddit;

import android.content.Context;
import android.widget.ImageView;

import kotlin.jvm.functions.Function2;

/** A Reddit icon drawn in the leading slot of Reddit's settings row, tinted like Reddit's own row icons. */
final class SettingsIcon {
    private SettingsIcon() {}

    static Function2<Object, Integer, Object> of(String drawable) {
        return (composer, flags) -> {
            RedditCompose.renderAndroidView(context -> view(context, drawable), ignored -> RedditCompose.unit(),
                    composer);
            return RedditCompose.unit();
        };
    }

    private static ImageView view(Context context, String drawable) {
        ImageView icon = new ImageView(context);
        if (Diagnostics.RECORDING && "icon_tools".equals(drawable)) Diagnostics.delegated(icon, "settings.entryIcon");
        icon.setImageResource(ChatSearchUi.icon(context, drawable));
        icon.setColorFilter(ChatSearchUi.color(context, "rdt_ds_color_tone1"));
        icon.setImportantForAccessibility(ImageView.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }
}
