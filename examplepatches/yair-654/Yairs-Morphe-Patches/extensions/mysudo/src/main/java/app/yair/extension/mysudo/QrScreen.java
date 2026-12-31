package app.yair.extension.mysudo;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;

/**
 * The app's QR code screen ("Import from another device"): clearer steps, the time left on the code, and a button that
 * sends the code to another screen. While it's open, WaitingService keeps the app running in the background.
 */
@SuppressWarnings("unused")
public final class QrScreen {
    /** The app asks its server for a new code this often. The old one stops working then. */
    private static final long CODE_LIFETIME_MS = 50_000;
    private static final String PICTURE_FOLDER = "move-account";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable TICK = QrScreen::tick;

    private static WeakReference<View> screen = new WeakReference<>(null);
    private static TextView timeLeft;
    /** When the code on the screen stops working (SystemClock.elapsedRealtime), 0 while there is none. */
    private static long codeEnds;
    /** The same for the code that was shared last. The app makes new codes in the background, but only this one was sent. */
    private static long sharedCodeEnds;
    private static boolean paired;
    private static boolean notificationsAllowed;

    private QrScreen() {
    }

    // Called by the app's screen and its connection to the server. The connection calls from its own threads.

    public static void opened(View root) {
        screen = new WeakReference<>(root);
        codeEnds = 0;
        sharedCodeEnds = 0;
        paired = false;
        notificationsAllowed = canNotify(root.getContext());
        arrange(root);
        tick();
        askForNotifications(root.getContext());
        WaitingService.start(root.getContext(), WaitingService.GETTING_CODE, 0);
    }

    public static void codeReady() {
        long ends = SystemClock.elapsedRealtime() + CODE_LIFETIME_MS;
        MAIN.post(() -> {
            if (paired) return;
            boolean first = WaitingService.isGettingCode();
            codeEnds = ends;
            tick();
            if (first) notifyState(WaitingService.WAITING);
        });
    }

    public static void codeLost() {
        MAIN.post(() -> {
            if (paired) return;
            codeEnds = 0;
            tick();
        });
    }

    public static void scanned() {
        MAIN.post(() -> {
            paired = true;
            codeEnds = 0;
            sharedCodeEnds = 0;
            tick();
            notifyState(WaitingService.RECEIVING);
        });
    }

    /** The account is here. The app restarts itself next, which Android only allows while it's on the screen. */
    public static void finished() {
        MAIN.post(() -> {
            View root = screen.get();
            if (root != null && root.getWindowVisibility() != View.VISIBLE) {
                WaitingService.accountArrived(root.getContext());
            }
        });
    }

    public static void failed() {
        MAIN.post(() -> notifyState(WaitingService.FAILED));
    }

    public static void closed() {
        MAIN.removeCallbacks(TICK);
        View root = screen.get();
        screen = new WeakReference<>(null);
        timeLeft = null;
        if (root == null) return;
        WaitingService.stop(root.getContext());
        deletePictures(root.getContext());
    }

    /** The notification's Cancel button. Closing the screen ends the connection too. */
    static void cancel() {
        View root = screen.get();
        Activity activity = root == null ? null : App.activity(root.getContext());
        if (activity != null) activity.finishAndRemoveTask();
    }

    private static void notifyState(int state) {
        View root = screen.get();
        if (root != null) WaitingService.update(root.getContext(), state, sharedCodeEnds);
    }

    /** Swaps the app's short explanation for clearer steps, under the QR code. */
    private static void arrange(View root) {
        ScrollView scroll = App.find(root, "backupImportExportScrollView");
        ImageView code = App.find(root, "qrcodeImage");
        View frame = App.find(root, "qrcode");
        if (scroll == null || code == null || frame == null || scroll.getChildCount() == 0) return;

        Context context = root.getContext();
        Ui ui = new Ui(context);
        for (String name : new String[]{"importCodeExpirationExplanation", "separator", "importExplanation"}) {
            View view = App.find(root, name);
            if (view != null) view.setVisibility(View.GONE);
        }
        // The app leaves a lot of room around the code. Less of it brings the steps onto the screen. The top margin
        // still has to clear the title bar, which lies over this view.
        for (View view : new View[]{frame, (View) code.getParent()}) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            margins.topMargin = ui.dp(78);
            margins.bottomMargin = ui.dp(12);
            view.setLayoutParams(margins);
        }

