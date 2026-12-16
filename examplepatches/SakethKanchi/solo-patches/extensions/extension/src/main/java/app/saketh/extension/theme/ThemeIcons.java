package app.saketh.extension.theme;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.SparseIntArray;
import android.view.View;
import android.widget.ImageView;
import app.saketh.extension.controls.PatchSettings;

public final class ThemeIcons {
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";
    private static final SparseIntArray[] PACKS = new SparseIntArray[CommunityTheme.values().length];

    private ThemeIcons() {}

    public static int resource(Context context, int original) {
        CommunityTheme pack = PatchSettings.iconPack();
        if (pack == null || original >>> 24 != 0x7f) return original;
        Context app = PatchSettings.context;
        if (!app.getPackageName().equals(context.getPackageName())) return original;
        return pack(pack, app).get(original, original);
    }

    public static Drawable drawable(Context context, int original) {
        return context.getDrawable(resource(context, original));
    }

    public static Drawable readerRowDrawable(TypedArray attributes, int index, View row) {
        Context context = row.getContext();
        int stock = attributes.getResourceId(index, 0);
        int themed = resource(context, stock);
        return stock == themed ? attributes.getDrawable(index) : context.getDrawable(themed);
    }

    public static Drawable stockDrawable(Resources resources, int original, Resources.Theme theme) {
        Context app = PatchSettings.context;
        return resources.getDrawable(app == null ? original : resource(app, original), theme);
    }

    public static void xmlSource(ImageView view, AttributeSet attributes) {
        if (attributes == null || PatchSettings.iconPack() == null) return;
        int stock = attributes.getAttributeResourceValue(ANDROID, "src", 0);
        int themed = resource(view.getContext(), stock);
        if (themed != stock) view.setImageDrawable(view.getContext().getDrawable(themed));
    }

    private static synchronized SparseIntArray pack(CommunityTheme theme, Context app) {
        int index = theme.ordinal();
        SparseIntArray cached = PACKS[index];
        if (cached != null) return cached;
        Resources resources = app.getResources();
        String pkg = app.getPackageName();
        TypedArray stock = resources.obtainTypedArray(resources.getIdentifier("saketh_icons_stock", "array", pkg));
        try {
            TypedArray themed = resources.obtainTypedArray(resources.getIdentifier("saketh_icons_" + theme.id, "array", pkg));
            try {
                SparseIntArray mapped = new SparseIntArray(stock.length());
                for (int i = 0; i < stock.length(); i++) {
                    mapped.put(stock.getResourceId(i, 0), themed.getResourceId(i, 0));
                }
                PACKS[index] = mapped;
                return mapped;
            } finally {
                themed.recycle();
            }
        } finally {
            stock.recycle();
        }
    }
}
