package app.morphe.extension.pinterest;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Remove pins de anúncio da lista recém-desserializada.
 *
 * Em vez de depender dos nomes ofuscados dos getters, lê direto os campos do modelo do Pin
 * pela anotação do Gson (@SerializedName("is_promoted") etc.), que o app precisa manter em
 * tempo de execução. Qualquer falha deixa a lista intacta (nunca quebra o app).
 */
public final class RemovePromoted {
    private RemovePromoted() {}

    /** Campos booleanos que, se verdadeiros, indicam que o pin é anúncio. */
    private static final Set<String> FLAG_NAMES = new HashSet<>(Arrays.asList(
            "is_promoted",
            "is_promoted_pin",
            "is_promoted_carousel_pin",
            "is_promoted_video",
            "is_downstream_promotion",
            "is_third_party_ad",
            "promoted_is_catalog_carousel_ad",
            "promoted_is_lead_ad",
            "promoted_is_quiz",
            "promoted_is_showcase"));

    /** Campo de objeto: se não for nulo, o pin é anúncio. */
    private static final String AD_DATA = "ad_data";

    private static final class Fields {
        final List<Field> flags = new ArrayList<>();
        Field adData;
        boolean any() { return adData != null || !flags.isEmpty(); }
    }

    private static final Map<Class<?>, Fields> CACHE = new HashMap<>();

    /** Chamado logo antes do return do desserializador. Remove os anúncios da lista. */
    public static void filter(List<?> pins) {
        try {
            if (pins == null || pins.isEmpty()) return;
            Iterator<?> it = pins.iterator();
            while (it.hasNext()) {
                Object pin = it.next();
                if (pin != null && isAd(pin)) it.remove();
            }
        } catch (Throwable ignored) {
            // Melhor mostrar um anúncio do que quebrar o feed.
        }
    }

    static boolean isAd(Object pin) {
        try {
            Fields f = fieldsOf(pin.getClass());
            if (!f.any()) return false;
            for (Field flag : f.flags) {
                Object v = flag.get(pin);
                if (Boolean.TRUE.equals(v)) return true;
            }
            return f.adData != null && f.adData.get(pin) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static synchronized Fields fieldsOf(Class<?> c) {
        Fields cached = CACHE.get(c);
        if (cached != null) return cached;
        Fields out = new Fields();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field field : k.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                String json = serializedName(field);
                if (json == null) continue;
                Class<?> t = field.getType();
                if (FLAG_NAMES.contains(json) && (t == Boolean.class || t == boolean.class)) {
                    field.setAccessible(true);
                    out.flags.add(field);
                } else if (AD_DATA.equals(json) && !t.isPrimitive()) {
                    field.setAccessible(true);
                    out.adData = field;
                }
            }
        }
        CACHE.put(c, out);
        return out;
    }

    /** Lê value() de qualquer anotação do campo (a do Gson é renomeada pelo R8). */
    private static String serializedName(Field field) {
        for (Annotation a : field.getAnnotations()) {
            try {
                Method m = a.annotationType().getMethod("value");
                m.setAccessible(true);
                if (m.getReturnType() == String.class) return (String) m.invoke(a);
            } catch (Throwable ignored) {
                // anotação sem value(): ignora
            }
        }
        return null;
    }
}
