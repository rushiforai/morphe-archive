package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

/**
 * Repeats the user's own Normal Capsule taps at a slow pace. It knows no button positions: the user
 * points at them once. Any touch, scene change or pause ends the run.
 */
@SuppressWarnings("unused")
public final class NormalGachaController {
    private static final String GACHA = "GatyaInit[N]_E";
    private static final String STORAGE = "StorageInit_E";
    private static final long PERIOD_MS = 700;
    /** One action tap, then these taps to skip the animation. */
    private static final int SKIPS = 3;
    private static final int MAX_ROLLS = 100;

    private static OverlayKit.Panel panel;
    private static OverlayKit.RunButton run;

    private NormalGachaController() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(new BattleCatsBridge.Listener() {
                @Override
                public void onScene(String scene) {
                    update(scene);
                }
            });
        } catch (Throwable t) {
            Log.w(OverlayKit.TAG, "Gacha init", t);
        }
    }

    private static void update(String scene) {
        if (panel != null) {
            panel.remove();
            panel = null;
            OverlayKit.cancelCalibration();
        }
        Activity a = BattleCatsBridge.activity();
        if (a == null || !(GACHA.equals(scene) || STORAGE.equals(scene))) return;
        boolean gacha = GACHA.equals(scene);
        // Separate positions, so a tap for one screen is never used on the other.
        String key = gacha ? "gacha" : "storage";
        panel = new OverlayKit.Panel(a, key, gacha ? "Bulk roll" : "Bulk storage", true, 0);
        run = new OverlayKit.RunButton(a, "Start", () -> askCount(a, scene, key));
        panel.body.addView(run.view);
        panel.body.addView(OverlayKit.button(a, "Set positions", () -> calibrate(a, key, gacha)));
        panel.show();
    }

    private static void calibrate(Activity a, String key, boolean gacha) {
        String action = gacha
                ? "1/2: Touch the NORMAL ticket roll button (single roll). Nothing is pressed now. "
                + "Never choose a button that spends Cat Food."
                : "1/2: Touch the storage button to repeat. Nothing is pressed now. "
                + "Never choose a button that sells, spends or buys.";
        OverlayKit.calibrate(a, key + ".action", action, () ->
                OverlayKit.calibrate(a, key + ".skip",
                        "2/2: Touch a spot that skips the animation and has no button on it.",
                        () -> Toast.makeText(a, "Saved", Toast.LENGTH_SHORT).show()));
    }

    private static void askCount(Activity a, String scene, String key) {
        float[] action = OverlayKit.point(a, key + ".action");
        float[] skip = OverlayKit.point(a, key + ".skip");
        if (action == null || skip == null) {
            Toast.makeText(a, "Use Set positions first", Toast.LENGTH_LONG).show();
            return;
        }
        EditText input = new EditText(a);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("1 to " + MAX_ROLLS);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("How many times?")
                .setMessage("Do not enter more than the tickets you own. Touch anywhere to stop.")
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> OverlayKit.guarded(
                        () -> start(a, scene, action, skip, input.getText().toString())))
                .show();
    }

    private static void start(Activity a, String scene, float[] action, float[] skip, String typed) {
        int rolls;
        try {
            rolls = Integer.parseInt(typed.trim());
        } catch (NumberFormatException e) {
            rolls = 0;
        }
        if (rolls < 1 || rolls > MAX_ROLLS) {
            Toast.makeText(a, "Enter a number from 1 to " + MAX_ROLLS, Toast.LENGTH_LONG).show();
            return;
        }
        // The scene may have changed while the dialog was open.
        if (panel == null || !scene.equals(BattleCatsBridge.scene())) return;
        float[][] points = new float[1 + SKIPS][];
        points[0] = action;
        for (int i = 1; i < points.length; i++) points[i] = skip;
        int taps = rolls * points.length;
        run.start(done -> BattleCatsBridge.startTaps(points, taps, PERIOD_MS, done));
    }
}
