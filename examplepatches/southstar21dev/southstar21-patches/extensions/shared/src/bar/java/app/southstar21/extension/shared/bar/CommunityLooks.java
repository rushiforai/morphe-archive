package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;

/** The looks of a garage, as Community shares and shows them: the kit's glass one, or an app's own. */
public class CommunityLooks implements CommunityApp.Looks {
    private static final String[] BACKDROPS = {"Colors", "White", "Black"};

    /** The garage they are from. {@code activity} is null where nothing is shown or put in use. */
    protected GarageSource garage(Activity activity) {
        return GarageKind.GLASS;
    }

    // region Codes

    @Override
    public String canonical(String code) {
        Map<String, Integer> values = values(code);
        return values != null ? garage(null).codes().write(values) : null;
    }

    @Override
    public String problem(String code) {
        try {
            garage(null).codes().read(code);
            return null;
        } catch (LookCode.BadCode e) {
            return e.getMessage();
        }
    }

    @Override
    public Map<String, Integer> values(String code) {
        try {
            return garage(null).codes().read(code);
        } catch (LookCode.BadCode e) {
            return null;
        }
    }

    @Override
    public String roundness() {
        return BarStyle.ROUNDNESS.key;
    }

    @Override
    public List<String> starters() {
        GarageSource garage = garage(null);
        List<String> codes = new ArrayList<>();
        for (String name : garage.looks().keySet()) codes.add(garage.codes().write(garage.look(name)));
        return codes;
    }

    @Override
    public String barCode() {
        GarageSource garage = garage(null);
        return garage.codes().write(garage.stored());
    }

    // endregion

    // region The garage

    @Override
    public List<String[]> saved() {
        List<String[]> out = new ArrayList<>();
        for (SavedLooks.Build build : SavedLooks.all(garage(null).codes())) {
            if (values(build.code) != null) out.add(new String[]{build.name, build.code});
        }
        return out;
    }

    @Override
    public boolean isSaved(String code) {
        String own = canonical(code);
        for (SavedLooks.Build build : SavedLooks.all(garage(null).codes())) if (build.code.equals(own)) return true;
        return false;
    }

    @Override
    public String save(String name, String code) {
        String own = canonical(code);
        if (own == null || isSaved(own)) return null;
        List<SavedLooks.Build> added = SavedLooks.add(name, own);
        return added.size() > 1 ? added.get(added.size() - 1).name : null;
    }

    @Override
    public void tryInGarage(Activity activity, String name, String code) {
        Map<String, Integer> values = values(code);
        if (values != null) Garage.openWithLook(activity, garage(activity), name, values);
    }

    // endregion

    // region Stages

    @Override
    public String[] backdrops() {
        return BACKDROPS;
    }

    /** How much of the stage's bar is something round next to it, which a cut-out of the bar leaves out. */
    protected float besideDp() {
        return 0f;
    }

    /** Puts {@link #backdrops} number {@code index} behind the bar. */
    protected void backdrop(GarageStage stage, GarageSource garage, int index, boolean dark) {
        stage.setDark(index == 0 ? dark : index == 2);
        if (index == 0) stage.setPicture(garage.pictureNow());
        else stage.setPicture(plain(index == 1 ? 0xFFFFFFFF : 0xFF000000));
    }

    @Override
    public CommunityApp.Stage stage(Activity activity, String code, int cornerPx, boolean live) {
        Map<String, Integer> read = values(code);
        if (read == null) return null;
        GarageSource garage = garage(activity);
        // What a code leaves out is as it is here.
        Map<String, Integer> values = new HashMap<>(garage.defaults());
        values.putAll(garage.known(read));
        return new OnStage(activity, garage, values, cornerPx, live);
    }

    /** The bar in a box: a live one fills it, a still is laid out as wide as the screen and made to fit. */
    private final class OnStage implements CommunityApp.Stage {
        private final Activity activity;
        private final GarageSource garage;
        private final Map<String, Integer> values;
        private final boolean live, dark;
        private final Box box;
        private GarageStage stage;
        private float scale = 1f;
        private int backdrop;
        private Bitmap poster;

