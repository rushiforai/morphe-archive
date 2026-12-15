package app.morphe.extension.syncforreddit.ui.navigation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.h;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The pill as it is set up, at the top of its settings, the way Sync's theme page shows its
 * colors: once for each kind of screen it can be on, each with the buttons it carries there and
 * named. It is drawn by the same code as the pill itself, and drawn again whenever one of its
 * settings changes, so it always shows what the reader will get.
 *
 * <p>Its buttons do nothing: it is a picture of the pill, not one.
 *
 * @noinspection unused
 */
public class PillPreview extends Preference {
    public PillPreview(Context context, AttributeSet attributes) {
        super(context, attributes);
        C0(false);
        WeakReference<PillPreview> self = new WeakReference<>(this);
        SyncUpSettings.whenChanged(NavigationPill.ON, () -> {
            PillPreview preview = self.get();
            if (preview != null) {
                preview.M();
            }
        });
    }

    @Override
    public void S(h holder) {
        super.S(holder);
        try {
            if (!(holder.itemView instanceof ViewGroup)) {
                return;
            }
            ViewGroup row = (ViewGroup) holder.itemView;
            row.removeAllViews();
            row.addView(draw(row.getContext()));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: could not draw the preview: " + ex);
        }
    }

    /** Every place a pill can be, in the order a reader meets them. */
    private static final Object[][] PLACES = {
            {"Main feed", PillTarget.Kind.FEED, NavigationPill.ON_FEEDS},
            {"Subreddit", PillTarget.Kind.FEED, NavigationPill.ON_FEEDS},
            {"Post", PillTarget.Kind.COMMENTS, NavigationPill.ON_POSTS},
            {"Album", PillTarget.Kind.ALBUM, NavigationPill.ON_ALBUMS},
            {"Picture or video", PillTarget.Kind.VIEWER, null},
    };

