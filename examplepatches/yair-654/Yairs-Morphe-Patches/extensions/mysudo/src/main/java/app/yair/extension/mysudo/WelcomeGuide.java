package app.yair.extension.mysudo;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/**
 * The first screen until there is an account. It takes the place of the app's own first screen, which offers to create
 * an account: that needs a Google check that only the original app can pass.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class WelcomeGuide {
    static final String WHERE_TO_SCAN = "Settings > Backup & Import/Export > Export to another device";

    private WelcomeGuide() {
    }

    /** Called instead of the first screen's onCreateView. [action] is that screen's way to the QR code screen. */
    public static View create(LayoutInflater inflater, String action) {
        Context context = inflater.getContext();
        Ui ui = new Ui(context);
        String name = App.name(context);

        LinearLayout column = ui.column();
        column.setPadding(ui.dp(20), ui.dp(24), ui.dp(20), ui.dp(24));

        column.addView(ui.title("Welcome to " + name, 26));
        column.addView(ui.text("You need an existing MySudo account. Create accounts and buy plans in the original "
                + "MySudo app, then move your account here.", 16, ui.dimText), ui.below(8));

        LinearLayout otherDevice = ui.card("Easiest: from another device",
                "If the original MySudo is on another phone or tablet:",
                "Tap 'Show QR code' below.",
                "On the other device, open the original MySudo, go to " + WHERE_TO_SCAN + ", and scan the code.");
        otherDevice.addView(ui.button("Show QR code", true, view -> showQrCode(context, action)), ui.below(16));
        column.addView(otherDevice, ui.below(20));

        column.addView(ui.card("Original MySudo on this phone?",
                "A phone can't scan its own screen, so you need a second screen, such as a computer or tablet. It "
                        + "doesn't need MySudo.",
                "Get the second screen ready to open a picture, by email or chat for example.",
                "Tap 'Show QR code' above, then 'Share QR code', and send the picture to that screen. The code "
                        + "changes every 50 seconds, so be quick.",
                "On this phone, open the original MySudo, go to " + WHERE_TO_SCAN + ", and scan the second screen.",
                "Come back here when it's done, and delete the picture."), ui.below(14));

        LinearLayout backup = ui.card("Have a backup file?",
                "You'll need your recovery password. Only a file saved with 'Save backup to a file' in " + name
                        + " works.");
        backup.addView(ui.button("Restore from a file", false, view -> BackupFileActivity.restore(context)),
                ui.below(16));
        column.addView(backup, ui.below(14));

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(ui.background);
        scroll.setFillViewport(true);
        scroll.addView(column);
        // Keep the text clear of the status and navigation bars on edge-to-edge screens.
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        scroll.requestApplyInsets();
        return scroll;
    }

    private static void showQrCode(Context context, String action) {
        Activity activity = App.activity(context);
        if (activity == null) return;
        try {
            navigate(activity, App.id(context, "navHostFragment"), App.id(context, action));
        } catch (IllegalArgumentException alreadyThere) {
            // A second tap while the QR code screen is opening.
        }
    }

    /** Opens the QR code screen. The patch fills this in with the app's own navigation code. */
    private static void navigate(Activity activity, int host, int action) {
        throw new IllegalStateException("Not patched");
    }
}
