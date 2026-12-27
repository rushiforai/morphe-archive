package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.app.Activity;
import cv.nguoiquanli.nqlpatches.extension.tuya.shared.AppRuntime;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import cv.nguoiquanli.nqlpatches.extension.tuya.shared.Features;

public final class OptionsActivity extends Activity {
    private boolean appDark, vi;
    private JSONObject themeColors;
    private LinearLayout page, restartBar;
    // Keep the process baseline across settings visits and Activity recreation.
    private static final java.util.Map<String, Boolean> initial = new java.util.HashMap<>();

    static boolean vietnamese(Context context) {
        return "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    static String title(Context c) {
        return vietnamese(c) ? "Tùy chỉnh bản vá" : "NQL Patches Options";
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        vi = vietnamese(this);
        appDark = readAppDark(this);
        themeColors = loadThemeColors();
        Features.attachBaseContext(getApplicationContext());
        ScrollView scroll = new ScrollView(this);
        LinearLayout screen = column();
        screen.setFitsSystemWindows(true);
        screen.setBackgroundColor(background());
        scroll.setBackgroundColor(background());
        getWindow().setStatusBarColor(background());
        getWindow().setNavigationBarColor(background());
        getWindow().getDecorView().setSystemUiVisibility(appDark ? 0 :
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        page = column();
        page.setPadding(dp(16),dp(12),dp(16),dp(36));
        scroll.addView(page);
        screen.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        restartBar = createRestartBar();
        screen.addView(restartBar);
        setContentView(screen);
        TextView back = text("‹    " + title(this), 21, foreground());
        back.setTypeface(null, Typeface.BOLD);
        back.setMinimumHeight(dp(52));
        back.setOnClickListener(v -> finish());
        page.addView(back);

        Intent inspect = new Intent(this, DeviceInfoActivity.class);
        if (inspect.resolveActivity(getPackageManager()) != null) {
            LinearLayout tools = group(vi ? "Công cụ thiết bị" : "Device tools");
            LinearLayout entry = row(tools);
            entry.addView(labels(vi ? "Thông tin thiết bị" : "Device Inspector",
                vi ? "Tìm thiết bị theo nhà và phòng, xem trạng thái, sao chép hoặc xuất thông tin đã chọn ra tệp JSON."
                   : "Find devices by home and room, check their status, copy details or export selected devices to JSON."),
                new LinearLayout.LayoutParams(0,-2,1));
            entry.addView(text("  ›",26,secondary()));
            entry.setOnClickListener(v -> startActivity(inspect));
        }

        String last = "";
        LinearLayout card = null;
        for (Features.Feature feature : Features.all()) {
            if (!last.equals(feature.section) || card == null) {
                last = feature.section;
                card = group(local(last));
            }
            LinearLayout entry = row(card);
            String label = local(feature.title);
            entry.addView(labels(label, local(feature.description)),new LinearLayout.LayoutParams(0,-2,1));
            Switch toggle = new Switch(this);
            toggle.setContentDescription(label);
            boolean saved = Features.saved(feature.id);
            if (feature.restart) initial.putIfAbsent(feature.id, saved);
            toggle.setChecked(saved);
            toggle.setOnCheckedChangeListener((button, checked) -> {
                Features.set(feature.id,checked);
                if (feature.restart) refreshRestartBar();
            });
            entry.addView(toggle);
            entry.setOnClickListener(v -> toggle.toggle());
        }
        refreshRestartBar();
    }

    private LinearLayout createRestartBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(cardColor());
        bar.setElevation(dp(6));
        bar.setPadding(dp(18), dp(12), dp(16), dp(12));
        bar.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        TextView message = text(vi ? "Khởi động lại Tuya để áp dụng thay đổi."
            : "Restart Tuya to apply your changes.", 14, foreground());
        message.setPadding(0, 0, dp(12), 0);
        bar.addView(message, new LinearLayout.LayoutParams(0, -2, 1));
        TextView restart = text(vi ? "Khởi động lại" : "Restart", 14, Color.BLACK);
        restart.setGravity(Gravity.CENTER);
        restart.setTypeface(null, Typeface.BOLD);
        restart.setMinHeight(dp(48));
        restart.setMaxWidth(getResources().getDisplayMetrics().widthPixels / 2);
        restart.setPadding(dp(16), dp(8), dp(16), dp(8));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(accentColor());
        pill.setCornerRadius(dp(24));
        restart.setBackground(pill);
        restart.setOnClickListener(v -> AppRuntime.restart(this));
        bar.addView(restart);
        return bar;
    }

