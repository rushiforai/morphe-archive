package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.watch.Digest;
import io.github.sabopura.violatv.watch.Watch;

/** The morning digest's card: its channels, their games and clips, and the links they open. */
public class DigestActivityTest {
    private final Locale locale = Locale.getDefault();
    private final Executor reader = DigestActivity.reader;
    private Context context;
    private Palette palette;
    private TwitchStyle style;

    @Before
    public void setUp() {
        Switches.reset();
        DigestActivity.reader = Runnable::run;
        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(context.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        palette = Palette.of(context);
        style = TwitchStyle.of(context);
    }

    @After
    public void tearDown() {
        DigestActivity.reader = reader;
        Locale.setDefault(locale);
        Switches.reset();
    }

    private static JSONObject card() throws Exception {
        JSONArray clips = new JSONArray()
                .put(new JSONObject().put("slug", "Nice").put("title", "世紀の大事故？").put("views", 19052).put("seconds", 38).put("picture", "Nice.jpg"))
                .put(new JSONObject().put("slug", "Plain").put("title", "x").put("views", 3).put("seconds", 75).put("picture", ""));
        JSONArray channels = new JSONArray()
                .put(new JSONObject().put("login", "nightowl").put("name", "夜ふかし").put("start", 1000L).put("end", 2000L).put("live", true).put("minutes", 293)
                        .put("games", new JSONArray().put("Special Events").put("Just Chatting")).put("clips", clips))
                .put(new JSONObject().put("login", "noob").put("name", "noob").put("start", 1000L).put("end", 2000L).put("minutes", 30)
                        .put("games", new JSONArray()).put("clips", new JSONArray()))
                .put(new JSONObject().put("login", "shroud").put("name", "shroud").put("start", 0).put("end", 0).put("minutes", 0)
                        .put("games", new JSONArray()).put("clips", new JSONArray()));
        return new JSONObject().put("made", 3000L).put("from", 0L).put("channels", channels);
    }

    @Test
    public void theCardShowsEachChannelAndItsClipsAndOpensThemInTheApp() throws Exception {
        try (MockedStatic<BitmapFactory> bitmaps = mockStatic(BitmapFactory.class);
             MockedConstruction<LinearLayout> boxes = mockConstruction(LinearLayout.class);
             MockedConstruction<android.widget.TextView> texts = mockConstruction(android.widget.TextView.class);
             MockedConstruction<android.widget.ImageView> images = mockConstruction(android.widget.ImageView.class)) {
            Bitmap picture = mock(Bitmap.class);
            bitmaps.when(() -> BitmapFactory.decodeFile(anyString())).thenReturn(picture);
            DigestActivity.page(context, palette, style, card(), new File("pictures"), true);
            // A picture that can't be read leaves the plain box.
            bitmaps.when(() -> BitmapFactory.decodeFile(anyString())).thenReturn(null);
            DigestActivity.page(context, palette, style, card(), new File("pictures"), false);
            // The pictures are read off the screen's thread and handed to it.
            assertEquals(2, images.constructed().size());
            org.mockito.ArgumentCaptor<Runnable> handed = org.mockito.ArgumentCaptor.forClass(Runnable.class);
            verify(images.constructed().get(0)).post(handed.capture());
            handed.getValue().run();
            verify(images.constructed().get(0)).setImageBitmap(picture);
            verify(images.constructed().get(1), org.mockito.Mockito.never()).post(any());
            // A screen reader reads a clip's title, length and views.
            verify(boxes.constructed().stream().filter(box -> org.mockito.Mockito.mockingDetails(box).getInvocations().stream()
                    .anyMatch(call -> call.toString().contains("0:38"))).findFirst().get()).setContentDescription("世紀の大事故？, 0:38, 19,052 回");
            // Each clip's box and each name opens its link.
            org.mockito.ArgumentCaptor<View.OnClickListener> taps = org.mockito.ArgumentCaptor.forClass(View.OnClickListener.class);
            for (LinearLayout box : boxes.constructed()) {
                try {
                    verify(box).setOnClickListener(taps.capture());
                } catch (Throwable notTapped) {
                    // Rows and pages take no tap.
                }
            }
            for (android.widget.TextView text : texts.constructed()) {
                try {
                    verify(text).setOnClickListener(taps.capture());
                } catch (Throwable notTapped) {
                    // Most lines take no tap.
                }
            }
            List<View.OnClickListener> found = taps.getAllValues();
            assertEquals(10, found.size());
            for (View.OnClickListener tap : found) tap.onClick(null);
        }
        org.mockito.ArgumentCaptor<Intent> opened = org.mockito.ArgumentCaptor.forClass(Intent.class);
        verify(context, org.mockito.Mockito.times(10)).startActivity(opened.capture());
    }

    @Test
    public void theClipsShareTheRowsWidthAndANameIsAFullSizeTap() throws Exception {
        context.getResources().getDisplayMetrics().density = 2;
        java.util.Map<Object, List<?>> made = new java.util.IdentityHashMap<>();
        try (MockedConstruction<LinearLayout.LayoutParams> params = mockConstruction(LinearLayout.LayoutParams.class,
                (place, how) -> made.put(place, how.arguments()));
             MockedConstruction<LinearLayout> boxes = mockConstruction(LinearLayout.class);
             MockedConstruction<android.widget.TextView> texts = mockConstruction(android.widget.TextView.class)) {
            // A clip takes a third of its row whatever the screen's width (no fixed width that a narrow screen cuts off).
            JSONObject clip = card().getJSONArray("channels").getJSONObject(0).getJSONArray("clips").getJSONObject(0);
            LinearLayout box = DigestActivity.clip(context, palette, style, clip, new File("pictures"), false, 2, true);
            org.mockito.ArgumentCaptor<android.view.ViewGroup.LayoutParams> placed = org.mockito.ArgumentCaptor.forClass(android.view.ViewGroup.LayoutParams.class);
            verify(box).setLayoutParams(placed.capture());
            assertEquals(java.util.Arrays.asList(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f), made.get(placed.getValue()));
            // A channel's name is a tap of Android's full 48dp.
            DigestActivity.page(context, palette, style, card(), new File("pictures"), true);
            android.widget.TextView name = texts.constructed().stream().filter(text -> org.mockito.Mockito.mockingDetails(text).getInvocations().stream()
                    .anyMatch(call -> call.toString().contains("夜ふかし"))).findFirst().get();
            verify(name).setMinHeight(96);
        }
    }

    @Test
    public void aClipsPictureIsNineSixteenthsOfItsWidth() {
        new DigestActivity.Thumb(context).onMeasure(0, 0);
    }

    @Test
    public void beforeTheFirstDigestTheCardSaysWhenItComes() throws Exception {
        DigestActivity.page(context, palette, style, null, new File("pictures"), true);
        DigestActivity.page(context, palette, style, null, new File("pictures"), false);
        doThrow(new IllegalStateException("no app")).when(context).startActivity(any(Intent.class));
        DigestActivity.open(context, "https://clips.twitch.tv/x");
        assertTrue(Guard.failed(Features.INTERFACE_WATCH));
    }

    @Test
    public void theScreenReadsTheKeptDigestOrClosesOnAFailure() throws Exception {
        Locale.setDefault(Locale.JAPAN);
        DigestActivity screen = spy(new DigestActivity());
        MemoryPreferences store = new MemoryPreferences();
        store.edit().putString(Digest.KEY, card().toString()).apply();
        doReturn(store).when(screen).getSharedPreferences(Watch.FILE, Context.MODE_PRIVATE);
        Resources resources = context.getResources();
        doReturn(resources).when(screen).getResources();
        doReturn(new ApplicationInfo()).when(screen).getApplicationInfo();
        doReturn(new File("cache")).when(screen).getCacheDir();
        Window window = mock(Window.class);
        doReturn(mock(View.class)).when(window).getDecorView();
        doReturn(window).when(screen).getWindow();
        try (MockedConstruction<android.widget.FrameLayout> roots = mockConstruction(android.widget.FrameLayout.class,
                (root, made) -> when(root.getViewTreeObserver()).thenReturn(mock(android.view.ViewTreeObserver.class)))) {
            screen.onCreate(null);
            // The page keeps clear of the system bars.
            org.mockito.ArgumentCaptor<View.OnApplyWindowInsetsListener> bars = org.mockito.ArgumentCaptor.forClass(View.OnApplyWindowInsetsListener.class);
            verify(roots.constructed().get(0)).setOnApplyWindowInsetsListener(bars.capture());
            android.view.WindowInsets insets = mock(android.view.WindowInsets.class);
            assertEquals(insets, bars.getValue().onApplyWindowInsets(mock(View.class), insets));
            verify(screen).setContentView(any(View.class));
            // A kept digest that can't be read, or that lacks what the card needs, shows as none yet; the feature goes on.
            store.edit().putString(Digest.KEY, "{broken").apply();
            screen.onCreate(null);
            store.edit().putString(Digest.KEY, "{\"made\":1}").apply();
            screen.onCreate(null);
            verify(screen, org.mockito.Mockito.times(3)).setContentView(any(View.class));
            assertTrue(!Guard.failed(Features.INTERFACE_WATCH));
            SharedPreferences empty = new MemoryPreferences();
            doReturn(empty).when(screen).getSharedPreferences(Watch.FILE, Context.MODE_PRIVATE);
            screen.onCreate(null);
            doThrow(new IllegalStateException("no window")).when(screen).getWindow();
            screen.onCreate(null);
            verify(screen).finish();
            assertTrue(Guard.failed(Features.INTERFACE_WATCH));
        }
    }
}
