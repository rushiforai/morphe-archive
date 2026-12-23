/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.PasswordTransformationMethod;
import android.text.style.MetricAffectingSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Scanner;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.HostedScreens;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.IconDrawable;
import app.fakh.extension.shared.MaterialYou;
import app.fakh.extension.shared.RestartBar;

/**
 * The Fakh Patches page, opened from the row in Moovit's side menu, in the look of Moovit's Settings screen. It picks the
 * map and takes the Google Maps API key, with a guide to getting one.
 */
public final class FakhPatchesActivity extends Activity {
    /** The intent extra that opens the guide to an API key in place of the settings. */
    private static final String GUIDE = "guide";

    private RadioButton osm;
    private RadioButton google;
    private TextView status;
    private ImageButton save;
    private RadioButton off;
    private RadioButton photon;
    private RadioButton places;
    private EditText key;
    /** Whether the Maps SDK is trying the key right now. */
    private boolean checking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // On mount installs a stock activity hosts this screen, with its own theme.
        setTheme(getResources().getIdentifier("MoovitTheme", "style", getPackageName()));
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        window.setStatusBarColor(color("colorSurface"));
        window.getDecorView().setSystemUiVisibility(MaterialYou.night(this)
                ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        boolean guide = getIntent().getBooleanExtra(GUIDE, false);
        LinearLayout content = column();
        content.setBackgroundColor(color("android:colorBackground"));
        content.setPadding(dp(16), dp(16), dp(16), dp(24));
        if (guide) addGuide(content);
        else addSettings(content);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        LinearLayout page = column();
        page.setBackgroundColor(color("android:colorBackground"));
        View header = header(guide ? "Get an API key" : "Fakh Patches");
        page.addView(header);
        // The header reaches under the status bar; the bottom inset also holds the keyboard.
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            header.setPadding(0, insets.getSystemWindowInsetTop(), 0, 0);
            view.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
    }

    private void addSettings(LinearLayout content) {
        content.addView(text(I18n.tr("Google Maps API key"), 14, true));
        content.addView(keyBox());
        heading(content, "Map");
        osm = option(content, "OpenStreetMap", "Works without setup. Street View opens in Google Maps or the browser.");
        google = option(content, "Google Maps", "Needs your own API key with Maps SDK for Android turned on. Brings back traffic and Street View inside Moovit.");
        heading(content, "Place suggestions");
        off = option(content, I18n.tr("Off"), "Search shows only Moovit's own places and stops.");
        photon = option(content, "OpenStreetMap",
                "Adds places from OpenStreetMap contributors to search. What you type and your approximate location go to photon.komoot.io.");
        places = option(content, "Google",
                "Adds places from Google to search. Needs Google Maps as the map and a key that allows Places API (New).");
        osm.setOnClickListener(view -> pick(false));
        google.setOnClickListener(view -> pick(true));
        off.setOnClickListener(view -> suggest(""));
        photon.setOnClickListener(view -> suggest(MapSettings.FROM_OSM));
        places.setOnClickListener(view -> suggest(MapSettings.FROM_GOOGLE));
        refresh();
    }

    private void heading(LinearLayout content, String name) {
        TextView heading = text(I18n.tr(name), 14, true);
        heading.setPadding(0, dp(24), 0, 0);
        content.addView(heading);
    }

    /** How to make a key in Google Cloud. In English only, like the names of the buttons it sends the user to. */
    private void addGuide(LinearLayout content) {
        content.addView(text("You do all of this in Google Cloud, in a browser. Google asks for a payment card, but personal use normally "
                + "stays within the free monthly quota.", 14, true));
        step(content, "1. Create a project", "Sign in to Google Cloud and create a project. Any name works.");
        link(content, "Create a project", "projectcreate");
        step(content, "2. Turn on billing", "Add a billing account and link it to the project. The map stays blank without one.");
        link(content, "Open Billing", "billing");
        step(content, "3. Turn on the APIs", "Turn on `Maps SDK for Android`, which draws the map. Turn on `Places API (New)` too if you "
                + "want Google's place suggestions in search.");
        link(content, "Maps SDK for Android", "apis/library/maps-android-backend.googleapis.com");
        link(content, "Places API (New)", "apis/library/places.googleapis.com");
        step(content, "4. Create the key", "Tap `Create credentials`, then `API key`.");
        link(content, "Open Credentials", "apis/credentials");
        step(content, "5. Restrict the key", "Under `Application restrictions`, pick `Android apps` and add this package name and SHA-1. Tap either one to copy it.");
        content.addView(copyable(getPackageName()));
        content.addView(copyable(sha1()));
        content.addView(text("Under `API restrictions`, select the APIs you turned on in step 3, then save.", 14, true));
        step(content, "6. Set daily limits", "These limits keep you within the free quota, so Google does not charge you. Set `Street View "
                + "Requests per day` to `100`. If you turned on `Places API (New)`, set `AutocompletePlacesRequest per day` to `300`. Map loads are free.");
        link(content, "Maps SDK for Android quotas", "apis/api/maps-android-backend.googleapis.com/quotas");
        link(content, "Places API (New) quotas", "apis/api/places.googleapis.com/quotas");
        step(content, "7. Add the key to Moovit", "Copy the key, paste it in Fakh Patches and tap the save icon. Moovit then checks it with Google. "
                + "Pick `Google Maps`, and `Google` under `Place suggestions` if you want that too, then restart Moovit. "
                + "Changes in Google Cloud can take up to 5 minutes to work.");
    }

