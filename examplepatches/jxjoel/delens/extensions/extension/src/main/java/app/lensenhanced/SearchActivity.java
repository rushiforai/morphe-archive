// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.SocketTimeoutException;
import java.util.*;
import java.util.concurrent.*;
import java.net.URI;

/** The patched MAIN and SEND entry. No network work is scheduled by lifecycle callbacks. */
public final class SearchActivity extends Activity {
    private static final int PICK = 42, CAMERA = 43;
    private static final String PREFS = "lens_enhanced";
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private ReviewScreen screen;
    private boolean blackDefault, glassInstalled;
    private UiDialogs dialogs;
    Appearance appearance() { return new Appearance(this, blackDefault, glassInstalled); }
    private CropView preview;
    private TextView status;
    private final List<Choice> engines = new ArrayList<>();
    private List<Choice> options;
    private Choice choice;
    private LocalCamera camera;
    private CodeReader codes;
    private boolean resumed, permissionAsked, offline;
    private long blockSearchUntil;
    private AlertDialog visibleDialog;
    private Bitmap image;
    private Upload operation;
    private Future<?> task;
    private int edge, quality;
    private boolean screenshots, tabOpen;
    // Injectable only within the package for host tests, never read from intents.
    Upload.Connect transport = url -> (javax.net.ssl.HttpsURLConnection) url.openConnection();

