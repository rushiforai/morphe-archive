package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.res.Resources;
import android.text.Layout;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.variablenine.archive.shift.ArcticShift;

/**
 * Every message there is, measured with Android's own letters: Android shows two lines
 * of a message and cuts off what is left.
 *
 * <p>The text of a message is laid out by Android's system interface, in its layout
 * {@code text_toast.xml} (the same in Android 14, 15 and 16): a row with 16 dp of
 * padding at either side, the app's icon of 24 dp and 10 dp after it, and the text in
 * the style {@code TextAppearance.Toast}, in two lines at the most with the end cut
 * off. That layout names {@code toast_width}, 300 dp, as the most the row may be wide,
 * which would leave the text 234 dp. The kind of row it is written on knows no such
 * limit, though. What does limit a message is its window: Android lays out a window that is
 * to be as wide as its content in {@code config_prefDialogWidth} first, 320 dp on a
 * phone, and leaves it at that when the content says it had room, which text that may
 * be cut off always does ({@code ViewRootImpl.measureHierarchy}). That leaves the text
 * 254 dp. Measured here is the smaller of the two, and a tenth less than that. The
 * widths and the style are taken from the simulated Android, the paddings and the icon
 * are not in it and are written down here. A phone whose maker changed that layout, or
 * whose letters are set larger, may show less.</p>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h891dp-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MessagesTest {

    private static final int PADDING_DP = 16;
    private static final int ICON_DP = 24;
    private static final int AFTER_ICON_DP = 10;

    /** As long as a name on Reddit gets, in letters of ordinary width. */
    private static final String NAME = "Twenty_Letters_Name1";

    /** Every message, with the longest words that can stand in its gaps. */
    private static List<String> all() {
        List<String> all = new ArrayList<>();
        all.add(Messages.FOLLOWS);
        all.add(Messages.answered(NAME));
        all.add(Messages.nothingMore(NAME));
        all.add(Messages.answered(NAME, true));
        all.add(Messages.nothingMore(NAME, true));
        all.add(Messages.goneOnly(NAME));
        all.add(Messages.noneGone(NAME));
        all.add(Messages.unlisted(1));
        all.add(Messages.unlisted(210));
        all.add(Messages.nothingThere(true, -1));
        all.add(Messages.nothingThere(false, -1));
        all.add(Messages.nothingThere(true, 47 * 3600));
        all.add(Messages.nothingThere(false, 47 * 3600));
        all.add(Messages.nothingThere(true, 364L * 86400));
        all.add(Messages.nothingThere(false, 364L * 86400));
        List<ArcticShift.Trouble> troubles = new ArrayList<>(Arrays.asList(ArcticShift.Trouble.values()));
        troubles.add(null);
        for (ArcticShift.Trouble trouble : troubles) {
            all.add(Messages.later(trouble));
            // The longest rest the archive is given is ten minutes.
            for (long ms : new long[]{1, 60_000, 60_001, 5 * 60_000, 10 * 60_000}) {
                all.add(Messages.notNow(trouble, ms));
            }
            for (Messages.Place place : Messages.Place.values()) all.add(Messages.noAnswer(trouble, place));
            all.add(Messages.noComments(trouble));
        }
        all.add(Messages.COMMENTS_LATE);
        for (ArcticShift.Trouble trouble : ArcticShift.Trouble.values()) all.add(Messages.noPost(trouble));
        all.add(Messages.noPost(null));
        all.add(Messages.POST_LATE);
        for (String what : new String[]{"posts", "comments"}) {
            all.add(Messages.keptBack(what));
            all.add(Messages.someLeftOut(what));
            all.add(Messages.allLeftOut(what));
        }
        return all;
    }

    private static int toastWidthDp() {
        Resources system = Resources.getSystem();
        int id = system.getIdentifier("toast_width", "dimen", "android");
        assertTrue("this Android has no width for a message", id != 0);
        return Math.round(system.getDimension(id) / system.getDisplayMetrics().density);
    }

    /** The text of a message the way Android's layout sets it, in a space this wide. */
    private static Layout laidOut(String message, float widthDp) {
        Resources system = Resources.getSystem();
        int style = system.getIdentifier("TextAppearance.Toast", "style", "android");
        assertTrue("this Android has no style for a message", style != 0);
        TextView text = new TextView(RuntimeEnvironment.getApplication());
        text.setTextAppearance(style);
        text.setMaxLines(2);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setText(message);
        DisplayMetrics metrics = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics();
        int width = (int) (widthDp * metrics.density);
        text.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        text.layout(0, 0, text.getMeasuredWidth(), text.getMeasuredHeight());
        return text.getLayout();
    }

    /** Whether all of a message is shown in a space this wide. */
    private static boolean whole(String message, float widthDp) {
        Layout layout = laidOut(message, widthDp);
        int lines = layout.getLineCount();
        return lines <= 2 && layout.getEllipsisCount(lines - 1) == 0;
    }

    @Test
    public void theMeasureIsAndroidsOwn() {
        assertEquals(300, toastWidthDp());
        // Letters are measured, not counted: the same number of wide ones needs more room.
        assertTrue(whole("iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii", 234));
        assertTrue(!whole("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW", 234));
        // What version 2.1.0 said at the end of a list, with the patch's name in front: cut off.
        assertTrue(!whole("Profile archive: no answer from Arctic Shift. Pull down to refresh and try again.", 234));
    }

    @Test
    public void theRowOfAMessageIsAsWideAsItsWindowLetsItBe() {
        // Android's layout for a message that an app draws itself is written like the one
        // of the system interface: a row that names toast_width as the most it may be wide.
        // Laid out the way a window lays it out, the row takes all of the window's first
        // width all the same, which is more, and does not say that it was short of room.
        // So 234 dp is the least a message gets, and no phone that keeps Android's layout
        // gives it less.
        Resources system = Resources.getSystem();
        Context context = RuntimeEnvironment.getApplication();
        float density = context.getResources().getDisplayMetrics().density;
        int window = system.getDimensionPixelSize(
                system.getIdentifier("config_prefDialogWidth", "dimen", "android"));
        assertEquals(320, Math.round(window / density));
        View row = LayoutInflater.from(context).inflate(
                system.getIdentifier("transient_notification", "layout", "android"), null);
        assertEquals("android.widget.LinearLayout", row.getClass().getName());
        TextView text = row.findViewById(android.R.id.message);
        text.setText("Profile archive: no answer from Arctic Shift. Pull down to refresh and try again."
                + " And a good deal more than two lines hold, so that the end of it is cut off.");
        row.measure(View.MeasureSpec.makeMeasureSpec(window, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        assertEquals(window, row.getMeasuredWidth());
        assertTrue(row.getMeasuredWidth() > toastWidthDp() * density);
        assertEquals(0, row.getMeasuredWidthAndState() & View.MEASURED_STATE_TOO_SMALL);
        assertEquals(2, text.getMaxLines());
    }

    @Test
    public void everyMessageIsShownWhole() {
        float width = toastWidthDp() - 2 * PADDING_DP - ICON_DP - AFTER_ICON_DP;
        assertEquals(234f, width, 0f);
        List<String> cut = new ArrayList<>();
        for (String message : all()) {
            if (!whole(message, width)) cut.add(message);
        }
        assertTrue("cut off: " + cut, cut.isEmpty());
    }

    @Test
    public void andStillWhereLettersAreATenthWiderThanHere() {
        // Not every phone sets a message in the letters this simulated Android has.
        float width = (toastWidthDp() - 2 * PADDING_DP - ICON_DP - AFTER_ICON_DP) / 1.1f;
        List<String> cut = new ArrayList<>();
        for (String message : all()) {
            if (!whole(message, width)) cut.add(message);
        }
        assertTrue("cut off: " + cut, cut.isEmpty());
    }

    @Test
    public void timeIsSaidInWholeMinutesAndNeverAsLessThanItIs() {
        String busy = "Arctic Shift keeps failing. Try again in ";
        assertEquals(busy + "under a minute.", Messages.notNow(ArcticShift.Trouble.PAUSED, 1));
        assertEquals(busy + "under a minute.", Messages.notNow(ArcticShift.Trouble.PAUSED, 60_000));
        assertEquals(busy + "about 2 minutes.", Messages.notNow(ArcticShift.Trouble.PAUSED, 60_001));
        assertEquals(busy + "about 2 minutes.", Messages.notNow(ArcticShift.Trouble.PAUSED, 120_000));
        assertEquals(busy + "about 5 minutes.", Messages.notNow(ArcticShift.Trouble.PAUSED, 299_000));
        assertEquals("Arctic Shift asked for a break. Try again in about 10 minutes.",
                Messages.notNow(ArcticShift.Trouble.RESTING, 600_000));
    }

    @Test
    public void everyMessageIsATurnOfPhraseOfItsOwn() {
        // The same message is not shown twice in half a minute. Two things said in the same
        // words would hold each other back.
        List<String> all = new ArrayList<>();
        all.add(Messages.FOLLOWS);
        all.add(Messages.answered(NAME));
        all.add(Messages.nothingMore(NAME));
        all.add(Messages.answered(NAME, true));
        all.add(Messages.nothingMore(NAME, true));
        all.add(Messages.goneOnly(NAME));
        all.add(Messages.noneGone(NAME));
        all.add(Messages.nothingThere(true, -1));
        all.add(Messages.nothingThere(false, -1));
        all.add(Messages.nothingThere(true, 47 * 3600));
        all.add(Messages.nothingThere(false, 47 * 3600));
        all.add(Messages.nothingThere(true, 364L * 86400));
        all.add(Messages.nothingThere(false, 364L * 86400));
        for (ArcticShift.Trouble trouble : ArcticShift.Trouble.values()) {
            all.add(Messages.later(trouble));
            all.add(Messages.notNow(trouble, 60_000));
            for (Messages.Place place : Messages.Place.values()) all.add(Messages.noAnswer(trouble, place));
        }
        all.add(Messages.keptBack("posts"));
        all.add(Messages.someLeftOut("posts"));
        all.add(Messages.allLeftOut("posts"));
        assertEquals(all.size(), new java.util.HashSet<>(all).size());
    }
}
