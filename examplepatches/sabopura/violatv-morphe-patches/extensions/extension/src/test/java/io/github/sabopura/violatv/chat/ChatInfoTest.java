package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.AlertDialog;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.SpannedString;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.view.View;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E10: images without a tap of their own get one that tells what they are; badges are known from the registry. */
public class ChatInfoTest {
    @Before
    public void on() {
        Switches.reset();
        Switches.set(Features.CHAT_IMAGE_INFO, true);
        ChatInfo.BADGES.clear();
    }

    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void imagesWithoutATapGetOne() {
        SpannedString joined = mock(SpannedString.class);
        ImageSpan badge = mock(ImageSpan.class), emote = mock(ImageSpan.class);
        when(joined.length()).thenReturn(20);
        when(joined.getSpans(0, 20, ImageSpan.class)).thenReturn(new ImageSpan[] {badge, emote});
        when(joined.getSpanStart(badge)).thenReturn(0);
        when(joined.getSpanEnd(badge)).thenReturn(1);
        when(joined.getSpanStart(emote)).thenReturn(10);
        when(joined.getSpanEnd(emote)).thenReturn(15);
        when(joined.getSpans(0, 1, ClickableSpan.class)).thenReturn(new ClickableSpan[0]);
        when(joined.getSpans(10, 15, ClickableSpan.class)).thenReturn(new ClickableSpan[] {mock(ClickableSpan.class)});
        when(joined.subSequence(0, 1)).thenReturn(" ");
        try (MockedConstruction<SpannableString> copies = mockConstruction(SpannableString.class);
             MockedConstruction<SpannedString> made = mockConstruction(SpannedString.class)) {
            SpannedString shown = ChatInfo.line(joined);
            assertSame(made.constructed().get(0), shown);
            verify(copies.constructed().get(0)).setSpan(any(ChatInfo.Info.class), eq(0), eq(1), anyInt());
        }
        SpannedString plain = mock(SpannedString.class);
        when(plain.getSpans(anyInt(), anyInt(), eq(ImageSpan.class))).thenReturn(new ImageSpan[0]);
        assertSame(plain, ChatInfo.line(plain));
        assertNull(ChatInfo.line(null));
        Switches.set(Features.CHAT_IMAGE_INFO, false);
        assertSame(joined, ChatInfo.line(joined));
        assertNull(ChatInfo.tap("Kappa", null));
    }

