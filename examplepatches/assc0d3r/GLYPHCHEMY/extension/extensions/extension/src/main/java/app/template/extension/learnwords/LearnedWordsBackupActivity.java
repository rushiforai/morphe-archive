package app.template.extension.learnwords;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * "Learned words" settings screen: export the words Gboard learned to a JSON file, or import such
 * a file (merged with the words already there). The file is picked with the system file picker, so
 * no storage permission is needed and a backup can be restored after reinstalling.
 */
public final class LearnedWordsBackupActivity extends Activity {
    private static final int REQUEST_EXPORT = 7101;
    private static final int REQUEST_IMPORT = 7102;
    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private boolean night;
    private TextView countView;
    private TextView statusView;
    private Button exportButton;
    private Button importButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(night
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        setTitle("Learned words");
        configureWindow();
        setContentView(buildContent());
        refreshCount();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }

    // ---- UI ----

    private void configureWindow() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setStatusBarColor(background());
        window.setNavigationBarColor(background());
        View decor = window.getDecorView();
        if (!night && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private int background() {
        return night ? 0xFF1B1B1F : 0xFFFFFFFF;
    }

    private int textPrimary() {
        return night ? 0xFFEAEAEA : 0xFF1B1B1F;
    }

    private int textSecondary() {
        return night ? 0xFFB5B5BC : 0xFF5F6368;
    }

    private View buildContent() {
        final int pad = dp(20);
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        root.addView(text("Learned words", 24, true, textPrimary()), wrap(0, 0, 0, dp(8)));
        root.addView(text("Back up the words Gboard learned from your typing, or restore them "
                + "from a backup file. Importing merges the file with the words already "
                + "learned, so nothing is lost.", 15, false, textSecondary()),
                wrap(0, 0, 0, dp(20)));

        countView = text("", 16, true, textPrimary());
        root.addView(countView, wrap(0, 0, 0, dp(20)));

        exportButton = button("Export backup", v -> startExport());
        root.addView(exportButton, wrap(0, 0, 0, dp(12)));

        importButton = button("Import backup", v -> startImport());
        root.addView(importButton, wrap(0, 0, 0, dp(12)));

        Button viewButton = button("View learned words",
                v -> startActivity(new Intent(this, LearnedWordsListActivity.class)));
        root.addView(viewButton, wrap(0, 0, 0, dp(20)));

        statusView = text("", 15, false, textSecondary());
        root.addView(statusView, wrap(0, 0, 0, 0));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background());
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            applyInsets(root, pad, insets);
            return insets;
        });
        return scroll;
    }

    @SuppressWarnings("deprecation")
    private static void applyInsets(View root, int pad, WindowInsets insets) {
        int left;
        int top;
        int right;
        int bottom;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            left = bars.left;
            top = bars.top;
            right = bars.right;
            bottom = bars.bottom;
        } else {
            left = insets.getSystemWindowInsetLeft();
            top = insets.getSystemWindowInsetTop();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }
        root.setPadding(pad + left, pad + top, pad + right, pad + bottom);
    }

    private TextView text(String value, int sp, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return view;
    }

    private Button button(String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        return button;
    }

    private static LinearLayout.LayoutParams wrap(int l, int t, int r, int b) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(l, t, r, b);
        return params;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private void setBusy(boolean busy) {
        exportButton.setEnabled(!busy);
        importButton.setEnabled(!busy);
    }

    private void showResult(final String message) {
        main.post(() -> {
            if (isDestroyed()) {
                return;
            }
            statusView.setText(message);
            setBusy(false);
            refreshCount();
        });
    }

    private void refreshCount() {
        io.execute(() -> {
            String label;
            try {
                label = LearnWordsRuntime.prepareForBackup(this)
                        ? LearnWordsRuntime.learnedWordCount() + " learned words"
                        : "Learned words are not loaded yet";
            } catch (Throwable t) {
                label = "Learned words are not available";
            }
            final String shown = label;
            main.post(() -> {
                if (!isDestroyed()) {
                    countView.setText(shown);
                }
            });
        });
    }

    // ---- Export / import ----

    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "gboard-learned-words-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".json");
        launch(intent, REQUEST_EXPORT);
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[] {"application/json", "text/plain", "application/octet-stream"});
        launch(intent, REQUEST_IMPORT);
    }

    private void launch(Intent intent, int requestCode) {
        try {
            startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            statusView.setText("No file picker is available on this device.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        if (requestCode == REQUEST_EXPORT) {
            runExport(uri);
        } else if (requestCode == REQUEST_IMPORT) {
            runImport(uri);
        }
    }

    private void runExport(final Uri uri) {
        setBusy(true);
        statusView.setText("Exporting...");
        io.execute(() -> {
            String message;
            try {
                if (!LearnWordsRuntime.prepareForBackup(this)) {
                    message = "Learned words are not ready yet. Try again in a moment.";
                } else {
                    byte[] bytes = LearnWordsRuntime.exportLearnedWords()
                            .getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                        if (out == null) {
                            throw new IOException("Could not open the file");
                        }
                        out.write(bytes);
                    }
                    message = "Exported " + LearnWordsRuntime.learnedWordCount() + " words.";
                }
            } catch (Throwable t) {
                message = "Export failed: " + describe(t);
            }
            showResult(message);
        });
    }

    private void runImport(final Uri uri) {
        setBusy(true);
        statusView.setText("Importing...");
        io.execute(() -> {
            String message;
            try {
                if (!LearnWordsRuntime.prepareForBackup(this)) {
                    message = "Learned words are not ready yet. Try again in a moment.";
                } else {
                    String json = readText(uri);
                    int changed = LearnWordsRuntime.importLearnedWords(json);
                    message = changed < 0
                            ? "Import failed: storage is not ready."
                            : "Imported. " + changed + " words added or updated.";
                }
            } catch (JSONException e) {
                message = "That file is not a Gboard learned-words backup.";
            } catch (Throwable t) {
                message = "Import failed: " + describe(t);
            }
            showResult(message);
        });
    }

    private String readText(Uri uri) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Could not open the file");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_FILE_BYTES) {
                    throw new IOException("The file is too large");
                }
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return message == null || message.isEmpty() ? t.getClass().getSimpleName() : message;
    }
}
