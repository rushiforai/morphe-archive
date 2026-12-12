package app.voidhack.extension.discord.translation;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Spanned;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.BitSet;
import java.util.regex.Pattern;

public final class MessageTranslationView {
    private static final Pattern RAW_SPOILER = Pattern.compile("\\|\\|.*?\\|\\|", Pattern.DOTALL);

    public static View wrap(TextView content) {
        return new MessageRow(content);
    }

    public static void bind(TextView content, Spanned body, Class<?> spoilerSpan) {
        if (!(content.getParent() instanceof MessageRow)) return;
        MessageRow row = (MessageRow) content.getParent();
        row.bind(visibleText(body, spoilerSpan), content.getCurrentTextColor());
    }

    public static void clear(TextView content) {
        if (content.getParent() instanceof MessageRow) {
            ((MessageRow) content.getParent()).bind("", content.getCurrentTextColor());
        }
    }

    private static String visibleText(Spanned body, Class<?> spoilerSpan) {
        BitSet hidden = new BitSet();
        for (Object span : body.getSpans(0, body.length(), spoilerSpan)) {
            int start = body.getSpanStart(span);
            int end = body.getSpanEnd(span);
            if (start >= 0 && end > start) hidden.set(start, end);
        }
        StringBuilder text = new StringBuilder(body.length());
        int offset = 0;
        for (int start = hidden.nextSetBit(0); start >= 0; start = hidden.nextSetBit(offset)) {
            text.append(body, offset, start).append(' ');
            offset = hidden.nextClearBit(start);
        }
        text.append(body, offset, body.length());
        return RAW_SPOILER.matcher(text).replaceAll(" ").replace('\uFFFC', ' ').trim();
    }

    private static final class MessageRow extends LinearLayout {
        private final ImageButton translate;
        private String body = "";
        private int buttonColor;

        MessageRow(TextView content) {
            super(content.getContext());
            setOrientation(HORIZONTAL);
            setGravity(Gravity.TOP);
            setBaselineAligned(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(content, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            translate = new ImageButton(getContext());
            translate.setMinimumWidth(0);
            translate.setMinimumHeight(0);
            translate.setPadding(dp(12), dp(3), dp(12), dp(9));
            translate.setScaleType(ImageView.ScaleType.FIT_CENTER);
            translate.setBackgroundTintList(null);
            translate.setStateListAnimator(null);
            translate.setVisibility(GONE);
            boolean japanese = "ja".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
            translate.setContentDescription(japanese ? "メッセージを翻訳" : "Translate message");
            translate.setOnClickListener(view -> {
                Activity activity = findActivity(getRootView().getContext());
                if (activity == null) activity = findActivity(getContext());
                if (activity != null && !body.isEmpty()) new TranslationDialogs(activity).showMessage(body);
            });
            LayoutParams buttonLayout = new LayoutParams(dp(44), dp(32));
            buttonLayout.setMarginStart(dp(4));
            addView(translate, buttonLayout);
        }

        void bind(String text, int color) {
            body = text.codePoints().anyMatch(Character::isLetterOrDigit) ? text : "";
            translate.setVisibility(body.isEmpty() ? GONE : VISIBLE);
            if (color != buttonColor || translate.getBackground() == null) {
                buttonColor = color;
                TranslationSheet.setIcon(translate, TranslationSheet.LANGUAGE_ICON, color);
                GradientDrawable mask = new GradientDrawable();
                mask.setCornerRadius(dp(10));
                mask.setColor(Color.WHITE);
                translate.setBackground(new RippleDrawable(ColorStateList.valueOf((color & 0x00ffffff) | 0x30000000), null, mask));
            }
        }

        private int dp(int size) {
            return Math.round(getResources().getDisplayMetrics().density * size);
        }
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) break;
            context = base;
        }
        return null;
    }

    private MessageTranslationView() {}
}
