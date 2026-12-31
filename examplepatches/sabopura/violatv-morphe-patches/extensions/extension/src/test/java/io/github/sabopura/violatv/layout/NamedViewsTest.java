package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * Views hidden by name (G5 Bits, G2's Turbo and subscription offers, the paid promotion banner) hide while their switch
 * is on, hide again when Twitch shows them, and come back as they were once it is off or the feature fails (Q2,
 * 2026-11-30: Bits' views stayed hidden after the switch went off, and the profile's offer and the banner were never
 * hidden). Q2b, 2026-12-01: every view of a name is hidden, not the first; a view that leaves the screen goes back to
 * Twitch, so a recycled row or another stream gets what Twitch sets; putting back never throws.
 */
public class NamedViewsTest {
    private final Activity activity = mock(Activity.class);
    private final ViewGroup decor = mock(ViewGroup.class);
    private final Resources resources = mock(Resources.class);
    /** The decor's children, in order: what a walk of the screen sees. */
    private final List<View> children = new ArrayList<>();

    @Before
    public void screen() throws ReflectiveOperationException {
        Switches.reset();
        when(activity.getResources()).thenReturn(resources);
        when(resources.getIdentifier(anyString(), eq("id"), any())).thenAnswer(call -> {
            String name = call.getArgument(0);
            return name.equals("bit_picker") ? 0 : name.hashCode();
        });
        children(decor, children);
        // As Android's: the first view of an id, the decor's own first.
        when(decor.findViewById(anyInt())).thenAnswer(call -> first(decor, call.getArgument(0)));
        for (Class<?> feature : new Class<?>[] {Bits.class, Upsells.class, PaidPromotion.class, NavBar.class}) {
            for (Field field : feature.getDeclaredFields()) {
                if (field.getType() != NamedViews.class || !Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                forget((NamedViews) field.get(null));
            }
        }
    }

    /** [views] as at the app's start: no ids found, nothing held or listened to, last look off. */
    static void forget(NamedViews views) throws ReflectiveOperationException {
        for (Field field : NamedViews.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(views);
            if (value instanceof Map) ((Map<?, ?>) value).clear();
            else if (field.getType() == int[].class) field.set(views, null);
            else if (field.getType() == boolean.class) field.setBoolean(views, false);
        }
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** [group]'s children are [list], as it is when asked. */
    private static void children(ViewGroup group, List<View> list) {
        when(group.getChildCount()).thenAnswer(call -> list.size());
        when(group.getChildAt(anyInt())).thenAnswer(call -> list.get(call.<Integer>getArgument(0)));
    }

    private static View first(View view, int id) {
        if (view.getId() == id) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = first(group.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    /**
     * A view whose visibility is what was last set, starting at [visibility], and which keeps the attach listeners it
     * is given, as Android's do (see attach and detach).
     */
    static <T extends View> T view(Class<T> type, String name, int visibility) {
        T view = mock(type);
        when(view.getId()).thenReturn(name.hashCode());
        int[] now = {visibility};
        VISIBILITY.put(view, now);
        when(view.getVisibility()).thenAnswer(call -> now[0]);
        doAnswer(call -> {
            now[0] = call.getArgument(0);
            return null;
        }).when(view).setVisibility(anyInt());
        List<View.OnAttachStateChangeListener> listeners = new ArrayList<>();
        LISTENERS.put(view, listeners);
        doAnswer(call -> listeners.add(call.getArgument(0))).when(view).addOnAttachStateChangeListener(any());
        doAnswer(call -> listeners.remove(call.<Object>getArgument(0))).when(view).removeOnAttachStateChangeListener(any());
        return view;
    }

    /** Each view's visibility, as it is set. */
    private static final Map<View, int[]> VISIBILITY = new java.util.IdentityHashMap<>();
    /** Each view's attach listeners, as Android keeps them. */
    private static final Map<View, List<View.OnAttachStateChangeListener>> LISTENERS = new java.util.IdentityHashMap<>();

    /** Android's dispatchAttachedToWindow for [view]: each of its listeners hears it, from a copy of the list. */
    static void attach(View view) {
        for (View.OnAttachStateChangeListener listener : new ArrayList<>(LISTENERS.get(view))) listener.onViewAttachedToWindow(view);
    }

    /** Android's dispatchDetachedFromWindow for [view]. */
    static void detach(View view) {
        for (View.OnAttachStateChangeListener listener : new ArrayList<>(LISTENERS.get(view))) listener.onViewDetachedFromWindow(view);
    }

    /** How many attach listeners [view] has. */
    static int listeners(View view) {
        return LISTENERS.get(view).size();
    }

    /** A view named [name] on the screen. */
    private View on(String name, int visibility) {
        View view = view(View.class, name, visibility);
        children.add(view);
        return view;
    }

    @Test
    public void bitsViewsHideWhileOnAndComeBackAsTheyWere() {
        View button = on("bits_button", View.VISIBLE);
        View tray = on("bits_spending_container", View.INVISIBLE);
        View hiddenByTwitch = on("buy_bits_button", View.GONE);
        Bits.hide(activity, decor);
        assertEquals(View.VISIBLE, button.getVisibility());
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        assertEquals(View.GONE, button.getVisibility());
        assertEquals(View.GONE, tray.getVisibility());
        verify(hiddenByTwitch, never()).setVisibility(anyInt());
        // Twitch shows the button again: the next look hides it again, listening to it still once.
        button.setVisibility(View.VISIBLE);
        Bits.hide(activity, decor);
        assertEquals(View.GONE, button.getVisibility());
        verify(button, times(1)).addOnAttachStateChangeListener(any());
        assertEquals(1, listeners(button));
        // Twitch shows the tray while it is hidden: once off, it keeps what Twitch set.
        tray.setVisibility(View.VISIBLE);
        Switches.set(Features.INTERFACE_HIDE_BITS, false);
        Bits.hide(activity, decor);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertEquals(View.VISIBLE, tray.getVisibility());
        verify(hiddenByTwitch, never()).setVisibility(anyInt());
        // Nothing is remembered or listened to any more, so another look changes nothing.
        assertEquals(0, listeners(button));
        assertEquals(0, listeners(tray));
        Bits.hide(activity, decor);
        verify(button, times(4)).setVisibility(anyInt());
        // "bit_picker" is not in this app, so it is not looked for.
        assertEquals(Bits.VIEWS.length - 1, Bits.HIDDEN.ids(activity).length);
        Bits.start(mock(Application.class));
    }

    /** Review of Q2, finding 2: a name Twitch gives views in two places (two layouts, rows of a list) hides in both. */
    @Test
    public void everyViewOfANameHidesNotJustTheFirst() {
        View hiddenByTwitch = on("bits_button", View.GONE);
        ViewGroup row = view(ViewGroup.class, "row", View.VISIBLE);
        List<View> inRow = new ArrayList<>();
        children(row, inRow);
        View shown = view(View.class, "bits_button", View.VISIBLE);
        inRow.add(shown);
        children.add(row);
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        assertEquals(View.GONE, shown.getVisibility());
        verify(hiddenByTwitch, never()).setVisibility(anyInt());
        Switches.set(Features.INTERFACE_HIDE_BITS, false);
        Bits.hide(activity, decor);
        assertEquals(View.VISIBLE, shown.getVisibility());
        assertEquals(View.GONE, hiddenByTwitch.getVisibility());
    }

    /**
     * Review of Q2, finding 1: a view that throws while it is put back is let go, the others still go back, nothing
     * reaches Twitch, and no view is set twice.
     */
    @Test
    public void puttingBackNeverThrows() {
        View broken = on("bits_button", View.VISIBLE);
        View other = on("bits_spending_container", View.VISIBLE);
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        assertEquals(View.GONE, broken.getVisibility());
        doAnswer(call -> {
            throw new IllegalStateException("a view Twitch let go");
        }).when(broken).setVisibility(View.VISIBLE);
        Switches.set(Features.INTERFACE_HIDE_BITS, false);
        Bits.hide(activity, decor);
        assertEquals(View.VISIBLE, other.getVisibility());
        verify(broken, times(1)).setVisibility(View.VISIBLE);
        // The broken view is forgotten: another look leaves it alone.
        Bits.hide(activity, decor);
        verify(broken, times(1)).setVisibility(View.VISIBLE);
        assertFalse(Guard.failed(Features.INTERFACE_HIDE_BITS));
    }

    /** Review of Q2, findings 1 and 5: a look that fails puts back what it hid, once, even when a view throws then too. */
    @Test
    public void aFailedLookPutsBackWhatItHidOnce() {
        View button = on("bits_button", View.VISIBLE);
        View broken = on("bits_spending_container", View.VISIBLE);
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        assertEquals(View.GONE, button.getVisibility());
        doAnswer(call -> {
            throw new IllegalStateException("a view Twitch let go");
        }).when(broken).setVisibility(View.VISIBLE);
        // The screen itself breaks.
        when(decor.getChildCount()).thenThrow(new IllegalStateException("gone"));
        when(decor.findViewById(anyInt())).thenThrow(new IllegalStateException("gone"));
        Bits.hide(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_BITS));
        assertFalse(Bits.on());
        assertEquals(View.VISIBLE, button.getVisibility());
        verify(broken, times(1)).setVisibility(View.VISIBLE);
        Bits.hide(activity, decor);
        verify(broken, times(1)).setVisibility(View.VISIBLE);
    }

    /**
     * Review of Q2, finding 3: a hidden view that leaves the screen (a row Twitch recycles, a stream left) goes back to
     * Twitch as it was, so what Twitch then sets on it holds: once off, a row Twitch hid for its new place stays hidden.
     * Review of Q2b, finding 1: a list's row, as RecyclerView moves it. Scrolled off, it goes to the list's cache out of
     * the window; scrolled back, it comes back from the cache and is laid out in the scroll, with no layout of the screen
     * and so no look: it is hidden as it comes back, before it is measured. Further off, it goes to the pool and is
     * bound again before it comes back: what Twitch sets then holds when it hides the offer, and is hidden when it shows.
     */
    @Test
    public void aListsRowIsHiddenAsItComesBackAndTwitchKeepsItsSay() {
        ViewGroup row = view(ViewGroup.class, "row", View.VISIBLE);
        List<View> inRow = new ArrayList<>();
        children(row, inRow);
        View offer = view(View.class, "following_tab_turbo_button", View.VISIBLE);
        when(offer.getParent()).thenReturn(row);
        inRow.add(offer);
        children.add(row);
        // Hide subscription and Turbo offers starts on.
        Upsells.look(activity, decor);
        assertEquals(View.GONE, offer.getVisibility());
        // Into the cache: out of the window, back to Twitch as it was.
        children.remove(row);
        detach(offer);
        assertEquals(View.VISIBLE, offer.getVisibility());
        // Back from the cache, with no look: hidden as it comes.
        children.add(row);
        attach(offer);
        assertEquals(View.GONE, offer.getVisibility());
        // Into the pool, and bound again for a section without the offer: Twitch's choice holds, and nothing is held.
        detach(offer);
        offer.setVisibility(View.GONE);
        attach(offer);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, offer.getVisibility());
        // Bound again with the offer: hidden as it comes.
        detach(offer);
        offer.setVisibility(View.VISIBLE);
        attach(offer);
        assertEquals(View.GONE, offer.getVisibility());
        // Off: given back, no longer listened to, and a row that comes back after is left as Twitch has it.
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        assertEquals(View.VISIBLE, offer.getVisibility());
        assertEquals(0, listeners(offer));
        verify(offer, times(1)).addOnAttachStateChangeListener(any());
        // Off with the row bound for a section without the offer: it stays as Twitch set it.
        Switches.set(Features.INTERFACE_UPSELLS, true);
        Upsells.look(activity, decor);
        detach(offer);
        offer.setVisibility(View.GONE);
        attach(offer);
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, offer.getVisibility());
        // A view that throws as it leaves or comes back changes nothing, and nothing reaches Twitch.
        Switches.set(Features.INTERFACE_UPSELLS, true);
        offer.setVisibility(View.VISIBLE);
        Upsells.look(activity, decor);
        doAnswer(call -> {
            throw new IllegalStateException("a view Twitch let go");
        }).when(offer).getVisibility();
        detach(offer);
        attach(offer);
        assertFalse(Guard.failed(Features.INTERFACE_UPSELLS));
    }

    /**
     * Review of Q2b, finding 1: Subscribe in someone's profile, in its list's row, is hidden as it comes back from the
     * cache; the same view put elsewhere (not in the profile's buttons) is left alone.
     */
    @Test
    public void aContainersViewIsHiddenAsItComesBackOnlyInTheContainer() {
        ViewGroup actions = view(ViewGroup.class, "other_user_action_container", View.VISIBLE);
        List<View> inActions = new ArrayList<>();
        children(actions, inActions);
        ViewGroup row = view(ViewGroup.class, "row", View.VISIBLE);
        when(actions.getParent()).thenReturn(row);
        View subscribe = view(View.class, "subscribe_button", View.VISIBLE);
        when(subscribe.getParent()).thenReturn(actions);
        inActions.add(subscribe);
        children.add(actions);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, subscribe.getVisibility());
        detach(subscribe);
        assertEquals(View.VISIBLE, subscribe.getVisibility());
        attach(subscribe);
        assertEquals(View.GONE, subscribe.getVisibility());
        // Moved out of the profile's buttons: Twitch's to show.
        detach(subscribe);
        when(subscribe.getParent()).thenReturn(row);
        attach(subscribe);
        assertEquals(View.VISIBLE, subscribe.getVisibility());
        // A view that has another name now is left alone too.
        when(subscribe.getId()).thenReturn("emote_button".hashCode());
        attach(subscribe);
        assertEquals(View.VISIBLE, subscribe.getVisibility());
    }

    /**
     * Review of Q2b, finding 2: a view that leaves the screen while another is put back (Twitch takes one out as the
     * other shows) breaks nothing: each goes back once, nothing is listened to after, and the feature doesn't fail.
     */
    @Test
    public void aViewThatLeavesWhileOthersArePutBackBreaksNothing() {
        View button = on("bits_button", View.VISIBLE);
        View tray = on("bits_spending_container", View.VISIBLE);
        View picker = on("bits_picker", View.VISIBLE);
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        // Showing any of them takes the others out of the window, and brings the first back in.
        View[] all = {button, tray, picker};
        for (View shown : all) {
            doAnswer(call -> {
                VISIBILITY.get(shown)[0] = View.VISIBLE;
                for (View other : all) {
                    if (other != shown) detach(other);
                }
                attach(button);
                return null;
            }).when(shown).setVisibility(View.VISIBLE);
        }
        Switches.set(Features.INTERFACE_HIDE_BITS, false);
        Bits.hide(activity, decor);
        assertFalse(Guard.failed(Features.INTERFACE_HIDE_BITS));
        for (View back : all) {
            assertEquals(View.VISIBLE, back.getVisibility());
            verify(back, times(1)).setVisibility(View.VISIBLE);
            assertEquals(0, listeners(back));
        }
    }

    /** Review of Q2b, finding 5: one look of the default offers walks the screen once, and an off look not at all. */
    @Test
    public void aLookWalksTheScreenOnceAndNotAtAllWhenOff() {
        on("row", View.VISIBLE);
        Upsells.look(activity, decor);
        verify(decor, times(1)).getChildAt(0);
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        Bits.hide(activity, decor);
        PaidPromotion.hide(activity, decor);
        verify(decor, times(1)).getChildAt(0);
    }

    @Test
    public void turboAndSubscriptionOffersLeaveTheScreensWhileOn() {
        // Hide subscription and Turbo offers starts on.
        View offer = on("own_profile_turbo_button", View.VISIBLE);
        View following = on("following_tab_turbo_button", View.VISIBLE);
        View duringAd = on("turbo_upsell_container", View.VISIBLE);
        View promotion = on("promo_banner_container", View.VISIBLE);
        View giftBanner = on("social_gift_subs_banner_compose", View.VISIBLE);
        // Subscribe on someone's profile, but not a button of the same name elsewhere (an emote's card).
        ViewGroup actions = view(ViewGroup.class, "other_user_action_container", View.VISIBLE);
        List<View> inActions = new ArrayList<>();
        children(actions, inActions);
        View subscribe = view(View.class, "subscribe_button", View.VISIBLE);
        inActions.add(subscribe);
        children.add(actions);
        View elsewhere = on("subscribe_button", View.VISIBLE);
        Upsells.look(activity, decor);
        for (View hidden : new View[] {offer, following, duringAd, promotion, giftBanner, subscribe}) {
            assertEquals(View.GONE, hidden.getVisibility());
        }
        assertEquals(View.VISIBLE, actions.getVisibility());
        assertEquals(View.VISIBLE, elsewhere.getVisibility());
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        for (View back : new View[] {offer, following, duringAd, promotion, giftBanner, subscribe}) {
            assertEquals(View.VISIBLE, back.getVisibility());
        }
        Switches.set(Features.INTERFACE_UPSELLS, true);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, subscribe.getVisibility());
        // An app without the profile's buttons hides the others still.
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        when(resources.getIdentifier(eq("other_user_action_container"), eq("id"), any())).thenReturn(0);
        try {
            forget(Upsells.OFFERS);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
        Switches.set(Features.INTERFACE_UPSELLS, true);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, offer.getVisibility());
        assertEquals(View.VISIBLE, subscribe.getVisibility());
        when(decor.getChildCount()).thenThrow(new IllegalStateException("gone"));
        Upsells.look(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_UPSELLS));
        assertEquals(View.VISIBLE, offer.getVisibility());
        Upsells.start(mock(Application.class));
    }

    @Test
    public void onlyTheBrandedContentDisclosureInThePlayerFollowsTheSwitch() {
        int key = "react_test_id".hashCode();
        View banner = on("rn_view_1", View.VISIBLE);
        View measurement = on("rn_view_2", View.INVISIBLE);
        View control = on("rn_view_3", View.VISIBLE);
        when(banner.getTag(key)).thenReturn("player-controls-branded-content-disclosure");
        when(measurement.getTag(key)).thenReturn("disclosure-branded-measure");
        when(control.getTag(key)).thenReturn("player-controls-play-pause");
        PaidPromotion.hide(activity, decor);
        assertEquals(View.VISIBLE, banner.getVisibility());

        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, true);
        PaidPromotion.hide(activity, decor);
        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(View.INVISIBLE, measurement.getVisibility());
        assertEquals(View.VISIBLE, control.getVisibility());

        detach(banner);
        assertEquals(View.VISIBLE, banner.getVisibility());
        attach(banner);
        assertEquals(View.GONE, banner.getVisibility());
        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, false);
        PaidPromotion.hide(activity, decor);
        assertEquals(View.VISIBLE, banner.getVisibility());
        assertEquals(0, listeners(banner));
    }

    @Test
    public void thePaidPromotionBannerHidesOnlyWhenAskedFor() {
        View banner = on("sponsored_streams_container", View.VISIBLE);
        PaidPromotion.hide(activity, decor);
        assertEquals(View.VISIBLE, banner.getVisibility());
        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, true);
        PaidPromotion.hide(activity, decor);
        assertEquals(View.GONE, banner.getVisibility());
        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, false);
        PaidPromotion.hide(activity, decor);
        assertEquals(View.VISIBLE, banner.getVisibility());
        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, true);
        PaidPromotion.hide(activity, decor);
        when(decor.getChildCount()).thenThrow(new IllegalStateException("gone"));
        PaidPromotion.hide(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_PAID_PROMOTION));
        assertFalse(PaidPromotion.on());
        assertEquals(View.VISIBLE, banner.getVisibility());
        PaidPromotion.start(mock(Application.class));
    }

    /** Q2b, 2026-12-01: the same words among a stream's details stayed with the switch on. */
    @Test
    public void thePaidPromotionLabelFollowsTheSwitch() {
        assertEquals(Boolean.TRUE, PaidPromotion.label(Boolean.TRUE));
        Switches.set(Features.INTERFACE_HIDE_PAID_PROMOTION, true);
        assertEquals(Boolean.FALSE, PaidPromotion.label(Boolean.TRUE));
        assertEquals(Boolean.FALSE, PaidPromotion.label(Boolean.FALSE));
        assertEquals(null, PaidPromotion.label(null));
        // The part fails alone: the label shows, and the banner is still hidden.
        Guard.failed(Features.INTERFACE_HIDE_PAID_PROMOTION_LABEL, new IllegalStateException("a newer Twitch"));
        assertEquals(Boolean.TRUE, PaidPromotion.label(Boolean.TRUE));
        assertTrue(PaidPromotion.on());
        // The switches can't be read: the label shows, and the part stops.
        Switches.reset();
        try {
            Field enabled = io.github.sabopura.violatv.core.Settings.class.getDeclaredField("enabled");
            enabled.setAccessible(true);
            enabled.set(null, java.util.Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_HIDE_PAID_PROMOTION));
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
        assertEquals(Boolean.TRUE, PaidPromotion.label(Boolean.TRUE));
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_PAID_PROMOTION_LABEL));
    }

    @Test
    public void reactNativeTestIdOffersHideAndComeBackWithTheUpsellsSwitch() {
        int tagKey = "react_test_id".hashCode();
        View rnTurbo = view(View.class, "rn_unnamed", View.VISIBLE);
        when(rnTurbo.getId()).thenReturn(View.NO_ID);
        when(rnTurbo.getTag(tagKey)).thenReturn("channel-profile-turbo-button");
        View adOffer = view(View.class, "rn_theatre", View.VISIBLE);
        when(adOffer.getTag(tagKey)).thenReturn("sda-upsell-overlay");
        children.add(adOffer);
        View otherTag = view(View.class, "rn_other", View.VISIBLE);
        when(otherTag.getId()).thenReturn(View.NO_ID);
        when(otherTag.getTag(tagKey)).thenReturn("channel-profile-analytics-button");
        View nonStringTag = view(View.class, "rn_non_string", View.VISIBLE);
        when(nonStringTag.getId()).thenReturn(View.NO_ID);
        when(nonStringTag.getTag(tagKey)).thenReturn(Integer.valueOf(42));
        children.add(rnTurbo);
        children.add(otherTag);
        children.add(nonStringTag);

        Switches.set(Features.INTERFACE_UPSELLS, true);
        Upsells.look(activity, decor);
        assertEquals(View.GONE, rnTurbo.getVisibility());
        assertEquals(View.GONE, adOffer.getVisibility());
        assertEquals(View.VISIBLE, otherTag.getVisibility());
        assertEquals(View.VISIBLE, nonStringTag.getVisibility());

        // Detached and re-attached while on: comes back to Twitch on detach, hides again on attach.
        detach(rnTurbo);
        assertEquals(View.VISIBLE, rnTurbo.getVisibility());
        attach(rnTurbo);
        assertEquals(View.GONE, rnTurbo.getVisibility());

        // Switched off: restored to Twitch's visibility.
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        assertEquals(View.VISIBLE, rnTurbo.getVisibility());
        assertEquals(View.VISIBLE, adOffer.getVisibility());

        // Async React Native recheck hides views mounted after the initial layout, and gone() cancels it.
        Switches.set(Features.INTERFACE_UPSELLS, true);
        Upsells.look(activity, decor);
        Upsells.response("{}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Upsells.recheck();
        assertEquals(View.GONE, rnTurbo.getVisibility());
        Upsells.gone(activity);
        Upsells.recheck();
        Upsells.gone(mock(Activity.class));
        Upsells.scheduleRecheck(null);
        try (org.mockito.MockedStatic<ScreenWatch> watch = org.mockito.Mockito.mockStatic(ScreenWatch.class)) {
            ArgumentCaptor<ScreenWatch.Look> cap = ArgumentCaptor.forClass(ScreenWatch.Look.class);
            Upsells.start(mock(Application.class));
            watch.verify(() -> ScreenWatch.add(any(), cap.capture()));
            cap.getValue().look(activity, decor);
            cap.getValue().gone(activity);
        }
        Switches.set(Features.INTERFACE_UPSELLS, false);
        Upsells.look(activity, decor);
        assertEquals(View.VISIBLE, rnTurbo.getVisibility());

        // Separate app: resources.arsc keeps Twitch's package name even when Activity.getPackageName() is renamed.
        Activity clone = mock(Activity.class);
        Resources cloneRes = mock(Resources.class);
        android.content.pm.ApplicationInfo info = new android.content.pm.ApplicationInfo();
        info.icon = 12345;
        when(clone.getResources()).thenReturn(cloneRes);
        when(clone.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        when(clone.getApplicationInfo()).thenReturn(info);
        when(cloneRes.getIdentifier(anyString(), eq("id"), eq("tv.twitch.android.app.violatv"))).thenReturn(0);
        when(cloneRes.getResourcePackageName(12345)).thenReturn("tv.twitch.android.app");
        when(cloneRes.getIdentifier("react_test_id", "id", "tv.twitch.android.app")).thenReturn(tagKey);
        NamedViews rnOnly = new NamedViews().testIds("channel-profile-turbo-button");
        rnOnly.look(clone, decor, true);
        assertEquals(View.GONE, rnTurbo.getVisibility());
        rnOnly.look(clone, decor, false);
        assertEquals(View.VISIBLE, rnTurbo.getVisibility());
        when(cloneRes.getResourcePackageName(12345)).thenThrow(new Resources.NotFoundException("missing"));
        assertEquals(0, new NamedViews("missing_view").ids(clone).length);
    }
}
