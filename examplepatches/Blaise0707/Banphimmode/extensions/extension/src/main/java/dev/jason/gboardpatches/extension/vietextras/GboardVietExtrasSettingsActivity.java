package dev.jason.gboardpatches.extension.vietextras;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntConsumer;

import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettings;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettings;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSupport;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Settings for the features in this package. */
public final class GboardVietExtrasSettingsActivity extends Activity {
    private static final int REQUEST_SAVE = 1;
    private static final int REQUEST_LOAD = 2;

    private LinearLayout screen;
    private LinearLayout page;
    private KeyboardTheme theme;
    private SharedPreferences prefs;
    private EditText shortcuts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Gboard Việt+");
        prefs = ExtrasSettings.prefs(this);
        theme = KeyboardTheme.current(this);
        screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setPadding(dp(16), dp(4), dp(16), dp(24));
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(theme.background);
        scroll.addView(screen);
        setContentView(scroll);

        addTyping();
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SWIPE)) addSwipe();
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHORTCUTS)) {
            addMemory();
            addShortcuts();
        }
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_STICKERS)) addStickers();
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHAKE)) {
            heading("Lắc để hoàn tác");
            toggle("Bật khi bàn phím đang mở", ExtrasSettings.KEY_SHAKE, true);
        }

        addBackup();

        heading("Thử tại đây");
        EditText test = new EditText(this);
        test.setHint("Gõ thử dduwojc, bawngggg, vuốt thử nhuw, nguowif...");
        test.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        style(test);
        page.addView(test);
        note("");
        button("Chép thông tin kiểm tra", v -> {
            getSystemService(ClipboardManager.class).setPrimaryClip(
                    ClipData.newPlainText("Gboard Việt+", Diagnostics.report(this)));
            KeyboardHost.toast(this, "Đã chép, dán vào khung chat để gửi");
        });
    }

    private void addTyping() {
        boolean telex = KeyboardHost.has(this, ExtrasSettings.FEATURE_SWIPE);
        boolean language = KeyboardHost.has(this, ExtrasSettings.FEATURE_LANGUAGE_KEY);
        boolean trackpad = KeyboardHost.has(this, ExtrasSettings.FEATURE_TRACKPAD);
        if (!telex && !language && !trackpad) return;
        heading("Gõ phím");
        if (telex) {
            toggle("Tự sửa ưo thành ươ: đưojc ra được", ExtrasSettings.KEY_HORN, true);
            toggle("Kéo dài chữ vẫn giữ dấu: bawngggg ra bănggggg", ExtrasSettings.KEY_TAILS, true);
        }
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHORTCUTS)) {
            toggle("Tính nhẩm: gõ 125*3 hiện = 375 ở hàng gợi ý",
                    ExtrasSettings.KEY_CALCULATOR, true);
        }
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_HAPTICS)) addHaptics();
        if (language) addCommaKey();
        if (trackpad) addSpaceBar();
    }

    private void addBackup() {
        heading("Sao lưu");
        note("Gói sticker, từ gắn cho sticker, gõ tắt, từ đã học, mục đã ghim trong bảng nhớ tạm "
                + "và cài đặt vào một file. File này là của riêng bạn, đừng gửi cho người khác. "
                + "Muốn chia sẻ sticker thì vào Quản lý sticker.");
        button("Sao lưu ra file", v -> ask(BackupScreens.chooseTarget(), REQUEST_SAVE));
        note("");
        button("Nạp từ file", v -> ask(BackupScreens.chooseSource(), REQUEST_LOAD));
    }

    private void ask(Intent intent, int request) {
        try {
            startActivityForResult(intent, request);
        } catch (RuntimeException e) {
            KeyboardHost.toast(this, "Máy này không có trình chọn file");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        if (request == REQUEST_SAVE) BackupScreens.save(this, data.getData());
        if (request == REQUEST_LOAD) {
            BackupScreens.offer(this, data.getData(), () -> {
                // Leaving the screen would write the old ones over those from the file.
                shortcuts = null;
                recreate();
            });
        }
    }

    private void addCommaKey() {
        label("Giữ phím phẩy");
        String[] names = {"Đổi ngôn ngữ", "Mở sticker của bạn", "Mở emoji như Gboard gốc"};
        List<Integer> modes = KeyboardHost.has(this, ExtrasSettings.FEATURE_STICKERS)
                ? Arrays.asList(LanguageKey.LANGUAGE, LanguageKey.STICKERS, LanguageKey.EMOJI)
                : Arrays.asList(LanguageKey.LANGUAGE, LanguageKey.EMOJI);
        choices(names, modes, LanguageKey.wanted(this), mode -> {
            prefs.edit().putInt(ExtrasSettings.KEY_COMMA, mode).apply();
            LanguageKey.refresh();
        });
    }

    private void addSpaceBar() {
        SharedPreferences gboard = GboardFlagRuntimeContext.preferencesOrNull(this);
        if (gboard == null) return;
        GboardCursorTrackpadSettings.ensureDefault(gboard);
        label("Giữ phím cách");
        String[] names = {"Di con trỏ", "Đổi ngôn ngữ", "Không làm gì"};
        choices(names, Arrays.asList(SpaceBar.CURSOR, SpaceBar.LANGUAGES, SpaceBar.NOTHING),
                SpaceBar.mode(this), mode -> SpaceBar.setMode(this, mode));
        note("Đổi xong thì đóng bàn phím rồi mở lại.");
    }

    /** Read by Gboard itself, so it is kept where the patch for it looks. */
    private void addHaptics() {
        SharedPreferences patches = GboardPatchesSettings.preferences(this);
        toggle(patches, "Rung phím theo độ mạnh, chỉnh ở Lựa chọn ưu tiên của Gboard",
                GboardKeypressHapticsSettings.PREF_KEY_ENABLED,
                GboardKeypressHapticsSettings.readEnabled(patches));
        note(Boolean.FALSE.equals(GboardKeypressHapticsSupport.read(this))
                ? "Máy này không có kiểu rung đó, Gboard sẽ giữ kiểu rung cũ."
                : "Bật tắt xong phải Buộc dừng app rồi mở lại mới ăn.");
    }

    private void addSwipe() {
        heading("Vuốt kiểu Telex");
        note("Vuốt qua đủ các phím Telex: nhuw ra như, nguowif ra người. "
                + "Vuốt sai thì bấm phím xoá một lần là xoá cả từ, vuốt lại sẽ ra từ khác.");
        String[] names = {"Tự động, chỉ khi gõ tiếng Việt", "Luôn bật", "Tắt"};
        choices(names, Arrays.asList(0, 1, 2), ExtrasSettings.swipeMode(this), mode ->
                prefs.edit().putInt(ExtrasSettings.KEY_SWIPE_MODE, mode).apply());
        toggle("Hiện các từ gần đúng sau khi vuốt", ExtrasSettings.KEY_SWIPE_CHOICES, false);
    }

    private void addMemory() {
        heading("Ghi nhớ cách bạn viết");
        note("Từ nào, cụm nào bạn viết từ 3 lần thì được nhớ: vuốt dễ trúng hơn, và cụm hay dùng "
                + "hiện ở hàng gợi ý để chạm một cái là viết tiếp. Nhấn giữ gợi ý để bỏ cụm đó.");
        toggle("Học từ và cụm từ hay dùng", ExtrasSettings.KEY_MEMORY, true);
        note("Chỉ lưu trong máy. Không học ở ô mật khẩu, email, địa chỉ web và khi app yêu cầu "
                + "ẩn danh. Số không bao giờ được lưu.");
        button("Quên hết những gì đã học", v -> BackupScreens.dialog(this)
                .setMessage("Quên hết từ, cụm từ và những lần sửa từ vuốt?")
                .setNegativeButton("Thôi", null)
                .setPositiveButton("Quên hết", (dialog, which) -> {
                    ExtrasSettings.forgetPicks(this);
                    TypingMemory.forgetAll(this);
                    KeyboardHost.toast(this, "Đã quên hết");
                })
                .show());
    }

    private void addShortcuts() {
        heading("Gõ tắt");
        note("Mỗi dòng một cụm, dạng: tắt = đầy đủ. Gõ xong rồi bấm cách hoặc dấu câu là tự thay.");
        shortcuts = new EditText(this);
        shortcuts.setHint("vs = với\nntn = như thế nào\nđc = được");
        shortcuts.setMinLines(4);
        shortcuts.setGravity(Gravity.TOP);
        shortcuts.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        shortcuts.setText(prefs.getString(ExtrasSettings.KEY_SHORTCUTS, ""));
        style(shortcuts);
        page.addView(shortcuts);
    }

    private void addStickers() {
        heading("Sticker");
        note("Mở bằng nút sticker ở đầu thanh emoji, hoặc nút Hình dán trong menu của bàn phím. "
                + "Muốn sticker nào có viền trắng thì nhấn giữ nó, rồi bấm nút khung viền.");
        toggle("Khung emoji, GIF cao bằng bàn phím",
                ExtrasSettings.KEY_EQUAL_PANELS, true);
        toggle("Nút sticker trên thanh emoji", ExtrasSettings.KEY_EMOJI_BAR, true);
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHORTCUTS)) {
            toggle("Gõ trúng từ đã gắn thì hiện sticker ở hàng gợi ý",
                    ExtrasSettings.KEY_STICKER_HINTS, true);
        }
        note("Gõ chữ trước rồi mới mở khung sticker thì chữ đó thành sticker, chạm để gửi, "
                + "giữ để lưu vào bộ.");
        button("Quản lý sticker", v ->
                startActivity(new Intent(this, GboardStickerManagerActivity.class)));
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (shortcuts != null) {
            prefs.edit().putString(
                    ExtrasSettings.KEY_SHORTCUTS, shortcuts.getText().toString()).apply();
        }
    }

    private void style(EditText field) {
        field.setTextColor(theme.text);
        field.setHintTextColor(KeyboardTheme.withAlpha(theme.text, 130));
        field.setBackground(KeyboardHost.rounded(theme.background, dp(16)));
        field.setPadding(dp(14), dp(12), dp(14), dp(12));
    }

    private void heading(String text) {
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(16), dp(20), dp(16));
        page.setBackground(KeyboardHost.rounded(theme.key, dp(24)));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.topMargin = dp(12);
        screen.addView(page, place);
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(18);
        view.setTextColor(theme.accent);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setPadding(0, 0, 0, dp(8));
        page.addView(view);
    }

    private void note(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(theme.text);
        view.setPadding(0, 0, 0, dp(8));
        page.addView(view);
    }

    private void label(String text) {
        note(text);
        TextView view = (TextView) page.getChildAt(page.getChildCount() - 1);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setPadding(0, dp(12), 0, 0);
    }

    /** One of these modes; {@code names} are for all modes from 0 on. */
    private void choices(String[] names, List<Integer> modes, int current, IntConsumer picked) {
        RadioGroup group = new RadioGroup(this);
        for (int mode : modes) {
            RadioButton choice = new RadioButton(this);
            choice.setId(mode + 1);
            // Other groups have the same ids, so turning the phone would mix them up.
            choice.setSaveEnabled(false);
            choice.setText(names[mode]);
            choice.setMinHeight(dp(44));
            choice.setTextColor(theme.text);
            choice.setButtonTintList(ColorStateList.valueOf(theme.accent));
            group.addView(choice);
        }
        group.check(current + 1);
        group.setOnCheckedChangeListener((view, id) -> {
            if (id > 0) picked.accept(id - 1);
        });
        page.addView(group);
    }

    private void toggle(String text, String key, boolean fallback) {
        toggle(prefs, text, key, fallback);
    }

    @SuppressWarnings("UseSwitchCompatOrMaterialCode")
    private void toggle(SharedPreferences prefs, String text, String key, boolean fallback) {
        Switch view = new Switch(this);
        view.setText(text);
        view.setMinHeight(dp(48));
        view.setTextColor(theme.text);
        view.setTextSize(15);
        view.setChecked(prefs.getBoolean(key, fallback));
        view.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(key, checked).apply());
        page.addView(view);
    }

    private void button(String text, View.OnClickListener onClick) {
        Button view = new Button(this);
        view.setText(text);
        view.setAllCaps(false);
        view.setTextColor(theme.text);
        view.setBackground(KeyboardHost.rounded(
                KeyboardTheme.withAlpha(theme.text, 30), dp(24)));
        view.setOnClickListener(onClick);
        page.addView(view);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
