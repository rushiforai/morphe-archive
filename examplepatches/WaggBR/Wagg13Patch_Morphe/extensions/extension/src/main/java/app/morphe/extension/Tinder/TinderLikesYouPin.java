package app.morphe.extension.tinder.patches;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Fixa o card "Likes you" (item sintético de id {@code "recently-active-id"})
 * no topo da seção da qual ele faz parte, preservando a ordem dos demais.
 *
 * <p>O item é reconhecido por reflexão: objeto com campo `a` cujo próprio
 * campo `a` (String) é `"recently-active-id"` — sem depender de nomes R8.
 * Qualquer erro devolve a lista original, intocada.
 */
public final class TinderLikesYouPin {

    private static final String SYNTHETIC_ID = "recently-active-id";

    private TinderLikesYouPin() {
    }

    public static ArrayList sortLikesYouFirst(ArrayList list) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        try {
            ArrayList pinned = new ArrayList(list.size());
            ArrayList rest = new ArrayList(list.size());
            for (Object item : list) {
                if (isSyntheticLikesYou(item)) {
                    pinned.add(item);
                } else {
                    rest.add(item);
                }
            }
            if (pinned.isEmpty() || pinned.size() == list.size()) {
                return list;
            }
            pinned.addAll(rest);
            return pinned;
        } catch (Throwable ignored) {
            return list;
        }
    }

    private static boolean isSyntheticLikesYou(Object item) {
        if (item == null) {
            return false;
        }
        try {
            Field a = item.getClass().getField("a");
            a.setAccessible(true);
            Object inner = a.get(item);
            if (inner == null) {
                return false;
            }
            Field idField = inner.getClass().getField("a");
            idField.setAccessible(true);
            Object id = idField.get(inner);
            return SYNTHETIC_ID.equals(id);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
