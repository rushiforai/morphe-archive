package dev.jason.gboardpatches.extension.vietextras;

import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.MAIN;
import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.TAG;
import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.dismiss;
import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.dp;
import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.popup;
import static dev.jason.gboardpatches.extension.vietextras.KeyboardHost.toast;

import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sticker panel on top of the keyboard, only for choosing and sending; everything else is in
 * {@link GboardStickerManagerActivity}. It is a popup window, so Gboard's own layout is untouched.
 */
final class StickerPanel {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private static PopupWindow panel;
    /** Where it is. */
    private static KeyboardHost.Frame shown;
    private static boolean moving;

    private StickerPanel() {
    }

    static void onKeyboardHidden() {
        dismiss(panel);
        panel = null;
    }

    /**
     * Opens the panel over the keys. The button sits in Gboard's menu, which may still be covering
     * them, so this waits a moment and then settles for the place where the keys were.
     */
    static void openSoon() {
        openSoon(0);
    }

    private static void openSoon(int waited) {
        View anchor = KeyboardHost.anchor();
        if (anchor != null && KeyboardHost.isKeyArea(anchor)) {
            showPanel(anchor);
        } else if (waited < 400) {
            MAIN.postDelayed(() -> KeyboardHost.attempt("sticker panel",
                    () -> openSoon(waited + 50)), 50);
        } else {
            InputMethodService service = KeyboardHost.lastService();
            if (service != null && service.getWindow() != null
                    && service.getWindow().getWindow() != null) {
                showPanel(service.getWindow().getWindow().getDecorView());
            }
        }
    }

    // Panel

    static boolean isOpen() {
        return panel != null;
    }

    private static void showPanel(View anchor) {
        if (!anchor.isAttachedToWindow() || panel != null) return;
        KeyboardHost.Frame frame = frameOver(anchor);
        if (frame == null) return;
        KeyboardHost.hideChips();
        TypingHints.hide();
        Context context = anchor.getContext();
        KeyboardTheme theme = KeyboardTheme.current(context);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        if (isKeys(anchor) && KeyboardHost.isFloating(anchor)) {
            // The floating keyboard has round corners.
            float round = dp(anchor, 24);
            GradientDrawable background = new GradientDrawable();
            background.setColor(theme.background);
            background.setCornerRadii(new float[]{round, round, round, round, 0, 0, 0, 0});
            body.setBackground(background);
        } else {
            body.setBackgroundColor(theme.background);
        }
        body.setClickable(true);

        body.addView(header(anchor, theme), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                clamp(frame.keysTop - frame.top, dp(anchor, 44), dp(anchor, 56))));

