package app.southstar21.extension.instagram.liquidglass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.MaterialControls;
import app.southstar21.extension.shared.settings.Tr;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Material 3 Expressive's shapes on Instagram's share menu and comments, on top of the flat sheet
 * {@link ShareSheetGlass} gives them: a large title, a taller search field, faces in shapes that
 * turn when picked, action buttons in the same shape, and each comment on a tile of its own. All of it is drawn
 * by backgrounds and foregrounds of Instagram's own views, and undone when the sheet closes.
 */
final class ExpressiveSheet {
    /** Shapes a face still reads well in: none that cuts deep into it. */
    private static final int[] FACES = {ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_4,
            ExpressiveShapes.COOKIE_7, ExpressiveShapes.COOKIE_12};
    private static final float TITLE_DP = 44, FIELD_DP = 56, COMMENT_FIELD_DP = 48;

    private final View content;
    private final ExpressiveColors colors;
    private final float density;
    private final ArrayList<Runnable> undo = new ArrayList<>();
    private final WeakHashMap<View, Face> faces = new WeakHashMap<>();
    private final ArrayList<WeakReference<View>> masked = new ArrayList<>();
    private final int bar, titleInclude, title, field, row, group, avatar, badge, name, message, handle, sheetTitle, sheetBar, comments, me, write;
    private ViewGroup people, rows;
    private Threads tiles;

    ExpressiveSheet(Context context, View content, ExpressiveColors colors) {
        this.content = content;
        this.colors = colors;
        Resources res = context.getResources();
        density = res.getDisplayMetrics().density;
        String pkg = context.getPackageName();
        bar = id(res, pkg, "direct_private_share_action_bar_container_view");
        titleInclude = id(res, pkg, "direct_private_share_title_view_include");
        title = id(res, pkg, "direct_private_share_title");
        field = id(res, pkg, "direct_private_share_sticky_search_box");
        row = id(res, pkg, "search_row");
        group = id(res, pkg, "direct_private_share_create_group_button");
        avatar = id(res, pkg, "grid_view_pog_avatar_view");
        badge = id(res, pkg, "grid_view_pog_selection_badge");
        name = id(res, pkg, "grid_view_pog_text_view_first_line");
        message = id(res, pkg, "direct_private_share_message_box");
        handle = id(res, pkg, "bottom_sheet_drag_handle_frame");
        sheetTitle = id(res, pkg, "title_text_view");
        sheetBar = id(res, pkg, "action_bar_container");
        comments = id(res, pkg, "sticky_header_list");
        me = id(res, pkg, "comment_composer_left_image_view");
        write = id(res, pkg, "layout_comment_thread_edittext_multiline");
    }

    private static int id(Resources res, String pkg, String name) {
        int id = res.getIdentifier(name, "id", "com.instagram.android");
        return id != 0 ? id : res.getIdentifier(name, "id", pkg);
    }

    private View find(int id) {
        return id == 0 ? null : content.findViewById(id);
    }

    /** The share menu's parts that come and go. Called again after layouts. */
    void share(ViewGroup people) {
        this.people = people;
        title();
        View box = find(field);
        if (box != null) {
            tall(box, false);
            View inner = row == 0 ? null : box.findViewById(row);
            if (inner != null) tall(inner, false);
        }
        groupButton();
        View m = find(message);
        if (m != null && ShareSheetGlass.isSolid(m.getBackground())) {
            background(m, ShareCapsuleDrawable.flat(density, fieldColor(), new Rect()));
        }
    }

