package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageButton;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * G6: the ticked player buttons are hidden at each layout, and so are the ticked ones of the landscape full
 * screen's column (looked for in its overlay, in landscape only); the others and a switched-off app are left alone.
 * Hiding shrinks a button, keeps it from screen readers by an accessibility delegate and takes focus from it and
 * what is in it, never touching its visibility or its importantForAccessibility, which stay Twitch's: what
 * ViolaTV changed comes back as it was when its check, the switch or the feature goes off, on the screen being
 * looked at, and a button Twitch hid meanwhile stays hidden.
 */
public class PlayerButtonsTest {
    /** Whether each view (or one in it) has focus; declared first, as the views below fill it. */
    private final Map<View, boolean[]> focus = new HashMap<>();
    private final Activity activity = mock(Activity.class);
    private final Resources resources = mock(Resources.class);
    private final Configuration configuration = new Configuration();
    private final ViewGroup decor = mock(ViewGroup.class);
    private final View clip = view();
    private final View cast = view();
    private final View share = view();
    /** The portrait player's Clip and Cast, under their other names. */
    private final View clipText = view();
    private final View castButton = view();
    /** The landscape full screen's overlay and its column; the portrait chat's Bits button has the same name. */
    private final ViewGroup overlay = mock(ViewGroup.class);
    /** Follow's and the Combos button's are containers, with views in them that could take focus. */
    private final ViewGroup follow = view(ViewGroup.class);
    private final ImageButton bits = view(ImageButton.class);
    private final ImageButton points = view(ImageButton.class);
    private final ViewGroup combos = view(ViewGroup.class);
    private final View pills = view();
    private final View tooltip = view();
    private final View skip = view();
    private final View portraitBits = view();
    private final View[] all = {clip, cast, clipText, castButton, follow, bits, points, combos, pills, tooltip, skip};

    private View view() {
        return view(View.class);
    }

