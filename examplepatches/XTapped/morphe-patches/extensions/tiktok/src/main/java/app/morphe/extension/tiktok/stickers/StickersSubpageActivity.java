package app.morphe.extension.tiktok.stickers;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Native-styled Stickers subpage opened from the Settings row. */
public class StickersSubpageActivity extends Activity {
    private static final String TAG = "MorpheStickers";
    private static final String BUTTON_LABEL = "Transfer all stickers to WhatsApp";

    private LinearLayout root;
    private TextView transferButton;
    private LinearLayout packListContainer;
    private AlertDialog progressDialog;
    private TextView progressMessageView;
    private AlertDialog errorDialog;
    private boolean preparing;
    private boolean addConfirmationOutstanding;
    private boolean accountInitialized;
    private String activeUid;
    private List<StickerStore.PackSummary> currentPacks = new ArrayList<>();
    private final List<View> packRows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StickersTheme.apply(this);
        buildUi();
    }

    private void buildUi() {
        int background = StickersTheme.pageBackground(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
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
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        try {
            View nav = NativeTux.createNavigationBar(this, "Stickers");
            root.addView(nav, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to create native nav bar; using fallback header", throwable);
            root.addView(createFallbackHeader());
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPaddingRelative(
                NativeTux.dp(this, 16), NativeTux.dp(this, 16),
                NativeTux.dp(this, 16), NativeTux.dp(this, 24));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        transferButton = NativeTux.createPrimaryButton(this, BUTTON_LABEL);
        transferButton.setOnClickListener(view -> startPreparation());
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = NativeTux.dp(this, 4);
        content.addView(transferButton, buttonParams);

        packListContainer = new LinearLayout(this);
        packListContainer.setOrientation(LinearLayout.VERTICAL);
        packListContainer.setVisibility(View.GONE);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listParams.topMargin = NativeTux.dp(this, 16);
        content.addView(packListContainer, listParams);

        setContentView(root);
        root.requestApplyInsets();
        StickersTheme.applySystemBars(this);
        root.post(() -> StickersTheme.applySystemBars(this));
    }

    private View createFallbackHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(
                NativeTux.dp(this, 8), NativeTux.dp(this, 12),
                NativeTux.dp(this, 16), NativeTux.dp(this, 12));
        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(30);
        back.setTextColor(StickersTheme.textColor(this));
        back.setGravity(Gravity.CENTER);
        back.setPaddingRelative(NativeTux.dp(this, 12), 0, NativeTux.dp(this, 12), 0);
        back.setOnClickListener(view -> onBackPressed());
        header.addView(back);
        TextView title = new TextView(this);
        title.setText("Stickers");
        title.setTextSize(18);
        title.setTextColor(StickersTheme.textColor(this));
        header.addView(title);
        return header;
    }

    @Override
    protected void onResume() {
        super.onResume();
        StickersTheme.applySystemBars(this);
        refreshPacksForCurrentAccount();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        refreshPacksForCurrentAccount();
    }

    private void refreshPacksForCurrentAccount() {
        String uid = StickerAccount.currentUid();
        boolean changed = !accountInitialized || (uid == null ? activeUid != null : !uid.equals(activeUid));
        if (changed) {
            accountInitialized = true;
            activeUid = uid;
            if (preparing) {
                StickerTransferCoordinator.cancel(this);
                onPreparationFinished();
            }
            addConfirmationOutstanding = false;
            updateControls();
        }
        if (uid == null) {
            setPackSummaries(new ArrayList<>());
            return;
        }
        if (!preparing) {
            StickerTransferCoordinator.showCurrentPacks(this);
        }
    }

    void setPackSummaries(final List<StickerStore.PackSummary> summaries) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(() -> setPackSummaries(summaries));
            return;
        }
        if (isFinishing() || isDestroyed() || packListContainer == null) return;
        currentPacks = summaries == null
                ? new ArrayList<>()
                : new ArrayList<>(summaries);
        packListContainer.removeAllViews();
        packRows.clear();
        if (currentPacks.isEmpty()) {
            packListContainer.setVisibility(View.GONE);
            updateControls();
            return;
        }
        LinearLayout card = NativeTux.createRoundedCard(this);
        for (int i = 0; i < currentPacks.size(); i++) {
            final StickerStore.PackSummary pack = currentPacks.get(i);
            String subtitle = pack.stickerCount + (pack.stickerCount == 1 ? " sticker" : " stickers");
            View row = NativeTux.createPackRow(this, pack.name, subtitle,
                    i == currentPacks.size() - 1, () -> launchWhatsAppForPack(pack));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            card.addView(row, rowParams);
            packRows.add(row);
        }
        packListContainer.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        packListContainer.setVisibility(View.VISIBLE);
        updateControls();
    }

    private void updateControls() {
        boolean busy = preparing || addConfirmationOutstanding;
        if (transferButton != null) {
            transferButton.setEnabled(!busy);
            transferButton.setAlpha(busy ? 0.6f : 1f);
        }
        for (View row : packRows) {
            row.setEnabled(!busy);
            row.setAlpha(busy ? 0.5f : 1f);
        }
    }

    private void startPreparation() {
        if (preparing || addConfirmationOutstanding) return;
        preparing = true;
        updateControls();
        showProgress("Preparing sticker packs\u2026");
        StickerTransferCoordinator.prepare(this);
    }

    void onPreparationProgress(String message) {
        if (isFinishing() || isDestroyed()) return;
        if (progressMessageView != null && message != null) {
            progressMessageView.setText(message);
        }
    }

    void onPreparationFinished() {
        preparing = false;
        dismissProgress();
        updateControls();
    }

    void onPreparationSuccess(List<StickerStore.PackSummary> summaries) {
        preparing = false;
        dismissProgress();
        updateControls();
        setPackSummaries(summaries);
    }

    void onPreparationError(String message) {
        preparing = false;
        dismissProgress();
        updateControls();
        showError(message == null || message.trim().isEmpty()
                ? "Could not prepare sticker packs." : message);
    }

    private void launchWhatsAppForPack(StickerStore.PackSummary pack) {
        if (pack == null || preparing || addConfirmationOutstanding) return;
        if (isFinishing() || isDestroyed()) return;
        if (StickerAccount.currentUid() == null) {
            refreshPacksForCurrentAccount();
            showError("Log in to TikTok to transfer stickers.");
            return;
        }
        if (!WhatsAppLauncher.isInstalled(this)) {
            showError("WhatsApp isn't installed.");
            return;
        }
        Intent intent = WhatsAppLauncher.addPackIntent(this, pack);
        addConfirmationOutstanding = true;
        updateControls();
        try {
            startActivityForResult(intent, WhatsAppLauncher.REQUEST_CODE);
        } catch (ActivityNotFoundException missing) {
            addConfirmationOutstanding = false;
            updateControls();
            showError("WhatsApp isn't installed.");
        } catch (Throwable error) {
            addConfirmationOutstanding = false;
            updateControls();
            Log.w(TAG, "Could not open WhatsApp: " + error.getClass().getSimpleName());
            showError("Could not open WhatsApp.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != WhatsAppLauncher.REQUEST_CODE) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        addConfirmationOutstanding = false;
        updateControls();
        if (data == null) return;
        try {
            String validationError = readStringExtra(data, StickerContract.EXTRA_VALIDATION_ERROR);
            if (validationError != null && !validationError.trim().isEmpty()) {
                String sanitized = ReflectUtil.sanitizeDiagnostic(validationError.trim());
                Log.w(TAG, "WhatsApp rejected sticker pack: " + sanitized);
                showError(sanitized.isEmpty()
                        ? "WhatsApp couldn't add this sticker pack."
                        : "WhatsApp couldn't add this sticker pack: " + sanitized);
                return;
            }
            if (readBooleanExtra(data, StickerContract.EXTRA_ADD_SUCCESSFUL)) {
                Toast.makeText(this, "Sticker pack added to WhatsApp.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (readBooleanExtra(data, StickerContract.EXTRA_ALREADY_ADDED)) {
                Toast.makeText(this, "This sticker pack is already in WhatsApp.", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable error) {
            Log.w(TAG, "Unable to read WhatsApp result: " + error.getClass().getSimpleName());
        }
    }

    private static String readStringExtra(Intent data, String key) {
        Bundle extras;
        try {
            extras = data.getExtras();
        } catch (Throwable ignored) {
            return null;
        }
        if (extras == null) return null;
        try {
            Object value = extras.get(key);
            return value == null ? null : String.valueOf(value);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean readBooleanExtra(Intent data, String key) {
        Bundle extras;
        try {
            extras = data.getExtras();
        } catch (Throwable ignored) {
            return false;
        }
        if (extras == null) return false;
        try {
            Object value = extras.get(key);
            if (value instanceof Boolean) return (Boolean) value;
            if (value instanceof Number) return ((Number) value).intValue() != 0;
            if (value instanceof String) return Boolean.parseBoolean((String) value);
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void showError(String message) {
        if (isFinishing() || isDestroyed()) return;
        dismissError();
        String text = message == null || message.trim().isEmpty()
                ? "Could not prepare sticker packs." : message;
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Transfer failed")
                .setMessage(text)
                .setPositiveButton(android.R.string.ok, null);
        errorDialog = builder.create();
        errorDialog.show();
    }

    private void showProgress(String message) {
        dismissProgress();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        int padding = NativeTux.dp(this, 24);
        box.setPadding(padding, padding, padding, padding);
        ProgressBar bar = new ProgressBar(this);
        box.addView(bar);
        TextView text = new TextView(this);
        progressMessageView = text;
        text.setText(message);
        text.setTextSize(15);
        text.setTextColor(StickersTheme.textColor(this));
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.setMarginStart(NativeTux.dp(this, 16));
        box.addView(text, textParams);
        progressDialog = new AlertDialog.Builder(this)
                .setView(box)
                .setCancelable(false)
                .setNegativeButton("Cancel", (dialog, which) ->
                        StickerTransferCoordinator.cancel(this))
                .create();
        progressDialog.show();
    }

    private void dismissProgress() {
        progressMessageView = null;
        if (progressDialog != null) {
            try {
                progressDialog.dismiss();
            } catch (Throwable ignored) {
                // Dialog may already be detached.
            }
            progressDialog = null;
        }
    }

    private void dismissError() {
        if (errorDialog != null) {
            try {
                errorDialog.dismiss();
            } catch (Throwable ignored) {
                // Dialog may already be detached.
            }
            errorDialog = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (preparing) {
            StickerTransferCoordinator.cancel(this);
            preparing = false;
            dismissProgress();
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        StickerTransferCoordinator.cancel(this);
        dismissProgress();
        dismissError();
        packRows.clear();
        super.onDestroy();
    }
}
