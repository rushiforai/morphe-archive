package app.template.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.math.BigDecimal;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;

/**
 * Adds to Zalo's full reaction picker a card that sends the typed text as a reaction, and how many times the next
 * reaction is sent, be it one of the picker's emoji or a text.
 *
 * <p>Obfuscated names pinned to 26.12.01: the sheet's {@code N6().e} is the search box; {@code wo1(sheet, 4).h(code,
 * 0, 0)} is what picking an emoji in it runs and {@code nog.y0} sends one reaction.
 */
public final class TextReactionSender {
    private TextReactionSender() { }

    private static final String TAG = "TextReactionSender";
    private static final int MAX_COUNT = 100;
    private static final int MIN_DELAY_MS = 100;
    private static final int MAX_DELAY_MS = 10_000;
    private static final int DEFAULT_DELAY_MS = 500;

    /** How many times the open sheet sends what is picked; every new sheet starts at 1 again. */
    private static int count = 1;

    /** At the end of the sheet's {@code r6}, which builds its views. */
    public static void attach(Object sheet) {
        count = 1;
        try {
            Object views = sheet.getClass().getMethod("N6").invoke(sheet);
            View search = (View) views.getClass().getField("e").get(views);
            Context context = search.getContext();
            if (!ChatOptions.isReactionEnabled(context)) return;
            EditText input = (EditText) search.getClass().getMethod("getEditText").invoke(search);
            boolean vi = ZaloEnv.isVietnamese(Patch.CUSTOM_REACTIONS, context);
            boolean dark = ZaloUi.isDarkMode(context);
            input.setHint(vi ? "Tìm emoji hoặc nhập chữ để gửi" : "Search emoji or type a text to send");

            LinearLayout panel = new LinearLayout(context);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(ZaloUi.px(context, 16), 0, ZaloUi.px(context, 16), ZaloUi.px(context, 8));
            addTextCard(panel, sheet, input, context, dark, vi);
            addCountRow(panel, context, dark, vi);
            ViewGroup parent = (ViewGroup) search.getParent();
            parent.addView(panel, parent.indexOfChild(search) + 1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_REACTIONS, TAG, "text and count not added", failure);
        }
    }

