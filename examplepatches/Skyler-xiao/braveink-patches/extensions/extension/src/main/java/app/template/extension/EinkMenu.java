package app.template.extension;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.util.ArrayMap;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Eintrag "E-Ink" im Drei-Punkte-Menue, direkt unter "Einstellungen".
 * Die Klassen sind verschleiert, die Eigenschaften eines Eintrags heissen aber weiter MENU_ITEM_ID, TITLE, ICON.
 */
@SuppressWarnings("unused")
public final class EinkMenu {
    private EinkMenu() {}

    private static final int ID = 0x00E1A001; // keine Ressource, nur fuer uns
    private static final String MODEL = "org.chromium.ui.modelutil.PropertyModel";

    /** Fertige Menueliste, kurz bevor Brave sie anzeigt. */
    @SuppressWarnings("unchecked")
    public static void extend(Object menu) {
        try {
            List<Object> items = null;
            for (Class<?> c = menu.getClass(); c != null && items == null; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType() != ArrayList.class) continue;
                    f.setAccessible(true);
                    items = (List<Object>) f.get(menu);
                    break;
                }
            }
            if (items == null) return;
            int settingsId = EinkUi.id(app(), "preferences_id");
            int lionId = EinkUi.id(app(), "default_browser_promo_menu_id");
            for (int i = 0; i < items.size(); i++) {
                Object item = items.get(i);
                Field modelField = null, typeField = null;
                for (Field f : item.getClass().getDeclaredFields()) {
                    f.setAccessible(true);
                    if (f.getType().getName().equals(MODEL)) modelField = f;
                    else if (f.getType() == int.class) typeField = f;
                }
                if (modelField == null || typeField == null) continue;
                Map<Object, Object> values = values(modelField.get(item));
                Object id = value(values, "MENU_ITEM_ID");
                if (Integer.valueOf(ID).equals(id)) return; // schon drin
                if (EinkConfig.installed("lion") && Integer.valueOf(lionId).equals(id)) blacken(value(values, "ICON"));
                if (!Integer.valueOf(settingsId).equals(id)) continue;

                Map<Object, Object> copy = new ArrayMap<>();
                copy.putAll(values);
                for (Map.Entry<Object, Object> e : copy.entrySet()) {
                    String key = e.getKey().toString();
                    if (key.equals("MENU_ITEM_ID")) e.setValue(ID);
                    else if (key.equals("TITLE")) e.setValue("E-Ink");
                    else if (key.equals("ICON")) e.setValue(new Icon());
                }
                Class<?> model = Class.forName(MODEL);
                Constructor<?> make = item.getClass().getConstructor(model, int.class);
                items.add(i + 1, make.newInstance(model.getConstructor(Map.class).newInstance(copy), typeField.getInt(item)));
                i++; // unseren neuen Eintrag ueberspringen, der Loewe steht weiter unten
            }
        } catch (Throwable t) {
            Log.w("EinkMenu", "Menueeintrag nicht moeglich", t);
        }
    }

    /** Oranger Loewe -> schwarz, das weisse Gesicht bleibt: nur der Gruenanteil zaehlt (Orange hat wenig davon). */
    private static void blacken(Object icon) {
        if (!(icon instanceof Drawable)) return;
        float[] g = {0, 2, 0, 0, -255};
        float[] m = new float[20];
        for (int row = 0; row < 3; row++) System.arraycopy(g, 0, m, row * 5, 5);
        m[18] = 1;
        ((Drawable) icon).mutate().setColorFilter(new android.graphics.ColorMatrixColorFilter(m));
    }

    private static android.content.Context app() throws Exception {
        return (android.content.Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> values(Object model) throws Exception {
        for (Field f : model.getClass().getDeclaredFields()) {
            if (f.getType() != Map.class) continue;
            f.setAccessible(true);
            return (Map<Object, Object>) f.get(model);
        }
        throw new NoSuchFieldException("Map in PropertyModel");
    }

    private static Object value(Map<Object, Object> values, String name) {
        for (Map.Entry<Object, Object> e : values.entrySet()) if (name.equals(e.getKey().toString())) return e.getValue();
        return null;
    }

    /** Menuepunkt angetippt. true = war unserer. */
    public static boolean selected(Object activity, int id) {
        if (id != ID) return false;
        try {
            Activity a = (Activity) activity;
            a.startActivity(new Intent(a, EinkSettingsActivity.class));
            a.overridePendingTransition(0, 0);
        } catch (Throwable t) {
            Log.w("EinkMenu", "E-Ink-Einstellungen nicht geoeffnet", t);
        }
        return true;
    }

    /** Symbol "contrast" der Material Icons (Apache 2.0): Ring, rechte Haelfte gefuellt. */
    private static final class Icon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float s = b.width() / 24f, x = b.exactCenterX(), y = b.exactCenterY();
            Path p = new Path();
            p.setFillType(Path.FillType.EVEN_ODD);
            p.addCircle(x, y, 10 * s, Path.Direction.CW);
            p.addArc(x - 8 * s, y - 8 * s, x + 8 * s, y + 8 * s, 90, 180);
            p.close();
            // Farbe erst hier: das Menue kennt das Design (hell/dunkel), beim Anlegen ist es noch unbekannt.
            if (getCallback() instanceof android.view.View) {
                int mode = ((android.view.View) getCallback()).getResources().getConfiguration().uiMode;
                boolean night = (mode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                        == android.content.res.Configuration.UI_MODE_NIGHT_YES;
                int alpha = paint.getAlpha();
                paint.setColor(night ? 0xffffffff : 0xff000000);
                paint.setAlpha(alpha);
            }
            c.drawPath(p, paint);
        }

        private static int size() { return Math.round(24 * android.content.res.Resources.getSystem().getDisplayMetrics().density); }

        @Override
        public int getIntrinsicWidth() { return size(); }

        @Override
        public int getIntrinsicHeight() { return size(); }

        @Override
        public void setAlpha(int alpha) { paint.setAlpha(alpha); }

        @Override
        public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); invalidateSelf(); }

        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
