package io.github.sabopura.violatv.core;

import android.app.Application;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.appearance.ComposePalettes;
import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.appearance.ReactNativeColors;
import io.github.sabopura.violatv.appearance.StreamTint;
import io.github.sabopura.violatv.chat.Highlights;
import io.github.sabopura.violatv.fix.PipLinks;
import io.github.sabopura.violatv.layout.Amoled;
import io.github.sabopura.violatv.layout.AppShortcuts;
import io.github.sabopura.violatv.layout.Bits;
import io.github.sabopura.violatv.layout.NavBar;
import io.github.sabopura.violatv.layout.PaidPromotion;
import io.github.sabopura.violatv.layout.PlayerButtons;
import io.github.sabopura.violatv.layout.Upsells;
import io.github.sabopura.violatv.watch.Watch;

/**
 * Features that work from the app's start without a hook of their own (they watch the app's screens):
 * each starts once, when the ledger says its patch put it in, whatever its switch, which they read
 * as they go so a change takes effect without a restart.
 */
final class AppStart {
    /** One such feature: its number and its start. */
    interface Starter {
        void start(Application app) throws Exception;
    }

    static final int[] FEATURES = {Features.INTERFACE_AMOLED, Features.INTERFACE_HIDE_BITS, Features.INTERFACE_NAV_BAR, Features.PLAYBACK_HIDE_BUTTONS,
        Features.INTERFACE_NOCTURNE, Features.INTERFACE_NOCTURNE_COMPOSE, Features.INTERFACE_NOCTURNE_REACT_NATIVE, Features.INTERFACE_STREAM_TINT,
        Features.INTERFACE_APP_SHORTCUTS, Features.INTERFACE_WATCH, Features.INTERFACE_UPSELLS, Features.INTERFACE_HIDE_PAID_PROMOTION,
        Features.CHAT_HIDE_HIGHLIGHTS, Features.FIX_PIP_LINKS, Features.ADS_COVER,
        Features.INTERFACE_CUSTOM_FONTS};
    static final Starter[] STARTERS = {Amoled::start, Bits::start, NavBar::start, PlayerButtons::start, Nocturne::start,
        ComposePalettes::start, ReactNativeColors::start, StreamTint::start, AppShortcuts::start, Watch::start, Upsells::start, PaidPromotion::start,
        Highlights::start, PipLinks::start, StreamAds::start, CustomFonts::start};

    private AppStart() {
    }

    static void run(Application app, Patched patched) {
        for (int i = 0; i < FEATURES.length; i++) {
            if (!patched.applied(FEATURES[i])) continue;
            try {
                STARTERS[i].start(app);
            } catch (Throwable error) {
                Guard.failed(FEATURES[i], error);
            }
        }
    }
}
