package app.southstar21.extension.instagram.liquidglass;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import app.southstar21.extension.shared.community.CommunityPatch;
import app.southstar21.extension.shared.community.Pages;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** A garage's sheets: share a look, name one, load a code, a saved look's menu. One at a time. */
final class GarageSheets {
    private final Garage garage;
    /** Closes the open sheet, or null. */
    private Runnable shut;
    /** Whether a sheet's window is up (open or closing), and the sheet waiting for it to go. */
    private boolean up;
    private Runnable next;

    GarageSheets(Garage garage) {
        this.garage = garage;
    }

    /** Opens a sheet and returns it to fill. {@code typing}: it has a field to type in. */
    LinearLayout open(String title, boolean typing) {
        LinearLayout card = new LinearLayout(garage.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        // Its card and corners come from BottomSheet.
        card.setPadding(dp(20), dp(8), dp(20), dp(18));
        View handle = new View(garage.activity);
        handle.setBackground(Garage.round(garage.pal.off, dp(3)));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(16);
        card.addView(handle, handleLp);
        TextView head = Fluid.text(garage.activity, title, 20, garage.pal.text, Fluid.BOLD);
        head.setGravity(Gravity.CENTER);
        head.setSingleLine(true);
        head.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        Runnable show = () -> {
            Runnable[] mine = new Runnable[1];
            mine[0] = BottomSheet.present(garage.activity, card, garage.pal.dark ? 0.45f : 0.3f, garage.pal.dark, typing, () -> {
                if (shut == mine[0]) shut = null;
                up = false;
                // One opened from this one (Rename from a look's menu) comes up now it's gone.
                Runnable then = next;
                next = null;
                if (then != null && !garage.closing) then.run();
            });
            shut = mine[0];
            up = true;
        };
        if (up) {
            next = show;
            close();
        } else {
            show.run();
        }
        return card;
    }

    void close() {
        Runnable close = shut;
        shut = null;
        if (close != null) close.run();
    }

    TextView words(String s) {
        TextView say = Fluid.text(garage.activity, s, 14, garage.pal.sub, Fluid.REGULAR);
        say.setGravity(Gravity.CENTER);
        say.setLineSpacing(0, 1.15f);
        say.setPadding(dp(8), dp(8), dp(8), 0);
        return say;
    }

    /** Two buttons side by side. */
    LinearLayout pair(View left, View right) {
        LinearLayout row = new LinearLayout(garage.activity);
        row.addView(left, new LinearLayout.LayoutParams(0, dp(52), 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lp.setMarginStart(dp(10));
        row.addView(right, lp);
        return row;
    }

    LinearLayout.LayoutParams below(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        return lp;
    }

    private TextView button(String label, boolean primary, Runnable action) {
        return Fluid.cardButton(garage.activity, garage.pal, label, primary, action);
    }

    /** A few things to do with {@code title}; the last one in red. One pick: taps still land while it slides away. */
    void menu(String title, String[] items, String[] glyphs, IntConsumer then) {
        LinearLayout card = open(title, false);
        boolean[] picked = {false};
        for (int i = 0; i < items.length; i++) {
            int index = i;
            int ink = i == items.length - 1 ? garage.pal.danger : garage.pal.text;
            LinearLayout row = new LinearLayout(garage.activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dp(18), 0, dp(16), 0);
            row.setBackground(Garage.round(garage.pal.track, dp(20)));
            row.addView(new GarageGlyph(garage.activity, glyphs[i], ink), new LinearLayout.LayoutParams(dp(21), dp(21)));
            TextView word = Fluid.text(garage.activity, items[i], 16, ink, Fluid.MEDIUM);
            word.setPaddingRelative(dp(14), 0, 0, 0);
            row.addView(word);
            row.setOnClickListener(v -> {
                if (picked[0]) return;
                picked[0] = true;
                then.accept(index);
            });
            Fluid.press(row);
            LinearLayout.LayoutParams lp = below(i == 0 ? 18 : 8);
            lp.height = dp(56);
            card.addView(row, lp);
        }
    }

    private EditText field(String hint, float sp) {
        EditText field = new EditText(garage.activity);
        field.setHint(Tr.t(hint));
        field.setTextColor(garage.pal.text);
        field.setHintTextColor(garage.pal.sub);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        field.setSingleLine(true);
        GradientDrawable bg = (GradientDrawable) Garage.round(garage.pal.track, dp(18));
        bg.setStroke(dp(2), garage.pal.track);
        field.setBackground(bg);
        field.setOnFocusChangeListener((v, has) -> bg.setStroke(dp(2), has ? garage.accent : garage.pal.track));
        field.setPadding(dp(16), dp(14), dp(16), dp(14));
        field.setHighlightColor((garage.accent & 0x00FFFFFF) | 0x66000000);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(garage.accent);
            cursor.setSize(dp(2), dp(20));
            field.setTextCursorDrawable(cursor);
        }
        return field;
    }

    /** Asks for a name, the suggested one all selected and the keyboard up. */
    void name(String title, String start, String ok, Consumer<String> then) {
        LinearLayout card = open(title, true);
        EditText field = field("Name", 17);
        field.setText(start);
        field.setSelectAllOnFocus(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        card.addView(field, below(18));
        // Once: the sheet takes taps while it slides away, and a keyboard's Enter comes down and up.
        boolean[] finished = {false};
        Runnable finish = () -> {
            if (finished[0]) return;
            finished[0] = true;
            String name = SavedBuilds.clean(field.getText().toString());
            close();
            then.accept(name);
        };
        card.addView(pair(button("Cancel", false, this::close), button(ok, true, finish)), below(14));
        field.setOnEditorActionListener((v, actionId, event) -> {
            finish.run();
            return true;
        });
        // The keyboard comes up with the sheet.
        field.post(() -> {
            field.requestFocus();
            InputMethodManager imm = (InputMethodManager) garage.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    /** Takes a code; {@code then} gets the name that came with it, or null, and its values. */
    void load(BiConsumer<String, Map<String, Integer>> then) {
        BuildCode codes = garage.kind.codes;
        LinearLayout card = open("Load a code", true);
        card.addView(words("Paste a code someone shared. It goes on the stage first, and your bar stays as it is until you tap Apply."));
        EditText field = field(codes.prefix + "…", 16);
        field.setTypeface(Typeface.MONOSPACE);
        field.setTextDirection(View.TEXT_DIRECTION_LTR);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        field.setImeOptions(EditorInfo.IME_ACTION_GO);
        field.setContentDescription(Tr.t("Code"));
        card.addView(field, below(18));
        TextView error = Fluid.text(garage.activity, "", 13, garage.pal.danger, Fluid.REGULAR);
        error.setPadding(dp(4), dp(8), dp(4), 0);
        error.setVisibility(View.GONE);
        card.addView(error);
        Consumer<String> fail = why -> {
            error.setText(Tr.t(why));
            error.setVisibility(View.VISIBLE);
            ((GradientDrawable) field.getBackground()).setStroke(dp(2), garage.pal.danger);
            field.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        };
        // A whole shared message holds the look's name too; the field shows only the code.
        String[] pasted = {null};
        boolean[] loaded = {false};
        Runnable load = () -> {
            if (loaded[0]) return;
            String text = field.getText().toString();
            try {
                Map<String, Integer> values = codes.read(text);
                String from = pasted[0] != null && text.equals(codes.findIn(pasted[0])) ? pasted[0] : text;
                loaded[0] = true;
                close();
                then.accept(codes.nameFrom(from), values);
            } catch (BuildCode.BadCode e) {
                fail.accept(e.getMessage());
            }
        };
        TextView paste = button("Paste", false, () -> {
            ClipboardManager clipboard = (ClipboardManager) garage.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = clipboard != null ? clipboard.getPrimaryClip() : null;
            CharSequence got = clip != null && clip.getItemCount() > 0 ? clip.getItemAt(0).coerceToText(garage.activity) : null;
            if (got == null || got.length() == 0) {
                fail.accept("Nothing to paste: copy a code first.");
                return;
            }
            pasted[0] = got.toString();
            String code = codes.findIn(pasted[0]);
            field.setText(code != null ? code : pasted[0]);
            field.setSelection(field.getText().length());
            if (code != null) load.run();
        });
        card.addView(pair(paste, button("Load", true, load)), below(14));
        field.setOnEditorActionListener((v, actionId, event) -> {
            load.run();
            return true;
        });
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (error.getVisibility() == View.GONE) return;
                error.setVisibility(View.GONE);
                ((GradientDrawable) field.getBackground()).setStroke(dp(2), field.hasFocus() ? garage.accent : garage.pal.track);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /** A look to share: its picture, its code to copy, and ways to send it. */
    void share(String name, String code) {
        BuildCode codes = garage.kind.codes;
        Map<String, Integer> values;
        try {
            values = garage.loadable(codes.read(code));
        } catch (BuildCode.BadCode e) {
            return;
        }
        LinearLayout card = open(name, false);
        GarageTile picture = new GarageTile(garage.activity, garage.pal, garage.kind.style(values));
        garage.picture(picture::setPicture);
        LinearLayout.LayoutParams pictureLp = below(10);
        pictureLp.height = dp(168);
        pictureLp.setMarginStart(-dp(GarageTile.ROOM_DP));
        pictureLp.setMarginEnd(-dp(GarageTile.ROOM_DP));
        card.addView(picture, pictureLp);
        TextView text = Fluid.text(garage.activity, code, 16, garage.pal.text, Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        text.setGravity(Gravity.CENTER);
        text.setTextDirection(View.TEXT_DIRECTION_LTR);
        text.setPadding(dp(8), dp(8), dp(8), 0);
        card.addView(text);
        TextView[] copy = new TextView[1];
        copy[0] = button("Copy code", false, () -> {
            ClipboardManager clipboard = (ClipboardManager) garage.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText("Code", code));
            Garage.tick(copy[0]);
            copy[0].setText(Tr.t("Copied"));
            garage.handler.postDelayed(() -> copy[0].setText(Tr.t("Copy code")), 1600);
        });
        // Community takes the glass's looks only.
        boolean community = !garage.kind.expressive && CommunityPatch.isIncluded();
        TextView send = button("Send", !community, () -> {
            Intent intent = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, codes.shareText(name, code));
            try {
                garage.activity.startActivity(Intent.createChooser(intent, Tr.f("Share “%s”", name)));
            } catch (RuntimeException ignored) {
                // Nothing to share with: the code is still there to copy.
            }
        });
        if (community) {
            TextView everyone = button("Share to Community", true, () -> {
                close();
                // Once this sheet has gone down.
                garage.handler.postDelayed(() -> Pages.shareBuild(garage.activity, name, code), 280);
            });
            LinearLayout.LayoutParams lp = below(16);
            lp.height = dp(52);
            card.addView(everyone, lp);
        }
        card.addView(pair(copy[0], send), below(community ? 10 : 16));
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
