package app.template.extension.lwhub;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.template.extension.digits.ArabicDigitsRuntime;
import app.template.extension.ui.GboardUi;

/**
 * The single "LW patch" entry of Gboard's settings opens this screen. It lists the screens of this
 * patch bundle ("Learned words", "App keyboard language", "OTP auto copy"), styled like Gboard's
 * own settings.
 *
 * "Learned words" always has a row. When the "Learned words backup" patch was not applied (its
 * activity is not in the manifest), the row says so instead of silently disappearing.
 */
public class LwPatchHubActivity extends Activity {
    private static final String LEARNED_WORDS_ACTIVITY =
            "app.template.extension.learnwords.LearnedWordsBackupActivity";
    private static final String APP_LANGUAGE_ACTIVITY =
            "app.template.extension.applanguage.AppLanguageActivity";
    private static final String OTP_ACTIVITY =
            "app.template.extension.otp.OtpAutoCopyActivity";
    private static final String LEARN_RUNTIME =
            "app.template.extension.learnwords.LearnWordsRuntime";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        GboardUi ui = GboardUi.begin(this);
        super.onCreate(savedInstanceState);
        setTitle("LW patch");
        ui.configureWindow();

        LinearLayout root = ui.root("LW patch");
        LinearLayout column = ui.column();
        GboardUi.Group group = ui.group(column);

        int rows = 0;
        if (exists(LEARNED_WORDS_ACTIVITY)) {
            group.add(openRow(ui.row(GboardUi.ICON_WORDS, "Learned words",
                    "Back up, restore and view the words Gboard learned from your typing"),
                    LEARNED_WORDS_ACTIVITY));
            rows++;
        } else if (classExists(LEARN_RUNTIME)) {
            View row = ui.row(GboardUi.ICON_WORDS, "Learned words",
                    "Not enabled. Select \"Learned words backup\" in Morphe and patch again");
            row.setOnClickListener(v -> Toast.makeText(this,
                    "Select the \"Learned words backup\" patch in Morphe, then patch Gboard again.",
                    Toast.LENGTH_LONG).show());
            group.add(row);
            rows++;
        }
        if (exists(APP_LANGUAGE_ACTIVITY)) {
            group.add(openRow(ui.row(GboardUi.ICON_GLOBE, "App keyboard language",
                    "Choose the keyboard language Gboard uses in each app"),
                    APP_LANGUAGE_ACTIVITY));
            rows++;
        }
        if (exists(OTP_ACTIVITY)) {
            group.add(openRow(ui.row(GboardUi.ICON_LIST, "OTP auto copy",
                    "Copy verification codes from the notifications of the apps you choose"),
                    OTP_ACTIVITY));
            rows++;
        }
        if (hasDigitsPatch()) {
            LinearLayout row = ui.row(GboardUi.ICON_DIGITS, "English digits on Arabic keyboard",
                    "Arabic keys show and type 123, with ١٢٣ on long press");
            GboardUi.M3Switch toggle = ui.switchView(ArabicDigitsRuntime.isEnabled(this));
            row.addView(toggle);
            row.setOnClickListener(v -> {
                boolean enabled = !toggle.isChecked();
                toggle.setChecked(enabled, true);
                ArabicDigitsRuntime.setEnabled(this, enabled);
            });
            group.add(row);
            rows++;
        }
        if (rows == 0) {
            group.add(ui.row(GboardUi.ICON_NONE, "Nothing here",
                    "No screens of this patch are enabled."));
        }

        ui.addScrolling(root, column);
        setContentView(root);
    }

    /** The digits patch marks the manifest; the extension code alone does not mean it is on. */
    private boolean hasDigitsPatch() {
        try {
            android.os.Bundle meta = getPackageManager()
                    .getApplicationInfo(getPackageName(),
                            PackageManager.GET_META_DATA).metaData;
            return meta != null && meta.getBoolean("lw_arabic_digits", false);
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private boolean exists(String className) {
        try {
            getPackageManager().getActivityInfo(new ComponentName(getPackageName(), className), 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private View openRow(View row, String className) {
        row.setOnClickListener(v -> {
            try {
                startActivity(new Intent().setClassName(getPackageName(), className));
            } catch (Throwable ignored) {
                // The screen is not available.
            }
        });
        return row;
    }
}