        LinearLayout steps = ui.column();
        steps.setPadding(ui.dp(20), 0, ui.dp(20), ui.dp(24));
        timeLeft = ui.text("", 15, ui.dimText);
        timeLeft.setGravity(Gravity.CENTER_HORIZONTAL);
        steps.addView(timeLeft);

        steps.addView(ui.card("From another device",
                "Open the original MySudo there, go to " + WelcomeGuide.WHERE_TO_SCAN + ", and scan this code."),
                ui.below(16));

        LinearLayout share = ui.card("Original MySudo on this phone?",
                "Send the code to a second screen, such as a computer or tablet. Then scan that screen with the "
                        + "original MySudo on this phone, before the time runs out. " + App.name(context)
                        + " keeps waiting in the background.");
        share.addView(ui.button("Share QR code", true, view -> share(context, code)), ui.below(14));
        steps.addView(share, ui.below(14));

        View content = scroll.getChildAt(0);
        scroll.removeView(content);
        LinearLayout column = ui.column();
        column.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(steps);
        scroll.addView(column);
    }

    /** Runs every second while a code works, also in the background. */
    private static void tick() {
        MAIN.removeCallbacks(TICK);
        long now = SystemClock.elapsedRealtime();
        if (codeEnds <= now) codeEnds = 0;
        if (sharedCodeEnds != 0 && sharedCodeEnds <= now) {
            sharedCodeEnds = 0;
            notifyState(WaitingService.SHARED_CODE_EXPIRED);
        }
        showNotificationOnceAllowed();
        if (codeEnds != 0 || sharedCodeEnds != 0) MAIN.postDelayed(TICK, 1000);

        if (timeLeft == null) return;
        if (paired) {
            timeLeft.setText("Scanned. Your account is on its way.");
        } else if (codeEnds == 0) {
            timeLeft.setText("Getting a new code…");
        } else {
            long seconds = (codeEnds - now + 999) / 1000;
            timeLeft.setText("This code works for " + seconds + (seconds == 1 ? " more second" : " more seconds"));
        }
    }

    /** Android doesn't show a notification that was there before the user allowed them, so it's sent again. */
    private static void showNotificationOnceAllowed() {
        View root = screen.get();
        if (root == null || notificationsAllowed) return;
        notificationsAllowed = canNotify(root.getContext());
        if (notificationsAllowed && codeEnds != 0) notifyState(WaitingService.WAITING);
    }

    private static boolean canNotify(Context context) {
        return Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private static void askForNotifications(Context context) {
        Activity activity = App.activity(context);
        if (activity != null && !notificationsAllowed) {
            activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 4150);
        }
    }

    private static void share(Context context, ImageView code) {
        Drawable shown = code.getDrawable();
        if (codeEnds <= SystemClock.elapsedRealtime() || !(shown instanceof BitmapDrawable)) {
            Toast.makeText(context, "Wait a moment for the new code", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri picture;
        try {
            picture = savePicture(context, ((BitmapDrawable) shown).getBitmap());
        } catch (IOException e) {
            Toast.makeText(context, "Couldn't save the picture. Is the phone's storage full?", Toast.LENGTH_LONG).show();
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, picture)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newRawUri("QR code", picture));
        sharedCodeEnds = codeEnds;
        notifyState(WaitingService.WAITING);
        context.startActivity(Intent.createChooser(send, "Send the code to another screen"));
    }

    /** Draws the code large on white, so a camera can read it from any screen. */
    private static Uri savePicture(Context context, Bitmap code) throws IOException {
        int size = 1000;
        int border = 100;
        Bitmap picture = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(picture);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(code, null, new Rect(border, border, size - border, size - border), null);

        deletePictures(context);
        File folder = pictureFolder(context);
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Can't create " + folder);
        // A new name every time, so no app shows an older code it still has.
        File file = new File(folder, "mysudo-code-" + System.currentTimeMillis() + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            picture.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        // The app's own provider for email attachments shares everything in the cache folder under "cache".
        return new Uri.Builder()
                .scheme("content")
                .authority(context.getPackageName() + ".email_file_provider")
                .appendPath("cache").appendPath(PICTURE_FOLDER).appendPath(file.getName())
                .build();
    }

    private static File pictureFolder(Context context) {
        return new File(context.getCacheDir(), PICTURE_FOLDER);
    }

    private static void deletePictures(Context context) {
        File[] old = pictureFolder(context).listFiles();
        if (old == null) return;
        for (File file : old) file.delete();
    }
}