    private void refreshRestartBar() {
        for (java.util.Map.Entry<String, Boolean> item : initial.entrySet()) {
            if (item.getValue() != Features.saved(item.getKey())) {
                restartBar.setVisibility(View.VISIBLE);
                return;
            }
        }
        restartBar.setVisibility(View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        if (appDark != readAppDark(this) || vi != vietnamese(this)) recreate();
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout group(String title) {
        TextView header = text(title,14,secondary());
        header.setPadding(dp(8),dp(22),0,dp(8));
        page.addView(header);
        LinearLayout card = column();
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor());
        bg.setCornerRadius(dp(16));
        card.setBackground(bg);
        page.addView(card);
        return card;
    }

    private LinearLayout row(LinearLayout parent) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16),dp(13),dp(16),dp(13));
        row.setMinimumHeight(dp(56));
        parent.addView(row);
        return row;
    }

    private LinearLayout labels(String title, String description) {
        LinearLayout labels = column();
        labels.setPadding(0,0,dp(8),0);
        labels.addView(text(title,16,foreground()));
        if (description != null && !description.isEmpty()) {
            TextView note = text(description,14,secondary());
            note.setPadding(0,dp(5),0,0);
            labels.addView(note);
        }
        return labels;
    }

    private TextView text(String label, int size, int color) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private String local(String s) {
        if (!vi || s == null) return s;
        switch (s) {
            case "Home": return "Trang chủ";
            case "Me": return "Tôi";
            case "Navigation bar": return "Thanh điều hướng";
            case "Appearance": return "Giao diện";
            case "Ads": return "Quảng cáo";
            case "Hide ads": return "Ẩn quảng cáo";
            case "Hide AI reminders": return "Ẩn thông báo giới thiệu AI";
            case "Hide Plus button": return "Ẩn nút Plus";
            case "Hide Recommended for you": return "Ẩn mục Đề xuất cho bạn";
            case "Hide AI ask bar": return "Ẩn thanh hỏi đáp AI";
            case "Hide Nearby Devices popup": return "Ẩn hộp thoại thiết bị ở gần";
            case "Hide Explore tab": return "Ẩn thẻ Khám phá";
            case "Hide tab labels": return "Ẩn tên các thẻ";
            case "Swipe between tabs": return "Vuốt để chuyển thẻ";
            case "Hide Rewards Hub": return "Ẩn trung tâm phần thưởng";
            case "Hide My Orders": return "Ẩn đơn hàng của tôi";
            case "Hide Tuya AI Web Version": return "Ẩn Tuya AI phiên bản web";
            case "Liquid Glass": return "Liquid Glass";
            case "Smart": return "Thông minh";
            case "Hide app creation": return "Ẩn tính năng tạo ứng dụng";
            case "Hide app templates, My apps and the Create app menu item.":
                return "Ẩn mẫu ứng dụng đề xuất, Ứng dụng của tôi và mục Tạo ứng dụng trong menu.";
            case "Dark Device Panels": return "Bảng điều khiển tối";
            case "Opens a device without asking for the nearby devices permission.":
                return "Mở bảng điều khiển mà không hiện yêu cầu quyền thiết bị ở gần.";
            case "Force dark on device control panels that have no dark mode. Applies when you open a panel, and only in dark mode.":
                return "Áp dụng nền tối khi mở bảng điều khiển chưa hỗ trợ giao diện tối, chỉ khi đang dùng chế độ tối.";
            default: return s;
        }
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private int id(String name, String type) { return getResources().getIdentifier(name, type, getPackageName()); }
    static boolean readAppDark(Context context) {
        try {
            Object value = Class.forName("com.thingclips.smart.home.theme.api.ThemeUtilKt")
                .getMethod("isDarkMode").invoke(null);
            if (value instanceof Boolean) return (Boolean) value;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }
    private boolean dark() { return appDark; }
    private JSONObject loadThemeColors() {
        try (InputStream input = getAssets().open("thingTheme/ui_theme_config.json");
             ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[2048];
            int read;
            while ((read = input.read(chunk)) != -1) bytes.write(chunk, 0, read);
            JSONObject config = new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            JSONObject mode = dark() ? config.optJSONObject("black_theme") : config;
            return mode == null ? null : mode.optJSONObject("colors");
        } catch (Exception ignored) {
            return null;
        }
    }
    private int themeColor(String key, int fallback) {
        if (themeColors != null) {
            String value = themeColors.optString(key, "");
            if (!value.isEmpty()) {
                try { return Color.parseColor(value); } catch (IllegalArgumentException ignored) { }
            }
        }
        return fallback;
    }
    private int foreground() { return dark() ? 0xfff2f2f2 : 0xff202124; }
    private int secondary() { return dark() ? 0xffb4b4b4 : 0xff61666c; }
    private int background() { return themeColor("B1", dark() ? Color.BLACK : 0xfff6f7fb); }
    private int cardColor() { return themeColor("B2", dark() ? 0xff1a1a1a : Color.WHITE); }
    private int surfaceColor() { return themeColor("B2", dark() ? 0xff1a1a1a : Color.WHITE); }
    private int accentColor() { return themeColor("M1", 0xffff5a28); }
    private int dividerColor() { return dark() ? 0xff555555 : 0xffdbdfe2; }
}
