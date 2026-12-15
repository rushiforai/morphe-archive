package app.morphe.extension.syncforreddit.ui.filters;

import android.text.InputType;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.material_dialogs.base.AbstractInputDialogBottomSheet;

import app.morphe.extension.shared.Logger;

/**
 * Asks for a score limit of the reader's own, in Sync's own sheet for typing one thing in.
 *
 * <p><b>It must stay public with a public no-argument constructor.</b> Sync's sheet helper
 * builds a sheet with {@code Class.newInstance()}, and androidx rebuilds a fragment from its
 * class name after the process has been away. Which limit it is asking about therefore travels
 * in the sheet's own arguments, as the setting's key.
 *
 * @noinspection unused
 */
public final class ScoreLimitInput extends AbstractInputDialogBottomSheet {
    /** Required: a public no-argument constructor is how Sync's helper builds a sheet. */
    public ScoreLimitInput() {}

    /** The furthest a limit may be from nought either way. */
    private static final int FURTHEST = 1_000_000;

    /** What to run once this has saved, for the screen that put it up. One at a time. */
    @Nullable
    private static Runnable afterwards;

    /** Shows it, the way Sync shows every one of its own sheets. */
    static void show(FragmentManager manager, String key, Runnable then) {
        afterwards = then;
        s9.g.g(ScoreLimitInput.class, manager, key);
    }

    private boolean low() {
        return ContentFilters.LOWEST_KEY.equals(V3());
    }

    public String getTitle() {
        return low() ? "Filter comments scored below" : "Filter comments scored above";
    }

    public String b() {
        return "Save";
    }

    public String c() {
        return "A whole number, such as " + (low() ? "-3" : "250");
    }

    /** The field takes a number, and starts from the limit already set, if it is one of ours. */
    @Override
    public void E4() {
        try {
            EditText field = field();
            if (field != null) {
                field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
            }
            Integer set = ContentFilters.limitOf(V3());
            if (set != null) {
                H4(Integer.toString(set));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "filters: could not ready the number sheet: " + ex);
        }
    }

    @Override
    public void F4(String typed) {
        Integer number = parse(typed);
        if (number == null) {
            EditText field = field();
            if (field != null) {
                field.setError("Type a whole number between -1,000,000 and 1,000,000");
            }
            return;
        }
        try {
            ContentFilters.setLimit(V3(), number);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "filters: could not save the limit: " + ex);
        }
        told();
        x3();
    }

    /**
     * Closes the sheet, with the keyboard put away first.
     *
     * <p>Sync's Cancel closes the sheet and leaves the keyboard to notice afterwards, so the
     * number pad stayed on the screen as the sheet slid away, and for a frame turned into the
     * full keyboard before it went: the field it belonged to was gone, and its number type with
     * it. Saving closes through here as well.
     */
    @Override
    public void x3() {
        try {
            EditText field = field();
            if (field != null) {
                android.view.inputmethod.InputMethodManager keyboard =
                        (android.view.inputmethod.InputMethodManager) field.getContext()
                                .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (keyboard != null) {
                    keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "filters: could not put the keyboard away: " + ex);
        }
        super.x3();
    }

    /** @return The number typed, or null where it is not a whole number within reach. */
    @Nullable
    static Integer parse(@Nullable String typed) {
        if (typed == null) {
            return null;
        }
        String said = typed.trim().replace(",", "").replace('−', '-');
        if (!said.matches("[+-]?\\d{1,7}")) {
            return null;
        }
        int number = Integer.parseInt(said.startsWith("+") ? said.substring(1) : said);
        return Math.abs(number) > FURTHEST ? null : number;
    }

    /** The sheet's field, which keeps the name ButterKnife gave it. */
    @Nullable
    private EditText field() {
        try {
            Object found = AbstractInputDialogBottomSheet.class
                    .getField("mTextInputEditText").get(this);
            return found instanceof EditText ? (EditText) found : null;
        } catch (Throwable ex) {
            return null;
        }
    }

    private static void told() {
        Runnable what = afterwards;
        afterwards = null;
        if (what != null) {
            try {
                what.run();
            } catch (Throwable ex) {
                Logger.printInfo(() -> "filters: nothing to tell about the limit: " + ex);
            }
        }
    }
}