    /** The comments' parts. Called again after layouts. */
    void comments() {
        View shown = find(sheetTitle), bar = find(sheetBar);
        if ((shown == null || shown.getVisibility() != View.VISIBLE) && (bar == null || bar.getVisibility() != View.VISIBLE)) {
            title(find(handle), shown, Tr.t("Comments"));
        }
        View field = find(write);
        if (field instanceof TextView && field.getVisibility() == View.VISIBLE) {
            TextView t = (TextView) field;
            int want = Math.round(COMMENT_FIELD_DP * density), was = t.getMinHeight();
            if (was < want && was >= 0) {
                t.setMinHeight(want);
                undo.add(() -> t.setMinHeight(was));
            }
        }
        View mine = find(me);
        if (mine != null && mine.getForeground() == null) mask(mine, ExpressiveShapes.COOKIE_9, colors.surfaceContainer);
        View list = find(comments);
        if (!(list instanceof ViewGroup) || list == rows) return;
        rows = (ViewGroup) list;
        tiles = new Threads(rows, density, tileColor(), colors.secondaryContainer, colors.tertiaryContainer);
        background(rows, tiles);
        // The hairline between the list and the field: the cards end the list by themselves.
        for (Object v = list; v instanceof View && v != content; v = ((View) v).getParent()) {
            if (!(((View) v).getParent() instanceof ViewGroup)) break;
            ViewGroup g = (ViewGroup) ((View) v).getParent();
            for (int i = g.indexOfChild((View) v) + 1; i > 0 && i < g.getChildCount(); i++) {
                View line = g.getChildAt(i);
                if (line instanceof ViewGroup || line.getHeight() == 0 || line.getHeight() > density + 1
                        || line.getWidth() < g.getWidth() || line.getAlpha() == 0f) continue;
                float alpha = line.getAlpha();
                line.setAlpha(0f);
                undo.add(() -> line.setAlpha(alpha));
            }
        }
    }

    private Mask mask(View v, int shape, int color) {
        Mask m = new Mask(density, color, colors.primary);
        m.set(shape, 0f, false);
        v.setForeground(m);
        masked.add(new WeakReference<>(v));
        return m;
    }

    ViewGroup rows() {
        return rows;
    }

    /** Before each frame Instagram draws anyway: only what moved or was picked since is drawn again. */
    void frame() {
        if (tiles != null && tiles.follow()) commenters();
        ViewGroup p = people;
        if (p == null || avatar == 0) return;
        for (int i = 0, n = p.getChildCount(); i < n; i++) {
            View cell = p.getChildAt(i);
            Face f = faces.get(cell);
            if (f == null) faces.put(cell, f = new Face(cell));
            f.update();
        }
    }

    /** The commenters' pictures in shapes. One with a story keeps its circle inside the ring. */
    private void commenters() {
        for (int i = 0, n = rows.getChildCount(); i < n; i++) {
            ViewGroup row = Threads.whole(rows.getChildAt(i));
            if (row == null) continue;
            View face = null;
            boolean story = false;
            for (int k = 0; k < row.getChildCount(); k++) {
                View v = row.getChildAt(k);
                String type = v.getClass().getName();
                if (type.contains("GradientSpinner")) story = true;
                else if (type.contains("CircularImageView") && v.getWidth() >= 24 * density) face = v;
            }
            if (face == null) continue;
            Drawable now = face.getForeground();
            if (now != null && !(now instanceof Mask)) continue;
            if (story) {
                if (now != null) face.setForeground(null);
                continue;
            }
            int shape = shapeOf(firstWords(row, 0));
            if (now == null) mask(face, shape, tileColor());
            else ((Mask) now).set(shape, 0f, false);
        }
    }

