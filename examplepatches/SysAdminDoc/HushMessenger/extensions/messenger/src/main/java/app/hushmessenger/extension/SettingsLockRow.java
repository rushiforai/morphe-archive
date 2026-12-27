/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The fingerprint and face prompt follows HushGram's MessagesLock.
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Lock these settings (#356): the App group's row and the sheet that sets, changes or turns off the PIN or password, and
 * the screen settings show in their place while {@link SettingsLock} asks. Turning it off acts at once and offers Undo.
 */
final class SettingsLockRow {
    static final String ROW = "settings_lock", STATE = "settings_lock_state", SHEET_NEW = "settings_lock_new",
        SHEET_AGAIN = "settings_lock_again", SHEET_PROBLEM = "settings_lock_problem", SAVE = "settings_lock_save",
        TURN_OFF = "settings_lock_turn_off", ALLOW_BIOMETRICS = "settings_lock_allow_biometrics";
    static final String GATE = "settings_lock_gate", FIELD = "settings_lock_field", UNLOCK = "settings_lock_unlock",
        MESSAGE = "settings_lock_message", BIOMETRICS = "settings_lock_biometrics", FORGOT = "settings_lock_forgot",
        TITLE = "settings_lock_title";

    /** The framework's BIOMETRIC_ERROR_NEGATIVE_BUTTON, which it keeps hidden: some phones report the Cancel tap with it. */
    static final int NEGATIVE_BUTTON = 13;

    private final SettingsActivity page;
    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout row;
    private SettingsDialog sheet;
    private Runnable tick;
    private boolean missed;

    SettingsLockRow(SettingsActivity page) {
        this.page = page;
    }

    /** The App group's row: its name with On or Off under it, and a chevron to the sheet. */
    void addTo(LinearLayout card) {
        row = CategoryRows.row(page.ui, ROW, SettingsIcons.LOCK, CategoryTiles.color("app_lock"), page.text.get(ROW), true, this::openSheet);
        TextView state = CategoryRows.line(page.ui, row, "");
        state.setTag(STATE);
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        paint();
    }

    /** The row's line says whether the lock is on. */
    void paint() {
        if (row == null) return;
        String state = page.text.get(SettingsLock.on(page) ? "settings_lock_on" : "settings_lock_off");
        TextView line = row.findViewWithTag(STATE);
        if (!state.contentEquals(line.getText())) line.setText(state);
        row.setContentDescription(page.text.get(ROW) + ". " + state);
    }

    /** For tests: the sheet last opened, or null. */
    SettingsDialog sheet() {
        return sheet;
    }

    /**
     * The sheet: the PIN or password twice and a button that saves it, which turns the lock on or changes it. While it's
     * on, Turn off and, on a phone with a fingerprint or face saved, whether they open it too.
     */
    void openSheet() {
        if (sheet != null && sheet.dialog.isShowing()) return;
        if (page.isFinishing() || page.isDestroyed()) return;
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        boolean on = SettingsLock.on(page);
        SettingsDialog dialog = new SettingsDialog(page, ui, text, text.get(ROW), text.get("settings_lock_help"));
        sheet = dialog;
        EditText first = secretField(text.get("settings_lock_new"), SHEET_NEW);
        EditText second = secretField(text.get("settings_lock_again"), SHEET_AGAIN);
        TextView problem = ui.text("", 14, ui.error, false);
        problem.setTag(SHEET_PROBLEM);
        problem.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        problem.setVisibility(View.GONE);
        ui.add(dialog.body, first, 0);
        ui.add(dialog.body, second, 12);
        ui.add(dialog.body, problem, 8);
        if (on && biometricsReady(page)) {
            Switch allow = ui.toggle(ALLOW_BIOMETRICS, text.get(ALLOW_BIOMETRICS), text.get("settings_lock_allow_biometrics_help"),
                SettingsLock.biometricsAllowed(page));
            allow.setOnCheckedChangeListener((button, checked) -> SettingsLock.allowBiometrics(page, checked));
            LinearLayout allowRow = new LinearLayout(page);
            allowRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout words = ui.column();
            words.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            words.addView(ui.text(text.get(ALLOW_BIOMETRICS), 16, ui.text, false), new LinearLayout.LayoutParams(-1, -2));
            ui.add(words, ui.text(text.get("settings_lock_allow_biometrics_help"), 13, ui.muted, false), 2);
            // A tap on the words flips the switch too.
            words.setOnClickListener(view -> allow.toggle());
            allowRow.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
            allowRow.addView(allow, new LinearLayout.LayoutParams(-2, -2));
            ui.add(dialog.body, allowRow, 16);
        }
        if (on) {
            Button off = ui.destructiveButton(text.get(TURN_OFF));
            off.setTag(TURN_OFF);
            off.setOnClickListener(view -> turnOff());
            dialog.action(off);
        }
        Button save = ui.primaryButton(text.get(on ? "settings_lock_change" : "settings_lock_turn_on"));
        save.setTag(SAVE);
        save.setOnClickListener(view -> save(first, second, problem, on));
        second.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            save.performClick();
            return true;
        });
        dialog.action(save);
        dialog.show();
    }

    private EditText secretField(String hint, String tag) {
        EditText field = page.ui.field(hint, SettingsLock.MAX_LENGTH, true);
        field.setTag(tag);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setTextDirection(View.TEXT_DIRECTION_LTR);
        return field;
    }

    private void save(EditText first, EditText second, TextView problem, boolean wasOn) {
        String one = first.getText().toString(), two = second.getText().toString();
        String wrong = !SettingsLock.valid(one) ? "settings_lock_short" : !one.equals(two) ? "settings_lock_mismatch" : null;
        if (wrong == null && !SettingsLock.set(page, one)) wrong = "settings_lock_failed";
        if (wrong != null) {
            problem.setText(page.text.get(wrong));
            problem.setVisibility(View.VISIBLE);
            ("settings_lock_mismatch".equals(wrong) ? second : first).requestFocus();
            return;
        }
        first.setText("");
        second.setText("");
        sheet.dialog.dismiss();
        paint();
        page.feedback(page.text.get(wasOn ? "settings_lock_changed" : "settings_lock_set"), Toast.LENGTH_SHORT);
    }

    /** Off at once, with Undo bringing back the same PIN or password. */
    private void turnOff() {
        String saved = SettingsLock.saved(page);
        if (!SettingsLock.off(page)) {
            page.feedback(page.text.get("settings_lock_failed"), Toast.LENGTH_LONG);
            return;
        }
        sheet.dialog.dismiss();
        paint();
        if (saved != null) page.offerUndo(page.text.get("settings_lock_undo"), () -> {
            if (SettingsLock.restore(page, saved)) paint();
        });
    }

    /**
     * What settings show in their place while the lock asks: the PIN or password field with Unlock, the fingerprint or
     * face where the phone has one, and what to do if it's forgotten. [opened] builds settings once one says yes.
     */
    View gate(Runnable opened) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        ScrollView scroll = new ScrollView(page);
        scroll.setTag(GATE);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(ui.background);
        scroll.setLayoutDirection(text.layoutDirection());
        // The page keeps nothing of its own across a recreation, so its views save nothing either (#314).
        scroll.setSaveFromParentEnabled(false);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        LinearLayout screen = ui.column();
        screen.setGravity(Gravity.CENTER_HORIZONTAL);
        screen.setPadding(ui.dp(24), ui.dp(48), ui.dp(24), ui.dp(24));
        scroll.addView(screen, new ScrollView.LayoutParams(-1, -2));
        ImageView logo = new ImageView(page);
        logo.setImageDrawable(SettingsLogo.drawable(page));
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        screen.addView(logo, new LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)));
        TextView title = ui.title(text.get("settings_locked"), 22);
        title.setTag(TITLE);
        title.setGravity(Gravity.CENTER);
        title.setAccessibilityHeading(true);
        ui.add(screen, title, 20);
        TextView help = ui.text(text.get("settings_locked_help"), 14, ui.muted, false);
        help.setGravity(Gravity.CENTER);
        ui.add(screen, help, 8);
        EditText field = secretField(text.get("settings_lock_field_hint"), FIELD);
        ui.add(screen, field, 24);
        TextView message = ui.text("", 14, ui.error, false);
        message.setTag(MESSAGE);
        message.setGravity(Gravity.CENTER);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        message.setVisibility(View.GONE);
        ui.add(screen, message, 8);
        Button unlock = ui.primaryButton(text.get("settings_locked_unlock"));
        unlock.setTag(UNLOCK);
        unlock.setOnClickListener(view -> tryUnlock(field, message, unlock, opened));
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            if (unlock.isEnabled()) unlock.performClick();
            return true;
        });
        ui.add(screen, unlock, 16);
        if (biometricsReady(page) && SettingsLock.biometricsAllowed(page)) {
            Button biometrics = ui.button(text.get("settings_locked_biometrics"));
            biometrics.setTag(BIOMETRICS);
            biometrics.setOnClickListener(view -> askBiometrics(message, opened));
            ui.add(screen, biometrics, 12);
        }
        TextView forgot = ui.text(text.get("settings_locked_forgot"), 13, ui.muted, false);
        forgot.setTag(FORGOT);
        forgot.setGravity(Gravity.CENTER);
        ui.add(screen, forgot, 24);
        // A wait from before a restart still holds.
        if (SettingsLock.waitLeft(page) > 0) showWait(message, unlock);
        return scroll;
    }

    private void tryUnlock(EditText field, TextView message, Button unlock, Runnable opened) {
        SettingsLock.Result result = SettingsLock.attempt(page, field.getText());
        if (result == SettingsLock.Result.RIGHT) {
            field.setText("");
            stopTick();
            InputMethodManager keyboard = (InputMethodManager) page.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
            opened.run();
            return;
        }
        if (result == SettingsLock.Result.WRONG) {
            missed = true;
            field.setText("");
        }
        showWait(message, unlock);
    }

    /** Says the last try was wrong and how long the next one waits, and keeps Unlock off until then. */
    private void showWait(TextView message, Button unlock) {
        stopTick();
        long left = SettingsLock.waitLeft(page);
        String wait = left > 0 ? page.text.get("settings_locked_wait", duration(left)) : "";
        String words = missed ? (wait.isEmpty() ? page.text.get("settings_locked_wrong") : page.text.get("settings_locked_wrong") + " " + wait) : wait;
        message.setText(words);
        message.setVisibility(words.isEmpty() ? View.GONE : View.VISIBLE);
        unlock.setEnabled(left <= 0);
        if (left <= 0) return;
        tick = () -> showWait(message, unlock);
        main.postDelayed(tick, Math.min(left, 1_000));
    }

    private void stopTick() {
        if (tick != null) main.removeCallbacks(tick);
        tick = null;
    }

    /** Stops the wait's countdown, for a screen going away. */
    void destroy() {
        stopTick();
    }

    /** A wait in whole seconds under a minute, else whole minutes, rounded up. */
    private String duration(long millis) {
        long seconds = (millis + 999) / 1_000;
        if (seconds < 60) return page.text.format("seconds_short", seconds);
        return page.text.format("minutes_short", (seconds + 59) / 60);
    }

    /** Whether the phone can ask for a fingerprint or face. Android 11 and newer, through its own prompt. */
    // Lint reads the extension's own manifest; Messenger's holds USE_BIOMETRIC, an install-time permission.
    @android.annotation.SuppressLint("MissingPermission")
    static boolean biometricsReady(Context context) {
        if (Build.VERSION.SDK_INT < 30) return false;
        try {
            android.hardware.biometrics.BiometricManager manager = context.getSystemService(android.hardware.biometrics.BiometricManager.class);
            return manager != null && manager.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK)
                == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS;
        } catch (RuntimeException error) {
            return false;
        }
    }

    // Lint reads the extension's own manifest; Messenger's holds USE_BIOMETRIC, an install-time permission.
    @android.annotation.SuppressLint("MissingPermission")
    @TargetApi(30)
    private void askBiometrics(TextView message, Runnable opened) {
        try {
            android.hardware.biometrics.BiometricPrompt prompt = new android.hardware.biometrics.BiometricPrompt.Builder(page)
                .setTitle(page.text.get("settings_locked_prompt"))
                .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK)
                .setConfirmationRequired(false)
                // A prompt without the phone's own lock needs a button to say no with.
                .setNegativeButton(page.text.get("settings_lock_cancel"), page.getMainExecutor(), (dialog, which) -> { })
                .build();
            prompt.authenticate(new CancellationSignal(), page.getMainExecutor(), new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                    if (page.isFinishing() || page.isDestroyed()) return;
                    SettingsLock.opened();
                    stopTick();
                    opened.run();
                }

                @Override public void onAuthenticationError(int code, CharSequence why) {
                    // A cancel says nothing. Anything else, like too many tries, gets the phone's own words.
                    if (code == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                            || code == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                            || code == NEGATIVE_BUTTON
                            || why == null || why.length() == 0) return;
                    message.setText(why);
                    message.setVisibility(View.VISIBLE);
                }
            });
        } catch (RuntimeException error) {
            // The PIN or password still works.
            android.util.Log.w("HushMessenger", "The fingerprint or face prompt didn't open: " + error.getClass().getSimpleName());
            message.setText(page.text.get("settings_locked_biometrics_failed"));
            message.setVisibility(View.VISIBLE);
        }
    }
}
