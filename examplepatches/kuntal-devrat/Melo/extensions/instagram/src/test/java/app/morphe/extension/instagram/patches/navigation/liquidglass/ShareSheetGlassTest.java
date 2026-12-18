package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class ShareSheetGlassTest {

    @Test
    public void commentNudgesResetWhenRowCountChangesOrMismatchAppears() {
        assertTrue(ShareSheetGlass.shouldResetCommentNudges(5, 0, false, false));
        assertTrue(ShareSheetGlass.shouldResetCommentNudges(3, 3, true, false));
        assertFalse(ShareSheetGlass.shouldResetCommentNudges(3, 3, true, true));
        assertFalse(ShareSheetGlass.shouldResetCommentNudges(3, 3, false, true));
        assertFalse(ShareSheetGlass.shouldResetCommentNudges(3, 3, false, false));
    }

    @Test
    public void hasUnmountedRowDetectsOnlyVisibleEmptyTallRows() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        float density = 2f;

        LinearLayout list = new LinearLayout(activity);
        FrameLayout emptyTallRow = new FrameLayout(activity);
        emptyTallRow.layout(0, 0, 400, 120);
        list.addView(emptyTallRow);
        assertTrue(ShareSheetGlass.hasUnmountedRow(list, density));

        emptyTallRow.addView(new View(activity));
        assertFalse(ShareSheetGlass.hasUnmountedRow(list, density));

        FrameLayout shortEmptyRow = new FrameLayout(activity);
        shortEmptyRow.layout(0, 0, 400, 20);
        list.addView(shortEmptyRow);
        assertFalse(ShareSheetGlass.hasUnmountedRow(list, density));
    }

    @Test
    public void isNeutralBackgroundAcceptsGreyscaleAndRejectsColoredCtas() {
        assertTrue(ShareSheetGlass.isNeutralBackground(new ColorDrawable(Color.WHITE)));
        assertTrue(ShareSheetGlass.isNeutralBackground(new ColorDrawable(Color.BLACK)));
        assertTrue(ShareSheetGlass.isNeutralBackground(new ColorDrawable(Color.rgb(38, 40, 44))));

        assertFalse(ShareSheetGlass.isNeutralBackground(new ColorDrawable(Color.TRANSPARENT)));
        assertFalse(ShareSheetGlass.isNeutralBackground(new ColorDrawable(Color.rgb(0, 149, 246))));

        GradientDrawable bluePill = new GradientDrawable();
        bluePill.setColor(Color.rgb(0, 149, 246));
        assertFalse(ShareSheetGlass.isNeutralBackground(bluePill));

        GradientDrawable darkSheet = new GradientDrawable();
        darkSheet.setColor(Color.rgb(24, 24, 24));
        assertTrue(ShareSheetGlass.isNeutralBackground(darkSheet));
    }

    @Test
    public void customPaintBackedDrawableDetectsNeutralFillAndNotStrokeOrBlue() {
        CustomSurfaceDrawable darkCds = new CustomSurfaceDrawable(0xFF1F1F1F, Paint.Style.FILL);
        assertTrue(ShareSheetGlass.isSolid(darkCds));
        assertTrue(ShareSheetGlass.isNeutralBackground(darkCds));

        CustomSurfaceDrawable blueCds = new CustomSurfaceDrawable(Color.rgb(0, 149, 246), Paint.Style.FILL);
        assertFalse(ShareSheetGlass.isNeutralBackground(blueCds));

        CustomSurfaceDrawable outlineOnly = new CustomSurfaceDrawable(0xFF404E57, Paint.Style.STROKE);
        assertFalse(ShareSheetGlass.isSolid(outlineOnly));
        assertFalse(ShareSheetGlass.isNeutralBackground(outlineOnly));
    }

    @Test
    public void commentsSheetMatchesOverswipeOrMainListWithComposerField() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        int overswipeId = 101;
        int fieldId = 102;
        int mainListId = 103;
        ShareSheetGlass.Ids ids = new ShareSheetGlass.Ids(0, overswipeId, fieldId, mainListId);

        FrameLayout contentWithOverswipe = new FrameLayout(activity);
        View overswipe = new View(activity);
        overswipe.setId(overswipeId);
        contentWithOverswipe.addView(overswipe);
        assertTrue(ShareSheetGlass.isCommentsSheet(contentWithOverswipe, ids));

        FrameLayout contentWithoutOverswipe = new FrameLayout(activity);
        View mainList = new View(activity);
        mainList.setId(mainListId);
        View field = new View(activity);
        field.setId(fieldId);
        contentWithoutOverswipe.addView(mainList);
        assertFalse(ShareSheetGlass.isCommentsSheet(contentWithoutOverswipe, ids));
        contentWithoutOverswipe.addView(field);
        assertTrue(ShareSheetGlass.isCommentsSheet(contentWithoutOverswipe, ids));

        assertTrue(ShareSheetGlass.shouldDeferGenericFallback(1));
        assertTrue(ShareSheetGlass.shouldDeferGenericFallback(5));
        assertFalse(ShareSheetGlass.shouldDeferGenericFallback(6));
    }

    @Test
    public void commentsMountFixRunsWithoutGlassStyling() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        View decor = activity.getWindow().getDecorView();

        FrameLayout host = new FrameLayout(activity);
        FrameLayout panel = new FrameLayout(activity);
        FrameLayout content = new FrameLayout(activity);
        View mainList = new View(activity);
        View recyclerContainer = new View(activity);
        FrameLayout stickyHeaderList = new FrameLayout(activity);
        int overswipeId = View.generateViewId();
        int mainListId = View.generateViewId();
        content.setId(overswipeId);
        mainList.setId(mainListId);
        panel.addView(content, new FrameLayout.LayoutParams(400, 600));
        host.addView(panel, new FrameLayout.LayoutParams(400, 600));
        activity.setContentView(host);
        controller.visible();

        content.addView(mainList, new FrameLayout.LayoutParams(400, 400));
        content.addView(recyclerContainer, new FrameLayout.LayoutParams(400, 10));
        content.addView(stickyHeaderList, new FrameLayout.LayoutParams(400, 400));
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 800);

        ShareSheetGlass.Ids ids = new ShareSheetGlass.Ids(0, overswipeId, 0, mainListId);
        // styleGlass=false leaves content background untouched while still allowing session frame()
        // to run comment mount checks without throwing.
        ShareSheetGlass.Session session = new ShareSheetGlass.Session(
                activity, ids, host, panel, content, decor, null, true, false, false);
        assertFalse(session.styleGlass);
        session.frame();
        assertTrue(content.getBackground() == null);
        session.end();
        controller.destroy();
    }

    private static final class CustomSurfaceDrawable extends Drawable {
        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float[] radii = new float[]{24f, 24f, 24f, 24f, 0f, 0f, 0f, 0f};

        CustomSurfaceDrawable(int color, Paint.Style style) {
            fillPaint.setColor(color);
            fillPaint.setStyle(style);
        }

        @Override public void draw(Canvas canvas) {}
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
