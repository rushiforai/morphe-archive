package app.noam.extension.bump;

import android.content.Context;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.Predicate;

/** Noam's Patches, drawn like one of Bump's own settings screens. Used by the screen and by the dialog. */
final class PatchesMenu {
    private PatchesMenu() {
    }

    static View build(Context context, Runnable close) {
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Ui.BACKGROUND);
        // Takes the focus a text box gives up, and keeps the keyboard closed when the menu opens.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(Ui.screenTitle(context, "Noam's Patches"));

        if (Features.premium()) {
            LinearLayout club = Ui.card(context);
            club.addView(Ui.switchRow(context, "Client side premium unlock",
                    "Only on this phone. The server still knows.", Premium.KEY));
            list.addView(Ui.section(context, "Bump Club"));
            list.addView(club);
        }

        LinearLayout privacy = Ui.card(context);
        if (Features.hideViews()) {
            privacy.addView(Ui.switchRow(context, "Hide that I looked",
                    "At a friend's profile or spot on the map.", Views.KEY, on -> Views.refresh()));
        }
        if (Features.battery()) {
            privacy.addView(Ui.switchRow(context, "Hide my battery",
                    "Friends see this percent, not charging.", Battery.KEY));
            privacy.addView(field(context, "100", Battery.PERCENT_KEY, "100", InputType.TYPE_CLASS_NUMBER,
                    "From 0 to 100", "Pick a whole number from 0 to 100",
                    text -> Battery.parse(text) >= 0, null, null));
        }
        if (Features.hideCalls()) {
            privacy.addView(Ui.switchRow(context, "Hide my calls",
                    "Friends don't see when you're on a call.", Calls.KEY, on -> Calls.refresh()));
        }
        if (Features.closedLocation()) {
            privacy.addView(Ui.switchRow(context, "No location while closed",
                    "Bump follows you only while it's open.", ClosedLocation.KEY));
        }
        if (Features.fakeLocation()) {
            privacy.addView(Ui.switchRow(context, "Fake my location",
                    "Hold a spot on the map to move there.", FakeLocation.KEY, on -> {
                if (!on) FakeLocation.backToReal();
            }));
            privacy.addView(field(context, "Latitude, longitude", FakeLocation.POINT_KEY, "",
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                    "Or paste a spot from Google Maps to move there", "Not a spot yet, like 32.0853, 34.7818",
                    text -> FakeLocation.parse(text) != null, FakeLocation::typed,
                    () -> FakeLocation.faking() ? null : "Your location"));
        }
        if (privacy.getChildCount() > 0) {
            list.addView(Ui.section(context, "Privacy"));
            list.addView(privacy);
        }

        LinearLayout friends = Ui.card(context);
        if (Features.friendsMusic()) {
            friends.addView(Ui.switchRow(context, "See friends' music", "Without connecting Spotify.", Music.KEY));
        }
        if (Features.friendStickers()) {
            friends.addView(Ui.switchRow(context, "Friends' stickers on the side",
                    "Small lines. Tap one to say you got it.", FriendStickers.KEY));
        }
        if (Features.stickerSpam()) {
            friends.addView(Ui.switchRow(context, "Sticker bursts",
                    "Hold through 3, 2, 1, then type how many.", StickerSpam.KEY));
        }
        if (friends.getChildCount() > 0) {
            list.addView(Ui.section(context, "Friends"));
            list.addView(friends);
        }

        if (Features.hiddenFeatures()) {
            LinearLayout hidden = Ui.card(context);
            for (String[] feature : Hidden.FEATURES) {
                hidden.addView(Ui.switchRow(context, feature[1], feature[2], Hidden.key(feature[0])));
            }
            list.addView(Ui.section(context, "Hidden features"));
            list.addView(hidden);
        }

        if (Features.freeMap() && FreeMap.needed()) {
            TextView map = Ui.text(context, "Map: " + FreeMap.CREDIT + ". Satellite: " + FreeMap.PHOTOS + ".", 13, Ui.SUBTEXT, false);
            map.setLineSpacing(Ui.dp(context, 3), 1f);
            map.setPadding(Ui.dp(context, 16), Ui.dp(context, 4), Ui.dp(context, 16), 0);
            map.setOnClickListener(view -> FreeMap.showLicense(context));
            list.addView(map);
        }

