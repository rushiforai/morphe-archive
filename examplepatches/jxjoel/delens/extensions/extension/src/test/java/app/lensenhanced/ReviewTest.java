package app.lensenhanced;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.Field;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ReviewTest {
    private final Application app = RuntimeEnvironment.getApplication();
    private ActivityController<SearchActivity> controller;

    @Before public void flags() throws Exception {
        install("yandex", "strict", "scan");
    }
    private void install(String... flags) throws Exception {
        PackageManager pm = app.getPackageManager();
        PackageInfo info = pm.getPackageInfo(app.getPackageName(), PackageManager.GET_META_DATA);
        Bundle b = new Bundle();
        for (String key : flags) b.putBoolean("app.lensenhanced." + key, true);
        info.applicationInfo.metaData = b;
        shadowOf(pm).installPackage(info);
        app.getSharedPreferences("lens_enhanced", 0).edit().clear().commit();
    }
    @After public void cleanup() {
        StockBridge.clear();
        if (controller != null) controller.pause().stop().destroy();
    }
    private SearchActivity start(Intent intent) {
        controller = Robolectric.buildActivity(SearchActivity.class, intent).setup();
        assertFalse(controller.get().isFinishing());
        return controller.get();
    }
    private Object field(String name) throws Exception {
        Field f = SearchActivity.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(controller.get());
    }
    private void idle() throws Exception {
        for (int i = 0; i < 200 && field("operation") != null; i++) {
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertNull(field("operation"));
    }
    @Test public void shareOnlyPreviewsAndClearDropsImage() throws Exception {
        Uri u = Uri.parse("content://fixtures/example");
        Bitmap b = Bitmap.createBitmap(91, 50, Bitmap.Config.ARGB_8888);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.PNG, 100, out);
        shadowOf(app.getContentResolver()).registerInputStream(u, new ByteArrayInputStream(out.toByteArray()));
        app.getSharedPreferences("lens_enhanced", 0).edit().putString("default","YANDEX").commit();
        SearchActivity a = start(new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, u));
        idle();
        assertEquals(Choice.YANDEX, field("choice"));
        assertEquals(91, ((Bitmap) field("image")).getWidth());
        assertNull(a.getIntent().getExtras());
        assertNull(shadowOf(a).getNextStartedActivity());
        ReviewScreen ui = (ReviewScreen) field("screen");
        assertEquals(View.VISIBLE, ui.preview.getVisibility());
        assertEquals("Search with Yandex", ui.action.getText().toString());
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        ui.close.performClick();
        assertNull(field("image"));
        assertEquals(Choice.YANDEX, field("choice"));
    }
    @Test public void galleryClipReplacesOpenReviewWithoutUploading() throws Exception {
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> { calls.incrementAndGet(); return new TransportTest.Fake(url); };
        ReviewScreen ui = (ReviewScreen) field("screen");
        for (int width : new int[]{200, 70}) {
            Uri u = Uri.parse("content://fixtures/gallery" + width);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Bitmap.createBitmap(width,60,Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG,90,out);
            shadowOf(app.getContentResolver()).registerInputStream(u, new ByteArrayInputStream(out.toByteArray()));
            ui.settings.performClick();
            AlertDialog settings = ShadowAlertDialog.getLatestAlertDialog();
            Intent share = new Intent(Intent.ACTION_SEND).setType("image/jpeg").addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            share.setClipData(ClipData.newRawUri("Gallery", u));
            controller.newIntent(share);
            idle();
            assertFalse(settings.isShowing());
            assertEquals(View.VISIBLE, ui.preview.getVisibility());
            assertEquals(width, ui.preview.selection().width());
            assertEquals("Search with Yandex", ui.action.getText().toString());
            assertNull(a.getIntent().getClipData());
            assertNull(shadowOf(a).getNextStartedActivity());
            assertEquals(0, calls.get());
        }
    }
    private static boolean secure(Window window) {
        return (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
    }
    @Test public void screenshotOptInIsManifestOnly() throws Exception {
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN).putExtra("app.lensenhanced.screenshots", true));
        assertTrue(secure(a.getWindow()));
        ((ReviewScreen) field("screen")).settings.performClick();
        assertTrue(secure(ShadowAlertDialog.getLatestAlertDialog().getWindow()));
    }
    @Test public void screenshotPatchIncludesDialogs() throws Exception {
        install("strict", "yandex", "screenshots");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        assertFalse(secure(a.getWindow()));
        ((ReviewScreen) field("screen")).settings.performClick();
        assertFalse(secure(ShadowAlertDialog.getLatestAlertDialog().getWindow()));
    }
    @Test public void offlineHasNoSwitcher() throws Exception {
        install("offline", "strict", "yandex", "bing", "scan", "google", "tineye");
        start(new Intent(Intent.ACTION_MAIN));
        assertEquals(Choice.SCAN, field("choice"));
        assertEquals(View.GONE, ((ReviewScreen) field("screen")).provider.getVisibility());
    }
    @Test public void googleFirstAndUserPreferenceWinsOnRelaunch() throws Exception {
        install("strict","google","yandex","bing","tineye","scan","glass");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        assertEquals(Choice.GOOGLE, field("choice"));
        for (Choice c : new Choice[]{Choice.YANDEX, Choice.ASK, Choice.GOOGLE}) {
            ((ReviewScreen)field("screen")).settings.performClick();
            tapRow("Default destination");
            tapRow(c.label);
            assertEquals(c,field("choice"));
            assertNull(shadowOf(a).getNextStartedActivity());
            controller.pause().stop().destroy();
            a = start(new Intent(Intent.ACTION_MAIN));
            assertEquals(c,field("choice"));
            assertNull(shadowOf(a).getNextStartedActivity());
        }
    }
    @Test public void untrustedUriAndStaleDefault() throws Exception {
        install("strict","yandex","bing");
        app.getSharedPreferences("lens_enhanced", 0).edit().putString("default","GOOGLE").commit();
        SearchActivity a = start(new Intent(Intent.ACTION_SEND).setType("image/jpeg")
                .putExtra(Intent.EXTRA_STREAM, Uri.parse("file:///untrusted.jpg")));
        assertEquals(Choice.ASK, field("choice"));
        assertNull(field("image"));
        assertNull(field("operation"));
        assertNull(shadowOf(a).getNextStartedActivity());
    }
    @Test public void overrideDoesNotPersist() throws Exception {
        install("strict", "yandex", "bing", "scan");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        assertEquals(Choice.YANDEX, field("choice"));
        ((ReviewScreen) field("screen")).provider.performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(2, dialog.getListView().getCount());
        assertEquals("Yandex Images", dialog.getListView().getItemAtPosition(0));
        assertEquals("Bing Visual Search", dialog.getListView().getItemAtPosition(1));
        shadowOf(dialog).clickOnItem(1);
        assertEquals(Choice.BING, field("choice"));
        assertFalse(a.getSharedPreferences("lens_enhanced", 0).contains("default"));
        assertNull(field("operation"));
    }
    @Test public void switcherExcludesUnpatchedEnginesAndLocalTools() throws Exception {
        install("yandex", "bing", "scan");
        app.getSharedPreferences("lens_enhanced", 0).edit().putString("default","ASK").commit();
        start(new Intent(Intent.ACTION_MAIN));
        assertEquals(Choice.ASK, field("choice"));
        ReviewScreen ui = (ReviewScreen) field("screen");
        ui.provider.performClick();
        AlertDialog picker = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(2, picker.getListView().getCount());
        assertEquals("Yandex Images", picker.getListView().getItemAtPosition(0));
        assertEquals("Bing Visual Search", picker.getListView().getItemAtPosition(1));
        picker.dismiss();
    }
    @Test public void stockGateDoesNotTrustExtras() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        a.setIntent(new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, Uri.parse("content://other/source")));
        StockBridge.prepare(a);
        assertTrue(a.isFinishing());
        assertNull(a.getIntent().getExtras());
        assertEquals(Intent.ACTION_MAIN, a.getIntent().getAction());
        assertNull(shadowOf(a).getNextStartedActivity());
    }
    @Test public void explicitConsentBeforeOneYandexPost() throws Exception { simulatedShare(false); }
    @Test public void switchAndCropBeforeOneYandexPost() throws Exception { simulatedShare(true); }

    private void registerBrowser(String name) {
        ResolveInfo browser = new ResolveInfo();
        browser.activityInfo = new ActivityInfo();
        browser.activityInfo.packageName = name;
        browser.activityInfo.name = "Browser";
        browser.activityInfo.exported = true;
        browser.isDefault = true;
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(
                new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.invalid/"))
                        .addCategory(Intent.CATEGORY_BROWSABLE), browser);
    }

    private SearchActivity shareFixture() throws Exception {
        Uri u = Uri.parse("content://fixtures/synthetic");
        Bitmap b = Bitmap.createBitmap(160, 90, Bitmap.Config.ARGB_8888);
        b.eraseColor(Color.GREEN);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.PNG, 100, out);
        shadowOf(app.getContentResolver()).registerInputStream(u, new ByteArrayInputStream(out.toByteArray()));
        app.getSharedPreferences("lens_enhanced", 0).edit().putString("default","YANDEX").commit();
        controller = Robolectric.buildActivity(SearchActivity.class, new Intent(Intent.ACTION_SEND)
                .setType("image/png").putExtra(Intent.EXTRA_STREAM, u));
        return controller.get();
    }
    private void tapRow(String label) {
        AlertDialog d = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(d.isShowing());
        assertTrue(secure(d.getWindow()));
        ListView rows = d.getListView();
        for (int i=0;i<rows.getCount();i++) {
            if (label.equals(rows.getItemAtPosition(i))) {
                shadowOf(d).clickOnItem(i);
                shadowOf(Looper.getMainLooper()).idle();
                return;
            }
        }
        fail("Missing settings row " + label);
    }

    private void renderDialog(String file) throws Exception {
        AlertDialog d = ShadowAlertDialog.getLatestAlertDialog();
        View v = d.getWindow().getDecorView();
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(300));
        v.measure(View.MeasureSpec.makeMeasureSpec(350,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(760,View.MeasureSpec.AT_MOST));
        v.layout(0,0,350,v.getMeasuredHeight());
        Bitmap frame = Bitmap.createBitmap(350,v.getHeight(),Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(frame));
        File f = new File("build/review/" + file + ".png");
        f.getParentFile().mkdirs();
        try (OutputStream stream = new FileOutputStream(f)) {
            assertTrue(frame.compress(Bitmap.CompressFormat.PNG,100,stream));
        }
    }

    @Test @Config(qualifiers="w390dp-h844dp-mdpi")
    public void themeKeepsCropAndProviderAndNeverSearches() throws Exception {
        SearchActivity a = shareFixture();
        java.util.concurrent.atomic.AtomicInteger posts = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> { posts.incrementAndGet(); return new TransportTest.Fake(url); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen) field("screen");
        ui.preview.square();
        Rect selection = ui.preview.selection();
        Object original = field("image");
        ui.settings.performClick();
        renderDialog("settings");
        tapRow("Theme");
        renderDialog("theme");
        tapRow("AMOLED");
        assertEquals(Color.BLACK, ((android.graphics.drawable.ColorDrawable)ui.getBackground()).getColor());
        ui.settings.performClick();
        tapRow("Accent colour");
        renderDialog("accent");
        tapRow("Teal");
        assertEquals(Palettes.COLORS[3][6],ui.action.getCurrentTextColor());
        assertTrue(a.appearance().black);
        assertEquals(1,a.appearance().accent);
        for (String theme : new String[]{"Light","Dark","System"}) {
            ui.settings.performClick();
            tapRow("Theme");
            tapRow(theme);
            assertEquals(theme,Appearance.THEMES[a.appearance().mode]);
            assertEquals(a.appearance().onPrimary,ui.action.getCurrentTextColor());
            assertEquals(1,a.appearance().accent);
        }
        ui.settings.performClick();
        tapRow("Accent colour");
        tapRow("Dynamic colour");
        assertEquals(Palettes.LABELS.length, a.appearance().accent);
        assertSame(original,field("image"));
        assertEquals(selection,ui.preview.selection());
        assertEquals(Choice.YANDEX,field("choice"));
        assertTrue(secure(a.getWindow()));
        assertNull(shadowOf(a).getNextStartedActivity());
        assertEquals(0,posts.get());
        assertNull(field("operation"));
    }
    @Test public void settingsPersistAcrossLaunchAndImageControlsStillWork() throws Exception {
        install("strict","yandex","bing");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        ReviewScreen ui = (ReviewScreen)field("screen");
        ui.settings.performClick();
        tapRow("Theme");
        tapRow("Dark");
        ui.settings.performClick();
        tapRow("Accent colour");
        tapRow("Amber");
        ui.settings.performClick();
        tapRow("Default destination");
        tapRow("Bing Visual Search");
        ui.settings.performClick();
        tapRow("Longest edge");
        tapRow("1200");
        ui.settings.performClick();
        tapRow("JPEG quality");
        tapRow("90");
        assertNull(shadowOf(a).getNextStartedActivity());
        controller.pause().stop().destroy();
        a = start(new Intent(Intent.ACTION_MAIN));
        assertTrue(a.appearance().dark);
        assertEquals(4,a.appearance().accent);
        assertEquals(Choice.BING,field("choice"));
        assertEquals(1200,field("edge"));
        assertEquals(90,field("quality"));
        assertNull(field("operation"));
    }

    private Switch glassSwitch() {
        ListView list = ShadowAlertDialog.getLatestAlertDialog().getListView();
        assertEquals("Liquid glass",list.getItemAtPosition(2));
        ViewGroup row = (ViewGroup)list.getAdapter().getView(2,null,list);
        return (Switch)row.getChildAt(row.getChildCount()-1);
    }

    @Test @Config(qualifiers="w390dp-h844dp-mdpi")
    public void glassSwitchPersistsAndResetRestoresPatchDefault() throws Exception {
        install("strict","glass","yandex","bing");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        ReviewScreen ui = (ReviewScreen)field("screen");
        ui.settings.performClick();
        assertTrue(glassSwitch().isChecked());
        renderDialog("glass-settings");
        tapRow("Liquid glass");
        assertFalse(a.appearance().glass);
        ui.settings.performClick();
        assertFalse(glassSwitch().isChecked());
        tapRow("Default destination");
        tapRow("Bing Visual Search");
        assertEquals(Choice.BING,field("choice"));
        assertNull(shadowOf(a).getNextStartedActivity());
        controller.pause().stop().destroy();
        a = start(new Intent(Intent.ACTION_MAIN));
        assertFalse(a.appearance().glass);
        ui = (ReviewScreen)field("screen");
        ui.settings.performClick();
        assertFalse(glassSwitch().isChecked());
        tapRow("Reset preferences");
        assertTrue(a.appearance().glass);
        assertNull(field("operation"));
        assertNull(shadowOf(a).getNextStartedActivity());
    }

    @Test public void missingGlassPatchIgnoresEvenASavedOptIn() throws Exception {
        app.getSharedPreferences("lens_enhanced",0).edit().putBoolean(Appearance.GLASS_PREF,true).commit();
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        assertFalse(a.appearance().glass);
        ((ReviewScreen)field("screen")).settings.performClick();
        ListView list = ShadowAlertDialog.getLatestAlertDialog().getListView();
        for (int i=0;i<list.getCount();i++) assertNotEquals("Liquid glass",list.getItemAtPosition(i));
    }

    @Test public void glassIsManifestOnlyAndSurvivesThemeChanges() throws Exception {
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN).putExtra("app.lensenhanced.glass",true));
        assertFalse(a.appearance().glass);
        controller.pause().stop().destroy();
        install("strict","glass","yandex");
        a = shareFixture();
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> { calls.incrementAndGet(); return new TransportTest.Fake(url); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen)field("screen");
        ui.preview.square();
        Rect before = ui.preview.selection();
        assertTrue(a.appearance().glass);
        ui.settings.performClick();
        tapRow("Liquid glass");
        assertFalse(a.appearance().glass);
        assertEquals(before,ui.preview.selection());
        ui.settings.performClick();
        tapRow("Center square");
        assertEquals(before,ui.preview.selection());
        ui.settings.performClick();
        tapRow("Liquid glass");
        assertTrue(a.appearance().glass);
        ui.settings.performClick();
        tapRow("Theme");
        tapRow("Dark");
        assertTrue(a.appearance().glass);
        assertTrue(secure(a.getWindow()));
        assertEquals(before,ui.preview.selection());
        assertEquals(Choice.YANDEX,field("choice"));
        assertNull(shadowOf(a).getNextStartedActivity());
        assertEquals(0,calls.get());
    }

    @Test public void amoledPatchIsDefaultAndCanBeOverriddenAndReset() throws Exception {
        install("black","strict","yandex");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        ReviewScreen ui = (ReviewScreen)field("screen");
        assertTrue(a.appearance().black);
        ui.settings.performClick();
        tapRow("Theme");
        tapRow("Light");
        assertFalse(a.appearance().dark);
        ui.settings.performClick();
        tapRow("Reset preferences");
        assertTrue(a.appearance().black);
        assertEquals(0,a.appearance().accent);
    }
    @Test @Config(qualifiers="night")
    public void systemFollowsNightAndPalettePairsStayReadable() {
        Appearance a = new Appearance(app,false);
        assertTrue(a.dark);
        assertFalse(a.black);
        assertNotNull(a.dynamic);
        for (int[] c : Palettes.COLORS) {
            assertTrue(Appearance.contrast(c[3],c[0])>=4.5);
            assertTrue(Appearance.contrast(c[4],c[1])>=4.5);
            assertTrue(Appearance.contrast(c[5],c[6])>=4.5);
            assertTrue(Appearance.contrast(c[7],c[8])>=4.5);
        }
    }
    private void simulatedShare(boolean change) throws Exception {
        if (change) install("strict", "yandex", "bing", "google", "tineye", "screenshots");
        registerBrowser("org.example.browser");
        if (change) registerBrowser("com.brave.browser");
        SearchActivity a = shareFixture();
        java.util.List<TransportTest.Fake> calls = new java.util.concurrent.CopyOnWriteArrayList<>();
        a.transport = url -> { TransportTest.Fake c = new TransportTest.Fake(url); calls.add(c); return c; };
        controller.setup();
        idle();
        ReviewScreen screen = (ReviewScreen) field("screen");
        assertTrue(calls.isEmpty());
        assertEquals("Search with Yandex", screen.action.getText().toString());
        assertEquals(change, screen.provider.isEnabled());
        if (change) {
            screen.provider.performClick();
            AlertDialog engines = ShadowAlertDialog.getLatestAlertDialog();
            assertFalse(secure(engines.getWindow()));
            shadowOf(engines).clickOnItem(1);
            assertEquals("Search with Bing", screen.action.getText().toString());
            screen.provider.performClick();
            shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(0);
            assertEquals("Search with Yandex", screen.action.getText().toString());
        }
        screen.settings.performClick();
        if (change) {
            AlertDialog settings = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals("Center square", settings.getListView().getItemAtPosition(6));
            shadowOf(settings).clickOnItem(6);
        }
        else ShadowAlertDialog.getLatestAlertDialog().dismiss();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(calls.isEmpty());
        Bitmap original = (Bitmap) field("image");
        Rect crop = screen.preview.selection();
        screen.action.performClick();
        assertFalse(screen.action.isEnabled());
        assertEquals(View.VISIBLE, screen.action.getVisibility());
        assertEquals(View.GONE, screen.cancel.getVisibility());
        assertEquals("Searching Yandex…", screen.action.getText().toString());
        screen.action.performClick();
        idle();
        assertEquals(((TextView)field("status")).getText().toString(), 1, calls.size());
        assertEquals("yandex.com", calls.get(0).getURL().getHost());
        Bitmap jpeg = Pixels.decode(calls.get(0).bytes.toByteArray());
        assertEquals(change ? 90 : 160, jpeg.getWidth());
        assertEquals(90, jpeg.getHeight());
        Intent tab = shadowOf(a).getNextStartedActivity();
        assertNotNull(tab);
        assertEquals(Intent.ACTION_VIEW, tab.getAction());
        assertEquals(change ? "com.brave.browser" : "org.example.browser", tab.getPackage());
        assertEquals("https", tab.getData().getScheme());
        assertEquals("yandex.com", tab.getData().getHost());
        assertEquals("/images/search", tab.getData().getPath());
        assertTrue(tab.hasExtra("android.support.customtabs.extra.SESSION"));
        assertNull(tab.getExtras().getBinder("android.support.customtabs.extra.SESSION"));
        assertNull(tab.getClipData());
        assertFalse(tab.hasExtra(Intent.EXTRA_STREAM));
        assertEquals(0, tab.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK));
        assertNull(field("visibleDialog"));
        assertFalse(a.isFinishing());
        screen.action.performClick();
        assertNull(shadowOf(a).getNextStartedActivity());
        assertEquals(1, calls.size());
        controller.pause().stop().restart().start().resume();
        assertSame(original, field("image"));
        assertEquals(crop, screen.preview.selection());
        assertTrue(screen.action.isEnabled());
        assertEquals("Search with Yandex", screen.action.getText().toString());
        assertEquals(1, calls.size());
    }

    @Test public void noBrowserBlocksUploadAndRetryChecksAgain() throws Exception {
        SearchActivity a = shareFixture();
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> { calls.incrementAndGet(); return new TransportTest.Fake(url); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen) field("screen");
        ui.action.performClick();
        assertEquals(0, calls.get());
        assertNull(field("operation"));
        AlertDialog error = (AlertDialog) field("visibleDialog");
        assertEquals("Retry", error.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
        registerBrowser("org.example.browser");
        error.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        idle();
        assertEquals(1, calls.get());
        assertEquals("org.example.browser", shadowOf(a).getNextStartedActivity().getPackage());
    }

    @Test public void uploadFailureWaitsForExplicitRetry() throws Exception {
        registerBrowser("com.brave.browser");
        SearchActivity a = shareFixture();
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> {
            if (calls.incrementAndGet() == 1) throw new java.net.SocketTimeoutException();
            return new TransportTest.Fake(url);
        };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen) field("screen");
        ui.preview.square();
        Rect before = ui.preview.selection();
        ui.action.performClick();
        idle();
        assertNull(shadowOf(a).getNextStartedActivity());
        assertEquals(1, calls.get());
        AlertDialog error = (AlertDialog) field("visibleDialog");
        assertTrue(secure(error.getWindow()));
        assertTrue(shadowOf(error).getMessage().toString().contains("timed out"));
        assertEquals(before, ui.preview.selection());
        assertEquals("Retry", error.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
        error.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        idle();
        assertEquals(2, calls.get());
        assertEquals("com.brave.browser", shadowOf(a).getNextStartedActivity().getPackage());
        assertEquals(before, ui.preview.selection());
    }

    @Test public void failedTabRetriesOnlyTheValidatedLink() throws Exception {
        registerBrowser("org.example.browser");
        SearchActivity a = shareFixture();
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        a.transport = url -> { calls.incrementAndGet(); return new TransportTest.Fake(url); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen) field("screen");
        ui.preview.square();
        Rect crop = ui.preview.selection();
        shadowOf(app).checkActivities(true);
        try {
            ui.action.performClick();
            idle();
        } finally { shadowOf(app).checkActivities(false); }
        AlertDialog error = (AlertDialog) field("visibleDialog");
        assertEquals(1, calls.get());
        assertNotNull(error);
        assertTrue(shadowOf(error).getMessage().toString().contains("open the tab"));
        error.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        idle();
        assertEquals(1, calls.get());
        assertEquals("yandex.com", shadowOf(a).getNextStartedActivity().getData().getHost());
        controller.recreate();
        assertEquals(crop, ((ReviewScreen) field("screen")).preview.selection());
        assertEquals(1, calls.get());
    }

    @Test public void tinEyeOnlyOpensItsHomepageAfterSeparateConfirmation() throws Exception {
        install("tineye", "strict","yandex","google");
        registerBrowser("com.brave.browser");
        SearchActivity a = shareFixture();
        a.getSharedPreferences("lens_enhanced",0).edit().putString("default","TINEYE").commit();
        a.transport = url -> { throw new AssertionError("TinEye must not post"); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen)field("screen");
        assertNotNull(field("image"));
        assertEquals("Open TinEye website",ui.action.getText().toString());
        assertNull(shadowOf(a).getNextStartedActivity());
        ui.action.performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNull(shadowOf(a).getNextStartedActivity());
        assertTrue(dialog.getButton(AlertDialog.BUTTON_POSITIVE).getFilterTouchesWhenObscured());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        Intent out = shadowOf(a).getNextStartedActivity();
        assertEquals("https://tineye.com/",out.getDataString());
        assertEquals("com.brave.browser",out.getPackage());
        assertNull(out.getClipData());
        assertFalse(out.hasExtra(Intent.EXTRA_STREAM));
        assertEquals(0,out.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    @Test public void offlineWithEveryEngineHasNeitherSearchNorOpenLink() throws Exception {
        install("offline","strict","yandex","google","bing","tineye","scan");
        SearchActivity a = shareFixture();
        a.transport = url -> { throw new AssertionError("Offline transport"); };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen)field("screen");
        assertEquals(Choice.SCAN,field("choice"));
        assertEquals(View.GONE,ui.provider.getVisibility());
        assertEquals(View.GONE,ui.action.getVisibility());
        ui.chip.result("https://example.org/");
        ui.chip.performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(dialog.isShowing());
        Button open = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        assertTrue(open == null || open.getVisibility() != View.VISIBLE);
        assertNull(shadowOf(a).getNextStartedActivity());
    }

    @Test public void incomingShareCannotSelectProviderOrReadOwnBridge() throws Exception {
        install("strict","yandex","google");
        SearchActivity a = start(new Intent(Intent.ACTION_MAIN));
        a.transport = url -> { throw new AssertionError("Unexpected connection"); };
        Uri local = Uri.parse("content://" + a.getPackageName() + ".lensenhanced/test");
        for (Uri source : new Uri[]{local,Uri.parse("https://example.org/a.jpg"),Uri.parse("file:///test.jpg")}) {
            controller.newIntent(new Intent(Intent.ACTION_SEND).setType("image/jpeg")
                    .putExtra(Intent.EXTRA_STREAM,source).putExtra("default","YANDEX")
                    .putExtra("app.lensenhanced.screenshots",true).putExtra("search",true));
            assertEquals(Choice.GOOGLE,field("choice"));
            assertNull(field("operation"));
            assertNull(field("image"));
            assertTrue(secure(a.getWindow()));
            assertNull(shadowOf(a).getNextStartedActivity());
        }
    }

    @Test public void bingSearchSendsOnlyOnceAndDoesNotReplayTheRedirect() throws Exception {
        install("strict","yandex","google","bing");
        registerBrowser("com.brave.browser");
        SearchActivity a = shareFixture();
        a.getSharedPreferences("lens_enhanced",0).edit().putString("default","BING").commit();
        java.util.List<TransportTest.Fake> calls = new java.util.concurrent.CopyOnWriteArrayList<>();
        a.transport = url -> {
            TransportTest.Fake c = new TransportTest.Fake(url);
            c.status = 303;
            c.location = "/images/search?insightsToken=fixture";
            calls.add(c);
            return c;
        };
        controller.setup();
        idle();
        ReviewScreen ui = (ReviewScreen)field("screen");
        assertEquals("Search with Bing",ui.action.getText().toString());
        ui.preview.square();
        assertTrue(calls.isEmpty());
        ui.action.performClick();
        ui.action.performClick();
        idle();
        assertEquals(1,calls.size());
        TransportTest.Fake c = calls.get(0);
        assertEquals("www.bing.com",c.getURL().getHost());
        assertEquals("POST",c.getRequestMethod());
        assertFalse(c.getInstanceFollowRedirects());
        assertTrue(c.closed);
        String wire = c.bytes.toString("US-ASCII");
        String payload = wire.split("name=\"imageBin\"\r\n\r\n")[1].split("\r\n")[0];
        Bitmap photo = Pixels.decode(android.util.Base64.decode(payload,android.util.Base64.DEFAULT));
        assertEquals(90,photo.getWidth());
        assertEquals(90,photo.getHeight());
        Intent out = shadowOf(a).getNextStartedActivity();
        assertEquals("https://www.bing.com/images/search?insightsToken=fixture",out.getDataString());
        assertNull(out.getClipData());
        assertNull(shadowOf(a).getNextStartedActivity());
    }
}
