package app.lensenhanced;

import static org.junit.Assert.*;
import android.graphics.*;
import android.view.*;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE, qualifiers = "w390dp-h844dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LayoutTest {
    private static int exact(int value) {
        return View.MeasureSpec.makeMeasureSpec(value, View.MeasureSpec.EXACTLY);
    }

    private void review(int w, int h, int iw, int ih, boolean extras, boolean cropped) throws Exception {
        review(w,h,iw,ih,extras,cropped,false);
    }

    private Bitmap review(int w, int h, int iw, int ih, boolean extras, boolean cropped,
                          boolean glass) throws Exception {
        // Isolated renderer. No launch or network.
        SearchActivity host = Robolectric.buildActivity(SearchActivity.class).get();
        ReviewScreen ui = new ReviewScreen(host, key -> key.equals("glass") ? glass : extras && (key.equals("camera") || key.equals("scan")));
        Bitmap photo = Bitmap.createBitmap(iw, ih, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(photo);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0,0,0,ih,0xff467c9f,0xfffae7bb,Shader.TileMode.CLAMP));
        c.drawPaint(p);
        p.setShader(null);
        p.setColor(0xffffedb9);
        c.drawCircle(iw*.55f,ih*.38f,iw*.13f,p);
        p.setColor(0xff446461);
        c.drawCircle(iw*.1f,ih*.93f,ih*.48f,p);
        p.setColor(0xff163d3e);
        c.drawCircle(iw*.8f,ih,ih*.4f,p);
        ui.preview.show(photo);
        if (cropped) ui.preview.square();
        ui.render(true, Choice.YANDEX, extras ? 3 : 1, true);
        ui.measure(exact(w), exact(h));
        ui.layout(0,0,w,h);
        assertEquals(w, ui.preview.getWidth());
        assertTrue(ui.preview.getHeight() > h * .3f);
        assertTrue(ui.action.getWidth() > .8f * w);
        assertTrue(ui.provider.getWidth() > 80);
        assertTrue(ui.provider.getWidth() <= 160);
        assertEquals(0, ui.provider.getLayout().getEllipsisCount(0));
        assertEquals("Yandex", ui.provider.getText().toString());
        assertTrue(ui.provider.getLayout().getLineWidth(0) > 35);
        assertTrue(ui.provider.getLayout().getLineRight(0) <= ui.provider.getWidth());
        assertEquals(1, ui.action.getLineCount());
        Bitmap frame = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        ui.draw(new Canvas(frame));
        String theme = Appearance.THEMES[host.appearance().mode];
        if (glass) {
            assertEquals(new Rect(0,(ih-iw)/2,iw,(ih+iw)/2),ui.preview.selection());
            theme += "-glass";
        }
        File out = new File("build/review/layout-" + w + "-" + extras + "-" + theme + ".png");
        out.getParentFile().mkdirs();
        try (OutputStream stream = new FileOutputStream(out)) {
            assertTrue(frame.compress(Bitmap.CompressFormat.PNG, 100, stream));
        }
        return frame;
    }

    @Test public void glassOnlyChangesControlSurfaces() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication().getSharedPreferences("lens_enhanced",0);
        try {
            for (String theme : new String[]{"Light","Dark","AMOLED"}) {
                prefs.edit().putString("theme",theme).commit();
                Bitmap normal = review(390,844,500,800,true,true,false);
                Bitmap glass = review(390,844,500,800,true,true,true);
                assertFalse(normal.sameAs(glass));
                assertTrue(Bitmap.createBitmap(normal,0,0,390,674).sameAs(
                        Bitmap.createBitmap(glass,0,0,390,674)));
                // The named upload action stays opaque in both versions.
                assertTrue(Bitmap.createBitmap(normal,64,754,256,40).sameAs(
                        Bitmap.createBitmap(glass,64,754,256,40)));
            }
        } finally { prefs.edit().clear().commit(); }
    }

    @Test public void cameraControlsAndLetterbox() throws Exception {
        Bitmap off = cameraControls(false);
        Bitmap on = cameraControls(true);
        assertFalse(off.sameAs(on));
        assertTrue(Bitmap.createBitmap(off,0,125,390,520).sameAs(
                Bitmap.createBitmap(on,0,125,390,520)));
    }

    private Bitmap cameraControls(boolean glass) throws Exception {
        SearchActivity host = Robolectric.buildActivity(SearchActivity.class).get();
        LocalCamera ui = new LocalCamera(host, null, (frame,data) -> fail());
        ui.style(new Appearance(host, false, glass));
        ui.engine(Choice.GOOGLE, 2);
        ui.hint.setText("Capture to review");
        ui.shutter.setAlpha(1f);
        ui.flash.setAlpha(1f);
        ui.chip.result("https://example.org/");
        int w=390,h=844;
        ui.measure(exact(w),exact(h));
        ui.layout(0,0,w,h);
        assertEquals(390,ui.preview.getWidth());
        assertEquals(520,ui.preview.getHeight());
        assertEquals(w/2, ui.shutter.getLeft()+ui.shutter.getWidth()/2, 2);
        assertEquals(0,ui.provider.getLayout().getEllipsisCount(0));
        assertTrue(ui.shutter.getWidth() > ui.flash.getWidth());
        Bitmap frame = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(frame);
        ui.draw(c);
        // A synthetic sensor image for checking the measured viewport in this host-only render.
        Paint paint = new Paint();
        int y = ui.preview.getTop() + ((View)ui.preview.getParent()).getTop();
        paint.setShader(new LinearGradient(0,y,0,y+520,0xff375970,0xffc8aa8c,Shader.TileMode.CLAMP));
        c.drawRect(0,y,w,y+520,paint);
        paint.setShader(null);
        paint.setColor(0xffffe7bc);
        c.drawCircle(240,y+180,64,paint);
        paint.setColor(0xff153537);
        c.save();
        c.clipRect(0,y,w,y+520);
        c.drawCircle(120,y+638,300,paint);
        c.restore();
        File out = new File(glass ? "build/review/glass-camera.png" : "build/review/camera.png");
        out.getParentFile().mkdirs();
        try (OutputStream stream = new FileOutputStream(out)) {
            assertTrue(frame.compress(Bitmap.CompressFormat.PNG,100,stream));
        }
        return frame;
    }

    @Test public void darkAndBlackReviewSurfaces() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication().getSharedPreferences("lens_enhanced",0);
        try {
            prefs.edit().putString("theme","Dark").putString("accent","Violet").commit();
            review(390,844,500,800,true,true);
            prefs.edit().putString("theme","AMOLED").putString("accent","Teal").commit();
            review(390,844,500,800,true,true);
        } finally { prefs.edit().clear().commit(); }
    }

    @Test public void portraitAndLandscape() throws Exception {
        review(390,844,500,800,false,false);
        review(390,844,500,800,true,true);
        review(320,568,500,800,true,false);
        review(844,390,800,500,true,false);
        review(412,870,1200,740,false,false);
    }
}
