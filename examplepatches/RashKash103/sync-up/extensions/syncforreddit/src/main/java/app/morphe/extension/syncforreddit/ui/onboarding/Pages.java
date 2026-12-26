package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * What pages of ours share with Sync's: finding the parts of the frame Sync draws every page in,
 * building text the way Sync's pages do, and the small label saying a page comes from Sync Up.
 */
final class Pages {
    private Pages() {}

    static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    static int id(String name) {
        return ResourceUtils.getIdentifier(ResourceType.ID, name);
    }

    /**
     * A drawable that is really there. R8 left most of Sync's unused drawables as stubs that
     * take whatever inflates them down, so each candidate is loaded before it is handed over.
     */
    static int icon(Context context, String... names) {
        for (String name : names) {
            int id = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, name);
            if (id == 0) {
                continue;
            }
            try {
                if (context.getResources().getDrawable(id, context.getTheme()) != null) {
                    return id;
                }
            } catch (Throwable stub) {
                // Try the next.
            }
        }
        return 0;
    }

    /** Text drawn in Sync's onboarding typeface, which its pages use for every word. */
    static TextView text(Context context, float sizeDp) {
        TextView text = null;
        try {
            Class<?> type = Class.forName(
                    "com.laurencedawson.reddit_sync.ui.views.text.basic.ProductSansTextView");
            Constructor<?> make = type.getConstructor(Context.class);
            text = (TextView) make.newInstance(context);
        } catch (Throwable ex) {
            text = new TextView(context);
        }
        text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sizeDp);
        return text;
    }

    /** The color Sync draws a page's description in, read off the page itself. */
    static int textColor(View page) {
        TextView title = page.findViewById(id("title"));
        return title != null ? title.getCurrentTextColor() : 0xFF000000;
    }

    /**
     * Puts a small "Sync Up" label under a page's title, in the accent Sync tints the page's icon
     * with, so a page of ours reads as part of the same onboarding while saying where it is from.
     */
    static void markAsOurs(View page) {
        try {
            TextView title = page.findViewById(id("title"));
            if (title == null || !(title.getParent() instanceof ViewGroup)) {
                return;
            }
            Context context = page.getContext();
            int accent = gb.i.q();
            TextView label = text(context, 13);
            label.setText("Sync Up");
            label.setTextColor(accent);
            label.setTypeface(label.getTypeface(), Typeface.BOLD);
            label.setLetterSpacing(0.04f);
            label.setPadding(dp(context, 10), dp(context, 3), dp(context, 10), dp(context, 4));
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(dp(context, 100));
            pill.setStroke(dp(context, 1), accent);
            label.setBackground(pill);

            ViewGroup parent = (ViewGroup) title.getParent();
            LinearLayout.LayoutParams where = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ViewGroup.MarginLayoutParams titles =
                    (ViewGroup.MarginLayoutParams) title.getLayoutParams();
            where.leftMargin = titles.leftMargin;
            where.topMargin = dp(context, 12);
            parent.addView(label, parent.indexOfChild(title) + 1, where);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "onboarding: could not mark the page: " + ex);
        }
    }

    /** The area under the chips that a page's own content goes in. */
    @Nullable
    static ViewGroup content(View page) {
        View content = page.findViewById(id("content"));
        return content instanceof ViewGroup ? (ViewGroup) content : null;
    }

    static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    static Resources resources(View page) {
        return page.getResources();
    }
}
