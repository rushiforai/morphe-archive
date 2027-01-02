package app.nogoogle.gboard;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Touch and hold on a currency key also offers the currencies of the other installed keyboards, each once (No-Google
 * settings → Keyboard), patched in by the "Currencies of your other keyboards" patch.
 *
 * <p>Gboard describes a key with a SoftKeyDef: a list of ActionDefs (press, long press), each with a list of key datas
 * (what it types) and a list of labels. Only SoftKeyDef and ActionDef keep their names, so the rest is found by type.
 */
@SuppressWarnings("unused")
public final class Currencies {
    private static final String TAG = "NoGoogleCurrencies";
    private static final String DOLLAR = "$";
    /** Currency, then the languages whose keyboard has it on its currency key, from Gboard's own layouts. Others: $. */
    private static final String[] KEYBOARDS = {
            "\u00A3", "cy|en-GB|gd-GB|gv|kw-GB|sco-GB", // £
            "\u00A5", "adx-CN|cdo-CN|hak-CN|hea-CN|hmn|hni-CN|ium-CN|ja-JP|khg-CN|lhu-CN|mmr-CN|mnp-CN|mww-CN|tdd-CN|zyb-CN|zyj-CN", // ¥
            "\u0192", "pap-AW", // ƒ
            "\u058F", "hy-AM", // ֏
            "\u060B", "haz-AF|prs-AF|ps|psh-AF|psi-AF", // ؋
            "\u0930\u0941\u002E", "dty-NP|gvr-NP|lif|mag-NP|ne-NP|new-NP|taj-NP|xsr-NP", // रु.
            "\u09F3", "bn-BD|ccp-BD|ctg-BD|rkt-Beng|syl-Beng|syl-Latn|syl-Sylo", // ৳
            "\u0DBB\u0DD4", "si-LK", // රු
            "\u0E3F", "kxm-TH|mfa-TH|nod-Thai|sou-TH|th|tts-TH", // ฿
            "\u17DB", "cja|km-KH", // ៛
            "\u20A6", "anw-NG|bin-NG|bom-NG|efi-NG|en-NG|fuv-NG|ha|ibb-NG|ig|igb-NG|igl-NG|ijc-NG|iso-NG|kr-NG|nup-NG|pcm-NG|tiv-NG|yo", // ₦
            "\u20A9", "ko", // ₩
            "\u20AA", "iw|lad-IL|ydd-IL", // ₪
            "\u20AB", "blt|cjm|mtq-VN|nut-VN|tyz-VN|vi", // ₫
            "\u20AC", "act-NL|an-ES|ast-ES|bar-AT|br-FR|ca|cnr-Cyrl-ME|cnr-Latn-ME|co|de|de-AT|de-BE|de-LU|drt-NL|dsb-DE|egl-IT|el|el-CY|es-ES|et-EE|eu-ES|ext-ES|fi|fr|fr-BE|fur-IT|fy|ga|gcf-GP|gcr-GF|gl-ES|gos-NL|hsb-DE|it|ksh-DE|la|lb|li-NL|lij-IT|liv-LV|lld-IT|lmo-IT|lt|ltg-LV|lv|mt|nap-IT|nds-DE|nl|nl-BE|nrf|nrf-x-gallo|oc-FR|pcd-BE|pfl-DE|pms-IT|pnt-GR|pt-PT|qaa-x-alsatian|rcf-RE|sc-IT|scn-IT|sdc-IT|sgs-LT|sk|sl|sv-FI|sxu-DE|twd-NL|vec-IT|vel-NL|vls-BE|vmf-DE|vro-EE|wa-BE|zea-NL", // €
            "\u20AD", "kjg-LA|lo-LA", // ₭
            "\u20AE", "bxm-MN|mn-MN", // ₮
            "\u20B1", "bcl-PH|bku-PH|bpr-PH|bto-PH|cbk-PH|ceb|cps-PH|cyo-PH|en-PH|fil-Tglg|hil-PH|hnn-PH|ilo-PH|itv-PH|kne-PH|krj-PH|mdh-PH|mrw-PH|pag-PH|pam-PH|tbw-PH|tl|tsg-PH|war", // ₱
            "\u20B2", "gn", // ₲
            "\u20B4", "rue-UA|uk", // ₴
            "\u20B5", "abr-GH|ada-GH|ak-GH|ak-x-akuapem|ak-x-asante|dag-GH|dga-GH|ee|gpe-GH|gur-GH|ha-GH|xon-GH", // ₵
            "\u20B8", "kk", // ₸
            "\u20B9", "doi-Latn|doi-Deva|doi-Arab|ks-Latn|ks-Deva|ks-Arab|pa-PK|pa-Guru|pa-Latn|sd|ahr-IN|anp-IN|as|awa-IN|bfy-IN|bfz-IN|bgc-IN|bgq-IN|bhb-Deva|bhb-Gujr|bho-IN|bjj-IN|bn-IN|bn-Latn|bns-IN|bpy-IN|brx-Beng|brx-Deva|brx-Latn|dcc-IN|dhd-IN|en-IN|gbm-IN|gdx-IN|gju-Deva|gno|grt|gu|gu-Latn|hi|hi-Latn|hlb-IN|hlb-Orya|hne-IN|hoj-IN|kfq-IN|kfr-IN|kfy-IN|kha-IN|kn-IN|kn-Latn|knn-IN|kok-Deva|kok-Knda|kok-Latn|kru|kxu-IN|kxv-Deva-IN|kxv-Latn-IN|kxv-Orya-IN|kxv-Telu-IN|lep|lmn-Deva|lmn-Knda|lmn-Telu|lus-IN|mag-IN|mai|mai-Latn|mjl-IN|ml-IN|ml-Latn|mni-Beng|mni-Latn|mni-Mtei|mr-IN|mr-Latn|mtr-IN|mup-IN|ne-IN|ne-Latn|noe-IN|or|or-Latn|rkt-IN|rwr-IN|sa|sa-Latn|sat-Beng|sat-Deva|sat-Latn|sat-Olck|saz-IN|sck-IN|sgj-IN|sjp-IN|swv-IN|tcy-IN|te-IN|te-Latn|trp|unr|ur-IN|ur-Latn|vah|vas|wbr-IN|wry-IN|xnr-IN|ta-IN|ta-Latn", // ₹
            "\u20BA", "bgx-TR|diq-TR|kiu-TR|tr|tr-CY", // ₺
            "\u20BC", "az-AZ|lez-AZ|tly-AZ", // ₼
            "\u20BD", "ady-RU|av-RU|az-RU|ba|bxr-RU|ce-RU|cu-RU|cv-RU|dar-RU|inh-RU|kbd-RU|koi-RU|krc-RU|krl-RU|kum-RU|kv-RU|lbe-RU|lez-RU|mdf-RU|mhr-RU|mrj-RU|myv-RU|olo-RU|os-RU|ru-RU|sah-RU|sty-RU|tab-RU|tly-RU|tyv-RU|udm-RU|vep-RU|xal-RU|xdq-RU|yrk-RU", // ₽
            "\u20BE", "ka|xmf-GE", // ₾
            "\uFDFC", "ar-SA|ar-OM|ar-YE|az-IR|bqi-IR|fa|fay-IR|gdq-YE|glk-IR|hac-IR|kmz-Arab|kmz-Latn|ku-IR|lki-IR|lrc-IR|lrl-IR|luz-IR|mzn-IR|qxq-IR|sdh-IR|tks-IR|tly-IR", // ﷼
            DOLLAR, "de-CH|fr-002|fr-CA|ab-GE|uum-GE|bal-PK|bcc-PK|bft-PK|bgn-PK|bgp-Arab|bgq-PK|gjk-PK|gju-PK|gwc-PK|hnd-PK|hno-PK|khw|kvx-PK|mki-PK|mve-PK|mvy-PK|phr-PK|plk-PK|scl-PK|skr|trw|ur-PK|wne-PK|be-BY|ji|ru-BY|ru-KG|ff-Adlm|ff-Latn",
    };

