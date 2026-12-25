package app.template.extension;

import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.WeakHashMap;

/**
 * Einstellungen, Menues und Dialoge im Stil des Bigme-Browsers: weisse Flaechen, schwarze Linien, mittige Titel,
 * eckige Kaestchen statt Schalter, Rahmen statt Schatten.
 *
 * Braves Klassen sind verschleiert und die Zeilen baut Chromium im Code. Deshalb wird nicht an Klassen angesetzt,
 * sondern an den fertigen Fenstern: Jedes neue Fenster bekommt einen Beobachter, der kurz vor dem Zeichnen die
 * Ansichten (gefunden ueber ihre festen IDs) angleicht. Alles ist wiederholbar: Was schon passt, bleibt unberuehrt.
 */
@SuppressWarnings("unused")
public class EinkUi {
    private static final String TAG = "EinkUi";
    private static boolean settings, popups, installed;

    public static String[] installSettings(String[] args) {
        settings = true;
        install();
        return args;
    }

    public static String[] installPopups(String[] args) {
        popups = true;
        install();
        return args;
    }

    /** Fensterliste des Prozesses durch eine Liste ersetzen, die neue Fenster meldet. */
    @SuppressWarnings("unchecked")
    private static void install() {
        if (installed) return;
        installed = true;
        try {
            if (Application.getProcessName().indexOf(':') >= 0) return; // nur der Hauptprozess hat Fenster
            Class<?> type = Class.forName("android.view.WindowManagerGlobal");
            Object global = type.getMethod("getInstance").invoke(null);
            Field lock = type.getDeclaredField("mLock");
            Field views = type.getDeclaredField("mViews");
            lock.setAccessible(true);
            views.setAccessible(true);
            synchronized (lock.get(global)) {
                views.set(global, new WindowList((ArrayList<View>) views.get(global)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "Fensterliste nicht erreichbar, Aussehen bleibt wie im Original", t);
        }
    }

    private static final class WindowList extends ArrayList<View> {
        WindowList(ArrayList<View> old) {
            super(old);
            for (View v : old) watch(v);
        }

        @Override
        public boolean add(View v) {
            watch(v);
            return super.add(v);
        }
    }

    private static void watch(View root) {
        try {
            root.getViewTreeObserver().addOnPreDrawListener(new Styler(root));
        } catch (Throwable ignored) {
            // Fenster bleibt wie im Original.
        }
    }

    private static final class Styler implements ViewTreeObserver.OnPreDrawListener {
        private final View root;
        private int skipped;
        private boolean broken;

        Styler(View root) { this.root = root; }

        @Override
        public boolean onPreDraw() {
            if (broken) return true;
            boolean ours = false;
            try {
                ours = style(root);
            } catch (Throwable t) {
                broken = true;
                Log.w(TAG, "Umgestaltung abgebrochen", t);
            }
            // Haben sich Groessen geaendert, erst neu anordnen: spart auf E-Ink ein sichtbares Zwischenbild.
            if (ours && root.isLayoutRequested() && skipped < 3) {
                skipped++;
                return false;
            }
            skipped = 0;
            return true;
        }
    }

    // ---------------------------------------------------------------------------------------

    private static int ink, paper;

    private static boolean settingsOn() { return settings && EinkConfig.on("settings"); }

    private static boolean popupsOn() { return popups && EinkConfig.on("popups"); }

    /** true = Fenster wird ganz von uns gestaltet (nicht das Hauptfenster). */
    private static boolean style(View root) {
        boolean settings = settingsOn(), popups = popupsOn();
        if (!settings && !popups) return false;
        boolean night = (root.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        ink = night ? 0xffffffff : 0xff000000;
        paper = night ? 0xff000000 : 0xffffffff;

        ViewGroup.LayoutParams lp = root.getLayoutParams();
        int type = lp instanceof WindowManager.LayoutParams ? ((WindowManager.LayoutParams) lp).type : 0;
        if (type == WindowManager.LayoutParams.TYPE_BASE_APPLICATION) {
            View page = find(root, "settings_activity");
            if (page != null) {
                if (settings) styleSettings(page);
                return settings;
            } else if (popups) { // Hauptfenster: nur Dialoge zu einem Tab und Hinweise
                View tabDialogs = find(root, "tab_modal_dialog_container");
                if (tabDialogs != null) styleDialog(tabDialogs);
                View messages = find(root, "message_container");
                if (messages != null && messages.getVisibility() == View.VISIBLE) styleMessage(messages);
            }
        } else if (popups) {
            View menu = find(root, "app_menu_list");
            if (menu == null) menu = find(root, "context_menu_list_view");
            View shields = find(root, "unified_panel_root");
            if (menu instanceof ViewGroup) styleMenu(root, (ViewGroup) menu);
            else if (shields != null) styleShields(root, shields);
            else styleDialog(root);
            boxes(root);
            return true;
        }
        return false;
    }

    // --- Einstellungen ---------------------------------------------------------------------

    private static void styleSettings(View page) {
        View bar = find(page, "app_bar_layout");
        if (bar != null) {
            if (bar.getElevation() != 0) bar.setElevation(0);
            if (bar.getStateListAnimator() != null) bar.setStateListAnimator(null);
            if (!(bar.getForeground() instanceof Line)) bar.setForeground(new Line(bar, 0));
        }
        View toolbar = find(page, "action_bar");
        if (toolbar instanceof ViewGroup) centerTitle((ViewGroup) toolbar);
        View search = find(page, "search_box");
        if (search != null) frame(search, 1f, 100f);

        View content = find(page, "settings_content");
        if (content != null) rows(content);
        boxes(page);
    }

    /** Titel in die Mitte der Leiste ruecken, ohne unter die Knoepfe zu geraten. */
    private static void centerTitle(ViewGroup bar) {
        TextView title = null;
        int right = bar.getWidth();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View c = bar.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            if (title == null && c instanceof TextView && !(c instanceof android.widget.Button)) title = (TextView) c;
            else if (c instanceof ViewGroup && c.getWidth() > 0 && c.getLeft() > bar.getWidth() / 2) {
                right = Math.min(right, c.getLeft());
            }
        }
        if (title == null || title.getWidth() == 0) return;
        bold(title);
        // Lange Titel verkleinern statt abschneiden (hoechstens bis 14 sp).
        android.text.TextPaint p = new android.text.TextPaint(title.getPaint());
        float room = right - title.getLeft() - dp(bar, 6), sp = 19;
        for (; sp > 14; sp--) {
            p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, bar.getResources().getDisplayMetrics()));
            if (p.measureText(title.getText().toString()) <= room) break;
        }
        textSize(title, sp);
        int middle = (bar.getWidth() - title.getWidth()) / 2;
        int target = Math.max(title.getLeft(), Math.min(middle, right - title.getWidth()));
        float shift = target - title.getLeft();
        if (title.getTranslationX() != shift) title.setTranslationX(shift);
    }