        OnStage(Activity activity, GarageSource garage, Map<String, Integer> values, int cornerPx, boolean live) {
            this.activity = activity;
            this.garage = garage;
            this.values = values;
            this.live = live;
            dark = BarKit.app().garageDark(activity);
            box = new Box(this, activity, cornerPx);
            if (!live) return;
            stage = garage.stage(activity, () -> values, garage.pictureNow());
            stage.setDark(dark);
            box.addView(stage.view(), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            garage.picture(picture -> {
                if (backdrop == 0) stage.setPicture(picture);
            });
        }

        void make() {
            if (stage != null || !box.isAttachedToWindow() || box.getWidth() == 0) return;
            Bitmap picture = poster != null ? poster : garage.pictureNow();
            if (picture == null) {
                garage.picture(ready -> {
                    if (ready != null && stage == null) box.post(this::make);
                });
                return;
            }
            int wide = activity.getResources().getDisplayMetrics().widthPixels;
            scale = box.getWidth() / (float) wide;
            int tall = (int) Math.ceil(box.getHeight() / scale);
            stage = garage.still(activity, values, picture, tall);
            stage.setDark(dark);
            View view = stage.view();
            view.setClipToOutline(false);
            view.setPivotX(0);
            view.setPivotY(0);
            view.setScaleX(scale);
            view.setScaleY(scale);
            view.setAlpha(0f);
            // Kept as a picture from here on, not from the start: Android lights a layer for where it was made,
            // and far down a page the bar's shadow would fall well below it.
            box.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            box.addView(view, new FrameLayout.LayoutParams(wide, tall, Gravity.TOP | Gravity.LEFT));
            view.animate().alpha(1f).setDuration(Motion.SHORT).start();
        }

        @Override
        public View view() {
            return box;
        }

        @Override
        public void poster(int index) {
            poster = CommunityLooks.poster(index);
        }

        @Override
        public void backdrop(int index) {
            backdrop = index;
            if (stage != null) CommunityLooks.this.backdrop(stage, garage, index, dark);
        }

        @Override
        public float barShape(RectF out) {
            if (stage == null || stage.view().getWidth() == 0) return -1f;
            stage.bar(out);
            out.right -= besideDp() * activity.getResources().getDisplayMetrics().density;
            if (out.width() <= 0f || out.height() <= 0f) return -1f;
            Integer round = values.get(roundness());
            float radius = out.height() / 2f * (round != null ? round : 100) / 100f;
            View view = stage.view();
            out.set(view.getLeft() + out.left * scale, view.getTop() + out.top * scale,
                    view.getLeft() + out.right * scale, view.getTop() + out.bottom * scale);
            return radius * scale;
        }

        @Override
        public float topCut() {
            return 0f;
        }
    }

    /** What holds a stage. A still is made here once it can be seen, one a frame, and kept as a picture. */
    @SuppressLint({"ViewConstructor", "RtlHardcoded"})
    private static final class Box extends FrameLayout {
        private final OnStage owner;
        private final Rect seen = new Rect();
        private boolean queued;
        private final ViewTreeObserver.OnPreDrawListener watch = this::beforeDraw;

        Box(OnStage owner, Activity activity, int cornerPx) {
            super(activity);
            this.owner = owner;
            // A picture of the bar, placed by its top left corner: left to right whatever the page is.
            setLayoutDirection(LAYOUT_DIRECTION_LTR);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            setBackground(Garage.round(owner.dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC, cornerPx));
            setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            setClipToOutline(true);
        }

        private boolean beforeDraw() {
            if (owner.stage == null && !queued && getWidth() > 0 && getGlobalVisibleRect(seen)) {
                queued = true;
                BuildQueue.enqueue(() -> {
                    // Gone from the window by its turn: it asks again once it's back.
                    if (!isAttachedToWindow()) queued = false;
                    else owner.make();
                });
            }
            return true;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (owner.stage == null) queued = false;
            getViewTreeObserver().addOnPreDrawListener(watch);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(watch);
            super.onDetachedFromWindow();
        }

        /** A still is a picture: touches go to what holds it. */
        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            return !owner.live;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }
    }

    // endregion

    // region Pictures

    /** One color, for a stage that fills itself with it. */
    private static Bitmap plain(int color) {
        Bitmap one = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
        one.eraseColor(color);
        return one;
    }

    /** Each poster's two colors: Instagram's builds stand on the same ones. */
    private static final int[][] POSTERS = {
            {0xFFFF7E5F, 0xFFFEB47B}, {0xFF2193B0, 0xFF6DD5ED}, {0xFF8E2DE2, 0xFF4A00E0}, {0xFF11998E, 0xFF38EF7D},
            {0xFFF7971E, 0xFFFFD200}, {0xFFFC466B, 0xFF3F5EFB}, {0xFF00C6FF, 0xFF0072FF}, {0xFFDA4453, 0xFF89216B}};
    private static final Bitmap[] DRAWN = new Bitmap[POSTERS.length];

    /** A gradient with a sun and slanted stripes, for the glass to bend. Drawn once. */
    private static Bitmap poster(int index) {
        int at = Math.floorMod(index, POSTERS.length);
        if (DRAWN[at] != null) return DRAWN[at];
        int size = 480;
        Bitmap poster = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(poster);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, size, size, POSTERS[at][0], POSTERS[at][1], Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, size, size, paint);
        float x = size * 0.72f, y = size * 0.3f, r = size * 0.17f;
        paint.setShader(new RadialGradient(x, y, r, 0xD9FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(null);
        paint.setColor(0x33FFFFFF);
        paint.setStrokeWidth(size * 0.024f);
        float step = size * 0.112f, from = size * 0.42f;
        for (int i = -6; i * step < size + step; i++) {
            canvas.drawLine(i * step, size, i * step + (size - from) * 1.1f, from, paint);
        }
        DRAWN[at] = poster;
        return poster;
    }

    // endregion
}
