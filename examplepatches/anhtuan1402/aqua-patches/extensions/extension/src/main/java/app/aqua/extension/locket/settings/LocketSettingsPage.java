package app.aqua.extension.locket.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.aqua.extension.glass.MaterialSwitch;
import app.aqua.extension.locket.camera.LocketCameraHud;
import app.aqua.extension.locket.camera.LocketFilmStyle;
import app.aqua.extension.locket.camera.LocketOverlayFrames;
import app.aqua.extension.locket.camera.LocketPhotobooth;
import app.aqua.extension.locket.shared.LocketMenuEntry;

/**
 * Material 3 Aqua Settings modal for Locket Widget 2.4.1.
 */
@SuppressWarnings("unused")
public final class LocketSettingsPage {

    private static final int BG = 0xFF111113;
    private static final int CARD = 0xFF1C1C20;
    private static final int STROKE = 0xFF2C2C32;
    private static final int GOLD = 0xFFFFB000;
    private static final int TEXT_PRIMARY = 0xFFF5F5F7;
    private static final int TEXT_SECONDARY = 0xFFA1A1AA;

    private static WeakReference<Dialog> dialogRef = new WeakReference<>(null);

    private LocketSettingsPage() { }

    private static final class SearchEntry {
        final View view;
        final String searchText;
        SearchEntry(View view, String searchText) {
            this.view = view;
            this.searchText = searchText.toLowerCase();
        }
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Dialog existing = dialogRef.get();
        if (existing != null && existing.isShowing()) {
            existing.dismiss();
        }

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));

        // Top Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(activity, 4), dp(activity, 8), dp(activity, 4), dp(activity, 12));

        TextView title = label(activity, "Aqua Settings", 22f, TEXT_PRIMARY, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topBar.addView(title, titleLp);

        TextView restartBtn = pillButton(activity, "Restart", 0xFF2A2416, GOLD);
        restartBtn.setOnClickListener(v -> restartApp(activity));
        topBar.addView(restartBtn);

        TextView closeBtn = pillButton(activity, "Close", CARD, TEXT_PRIMARY);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLp.leftMargin = dp(activity, 8);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        topBar.addView(closeBtn, closeLp);

        root.addView(topBar);

        // Search Bar
        EditText searchBox = new EditText(activity);
        searchBox.setHint("Tìm kiếm tính năng...");
        searchBox.setHintTextColor(TEXT_SECONDARY);
        searchBox.setTextColor(TEXT_PRIMARY);
        searchBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchBox.setSingleLine(true);
        searchBox.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 10));
        searchBox.setBackground(roundedRect(CARD, STROKE, dp(activity, 1), dp(activity, 12)));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.bottomMargin = dp(activity, 12);
        root.addView(searchBox, searchLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);

        final List<SearchEntry> entries = new ArrayList<>();

        // 1. Gold & Overlays
        if (LocketSettings.goldPatchRegistered()) {
            addSection(content, activity, "Locket Gold & Overlays", entries, card -> {
                addToggle(card, activity, "Unlock Locket Gold",
                    "Mở khóa Gold client (Themes, App Icons, Widget Frames, Camera Roll)",
                    LocketSettings.KEY_GOLD_UNLOCK, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Gold Badge UI",
                    "Hiển thị huy hiệu Gold trên hồ sơ của bạn",
                    LocketSettings.KEY_GOLD_BADGE, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Ẩn nút mua Gold",
                    "Ẩn nút đăng ký / nâng cấp Gold ở màn hình chính",
                    LocketSettings.KEY_HIDE_GOLD_BUTTON, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Mở khóa 18 Caption Overlays",
                    "Poll, Thời tiết, Vị trí, Nhạc, Streak, Cung hoàng đạo...",
                    LocketSettings.KEY_UNLOCK_ALL_OVERLAYS, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Mở khóa Catch Up & Share",
                    "Bật Catch Up và đầy đủ nền tảng chia sẻ",
                    LocketSettings.KEY_UNLOCK_CATCH_UP, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Icon Year of the Horse",
                    "Mở khóa biểu tượng app đặc biệt",
                    LocketSettings.KEY_YEAR_OF_HORSE_ICON, true, entries, null);
            });
        }

        // 2. Photobooth & Filters
        if (LocketSettings.photoboothPatchRegistered() || LocketSettings.cameraPatchRegistered()) {
            addSection(content, activity, "Photobooth & Bộ lọc màu (GLES2)", entries, card -> {
                if (LocketSettings.photoboothPatchRegistered()) {
                    addCycleRow(card, activity, "Chế độ Photobooth (iOS Style)",
                        "Chụp liên tiếp ngay trên viewfinder và ghép thành Collage",
                        () -> {
                            int c = LocketSettings.getPhotoboothCount();
                            return c == 0 ? "Tắt" : c + " ảnh";
                        },
                        () -> {
                            int[] vals = {0, 2, 3, 4, 6};
                            int cur = LocketSettings.getPhotoboothCount();
                            int next = vals[0];
                            for (int i = 0; i < vals.length; i++) {
                                if (vals[i] == cur) {
                                    next = vals[(i + 1) % vals.length];
                                    break;
                                }
                            }
                            LocketSettings.setPhotoboothCount(next);
                            LocketCameraHud.refreshHud(activity);
                        }, entries);
                    addDivider(card, activity);
                    addCycleRow(card, activity, "Bố cục ghép Photobooth",
                        "Tự động / Dải dọc (Strip) / Lưới (Grid)",
                        () -> {
                            int l = LocketSettings.getPhotoboothLayout();
                            return l == 1 ? "Dải dọc (Strip)" : l == 2 ? "Lưới (Grid)" : "Tự động";
                        },
                        () -> {
                            int next = (LocketSettings.getPhotoboothLayout() + 1) % 3;
                            LocketSettings.setInt(LocketSettings.KEY_PHOTOBOOTH_LAYOUT, next);
                        }, entries);
                    addDivider(card, activity);
                    addCycleRow(card, activity, "Khung Photobooth",
                        "Chọn mẫu khung trending cho ảnh ghép",
                        () -> LocketPhotobooth.themeFor(LocketSettings.getPhotoboothFrameColor()).label,
                        () -> {
                            LocketPhotobooth.FrameTheme[] themes = LocketPhotobooth.FRAME_THEMES;
                            String cur = LocketSettings.getPhotoboothFrameColor();
                            String next = themes[0].id;
                            for (int i = 0; i < themes.length; i++) {
                                if (themes[i].id.equals(cur)) {
                                    next = themes[(i + 1) % themes.length].id;
                                    break;
                                }
                            }
                            LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, next);
                        }, entries);
                    addDivider(card, activity);
                }
                if (LocketSettings.cameraPatchRegistered()) {
                    addCycleRow(card, activity, "Bộ lọc Camera (Film / Live GLES2)",
                        "Chọn preset màu hoặc hiệu ứng Fisheye",
                        () -> LocketFilmStyle.labelFor(LocketSettings.getFilmStyleId()),
                        () -> {
                            LocketFilmStyle.cyclePreset();
                            LocketCameraHud.refreshHud(activity);
                        }, entries);
                    addDivider(card, activity);
                    addCycleRow(card, activity, "Khung chụp ảnh Live (Idol / WebP)",
                        "Khung chụp cùng Idol, Capybara, Tạp chí, REC... hiển thị trực tiếp",
                        () -> LocketOverlayFrames.labelFor(LocketSettings.getCameraFrameId()),
                        () -> {
                            LocketOverlayFrames.cycleFrame(activity);
                            LocketCameraHud.refreshHud(activity);
                        }, entries);
                }
            });
        }

        // 3. Camera & Video
        if (LocketSettings.cameraPatchRegistered()) {
            addSection(content, activity, "Camera & Video", entries, card -> {
                addCycleRow(card, activity, "Thời lượng quay Video tối đa",
                    "Nâng giới hạn quay/upload video (khởi động lại app để áp dụng)",
                    () -> LocketSettings.getLongerVideoSec() + " giây",
                    () -> {
                        int cur = LocketSettings.getLongerVideoSec();
                        int next = cur == 15 ? 30 : cur == 30 ? 60 : 15;
                        LocketSettings.setInt(LocketSettings.KEY_LONGER_VIDEO_SEC, next);
                    }, entries);
                addDivider(card, activity);
                addToggle(card, activity, "Ảnh & Video chất lượng cao (1080p)",
                    "Tăng độ nét và tắt nén WebP thumbnail",
                    LocketSettings.KEY_HIGH_QUALITY_MEDIA, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Giữ nguyên ảnh thư viện (No Crop)",
                    "Đặt ảnh dọc/ngang lên nền mờ 1:1 thay vì cắt vuông",
                    LocketSettings.KEY_NO_CROP_PHOTO, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Nút hẹn giờ chụp (Timer)",
                    "Hiện nút đếm ngược 3s/5s/10s trên viewfinder",
                    LocketSettings.KEY_CAMERA_TIMER, true, entries,
                    v -> LocketCameraHud.refreshHud(activity));
                addDivider(card, activity);
                addToggle(card, activity, "Lưới căn khung 3×3 (Grid)",
                    "Vẽ đường lưới 1/3 trên màn hình chụp",
                    LocketSettings.KEY_GRID_OVERLAY, false, entries,
                    v -> LocketCameraHud.refreshHud(activity));
                addDivider(card, activity);
                addToggle(card, activity, "Thanh chọn Zoom nhanh (0.5× - 5×)",
                    "Bật nút đổi tiêu cự nhanh và mở khóa góc rộng",
                    LocketSettings.KEY_ZOOM_PICKER, true, entries,
                    v -> LocketCameraHud.refreshHud(activity));
                addDivider(card, activity);
                addToggle(card, activity, "Mở khóa Camera góc siêu rộng (0.5×)",
                    "Bật ống kính Ultrawide 0.5× của Locket (khởi động lại app để áp dụng)",
                    LocketSettings.KEY_ULTRAWIDE_CAMERA, true, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Dùng phím Âm lượng để Zoom",
                    "Nhấn Tăng/Giảm âm lượng để phóng to/thu nhỏ",
                    LocketSettings.KEY_VOLUME_ZOOM, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Tắt tiếng màn trập (Silent Shutter)",
                    "Tắt âm thanh chụp ảnh của hệ thống",
                    LocketSettings.KEY_SILENT_SHUTTER, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Tắt rung phản hồi (Disable Haptics)",
                    "Tắt rung khi bấm chụp hoặc thao tác",
                    LocketSettings.KEY_DISABLE_HAPTICS, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Gỡ lật gương Selfie (Unmirror)",
                    "Giữ đúng chiều thật khi chụp camera trước",
                    LocketSettings.KEY_UNMIRROR_SELFIE, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Mở mặc định Camera sau",
                    "Mở app vào thẳng camera sau thay vì selfie",
                    LocketSettings.KEY_DEFAULT_BACK_CAMERA, false, entries, null);
                addDivider(card, activity);
                addToggle(card, activity, "Tăng sáng màn hình khi Selfie",
                    "Tự nâng độ sáng màn hình ở màn hình chụp",
                    LocketSettings.KEY_BRIGHTNESS_BOOST, false, entries,
                    v -> LocketCameraHud.refreshHud(activity));
            });
        }

        // 4. Ad-Free & Privacy
        if (LocketSettings.adsPatchRegistered() || LocketSettings.privacyPatchRegistered()) {
            addSection(content, activity, "Chặn quảng cáo & Quyền riêng tư", entries, card -> {
                if (LocketSettings.adsPatchRegistered()) {
                    addToggle(card, activity, "Chặn quảng cáo History",
                        "Tắt quảng cáo Nimbus / AppLovin trong lịch sử ảnh",
                        LocketSettings.KEY_DISABLE_HISTORY_ADS, true, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Ẩn popup & gợi ý dư thừa",
                        "Ẩn lời mời đánh giá, referral, tooltip",
                        LocketSettings.KEY_HIDE_UPSELL_CLUTTER, true, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Tắt Sentry / Telemetry",
                        "Ngăn gửi dữ liệu chẩn đoán nền",
                        LocketSettings.KEY_DISABLE_TELEMETRY, true, entries, null);
                    if (LocketSettings.privacyPatchRegistered()) {
                        addDivider(card, activity);
                    }
                }
                if (LocketSettings.privacyPatchRegistered()) {
                    addToggle(card, activity, "Bảo vệ chống chụp màn hình (FLAG_SECURE)",
                        "Ngăn chụp màn hình và ẩn nội dung ở màn hình đa nhiệm",
                        LocketSettings.KEY_SCREENSHOT_PRIVACY, false, entries,
                        v -> LocketMenuEntry.applyWindowPrivacy(activity));
                    addDivider(card, activity);
                    addToggle(card, activity, "Xóa EXIF / Vị trí ảnh (Exif Scrubber)",
                        "Xóa metadata GPS và thông tin thiết bị trước khi gửi",
                        LocketSettings.KEY_SCRUB_EXIF, false, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Xóa Watermark khi chia sẻ",
                        "Ẩn logo Locket khi xuất ảnh/video Rewind",
                        LocketSettings.KEY_REMOVE_SHARE_WATERMARK, true, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Chế độ ẩn danh (Ghost View)",
                        "Xem Moment/Chat không gửi trạng thái đã xem",
                        LocketSettings.KEY_GHOST_VIEW, false, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Giữ Locket đã xóa (Keep Deleted)",
                        "Không xóa Locket khỏi lịch sử cục bộ khi bạn bè gỡ",
                        LocketSettings.KEY_KEEP_DELETED_LOCKETS, false, entries, null);
                    addDivider(card, activity);
                    addToggle(card, activity, "Khóa app bằng Sinh trắc học",
                        "Yêu cầu vân tay/khuôn mặt khi mở Locket",
                        LocketSettings.KEY_BIOMETRIC_LOCK, false, entries, null);
                }
            });
        }

        // 5. Backup / Restore / Info
        addSection(content, activity, "Quản lý & Thông tin", entries, card -> {
            addActionRow(card, activity, "Sao lưu cấu hình (Copy JSON)",
                "Chép toàn bộ cài đặt Aqua Settings vào bộ nhớ tạm",
                () -> {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("aqua_locket_settings", LocketSettings.exportJson()));
                        Toast.makeText(activity, "Đã chép JSON sao lưu!", Toast.LENGTH_SHORT).show();
                    }
                }, entries);
            addDivider(card, activity);
            addActionRow(card, activity, "Khôi phục cấu hình (Paste JSON)",
                "Nhập cấu hình từ JSON đã sao lưu",
                () -> showRestoreDialog(activity, dialog), entries);
            addDivider(card, activity);
            addActionRow(card, activity, "Đặt lại mặc định (Reset)",
                "Xóa toàn bộ tùy chỉnh về mặc định",
                () -> {
                    LocketSettings.resetAll();
                    Toast.makeText(activity, "Đã đặt lại cài đặt!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    show(activity);
                }, entries);
            addDivider(card, activity);
            addInfoRow(card, activity, "Phiên bản Locket tương thích", "2.4.1 (676) • Native Kotlin/Compose", entries);
        });

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s == null ? "" : s.toString().trim().toLowerCase();
                for (SearchEntry e : entries) {
                    e.view.setVisibility(q.isEmpty() || e.searchText.contains(q) ? View.VISIBLE : View.GONE);
                }
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        dialog.setContentView(root);
        dialogRef = new WeakReference<>(dialog);
        dialog.show();
    }

    private interface CardBuilder {
        void build(LinearLayout card);
    }

    private interface ToggleCallback {
        void onChanged(boolean enabled);
    }

    private interface ValueSupplier {
        String get();
    }

    private static void addSection(
        LinearLayout parent,
        Context ctx,
        String title,
        List<SearchEntry> entries,
        CardBuilder builder
    ) {
        TextView header = label(ctx, title, 13f, GOLD, true);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = dp(ctx, 12);
        hLp.bottomMargin = dp(ctx, 6);
        hLp.leftMargin = dp(ctx, 4);
        parent.addView(header, hLp);

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(CARD, STROKE, Math.max(1, dp(ctx, 1) / 2), dp(ctx, 16)));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.bottomMargin = dp(ctx, 6);
        builder.build(card);
        parent.addView(card, cLp);
    }

    private static void addToggle(
        LinearLayout card,
        Context ctx,
        String title,
        String subtitle,
        String key,
        boolean def,
        List<SearchEntry> entries,
        ToggleCallback cb
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.addView(label(ctx, title, 15f, TEXT_PRIMARY, false));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = label(ctx, subtitle, 12f, TEXT_SECONDARY, false);
            sub.setPadding(0, dp(ctx, 2), 0, 0);
            textCol.addView(sub);
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        MaterialSwitch sw = new MaterialSwitch(ctx, true, GOLD);
        sw.setChecked(LocketSettings.getBool(key, def));
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            LocketSettings.setBool(key, isChecked);
            if (cb != null) cb.onChanged(isChecked);
        });
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        row.addView(sw);

        card.addView(row);
        entries.add(new SearchEntry(row, title + " " + (subtitle == null ? "" : subtitle)));
    }

    private static void addCycleRow(
        LinearLayout card,
        Context ctx,
        String title,
        String subtitle,
        ValueSupplier valueSupplier,
        Runnable onClick,
        List<SearchEntry> entries
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.addView(label(ctx, title, 15f, TEXT_PRIMARY, false));
        if (subtitle != null) {
            TextView sub = label(ctx, subtitle, 12f, TEXT_SECONDARY, false);
            sub.setPadding(0, dp(ctx, 2), 0, 0);
            textCol.addView(sub);
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = pillButton(ctx, valueSupplier.get(), 0xFF2A2416, GOLD);
        row.addView(badge);

        row.setOnClickListener(v -> {
            onClick.run();
            badge.setText(valueSupplier.get());
        });

        card.addView(row);
        entries.add(new SearchEntry(row, title + " " + (subtitle == null ? "" : subtitle)));
    }

    private static void addActionRow(
        LinearLayout card,
        Context ctx,
        String title,
        String subtitle,
        Runnable onClick,
        List<SearchEntry> entries
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        row.addView(label(ctx, title, 15f, GOLD, true));
        if (subtitle != null) {
            TextView sub = label(ctx, subtitle, 12f, TEXT_SECONDARY, false);
            sub.setPadding(0, dp(ctx, 2), 0, 0);
            row.addView(sub);
        }
        row.setOnClickListener(v -> onClick.run());
        card.addView(row);
        entries.add(new SearchEntry(row, title + " " + (subtitle == null ? "" : subtitle)));
    }

    private static void addInfoRow(
        LinearLayout card,
        Context ctx,
        String title,
        String value,
        List<SearchEntry> entries
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        row.addView(label(ctx, title, 14f, TEXT_PRIMARY, false));
        TextView val = label(ctx, value, 12f, TEXT_SECONDARY, false);
        val.setPadding(0, dp(ctx, 2), 0, 0);
        row.addView(val);
        card.addView(row);
        entries.add(new SearchEntry(row, title + " " + value));
    }

    private static void addDivider(LinearLayout card, Context ctx) {
        View div = new View(ctx);
        div.setBackgroundColor(STROKE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(ctx, 14);
        lp.rightMargin = dp(ctx, 14);
        card.addView(div, lp);
    }

    private static void showRestoreDialog(Activity activity, Dialog parentDialog) {
        EditText input = new EditText(activity);
        input.setHint("Dán JSON cấu hình vào đây...");
        new AlertDialog.Builder(activity)
            .setTitle("Khôi phục cấu hình")
            .setView(input)
            .setPositiveButton("Khôi phục", (d, w) -> {
                if (LocketSettings.importJson(input.getText().toString())) {
                    Toast.makeText(activity, "Khôi phục thành công!", Toast.LENGTH_SHORT).show();
                    parentDialog.dismiss();
                    show(activity);
                } else {
                    Toast.makeText(activity, "JSON không hợp lệ!", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private static void restartApp(Activity activity) {
        Intent i = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(i);
            Runtime.getRuntime().exit(0);
        }
    }

    private static TextView label(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView pillButton(Context ctx, String text, int bg, int fg) {
        TextView tv = label(ctx, text, 13f, fg, true);
        tv.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 12), dp(ctx, 6));
        tv.setBackground(roundedRect(bg, 0, 0, dp(ctx, 999)));
        return tv;
    }

    private static GradientDrawable roundedRect(int fill, int stroke, int strokePx, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) d.setStroke(strokePx, stroke);
        return d;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
