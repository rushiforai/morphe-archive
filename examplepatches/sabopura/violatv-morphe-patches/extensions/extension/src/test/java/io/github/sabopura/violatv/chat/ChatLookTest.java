package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** The chat's rows: text sized and spaced as chosen after each of Twitch's binds, every other row tinted. */
public class ChatLookTest {
    /** A text whose size and spacing behave like a TextView's. */
    private static final class Text {
        final TextView view = mock(TextView.class);
        float size;
        float spacing = 1f;
        int sets;

        Text(float size, int color) {
            this.size = size;
            when(view.getTextSize()).thenAnswer(call -> this.size);
            when(view.getLineSpacingMultiplier()).thenAnswer(call -> spacing);
            when(view.getLineSpacingExtra()).thenReturn(0f);
            when(view.getCurrentTextColor()).thenReturn(color);
            doAnswer(call -> {
                this.size = call.getArgument(1);
                sets++;
                return null;
            }).when(view).setTextSize(anyInt(), anyFloat());
            doAnswer(call -> {
                spacing = call.getArgument(1);
                return null;
            }).when(view).setLineSpacing(anyFloat(), anyFloat());
        }
    }

    /** A row: a group holding [texts], with a background that behaves like a View's. */
    private static final class Row {
        final ViewGroup view = mock(ViewGroup.class);
        Drawable background;
        int top = 6;
        int bottom = 6;
        int pads;

        Row(Text... texts) {
            when(view.getPaddingTop()).thenAnswer(call -> top);
            when(view.getPaddingBottom()).thenAnswer(call -> bottom);
            doAnswer(call -> {
                top = call.getArgument(1);
                bottom = call.getArgument(3);
                pads++;
                return null;
            }).when(view).setPadding(anyInt(), anyInt(), anyInt(), anyInt());
            when(view.getChildCount()).thenReturn(texts.length);
            for (int i = 0; i < texts.length; i++) when(view.getChildAt(i)).thenReturn(texts[i].view);
            when(view.getBackground()).thenAnswer(call -> background);
            doAnswer(call -> {
                background = call.getArgument(0);
                return null;
            }).when(view).setBackground(any());
        }
    }

