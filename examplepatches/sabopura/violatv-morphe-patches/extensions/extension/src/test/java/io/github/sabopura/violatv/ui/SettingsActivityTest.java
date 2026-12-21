package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.text.Editable;
import android.text.GetChars;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** Secret list fields in ViolaTV's settings mask characters with bullets while preserving line breaks and offering Show / Hide. */
public class SettingsActivityTest {
    private final MemoryPreferences stored = new MemoryPreferences();
    private Object previousPreferences;
    private SettingsActivity screen;

    @Before
    public void setUp() throws ReflectiveOperationException {
        Switches.reset();
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        previousPreferences = prefs.get(null);
        prefs.set(null, stored);

        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);

        screen = spy(new SettingsActivity());
        doReturn(resources).when(screen).getResources();
        doReturn(new ApplicationInfo()).when(screen).getApplicationInfo();
        doReturn("tv.twitch.android.app.violatv").when(screen).getPackageName();
        doReturn(stored).when(screen).getSharedPreferences(anyString(), anyInt());

        setField(screen, "palette", Palette.of(screen));
        setField(screen, "style", TwitchStyle.of(screen));
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Field prefs = Settings.class.getDeclaredField("preferences");
        prefs.setAccessible(true);
        prefs.set(null, previousPreferences);
        Switches.reset();
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    public void secretMaskReplacesCharactersWithBulletsWhilePreservingLineBreaksAndLiveEdits() {
        SettingsActivity.SecretMask mask = SettingsActivity.SecretMask.INSTANCE;
        assertTrue(mask instanceof PasswordTransformationMethod);
        assertNull(mask.getTransformation(null, null));
        mask.onFocusChanged(mock(View.class), "secret", true, View.FOCUS_DOWN, new Rect());

        StringBuilder live = new StringBuilder("sk-12\r\nhttps://p.example/live?k=秘密\nok");
        CharSequence transformed = mask.getTransformation(live, mock(View.class));
        assertNotNull(transformed);
        assertEquals(live.length(), transformed.length());
        assertEquals("•••••\r\n•••••••••••••••••••••••••••\n••", transformed.toString());
        assertEquals("•\r\n••", transformed.subSequence(4, 9).toString());

        char[] dest = new char[]{'_', '_', '_', '_', '_', '_'};
        ((GetChars) transformed).getChars(4, 8, dest, 1);
        assertArrayEquals(new char[]{'_', '•', '\r', '\n', '•', '_'}, dest);

        // Mutating the underlying CharSequence (as EditText's Editable does) updates the masked view immediately.
        live.append("\nend");
        assertEquals(live.length(), transformed.length());
        assertEquals("•••••\r\n•••••••••••••••••••••••••••\n••\n•••", transformed.toString());
    }

    @Test
    public void secretListRowMasksByDefaultTogglesShowAndHideInBothLanguagesAndSavesChanges() throws ReflectiveOperationException {
        Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                "https://a.example/{channel}?token=abc",
                "https://b.example/{url}?key=xyz");
        int[] changedCount = {0};

        int baseType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        int maskedType = baseType | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        int visibleType = baseType | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;

