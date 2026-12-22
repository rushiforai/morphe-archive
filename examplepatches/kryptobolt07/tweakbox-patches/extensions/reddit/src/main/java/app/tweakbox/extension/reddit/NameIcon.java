package app.tweakbox.extension.reddit;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.widget.ImageView;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.resource;

/** A round community icon or avatar that shows its own default whenever no picture is loaded. */
final class NameIcon extends ImageView {
    /** The orange of Reddit's own community icon. */
    private static final int COMMUNITY = 0xFFFF4500;

    private Drawable fallback;
    private String bound;

    NameIcon(Context context) {
        super(context);
        setScaleType(ScaleType.CENTER_CROP);
    }

    /** Glide clears the view while it loads and after a failure. Both keep the default visible. */
    @Override
    public void setImageDrawable(Drawable picture) {
        super.setImageDrawable(picture == null ? fallback : picture);
    }

    void bind(String url, Drawable whenMissing) {
        String next = url == null ? "" : url;
        if (next.equals(bound) && whenMissing == fallback) return;
        bound = next;
        fallback = whenMissing;
        ChatPeople.bindRound(this, next);
    }

    /** Reddit's own icon for a community that has none: a white r/ on an orange circle. */
    static Drawable community(Context context) {
        try {
            return badge(context, COMMUNITY, resource(context, "drawable", "community_default"), 0, 0);
        } catch (RuntimeException missing) {
            return badge(context, COMMUNITY, icon(context, "icon_community"), 0xFFFFFFFF, 6);
        }
    }

    /** A muted glyph for rows that never have a picture. */
    static Drawable plain(Context context, String name) {
        return badge(context, color(context, "rdt_field_color"), icon(context, name),
                color(context, "rdt_meta_text_color"), 6);
    }

    private static Drawable badge(Context context, int fill, int glyph, int tint, int inset) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(fill);
        Drawable mark = context.getDrawable(glyph);
        if (mark == null) return circle;
        if (tint != 0) {
            mark = mark.mutate();
            mark.setTint(tint);
        }
        LayerDrawable both = new LayerDrawable(new Drawable[]{circle, mark});
        int pad = dp(context, inset);
        both.setLayerInset(1, pad, pad, pad, pad);
        return both;
    }
}
