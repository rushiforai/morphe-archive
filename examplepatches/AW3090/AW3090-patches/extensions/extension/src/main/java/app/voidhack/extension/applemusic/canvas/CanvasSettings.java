package app.voidhack.extension.applemusic.canvas;

import app.voidhack.extension.applemusic.appearance.AppleToggle;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.text.format.Formatter;
import android.widget.SeekBar;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.library.PatchSettings;
import java.util.ArrayList;
import java.util.List;

public final class CanvasSettings {
    static SharedPreferences preferences(Context c) {
        return c.getSharedPreferences("voidhack_canvas", Context.MODE_PRIVATE);
    }

    /** Người dùng chọn tắt Canvas và máy đang tiết kiệm pin. */
    static boolean pausedBySaver(Context c) {
        android.os.PowerManager power = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
        return preferences(c).getBoolean("saver_off", false) && power.isPowerSaveMode();
    }

    public static boolean lyricLine(Context c) {
        return preferences(c).getBoolean("lyric_line", true);
    }

    public static void setLyricLine(Context c, boolean on) {
        preferences(c).edit().putBoolean("lyric_line", on).apply();
        CanvasController.reload();
    }

    public static boolean holdSeek(Context c) {
        return preferences(c).getBoolean("hold_seek", true);
    }

    public static void setHoldSeek(Context c, boolean on) {
        preferences(c).edit().putBoolean("hold_seek", on).apply();
    }

    public static boolean swipeUp(Context c) {
        return preferences(c).getBoolean("swipe_up", false);
    }

    public static void setSwipeUp(Context c, boolean on) {
        preferences(c).edit().putBoolean("swipe_up", on).apply();
    }

    public static String text(Context c, String key) {
        return CanvasText.get((Activity) c, key);
    }

    public static void open(Activity activity) {
        SharedPreferences p = preferences(activity);
        SettingsPage page = new SettingsPage(activity, "Spotify Canvas", PatchSettings.label(activity, "back"));
        LinearLayout group = page.addListGroup(page.createScrollBody());
        List<View> needLogin = new ArrayList<>();
        Runnable lock = () -> {
            boolean in = p.getBoolean("logged_in", false);
            for (View row : needLogin) setRowEnabled(row, in);
        };
        toggle(page, group, p, "enabled", true, CanvasText.get(activity, "enable"), CanvasText.get(activity, "enable_d"));
        needLogin.add(toggle(page, group, p, "auto_hide", true, CanvasText.get(activity, "hide"), CanvasText.get(activity, "hide_d")));
        needLogin.add(toggle(page, group, p, "wifi_only", true, CanvasText.get(activity, "wifi"), CanvasText.get(activity, "wifi_d")));
        needLogin.add(toggle(page, group, p, "saver_off", false, CanvasText.get(activity, "saver"), CanvasText.get(activity, "saver_d")));
        needLogin.add(toggle(page, group, p, "wide_canvas", false, CanvasText.get(activity, "wide"), CanvasText.get(activity, "wide_d")));
        needLogin.add(toggle(page, group, p, "toasts", false, CanvasText.get(activity, "toasts"), CanvasText.get(activity, "toasts_d")));

        LinearLayout body = (LinearLayout) group.getParent();
        body.addView(page.sectionHeader(CanvasText.get(activity, "playback")), 0);
        TextView note = new TextView(activity);
        note.setText(CanvasText.get(activity, "need_login"));
        note.setTextColor(page.secondary);
        note.setTextSize(15);
        int side = page.dp(4);
        note.setPadding(side, side, side, side);
        body.addView(note, 0);
        body.addView(page.sectionHeader("Offline"));
        LinearLayout saved = page.addListGroup(body);
        needLogin.add(toggle(page, saved, p, "offline", true, CanvasText.get(activity, "offline"), CanvasText.get(activity, "offline_d")));
        page.addActionRow(saved, CanvasText.get(activity, "sync"), CanvasText.get(activity, "sync_d"),
                () -> SpotifyToken.get(activity, true, token -> {
                    p.edit().putBoolean("auto_sync", true).putBoolean("logged_in", true).apply();
                    lock.run();
                    Toast.makeText(activity, CanvasText.get(activity, "syncing"), Toast.LENGTH_SHORT).show();
                    CanvasSync.start(activity, token, true);
                }));
        page.addActionRow(saved, CanvasText.get(activity, "delete_dl"), CanvasText.get(activity, "delete_dl_d"), () -> {
            // Không tự tải lại những gì vừa xoá; bấm tải thủ công sẽ bật lại.
            p.edit().putBoolean("auto_sync", false).apply();
            clear(activity, true, null);
        });
        needLogin.add(saved.getChildAt(saved.getChildCount() - 1));
        lock.run();

        body.addView(page.sectionHeader(CanvasText.get(activity, "online")));
        cacheControls(page, page.addListGroup(body));
        View accountHeader = page.sectionHeader(CanvasText.get(activity, "account"));
        body.addView(accountHeader);
        LinearLayout account = page.addListGroup(body);
        page.addActionRow(account, CanvasText.get(activity, "login"),
                p.getBoolean("logged_in", false) ? CanvasText.get(activity, "in") : CanvasText.get(activity, "out"),
                () -> SpotifyToken.get(activity, true, token -> {
                    p.edit().putBoolean("logged_in", true).apply();
                    lock.run();
                    CanvasController.reload();
                    Toast.makeText(activity, CanvasText.get(activity, "login_done"), Toast.LENGTH_SHORT).show();
                }));
        page.addActionRow(account, CanvasText.get(activity, "cookie_login"), CanvasText.get(activity, "cookie_login_d"),
                () -> askCookie(page, p, lock));
        page.addActionRow(account, CanvasText.get(activity, "logout"), null, () -> {
            logout();
            p.edit().putBoolean("logged_in", false).apply();
            lock.run();
            CanvasController.reload();
            Toast.makeText(activity, CanvasText.get(activity, "logout_done"), Toast.LENGTH_SHORT).show();
        });
        // Thứ tự: chú thích, Spotify Account, rồi Playback.
        body.removeView(accountHeader);
        body.removeView(account);
        body.addView(accountHeader, 1);
        body.addView(account, 2);
    }

