package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import android.app.DownloadManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Environment;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The clips feed menu's Download clip row: only for a clip, above Cancel, once; a tap saves the best file to Downloads/Twitch. */
public class ClipDownloadTest {
    private static final int FEATURE = Features.PLAYBACK_CLIP_DOWNLOAD;
    private static final String SLUG = "BraveQuietOtterPog-xK2pL9mQ4rT7vW1z";
    /** The shape gql.twitch.tv answered for a public clip, with shorter addresses and a token of our own. */
    static final String ANSWER = "{\"data\":{\"clip\":{\"videoQualities\":["
            + "{\"quality\":\"720\",\"sourceURL\":\"https://d1ndex63qxojbr.cloudfront.net/nauth/a/720.mp4\"},"
            + "{\"quality\":\"1080\",\"sourceURL\":\"https://d1ndex63qxojbr.cloudfront.net/nauth/a/1080.mp4\"},"
            + "{\"quality\":\"1440\",\"sourceURL\":\"http://insecure.example/1440.mp4\"}, null],"
            + "\"playbackAccessToken\":{\"signature\":\"abc123\",\"value\":\"{\\\"clip_uri\\\":\\\"x\\\"}\"}}}}";
    private static final Map<String, Integer> IDS = new HashMap<>();
    static {
        IDS.put("cancel_button", 1);
        IDS.put("share_button", 2);
        IDS.put("share_row_icon", 3);
        IDS.put("share_row_text", 4);
        IDS.put("touch_outside", 5);
        IDS.put("ic_download", 9);
    }

    private final Object fragment = new Object();
    private final List<String> notes = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private final java.util.concurrent.Executor io = Gql.io;
    private final java.util.concurrent.Executor main = Gql.main;
    private Context context;
    private View root;
    private View cancel;
    private ViewGroup list;
    private DownloadManager manager;
    private Locale locale;
    private MockedStatic<ClipDownload> clips;
    private MockedStatic<Notice> notice;
    private MockedStatic<StitchedAds> gql;
    private String answer = ANSWER;