        ScrollView scroll = new ScrollView(context);
        scroll.setClipToPadding(false);
        scroll.addView(list);
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Keeps the status bar readable over the scrolled list: solid behind the bar, then a short fade.
        View scrim = new View(context);
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {Ui.BACKGROUND, Ui.BACKGROUND, Ui.BACKGROUND & 0x00FFFFFF}));
        FrameLayout.LayoutParams scrimParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP);
        root.addView(scrim, scrimParams);

        int size = Ui.dp(context, 64);
        View closeButton = Ui.closeButton(context, 64, view -> close.run());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        root.addView(closeButton, closeParams);

        int side = Ui.dp(context, 16);
        // Bump draws edge to edge: the list scrolls under the bars, the close button floats above the navigation bar.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            scroll.setPadding(side + bars.left, bars.top, side + bars.right,
                    Math.max(bars.bottom, ime.bottom) + size + Ui.dp(context, 32));
            scrimParams.height = bars.top + Ui.dp(context, 24);
            scrim.setLayoutParams(scrimParams);
            closeParams.bottomMargin = bars.bottom + Ui.dp(context, 16);
            closeButton.setLayoutParams(closeParams);
            // The keyboard covers the lower half: the box being typed in moves up above it, with its note.
            View input = scroll.findFocus();
            if (ime.bottom > 0 && input instanceof EditText) {
                scroll.post(() -> {
                    View box = (View) input.getParent();
                    Rect area = new Rect(0, 0, box.getWidth(), box.getHeight());
                    scroll.offsetDescendantRectToMyCoords(box, area);
                    int hidden = area.bottom - scroll.getScrollY() - (scroll.getHeight() - ime.bottom);
                    if (hidden > 0) scroll.smoothScrollBy(0, hidden);
                });
            }
            return insets;
        });
        return root;
    }

    /**
     * A text box inside a card. What's typed is saved whenever it's valid; when the box loses focus with
     * something invalid in it, it goes back to what it held before editing, so it always shows what friends get.
     * When {@code instead} has something to say (like "Your location" while you aren't at a fake spot), the box shows
     * that in place of the saved value, and an empty box goes back to showing it.
     */
    private static LinearLayout field(Context context, String hint, String key, String fallback, int inputType,
            String help, String invalid, Predicate<String> valid, java.util.function.Consumer<String> typed,
            java.util.function.Supplier<String> instead) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Ui.dp(context, 20), 0, Ui.dp(context, 20), Ui.dp(context, 14));

        EditText input = new EditText(context);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setInputType(inputType);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        input.setTypeface(Ui.medium(context));
        input.setTextColor(Ui.TEXT);
        input.setHintTextColor(Ui.MUTED);
        int height = Ui.dp(context, 50);
        input.setBackground(Ui.rounded(Ui.BACKGROUND, height / 2f));
        input.setPadding(Ui.dp(context, 18), 0, Ui.dp(context, 18), 0);
        String shown = instead == null ? null : instead.get();
        if (shown != null) {
            input.setHint(shown);
            input.setHintTextColor(Ui.TEXT);
        } else {
            input.setText(Utils.getString(key, fallback));
        }
        box.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));

        TextView note = Ui.text(context, help, 13, Ui.CARD_SUBTEXT, false);
        note.setPadding(Ui.dp(context, 18), Ui.dp(context, 8), 0, 0);
        box.addView(note);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                boolean ok = valid.test(text.toString());
                if (ok) {
                    Utils.setString(key, text.toString().trim());
                    // Only what's typed, not the old value put back when the box is left with a mistake in it.
                    if (typed != null && input.hasFocus()) typed.accept(text.toString().trim());
                }
                boolean showError = !ok && text.length() > 0;
                note.setText(showError ? invalid : help);
                note.setTextColor(showError ? Ui.ERROR : Ui.CARD_SUBTEXT);
            }
        });
        // Typing 250 passes through a valid 25 on the way; an invalid finish goes back to what was there before.
        String[] before = {null};
        input.setOnFocusChangeListener((view, focused) -> {
            if (focused) {
                before[0] = Utils.getString(key, fallback);
                return;
            }
            if (valid.test(input.getText().toString()) || before[0] == null) return;
            if (input.getText().length() == 0 && instead != null && instead.get() != null) return;
            Utils.setString(key, before[0]);
            input.setText(before[0]);
        });
        input.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) input.clearFocus();
            return false;
        });
        return box;
    }
}
