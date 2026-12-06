package app.bin0culars.extension.reddit;

import android.content.Context;
import android.widget.TextView;
import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class SettingsNamePatch {

    private static final String SETTING_KEY = "settings_name";
    private static final String DEFAULT_TITLE = "bin0culars mods";

    private static volatile int labelContentPolicyId;
    private static volatile boolean labelIdResolved;

    private SettingsNamePatch() {
    }

    public static String getName(Context context) {
        String custom = customName();
        if (custom != null) {
            return custom;
        }
        return defaultName(context);
    }

    static String customName() {
        String choice = BinocularsMods.getChoice(SETTING_KEY);
        if ("mods".equals(choice)) {
            return "Mods";
        }
        if ("custom".equals(choice)) {
            String text = BinocularsMods.getChoiceText(SETTING_KEY);
            if (text != null) {
                text = text.trim();
                if (!text.isEmpty()) {
                    return text;
                }
            }
        }
        return null;
    }

    public static void setRowTitle(TextView view, int resId) {
        view.setText(resId);
        Context context = view.getContext();
        int targetId = getLabelContentPolicyId(context);
        if (targetId != 0 && resId == targetId) {
            String custom = customName();
            if (custom != null) {
                view.setText(custom);
            }
        }
    }

    public static String settingsRowTitle(String original) {
        String custom = customName();
        return custom != null ? custom : original;
    }

    private static int getLabelContentPolicyId(Context context) {
        if (!labelIdResolved && context != null) {
            try {
                labelContentPolicyId = context.getResources().getIdentifier(
                        "label_content_policy", "string", context.getPackageName());
            } catch (Throwable ignored) {
            }
            labelIdResolved = true;
        }
        return labelContentPolicyId;
    }

    private static String defaultName(Context context) {
        if (context != null) {
            try {
                int id = context.getResources().getIdentifier(
                        "bin0culars_mods_title", "string", context.getPackageName());
                if (id != 0) {
                    return context.getString(id);
                }
            } catch (Throwable ignored) {
            }
        }
        return DEFAULT_TITLE;
    }
}
