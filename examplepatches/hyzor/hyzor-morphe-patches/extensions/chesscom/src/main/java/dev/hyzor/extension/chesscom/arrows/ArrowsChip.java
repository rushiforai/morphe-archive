/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.extension.chesscom.arrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import dev.hyzor.extension.chesscom.Utils;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/**
 * Game Review's own bottom bar draws a list of actions, so Arrows and Clear go in as two more of
 * them instead of floating over the board.
 */
public final class ArrowsChip {
    private static boolean logged;

    private ArrowsChip() {}

    /**
     * Adds Arrows and Clear to the action list the review's own bottom bar draws, so they look like
     * the app's buttons. Clear only joins the list while drawing is on, so the bar saves its space
     * the rest of the time. The patch sets the action class name in actionType().
     */
    @SuppressWarnings("unchecked")
    public static void addActions(Object actions) {
        if (!Arrows.reviewsEnabled()) return;
        try {
            Field field = null;
            for (Field candidate : actions.getClass().getDeclaredFields()) {
                if (List.class.isAssignableFrom(candidate.getType())) field = candidate;
            }
            if (field == null) throw new IllegalStateException("No actions in " + actions.getClass().getName());
            field.setAccessible(true);
            Object value = field.get(actions);
            if (!(value instanceof List)) return;
            // A single-action state keeps a Collections.singletonList here, which cannot grow.
            List<Object> list;
            if (value instanceof ArrayList) {
                list = (List<Object>) value;
            } else {
                list = new ArrayList<>((List<Object>) value);
                field.set(actions, list);
            }
            if (list.isEmpty()) return;
            // Reading our state here makes the bar redraw this list when drawing starts or stops.
            // The list is rebuilt from the app's own actions, so Clear is usually not there yet:
            // removing it must not stop Arrows from being added.
            boolean drawing = ArrowsBar.reviewsDrawing();
            if (!logged) {
                logged = true;
                Utils.log("Arrows review bar: actions " + list.size() + ", drawing " + drawing);
            }
            if (!drawing) removeAction(list, ArrowsBar.clearLabel());

            Class<?> type = Class.forName(actionType());
            // The bar wraps every action in a one-field class before it draws it; ours have to be
            // wrapped the same way or the bar's cast fails.
            Object first = list.get(0);
            boolean direct = type.isInstance(first);
            Constructor<?> wrapper = null;
            if (!direct) {
                for (Constructor<?> candidate : first.getClass().getConstructors()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (parameters.length == 1 && parameters[0].isAssignableFrom(type)) wrapper = candidate;
                }
                if (wrapper == null) return;
            }
            if (!hasAction(list, ArrowsBar.arrowsLabel())) {
                add(list, action(type, ArrowsBar.arrowsLabel(), ArrowsBar.arrowsIcon(), ArrowsBar.onArrows()),
                    direct, wrapper);
            }
            if (drawing && !hasAction(list, ArrowsBar.clearLabel())) {
                add(list, action(type, ArrowsBar.clearLabel(), ArrowsBar.clearIcon(), ArrowsBar.onClear()),
                    direct, wrapper);
            }
        } catch (Throwable throwable) {
            Utils.logError("Arrows review bar", throwable);
        }
    }

    private static void add(List<Object> list, Object action, boolean direct, Constructor<?> wrapper) throws Exception {
        list.add(direct ? action : wrapper.newInstance(action));
    }

    /** Removes the action with this label; true when one was there. */
    private static boolean removeAction(List<Object> actions, String label) {
        for (Iterator<Object> iterator = actions.iterator(); iterator.hasNext(); ) {
            if (label.equals(labelOf(iterator.next()))) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    private static Object action(Class<?> type, String label, int icon, Function0<?> onClick) throws Exception {
        Constructor<?> constructor = type.getConstructor(
            String.class, Integer.class, Function0.class, Function1.class,
            boolean.class, boolean.class, int.class);
        return constructor.newInstance(label, Integer.valueOf(icon), onClick, null, true, false, 0x78);
    }

    /** The bar action class, set by the patch. */
    private static String actionType() {
        return "";
    }

    /** The label of a bar action: its only String field, or the one of the action it wraps. */
    private static String labelOf(Object action) {
        String label = stringField(action);
        if (label != null) return label;
        for (Field field : action.getClass().getDeclaredFields()) {
            if (field.getType().isPrimitive() || field.getType() == String.class) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(action);
                if (value != null) {
                    label = stringField(value);
                    if (label != null) return label;
                }
            } catch (Throwable ignored) {
                // Not readable; keep looking.
            }
        }
        return null;
    }

    /** A class's only String field. */
    private static String stringField(Object action) {
        for (Field field : action.getClass().getDeclaredFields()) {
            if (field.getType() != String.class) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(action);
                if (value instanceof String) return (String) value;
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean hasAction(List<Object> actions, String label) {
        for (Object action : actions) {
            if (label.equals(labelOf(action))) return true;
        }
        return false;
    }
}
