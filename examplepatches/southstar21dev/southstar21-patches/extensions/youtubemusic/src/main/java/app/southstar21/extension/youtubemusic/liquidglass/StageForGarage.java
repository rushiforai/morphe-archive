package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.RectF;
import android.view.View;
import android.widget.FrameLayout;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import app.southstar21.extension.shared.bar.GarageStage;

/**
 * {@link LookStage} as the garage wants it, drawing a draft's values. Where the garage gives it less
 * height than the look needs (landscape, the largest sizes), the whole stage is scaled down, so
 * nothing is cut off.
 */
@SuppressLint("ViewConstructor")
final class StageForGarage extends FrameLayout implements GarageStage, LookStage.Looks {
    private final Supplier<Map<String, Integer>> values;
    private final LookStage stage;
    private NavbarStyle bar, miniPlayer;
    private int seen;
    private boolean dark = true;
    /** How far down the garage's buttons reach, in px. */
    private int room;

    StageForGarage(Context context, Supplier<Map<String, Integer>> values) {
        super(context);
        this.values = values;
        setClipChildren(false);
        stage = new LookStage(context, this);
        addView(stage);
    }

    /** The stored glass can change under a stage that shows it, on the Liquid Glass page. */
    private void follow() {
        if (seen == LiquidGlassNavBarPatch.changes) return;
        seen = LiquidGlassNavBarPatch.changes;
        bar = null;
        miniPlayer = null;
    }

    @Override
    public NavbarStyle bar() {
        follow();
        if (bar == null) bar = NavbarStyle.of(quiet(), false);
        return bar;
    }

    @Override
    public NavbarStyle miniPlayer() {
        follow();
        if (miniPlayer == null) miniPlayer = NavbarStyle.of(quiet(), true);
        return miniPlayer;
    }

    /** The values without the buzz: a stage that acts out a glide mustn't tick on its own. */
    private Map<String, Integer> quiet() {
        Map<String, Integer> look = new HashMap<>(values.get());
        look.put(GlassLook.HAPTICS, 0);
        return look;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        // Too low for both rows under the buttons: drawn smaller, so nothing is cut off or covered.
        int solid = stage.solidHeight();
        float top = room > 0 ? room : 8 * getResources().getDisplayMetrics().density;
        float free = room > 0 ? height - room : height - top;
        float scale = height > 0 && free < solid ? Math.max(0.1f, free / solid) : 1f;
        stage.room = Math.round(room / scale);
        stage.setPivotX(0f);
        stage.setPivotY(0f);
        stage.setScaleX(scale);
        stage.setScaleY(scale);
        stage.measure(MeasureSpec.makeMeasureSpec(Math.round(width / scale), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(height / scale), MeasureSpec.EXACTLY));
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        stage.layout(0, 0, stage.getMeasuredWidth(), stage.getMeasuredHeight());
    }

    @Override
    public void setButtonRoom(int px) {
        room = px;
        requestLayout();
    }

    @Override
    public View view() {
        return this;
    }

    @Override
    public void changed() {
        bar = null;
        miniPlayer = null;
        requestLayout();
        stage.refresh();
    }

    @Override
    public void setDark(boolean dark) {
        this.dark = dark;
        stage.setBright(!dark);
    }

    @Override
    public boolean isDark() {
        return dark;
    }

    @Override
    public void selectTab(float place) {
        stage.selectTab(place);
    }

    @Override
    public void glide(boolean on) {
        stage.glide(on);
    }

    @Override
    public void bar(RectF into) {
        stage.bar(into);
        float scale = stage.getScaleX();
        into.set(into.left * scale, into.top * scale, into.right * scale, into.bottom * scale);
    }
}