    // Ansichten innerhalb einer Zeile, die Chromium als eigene Karte behandelt (z. B. einzelne Auswahlpunkte).
    private static final WeakHashMap<View, Boolean> PARTS = new WeakHashMap<>();

    /**
     * Aufgerufen, bevor Chromium eine Zeile als runde Karte mit Abstaenden gestaltet.
     * true = in den Einstellungen: Chromium laesst die Zeile in Ruhe, wir gestalten sie.
     */
    public static boolean ownsRow(View v) {
        try {
            if (!settingsOn() || !inSettings(v.getContext())) return false;
            if (v.getParent() instanceof View && !isA((View) v.getParent(), LIST)) PARTS.put(v, true);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean inSettings(android.content.Context c) {
        while (c instanceof android.content.ContextWrapper) {
            if (c instanceof android.app.Activity) return c.getClass().getName().endsWith("SettingsActivity");
            c = ((android.content.ContextWrapper) c).getBaseContext();
        }
        return false;
    }

    /** Zeile mit eigenen Karten darin: die Linien gehoeren an die Teile, nicht an die ganze Zeile. */
    private static boolean parts(ViewGroup g) {
        boolean any = false;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (PARTS.containsKey(c)) {
                line(c);
                any = true;
            } else if (c instanceof ViewGroup) any |= parts((ViewGroup) c);
        }
        return any;
    }

    private static final String LIST = "androidx.recyclerview.widget.RecyclerView";

    /** Alle Listen im Inhalt: Zeilen flach, mit Linie, etwas kompakter und groesserer Schrift. */
    private static void rows(View v) {
        if (!(v instanceof ViewGroup) || v.getVisibility() != View.VISIBLE) return;
        ViewGroup g = (ViewGroup) v;
        boolean list = isA(v, LIST);
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (!list) rows(c);
            else if (c instanceof TextView) heading((TextView) c);
            else if (c instanceof ViewGroup) row((ViewGroup) c);
        }
    }