    @Override protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(state);
        Bundle flags;
        try {
            flags = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA).metaData;
        } catch (Exception unavailable) { finish(); return; }
        if (flags == null) { finish(); return; }
        Choice.Flags settings = key -> flags.getBoolean("app.lensenhanced." + key);
        options = Choice.available(settings);
        screenshots = settings.enabled("screenshots");
        protect(getWindow());
        offline = settings.enabled("offline");
        if (settings.enabled("scan")) codes = new CodeReader();
        for (Choice c : options)
            if (c != Choice.ASK && c != Choice.SCAN) engines.add(c);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        restore();
        blackDefault = settings.enabled("black");
        glassInstalled = settings.enabled("glass");
        dialogs = new UiDialogs(this, appearance());
        screen = new ReviewScreen(this, settings);
        preview = screen.preview;
        status = screen.status;
        screen.close.setOnClickListener(v -> {
            if (operation != null) stop("Cancelled. Data already sent cannot be recalled.");
            else if (image == null) finish();
            else { clear(); openCamera(); }
        });
        screen.settings.setOnClickListener(v -> settings());
        screen.gallery.setOnClickListener(v -> pick());
        screen.camera.setOnClickListener(v -> openCamera());
        screen.rotate.setOnClickListener(v -> rotate());
        screen.chip.setOnClickListener(v -> showCode(screen.chip));
        screen.provider.setOnClickListener(v -> choose(false));
        screen.cancel.setOnClickListener(v -> stop("Cancelled. Data already sent cannot be recalled."));
        screen.action.setOnClickListener(v -> {
            if (!v.isEnabled() || tabOpen || operation != null || SystemClock.elapsedRealtime() < blockSearchUntil ||
                    (visibleDialog != null && visibleDialog.isShowing())) return;
            if (image == null && choice != Choice.TINEYE) pick();
            else review(choice);
        });
        FrameLayout root = new FrameLayout(this);
        root.addView(screen);
        if (settings.enabled("camera")) {
            camera = new LocalCamera(this, codes, this::captured);
            camera.setVisibility(View.GONE);
            root.addView(camera);
            camera.provider.setOnClickListener(v -> choose(false));
            camera.gallery.setOnClickListener(v -> pick());
            camera.settings.setOnClickListener(v -> settings());
            camera.close.setOnClickListener(v -> {
                if (image == null) finish();
                else { hideCamera(); scanPhoto(); }
            });
            camera.shutter.setOnClickListener(v -> {
                if (!v.isEnabled()) return;
                if (camera.ready()) camera.capture();
                else { permissionAsked = false; resumeCamera(); }
            });
            camera.chip.setOnClickListener(v -> showCode(camera.chip));
        }
        setContentView(root);
        refresh();
        Intent incoming = getIntent();
        setIntent(new Intent());
        ReviewState previous = (ReviewState) getLastNonConfigurationInstance();
        if (previous != null) {
            if (options.contains(previous.choice)) choice = previous.choice;
            display(previous.photo);
            previous.photo = null; // Do not keep a second reference after Clear.
            tabOpen = true;
            preview.restoreSelection(previous.crop);
        } else if (state == null && Intent.ACTION_SEND.equals(incoming.getAction())) receive(incoming);
        else openCamera();
    }

    // If the display rotates behind the tab, keep the review only in this process.
    // Never parcel image bytes, result links or a pending upload into saved state.
    private static final class ReviewState {
        Bitmap photo;
        final Rect crop;
        final Choice choice;
        ReviewState(Bitmap photo, Rect crop, Choice choice) {
            this.photo = photo;
            this.crop = crop;
            this.choice = choice;
        }
    }

    @Override public Object onRetainNonConfigurationInstance() {
        return image != null && !cameraVisible() ? new ReviewState(image, preview.selection(), choice) : null;
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        resumeCamera();
        if (tabOpen) {
            tabOpen = false;
            refresh();
        }
    }

    @Override protected void onNewIntent(Intent incoming) {
        super.onNewIntent(incoming);
        setIntent(new Intent());
        boolean shared = Intent.ACTION_SEND.equals(incoming.getAction());
        if (!shared && !(camera != null && Intent.ACTION_MAIN.equals(incoming.getAction()))) return;
        tabOpen = false;
        // A gallery may request SINGLE_TOP. Discard the old selection and its pending dialogs.
        if (visibleDialog != null) visibleDialog.dismiss();
        hideCamera();
        clear();
        if (shared) receive(incoming);
        else openCamera();
    }

    private void receive(Intent incoming) {
        try {
            Uri uri = incoming.getParcelableExtra(Intent.EXTRA_STREAM);
            if (uri == null && incoming.getClipData() != null && incoming.getClipData().getItemCount() == 1)
                uri = incoming.getClipData().getItemAt(0).getUri();
            load(uri);
        } catch (RuntimeException malformed) { status.setText("Cannot read this share."); }
    }

    private Choice preference() {
        if (prefs.contains("default")) return Choice.restore(options, prefs.getString("default", ""));
        // A visible initial selection never authorizes transmission.
        if (engines.contains(Choice.GOOGLE)) return Choice.GOOGLE;
        for (Choice c : engines) if (c == Choice.YANDEX || c == Choice.BING) return c;
        return Choice.ASK;
    }
    private void restore() {
        choice = preference();
        edge = prefs.getInt("edge", 1600);
        quality = prefs.getInt("quality", 85);
    }
    // A manifest flag from the optional patch is the only opt-out. Never trust an intent extra.
    void protect(Window window) {
        if (!screenshots) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    private AlertDialog show(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        visibleDialog = dialog;
        dialog.setOnDismissListener(d -> { if (visibleDialog == d) visibleDialog = null; });
        protect(dialog.getWindow());
        dialog.show();
        dialogs.style(dialog);
        return dialog;
    }

    private void refresh() {
        if (choice == Choice.ASK) {
            if (engines.isEmpty() && options.contains(Choice.SCAN)) choice = Choice.SCAN;
            // A single direct engine needs no extra picker step.
            if (engines.size() == 1 && engines.get(0) != Choice.TINEYE)
                choice = engines.get(0);
        }
        screen.render(image != null, choice, engines.size(), options.size() > 1);
        if (camera != null) camera.engine(choice, engines.size());
    }
    private void choose(boolean save) {
        List<Choice> entries = new ArrayList<>(save ? options : engines);
        entries.remove(Choice.SCAN);
        if (entries.isEmpty()) return;
        String[] labels = new String[entries.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = entries.get(i).label;
        int index = entries.indexOf(save ? preference() : choice);
        show(dialogs.list(save ? "Default destination" : "Search engine", labels, index,
                null, null, false, (d, i) -> {
                    choice = entries.get(i);
                    if (save) prefs.edit().putString("default", choice.name()).apply();
                    d.dismiss();
                    refresh();
                }));
    }
    private void settings() {
        Appearance a = appearance();
        boolean crop = image != null && !cameraVisible();
        // Keep the actions tied to their rows when glass or crop presets are absent.
        List<String> labels = new ArrayList<>();
        List<ReviewIcon.Symbol> icons = new ArrayList<>();
        List<String> values = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        class Rows {
            void add(String label, ReviewIcon.Symbol icon, String value, Runnable action) {
                labels.add(label);
                icons.add(icon);
                values.add(value);
                actions.add(action);
            }
        }
        Rows rows = new Rows();
        rows.add("Theme", ReviewIcon.Symbol.THEME, Appearance.THEMES[a.mode], () -> appearancePicker(a, true));
        rows.add("Accent colour", ReviewIcon.Symbol.ACCENT, a.accents()[a.accent], () -> appearancePicker(a, false));
        int glassRow = glassInstalled ? labels.size() : -1;
        if (glassInstalled) {
            rows.add("Liquid glass", ReviewIcon.Symbol.BLACK, a.glass ? "On" : "Off", () -> {
                prefs.edit().putBoolean(Appearance.GLASS_PREF, !a.glass).apply();
                updateAppearance();
            });
        }
        rows.add("Default destination", ReviewIcon.Symbol.GLOBE, preference().label, () -> choose(true));
        rows.add("Longest edge", ReviewIcon.Symbol.SIZE, edge + " px",
                () -> numbers("Maximum pixels", "edge", new String[]{"800","1200","1600","2048"}));
        rows.add("JPEG quality", ReviewIcon.Symbol.QUALITY, quality + "%",
                () -> numbers("JPEG quality", "quality", new String[]{"65","75","85","90","95"}));
        if (crop) {
            rows.add("Use full image", ReviewIcon.Symbol.FULL, null, preview::reset);
            rows.add("Center square", ReviewIcon.Symbol.SQUARE, null, preview::square);
        }
        rows.add("Reset preferences", ReviewIcon.Symbol.RESET, null, () -> {
            prefs.edit().clear().apply();
            restore();
            restyle();
        });
        show(dialogs.list("Settings", labels.toArray(new String[0]), -1,
                icons.toArray(new ReviewIcon.Symbol[0]), values.toArray(new String[0]), false,
                glassRow, (d, item) -> actions.get(item).run()));
    }
    private void appearancePicker(Appearance a, boolean theme) {
        String[] names = theme ? Appearance.THEMES : a.accents();
        ReviewIcon.Symbol[] symbols = {ReviewIcon.Symbol.SYSTEM, ReviewIcon.Symbol.LIGHT,
                ReviewIcon.Symbol.DARK, ReviewIcon.Symbol.BLACK};
        show(dialogs.list(theme ? "Theme" : "Accent colour", names, theme ? a.mode : a.accent,
                theme ? symbols : null, null, !theme, (d, i) -> {
            prefs.edit().putString(theme ? "theme" : "accent", names[i]).apply();
            updateAppearance();
        }));
    }
    private void updateAppearance() {
        CharSequence prior = status.getText();
        restyle();
        status.setText(prior);
    }
    private void restyle() {
        Appearance a = appearance();
        dialogs = new UiDialogs(this, a);
        screen.style(a);
        if (camera != null) camera.style(a);
        refresh();
    }
    private void numbers(String title, String key, String[] values) {
        int checked = Arrays.asList(values).indexOf(String.valueOf(key.equals("edge") ? edge : quality));
        show(dialogs.list(title, values, checked, null, null, false, (d, i) -> {
            prefs.edit().putInt(key, Integer.parseInt(values[i])).apply();
            edge = prefs.getInt("edge", 1600);
            quality = prefs.getInt("quality", 85);
            refresh();
        }));
    }

    private void pick() {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*").putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                .putExtra(Intent.EXTRA_MIME_TYPES, Pixels.LOCAL_TYPES);
        try { startActivityForResult(picker, PICK); }
        catch (RuntimeException error) {
            (cameraVisible() ? camera.hint : status).setText("No local picker available.");
        }
    }
    @Override protected void onActivityResult(int code, int result, Intent intent) {
        super.onActivityResult(code, result, intent);
        if (code == PICK && result == RESULT_OK && intent != null) {
            hideCamera();
            load(intent.getData());
        }
    }
    private boolean cameraVisible() { return camera != null && camera.getVisibility() == View.VISIBLE; }

    private void openCamera() {
        if (camera == null) return;
        if (codes != null) codes.stop();
        screen.chip.result(null);
        screen.setVisibility(View.GONE);
        camera.setVisibility(View.VISIBLE);
        camera.requestApplyInsets();
        camera.engine(choice, engines.size());
        resumeCamera();
    }
    private void resumeCamera() {
        if (!resumed || !cameraVisible()) return;
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            camera.activate();
        else if (!permissionAsked) {
            permissionAsked = true;
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA);
        } else camera.unavailable("Allow camera access or choose an image.");
    }
    private void hideCamera() {
        if (camera == null) return;
        camera.close();
        camera.setVisibility(View.GONE);
        screen.setVisibility(View.VISIBLE);
        screen.requestApplyInsets();
    }
    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(request, permissions, grants);
        if (request != CAMERA || !cameraVisible()) return;
        if (grants.length == 1 && grants[0] == PackageManager.PERMISSION_GRANTED) {
            if (resumed) camera.activate();
        } else camera.unavailable("Camera permission denied. Choose an image or retry.");
    }

    private void captured(CameraFrame frame, byte[] bytes) {
        hideCamera();
        if (bytes == null) { status.setText("No camera frame. Try again."); return; }
        Choice selected = choice;
        clear();
        choice = selected;
        blockSearchUntil = SystemClock.elapsedRealtime() + 550;
        run("Preparing preview…", call -> {
            try {
                Bitmap photo = frame.capture(bytes);
                return () -> display(photo);
            } finally { Arrays.fill(bytes, (byte) 0); }
        });
    }
    private void load(Uri uri) {
        Choice chosen = choice;
        clear();
        choice = chosen;
        refresh();
        if (uri == null || !"content".equals(uri.getScheme()) ||
                uri.getAuthority() == null || uri.getAuthority().equals(StockBridge.authority(this))) {
            status.setText("No readable image. Choose a local photo.");
            return;
        }
        run("Reading on device…", call -> {
            byte[] bytes;
            try (InputStream stream = getContentResolver().openInputStream(uri)) {
                if (stream == null) throw new IOException();
                bytes = Upload.readBounded(stream, Pixels.MAX_BYTES);
            }
            try {
                Bitmap decoded = Pixels.decode(bytes);
                return () -> display(decoded);
            } finally { Arrays.fill(bytes, (byte) 0); }
        });
    }
    private void display(Bitmap value) {
        image = value;
        preview.show(value);
        refresh();
        scanPhoto();
    }
    private void scanPhoto() {
        screen.chip.result(null);
        if (codes == null) return;
        codes.stop();
        Bitmap current = image;
        if (current != null) codes.still(current, text -> {
            if (current == image && !cameraVisible()) screen.chip.result(text);
        });
    }
    private void showCode(CodeChip chip) {
        String text = chip.getText().toString();
        if (text.isEmpty() || operation != null) return;
        AlertDialog.Builder details = dialogs.dialog("Decoded on device")
                .setMessage(text).setNegativeButton("Close", null);
        if (!offline && webLink(text)) {
            details.setPositiveButton("Open link", (d, i) -> openTab(ResultTab.browser(getPackageManager()), text));
        }
        AlertDialog dialog = show(details);
        Button open = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (open != null) open.setFilterTouchesWhenObscured(true);
    }
    static boolean webLink(String text) {
        try {
            URI u = new URI(text);
            return ("https".equalsIgnoreCase(u.getScheme()) || "http".equalsIgnoreCase(u.getScheme()))
                    && u.getHost() != null && u.getRawUserInfo() == null;
        } catch (Exception invalid) { return false; }
    }
    private void rotate() {
        if (image == null) return;
        Bitmap source = image;
        run("Rotating…", call -> {
            Matrix transform = new Matrix();
            transform.setRotate(90);
            Bitmap next = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), transform, false);
            return () -> display(next);
        });
    }
    private void clear() {
        stop("");
        StockBridge.clear();
        restore();
        display(null);
    }

    private void review(Choice selected) {
        if (!options.contains(selected) || operation != null || tabOpen) return;
        if (selected == Choice.ASK) { choose(false); return; }
        if (selected == Choice.TINEYE) {
            confirm("Open TinEye?", "No image will be sent. The website can see your IP address. Any manual upload is outside these protections.",
                    "Open site", () -> openTab(ResultTab.browser(getPackageManager()), "https://tineye.com/"));
            return;
        }
        if (image == null || selected == Choice.SCAN || cameraVisible()) return;
        Bitmap src = image;
        Rect rect = preview.selection();
        boolean google = selected == Choice.GOOGLE;
        String browser = google ? null : ResultTab.browser(getPackageManager());
        if (!google && browser == null) {
            retry("Set a default browser. Nothing sent.", () -> review(selected));
            return;
        }
        // The named Search button is the only upload action. Freeze the crop before encoding.
        run(google ? "Preparing for " + selected.label + "…" : "Tap × to cancel the search.",
                google ? null : selected, job -> {
            Bitmap region = Pixels.crop(src, rect, edge);
            byte[] jpeg;
            try { jpeg = Pixels.jpeg(region, quality); }
            finally { region.recycle(); }
            if (google) return () -> nativeLens(jpeg);
            try {
                String link = job.send(selected, jpeg);
                return () -> openTab(browser, link);
            } finally { Arrays.fill(jpeg, (byte) 0); }
        });
    }
    private void nativeLens(byte[] jpeg) {
        try {
            StockBridge.share(this, jpeg);
            tabOpen = true;
            screen.action.setEnabled(false);
        } catch (RuntimeException error) {
            status.setText("No compatible Google app image receiver. Nothing sent.");
        }
    }
    private void confirm(String title, String message, String positive, Runnable approved) {
        AlertDialog dialog = show(dialogs.dialog(title).setMessage(message)
                .setNegativeButton("Cancel", null).setPositiveButton(positive, (d, i) -> approved.run()));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setFilterTouchesWhenObscured(true);
    }

    private void openTab(String browser, String link) {
        if (tabOpen || isFinishing() || isDestroyed()) return;
        tabOpen = true;
        screen.action.setEnabled(false);
        try {
            ResultTab.open(this, browser, link, screen.surfaceColor());
        } catch (RuntimeException failure) {
            tabOpen = false;
            refresh();
            // Retry just this validated result link. Do not repeat a successful upload.
            retry("Couldn’t open the tab.", () -> openTab(ResultTab.browser(getPackageManager()), link));
        }
    }

    private void retry(String error, Runnable again) {
        if (isFinishing() || isDestroyed()) return;
        AlertDialog dialog = show(dialogs.dialog(null).setMessage(error)
                .setNegativeButton("Cancel", null).setPositiveButton("Retry", (d, i) -> again.run()));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setFilterTouchesWhenObscured(true);
    }

    private void failure(Choice search, String error, String other) {
        if (search == null) status.setText(other);
        else retry(error + " Retry resends the crop.", () -> review(search));
    }

    interface Job { Runnable work(Upload call) throws Exception; }
    private void run(String message, Job job) { run(message, null, job); }
    private void run(String message, Choice search, Job job) {
        Upload current = new Upload(transport);
        operation = current;
        screen.busy(true);
        if (search != null) screen.searching(search);
        status.setText(message);
        Runnable timeout = () -> {
            if (current != operation) return;
            stop("");
            failure(search, "Search timed out.", "Timed out. No automatic retry.");
        };
        main.postDelayed(timeout, 35000);
        task = worker.submit(() -> {
            Runnable done;
            try { done = job.work(current); }
            catch (Upload.Denied e) { done = () -> failure(search, "Access denied or rate limited.", "Access denied or rate limited. No sign-in attempted."); }
            catch (SocketTimeoutException e) { done = () -> failure(search, "Search timed out.", "Timed out. No automatic retry."); }
            catch (Exception | OutOfMemoryError error) {
                done = () -> failure(search, "Search failed.", "Operation failed. Check the image, network permission or service. No fallback.");
            }
            Runnable deliver = done;
            main.post(() -> {
                main.removeCallbacks(timeout);
                if (operation != current || isFinishing() || isDestroyed()) return;
                operation = null;
                screen.busy(false);
                refresh();
                deliver.run();
            });
        });
    }
    private void stop(String reason) {
        Upload active = operation;
        if (active == null) return;
        operation = null;
        task.cancel(true);
        active.cancel();
        screen.busy(false);
        refresh();
        status.setText(reason);
    }
    @Override protected void onPause() {
        resumed = false;
        if (camera != null) camera.close();
        super.onPause();
    }
    @Override protected void onStop() {
        stop("Cancelled when the review screen closed.");
        super.onStop();
    }
    @Override protected void onDestroy() {
        if (visibleDialog != null) visibleDialog.dismiss();
        stop("");
        if (codes != null) codes.close();
        worker.shutdownNow();
        main.removeCallbacksAndMessages(null);
        image = null;
        if (preview != null) preview.show(null);
        super.onDestroy();
    }

}
