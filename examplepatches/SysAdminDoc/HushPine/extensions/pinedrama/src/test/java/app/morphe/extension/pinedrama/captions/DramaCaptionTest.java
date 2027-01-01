package app.morphe.extension.pinedrama.captions;

import static org.junit.Assert.*;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** The caption settings on a drama's own captions, which PineDrama draws in a view of their own. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DramaCaptionTest {
    private static final int PICTURE_WIDTH = 1080, PICTURE_HEIGHT = 2067;

    /** PineDrama's caption view with the three hooks where Subtitle tools puts them. */
    private static final class DramaView extends TextView implements DramaCaption.OutlineForTests {
        /** PineDrama's outline fields (X.0FjE's LL, LLIILII and LLIILZL on 48.3.4). */
        boolean outlineOn;
        int outlineColor;
        float outlineWidth;

        DramaView(Context context) { super(context); }

        void style(float sp, Typeface face) {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            setTextColor(Color.WHITE);
            setMaxLines(3);
            setTypeface(face);
            // PineDrama's style turns its outline off every time.
            outlineOn = false;
            outlineColor = 0xFF000000;
            outlineWidth = 0;
            setPadding(12, 6, 12, 6);
            setBackground(null);
            DramaCaption.onStyle(this);
        }

        @Override public void outline(boolean on, int color, float width) {
            outlineOn = on;
            outlineColor = color;
            outlineWidth = width;
        }

        /** PineDrama centers the line this far up the picture. */
        void placeAt(float y) {
            setTranslationY(DramaCaption.place(this, y));
        }

        @Override public void setText(CharSequence text, BufferType type) {
            DramaCaption.onText(this, text);
            super.setText(text, type);
        }
    }

    public static final class Video { public String aid; Video(String id) { aid = id; } }

    private DramaView view;
    private FrameLayout picture;

    @Before public void setup() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        reset();
        view = new DramaView(Utils.getContext());
        view.setGravity(Gravity.CENTER);
        picture = new FrameLayout(Utils.getContext());
        picture.addView(view, new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        view.style(24, Typeface.DEFAULT_BOLD);
        view.setText("Both of them are my sons");
        layout();
        view.placeAt(-700);
    }

    @After public void reset() {
        CaptionTools.resetForTests();
        DramaCaption.resetForTests();
        Settings.CAPTION_TEXT_SIZE.save(0);
        Settings.CAPTION_BACKGROUND.save("default");
        Settings.CAPTION_FONT_WEIGHT.save("default");
        Settings.CAPTION_TEXT_COLOR.save("default");
        Settings.CAPTION_OUTLINE.save(0);
        Settings.CAPTION_BOTTOM_OFFSET.save(0);
        Settings.CAPTION_LANDSCAPE_OFFSET.save(0);
        Settings.CAPTION_CLEAR_DISPLAY_OFFSET.save(0);
        Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.save(false);
    }

    @Test public void withNothingChosenPineDramasOwnLookStays() {
        view.setText("The next line");
        assertEquals(sp(24), view.getTextSize(), 0.01f);
        assertEquals(3, view.getMaxLines());
        assertEquals(Typeface.DEFAULT_BOLD, view.getTypeface());
        assertNull(view.getBackground());
        assertEquals(-700, view.getTranslationY(), 0);
        assertEquals(12, view.getPaddingLeft());
    }

    @Test public void theNextLineTakesTheChosenSizeAndPineDramasComesBack() {
        Settings.CAPTION_TEXT_SIZE.save(40);
        assertEquals("only the next line changes", sp(24), view.getTextSize(), 0.01f);
        view.setText("Her family is rich");
        assertEquals(sp(40), view.getTextSize(), 0.01f);
        Settings.CAPTION_TEXT_SIZE.save(0);
        view.setText("Her family is rich");
        assertEquals(sp(24), view.getTextSize(), 0.01f);
        assertEquals(3, view.getMaxLines());
    }

    /** PineDrama stops a caption at three lines, so at a big size the end of a long one was cut off. */
    @Test public void aBiggerSizeStillShowsTheWholeLine() {
        String line = "He has been standing in front of the old house for more than twenty years, waiting for his sons to come home";
        view.setMaxWidth(PICTURE_WIDTH * 7 / 10);
        view.setText(line);
        layout();
        Settings.CAPTION_TEXT_SIZE.save(48);
        view.setText(line);
        layout();
        int lines = view.getLineCount();
        assertTrue(lines + " lines", lines > 3);
        assertTrue("the last line is inside the view",
                view.getLayout().getLineBottom(lines - 1) <= view.getHeight() - view.getPaddingTop() - view.getPaddingBottom());
        // A smaller size than PineDrama's keeps PineDrama's limit.
        Settings.CAPTION_TEXT_SIZE.save(14);
        view.setText(line);
        assertEquals(3, view.getMaxLines());
    }

    /** PineDrama styles the view again for each video, which wipes whatever was put over it. */
    @Test public void theChoicesOutliveANewStyleAndTheNewStyleIsWhatComesBack() {
        Settings.CAPTION_TEXT_SIZE.save(36);
        Settings.CAPTION_BACKGROUND.save("black");
        Settings.CAPTION_FONT_WEIGHT.save("300");
        view.setText("A line");
        view.style(20, Typeface.SERIF);
        assertEquals(sp(36), view.getTextSize(), 0.01f);
        assertEquals(Color.BLACK, box().getColor().getDefaultColor());
        assertEquals(300, view.getTypeface().getWeight());

        Settings.CAPTION_TEXT_SIZE.save(0);
        Settings.CAPTION_BACKGROUND.save("default");
        Settings.CAPTION_FONT_WEIGHT.save("default");
        view.setText("Another line");
        assertEquals(sp(20), view.getTextSize(), 0.01f);
        assertEquals(Typeface.SERIF, view.getTypeface());
        assertNull(view.getBackground());
    }

    @Test public void theChosenBackgroundIsARoundedBoxThatKeepsPineDramasPadding() {
        Settings.CAPTION_BACKGROUND.save("dark");
        view.setText("A line");
        assertEquals(0xB3000000, box().getColor().getDefaultColor());
        assertEquals(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4,
                view.getResources().getDisplayMetrics()), box().getCornerRadius(), 0.01f);
        assertEquals(12, view.getPaddingLeft());
        assertEquals(6, view.getPaddingTop());
        Settings.CAPTION_BACKGROUND.save("black");
        view.setText("Another line");
        assertEquals(Color.BLACK, box().getColor().getDefaultColor());
    }

    /** Between two lines the view stays with its padding, which would be a small empty box. */
    @Test public void anEmptyLineHasNoBox() {
        Settings.CAPTION_BACKGROUND.save("black");
        view.setText("A line");
        assertNotNull(view.getBackground());
        for (String gap : new String[]{"", " \n "}) {
            view.setText(gap);
            assertNull("a box with no words", view.getBackground());
            view.setText("The next line");
            assertNotNull(view.getBackground());
        }
    }

    @Test public void aBackgroundPineDramaGivesComesBack() {
        Drawable own = new ColorDrawable(Color.BLUE);
        view.setBackground(own);
        DramaCaption.onStyle(view);
        Settings.CAPTION_BACKGROUND.save("black");
        view.setText("A line");
        assertNotSame(own, view.getBackground());
        Settings.CAPTION_BACKGROUND.save("default");
        view.setText("Another line");
        assertSame(own, view.getBackground());
    }

    @Test public void boldnessChangesFromOneWeightToTheNext() {
        for (int weight : new int[]{300, 700, 400}) {
            Settings.CAPTION_FONT_WEIGHT.save(String.valueOf(weight));
            view.setText("Weight " + weight);
            assertEquals(weight, view.getTypeface().getWeight());
        }
        Settings.CAPTION_FONT_WEIGHT.save("default");
        view.setText("PineDrama's");
        assertEquals(Typeface.DEFAULT_BOLD, view.getTypeface());
    }

    /** Before Android 9 a font is bold or it isn't, and PineDrama's own is bold. */
    @Test @Config(sdk = 27) public void onOlderPhonesALightWeightIsNotBold() {
        for (int weight : new int[]{300, 700, 400}) {
            Settings.CAPTION_FONT_WEIGHT.save(String.valueOf(weight));
            view.setText("Weight " + weight);
            assertEquals("weight " + weight, weight >= 600, view.getTypeface().isBold());
        }
        Settings.CAPTION_FONT_WEIGHT.save("default");
        view.setText("PineDrama's");
        assertSame(Typeface.DEFAULT_BOLD, view.getTypeface());
    }

    @Test public void captionHeightLiftsFromWhereverPineDramaPutsIt() {
        Settings.CAPTION_BOTTOM_OFFSET.save(50);
        view.setText("A line");
        assertEquals("the next line moves it", -700 - dp(50), view.getTranslationY(), 0.5f);
        view.placeAt(-650);
        assertEquals("PineDrama placed it again", -650 - dp(50), view.getTranslationY(), 0.5f);
        view.style(24, Typeface.DEFAULT_BOLD);
        view.setText("Lifted once, not twice");
        assertEquals(-650 - dp(50), view.getTranslationY(), 0.5f);
        Settings.CAPTION_BOTTOM_OFFSET.save(0);
        view.setText("Back");
        assertEquals(-650, view.getTranslationY(), 0);
    }

    /** #19: below zero lowers the line, as far as the bottom of the player and no further. */
    @Test public void aCaptionHeightBelowZeroLowersTheLineToTheBottomOfThePlayer() {
        Settings.CAPTION_BOTTOM_OFFSET.save(-50);
        view.setText("A line");
        assertEquals(-700 + dp(50), view.getTranslationY(), 0.5f);
        view.placeAt(-100);
        Settings.CAPTION_BOTTOM_OFFSET.save(-300);
        view.setText("Lowered past the edge");
        assertEquals("the line stops at the player's bottom", 0, view.getTranslationY(), 0.5f);
        Settings.CAPTION_BOTTOM_OFFSET.save(0);
        view.setText("Back");
        assertEquals(-100, view.getTranslationY(), 0);
    }

    /**
     * #19: Caption color goes on the line, and Caption outline switches on the view's own outline
     * pass in black at the chosen width. PineDrama's next style turns both back, and the choices go
     * over it again; PineDrama default puts its own color and no outline back.
     */
    @Test public void captionColorAndOutlineReachADramasOwnCaptionView() {
        Settings.CAPTION_TEXT_COLOR.save("yellow");
        Settings.CAPTION_OUTLINE.save(3);
        view.setText("A line");
        assertEquals(0xFFFFE600, view.getCurrentTextColor());
        assertTrue(view.outlineOn);
        assertEquals(Color.BLACK, view.outlineColor);
        assertEquals(dp(4.5f), view.outlineWidth, 0.01f);

        view.style(24, Typeface.DEFAULT_BOLD);
        assertEquals(0xFFFFE600, view.getCurrentTextColor());
        assertTrue("the outline outlives a new style", view.outlineOn);
        assertEquals(dp(4.5f), view.outlineWidth, 0.01f);

        Settings.CAPTION_OUTLINE.save(1);
        view.setText("Thinner");
        assertEquals(dp(1.5f), view.outlineWidth, 0.01f);

        Settings.CAPTION_TEXT_COLOR.save("default");
        Settings.CAPTION_OUTLINE.save(0);
        view.setText("PineDrama's own");
        assertEquals(Color.WHITE, view.getCurrentTextColor());
        assertFalse(view.outlineOn);
        assertEquals(0, view.outlineWidth, 0);
    }

    @Test @Config(qualifiers = "land") public void sidewaysTheLandscapeHeightCounts() {
        Settings.CAPTION_BOTTOM_OFFSET.save(50);
        Settings.CAPTION_LANDSCAPE_OFFSET.save(20);
        view.placeAt(-300);
        assertEquals(-300 - dp(20), view.getTranslationY(), 0.5f);
    }

    /** These lines start near the middle, so the highest lift would push them off a short player. */
    @Test public void aLiftStopsAtTheTopOfThePlayer() {
        Settings.CAPTION_BOTTOM_OFFSET.save(CaptionStyle.MAX_HEIGHT_DP);
        float nearTop = -view.getTop() + 10;
        view.placeAt(nearTop);
        assertEquals(0, view.getTop() + view.getTranslationY(), 0.5f);
        // Placed above the edge already, it's left where PineDrama wants it, never pushed down.
        view.placeAt(-view.getTop() - 40);
        assertEquals(-view.getTop() - 40, view.getTranslationY(), 0.5f);
    }

    /** PineDrama keeps these lines up in clear display, so only their height changes there. */
    @Test public void clearDisplayHasItsOwnHeightWhileCaptionsAreKept() {
        Settings.CAPTION_BOTTOM_OFFSET.save(50);
        Settings.CAPTION_CLEAR_DISPLAY_OFFSET.save(90);
        CaptionTools.onVideoChanged("drama");
        view.placeAt(-700);
        CaptionTools.onClear(new Video("drama"), true);
        assertEquals("the switch is off", -700 - dp(50), view.getTranslationY(), 0.5f);

        Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.save(true);
        CaptionTools.onSettingChanged();
        assertEquals(-700 - dp(90), view.getTranslationY(), 0.5f);
        CaptionTools.onClear(new Video("drama"), false);
        assertEquals("clear display ended", -700 - dp(50), view.getTranslationY(), 0.5f);
        CaptionTools.onClear(new Video("drama"), true);
        CaptionTools.onVideoChanged("another");
        assertEquals("the next video isn't cleared", -700 - dp(50), view.getTranslationY(), 0.5f);
    }

    /** Every text view's constructor sets its text, long before PineDrama has styled this one. */
    @Test public void aViewPineDramaHasNotStyledYetIsLeftAlone() {
        Settings.CAPTION_TEXT_SIZE.save(40);
        Settings.CAPTION_BACKGROUND.save("black");
        Settings.CAPTION_BOTTOM_OFFSET.save(50);
        DramaView fresh = new DramaView(Utils.getContext());
        float size = fresh.getTextSize();
        fresh.setText("Too early");
        assertEquals(size, fresh.getTextSize(), 0);
        assertNull(fresh.getBackground());
        fresh.placeAt(-100);
        assertEquals(-100, fresh.getTranslationY(), 0);
    }

    private GradientDrawable box() {
        return (GradientDrawable) view.getBackground();
    }

    private void layout() {
        picture.measure(View.MeasureSpec.makeMeasureSpec(PICTURE_WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(PICTURE_HEIGHT, View.MeasureSpec.EXACTLY));
        picture.layout(0, 0, PICTURE_WIDTH, PICTURE_HEIGHT);
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, view.getResources().getDisplayMetrics());
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, view.getResources().getDisplayMetrics());
    }
}
