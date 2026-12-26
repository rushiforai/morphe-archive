/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;
import app.zaxor.extension.zalo.appearance.ChatTextColor;
import app.zaxor.extension.zalo.navigation.ChatBubbleGlass;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class BubbleCompositionTest {
    private final Map<Field, Object> saved = new LinkedHashMap<>();
    private void set(String name, Object value) throws Exception {
        Field f = ChatTextColor.class.getDeclaredField(name);
        f.setAccessible(true);
        if (!saved.containsKey(f)) saved.put(f, f.get(null));
        f.set(null, value);
    }
    @After public void reset() throws Exception {
        for (Map.Entry<Field, Object> e : saved.entrySet()) e.getKey().set(null, e.getValue());
    }

    @Test public void contrastUsesLocalThenSideThenOriginalBeforeGlassAlpha() {
        int original = 0xff888888, side = 0xff0066ff, local = 0xff33cc11;
        assertEquals(0, Studio.composeBubbleColor(0, side, local, true, 2));
        assertEquals(0, Studio.composeBubbleColor(original, 0, 0, false, 0));
        for (boolean dark : new boolean[]{false, true}) {
            for (int strength = 0; strength <= 3; strength++) {
                int composed = Studio.composeBubbleColor(original, side, local, dark, strength);
                assertEquals(LocalPolicy.contrast(local, dark, strength), composed);
                assertEquals(LocalPolicy.contrast(side, dark, strength),
                    Studio.composeBubbleColor(original, side, 0, dark, strength));
                int glass = ChatBubbleGlass.resolveTintedBubbleFillColor(false, dark, composed);
                assertEquals(composed & 0xffffff, glass & 0xffffff);
                assertEquals(ChatBubbleGlass.resolveBubbleFillColor(false, dark) >>> 24, glass >>> 24);
                if (strength > 0) assertEquals(LocalPolicy.contrast(original, dark, strength),
                    Studio.composeBubbleColor(original, 0, 0, dark, strength));
            }
        }
    }

    @Test public void staleNestedChatDoesNotFallBackToAnotherAccountsOuterRoot() {
        FrameLayout outer = new FrameLayout(RuntimeEnvironment.getApplication());
        FrameLayout nested = new FrameLayout(outer.getContext());
        View row = new View(outer.getContext());
        outer.addView(nested);
        nested.addView(row);
        Object outerChat = new Object(), oldChat = new Object(), newChat = new Object();
        Studio.bindChat(outerChat, outer, "qa-two");
        Studio.bindChat(oldChat, nested, "qa-one");
        assertSame(oldChat, Studio.chatOwner(row, "qa-one"));
        assertNull(Studio.chatOwner(row, "qa-two"));
        Studio.bindChat(oldChat, nested, null);
        assertNull(Studio.chatOwner(row, "qa-two"));
        Studio.bindChat(newChat, nested, "qa-two");
        assertSame(newChat, Studio.chatOwner(row, "qa-two"));
        assertNull(Studio.chatOwner(row, "default"));
    }

    @Test public void corruptTintAndContrastPreferencesDoNotDisableEachOther() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String tint = "test_bubble_tint", contrast = LocalPolicy.P + "strength";
        int original = 0xff888888, side = 0xff0066ff;
        try {
            prefs.edit().putString(tint, "old").putInt(contrast, 3).apply();
            assertEquals(LocalPolicy.contrast(side, true, 3),
                Studio.bubbleColorFromPrefs(context, tint, true, original, side, true));

            prefs.edit().putInt(tint, 2).putString(contrast, "old").apply();
            assertEquals(LocalPolicy.contrast(Studio.shade(2, true), true, 2),
                Studio.bubbleColorFromPrefs(context, tint, true, original, side, true));
            assertEquals(Studio.shade(2, true),
                Studio.bubbleColorFromPrefs(context, tint, false, original, side, true));
        } finally {
            prefs.edit().remove(tint).remove(contrast).apply();
        }
    }

    public static class Bubble extends Drawable {
        public int fill = 0xff456789, top = 0xff010203;
        int count, seen, seenTop;
        @Override public void draw(Canvas canvas) { count++; seen = fill; seenTop = top; }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    @Test public void singleDrawRestoresPooledFieldsAndSkipsTransparentMedia() throws Exception {
        set("prefsRegistered", true);
        set("fieldsResolved", true);
        set("cachedEnabled", true);
        set("cachedBubbleGlassEnabled", false);
        set("cachedLocalStyle", false);
        set("cachedBubbleOutColor", 0xff112233);
        set("cachedBubbleInColor", 0xffaabbcc);
        set("bubbleClass", Bubble.class);
        set("bubbleFillField", Bubble.class.getField("fill"));
        set("bubbleTopFillField", Bubble.class.getField("top"));
        set("loggedSolid", true);
        set("loggedGlass", true);
        View row = new View(RuntimeEnvironment.getApplication());
        row.layout(0, 0, 1200, 400);
        Bubble bubble = new Bubble();
        Canvas canvas = new Canvas();
        bubble.setBounds(700, 20, 1150, 360);
        ChatTextColor.drawBubble(row, bubble, canvas);
        assertEquals(1, bubble.count);
        assertEquals(0xff112233, bubble.seen);
        assertEquals(bubble.seen, bubble.seenTop);
        assertEquals(0xff456789, bubble.fill);
        assertEquals(0xff010203, bubble.top);
        bubble.setBounds(20, 20, 450, 360);
        ChatTextColor.drawBubble(row, bubble, canvas);
        assertEquals(0xffaabbcc, bubble.seen);
        set("cachedBubbleGlassEnabled", true);
        ChatTextColor.drawBubble(row, bubble, canvas);
        assertEquals(2, bubble.count);
        bubble.fill = 0;
        ChatTextColor.drawBubble(row, bubble, canvas);
        assertEquals(3, bubble.count);
        assertEquals(0, bubble.seen);
        set("cachedBubbleGlassEnabled", false);
        set("cachedEnabled", false);
        bubble.fill = 0xff678901;
        ChatTextColor.drawBubble(row, bubble, canvas);
        assertEquals(4, bubble.count);
        assertEquals(0xff678901, bubble.seen);
    }
}