    /**
     * A view on [decor]'s screen that keeps its visibility, scales, screen reader setting, accessibility delegate,
     * focus settings and focus, as a real one does: not focusable means not focusable in touch mode, and focusable
     * in touch mode means focusable. Each starts focusable, as Twitch's buttons are.
     */
    private <T extends View> T view(Class<T> type) {
        T view = mock(type);
        int[] visibility = {View.VISIBLE};
        float[] scale = {1f, 1f};
        int[] important = {View.IMPORTANT_FOR_ACCESSIBILITY_AUTO};
        View.AccessibilityDelegate[] delegate = {null};
        int[] focusable = {View.FOCUSABLE};
        boolean[] inTouchMode = {false};
        boolean[] focused = {false};
        when(view.getAccessibilityDelegate()).thenAnswer(call -> delegate[0]);
        doAnswer(call -> {
            delegate[0] = call.getArgument(0);
            return null;
        }).when(view).setAccessibilityDelegate(any());
        when(view.getFocusable()).thenAnswer(call -> focusable[0]);
        doAnswer(call -> {
            focusable[0] = call.getArgument(0);
            if (focusable[0] == View.NOT_FOCUSABLE) inTouchMode[0] = false;
            return null;
        }).when(view).setFocusable(anyInt());
        when(view.isFocusableInTouchMode()).thenAnswer(call -> inTouchMode[0]);
        doAnswer(call -> {
            inTouchMode[0] = call.getArgument(0);
            if (inTouchMode[0]) focusable[0] = View.FOCUSABLE;
            return null;
        }).when(view).setFocusableInTouchMode(anyBoolean());
        focus.put(view, focused);
        when(view.hasFocus()).thenAnswer(call -> focused[0]);
        doAnswer(call -> {
            focused[0] = false;
            return null;
        }).when(view).clearFocus();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int[] descendants = {ViewGroup.FOCUS_AFTER_DESCENDANTS};
            when(group.getDescendantFocusability()).thenAnswer(call -> descendants[0]);
            doAnswer(call -> {
                descendants[0] = call.getArgument(0);
                return null;
            }).when(group).setDescendantFocusability(anyInt());
        }
        when(view.getVisibility()).thenAnswer(call -> visibility[0]);
        doAnswer(call -> {
            visibility[0] = call.getArgument(0);
            return null;
        }).when(view).setVisibility(anyInt());
        when(view.getScaleX()).thenAnswer(call -> scale[0]);
        when(view.getScaleY()).thenAnswer(call -> scale[1]);
        doAnswer(call -> {
            scale[0] = call.getArgument(0);
            return null;
        }).when(view).setScaleX(anyFloat());
        doAnswer(call -> {
            scale[1] = call.getArgument(0);
            return null;
        }).when(view).setScaleY(anyFloat());
        when(view.getImportantForAccessibility()).thenAnswer(call -> important[0]);
        doAnswer(call -> {
            important[0] = call.getArgument(0);
            return null;
        }).when(view).setImportantForAccessibility(anyInt());
        when(view.getRootView()).thenReturn(decor);
        return view;
    }

    /** Shrunk, out of screen readers' reach and taking no focus, nor letting the views in it take any. */
    private static boolean hidden(View view) {
        return view.getScaleX() == PlayerButtons.SHRUNK && view.getScaleY() == PlayerButtons.SHRUNK
                && view.getAccessibilityDelegate() == PlayerButtons.Unseen.DELEGATE && view.getFocusable() == View.NOT_FOCUSABLE
                && (!(view instanceof ViewGroup) || ((ViewGroup) view).getDescendantFocusability() == ViewGroup.FOCUS_BLOCK_DESCENDANTS);
    }

    private static boolean asTwitchMadeIt(View view) {
        return view.getScaleX() == 1f && view.getScaleY() == 1f && view.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                && view.getAccessibilityDelegate() == null && view.getFocusable() == View.FOCUSABLE && !view.isFocusableInTouchMode()
                && (!(view instanceof ViewGroup) || ((ViewGroup) view).getDescendantFocusability() == ViewGroup.FOCUS_AFTER_DESCENDANTS);
    }

    @Before
    public void screen() throws Exception {
        forget();
        PlayerButtons.sdk = Build.VERSION_CODES.Q;
        Switches.reset();
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        when(activity.getResources()).thenReturn(resources);
        when(resources.getConfiguration()).thenReturn(configuration);
        when(activity.getPackageName()).thenReturn("tv.twitch.android.app");
        when(resources.getIdentifier(eq(PlayerButtons.CLIP[0]), eq("id"), anyString())).thenReturn(1);
        when(resources.getIdentifier(eq(PlayerButtons.CAST[0]), eq("id"), anyString())).thenReturn(2);
        when(resources.getIdentifier(eq(PlayerButtons.SHARE[0]), eq("id"), anyString())).thenReturn(3);
        when(resources.getIdentifier(eq(PlayerButtons.CLIP[1]), eq("id"), anyString())).thenReturn(4);
        when(resources.getIdentifier(eq(PlayerButtons.CAST[1]), eq("id"), anyString())).thenReturn(5);
        when(decor.findViewById(4)).thenReturn(clipText);
        when(decor.findViewById(5)).thenReturn(castButton);
        when(decor.findViewById(1)).thenReturn(clip);
        when(decor.findViewById(2)).thenReturn(cast);
        when(decor.findViewById(3)).thenReturn(share);
        String[] column = {PlayerButtons.OVERLAY, PlayerButtons.FOLLOW[0], PlayerButtons.BITS[0], PlayerButtons.POINTS[0],
                PlayerButtons.COMBOS[0], PlayerButtons.COMBOS[1], PlayerButtons.COMBOS[2], PlayerButtons.COMBOS[3]};
        for (int i = 0; i < column.length; i++) {
            when(resources.getIdentifier(eq(column[i]), eq("id"), anyString())).thenReturn(10 + i);
        }
        when(decor.findViewById(10)).thenReturn(overlay);
        when(decor.findViewById(12)).thenReturn(portraitBits);
        View[] views = {follow, bits, points, combos, pills, tooltip, skip};
        for (int i = 0; i < views.length; i++) when(overlay.findViewById(11 + i)).thenReturn(views[i]);
    }

    @After
    public void reset() throws Exception {
        PlayerButtons.sdk = Build.VERSION.SDK_INT;
        Switches.reset();
        forget();
    }

    /** Forgets the ids PlayerButtons found and the views it hid, as a new process would. */
    @SuppressWarnings("unchecked")
    private static void forget() throws Exception {
        Field ids = PlayerButtons.class.getDeclaredField("ids");
        ids.setAccessible(true);
        ids.set(null, null);
        Field hidden = PlayerButtons.class.getDeclaredField("HIDDEN");
        hidden.setAccessible(true);
        for (Map<View, ?> map : (Map<View, ?>[]) hidden.get(null)) map.clear();
    }

    @Test
    public void clipAndCastByDefault() {
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(clip));
        assertTrue(hidden(cast));
        assertTrue(hidden(clipText));
        assertTrue(hidden(castButton));
        assertTrue(asTwitchMadeIt(share));
        for (View view : all) verify(view, never()).setVisibility(anyInt());
    }

    @Test
    public void eachTickedButtonGoesOnItsOwn() {
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(share));
        assertTrue(asTwitchMadeIt(clip));
        assertTrue(asTwitchMadeIt(cast));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(cast));
        assertTrue(asTwitchMadeIt(clip));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(clip));
        // Share stayed hidden, so it was not hidden again.
        verify(share, times(1)).setScaleX(PlayerButtons.SHRUNK);
    }

    @Test
    public void theFullScreenColumnByDefaultAndOnlyInItsOverlay() {
        PlayerButtons.hide(activity, decor);
        for (View view : new View[] {follow, bits, points, combos, pills, tooltip, skip}) assertTrue(hidden(view));
        assertTrue(asTwitchMadeIt(portraitBits));
    }

    @Test
    public void eachTickedColumnButtonGoesOnItsOwn() {
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_BITS, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_POINTS, false);
        PlayerButtons.hide(activity, decor);
        for (View view : new View[] {combos, pills, tooltip, skip}) assertTrue(hidden(view));
        assertTrue(asTwitchMadeIt(follow));
        assertTrue(asTwitchMadeIt(bits));
        assertTrue(asTwitchMadeIt(points));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, true);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_BITS, true);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_POINTS, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(follow));
        assertTrue(hidden(bits));
        assertTrue(hidden(points));
    }

    @Test
    public void untickingPutsBackWhatWasHidden() {
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(follow));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(follow));
        assertTrue(asTwitchMadeIt(clip));
        assertTrue(asTwitchMadeIt(clipText));
        assertTrue(hidden(bits));
        assertTrue(hidden(cast));
        // Put back once: a later look leaves it alone.
        PlayerButtons.hide(activity, decor);
        verify(follow, times(1)).setScaleX(1f);
        // Ticked again, it goes again.
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(follow));
    }

    @Test
    public void switchingOffPutsEverythingBack() {
        PlayerButtons.hide(activity, decor);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        for (View view : all) assertTrue(asTwitchMadeIt(view));
        for (View view : all) assertEquals(View.VISIBLE, view.getVisibility());
    }

    @Test
    public void putsBackWhatItHad() {
        View.AccessibilityDelegate own = new View.AccessibilityDelegate();
        tooltip.setScaleX(0.5f);
        tooltip.setScaleY(0.75f);
        tooltip.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        tooltip.setAccessibilityDelegate(own);
        tooltip.setFocusableInTouchMode(true);
        combos.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        pills.setFocusable(View.FOCUSABLE_AUTO);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(tooltip));
        assertTrue(hidden(combos));
        assertFalse(tooltip.isFocusableInTouchMode());
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_COMBOS, false);
        PlayerButtons.hide(activity, decor);
        assertEquals(0.5f, tooltip.getScaleX(), 0f);
        assertEquals(0.75f, tooltip.getScaleY(), 0f);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, tooltip.getImportantForAccessibility());
        assertSame(own, tooltip.getAccessibilityDelegate());
        assertEquals(View.FOCUSABLE, tooltip.getFocusable());
        assertTrue(tooltip.isFocusableInTouchMode());
        assertEquals(ViewGroup.FOCUS_BEFORE_DESCENDANTS, combos.getDescendantFocusability());
        assertEquals(View.FOCUSABLE_AUTO, pills.getFocusable());
        assertFalse(pills.isFocusableInTouchMode());
        // ViolaTV never set whether screen readers see them; only the test did.
        verify(tooltip, times(1)).setImportantForAccessibility(anyInt());
        verify(combos, never()).setImportantForAccessibility(anyInt());
    }

    /**
     * Review 3, item 1: Twitch dims the portrait controls by setting their importantForAccessibility to 4 and later
     * setting back what it kept. Since ViolaTV doesn't use that setting, Twitch never keeps a value of ViolaTV's,
     * and a button unticked while the controls are dimmed comes back to screen readers when Twitch shows them.
     */
    @Test
    public void twitchDimmingTheControlsDoesNotKeepThemFromScreenReaders() {
        // Twitch dims the controls after ViolaTV hid Clip, and ViolaTV's check goes off while they are dimmed.
        PlayerButtons.hide(activity, decor);
        int kept = clip.getImportantForAccessibility();
        clip.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        PlayerButtons.hide(activity, decor);
        clip.setImportantForAccessibility(kept);
        assertTrue(asTwitchMadeIt(clip));
        // Twitch dims them before ViolaTV hides Cast, and shows them while it is hidden.
        kept = cast.getImportantForAccessibility();
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, false);
        PlayerButtons.hide(activity, decor);
        cast.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, true);
        PlayerButtons.hide(activity, decor);
        cast.setImportantForAccessibility(kept);
        assertTrue(hidden(cast));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, false);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(cast));
        verify(clip, times(2)).setImportantForAccessibility(anyInt());
        verify(cast, times(2)).setImportantForAccessibility(anyInt());
    }

    /** Review 3, item 2: a hidden button can't be reached by the keyboard or the D-pad, nor can what is in it. */
    @Test
    public void hiddenButtonsTakeNoFocus() {
        focus.get(follow)[0] = true;
        bits.setFocusableInTouchMode(true);
        PlayerButtons.hide(activity, decor);
        assertFalse(follow.hasFocus());
        verify(follow).clearFocus();
        verify(points, never()).clearFocus();
        for (View view : new View[] {follow, bits, points, combos}) {
            assertEquals(View.NOT_FOCUSABLE, view.getFocusable());
            assertFalse(view.isFocusableInTouchMode());
        }
        assertEquals(ViewGroup.FOCUS_BLOCK_DESCENDANTS, follow.getDescendantFocusability());
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(follow));
        assertTrue(asTwitchMadeIt(points));
        assertEquals(View.FOCUSABLE, bits.getFocusable());
        assertTrue(bits.isFocusableInTouchMode());
    }

    /** Before Android 10 a view doesn't tell its delegate: the one it had (none, on these buttons) always goes back. */
    @Test
    public void beforeAndroid10TheDelegateAlwaysGoesBack() {
        PlayerButtons.sdk = Build.VERSION_CODES.P;
        PlayerButtons.hide(activity, decor);
        verify(clip).setAccessibilityDelegate(PlayerButtons.Unseen.DELEGATE);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        PlayerButtons.hide(activity, decor);
        verify(clip, never()).getAccessibilityDelegate();
        verify(clip).setAccessibilityDelegate(null);
        assertTrue(asTwitchMadeIt(clip));
    }

    /** What screen readers get from a hidden button: no node for it or what is in it, and no events. */
    @Test
    public void screenReadersGetNothingFromAHiddenButton() {
        PlayerButtons.Unseen unseen = PlayerButtons.Unseen.DELEGATE;
        AccessibilityEvent event = mock(AccessibilityEvent.class);
        assertSame(PlayerButtons.Unseen.NOTHING, unseen.getAccessibilityNodeProvider(bits));
        assertNull(PlayerButtons.Unseen.NOTHING.createAccessibilityNodeInfo(-1));
        unseen.sendAccessibilityEvent(bits, AccessibilityEvent.TYPE_VIEW_FOCUSED);
        unseen.sendAccessibilityEventUnchecked(bits, event);
        assertFalse(unseen.dispatchPopulateAccessibilityEvent(bits, event));
        assertFalse(unseen.onRequestSendAccessibilityEvent(follow, bits, event));
        verifyNoInteractions(event);
        verify(bits, never()).sendAccessibilityEvent(anyInt());
    }

    /** Review 2, item 1: a VOD that can't be clipped, a channel without points, a cast device gone. */
    @Test
    public void whatTwitchHidesWhileHiddenStaysHidden() {
        PlayerButtons.hide(activity, decor);
        // Twitch hides Clip and Points itself while ViolaTV has them hidden, and shows Bits again.
        clip.setVisibility(View.GONE);
        points.setVisibility(View.GONE);
        bits.setVisibility(View.INVISIBLE);
        bits.setVisibility(View.VISIBLE);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(bits));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        assertEquals(View.GONE, clip.getVisibility());
        assertEquals(View.GONE, points.getVisibility());
        assertEquals(View.VISIBLE, bits.getVisibility());
        // Only Twitch (the test, here) ever set a visibility.
        verify(clip, times(1)).setVisibility(anyInt());
        verify(points, times(1)).setVisibility(anyInt());
        verify(cast, never()).setVisibility(anyInt());
        assertTrue(asTwitchMadeIt(clip));
        assertTrue(asTwitchMadeIt(points));
    }

    @Test
    public void whatSomethingElseChangedSinceIsLeftAsItIs() {
        PlayerButtons.hide(activity, decor);
        follow.setScaleX(2f);
        follow.setScaleY(3f);
        follow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        View.AccessibilityDelegate other = new View.AccessibilityDelegate();
        follow.setAccessibilityDelegate(other);
        follow.setFocusable(View.FOCUSABLE_AUTO);
        follow.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        bits.setFocusableInTouchMode(true);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_BITS, false);
        PlayerButtons.hide(activity, decor);
        assertEquals(2f, follow.getScaleX(), 0f);
        assertEquals(3f, follow.getScaleY(), 0f);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, follow.getImportantForAccessibility());
        assertSame(other, follow.getAccessibilityDelegate());
        assertEquals(View.FOCUSABLE_AUTO, follow.getFocusable());
        assertEquals(ViewGroup.FOCUS_BEFORE_DESCENDANTS, follow.getDescendantFocusability());
        assertEquals(View.FOCUSABLE, bits.getFocusable());
        assertTrue(bits.isFocusableInTouchMode());
        verify(bits, times(1)).setFocusable(View.NOT_FOCUSABLE);
        verify(bits, never()).setFocusable(View.FOCUSABLE);
    }

    /** Review 2, item 1: a look at one screen leaves the views of the others (in the back, or being torn down). */
    @Test
    public void onlyTheScreenLookedAtIsPutBack() {
        PlayerButtons.hide(activity, decor);
        ViewGroup other = mock(ViewGroup.class);
        when(bits.getRootView()).thenReturn(other);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(bits));
        assertTrue(asTwitchMadeIt(follow));
        PlayerButtons.hide(activity, other);
        assertTrue(asTwitchMadeIt(bits));
    }

    /** Review 2, item 3: the look that fails puts back at once, without waiting for another layout. */
    @Test
    public void failingPutsBackAtOnce() {
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        for (View view : all) verify(view, never()).setScaleX(anyFloat());
        verify(resources, never()).getIdentifier(anyString(), anyString(), anyString());
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(hidden(clip));
        when(decor.findViewById(3)).thenThrow(new IllegalStateException("destroyed"));
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_BUTTONS));
        for (View view : all) assertTrue(asTwitchMadeIt(view));
    }

    /** Review 2, item 3: a view that throws while being put back is let go, and the others still go back. */
    @Test
    public void aViewThatFailsIsLetGo() {
        PlayerButtons.hide(activity, decor);
        when(follow.getScaleX()).thenThrow(new IllegalStateException("gone"));
        when(bits.getRootView()).thenThrow(new IllegalStateException("gone"));
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(points));
        assertTrue(asTwitchMadeIt(clip));
        assertFalse(Guard.failed(Features.PLAYBACK_HIDE_BUTTONS));
        // Forgotten: a later look does not try them again.
        PlayerButtons.hide(activity, decor);
        verify(follow, times(1)).getRootView();
        verify(bits, times(1)).getRootView();
    }

    @Test
    public void portraitLeavesTheColumnAlone() {
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        PlayerButtons.hide(activity, decor);
        verify(decor, never()).findViewById(10);
        assertTrue(asTwitchMadeIt(follow));
        assertTrue(asTwitchMadeIt(portraitBits));
        assertTrue(hidden(clip));
    }

    @Test
    public void namesAreLookedUpOnce() {
        PlayerButtons.hide(activity, decor);
        PlayerButtons.hide(activity, decor);
        PlayerButtons.hide(activity, decor);
        verify(resources, times(1)).getIdentifier(eq(PlayerButtons.OVERLAY), eq("id"), anyString());
        verify(resources, times(1)).getIdentifier(eq(PlayerButtons.FOLLOW[0]), eq("id"), anyString());
        verify(resources, times(1)).getIdentifier(eq(PlayerButtons.CLIP[0]), eq("id"), anyString());
    }

    @Test
    public void noColumnTickedOrNoOverlayLeavesTheColumnAlone() {
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_BITS, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_POINTS, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_COMBOS, false);
        PlayerButtons.hide(activity, decor);
        verify(decor, never()).findViewById(10);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, true);
        when(decor.findViewById(10)).thenReturn(null);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(follow));
    }

    @Test
    public void anAppWithoutTheOverlayLeavesTheColumnAlone() {
        when(resources.getIdentifier(eq(PlayerButtons.OVERLAY), eq("id"), anyString())).thenReturn(0);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(follow));
        assertTrue(hidden(clip));
    }

    @Test
    public void missingOnesAreLeftAlone() {
        when(decor.findViewById(2)).thenReturn(null);
        when(resources.getIdentifier(eq(PlayerButtons.SHARE[0]), eq("id"), anyString())).thenReturn(0);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        PlayerButtons.hide(activity, decor);
        assertTrue(asTwitchMadeIt(cast));
        assertTrue(asTwitchMadeIt(share));
        assertTrue(hidden(clip));
    }

    @Test
    public void startsWatchingScreens() {
        Application app = mock(Application.class);
        try (MockedStatic<ScreenWatch> watch = mockStatic(ScreenWatch.class)) {
            PlayerButtons.start(app);
            watch.verify(() -> ScreenWatch.add(eq(app), org.mockito.ArgumentMatchers.any()));
        }
    }
}
