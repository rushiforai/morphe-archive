package oto.audiotools;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toolbar;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class ToolPage extends Activity {
    private static final String TOOLS = "oto.audio.tools";
    private static Resources.Theme launchTheme;
    private static int launchAppearance;

    final ExecutorService worker = Executors.newSingleThreadExecutor();
    LinearLayout page;
    private FrameLayout body;
    private ScrollView scroll;
    private TextView heading;
    private View panel;

    public static void addReplayGain(LinearLayout parent) {
        add(parent, ReplayGainPage.class, "Tag ReplayGain", "Leggi e aggiungi i tag dei brani locali");
    }

    public static void addAbx(LinearLayout parent) {
        add(parent, AbxPage.class, "Test ABX e compressione", "Confronta l’originale con una copia AAC");
    }

    private static void add(LinearLayout parent, Class<?> activity, String title, String detail) {
        LinearLayout group = parent.findViewWithTag(TOOLS);
        if (group == null) {
            group = section(parent, "Strumenti audio");
            group.setTag(TOOLS);
        }
        row(group, title, detail, view -> {
            Context context = view.getContext();
            launchTheme = context.getResources().newTheme();
            launchTheme.setTo(context.getTheme());
            launchAppearance = view.getWindowSystemUiVisibility()
                    & (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            try {
                context.startActivity(new Intent(context, activity));
            } catch (RuntimeException error) {
                launchTheme = null;
                launchAppearance = 0;
                toast(context, "Impossibile aprire " + title);
            }
        });
    }

    abstract String title();
    abstract void render();

    @Override protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean night = (getResources().getConfiguration().uiMode & 0x30) == 0x20;
        if (launchTheme != null) {
            getTheme().setTo(launchTheme);
            launchTheme = null;
        } else {
            setTheme(0x7f150013);
        }
        super.onCreate(state);
        int background = color(this, android.R.attr.colorBackground, night ? 0xff171c22 : 0xfffaf8ff);
        getWindow().getDecorView().setSystemUiVisibility(launchAppearance);
        launchAppearance = 0;
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        View header = getLayoutInflater().inflate(0x7f0d00aa, root, false);
        heading = header.findViewById(0x7f0a0227);
        heading.setText(title());
        heading.setAccessibilityHeading(true);
        TextView subtitle = header.findViewById(0x7f0a0226);
        Drawable up;
        try (TypedArray attributes = obtainStyledAttributes(new int[]{android.R.attr.homeAsUpIndicator})) {
            up = attributes.getDrawable(0);
        }
        if (up != null) {
            Toolbar toolbar = new Toolbar(this);
            toolbar.setNavigationIcon(up.mutate());
            toolbar.getNavigationIcon().setTint(heading.getCurrentTextColor());
            toolbar.setNavigationContentDescription("Indietro");
            toolbar.setNavigationOnClickListener(view -> onBackPressed());
            root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(this, 48)));
        } else {
            subtitle.setText("‹  Indietro");
            subtitle.setVisibility(View.VISIBLE);
            subtitle.setFocusable(true);
            subtitle.setMinHeight(dp(this, 48));
            subtitle.setOnClickListener(view -> onBackPressed());
        }
        root.addView(header);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(0, 0, 0, dp(this, 24));
        scroll.addView(page);
        body = new FrameLayout(this);
        body.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            // Android 15 enforces edge-to-edge for apps targeting API 35 and later.
            if (android.os.Build.VERSION.SDK_INT >= 35 && getApplicationInfo().targetSdkVersion >= 35) {
                android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                int keyboard = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
                view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard));
            }
            return insets;
        });
        setContentView(root);
        render();
    }

    final void showPanel(String title, View content) {
        panel = content;
        heading.setText(title);
        scroll.setVisibility(View.GONE);
        body.addView(content, new FrameLayout.LayoutParams(-1, -1));
    }

    final void closePanel() {
        if (panel == null) return;
        android.view.inputmethod.InputMethodManager keyboard =
                getSystemService(android.view.inputmethod.InputMethodManager.class);
        keyboard.hideSoftInputFromWindow(panel.getWindowToken(), 0);
        body.removeView(panel);
        panel = null;
        heading.setText(title());
        scroll.setVisibility(View.VISIBLE);
    }

    @Override public void onBackPressed() {
        if (panel != null) closePanel();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        stopWorker();
        super.onDestroy();
    }

    void stopWorker() {
        worker.shutdownNow();
    }

    final void pickAudio(int request, boolean multiple, boolean write) {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("audio/*")
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiple)
                .putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (write) pick.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        openPicker(pick, request);
    }

    final void createFile(int request, String mime, String name) {
        openPicker(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(mime)
                .putExtra(Intent.EXTRA_TITLE, name), request);
    }

    final void openPicker(Intent intent, int request) {
        try {
            startActivityForResult(intent, request);
        } catch (RuntimeException error) {
            toast(this, "Selettore di file non disponibile");
        }
    }

    final void ui(Runnable action) {
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing()) action.run();
        });
    }

    static List<Uri> selected(Intent result) {
        LinkedHashSet<Uri> files = new LinkedHashSet<>();
        if (result.getData() != null) files.add(result.getData());
        if (result.getClipData() != null) {
            for (int i = 0; i < result.getClipData().getItemCount(); i++) {
                Uri uri = result.getClipData().getItemAt(i).getUri();
                if (uri != null) files.add(uri);
            }
        }
        return new ArrayList<>(files);
    }

    static LinearLayout section(LinearLayout page, String title) {
        Context context = page.getContext();
        TextView heading = (TextView) LayoutInflater.from(context).inflate(0x7f0d00ab, page, false);
        heading.setText(title);
        heading.setAccessibilityHeading(true);
        page.addView(heading);
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setSaveFromParentEnabled(false);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(context, 24));
        surface.setColor(color(context, 0x7f04017a, Color.TRANSPARENT));
        group.setBackground(surface);
        group.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(0x7f070047);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(group, params);
        return group;
    }

    static View row(LinearLayout group, String title, String detail, View.OnClickListener click) {
        View row = LayoutInflater.from(group.getContext()).inflate(0x7f0d00b3, group, false);
        bindRow(row, title, detail);
        row.setOnClickListener(click);
        row.setClickable(click != null);
        row.setFocusable(click != null);
        group.addView(row);
        return row;
    }

    static void bindRow(View row, String title, String detail) {
        TextView label = row.findViewById(0x7f0a03c5);
        label.setText(title);
        TextView summary = row.findViewById(0x7f0a03c2);
        summary.setText(detail);
        summary.setVisibility(detail == null ? View.GONE : View.VISIBLE);
        row.findViewById(0x7f0a03c7).setVisibility(View.GONE);
        row.findViewById(0x7f0a03c8).setVisibility(View.GONE);
    }

    static int color(Context context, int attribute, int fallback) {
        try (TypedArray attributes = context.obtainStyledAttributes(new int[]{attribute})) {
            return attributes.getColor(0, fallback);
        }
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
