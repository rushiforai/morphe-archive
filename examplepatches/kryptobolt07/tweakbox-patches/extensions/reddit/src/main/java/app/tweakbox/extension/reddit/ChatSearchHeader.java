package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.resource;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Constructs the search controls. The mode owns input actions and navigation. */
final class ChatSearchHeader extends LinearLayout {
    final View erase;
    final View back;
    final LinearLayout pill;
    final ImageView searchGlass;
    final ChatSearchField pillScroller;
    final LinearLayout filterChips;
    final EditText input;
    final ChatClearButton clear;
    final ChatLoadingBar progressBar;
    final FrameLayout slidersAnchor;
    final ImageView slidersIcon;
    final TextView slidersBadge;
    final TextView applySelection;

    ChatSearchHeader(Context ctx, int background, String hint) {
        super(ctx);
        int iconColor = color(ctx, "rdt_nav_icon_color");
        int hintColor = color(ctx, "rdt_hint_text_color");
        int fieldColor = color(ctx, "rdt_field_color");
        int primaryColor = accent(ctx);
        int bodyColor = color(ctx, "rdt_body_text_color");
        setOrientation(LinearLayout.HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackgroundColor(background);
        setClickable(true);
        setPaddingRelative(dp(ctx, 4), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        progressBar = new ChatLoadingBar(this, accent(ctx), dp(ctx, 2));

        back = iconButton(ctx, "icon_arrow_back_24", iconColor, "close");
        if (Diagnostics.RECORDING) Diagnostics.watch(back, "search.back");
        addView(back, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));

        pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(ctx, 40));
        GradientDrawable pillShape = new GradientDrawable();
        pillShape.setCornerRadius(dp(ctx, 20));
        pillShape.setColor(fieldColor);
        pill.setBackground(pillShape);
        // Chips scroll under the rounded ends instead of over them.
        pill.setClipToOutline(true);

        searchGlass = new ImageView(ctx);
        searchGlass.setImageResource(icon(ctx, "icon_search_24"));
        searchGlass.setImageTintList(ColorStateList.valueOf(hintColor));
        searchGlass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams glassParams = new LinearLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18));
        glassParams.setMarginStart(dp(ctx, 12));
        glassParams.setMarginEnd(dp(ctx, 6));
        pill.addView(searchGlass, glassParams);

        pillScroller = new ChatSearchField(ctx);
        filterChips = pillScroller.chips;
        input = pillScroller.editor;
        input.setBackground(null);
        input.setPadding(dp(ctx, 2), 0, dp(ctx, 4), 0);
        input.setMinWidth(0);
        input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        input.setIncludeFontPadding(false);
        input.setTextAppearance(resource(ctx, "style", "TextAppearance.RedditBase.Body"));
        input.setTextColor(bodyColor);
        input.setHintTextColor(hintColor);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(primaryColor);
            cursor.setSize(dp(ctx, 2), dp(ctx, 20));
            input.setTextCursorDrawable(cursor);
        }
        input.setHint(hint);
        input.setContentDescription(hint);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        if (Diagnostics.RECORDING) Diagnostics.watch(input, "search.editor");
        pill.addView(pillScroller, new LinearLayout.LayoutParams(0, -1, 1f));

        erase = iconButton(ctx, "icon_close_24", hintColor, "clear");
        if (Diagnostics.RECORDING) Diagnostics.watch(erase, "search.erase");
        clear = new ChatClearButton(ctx, erase);
        pill.addView(clear, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(0, dp(ctx, 40), 1);
        pillParams.setMarginEnd(dp(ctx, 6));
        addView(pill, pillParams);

        // Separate trailing circular sliders button (>= 48dp touch target) with badge
        slidersAnchor = new FrameLayout(ctx);
        slidersAnchor.setClickable(true);
        slidersAnchor.setFocusable(true);
        CharSequence filterDesc = ctx.getText(string(ctx, "action_filters"));
        slidersAnchor.setContentDescription(filterDesc);
        slidersAnchor.setTooltipText(filterDesc);
        if (Diagnostics.RECORDING) Diagnostics.watch(slidersAnchor, "search.filters");

        slidersIcon = new ImageView(ctx);
        slidersIcon.setScaleType(ImageView.ScaleType.CENTER);
        slidersIcon.setImageResource(icon(ctx, "icon_filter_24"));
        slidersIcon.setImageTintList(ColorStateList.valueOf(bodyColor));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(fieldColor);
        slidersIcon.setBackground(circle);
        slidersIcon.setForeground(ctx.getDrawable(attribute(ctx, android.R.attr.selectableItemBackgroundBorderless)));
        slidersAnchor.addView(slidersIcon, new FrameLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40), Gravity.CENTER));

        slidersBadge = text(ctx, "Meta");
        slidersBadge.setTextColor(Color.WHITE);
        slidersBadge.setTypeface(slidersBadge.getTypeface(), Typeface.BOLD);
        slidersBadge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(primaryColor);
        slidersBadge.setBackground(badgeBg);
        slidersBadge.setVisibility(View.GONE);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18), Gravity.TOP | Gravity.END);
        bp.topMargin = dp(ctx, 2);
        bp.setMarginEnd(dp(ctx, 2));
        slidersAnchor.addView(slidersBadge, bp);
        addView(slidersAnchor, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));
        applySelection = text(ctx, "Body.Small");
        applySelection.setText(string(ctx, "apply"));
        applySelection.setTypeface(applySelection.getTypeface(), Typeface.BOLD);
        applySelection.setGravity(Gravity.CENTER);
        applySelection.setTextColor(accent(ctx));
        applySelection.setMinWidth(dp(ctx, 48));
        applySelection.setVisibility(View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(applySelection, "search.apply");
        addView(applySelection, new LinearLayout.LayoutParams(-2, dp(ctx, 48)));
    }

    static View iconButton(Context ctx, String drawable, int tint, String description) {
        ImageButton button = new ImageButton(ctx);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setImageResource(icon(ctx, drawable));
        button.setImageTintList(ColorStateList.valueOf(tint));
        button.setBackgroundResource(attribute(ctx, android.R.attr.selectableItemBackgroundBorderless));
        CharSequence label = ctx.getText(string(ctx, "action_" + description));
        button.setContentDescription(label);
        button.setTooltipText(label);
        return button;
    }
}
