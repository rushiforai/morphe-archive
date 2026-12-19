package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

/** The end of the search field: the clear button while there is text. Loading shows in {@link ChatLoadingBar}. */
final class ChatClearButton extends FrameLayout {
    private final View clear;

    ChatClearButton(Context context, View clear) {
        super(context);
        this.clear = clear;
        addView(clear, new LayoutParams(-1, -1));
        setText(false);
    }

    void setText(boolean present) {
        clear.setVisibility(present ? VISIBLE : GONE);
        setVisibility(present ? VISIBLE : GONE);
    }
}
