// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.hardware.Camera;
import android.net.Uri;
import android.os.*;
import android.util.Size;
import android.view.*;
import android.widget.*;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@SuppressWarnings("deprecation")
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34, manifest=Config.NONE, qualifiers="w390dp-h844dp-port-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CameraTest {
    private static final String GOOGLE = "com.google.android.googlequicksearchbox";
    private final Application app = RuntimeEnvironment.getApplication();
    private ActivityController<SearchActivity> controller;
    private SearchActivity host;
    private ReviewScreen ui;
    private LocalCamera camera;
    private final AtomicInteger posts = new AtomicInteger();

    private static Object field(Object obj,String name) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(obj);
    }
    private void start(Intent in, String... options) throws Exception {
        PackageManager pm = app.getPackageManager();
        PackageInfo info = pm.getPackageInfo(app.getPackageName(),PackageManager.GET_META_DATA);
        Bundle b = new Bundle();
        for (String op : options) b.putBoolean("app.lensenhanced."+op, true);
        info.applicationInfo.metaData = b;
        shadowOf(pm).installPackage(info);
        app.getSharedPreferences("lens_enhanced",0).edit().clear().commit();
        controller = Robolectric.buildActivity(SearchActivity.class,in);
        host = controller.get();
        host.transport = url -> { posts.incrementAndGet(); return new TransportTest.Fake(url); };
        controller.setup();
        ui = (ReviewScreen)field(host,"screen");
        camera = (LocalCamera)field(host,"camera");
        idle();
    }
    private void idle() throws Exception {
        for (int i=0;i<500 && field(host,"operation") != null;i++) {
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertNull(field(host,"operation"));
    }
    private void awaitChip(CodeChip chip, String message) throws Exception {
        for (int i=0;i<500 && chip.getVisibility()!=View.VISIBLE;i++) {
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertEquals(View.VISIBLE, chip.getVisibility());
        assertEquals(message, chip.getText().toString());
    }
    @After public void finish() {
        if (controller != null) controller.pause().stop().destroy();
        StockBridge.clear();
        ShadowCamera.clearCameraInfo();
    }
    private Intent share(Bitmap image) {
        Uri source = Uri.parse("content://fixtures/saved");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.PNG,100,bytes);
        shadowOf(app.getContentResolver()).registerInputStream(source, new ByteArrayInputStream(bytes.toByteArray()));
        return new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,source);
    }
    private static byte[] frame(int w, int h, BarcodeFormat format, String text) throws Exception {
        byte[] nv21 = new byte[w*h*3/2];
        Arrays.fill(nv21,(byte)128);
        BitMatrix bits = new MultiFormatWriter().encode(text,format,w,h);
        for (int y=0;y<h;y++) for (int x=0;x<w;x++) nv21[y*w+x] = (byte)(bits.get(x,y) ? 16 : 235);
        return nv21;
    }

    @Test public void previewUsesFourByThreeWithNoClipping() {
        Size other = new Size(1920,1080), low = new Size(640,480), high = new Size(1440,1080);
        assertEquals(high,CameraFrame.choose(Arrays.asList(other,low,new Size(4000,3000),high)));
        assertEquals(other,CameraFrame.choose(Arrays.asList(other)));
        assertEquals(new Size(390,520),new CameraFrame(1440,1080,90).fit(390,680));
        assertEquals(new Size(400,300),new CameraFrame(1440,1080,0).fit(810,300));
        assertEquals(new Size(360,640),new CameraFrame(1920,1080,270).fit(390,640));
    }
    @Test public void captureMatchesAllSensorRotations() {
        byte[] raw = {16,50,80,100,120,(byte)150,(byte)180,(byte)235,(byte)128,(byte)128,(byte)128,(byte)128};
        int[] expected = {0,4,7,3};
        for (int i=0;i<4;i++) {
            CameraFrame f = new CameraFrame(4,2,i*90);
            Bitmap bitmap = f.capture(raw);
            assertEquals(i%2==0 ? 4 : 2, bitmap.getWidth());
            assertEquals(i%2==0 ? 2 : 4, bitmap.getHeight());
            byte[] plane = f.luma(raw);
            assertEquals(raw[expected[i]],plane[0]);
            for (int j=0;j<8;j++) {
                int pixel = bitmap.getPixel(j%bitmap.getWidth(),j/bitmap.getWidth());
                assertEquals(Math.round(((plane[j]&255)-16)*255f/219f), Color.red(pixel),1);
                assertEquals(Color.red(pixel), Color.blue(pixel));
            }
        }
    }

    @Test public void qrAndBarcodesDecodeFromCameraLuma() throws Exception {
        for (BarcodeFormat format : new BarcodeFormat[]{BarcodeFormat.QR_CODE,BarcodeFormat.CODE_128}) {
            byte[] sample = frame(640,480,format,"test1234");
            assertEquals("test1234",CodeReader.decode(new CameraFrame(640,480,0),sample));
            // A landscape sensor with a portrait barcode aligned to the screen.
            byte[] portrait = frame(480,640,format,"review42");
            byte[] rotated = new CameraFrame(480,640,270).luma(portrait);
            assertEquals("review42",CodeReader.decode(new CameraFrame(640,480,90),rotated));
        }
    }

    @Test public void glassChangesCameraChromeWithoutRestartingOrSending() throws Exception {
        Camera.CameraInfo info = new Camera.CameraInfo();
        info.orientation=90;
        info.facing=Camera.CameraInfo.CAMERA_FACING_BACK;
        ShadowCamera.addCameraInfo(0,info);
        shadowOf(app).grantPermissions(android.Manifest.permission.CAMERA);
        start(new Intent(Intent.ACTION_MAIN),"camera","yandex","strict","glass");
        if (!camera.ready()) camera.surfaceCreated(camera.preview.getHolder());
        Camera sensor = (Camera)field(camera,"camera");
        CameraFrame original = camera.preview.frame;
        assertTrue(host.appearance().glass);
        assertTrue(camera.getBackground() instanceof android.graphics.drawable.GradientDrawable);
        for (boolean expected : new boolean[]{false,true}) {
            camera.settings.performClick();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals("Liquid glass",dialog.getListView().getItemAtPosition(2));
            shadowOf(dialog).clickOnItem(2);
            assertEquals(expected,host.appearance().glass);
            assertEquals(expected,camera.getBackground() instanceof android.graphics.drawable.GradientDrawable);
            assertSame(camera.preview.frame,original);
            assertSame(sensor,field(camera,"camera"));
            assertTrue(shadowOf(sensor).isPreviewing());
        }
        assertNull(shadowOf(host).getNextStartedActivity());
        assertEquals(0,posts.get());
    }

    @Test public void appearanceDoesNotRestartThePreview() throws Exception {
        Camera.CameraInfo info = new Camera.CameraInfo();
        info.orientation=90;
        info.facing=Camera.CameraInfo.CAMERA_FACING_BACK;
        ShadowCamera.addCameraInfo(0,info);
        shadowOf(app).grantPermissions(android.Manifest.permission.CAMERA);
        start(new Intent(Intent.ACTION_MAIN),"camera","scan","yandex","strict","google");
        if (!camera.ready()) camera.surfaceCreated(camera.preview.getHolder());
        Camera sensor = (Camera)field(camera,"camera");
        CameraFrame original = camera.preview.frame;
        camera.settings.performClick();
        shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(0);
        shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(3);
        assertTrue(host.appearance().black);
        assertSame(sensor,field(camera,"camera"));
        assertSame(original,camera.preview.frame);
        assertTrue(shadowOf(sensor).isPreviewing());
        assertEquals("Google Lens", camera.provider.getText().toString());
        assertEquals(0,posts.get());
        assertNull(shadowOf(host).getNextStartedActivity());
    }

    @Test public void cameraOpensLocallyAndShutterOnlyReviews() throws Exception {
        Camera.CameraInfo info = new Camera.CameraInfo();
        info.orientation=90;
        info.facing=Camera.CameraInfo.CAMERA_FACING_BACK;
        ShadowCamera.addCameraInfo(0,info);
        shadowOf(app).grantPermissions(android.Manifest.permission.CAMERA);
        start(new Intent(Intent.ACTION_MAIN),"camera","scan","yandex","strict","google");
        assertEquals(View.VISIBLE,camera.getVisibility());
        assertEquals(View.GONE,ui.getVisibility());
        assertEquals("Google Lens", camera.provider.getText().toString());
        if (!camera.ready()) camera.surfaceCreated(camera.preview.getHolder());
        Camera sensor = (Camera)field(camera,"camera");
        assertNotNull(sensor);
        assertTrue(shadowOf(sensor).isPreviewing());
        CameraFrame f = camera.preview.frame;
        assertEquals(90, f.rotation);
        assertEquals(f.width*3, f.height*4);
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(360));
        shadowOf(sensor).invokePreviewCallback(frame(f.width,f.height,BarcodeFormat.QR_CODE,"live42"));
        awaitChip(camera.chip,"live42");
        assertNull(shadowOf(host).getNextStartedActivity());
        camera.provider.performClick();
        AlertDialog chooser = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(2,chooser.getListView().getCount());
        assertEquals("Google Lens",chooser.getListView().getItemAtPosition(1));
        shadowOf(chooser).clickOnItem(0);
        assertEquals("Yandex", camera.provider.getText().toString());
        camera.shutter.performClick();
        shadowOf(sensor).invokePreviewCallback(frame(f.width,f.height,BarcodeFormat.QR_CODE,"taken42"));
        idle();
        assertTrue(shadowOf(sensor).isReleased());
        assertEquals(View.GONE,camera.getVisibility());
        assertEquals(View.VISIBLE,ui.getVisibility());
        assertEquals(new Rect(0,0,f.displayWidth,f.displayHeight), ui.preview.selection());
        assertEquals("Search with Yandex",ui.action.getText().toString());
        awaitChip(ui.chip,"taken42");
        assertEquals(0,posts.get());
        assertNull(shadowOf(host).getNextStartedActivity());
    }

    @Test public void deniedCameraStillAllowsLocalDownloads() throws Exception {
        start(new Intent(Intent.ACTION_MAIN),"camera","scan","yandex","strict");
        Intent permission = shadowOf(host).getNextStartedActivity();
        assertEquals("android.content.pm.action.REQUEST_PERMISSIONS", permission.getAction());
        assertNull(shadowOf(host).getNextStartedActivity());
        host.onRequestPermissionsResult(43,new String[]{android.Manifest.permission.CAMERA},
                new int[]{PackageManager.PERMISSION_DENIED});
        assertTrue(camera.gallery.isEnabled());
        camera.gallery.performClick();
        Intent picker = shadowOf(host).getNextStartedActivity();
        assertEquals(Intent.ACTION_OPEN_DOCUMENT,picker.getAction());
        assertTrue(picker.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY,false));
        assertTrue(Arrays.asList(picker.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)).contains("image/webp"));
        Bitmap barcode = new CameraFrame(480,360,0).capture(frame(480,360,BarcodeFormat.CODE_128,"12345678"));
        Uri uri = share(barcode).getParcelableExtra(Intent.EXTRA_STREAM);
        host.onActivityResult(42,Activity.RESULT_OK,new Intent().setData(uri));
        idle();
        awaitChip(ui.chip,"12345678");
        assertEquals(View.GONE,camera.getVisibility());
        assertEquals(0,posts.get());
        assertNull(shadowOf(host).getNextStartedActivity());
    }

    @Test public void photoLinksRequireExplicitTap() throws Exception {
        String link="https://example.org/hello";
        Bitmap qr = new CameraFrame(480,360,0).capture(frame(480,360,BarcodeFormat.QR_CODE,link));
        start(share(qr),"camera","yandex","strict","scan");
        assertEquals(View.GONE,camera.getVisibility());
        assertFalse(camera.ready());
        awaitChip(ui.chip,link);
        assertNull(shadowOf(host).getNextStartedActivity());
        ui.chip.performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(dialog.isShowing());
        assertEquals("Open link",dialog.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
        assertNull(shadowOf(host).getNextStartedActivity());
        assertEquals(0,posts.get());
        assertFalse(SearchActivity.webLink("intent://example.org"));
        assertFalse(SearchActivity.webLink("file:///test"));
        assertFalse(SearchActivity.webLink("https://example.org@evil.invalid/"));
        assertTrue(SearchActivity.webLink(link));
    }

    @Test public void googleOnlyReceivesCroppedJpegAfterSearch() throws Exception {
        Intent input = share(Bitmap.createBitmap(240,160,Bitmap.Config.ARGB_8888));
        start(input,"scan","strict","google","yandex","bing","tineye","black","compact",
                "glass","screenshots","camera","delens");
        assertEquals("DeLens", ((TextView)field(ui,"title")).getText().toString());
        ResolveInfo target = new ResolveInfo();
        target.activityInfo=new ActivityInfo();
        target.activityInfo.packageName=GOOGLE;
        target.activityInfo.name=GOOGLE+".LensShareActivity";
        target.activityInfo.exported=true;
        target.isDefault=true;
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(
                new Intent(Intent.ACTION_SEND).setType("image/jpeg").setPackage(GOOGLE),target);
        ui.preview.square();
        assertNull(shadowOf(host).getNextStartedActivity());
        assertEquals("Search with Google Lens",ui.action.getText().toString());
        ui.action.performClick();
        idle();
        Intent out=shadowOf(host).getNextStartedActivity();
        assertNotNull(out);
        assertEquals(GOOGLE,out.getPackage());
        assertEquals(target.activityInfo.name,out.getComponent().getClassName());
        assertEquals(Intent.ACTION_SEND,out.getAction());
        assertEquals("image/jpeg",out.getType());
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION,out.getFlags());
        Uri uri=out.getParcelableExtra(Intent.EXTRA_STREAM);
        assertEquals(host.getPackageName()+".lensenhanced",uri.getAuthority());
        assertEquals(uri,out.getClipData().getItemAt(0).getUri());
        byte[] bytes=(byte[])field(new StockBridge(),"payload");
        Bitmap selected = Pixels.decode(bytes);
        assertEquals(160,selected.getWidth());
        assertEquals(160,selected.getHeight());
        assertEquals(0,posts.get());
        assertNull(shadowOf(host).getNextStartedActivity());
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(61));
        assertArrayEquals(new byte[bytes.length],bytes);
    }

    public static class NamedHost extends Activity {
        String id;
        @Override public String getPackageName() {
            return id == null ? super.getPackageName() : id;
        }
    }

    @Test public void googleGrantAndReaderUseTheSamePackageOnly() throws Exception {
        ResolveInfo receiver = new ResolveInfo();
        receiver.activityInfo = new ActivityInfo();
        receiver.activityInfo.packageName = GOOGLE;
        receiver.activityInfo.name = GOOGLE + ".LensShareActivity";
        receiver.activityInfo.exported = true;
        receiver.isDefault = true;
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(
                new Intent(Intent.ACTION_SEND).setType("image/jpeg").setPackage(GOOGLE),receiver);
        try (ActivityController<NamedHost> activity = Robolectric.buildActivity(NamedHost.class).setup()) {
            NamedHost named = activity.get();
            for (String id : new String[]{"com.google.ar.lens","app.lensenhanced.delens","org.example.alt_lens2"}) {
                named.id = id;
                StockBridge provider = new StockBridge();
                ProviderInfo info = new ProviderInfo();
                info.authority = id + ".lensenhanced";
                info.grantUriPermissions = true;
                provider.attachInfo(named,info);
                byte[] data = {1,2,3,4};
                StockBridge.share(named,data);
                Intent intent = shadowOf(named).getNextStartedActivity();
                assertEquals(GOOGLE,intent.getComponent().getPackageName());
                Uri uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                assertEquals(id+".lensenhanced",uri.getAuthority());
                assertEquals(uri,intent.getClipData().getItemAt(0).getUri());
                assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION,intent.getFlags());
                try (android.database.Cursor cursor = provider.query(uri,null,null,null,null)) {
                    assertTrue(cursor.moveToFirst());
                    assertEquals(4,cursor.getInt(1));
                }
                Uri other = uri.buildUpon().authority("other.lensenhanced").build();
                assertNull(provider.query(other,null,null,null,null));
                assertThrows(FileNotFoundException.class, () -> provider.openFile(other,"r"));
                assertThrows(FileNotFoundException.class, () -> provider.openFile(uri,"w"));
                byte[] replacement = {5,6,7,8};
                StockBridge.share(named,replacement);
                Uri fresh = shadowOf(named).getNextStartedActivity().getParcelableExtra(Intent.EXTRA_STREAM);
                assertNotEquals(uri, fresh);
                assertNull(provider.query(uri,null,null,null,null));
                assertThrows(FileNotFoundException.class, () -> provider.openFile(uri,"r"));
                assertArrayEquals(new byte[4], data);
                shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(61));
                assertThrows(FileNotFoundException.class, () -> provider.openFile(fresh,"r"));
                assertNull(provider.query(fresh,null,null,null,null));
                assertArrayEquals(new byte[4], replacement);
            }
            named.id = null;
        }
    }

    @Test public void unavailableGoogleNeverTriesAnotherProvider() throws Exception {
        start(share(Bitmap.createBitmap(240,160,Bitmap.Config.ARGB_8888)),"google","strict","yandex","bing");
        ui.action.performClick();
        idle();
        assertTrue(ui.status.getText().toString().contains("Nothing sent"));
        assertNull(shadowOf(host).getNextStartedActivity());
        assertNull(field(new StockBridge(),"payload"));
        assertEquals(0,posts.get());
    }
}