    private static Map<String, String> byLanguage;
    private static List<String> languages = new ArrayList<>();
    private static List<String> installed = new ArrayList<>();
    private static boolean failed;
    /** What a key was replaced with: Gboard compares keys by identity, so the same key gets the same answer. */
    private static final Map<Object, Object[]> DONE = new WeakHashMap<>(); // key -> {currencies, new key}

    private Currencies() {
    }

    /** True when the patch was applied: the patch makes this return true. */
    public static boolean patched() {
        return false;
    }

    /** Patched in where a key's view gets its key. */
    public static Object key(Object key) {
        if (key == null || failed || !NoGoogleSettings.bool(NoGoogleSettings.OTHER_CURRENCIES)) return key;
        try {
            Object[] actions = find(key, "PRESS", "LONG_PRESS");
            if (actions == null) return key;
            String own = text(actions[0]);
            if (!currency(own)) return key;
            List<String> wanted = installed();
            synchronized (DONE) {
                Object[] done = DONE.get(key);
                if (done != null && wanted.equals(done[0])) return done[1] == null ? key : done[1];
                Object replaced = add(key, actions[1], own, wanted);
                DONE.put(key, new Object[]{wanted, replaced});
                return replaced == null ? key : replaced;
            }
        } catch (Throwable t) {
            failed = true; // another Gboard version: leave the keys as they are
            Log.w(TAG, "currency keys stay as they are", t);
            return key;
        }
    }

