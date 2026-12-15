package app.dan.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Process;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Settings screen opened from the launcher shortcut "Cài đặt patch".
 * Built in code because extensions cannot ship layout resources.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchSettingsActivity extends Activity {
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = PatchSettings.prefs(this);
        setTitle("Cài đặt patch");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        root.addView(header("Quảng cáo"));
        root.addView(toggle(PatchSettings.KEY_HIDE_ADS, true,
                "Ẩn quảng cáo",
                "Banner, quảng cáo toàn màn hình và tin quảng cáo trong danh sách."));
        root.addView(toggle(PatchSettings.KEY_SKIP_ADS_INIT, true,
                "Không khởi tạo SDK quảng cáo",
                "Mở app nhanh hơn. Cần bật Ẩn quảng cáo."));

        root.addView(toggle(PatchSettings.KEY_HIDE_FLOATING, true,
                "Ẩn nút nổi",
                "Điểm danh nhận quà, Việc làm."));

        root.addView(header("Hiệu năng"));
        root.addView(toggle(PatchSettings.KEY_NO_FEED_AUTOPLAY, true,
                "Tắt tự phát video ở trang chủ",
                "Vẫn phát khi mở chi tiết tin."));

        root.addView(header("Tin đã xem"));
        root.addView(toggle(PatchSettings.KEY_HIDE_VIEWED, true,
                "Ẩn tin đã xem",
                "Không gợi ý lại tin đã xem ở mục Dành cho bạn."));
        root.addView(toggle(PatchSettings.KEY_RECORD_OPENED, true,
                "Ghi nhớ tin đã mở",
                "Khi mở chi tiết tin."));
        root.addView(toggle(PatchSettings.KEY_RECORD_SEEN, false,
                "Ghi nhớ cả tin đã lướt qua",
                "Tin đã hiện trên màn hình cũng tính là đã xem."));
        Button clearViewed = new Button(this);
        updateClearLabel(clearViewed);
        clearViewed.setOnClickListener(v -> {
            ViewedAds.clear();
            clearViewed.setText("Đã xoá lịch sử tin đã xem");
        });
        root.addView(clearViewed, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header("Quyền riêng tư"));
        root.addView(toggle(PatchSettings.KEY_NO_TELEMETRY, true,
                "Chặn telemetry",
                "Không gửi dữ liệu phân tích và marketing."));
        root.addView(toggle(PatchSettings.KEY_CLEAN_SHARE_LINKS, true,
                "Link chia sẻ sạch",
                "Bỏ tham số theo dõi khi chia sẻ hoặc sao chép link."));
        root.addView(toggle(PatchSettings.KEY_NO_CRASH_REPORTS, true,
                "Không gửi báo cáo crash",
                "Tắt Crashlytics."));

        root.addView(header("Thanh điều hướng"));
        root.addView(bottomNavSection());

        root.addView(header("Giao diện tối"));
        root.addView(darkModeGroup());

        TextView note = new TextView(this);
        note.setText("Một số thay đổi cần khởi động lại app.");
        note.setPadding(0, dp(16), 0, dp(8));
        root.addView(note);

        Button restart = new Button(this);
        restart.setText("Khởi động lại");
        restart.setOnClickListener(v -> restartApp());
        root.addView(restart, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header("Ủng hộ"));
        Button donateButton = new Button(this);
        donateButton.setText("Ủng hộ tác giả qua VietQR");
        donateButton.setOnClickListener(v -> showDonateDialog());
        root.addView(donateButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private TextView header(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        view.setPadding(0, dp(16), 0, dp(4));
        return view;
    }

    private LinearLayout toggle(String key, boolean def, String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        Switch sw = new Switch(this);
        sw.setText(title);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sw.setChecked(prefs.getBoolean(key, def));
        sw.setOnCheckedChangeListener((b, checked) -> prefs.edit().putBoolean(key, checked).apply());
        row.addView(sw);

        TextView sub = new TextView(this);
        sub.setText(summary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setAlpha(0.7f);
        row.addView(sub);
        return row;
    }

    private LinearLayout bottomNavSection() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        java.util.Set<String> seen = prefs.getStringSet(BottomNavFilter.KEY_SEEN_TABS, java.util.Collections.emptySet());
        if (seen.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Mở app một lần để tải danh sách tab.");
            box.addView(empty);
            return box;
        }
        java.util.List<String> sorted = new java.util.ArrayList<>(seen);
        java.util.Collections.sort(sorted);
        for (String entry : sorted) {
            int sep = entry.indexOf('|');
            String key = sep < 0 ? entry : entry.substring(0, sep);
            String label = sep < 0 ? entry : entry.substring(sep + 1);
            Switch sw = new Switch(this);
            sw.setText(label);
            boolean isHome = "home".equals(key);
            java.util.Set<String> hidden = prefs.getStringSet(BottomNavFilter.KEY_HIDDEN_TABS, java.util.Collections.emptySet());
            sw.setChecked(!hidden.contains(key));
            sw.setEnabled(!isHome); // the app requires the Home tab
            sw.setOnCheckedChangeListener((b, show) -> {
                java.util.Set<String> next = new java.util.HashSet<>(
                        prefs.getStringSet(BottomNavFilter.KEY_HIDDEN_TABS, java.util.Collections.emptySet()));
                if (show) next.remove(key); else next.add(key);
                prefs.edit().putStringSet(BottomNavFilter.KEY_HIDDEN_TABS, next).apply();
            });
            box.addView(sw);
        }
        TextView hint = new TextView(this);
        hint.setText("Trang chủ luôn hiện.");
        hint.setAlpha(0.7f);
        box.addView(hint);
        return box;
    }

    private RadioGroup darkModeGroup() {
        RadioGroup group = new RadioGroup(this);
        String[] labels = {"Luôn sáng", "Theo hệ thống", "Luôn tối"};
        int current = PatchSettings.darkMode();
        for (int i = 0; i < labels.length; i++) {
            RadioButton button = new RadioButton(this);
            button.setId(1000 + i);
            button.setText(labels[i]);
            button.setGravity(Gravity.CENTER_VERTICAL);
            group.addView(button);
            if (i == current) button.setChecked(true);
        }
        group.setOnCheckedChangeListener((g, checkedId) -> {
            prefs.edit().putInt(PatchSettings.KEY_DARK_MODE, checkedId - 1000).apply();
            PatchSettings.applyDarkMode();
        });
        return group;
    }

    private void updateClearLabel(Button button) {
        button.setText("Xoá lịch sử tin đã xem");
        new Thread(() -> {
            int n = ViewedAds.size();
            runOnUiThread(() -> button.setText("Xoá lịch sử tin đã xem (" + n + " tin)"));
        }).start();
    }

    // VietQR (Napas 247) for the donation account, stored as a 1-bit PNG with one pixel per
    // module so it can live in the extension without resources. Scaled up with filtering off.
    private static final String DONATE_QR_PNG = "iVBORw0KGgoAAAANSUhEUgAAAC0AAAAtAQAAAAASYd83AAABKklEQVR42n3QTSiDcRwH8O/v9/y31aZkqadnFy3bSt4O2gEpuYwI5eZmLY67Ti5PcZMsFyW1Qi5yUSQuykGMm1prcrCplfDshef/4Nnj7OL0uX/IAQCLAQD4i6iER8tLp+y5fNrLgO3FpLcKBtIegOGKlnSQ+dx6t6MJq38YLxocOz7lSFEpBY6PrmAOxVxnkq2YX0+BPl0HoeK4cCYfZ7JZdhdHEhsQdqDzY2sV9bfXzYJkO9PuXQPJ8/u5lSZW0pGTAlCLWxPzEkb+Rq1JRafwd6MNX2MV375kWugyciBrXctn+9ColgO5FOSyv5CU/GNErxO68DVP292SnLp/91aQ0fMeigTJLOlCZdRnB1VOMUzl8AIMx+po0cl80NyKQkawdyC+Tf/0/AL72XUuBPzolgAAAABJRU5ErkJggg==";
    private static final String DONATE_BANK = "MB Bank";
    private static final String DONATE_HOLDER = "LE HAI DANG";
    private static final String DONATE_ACCOUNT = "0497615789999";

    private void showDonateDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(8));

        try {
            byte[] png = Base64.decode(DONATE_QR_PNG, Base64.DEFAULT);
            Bitmap qr = BitmapFactory.decodeByteArray(png, 0, png.length);
            int size = dp(240);
            Bitmap scaled = Bitmap.createScaledBitmap(qr, size, size, false);
            ImageView image = new ImageView(this);
            image.setImageBitmap(scaled);
            image.setBackgroundColor(Color.WHITE);
            box.addView(image, new LinearLayout.LayoutParams(size, size));
        } catch (Throwable ignored) {
            // Fall back to the account details below.
        }

        TextView info = new TextView(this);
        info.setText("Quét bằng app ngân hàng (VietQR)\n\n"
                + DONATE_HOLDER + "\n" + DONATE_BANK + " · " + DONATE_ACCOUNT + "");
        info.setGravity(Gravity.CENTER_HORIZONTAL);
        info.setTextIsSelectable(true);
        info.setPadding(0, dp(12), 0, 0);
        box.addView(info);

        new AlertDialog.Builder(this)
                .setTitle("Ủng hộ tác giả")
                .setView(box)
                .setPositiveButton("Sao chép số TK", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("account", DONATE_ACCOUNT));
                        Toast.makeText(this, "Đã sao chép số tài khoản", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(launch);
        }
        finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }
}
