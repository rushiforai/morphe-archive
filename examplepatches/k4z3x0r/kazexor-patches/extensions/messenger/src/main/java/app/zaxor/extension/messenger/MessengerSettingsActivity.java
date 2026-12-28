// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Settings screen for the Messenger patches, opened from its own launcher icon. */
public final class MessengerSettingsActivity extends Activity {
    private static final int PICK_SOUND = 1;
    private static final String ALLOW_READ = "allowread";
    private static final String[][] ROWS = {
        {MessengerSettings.PLAIN_SEARCH, "Ô tìm kiếm không có Meta AI", "Đổi chữ gợi ý \"Hỏi Meta AI hoặc tìm kiếm\" về chữ mặc định."},
        {MessengerSettings.OFFLINE, "Hiện offline", "Không hiện đang hoạt động. Có thể trễ một số thông báo. Áp dụng sau khi mở lại Messenger."},
        {MessengerSettings.READ_RECEIPTS, "Ẩn trạng thái đã đọc", "Mở chat không tự đánh dấu đã đọc, người gửi không thấy Seen."},
        {MessengerSettings.LANDSCAPE, "Cho phép xoay ngang", "Bỏ khóa dọc để màn hình xoay theo máy."},
        {MessengerSettings.TYPING, "Không báo đang nhập", "Người khác không thấy bạn đang gõ."},
        {MessengerSettings.TAB_BAR, "Ẩn thanh tab dưới", "Ẩn Chats, People, Meta AI, Thông báo, Menu."},
        {MessengerSettings.STORIES, "Ẩn hàng stories", "Ẩn stories và ghi chú ở đầu danh sách chat."},
        {MessengerSettings.FACEBOOK_BUTTON, "Ẩn nút Facebook", "Ẩn nút Facebook trên thanh đầu."},
        {MessengerSettings.INBOX_SUBTABS, "Ẩn tab con hộp thư", "Ẩn hàng tab con phía trên danh sách chat."},
        {MessengerSettings.INBOX_PROMOTIONS, "Ẩn quảng bá trong danh sách chat", "Ẩn thẻ gợi ý và quảng bá."},
        {"ads", "Ẩn quảng cáo và quảng bá", "Quảng cáo doanh nghiệp, tin tiếp thị, banner quảng bá. Mở lại Messenger để áp dụng."},
        {"metaai", "Ẩn Meta AI", "Nút nổi, nút thanh trên, tab và mục menu Meta AI."},
        {"aistickers", "Ẩn sticker AI", "Tab sticker tạo bằng AI và hàng gợi ý."},
        {"clutter", "Ẩn lời mời và gợi ý", "Gợi ý kết bạn, banner nâng cấp, nhắc sự kiện, gợi ý trả lời."},
        {"extratabs", "Ẩn tab Danh bạ và Thông báo", "Mở lại Messenger để áp dụng."},
        {MessengerFeatures.ANONYMOUS_STORIES, "Xem story ẩn danh", "Người đăng không thấy bạn đã xem."},
        {MessengerFeatures.HOLD_STORIES, "Dừng ở cuối story", "Story không tự chuyển sang mục kế."},
        {MessengerScreen.SCREENSHOTS, "Cho chụp màn hình", "Gỡ cờ bảo mật cửa sổ. Mở lại màn hình để áp dụng."},
        {MessengerScreen.DETECTION, "Chặn phát hiện chụp màn hình", "Người kia không được báo khi bạn chụp hoặc quay."},
        {MessengerMedia.NO_UPDATES, "Chặn nhắc cập nhật", "Không mở màn cập nhật trong app."},
        {MessengerLinks.KEY, "Mở link bằng trình duyệt", "Gỡ lớp chuyển hướng và tham số theo dõi."},
        {MessengerMedia.HD_PHOTOS, "Ảnh chất lượng cao nhất", "Tệp tải lên lớn hơn."},
        {MessengerMedia.SAVE_VOICE, "Lưu tin thoại đã nghe", "Chép vào Music/Messenger voice."},
        {"instants", "Ẩn Instants", "Nút, thông báo và mục Instants."},
        {"games", "Ẩn trò chơi", "Lối vào trò chơi trong chat và danh sách."},
        {"storycards", "Ẩn thẻ chen giữa story", "Thẻ kết bạn và đang hoạt động trong trình xem story."},
        {"friendcards", "Ẩn thẻ kết bạn", "Lời mời và gợi ý kết bạn."},
        {"qrcode", "Ẩn mã QR", "Nút và mục mã QR."},
        {"newmessage", "Ẩn nút tin nhắn mới", "Ẩn nút soạn tin trên thanh đầu."},
        {MessengerWindow.STATUS_BAR, "Ẩn thanh trạng thái", "Vuốt từ mép trên để xem tạm."},
        {MessengerWindow.REFRESH_RATE, "Tần số quét cao nhất", "Tốn pin hơn."},
        {MessengerNotifications.LOG, "Nhật ký tin nhắn", "Lưu chữ của tin đã báo, còn lại sau khi thu hồi. Chạm vào đây để xem, chia sẻ, xoá."},
        {MessengerNotifications.QUIET, "Chế độ yên lặng", "Thông báo tin nhắn không kêu, không rung."},
        {MessengerNotifications.OPEN_LIST, "Mở danh sách chat từ thông báo", "Chạm thông báo không vào thẳng đoạn chat."},
        {MessengerSystem.BLUR, "Làm mờ sau menu", "Android 12 trở lên."},
        {MessengerSystem.APP_LIST, "Giấu danh sách ứng dụng", "Chỉ cho thấy app hệ thống và app của Meta."},
        {"markreaditem", "Ẩn mục Đánh dấu đã đọc", "Ẩn trong menu nhấn giữ đoạn chat."},
        {MessengerStories.KEY, "Tự lưu story đã xem", "Lưu vào Pictures/Messenger stories."},
        {"callbuttons", "Ẩn nút gọi video", "Tránh bấm gọi nhầm trong đoạn chat."},
        {"avatarstickers", "Ẩn sticker avatar", "Tab và hàng gợi ý sticker avatar."},
        {"quickreaction", "Ẩn nút thả nhanh", "Nút like cạnh ô nhập."},
        {"menuitems", "Ẩn bớt mục trong thông tin chat", "Tuỳ chỉnh, Thêm bạn, Khoảnh khắc."},
        {"communitysuggest", "Ẩn gợi ý chat cộng đồng", "Danh sách đoạn chat được gợi ý."},
        {MessengerNotifications.AUTO_REPLY, "Tự trả lời", "Chạm để nhập câu trả lời. Để trống là không gửi gì."},
        {MessengerNotifications.CUSTOM_SOUND, "Âm báo tin nhắn riêng", "Chạm để chọn âm."},
        {MessengerNotifications.QUIET_GROUPS, "Tắt tiếng chat nhóm", "Thông báo nhóm không kêu."},
        {MessengerNotifications.HIDE_WORDS, "Ẩn thông báo theo từ", "Chạm để nhập từ, cách nhau bằng dấu phẩy."},
        {MessengerChat.UNSENT, "Xem tin đã thu hồi", "Chỉ với tin đã hiện trong đoạn chat trước khi bị thu hồi. Lưu chữ trên máy, không mã hoá."},
        {MessengerChat.LOCKED, "Khoá đoạn chat", "Chạm để khoá đoạn chat vừa mở hoặc bỏ khoá. Thông báo vẫn hiện nội dung."},
        {ALLOW_READ, "Đánh dấu đã đọc", "Chạm, rồi mở đoạn chat trong 60 giây để gửi Seen."},
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        MessengerSettings.init(this);
        // The host theme's title bar draws over edge-to-edge content; this screen has its own heading.
        if (getActionBar() != null) getActionBar().hide();
        getWindow().getDecorView().setBackgroundColor(Color.parseColor("#121212"));
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        list.setPadding(pad, dp(48), pad, pad);
        list.addView(text("Messenger Patches", 22, Color.WHITE, true));
        list.addView(text("Thay đổi áp dụng cho các màn hình mở sau đó. Nếu chưa thấy, mở lại Messenger.", 13, Color.LTGRAY, false));
        for (String[] row : ROWS) list.addView(row(row[0], row[1], row[2]));
        list.addView(text("Không đổi được ở đây (đã gắn lúc vá): quyền, quảng cáo và các tweak manifest. Muốn đổi, vá lại APK.", 12, Color.GRAY, false));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        setContentView(scroll);
    }

