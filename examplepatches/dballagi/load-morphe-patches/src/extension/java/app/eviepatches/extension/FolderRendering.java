package app.eviepatches.extension;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class FolderRendering {
    static final String SIZE = EviePreferences.FOLDER_SIZE;
    private static final ThreadLocal<ArrayDeque<Scope>> SCOPES = ThreadLocal.withInitial(ArrayDeque::new);

    private FolderRendering() {}

    private static final class Scope {
        final Canvas canvas;
        final int save;
        Scope(Canvas canvas) {
            this.canvas = canvas;
            save = canvas.save();
        }
    }

    static int percent(Context context) {
        int value = EvieAppearance.preferences(context).getInt(SIZE, 100);
        if (value < 50 || value > 125 || value % 5 != 0) throw new IllegalStateException("Invalid folder icon size.");
        return value;
    }

    static boolean inPreview() {
        return !SCOPES.get().isEmpty();
    }

    public static void prepare(View folder) {
        ((ViewGroup) folder).setClipChildren(false);
        if (folder.getParent() instanceof ViewGroup) {
            ((ViewGroup) folder.getParent()).setClipChildren(false);
        }
        ImageView background = folder.findViewById(EvieAppearance.id(folder.getContext(), "preview_background"));
        float scale = percent(folder.getContext()) / 100f;
        if (background.getScaleX() != scale) {
            background.setScaleX(scale);
            background.setScaleY(scale);
        }
    }

    public static void begin(View folder, Canvas canvas) {
        SCOPES.get().push(new Scope(canvas));
        View background = folder.findViewById(EvieAppearance.id(folder.getContext(), "preview_background"));
        canvas.scale(background.getScaleX(), background.getScaleY(), background.getLeft() + background.getWidth() / 2f,
                background.getTop() + background.getHeight() / 2f);
    }

    public static void end() {
        Scope scope = SCOPES.get().pop();
        scope.canvas.restoreToCount(scope.save);
    }

    static ImageView preview(Context context) throws ReflectiveOperationException {
        Class<?> state = Class.forName("com.voxel.launcher3.LauncherAppState");
        Object cache = state.getMethod("getIconCache").invoke(state.getMethod("getInstance").invoke(null));
        Class<?> userType = Class.forName("com.voxel.launcher3.compat.UserHandleCompat");
        Object user = userType.getMethod("myUserHandle").invoke(null);
        List<Drawable> icons = new ArrayList<>();
        Intent launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo app : context.getPackageManager().queryIntentActivities(launch, 0)) {
            Intent intent = new Intent(launch).setClassName(app.activityInfo.packageName, app.activityInfo.name);
            Bitmap bitmap = (Bitmap) cache.getClass().getMethod("getIcon", Intent.class, userType).invoke(cache, intent, user);
            icons.add(new BitmapDrawable(context.getResources(), bitmap));
            if (icons.size() == 4) break;
        }
        return new ClosedPreview(context, icons);
    }

    private static final class ClosedPreview extends ImageView {
        final List<Drawable> icons;
        ClosedPreview(Context context, List<Drawable> icons) {
            super(context);
            this.icons = icons;
            setScaleType(ScaleType.FIT_CENTER);
            setContentDescription("Closed folder preview with sample app icons");
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Drawable background = getDrawable();
            if (background == null) return;
            int save = canvas.save();
            canvas.concat(getImageMatrix());
            float width = background.getIntrinsicWidth();
            float height = background.getIntrinsicHeight();
            float side = Math.min(width, height) * 0.30f;
            for (int i = 0; i < icons.size(); i++) {
                int left = Math.round(width * (i % 2 == 0 ? 0.16f : 0.54f));
                int top = Math.round(height * (i / 2 == 0 ? 0.16f : 0.54f));
                Drawable icon = icons.get(i);
                icon.setBounds(left, top, Math.round(left + side), Math.round(top + side));
                icon.draw(canvas);
            }
            canvas.restoreToCount(save);
        }
    }
}