    /** The key with the missing currencies first in its long press, or null when nothing changes. */
    static Object add(Object key, Object longPress, String own, List<String> wanted) throws Exception {
        Field datasField = listOf(longPress, false);
        Field labelsField = listOf(longPress, true);
        if (datasField == null || labelsField == null) return null;
        List<?> datas = (List<?>) datasField.get(longPress);
        List<?> labels = (List<?>) labelsField.get(longPress);
        if (labels.size() != datas.size()) return null;

        Set<String> there = new LinkedHashSet<>();
        for (Object data : datas) there.add(dataText(data));
        there.remove(null);
        List<Object> newDatas = new ArrayList<>();
        List<Object> newLabels = new ArrayList<>();
        for (String symbol : wanted) {
            if (symbol.equals(own) || there.contains(symbol)) continue;
            newDatas.add(copy(datas.get(0), textField(datas.get(0)), symbol));
            newLabels.add(symbol);
        }
        Set<String> shown = new LinkedHashSet<>();
        shown.add(own);
        boolean doubles = false;
        for (int i = 0; i < datas.size(); i++) { // Gboard's own, each once
            String symbol = dataText(datas.get(i));
            if (symbol != null && !shown.add(symbol)) {
                doubles = true;
                continue;
            }
            newDatas.add(datas.get(i));
            newLabels.add(labels.get(i));
        }
        if (newDatas.size() == datas.size() && !doubles) return null;

        Object action = copy(longPress, datasField, list(datas, newDatas));
        labelsField.set(action, list(labels, newLabels));
        for (Field f : fields(longPress.getClass())) { // the entries' icons: none
            if (f.getType() == int[].class) f.set(action, new int[newDatas.size()]);
        }
        Field actionsField = actions(key);
        List<Object> actions = new ArrayList<>((List<?>) actionsField.get(key));
        actions.set(actions.indexOf(longPress), action);
        return copy(key, actionsField, list(actionsField.get(key), actions));
    }

    // Languages

    private static synchronized List<String> installed() {
        List<String> now = KeyboardExtras.languages();
        if (!now.equals(languages)) {
            languages = now;
            installed = currencies(now);
        }
        return installed;
    }

    /** The currencies of these languages' keyboards, each once. */
    static List<String> currencies(List<String> languageTags) {
        Set<String> found = new LinkedHashSet<>();
        for (String tag : languageTags) if (!tag.isEmpty()) found.add(currencyOf(tag));
        return new ArrayList<>(found);
    }

    static synchronized String currencyOf(String languageTag) {
        if (byLanguage == null) {
            byLanguage = new HashMap<>();
            for (int i = 0; i < KEYBOARDS.length; i += 2) {
                for (String language : KEYBOARDS[i + 1].split("\\|")) byLanguage.put(normal(language), KEYBOARDS[i]);
            }
        }
        // en-GB, then en; ar-x-levant, then ar
        for (String tag = normal(languageTag); !tag.isEmpty(); ) {
            String symbol = byLanguage.get(tag);
            if (symbol != null) return symbol;
            int cut = tag.lastIndexOf('-');
            tag = cut < 0 ? "" : tag.substring(0, cut);
        }
        return DOLLAR;
    }

    /** Hebrew, Yiddish and Indonesian have an old and a new code. */
    private static String normal(String tag) {
        String t = tag.toLowerCase(Locale.ROOT);
        int end = t.indexOf('-');
        String language = end < 0 ? t : t.substring(0, end);
        String rest = end < 0 ? "" : t.substring(end);
        switch (language) {
            case "iw":
                return "he" + rest;
            case "ji":
                return "yi" + rest;
            case "in":
                return "id" + rest;
            default:
                return t;
        }
    }

    /** One currency sign, or one of the two that are written with letters (Nepal's and Sri Lanka's rupee). */
    static boolean currency(String text) {
        if (text == null || text.isEmpty() || text.length() > 3) return false;
        if (text.length() == 1) {
            char c = text.charAt(0);
            return Character.getType(c) == Character.CURRENCY_SYMBOL || c == '\u0192';
        }
        return text.equals("\u0930\u0941.") || text.equals("\u0DBB\u0DD4");
    }

