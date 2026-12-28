package app.schweizerle.extension.beeper.settings;

import java.util.List;

import app.schweizerle.extension.beeper.DayPill;
import app.schweizerle.extension.beeper.InboxFinish;
import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.MenuSurface;
import app.schweizerle.extension.beeper.Optics;
import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.ScenePainter;
import app.schweizerle.extension.beeper.Surfaces;
import app.schweizerle.extension.beeper.settings.Variants.Variant;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Which cards and controls a part of Beeper has, and which of them only matter for fine tuning. */
final class PartOptions {
    private PartOptions() {
    }

    /** The cards at the top of a part, or null if it only has choices. */
    static List<Variant> cards(Tool part) {
        switch (part) {
            case INBOX_SCENE:
                return Variants.INBOX_SCENES;
            case HEADER:
                return Variants.HEADERS;
            case ROWS:
                return Variants.ROWS;
            case DECOR:
                return Variants.DECORS;
            case CHAT_SCENE:
                return Variants.CHAT_SCENES;
            case BUBBLES:
                return Variants.GLASS;
            case MOMENTS:
                return Variants.DATES;
            case TILES:
                return Variants.TILES;
            case POPUP:
                return Variants.POPUPS;
            default:
                return null;
        }
    }

    /** What the list of a screen says about a part: its choice, or what can be found there. */
    static String summary(Tool part, Draft d) {
        List<Variant> cards = cards(part);
        return cards == null ? "Tippen, Antworten, Sprache" : Variants.selected(cards, d).label;
    }

    static String hint(Tool part, Draft d) {
        List<Variant> cards = cards(part);
        return cards == null ? "Probier es in der Vorschau aus: Reaktion oder Sprachnachricht antippen, "
                + "die Nachricht nach rechts ziehen." : Variants.selected(cards, d).hint;
    }

    static boolean needsShaders(Tool part) {
        return part == Tool.INBOX_SCENE || part == Tool.HEADER || part == Tool.DECOR || part == Tool.CHAT_SCENE
                || part == Tool.DETAILS || part == Tool.MOMENTS;
    }

    /** What everyone may want to change. */
    static void basics(Controls c, Tool part, Draft d) {
        switch (part) {
            case ROWS:
                c.choice("Messenger-Logo", Variants.LOGOS);
                break;
            case DECOR:
                if (GLASS_BARS.get(d) && InboxFinish.animated(INBOX_FINISH.get(d))) c.add(PARTICLES);
                break;
            case BUBBLES:
                c.choice("Deine Farbe", Variants.TINTS);
                break;
            case DETAILS:
                c.choice("Reaktionen", Variants.REACTION_CHIPS);
                c.choice("Tippen", Variants.TYPING_SIGNS);
                c.choice("Antworten", Variants.REPLY_LINES);
                c.choice("Sprache", Variants.VOICE_BARS);
                break;
            default:
                break;
        }
    }

    /** Strengths and special cases. They stay folded away until somebody asks for them. */
    static void fine(Controls c, Tool part, Draft d) {
        switch (part) {
            case INBOX_SCENE:
                if (Landscape.isPrint(StageArt.scene(d, Tool.Screen.INBOX))) c.add(LIST_OPACITY, GRAIN);
                else if (StageArt.scene(d, Tool.Screen.INBOX) != null) c.add(LIST_OPACITY);
                break;
            case HEADER:
                if (hasHeaderLight(d)) c.add(HEADER_LIGHT, HEADER_REACH);
                break;
            case ROWS:
                if (!RowGlass.LIST_OFF.equals(LIST_STYLE.get(d))) c.add(PROFILE_MIX, LIST_TINT);
                break;
            case DECOR:
                decor(c, d);
                break;
            case CHAT_SCENE:
                chatScene(c, StageArt.scene(d, Tool.Screen.CHAT));
                break;
            case BUBBLES:
                if (!StageArt.glass(d)) c.add(CORNER_SCALE);
                else if (Optics.CLEAR.equals(FINISH.get(d))) c.add(OWN_BUBBLE_OPACITY, SURFACE_OPACITY, CORNER_SCALE);
                else c.add(DEPTH, CORNER_SCALE, OWN_BUBBLE_OPACITY, SURFACE_OPACITY);
                break;
            case MOMENTS:
                if (!DayPill.ORIGINAL.equals(DAY_STYLE.get(d))) c.add(DAY_TICK);
                break;
            case DETAILS:
                c.add(LINKS, VEIL, REPLY);
                break;
            case TILES:
                if (!MenuSurface.ORIGINAL.equals(Options.TILES.get(d))) c.add(MENU_TINT);
                break;
            case POPUP:
                if (!MenuSurface.ORIGINAL.equals(Options.POPUP.get(d))) c.add(MENU_TINT);
                break;
            default:
                break;
        }
    }

    /** The header can wear a decor of its own, unless Beeper's own surface covers it. */
    static boolean hasHeaderDecor(Tool part, Draft d) {
        return part == Tool.HEADER && GLASS_BARS.get(d);
    }

    private static boolean hasHeaderLight(Draft d) {
        String style = BAR_STYLE.get(d);
        return GLASS_BARS.get(d) && (Surfaces.BARS_CONTACT.equals(style) || Surfaces.BARS_MIST.equals(style)
                || Surfaces.BARS_FADE.equals(style));
    }

    private static void decor(Controls c, Draft d) {
        String finish = INBOX_FINISH.get(d);
        if (InboxFinish.NONE.equals(finish) || !GLASS_BARS.get(d)) return;
        if (InboxFinish.animated(finish) && PARTICLES.get(d)) c.add(INBOX_DETAIL, DENSITY, FORCE);
        else c.add(INBOX_DETAIL);
    }

    private static void chatScene(Controls c, String scene) {
        if (scene == null) return;
        if (ScenePainter.PHOTO.equals(scene)) c.add(BLUR, STRENGTH, BRIGHTNESS, SATURATION);
        else if (ScenePainter.RAIN.equals(scene)) c.add(STRENGTH, BRIGHTNESS, SATURATION);
        else if (Landscape.isPrint(scene)) c.add(PRINT_OPACITY, GRAIN);
        else c.add(PRINT_OPACITY);
        c.choice("Wellen", Variants.RIPPLES);
        c.add(DRIFT);
    }
}
