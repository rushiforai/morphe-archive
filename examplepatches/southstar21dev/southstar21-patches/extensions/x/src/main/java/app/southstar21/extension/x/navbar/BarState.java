package app.southstar21.extension.x.navbar;

import java.util.List;

import kotlin.jvm.functions.Function1;

/** X's bar at one moment: everything ours shows and does. */
final class BarState {
    final List<XTab> tabs;
    /** X's selected tab. */
    final Object selected;
    /** X's recordings of the page, or null where it makes none (Grok's page). */
    final Object haze;
    final boolean light;
    final int ink, background, accent;
    final Function1<Object, ?> click, longPress;
    /** What X draws on top of its tabs, a composable: the line about a post being sent. */
    final Object above;

    BarState(List<XTab> tabs, Object selected, Object haze, boolean light, int ink, int background, int accent,
             Function1<Object, ?> click, Function1<Object, ?> longPress, Object above) {
        this.tabs = tabs;
        this.selected = selected;
        this.haze = haze;
        this.light = light;
        this.ink = ink;
        this.background = background;
        this.accent = accent;
        this.click = click;
        this.longPress = longPress;
        this.above = above;
    }

    BarState with(List<XTab> tabs) {
        return new BarState(tabs, selected, haze, light, ink, background, accent, click, longPress, above);
    }

    /** What the log line is about: the same line isn't written twice. */
    String summary() {
        return "tabs " + tabs + ", selected " + selected + ", " + (light ? "light" : "dark") // i18n: skip
                + ", page " + (haze == null ? "not recorded" : "recorded"); // i18n: skip
    }
}
