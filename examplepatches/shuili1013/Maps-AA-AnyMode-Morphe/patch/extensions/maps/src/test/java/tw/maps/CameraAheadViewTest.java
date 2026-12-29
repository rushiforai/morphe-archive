package tw.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** The view at a card like the one Maps has in the car, 55 dp high, in the part of the screen Maps uses. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CameraAheadViewTest {
    static final int SPEEDOMETER = 0x7f0b0001, SPEED_LIMIT = 0x7f0b0002;

    /** Has the name the view looks for. */
    static final class Named extends ContextWrapper {
        private final Resources resources;

        Named(Context base) {
            super(base);
            Resources own = base.getResources();
            resources = new Resources(own.getAssets(), own.getDisplayMetrics(), own.getConfiguration()) {
                @Override public int getIdentifier(String name, String type, String of) { return name.equals("speedometer") ? SPEEDOMETER : name.equals("speed_limit") ? SPEED_LIMIT : 0; }
            };
        }

        @Override public Resources getResources() { return resources; }
    }

    /** A screen in pixels: its size, the part Maps uses, and the right and lower end of the card. */
    static final class Car {
        final FrameLayout root;
        final LinearLayout box;
        final FrameLayout card;
        final CameraAheadView view;
        /** Only the last is on a screen, as in the car. */
        private static FrameLayout before;

        Car(int width, int height, float density, int left, int top, int right, int bottom, int cardRight, int cardBottom, boolean dark, String kmh, Typeface face) {
            RuntimeEnvironment.setQualifiers("w" + Math.round(width / density) + "dp-h" + Math.round(height / density) + "dp-" + Math.round(160 * density) + "dpi");
            Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
            Context context = new Named(activity);
            view = new CameraAheadView.InCar(context);
            TextView speed = text(context, "80", 24 * density, face, dark), label = text(context, kmh, 10.3f * density, face, dark);
            LinearLayout meter = new LinearLayout(context);
            meter.setId(SPEEDOMETER);
            meter.setOrientation(LinearLayout.VERTICAL);
            meter.setGravity(Gravity.CENTER);
            meter.addView(speed, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams under = new LinearLayout.LayoutParams(-2, -2);
            under.topMargin = Math.round(-3 * density);
            meter.addView(label, under);
            card = new FrameLayout(context);
            int size = Math.round(55 * density);
            GradientDrawable ground = new GradientDrawable();
            ground.setColor(dark ? 0xFF000000 : 0xFFFFFFFF);
            ground.setCornerRadius(size / 2f);
            card.setBackground(ground);
            card.addView(meter, new FrameLayout.LayoutParams(-1, -1));
            box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setClipChildren(false);
            box.addView(view, new LinearLayout.LayoutParams(-2, -2));
            box.addView(card, new LinearLayout.LayoutParams(size, size));
            FrameLayout part = new FrameLayout(context);
            part.setClipChildren(false);
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.BOTTOM);
            at.rightMargin = right - cardRight;
            at.bottomMargin = bottom - cardBottom;
            part.addView(box, at);
            root = new FrameLayout(context);
            root.setClipChildren(false);
            FrameLayout.LayoutParams where = new FrameLayout.LayoutParams(right - left, bottom - top);
            where.leftMargin = left;
            where.topMargin = top;
            root.addView(part, where);
            if (before != null) before.removeAllViews();
            before = root;
            activity.setContentView(root, new FrameLayout.LayoutParams(width, height));
            settle();
        }

        private static TextView text(Context context, String text, float size, Typeface face, boolean dark) {
            TextView view = new TextView(context);
            view.setText(text);
            view.setTextSize(0, size);
            view.setIncludeFontPadding(false);
            view.setTypeface(face);
            view.setTextColor(dark ? 0xFFFFFFFF : 0xFF202124);
            return view;
        }

        /** Maps' own sign in the card, beside the speed. */
        void sign(int size) {
            View sign = new View(root.getContext());
            sign.setId(SPEED_LIMIT);
            GradientDrawable red = new GradientDrawable();
            red.setShape(GradientDrawable.OVAL);
            red.setColor(0xFFC5221F);
            sign.setBackground(red);
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(size, size, Gravity.CENTER_VERTICAL);
            at.leftMargin = size / 5;
            card.addView(sign, at);
            ((FrameLayout.LayoutParams) card.getChildAt(0).getLayoutParams()).leftMargin = size;
            card.getLayoutParams().width = Math.round(card.getHeight() * 90 / 55f);
            card.requestLayout();
            settle();
        }

        /** The turn card: whatever has a ground there. */
        void card(int left, int top, int right, int bottom) {
            View turn = new View(root.getContext());
            turn.setBackgroundColor(Color.TRANSPARENT);
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(right - left, bottom - top);
            at.leftMargin = left;
            at.topMargin = top;
            root.addView(turn, at);
            settle();
        }

        void settle() { for (int i = 0; i < 4; i++) ShadowLooper.runUiThreadTasksIncludingDelayedTasks(); }

        void show(CameraAheadView.Badge badge, CameraAheadView.Average average, int limit) { show(badge, null, average, limit); }

        void show(CameraAheadView.Badge badge, CameraAheadView.Badge camera, CameraAheadView.Average average, int limit) {
            CameraAheadView.show(badge, camera, average, new int[] {0, limit}, new int[] {0, limit});
            settle();
            CameraAheadView.show(badge, camera, average, new int[] {0, limit}, new int[] {0, limit});
            settle();
        }

        Bitmap draw(Bitmap behind) {
            Bitmap picture = behind.copy(Bitmap.Config.ARGB_8888, true);
            root.draw(new Canvas(picture));
            return picture;
        }
    }

    static CameraAheadView.Badge badge(boolean chinese, String number, boolean far) {
        return new CameraAheadView.Badge(CameraPlace.Kind.ZONE, number, chinese ? far ? "公里" : "公尺" : far ? "km" : "m", false, "");
    }

    static CameraAheadView.Badge camera(boolean chinese) {
        return new CameraAheadView.Badge(CameraPlace.Kind.SPEED, "700", chinese ? "公尺" : "m", false, "");
    }

    static CameraAheadView.Badge ended(boolean chinese) {
        return new CameraAheadView.Badge(CameraPlace.Kind.ZONE, chinese ? "區間" : "Zone", chinese ? "結束" : "end", true, "");
    }

    static CameraAheadView.Average average(boolean chinese) { return new CameraAheadView.Average(91, chinese ? "平均" : "average", true); }

    @Before public void still() {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0);
        CameraAheadView.signed = 0;
        CameraAheadView.show(null, null, null, new int[2], new int[2]);
    }

    /** What is drawn, from left to right and top to bottom. */
    private static int[] ends(Car car, int width, int height) {
        Bitmap picture = car.draw(Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888));
        int[] pixels = new int[width * height], ends = {width, height, 0, 0};
        picture.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] >>> 24 < 200) continue;
            ends[0] = Math.min(ends[0], i % width);
            ends[1] = Math.min(ends[1], i / width);
            ends[2] = Math.max(ends[2], i % width + 1);
            ends[3] = Math.max(ends[3], i / width + 1);
        }
        return ends;
    }

    /** The digits and what is below them, in the lower part of the capsule or the circle. */
    private static Bitmap speed(Car car) {
        Bitmap picture = car.draw(Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888));
        return Bitmap.createBitmap(picture, 827 - 42 - 28, 681 - 42 - 28, 56, 56);
    }

    /** The first row with letters in it and the one after the last, from the top of the circle. */
    private static int[] rows(Car car) {
        Bitmap picture = car.draw(Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888));
        int[] rows = {84, 0};
        for (int y = 6; y < 78; y++) for (int x = 827 - 42 - 20; x < 827 - 42 + 20; x++) {
            int pixel = picture.getPixel(x, 681 - 84 + y);
            if (((pixel >> 16) & 255) > 110 || ((pixel >> 8) & 255) > 110) continue;
            rows[0] = Math.min(rows[0], y);
            rows[1] = y + 1;
        }
        return rows;
    }

    @Test public void inTheMiddleOfTheCircleAndUpInTheCapsule() {
        for (String kmh : new String[] {"km/h", "mph"}) {
            Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, kmh, Typeface.DEFAULT);
            int[] alone = rows(car);
            assertEquals("as far from the top as from the bottom", alone[0], 84 - alone[1], kmh.equals("mph") ? 5 : 2);
            car.show(badge(false, "90", false), null, 90);
            int[] capsule = rows(car);
            assertTrue(alone[0] + " to " + capsule[0], capsule[0] <= alone[0] - 3);
            assertEquals("where it has always been, but for whole pixels made 1.5 times larger", 84 * (0.217 - 0.085), capsule[0], 2.5);
            car.show(null, null, 0);
            assertArrayEquals("and back", alone, rows(car));
        }
    }

    /** Maps asks for the limit before the view is told what there is to show. */
    @Test public void noSignOfMapsBeforeTheCapsule() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        assertTrue("nothing near", !CameraAheadView.signsInCar(-1));
        assertTrue("about to be shown", CameraAheadView.signsInCar(90));
        car.show(badge(false, "90", false), null, 90);
        assertTrue("shown", CameraAheadView.signsInCar(90));
    }

    /** Without room for the capsule the limit is on Maps' sign, from the start. */
    @Test public void theSignOfMapsWhereTheCapsuleHasNoRoom() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        car.card(700, 20, 850, 610);
        assertTrue("nothing near", !CameraAheadView.signsInCar(90));
        car.show(badge(false, "90", false), null, 90);
        assertTrue("a camera near", !CameraAheadView.signsInCar(90));
    }

    @Test public void theSpeedIsTheSameWithAndWithoutACamera() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        int[] ends = ends(car, 1280, 720);
        assertEquals("as large with nothing near", 84, 827 - ends[0], 2);
        assertEquals(84, 681 - ends[1], 2);
        assertEquals(827, ends[2], 1);
        assertEquals(681, ends[3], 1);
        Bitmap alone = speed(car);
        car.show(badge(false, "90", false), null, 90);
        assertTrue("with the sign", ends(car, 1280, 720)[1] < 681 - 200);
        Bitmap capsule = speed(car);
        car.show(badge(false, "2.6", true), average(false), 90);
        assertTrue("with the average", capsule.sameAs(speed(car)));
        car.show(badge(false, "90", false), null, 0);
        assertTrue("with a badge alone", alone.sameAs(speed(car)));
        car.show(null, null, 0);
        int[] again = ends(car, 1280, 720);
        for (int i = 0; i < 4; i++) assertEquals("and as it was", ends[i], again[i]);
        assertTrue(alone.sameAs(speed(car)));
    }

    @Test public void besideMapsOwnSign() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        car.sign(40);
        int[] ends = ends(car, 1280, 720);
        assertEquals("the whole card", 84 * 90 / 55f, 827 - ends[0], 2);
        assertEquals(84, 681 - ends[1], 2);
        assertEquals(827, ends[2], 1);
        car.show(badge(false, "90", false), null, 0);
        int[] now = ends(car, 1280, 720);
        assertEquals("the badge on top", ends[0], now[0]);
        assertEquals(84 * 2 + 12, 681 - now[1], 3);
    }

    @Test public void aCameraLeavesTheZoneWhereItIs() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        car.show(badge(false, "2.6", true), average(false), 40);
        int top = ends(car, 1280, 720)[1];
        Bitmap one = car.draw(Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888));
        car.show(badge(false, "2.6", true), camera(false), average(false), 40);
        assertEquals("another above it", top - 84 - 12, ends(car, 1280, 720)[1], 3);
        Bitmap two = car.draw(Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888));
        assertTrue(Bitmap.createBitmap(one, 740, top, 90, 681 - top).sameAs(Bitmap.createBitmap(two, 740, top, 90, 681 - top)));
        car.show(badge(false, "2.6", true), average(false), 40);
        assertTrue("and gone", one.sameAs(car.draw(Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888))));
        car.show(ended(false), average(false), 40);
        assertEquals("the end in its place", top, ends(car, 1280, 720)[1], 1);
    }

    @Test public void staysInItsCorner() {
        Car car = new Car(1280, 720, 1, 80, 12, 850, 708, 827, 681, false, "km/h", Typeface.DEFAULT);
        car.show(badge(false, "2.6", true), average(false), 40);
        int[] ends = ends(car, 1280, 720);
        assertEquals(827, ends[2], 1);
        assertEquals(681, ends[3], 1);
        assertEquals("badge, gap, limit, average, speed", 84 * 3.99f + 12, 681 - ends[1], 4);
    }

    @Test public void staysClearOfWhatIsAbove() {
        // 800 x 480: with buttons, where Maps begins below them; and half the screen, below the card for the turn.
        Car car = new Car(800, 480, 1, 12, 88, 712, 388, 700, 318, false, "km/h", Typeface.DEFAULT);
        car.show(badge(false, "2.6", true), average(false), 40);
        int[] ends = ends(car, 800, 480);
        assertTrue("top " + ends[1], ends[1] >= 88);
        assertTrue("larger", car.box.getScaleX() > 1.3f);
        car.show(badge(false, "2.6", true), camera(false), average(false), 40);
        ends = ends(car, 800, 480);
        assertTrue("two badges, top " + ends[1], ends[1] >= 88);
        CameraAheadView.show(null, null, null, new int[2], new int[2]);
        car = new Car(800, 480, 1, 22, 34, 464, 376, 452, 306, false, "km/h", Typeface.DEFAULT);
        car.card(32, 44, 454, 142);
        car.show(badge(false, "2.6", true), average(false), 40);
        ends = ends(car, 800, 480);
        assertTrue("top " + ends[1], ends[1] >= 142);
        assertTrue("clear of the arrow, left " + ends[0], ends[0] >= 243 + 44);
        car.show(badge(false, "2.6", true), camera(false), average(false), 40);
        ends = ends(car, 800, 480);
        assertTrue("two badges, top " + ends[1], ends[1] >= 142);
    }
}