    /** Abschnittstitel: fett, weniger Luft. */
    private static void heading(TextView v) {
        bold(v);
        padding(v, dp(v, 14), dp(v, 5));
    }

    private static void row(ViewGroup row) {
        if (!parts(row)) line(row);
        else if (row.getBackground() != null) row.setBackground(null);
        int min = dp(row, 50);
        View title = row.findViewById(android.R.id.title);
        if (title instanceof TextView) {
            textSize((TextView) title, 18);
            if (row.getMinimumHeight() > min) row.setMinimumHeight(min);
            // Der senkrechte Abstand sitzt je nach Seite an der Zeile oder am Textblock.
            ViewGroup text = (ViewGroup) title.getParent();
            if (text != row && text.getPaddingTop() + text.getPaddingBottom() > 0) padding(text, dp(row, 10), dp(row, 10));
            else padding(row, dp(row, 10), dp(row, 10));
        }
        View summary = row.findViewById(android.R.id.summary);
        if (summary instanceof TextView) textSize((TextView) summary, 16);
    }

    /** Hoechstens so viel Abstand oben/unten; kleinere Werte bleiben. */
    private static void padding(View v, int top, int bottom) {
        if (v.getPaddingTop() > top || v.getPaddingBottom() > bottom) {
            v.setPadding(v.getPaddingLeft(), Math.min(top, v.getPaddingTop()),
                    v.getPaddingRight(), Math.min(bottom, v.getPaddingBottom()));
        }
    }

    // --- Menues und Dialoge ----------------------------------------------------------------

    private static void styleMenu(View root, ViewGroup list) {
        View card = (View) list.getParent();
        frame(card, 1.5f, 15f);
        if (card.getParent() instanceof View) clear((View) card.getParent()); // Schattenbild
        flat(root);
        if (list.isVerticalFadingEdgeEnabled()) list.setVerticalFadingEdgeEnabled(false);
        int last = list.getChildCount() - 1;
        boolean end = list instanceof android.widget.ListView && ((android.widget.ListView) list).getLastVisiblePosition()
                == ((android.widget.ListView) list).getCount() - 1;
        for (int i = 0; i <= last; i++) {
            if (i == last && end) clear(list.getChildAt(i)); // letzte Linie saehe an der runden Ecke doppelt aus
            else line(list.getChildAt(i));
        }
        // Der Rahmen muss ueber den Zeilen liegen.
        if (!(card.getForeground() instanceof Frame)) card.setForeground(new Frame(card, 0, 1.5f, 15f));
        View footer = find(card, "app_menu_footer");
        if (footer instanceof ViewGroup) {
            plainButtons((ViewGroup) footer);
            // Linie zwischen Liste und Knopfzeile: unten am Listenrand
            if (!(list.getForeground() instanceof Line)) list.setForeground(new Line(list, 0));
        }
    }

    /** Hinweise am oberen Rand, z. B. "Seite uebersetzen?". */
    private static void styleMessage(View container) {
        View banner = find(container, "message_banner");
        if (banner == null) return;
        frame(banner, 1.5f, 15f);
        for (View v = banner; v != container && v.getParent() instanceof View; v = (View) v.getParent()) flat(v);
    }