    /** The card with the typed text and its Send button, shown while there is a text. */
    private static void addTextCard(LinearLayout panel, Object sheet, EditText input, Context context, boolean dark,
            boolean vi) {
        LinearLayout card = new LinearLayout(context);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10), ZaloUi.px(context, 10), ZaloUi.px(context, 10));
        card.setBackground(rounded(context, ZaloUi.accentColor(dark) & 0x00FFFFFF | (dark ? 0x33000000 : 0x1A000000)));
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView caption = small(context, "", dark);
        TextView preview = ZaloUi.text(context, "", dark);
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        preview.setTypeface(Typeface.create(preview.getTypeface(), Typeface.BOLD));
        preview.setSingleLine(true);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(caption);
        words.addView(preview);
        card.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView send = ZaloUi.button(context, vi ? "Gửi" : "Send", true, dark);
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sendParams.leftMargin = ZaloUi.px(context, 12);
        card.addView(send, sendParams);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = ZaloUi.px(context, 4);
        panel.addView(card, cardParams);

        View.OnClickListener onSend = view -> {
            String text = TextReactions.clean(input.getText());
            if (!text.isEmpty() && !TextReactions.tooLong(text)) pick(sheet, text);
        };
        card.setOnClickListener(onSend);
        send.setOnClickListener(onSend);
        Runnable update = () -> {
            String text = TextReactions.clean(input.getText());
            boolean fits = !TextReactions.tooLong(text);
            card.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
            caption.setText(!fits ? tooLong(vi) : vi ? "Thả chữ này làm reaction" : "React with this text");
            caption.setTextColor(fits ? ZaloUi.secondaryText(dark) : ZaloForm.ERROR_COLOR);
            preview.setText(DefaultReaction.picture(text, preview.getTextSize()));
            send.setVisibility(fits ? View.VISIBLE : View.GONE);
        };
        update.run();
        input.addTextChangedListener(new Typed(update));
    }

    private static final class Typed implements TextWatcher {
        private final Runnable changed;

        Typed(Runnable changed) { this.changed = changed; }

        @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
        @Override public void afterTextChanged(Editable typed) { changed.run(); }
    }

    /** "Send count", with the count in effect; tapping it opens the choice. */
    private static void addCountRow(LinearLayout panel, Context context, boolean dark, boolean vi) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(ZaloUi.px(context, 52));
        Drawable icon = ZaloUi.icon(context, "retry", dark);
        if (icon != null) addIcon(row, context, icon, 22, 12);
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView title = ZaloUi.text(context, vi ? "Số lần gửi" : "Send count", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        words.addView(title);
        TextView note = small(context, "", dark);
        words.addView(note);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        // Plain text, not a button: the only button here is the card's Send.
        TextView value = ZaloUi.text(context, "", dark);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        value.setTypeface(Typeface.create(value.getTypeface(), Typeface.BOLD));
        value.setPadding(ZaloUi.px(context, 12), 0, 0, 0);
        row.addView(value);
        Runnable update = () -> {
            String apart = seconds(delay(context), vi);
            note.setText(count == 1 ? (vi ? "Cho emoji hoặc chữ bạn chọn" : "For the emoji or text you pick")
                : vi ? "Cho emoji hoặc chữ · cách " + apart + " giây" : "For an emoji or text · " + apart + " s apart");
            value.setText(times(count, vi) + "  ▾");
            value.setTextColor(count > 1 ? ZaloUi.accentColor(dark) : ZaloUi.secondaryText(dark));
        };
        update.run();
        row.setOnClickListener(view -> askCount(context, dark, vi, update));
        panel.addView(row);
    }

    private static String times(int count, boolean vi) {
        return count + (vi ? " lần" : count == 1 ? " time" : " times");
    }

    private static int delay(Context context) {
        return NezumiPrefs.integer(context, NezumiPrefs.REACTION_REPEAT_DELAY_MS, DEFAULT_DELAY_MS);
    }

    private static TextView small(Context context, String value, boolean dark) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        text.setTextColor(ZaloUi.secondaryText(dark));
        return text;
    }

    private static GradientDrawable rounded(Context context, int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(ZaloUi.px(context, 12));
        return background;
    }

    private static void addIcon(LinearLayout row, Context context, Drawable icon, int size, int gap) {
        View view = new View(context);
        view.setBackground(icon);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ZaloUi.px(context, size), ZaloUi.px(context, size));
        params.rightMargin = ZaloUi.px(context, gap);
        row.addView(view, params);
    }

    static String tooLong(boolean vi) {
        return vi ? "Tối đa " + TextReactions.MAX_LENGTH + " ký tự" : "At most " + TextReactions.MAX_LENGTH + " characters";
    }

    /** As if {@code text} was an emoji picked in the sheet: checks the network, sends and closes the sheet. */
    private static void pick(Object sheet, String text) {
        try {
            Class<?> picked = Class.forName("wo1");
            picked.getMethod("h", String.class, int.class, int.class)
                .invoke(picked.getConstructor(Object.class, int.class).newInstance(sheet, 4), text, 0, 0);
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CUSTOM_REACTIONS, TAG, "sending a text reaction failed", failure);
        }
    }

    // ==================== several times ====================

    private static void askCount(Context context, boolean dark, boolean vi, Runnable onChanged) {
        SharedPreferences prefs = NezumiPrefs.of(context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = ZaloForm.box(context, dark);
        // Takes the focus, so the keyboard waits until a field is tapped.
        box.setFocusableInTouchMode(true);
        box.addView(ZaloForm.heading(context, dark, vi ? "Số lần gửi" : "Send count"));
        TextView how = small(context, vi ? "Sau đó chạm emoji hoặc gửi chữ để bắt đầu."
            : "Then tap an emoji or send a text to start.", dark);
        how.setPadding(0, ZaloUi.px(context, 6), 0, 0);
        box.addView(how);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        EditText times = addNumber(content, context, dark, vi, vi ? "Số lần (1–100)" : "Times (1–100)",
            Integer.toString(count), InputType.TYPE_CLASS_NUMBER, false, "", "1", "5", "10", "20", "50");
        // Not TYPE_CLASS_NUMBER: its keyboard may refuse the comma Vietnamese writes decimals with.
        EditText apart = addNumber(content, context, dark, vi,
            vi ? "Cách nhau (0,1–10 giây)" : "Time between them (0.1–10 seconds)", seconds(delay(context), vi),
            InputType.TYPE_CLASS_PHONE, true, "s", seconds(500, vi), "1", "2", "5", "10");
        content.addView(warningCard(context, dark, vi));
        ScrollView scroll = new ScrollView(context);
        scroll.addView(content);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView error = small(context, "", dark);
        error.setTextColor(ZaloForm.ERROR_COLOR);
        error.setPadding(0, ZaloUi.px(context, 10), 0, 0);
        error.setVisibility(View.GONE);
        box.addView(error);

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END);
        actions.setPadding(0, ZaloUi.px(context, 14), 0, 0);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, dark);
        cancel.setOnClickListener(view -> dialog.dismiss());
        actions.addView(cancel);
        TextView apply = ZaloUi.button(context, vi ? "Áp dụng" : "Apply", true, dark);
        LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        applyParams.leftMargin = ZaloUi.px(context, 8);
        actions.addView(apply, applyParams);
        box.addView(actions);
        apply.setOnClickListener(view -> {
            Integer chosen = ZaloForm.parseInt(times.getText().toString(), 1, MAX_COUNT);
            Integer millis = parseDelay(apart.getText().toString());
            if (chosen == null || millis == null) {
                error.setText(chosen == null ? (vi ? "Số lần phải từ 1 đến 100" : "Times must be from 1 to 100")
                    : vi ? "Khoảng cách phải từ 0,1 đến 10 giây" : "The time must be from 0.1 to 10 seconds");
                error.setVisibility(View.VISIBLE);
                return;
            }
            Runnable accept = () -> {
                prefs.edit().putInt(NezumiPrefs.REACTION_REPEAT_DELAY_MS, millis).apply();
                count = chosen;
                dialog.dismiss();
                onChanged.run();
            };
            if (chosen == 1 || prefs.getBoolean(NezumiPrefs.REACTION_REPEAT_ACCEPTED, false)) {
                accept.run();
                return;
            }
            ZaloUi.confirm(context, dark, vi ? "Gửi " + chosen + " lần?" : "Send " + chosen + " times?",
                vi ? "Người nhận có thể thấy phiền và Zalo có thể hạn chế tài khoản của bạn. Bạn tự chịu rủi ro."
                    : "It can bother the other person, and Zalo may restrict your account. You take this risk yourself.",
                vi ? "Hủy" : "Cancel", vi ? "Tôi hiểu" : "I understand", null, () -> {
                    prefs.edit().putBoolean(NezumiPrefs.REACTION_REPEAT_ACCEPTED, true).apply();
                    accept.run();
                });
        });
        ZaloForm.showDialog(dialog, box, context);
    }

    /** A labelled number field over a line of ready values, shown with {@code unit}; the one in the field is highlighted. */
    private static EditText addNumber(LinearLayout content, Context context, boolean dark, boolean vi, String label,
            String value, int inputType, boolean last, String unit, String... ready) {
        TextView name = small(context, label, dark);
        name.setPadding(0, ZaloUi.px(context, 14), 0, ZaloUi.px(context, 6));
        content.addView(name);
        EditText field = ZaloForm.field(context, dark, content, inputType, value, null, last, vi);
        field.setSelectAllOnFocus(true);
        field.setContentDescription(label);
        LinearLayout chips = new LinearLayout(context);
        chips.setPadding(0, ZaloUi.px(context, 8), 0, 0);
        Runnable highlight = () -> {
            for (int index = 0; index < ready.length; index++) {
                boolean chosen = ready[index].contentEquals(field.getText());
                TextView chip = (TextView) chips.getChildAt(index);
                chip.setSelected(chosen);
                chip.setTextColor(chosen ? ZaloUi.onAccentColor(dark) : ZaloUi.primaryText(context, dark));
                chip.setBackgroundTintList(chosen ? ColorStateList.valueOf(ZaloUi.accentColor(dark)) : null);
            }
        };
        for (String choice : ready) {
            TextView chip = ZaloUi.button(context, choice + unit, false, dark);
            chip.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ZaloUi.px(context, 40), 1);
            if (chips.getChildCount() > 0) params.leftMargin = ZaloUi.px(context, 6);
            chips.addView(chip, params);
            chip.setOnClickListener(view -> {
                field.setText(choice);
                field.setSelection(field.length());
            });
        }
        content.addView(chips);
        highlight.run();
        field.addTextChangedListener(new Typed(highlight));
        return field;
    }

    private static View warningCard(Context context, boolean dark, boolean vi) {
        int color = dark ? 0xFFFFD591 : 0xFF7A4B00;
        LinearLayout card = new LinearLayout(context);
        card.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 12), ZaloUi.px(context, 12), ZaloUi.px(context, 12));
        card.setBackground(rounded(context, dark ? 0xFF3A2C12 : 0xFFFFF3DC));
        Drawable icon = ZaloUi.icon(context, "warning", dark);
        if (icon != null) {
            icon.setTint(dark ? 0xFFFFB547 : 0xFFD97706);
            addIcon(card, context, icon, 20, 10);
        }
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView title = small(context, vi ? "Gửi nhiều lần có rủi ro" : "Sending many has risks", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        title.setTextColor(color);
        words.addView(title);
        TextView body = small(context, vi
            ? "• Làm phiền người nhận\n• Zalo có thể hạn chế tài khoản\nBạn tự chịu rủi ro khi dùng."
            : "• Bothers the other person\n• Zalo may restrict your account\nYou take this risk yourself.", dark);
        body.setTextColor(color);
        body.setLineSpacing(0, 1.2f);
        body.setPadding(0, ZaloUi.px(context, 4), 0, 0);
        words.addView(body);
        card.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = ZaloUi.px(context, 16);
        card.setLayoutParams(params);
        return card;
    }

    /** {@code raw} seconds, with a comma or a dot, in milliseconds; null when it is not a number in range. */
    static Integer parseDelay(String raw) {
        try {
            BigDecimal millis = new BigDecimal(raw.trim().replace(',', '.')).movePointRight(3);
            return millis.compareTo(BigDecimal.valueOf(MIN_DELAY_MS)) < 0
                || millis.compareTo(BigDecimal.valueOf(MAX_DELAY_MS)) > 0 ? null : (Integer) millis.intValue();
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    static String seconds(int millis, boolean vi) {
        String seconds = BigDecimal.valueOf(millis, 3).stripTrailingZeros().toPlainString();
        return vi ? seconds.replace('.', ',') : seconds;
    }

    /**
     * Right after the sheet sent what was picked, an emoji or a text, for the first time: sends the others while this
     * screen stays open. {@code reaction} is an {@code m9l}, {@code b} its code.
     */
    public static void sent(Object message, Object reaction, boolean wholeAlbum) {
        int times = count;
        count = 1;
        if (times <= 1) return;
        // Once the sheet, which closes right after this, is out of the way.
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Activity activity = UpdateChecker.resumedActivity();
                if (activity == null) return;
                String code = (String) reaction.getClass().getField("b").get(reaction);
                new Repeat(activity, message, wholeAlbum, code, times, delay(activity),
                    ZaloEnv.isVietnamese(Patch.CUSTOM_REACTIONS, activity)).show();
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CUSTOM_REACTIONS, TAG, "sending several reactions failed", failure);
            }
        });
    }

    /** Also tells the user when there is no network. */
    private static boolean online() throws ReflectiveOperationException {
        return (Boolean) Class.forName("an5").getMethod("D", boolean.class).invoke(null, true);
    }

    /** Counts up in a dialog with a Stop button. Leaving the screen, closing the dialog or losing the network stops it. */
    private static final class Repeat implements Runnable {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Activity activity;
        private final Object message;
        private final boolean wholeAlbum;
        private final String reaction;
        private final int count;
        private final int delay;
        private final boolean vi;
        private final Dialog dialog;
        private final TextView progress;
        private final ProgressBar bar;
        private int sent = 1;

        Repeat(Activity activity, Object message, boolean wholeAlbum, String reaction, int count, int delay, boolean vi) {
            this.activity = activity;
            this.message = message;
            this.wholeAlbum = wholeAlbum;
            this.reaction = reaction;
            this.count = count;
            this.delay = delay;
            this.vi = vi;
            boolean dark = ZaloUi.isDarkMode(activity);
            dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(false);
            LinearLayout box = ZaloForm.box(activity, dark);
            progress = ZaloUi.text(activity, "", dark);
            progress.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            box.addView(progress);
            bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(count);
            bar.setProgressTintList(ColorStateList.valueOf(ZaloUi.accentColor(dark)));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barParams.topMargin = ZaloUi.px(activity, 12);
            box.addView(bar, barParams);
            TextView stop = ZaloUi.button(activity, vi ? "Dừng" : "Stop", true, dark);
            LinearLayout.LayoutParams stopParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            stopParams.gravity = Gravity.END;
            stopParams.topMargin = ZaloUi.px(activity, 16);
            box.addView(stop, stopParams);
            stop.setOnClickListener(view -> dialog.dismiss());
            dialog.setOnDismissListener(closed -> handler.removeCallbacks(this));
            ZaloForm.showDialog(dialog, box, activity);
        }

        void show() {
            progress.setText(TextUtils.concat(vi ? "Đã gửi " : "Sent ",
                DefaultReaction.picture(reaction, progress.getTextSize()), "  " + sent + "/" + count));
            bar.setProgress(sent);
            handler.postDelayed(this, delay);
        }

        @Override
        public void run() {
            try {
                if (sent < count && UpdateChecker.resumedActivity() == activity && online()) {
                    Class<?> type = Class.forName("m9l");
                    Class.forName("nog").getMethod("y0", Class.forName("h04"), type, int.class, boolean.class,
                            Class.forName("org.json.JSONObject"))
                        .invoke(null, message, DefaultReaction.create(reaction), 9, wholeAlbum, null);
                    sent++;
                    show();
                    return;
                }
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CUSTOM_REACTIONS, TAG, "stopped after " + sent + " reactions", failure);
            }
            if (!activity.isDestroyed()) dialog.dismiss();
        }
    }
}