    private View row(String key, String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 16, Color.WHITE, false));
        labels.addView(text(summary, 12, Color.GRAY, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (MessengerNotifications.LOG.equals(key)) labels.setOnClickListener(view -> showLog());
        if (MessengerNotifications.AUTO_REPLY.equals(key)) {
            labels.setOnClickListener(view -> ask(title, MessengerNotifications.REPLY_TEXT));
        }
        if (MessengerNotifications.HIDE_WORDS.equals(key)) {
            labels.setOnClickListener(view -> ask(title, MessengerNotifications.WORD_LIST));
        }
        if (MessengerNotifications.CUSTOM_SOUND.equals(key)) labels.setOnClickListener(view -> pickSound());
        // These two are actions, not switches.
        if (MessengerChat.LOCKED.equals(key)) {
            labels.setOnClickListener(view -> MessengerChat.authenticate(this, this::editLocks, () -> {}));
            return row;
        }
        if (ALLOW_READ.equals(key)) {
            labels.setOnClickListener(view -> {
                MessengerChat.allowRead();
                Toast.makeText(this, "Mở đoạn chat trong 60 giây để gửi Seen.", Toast.LENGTH_LONG).show();
            });
            return row;
        }
        Switch toggle = new Switch(this);
        toggle.setChecked(MessengerSettings.on(key));
        toggle.setOnCheckedChangeListener((button, checked) -> MessengerSettings.set(key, checked));
        row.addView(toggle);
        return row;
    }

    private void editLocks() {
        new AlertDialog.Builder(this)
                .setTitle("Khoá đoạn chat")
                .setMessage("Đang khoá " + MessengerChat.locked().size() + " đoạn chat.")
                .setPositiveButton("Khoá chat vừa mở", (dialog, which) -> MessengerChat.lockLast())
                .setNeutralButton("Bỏ khoá tất cả", (dialog, which) -> MessengerChat.unlockAll())
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void ask(String title, String key) {
        EditText input = new EditText(this);
        input.setText(MessengerSettings.text(key));
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setPositiveButton("Lưu", (dialog, which) -> MessengerSettings.setText(key, input.getText().toString()))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void pickSound() {
        startActivityForResult(new Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION), PICK_SOUND);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_SOUND || result != RESULT_OK || data == null) return;
        Uri picked = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        MessengerSettings.setText(MessengerNotifications.SOUND_URI, picked == null ? "" : picked.toString());
    }

    private void showLog() {
        java.util.List<String> lines = new java.util.ArrayList<>(MessengerLog.read(this));
        java.util.Collections.reverse(lines);
        String body = lines.isEmpty() ? "Chưa có tin nào." : String.join("\n\n", lines);
        new AlertDialog.Builder(this)
                .setTitle("Nhật ký tin nhắn")
                .setMessage(body)
                .setPositiveButton("Đóng", null)
                .setNeutralButton("Chia sẻ", (dialog, which) -> startActivity(Intent.createChooser(
                        new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body), null)))
                .setNegativeButton("Xoá", (dialog, which) -> MessengerLog.clear(this))
                .show();
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