    private final Map<View, Integer> positions = new HashMap<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = true;
        values[Features.CHAT_IMAGE_SIZE] = true;
        switches(values);
        choices(Features.CHOICE_DEFAULT.clone());
        ChatLook.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.image_size\":[]},\"skipped\":{}}");
        ChatLook.CHAT_IMAGES.clear();
        Field fitted = ChatLook.class.getDeclaredField("fitted");
        fitted.setAccessible(true);
        fitted.set(null, new WeakReference<Drawable>(null));
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void choices(String[] values) throws ReflectiveOperationException {
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        chosen.set(null, values);
    }

    private static void choose(int choice, String value) throws ReflectiveOperationException {
        String[] values = Features.CHOICE_DEFAULT.clone();
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        String[] now = (String[]) chosen.get(null);
        System.arraycopy(now, 0, values, 0, values.length);
        values[choice] = value;
        choices(values);
    }

    /** A chat list holding [rows], the first at [first] in Twitch's list. */
    private ViewGroup list(int first, List<Row> rows) {
        ViewGroup list = mock(ViewGroup.class);
        when(list.getChildCount()).thenReturn(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            when(list.getChildAt(i)).thenReturn(rows.get(i).view);
            positions.put(rows.get(i).view, first + i);
        }
        return list;
    }

    /** One frame of [look]. */
    private void frame(ChatLook.Look look) {
        try (MockedStatic<ChatLook> chat = mockStatic(ChatLook.class, CALLS_REAL_METHODS)) {
            chat.when(() -> ChatLook.positionOf(any())).thenAnswer(call -> positions.getOrDefault(call.getArgument(0), -1));
            assertTrue(look.onPreDraw());
        }
    }

    @Test
    public void textIsSizedAsChosenAndAgainAfterTwitchSizesItAgain() throws ReflectiveOperationException {
        Text text = new Text(40f, 0xFFEFEFF1);
        ViewGroup nested = mock(ViewGroup.class);
        when(nested.getChildCount()).thenReturn(1);
        when(nested.getChildAt(0)).thenReturn(text.view);
        Row row = new Row();
        when(row.view.getChildCount()).thenReturn(1);
        when(row.view.getChildAt(0)).thenReturn(nested);
        ViewGroup listView = list(0, Arrays.asList(row));
        ChatLook.Look look = new ChatLook.Look(listView);
        // Never overwrite Twitch's single-slot hierarchy or scroll listeners on RecyclerView.
        verify(listView, never()).setOnHierarchyChangeListener(any());
        verify(listView, never()).setOnScrollChangeListener(any());
        frame(look);
        assertEquals(46f, text.size, 0.01f);
        // Steady 120Hz frames hit the WeakHashMap TextView cache with 0 recursive ViewGroup walks and 0 mutations.
        org.mockito.Mockito.clearInvocations(row.view, nested);
        for (int i = 0; i < 60; i++) frame(look);
        verify(row.view, never()).getChildCount();
        verify(nested, never()).getChildCount();
        assertEquals(1, text.sets);
        text.size = 40f;
        frame(look);
        assertEquals(46f, text.size, 0.01f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "larger");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        frame(look);
        assertEquals(52f, text.size, 0.01f);
        assertEquals(1.4f, text.spacing, 0.001f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "small");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomy");
        frame(look);
        assertEquals(34f, text.size, 0.01f);
        assertEquals(1.2f, text.spacing, 0.001f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "standard");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "standard");
        frame(look);
        assertEquals(40f, text.size, 0.01f);
        assertEquals(1f, text.spacing, 0.001f);
        // Standalone chat.look (without chat.image_size patched under G8) still detects in-place rebinds on the next frame!
        ChatLook.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.look\":[]},\"skipped\":{\"chat.image_size\":\"gone\"}}");
        text.size = 30f;
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "large");
        frame(look);
        assertEquals(34.5f, text.size, 0.01f);
        text.size = 30f;
        frame(look);
        assertEquals(34.5f, text.size, 0.01f);
    }

    @Test
    public void theSpacingAlsoGivesEachRowRoomAboveAndBelowAndAgainAfterTwitchPadsItAgain() throws ReflectiveOperationException {
        Row row = new Row(new Text(40f, 0xFFEFEFF1));
        Row empty = new Row();
        ChatLook.Look look = new ChatLook.Look(list(0, Arrays.asList(row, empty)));
        frame(look);
        assertEquals(6, row.top);
        assertEquals(0, row.pads);
        // Empty rows are cached too (NO_TEXT sentinel) so subsequent frames never re-walk their children.
        org.mockito.Mockito.clearInvocations(empty.view);
        frame(look);
        verify(empty.view, never()).getChildCount();
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        frame(look);
        // The text is 46px (large), so 0.4 of it above and below.
        assertEquals(6 + 18, row.top);
        assertEquals(6 + 18, row.bottom);
        frame(look);
        assertEquals(1, row.pads);
        row.top = 6;
        row.bottom = 4;
        frame(look);
        assertEquals(6 + 18, row.top);
        assertEquals(4 + 18, row.bottom);
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "standard");
        frame(look);
        assertEquals(6, row.top);
        assertEquals(4, row.bottom);
        assertEquals(6, empty.top);
    }

    @Test
    public void everyOtherRowIsTintedAndTwitchsOwnBackgroundsAreLeftAlone() throws ReflectiveOperationException {
        Row first = new Row(new Text(40f, 0xFFEFEFF1)), second = new Row(new Text(40f, 0xFFEFEFF1));
        Row highlighted = new Row(new Text(40f, 0xFFEFEFF1)), empty = new Row();
        Drawable twitch = new ColorDrawable(0);
        highlighted.background = twitch;
        ViewGroup list = list(10, Arrays.asList(first, second, highlighted, empty));
        ChatLook.Look look = new ChatLook.Look(list);
        frame(look);
        assertNull(first.background);
        assertTrue(second.background instanceof ColorDrawable);
        assertSame(twitch, highlighted.background);
        assertTrue(empty.background instanceof ColorDrawable);
        Drawable tint = second.background;
        frame(look);
        assertSame(tint, second.background);
        // The rows scroll by one: the tint moves with the parity without needing an OnScrollChangeListener.
        positions.put(first.view, 11);
        positions.put(second.view, 12);
        frame(look);
        assertTrue(first.background instanceof ColorDrawable);
        assertNull(second.background);
        // External non-plain background change (e.g. Twitch setting its own Drawable) refreshes stripe state and leaves Twitch's Drawable alone.
        Drawable custom = mock(Drawable.class);
        first.background = custom;
        frame(look);
        assertSame(custom, first.background);
        first.background = null;
        frame(look);
        assertTrue(first.background instanceof ColorDrawable);
        choose(Features.CHOICE_CHAT_LOOK_ROWS, "plain");
        frame(look);
        assertNull(first.background);
        assertSame(twitch, highlighted.background);
    }

    @Test
    public void theTintFollowsTheTextsShade() {
        assertEquals(0x14FFFFFF, ChatLook.tint(0xFFEFEFF1));
        assertEquals(0x0E000000, ChatLook.tint(0xFF0E0E10));
        assertEquals(1f, ChatLook.scale("unknown"), 0f);
    }

    @Test
    public void offOrAfterAFailureNothingChanges() throws ReflectiveOperationException {
        Text text = new Text(40f, 0xFFEFEFF1);
        ChatLook.Look look = new ChatLook.Look(list(1, Arrays.asList(new Row(text))));
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = false;
        switches(values);
        frame(look);
        assertEquals(40f, text.size, 0f);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.CHAT_LOOK));
        frame(look);
        assertEquals(40f, text.size, 0f);
        assertTrue(Guard.failed(Features.CHAT_LOOK));
    }

    /** Twitch's size classes of chat images, as the enum names them. */
    private enum Kind { Emote, GigantifiedEmote, Badge, Reward, Gif, AnimatedGif }

    /** A chat image of a line the chat line builder put together: noted through its append. */
    private static Drawable chatImage() {
        Drawable image = mock(Drawable.class);
        ImageSpan span = mock(ImageSpan.class);
        when(span.getDrawable()).thenReturn(image);
        Spanned part = mock(Spanned.class);
        when(part.length()).thenReturn(1);
        when(part.getSpans(0, 1, ImageSpan.class)).thenReturn(new ImageSpan[] {span});
        SpannableStringBuilder line = mock(SpannableStringBuilder.class);
        when(line.append(part)).thenReturn(line);
        assertSame(line, ChatLook.append(line, part));
        verify(line).append(part);
        return image;
    }

    /** ChatLook's size of [image], of [kind], that Twitch would load at [size] pixels. */
    private static int imageSize(int size, Kind kind, Object image) {
        try (MockedStatic<ChatLook> chat = mockStatic(ChatLook.class, CALLS_REAL_METHODS)) {
            chat.when(() -> ChatLook.kindOf(image)).thenReturn(kind);
            return ChatLook.imageSize(size, image);
        }
    }

    private static int imageSize(int size, Kind kind) {
        return imageSize(size, kind, chatImage());
    }

    @Test
    public void emotesAndBadgesOfChatMessagesAreSizedAsChosenAndOtherImagesAreLeftAlone() throws ReflectiveOperationException {
        assertEquals(63, imageSize(63, Kind.Emote));
        assertEquals(47, imageSize(47, Kind.Badge));
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "small");
        assertEquals(101, imageSize(63, Kind.Emote));
        assertEquals(302, imageSize(189, Kind.GigantifiedEmote));
        assertEquals(38, imageSize(47, Kind.Badge));
        assertEquals(47, imageSize(47, Kind.Reward));
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "large");
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "large");
        assertEquals(82, imageSize(63, Kind.Emote));
        assertEquals(61, imageSize(47, Kind.Badge));
        assertEquals(1.3f, ChatLook.emoteScale(), 0f);
        assertEquals(1f, ChatLook.sizeScale("unknown"), 0f);
        assertEquals(0.8f, ChatLook.sizeScale("small"), 0f);
        // An image Twitch loads outside a chat message (a channel points icon, the hype train's emotes) keeps its size.
        assertEquals(63, imageSize(63, Kind.Emote, mock(Drawable.class)));
    }

    @Test
    public void gifsOfChatMessagesAreMadeSmallerAsChosenAndNeverLarger() throws ReflectiveOperationException {
        assertEquals(448, imageSize(448, Kind.Gif));
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_GIF, "small");
        assertEquals(269, imageSize(448, Kind.Gif));
        assertEquals(269, imageSize(448, Kind.AnimatedGif));
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_GIF, "smaller");
        assertEquals(179, imageSize(448, Kind.AnimatedGif));
        // The emote size does not reach GIFs, nor the GIF size emotes.
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        assertEquals(179, imageSize(448, Kind.Gif));
        assertEquals(101, imageSize(63, Kind.Emote));
        assertEquals(1f, ChatLook.gifScale("unknown"), 0f);
        assertEquals(1f, ChatLook.gifScale("standard"), 0f);
    }

    @Test
    public void onlyTheImagesInALinesPartsAreNoted() {
        SpannableStringBuilder line = mock(SpannableStringBuilder.class);
        when(line.append(any(CharSequence.class))).thenReturn(line);
        ChatLook.append(line, "plain words");
        ImageSpan empty = mock(ImageSpan.class);
        Spanned part = mock(Spanned.class);
        when(part.length()).thenReturn(2);
        when(part.getSpans(0, 2, ImageSpan.class)).thenReturn(new ImageSpan[] {empty});
        ChatLook.append(line, part);
        assertTrue(ChatLook.CHAT_IMAGES.isEmpty());
        // Appended again (Twitch builds a line again when it shows it again), an image keeps how it was sized.
        Drawable image = chatImage();
        ChatLook.CHAT_IMAGES.put(image, new float[] {1.6f, 101});
        ImageSpan span = mock(ImageSpan.class);
        when(span.getDrawable()).thenReturn(image);
        when(part.getSpans(0, 2, ImageSpan.class)).thenReturn(new ImageSpan[] {span});
        ChatLook.append(line, part);
        assertEquals(2, ChatLook.CHAT_IMAGES.get(image).length);
        // A part that cannot be read stops the sizes, and the line still gets the part.
        Spanned broken = mock(Spanned.class);
        when(broken.getSpans(anyInt(), anyInt(), any())).thenThrow(new IllegalStateException("changed"));
        assertSame(line, ChatLook.append(line, broken));
        verify(line).append(broken);
        assertTrue(Guard.failed(Features.CHAT_IMAGE_SIZE));
        ChatLook.CHAT_IMAGES.clear();
        ChatLook.append(line, part);
        assertTrue(ChatLook.CHAT_IMAGES.isEmpty());
    }

    @Test
    public void aPictureSmallerThanItsRoomIsDrawnAsLargeAsTheRoom() throws ReflectiveOperationException {
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "larger");
        // A badge Twitch gives 27 pixels at this density (18dp), now 43; its only picture is 18 pixels (27 as Twitch counts).
        Drawable badge = chatImage();
        assertEquals(43, imageSize(27, Kind.Badge, badge));
        Drawable picture = mock(Drawable.class);
        ChatLook.fit(picture, 0, 0, 27, 27);
        ChatLook.fit(badge, 0, 0, 27, 27);
        verify(picture).setBounds(0, 0, 27, 27);
        verify(picture).setBounds(0, 0, 43, 43);
        verify(badge).setBounds(0, 0, 43, 43);
        // A wide picture grows until its width fills the room, and never past the chosen size.
        Drawable wide = mock(Drawable.class);
        ChatLook.fit(wide, 0, 0, 20, 10);
        ChatLook.fit(badge, 0, 0, 20, 10);
        verify(wide).setBounds(0, 0, 32, 16);
        verify(badge).setBounds(0, 0, 32, 16);
        // A picture that fills the room already stays as Twitch fitted it.
        Drawable large = mock(Drawable.class);
        ChatLook.fit(large, 0, 0, 43, 43);
        ChatLook.fit(badge, 0, 0, 43, 43);
        verify(large, times(1)).setBounds(0, 0, 43, 43);
    }

    @Test
    public void aPictureThatRefusesLargerBoundsIsDrawnAtTwitchsSize() throws ReflectiveOperationException {
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "larger");
        Drawable badge = chatImage();
        assertEquals(43, imageSize(27, Kind.Badge, badge));
        doThrow(new IllegalStateException("refused")).when(badge).setBounds(0, 0, 43, 43);
        ChatLook.fit(badge, 0, 0, 27, 27);
        verify(badge).setBounds(0, 0, 27, 27);
        assertTrue(Guard.failed(Features.CHAT_IMAGE_SIZE));
    }

    @Test
    public void picturesOfOtherImagesAndOfImagesAtTwitchsSizeAreFittedAsTwitchFitsThem() throws ReflectiveOperationException {
        Drawable picture = mock(Drawable.class);
        Drawable other = mock(Drawable.class);
        ChatLook.fit(picture, 0, 0, 20, 20);
        ChatLook.fit(other, 0, 0, 20, 20);
        verify(picture, times(1)).setBounds(anyInt(), anyInt(), anyInt(), anyInt());
        verify(other, times(1)).setBounds(0, 0, 20, 20);
        // At the standard size an image keeps Twitch's room, and a small picture stays small as in Twitch.
        Drawable emote = chatImage();
        assertEquals(63, imageSize(63, Kind.Emote, emote));
        Drawable small = mock(Drawable.class);
        ChatLook.fit(small, 0, 0, 30, 30);
        ChatLook.fit(emote, 0, 0, 30, 30);
        verify(small, times(1)).setBounds(anyInt(), anyInt(), anyInt(), anyInt());
        verify(emote, times(1)).setBounds(0, 0, 30, 30);
        // Smaller than Twitch's, the room is filled by Twitch's own fitting.
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "small");
        assertEquals(50, imageSize(63, Kind.Emote, emote));
        ChatLook.fit(small, 0, 0, 50, 50);
        ChatLook.fit(emote, 0, 0, 50, 50);
        verify(emote, times(1)).setBounds(0, 0, 50, 50);
        // Switched off after it was sized, an image is at Twitch's size again, and so is its picture.
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        assertEquals(101, imageSize(63, Kind.Emote, emote));
        Switches.set(Features.CHAT_IMAGE_SIZE, false);
        assertEquals(63, imageSize(63, Kind.Emote, emote));
        ChatLook.fit(small, 0, 0, 30, 30);
        ChatLook.fit(emote, 0, 0, 30, 30);
        verify(emote, times(2)).setBounds(0, 0, 30, 30);
    }

    @Test
    public void aFittingThatFailsLeavesTwitchsBoundsAndStopsTheSizes() {
        Drawable picture = mock(Drawable.class);
        Drawable image = mock(Drawable.class);
        ChatLook.CHAT_IMAGES.put(image, new float[] {1.6f});
        ChatLook.fit(picture, 0, 0, 20, 20);
        ChatLook.fit(image, 0, 0, 20, 20);
        verify(picture, times(1)).setBounds(anyInt(), anyInt(), anyInt(), anyInt());
        verify(image).setBounds(0, 0, 20, 20);
        assertTrue(Guard.failed(Features.CHAT_IMAGE_SIZE));
        assertTrue(ChatLook.on());
    }

    @Test
    public void imagesFollowTheirOwnSwitchNotTheTexts() throws ReflectiveOperationException {
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_IMAGE_SIZE] = true;
        switches(values);
        assertEquals(101, imageSize(63, Kind.Emote));
        assertEquals(1.6f, ChatLook.emoteScale(), 0f);
        values[Features.CHAT_IMAGE_SIZE] = false;
        values[Features.CHAT_LOOK] = true;
        switches(values);
        assertEquals(63, imageSize(63, Kind.Emote));
        assertEquals(1f, ChatLook.emoteScale(), 0f);
    }

    @Test
    public void notPatchedInTheSizesStayTwitchsWhateverTheSwitchSays() throws ReflectiveOperationException {
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        ChatLook.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.look\":[]},\"skipped\":{\"chat.image_size\":\"changed\"}}");
        assertEquals(1f, ChatLook.emoteScale(), 0f);
        assertEquals(63, imageSize(63, Kind.Emote));
        // Read from the ledger itself, which names no feature off the device.
        ChatLook.patched = null;
        assertFalse(ChatLook.imagesApplied());
    }

    @Test
    public void offOrAfterAFailureImagesKeepTwitchsSizeAndTheTextKeepsWorking() throws ReflectiveOperationException {
        choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_IMAGE_SIZE] = false;
        switches(values);
        assertEquals(63, imageSize(63, Kind.Emote));
        assertEquals(1f, ChatLook.emoteScale(), 0f);
        values[Features.CHAT_IMAGE_SIZE] = true;
        values[Features.CHAT_LOOK] = true;
        switches(values);
        Drawable image = chatImage();
        try (MockedStatic<ChatLook> chat = mockStatic(ChatLook.class, CALLS_REAL_METHODS)) {
            chat.when(() -> ChatLook.kindOf(image)).thenThrow(new IllegalStateException("changed"));
            assertEquals(63, ChatLook.imageSize(63, image));
        }
        assertTrue(Guard.failed(Features.CHAT_IMAGE_SIZE));
        assertEquals(63, imageSize(63, Kind.Emote, image));
        assertEquals(1f, ChatLook.emoteScale(), 0f);
        // The text's feature is not stopped by the images' failure.
        assertTrue(ChatLook.on());
        // The bridge reads nothing until the patch fills it.
        assertNull(ChatLook.kindOf(image));
    }

    @Test
    public void theListIsFollowedWhileOnOnly() throws ReflectiveOperationException {
        ViewGroup list = mock(ViewGroup.class);
        ViewTreeObserver observer = mock(ViewTreeObserver.class), floating = mock(ViewTreeObserver.class);
        when(observer.isAlive()).thenReturn(true);
        when(floating.isAlive()).thenReturn(true);
        when(list.getViewTreeObserver()).thenReturn(observer);
        when(list.isAttachedToWindow()).thenReturn(true);
        assertSame(list, ChatLook.list(list));
        verify(observer).addOnPreDrawListener(any(ChatLook.Look.class));
        // Closed with its stream: the list is taken off the main screen's observer it was put on, not the one a list
        // off its window hands out, which kept it there for every stream opened (QA 1.1.0, Q13b).
        org.mockito.ArgumentCaptor<View.OnAttachStateChangeListener> watch = org.mockito.ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
        verify(list).addOnAttachStateChangeListener(watch.capture());
        when(list.getViewTreeObserver()).thenReturn(floating);
        watch.getValue().onViewDetachedFromWindow(list);
        verify(observer).removeOnPreDrawListener(any(ChatLook.Look.class));
        verify(floating, never()).removeOnPreDrawListener(any());
        // Back on screen (a stream opened again): followed on its window again.
        watch.getValue().onViewAttachedToWindow(list);
        verify(floating).addOnPreDrawListener(any(ChatLook.Look.class));
        View notAList = mock(View.class);
        assertSame(notAList, ChatLook.list(notAList));
        verify(notAList, never()).getViewTreeObserver();
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = false;
        switches(values);
        ViewGroup off = mock(ViewGroup.class);
        assertSame(off, ChatLook.list(off));
        verify(off, never()).getViewTreeObserver();
        switches(Features.DEFAULT_ON.clone());
        when(list.getViewTreeObserver()).thenThrow(new IllegalStateException("dead"));
        values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = true;
        switches(values);
        assertSame(list, ChatLook.list(list));
        assertTrue(Guard.failed(Features.CHAT_LOOK));
        // A list that takes no listener at all: the hook catches it, and Twitch gets its list.
        io.github.sabopura.violatv.core.Switches.unfail(Features.CHAT_LOOK);
        ViewGroup refusing = mock(ViewGroup.class);
        org.mockito.Mockito.doThrow(new IllegalStateException("a newer Android")).when(refusing).addOnAttachStateChangeListener(any());
        assertSame(refusing, ChatLook.list(refusing));
        assertTrue(Guard.failed(Features.CHAT_LOOK));
    }
}