    @Test
    public void aTapTellsWhatTheImageIs() {
        Map<Object, String> versions = new HashMap<>();
        versions.put("key", "https://static-cdn.jtvnw.net/badges/v1/abc/2");
        try (MockedStatic<ChatInfo> info = mockStatic(ChatInfo.class, CALLS_REAL_METHODS)) {
            info.when(() -> ChatInfo.setOf("key")).thenReturn("subscriber");
            info.when(() -> ChatInfo.versionOf("key")).thenReturn("12");
            info.when(() -> ChatInfo.setOf("other")).thenThrow(new ClassCastException("another map"));
            assertEquals("https://static-cdn.jtvnw.net/badges/v1/abc/2", ChatInfo.badge(versions, "key"));
            assertNull(ChatInfo.badge(versions, "other"));
            info.when(() -> ChatInfo.urlOf(any())).thenAnswer(call -> {
                if (call.getArgument(0) == null) throw new ClassCastException("not Twitch's");
                return "https://static-cdn.jtvnw.net/badges/v1/abc/2";
            });
            info.when(() -> ChatInfo.sizeOf(any())).thenReturn("Badge");
            Locale before = Locale.getDefault();
            Locale.setDefault(Locale.JAPAN);
            try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, (builder, context) -> {
                when(builder.setTitle(any(CharSequence.class))).thenReturn(builder);
                when(builder.setMessage(any(CharSequence.class))).thenReturn(builder);
                when(builder.setPositiveButton(anyInt(), any())).thenReturn(builder);
            })) {
                ClickableSpan tap = ChatInfo.tap("", mock(Drawable.class));
                assertNotNull(tap);
                tap.onClick(mock(View.class));
                verify(dialogs.constructed().get(0)).setMessage("バッジ: subscriber（バージョン 12）\nhttps://static-cdn.jtvnw.net/badges/v1/abc/2");
                new ChatInfo.Info("KEKW", null).onClick(mock(View.class));
                verify(dialogs.constructed().get(1)).setMessage("エモート: KEKW");
                tap.updateDrawState(null);
            } finally {
                Locale.setDefault(before);
            }
        }
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.US);
        try {
            assertEquals("Emote: Kappa\nBetterTTV\nhttps://cdn.betterttv.net/emote/1/2x", ChatInfo.describe("Kappa", "https://cdn.betterttv.net/emote/1/2x", "Emote"));
            assertEquals("Badge\nFrankerFaceZ\nhttps://cdn.frankerfacez.com/badge/2/2", ChatInfo.describe("", "https://cdn.frankerfacez.com/badge/2/2", "Badge"));
        } finally {
            Locale.setDefault(before);
        }
        assertEquals("7TV", ChatInfo.sourceOf("https://cdn.7tv.app/emote/1/2x.webp"));
        assertEquals("Chatterino", ChatInfo.sourceOf("https://fourtf.com/1.png"));
        assertNull(ChatInfo.sourceOf(null));
    }

    @Test
    public void aFailureLeavesTheLine() {
        SpannedString broken = mock(SpannedString.class);
        when(broken.getSpans(anyInt(), anyInt(), eq(ImageSpan.class))).thenThrow(new IllegalStateException("a newer Twitch"));
        assertSame(broken, ChatInfo.line(broken));
        assertTrue(Guard.failed(Features.CHAT_IMAGE_INFO));
        Switches.reset();
        Switches.set(Features.CHAT_IMAGE_INFO, true);
        new ChatInfo.Info("x", null).onClick(null);
        assertTrue(Guard.failed(Features.CHAT_IMAGE_INFO));
        assertNull(ChatInfo.urlOf(1));
        assertNull(ChatInfo.sizeOf(1));
        assertNull(ChatInfo.setOf(1));
        assertNull(ChatInfo.versionOf(1));
    }

    @Test
    public void theRegistrysOtherMapsAreLeftAlone() {
        Map<Object, Object> versions = new java.util.HashMap<>();
        versions.put("key", "https://static-cdn.jtvnw.net/badges/v1/abc/2");
        try (org.mockito.MockedStatic<ChatInfo> bridges = org.mockito.Mockito.mockStatic(ChatInfo.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            bridges.when(() -> ChatInfo.setOf("key")).thenThrow(new ClassCastException("not a badge key"));
            assertEquals("https://static-cdn.jtvnw.net/badges/v1/abc/2", ChatInfo.badge(versions, "key"));
        }
        assertFalse(Guard.failed(Features.CHAT_IMAGE_INFO));
    }

    @Test
    public void theRegistrysReadIsMadeOnceAndItsErrorGoesOnToTwitch() {
        int[] asked = {0};
        for (RuntimeException twitchs : new RuntimeException[] {new IllegalStateException("busy"), new ClassCastException("a sorted map's key")}) {
            Map<Object, String> failing = new HashMap<Object, String>() {
                @Override
                public String get(Object key) {
                    asked[0]++;
                    throw twitchs;
                }
            };
            try {
                ChatInfo.badge(failing, "key");
                org.junit.Assert.fail("Twitch's own error is Twitch's");
            } catch (RuntimeException thrown) {
                assertSame(twitchs, thrown);
            }
        }
        assertEquals("read once each, as without ViolaTV", 2, asked[0]);
        assertFalse(Guard.failed(Features.CHAT_IMAGE_INFO));
        // A noting that fails otherwise stops the feature, and Twitch gets its image.
        Map<Object, Object> versions = new HashMap<>();
        versions.put("key", "https://static-cdn.jtvnw.net/badges/v1/abc/2");
        try (MockedStatic<ChatInfo> bridges = mockStatic(ChatInfo.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> ChatInfo.setOf("key")).thenThrow(new IllegalStateException("a newer Twitch"));
            assertEquals("https://static-cdn.jtvnw.net/badges/v1/abc/2", ChatInfo.badge(versions, "key"));
        }
        assertTrue(Guard.failed(Features.CHAT_IMAGE_INFO));
    }
}
