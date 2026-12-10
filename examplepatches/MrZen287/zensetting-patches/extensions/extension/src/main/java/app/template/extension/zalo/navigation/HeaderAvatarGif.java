package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.ImageDecoder;
import android.graphics.Outline;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Local avatar override for the Messages header. */
public final class HeaderAvatarGif extends Fragment {
    private static final String TAG = "zen_header_gif_picker";
    private static final String PREF_USER_CHOSE_STOCK = "zen_header_avatar_gif_stock";
    private static final int PICK_GIF = 1;
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final int MAX_EDGE = 2048;

    private static void ensureDefaultPreset(Context context) {
        if (Build.VERSION.SDK_INT < 28 || context == null) return;
        boolean useGif = app.template.extension.zalo.settings.ZenPrefs.bool(context,
            app.template.extension.zalo.settings.ZenPrefs.MESSAGES_AVATAR_GIF, true);
        if (!useGif) return;
        if (app.template.extension.zalo.settings.ZenPrefs.bool(context, PREF_USER_CHOSE_STOCK, false)) return;
        File target = gifFile(context);
        if (target.exists() && target.length() > 0) return;
        File temporary = null;
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            temporary = File.createTempFile("zen-avatar-default-", ".gif", parent);
            try (FileOutputStream out = new FileOutputStream(temporary)) {
                HeaderAvatarPreset.writeTo(out);
            }
            Files.move(temporary.toPath(), target.toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException ignored) {
        } finally {
            if (temporary != null) temporary.delete();
        }
    }

    private static File gifFile(Context context) {
        return new File(context.getNoBackupFilesDir(), "zen-header-avatar.gif");
    }

    public static void showOptions(View anchor, Runnable refresh) {
        Context context = anchor.getContext();
        if (Build.VERSION.SDK_INT < 28) {
            Toast.makeText(context, "Avatar GIF cần Android 9 trở lên", Toast.LENGTH_SHORT).show();
            return;
        }
        AnchoredPopover menu = new AnchoredPopover(anchor);
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context, anchor);
        String[] actions = {"Chọn ảnh GIF", "Chọn ảnh này", "Dùng avatar Zalo"};
        for (int index = 0; index < actions.length; index++) {
            final int action = index;
            int iconId = action == 0 ? android.R.drawable.ic_menu_gallery
                : action == 1 ? android.R.drawable.ic_menu_slideshow : android.R.drawable.ic_menu_revert;
            if (action == 1) {
                View row = app.template.extension.zalo.ui.ZaloUi.row(context, "1. GIF hiện có",
                    context.getDrawable(iconId), false, dark, null);
                if (row instanceof android.view.ViewGroup group) {
                    int edge = Math.round(36 * context.getResources().getDisplayMetrics().density);
                    View preview = createSettingsAvatar(context, edge);
                    if (preview != null) group.addView(preview, edge, edge);
                }
                row.setOnClickListener(view -> {
                    menu.dismiss();
                    applyOption(context, refresh, action);
                });
                menu.addRow(row, 52);
            } else {
                menu.addAction(actions[index], iconId, dark, () -> applyOption(context, refresh, action));
            }
        }

