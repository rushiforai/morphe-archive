/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 *
 * Modified for HushPine (PineDrama), 2026: no tab above the feed is held on, since the server
 * picks which ones there are.
 */
package app.morphe.extension.pinedrama.navigation;

import android.view.View;
import android.view.ViewTreeObserver;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Leaves the tabs the reader unticked out of the two lists PineDrama builds its home screen from:
 * the tabs above the feed and the ones along the bottom. Each list also records the tabs it has
 * held, which is what the settings page offers.
 */
public final class NavigationTabsFilter {
    /** One list's rules: how its tags read as keys, and the settings behind it. */
    private interface Tabs {
        String key(String tag);

        Set<String> enabled(String saved);

        Set<String> observed(String saved);

        String serialize(Set<String> keys);

        boolean required(String key);
    }

    private static final class Bar {
        final String name;
        final Tabs tabs;
        final BooleanSetting filter;
        final StringSetting kept;
        final BooleanSetting blockNew;
        final StringSetting seen;
        private String lastLogged;

        Bar(String name, Tabs tabs, BooleanSetting filter, StringSetting kept,
                BooleanSetting blockNew, StringSetting seen) {
            this.name = name;
            this.tabs = tabs;
            this.filter = filter;
            this.kept = kept;
            this.blockNew = blockNew;
            this.seen = seen;
        }

        List<?> filter(List<?> tabs) {
            try {
                if (tabs == null) return null;
                Set<String> seenBefore = this.tabs.observed(seen.get());
                Set<String> seenNow = observe(tabs, seenBefore);
                if (!filter.get()) {
                    log("observed", tabs, tabs);
                    return tabs;
                }
                Set<String> enabled = this.tabs.enabled(kept.get());
                boolean block = blockNew.get();
                CopyOnWriteArrayList<Object> left = new CopyOnWriteArrayList<>();
                for (Object tab : tabs) {
                    if (keeps(this.tabs.key(tagOf(tab)), enabled, seenBefore, seenNow, block)) left.add(tab);
                }
                // A home screen with no tab at all has nothing to show, so then they all stay.
                if (left.isEmpty()) {
                    log("nothing left, so all stay", tabs, tabs);
                    return tabs;
                }
                log("filtered", tabs, left);
                return left;
            } catch (Throwable failure) {
                Logger.printException(() -> "The " + name + " stay as PineDrama made them", failure);
                return tabs;
            }
        }

        private boolean keeps(String key, Set<String> enabled, Set<String> seenBefore,
                Set<String> seenNow, boolean block) {
            if (key == null) return !block;
            if (tabs.required(key) || enabled.contains(key)) return true;
            return !block && seenNow.contains(key) && !seenBefore.contains(key);
        }

        private Set<String> observe(List<?> tabs, Set<String> seenBefore) {
            LinkedHashSet<String> seenNow = new LinkedHashSet<>(seenBefore);
            LinkedHashSet<String> added = new LinkedHashSet<>();
            for (Object tab : tabs) {
                String key = this.tabs.key(tagOf(tab));
                if (key != null && seenNow.add(key)) added.add(key);
            }
            if (added.isEmpty()) return seenNow;
            seen.save(this.tabs.serialize(seenNow));

            // Bookkeeping on the reader's own list, paused or not: paused, get() would answer the
            // default list and an open door, and a tab HushPine has no name for would be saved over
            // the reader's list together with every tab it knows.
            if (!blockNew.savedValue()) {
                Set<String> enabled = this.tabs.enabled(kept.savedValue());
                if (enabled.addAll(added)) kept.save(this.tabs.serialize(enabled));
            }
            return seenNow;
        }

        private void log(String state, List<?> before, List<?> after) {
            if (!BaseSettings.DEBUG.get()) return;
            String line = state + " original=" + describe(before) + " filtered=" + describe(after);
            if (line.equals(lastLogged)) return;
            lastLogged = line;
            Logger.printDebug(() -> "The " + name + ": " + line);
        }

        private String describe(List<?> tabs) {
            StringBuilder text = new StringBuilder().append(tabs.size()).append('[');
            for (int i = 0; i < tabs.size(); i++) {
                if (i > 0) text.append(',');
                String tag = tagOf(tabs.get(i));
                text.append(tag == null ? "unknown" : tag);
                String key = this.tabs.key(tag);
                if (key != null) text.append('/').append(key);
            }
            return text.append(']').toString();
        }
    }