    /** Schutz-Menue hinter dem Loewen. */
    private static void styleShields(View root, View panel) {
        View card = find(panel, "main_panel_container");
        if (card == null) return;
        for (View v = panel; ; v = (View) v.getParent()) { // Schattenbild und Schatten
            clear(v);
            flat(v);
            if (v == root || !(v.getParent() instanceof View)) break;
        }
        frame(card, 1.5f, 15f);
        if (!(card.getForeground() instanceof Frame)) card.setForeground(new Frame(card, 0, 1.5f, 15f));
        View list = find(card, "advanced_options_content");
        if (list instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) list;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (g.getChildAt(i) instanceof ViewGroup) line(g.getChildAt(i));
            }
        }
        blackText(card);
    }

    /** Blassgrauer Hinweistext ist auf E-Ink kaum lesbar. */
    private static void blackText(View v) {
        if (v instanceof TextView && !(v instanceof android.widget.Button)) {
            TextView t = (TextView) v;
            if (t.isEnabled() && t.getCurrentTextColor() != ink) t.setTextColor(ink);
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) blackText(g.getChildAt(i));
        }
    }

    /** Grauen Kreis hinter gesperrten Knoepfen der Fusszeile entfernen. */
    private static void plainButtons(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getBackground() != null) clear(c);
            if (c instanceof ViewGroup) plainButtons((ViewGroup) c);
        }
    }

    private static void styleDialog(View root) {
        View card = find(root, "modal_dialog_view");
        if (card == null) {
            card = find(root, "parentPanel");
            if (card == null) return;
            clear(root);
        }
        frame(card, 1.5f, 15f);
        flat(card);
        if (card.getParent() instanceof View) flat((View) card.getParent());
        dialogTitle(card, "title_container", "title");
        dialogTitle(card, "topPanel", "alertTitle");
    }

    private static void dialogTitle(View card, String headId, String titleId) {
        View head = find(card, headId);
        if (head == null || head.getVisibility() != View.VISIBLE) return;
        View v = find(head, titleId);
        if (!(v instanceof TextView) || v.getVisibility() != View.VISIBLE) return;
        TextView title = (TextView) v;
        if (title.getText().length() == 0) return;
        if (!(head.getForeground() instanceof Line)) head.setForeground(new Line(head, 0));
        bold(title);
        if ((title.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK) != Gravity.CENTER_HORIZONTAL) {
            title.setGravity(Gravity.CENTER_HORIZONTAL | (title.getGravity() & Gravity.VERTICAL_GRAVITY_MASK));
        }
        if (title.getTextAlignment() != View.TEXT_ALIGNMENT_GRAVITY) title.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
        int pad = dp(head, 10);
        if (head.getPaddingBottom() < pad) {
            head.setPadding(head.getPaddingLeft(), head.getPaddingTop(), head.getPaddingRight(), pad);
        }
    }

    // --- Werkzeuge -------------------------------------------------------------------------

    private static final WeakHashMap<View, Box> BOXES = new WeakHashMap<>();

    /** Schalter durch eckige Kaestchen ersetzen: der Schalter selbst bleibt (unsichtbar) bedienbar. */
    private static void boxes(View v) {
        if (v.getVisibility() != View.VISIBLE) return;
        if (v instanceof CompoundButton) {
            boolean isSwitch = v instanceof android.widget.Switch || isA(v, "androidx.appcompat.widget.SwitchCompat");
            CharSequence text = ((TextView) v).getText();
            if (!isSwitch || text != null && text.length() > 0 || !(v.getParent() instanceof ViewGroup)) return;
            Box box = BOXES.get(v);
            if (box == null) {
                BOXES.put(v, box = new Box(v));
                ((ViewGroup) v.getParent()).getOverlay().add(box);
            }
            if (v.getAlpha() != 0f) v.setAlpha(0f);
            int height = dp(v, 28); // der Schalter verlangt sonst 60 dp Zeilenhoehe
            if (v.getMinimumHeight() > height) {
                v.setMinimumHeight(height);
                ((TextView) v).setMinHeight(height);
            }
            box.update(v, ((Checkable) v).isChecked());
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) boxes(g.getChildAt(i));
        }
    }

    private static void line(View v) {
        if (!(v.getBackground() instanceof Line)) v.setBackground(new Line(v, paper));
    }

    private static final class Frame extends GradientDrawable {
        Frame(View v, int fill, float stroke, float radius) {
            setColor(fill);
            setStroke(Math.max(2, dp(v, stroke)), ink);
            setCornerRadius(dp(v, radius));
        }
    }

    private static void frame(View v, float stroke, float radius) {
        if (!(v.getBackground() instanceof Frame)) v.setBackground(new Frame(v, paper, stroke, radius));
    }

    private static void clear(View v) {
        if (!(v.getBackground() instanceof ColorDrawable)) v.setBackground(new ColorDrawable(0));
    }

    private static void flat(View v) {
        if (v.getElevation() != 0) v.setElevation(0);
    }

    private static void bold(TextView v) {
        Typeface t = v.getTypeface();
        if (t == null || !t.isBold()) v.setTypeface(Typeface.DEFAULT_BOLD);
    }

    private static void textSize(TextView v, float sp) {
        float px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, v.getResources().getDisplayMetrics());
        if (Math.abs(v.getTextSize() - px) > 0.5f) v.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
    }

    static int dp(View v, float dp) {
        return Math.round(dp * v.getResources().getDisplayMetrics().density);
    }

    private static boolean isA(View v, String name) {
        for (Class<?> c = v.getClass(); c != View.class && c != null; c = c.getSuperclass()) {
            if (c.getName().equals(name)) return true;
        }
        return false;
    }

    private static final HashMap<String, Integer> IDS = new HashMap<>();

    static int id(android.content.Context c, String name) {
        Integer id = IDS.get(name);
        if (id == null) {
            Resources r = c.getApplicationContext().getResources();
            id = r.getIdentifier(name, "id", "com.brave.browser");
            if (id == 0) id = r.getIdentifier(name, "id", c.getPackageName());
            if (id == 0) Log.w(TAG, "ID fehlt: " + name);
            IDS.put(name, id);
        }
        return id;
    }

    private static View find(View root, String name) {
        int id = id(root.getContext(), name);
        return id == 0 ? null : root.findViewById(id);
    }

    /** Flaeche mit schwarzer Linie unten; beim Antippen ein Rahmen statt der grauen Welle. */
    static final class Line extends Drawable {
        private final Paint paint = new Paint();
        private final int fill, color, width;
        private boolean pressed;

        Line(View v, int fill) {
            this.fill = fill;
            color = ink;
            width = Math.max(1, dp(v, 1));
        }

        /** Nur die Linie, fuer die eigene Einstellungsseite. */
        Line(int color, int width) {
            fill = 0;
            this.color = color;
            this.width = Math.max(1, width);
        }

        @Override
        public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            if (fill != 0) {
                paint.setColor(fill);
                c.drawRect(b, paint);
            }
            paint.setColor(color);
            c.drawRect(b.left, b.bottom - width, b.right, b.bottom, paint);
            if (pressed) {
                c.drawRect(b.left, b.top, b.right, b.top + width, paint);
                c.drawRect(b.left, b.top, b.left + width, b.bottom, paint);
                c.drawRect(b.right - width, b.top, b.right, b.bottom, paint);
            }
        }

        @Override
        public boolean isStateful() { return fill != 0; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int s : state) now |= s == android.R.attr.state_pressed;
            if (now == pressed) return false;
            pressed = now;
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter f) { }

        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Eckiges Kaestchen (24 dp) mit Haken, rechtsbuendig an der Stelle des Schalters. */
    static final class Box extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size, stroke, color;
        private boolean checked, enabled;

        Box(View v) {
            size = dp(v, 24);
            stroke = Math.max(2, dp(v, 1.5f));
            color = (v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES ? 0xffffffff : 0xff000000;
        }

        void show(boolean nowChecked, int width, int height) {
            checked = nowChecked;
            enabled = true;
            setBounds(width - size, (height - size) / 2, width, (height + size) / 2);
        }

        void update(View v, boolean nowChecked) {
            int right = v.getRight() - v.getPaddingRight();
            int top = (v.getTop() + v.getBottom() - size) / 2;
            android.graphics.Rect b = getBounds();
            if (b.right != right || b.top != top) setBounds(right - size, top, right, top + size);
            if (checked != nowChecked || enabled != v.isEnabled()) {
                checked = nowChecked;
                enabled = v.isEnabled();
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float s = size, half = stroke / 2f;
            paint.setColor(color);
            paint.setAlpha(enabled ? 255 : 110);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            c.drawRoundRect(b.left + half, b.top + half, b.right - half, b.bottom - half, s / 12, s / 12, paint);
            if (!checked) return;
            Path p = new Path();
            p.moveTo(b.left + s * 0.22f, b.top + s * 0.52f);
            p.lineTo(b.left + s * 0.42f, b.top + s * 0.72f);
            p.lineTo(b.left + s * 0.79f, b.top + s * 0.29f);
            paint.setStrokeWidth(stroke * 1.5f);
            c.drawPath(p, paint);
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter f) { }

        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
