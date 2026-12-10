package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.navigation.AnchoredPopover;
import app.template.extension.zalo.navigation.ConversationFolders;
import app.template.extension.zalo.navigation.DialogDock;
import app.template.extension.zalo.messages.FoldReturnSwipe;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.navigation.HeaderAvatarGif;
import app.template.extension.zalo.messages.ChatWallpaper;
import app.template.extension.zalo.messages.FoldMessages;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RecordingLibrary {
    private static final String TAG = "zensetting_recordings";
    private static final java.util.concurrent.ExecutorService IO =
        java.util.concurrent.Executors.newSingleThreadExecutor();
    private RecordingLibrary() {}

    static String prefix(String peerId) {
        if (peerId == null || !peerId.matches("[1-9][0-9]*")) return "";
        return "ZC-" + UUID.nameUUIDFromBytes(peerId.getBytes(StandardCharsets.UTF_8)) + "-";
    }

    public static void attach(Object chatView) {
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            View drawer = findVisibleActionButton(chatView, "y4", "v4", "z4", "A4");
            if (drawer == null || !(drawer.getParent() instanceof ViewGroup)) {
                View any = findAnyView(chatView, "y4", "v4", "z4", "A4");
                if (any != null && any.getParent() instanceof ViewGroup oldParent) {
                    View old = oldParent.findViewWithTag(TAG);
                    if (old != null) oldParent.removeView(old);
                }
                return;
            }
            ViewGroup parent = (ViewGroup) drawer.getParent();
            View button = parent.findViewWithTag(TAG);
            Object presenter = field(chatView, "H1");
            String key = prefix(peerIdOf(presenter));
            boolean visible = !key.isEmpty() || isGroupChat(presenter);
            if (!visible) {
                if (button != null) parent.removeView(button);
                return;
            }
            Context context = drawer.getContext();
            if (button == null) {
                button = (View) Class.forName("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton")
                    .getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
                int icon = context.getResources().getIdentifier("zds_ic_mic_line_24", "drawable", context.getPackageName());
                if (icon == 0) return;
                Drawable drawable = actionBarIcon(chatView, context, icon);
                button.getClass().getMethod("setIconDrawable", Drawable.class).invoke(button, drawable);
                button.setTag(TAG);
                button.setContentDescription("Bản ghi cuộc gọi");
                parent.addView(button, Math.max(0, parent.indexOfChild(drawer)));
            }
            String targetKey = key;
            button.setOnClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(view.getContext());
                if (activity == null || activity.isFinishing()) return;
                if (targetKey.isEmpty()) openAll(activity, () -> {});
                else open(activity, targetKey);
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Cannot attach recording library", failure);
        }
    }

    private static View findVisibleActionButton(Object chatView, String... fields) {
        for (String name : fields) {
            try {
                Object candidate = field(chatView, name);
                if (candidate instanceof View view && view.getVisibility() == View.VISIBLE
                        && view.getParent() instanceof ViewGroup) {
                    return view;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return null;
    }

    private static View findAnyView(Object chatView, String... fields) {
        for (String name : fields) {
            try {
                Object candidate = field(chatView, name);
                if (candidate instanceof View view) return view;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return null;
    }

    private static Drawable actionBarIcon(Object chatView, Context context, int resId) {
        try {
            Object drawable = chatView.getClass().getMethod("e8", Context.class, int.class).invoke(null, context, resId);
            if (drawable instanceof Drawable) return (Drawable) drawable;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return context.getDrawable(resId);
    }

    private static String peerIdOf(Object presenter) {
        if (presenter == null) return "";
        for (String getter : new String[] {"g2", "e2"}) {
            try {
                Object value = presenter.getClass().getMethod(getter).invoke(presenter);
                if (value instanceof String && !((String) value).isEmpty()) return (String) value;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        try {
            Object currentChat = field(presenter, "U1");
            if (currentChat != null) {
                Object conversation = field(currentChat, "i");
                if (conversation != null) {
                    Object id = field(conversation, "b");
                    if (id instanceof String && !((String) id).isEmpty()) return (String) id;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Object value = field(presenter, "V1");
            if (value instanceof String) return (String) value;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return "";
    }

    private static boolean isGroupChat(Object presenter) {
        if (presenter == null) return false;
        for (String getter : new String[] {"E3", "B3"}) {
            try {
                if (Boolean.TRUE.equals(presenter.getClass().getMethod(getter).invoke(presenter))) return true;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return false;
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    static final class Recording {
        final Uri uri;
        final String title;
        final long added;
        final long duration;
        final String direction;
        final String caller;
        final String conversationKey;
        final String avatarUrl;
        boolean isVideo() { return title.endsWith(".mp4"); }
        Recording(Uri uri, String title, long added, long duration, String caller, String conversationKey, String avatarUrl) {
            this.uri = uri;
            boolean incoming = title.startsWith("@in@");
            boolean outgoing = title.startsWith("@out@");
            this.title = incoming || outgoing ? title.substring(incoming ? 4 : 5) : title;
            java.util.regex.Matcher legacy = java.util.regex.Pattern
                .compile("_(in|out)_\\d{8}_\\d{6}(?: \\(\\d+\\))?\\.(?:m4a|ogg|wav)$", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(title.replaceFirst("-legacy-\\d+(?=\\.)", ""));
            direction = incoming ? "IN" : outgoing ? "OUT" :
                legacy.find() ? legacy.group(1).toUpperCase(java.util.Locale.ROOT) : "";
            this.conversationKey = conversationKey;
            this.avatarUrl = avatarUrl;
            this.caller = caller.isEmpty() ? callerFromFileName(this.title) : caller;
            this.added = added;
            this.duration = duration;
        }
    }

    private static final java.util.regex.Pattern CALLER_FILE_NAME = java.util.regex.Pattern.compile(
        "^Cuoc_goi_(.+?)_(?:\\d{8}_\\d{6}_(?:IN|OUT)|(?:IN|OUT)_\\d{8}_\\d{6})"
            + "(?:_-?\\d+|-legacy-\\d+)?(?: \\(\\d+\\))?\\.(?:m4a|ogg|wav|mp4)$",
        java.util.regex.Pattern.CASE_INSENSITIVE);

    private static String callerFromFileName(String filename) {
        java.util.regex.Matcher match = CALLER_FILE_NAME.matcher(filename);
        if (!match.matches() || "Khong_ro".equalsIgnoreCase(match.group(1))) return "";
        return match.group(1).replace('_', ' ');
    }

    private static String searchKey(String name) {
        return java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(java.util.Locale.ROOT).replace('đ', 'd').trim();
    }

    private static final String CALLER_NAMES = "zen_recording_caller_names";
    private static final int PREFIX_LENGTH = 40;

    private static String recordingKey(String filename) {
        return filename.startsWith("ZC-") && filename.length() >= PREFIX_LENGTH
            ? filename.substring(0, PREFIX_LENGTH) : "";
    }

    static void rememberCaller(Context context, String id, String name) {
        String key = prefix(id);
        if (key.isEmpty()) return;
        try {
            android.content.SharedPreferences.Editor editor =
                context.getSharedPreferences(CALLER_NAMES, Context.MODE_PRIVATE).edit().putString("id:" + key, id);
            if (name != null && !name.trim().isEmpty()) editor.putString(key, name);
            editor.apply();
        } catch (RuntimeException failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "Cannot remember caller name", failure);
        }
    }

    private static final class CallerNames {
        private final android.content.SharedPreferences saved;
        private final ClassLoader loader;
        private final java.util.Map<String, String> contacts = new java.util.HashMap<>();
        private final java.util.Map<String, String> avatars = new java.util.HashMap<>();
        private final java.util.Map<String, String> resolved = new java.util.HashMap<>();

        CallerNames(Context context) {
            saved = context.getSharedPreferences(CALLER_NAMES, Context.MODE_PRIVATE);
            loader = context.getClassLoader();
            try {
                Object manager = Class.forName("gng", false, loader).getMethod("s").invoke(null);
                Object rows = manager.getClass().getMethod("m").invoke(manager);
                if (rows instanceof List<?>) for (Object row : (List<?>) rows) {
                    if (row == null || !"g74".equals(row.getClass().getName())) continue;
                    try {
                        Class<?> type = row.getClass();
                        String id = (String) type.getMethod("e").invoke(row);
                        addContact(id, id);
                        Object conversation = type.getField("f").get(row);
                        if (conversation != null) {
                            String conversationId = (String) conversation.getClass().getField("b").get(conversation);
                            addContact(conversationId, id);
                        }
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        // Continue indexing the remaining conversations.
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // Saved names and legacy filenames remain available.
            }
        }

        private void addContact(String conversationId, String profileId) {
            String key = prefix(conversationId);
            if (!key.isEmpty()) contacts.putIfAbsent(key, prefix(profileId).isEmpty() ? conversationId : profileId);
        }

        String forFile(String filename) {
            String key = recordingKey(filename);
            return key.isEmpty() ? "" : resolved.computeIfAbsent(key, this::resolve);
        }

        String avatarForFile(String filename) {
            return avatars.getOrDefault(recordingKey(filename), "");
        }

        private String resolve(String key) {
            String id = saved.getString("id:" + key, contacts.get(key));
            if (id != null) {
                try {
                    Class<?> profiles = Class.forName("aak", false, loader);
                    Object profile = profiles.getMethod("g", String.class, boolean.class).invoke(null, id, true);
                    if (profile != null) {
                        try {
                            Object url = profile.getClass().getField("g").get(profile);
                            if (url instanceof String && !((String) url).isEmpty()) avatars.put(key, (String) url);
                        } catch (ReflectiveOperationException ignored) {
                            // Keep the initials fallback.
                        }
                        Object value = profile.getClass().getMethod("u0", boolean.class).invoke(profile, true);
                        if (value instanceof String && !((String) value).trim().isEmpty() && !id.equals(value)) {
                            return (String) value;
                        }
                    }
                } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                    // Use the original call display name when the local profile is unavailable.
                }
            }
            return saved.getString(key, "");
        }
    }

    private static List<Recording> query(Context context, String key) {
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        List<Recording> rows = new ArrayList<>();
        CallerNames callers = new CallerNames(context);
        try (Cursor cursor = context.getContentResolver().query(collection,
                new String[] {"_id", "_display_name", "date_added", "duration"},
                "relative_path = ? AND _display_name LIKE ? AND is_pending = 0",
                new String[] {RecordingSaver.RELATIVE_PATH + "/", key + "%"}, "date_added DESC")) {
            if (cursor != null) while (cursor.moveToNext()) {
                String name = cursor.getString(1);
                if (name != null && name.startsWith(key)) {
                    rows.add(new Recording(ContentUris.withAppendedId(collection, cursor.getLong(0)),
                        displayName(name, key), cursor.getLong(2), cursor.getLong(3), callers == null ? "" : callers.forFile(name), recordingKey(name), callers == null ? "" : callers.avatarForFile(name)));
                }
            }
        }
        // [Antigravity 2026-12-06] Include .ogg Opus recordings in private recording list
        java.io.File[] privateFiles = RecordingSaver.privateDirectory(context).listFiles(
            (dir, name) -> name.startsWith(key) && (name.endsWith(".m4a") || name.endsWith(".ogg") || name.endsWith(".wav") || name.endsWith(".mp4")));
        if (privateFiles != null) for (java.io.File file : privateFiles) {
            long duration = -1;
            android.media.MediaMetadataRetriever info = new android.media.MediaMetadataRetriever();
            try {
                info.setDataSource(file.getAbsolutePath());
                duration = Long.parseLong(info.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION));
            } catch (RuntimeException ignored) {
                // The inline player can still report failures for unreadable recordings.
            } finally {
                try { info.release(); } catch (Exception ignored) { }
            }
            rows.add(new Recording(Uri.fromFile(file), displayName(file.getName(), key),
                file.lastModified() / 1000, duration, callers == null ? "" : callers.forFile(file.getName()), recordingKey(file.getName()), callers == null ? "" : callers.avatarForFile(file.getName())));
        }
        rows.sort(java.util.Comparator.comparingLong((Recording row) -> row.added).reversed());
        return rows;
    }

    private static void shareRecordings(Activity activity, java.util.Collection<Recording> selected) {
        if (selected.isEmpty()) return;
        ArrayList<Uri> streams = new ArrayList<>();
        for (Recording row : selected) {
            streams.add("file".equals(row.uri.getScheme())
                ? RecordingShareProvider.uri(activity, new java.io.File(row.uri.getPath())) : row.uri);
        }
        android.content.Intent intent = new android.content.Intent(streams.size() == 1
            ? android.content.Intent.ACTION_SEND : android.content.Intent.ACTION_SEND_MULTIPLE);
        boolean video = selected.stream().anyMatch(Recording::isVideo);
        boolean audio = selected.stream().anyMatch(row -> !row.isVideo());
        intent.setType(video ? (audio ? "*/*" : "video/mp4") : "audio/*");
        if (streams.size() == 1) intent.putExtra(android.content.Intent.EXTRA_STREAM, streams.get(0));
        else intent.putParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, streams);
        android.content.ClipData clip = android.content.ClipData.newRawUri("Bản ghi cuộc gọi", streams.get(0));
        for (int i = 1; i < streams.size(); i++) clip.addItem(new android.content.ClipData.Item(streams.get(i)));
        intent.setClipData(clip);
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(android.content.Intent.createChooser(intent, "Chia sẻ bản ghi"));
        } catch (RuntimeException failure) {
            android.widget.Toast.makeText(activity, "Không thể chia sẻ bản ghi", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private static String durationText(long millis) {
        if (millis <= 0) return "—";
        long seconds = millis / 1000;
        return String.format(java.util.Locale.ROOT, "%d phút %02d giây", seconds / 60, seconds % 60);
    }

    private static int dp(Context context, int size) {
        return Math.round(size * context.getResources().getDisplayMetrics().density);
    }

    private static String displayName(String name, String key) {
        return key.isEmpty() ? name.replaceFirst("^ZC-[0-9a-fA-F-]{36}-", "") : name.substring(key.length());
    }

    static void loadAsync(Context context, java.util.function.Consumer<List<Recording>> callback) {
        if (Build.VERSION.SDK_INT < 29 || context == null || callback == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        IO.execute(() -> {
            try {
                List<Recording> rows = query(app, "");
                main.post(() -> callback.accept(rows));
            } catch (RuntimeException failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "Cannot query recordings for chat", failure);
            }
        });
    }

    public static void openAll(Activity activity, Runnable onDockNavigation) {
        if (Build.VERSION.SDK_INT >= 29 && !activity.isFinishing()) {
            open(activity, "", DirectionFilter.ALL, onDockNavigation);
        }
    }

    private enum DirectionFilter {
        ALL("Tất cả", "zds_ic_call_line_24"),
        IN("Cuộc gọi đến", "ic_call_incoming_blue"),
        OUT("Cuộc gọi đi", "ic_call_outgoing_blue");

        final String label;
        final String icon;
        DirectionFilter(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
        boolean includes(Recording row) { return this == ALL || name().equals(row.direction); }
    }

    private static void open(Activity activity, String key) {
        open(activity, key, DirectionFilter.ALL);
    }

    private static void open(Activity activity, String key, DirectionFilter filter) {
        open(activity, key, filter, () -> {});
    }

    private static void open(Activity activity, String key, DirectionFilter filter, Runnable onDockNavigation) {
        RecordingRetention.check(activity);
        IO.execute(() -> {
            try {
                List<Recording> rows = query(activity, key);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        show(activity, key, rows, filter, onDockNavigation);
                    }
                });
            } catch (RuntimeException failure) {
                ZenLog.w(Patch.CALL_RECORDING, TAG, "Cannot read recordings", failure);
                activity.runOnUiThread(() -> Toast.makeText(activity, "Không đọc được bản ghi",
                    Toast.LENGTH_SHORT).show());
            }
        });
    }

    public static void styleSelectionBox(android.widget.CompoundButton box, int rim, boolean checked) {
        box.setButtonDrawable(null);
        box.setBackground(selectionBox(box.getContext(), rim, checked));
        box.setGravity(android.view.Gravity.CENTER);
        box.setPadding(0, 0, 0, 0);
        box.setIncludeFontPadding(false);
        box.setTextSize(15);
        box.setTextColor(0xFFFFFFFF);
        box.setText("");
        box.setForeground(checked ? centeredCheck(box.getContext()) : null);
    }

    private static android.graphics.drawable.Drawable centeredCheck(Context context) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint paint = new android.graphics.Paint(3);
            private final android.graphics.Path path = new android.graphics.Path();

            @Override public void draw(android.graphics.Canvas canvas) {
                float x = getBounds().exactCenterX(), y = getBounds().exactCenterY();
                paint.setColor(0xFFFFFFFF);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(context, 2));
                paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                path.reset();
                path.moveTo(x - dp(context, 5), y);
                path.lineTo(x - dp(context, 2), y + dp(context, 3));
                path.lineTo(x + dp(context, 5), y - dp(context, 4));
                canvas.drawPath(path, paint);
            }

            @Override public void setAlpha(int alpha) { }
            @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static android.graphics.drawable.Drawable selectionBox(Context context, int rim, boolean checked) {
        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
        circle.setCornerRadius(dp(context, 6));
        circle.setColor(checked ? 0xFF2879EA : 0x00000000);
        circle.setStroke(dp(context, 1), checked ? 0xFF2879EA : rim);
        return new android.graphics.drawable.InsetDrawable(circle, dp(context, 14));
    }

    public static android.graphics.drawable.Drawable roundButton(Context context, int fill, int stroke) {
        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
        circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        circle.setColor(fill);
        circle.setStroke(dp(context, 1), stroke);
        android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x5584BAFF), circle, null);
        return new android.graphics.drawable.InsetDrawable(ripple, dp(context, 8));
    }

    private static Drawable recordingIcon(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        return context.getDrawable(id == 0 ? fallback : id);
    }

    private static void showDirectionFilter(View anchor, DirectionFilter current, int textColor, int selectedColor,
            java.util.function.Consumer<DirectionFilter> onSelected) {
        Context context = anchor.getContext();
        AnchoredPopover popup = new AnchoredPopover(anchor);
        for (DirectionFilter direction : DirectionFilter.values()) {
            Button row = new Button(context, null, android.R.attr.borderlessButtonStyle);
            row.setText(direction.label);
            row.setAllCaps(false);
            row.setSelected(direction == current);
            int color = direction == current ? selectedColor : textColor;
            row.setTextColor(color);
            row.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dp(context, 14), 0, dp(context, 14), 0);
            Drawable icon = recordingIcon(context, direction.icon, android.R.drawable.ic_menu_call).mutate();
            icon.setTint(color);
            icon.setBounds(0, 0, dp(context, 20), dp(context, 20));
            row.setCompoundDrawablesRelative(icon, null, null, null);
            row.setCompoundDrawablePadding(dp(context, 10));
            row.setOnClickListener(view -> {
                popup.dismiss();
                onSelected.accept(direction);
            });
            popup.addRow(row, 48);
        }
        popup.show(188);
    }

    private static String peerKey(Recording row) {
        return row.conversationKey.isEmpty() ? "name:" + row.caller : row.conversationKey;
    }

    private static String callerLabel(Recording row) {
        return row.caller.isEmpty() ? "Không rõ tên" : row.caller;
    }

    private static String initials(String name) {
        String[] words = name.trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (int i = Math.max(0, words.length - 2); i < words.length; i++) {
            if (!words[i].isEmpty()) result.appendCodePoint(words[i].codePointAt(0));
        }
        return result.toString().toUpperCase(java.util.Locale.ROOT);
    }

    private static void underlineRecordingRow(View row, View label, boolean dark) {
        row.setForeground(new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint paint = new android.graphics.Paint();

            @Override public void draw(android.graphics.Canvas canvas) {
                android.graphics.Rect bounds = getBounds();
                boolean rtl = row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                float left = rtl ? bounds.left : Math.max(bounds.left, label.getLeft());
                float right = rtl ? Math.min(bounds.right, label.getRight()) : bounds.right;
                paint.setColor(dark ? 0xFF374350 : 0xFFE7EDF4);
                canvas.drawRect(left, bounds.bottom - 1, right, bounds.bottom, paint);
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter filter) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        });
    }

    private static void bindCallerAvatar(android.widget.FrameLayout slot, Recording row, int size, int text, int fill) {
        slot.removeAllViews();
        Context context = slot.getContext();
        if (row == null) return;
        if (!row.avatarUrl.isEmpty()) {
            try {
                Class<?> type = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, context.getClassLoader());
                View image = (View) type.getConstructor(Context.class).newInstance(context);
                type.getMethod("setSizeAvatar", int.class).invoke(image, dp(context, size));
                type.getMethod("g", List.class).invoke(image, java.util.Collections.singletonList(row.avatarUrl));
                image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                slot.addView(image, new android.widget.FrameLayout.LayoutParams(-1, -1));
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // Fall back to initials if the host avatar view cannot bind.
            }
        }
        TextView initials = initialsAvatar(context, size, text, fill);
        initials.setText(initials(callerLabel(row)));
        initials.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        slot.addView(initials, new android.widget.FrameLayout.LayoutParams(-1, -1));
    }

    private static TextView initialsAvatar(Context context, int size, int color, int fill) {
        TextView avatar = new TextView(context);
        avatar.setGravity(android.view.Gravity.CENTER);
        avatar.setTextSize(size == 44 ? 15 : 11);
        avatar.setTextColor(color);
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        shape.setColor(fill);
        avatar.setBackground(shape);
        return avatar;
    }

    private static int selectableBackground(Context context) {
        android.util.TypedValue value = new android.util.TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return value.resourceId;
    }

    private static String summaryText(List<Recording> rows) {
        if (rows.isEmpty()) return "0 bản ghi";
        long total = 0;
        int unknown = 0;
        for (Recording row : rows) {
            if (row.duration > 0) total += row.duration;
            else unknown++;
        }
        if (unknown == rows.size()) return rows.size() + " bản ghi · Chưa rõ tổng thời lượng";
        return rows.size() + " bản ghi · " + durationText(total)
            + (unknown == 0 ? "" : " · " + unknown + " chưa rõ thời lượng");
    }

    private static final class ChatPalette {
        final boolean dark;
        final int canvasColor;
        final int incomingFill;
        final int incomingBorder;
        final int outgoingFill;
        final int outgoingBorder;
        final int chatText;
        final int chatSubtext;
        final int pillBg;
        final int pillText;
        final int playAccent;
        final int incomingIcon;
        final int outgoingIcon;

        ChatPalette(Context context, boolean dark) {
            this.dark = dark;
            this.canvasColor = dark ? ZaloUi.attrColor(context, "PrimaryBackgroundColor", 0xFF141920) : 0xFFE2E9F1;
            this.incomingFill = ZaloUi.attrColor(context, "ReceiverBubbleChatNormal", dark ? 0xFF272B30 : 0xFFFFFFFF);
            this.incomingBorder = ZaloUi.attrColor(context, "ReceiverBubbleChatBorderNormal", dark ? 0xFF343A42 : 0xFFD6DFEA);
            this.outgoingFill = ZaloUi.attrColor(context, "SenderBubbleChatNormal", dark ? 0xFF1E3958 : 0xFFDDF0FF);
            this.outgoingBorder = ZaloUi.attrColor(context, "SenderBubbleChatBorderNormal", dark ? 0xFF2D517B : 0xFFC2DDF7);
            this.chatText = ZaloUi.attrColor(context, "ChatTextColor1", dark ? 0xFFF2F4F7 : 0xFF14181E);
            this.chatSubtext = dark ? 0xFFA2B3C5 : 0xFF6B7B8E;
            this.pillBg = ZaloUi.attrColor(context, "ChatStateBackgroundColor1", dark ? 0x6638424D : 0x521F2A36);
            this.pillText = ZaloUi.attrColor(context, "ChatStateTextColor", 0xFFFFFFFF);
            this.playAccent = dark ? 0xFF5FA8FF : 0xFF0068FF;
            this.incomingIcon = dark ? 0xFF66D19E : 0xFF15803D;
            this.outgoingIcon = playAccent;
        }
    }

    private static final class BubbleContainer extends LinearLayout {
        private final float ratio;

        BubbleContainer(Context context, float maxRatio) {
            super(context);
            this.ratio = maxRatio;
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int max = 0;
            if (getParent() instanceof View parent && parent.getWidth() > 0) {
                max = Math.round(parent.getWidth() * ratio);
            } else if (MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                max = Math.round(MeasureSpec.getSize(widthMeasureSpec) * ratio);
            }
            if (max > 0) {
                int specSize = MeasureSpec.getSize(widthMeasureSpec);
                int clamped = specSize > 0 ? Math.min(specSize, max) : max;
                widthMeasureSpec = MeasureSpec.makeMeasureSpec(clamped, MeasureSpec.AT_MOST);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    private static final class ChatBubbleEntry {
        final Recording row;
        final View rowView;
        final CheckBox choice;
        final Button playButton;
        final String dayGroupKey;

        ChatBubbleEntry(Recording row, View rowView, CheckBox choice, Button playButton, String dayGroupKey) {
            this.row = row;
            this.rowView = rowView;
            this.choice = choice;
            this.playButton = playButton;
            this.dayGroupKey = dayGroupKey;
        }
    }

    private static Drawable chatBubbleDrawable(Context context, int fill, int border, boolean outgoing) {
        float r = dp(context, 14);
        float tail = dp(context, 4);
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(fill);
        shape.setStroke(dp(context, 1), border);
        shape.setCornerRadii(outgoing
            ? new float[] {r, r, tail, tail, r, r, r, r}
            : new float[] {tail, tail, r, r, r, r, r, r});
        int rippleColor = outgoing ? 0x240068FF : 0x1A64748B;
        return new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(rippleColor), shape, null);
    }

    private static String dayPillLabel(long seconds) {
        java.util.Calendar target = java.util.Calendar.getInstance();
        target.setTimeInMillis(seconds * 1000L);
        java.util.Calendar now = java.util.Calendar.getInstance();
        if (target.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
                && target.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR)) {
            return "Hôm nay";
        }
        now.add(java.util.Calendar.DAY_OF_YEAR, -1);
        if (target.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
                && target.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR)) {
            return "Hôm qua";
        }
        return android.text.format.DateFormat.format("dd/MM/yyyy", seconds * 1000L).toString();
    }

    private static void show(Activity activity, String key, List<Recording> rows, DirectionFilter initialFilter,
            Runnable onDockNavigation) {
        try {
            boolean dark = (activity.getResources().getConfiguration().uiMode & 0x30) == 0x20;
            int text = dark ? 0xFFE8EFFA : 0xFF14243C;
            int muted = dark ? 0xFFAABAD1 : 0xFF526782;
            int cardColor = dark ? 0xFF273448 : 0xFFF1F6FE;
            ChatPalette chatPalette = new ChatPalette(activity, dark);
            boolean fullScreen = key.isEmpty();
            int pageTheme = dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar;
            android.app.Dialog page = fullScreen ? new android.app.Dialog(activity, pageTheme)
                : new android.app.Dialog(activity);
            DialogDock dock = fullScreen ? DialogDock.create(activity, () -> {
                onDockNavigation.run();
                page.dismiss();
            }) : null;
            List<Recording> visibleRows = new ArrayList<>();
            DirectionFilter[] currentFilter = {initialFilter};
            InlinePlayback playback = new InlinePlayback(activity);
            page.setOnDismissListener(dialog -> playback.release());
            page.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
            int surfaceColor = fullScreen ? ZaloUi.surface(activity, dark) : (dark ? 0xFF20262E : 0xFFFFFFFF);
            surface.setColor(surfaceColor);
            surface.setCornerRadius(fullScreen ? 0 : dp(activity, 12));
            panel.setBackground(surface);
            panel.setClipToOutline(true);

            LinearLayout header = new LinearLayout(activity);
            header.setGravity(android.view.Gravity.CENTER_VERTICAL);
            boolean liquidGlass = fullScreen && app.template.extension.zalo.navigation.ZenLiquidGlass.isActive(activity);
            int headerColor = liquidGlass ? ZaloUi.surface(activity, dark)
                : (fullScreen ? ZaloUi.foldHeaderColor(activity, dark) : ZaloUi.brandingColor(activity));
            header.setBackgroundColor(headerColor);
            int controlSize = dp(activity, 48);
            int avatarSize = 58;
            header.setMinimumHeight(controlSize);
            int rightControlInset = dp(activity, 12);
            TextView title = ZaloUi.text(activity, "", dark);
            String singlePeerName = !fullScreen && !rows.isEmpty() ? callerLabel(rows.get(0)) : "";
            title.setText(fullScreen ? "Danh sách ghi âm"
                : singlePeerName.isEmpty() || "Không rõ tên".equals(singlePeerName) ? "Ghi âm cuộc gọi"
                : "Ghi âm · " + singlePeerName);
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(fullScreen ? app.template.extension.zalo.navigation.MessageProfileHeader.TITLE_SIZE_SP : 16);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            if (fullScreen) {
                int headerAvatarSize = dp(activity, app.template.extension.zalo.navigation.MessageProfileHeader.AVATAR_SIZE_DP);
                View avatar = HeaderAvatarGif.createSettingsAvatar(activity, headerAvatarSize);
                if (avatar != null) {
                    LinearLayout.LayoutParams avatarPlacement = new LinearLayout.LayoutParams(headerAvatarSize, headerAvatarSize);
                    avatarPlacement.setMarginEnd(dp(activity, app.template.extension.zalo.navigation.MessageProfileHeader.TITLE_GAP_DP));
                    header.addView(avatar, avatarPlacement);
                }
                title.setTypeface(app.template.extension.zalo.navigation.MessageProfileHeader.titleTypeface(activity));
            }
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton filter = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            filter.setImageDrawable(recordingIcon(activity, "zds_ic_filter_line_24", android.R.drawable.ic_menu_sort_by_size));
            filter.setContentDescription("Lọc cuộc gọi");
            ImageButton share = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            share.setImageDrawable(recordingIcon(activity, "zds_ic_share_solid_24", android.R.drawable.ic_menu_share));
            share.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
            share.setContentDescription("Chia sẻ toàn bộ bản ghi");
            share.setEnabled(!rows.isEmpty());

            int headerStart = fullScreen ? Math.round(app.template.extension.zalo.navigation.MessageProfileHeader.AVATAR_START_DP
                * activity.getResources().getDisplayMetrics().density) : dp(activity, 16);
            header.setPaddingRelative(headerStart, 0, rightControlInset, 0);
            if (!fullScreen) {
                ImageButton library = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
                library.setImageDrawable(recordingIcon(activity, "zds_ic_grid_view_line_24",
                    android.R.drawable.ic_menu_agenda));
                library.setColorFilter(0xFFFFFFFF);
                library.setContentDescription("Mở danh sách ghi âm tổng");
                library.setOnClickListener(view -> {
                    playback.close();
                    page.dismiss();
                    openAll(activity, () -> {});
                });
                header.addView(library, new LinearLayout.LayoutParams(controlSize, controlSize));
                header.addView(filter, new LinearLayout.LayoutParams(controlSize, controlSize));
            }
            header.addView(share, new LinearLayout.LayoutParams(controlSize, controlSize));
            int headerHeight = FoldMessages.settingsHeaderHeight(activity);
            RecordingHeader libraryHeader = (fullScreen && !liquidGlass) ? new RecordingHeader(header, headerColor) : null;
            final View headerRow;
            if (liquidGlass) {
                android.widget.FrameLayout glassHeaderWrap = new android.widget.FrameLayout(activity);
                app.template.extension.zalo.navigation.ZenLiquidGlass.applyTopGradientBackground(glassHeaderWrap, dark);
                glassHeaderWrap.addView(header, new android.widget.FrameLayout.LayoutParams(
                    -1, dp(activity, app.template.extension.zalo.navigation.MessageProfileHeader.AVATAR_SIZE_DP + 8),
                    android.view.Gravity.CENTER_VERTICAL));
                app.template.extension.zalo.navigation.ZenLiquidGlass.styleGlassHeaderBar(header, dark);
                headerRow = glassHeaderWrap;
            } else {
                headerRow = libraryHeader == null ? header : libraryHeader;
            }
            panel.addView(headerRow, new LinearLayout.LayoutParams(-1, fullScreen ? headerHeight : -2));

            TextView count = ZaloUi.text(activity, "", dark);
            count.setTextColor(muted);
            count.setTextSize(13);
            count.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout summary = new LinearLayout(activity);
            summary.setGravity(android.view.Gravity.CENTER_VERTICAL);
            summary.setPaddingRelative(dp(activity, 16), dp(activity, 6), dp(activity, 16), dp(activity, 6));
            summary.setBackgroundColor(surfaceColor);
            summary.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
            if (fullScreen) summary.setVisibility(View.GONE);

            int red = dark ? 0xFFFFA8AD : 0xFFAA2532;
            LinearLayout selectionBar = new LinearLayout(activity);
            selectionBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            selectionBar.setBackgroundColor(dark ? 0xFF1F2937 : 0xFFF3F6FA);
            selectionBar.setPaddingRelative(dp(activity, 10), dp(activity, 4), dp(activity, 12), dp(activity, 4));
            CheckBox selectAll = new CheckBox(activity);
            styleSelectionBox(selectAll, muted, false);
            selectAll.setContentDescription("Chọn tất cả");
            TextView selectionLabel = ZaloUi.text(activity, "Chọn bản ghi", dark);
            selectionLabel.setTextColor(text);
            selectionLabel.setTextSize(14);
            selectionBar.addView(selectAll, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));
            selectionBar.addView(selectionLabel, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton cancelSelection = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            cancelSelection.setImageDrawable(recordingIcon(activity, "zds_ic_close_line_24",
                android.R.drawable.ic_menu_close_clear_cancel));
            cancelSelection.setColorFilter(muted);
            cancelSelection.setContentDescription("Hủy chọn");
            ImageButton trash = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            int trashIcon = activity.getResources().getIdentifier("zds_ic_delete_line_24", "drawable",
                activity.getPackageName());
            trash.setImageResource(trashIcon != 0 ? trashIcon : android.R.drawable.ic_menu_delete);
            trash.setColorFilter(red);
            trash.setContentDescription("Xóa bản ghi đã chọn");
            trash.setVisibility(View.GONE);
            selectionBar.addView(trash, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));
            selectionBar.addView(cancelSelection, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));
            selectionBar.setVisibility(View.GONE);

            FoldMessages.Pane body = new FoldMessages.Pane(activity);
            LinearLayout detail = new LinearLayout(activity);
            detail.setOrientation(LinearLayout.VERTICAL);
            detail.setClipChildren(true);
            detail.setClipToPadding(true);
            detail.setBackgroundColor(chatPalette.canvasColor);
            boolean[] split = {false};
            String[] currentPeer = {null};
            Runnable[] clearDetail = {() -> {}};
            FoldMessages.EmptyArtwork artwork = fullScreen ? FoldMessages.createEmptyArtwork(detail) : null;
            android.widget.FrameLayout underlay = new android.widget.FrameLayout(activity);
            underlay.setBackgroundColor(surfaceColor);
            if (artwork != null) underlay.addView(artwork, new android.widget.FrameLayout.LayoutParams(-1, -1));
            FoldReturnSwipe swipeDetail = fullScreen ? FoldReturnSwipe.detail(detail, underlay,
                () -> split[0] && currentPeer[0] != null, () -> clearDetail[0].run()) : null;
            View detailColumn = swipeDetail == null ? detail : swipeDetail;
            LinearLayout peers = new LinearLayout(activity) {
                private float downX;
                private float downY;

                @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
                    int action = event.getActionMasked();
                    if (action == android.view.MotionEvent.ACTION_DOWN) {
                        downX = event.getX();
                        downY = event.getY();
                    } else if (action == android.view.MotionEvent.ACTION_UP && dock != null) {
                        float x = event.getX() - downX;
                        float y = event.getY() - downY;
                        if (Math.abs(x) >= Math.max(dp(activity, 48), Math.abs(y) * 1.5f)) {
                            int direction = x < 0 ? 1 : -1;
                            Runnable switchTab = () -> {
                                if (!dock.swipeToTab(direction)) detail.setAlpha(1f);
                            };
                            boolean dissolving = false;
                            if (dissolving) detail.setAlpha(0f);
                            if (dissolving || dock.swipeToTab(direction)) {
                                var cancel = android.view.MotionEvent.obtain(event);
                                cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);
                                super.dispatchTouchEvent(cancel);
                                cancel.recycle();
                                return true;
                            }
                        }
                    }
                    return super.dispatchTouchEvent(event);
                }
            };
            peers.setOrientation(LinearLayout.VERTICAL);
            peers.setBackgroundColor(surfaceColor);
            peers.setVisibility(View.GONE);
            body.addView(peers, new LinearLayout.LayoutParams(0, -1));
            View divider = new View(activity);
            divider.setBackgroundColor(dark ? 0xFF384658 : 0xFFDFE6EF);
            divider.setVisibility(View.GONE);
            body.addView(divider, new LinearLayout.LayoutParams(dp(activity, 1), -1));
            body.addView(detailColumn, new LinearLayout.LayoutParams(0, -1, 1));
            panel.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
            if (fullScreen) {
                body.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override public boolean onPreDraw() {
                        if (body.getWidth() <= 0) return true;
                        body.getViewTreeObserver().removeOnPreDrawListener(this);
                        FoldReturnSwipe.slideInFromLeft(peers.getVisibility() == View.VISIBLE ? peers : detail);
                        return true;
                    }
                });
            }

            TextView peerTitle = ZaloUi.text(activity, "", dark);
            peerTitle.setTextColor(0xFFFFFFFF);
            peerTitle.setTextSize(16);
            peerTitle.setTypeface(app.template.extension.zalo.navigation.MessageProfileHeader.titleTypeface(activity));
            peerTitle.setSingleLine(true);
            peerTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            peerTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView peerSubtitle = ZaloUi.text(activity, "", dark);
            peerSubtitle.setTextColor(0xDDF2F7FF);
            peerSubtitle.setTextSize(12);
            peerSubtitle.setSingleLine(true);
            peerSubtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout peerTitleStack = new LinearLayout(activity);
            peerTitleStack.setOrientation(LinearLayout.VERTICAL);
            peerTitleStack.setGravity(android.view.Gravity.CENTER_VERTICAL);
            peerTitleStack.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
            peerTitleStack.addView(peerTitle, new LinearLayout.LayoutParams(-1, -2));
            peerTitleStack.addView(peerSubtitle, new LinearLayout.LayoutParams(-1, -2));

            LinearLayout peerHeading = new LinearLayout(activity);
            peerHeading.setGravity(android.view.Gravity.CENTER_VERTICAL);
            if (liquidGlass) {
                app.template.extension.zalo.navigation.ZenLiquidGlass.styleGlassHeaderBar(peerHeading, dark);
            } else {
                peerHeading.setBackgroundColor(headerColor);
            }
            peerHeading.setPaddingRelative(headerStart, 0, rightControlInset, 0);
            android.widget.FrameLayout peerAvatar = new android.widget.FrameLayout(activity);
            LinearLayout.LayoutParams peerAvatarParams = new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40));
            peerHeading.addView(peerAvatar, peerAvatarParams);
            peerHeading.addView(peerTitleStack, new LinearLayout.LayoutParams(0, -1, 1));
            RecordingHeader peerHeader = fullScreen ? new RecordingHeader(peerHeading, headerColor) : null;
            View peerHeaderRow = peerHeader == null ? peerHeading : peerHeader;
            peerHeaderRow.setVisibility(View.GONE);
            detail.addView(peerHeaderRow, new LinearLayout.LayoutParams(-1, headerHeight));
            detail.addView(summary);
            detail.addView(selectionBar);

            android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
            scroll.setFillViewport(true);
            ChatWallpaper.installWithFallback(scroll, chatPalette.canvasColor);
            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, dp(activity, 10), 0, dp(activity, 12));
            scroll.addView(list, new android.widget.FrameLayout.LayoutParams(-1, -2));
            scroll.setClipToPadding(true);
            detail.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

            List<ChatBubbleEntry> entries = new ArrayList<>();
            java.util.Set<Recording> selected = new java.util.LinkedHashSet<>();
            share.setOnClickListener(view -> shareRecordings(activity,
                selectionBar.getVisibility() == View.VISIBLE ? selected : visibleRows));

            java.util.Map<String, Integer> labelColors = new java.util.HashMap<>();
            ConversationFolders.assignedColors(activity).forEach((id, color) -> {
                String conversation = prefix(id);
                if (!conversation.isEmpty()) labelColors.put(conversation, color);
            });
            java.util.Map<String, Recording> conversations = new java.util.LinkedHashMap<>();
            java.util.Map<String, CharSequence> captions = new java.util.HashMap<>();
            if (fullScreen) ConversationFolders.assignedCaptions(activity).forEach((id, label) -> {
                String conversation = prefix(id);
                if (!conversation.isEmpty()) captions.put(conversation, label);
            });
            for (Recording row : rows) conversations.putIfAbsent(peerKey(row), row);

            List<Recording> chatRows = new ArrayList<>(rows);
            chatRows.sort(java.util.Comparator.comparingLong(row -> row.added));

            java.util.Map<String, TextView> dayHeaders = new java.util.LinkedHashMap<>();
            for (int index = 0; index < chatRows.size(); index++) {
                Recording row = chatRows.get(index);
                String pKey = fullScreen ? peerKey(row) : "";
                String dayText = dayPillLabel(row.added);
                String dayGroupKey = pKey + "|" + dayText;
                if (!dayHeaders.containsKey(dayGroupKey)) {
                    TextView pill = new TextView(activity);
                    pill.setText(dayText);
                    pill.setTextColor(chatPalette.pillText);
                    pill.setTextSize(12);
                    pill.setGravity(android.view.Gravity.CENTER);
                    pill.setPaddingRelative(dp(activity, 12), dp(activity, 4), dp(activity, 12), dp(activity, 4));
                    android.graphics.drawable.GradientDrawable pillShape =
                        new android.graphics.drawable.GradientDrawable();
                    pillShape.setColor(chatPalette.pillBg);
                    pillShape.setCornerRadius(dp(activity, 12));
                    pill.setBackground(pillShape);
                    LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(-2, -2);
                    pillParams.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                    pillParams.topMargin = dp(activity, 8);
                    pillParams.bottomMargin = dp(activity, 8);
                    list.addView(pill, pillParams);
                    dayHeaders.put(dayGroupKey, pill);
                }

                boolean incoming = !"OUT".equals(row.direction);
                boolean outgoing = "OUT".equals(row.direction);
                boolean knownDirection = !row.direction.isEmpty();

                LinearLayout rowLine = new LinearLayout(activity);
                rowLine.setOrientation(LinearLayout.HORIZONTAL);
                rowLine.setGravity(android.view.Gravity.BOTTOM | (outgoing ? android.view.Gravity.END : android.view.Gravity.START));
                rowLine.setPaddingRelative(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));

                CheckBox choice = new CheckBox(activity);
                styleSelectionBox(choice, muted, false);
                choice.setContentDescription("Chọn bản ghi " + (index + 1));
                choice.setVisibility(View.GONE);
                LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40));
                choiceParams.gravity = android.view.Gravity.CENTER_VERTICAL;
                choiceParams.setMarginEnd(dp(activity, 4));
                rowLine.addView(choice, choiceParams);

                if (outgoing) {
                    View pushRight = new View(activity);
                    rowLine.addView(pushRight, new LinearLayout.LayoutParams(0, 1, 1));
                } else {
                    android.widget.FrameLayout rowAvatar = new android.widget.FrameLayout(activity);
                    LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(activity, 28), dp(activity, 28));
                    avatarParams.setMarginEnd(dp(activity, 8));
                    bindCallerAvatar(rowAvatar, row, 28, text, cardColor);
                    rowLine.addView(rowAvatar, avatarParams);
                }

                BubbleContainer bubble = new BubbleContainer(activity, 0.76f);
                bubble.setOrientation(LinearLayout.HORIZONTAL);
                bubble.setGravity(android.view.Gravity.CENTER_VERTICAL);
                bubble.setMinimumWidth(dp(activity, 194));
                bubble.setPaddingRelative(dp(activity, 12), dp(activity, 9), dp(activity, 10), dp(activity, 9));
                bubble.setBackground(chatBubbleDrawable(activity,
                    outgoing ? chatPalette.outgoingFill : chatPalette.incomingFill,
                    outgoing ? chatPalette.outgoingBorder : chatPalette.incomingBorder,
                    outgoing));

                LinearLayout infoCol = new LinearLayout(activity);
                infoCol.setOrientation(LinearLayout.VERTICAL);

                LinearLayout titleLine = new LinearLayout(activity);
                titleLine.setOrientation(LinearLayout.HORIZONTAL);
                titleLine.setGravity(android.view.Gravity.CENTER_VERTICAL);
                String dirIconName = outgoing ? "zds_ic_call_out_line_24"
                    : incoming && knownDirection ? "zds_ic_call_in_line_24" : "zds_ic_call_line_24";
                Drawable dirIcon = recordingIcon(activity, dirIconName, android.R.drawable.sym_call_incoming);
                if (dirIcon != null) {
                    dirIcon = dirIcon.mutate();
                    dirIcon.setTint(outgoing ? chatPalette.outgoingIcon
                        : knownDirection ? chatPalette.incomingIcon : chatPalette.chatSubtext);
                    android.widget.ImageView iconView = new android.widget.ImageView(activity);
                    iconView.setImageDrawable(dirIcon);
                    LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(activity, 16), dp(activity, 16));
                    iconParams.setMarginEnd(dp(activity, 6));
                    titleLine.addView(iconView, iconParams);
                }
                TextView callTitle = ZaloUi.text(activity, "", dark);
                callTitle.setText(row.isVideo()
                    ? (outgoing ? "Video đi" : knownDirection ? "Video đến" : "Cuộc gọi video")
                    : (outgoing ? "Cuộc gọi đi" : knownDirection ? "Cuộc gọi đến" : "Cuộc gọi"));
                callTitle.setTextColor(chatPalette.chatText);
                callTitle.setTextSize(14);
                callTitle.setTypeface(callTitle.getTypeface(), android.graphics.Typeface.BOLD);
                callTitle.setSingleLine(true);
                titleLine.addView(callTitle, new LinearLayout.LayoutParams(-2, -2));
                if (row.isVideo()) {
                    View camera = new VideoBadge(activity, outgoing ? chatPalette.outgoingIcon : chatPalette.incomingIcon);
                    camera.setContentDescription("Bản ghi video");
                    LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(dp(activity, 18), dp(activity, 16));
                    videoParams.setMarginStart(dp(activity, 5));
                    titleLine.addView(camera, videoParams);
                }
                infoCol.addView(titleLine);

                String timeClock = android.text.format.DateFormat.format("HH:mm", row.added * 1000L).toString();
                LinearLayout metaLine = new LinearLayout(activity);
                metaLine.setOrientation(LinearLayout.HORIZONTAL);
                metaLine.setGravity(android.view.Gravity.CENTER_VERTICAL);
                TextView duration = ZaloUi.text(activity, "", dark);
                duration.setText(ConversationFolders.withFolderLabel(activity,
                    fullScreen ? 0 : labelColors.getOrDefault(row.conversationKey, 0),
                    durationText(row.duration) + " · " + timeClock));
                duration.setTextColor(chatPalette.chatSubtext);
                duration.setTextSize(12);
                duration.setSingleLine(true);
                metaLine.addView(duration, new LinearLayout.LayoutParams(-2, -2));
                if (outgoing) {
                    Drawable sentTick = recordingIcon(activity, "icn_bubblechat_sent", 0);
                    if (sentTick != null) {
                        android.widget.ImageView tickView = new android.widget.ImageView(activity);
                        Drawable tintedTick = sentTick.mutate();
                        tintedTick.setTint(chatPalette.chatSubtext);
                        tickView.setImageDrawable(tintedTick);
                        LinearLayout.LayoutParams tickParams = new LinearLayout.LayoutParams(dp(activity, 13), dp(activity, 13));
                        tickParams.setMarginStart(dp(activity, 5));
                        metaLine.addView(tickView, tickParams);
                    }
                }
                LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(-2, -2);
                metaParams.topMargin = dp(activity, 3);
                infoCol.addView(metaLine, metaParams);

                WaveformSeekBar waveBar = null;
                if (!row.isVideo()) {
                    waveBar = new WaveformSeekBar(activity, row.title.hashCode() ^ (int) row.added,
                        chatPalette.playAccent, chatPalette.chatSubtext);
                    LinearLayout.LayoutParams waveParams = new LinearLayout.LayoutParams(-1, dp(activity, 24));
                    waveParams.topMargin = dp(activity, 5);
                    infoCol.addView(waveBar, waveParams);
                }

                LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, -2, 1);
                bubble.addView(infoCol, infoParams);

                Button playButton = new PlaybackButton(activity, 0xFFFFFFFF);
                android.graphics.drawable.GradientDrawable playCircle = new android.graphics.drawable.GradientDrawable();
                playCircle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                playCircle.setColor(chatPalette.playAccent);
                android.graphics.drawable.Drawable playBg = new android.graphics.drawable.InsetDrawable(
                    new android.graphics.drawable.RippleDrawable(
                        android.content.res.ColorStateList.valueOf(0x44FFFFFF), playCircle, null),
                    dp(activity, 2));
                playButton.setBackground(playBg);
                playButton.setContentDescription("Nghe bản ghi " + dayText + " " + timeClock);
                LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(activity, 42), dp(activity, 42));
                playParams.setMarginStart(dp(activity, 10));
                bubble.addView(playButton, playParams);

                rowLine.addView(bubble, new LinearLayout.LayoutParams(-2, -2));
                list.addView(rowLine, new LinearLayout.LayoutParams(-1, -2));

                ChatBubbleEntry entry = new ChatBubbleEntry(row, rowLine, choice, playButton, dayGroupKey);
                entries.add(entry);

                choice.setOnCheckedChangeListener((button, checked) -> {
                    if (checked) selected.add(row);
                    else selected.remove(row);
                    styleSelectionBox(button, muted, checked);
                    trash.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
                    selectionLabel.setText(selected.isEmpty() ? "Chọn bản ghi" : "Đã chọn " + selected.size());
                    if (selectionBar.getVisibility() == View.VISIBLE) share.setEnabled(!selected.isEmpty());

                    boolean allChecked = !selected.isEmpty();
                    for (ChatBubbleEntry item : entries) {
                        if (item.rowView.isShown() && !item.choice.isChecked()) allChecked = false;
                    }
                    selectAll.setContentDescription(allChecked ? "Bỏ chọn tất cả" : "Chọn tất cả");
                    selectAll.setChecked(allChecked);
                    styleSelectionBox(selectAll, muted, selectAll.isChecked());
                });

                View.OnLongClickListener enterSelection = view -> {
                    playback.close();
                    selectionBar.setVisibility(View.VISIBLE);
                    summary.setVisibility(View.GONE);
                    filter.setVisibility(View.GONE);
                    share.setContentDescription("Chia sẻ bản ghi đã chọn");
                    for (ChatBubbleEntry item : entries) {
                        if (item.rowView.isShown()) item.choice.setVisibility(View.VISIBLE);
                        item.playButton.setVisibility(View.GONE);
                    }
                    choice.setChecked(true);
                    return true;
                };
                rowLine.setOnLongClickListener(enterSelection);
                bubble.setOnLongClickListener(enterSelection);
                playButton.setOnLongClickListener(enterSelection);

                String fullDate = dayText + " · " + timeClock;
                final WaveformSeekBar bubbleWave = waveBar;
                if (bubbleWave != null) {
                    bubbleWave.setOnSeekListener((ratio, fromUser) -> {
                        if (selectionBar.getVisibility() == View.VISIBLE) return;
                        playback.seekOrPlay(row, bubble, playButton, bubbleWave, fullDate, outgoing, ratio);
                    });
                }
                View.OnClickListener onBubbleClick = view -> {
                    if (selectionBar.getVisibility() == View.VISIBLE) {
                        choice.toggle();
                    } else if (row.isVideo()) {
                        playback.close();
                        showVideo(activity, row);
                    } else {
                        playback.toggle(row, bubble, playButton, bubbleWave, fullDate, outgoing);
                    }
                };
                rowLine.setOnClickListener(onBubbleClick);
                bubble.setOnClickListener(onBubbleClick);
                playButton.setOnClickListener(onBubbleClick);
                if (!row.isVideo()) {
                    playback.adopt(row, bubble, playButton, bubbleWave, fullDate, outgoing);
                }
            }

            selectAll.setOnClickListener(view -> {
                boolean check = selectAll.isChecked();
                for (ChatBubbleEntry item : entries) {
                    if (item.rowView.isShown()) item.choice.setChecked(check);
                }
            });
            Runnable exitSelection = () -> {
                for (ChatBubbleEntry item : entries) {
                    item.choice.setChecked(false);
                    item.choice.setVisibility(View.GONE);
                    item.playButton.setVisibility(View.VISIBLE);
                }
                selectionBar.setVisibility(View.GONE);
                summary.setVisibility(fullScreen ? View.GONE : View.VISIBLE);
                filter.setVisibility(View.VISIBLE);
                selectionLabel.setText("Chọn bản ghi");
                share.setEnabled(!visibleRows.isEmpty());
                share.setContentDescription("Chia sẻ bản ghi đang hiển thị");
            };
            cancelSelection.setOnClickListener(view -> exitSelection.run());

            Runnable applyFilter = () -> {
                visibleRows.clear();
                java.util.Set<String> visibleDays = new java.util.HashSet<>();
                for (ChatBubbleEntry item : entries) {
                    boolean visible = currentFilter[0].includes(item.row)
                        && (!fullScreen || (currentPeer[0] != null && peerKey(item.row).equals(currentPeer[0])));
                    item.rowView.setVisibility(visible ? View.VISIBLE : View.GONE);
                    if (visible) {
                        visibleRows.add(item.row);
                        visibleDays.add(item.dayGroupKey);
                    }
                }
                dayHeaders.forEach((dayGroupKey, pill) ->
                    pill.setVisibility(visibleDays.contains(dayGroupKey) ? View.VISIBLE : View.GONE));
                String summaryStr = summaryText(visibleRows);
                count.setText(summaryStr);
                if (fullScreen && currentPeer[0] != null) {
                    peerSubtitle.setVisibility(View.VISIBLE);
                    peerSubtitle.setText(summaryStr);
                } else {
                    peerSubtitle.setVisibility(View.GONE);
                }
                boolean filtered = currentFilter[0] != DirectionFilter.ALL;
                filter.setColorFilter(filtered ? 0xFFD6EBFF : 0xFFFFFFFF);
                filter.setContentDescription("Lọc cuộc gọi · " + currentFilter[0].label);
                share.setEnabled(!visibleRows.isEmpty());
                share.setContentDescription(filtered
                    ? "Chia sẻ bản ghi đang hiển thị" : "Chia sẻ toàn bộ bản ghi");
                scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            };

            android.widget.ScrollView peerScroll = fullScreen ? new android.widget.ScrollView(activity) : null;
            Runnable[] refreshFullScreenPanes = {() -> {}};
            if (fullScreen) {
                if (libraryHeader != null) libraryHeader.follow(peerScroll);
                if (peerHeader != null) peerHeader.follow(scroll);
                android.widget.EditText peerSearch = new android.widget.EditText(activity);
                peerSearch.setSingleLine();
                peerSearch.setHint("Tìm tên hội thoại");
                peerSearch.setTextColor(text);
                peerSearch.setHintTextColor(muted);
                peerSearch.setTextSize(14);
                android.graphics.drawable.GradientDrawable searchBackground = new android.graphics.drawable.GradientDrawable();
                searchBackground.setColor(ZaloUi.section(activity, dark));
                searchBackground.setCornerRadius(dp(activity, 10));
                peerSearch.setBackground(searchBackground);
                Drawable searchIcon = recordingIcon(activity, "zds_ic_search_line_24", android.R.drawable.ic_menu_search);
                searchIcon.setTint(muted);
                int searchInset = (avatarSize - 24) / 2;
                searchIcon = new android.graphics.drawable.InsetDrawable(searchIcon,
                    dp(activity, searchInset), 0, dp(activity, searchInset), 0);
                searchIcon.setBounds(0, 0, dp(activity, avatarSize), dp(activity, 24));
                peerSearch.setCompoundDrawablesRelative(searchIcon, null, null, null);
                peerSearch.setCompoundDrawablePadding(dp(activity, 12));
                peerSearch.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
                LinearLayout.LayoutParams peerSearchPlacement = new LinearLayout.LayoutParams(-1, dp(activity, 40));
                peerSearchPlacement.setMarginStart(dp(activity, 12));
                peerSearchPlacement.setMarginEnd(dp(activity, 12));
                peerSearchPlacement.topMargin = dp(activity, 8);
                peerSearchPlacement.bottomMargin = dp(activity, 8);
                peers.addView(peerSearch, peerSearchPlacement);
                peerScroll.setPaddingRelative(dp(activity, 12), 0, dp(activity, 12), 0);
                LinearLayout peerList = new LinearLayout(activity);
                peerList.setOrientation(LinearLayout.VERTICAL);
                peerScroll.addView(peerList);
                peers.addView(peerScroll, new LinearLayout.LayoutParams(-1, 0, 1));
                java.util.Map<String, Integer> recordingCounts = new java.util.HashMap<>();
                java.util.Map<String, Long> latestAddedByPeer = new java.util.HashMap<>();
                for (Recording row : rows) {
                    String pk = peerKey(row);
                    recordingCounts.merge(pk, 1, Integer::sum);
                    latestAddedByPeer.merge(pk, row.added, Math::max);
                }

                Runnable renderPeers = () -> {
                    peerList.removeAllViews();
                    String query = searchKey(peerSearch.getText().toString());
                    conversations.forEach((id, row) -> {
                        String caller = callerLabel(row);
                        if (!searchKey(caller).contains(query)) return;
                        LinearLayout choice = new LinearLayout(activity);
                        choice.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        choice.setFocusable(true);
                        choice.setPaddingRelative(dp(activity, 12), dp(activity, 6), dp(activity, 8), dp(activity, 6));
                        android.widget.FrameLayout avatar = new android.widget.FrameLayout(activity);
                        LinearLayout.LayoutParams avatarPlacement = new LinearLayout.LayoutParams(dp(activity, avatarSize), dp(activity, avatarSize));
                        avatarPlacement.setMarginEnd(dp(activity, 12));
                        choice.addView(avatar, avatarPlacement);
                        bindCallerAvatar(avatar, row, avatarSize, text, cardColor);
                        TextView label = ZaloUi.text(activity, "", dark);
                        label.setTextColor(text);
                        label.setMaxLines(3);
                        android.text.SpannableStringBuilder caption = new android.text.SpannableStringBuilder(caller);
                        CharSequence folderCap = captions.getOrDefault(row.conversationKey, "");
                        if (folderCap.length() > 0) {
                            caption.append("\n");
                            int folderStart = caption.length();
                            caption.append(folderCap);
                            caption.setSpan(new android.text.style.ForegroundColorSpan(muted), folderStart, caption.length(), 0);
                            caption.setSpan(new android.text.style.RelativeSizeSpan(0.84f), folderStart, caption.length(), 0);
                        }
                        long latestAdded = latestAddedByPeer.getOrDefault(id, row.added);
                        if (latestAdded > 0L) {
                            CharSequence latestText = android.text.format.DateFormat.format("dd/MM/yyyy · HH:mm", latestAdded * 1000L);
                            caption.append("\n");
                            int dateStart = caption.length();
                            caption.append(latestText);
                            caption.setSpan(new android.text.style.ForegroundColorSpan(muted), dateStart, caption.length(), 0);
                            caption.setSpan(new android.text.style.RelativeSizeSpan(0.82f), dateStart, caption.length(), 0);
                        }
                        label.setText(caption);
                        choice.addView(label, new LinearLayout.LayoutParams(0, -2, 1));

                        TextView countBadge = ZaloUi.text(activity, "", dark);
                        countBadge.setText(recordingCounts.getOrDefault(id, 0) + " bản ghi");
                        countBadge.setTextColor(muted);
                        countBadge.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12f);
                        countBadge.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
                        countBadge.setSingleLine(true);
                        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(-2, -2);
                        countLp.setMarginStart(dp(activity, 8));
                        countLp.setMarginEnd(dp(activity, 4));
                        choice.addView(countBadge, countLp);

                        boolean active = id.equals(currentPeer[0]);
                        choice.setSelected(active);
                        if (active) {
                            label.setTextColor(dark ? 0xFF91C9FF : 0xFF155BC4);
                            countBadge.setTextColor(dark ? 0xFF91C9FF : 0xFF155BC4);
                        }
                        choice.setBackgroundResource(selectableBackground(activity));
                        underlineRecordingRow(choice, label, dark);
                        choice.setOnClickListener(view -> {
                            if (split[0] && id.equals(currentPeer[0])) return;
                            playback.close();
                            exitSelection.run();
                            currentPeer[0] = id;
                            peerTitle.setText(caller);
                            bindCallerAvatar(peerAvatar, row, 40, text, cardColor);
                            selectRecordingPeer(peerList, choice, text, dark);
                            refreshFullScreenPanes[0].run();
                            if (split[0]) {
                                swipeDetail.setDetailVisible(true);
                                FoldReturnSwipe.slideIn(detail);
                            } else {
                                FoldReturnSwipe.slideIn(detail);
                            }
                            applyFilter.run();
                        });
                        choice.setMinimumHeight(dp(activity, 68));
                        peerList.addView(choice, new LinearLayout.LayoutParams(-1, -2));
                    });
                };

                refreshFullScreenPanes[0] = () -> {
                    boolean wide = split[0];
                    boolean hasPeer = currentPeer[0] != null;
                    peers.setVisibility(wide || !hasPeer ? View.VISIBLE : View.GONE);
                    divider.setVisibility(wide ? View.VISIBLE : View.GONE);
                    detailColumn.setVisibility(wide || hasPeer ? View.VISIBLE : View.GONE);
                    peerHeaderRow.setVisibility(wide || hasPeer ? View.VISIBLE : View.GONE);
                    headerRow.setVisibility(wide || !hasPeer ? View.VISIBLE : View.GONE);
                    if (wide) {
                        swipeDetail.setDetailVisible(hasPeer);
                    }
                    LinearLayout headerColumn = wide || !hasPeer ? peers : panel;
                    if (headerRow.getParent() != headerColumn) {
                        ((ViewGroup) headerRow.getParent()).removeView(headerRow);
                        headerColumn.addView(headerRow, 0, new LinearLayout.LayoutParams(-1, headerHeight));
                    }
                    if (dock != null) {
                        if (dock.getParent() instanceof ViewGroup) ((ViewGroup) dock.getParent()).removeView(dock);
                        (wide || !hasPeer ? peers : panel).addView(dock, new LinearLayout.LayoutParams(-1, dock.getMinimumHeight()));
                        dock.setVisibility(!wide && hasPeer ? View.GONE : View.VISIBLE);
                    }
                    if (wide || hasPeer) {
                        if (filter.getParent() instanceof ViewGroup) ((ViewGroup) filter.getParent()).removeView(filter);
                        peerHeading.addView(filter, new LinearLayout.LayoutParams(controlSize, controlSize));
                    }
                    if (share.getParent() instanceof ViewGroup) ((ViewGroup) share.getParent()).removeView(share);
                    (wide || hasPeer ? peerHeading : header).addView(share, new LinearLayout.LayoutParams(controlSize, controlSize));
                };

                clearDetail[0] = () -> {
                    playback.close();
                    if (selectionBar.getVisibility() == View.VISIBLE) exitSelection.run();
                    currentPeer[0] = null;
                    visibleRows.clear();
                    selectRecordingPeer(peerList, null, text, dark);
                    refreshFullScreenPanes[0].run();
                    applyFilter.run();
                };
                peerSearch.addTextChangedListener(new android.text.TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                        renderPeers.run();
                    }
                    @Override public void afterTextChanged(android.text.Editable value) {}
                });
                boolean[] layoutInitialized = {false};
                java.util.function.Consumer<Boolean> updateLayout = wide -> {
                    if (layoutInitialized[0] && split[0] == wide) return;
                    layoutInitialized[0] = true;
                    split[0] = wide;
                    exitSelection.run();
                    if (libraryHeader != null) libraryHeader.setFrosted(wide);
                    if (peerHeader != null) peerHeader.setFrosted(true);
                    renderPeers.run();
                    Recording current = conversations.get(currentPeer[0]);
                    peerTitle.setText(current == null ? "Không có bản ghi" : callerLabel(current));
                    bindCallerAvatar(peerAvatar, current, 40, text, cardColor);
                    refreshFullScreenPanes[0].run();
                    applyFilter.run();
                };
                int widthDp = activity.getResources().getConfiguration().screenWidthDp;
                updateLayout.accept(ZenPrefs.bool(activity, ZenPrefs.FOLD_MESSAGES, false) && widthDp >= 600);
                panel.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                    updateLayout.accept(ZenPrefs.bool(activity, ZenPrefs.FOLD_MESSAGES, false)
                        && right - left >= dp(activity, 600)));
            }

            applyFilter.run();
            filter.setOnClickListener(view -> showDirectionFilter(view, currentFilter[0], text,
                dark ? 0xFF91C9FF : 0xFF155BC4, direction -> {
                    if (currentFilter[0] == direction) return;
                    playback.close();
                    currentFilter[0] = direction;
                    applyFilter.run();
                }));

            Runnable goBack = () -> {
                if (selectionBar.getVisibility() == View.VISIBLE) {
                    exitSelection.run();
                } else if (fullScreen && currentPeer[0] != null) {
                    detail.clearAnimation();
                    if (split[0]) {
                        swipeDetail.closeDetail();
                    } else {
                        clearDetail[0].run();
                    }
                } else {
                    if (split[0]) {
                        int dockId = activity.getResources().getIdentifier("sliding_tabs", "id", activity.getPackageName());
                        FoldMessages.showMessagesHome(activity, page.findViewById(dockId));
                        onDockNavigation.run();
                    }
                    page.dismiss();
                }
            };
            page.setOnKeyListener((dialog, keyCode, event) -> {
                if (keyCode != android.view.KeyEvent.KEYCODE_BACK
                        || (selectionBar.getVisibility() != View.VISIBLE && !fullScreen)) return false;
                if (event.getAction() == android.view.KeyEvent.ACTION_UP && !event.isCanceled()) goBack.run();
                return true;
            });

            trash.setOnClickListener(view -> {
                if (!selected.isEmpty()) confirmDelete(activity, key, new ArrayList<>(selected), page,
                    currentFilter[0], onDockNavigation);
            });
            android.view.Window window = page.getWindow();
            if (fullScreen) {
                boolean columnShadow = ZenPrefs.bool(activity, ZenPrefs.FOLD_COLUMN_SHADOW, true);
                android.widget.FrameLayout screen = new android.widget.FrameLayout(activity) {
                    private final android.graphics.drawable.GradientDrawable shadow = FoldMessages.createColumnShadow();

                    @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
                        super.dispatchDraw(canvas);
                        if (!split[0]) return;
                        int edge = getPaddingLeft() + detailColumn.getLeft();
                        int exposed = swipeDetail.getExposedWidth();
                        if (exposed > 0 && artwork != null && artwork.getWidth() > 0) {
                            int save = canvas.save();
                            canvas.clipRect(edge, 0, edge + exposed, getPaddingTop());
                            artwork.drawAboveView(canvas, edge, getPaddingTop(), 255);
                            canvas.restoreToCount(save);
                        }
                        if (columnShadow) {
                            shadow.setBounds(edge, 0, Math.min(getWidth(), edge + dp(activity, 5)), getHeight());
                            shadow.draw(canvas);
                        }
                    }
                };
                swipeDetail.setOnRevealChanged(screen::invalidate);
                screen.setBackgroundColor(headerColor);
                screen.addView(panel, new android.widget.FrameLayout.LayoutParams(-1, -1));
                page.setContentView(screen);
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                if (Build.VERSION.SDK_INT >= 30) {
                    window.setDecorFitsSystemWindows(false);
                    window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
                    window.setStatusBarContrastEnforced(false);
                    screen.setOnApplyWindowInsetsListener((view, insets) -> {
                        int bars = android.view.WindowInsets.Type.systemBars()
                            | android.view.WindowInsets.Type.displayCutout();
                        android.graphics.Insets safe = insets.getInsets(bars | android.view.WindowInsets.Type.ime());
                        view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                        if (artwork != null) artwork.setTopExtension(safe.top);
                        return android.view.WindowInsets.CONSUMED;
                    });
                } else {
                    window.setStatusBarColor(headerColor);
                }
                window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(headerColor));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                window.setWindowAnimations(0);
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                boolean animate = android.animation.ValueAnimator.areAnimatorsEnabled();
                if (animate) {
                    scroll.setAlpha(.84f);
                    peerScroll.setAlpha(.84f);
                    peerScroll.setTranslationY(dp(activity, 12));
                }
                page.show();
                if (Build.VERSION.SDK_INT >= 33) {
                    android.window.OnBackInvokedDispatcher dispatcher = page.getOnBackInvokedDispatcher();
                    android.window.OnBackInvokedCallback back = goBack::run;
                    dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, back);
                    page.setOnDismissListener(dialog -> {
                        dispatcher.unregisterOnBackInvokedCallback(back);
                        playback.close();
                    });
                }
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                if (animate) {
                    for (View listView : new View[] {scroll, peerScroll}) {
                        listView.animate().alpha(1f).translationY(0f).setDuration(230)
                            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                    }
                }
                if (Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
                    window.getInsetsController().setSystemBarsAppearance(0,
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
                } else {
                    View decor = window.getDecorView();
                    decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
                screen.requestApplyInsets();
            } else {
                page.setContentView(panel);
                window.setBackgroundDrawableResource(android.R.color.transparent);
                page.show();
                android.content.res.Configuration config = activity.getResources().getConfiguration();
                window.setLayout(dp(activity, Math.min(390, Math.max(1, config.screenWidthDp - 20))),
                    dp(activity, Math.min(520, Math.max(1, config.screenHeightDp - 36))));
            }
        } catch (RuntimeException failure) {
            Toast.makeText(activity, "Không mở được bản ghi cuộc gọi", Toast.LENGTH_SHORT).show();
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Cannot list recordings", failure);
        }
    }
    private static void showVideo(Activity activity, Recording row) {
        android.widget.FrameLayout container = new android.widget.FrameLayout(activity);
        container.setBackgroundColor(android.graphics.Color.BLACK);
        android.widget.VideoView video = new android.widget.VideoView(activity);
        container.addView(video, new android.widget.FrameLayout.LayoutParams(-1, -1, android.view.Gravity.CENTER));
        android.app.Dialog dialog = new android.app.Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.setContentView(container);
        android.widget.MediaController controls = new android.widget.MediaController(activity) {
            @Override public boolean dispatchKeyEvent(android.view.KeyEvent event) {
                if (event.getKeyCode() != android.view.KeyEvent.KEYCODE_BACK) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getAction() == android.view.KeyEvent.ACTION_UP && !event.isCanceled()) dialog.dismiss();
                return true;
            }
        };
        dialog.setOnDismissListener(ignored -> {
            controls.hide();
            video.stopPlayback();
        });
        video.setMediaController(controls);
        video.setOnErrorListener((player, what, extra) -> {
            dialog.dismiss();
            CallRecorder.toast("Không phát được bản ghi video");
            return true;
        });
        dialog.show();
        video.setVideoURI(row.uri);
        video.start();
    }

    private static void selectRecordingPeer(LinearLayout peerList, View selected, int text, boolean dark) {
        for (int i = 0; i < peerList.getChildCount(); i++) {
            LinearLayout item = (LinearLayout) peerList.getChildAt(i);
            boolean active = item == selected;
            if (item.isSelected() == active) continue;
            item.setSelected(active);
            TextView label = (TextView) item.getChildAt(1);
            label.setTextColor(active ? (dark ? 0xFF91C9FF : 0xFF155BC4) : text);
        }
    }

    private static final class RecordingHeader extends android.widget.FrameLayout {
        private final View controls;
        private final int color;

        RecordingHeader(View controls, int color) {
            super(controls.getContext());
            this.controls = controls;
            this.color = color;
            controls.setBackgroundColor(color);
            addView(controls, new LayoutParams(-1, -1));
        }

        void follow(View source) {
        }

        void setFrosted(boolean enabled) {
            controls.setBackgroundColor(color);
        }
    }

    private static final class VideoBadge extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path lens = new android.graphics.Path();

        VideoBadge(Context context, int color) {
            super(context);
            paint.setColor(color);
            lens.moveTo(1, -1.5f);
            lens.lineTo(6, -4);
            lens.lineTo(6, 4);
            lens.lineTo(1, 1.5f);
            lens.close();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            canvas.save();
            canvas.translate(getWidth() / 2f, getHeight() / 2f);
            canvas.scale(density, density);
            canvas.drawRoundRect(-6, -4, 2, 4, 1.5f, 1.5f, paint);
            canvas.drawPath(lens, paint);
            canvas.restore();
        }
    }

    private static final class PlaybackButton extends Button {
        private final android.graphics.Paint glyph = new android.graphics.Paint(3);
        private final android.graphics.Path triangle = new android.graphics.Path();

        PlaybackButton(Context context, int color) {
            super(context, null, android.R.attr.borderlessButtonStyle);
            glyph.setColor(color);
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float x = getWidth() / 2f, y = getHeight() / 2f;
            float unit = 1.3f * getResources().getDisplayMetrics().density;
            if (isActivated()) {
                canvas.drawRect(x - 4 * unit, y - 5 * unit, x - unit, y + 5 * unit, glyph);
                canvas.drawRect(x + unit, y - 5 * unit, x + 4 * unit, y + 5 * unit, glyph);
            } else {
                triangle.reset();
                triangle.moveTo(x - 4.5f * unit, y - 6 * unit);
                triangle.lineTo(x + 4.5f * unit, y);
                triangle.lineTo(x - 4.5f * unit, y + 6 * unit);
                triangle.close();
                canvas.drawPath(triangle, glyph);
            }
        }
    }

    private static final class WaveformSeekBar extends View {
        interface OnSeekListener {
            void onSeek(float ratio, boolean fromUser);
        }

        private static final int BAR_COUNT = 26;
        private final float[] heights = new float[BAR_COUNT];
        private final android.graphics.Paint activePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint trackPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint thumbPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint thumbRimPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF barRect = new android.graphics.RectF();
        private final float density;
        private float progress;
        private boolean dragging;
        private OnSeekListener listener;

        WaveformSeekBar(Context context, int seed, int accentColor, int mutedColor) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            java.util.Random rng = new java.util.Random(seed);
            for (int i = 0; i < BAR_COUNT; i++) {
                float env = 0.65f + 0.35f * (float) Math.sin((i / (float) (BAR_COUNT - 1)) * Math.PI);
                heights[i] = Math.max(0.24f, Math.min(1f, (0.30f + rng.nextFloat() * 0.70f) * env));
            }
            activePaint.setColor(accentColor);
            trackPaint.setColor((mutedColor & 0x00FFFFFF) | 0x4D000000);
            thumbPaint.setColor(accentColor);
            thumbRimPaint.setColor(0xFFFFFFFF);
            thumbRimPaint.setStyle(android.graphics.Paint.Style.STROKE);
            thumbRimPaint.setStrokeWidth(1.5f * density);
            setClickable(true);
            setFocusable(false);
        }

        void setOnSeekListener(OnSeekListener listener) {
            this.listener = listener;
        }

        void setProgress(float value) {
            float clamped = Math.max(0f, Math.min(1f, value));
            if (Math.abs(progress - clamped) > 0.002f) {
                progress = clamped;
                invalidate();
            }
        }

        boolean isDragging() { return dragging; }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            float pad = 6f * density;
            float usable = Math.max(1f, getWidth() - pad * 2f);
            float ratio = Math.max(0f, Math.min(1f, (event.getX() - pad) / usable));
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN -> {
                    dragging = true;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    setProgress(ratio);
                    return true;
                }
                case android.view.MotionEvent.ACTION_MOVE -> {
                    if (dragging) setProgress(ratio);
                    return true;
                }
                case android.view.MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        dragging = false;
                        setProgress(ratio);
                        if (listener != null) listener.onSeek(ratio, true);
                    }
                    return true;
                }
                case android.view.MotionEvent.ACTION_CANCEL -> {
                    dragging = false;
                    return true;
                }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float pad = 6f * density;
            float usableW = Math.max(1f, w - pad * 2f);
            float maxBarH = Math.max(6f * density, h - 6f * density);
            float cy = h * 0.5f;
            float step = usableW / BAR_COUNT;
            float barW = Math.max(1.8f * density, Math.min(2.6f * density, step * 0.56f));
            float thumbX = pad + progress * usableW;

            for (int i = 0; i < BAR_COUNT; i++) {
                float bx = pad + i * step + (step - barW) * 0.5f;
                float bh = maxBarH * heights[i];
                barRect.set(bx, cy - bh * 0.5f, bx + barW, cy + bh * 0.5f);
                boolean played = (bx + barW * 0.5f) <= thumbX;
                canvas.drawRoundRect(barRect, barW * 0.5f, barW * 0.5f, played ? activePaint : trackPaint);
            }

            float thumbR = (dragging ? 6.5f : 5.2f) * density;
            canvas.drawCircle(thumbX, cy, thumbR, thumbPaint);
            canvas.drawCircle(thumbX, cy, thumbR, thumbRimPaint);
        }
    }

    private static final class InlinePlayback {
        private final Activity activity;
        private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        private final ZenCallPlayback.Listener playbackListener = new ZenCallPlayback.Listener() {
            @Override public void onPlaybackChanged() {
                onBusChanged();
            }
        };
        private Uri activeUri;
        private View bubble;
        private Drawable glow;
        private Button button;
        private WaveformSeekBar waveBar;
        private String date;
        private boolean closing;

        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (activeUri == null) return;
                ZenCallPlayback bus = ZenCallPlayback.get();
                if (!bus.isCurrent(activeUri)) {
                    close();
                    return;
                }
                if (waveBar != null && !waveBar.isDragging()) {
                    waveBar.setProgress(bus.progress(activeUri));
                }
                if (bus.isPlaying(activeUri)) main.postDelayed(this, 50L);
            }
        };

        InlinePlayback(Activity activity) {
            this.activity = activity;
            ZenCallPlayback.get().addListener(playbackListener);
        }

        void toggle(Recording recording, View target, Button control, WaveformSeekBar wave, String label, boolean outgoing) {
            if (recording == null || recording.uri == null) return;
            if (bubble == target && activeUri != null) {
                ZenCallPlayback bus = ZenCallPlayback.get();
                bus.toggle(activity, activeUri);
                updatePlaying(bus.isPlaying(activeUri));
                main.removeCallbacks(tick);
                if (bus.isCurrent(activeUri)) main.post(tick);
                return;
            }
            startPlayback(recording, target, control, wave, label, outgoing, -1f);
        }

        void seekOrPlay(Recording recording, View target, Button control, WaveformSeekBar wave, String label, boolean outgoing, float ratio) {
            if (bubble == target && activeUri != null) {
                ZenCallPlayback bus = ZenCallPlayback.get();
                if (bus.isCurrent(activeUri)) {
                    bus.seek(activeUri, ratio);
                    if (wave != null) wave.setProgress(ratio);
                    updatePlaying(bus.isPlaying(activeUri));
                    main.removeCallbacks(tick);
                    main.post(tick);
                    return;
                }
            }
            startPlayback(recording, target, control, wave, label, outgoing, ratio);
        }

        private void startPlayback(Recording recording, View target, Button control, WaveformSeekBar wave,
                String label, boolean outgoing, float seekRatio) {
            close();
            if (recording == null || recording.uri == null) return;
            bubble = target;
            button = control;
            waveBar = wave;
            date = label;
            activeUri = recording.uri;
            glow = playbackGlow(activity, outgoing);
            ZenCallPlayback.get().play(activity, activeUri, seekRatio);
            updatePlaying(true);
            main.removeCallbacks(tick);
            main.post(tick);
        }

        /** Adopts a recording that is already playing elsewhere, e.g. on the original call bubble. */
        void adopt(Recording recording, View target, Button control, WaveformSeekBar wave,
                String label, boolean outgoing) {
            if (recording == null || recording.uri == null || bubble != null) return;
            ZenCallPlayback bus = ZenCallPlayback.get();
            if (!bus.isCurrent(recording.uri)) return;
            bubble = target;
            button = control;
            waveBar = wave;
            date = label;
            activeUri = recording.uri;
            glow = playbackGlow(activity, outgoing);
            if (wave != null && !wave.isDragging()) wave.setProgress(bus.progress(activeUri));
            updatePlaying(bus.isPlaying(activeUri));
            main.removeCallbacks(tick);
            main.post(tick);
        }

        /** Keeps this row in step when the same recording starts or stops somewhere else. */
        private void onBusChanged() {
            if (closing || activeUri == null || bubble == null) return;
            ZenCallPlayback bus = ZenCallPlayback.get();
            if (!bus.isCurrent(activeUri)) {
                close();
                return;
            }
            updatePlaying(bus.isPlaying(activeUri));
        }

        private void updatePlaying(boolean playing) {
            if (bubble == null) return;
            bubble.setForeground(playing ? glow : null);
            if (button != null) {
                button.setActivated(playing);
                button.invalidate();
                button.setContentDescription((playing ? "Tạm dừng bản ghi " : "Nghe bản ghi ") + date);
            }
            main.removeCallbacks(tick);
            if (playing) main.post(tick);
        }

        private void failed() {
            close();
            Toast.makeText(activity, "Không phát được bản ghi", Toast.LENGTH_SHORT).show();
        }

        /** Called when the library page goes away: drop the bus listener as well. */
        void release() {
            close();
            ZenCallPlayback.get().removeListener(playbackListener);
        }

        void close() {
            if (closing) return;
            closing = true;
            try {
                main.removeCallbacks(tick);
                if (activeUri != null) {
                    ZenCallPlayback bus = ZenCallPlayback.get();
                    if (bus.isCurrent(activeUri)) bus.stop();
                    activeUri = null;
                }
                if (waveBar != null) {
                    waveBar.setProgress(0f);
                    waveBar = null;
                }
                if (bubble != null) {
                    bubble.setForeground(null);
                    if (button != null) {
                        button.setActivated(false);
                        button.invalidate();
                    }
                    bubble = null;
                    glow = null;
                    button = null;
                }
            } finally {
                closing = false;
            }
        }
    }

    private static Drawable playbackGlow(Context context, boolean outgoing) {
        var glow = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0x30FF4B51, 0x0CFF4B51, 0x3AFF4B51});
        float r = dp(context, 14);
        float tail = dp(context, 4);
        glow.setCornerRadii(outgoing
            ? new float[] {r, r, tail, tail, r, r, r, r}
            : new float[] {tail, tail, r, r, r, r, r, r});
        glow.setStroke(dp(context, 2), 0x65FF5058);
        return glow;
    }

    private static void confirmDelete(Activity activity, String key, List<Recording> rows, android.app.Dialog source,
            DirectionFilter filter, Runnable onDockNavigation) {
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(activity);
        int theme = dark ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert;
        AlertDialog confirmation = new AlertDialog.Builder(activity, theme)
            .setTitle(rows.size() == 1 ? "Xóa bản ghi này?" : "Xóa các bản ghi đã chọn?")
            .setMessage("Sẽ xóa " + rows.size() + " tệp ghi âm.")
            .setNegativeButton("Hủy", (dialog, which) -> {
                if (source == null) open(activity, key, filter, onDockNavigation);
            })
            .setPositiveButton("Xóa", (dialog, which) -> {
                if (source != null) source.dismiss();
                int failed = 0;
                for (Recording row : rows) {
                    try {
                        if ("file".equals(row.uri.getScheme())) {
                            if (!new java.io.File(row.uri.getPath()).delete()) failed++;
                            continue;
                        }
                        if (activity.getContentResolver().delete(row.uri,
                                "relative_path = ? AND _display_name LIKE ?",
                                new String[] {RecordingSaver.RELATIVE_PATH + "/", key + "%"}) != 1) failed++;
                    } catch (RuntimeException failure) {
                        failed++;
                    }
                }
                if (failed > 0) Toast.makeText(activity, "Không xóa được " + failed + " bản ghi",
                    Toast.LENGTH_SHORT).show();
                open(activity, key, filter, onDockNavigation);
            }).create();
        android.graphics.drawable.GradientDrawable panel = new android.graphics.drawable.GradientDrawable();
        panel.setColor(dark ? 0xFF2B2D30 : android.graphics.Color.WHITE);
        panel.setCornerRadius(dp(activity, 16));
        panel.setStroke(dp(activity, 1), dark ? 0x30FFFFFF : 0x200F172A);
        confirmation.show();
        android.view.Window window = confirmation.getWindow();
        if (window != null) window.setBackgroundDrawable(
            new android.graphics.drawable.InsetDrawable(panel, dp(activity, 20)));
    }
}