    private static final Bar TOP = new Bar("tabs above the feed", new Tabs() {
        @Override public String key(String tag) { return NavigationTabOptions.normalizeRuntimeTag(tag); }

        @Override public Set<String> enabled(String saved) { return NavigationTabOptions.parseEnabledKeys(saved); }

        @Override public Set<String> observed(String saved) { return NavigationTabOptions.parseObservedKeys(saved); }

        @Override public String serialize(Set<String> keys) { return NavigationTabOptions.serializeEnabledKeys(keys); }

        @Override public boolean required(String key) { return false; }
    }, Settings.FEED_NAVIGATION, Settings.FEED_NAVIGATION_TABS,
            Settings.FEED_NAVIGATION_BLOCK_NEW_TABS, Settings.FEED_NAVIGATION_OBSERVED_TABS);

    private static final Bar BOTTOM = new Bar("bottom tabs", new Tabs() {
        @Override public String key(String tag) { return BottomNavigationTabOptions.normalizeRuntimeTag(tag); }

        @Override public Set<String> enabled(String saved) { return BottomNavigationTabOptions.parseEnabledKeys(saved); }

        @Override public Set<String> observed(String saved) { return BottomNavigationTabOptions.parseObservedKeys(saved); }

        @Override public String serialize(Set<String> keys) { return BottomNavigationTabOptions.serializeEnabledKeys(keys); }

        @Override public boolean required(String key) { return BottomNavigationTabOptions.isRequiredKey(key); }
    }, Settings.BOTTOM_NAVIGATION, Settings.BOTTOM_NAVIGATION_TABS,
            Settings.BOTTOM_NAVIGATION_BLOCK_NEW_TABS, Settings.BOTTOM_NAVIGATION_OBSERVED_TABS);

    /** Whether the filter left one tab above the feed, whose name on its own says nothing. */
    private static volatile boolean loneTab;

    /** The strips of tab names PineDrama has made, and the ones put away here. */
    private static final Set<View> STRIPS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> HIDDEN_HERE = Collections.newSetFromMap(new WeakHashMap<>());

    private NavigationTabsFilter() {
    }

    /** The tabs above the feed, on every way out of PineDrama's own getter for them. */
    public static List<?> filterTopTabs(List<?> tabs) {
        List<?> left = TOP.filter(tabs);
        loneTab = left != null && left.size() == 1;
        for (View strip : strips()) strip.post(() -> updateStrip(strip));
        return left;
    }

    /** The tabs along the bottom, the same way. Home and Profile always stay. */
    public static List<?> filterBottomTabs(List<?> tabs) {
        return BOTTOM.filter(tabs);
    }

    /**
     * Injected where PineDrama finishes making the strip of tab names. Only the strip goes away:
     * the search button beside it stays, and the pager under it keeps swiping. The switch isn't one
     * that waits for a restart, so the strip is looked at again when the app comes back to the
     * front, which is how the reader returns from the settings.
     */
    public static void onTabStrip(View strip) {
        try {
            if (strip == null) return;
            synchronized (STRIPS) {
                if (!STRIPS.add(strip)) return;
            }
            strip.addOnLayoutChangeListener((view, left, top, right, bottom,
                    oldLeft, oldTop, oldRight, oldBottom) -> updateStrip(view));
            ViewTreeObserver.OnWindowFocusChangeListener onFocus = focused -> {
                if (focused) updateStrip(strip);
            };
            strip.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    view.getViewTreeObserver().addOnWindowFocusChangeListener(onFocus);
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    view.getViewTreeObserver().removeOnWindowFocusChangeListener(onFocus);
                }
            });
            if (strip.isAttachedToWindow()) {
                strip.getViewTreeObserver().addOnWindowFocusChangeListener(onFocus);
            }
            strip.post(() -> updateStrip(strip));
        } catch (Throwable failure) {
            Logger.printException(() -> "The tab names above the feed stay as PineDrama made them", failure);
        }
    }

    static boolean hidesStrip() {
        return Settings.HIDE_FEED_TAB_STRIP.get() || (Settings.FEED_NAVIGATION.get() && loneTab);
    }

    /** Puts the strip away or back. A strip PineDrama hid itself is left alone. */
    private static void updateStrip(View strip) {
        if (hidesStrip()) {
            if (strip.getVisibility() != View.GONE) {
                strip.setVisibility(View.GONE);
                HIDDEN_HERE.add(strip);
            }
        } else if (HIDDEN_HERE.remove(strip)) {
            strip.setVisibility(View.VISIBLE);
        }
    }

    private static View[] strips() {
        synchronized (STRIPS) {
            return STRIPS.toArray(new View[0]);
        }
    }

    static void resetForTests() {
        loneTab = false;
        synchronized (STRIPS) {
            STRIPS.clear();
        }
        HIDDEN_HERE.clear();
    }

    private static String tagOf(Object tab) {
        if (tab == null) return null;
        Object tag = Reflect.invoke(tab, "tag");
        return tag instanceof String ? (String) tag : null;
    }
}
