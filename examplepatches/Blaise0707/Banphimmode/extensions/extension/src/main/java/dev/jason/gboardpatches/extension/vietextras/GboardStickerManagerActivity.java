package dev.jason.gboardpatches.extension.vietextras;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * All stickers on a full screen. What can be done with the selected ones is at the bottom, where
 * there is room to say what each button does.
 */
public final class GboardStickerManagerActivity extends Activity {
    static final String EXTRA_SELECT = "select";

    private KeyboardTheme theme;
    private StickerGrid stickers;
    private LinearLayout bar;
    private LinearLayout actions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        theme = KeyboardTheme.current(this);
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setFitsSystemWindows(true);
        screen.setBackgroundColor(theme.background);

        bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10), 0, dp(10), 0);
        screen.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));

        int side = dp(8);
        int width = getResources().getDisplayMetrics().widthPixels - 2 * side;
        int columns = Math.max(4, width / dp(104));
        stickers = new StickerGrid(this, width / columns, dp(8), theme);
        GridView grid = new GridView(this);
        grid.setNumColumns(columns);
        grid.setPadding(side, 0, side, dp(24));
        grid.setClipToPadding(false);
        grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
        grid.setAdapter(stickers);
        grid.setOnItemClickListener((parent, view, position, id) -> {
            stickers.toggle(stickers.getItem(position));
            showBar();
        });
        TextView empty = new TextView(this);
        empty.setText("Chưa có sticker nào.\nBấm dấu + để thêm.");
        empty.setTextSize(15);
        empty.setTextColor(KeyboardTheme.withAlpha(theme.text, 180));
        empty.setGravity(Gravity.CENTER);
        FrameLayout content = new FrameLayout(this);
        content.addView(grid);
        content.addView(empty);
        grid.setEmptyView(empty);
        screen.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        actions = new LinearLayout(this);
        actions.setBackgroundColor(theme.key);
        screen.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(screen);
        if (Build.VERSION.SDK_INT >= 30 && getWindow().getInsetsController() != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(
                    KeyboardTheme.luminance(theme.background) > 0.5f ? light : 0, light);
        }

        ArrayList<String> chosen = new ArrayList<>();
        if (savedInstanceState != null) {
            chosen = savedInstanceState.getStringArrayList(EXTRA_SELECT);
        } else if (getIntent().getStringExtra(EXTRA_SELECT) != null) {
            chosen.add(getIntent().getStringExtra(EXTRA_SELECT));
        }
        if (chosen != null) stickers.selected.addAll(chosen);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putStringArrayList(EXTRA_SELECT, new ArrayList<>(stickers.selected));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Some may have been added or sent in the meantime.
        stickers.reload();
        showBar();
    }

    private void showBar() {
        int count = stickers.selected.size();
        bar.removeAllViews();
        actions.removeAllViews();
        actions.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        icon(PanelIcons.CLOSE, count > 0 ? "Bỏ chọn" : "Đóng", v -> {
            if (stickers.selected.isEmpty()) {
                finish();
                return;
            }
            stickers.selected.clear();
            changed();
        });
        TextView title = new TextView(this);
        title.setText(count > 0 ? "Đã chọn " + count : stickers.getCount() + " sticker");
        title.setSingleLine(true);
        title.setTextSize(18);
        title.setTextColor(theme.text);
        title.setPadding(dp(10), 0, 0, 0);
        bar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (count == 0) {
            icon(PanelIcons.TUNE, "Cài đặt", v ->
                    startActivity(new Intent(this, GboardVietExtrasSettingsActivity.class)));
            icon(PanelIcons.TEXT, "Tạo sticker chữ", v -> write(null));
            icon(PanelIcons.ADD, "Thêm sticker", v ->
                    startActivity(new Intent(this, GboardStickerImportActivity.class)));
            return;
        }
        icon(PanelIcons.CHECK_ALL, "Chọn tất cả", v -> {
            stickers.selected.addAll(stickers.all());
            changed();
        });
        boolean add = false;
        Set<String> animated = StickerStore.animated(this);
        for (String id : stickers.selected) {
            add |= !stickers.outlined.contains(id) && !animated.contains(id);
        }
        boolean outlined = add;
        icon(PanelIcons.DELETE, "Xoá", v -> confirmDelete());

        action(PanelIcons.OUTLINE, add ? "Viền" : "Bỏ viền", v -> outline(outlined, animated));
        action(PanelIcons.LABEL, "Gắn từ", v -> giveWords());
        String only = count == 1 ? stickers.selected.iterator().next() : null;
        if (only != null && !animated.contains(only)) {
            action(PanelIcons.TEXT, "Chèn chữ", v -> write(only));
        }
        action(PanelIcons.TO_TOP, "Lên đầu", v -> {
            StickerStore.moveToFront(this, selection());
            stickers.selected.clear();
            changed();
        });
        if (Build.VERSION.SDK_INT >= 29) action(PanelIcons.SAVE, "Lưu ảnh", v -> save());
        action(PanelIcons.SHARE, "Chia sẻ", v -> BackupScreens.share(this, selection()));
    }

    private void action(String path, String name, View.OnClickListener onClick) {
        LinearLayout button = new LinearLayout(this);
        button.setOrientation(LinearLayout.VERTICAL);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, dp(8), 0, dp(8));
        button.setForeground(PanelIcons.ripple(
                KeyboardTheme.withAlpha(theme.text, 40), dp(16)));
        button.setContentDescription(name);
        button.setOnClickListener(onClick);
        ImageView picture = new ImageView(this);
        picture.setImageDrawable(PanelIcons.glyph(path, theme.text, dp(24)));
        button.addView(picture, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView label = new TextView(this);
        label.setText(name);
        label.setTextSize(12);
        label.setSingleLine(true);
        label.setTextColor(theme.text);
        label.setPadding(0, dp(4), 0, 0);
        button.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        actions.addView(button, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
    }

    /** Typing one of these words will offer the selected stickers. */
    private void giveWords() {
        List<String> chosen = selection();
        EditText field = field("haha, buồn cười");
        String known = StickerWords.get(this, chosen.get(0));
        boolean same = true;
        for (String id : chosen) same &= StickerWords.get(this, id).equals(known);
        if (same) field.setText(known);
        AlertDialog.Builder dialog = BackupScreens.dialog(this)
                .setTitle(chosen.size() == 1 ? "Gắn từ cho sticker"
                        : "Gắn từ cho " + chosen.size() + " sticker")
                .setMessage("Gõ đúng từ này là sticker hiện ở hàng gợi ý. "
                        + "Nhiều từ thì cách nhau bằng dấu phẩy, để trống là bỏ gắn.")
                .setView(padded(field))
                .setNegativeButton("Thôi", null)
                .setPositiveButton("Lưu", (d, which) -> {
                    for (String id : chosen) {
                        StickerWords.set(this, id, field.getText().toString());
                    }
                    stickers.selected.clear();
                    changed();
                });
        dialog.show();
    }

    /** Words as a sticker of their own, or on a copy of this one. */
    private void write(String id) {
        Context app = getApplicationContext();
        Bitmap picture = null;
        try {
            if (id != null) picture = StickerStore.picture(this, id);
        } catch (IOException e) {
            Log.w(KeyboardHost.TAG, "No picture to write on", e);
        }
        if (id != null && picture == null) {
            KeyboardHost.toast(this, "Không đọc được sticker này");
            return;
        }
        Bitmap below = picture;
        ImageView preview = new ImageView(this);
        EditText field = field("Nhập chữ");
        int[] look = {id == null ? 0 : 1};
        boolean[] above = {false};
        Runnable show = () -> {
            String words = TextSticker.usable(field.getText().toString());
            preview.setImageBitmap(words == null ? below : made(below, words, look[0], above[0]));
        };
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                show.run();
            }
        });
        LinearLayout options = new LinearLayout(this);
        options.setGravity(Gravity.CENTER);
        Button color = option(options, "Màu: " + TextSticker.NAMES[look[0]]);
        color.setOnClickListener(v -> {
            look[0] = (look[0] + 1) % TextSticker.looks();
            color.setText("Màu: " + TextSticker.NAMES[look[0]]);
            show.run();
        });
        if (id != null) {
            Button place = option(options, "Chữ ở dưới");
            place.setOnClickListener(v -> {
                above[0] = !above[0];
                place.setText(above[0] ? "Chữ ở trên" : "Chữ ở dưới");
                show.run();
            });
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(12), dp(20), 0);
        LinearLayout.LayoutParams middle = new LinearLayout.LayoutParams(dp(150), dp(150));
        middle.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(preview, middle);
        content.addView(field);
        content.addView(options);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        show.run();
        BackupScreens.dialog(this)
                .setTitle(id == null ? "Tạo sticker chữ" : "Chèn chữ lên sticker")
                .setView(scroll)
                .setNegativeButton("Thôi", null)
                .setPositiveButton("Lưu", (d, which) -> {
                    String words = TextSticker.usable(field.getText().toString());
                    if (words == null) {
                        KeyboardHost.toast(app, "Cần từ 1 đến " + TextSticker.MOST_LETTERS
                                + " ký tự");
                        return;
                    }
                    try {
                        StickerStore.add(app, made(below, words, look[0], above[0]), false);
                    } catch (IOException | OutOfMemoryError e) {
                        Log.w(KeyboardHost.TAG, "Words not saved", e);
                        KeyboardHost.toast(app, "Lưu lỗi");
                    }
                    stickers.selected.clear();
                    changed();
                })
                .show();
    }

    private static Bitmap made(Bitmap below, String words, int look, boolean above) {
        return below == null ? TextSticker.draw(words, look, 512)
                : TextSticker.over(below, words, look, above);
    }

    private Button option(LinearLayout row, String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        row.addView(button, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return button;
    }

    private EditText field(String hint) {
        EditText field = new EditText(BackupScreens.dialog(this).getContext());
        field.setHint(hint);
        field.setSingleLine(true);
        return field;
    }

    private View padded(View view) {
        FrameLayout frame = new FrameLayout(this);
        frame.setPadding(dp(20), 0, dp(20), 0);
        frame.addView(view);
        return frame;
    }

    private void outline(boolean outlined, Set<String> animated) {
        int changed = 0;
        int skipped = 0;
        try {
            for (String id : selection()) {
                if (animated.contains(id)) {
                    skipped++;
                } else {
                    StickerStore.setOutlined(this, id, outlined);
                    changed++;
                }
            }
        } catch (IOException e) {
            Log.w(KeyboardHost.TAG, "Outline not saved", e);
        }
        KeyboardHost.toast(this, changed == 0 ? "Ảnh động không thêm viền được"
                : (outlined ? "Đã thêm viền cho " : "Đã bỏ viền ") + changed + " sticker"
                        + (skipped > 0 ? ", bỏ qua " + skipped + " ảnh động" : ""));
        // The mark of a selected one would cover the result.
        stickers.selected.clear();
        changed();
    }

    private void icon(String path, String description, View.OnClickListener onClick) {
        View button = PanelIcons.button(this, PanelIcons.glyph(path, theme.text, dp(24)),
                Color.TRANSPARENT, KeyboardTheme.withAlpha(theme.text, 40), description, onClick);
        if (Build.VERSION.SDK_INT >= 26) button.setTooltipText(description);
        bar.addView(button, new LinearLayout.LayoutParams(dp(46), dp(46)));
    }

    private void changed() {
        stickers.reload();
        showBar();
    }

    private List<String> selection() {
        return new ArrayList<>(stickers.selected);
    }

    private void confirmDelete() {
        List<String> chosen = selection();
        BackupScreens.dialog(this)
                .setMessage("Xoá " + chosen.size() + " sticker? Không lấy lại được.")
                .setNegativeButton("Thôi", null)
                .setPositiveButton("Xoá", (dialog, which) -> {
                    for (String id : chosen) StickerStore.delete(this, id);
                    changed();
                })
                .show();
    }

    private void save() {
        Context app = getApplicationContext();
        List<String> chosen = selection();
        new Thread(() -> {
            int saved = 0;
            for (String id : chosen) {
                try {
                    StickerStore.saveToPictures(app, id);
                    saved++;
                } catch (Exception e) {
                    Log.w(KeyboardHost.TAG, "Sticker not saved", e);
                }
            }
            String message = "Đã lưu " + saved + "/" + chosen.size() + " vào Ảnh, thư mục "
                    + StickerStore.PICTURES;
            KeyboardHost.MAIN.post(() -> KeyboardHost.toast(app, message));
        }, "sticker-save").start();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