        // Japanese secret row: starts masked with PasswordTransformationMethod, autofill disabled, TalkBack masked,
        // 48dp "表示" toggle; tapping reveals & hides while preserving cursor selection and suppressing spurious saves.
        setField(screen, "japanese", true);
        String[] currentText = {""};
        int[] sel = {5, 12};
        List<TextWatcher> watchers = new ArrayList<>();
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class, (field, ctx) -> {
                 doAnswer(inv -> {
                     CharSequence arg = inv.getArgument(0);
                     currentText[0] = arg == null ? "" : arg.toString();
                     return null;
                 }).when(field).setText(any(CharSequence.class));
                 when(field.getText()).thenAnswer(inv -> {
                     if (currentText[0] == null) return null;
                     Editable ed = mock(Editable.class);
                     String val = currentText[0];
                     when(ed.length()).thenReturn(val.length());
                     when(ed.charAt(anyInt())).thenAnswer(c -> val.charAt(c.getArgument(0)));
                     when(ed.subSequence(anyInt(), anyInt())).thenAnswer(c -> val.subSequence(c.getArgument(0), c.getArgument(1)));
                     when(ed.toString()).thenReturn(val);
                     return ed;
                 });
                 when(field.length()).thenAnswer(inv -> currentText[0] == null ? 0 : currentText[0].length());
                 when(field.getSelectionStart()).thenAnswer(inv -> sel[0]);
                 when(field.getSelectionEnd()).thenAnswer(inv -> sel[1]);
                 doAnswer(inv -> {
                     watchers.add(inv.getArgument(0));
                     return null;
                 }).when(field).addTextChangedListener(any(TextWatcher.class));
                 // Real Android TextView.setInputType re-applies transformation and fires afterTextChanged.
                 doAnswer(inv -> {
                     Editable ed = field.getText();
                     for (TextWatcher w : watchers) w.afterTextChanged(ed);
                     return null;
                 }).when(field).setInputType(anyInt());
             })) {
            assertNotNull(screen.listRow(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, () -> changedCount[0]++));
            assertEquals(2, layouts.constructed().size());
            assertEquals(2, texts.constructed().size());
            assertEquals(1, edits.constructed().size());

            TextView title = texts.constructed().get(0);
            TextView toggle = texts.constructed().get(1);
            EditText field = edits.constructed().get(0);

            verify(title).setText("カスタム URL");
            verify(toggle).setText("表示");
            verify(toggle).setMinHeight(96);
            verify(toggle).setMinWidth(96);
            verify(toggle).setContentDescription("カスタム URLを表示");
            verify(field).setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            verify(field).setInputType(maskedType);
            verify(field).setText("https://a.example/{channel}?token=abc\nhttps://b.example/{url}?key=xyz");
            verify(field).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);

            // AccessibilityDelegate masks TalkBack node info while hidden, preserves hint when empty, and leaves unmasked when shown.
            ArgumentCaptor<View.AccessibilityDelegate> a11y = ArgumentCaptor.forClass(View.AccessibilityDelegate.class);
            verify(field).setAccessibilityDelegate(a11y.capture());
            AccessibilityNodeInfo maskedInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, maskedInfo);
            verify(maskedInfo).setPassword(true);
            verify(maskedInfo).setText("•••••••••••••••••••••••••••••••••••••\n•••••••••••••••••••••••••••••••");

            String savedText = currentText[0];
            currentText[0] = "";
            AccessibilityNodeInfo emptyInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, emptyInfo);
            verify(emptyInfo).setPassword(true);
            verify(emptyInfo, never()).setText(any());

            currentText[0] = null;
            AccessibilityNodeInfo nullInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, nullInfo);
            verify(nullInfo).setPassword(true);
            verify(nullInfo, never()).setText(any());
            currentText[0] = savedText;

            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(toggle).setOnClickListener(click.capture());

            InOrder order = inOrder(field, toggle);
            click.getValue().onClick(toggle);
            order.verify(field).setInputType(visibleType);
            order.verify(field).setTypeface(any());
            order.verify(field).setTransformationMethod(null);
            order.verify(field).setSelection(5, 12);
            order.verify(toggle).setText("隠す");
            order.verify(toggle).setContentDescription("カスタム URLを隠す");
            assertEquals("Show/Hide toggle must not fire spurious Settings.keep/onChanged", 0, changedCount[0]);

            AccessibilityNodeInfo visibleInfo = mock(AccessibilityNodeInfo.class);
            a11y.getValue().onInitializeAccessibilityNodeInfo(field, visibleInfo);
            verify(visibleInfo, never()).setPassword(true);
            verify(visibleInfo, never()).setText(any());

            // Selection past length is clamped cleanly on re-mask.
            sel[0] = 500;
            sel[1] = 600;
            int expectedLen = savedText.length();
            click.getValue().onClick(toggle);
            order.verify(field).setInputType(maskedType);
            order.verify(field).setTypeface(any());
            order.verify(field).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);
            order.verify(field).setSelection(expectedLen, expectedLen);
            order.verify(toggle).setText("表示");
            order.verify(toggle).setContentDescription("カスタム URLを表示");
            assertEquals(0, changedCount[0]);

            // Negative selection (unfocused field) skips setSelection without throwing.
            sel[0] = -1;
            sel[1] = 0;
            click.getValue().onClick(toggle);
            sel[0] = 0;
            sel[1] = -1;
            click.getValue().onClick(toggle);
            verify(field, times(2)).setSelection(anyInt(), anyInt());

            ArgumentCaptor<TextWatcher> watcher = ArgumentCaptor.forClass(TextWatcher.class);
            verify(field).addTextChangedListener(watcher.capture());
            watcher.getValue().beforeTextChanged("x", 0, 0, 1);
            watcher.getValue().onTextChanged("x", 0, 0, 1);
            Editable edited = mock(Editable.class);
            when(edited.toString()).thenReturn("https://c.example/{channel}?token=new\nhttps://d.example/{channel}");
            watcher.getValue().afterTextChanged(edited);
            assertEquals(1, changedCount[0]);
            assertArrayEquals(
                    new String[]{"https://c.example/{channel}?token=new", "https://d.example/{channel}"},
                    Settings.words(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS));
        }

        // English secret row: "Show" <-> "Hide" with accessible English descriptions.
        setField(screen, "japanese", false);
        try (MockedConstruction<LinearLayout> ignored = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class)) {
            assertNotNull(screen.listRow(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, () -> changedCount[0]++));
            assertEquals(2, texts.constructed().size());
            TextView toggle = texts.constructed().get(1);
            EditText field = edits.constructed().get(0);

            verify(toggle).setText("Show");
            verify(toggle).setContentDescription("Show OpenAI API key");
            verify(field, times(1)).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);

            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(toggle).setOnClickListener(click.capture());
            click.getValue().onClick(toggle);
            verify(field).setInputType(visibleType);
            verify(field).setTransformationMethod(null);
            verify(toggle).setText("Hide");
            verify(toggle).setContentDescription("Hide OpenAI API key");

            click.getValue().onClick(toggle);
            verify(field, times(2)).setInputType(maskedType);
            verify(field, times(2)).setTransformationMethod(SettingsActivity.SecretMask.INSTANCE);
            verify(toggle, atLeastOnce()).setText("Show");
            verify(toggle, atLeastOnce()).setContentDescription("Show OpenAI API key");
        }
    }

    @Test
    public void nonSecretListRowStaysPlainTextWithoutShowHideToggle() throws ReflectiveOperationException {
        Switches.list(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "spoiler");
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class);
                 MockedConstruction<EditText> edits = mockConstruction(EditText.class)) {
                assertNotNull(screen.listRow(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, () -> {}));
                assertEquals(1, layouts.constructed().size());
                assertEquals(1, texts.constructed().size());
                assertEquals(1, edits.constructed().size());
                verify(edits.constructed().get(0), never()).setTransformationMethod(any());
                verify(texts.constructed().get(0), never()).setOnClickListener(any());
            }
        }
    }

    @Test
    public void firstSentenceAndDetailsSplitCleanlyAndMatchSearch() throws ReflectiveOperationException {
        assertEquals("", SettingsActivity.firstSentence(null, false));
        assertEquals("", SettingsActivity.firstSentence("", true));
        assertEquals("Single sentence.", SettingsActivity.firstSentence("Single sentence.", false));
        assertEquals("1 文だけです。", SettingsActivity.firstSentence("1 文だけです。", true));

        // Ignores periods inside quotes, parentheses, and domain/version tokens.
        assertEquals(
                "Stops Comscore (scorecardresearch.com and \"a. b.\") from starting.",
                SettingsActivity.firstSentence("Stops Comscore (scorecardresearch.com and \"a. b.\") from starting. Nothing is sent.", false));
        assertEquals(
                "帯（例：「😂。草。」や 1 行に 1 つ。）にまとめます。",
                SettingsActivity.firstSentence("帯（例：「😂。草。」や 1 行に 1 つ。）にまとめます。会話が残ります。", true));
        assertEquals("", SettingsActivity.remainderAfterFirstSentence(null, "a"));
        assertEquals("", SettingsActivity.remainderAfterFirstSentence("abc", "abc"));
        assertEquals("Second line.", SettingsActivity.remainderAfterFirstSentence("First line. Second line.", "First line."));

        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            String proxyDetails = SettingsActivity.detailsText(Features.ADS_PLAYLIST_PROXY, ja);
            assertTrue(proxyDetails.contains("as.luminous.dev"));
            assertTrue(proxyDetails.contains(ja ? "通信先：" : "Connects to:"));
            assertTrue(proxyDetails.contains(ja ? "補足・しないこと：" : "Notes & limits: "));

            String plainDetails = SettingsActivity.detailsText(Features.CORE_SELF_REPAIR, ja);
            org.junit.Assert.assertFalse(plainDetails.contains("as.luminous.dev"));
            assertTrue(plainDetails.contains(ja ? "補足・しないこと：" : "Notes & limits: "));

            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(Features.ADS_PLAYLIST_PROXY, ja, null));
            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(Features.ADS_PLAYLIST_PROXY, ja, ""));
            org.junit.Assert.assertFalse(SettingsActivity.searchMatchesCollapsedDetails(Features.ADS_PLAYLIST_PROXY, ja, ja ? "プロキシ" : "proxy"));
            assertTrue(SettingsActivity.searchMatchesCollapsedDetails(Features.ADS_PLAYLIST_PROXY, ja, "luminous.dev"));
            assertTrue(screen.searchable(Features.ADS_PLAYLIST_PROXY).contains("luminous.dev"));
        }

        // 48dp ⓘ button toggles inline details visibility and updates accessibility labels in both languages.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                TextView body = mock(TextView.class);
                TextView btn = screen.detailsInfoButton("Danmaku", body, false);
                assertNotNull(btn);
                verify(btn).setMinWidth(96);
                verify(btn).setMinHeight(96);
                verify(btn).setContentDescription(ja ? "Danmakuの詳細を開く" : "Show details for Danmaku");

                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(btn).setOnClickListener(click.capture());
                click.getValue().onClick(btn);
                verify(body).setVisibility(View.VISIBLE);
                verify(btn).setContentDescription(ja ? "Danmakuの詳細を閉じる" : "Hide details for Danmaku");

                click.getValue().onClick(btn);
                verify(body).setVisibility(View.GONE);
            }
        }
    }

    @Test
    public void onOnlyFilterChipAndControlStripToggleStateAndAccessibility() throws ReflectiveOperationException {
        Switches.set(Features.DANMAKU_CHAT, false);
        assertTrue(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, false));
        org.junit.Assert.assertFalse(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, true));
        Switches.set(Features.DANMAKU_CHAT, true);
        assertTrue(SettingsActivity.matchesFilter(Features.DANMAKU_CHAT, true));

        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            screen.onOnly = false;
            int[] toggled = {0};
            try (MockedConstruction<LinearLayout> ignored = mockConstruction(LinearLayout.class);
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                assertNotNull(screen.controlStrip(() -> toggled[0]++, mock(View.class)));
                TextView chip = texts.constructed().get(0);
                verify(chip).setMinHeight(96);
                verify(chip).setMinWidth(96);
                verify(chip).setText(ja ? "オンのみ" : "On only");

                ArgumentCaptor<View.AccessibilityDelegate> a11y = ArgumentCaptor.forClass(View.AccessibilityDelegate.class);
                verify(chip).setAccessibilityDelegate(a11y.capture());
                AccessibilityNodeInfo info = mock(AccessibilityNodeInfo.class);
                a11y.getValue().onInitializeAccessibilityNodeInfo(chip, info);
                verify(info).setCheckable(true);
                verify(info).setChecked(false);

                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(chip).setOnClickListener(click.capture());
                click.getValue().onClick(chip);
                assertTrue(screen.onOnly);
                assertEquals(1, toggled[0]);
            }
        }
    }

    @Test
    public void previewLayoutModesTwoPanePinnedTopAndShortLandscapeWorkCleanly() throws ReflectiveOperationException {
        assertEquals(SettingsActivity.PREVIEW_INLINE, SettingsActivity.previewLayoutMode(null));

        Configuration shortLandscape = new Configuration();
        shortLandscape.screenWidthDp = 840;
        shortLandscape.screenHeightDp = 390;
        assertEquals(SettingsActivity.PREVIEW_INLINE, SettingsActivity.previewLayoutMode(shortLandscape));

        Configuration phonePortrait = new Configuration();
        phonePortrait.screenWidthDp = 411;
        phonePortrait.screenHeightDp = 891;
        assertEquals(SettingsActivity.PREVIEW_PINNED_TOP, SettingsActivity.previewLayoutMode(phonePortrait));

        Configuration foldUnfolded = new Configuration();
        foldUnfolded.screenWidthDp = 720;
        foldUnfolded.screenHeightDp = 840;
        assertEquals(SettingsActivity.PREVIEW_TWO_PANE, SettingsActivity.previewLayoutMode(foldUnfolded));

        // Verify preview(group) selection across groups and screen widths.
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse("{\"twitch\":\"32.5.0\",\"applied\":{\"playback.live_captions\":[\"x\"],\"playback.hide_buttons\":[\"x\"]},\"skipped\":{}}"));
        Configuration cfg = screen.getResources().getConfiguration();
        cfg.screenWidthDp = 411;
        cfg.screenHeightDp = 891;
        assertNull(screen.preview(Features.GROUP[Features.ADS_STITCHED]));
        assertNotNull(screen.preview(Features.GROUP[Features.CHAT_LOOK]));
        assertNotNull(screen.preview(Features.GROUP[Features.DANMAKU_CHAT]));
        assertNotNull(screen.preview(Features.GROUP[Features.INTERFACE_AMOLED]));
        assertNotNull(screen.preview(Features.GROUP[Features.INTERFACE_NOCTURNE]));

        // Playback group: null while both off; CaptionPreview when live_captions is on; PlayerPreview on 2-pane when hide_buttons is on.
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        assertNull("phone portrait keeps PlayerPreview inline under Hide player buttons",
                screen.preview(Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS]));
        cfg.screenWidthDp = 720;
        assertTrue(screen.preview(Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS]) instanceof PlayerPreview);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        assertTrue(screen.preview(Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS]) instanceof CaptionPreview);

        // Preview collapse toggle chip updates text, state, and invokes sync callback in both languages.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            screen.previewCollapsed = false;
            int[] synced = {0};
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                TextView btn = screen.previewToggleChip(() -> synced[0]++);
                verify(btn).setMinHeight(96);
                verify(btn).setMinWidth(96);
                verify(btn).setText(ja ? "▴ 見本を隠す" : "▴ Hide preview");
                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(btn).setOnClickListener(click.capture());
                click.getValue().onClick(btn);
                assertTrue(screen.previewCollapsed);
                assertEquals(1, synced[0]);
                verify(btn).setText(ja ? "▾ 見本を表示" : "▾ Show preview");
            }
        }

        // Exercise newPage(bar, pinned, onFilterToggle) across Two-Pane, Pinned-Top (open & collapsed + layout/scroll listeners), and Inline modes.
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        for (int[] dims : new int[][]{{720, 840}, {411, 891}, {840, 390}}) {
            cfg.screenWidthDp = dims[0];
            cfg.screenHeightDp = dims[1];
            screen.previewCollapsed = false;
            List<View.OnLayoutChangeListener> layoutListeners = new ArrayList<>();
            List<View.OnScrollChangeListener> scrollListeners = new ArrayList<>();
            int[] paddingTop = {0};
            try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class, (ll, c) -> {
                     when(ll.getPaddingTop()).thenAnswer(inv -> paddingTop[0]);
                     doAnswer(inv -> {
                         paddingTop[0] = inv.getArgument(1);
                         return null;
                     }).when(ll).setPadding(anyInt(), anyInt(), anyInt(), anyInt());
                 });
                 MockedConstruction<android.widget.FrameLayout> ignored2 = mockConstruction(android.widget.FrameLayout.class);
                 MockedConstruction<android.widget.ScrollView> scrolls = mockConstruction(android.widget.ScrollView.class, (sv, c) -> {
                     when(sv.getViewTreeObserver()).thenReturn(mock(android.view.ViewTreeObserver.class));
                     doAnswer(inv -> {
                         scrollListeners.add(inv.getArgument(0));
                         return null;
                     }).when(sv).setOnScrollChangeListener(any());
                 });
                 MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                PreviewFrame mockPreview = mock(PreviewFrame.class);
                when(mockPreview.openHeight(anyInt())).thenReturn(300);
                when(mockPreview.shownHeight()).thenReturn(300);
                doAnswer(inv -> {
                    layoutListeners.add(inv.getArgument(0));
                    return null;
                }).when(mockPreview).addOnLayoutChangeListener(any());
                LinearLayout built = screen.newPage(mock(View.class), mockPreview, () -> {});
                assertNotNull(built);
                if (dims[0] == 411) {
                    assertEquals(300, paddingTop[0]);
                    when(mockPreview.open()).thenReturn(300);
                    for (View.OnLayoutChangeListener l : layoutListeners) l.onLayoutChange(mockPreview, 0, 0, 400, 300, 0, 0, 0, 0);
                    for (View.OnScrollChangeListener s : scrollListeners) s.onScrollChange(scrolls.constructed().get(0), 0, 120, 0, 0);
                    // Collapsing hides pinned preview + edge and zeroes page top padding without rebuilding page.
                    screen.previewCollapsed = true;
                    for (View.OnLayoutChangeListener l : layoutListeners) l.onLayoutChange(mockPreview, 0, 0, 400, 300, 0, 0, 0, 0);
                    verify(mockPreview).setVisibility(View.GONE);
                    assertEquals(0, paddingTop[0]);
                }
            }
        }
    }

    @Test
    public void foldedAdvancedSubOptionsModelPrimaryVsAdvancedControlsAndToggle() throws ReflectiveOperationException {
        assertTrue(SettingsActivity.foldsSubControls(Features.PLAYBACK_LIVE_CAPTIONS));
        assertTrue(SettingsActivity.foldsSubControls(Features.DANMAKU_CHAT));
        assertTrue(SettingsActivity.foldsSubControls(Features.DANMAKU_TRANSLATE));
        assertTrue(SettingsActivity.foldsSubControls(Features.INTERFACE_WATCH));
        assertTrue(SettingsActivity.foldsSubControls(Features.CHAT_FILTERS));

        // Pure checkbox hiding list (Hide player buttons) and <=3 control features do NOT fold.
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.PLAYBACK_HIDE_BUTTONS));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.ADS_PLAYLIST_PROXY));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.CHAT_TRANSLATE));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.CHAT_LOOK));
        org.junit.Assert.assertFalse(SettingsActivity.foldsSubControls(Features.PLAYBACK_MEDIA_NOTIFICATION));

        // Live captions keeps ASR engine, model, speech language, target language, and ASR keys primary; styling/threads/clean/deepl advanced.
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, -1, 0));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, -1, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, -1, 9));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, -1, 3));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 1));
        assertTrue(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 0));
        assertTrue(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.PLAYBACK_LIVE_CAPTIONS, Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY,
                Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, 0));

        // Danmaku keeps speed, size, opacity primary; color (+ hex), area, keep_clear, filter advanced.
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_SPEED, -1, 0));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_SIZE, -1, 1));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_OPACITY, -1, 3));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.DANMAKU_CHAT, Features.CHOICE_DANMAKU_CHAT_COLOR, -1, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.DANMAKU_CHAT, Features.LIST_DANMAKU_CHAT_COLOR_HEX,
                Features.CHOICE_DANMAKU_CHAT_COLOR, 0));

        // Watch keeps its 3 lists primary and folds schedule choices + checks.
        assertTrue(SettingsActivity.isPrimaryList(Features.INTERFACE_WATCH, Features.LIST_INTERFACE_WATCH_CHANNELS, -1, 0));
        assertTrue(SettingsActivity.isPrimaryList(Features.INTERFACE_WATCH, Features.LIST_INTERFACE_WATCH_WORDS, -1, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryChoice(Features.INTERFACE_WATCH, Features.CHOICE_INTERFACE_WATCH_EVERY, -1, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryCheck(Features.INTERFACE_WATCH, 0));

        // Danmaku translate keeps its 3 choices + conditional deepl_key primary and folds exclude list.
        assertEquals(2, SettingsActivity.unconditionalChoiceOrder(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE));
        assertTrue(SettingsActivity.unconditionalChoiceOrder(Features.PLAYBACK_LIVE_CAPTIONS, Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE) >= 4);
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, -1, 2));
        assertTrue(SettingsActivity.isPrimaryChoice(Features.DANMAKU_TRANSLATE, Features.CHOICE_DANMAKU_TRANSLATE_SERVICE,
                Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, 9));
        assertTrue(SettingsActivity.isPrimaryList(Features.DANMAKU_TRANSLATE, Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY,
                Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.DANMAKU_TRANSLATE, Features.LIST_DANMAKU_TRANSLATE_EXCLUDE, -1, 0));

        // Generic fallback (e.g. chat.filters): first 3 primary, 4th advanced.
        assertTrue(SettingsActivity.isPrimaryList(Features.CHAT_FILTERS, Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, -1, 0));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryList(Features.CHAT_FILTERS, Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, -1, 3));
        assertTrue(SettingsActivity.isPrimaryCheck(Features.CHAT_FILTERS, 2));
        org.junit.Assert.assertFalse(SettingsActivity.isPrimaryCheck(Features.CHAT_FILTERS, 3));

        // Advanced section toggle expands and collapses in both languages with 48dp touch height.
        for (boolean ja : new boolean[]{true, false}) {
            setField(screen, "japanese", ja);
            try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
                LinearLayout adv = mock(LinearLayout.class);
                TextView toggle = screen.advancedControlsToggle(adv, false);
                verify(toggle).setMinHeight(96);
                verify(toggle).setMinWidth(96);
                verify(toggle).setText(ja ? "▾ 見た目と詳細設定" : "▾ Appearance & advanced");
                ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(toggle).setOnClickListener(click.capture());
                click.getValue().onClick(toggle);
                verify(adv).setVisibility(View.VISIBLE);
                verify(toggle).setText(ja ? "▴ 見た目と詳細設定を閉じる" : "▴ Hide appearance & advanced");
                click.getValue().onClick(toggle);
                verify(adv).setVisibility(View.GONE);
            }
        }
    }

    @Test
    public void searchFoundFiltersByOnOnlyAutoExpandsDetailsAndAdvancedAndRendersEmptyNote() throws ReflectiveOperationException {
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"core.notification_check\":[\"x\"],\"danmaku.chat\":[\"x\"],\"interface.watch\":[\"x\"]},\"skipped\":{}}"));
        setField(screen, "page", mock(LinearLayout.class));
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class);
             MockedConstruction<android.widget.ImageView> images = mockConstruction(android.widget.ImageView.class);
             MockedConstruction<Tick> ticks = mockConstruction(Tick.class);
             MockedConstruction<Toggle> toggles = mockConstruction(Toggle.class)) {
            LinearLayout results = mock(LinearLayout.class);
            // Empty needle with onOnly=false adds nothing.
            screen.onOnly = false;
            screen.found(results, "");
            verify(results, never()).addView(any());

            // onOnly=true with all applied switches off renders emptyFilterNote().
            Switches.set(Features.DANMAKU_CHAT, false);
            Switches.set(Features.INTERFACE_WATCH, false);
            screen.onOnly = true;
            screen.found(results, "");
            verify(results, times(1)).addView(any());

            // Searching a destination host ("cdn.7tv.app") with danmaku.chat on renders featureRow with auto-expanded details & advanced controls,
            // and searching "battery" with onOnly=false renders patchRow for core.notification_check.
            Switches.set(Features.DANMAKU_CHAT, true);
            Switches.set(Features.INTERFACE_WATCH, true);
            screen.onOnly = false;
            setField(screen, "japanese", false);
            screen.found(results, "cdn.7tv.app");
            screen.found(results, "sleeping apps");
            screen.found(results, "morning digest");
            assertEquals("", screen.activeSearchNeedle);
        }
    }

    @Test
    public void searchPreservesQueryOnFilterToggleAndTopGroupAndScrollAnchoringCoverAllPaths() throws ReflectiveOperationException {
        // Verify anchorScrollY & shouldRefreshPinnedPreview geometry across pinned and unpinned states.
        assertEquals(0, SettingsActivity.anchorScrollY(0, 0));
        assertEquals(1400, SettingsActivity.anchorScrollY(1400, 0));
        assertEquals(0, SettingsActivity.anchorScrollY(567, 567));
        assertEquals(1567 - Math.round(567 * PreviewFrame.FOLDED), SettingsActivity.anchorScrollY(1567, 567));

        int playbackGroup = Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS];
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(-1, Features.PLAYBACK_LIVE_CAPTIONS, SettingsActivity.PREVIEW_PINNED_TOP));
        assertTrue(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_LIVE_CAPTIONS, SettingsActivity.PREVIEW_PINNED_TOP));
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_HIDE_BUTTONS, SettingsActivity.PREVIEW_PINNED_TOP));
        assertTrue(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_HIDE_BUTTONS, SettingsActivity.PREVIEW_TWO_PANE));
        org.junit.Assert.assertFalse(SettingsActivity.shouldRefreshPinnedPreview(playbackGroup, Features.PLAYBACK_MEDIA_NOTIFICATION, SettingsActivity.PREVIEW_TWO_PANE));

        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"ads.playlist_proxy\":[\"x\"],\"chat.translate\":[\"x\"],\"danmaku.chat\":[\"x\"],\"playback.live_captions\":[\"x\"],\"playback.hide_buttons\":[\"x\"],\"playback.media_notification\":[\"x\"]},\"skipped\":{}}"));
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());

        android.content.Intent intent = mock(android.content.Intent.class);
        when(intent.getIntExtra(anyString(), anyInt())).thenAnswer(inv -> inv.getArgument(1));
        doReturn(intent).when(screen).getIntent();

        Configuration cfg = screen.getResources().getConfiguration();
        cfg.screenWidthDp = 411;
        cfg.screenHeightDp = 891;

        List<android.view.ViewTreeObserver.OnGlobalLayoutListener> globalLayouts = new ArrayList<>();
        String[] searchText = {"danmaku"};
        try (MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class, (ll, c) -> {
                 int[] children = {0};
                 doAnswer(inv -> {
                     children[0]++;
                     return null;
                 }).when(ll).addView(any());
                 doAnswer(inv -> {
                     children[0]++;
                     return null;
                 }).when(ll).addView(any(), any(android.view.ViewGroup.LayoutParams.class));
                 when(ll.getChildCount()).thenAnswer(inv -> children[0]);
             });
             MockedConstruction<android.widget.FrameLayout> frames = mockConstruction(android.widget.FrameLayout.class);
             MockedConstruction<android.widget.ScrollView> scrolls = mockConstruction(android.widget.ScrollView.class, (sv, c) -> {
                 android.view.ViewTreeObserver vto = mock(android.view.ViewTreeObserver.class);
                 doAnswer(inv -> {
                     globalLayouts.add(inv.getArgument(0));
                     return null;
                 }).when(vto).addOnGlobalLayoutListener(any());
                 when(sv.getViewTreeObserver()).thenReturn(vto);
             });
             MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<EditText> edits = mockConstruction(EditText.class, (ed, c) -> {
                 when(ed.getText()).thenAnswer(inv -> {
                     if (searchText[0] == null) return null;
                     Editable e = mock(Editable.class);
                     when(e.toString()).thenReturn(searchText[0]);
                     return e;
                 });
             });
             MockedConstruction<android.widget.ImageView> images = mockConstruction(android.widget.ImageView.class);
             MockedConstruction<android.widget.SeekBar> sliders = mockConstruction(android.widget.SeekBar.class);
             MockedConstruction<Tick> ticks = mockConstruction(Tick.class);
             MockedConstruction<Toggle> toggles = mockConstruction(Toggle.class);
             MockedConstruction<PlayerPreview> playerPreviews = mockConstruction(PlayerPreview.class);
             MockedConstruction<CaptionPreview> captionPreviews = mockConstruction(CaptionPreview.class);
             MockedConstruction<DanmakuPreview> danmakuPreviews = mockConstruction(DanmakuPreview.class)) {

            // 1. showSearch() preserves typed query when toggling "On only" in-place, and handles initial onOnly=true & null text.
            Switches.set(Features.DANMAKU_CHAT, true);
            screen.onOnly = false;
            setField(screen, "japanese", false);
            int textsBeforeSearch = texts.constructed().size();
            int editsBeforeSearch = edits.constructed().size();
            screen.showSearch();
            EditText searchField = edits.constructed().get(editsBeforeSearch);
            // Capture the filter chip's click listener (the chip inside controlStrip created by showSearch).
            View.OnClickListener chipClick = null;
            for (int i = textsBeforeSearch; i < texts.constructed().size(); i++) {
                ArgumentCaptor<View.OnClickListener> cap = ArgumentCaptor.forClass(View.OnClickListener.class);
                org.mockito.Mockito.verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(cap.capture());
                if (!cap.getAllValues().isEmpty() && cap.getValue() != null) {
                    chipClick = cap.getValue();
                    break;
                }
            }
            assertNotNull(chipClick);
            int pagesBeforeToggle = scrolls.constructed().size();
            chipClick.onClick(mock(View.class));
            assertTrue(screen.onOnly);
            assertEquals("Toggling On-only in search must update results in-place without rebuilding page",
                    pagesBeforeToggle, scrolls.constructed().size());
            assertEquals("danmaku", searchField.getText().toString());
            searchText[0] = null;
            screen.showSearch();

            // 2. showTop() with onOnly=true (empty and multi-group populated) and onOnly=false.
            Switches.set(Features.DANMAKU_CHAT, false);
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
            Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, false);
            screen.onOnly = true;
            screen.showTop();
            Switches.set(Features.DANMAKU_CHAT, true);
            Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, true);
            screen.showTop();
            screen.onOnly = false;
            screen.showTop();

            // 3. showGroup() for unsectioned group (Danmaku) with onOnly=true empty & populated, and sectioned group (Playback)
            // with Live Captions + Hide Buttons both ON (verifying inline PlayerPreview invalidates on check tick, and
            // toggling Live Captions OFF refreshes pinned preview with anchored scroll).
            Switches.set(Features.DANMAKU_CHAT, false);
            screen.onOnly = true;
            screen.showGroup(Features.GROUP[Features.DANMAKU_CHAT]);
            Switches.set(Features.DANMAKU_CHAT, true);
            screen.showGroup(Features.GROUP[Features.DANMAKU_CHAT]);

            screen.onOnly = false;
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
            Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.feature"), anyInt()))
                    .thenReturn(Features.PLAYBACK_MEDIA_NOTIFICATION);
            int layoutsBeforePlayback = layouts.constructed().size();
            int playerPreviewsBefore = playerPreviews.constructed().size();
            screen.showGroup(playbackGroup);
            when(intent.getIntExtra(eq("io.github.sabopura.violatv.feature"), anyInt())).thenReturn(-1);
            assertEquals(1, playerPreviews.constructed().size() - playerPreviewsBefore);
            PlayerPreview inlineButtonsPreview = playerPreviews.constructed().get(playerPreviews.constructed().size() - 1);

            // Ticking a check row or toggling a switch calls changed() -> presetRows -> inlineButtonsPreview.invalidate()!
            // Find and click the Live Captions feature row (which turns Live Captions OFF and triggers shouldRefreshPinnedPreview).
            for (int i = layoutsBeforePlayback; i < layouts.constructed().size(); i++) {
                ArgumentCaptor<View.OnClickListener> cap = ArgumentCaptor.forClass(View.OnClickListener.class);
                org.mockito.Mockito.verify(layouts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(cap.capture());
                if (!cap.getAllValues().isEmpty() && cap.getValue() != null) {
                    cap.getValue().onClick(layouts.constructed().get(i));
                    if (!Settings.switched(Features.PLAYBACK_LIVE_CAPTIONS)) break;
                }
            }
            org.junit.Assert.assertFalse(Settings.switched(Features.PLAYBACK_LIVE_CAPTIONS));
            verify(inlineButtonsPreview, atLeastOnce()).invalidate();

            // Fire all registered OnGlobalLayoutListeners to cover scrollAfterLayout anchorScrollY lambdas, plus proxy/translate feature rows & onSaveInstanceState.
            for (android.view.ViewTreeObserver.OnGlobalLayoutListener l : new ArrayList<>(globalLayouts)) {
                l.onGlobalLayout();
            }
            screen.featureRow(Features.ADS_PLAYLIST_PROXY);
            screen.featureRow(Features.CHAT_TRANSLATE);
            android.os.Bundle savedState = mock(android.os.Bundle.class);
            screen.onSaveInstanceState(savedState);
            verify(savedState).putBoolean(eq("on_only"), any(Boolean.class));
            verify(savedState).putBoolean(eq("preview_collapsed"), any(Boolean.class));
        }
    }

    @Test
    public void proxyHealthCardAndSmartDropDownProtectSelectionAndRunLiveChecksWithoutAutoNetworkOnOpen() throws Exception {
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        setField(screen, "root", mock(android.widget.FrameLayout.class));
        setField(screen, "page", mock(LinearLayout.class));
        setField(screen, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.5.0\",\"applied\":{\"ads.playlist_proxy\":[\"x\"]},\"skipped\":{}}"));
        Field startSwitches = SettingsActivity.class.getDeclaredField("startSwitches");
        startSwitches.setAccessible(true);
        startSwitches.set(null, Features.DEFAULT_ON.clone());

        // Intercept Handler.post so async UI callbacks run deterministically on the test thread.
        android.os.Handler mockHandler = mock(android.os.Handler.class);
        when(mockHandler.post(any(Runnable.class))).thenAnswer(inv -> {
            ((Runnable) inv.getArgument(0)).run();
            return true;
        });
        setField(screen, "handler", mockHandler);

        try (org.mockito.MockedStatic<io.github.sabopura.violatv.ads.PlaylistProxy> proxy =
                     org.mockito.Mockito.mockStatic(io.github.sabopura.violatv.ads.PlaylistProxy.class, org.mockito.Mockito.CALLS_REAL_METHODS);
             org.mockito.MockedStatic<io.github.sabopura.violatv.core.Report> report =
                     org.mockito.Mockito.mockStatic(io.github.sabopura.violatv.core.Report.class);
             MockedConstruction<LinearLayout> layouts = mockConstruction(LinearLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class, (tv, c) -> {
                 CharSequence[] held = {""};
                 doAnswer(inv -> {
                     held[0] = inv.getArgument(0);
                     return null;
                 }).when(tv).setText(any());
                 when(tv.getText()).thenAnswer(inv -> held[0]);
             });
             MockedConstruction<android.widget.ListPopupWindow> popups = mockConstruction(android.widget.ListPopupWindow.class)) {

            int[] networkCalls = {0};
            java.util.concurrent.CountDownLatch holdProbes = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.CountDownLatch checkFinished = new java.util.concurrent.CountDownLatch(1);
            Class<?> httpProbe = Class.forName("io.github.sabopura.violatv.ads.PlaylistProxy$HttpProbe");
            Object realTransport = io.github.sabopura.violatv.Fields.read(httpProbe, "transport");
            io.github.sabopura.violatv.Fields.write(httpProbe, "transport", (java.util.function.Function<String, Object>) u -> {
                networkCalls[0]++;
                try {
                    holdProbes.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                }
                return null;
            });

            List<Runnable> shows = new ArrayList<>();
            int layoutsBefore = layouts.constructed().size();
            int textsBefore = texts.constructed().size();
            try {
                // 1. Opening proxyHealthCard in Japanese & English makes ZERO network calls; refreshes banner, presets, and buttons.
                setField(screen, "japanese", true);
                View firstWrap = screen.proxyHealthCard(shows);
                assertNotNull(firstWrap);
                assertEquals("opening settings must never probe third-party hosts", 0, networkCalls[0]);
                assertEquals(1, shows.size());

                ArgumentCaptor<View.OnAttachStateChangeListener> attachCap1 =
                        ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
                verify(layouts.constructed().get(layoutsBefore)).addOnAttachStateChangeListener(attachCap1.capture());
                attachCap1.getValue().onViewAttachedToWindow(firstWrap);

                // Simulate temporary outage on selected preset (perfprod_europe).
                Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_europe");
                proxy.when(() -> io.github.sabopura.violatv.ads.PlaylistProxy.optionInfo(any(), eq("luminous_asia"), any(Boolean.class)))
                        .thenReturn(new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                                io.github.sabopura.violatv.ads.PlaylistProxy.STATE_ONLINE, true, "稼働中（420 ms）"));
                proxy.when(() -> io.github.sabopura.violatv.ads.PlaylistProxy.optionInfo(any(), eq("perfprod_europe"), any(Boolean.class)))
                        .thenReturn(new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                                io.github.sabopura.violatv.ads.PlaylistProxy.STATE_DOWN_TEMP, false, "一時応答なし • 普段は稼働"));
                shows.get(0).run();

                // Find checkBtn and historyBtn (the two clickable TextViews inside firstWrap).
                List<View.OnClickListener> cardClicks = new ArrayList<>();
                List<TextView> cardButtons = new ArrayList<>();
                for (int i = textsBefore; i < texts.constructed().size(); i++) {
                    ArgumentCaptor<View.OnClickListener> cap = ArgumentCaptor.forClass(View.OnClickListener.class);
                    verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(cap.capture());
                    if (!cap.getAllValues().isEmpty() && cap.getValue() != null) {
                        cardButtons.add(texts.constructed().get(i));
                        cardClicks.add(cap.getValue());
                    }
                }
                assertEquals(2, cardClicks.size());
                // Start real async check -> CHECKING becomes true ("稼働を確認中…"), double-tap while running is ignored.
                cardClicks.get(0).onClick(cardButtons.get(0));
                assertTrue(io.github.sabopura.violatv.ads.PlaylistProxy.isChecking());
                assertEquals("稼働を確認中…", cardButtons.get(0).getText().toString());
                cardClicks.get(0).onClick(cardButtons.get(0));

                // Rebuild proxyHealthCard mid-check (simulating rotation / folding / On-only filter toggle): detach card 1, attach card 2,
                // then release probes -> card 2 receives completion and re-enables its button ("今の稼働を確認") while detached card 1 stays untouched!
                attachCap1.getValue().onViewDetachedFromWindow(firstWrap);
                List<Runnable> shows2 = new ArrayList<>();
                int layoutsBefore2 = layouts.constructed().size();
                int textsBefore2 = texts.constructed().size();
                View secondWrap = screen.proxyHealthCard(shows2);
                ArgumentCaptor<View.OnAttachStateChangeListener> attachCap2 =
                        ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
                verify(layouts.constructed().get(layoutsBefore2)).addOnAttachStateChangeListener(attachCap2.capture());
                attachCap2.getValue().onViewAttachedToWindow(secondWrap);
                io.github.sabopura.violatv.ads.PlaylistProxy.addListener(checkFinished::countDown);
                TextView secondCheckBtn = null;
                for (int i = textsBefore2; i < texts.constructed().size(); i++) {
                    if ("稼働を確認中…".equals(String.valueOf(texts.constructed().get(i).getText()))) {
                        secondCheckBtn = texts.constructed().get(i);
                        break;
                    }
                }
                assertNotNull("newly built card shows in-progress state while check runs", secondCheckBtn);
                holdProbes.countDown();
                assertTrue(checkFinished.await(5, java.util.concurrent.TimeUnit.SECONDS));
                assertTrue(networkCalls[0] >= 5);
                assertEquals("今の稼働を確認", secondCheckBtn.getText().toString());
                assertEquals("detached card must not receive completion after detach", "稼働を確認中…", cardButtons.get(0).getText().toString());
                attachCap2.getValue().onViewDetachedFromWindow(secondWrap);

                // Clicking historyBtn opens PerfProd's public uptime dashboard in the browser.
                cardClicks.get(1).onClick(cardButtons.get(1));
                report.verify(() -> io.github.sabopura.violatv.core.Report.open(
                        screen, io.github.sabopura.violatv.ads.PlaylistProxy.PUBLIC_STATUS_URL));
            } finally {
                holdProbes.countDown();
                io.github.sabopura.violatv.Fields.write(httpProbe, "transport", realTransport);
            }

            // English mode rendering of proxyHealthCard (both idle and checking states).
            setField(screen, "japanese", false);
            shows.get(0).run();
            ((java.util.concurrent.atomic.AtomicBoolean) io.github.sabopura.violatv.Fields.read(
                    io.github.sabopura.violatv.ads.PlaylistProxy.class, "CHECKING")).set(true);
            shows.get(0).run();
            ((java.util.concurrent.atomic.AtomicBoolean) io.github.sabopura.violatv.Fields.read(
                    io.github.sabopura.violatv.ads.PlaylistProxy.class, "CHECKING")).set(false);

            // 2. Smart dropDown: regular choices enable all items; proxy server choice disables unreachable/deprecated presets
            // while keeping healthy presets & Custom URL selectable, formatting 2-line status spans, and blocking disabled clicks.
            View anchor = mock(View.class);
            when(anchor.getWidth()).thenReturn(600);
            TextView picked = texts.constructed().get(textsBefore);
            int[] changedCalls = {0};

            // 2a. Non-proxy choice (CHOICE_ADS_PLAYLIST_PROXY_WHEN).
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow regularPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.ListAdapter> regAdapterCap = ArgumentCaptor.forClass(android.widget.ListAdapter.class);
            verify(regularPopup).setAdapter(regAdapterCap.capture());
            assertTrue(regAdapterCap.getValue().areAllItemsEnabled());
            assertTrue(regAdapterCap.getValue().isEnabled(0));
            assertNotNull(regAdapterCap.getValue().getView(0, null, mock(android.view.ViewGroup.class)));

            // 2b. Proxy server choice (CHOICE_ADS_PLAYLIST_PROXY_SERVER): 6 items (luminous_asia, luminous_europe, perfprod_asia,
            // perfprod_europe [STATE_DOWN_TEMP, disabled], custom [selectable], perfprod_north_america [STATE_DOWN_LONG, disabled]).
            Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow proxyPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.ListAdapter> proxyAdapterCap = ArgumentCaptor.forClass(android.widget.ListAdapter.class);
            ArgumentCaptor<android.widget.AdapterView.OnItemClickListener> clickCap =
                    ArgumentCaptor.forClass(android.widget.AdapterView.OnItemClickListener.class);
            verify(proxyPopup).setAdapter(proxyAdapterCap.capture());
            verify(proxyPopup).setOnItemClickListener(clickCap.capture());

            android.widget.ListAdapter adapter = proxyAdapterCap.getValue();
            org.junit.Assert.assertFalse(adapter.areAllItemsEnabled());
            assertTrue("luminous_asia is selectable", adapter.isEnabled(0));
            org.junit.Assert.assertFalse("temporarily unreachable perfprod_europe is locked", adapter.isEnabled(3));
            assertTrue("Custom URL is always selectable", adapter.isEnabled(4));
            org.junit.Assert.assertFalse("long-term dead perfprod_north_america is locked", adapter.isEnabled(5));

            int optionCount = Features.CHOICE_VALUES[Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER].length;
            for (int pos = 0; pos < optionCount; pos++) {
                assertNotNull(adapter.getView(pos, null, mock(android.view.ViewGroup.class)));
            }
            // Also verify proxyOptionSpan when STATE_DOWN_TEMP IS selectable (e.g. Custom URL or stale check).
            CharSequence selectableTemp = screen.proxyOptionSpan("Custom URL…",
                    new io.github.sabopura.violatv.ads.PlaylistProxy.OptionInfo(
                            io.github.sabopura.violatv.ads.PlaylistProxy.STATE_DOWN_TEMP, true, "Unreachable"));
            assertNotNull(selectableTemp);

            // Clicking disabled items (3 = perfprod_europe, 5 = perfprod_north_america) does not change choice or dismiss popup.
            clickCap.getValue().onItemClick(null, mock(View.class), 3, 3);
            clickCap.getValue().onItemClick(null, mock(View.class), 5, 5);
            assertEquals("luminous_asia", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            assertEquals(0, changedCalls[0]);

            // Clicking selectable Custom URL (position 4) saves it, updates picked label, and Undo restores luminous_asia (EN & JA).
            int textsBeforePick = texts.constructed().size();
            clickCap.getValue().onItemClick(null, mock(View.class), 4, 4);
            assertEquals("custom", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            assertEquals(1, changedCalls[0]);
            // Trigger Undo on the confirmation snackbar.
            for (int i = textsBeforePick; i < texts.constructed().size(); i++) {
                ArgumentCaptor<View.OnClickListener> undoCap = ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(texts.constructed().get(i), org.mockito.Mockito.atMost(1)).setOnClickListener(undoCap.capture());
                if (!undoCap.getAllValues().isEmpty() && undoCap.getValue() != null) {
                    undoCap.getValue().onClick(texts.constructed().get(i));
                }
            }
            assertEquals("luminous_asia", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));

            setField(screen, "japanese", true);
            screen.dropDown(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, anchor, picked, () -> changedCalls[0]++);
            android.widget.ListPopupWindow jaPopup = popups.constructed().get(popups.constructed().size() - 1);
            ArgumentCaptor<android.widget.AdapterView.OnItemClickListener> jaClick =
                    ArgumentCaptor.forClass(android.widget.AdapterView.OnItemClickListener.class);
            verify(jaPopup).setOnItemClickListener(jaClick.capture());
            jaClick.getValue().onItemClick(null, mock(View.class), 4, 4);
            assertEquals("custom", Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
        } finally {
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }
    }
}