        int side = dp(anchor, 8);
        // Two rows and a bit of the next, also where the keyboard is low.
        int wanted = clamp((int) ((frame.bottom - frame.keysTop) / 2.3f),
                dp(anchor, 60), dp(anchor, 104));
        int columns = Math.max(4, (frame.width - 2 * side) / wanted);
        int cell = (frame.width - 2 * side) / columns;
        GridView grid = new GridView(context);
        grid.setNumColumns(columns);
        grid.setPadding(side, 0, side, dp(anchor, 12));
        grid.setClipToPadding(false);
        grid.setVerticalScrollBarEnabled(false);
        grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
        grid.setFriction(ViewConfiguration.getScrollFriction() * 0.8f);
        TextView empty = new TextView(context);
        empty.setText("Chưa có sticker nào.\nBấm dấu + để thêm, hoặc chia sẻ ảnh từ app khác vào đây.");
        empty.setTextSize(15);
        empty.setTextColor(KeyboardTheme.withAlpha(theme.text, 180));
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(anchor, 32), 0, dp(anchor, 32), 0);
        FrameLayout content = new FrameLayout(context);
        content.addView(grid);
        content.addView(empty);
        grid.setEmptyView(empty);
        body.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        StickerGrid adapter = new StickerGrid(context, cell, dp(anchor, 8), theme);
        Typed typed = Typed.read();
        adapter.words = typed == null ? null : typed.words;
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((parent, v, position, id) ->
                KeyboardHost.attempt("send", () -> {
                    int look = adapter.lookAt(position);
                    if (look < 0) send(adapter.getItem(position), null);
                    else sendWords(typed, look);
                }));
        grid.setOnItemLongClickListener((parent, v, position, id) -> {
            if (adapter.lookAt(position) >= 0) {
                keepWords(context, typed.words, adapter.lookAt(position), adapter);
                return true;
            }
            open(context, new Intent(context, GboardStickerManagerActivity.class)
                    .putExtra(GboardStickerManagerActivity.EXTRA_SELECT, adapter.getItem(position)));
            return true;
        });

        PopupWindow popup = popup(body, frame.width, frame.height());
        popup.showAtLocation(anchor, Gravity.TOP | Gravity.LEFT, frame.x, frame.top);
        panel = popup;
        shown = frame;
    }

    /** Not the whole window, which stands in while Gboard's menu covers the keys. */
    private static boolean isKeys(View anchor) {
        return KeyboardParts.parent(anchor) != null && KeyboardHost.isKeyArea(anchor);
    }

    private static KeyboardHost.Frame frameOver(View anchor) {
        KeyboardHost.Frame known = KeyboardHost.frame();
        if (known == null) return null;
        if (!isKeys(anchor)) return known.inWindowOf(anchor);
        if (KeyboardHost.isFloating(anchor)) return known;
        KeyboardHost.Frame frame = known.inWindowOf(anchor);
        if (KeyboardHost.isLetters(anchor)) return frame;
        // Opened over one of Gboard's panels: if that one is higher, do not leave a part of it.
        KeyboardHost.Frame below = KeyboardHost.measure(anchor);
        if (below.top >= frame.top - dp(anchor, 6)) return frame;
        return new KeyboardHost.Frame(frame.x, frame.width, below.top,
                below.top + frame.keysTop - frame.top, frame.bottom, frame.window);
    }

    /** Before each frame: the keyboard below can be dragged, or its window can grow. */
    static void follow(View keys) {
        if (panel == null || moving || shown == null) return;
        // One of Gboard's panels takes a moment to get its size. The letters are what counts.
        if (!KeyboardHost.isFloating(keys) && !KeyboardHost.isLetters(keys)
                && shown.window == keys.getRootView().getHeight()) {
            return;
        }
        KeyboardHost.Frame now = frameOver(keys);
        if (now == null || now.sameSize(shown) && now.samePlace(shown)) return;
        moving = true;
        MAIN.post(() -> KeyboardHost.attempt("sticker panel", () -> {
            moving = false;
            if (panel == null) return;
            if (now.sameSize(shown)) {
                shown = now;
                panel.update(now.x, now.top, now.width, now.height());
            } else {
                closePanel();
                showPanel(keys);
            }
        }));
    }

    /** Same height, icon size and colors as Gboard's toolbar. */
    private static View header(View anchor, KeyboardTheme theme) {
        Context context = anchor.getContext();
        int pressed = KeyboardTheme.withAlpha(theme.text, 40);
        int glyph = dp(anchor, 24);
        int size = dp(anchor, 36);

        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(anchor, 10), 0, dp(anchor, 10), 0);
        row.addView(PanelIcons.button(context, PanelIcons.glyph(PanelIcons.CLOSE, theme.text, glyph),
                theme.key, pressed, "Đóng", v -> closePanel()),
                new LinearLayout.LayoutParams(size, size));

        TextView title = new TextView(context);
        title.setText("Sticker");
        title.setTextSize(16);
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(anchor, 14), 0, 0, 0);
        row.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

        LinearLayout.LayoutParams spaced = new LinearLayout.LayoutParams(size, size);
        spaced.leftMargin = dp(anchor, 10);
        if (StickerAccessPoint.hasGoogleStickers()) {
            row.addView(PanelIcons.button(context,
                    PanelIcons.glyph(PanelIcons.STICKER, theme.text, glyph),
                    Color.TRANSPARENT, pressed, "Sticker của Google", v -> {
                        closePanel();
                        KeyboardHost.attempt("Google stickers",
                                StickerAccessPoint::openGoogleStickers);
                    }), spaced);
        }
        row.addView(PanelIcons.button(context, PanelIcons.glyph(PanelIcons.TUNE, theme.text, glyph),
                Color.TRANSPARENT, pressed, "Quản lý sticker",
                v -> open(context, new Intent(context, GboardStickerManagerActivity.class))),
                spaced);
        row.addView(PanelIcons.button(context, PanelIcons.glyph(PanelIcons.ADD, theme.text, glyph),
                theme.key, pressed, "Thêm sticker",
                v -> open(context, new Intent(context, GboardStickerImportActivity.class))),
                spaced);

        return row;
    }

    private static void open(Context context, Intent intent) {
        closePanel();
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot open " + intent.getComponent(), e);
            toast(context, "Không mở được màn hình này");
        }
    }

    private static void closePanel() {
        dismiss(panel);
        panel = null;
    }

    // Sending

    /** What is written in the text field, if it is short enough to be a sticker itself. */
    private static final class Typed {
        final String words;
        final String before;
        final String after;

        private Typed(String words, String before, String after) {
            this.words = words;
            this.before = before;
            this.after = after;
        }

        static Typed read() {
            InputMethodService service = KeyboardHost.lastService();
            EditorInfo info = service == null ? null : service.getCurrentInputEditorInfo();
            InputConnection connection =
                    service == null ? null : service.getCurrentInputConnection();
            if (connection == null || !KeyboardHost.isPlainText(info)
                    || !StickerStore.acceptsImages(info.contentMimeTypes)) {
                return null;
            }
            int most = TextSticker.MOST_LETTERS * 2;
            CharSequence before = connection.getTextBeforeCursor(most, 0);
            CharSequence after = connection.getTextAfterCursor(most, 0);
            if (before == null || after == null) return null;
            String words = TextSticker.usable(before.toString() + after);
            return words == null ? null : new Typed(words, before.toString(), after.toString());
        }

        /** The sticker says it now. */
        void remove(InputMethodService service) {
            Typed now = read();
            if (now == null || !now.before.equals(before) || !now.after.equals(after)) return;
            InputConnection connection = service.getCurrentInputConnection();
            connection.finishComposingText();
            connection.deleteSurroundingText(before.length(), after.length());
        }
    }

    private static void sendWords(Typed typed, int look) {
        InputMethodService service = KeyboardHost.lastService();
        if (service == null) return;
        EditorInfo target = service.getCurrentInputEditorInfo();
        WORKER.execute(() -> {
            String made = null;
            try {
                made = StickerStore.add(service, TextSticker.draw(typed.words, look, 512), true);
            } catch (IOException e) {
                Log.e(TAG, "words not drawn", e);
            }
            String id = made;
            MAIN.post(() -> KeyboardHost.attempt("send words", () -> {
                if (id == null) {
                    toast(service, "Gửi sticker lỗi");
                } else if (KeyboardHost.sameField(service.getCurrentInputEditorInfo(), target)) {
                    send(id, () -> {
                        typed.remove(service);
                        closePanel();
                    });
                }
            }));
        });
    }

    private static void keepWords(
            Context context, String words, int look, StickerGrid adapter) {
        WORKER.execute(() -> {
            try {
                StickerStore.add(context, TextSticker.draw(words, look, 512), false);
                MAIN.post(() -> {
                    adapter.reload();
                    toast(context, "Đã lưu vào bộ sticker");
                });
            } catch (IOException e) {
                Log.e(TAG, "words not kept", e);
            }
        });
    }

    /** {@code sent} runs once the app has taken it. */
    static void send(String id, Runnable sent) {
        InputMethodService service = KeyboardHost.lastService();
        if (service == null) return;
        EditorInfo target = service.getCurrentInputEditorInfo();
        StickerStore.Variant variant = target == null
                ? null : StickerStore.choose(service, id, target.contentMimeTypes);
        if (variant == null) {
            toast(service, "Ô chat này không nhận ảnh từ bàn phím");
            return;
        }
        String name = StickerStore.name(service, id);
        WORKER.execute(() -> {
            Exception failure = null;
            try {
                StickerStore.prepare(service, name, variant);
            } catch (Exception e) {
                failure = e;
            }
            Exception error = failure;
            MAIN.post(() -> {
                try {
                    // Never drop the sticker into a chat the user switched to in the meantime.
                    if (!KeyboardHost.sameField(service.getCurrentInputEditorInfo(), target)) {
                        return;
                    }
                    if (error != null) throw error;
                    if (commit(service, id, name, variant) && sent != null) sent.run();
                } catch (Exception e) {
                    Log.e(TAG, "send failed as " + variant.mime, e);
                    toast(service, "Gửi sticker lỗi");
                }
            });
        });
    }

    private static boolean commit(InputMethodService service, String id, String name,
            StickerStore.Variant variant) {
        InputConnection connection = service.getCurrentInputConnection();
        InputContentInfo content = new InputContentInfo(
                GboardStickerProvider.uri(service, name, variant),
                new ClipDescription("Sticker", new String[]{variant.mime}));
        boolean accepted = connection != null && connection.commitContent(
                content, InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, null);
        Log.i(TAG, "commitContent " + variant.mime + " accepted=" + accepted);
        if (accepted) StickerStore.markUsed(service, id);
        else toast(service, "App này từ chối sticker");
        return accepted;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