    private static View draw(Context context) {
        int words = NavigationPill.color(false);
        NavigationPill.Spec settings = NavigationPill.Spec.settings();
        boolean vertical = settings.vertical;
        boolean button = NavigationPill.BUTTON.equals(settings.style);

        // Stacked pills stand side by side, bottoms lined up as the pill keeps them; pills side
        // by side are listed one under another, right-hand ends lined up.
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(vertical ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        list.setGravity(vertical ? Gravity.BOTTOM : Gravity.START);
        // Room for the pills' shadows, which would otherwise be cut off flat.
        int shadow = NavigationPill.dp(context, 8);
        list.setPadding(shadow, shadow, shadow, shadow);
        list.setClipToPadding(false);
        list.setClipChildren(false);
        int across = context.getResources().getDisplayMetrics().widthPixels
                - NavigationPill.dp(context, 80);

        if (button) {
            NavigationPill.Spec closed = NavigationPill.Spec.preview(PillTarget.Kind.FEED);
            closed.open = false;
            if (NavigationPill.hasButtons(closed)) {
                add(context, list, "Closed", closed, vertical, across, words);
            }
        }
        int shown = 0;
        for (Object[] place : PLACES) {
            String switchKey = (String) place[2];
            if (switchKey != null && !SyncUpSettings.flag(switchKey, true)) {
                continue;
            }
            NavigationPill.Spec spec = NavigationPill.Spec.preview((PillTarget.Kind) place[1]);
            if ("Subreddit".equals(place[0])) {
                spec.leaves = true;
            }
            spec.open = button;
            if (!NavigationPill.hasButtons(spec)) {
                continue;
            }
            add(context, list, (String) place[0], spec, vertical, across, words);
            shown++;
        }
        if (shown == 0) {
            // An empty card would read as broken, so it says why instead.
            TextView none = new TextView(context);
            none.setText("No buttons are turned on for anywhere the pill is shown");
            none.setTextColor(words);
            list.addView(none);
        }

        FrameLayout screen = new FrameLayout(context);
        GradientDrawable card = new GradientDrawable();
        card.setCornerRadius(NavigationPill.dp(context, 20));
        card.setColor((words & 0x00FFFFFF) | 0x0A000000);
        screen.setBackground(card);
        int inset = NavigationPill.dp(context, 6);
        screen.setPadding(inset, inset, inset, inset);
        if (vertical) {
            // Five stacked pills and their names may be wider than a phone.
            HorizontalScrollView scroll = new HorizontalScrollView(context);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.addView(list);
            screen.addView(scroll, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER_HORIZONTAL));
        } else {
            screen.addView(list, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        FrameLayout outside = new FrameLayout(context);
        int side = NavigationPill.dp(context, 16);
        outside.setPadding(side, NavigationPill.dp(context, 8), side,
                NavigationPill.dp(context, 8));
        outside.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return outside;
    }

    /** One pill and its name: above it side by side, or up its left side when stacked. */
    private static void add(Context context, LinearLayout list, String name,
                            NavigationPill.Spec spec, boolean vertical, int across, int words) {
        LinearLayout shell = new LinearLayout(context);
        NavigationPill.Parts parts = NavigationPill.draw(context, shell, spec, null,
                vertical ? 0 : across);
        if (parts.position != null) {
            parts.position.setText("2 / 5");
        }
        // As see-through as the pill itself will be while in use.
        shell.setAlpha(NavigationPill.bright());
        int gap = NavigationPill.dp(context, 12);
        if (vertical) {
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.BOTTOM);
            // A shadow cut off at the edge of the box around it reads as a square end.
            item.setClipChildren(false);
            item.addView(new Label(context, name, words));
            LinearLayout.LayoutParams pill = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pill.leftMargin = NavigationPill.dp(context, 4);
            item.addView(shell, pill);
            LinearLayout.LayoutParams where = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (list.getChildCount() > 0) {
                where.leftMargin = gap;
            }
            list.addView(item, where);
        } else {
            TextView label = new TextView(context);
            label.setText(name);
            label.setTextColor(words);
            label.setAlpha(0.7f);
            label.setTextSize(12);
            LinearLayout.LayoutParams above = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (list.getChildCount() > 0) {
                above.topMargin = gap;
            }
            above.bottomMargin = NavigationPill.dp(context, 4);
            list.addView(label, above);
            list.addView(shell, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    /** Words written up the screen, read with the head tilted left, as a book's spine is. */
    private static final class Label extends View {
        private final String words;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Label(Context context, String words, int color) {
            super(context);
            this.words = words;
            paint.setColor(color);
            paint.setAlpha(180);
            paint.setTextSize(android.util.TypedValue.applyDimension(
                    android.util.TypedValue.COMPLEX_UNIT_SP, 12,
                    context.getResources().getDisplayMetrics()));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            Paint.FontMetrics metrics = paint.getFontMetrics();
            setMeasuredDimension((int) Math.ceil(metrics.descent - metrics.ascent),
                    (int) Math.ceil(paint.measureText(words)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.save();
            // Turned a quarter to the left about the bottom-left corner, so it reads upwards
            // and ends at the bottom, beside where the pill's kept end is.
            canvas.rotate(-90f);
            canvas.drawText(words, -getHeight(), -paint.getFontMetrics().ascent, paint);
            canvas.restore();
        }
    }

    /**
     * A small still pill, stood upright with Up, Open post, Down, and Back, for Theme management's
     * preview to show the pill's colors on its mock screens.
     *
     * @return The pill, or null where the pill is not in this build.
     */
    @androidx.annotation.Nullable
    public static View mock(Context context, int background, int icons, int button) {
        if (!NavigationPill.isPatchIncluded()) return null;
        LinearLayout shell = new LinearLayout(context);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Math.max(1, button / 6);
        shell.setPadding(pad, pad, pad, pad);
        shell.setElevation(button / 5f);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius((button + 2 * pad) / 2f);
        shape.setColor(background);
        shell.setBackground(shape);
        float stroke = Math.max(1.5f, button / 12f);
        for (PillIcon.Shape each : new PillIcon.Shape[]{
                PillIcon.Shape.UP, PillIcon.Shape.ENTER, PillIcon.Shape.DOWN,
                PillIcon.Shape.BACK}) {
            android.widget.ImageView icon = new android.widget.ImageView(context);
            icon.setImageDrawable(new PillIcon(each, icons, stroke));
            shell.addView(icon, new LinearLayout.LayoutParams(button, button));
        }
        return shell;
    }
}