        menu.show(192);
    }

    private static void applyOption(Context context, Runnable refresh, int action) {
        if (action == 0) {
            Context owner = context;
            while (owner instanceof ContextWrapper && !(owner instanceof Activity)) {
                Context base = ((ContextWrapper) owner).getBaseContext();
                if (base == owner) break;
                owner = base;
            }
            if (owner instanceof Activity) {
                FragmentManager manager = ((Activity) owner).getFragmentManager();
                if (!manager.isStateSaved() && manager.findFragmentByTag(TAG) == null) {
                    manager.beginTransaction().add(new HeaderAvatarGif(), TAG).commit();
                }
            }
        } else if (action == 1) {
            File temporary = null;
            try {
                File target = gifFile(context);
                temporary = File.createTempFile("zen-avatar-", ".gif", target.getParentFile());
                try (FileOutputStream out = new FileOutputStream(temporary)) {
                    HeaderAvatarPreset.writeTo(out);
                app.template.extension.zalo.settings.ZenPrefs.of(context).edit()
                    .putBoolean(PREF_USER_CHOSE_STOCK, false).apply();
                }
                decode(temporary, 160);
                Files.move(temporary.toPath(), target.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                refresh.run();
            } catch (IOException | RuntimeException invalid) {
                Toast.makeText(context, "Không áp dụng được ảnh GIF", Toast.LENGTH_SHORT).show();
            } finally {
                if (temporary != null) temporary.delete();
            }
        } else {
            app.template.extension.zalo.settings.ZenPrefs.of(context).edit()
                .putBoolean(PREF_USER_CHOSE_STOCK, true).apply();
            File file = gifFile(context);
            if (file.exists() && !file.delete()) {
                Toast.makeText(context, "Chưa xóa được avatar GIF", Toast.LENGTH_SHORT).show();
            }
            refresh.run();
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType("image/gif");
        try {
            startActivityForResult(pick, PICK_GIF);
        } catch (android.content.ActivityNotFoundException unavailable) {
            Toast.makeText(getActivity(), "Không mở được trình chọn GIF", Toast.LENGTH_SHORT).show();
            finishPicker();
        }
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_GIF) return;
        Activity activity = getActivity();
        if (activity != null && result == Activity.RESULT_OK && data != null && data.getData() != null) {
            File target = gifFile(activity);
            File temporary = null;
            try {
                temporary = File.createTempFile("zen-avatar-", ".gif", target.getParentFile());
                try (InputStream in = activity.getContentResolver().openInputStream(data.getData());
                     FileOutputStream out = new FileOutputStream(temporary)) {
                    if (in == null) throw new IOException("Missing GIF");
                app.template.extension.zalo.settings.ZenPrefs.of(activity).edit()
                    .putBoolean(PREF_USER_CHOSE_STOCK, false).apply();
                    byte[] buffer = new byte[8192];
                    int total = 0;
                    for (int count; (count = in.read(buffer)) != -1;) {
                        total += count;
                        if (total > MAX_BYTES) throw new IOException("GIF too large");
                        out.write(buffer, 0, count);
                    }
                }
                decode(temporary, 160);
                Files.move(temporary.toPath(), target.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | RuntimeException invalid) {
                Toast.makeText(activity, "Chọn GIF động hợp lệ, tối đa 4 MB và 2048 px mỗi chiều",
                    Toast.LENGTH_LONG).show();
            } finally {
                if (temporary != null) temporary.delete();
            }
        }
        finishPicker();
    }

    private void finishPicker() {
        FragmentManager manager = getFragmentManager();
        if (manager != null) manager.beginTransaction().remove(this).commitAllowingStateLoss();
    }

    private static Drawable decode(File file, int edge) throws IOException {
        Drawable image = ImageDecoder.decodeDrawable(ImageDecoder.createSource(file), (decoder, info, source) -> {
            int width = info.getSize().getWidth(), height = info.getSize().getHeight();
            if (!"image/gif".equals(info.getMimeType()) || !info.isAnimated()
                    || Math.max(width, height) > MAX_EDGE) throw new IllegalArgumentException("Invalid avatar GIF");
            float scale = Math.min(1f, edge / (float) Math.max(width, height));
            decoder.setTargetSize(Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)));
        });
        if (!(image instanceof AnimatedImageDrawable)) throw new IOException("GIF is not animated");
        ((AnimatedImageDrawable) image).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
        return image;
    }

    public static View createSettingsAvatar(Context context, int edge) {
        try {
            ClassLoader loader = context.getClassLoader();
            java.lang.reflect.Field account = Class.forName("nsb", false, loader).getField("M");
            Object profile = account.get(null);
            String url = profile == null ? null : (String) account.getType().getField("c").get(profile);
            Class<?> type = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, loader);
            View stock = (View) type.getConstructor(Context.class).newInstance(context);
            type.getMethod("setSizeAvatar", int.class).invoke(stock, edge);
            type.getMethod("g", java.util.List.class).invoke(stock, android.text.TextUtils.isEmpty(url)
                ? java.util.Collections.emptyList() : java.util.Collections.singletonList(url));
            AvatarSlot slot = new AvatarSlot(stock, edge);
            slot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            slot.refresh();
            return slot;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return null;
        }
    }

    public static void enableSettingsAvatarPicker(View view) {
        if (!(view instanceof AvatarSlot slot)) return;
        slot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        slot.setContentDescription("Chọn ảnh GIF cho avatar");
        slot.setOnClickListener(anchor -> showOptions(anchor, slot::refresh));
    }
    static final class AvatarSlot extends FrameLayout {
        private final View stock;
        private final ImageView gif;
        private final int edge;
        private long modified = -1;
        private long length = -1;

        AvatarSlot(View stock, int edge) {
            super(stock.getContext());
            this.stock = stock;
            this.edge = edge;
            stock.setClickable(false);
            stock.setLongClickable(false);
            stock.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            addView(stock, new LayoutParams(-1, -1));
            gif = new ImageView(getContext());
            gif.setScaleType(ImageView.ScaleType.CENTER_CROP);
            gif.setVisibility(GONE);
            addView(gif, new LayoutParams(-1, -1));
            setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            setClipToOutline(true);
        }

        void refresh() {
            if (Build.VERSION.SDK_INT < 28) return;
            ensureDefaultPreset(getContext());
            File file = gifFile(getContext());
            boolean useGif = app.template.extension.zalo.settings.ZenPrefs.bool(getContext(),
                app.template.extension.zalo.settings.ZenPrefs.MESSAGES_AVATAR_GIF, true);
            long stamp = useGif ? file.lastModified() : 0, bytes = useGif ? file.length() : 0;
            if (stamp == modified && bytes == length) return;
            modified = stamp;
            length = bytes;
            Drawable image = null;
            if (bytes > 0 && bytes <= MAX_BYTES) {
                try {
                    image = decode(file, edge);
                } catch (IOException | RuntimeException ignored) { }
            }
            updatePlayback(false);
            gif.setImageDrawable(image);
            gif.setVisibility(image == null ? GONE : VISIBLE);
            stock.setVisibility(image == null ? VISIBLE : INVISIBLE);
            updatePlayback(isAttachedToWindow() && isShown() && getWindowVisibility() == VISIBLE);
        }

        @Override public void onVisibilityAggregated(boolean visible) {
            super.onVisibilityAggregated(visible);
            updatePlayback(visible);
        }

        @Override protected void onDetachedFromWindow() {
            updatePlayback(false);
            super.onDetachedFromWindow();
        }

        private void updatePlayback(boolean visible) {
            if (gif != null && gif.getDrawable() instanceof android.graphics.drawable.Animatable) {
                android.graphics.drawable.Animatable image = (android.graphics.drawable.Animatable) gif.getDrawable();
                if (visible) image.start();
                else image.stop();
            }
        }
    }
}