    /** Bỏ dấu ngoặc, "sp_dc=" và dấu chấm phẩy mà người dùng có thể dán kèm; null nếu không giống cookie. */
    private static String cleanCookie(String raw) {
        if (raw == null) return null;
        String v = raw.trim();
        int at = v.indexOf("sp_dc=");
        if (at >= 0) v = v.substring(at + 6);
        int end = v.indexOf(';');
        if (end >= 0) v = v.substring(0, end);
        v = v.replace("\"", "").replace("'", "").trim();
        return v.matches("[A-Za-z0-9_\\-%.~+/=]{20,}") ? v : null;
    }

    private static void askCookie(SettingsPage page, SharedPreferences p, Runnable lock) {
        Activity a = page.activity;
        boolean light = android.graphics.Color.luminance(page.background) > 0.5f;
        android.app.Dialog dialog = new android.app.Dialog(a);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(page.dp(20), page.dp(20), page.dp(20), page.dp(8));
        card.setBackground(rounded(light ? 0xFFFFFFFF : 0xFF2C2C2E, page.dp(20)));
        TextView title = page.text(CanvasText.get(a, "cookie_login"), 18, true, page.primary);
        card.addView(title);
        TextView warning = page.text(CanvasText.get(a, "cookie_warn"), 14, false, page.secondary);
        warning.setPadding(0, page.dp(8), 0, page.dp(14));
        card.addView(warning);

        android.widget.EditText input = new android.widget.EditText(a);
        input.setSingleLine(true);
        input.setHint(CanvasText.get(a, "cookie_hint"));
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        input.setTextSize(16);
        input.setTextColor(page.primary);
        input.setHintTextColor(page.secondary);
        input.setBackground(rounded(0x1F787880, page.dp(12)));
        input.setPadding(page.dp(14), page.dp(12), page.dp(14), page.dp(12));
        card.addView(input, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout buttons = new LinearLayout(a);
        buttons.setGravity(android.view.Gravity.END);
        TextView cancel = button(page, CanvasText.get(a, "cookie_cancel"), false);
        cancel.setOnClickListener(v -> dialog.dismiss());
        TextView ok = button(page, CanvasText.get(a, "cookie_ok"), true);
        ok.setOnClickListener(v -> {
            dialog.dismiss();
            String value = cleanCookie(input.getText().toString());
            if (value == null) {
                Toast.makeText(a, CanvasText.get(a, "cookie_bad"), Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(a, CanvasText.get(a, "cookie_checking"), Toast.LENGTH_SHORT).show();
            SpotifyToken.loginWithCookie(a, value, success -> {
                p.edit().putBoolean("logged_in", success).apply();
                lock.run();
                CanvasController.reload();
                Toast.makeText(a, CanvasText.get(a, success ? "login_done" : "cookie_bad"),
                    success ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
            });
        });
        buttons.addView(cancel);
        buttons.addView(ok);
        card.addView(buttons, new LinearLayout.LayoutParams(-1, -2));

        dialog.setContentView(card);
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        }
        dialog.show();
        if (window != null) {
            window.setLayout(Math.min(page.dp(360),
                a.getResources().getDisplayMetrics().widthPixels - page.dp(40)), -2);
        }
    }

    private static android.graphics.drawable.GradientDrawable rounded(int color, int radius) {
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private static TextView button(SettingsPage page, String label, boolean bold) {
        TextView view = page.text(label, 16, bold, page.accent);
        view.setPadding(page.dp(14), page.dp(14), page.dp(10), page.dp(14));
        return view;
    }

    // Thanh giới hạn 50 MB đến 1 GB cho Canvas trực tuyến, và nút xoá tất cả.
    private static void cacheControls(SettingsPage page, LinearLayout group) {
        Activity a = page.activity;
        TextView label = new TextView(a);
        label.setTextColor(page.primary);
        label.setTextSize(16);
        int pad = Math.round(10 * a.getResources().getDisplayMetrics().density);
        label.setPadding(0, pad, 0, pad);
        group.addView(label);
        long[] used = {-1};
        SeekBar bar = new SeekBar(a);
        bar.setMax(19);
        bar.setProgress(Math.max(0, Math.min(19, CanvasCache.limitMb(a) / 50 - 1)));
        bar.setProgressTintList(ColorStateList.valueOf(page.accent));
        bar.setThumbTintList(ColorStateList.valueOf(page.accent));
        Runnable show = () -> {
            int mb = megabytes(bar.getProgress());
            label.setText(CanvasText.get(a, "limit") + ": " + (mb == 1024 ? "1 GB" : mb + " MB") + "\n"
                + CanvasText.get(a, "used") + ": "
                + (used[0] < 0 ? "…" : Formatter.formatShortFileSize(a, used[0])));
        };
        Runnable refresh = () -> new Thread(() -> {
            try {
                // A cache already over the limit is cut as soon as this page opens.
                CanvasCache.trim(a);
                long size = CanvasCache.onlineSize(a);
                a.runOnUiThread(() -> {
                    used[0] = size;
                    show.run();
                });
            } catch (Exception e) {
                android.util.Log.w("Canvas", "size failed", e);
            }
        }).start();
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int value, boolean fromUser) { show.run(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            // Chỉ áp dụng khi thả tay, để kéo lướt qua mức thấp không xoá mất file.
            @Override public void onStopTrackingTouch(SeekBar s) {
                preferences(a).edit().putInt("limit_mb", megabytes(s.getProgress())).apply();
                new Thread(() -> {
                    CanvasCache.trim(a);
                    refresh.run();
                }).start();
            }
        });
        group.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        page.addActionRow(group, CanvasText.get(a, "clear"), null, () -> clear(a, false, refresh));
        show.run();
        refresh.run();
    }

    private static int megabytes(int step) {
        return step >= 19 ? 1024 : (step + 1) * 50;
    }

    private static void clear(Activity a, boolean downloadedSongs, Runnable after) {
        new Thread(() -> {
            String message;
            try {
                long freed = CanvasCache.clear(a, downloadedSongs);
                message = CanvasText.get(a, "cleared") + " " + Formatter.formatShortFileSize(a, freed);
            } catch (Exception e) {
                android.util.Log.w("Canvas", "clear failed", e);
                message = CanvasText.get(a, "error") + e.getMessage();
            }
            String text = message;
            a.runOnUiThread(() -> Toast.makeText(a, text, Toast.LENGTH_SHORT).show());
            if (after != null) after.run();
        }).start();
    }

    // Cùng khoảng cách với các dòng công tắc của AW3090 Patches.
    private static void setRowEnabled(View row, boolean on) {
        row.setEnabled(on);
        row.setAlpha(on ? 1f : 0.4f);
        if (row instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) row;
            for (int i = 0; i < group.getChildCount(); i++) setRowEnabled(group.getChildAt(i), on);
            // Độ mờ chỉ đặt ở dòng ngoài cùng, tránh mờ chồng.
            for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).setAlpha(1f);
        }
    }

    private static View toggle(SettingsPage page, LinearLayout group, SharedPreferences p,
            String key, boolean fallback, String title, String summary) {
        if (group.getChildCount() > 0) {
            View line = new View(page.activity);
            line.setBackgroundColor(page.separator);
            group.addView(line, new LinearLayout.LayoutParams(-1, 1));
        }
        AppleToggle control = page.addSwitchRow(group, title, summary, p.getBoolean(key, fallback),
                value -> p.edit().putBoolean(key, value).apply());
        float density = page.activity.getResources().getDisplayMetrics().density;
        int vertical = Math.round(10 * density);
        View row = (View) control.getParent();
        row.setPadding(0, vertical, 0, vertical);
        row.setMinimumHeight(Math.round(52 * density));
        return row;
    }

    // Chỉ xoá cookie của Spotify, không đụng cookie của Apple Music.
    private static void logout() {
        CookieManager jar = CookieManager.getInstance();
        for (String site : new String[] {"https://open.spotify.com", "https://accounts.spotify.com"}) {
            String all = jar.getCookie(site);
            if (all == null) continue;
            for (String cookie : all.split(";")) {
                String gone = cookie.split("=")[0].trim() + "=; Max-Age=0; Path=/; Secure";
                jar.setCookie(site, gone);
                jar.setCookie(site, gone + "; Domain=.spotify.com");
            }
        }
        jar.flush();
        // Trình phát web của Spotify còn giữ dữ liệu phiên trong WebStorage.
        for (String site : new String[] {"https://open.spotify.com", "https://accounts.spotify.com"}) {
            android.webkit.WebStorage.getInstance().deleteOrigin(site);
        }
        SpotifyToken.clear();
    }
}