    // Gboard's key classes

    /** The key's actions with these names, or null if one is missing. */
    private static Object[] find(Object key, String... names) throws Exception {
        Field field = actions(key);
        if (field == null) return null;
        Object[] found = new Object[names.length];
        for (Object action : (List<?>) field.get(key)) {
            Enum<?> kind = null;
            for (Field f : fields(action.getClass())) if (f.getType().isEnum()) kind = (Enum<?>) f.get(action);
            for (int i = 0; i < names.length; i++) if (kind != null && kind.name().equals(names[i])) found[i] = action;
        }
        for (Object action : found) if (action == null) return null;
        return found;
    }

    /** The key's list of ActionDefs. */
    private static Field actions(Object key) throws Exception {
        for (Field f : fields(key.getClass())) {
            if (!List.class.isAssignableFrom(f.getType())) continue;
            List<?> list = (List<?>) f.get(key);
            if (list != null && !list.isEmpty() && list.get(0).getClass().getSimpleName().equals("ActionDef")) return f;
        }
        return null;
    }

    /** An action's list of labels (texts) or of key datas; null while it is empty. */
    private static Field listOf(Object action, boolean texts) throws Exception {
        for (Field f : fields(action.getClass())) {
            if (!List.class.isAssignableFrom(f.getType())) continue;
            List<?> list = (List<?>) f.get(action);
            if (list != null && !list.isEmpty() && list.get(0) instanceof CharSequence == texts) return f;
        }
        return null;
    }

    /** What an action with one key data types. */
    private static String text(Object action) throws Exception {
        Field datas = listOf(action, false);
        if (datas == null) return null;
        List<?> list = (List<?>) datas.get(action);
        return list.size() == 1 ? dataText(list.get(0)) : null;
    }

    private static String dataText(Object data) throws Exception {
        Field f = textField(data);
        return f == null ? null : String.valueOf(f.get(data));
    }

    private static Field textField(Object data) throws Exception {
        for (Field f : fields(data.getClass())) {
            if (f.getType() == Object.class && f.get(data) instanceof CharSequence) return f;
        }
        return null;
    }

    private static final Map<Class<?>, Field[]> FIELDS = new HashMap<>();

    /** A class's own instance fields. */
    private static synchronized Field[] fields(Class<?> c) {
        Field[] fields = FIELDS.get(c);
        if (fields == null) {
            List<Field> list = new ArrayList<>();
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                list.add(f);
            }
            fields = list.toArray(new Field[0]);
            FIELDS.put(c, fields);
        }
        return fields;
    }

    /** A copy of a key, an action or a key data with one field changed. */
    private static Object copy(Object from, Field changed, Object value) throws Exception {
        Constructor<?> best = null;
        Object[] with = null;
        for (Constructor<?> c : from.getClass().getDeclaredConstructors()) {
            if (best != null && c.getParameterCount() >= best.getParameterCount()) continue;
            Object[] arguments = arguments(c.getParameterTypes(), from);
            if (arguments == null) continue;
            best = c;
            with = arguments;
        }
        if (best == null) throw new NoSuchMethodException(from.getClass().getName());
        best.setAccessible(true);
        Object copy = best.newInstance(with);
        for (Field f : fields(from.getClass())) {
            // An int that isn't final keeps the hash code once it was asked for: the copy makes its own.
            boolean hash = f.getType() == int.class && !Modifier.isFinal(f.getModifiers());
            if (hash) f.setInt(copy, Integer.MAX_VALUE);
            else f.set(copy, f.equals(changed) ? value : f.get(from));
        }
        return copy;
    }

    /** Something of the right type for each parameter (every field is set afterwards), or null. */
    private static Object[] arguments(Class<?>[] types, Object from) throws Exception {
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            boolean found = false;
            for (Field f : fields(from.getClass())) {
                if (f.getType() != types[i]) continue;
                arguments[i] = f.get(from);
                found = true;
                if (arguments[i] != null) break;
            }
            if (!found) return null;
        }
        return arguments;
    }

    /** Gboard's kind of list (Guava's ImmutableList), as {@code like} is one. */
    private static Object list(Object like, List<Object> content) throws Exception {
        for (Class<?> c = like.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 1) continue;
                if (m.getParameterTypes()[0] != Collection.class || !m.getReturnType().isInstance(like)) continue;
                m.setAccessible(true);
                return m.invoke(null, content);
            }
        }
        throw new NoSuchMethodException("list of " + like.getClass().getName());
    }
}