    private void step(LinearLayout content, String title, String about) {
        TextView name = text(title, 18, false);
        name.setPadding(0, dp(24), 0, dp(4));
        content.addView(name);
        content.addView(text(about, 14, true));
    }

    /** A line that opens a page of the Google Cloud console. */
    private void link(LinearLayout content, String label, String path) {
        content.addView(action(label, view -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://console.cloud.google.com/" + path)));
            } catch (ActivityNotFoundException e) {
                Log.w("FakhMaps", "No browser to open Google Cloud", e);
            }
        }));
    }

    /** A line in the accent color that does something when tapped. */
    private TextView action(String label, View.OnClickListener tapped) {
        TextView view = text(label, 16, false);
        view.setTextColor(color("android:colorControlActivated"));
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setMinHeight(dp(48));
        view.setBackgroundResource(attribute("android:selectableItemBackground").resourceId);
        view.setOnClickListener(tapped);
        return view;
    }

    private View header(String name) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(color("colorSurface"));
        ImageView back = new ImageView(this);
        back.setImageResource(attribute("android:homeAsUpIndicator").resourceId);
        back.setColorFilter(color("colorOnSurface"));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription(I18n.tr("Back"));
        back.setBackgroundResource(attribute("android:selectableItemBackgroundBorderless").resourceId);
        back.setOnClickListener(view -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(56), dp(56)));
        TextView title = text(name, 20, false);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(16), 0, 0, 0);
        bar.addView(title);
        return bar;
    }

    /** Adds an option to pick, with a line about it under its name. */
    private RadioButton option(LinearLayout content, String name, String about) {
        RadioButton button = new RadioButton(this);
        button.setText(name);
        button.setTextSize(18);
        button.setTextColor(color("colorOnSurface"));
        button.setPadding(dp(12), 0, 0, 0);
        button.setMinHeight(dp(48));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        content.addView(button, params);
        TextView line = text(I18n.tr(about), 14, true);
        line.setPadding(dp(44), 0, 0, 0);
        line.setOnClickListener(view -> {
            if (button.isEnabled()) button.performClick();
        });
        content.addView(line);
        return button;
    }

    /** The key's field with its buttons, what is known about the key and the link to the guide. */
    private View keyBox() {
        LinearLayout box = column();
        key = new EditText(this);
        key.setHint("AIza…");
        key.setSingleLine(true);
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setText(Features.text(MapSettings.KEY, ""));
        CheckBox eye = new CheckBox(this);
        eye.setButtonDrawable(null);
        eye.setForeground(getDrawable(getResources().getIdentifier("design_password_eye", "drawable", getPackageName())));
        eye.setForegroundGravity(Gravity.CENTER);
        eye.setForegroundTintList(ColorStateList.valueOf(color("colorOnSurface")));
        eye.setContentDescription(I18n.tr("Show API key"));
        eye.setOnCheckedChangeListener((view, shown) -> {
            key.setTransformationMethod(shown ? null : PasswordTransformationMethod.getInstance());
            key.setSelection(key.length());
        });
        LinearLayout field = new LinearLayout(this);
        field.setGravity(Gravity.CENTER_VERTICAL);
        field.addView(key, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        field.addView(eye, new LinearLayout.LayoutParams(dp(48), dp(48)));
        field.addView(button(IconDrawable.PASTE, "Paste", color("colorOnSurface"), color("colorOnSurface") & 0xFFFFFF | 0x26000000, view -> paste()));
        save = button(IconDrawable.SAVE, "Save", Color.WHITE, color("android:colorControlActivated"), view -> saveKey());
        field.addView(save);
        box.addView(field);
        status = text("", 14, true);
        box.addView(status);
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wide.bottomMargin = dp(8);
        box.addView(action(I18n.tr("How to get and restrict an API key"), view ->
                startActivity(HostedScreens.intent(this, FakhPatchesActivity.class).putExtra(GUIDE, true))), wide);
        return box;
    }

    private ImageButton button(String icon, String label, int color, int fill, View.OnClickListener tapped) {
        ImageButton button = new ImageButton(this);
        button.setImageDrawable(new IconDrawable(icon, color).withSize(dp(24)));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(8));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(color("android:colorControlHighlight")), shape, null));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(44), dp(44));
        params.setMarginStart(dp(8));
        button.setLayoutParams(params);
        button.setContentDescription(I18n.tr(label));
        button.setOnClickListener(tapped);
        return button;
    }

    private void paste() {
        ClipData copied = getSystemService(ClipboardManager.class).getPrimaryClip();
        if (copied == null || copied.getItemCount() == 0) return;
        key.setText(copied.getItemAt(0).coerceToText(this).toString().trim());
        key.setSelection(key.length());
    }

    /** Shows what is saved, and lets Google be picked only where the key allows it. */
    private void refresh() {
        boolean saved = !Features.text(MapSettings.KEY, "").isEmpty();
        boolean checked = saved && Features.value(MapSettings.PLACES_WORK, false);
        boolean refused = saved && MapSettings.refused();
        status.setText(saved ? checklist(checked) : I18n.tr("You only need a key for Google Maps and Google's place suggestions."));

        boolean own = saved && !refused && Features.value(MapSettings.GOOGLE, false);
        enable(google, saved && !refused);
        google.setChecked(own);
        osm.setChecked(!own);

        String source = Features.text(MapSettings.SUGGESTIONS, "");
        enable(places, own && checked);
        photon.setChecked(source.equals(MapSettings.FROM_OSM));
        places.setChecked(places.isEnabled() && source.equals(MapSettings.FROM_GOOGLE));
        off.setChecked(!photon.isChecked() && !places.isChecked());
    }

    /** What Google accepts the saved key for. A dash means that the Maps SDK could not be checked. */
    private String checklist(boolean places) {
        String maps = Features.text(MapSettings.MAPS_CHECK, "");
        return (checking ? "…" : maps.isEmpty() ? "–" : maps.equals(MapSettings.WORKS) ? "✓" : "✗") + " Maps SDK for Android"
                + (places ? "\n✓" : "\n✗") + " Places API (New)";
    }

    private static void enable(RadioButton option, boolean usable) {
        option.setEnabled(usable);
        option.setAlpha(usable ? 1 : 0.4f);
    }

    private void pick(boolean own) {
        Features.set(MapSettings.GOOGLE, own);
        refresh();
        RestartBar.show(this, 0);
    }

    private void suggest(String source) {
        Features.setText(MapSettings.SUGGESTIONS, source);
        refresh();
        RestartBar.show(this, 0);
    }

    /** Saves the key once Google accepts it. An empty field removes the saved key. */
    private void saveKey() {
        String typed = key.getText().toString().trim();
        if (typed.isEmpty()) {
            store(typed, false);
            return;
        }
        if (!typed.matches("AIza[\\w-]{35}")) {
            refuse("This is not a Google API key. It starts with AIza and has 39 characters.");
            return;
        }
        busy(true);
        String certificate = sha1().replace(":", "");
        new Thread(() -> {
            String answer = ask(typed, certificate);
            runOnUiThread(() -> {
                busy(false);
                if (answer == null) refuse("Could not reach Google to check the key. Try again.");
                else if (answer.contains("API_KEY_INVALID")) refuse("Google does not know this key.");
                else if (answer.contains("API_KEY_ANDROID_APP_BLOCKED")) refuse("This key only allows other apps. Step 5 of the guide shows how to add Moovit.");
                // A request that got as far as the missing search text passed every check of the key.
                else store(typed, !answer.contains("PERMISSION_DENIED"));
            });
        }).start();
    }

    private void refuse(String reason) {
        key.setError(I18n.tr(reason));
        key.requestFocus();
    }

    private void store(String typed, boolean placesWork) {
        Features.setText(MapSettings.KEY, typed);
        Features.set(MapSettings.PLACES_WORK, placesWork);
        Features.setText(MapSettings.MAPS_CHECK, "");
        Intent check = new Intent(this, KeyCheckActivity.class).putExtra(KeyCheckActivity.KEY, typed);
        // Mount installs keep the stock manifest, which does not have the screen.
        checking = !typed.isEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && getPackageManager().resolveActivity(check, 0) != null;
        refresh();
        if (checking) {
            busy(true);
            startActivityForResult(check, 0);
        } else {
            RestartBar.show(this, 0);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        checking = false;
        busy(false);
        if (result == RESULT_OK) {
            Features.setText(MapSettings.MAPS_CHECK, data.getBooleanExtra(KeyCheckActivity.WORKS, false) ? MapSettings.WORKS : MapSettings.REFUSED);
        }
        refresh();
        RestartBar.show(this, 0);
    }

    private void busy(boolean on) {
        save.setEnabled(!on);
        save.setAlpha(on ? 0.4f : 1);
    }

    /**
     * Google's answer to a place search without a text, or null when there is none. Google checks the key before it
     * misses the text, so this tells whether the key works without a search that counts.
     */
    private String ask(String typed, String certificate) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL("https://places.googleapis.com/v1/places:autocomplete").openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("X-Goog-Api-Key", typed);
            connection.setRequestProperty("X-Android-Package", getPackageName());
            connection.setRequestProperty("X-Android-Cert", certificate);
            connection.setDoOutput(true);
            connection.getOutputStream().write("{\"input\":\"\"}".getBytes());
            int code = connection.getResponseCode();
            // Code 429 is a used up quota, which Google counts only for a key it accepts.
            if (code >= 500) {
                Log.w("FakhMaps", "Could not check the API key, HTTP " + code);
                return null;
            }
            InputStream stream = code < 400 ? connection.getInputStream() : connection.getErrorStream();
            try (Scanner body = new Scanner(stream, "UTF-8").useDelimiter("\\A")) {
                return body.hasNext() ? body.next() : "";
            }
        } catch (IOException e) {
            Log.w("FakhMaps", "Could not check the API key", e);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** A line that copies itself when tapped. */
    private TextView copyable(String content) {
        TextView view = text(content, 14, false);
        view.setTypeface(Typeface.MONOSPACE);
        view.setPadding(0, dp(12), 0, dp(12));
        view.setBackgroundResource(attribute("android:selectableItemBackground").resourceId);
        view.setOnClickListener(v -> getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText(null, content)));
        return view;
    }

    /** The SHA-1 of the certificate this APK is signed with, as Google Cloud takes it. */
    @SuppressWarnings("deprecation")
    private String sha1() {
        try {
            Signature[] signers = Build.VERSION.SDK_INT >= 28
                ? getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES).signingInfo.getApkContentsSigners()
                : getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES).signatures;
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-1").digest(signers[0].toByteArray())) {
                hex.append(hex.length() == 0 ? "" : ":").append(String.format("%02X", b));
            }
            return hex.toString();
        } catch (Exception e) {
            Log.w("FakhMaps", "Could not read the signing certificate", e);
            return "";
        }
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    /** Text in monospace on a light tint. A TypefaceSpan is not enough: Samsung's own fonts take its place. */
    private static final class Code extends MetricAffectingSpan {
        private final int tint;

        Code(int tint) {
            this.tint = tint;
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            paint.setTypeface(Typeface.MONOSPACE);
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            updateMeasureState(paint);
            paint.bgColor = tint;
        }
    }

    /** The text with what stands between backticks in monospace. */
    private CharSequence monospaced(String content) {
        int tint = color("colorOnSurface") & 0xFFFFFF | 0x33000000;
        SpannableStringBuilder styled = new SpannableStringBuilder();
        String[] parts = content.split("`", -1);
        for (int i = 0; i < parts.length; i++) {
            int start = styled.length();
            styled.append(parts[i]);
            if (i % 2 == 1) styled.setSpan(new Code(tint), start, styled.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return styled;
    }

    private TextView text(String content, int size, boolean secondary) {
        TextView view = new TextView(this);
        view.setText(monospaced(content));
        view.setTextSize(size);
        view.setTextColor(color("colorOnSurface"));
        if (secondary) view.setAlpha(0.7f);
        return view;
    }

    /** A color of Moovit's theme, which has a light and a dark version. */
    private int color(String name) {
        TypedValue value = attribute(name);
        return value.resourceId != 0 ? getColor(value.resourceId) : value.data;
    }

    private TypedValue attribute(String name) {
        TypedValue value = new TypedValue();
        int id = name.startsWith("android:")
                ? getResources().getIdentifier(name.substring(8), "attr", "android")
                : getResources().getIdentifier(name, "attr", getPackageName());
        getTheme().resolveAttribute(id, value, true);
        return value;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
