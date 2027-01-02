package app.noam.extension.bump;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;

import kotlin.jvm.functions.Function1;

/**
 * Noam's Patches as its own item in Bump's settings list, right above Personalization, so Bump's own gap sits
 * around it like any other row. The patch makes this class one of Bump's composable item lambdas (it adds the
 * renamed three-argument function interface, whose method is invoke(scope, composer, changed)), and the item
 * draws an Android view through Bump's copy of Compose's AndroidView: Bump's card, with a glowing gold edge.
 */
public final class SettingsItem {
    static final int GOLD_LIGHT = 0xFFF7DC8A;
    static final int GOLD = 0xFFE0B24A;
    static final int GOLD_DARK = 0xFFC8902E;
    private static final Function1<Object, Object> FACTORY = context -> row((Context) context);
    private static Method androidView;
    private static boolean failed;

    public SettingsItem() {
    }

    /** The patch puts the class of Bump's AndroidView(factory, modifier, update, composer, changed, defaults) here. */
    static String androidViewClass() {
        return "";
    }

    /** And its method name. */
    static String androidViewMethod() {
        return "";
    }

    public Object invoke(Object scope, Object composer, Object changed) {
        try {
            // Defaults 0b110: Bump's own default modifier and no update step.
            androidView().invoke(null, FACTORY, null, null, composer, 0, 6);
        } catch (Throwable error) {
            if (!failed) Log.e("NoamPatches", "The Noam's Patches row can't be drawn", error);
            failed = true;
        }
        // Bump's copy of kotlin.Unit is renamed; the caller ignores the result.
        return null;
    }

    private static Method androidView() throws Exception {
        if (androidView != null) return androidView;
        Class<?> type = Class.forName(androidViewClass(), true, SettingsItem.class.getClassLoader());
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(androidViewMethod()) && method.getParameterTypes().length == 6) {
                method.setAccessible(true);
                androidView = method;
                return method;
            }
        }
        throw new NoSuchMethodException(androidViewClass() + "." + androidViewMethod());
    }

    /** Bump's settings card, measured off its own rows: 16 dp from the edges, 20 dp text inset, 18 dp corners. */
    private static View row(Context context) {
        FrameLayout root = new FrameLayout(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                // AndroidView hands over "at most the list's width"; a settings row always takes all of it.
                super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthSpec), MeasureSpec.EXACTLY), heightSpec);
            }
        };
        // No side margin of its own: Bump's list already keeps every row 16 dp from the screen edges.
        root.setClipChildren(false);
        root.setClipToPadding(false);

        GlowCard card = new GlowCard(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(Ui.dp(context, 20), Ui.dp(context, 17), Ui.dp(context, 22), Ui.dp(context, 17));
        card.setOnClickListener(view -> new SettingsEntry().invoke());

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(context, "Noam's Patches", 17, Ui.TEXT, true));
        TextView subtitle = Ui.text(context, "Mod settings", 14, Ui.CARD_SUBTEXT, false);
        subtitle.setPadding(0, Ui.dp(context, 2), 0, 0);
        texts.addView(subtitle);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int arrowId = context.getResources().getIdentifier("ic_arrow_next", "drawable", context.getPackageName());
        if (arrowId != 0) {
            ImageView arrow = new ImageView(context);
            Drawable icon = context.getDrawable(arrowId);
            if (icon != null) icon.setTint(Ui.MUTED);
            arrow.setImageDrawable(icon);
            int size = Ui.dp(context, 22);
            card.addView(arrow, new LinearLayout.LayoutParams(size, size));
        }
        root.addView(card, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return root;
    }

    /** Bump's card fill, a thin gold edge and a soft gold glow inside it (a view can't draw outside itself). */
    private static final class GlowCard extends LinearLayout {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final float radius;

        GlowCard(Context context) {
            super(context);
            setWillNotDraw(false);
            // BlurMaskFilter only draws in software.
            setLayerType(LAYER_TYPE_SOFTWARE, null);
            radius = Ui.dp(context, 18);
            fill.setColor(0xFFFCFBFA);
            glow.setStyle(Paint.Style.STROKE);
            glow.setStrokeWidth(Ui.dp(context, 4));
            glow.setColor(GOLD);
            glow.setAlpha(150);
            glow.setMaskFilter(new BlurMaskFilter(Ui.dp(context, 5), BlurMaskFilter.Blur.INNER));
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(Ui.dp(context, 1.5f));
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            edge.setShader(new LinearGradient(0, 0, width, height,
                    new int[] {GOLD_LIGHT, GOLD, GOLD_DARK, GOLD_LIGHT}, null, Shader.TileMode.CLAMP));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float inset = edge.getStrokeWidth() / 2f;
            bounds.set(inset, inset, getWidth() - inset, getHeight() - inset);
            canvas.drawRoundRect(bounds, radius, radius, fill);
            canvas.drawRoundRect(bounds, radius, radius, glow);
            canvas.drawRoundRect(bounds, radius, radius, edge);
            super.onDraw(canvas);
        }
    }
}
