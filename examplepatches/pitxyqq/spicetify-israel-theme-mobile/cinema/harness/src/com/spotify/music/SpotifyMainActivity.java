package com.spotify.music;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import p.EncoreDefaults;
import p.EncorePalette;
import p.EncoreParts;
import p.EncoreTheme;
import p.RawColors;
import p.q5d1;

/** A home page of cards, laid out with the view IDs the patch looks for, in Spotify's own colour resources and palette. */
public class SpotifyMainActivity extends Activity {
    private float density;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        density = getResources().getDisplayMetrics().density;
        if (prepare()) return;
        EncorePalette encore = EncoreTheme.BaseDark.palette();
        long page = encore.a.a.c;
        EncoreParts.icon("play", "Play", null, page, page, false, null, 0, 0);
        EncoreParts.header(null, .6f, .9f, null, null, 0, 0);
        Log.i("Harness", String.format("page=%08x default=%08x gray=%08x view=%08x card=%08x accent=%08x surface=%08x icon=%08x scrim=%.1f",
                argb(page), argb(((EncorePalette) EncoreDefaults.get(1)).a.a.c), argb(RawColors.all.d.a), getColor(R.color.gray_7),
                getColor(R.color.gray_15), getColor(R.color.green), argb(q5d1.a), argb(EncoreParts.iconTint), EncoreParts.scrimTop));

        FrameLayout root = new FrameLayout(this);
        FrameLayout main = new FrameLayout(this);
        main.setId(R.id.main_content);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(64), dp(16), 0);
        content.addView(text("Good evening", 24));
        for (int row = 0; row < 4; row++) content.addView(pair(56, "Liked Songs", "Funk"));
        content.addView(text("Recents", 24));
        content.addView(pair(160, "Breath", "Creu"));
        content.addView(text("Made for you", 24));
        content.addView(pair(160, "Daily Mix 1", "Daily Mix 2"));
        // Spotify's pages paint their own background: a Compose one, over one made of views.
        FrameLayout behind = new FrameLayout(this);
        behind.setBackgroundColor(getColor(R.color.gray_7));
        content.setBackgroundColor(argb(page));
        behind.addView(content);
        main.addView(behind);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.addView(main);

        TextView player = text("Harness Beat  ·  Test Artist", 14);
        player.setId(R.id.now_playing_bar_layout);
        player.setPadding(dp(16), 0, 0, 0);
        player.setGravity(Gravity.CENTER_VERTICAL);
        player.setBackground(panel(getColor(R.color.dark_base_background_elevated_base)));
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60), Gravity.BOTTOM);
        bottom.setMargins(dp(8), 0, dp(8), dp(84));
        root.addView(player, bottom);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        setContentView(root);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private TextView text(String value, float size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(getColor(R.color.dark_base_text_base));
        view.setPadding(0, dp(12), 0, dp(8));
        return view;
    }

    private GradientDrawable panel(int color) {
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(color);
        panel.setCornerRadius(dp(8));
        return panel;
    }

    private View pair(int height, String... names) {
        LinearLayout row = new LinearLayout(this);
        for (String name : names) {
            TextView card = text(name, 14);
            card.setGravity(height > 100 ? Gravity.BOTTOM : Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), 0, 0, height > 100 ? dp(10) : 0);
            card.setBackground(panel(getColor(R.color.gray_15)));
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, dp(height), 1);
            place.setMargins(dp(4), dp(4), dp(4), dp(4));
            row.addView(card, place);
        }
        return row;
    }

    private static int argb(long color) {
        return (int) (color >>> 32);
    }

    /** Saves a choice as the Hub would, then quits, so the next start has it. */
    private boolean prepare() {
        String theme = getIntent().getStringExtra("prepare");
        if (theme == null) return false;
        getSharedPreferences("israel_theme", MODE_PRIVATE).edit().putString("theme", theme)
                .putBoolean("behind", getIntent().getBooleanExtra("behind", true)).commit();
        finishAndRemoveTask();
        new Handler(Looper.getMainLooper()).postDelayed(() -> System.exit(0), 500);
        return true;
    }
}
