package app.sledgesune.extension.pixiv;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Turns works from pixiv.net into the app's own work objects, so pixiv's thumbnail view (heart, page count, ugoira
 * mark, mutes, AI badge) and its long-press menu can show them. The app's data model keeps its field names in every
 * release and they match the app API's JSON names, so it is filled by name; pixiv's own converter does the rest.
 */
final class NativeWork {
    private static final String MODEL = "jp.pxv.android.data.common.remote.dto.PixivIllustApiModel";
    private static final String THUMBNAIL = "jp.pxv.android.feature.commonlist.view.ThumbnailView";
    private static final String HOLDER =
            "jp.pxv.android.feature.commonlist.recyclerview.baserecycler.IllustItemViewHolder";

    private static Object converter;
    private static Method convert;

    private NativeWork() {
    }

    /** Class name of pixiv's PixivIllustApiModel converter; the patch fills this in. */
    static String converterName() {
        return "";
    }

    /** Builds the app's work object from app-API JSON. */
    static synchronized Object create(JSONObject illust) throws Exception {
        Class<?> model = Class.forName(MODEL);
        if (convert == null) {
            Class<?> type = Class.forName(converterName());
            for (Method m : type.getDeclaredMethods()) {
                if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == model) {
                    m.setAccessible(true);
                    converter = blank(type);
                    convert = m;
                }
            }
        }
        return convert.invoke(converter, fill(model, illust));
    }

    /** pixiv.net's thumbnail JSON in the app API's shape. */
    static JSONObject fromWeb(JSONObject web, String thumb) throws Exception {
        JSONArray tags = new JSONArray();
        JSONArray names = web.optJSONArray("tags");
        for (int i = 0; names != null && i < names.length(); i++) {
            tags.put(new JSONObject().put("name", names.optString(i)));
        }
        int type = web.optInt("illustType");
        return new JSONObject()
                .put("id", web.getLong("id"))
                .put("title", web.optString("title"))
                .put("type", type == 2 ? "ugoira" : type == 1 ? "manga" : "illust")
                .put("image_urls", new JSONObject()
                        .put("medium", thumb).put("large", thumb).put("square_medium", thumb))
                .put("user", new JSONObject()
                        .put("id", web.getLong("userId"))
                        .put("name", web.optString("userName"))
                        .put("profile_image_urls", new JSONObject().put("medium", web.optString("profileImageUrl"))))
                .put("tags", tags)
                .put("create_date", web.optString("createDate"))
                .put("page_count", web.optInt("pageCount", 1))
                .put("width", web.optInt("width"))
                .put("height", web.optInt("height"))
                .put("sanity_level", web.optInt("sl"))
                .put("x_restrict", web.optInt("xRestrict"))
                .put("illust_ai_type", web.optInt("aiType"))
                .put("is_bookmarked", web.optJSONObject("bookmarkData") != null)
                .put("visible", true);
    }

    /** Fills a data class by field name (imageUrls = image_urls). Types this doesn't know stay null: all optional. */
    static Object fill(Class<?> type, JSONObject json) throws Exception {
        Object target = allocate(type);
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            String key = f.getName().replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT);
            Class<?> t = f.getType();
            if (t == long.class) f.setLong(target, json.optLong(key));
            else if (t == int.class) f.setInt(target, json.optInt(key));
            else if (t == boolean.class) f.setBoolean(target, json.optBoolean(key));
            else if (t == String.class) f.set(target, json.isNull(key) ? textDefault(f.getName()) : json.getString(key));
            else if (t == Date.class) f.set(target, date(json.optString(key)));
            else if (t == List.class) f.set(target, list(type, f.getName(), json.optJSONArray(key)));
            else if (f.getName().matches("user|imageUrls|profileImageUrls|metaSinglePage")) {
                JSONObject child = json.optJSONObject(key);
                f.set(target, fill(t, child == null ? new JSONObject() : child));
            } else if (f.getName().equals("series")) {
                JSONObject child = json.optJSONObject(key);
                if (child != null && child.has("id")) f.set(target, fill(t, child));
            }
        }
        return target;
    }

    /** Null means "none" for these; everything else must be text. */
    private static String textDefault(String field) {
        return field.equals("translatedName") || field.toLowerCase(Locale.ROOT).contains("original") ? null : "";
    }

    private static List<Object> list(Class<?> owner, String field, JSONArray items) throws Exception {
        List<Object> out = new ArrayList<>();
        String element = field.equals("tags") ? "PixivTagApiModel"
                : field.equals("metaPages") ? "PixivMetaPageApiModel" : null;
        if (element == null || items == null) return out;
        Class<?> type = Class.forName(owner.getName().replace("PixivIllustApiModel", element), true,
                owner.getClassLoader());
        for (int i = 0; i < items.length(); i++) out.add(fill(type, items.getJSONObject(i)));
        return out;
    }

    private static Date date(String iso) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ROOT).parse(iso);
        } catch (Exception e) {
            return new Date(0);
        }
    }

    /** The converter's parts hold no state, only each other. */
    private static Object blank(Class<?> type) throws Exception {
        Object target = allocate(type);
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            f.setAccessible(true);
            f.set(target, blank(f.getType()));
        }
        return target;
    }

    private static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        Field f = unsafe.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return unsafe.getMethod("allocateInstance", Class.class).invoke(f.get(null), type);
    }

    static View thumbnail(Context context) throws Exception {
        Constructor<?> c = Class.forName(THUMBNAIL).getConstructor(Context.class, AttributeSet.class);
        return (View) c.newInstance(context, null);
    }

    static void bind(View thumbnail, Object work) throws Exception {
        for (Method m : thumbnail.getClass().getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 3 && p[0].isInstance(work) && p[1] == boolean.class && p[2] == Integer.class) {
                m.setAccessible(true);
                m.invoke(thumbnail, work, true, null);
                return;
            }
        }
        throw new NoSuchMethodException("ThumbnailView bind");
    }

    /** pixiv's long-press menu (share, save, mute, ...), through its own list item's long-press code. */
    static void showMenu(View thumbnail, Object work) throws Exception {
        for (Method m : Class.forName(HOLDER).getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (Modifier.isStatic(m.getModifiers()) && m.getReturnType() == boolean.class && p.length == 2
                    && p[0].isInstance(work) && p[1] == View.class) {
                m.setAccessible(true);
                m.invoke(null, work, thumbnail);
                return;
            }
        }
        throw new NoSuchMethodException("long-press menu");
    }
}