    /** The commenter's name: the first text in the row. */
    private static CharSequence firstWords(ViewGroup g, int depth) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v instanceof TextView) return ((TextView) v).getText();
            if (depth < 4 && v instanceof ViewGroup) {
                CharSequence words = firstWords((ViewGroup) v, depth + 1);
                if (words != null) return words;
            }
        }
        return null;
    }

    /** The same shape for a name every time. */
    private static int shapeOf(CharSequence name) {
        return name == null ? FACES[0] : FACES[Math.floorMod(name.toString().hashCode() * 31 >>> 7, FACES.length)];
    }

    void end() {
        for (int i = undo.size() - 1; i >= 0; i--) undo.get(i).run();
        undo.clear();
        for (WeakReference<View> ref : masked) {
            View v = ref.get();
            if (v != null && v.getForeground() instanceof Mask) v.setForeground(null);
        }
        masked.clear();
        faces.clear();
    }

    private int fieldColor() {
        return ColorMath.mix(colors.surfaceContainer, colors.onSurface, 0.09f);
    }

    private int tileColor() {
        return colors.dark ? ColorMath.mix(colors.surfaceContainerHigh, colors.onSurface, 0.03f)
                : ColorMath.mix(0xFFFFFFFF, colors.surfaceContainer, 0.25f);
    }

    /** Sets a background, keeping the view's padding, to be put back at the end. */
    private void background(View v, Drawable d) {
        Drawable was = v.getBackground();
        int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
        v.setBackground(d);
        v.setPadding(l, t, r, b);
        undo.add(() -> {
            if (v.getBackground() == d) v.setBackground(was);
        });
    }

    /** Makes a field, or the button beside it, as tall as Material's search bar. */
    private void tall(View v, boolean square) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        int want = Math.round(FIELD_DP * density);
        if (lp == null || lp.height == want || lp.height == ViewGroup.LayoutParams.MATCH_PARENT) return;
        int h = lp.height, w = lp.width;
        lp.height = want;
        if (square) lp.width = want;
        v.setLayoutParams(lp);
        undo.add(() -> {
            ViewGroup.LayoutParams now = v.getLayoutParams();
            if (now == null || now.height != want) return;
            now.height = h;
            now.width = w;
            v.setLayoutParams(now);
        });
    }

    /** The sheet's title in large type under its handle, unless Instagram shows one itself. */
    private void title() {
        View own = find(titleInclude);
        if (own == null || own.getVisibility() != View.VISIBLE) title(find(bar), find(title), Tr.t("Share"));
    }

    /**
     * @param b  what holds the sheet's handle, made taller by the title's room
     * @param t  Instagram's own title, hidden here, for its words and font
     * @param or the words when it has none
     */
    private void title(View b, View t, String or) {
        if (b == null || b.getBackground() instanceof Title) return;
        CharSequence words = t instanceof TextView ? ((TextView) t).getText() : null;
        Typeface face = t instanceof TextView ? ((TextView) t).getTypeface() : null;
        if (TextUtils.isEmpty(words)) words = or;
        int room = Math.round(TITLE_DP * density);
        int l = b.getPaddingLeft(), top = b.getPaddingTop(), r = b.getPaddingRight(), bottom = b.getPaddingBottom();
        ViewGroup.LayoutParams lp = b.getLayoutParams();
        int height = lp == null ? 0 : lp.height;
        background(b, new Title(words.toString(), face, colors.onSurface, density, room,
                b.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL));
        b.setPadding(l, top, r, bottom + room);
        if (height > 0) {
            lp.height = height + room;
            b.setLayoutParams(lp);
        }
        undo.add(() -> {
            b.setPadding(l, top, r, bottom);
            if (height > 0) {
                b.getLayoutParams().height = height;
                b.requestLayout();
            }
        });
    }

    private void groupButton() {
        View g = find(group);
        if (!(g instanceof ImageView) || g.getBackground() instanceof ExpressiveTile) return;
        tall(g, true);
        background(g, new ExpressiveTile(colors.primary, 0f, 18 * density, 28 * density, new Rect()));
        ImageView icon = (ImageView) g;
        ColorFilter was = icon.getColorFilter();
        icon.setColorFilter(new PorterDuffColorFilter(colors.onPrimary, PorterDuff.Mode.SRC_IN));
        undo.add(() -> icon.setColorFilter(was));
    }

    /** An action button's grey disc as a cookie in the bar's color. */
    static ShareCapsuleDrawable action(ExpressiveColors colors, float density) {
        return ShareCapsuleDrawable.flat(density, new Cookie(colors.secondaryContainer));
    }

    /** The disc of an app's button in the app's own color, cut to the same cookie. */
    void appDisc(View box) {
        if (box.getForeground() != null) return;
        Mask m = new Mask(density, colors.surfaceContainer, colors.primary);
        m.onlyColored = box;
        m.set(ExpressiveShapes.COOKIE_9, 0f, false);
        box.setForeground(m);
        masked.add(new WeakReference<>(box));
    }

    /** One person in the grid: their picture's shape, by their name, and whether they're picked. */
    private final class Face {
        private final View cell;
        private final TextView label;
        private CharSequence shown;
        private boolean picked, set;
        private int pictures = -1;

        Face(View cell) {
            this.cell = cell;
            View l = name == 0 ? null : cell.findViewById(name);
            label = l instanceof TextView ? (TextView) l : null;
        }

        void update() {
            if (label == null) return;
            View b = badge == 0 ? null : cell.findViewById(badge);
            boolean now = b != null && b.getVisibility() == View.VISIBLE && b.getAlpha() > 0f;
            CharSequence words = label.getText();
            View a = cell.findViewById(avatar);
            if (!(a instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) a;
            int count = 0;
            for (int i = 0; i < g.getChildCount(); i++) if (picture(g.getChildAt(i))) count++;
            boolean other = words != shown || count != pictures;
            if (set && !other && now == picked) return;
            shown = words;
            pictures = count;
            picked = now;
            int shape = shapeOf(words);
            for (int i = 0; i < g.getChildCount(); i++) {
                View v = g.getChildAt(i);
                if (!(v instanceof ImageView)) continue;
                Drawable f = v.getForeground();
                if (!picture(v)) continue;
                if (f != null && !(f instanceof Mask)) continue;
                Mask m = (Mask) f;
                if (m == null) {
                    m = new Mask(density, colors.surfaceContainer, colors.primary);
                    v.setForeground(m);
                    masked.add(new WeakReference<>(v));
                }
                // Two pictures of a group each have a white rim, which goes under the mask.
                m.set(shape, count > 1 ? 2.5f * density : 0f, false);
                m.pick(now, set && !other);
            }
            set = true;
        }

        private boolean picture(View v) {
            return v instanceof ImageView && v.getVisibility() == View.VISIBLE
                    && v.getClass().getName().contains("CircularImageView");
        }
    }

    /**
     * Over a round picture: the sheet's color between its circle and the shape. A drawing cut to a
     * path has rough edges, and an outline can't cut one before Android 13; this is smooth on all.
     */
    private static final class Mask extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG), ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path(), hole = new Path(), edge = new Path();
        private final float density;
        private int shape;
        private float rim, picked, held;
        private boolean on, built;
        private ValueAnimator anim;
        /** The disc whose background must show its app's own color for this to draw, or null. */
        private View onlyColored;

        Mask(float density, int color, int ringColor) {
            this.density = density;
            paint.setColor(color);
            ring.setColor(ringColor);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(3 * density);
        }

        void set(int shape, float rim, boolean force) {
            if (!force && built && shape == this.shape && rim == this.rim) return;
            this.shape = shape;
            this.rim = rim;
            built = false;
            invalidateSelf();
        }

        void pick(boolean on, boolean animate) {
            if (on == this.on) return;
            this.on = on;
            if (anim != null) anim.cancel();
            if (!animate) {
                to(on ? 1f : 0f);
                return;
            }
            anim = ValueAnimator.ofFloat(picked, on ? 1f : 0f);
            anim.setDuration(MaterialControls.SPRING_MS);
            anim.setInterpolator(MaterialControls.SPRING);
            anim.addUpdateListener(a -> to((float) a.getAnimatedValue()));
            anim.start();
        }

        private void to(float p) {
            picked = p;
            built = false;
            invalidateSelf();
        }

        @Override
        public boolean isStateful() {
            return onlyColored != null;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            if (onlyColored == null) return false;
            return hold.to(state);
        }

        private final Hold hold = new Hold(h -> {
            held = h;
            built = false;
            invalidateSelf();
        });

        @Override
        protected void onBoundsChange(Rect bounds) {
            built = false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            if (onlyColored != null) {
                Drawable d = onlyColored.getBackground();
                if (d == null || d instanceof ShareCapsuleDrawable && !((ShareCapsuleDrawable) d).showsOriginal()) return;
            }
            float cx = b.exactCenterX(), cy = b.exactCenterY(), r = Math.min(b.width(), b.height()) / 2f;
            if (!built) {
                built = true;
                float turn = 40f * (picked + held);
                inCircle(hole, shape, cx, cy, (r - rim - 5.5f * density * Math.max(0f, picked)) * (1f - 0.08f * held), turn);
                path.rewind();
                // Rewinding forgets it.
                path.setFillType(Path.FillType.EVEN_ODD);
                path.addCircle(cx, cy, r + 1.5f, Path.Direction.CW);
                path.addPath(hole);
                if (picked > 0f) {
                    inCircle(edge, shape, cx, cy, r - 1.5f * density, turn);
                }
            }
            canvas.drawPath(path, paint);
            if (picked > 0f) {
                ring.setAlpha(Math.round(255 * Math.min(1f, picked)));
                canvas.drawPath(edge, ring);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The shape as large as it goes inside a circle of {@code radius}, its corners on it. */
    private static void inCircle(Path path, int shape, float cx, float cy, float radius, float degrees) {
        float[] a = ExpressiveShapes.shape(shape);
        float most = 0f;
        for (float d : a) most = Math.max(most, d);
        float fit = ExpressiveShapes.reach(a, a, 0f, Math.toRadians(degrees)) / most;
        ExpressiveShapes.path(path, shape, shape, 0f, cx, cy, radius * fit, degrees);
    }

    private interface Amount {
        void set(float held);
    }

    /** How far a button is held, 0 to 1, on Material's fast spring. */
    private static final class Hold {
        private final Amount amount;
        private float now;
        private boolean pressed;
        private ValueAnimator anim;

        Hold(Amount amount) {
            this.amount = amount;
        }

        boolean to(int[] state) {
            boolean down = false;
            for (int s : state) down |= s == android.R.attr.state_pressed;
            if (down == pressed) return false;
            pressed = down;
            if (anim != null) anim.cancel();
            anim = ValueAnimator.ofFloat(now, down ? 1f : 0f);
            anim.setDuration(MaterialControls.SPRING_MS);
            anim.setInterpolator(MaterialControls.SPRING);
            anim.addUpdateListener(a -> amount.set(now = (float) a.getAnimatedValue()));
            anim.start();
            return true;
        }
    }

    /** A button's cookie. Held, it turns and draws in a little. */
    private static final class Cookie extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float held;
        private final Hold hold = new Hold(h -> {
            held = h;
            invalidateSelf();
        });

        Cookie(int color) {
            paint.setColor(color);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            return hold.to(state);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float r = Math.min(b.width(), b.height()) / 2f;
            inCircle(path, ExpressiveShapes.COOKIE_9, b.exactCenterX(), b.exactCenterY(), r * (1f - 0.08f * held), 40f * held);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final class Title extends Drawable {
        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final String words;
        private final float density;
        private final int room;
        private final boolean rtl;

        Title(String words, Typeface face, int color, float density, int room, boolean rtl) {
            this.words = words;
            this.density = density;
            this.room = room;
            this.rtl = rtl;
            paint.setColor(color);
            paint.setTypeface(Typeface.create(face == null ? Typeface.DEFAULT : face, Typeface.BOLD));
            // Large type as it is: with a big font size on the phone it would run out of its room.
            paint.setTextSize(26 * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float side = 20 * density;
            CharSequence s = TextUtils.ellipsize(words, paint, b.width() - 2 * side, TextUtils.TruncateAt.END);
            float w = paint.measureText(s, 0, s.length());
            float middle = b.bottom - room * 0.56f;
            canvas.drawText(s, 0, s.length(), rtl ? b.right - side - w : b.left + side,
                    middle - (paint.ascent() + paint.descent()) / 2f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Shapes behind a list's rows, drawn by the list, and only again when one of them moved. */
    private abstract static class Behind extends Drawable {
        final ViewGroup list;
        final float density;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final RectF rect = new RectF();
        private final float[] radii = new float[8];
        private long seen;

        Behind(ViewGroup list, float density, int color) {
            this.list = list;
            this.density = density;
            paint.setColor(color);
        }

        /** Whether anything moved since the last time. */
        boolean follow() {
            long now = list.getChildCount();
            for (int i = 0, n = list.getChildCount(); i < n; i++) {
                View c = list.getChildAt(i);
                now = now * 31 + Math.round(c.getX());
                now = now * 31 + Math.round(c.getY());
                now = now * 31 + c.getWidth();
                now = now * 31 + c.getHeight();
                now = now * 31 + c.getVisibility();
            }
            if (now == seen) return false;
            seen = now;
            invalidateSelf();
            return true;
        }

        /** {@link #rect} with its top and its bottom corners. */
        void tile(Canvas canvas, float a, float b) {
            float most = Math.min(rect.width(), rect.height()) / 2f;
            a = Math.min(a, most);
            b = Math.min(b, most);
            radii[0] = radii[1] = radii[2] = radii[3] = a;
            radii[4] = radii[5] = radii[6] = radii[7] = b;
            path.rewind();
            path.addRoundRect(rect, radii, Path.Direction.CW);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Each comment with its replies as one card: a tile for every row, joined within the thread
     * and with the group's large corners around it. The sort button above them gets a pill.
     */
    private static final class Threads extends Behind {
        private static final int OTHER = 0, COMMENT = 1, PART = 2;
        private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG), liked = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path cookie = new Path();

        Threads(ViewGroup list, float density, int color, int pillColor, int likedColor) {
            super(list, density, color);
            pill.setColor(pillColor);
            liked.setColor(likedColor);
        }

        /** The part of a comment's row that holds all of it, or null for another kind of row. */
        static ViewGroup whole(View row) {
            if (!(row instanceof ViewGroup)) return null;
            ViewGroup g = (ViewGroup) row;
            for (int i = 0; i < g.getChildCount(); i++) {
                View v = g.getChildAt(i);
                if (v instanceof ViewGroup && v.getWidth() == row.getWidth() && v.getHeight() == row.getHeight()
                        && ((ViewGroup) v).getChildCount() > 0) return (ViewGroup) v;
            }
            return null;
        }

        /** How far a view is from the side reading starts at. */
        private float start(View v, int width) {
            return list.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? width - v.getRight() : v.getLeft();
        }

        private int kind(View row) {
            if (row == null || row.getVisibility() != View.VISIBLE || row.getHeight() < 16 * density) return OTHER;
            ViewGroup all = whole(row);
            if (all != null) {
                // By the words: Litho takes the picture out while it's scrolled off a tall comment.
                View words = null;
                for (int i = 0; i < all.getChildCount(); i++) {
                    View v = all.getChildAt(i);
                    if (v instanceof ViewGroup && (words == null || v.getWidth() > words.getWidth())) words = v;
                }
                if (words == null || words.getWidth() < row.getWidth() * 0.4f) return OTHER;
                return start(words, row.getWidth()) < 72 * density ? COMMENT : PART;
            }
            // "View more replies" is one button, set in as far as the replies are.
            if (!row.isClickable() || row.getHeight() > 64 * density) return OTHER;
            ViewGroup g = row instanceof ViewGroup ? (ViewGroup) row : null;
            return g == null || g.getChildCount() == 0 || start(g.getChildAt(0), row.getWidth()) >= 36 * density
                    ? PART : OTHER;
        }

        @Override
        public void draw(Canvas canvas) {
            float side = 8 * density, half = 1.5f * density, inner = 6 * density, outer = 22 * density;
            int n = list.getChildCount();
            int kind = n > 0 ? kind(list.getChildAt(0)) : OTHER;
            for (int i = 0; i < n; i++) {
                View c = list.getChildAt(i);
                int next = i + 1 < n ? kind(list.getChildAt(i + 1)) : OTHER;
                if (kind == OTHER) {
                    sort(canvas, c);
                } else {
                    rect.set(side, c.getY() + half, list.getWidth() - side, c.getY() + c.getHeight() - half);
                    tile(canvas, kind == COMMENT ? outer : inner, next == PART ? inner : outer);
                    like(canvas, c);
                }
                kind = next;
            }
        }

        /** The one small button in a row of its own over the comments. */
        private void sort(Canvas canvas, View row) {
            if (!(row instanceof ViewGroup) || ((ViewGroup) row).getChildCount() != 1) return;
            View b = ((ViewGroup) row).getChildAt(0);
            float h = 32 * density;
            if (!b.isClickable() || b.getWidth() > row.getWidth() / 2 || b.getHeight() < h || b.getHeight() > 56 * density) return;
            float middle = row.getY() + b.getY() + b.getHeight() / 2f, x = row.getX() + b.getX();
            rect.set(x, middle - h / 2f, x + b.getWidth(), middle + h / 2f);
            canvas.drawRoundRect(rect, 10 * density, 10 * density, pill);
        }

        /** A cookie behind a liked comment's heart. */
        private void like(Canvas canvas, View row) {
            ViewGroup all = whole(row);
            if (all == null) return;
            for (int i = 0; i < all.getChildCount(); i++) {
                View b = all.getChildAt(i);
                if (!(b instanceof ViewGroup) || !b.isClickable() || b.getWidth() > 72 * density) continue;
                View icon = ((ViewGroup) b).getChildCount() > 0 ? ((ViewGroup) b).getChildAt(0) : null;
                if (!(icon instanceof ImageView) || !(icon.isSelected() || icon.isActivated())) continue;
                inCircle(cookie, ExpressiveShapes.COOKIE_9, row.getX() + b.getX() + icon.getX() + icon.getWidth() / 2f,
                        row.getY() + b.getY() + icon.getY() + icon.getHeight() / 2f, 17 * density, 0f);
                canvas.drawPath(cookie, liked);
            }
        }
    }
}
