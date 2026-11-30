package app.eviepatches.extension;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.InsetDrawable;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class IconSizing {
    private static final String PREFIX = EviePreferences.ICON_SIZE_PREFIX;
    private static final int MIN = 50;
    private static final int MAX = 125;
    private static final int STEP = 5;
    private static final Map<Drawable, Artwork> SCALES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ViewGroup, ComponentName> DRAWER = new WeakHashMap<>();

    private static final class Artwork {
        final ComponentName component;
        float scale;

        Artwork(ComponentName component, float scale) {
            this.component = component;
            this.scale = scale;
        }
    }

    private IconSizing() {}

    private static int percent(Context context, ComponentName component) {
        int value = EvieAppearance.preferences(context).getInt(PREFIX + component.flattenToString(), 100);
        if (value < MIN || value > MAX || value % STEP != 0) {
            throw new IllegalStateException("Invalid icon size for " + component.flattenToShortString());
        }
        return value;
    }

    public static void shortcut(TextView view) {
        Object item = view.getTag();
        if (item == null) return;
        try {
            if (item.getClass().getField("itemType").getInt(item) != 0) return;
            ComponentName component = (ComponentName) item.getClass().getMethod("getTargetComponent").invoke(item);
            if (component == null) return;
            Drawable drawable = view.getCompoundDrawables()[1];
            if (drawable == null) return;
            if (drawable.getClass().getName().equals("com.voxel.launcher3.PreloadIconDrawable")) {
                Field icon = drawable.getClass().getDeclaredField("mIcon");
                icon.setAccessible(true);
                drawable = (Drawable) icon.get(drawable);
            }
            if (drawable instanceof LayerDrawable) drawable = ((LayerDrawable) drawable).getDrawable(0);
            SCALES.put(drawable, new Artwork(component, percent(view.getContext(), component) / 100f));
        } catch (ReflectiveOperationException error) {
            report(view.getContext(), "Could not apply icon size.", error);
        }
    }

    public static void begin(Drawable drawable, Canvas canvas) {
        canvas.save();
        Artwork artwork = SCALES.get(drawable);
        if (artwork == null || artwork.scale == 1f || FolderRendering.inPreview()) return;
        Rect bounds = drawable.getBounds();
        canvas.scale(artwork.scale, artwork.scale, bounds.exactCenterX(), bounds.exactCenterY());
    }

    public static void end(Canvas canvas) {
        canvas.restore();
    }

    public static void drawer(ViewGroup view, Uri uri) {
        String pack = uri.getQueryParameter("pn");
        String activity = uri.getQueryParameter("an");
        ComponentName component = pack == null || activity == null ? null : new ComponentName(pack, activity);
        if (component == null) DRAWER.remove(view); else DRAWER.put(view, component);
        scaleDrawer(view, component == null ? 1f : percent(view.getContext(), component) / 100f);
    }

    private static void scaleDrawer(ViewGroup view, float scale) {
        View icon = view.getChildAt(0);
        icon.setScaleX(scale);
        icon.setScaleY(scale);
        view.setClipChildren(false);
        view.setClipToPadding(false);
    }

    private static void refresh(ComponentName component, float scale) {
        synchronized (SCALES) {
            for (Map.Entry<Drawable, Artwork> entry : SCALES.entrySet()) {
                if (component.equals(entry.getValue().component)) {
                    entry.getValue().scale = scale;
                    entry.getKey().invalidateSelf();
                }
            }
        }
        for (Map.Entry<ViewGroup, ComponentName> entry : DRAWER.entrySet()) {
            if (component.equals(entry.getValue())) scaleDrawer(entry.getKey(), scale);
        }
    }

    private static Field field(Object object, String name) throws ReflectiveOperationException {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    public static void addOption(Object adapter) {
        try {
            Field field = field(adapter, "mItems");
            List<?> original = (List<?>) field.get(adapter);
            if (!original.contains(2)) return;
            List<Integer> items = new ArrayList<>();
            for (Object value : original) items.add(Integer.class.cast(value));
            int uninstall = items.indexOf(3);
            items.add(uninstall < 0 ? items.size() : uninstall, 4);
            field.set(adapter, items);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not add Evie's icon size setting.", error);
        }
    }

    public static boolean option(Object adapter, Object holder, int position) {
        try {
            int type = (Integer) adapter.getClass().getMethod("getItemViewType", int.class).invoke(adapter, position);
            if (type != 4) return false;
            Object fragment = null;
            for (Field outer : adapter.getClass().getDeclaredFields()) {
                if (outer.getType().getName().equals("com.voxel.simplesearchlauncher.appoptions.AppOptionsFragment")) {
                    outer.setAccessible(true);
                    fragment = outer.get(adapter);
                    break;
                }
            }
            if (fragment == null) throw new IllegalStateException("Missing Evie app options fragment.");
            Object target = fragment;
            Object item = field(fragment, "mItemInfo").get(fragment);
            ComponentName component = (ComponentName) item.getClass().getMethod("getTargetComponent").invoke(item);
            if (component == null) throw new IllegalStateException("Missing app component for icon size.");
            View row = (View) holder.getClass().getField("itemView").get(holder);
            TextView label = row.findViewById(EvieAppearance.id(row.getContext(), "label"));
            label.setText("Icon size: " + percent(row.getContext(), component) + "%");
            ImageView icon = row.findViewById(EvieAppearance.id(row.getContext(), "icon"));
            Drawable symbol = row.getContext().getDrawable(android.R.drawable.ic_menu_crop).mutate();
            symbol.setTint(label.getCurrentTextColor());
            icon.setImageDrawable(new InsetDrawable(symbol, dp(row.getContext(), 8)));
            row.findViewById(EvieAppearance.id(row.getContext(), "list_divider")).setVisibility(View.VISIBLE);
            row.setOnClickListener(view -> choose(target, row.getContext(), component, label));
            return true;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not bind Evie's icon size setting.", error);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void choose(Object fragment, Context context, ComponentName component, TextView label) {
        final Drawable artwork;
        try {
            ImageView source = (ImageView) field(fragment, "mIconImageView").get(fragment);
            Drawable sourceArtwork = source.getDrawable();
            if (sourceArtwork == null || sourceArtwork.getConstantState() == null) {
                report(context, "Could not preview this app's icon.", new IllegalStateException("Missing app artwork."));
                return;
            }
            artwork = sourceArtwork.getConstantState().newDrawable(context.getResources());
        } catch (ReflectiveOperationException error) {
            report(context, "Could not open icon size settings.", error);
            return;
        }
        ImageView preview = new ImageView(context);
        preview.setContentDescription("Icon size preview");
        preview.setImageDrawable(artwork);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        SizeEditor.show(context, "Icon size", "App artwork",
                "Applies to this app only. Labels, grid cells and touch targets stay unchanged. "
                        + "Closed-folder previews have their own size setting.",
                preview, percent(context, component), size -> {
            SharedPreferences.Editor editor = EvieAppearance.preferences(context).edit();
            String key = PREFIX + component.flattenToString();
            if (size == 100) editor.remove(key); else editor.putInt(key, size);
            if (!EvieAppearance.save(context, editor)) return false;
            refresh(component, size / 100f);
            label.setText("Icon size: " + size + "%");
            EvieAppearance.reload(context);
            try {
                fragment.getClass().getMethod("runExitAnimation").invoke(fragment);
            } catch (ReflectiveOperationException error) {
                report(context, "Icon size saved. Close the menu to see the change.", error);
            }
            return true;
        });
    }

    private static void report(Context context, String message, Exception error) {
        Log.e("EviePatches", message, error);
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
