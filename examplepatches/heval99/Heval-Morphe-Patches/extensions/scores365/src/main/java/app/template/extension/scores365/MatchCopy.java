package app.template.extension.scores365;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Date;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.MatchText;

/**
 * "Copy match details": a copy icon in the toolbar of the match page, beside the back arrow. The league name is
 * centred and the bell, the Spoiler-free eye and Share fill the other side. The page calls
 * {@link #update} on every refresh, also for finished matches (which have no bell). The score is left out
 * before kick-off and while Spoiler-free mode hides it. Never throws; a failure leaves the toolbar as it is.
 */
@SuppressWarnings("unused")
public final class MatchCopy {
    public static final String FEATURE = "scores365.copy_match";

    /** The app's own share link, without its "?dest=" tab number. */
    private static final String LINK = "https://share.365scores.com/match/";
    private static final String TAG = "morphe_copy_match";

    private MatchCopy() { }

    /** Adds, refreshes or removes the icon in {@code group}; {@code game} and {@code competition} are the page's current ones. */
    public static void update(ViewGroup group, final Object game, final Object competition) {
        try {
            if (group == null || !(group.getParent() instanceof ViewGroup)) return;
            final ViewGroup toolbar = (ViewGroup) group.getParent();
            View icon = toolbar.findViewWithTag(TAG);
            if (game == null || !HevalSettings.isEnabled(FEATURE)) {
                if (icon != null) toolbar.removeView(icon);
                return;
            }
            if (icon == null) {
                icon = icon(toolbar.getContext());
                icon.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View view, int l, int t, int r, int b, int oldL, int oldT, int oldR, int oldB) {
                        moveToArrow(toolbar, view);
                    }
                });
                toolbar.addView(icon);
            }
            icon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View clicked) {
                    copy(clicked.getContext(), game, competition);
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /** The toolbar lays the icon out beside the bell; this draws (and taps) it right after the back arrow instead. */
    private static void moveToArrow(ViewGroup toolbar, View icon) {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View arrow = toolbar.getChildAt(i);
            if (!(arrow instanceof ImageButton)) continue;
            boolean rtl = toolbar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            icon.setTranslationX(rtl ? arrow.getLeft() - icon.getRight() : arrow.getRight() - icon.getLeft());
            icon.setTranslationY((arrow.getTop() + arrow.getBottom() - icon.getTop() - icon.getBottom()) / 2f);
            return;
        }
    }

    private static View icon(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(48 * density), padding = Math.round(13 * density);
        ImageView icon = new ImageView(context);
        icon.setTag(TAG);
        icon.setPadding(padding, padding, padding, padding);
        icon.setImageDrawable(new CopyDrawable(density));
        icon.setContentDescription("Copy match details");
        icon.setLayoutParams(new ViewGroup.LayoutParams(size, size));
        return icon;
    }

    private static void copy(Context context, Object game, Object competition) {
        boolean copied = false;
        try {
            boolean hidden = SpoilerTabs.hides(game);
            Date start = (Date) call(game, "getSTime");
            Object venue = call(game, "getVenueObj");
            copied = MatchText.copy(context, team(game, 0), team(game, 1), score(game, hidden), competitionName(game, competition),
                    start == null ? 0 : start.getTime(), venue == null ? null : (String) venue.getClass().getField("venueName").get(venue),
                    LINK + call(game, "getID"));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
        if (!copied) Toast.makeText(context, "Could not copy the match", Toast.LENGTH_SHORT).show();
    }

    /** "2-1", or null before kick-off, while it is hidden and when the app has no score. */
    static String score(Object game, boolean hidden) throws Exception {
        if (hidden || (Boolean) call(game, "isNotStarted")) return null;
        Object scores = call(game, "getScores");
        if (scores == null || Array.getLength(scores) < 2) return null;
        Object home = Array.get(scores, 0), away = Array.get(scores, 1);
        // The app marks a missing score with a negative one.
        if (home == null || away == null || (Integer) call(home, "getScore") < 0 || (Integer) call(away, "getScore") < 0) return null;
        return call(home, "getStringScore") + "-" + call(away, "getStringScore");
    }

    static String team(Object game, int index) throws Exception {
        Object teams = call(game, "getComps");
        if (teams == null || Array.getLength(teams) <= index || Array.get(teams, index) == null) return null;
        return (String) call(Array.get(teams, index), "getName");
    }

    /** The name above the match, else the competition's own name, as the app does. */
    static String competitionName(Object game, Object competition) throws Exception {
        String name = (String) call(game, "getCompetitionDisplayNameTop");
        if (name != null && !name.trim().isEmpty()) return name;
        return competition == null ? null : (String) call(competition, "getName");
    }

    private static Object call(Object owner, String name) throws Exception {
        Method method = owner.getClass().getMethod(name);
        return method.invoke(owner);
    }

    /** Two sheets, drawn in code like the Spoiler-free eye beside it. */
    private static final class CopyDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CopyDrawable(float density) {
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width(), h = b.height(), l = b.left, t = b.top;
            // The front sheet, then the two visible sides of the one behind it.
            canvas.drawRect(l + w * .34f, t + h * .3f, l + w * .9f, t + h * .94f, paint);
            canvas.drawLine(l + w * .1f, t + h * .72f, l + w * .1f, t + h * .06f, paint);
            canvas.drawLine(l + w * .1f, t + h * .06f, l + w * .66f, t + h * .06f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
