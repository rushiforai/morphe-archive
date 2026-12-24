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

import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettings;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

/** Settings for the features in this package. */
public final class GboardVietExtrasSettingsActivity extends Activity {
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
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHORTCUTS)) addShortcuts();
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_STICKERS)) addStickers();
        if (KeyboardHost.has(this, ExtrasSettings.FEATURE_SHAKE)) {
            heading("Lắc để hoàn tác");
            toggle("Bật khi bàn phím đang mở", ExtrasSettings.KEY_SHAKE, true);
        }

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
        if (language) {
            toggle("Giữ phím phẩy để đổi ngôn ngữ, thay nút emoji",
                    ExtrasSettings.KEY_LANGUAGE_KEY, true);
        }
        SharedPreferences gboard = trackpad
                ? GboardFlagRuntimeContext.preferencesOrNull(this) : null;
        if (gboard != null) {
            GboardCursorTrackpadSettings.ensureDefault(gboard);
            toggle(gboard, "Giữ phím cách để di con trỏ",
                    GboardCursorTrackpadSettings.PREF_KEY_ENABLED,
                    GboardCursorTrackpadSettings.DEFAULT_ENABLED);
        }
        if (language || gboard != null) {
            note("Hai mục cuối đổi xong thì đóng bàn phím rồi mở lại.");
        }
    }

    private void addSwipe() {
        heading("Vuốt kiểu Telex");
        note("Vuốt qua đủ các phím Telex: nhuw ra như, nguowif ra người. "
                + "Vuốt sai thì bấm phím xoá một lần là xoá cả từ, vuốt lại sẽ ra từ khác.");
        String[] names = {"Tự động, chỉ khi gõ tiếng Việt", "Luôn bật", "Tắt"};
        RadioGroup group = new RadioGroup(this);
        for (int mode = 0; mode < names.length; mode++) {
            RadioButton choice = new RadioButton(this);
            choice.setId(mode + 1);
            choice.setText(names[mode]);
            choice.setTextColor(theme.text);
            choice.setButtonTintList(ColorStateList.valueOf(theme.accent));
            group.addView(choice);
        }
        group.check(ExtrasSettings.swipeMode(this) + 1);
        group.setOnCheckedChangeListener((view, id) ->
                prefs.edit().putInt(ExtrasSettings.KEY_SWIPE_MODE, id - 1).apply());
        page.addView(group);
        toggle("Hiện các từ gần đúng sau khi vuốt", ExtrasSettings.KEY_SWIPE_CHOICES, false);
        button("Quên các từ đã học từ lần sửa", v -> {
            ExtrasSettings.forgetPicks(this);
            KeyboardHost.toast(this, "Đã xoá");
        });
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

    @SuppressWarnings("UseSwitchCompatOrMaterialCode")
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