    @Before
    public void setUp() throws ReflectiveOperationException {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        Switches.set(FEATURE, true);
        Field known = Ids.class.getDeclaredField("KNOWN");
        known.setAccessible(true);
        ((Map<?, ?>) known.get(null)).clear();
        Gql.io = Runnable::run;
        Gql.main = Runnable::run;

        context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(context.getApplicationContext()).thenReturn(context);
        when(resources.getIdentifier(anyString(), anyString(), eq("tv.twitch.android.app")))
                .thenAnswer(call -> IDS.getOrDefault((String) call.getArgument(0), 0));
        manager = mock(DownloadManager.class);
        when(context.getSystemService(Context.DOWNLOAD_SERVICE)).thenReturn(manager);

        root = mock(View.class);
        when(root.getContext()).thenReturn(context);
        when(root.getRootView()).thenReturn(root);
        cancel = mock(View.class);
        list = mock(ViewGroup.class);
        when(cancel.getParent()).thenReturn(list);
        when(list.getChildCount()).thenReturn(2);
        View share = share();
        when(list.getChildAt(0)).thenReturn(share);
        when(list.getChildAt(1)).thenReturn(cancel);
        when(list.indexOfChild(cancel)).thenReturn(1);
        when(root.findViewById(1)).thenReturn(cancel);
        when(root.findViewById(2)).thenReturn(share);
        View outside = mock(View.class);
        when(outside.performClick()).thenReturn(true);
        when(root.findViewById(5)).thenReturn(outside);

        clips = mockStatic(ClipDownload.class, CALLS_REAL_METHODS);
        clips.when(() -> ClipDownload.presenterOf(fragment)).thenReturn("presenter");
        clips.when(() -> ClipDownload.argumentsOf("presenter")).thenReturn("arguments");
        clips.when(() -> ClipDownload.itemOf("arguments")).thenReturn("clip item");
        clips.when(() -> ClipDownload.clipOf("clip item")).thenReturn("clip");
        clips.when(() -> ClipDownload.slugOf("clip")).thenReturn(SLUG);
        clips.when(() -> ClipDownload.titleOf("clip")).thenReturn("Nice shot");
        clips.when(() -> ClipDownload.channelOf("clip")).thenReturn("some_streamer");
        notice = mockStatic(Notice.class, CALLS_REAL_METHODS);
        notice.when(() -> Notice.show(any(), anyString(), anyString())).thenAnswer(call -> notes.add(call.getArgument(1)));
        gql = mockStatic(StitchedAds.class);
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
            asked.add(call.getArgument(1));
            if (answer == null) throw new IOException("offline");
            return answer;
        });
    }

    /** The menu's Share row, with its icon and text, the model the new row is drawn like. */
    private View share() {
        View share = mock(View.class);
        ViewGroup.MarginLayoutParams size = new ViewGroup.MarginLayoutParams(0, 0);
        size.height = 144;
        size.topMargin = 12;
        when(share.getLayoutParams()).thenReturn(size);
        when(share.getPaddingLeft()).thenReturn(36);
        Drawable back = mock(Drawable.class);
        Drawable.ConstantState state = mock(Drawable.ConstantState.class);
        Drawable copy = mock(Drawable.class);
        when(back.getConstantState()).thenReturn(state);
        when(state.newDrawable()).thenReturn(copy);
        when(copy.mutate()).thenReturn(copy);
        when(share.getBackground()).thenReturn(back);
        ImageView icon = mock(ImageView.class);
        ViewGroup.LayoutParams iconSize = new ViewGroup.LayoutParams(0, 0);
        iconSize.width = 72;
        when(icon.getLayoutParams()).thenReturn(iconSize);
        when(icon.getImageTintList()).thenReturn(mock(ColorStateList.class));
        TextView text = mock(TextView.class);
        when(text.getTextSize()).thenReturn(42f);
        ViewGroup.MarginLayoutParams textPlace = mock(ViewGroup.MarginLayoutParams.class);
        when(textPlace.getMarginStart()).thenReturn(24);
        when(text.getLayoutParams()).thenReturn(textPlace);
        when(root.findViewById(3)).thenReturn(icon);
        when(root.findViewById(4)).thenReturn(text);
        return share;
    }

    @After
    public void tearDown() {
        clips.close();
        notice.close();
        gql.close();
        Gql.io = io;
        Gql.main = main;
        Switches.reset();
        Locale.setDefault(locale);
    }

    @Test
    public void offTheMenuIsLeftAlone() {
        Switches.set(FEATURE, false);
        assertSame(root, ClipDownload.menu(fragment, root));
        verifyNoInteractions(list);
        assertNull(ClipDownload.menu(fragment, null));
    }

    @Test
    public void aClipsMenuGetsTheRowAboveCancelDrawnLikeShare() {
        try (MockedConstruction<LinearLayout> rows = mockConstruction(LinearLayout.class);
             MockedConstruction<ImageView> icons = mockConstruction(ImageView.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            assertSame(root, ClipDownload.menu(fragment, root));
            LinearLayout row = rows.constructed().get(0);
            verify(list).addView(row, 1);
            verify(row).setTag(ClipDownload.MARK);
            verify(row).setPadding(36, 0, 0, 0);
            verify(row).setBackground(any(Drawable.class));
            ArgumentCaptor<ViewGroup.LayoutParams> size = ArgumentCaptor.forClass(ViewGroup.LayoutParams.class);
            verify(row).setLayoutParams(size.capture());
            assertEquals(12, ((ViewGroup.MarginLayoutParams) size.getValue()).topMargin);
            verify(icons.constructed().get(0)).setImageResource(9);
            verify(icons.constructed().get(0)).setImageTintList(any(ColorStateList.class));
            TextView text = texts.constructed().get(0);
            verify(text).setText("Download clip");
            verify(text).setTextSize(TypedValue.COMPLEX_UNIT_PX, 42f);
            verify(row).setContentDescription("Download clip");
            verify(row).setOnClickListener(any());
        }
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aMenuThatHasTheRowGetsNoSecond() {
        View added = mock(View.class);
        when(added.getTag()).thenReturn(ClipDownload.MARK);
        when(list.getChildAt(1)).thenReturn(added);
        ClipDownload.menu(fragment, root);
        verify(list, never()).addView(any(), anyInt());
    }

    @Test
    public void aStreamsMenuOrAnOddMenuGetsNothing() {
        clips.when(() -> ClipDownload.clipOf("clip item")).thenThrow(new ClassCastException("a stream's item"));
        ClipDownload.menu(fragment, root);
        clips.when(() -> ClipDownload.itemOf("arguments")).thenReturn(null);
        ClipDownload.menu(fragment, root);
        clips.when(() -> ClipDownload.itemOf("arguments")).thenReturn("clip item");
        clips.when(() -> ClipDownload.clipOf("clip item")).thenReturn("clip");
        clips.when(() -> ClipDownload.slugOf("clip")).thenReturn("");
        ClipDownload.menu(fragment, root);
        clips.when(() -> ClipDownload.slugOf("clip")).thenReturn(null);
        ClipDownload.menu(fragment, root);
        when(cancel.getParent()).thenReturn(null);
        ClipDownload.menu(fragment, root);
        when(root.findViewById(1)).thenReturn(null);
        ClipDownload.menu(fragment, root);
        verify(list, never()).addView(any(), anyInt());
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aRowWithoutShareToCopyStillDraws() {
        when(root.findViewById(2)).thenReturn(null);
        when(root.findViewById(3)).thenReturn(null);
        when(root.findViewById(4)).thenReturn(null);
        IDS.put("ic_download", 0);
        try (MockedConstruction<ImageView> icons = mockConstruction(ImageView.class)) {
            ClipDownload.menu(fragment, root);
            verify(icons.constructed().get(0), never()).setImageResource(anyInt());
        } finally {
            IDS.put("ic_download", 9);
        }
        verify(list).addView(any(View.class), eq(1));
    }

    @Test
    public void aTapClosesTheMenuAndSavesTheBestQualityToDownloadsTwitch() throws Exception {
        View tapped = tap();
        try (MockedConstruction<DownloadManager.Request> requests = mockConstruction(DownloadManager.Request.class)) {
            ((View.OnClickListener) clickOf()).onClick(tapped);
            DownloadManager.Request request = requests.constructed().get(0);
            verify(request).setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Twitch/some_streamer - Nice shot - " + SLUG + ".mp4");
            verify(request).setTitle("Nice shot");
            verify(request).setMimeType("video/mp4");
            verify(request).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            verify(manager).enqueue(request);
        }
        verify((View) root.findViewById(5)).performClick();
        assertEquals(Arrays.asList("Saving the clip"), notes);
        JSONObject sent = new JSONObject(asked.get(0));
        assertEquals(ClipDownload.QUERY, sent.getString("query"));
        assertEquals(SLUG, sent.getJSONObject("variables").getString("slug"));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aClipWithoutAFileOrARefusedDownloadSaysSo() throws Exception {
        clips.when(() -> ClipDownload.titleOf("clip")).thenReturn(null);
        View tapped = tap();
        Object click = clickOf();
        answer = null;
        ((View.OnClickListener) click).onClick(tapped);
        answer = ANSWER;
        when(manager.enqueue(any())).thenThrow(new SecurityException("no storage permission"));
        try (MockedConstruction<DownloadManager.Request> requests = mockConstruction(DownloadManager.Request.class)) {
            ((View.OnClickListener) click).onClick(tapped);
            verify(requests.constructed().get(0)).setTitle("some_streamer - " + SLUG + ".mp4");
        }
        assertEquals(Arrays.asList("Saving the clip", "Couldn't find this clip's video", "Saving the clip", "Couldn't start the download"), notes);
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aFailureTurnsTheFeatureOffAndLeavesTheMenu() {
        View tapped = mock(View.class);
        when(tapped.getContext()).thenThrow(new IllegalStateException("detached"));
        ClipDownload.download(tapped, SLUG, "", "");
        assertTrue(Guard.failed(FEATURE));
        Switches.reset();
        Switches.set(FEATURE, true);
        clips.when(() -> ClipDownload.argumentsOf("presenter")).thenThrow(new NullPointerException("no presenter yet"));
        assertSame(root, ClipDownload.menu(fragment, root));
        assertTrue(Guard.failed(FEATURE));
        assertFalse(ClipDownload.on());
    }

    @Test
    public void theAddressIsTheBestSecureFileWithTheSignedToken() throws Exception {
        assertEquals("https://d1ndex63qxojbr.cloudfront.net/nauth/a/1080.mp4?sig=abc123&token=%7B%22clip_uri%22%3A%22x%22%7D",
                ClipDownload.address(new JSONObject(ANSWER).getJSONObject("data")));
        assertEquals("https://h/a.mp4?x=1&sig=s&token=t", ClipDownload.address(new JSONObject(
                "{\"clip\":{\"videoQualities\":[{\"quality\":\"360\",\"sourceURL\":\"https://h/a.mp4?x=1\"}],\"playbackAccessToken\":{\"signature\":\"s\",\"value\":\"t\"}}}")));
        assertNull(ClipDownload.address(new JSONObject("{\"clip\":null}")));
        assertNull(ClipDownload.address(new JSONObject("{\"clip\":{\"videoQualities\":[]}}")));
        assertNull(ClipDownload.address(new JSONObject("{\"clip\":{\"videoQualities\":[],\"playbackAccessToken\":{\"signature\":\"s\",\"value\":\"t\"}}}")));
        assertNull(ClipDownload.address(new JSONObject(
                "{\"clip\":{\"videoQualities\":[{\"quality\":\"360\",\"sourceURL\":\"https://h/a.mp4\"}],\"playbackAccessToken\":{\"signature\":\"\",\"value\":\"t\"}}}")));
        assertNull(ClipDownload.address(new JSONObject(
                "{\"clip\":{\"videoQualities\":[{\"quality\":\"360\",\"sourceURL\":\"https://h/a.mp4\"}],\"playbackAccessToken\":{\"signature\":\"s\",\"value\":\"\"}}}")));
    }

    @Test
    public void heightsAndFileNames() {
        assertEquals(1080, ClipDownload.height("1080"));
        assertEquals(720, ClipDownload.height("720p60"));
        assertEquals(0, ClipDownload.height("source"));
        assertEquals(0, ClipDownload.height(""));
        assertEquals("a b - c d - slug.mp4", ClipDownload.fileName("a/b", "c:\n*d?", "slug"));
        assertEquals("slug.mp4", ClipDownload.fileName("", "  ", "slug"));
        assertEquals("clip.mp4", ClipDownload.fileName("", "", "<>"));
        String longTitle = new String(new char[300]).replace((char) 0, (char) 120);
        assertEquals(124, ClipDownload.fileName("", longTitle, "slug").length());
        // A long Japanese title is cut by bytes (3 each), at a whole character, and the slug stays (QA 1.1.0, R1-15).
        String japanese = new String(new char[100]).replace((char) 0, 'あ') + "😀";
        String name = ClipDownload.fileName("チャンネル", japanese, "SlugThatTellsClipsApart");
        assertTrue(name.endsWith(" - SlugThatTellsClipsApart.mp4"));
        assertTrue(name.startsWith("チャンネル - あ"));
        assertTrue(name.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 124);
        assertFalse(name.contains("�"));
    }

    @Test
    public void theNoticeShowsTheTitleWithoutItsSteeringCharacters() {
        // The review of R1a: the file's name was cleaned, and the download's notice still showed the title as it came.
        try (MockedConstruction<DownloadManager.Request> requests = mockConstruction(DownloadManager.Request.class)) {
            ClipDownload.save(context, "https://clips.example/a.mp4", "a.mp4", "funny\u202Egpj.exe");
            verify(requests.constructed().get(0)).setTitle("funny gpj.exe");
        }
    }

    /** A title's invisible characters that steer how a name reads don't reach the file's name (QA 1.1.0, R1a-8). */
    @Test
    public void aTitleCannotDisguiseTheFilesName() {
        assertEquals("ch - funny gpj.exe - slug.mp4", ClipDownload.fileName("ch\u200E", "funny\u202Egpj.exe\u2066", "slug\u2028\u0085"));
    }

    @Test
    public void theBridgesAreEmptyStubs() {
        clips.close();
        assertNull(ClipDownload.presenterOf(fragment));
        assertNull(ClipDownload.argumentsOf(fragment));
        assertNull(ClipDownload.itemOf(fragment));
        assertNull(ClipDownload.clipOf(fragment));
        assertNull(ClipDownload.slugOf(fragment));
        assertNull(ClipDownload.titleOf(fragment));
        assertNull(ClipDownload.channelOf(fragment));
        clips = mockStatic(ClipDownload.class, CALLS_REAL_METHODS);
    }

    /** The view the row's tap comes from. */
    private View tap() {
        View tapped = mock(View.class);
        when(tapped.getContext()).thenReturn(context);
        when(tapped.getRootView()).thenReturn(root);
        return tapped;
    }

    /** The row's click listener, from adding the row to the menu. */
    private Object clickOf() {
        try (MockedConstruction<LinearLayout> rows = mockConstruction(LinearLayout.class)) {
            ClipDownload.menu(fragment, root);
            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(rows.constructed().get(0)).setOnClickListener(click.capture());
            return click.getValue();
        }
    }
}
